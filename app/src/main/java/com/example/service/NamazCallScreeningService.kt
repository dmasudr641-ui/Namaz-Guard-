package com.example.service

import android.telecom.Call
import android.telecom.CallScreeningService
import android.telecom.TelecomManager
import com.example.data.local.BlockedCallEntity
import com.example.data.local.NamazDatabase
import com.example.data.prefs.PreferencesRepository
import com.example.domain.PrayerTimeCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class NamazCallScreeningService : CallScreeningService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onScreenCall(callDetails: Call.Details) {
        if (callDetails.callDirection != Call.Details.DIRECTION_INCOMING) {
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }

        serviceScope.launch {
            val prefsRepo = PreferencesRepository(applicationContext)
            val db = NamazDatabase.getInstance(applicationContext)
            val prefs = prefsRepo.getSnapshot()

            val now = System.currentTimeMillis()
            val activePrayer = PrayerTimeCalculator.isCurrentlyInProtectedPrayerWindow(prefs, now)
            val inManualWindow = prefs.activeWindowEndMillis > now

            if (!prefs.protectionActive || (activePrayer == null && !inManualWindow)) {
                respondToCall(callDetails, CallResponse.Builder().build())
                return@launch
            }

            val rawNumber = callDetails.handle?.schemeSpecificPart?.trim().orEmpty()
            val isPrivateNumber = rawNumber.isEmpty() ||
                callDetails.handlePresentation != TelecomManager.PRESENTATION_ALLOWED

            val normalizedIncoming = normalizePhoneNumber(rawNumber)
            val trustedContacts = db.trustedContactDao().getAllTrustedContactsSync()
            val isTrusted = normalizedIncoming.isNotEmpty() && trustedContacts.any { contact ->
                val stored = contact.normalizedNumber
                stored == normalizedIncoming ||
                    (stored.length >= 7 && normalizedIncoming.endsWith(stored.takeLast(7))) ||
                    (normalizedIncoming.length >= 7 && stored.endsWith(normalizedIncoming.takeLast(7)))
            }

            if (isTrusted) {
                respondToCall(callDetails, CallResponse.Builder().build())
                return@launch
            }

            if (prefs.allowRepeatedCalls && rawNumber.isNotEmpty()) {
                val threeMinutesAgo = now - 3 * 60_000L
                val recentCount = db.blockedCallDao().countRecentCallsFromNumber(rawNumber, threeMinutesAgo)
                if (recentCount > 0) {
                    respondToCall(callDetails, CallResponse.Builder().build())
                    return@launch
                }
            }

            val shouldBlock = when {
                isPrivateNumber -> prefs.blockPrivateNumbers
                else -> prefs.blockUnknownCalls
            }

            if (shouldBlock) {
                val prayerLabel = activePrayer?.defaultTitle ?: "Salah"
                val reason = if (isPrivateNumber) "Private Number" else "During $prayerLabel"
                db.blockedCallDao().insertBlockedCall(
                    BlockedCallEntity(
                        phoneNumber = if (isPrivateNumber) "Private Number" else rawNumber,
                        callerName = null,
                        prayerName = prayerLabel,
                        reason = reason,
                        timestamp = now
                    )
                )

                val response = CallResponse.Builder()
                    .setDisallowCall(true)
                    .setRejectCall(true)
                    .setSkipCallLog(false)
                    .setSkipNotification(false)
                    .build()
                respondToCall(callDetails, response)
            } else {
                respondToCall(callDetails, CallResponse.Builder().build())
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        fun normalizePhoneNumber(raw: String): String {
            return raw.filter { it.isDigit() }
        }
    }
}
