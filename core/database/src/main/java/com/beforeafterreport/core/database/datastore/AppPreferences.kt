package com.beforeafterreport.core.database.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.appPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "before_after_prefs",
)

@Singleton
class AppPreferences @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val store = context.appPreferencesDataStore

    val freeReportsUsed: Flow<Int> = store.data.map { it[KEY_FREE_REPORTS] ?: 0 }
    val timestampWatermarkDefault: Flow<Boolean> = store.data.map { it[KEY_TIMESTAMP] ?: true }
    val gpsWatermarkDefault: Flow<Boolean> = store.data.map { it[KEY_GPS] ?: false }
    val cachedProEntitlement: Flow<Boolean> = store.data.map { it[KEY_PRO] ?: false }
    val templatesSeeded: Flow<Boolean> = store.data.map { it[KEY_SEEDED] ?: false }

    suspend fun incrementFreeReportsUsed() {
        store.edit { prefs ->
            val current = prefs[KEY_FREE_REPORTS] ?: 0
            prefs[KEY_FREE_REPORTS] = current + 1
        }
    }

    suspend fun setTimestampWatermarkDefault(enabled: Boolean) {
        store.edit { it[KEY_TIMESTAMP] = enabled }
    }

    suspend fun setGpsWatermarkDefault(enabled: Boolean) {
        store.edit { it[KEY_GPS] = enabled }
    }

    suspend fun setCachedProEntitlement(isPro: Boolean) {
        store.edit { it[KEY_PRO] = isPro }
    }

    suspend fun setTemplatesSeeded(seeded: Boolean) {
        store.edit { it[KEY_SEEDED] = seeded }
    }

    companion object {
        private val KEY_FREE_REPORTS = intPreferencesKey("free_reports_used")
        private val KEY_TIMESTAMP = booleanPreferencesKey("watermark_timestamp_default")
        private val KEY_GPS = booleanPreferencesKey("watermark_gps_default")
        private val KEY_PRO = booleanPreferencesKey("cached_pro_entitlement")
        private val KEY_SEEDED = booleanPreferencesKey("templates_seeded")
    }
}
