package com.northfield.inkmatrix.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.inkmatrix.BuildConfig
import com.northfield.inkmatrix.data.local.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

object InkMatrixProducts {
    const val PRO_MONTHLY = "inkmatrix_pro_monthly"
    const val PRO_YEARLY = "inkmatrix_pro_yearly"
    const val PRO_LIFETIME = "inkmatrix_pro_lifetime"
}

data class BillingPlanOffer(
    val productId: String,
    val isSubscription: Boolean,
    val formattedPrice: String,
    val isBestValue: Boolean = false,
)

data class BillingUiState(
    val hasLivePurchase: Boolean = false,
    val isProPreview: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val isStoreReady: Boolean = false,
    val isBusy: Boolean = false,
    val statusMessage: String? = null,
    val offers: List<BillingPlanOffer> = defaultFallbackOffers(),
) {
    val isProActive: Boolean
        get() = hasLivePurchase || isProPreview
}

fun defaultFallbackOffers(): List<BillingPlanOffer> =
    listOf(
        BillingPlanOffer(
            productId = InkMatrixProducts.PRO_YEARLY,
            isSubscription = true,
            formattedPrice = "$39.99 / yr",
            isBestValue = true,
        ),
        BillingPlanOffer(
            productId = InkMatrixProducts.PRO_MONTHLY,
            isSubscription = true,
            formattedPrice = "$5.99 / mo",
        ),
        BillingPlanOffer(
            productId = InkMatrixProducts.PRO_LIFETIME,
            isSubscription = false,
            formattedPrice = "$64.99",
        ),
    )

interface EntitlementController {
    val state: StateFlow<BillingUiState>

    fun start()

    fun refreshOnResume()

    fun restorePurchases()

    fun launchPurchase(
        activity: Activity,
        productId: String,
    )

    fun setProPreview(enabled: Boolean)
}

