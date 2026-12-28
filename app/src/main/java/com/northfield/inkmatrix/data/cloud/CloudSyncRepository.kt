package com.northfield.inkmatrix.data.cloud

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.inkmatrix.BuildConfig
import com.northfield.inkmatrix.data.local.PreferencesRepository
import com.northfield.inkmatrix.data.local.QuoteCatalogRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CloudSyncState(
    val isFirebaseConfigured: Boolean = false,
    val signedInEmail: String? = null,
    val signedInUid: String? = null,
    val isSyncing: Boolean = false,
    val statusMessage: String? = null,
    val lastSyncLabel: String = "",
)

class CloudSyncRepository(
    context: Context,
    private val catalogRepository: QuoteCatalogRepository,
    private val preferencesRepository: PreferencesRepository,
) {
    private val appContext = context.applicationContext
    private val _state = MutableStateFlow(CloudSyncState())
    val state: StateFlow<CloudSyncState> = _state.asStateFlow()

    fun refreshAuthSnapshot() {
        val app = FirebaseApp.getApps(appContext).firstOrNull()
        if (app == null) {
            _state.update {
                it.copy(
                    isFirebaseConfigured = false,
                    signedInEmail = null,
                    signedInUid = null,
                )
            }
            return
        }
        val auth =
            FirebaseAuth.getInstance(app).apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        val user = auth.currentUser
        _state.update {
            it.copy(
                isFirebaseConfigured = true,
                signedInEmail = user?.email,
                signedInUid = user?.uid,
            )
        }
    }

    suspend fun signInWithGoogle(activity: Activity) {
        val app = FirebaseApp.getApps(appContext).firstOrNull()
        if (app == null) {
            _state.update {
                it.copy(statusMessage = "Cloud sync unavailable in unsigned CI build.")
            }
            return
        }
        val webClientResId =
            appContext.resources.getIdentifier(
                "default_web_client_id",
                "string",
                appContext.packageName,
            )
        val webClientId = if (webClientResId != 0) appContext.getString(webClientResId) else ""
        if (webClientId.isBlank()) {
            _state.update {
                it.copy(statusMessage = "OAuth Web Client ID not configured for this build.")
            }
            return
        }

        _state.update { it.copy(isSyncing = true, statusMessage = null) }
        runCatching {
            val credentialManager = CredentialManager.create(activity)
            val googleIdOption =
                GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(webClientId)
                    .build()
            val request =
                GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()
            val result = credentialManager.getCredential(activity, request)
            val cred = result.credential
            require(
                cred is CustomCredential &&
                    cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL,
            ) { "Unexpected credential type" }
            val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
            val auth =
                FirebaseAuth.getInstance(app).apply {
                    setTenantId(BuildConfig.FIREBASE_TENANT_ID)
                }
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            auth.signInWithCredential(firebaseCred).await()
            refreshAuthSnapshot()
        }.onSuccess {
            syncQuotesNow()
        }.onFailure { err ->
            _state.update {
                it.copy(
                    isSyncing = false,
                    statusMessage = err.localizedMessage ?: "Google Sign-In failed.",
                )
            }
        }
    }

    suspend fun syncQuotesNow() {
        val app = FirebaseApp.getApps(appContext).firstOrNull()
        if (app == null) {
            _state.update {
                it.copy(statusMessage = "Firebase unprovisioned; keeping local Room backup.")
            }
            return
        }
        val auth =
            FirebaseAuth.getInstance(app).apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            _state.update {
                it.copy(statusMessage = "Sign in with Google first to sync quotes to cloud.")
            }
            return
        }

        _state.update { it.copy(isSyncing = true, statusMessage = null) }
        withContext(Dispatchers.IO) {
            runCatching {
                val db = FirebaseFirestore.getInstance(app, BuildConfig.FIRESTORE_DATABASE_ID)
                val quotes = catalogRepository.getAllQuoteInputs()
                quotes.forEach { (entity, _) ->
                    val docRef =
                        db.collection("users")
                            .document(uid)
                            .collection("records")
                            .document("print_quotes")
                            .collection("items")
                            .document(entity.id)
                    val docPayload =
                        mapOf(
                            "id" to entity.id,
                            "jobTitle" to entity.jobTitle,
                            "clientName" to entity.clientName,
                            "garmentBlankName" to entity.garmentBlankName,
                            "decorationProcess" to entity.decorationProcess,
                            "totalPieces" to entity.totalPieces,
                            "unitPriceCents" to entity.unitPriceCents,
                            "quoteTotalCents" to entity.quoteTotalCents,
                            "payloadJson" to entity.payloadJson,
                            "updatedAtEpochMs" to entity.updatedAtEpochMs,
                        )
                    docRef.set(docPayload, SetOptions.merge()).await()
                }
                val stamp = SimpleDateFormat("MMM d, HH:mm", Locale.US).format(Date())
                preferencesRepository.setLastSyncLabel(stamp)
                _state.update {
                    it.copy(
                        isSyncing = false,
                        lastSyncLabel = stamp,
                        statusMessage = "Synced ${quotes.size} quote(s) to ${BuildConfig.FIRESTORE_DATABASE_ID}.",
                    )
                }
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isSyncing = false,
                        statusMessage = err.localizedMessage ?: "Cloud sync paused offline.",
                    )
                }
            }
        }
    }

    fun signOut() {
        val app = FirebaseApp.getApps(appContext).firstOrNull() ?: return
        FirebaseAuth.getInstance(app).apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            signOut()
        }
        _state.update {
            it.copy(
                signedInEmail = null,
                signedInUid = null,
                statusMessage = "Signed out of cloud sync.",
            )
        }
    }
}
