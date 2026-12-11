package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.PrayerTimeMode
import com.example.data.model.PrayerType
import com.example.data.model.RejectionDuration
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppThemeVariation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "namazguard_prefs")

data class NamazPreferences(
    val onboardingCompleted: Boolean = false,
    val themeVariation: AppThemeVariation = AppThemeVariation.DEFAULT_GREEN,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val prayerTimeMode: PrayerTimeMode = PrayerTimeMode.AUTOMATIC,
    val cityName: String = "Dhaka",
    val countryName: String = "Bangladesh",
    val latitude: Double = 23.8103,
    val longitude: Double = 90.4125,
    val protectionActive: Boolean = true,
    val silentModeEnabled: Boolean = true,
    val vibrateDuringSilent: Boolean = true,
    val silentPrePrayerMinutes: Int = 2,
    val rejectionDuration: RejectionDuration = RejectionDuration.M30,
    val blockUnknownCalls: Boolean = true,
    val blockPrivateNumbers: Boolean = true,
    val allowRepeatedCalls: Boolean = false,
    val fajrEnabled: Boolean = true,
    val dhuhrEnabled: Boolean = true,
    val asrEnabled: Boolean = true,
    val maghribEnabled: Boolean = true,
    val ishaEnabled: Boolean = true,
    val manualFajrMinutes: Int = 5 * 60 + 12,
    val manualDhuhrMinutes: Int = 12 * 60 + 45,
    val manualAsrMinutes: Int = 16 * 60 + 30,
    val manualMaghribMinutes: Int = 18 * 60 + 12,
    val manualIshaMinutes: Int = 19 * 60 + 32,
    val savedRingerMode: Int = -1,
    val inPrayerSilentWindow: Boolean = false,
    val activeWindowEndMillis: Long = 0L
) {
    fun isPrayerEnabled(type: PrayerType): Boolean = when (type) {
        PrayerType.FAJR -> fajrEnabled
        PrayerType.DHUHR -> dhuhrEnabled
        PrayerType.ASR -> asrEnabled
        PrayerType.MAGHRIB -> maghribEnabled
        PrayerType.ISHA -> ishaEnabled
    }

    fun manualMinutes(type: PrayerType): Int = when (type) {
        PrayerType.FAJR -> manualFajrMinutes
        PrayerType.DHUHR -> manualDhuhrMinutes
        PrayerType.ASR -> manualAsrMinutes
        PrayerType.MAGHRIB -> manualMaghribMinutes
        PrayerType.ISHA -> manualIshaMinutes
    }
}

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val THEME_VARIATION = stringPreferencesKey("theme_variation")
        val LANGUAGE = stringPreferencesKey("language")
        val PRAYER_TIME_MODE = stringPreferencesKey("prayer_time_mode")
        val CITY_NAME = stringPreferencesKey("city_name")
        val COUNTRY_NAME = stringPreferencesKey("country_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val PROTECTION_ACTIVE = booleanPreferencesKey("protection_active")
        val SILENT_MODE_ENABLED = booleanPreferencesKey("silent_mode_enabled")
        val VIBRATE_DURING_SILENT = booleanPreferencesKey("vibrate_during_silent")
        val SILENT_PRE_PRAYER_MIN = intPreferencesKey("silent_pre_prayer_min")
        val REJECTION_DURATION = stringPreferencesKey("rejection_duration")
        val BLOCK_UNKNOWN_CALLS = booleanPreferencesKey("block_unknown_calls")
        val BLOCK_PRIVATE_NUMBERS = booleanPreferencesKey("block_private_numbers")
        val ALLOW_REPEATED_CALLS = booleanPreferencesKey("allow_repeated_calls")
        val FAJR_ENABLED = booleanPreferencesKey("fajr_enabled")
        val DHUHR_ENABLED = booleanPreferencesKey("dhuhr_enabled")
        val ASR_ENABLED = booleanPreferencesKey("asr_enabled")
        val MAGHRIB_ENABLED = booleanPreferencesKey("maghrib_enabled")
        val ISHA_ENABLED = booleanPreferencesKey("isha_enabled")
        val MANUAL_FAJR = intPreferencesKey("manual_fajr")
        val MANUAL_DHUHR = intPreferencesKey("manual_dhuhr")
        val MANUAL_ASR = intPreferencesKey("manual_asr")
        val MANUAL_MAGHRIB = intPreferencesKey("manual_maghrib")
        val MANUAL_ISHA = intPreferencesKey("manual_isha")
        val SAVED_RINGER_MODE = intPreferencesKey("saved_ringer_mode")
        val IN_PRAYER_SILENT_WINDOW = booleanPreferencesKey("in_prayer_silent_window")
        val ACTIVE_WINDOW_END_MILLIS = longPreferencesKey("active_window_end_millis")
    }

    val preferencesFlow: Flow<NamazPreferences> = context.dataStore.data.map { prefs ->
        NamazPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            themeVariation = AppThemeVariation.entries.firstOrNull {
                it.id == prefs[Keys.THEME_VARIATION]
            } ?: AppThemeVariation.DEFAULT_GREEN,
            language = AppLanguage.entries.firstOrNull {
                it.code == prefs[Keys.LANGUAGE]
            } ?: AppLanguage.ENGLISH,
            prayerTimeMode = PrayerTimeMode.entries.firstOrNull {
                it.id == prefs[Keys.PRAYER_TIME_MODE]
            } ?: PrayerTimeMode.AUTOMATIC,
            cityName = prefs[Keys.CITY_NAME] ?: "Dhaka",
            countryName = prefs[Keys.COUNTRY_NAME] ?: "Bangladesh",
            latitude = prefs[Keys.LATITUDE] ?: 23.8103,
            longitude = prefs[Keys.LONGITUDE] ?: 90.4125,
            protectionActive = prefs[Keys.PROTECTION_ACTIVE] ?: true,
            silentModeEnabled = prefs[Keys.SILENT_MODE_ENABLED] ?: true,
            vibrateDuringSilent = prefs[Keys.VIBRATE_DURING_SILENT] ?: true,
            silentPrePrayerMinutes = prefs[Keys.SILENT_PRE_PRAYER_MIN] ?: 2,
            rejectionDuration = RejectionDuration.entries.firstOrNull {
                it.id == prefs[Keys.REJECTION_DURATION]
            } ?: RejectionDuration.M30,
            blockUnknownCalls = prefs[Keys.BLOCK_UNKNOWN_CALLS] ?: true,
            blockPrivateNumbers = prefs[Keys.BLOCK_PRIVATE_NUMBERS] ?: true,
            allowRepeatedCalls = prefs[Keys.ALLOW_REPEATED_CALLS] ?: false,
            fajrEnabled = prefs[Keys.FAJR_ENABLED] ?: true,
            dhuhrEnabled = prefs[Keys.DHUHR_ENABLED] ?: true,
            asrEnabled = prefs[Keys.ASR_ENABLED] ?: true,
            maghribEnabled = prefs[Keys.MAGHRIB_ENABLED] ?: true,
            ishaEnabled = prefs[Keys.ISHA_ENABLED] ?: true,
            manualFajrMinutes = prefs[Keys.MANUAL_FAJR] ?: (5 * 60 + 12),
            manualDhuhrMinutes = prefs[Keys.MANUAL_DHUHR] ?: (12 * 60 + 45),
            manualAsrMinutes = prefs[Keys.MANUAL_ASR] ?: (16 * 60 + 30),
            manualMaghribMinutes = prefs[Keys.MANUAL_MAGHRIB] ?: (18 * 60 + 12),
            manualIshaMinutes = prefs[Keys.MANUAL_ISHA] ?: (19 * 60 + 32),
            savedRingerMode = prefs[Keys.SAVED_RINGER_MODE] ?: -1,
            inPrayerSilentWindow = prefs[Keys.IN_PRAYER_SILENT_WINDOW] ?: false,
            activeWindowEndMillis = prefs[Keys.ACTIVE_WINDOW_END_MILLIS] ?: 0L
        )
    }

    suspend fun getSnapshot(): NamazPreferences = preferencesFlow.first()

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setThemeVariation(variation: AppThemeVariation) {
        context.dataStore.edit { it[Keys.THEME_VARIATION] = variation.id }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setPrayerTimeMode(mode: PrayerTimeMode) {
        context.dataStore.edit { it[Keys.PRAYER_TIME_MODE] = mode.id }
    }

    suspend fun setLocation(city: String, country: String, latitude: Double, longitude: Double) {
        context.dataStore.edit {
            it[Keys.CITY_NAME] = city
            it[Keys.COUNTRY_NAME] = country
            it[Keys.LATITUDE] = latitude
            it[Keys.LONGITUDE] = longitude
        }
    }

    suspend fun setProtectionActive(active: Boolean) {
        context.dataStore.edit { it[Keys.PROTECTION_ACTIVE] = active }
    }

    suspend fun setSilentModeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SILENT_MODE_ENABLED] = enabled }
    }

    suspend fun setVibrateDuringSilent(vibrate: Boolean) {
        context.dataStore.edit { it[Keys.VIBRATE_DURING_SILENT] = vibrate }
    }

    suspend fun setSilentPrePrayerMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.SILENT_PRE_PRAYER_MIN] = minutes }
    }

    suspend fun setRejectionDuration(duration: RejectionDuration) {
        context.dataStore.edit { it[Keys.REJECTION_DURATION] = duration.id }
    }

    suspend fun setBlockUnknownCalls(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BLOCK_UNKNOWN_CALLS] = enabled }
    }

    suspend fun setBlockPrivateNumbers(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BLOCK_PRIVATE_NUMBERS] = enabled }
    }

    suspend fun setAllowRepeatedCalls(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ALLOW_REPEATED_CALLS] = enabled }
    }

    suspend fun setPrayerEnabled(type: PrayerType, enabled: Boolean) {
        context.dataStore.edit {
            when (type) {
                PrayerType.FAJR -> it[Keys.FAJR_ENABLED] = enabled
                PrayerType.DHUHR -> it[Keys.DHUHR_ENABLED] = enabled
                PrayerType.ASR -> it[Keys.ASR_ENABLED] = enabled
                PrayerType.MAGHRIB -> it[Keys.MAGHRIB_ENABLED] = enabled
                PrayerType.ISHA -> it[Keys.ISHA_ENABLED] = enabled
            }
        }
    }

    suspend fun setManualPrayerTime(type: PrayerType, minutesFromMidnight: Int) {
        context.dataStore.edit {
            when (type) {
                PrayerType.FAJR -> it[Keys.MANUAL_FAJR] = minutesFromMidnight
                PrayerType.DHUHR -> it[Keys.MANUAL_DHUHR] = minutesFromMidnight
                PrayerType.ASR -> it[Keys.MANUAL_ASR] = minutesFromMidnight
                PrayerType.MAGHRIB -> it[Keys.MANUAL_MAGHRIB] = minutesFromMidnight
                PrayerType.ISHA -> it[Keys.MANUAL_ISHA] = minutesFromMidnight
            }
        }
    }

    suspend fun saveSilentWindowState(
        inWindow: Boolean,
        savedRingerMode: Int,
        endMillis: Long
    ) {
        context.dataStore.edit {
            it[Keys.IN_PRAYER_SILENT_WINDOW] = inWindow
            it[Keys.SAVED_RINGER_MODE] = savedRingerMode
            it[Keys.ACTIVE_WINDOW_END_MILLIS] = endMillis
        }
    }
}
