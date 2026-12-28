package com.northfield.inkmatrix.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

data class ShopPreferences(
    val dynamicColorEnabled: Boolean = false,
    val shopHourlyRateCents: Long = 4800L,
    val defaultSetupFeeCents: Long = 2500L,
    val proPreviewEnabled: Boolean = false,
    val cachedBillingPro: Boolean = false,
    val activeDraftJson: String? = null,
    val lastSyncLabel: String = "",
)

class PreferencesRepository(context: Context) {
    private val dataStore: DataStore<Preferences> = getOrCreateStore(context.applicationContext)

    private val dynamicColorKey = booleanPreferencesKey("dynamic_color_enabled")
    private val hourlyRateKey = longPreferencesKey("shop_hourly_rate_cents")
    private val setupFeeKey = longPreferencesKey("default_setup_fee_cents")
    private val proPreviewKey = booleanPreferencesKey("pro_preview_enabled")
    private val cachedBillingProKey = booleanPreferencesKey("cached_billing_pro")
    private val activeDraftKey = stringPreferencesKey("active_draft_json")
    private val lastSyncKey = stringPreferencesKey("last_sync_label")

    val preferencesFlow: Flow<ShopPreferences> =
        dataStore.data
            .map { prefs ->
                ShopPreferences(
                    dynamicColorEnabled = prefs[dynamicColorKey] ?: false,
                    shopHourlyRateCents = prefs[hourlyRateKey] ?: 4800L,
                    defaultSetupFeeCents = prefs[setupFeeKey] ?: 2500L,
                    proPreviewEnabled = prefs[proPreviewKey] ?: false,
                    cachedBillingPro = prefs[cachedBillingProKey] ?: false,
                    activeDraftJson = prefs[activeDraftKey],
                    lastSyncLabel = prefs[lastSyncKey] ?: "",
                )
            }
            .flowOn(Dispatchers.IO)

    suspend fun getSnapshot(): ShopPreferences =
        withContext(Dispatchers.IO) {
            preferencesFlow.first()
        }

    suspend fun setDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[dynamicColorKey] = enabled }
        }
    }

    suspend fun setShopHourlyRateCents(cents: Long) {
        withContext(Dispatchers.IO) {
            dataStore.edit {
                it[hourlyRateKey] = cents.coerceIn(1500L, 25000L)
            }
        }
    }

    suspend fun setProPreviewEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[proPreviewKey] = enabled }
        }
    }

    suspend fun setCachedBillingPro(active: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[cachedBillingProKey] = active }
        }
    }

    suspend fun saveActiveDraftJson(json: String) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[activeDraftKey] = json }
        }
    }

    suspend fun setLastSyncLabel(label: String) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[lastSyncKey] = label }
        }
    }

    companion object {
        private val stores = ConcurrentHashMap<String, DataStore<Preferences>>()

        private fun getOrCreateStore(appContext: Context): DataStore<Preferences> {
            val file = appContext.preferencesDataStoreFile("ink_matrix_prefs")
            return stores.getOrPut(file.absolutePath) {
                PreferenceDataStoreFactory.create(
                    produceFile = { file },
                )
            }
        }
    }
}
