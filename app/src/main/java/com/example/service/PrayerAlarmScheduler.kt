package com.example.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.model.PrayerTimeMode
import com.example.data.model.PrayerType
import com.example.data.prefs.NamazPreferences
import com.example.data.prefs.PreferencesRepository
import com.example.domain.PrayerTimeCalculator
import kotlinx.coroutines.runBlocking
import java.util.Calendar

object PrayerAlarmScheduler {
    const val ACTION_PRAYER_START = "com.example.ACTION_PRAYER_START"
    const val ACTION_PRAYER_END = "com.example.ACTION_PRAYER_END"
    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_END_MILLIS = "extra_end_millis"

    fun rescheduleAll(context: Context, prefs: NamazPreferences) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Cancel existing alarms first
        PrayerType.entries.forEachIndexed { idx, _ ->
            cancelAlarm(context, alarmManager, idx * 2)
            cancelAlarm(context, alarmManager, idx * 2 + 1)
        }

        if (!prefs.protectionActive) return

        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance()
        val minutesMap = if (prefs.prayerTimeMode == PrayerTimeMode.AUTOMATIC) {
            PrayerTimeCalculator.calculateAutomaticMinutes(cal, prefs.latitude, prefs.longitude)
        } else {
            PrayerType.entries.associateWith { prefs.manualMinutes(it) }
        }

        val durationMillis = prefs.rejectionDuration.minutes * 60_000L
        val preMillis = prefs.silentPrePrayerMinutes * 60_000L

        PrayerType.entries.forEachIndexed { idx, type ->
            if (!prefs.isPrayerEnabled(type)) return@forEachIndexed
            val mins = minutesMap[type] ?: return@forEachIndexed

            val prayerCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, mins / 60)
                set(Calendar.MINUTE, mins % 60)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            var startMillis = prayerCal.timeInMillis - preMillis
            var endMillis = prayerCal.timeInMillis + durationMillis

            if (endMillis <= now) {
                prayerCal.add(Calendar.DAY_OF_YEAR, 1)
                startMillis = prayerCal.timeInMillis - preMillis
                endMillis = prayerCal.timeInMillis + durationMillis
            }

            if (startMillis > now) {
                scheduleAlarm(
                    context = context,
                    alarmManager = alarmManager,
                    requestCode = idx * 2,
                    triggerAtMillis = startMillis,
                    action = ACTION_PRAYER_START,
                    prayerName = type.defaultTitle,
                    endMillis = endMillis
                )
            }

            scheduleAlarm(
                context = context,
                alarmManager = alarmManager,
                requestCode = idx * 2 + 1,
                triggerAtMillis = endMillis,
                action = ACTION_PRAYER_END,
                prayerName = type.defaultTitle,
                endMillis = endMillis
            )
        }
    }

    private fun scheduleAlarm(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        triggerAtMillis: Long,
        action: String,
        prayerName: String,
        endMillis: Long
    ) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            this.action = action
            putExtra(EXTRA_PRAYER_NAME, prayerName)
            putExtra(EXTRA_END_MILLIS, endMillis)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        try {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pi
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pi
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pi
            )
        }
    }

    private fun cancelAlarm(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int
    ) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
        }
    }
}

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefsRepo = PreferencesRepository(context)
        val snapshot = runBlocking { prefsRepo.getSnapshot() }
        val prayerName = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME) ?: "Salah"
        val endMillis = intent.getLongExtra(PrayerAlarmScheduler.EXTRA_END_MILLIS, 0L)

        when (intent.action) {
            PrayerAlarmScheduler.ACTION_PRAYER_START -> {
                if (snapshot.protectionActive && snapshot.silentModeEnabled) {
                    SilentModeController.activatePrayerSilentMode(
                        context = context,
                        prefsRepo = prefsRepo,
                        prayerName = prayerName,
                        vibrate = snapshot.vibrateDuringSilent,
                        endMillis = endMillis
                    )
                }
            }
            PrayerAlarmScheduler.ACTION_PRAYER_END -> {
                SilentModeController.restorePreviousRingerMode(context, prefsRepo)
                PrayerAlarmScheduler.rescheduleAll(context, snapshot)
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefsRepo = PreferencesRepository(context)
        val snapshot = runBlocking { prefsRepo.getSnapshot() }
        PrayerAlarmScheduler.rescheduleAll(context, snapshot)
    }
}
