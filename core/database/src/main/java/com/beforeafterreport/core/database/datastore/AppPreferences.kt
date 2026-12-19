package com.beforeafterreport.core.database.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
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
    val onboardingComplete: Flow<Boolean> = store.data.map { it[KEY_ONBOARDING] ?: false }
    val languageTag: Flow<String> = store.data.map { it[KEY_LANGUAGE] ?: "en" }
    val themeMode: Flow<String> = store.data.map { it[KEY_THEME] ?: "system" }
    val paperSize: Flow<String> = store.data.map { it[KEY_PAPER] ?: "A4" }
    val hideSamples: Flow<Boolean> = store.data.map { it[KEY_HIDE_SAMPLES] ?: false }
    val defaultTrade: Flow<String> = store.data.map { it[KEY_TRADE] ?: "" }
    val activityJson: Flow<String> = store.data.map { it[KEY_ACTIVITY] ?: "{}" }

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

    suspend fun setOnboardingComplete(complete: Boolean) {
        store.edit { it[KEY_ONBOARDING] = complete }
    }

    suspend fun setLanguageTag(tag: String) {
        store.edit { it[KEY_LANGUAGE] = tag }
    }

    suspend fun setThemeMode(mode: String) {
        store.edit { it[KEY_THEME] = mode }
    }

    suspend fun setPaperSize(size: String) {
        store.edit { it[KEY_PAPER] = size }
    }

    suspend fun setHideSamples(hide: Boolean) {
        store.edit { it[KEY_HIDE_SAMPLES] = hide }
    }

    suspend fun setDefaultTrade(trade: String) {
        store.edit { it[KEY_TRADE] = trade }
    }

    suspend fun setActivityJson(json: String) {
        store.edit { it[KEY_ACTIVITY] = json }
    }

    companion object {
        private val KEY_FREE_REPORTS = intPreferencesKey("free_reports_used")
        private val KEY_TIMESTAMP = booleanPreferencesKey("watermark_timestamp_default")
        private val KEY_GPS = booleanPreferencesKey("watermark_gps_default")
        private val KEY_PRO = booleanPreferencesKey("cached_pro_entitlement")
        private val KEY_SEEDED = booleanPreferencesKey("templates_seeded")
        private val KEY_ONBOARDING = booleanPreferencesKey("onboarding_complete")
        private val KEY_LANGUAGE = stringPreferencesKey("language_tag")
        private val KEY_THEME = stringPreferencesKey("theme_mode")
        private val KEY_PAPER = stringPreferencesKey("paper_size")
        private val KEY_HIDE_SAMPLES = booleanPreferencesKey("hide_samples")
        private val KEY_TRADE = stringPreferencesKey("default_trade")
        private val KEY_ACTIVITY = stringPreferencesKey("activity_json")
    }
}