class BillingEntitlementRepository(
    context: Context,
    private val preferencesRepository: PreferencesRepository,
) : EntitlementController, PurchasesUpdatedListener {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(BillingUiState())
    override val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private val productDetailsCache = mutableMapOf<String, ProductDetails>()
    private var billingClient: BillingClient? = null
    private var started = false

    @Volatile
    private var proPreviewTouched = false

    override fun start() {
        if (started) return
        started = true
        scope.launch {
            val prefs = preferencesRepository.getSnapshot()
            _state.update { current ->
                current.copy(
                    hasLivePurchase = current.hasLivePurchase || prefs.cachedBillingPro,
                    isProPreview =
                        if (!BuildConfig.DEBUG) {
                            false
                        } else if (proPreviewTouched) {
                            current.isProPreview
                        } else {
                            prefs.proPreviewEnabled
                        },
                )
            }
            connectClient()
        }
    }

    override fun refreshOnResume() {
        val client = billingClient
        if (client == null || !client.isReady) {
            connectClient()
        } else {
            queryActivePurchases(client)
        }
    }

    override fun restorePurchases() {
        val client = billingClient
        if (client == null || !client.isReady) {
            _state.update { it.copy(statusMessage = "Connecting to Google Play...") }
            connectClient()
        } else {
            _state.update { it.copy(isBusy = true, statusMessage = null) }
            queryActivePurchases(client, explicitRestore = true)
        }
    }

    override fun launchPurchase(
        activity: Activity,
        productId: String,
    ) {
        val client = billingClient
        val details = productDetailsCache[productId]
        if (client == null || !client.isReady || details == null) {
            _state.update {
                it.copy(
                    statusMessage = "Google Play product details unavailable offline.",
                )
            }
            return
        }
        val paramsBuilder =
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(details)
        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (!offerToken.isNullOrBlank()) {
                paramsBuilder.setOfferToken(offerToken)
            }
        }
        val flowParams =
            BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(listOf(paramsBuilder.build()))
                .build()
        val result = client.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _state.update {
                it.copy(statusMessage = "Play checkout unavailable (${result.responseCode}).")
            }
        }
    }

    override fun setProPreview(enabled: Boolean) {
        if (!BuildConfig.DEBUG) return
        proPreviewTouched = true
        _state.update { it.copy(isProPreview = enabled) }
        scope.launch {
            preferencesRepository.setProPreviewEnabled(enabled)
        }
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                handlePurchaseList(purchases.orEmpty())
            }

            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(isBusy = false, statusMessage = "Purchase canceled.") }
            }

            else -> {
                _state.update {
                    it.copy(
                        isBusy = false,
                        statusMessage = "Billing response: ${billingResult.debugMessage}",
                    )
                }
            }
        }
    }

    private fun connectClient() {
        runCatching {
            val pendingParams =
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .build()
            val client =
                billingClient ?: BillingClient.newBuilder(appContext)
                    .setListener(this)
                    .enablePendingPurchases(pendingParams)
                    .enableAutoServiceReconnection()
                    .build()
                    .also { billingClient = it }

            client.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                            _state.update { it.copy(isStoreReady = true) }
                            queryCatalog(client)
                            queryActivePurchases(client)
                        } else {
                            _state.update { it.copy(isStoreReady = false, isBusy = false) }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _state.update { it.copy(isStoreReady = false) }
                    }
                },
            )
        }.onFailure {
            _state.update { it.copy(isStoreReady = false, isBusy = false) }
        }
    }

    private fun queryCatalog(client: BillingClient) {
        val subsQuery =
            QueryProductDetailsParams.newBuilder()
                .setProductList(
                    listOf(
                        QueryProductDetailsParams.Product.newBuilder()
                            .setProductId(InkMatrixProducts.PRO_YEARLY)
                            .setProductType(BillingClient.ProductType.SUBS)
                            .build(),
                        QueryProductDetailsParams.Product.newBuilder()
                            .setProductId(InkMatrixProducts.PRO_MONTHLY)
                            .setProductType(BillingClient.ProductType.SUBS)
                            .build(),
                    ),
                )
                .build()

        val inappQuery =
            QueryProductDetailsParams.newBuilder()
                .setProductList(
                    listOf(
                        QueryProductDetailsParams.Product.newBuilder()
                            .setProductId(InkMatrixProducts.PRO_LIFETIME)
                            .setProductType(BillingClient.ProductType.INAPP)
                            .build(),
                    ),
                )
                .build()

        client.queryProductDetailsAsync(subsQuery) { billingResult, queryResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                queryResult.productDetailsList.forEach { pd ->
                    productDetailsCache[pd.productId] = pd
                }
                refreshOffersFromCache()
            }
        }
        client.queryProductDetailsAsync(inappQuery) { billingResult, queryResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                queryResult.productDetailsList.forEach { pd ->
                    productDetailsCache[pd.productId] = pd
                }
                refreshOffersFromCache()
            }
        }
    }

    private fun refreshOffersFromCache() {
        val yearlyPrice =
            productDetailsCache[InkMatrixProducts.PRO_YEARLY]
                ?.subscriptionOfferDetails
                ?.firstOrNull()
                ?.pricingPhases
                ?.pricingPhaseList
                ?.firstOrNull()
                ?.formattedPrice ?: "$39.99 / yr"
        val monthlyPrice =
            productDetailsCache[InkMatrixProducts.PRO_MONTHLY]
                ?.subscriptionOfferDetails
                ?.firstOrNull()
                ?.pricingPhases
                ?.pricingPhaseList
                ?.firstOrNull()
                ?.formattedPrice ?: "$5.99 / mo"
        val lifetimePrice =
            productDetailsCache[InkMatrixProducts.PRO_LIFETIME]
                ?.oneTimePurchaseOfferDetails
                ?.formattedPrice ?: "$64.99"

        _state.update {
            it.copy(
                offers =
                    listOf(
                        BillingPlanOffer(
                            productId = InkMatrixProducts.PRO_YEARLY,
                            isSubscription = true,
                            formattedPrice = yearlyPrice,
                            isBestValue = true,
                        ),
                        BillingPlanOffer(
                            productId = InkMatrixProducts.PRO_MONTHLY,
                            isSubscription = true,
                            formattedPrice = monthlyPrice,
                        ),
                        BillingPlanOffer(
                            productId = InkMatrixProducts.PRO_LIFETIME,
                            isSubscription = false,
                            formattedPrice = lifetimePrice,
                        ),
                    ),
            )
        }
    }

    private fun queryActivePurchases(
        client: BillingClient,
        explicitRestore: Boolean = false,
    ) {
        val subsParams =
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        val inappParams =
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build()

        client.queryPurchasesAsync(subsParams) { subRes, subPurchases ->
            client.queryPurchasesAsync(inappParams) { inappRes, inappPurchases ->
                val subsOk = subRes.responseCode == BillingClient.BillingResponseCode.OK
                val inappOk = inappRes.responseCode == BillingClient.BillingResponseCode.OK
                if (subsOk && inappOk) {
                    handlePurchaseList(subPurchases + inappPurchases, explicitRestore)
                } else {
                    _state.update {
                        it.copy(
                            isBusy = false,
                            statusMessage =
                                if (explicitRestore) {
                                    "Google Play unavailable (${inappRes.responseCode})."
                                } else {
                                    null
                                },
                        )
                    }
                }
            }
        }
    }

    private fun handlePurchaseList(
        purchases: List<Purchase>,
        explicitRestore: Boolean = false,
    ) {
        val knownIds =
            setOf(
                InkMatrixProducts.PRO_MONTHLY,
                InkMatrixProducts.PRO_YEARLY,
                InkMatrixProducts.PRO_LIFETIME,
            )
        val relevant = purchases.filter { p -> p.products.any { it in knownIds } }
        val purchased = relevant.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }
        val hasPending = relevant.any { it.purchaseState == Purchase.PurchaseState.PENDING }

        purchased.filter { !it.isAcknowledged }.forEach { unack ->
            val ackParams =
                AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(unack.purchaseToken)
                    .build()
            billingClient?.acknowledgePurchase(ackParams) { }
        }

        val activePro = purchased.isNotEmpty()
        scope.launch {
            preferencesRepository.setCachedBillingPro(activePro)
        }
        val statusMsg =
            when {
                hasPending -> "Purchase pending confirmation from Google Play."
                explicitRestore && activePro -> "Pro entitlement restored."
                explicitRestore && !activePro -> "No active InkMatrix Pro purchases found."
                else -> null
            }
        _state.update {
            it.copy(
                hasLivePurchase = activePro,
                hasPendingPurchase = hasPending,
                isBusy = false,
                statusMessage = statusMsg,
            )
        }
    }
}
