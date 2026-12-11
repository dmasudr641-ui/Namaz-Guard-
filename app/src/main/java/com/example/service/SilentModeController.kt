package com.example.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.prefs.PreferencesRepository
import kotlinx.coroutines.runBlocking

object SilentModeController {
    const val CHANNEL_ID = "namaz_prayer_protection"
    private const val NOTIFICATION_ID = 1001

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = nm.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = context.getString(R.string.notification_channel_desc)
                    setShowBadge(false)
                }
                nm.createNotificationChannel(channel)
            }
        }
    }

    fun activatePrayerSilentMode(
        context: Context,
        prefsRepo: PreferencesRepository,
        prayerName: String,
        vibrate: Boolean,
        endMillis: Long
    ) {
        ensureNotificationChannel(context)
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val previousMode = audioManager.ringerMode
        runBlocking {
            prefsRepo.saveSilentWindowState(
                inWindow = true,
                savedRingerMode = previousMode,
                endMillis = endMillis
            )
        }

        if (notificationManager.isNotificationPolicyAccessGranted) {
            try {
                if (vibrate) {
                    audioManager.ringerMode = AudioManager.RINGER_MODE_VIBRATE
                    notificationManager.setInterruptionFilter(
                        NotificationManager.INTERRUPTION_FILTER_PRIORITY
                    )
                } else {
                    audioManager.ringerMode = AudioManager.RINGER_MODE_SILENT
                    notificationManager.setInterruptionFilter(
                        NotificationManager.INTERRUPTION_FILTER_ALARMS
                    )
                }
            } catch (_: SecurityException) {
            }
        } else {
            try {
                audioManager.ringerMode = if (vibrate) {
                    AudioManager.RINGER_MODE_VIBRATE
                } else {
                    AudioManager.RINGER_MODE_SILENT
                }
            } catch (_: SecurityException) {
            }
        }

        showProtectionNotification(context, prayerName)
    }

    fun restorePreviousRingerMode(
        context: Context,
        prefsRepo: PreferencesRepository
    ) {
        val snapshot = runBlocking { prefsRepo.getSnapshot() }
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (notificationManager.isNotificationPolicyAccessGranted) {
            try {
                notificationManager.setInterruptionFilter(
                    NotificationManager.INTERRUPTION_FILTER_ALL
                )
            } catch (_: SecurityException) {
            }
        }

        val targetMode = if (snapshot.savedRingerMode in 0..2) {
            snapshot.savedRingerMode
        } else {
            AudioManager.RINGER_MODE_NORMAL
        }
        try {
            audioManager.ringerMode = targetMode
        } catch (_: SecurityException) {
        }

        runBlocking {
            prefsRepo.saveSilentWindowState(
                inWindow = false,
                savedRingerMode = -1,
                endMillis = 0L
            )
        }

        notificationManager.cancel(NOTIFICATION_ID)
    }

    private fun showProtectionNotification(context: Context, prayerName: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("$prayerName Protection Active")
            .setContentText("Non-trusted calls are blocked & silent mode is active for Salah.")
            .setOngoing(true)
            .setContentIntent(pi)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, notification)
    }
}
