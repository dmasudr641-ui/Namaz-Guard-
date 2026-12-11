package com.example.ui

import android.annotation.SuppressLint
import android.app.Application
import android.location.Geocoder
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.NamazGuardApp
import com.example.data.local.BlockedCallEntity
import com.example.data.local.TrustedContactEntity
import com.example.data.model.CityLocation
import com.example.data.model.PrayerScheduleItem
import com.example.data.model.PrayerTimeMode
import com.example.data.model.PrayerType
import com.example.data.model.RejectionDuration
import com.example.data.prefs.NamazPreferences
import com.example.domain.NextPrayerCountdown
import com.example.domain.PrayerTimeCalculator
import com.example.service.NamazCallScreeningService
import com.example.service.PermissionHelper
import com.example.service.PermissionStatusSnapshot
import com.example.service.PrayerAlarmScheduler
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppThemeVariation
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale

data class PrayerUiState(
    val schedule: List<PrayerScheduleItem> = emptyList(),
    val countdown: NextPrayerCountdown = NextPrayerCountdown(
        nextPrayer = PrayerType.FAJR,
        activeWindowPrayer = null,
        hours = 0,
        minutes = 42,
        seconds = 17,
        progressFraction = 0.68f
    )
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as NamazGuardApp
    private val prefsRepo = app.preferencesRepository
    private val trustedDao = app.database.trustedContactDao()
    private val blockedDao = app.database.blockedCallDao()

    private val tickerMillis = MutableStateFlow(System.currentTimeMillis())

    val preferences: StateFlow<NamazPreferences> = prefsRepo.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NamazPreferences())

    val prayerUiState: StateFlow<PrayerUiState> = combine(
        prefsRepo.preferencesFlow,
        tickerMillis
    ) { prefs, now ->
        val (items, countdown) = PrayerTimeCalculator.buildScheduleForToday(prefs, now)
        PrayerUiState(schedule = items, countdown = countdown)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PrayerUiState())

    val trustedContacts: StateFlow<List<TrustedContactEntity>> = trustedDao.getAllTrustedContacts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val blockedCalls: StateFlow<List<BlockedCallEntity>> = blockedDao.getAllBlockedCalls()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalBlockedCount: StateFlow<Int> = blockedDao.getTotalBlockedCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val startOfTodayMillis: Long
        get() = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    val todayBlockedCount: StateFlow<Int> = blockedDao.getBlockedCountSince(startOfTodayMillis)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _permissions = MutableStateFlow(PermissionHelper.snapshot(application))
    val permissions: StateFlow<PermissionStatusSnapshot> = _permissions

    private val _isUpdatingLocation = MutableStateFlow(false)
    val isUpdatingLocation: StateFlow<Boolean> = _isUpdatingLocation

    init {
        viewModelScope.launch {
            while (isActive) {
                tickerMillis.value = System.currentTimeMillis()
                delay(1000L)
            }
        }
    }

    fun refreshPermissions() {
        _permissions.value = PermissionHelper.snapshot(getApplication())
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            prefsRepo.setOnboardingCompleted(true)
            rescheduleAlarms()
        }
    }

    fun setThemeVariation(variation: AppThemeVariation) {
        viewModelScope.launch { prefsRepo.setThemeVariation(variation) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(language) }
    }

    fun setProtectionActive(active: Boolean) {
        viewModelScope.launch {
            prefsRepo.setProtectionActive(active)
            rescheduleAlarms()
        }
    }

    fun setPrayerEnabled(type: PrayerType, enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setPrayerEnabled(type, enabled)
            rescheduleAlarms()
        }
    }

    fun setPrayerTimeMode(mode: PrayerTimeMode) {
        viewModelScope.launch {
            prefsRepo.setPrayerTimeMode(mode)
            rescheduleAlarms()
        }
    }

    fun setManualPrayerTime(type: PrayerType, minutesFromMidnight: Int) {
        viewModelScope.launch {
            prefsRepo.setManualPrayerTime(type, minutesFromMidnight)
            rescheduleAlarms()
        }
    }

    fun selectCityLocation(city: CityLocation) {
        viewModelScope.launch {
            prefsRepo.setLocation(city.city, city.country, city.latitude, city.longitude)
            rescheduleAlarms()
        }
    }

    @SuppressLint("MissingPermission")
    fun fetchDeviceLocation(onResult: (Boolean, String) -> Unit) {
        val context = getApplication<NamazGuardApp>()
        if (!PermissionHelper.snapshot(context).locationGranted) {
            onResult(false, "Location permission not granted")
            return
        }
        _isUpdatingLocation.value = true
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
            .addOnSuccessListener { location ->
                viewModelScope.launch {
                    if (location != null) {
                        val (city, country) = reverseGeocode(
                            context,
                            location.latitude,
                            location.longitude
                        )
                        prefsRepo.setLocation(city, country, location.latitude, location.longitude)
                        rescheduleAlarms()
                        _isUpdatingLocation.value = false
                        onResult(true, "$city, $country")
                    } else {
                        _isUpdatingLocation.value = false
                        onResult(false, "Unable to detect GPS location; using saved city.")
                    }
                }
            }
            .addOnFailureListener {
                _isUpdatingLocation.value = false
                onResult(false, "Location unavailable; using saved city.")
            }
    }

    private suspend fun reverseGeocode(
        context: Application,
        lat: Double,
        lng: Double
    ): Pair<String, String> = withContext(Dispatchers.IO) {
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                var resultPair = "Current City" to "Detected"
                val lock = Object()
                var done = false
                geocoder.getFromLocation(lat, lng, 1) { addresses ->
                    val addr = addresses.firstOrNull()
                    if (addr != null) {
                        val city = addr.locality ?: addr.subAdminArea ?: addr.adminArea ?: "Current City"
                        val country = addr.countryName ?: ""
                        resultPair = city to country
                    }
                    synchronized(lock) {
                        done = true
                        lock.notifyAll()
                    }
                }
                synchronized(lock) {
                    if (!done) lock.wait(2500)
                }
                resultPair
            } else {
                @Suppress("DEPRECATION")
                val addr = geocoder.getFromLocation(lat, lng, 1)?.firstOrNull()
                val city = addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea ?: "Current City"
                val country = addr?.countryName ?: ""
                city to country
            }
        } catch (_: Exception) {
            "Current City" to "GPS"
        }
    }

    fun setSilentModeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setSilentModeEnabled(enabled)
            rescheduleAlarms()
        }
    }

    fun setVibrateDuringSilent(vibrate: Boolean) {
        viewModelScope.launch { prefsRepo.setVibrateDuringSilent(vibrate) }
    }

    fun setSilentPrePrayerMinutes(minutes: Int) {
        viewModelScope.launch {
            prefsRepo.setSilentPrePrayerMinutes(minutes)
            rescheduleAlarms()
        }
    }

    fun setRejectionDuration(duration: RejectionDuration) {
        viewModelScope.launch {
            prefsRepo.setRejectionDuration(duration)
            rescheduleAlarms()
        }
    }

    fun setBlockUnknownCalls(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setBlockUnknownCalls(enabled) }
    }

    fun setBlockPrivateNumbers(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setBlockPrivateNumbers(enabled) }
    }

    fun setAllowRepeatedCalls(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAllowRepeatedCalls(enabled) }
    }

    fun addTrustedContact(rawNumber: String, label: String = "Family", onDone: (Boolean, String) -> Unit) {
        val trimmed = rawNumber.trim()
        val normalized = NamazCallScreeningService.normalizePhoneNumber(trimmed)
        if (normalized.length < 4) {
            onDone(false, "Please enter a valid phone number.")
            return
        }
        viewModelScope.launch {
            val exists = trustedDao.countByNormalized(normalized) > 0
            if (exists) {
                onDone(false, "This number is already in Trusted Contacts.")
            } else {
                trustedDao.insertContact(
                    TrustedContactEntity(
                        phoneNumber = trimmed,
                        normalizedNumber = normalized,
                        label = label
                    )
                )
                onDone(true, "Added to Trusted Contacts")
            }
        }
    }

    fun removeTrustedContact(id: Long) {
        viewModelScope.launch { trustedDao.deleteContactById(id) }
    }

    fun clearBlockedHistory() {
        viewModelScope.launch { blockedDao.clearAll() }
    }

    private suspend fun rescheduleAlarms() {
        val snapshot = prefsRepo.getSnapshot()
        PrayerAlarmScheduler.rescheduleAll(getApplication(), snapshot)
    }
}
