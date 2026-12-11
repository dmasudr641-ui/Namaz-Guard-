package com.example

import android.app.Application
import com.example.data.local.NamazDatabase
import com.example.data.prefs.PreferencesRepository
import com.example.service.PrayerAlarmScheduler
import com.example.service.SilentModeController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NamazGuardApp : Application() {

    lateinit var database: NamazDatabase
        private set
    lateinit var preferencesRepository: PreferencesRepository
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        database = NamazDatabase.getInstance(this)
        preferencesRepository = PreferencesRepository(this)
        SilentModeController.ensureNotificationChannel(this)
        appScope.launch {
            val prefs = preferencesRepository.getSnapshot()
            PrayerAlarmScheduler.rescheduleAll(this@NamazGuardApp, prefs)
        }
    }
}
