package com.northfield.inkmatrix.data.billing

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class BillingStateTest {
    @Test
    fun billingUiStateGrantsProOnlyOnLivePurchaseOrPreviewNotPendingAlone() {
        val free = BillingUiState(hasLivePurchase = false, isProPreview = false, hasPendingPurchase = true)
        assertThat(free.isProActive).isFalse()

        val preview = BillingUiState(hasLivePurchase = false, isProPreview = true)
        assertThat(preview.isProActive).isTrue()

        val live = BillingUiState(hasLivePurchase = true, isProPreview = false)
        assertThat(live.isProActive).isTrue()
    }

    @Test
    fun fallbackOffersContainAllThreeRequiredProductIds() {
        val ids = defaultFallbackOffers().map { it.productId }
        assertThat(ids).containsExactly(
            InkMatrixProducts.PRO_YEARLY,
            InkMatrixProducts.PRO_MONTHLY,
            InkMatrixProducts.PRO_LIFETIME,
        )
    }
}
