package com.example

import com.example.data.model.PrayerTimeMode
import com.example.data.model.PrayerType
import com.example.data.model.RejectionDuration
import com.example.data.prefs.NamazPreferences
import com.example.domain.PrayerTimeCalculator
import com.example.service.NamazCallScreeningService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class PrayerEngineTest {

    @Test
    fun automaticPrayerTimesAreStrictlyOrderedForDhaka() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.MARCH, 15, 10, 0, 0)
        }
        val times = PrayerTimeCalculator.calculateAutomaticMinutes(cal, 23.8103, 90.4125)
        val fajr = times[PrayerType.FAJR]!!
        val dhuhr = times[PrayerType.DHUHR]!!
        val asr = times[PrayerType.ASR]!!
        val maghrib = times[PrayerType.MAGHRIB]!!
        val isha = times[PrayerType.ISHA]!!

        assertTrue("Fajr < Dhuhr", fajr < dhuhr)
        assertTrue("Dhuhr < Asr", dhuhr < asr)
        assertTrue("Asr < Maghrib", asr < maghrib)
        assertTrue("Maghrib < Isha", maghrib < isha)
    }

    @Test
    fun manualPrayerWindowDetectsActivePrayer() {
        val prefs = NamazPreferences(
            prayerTimeMode = PrayerTimeMode.MANUAL,
            manualFajrMinutes = 5 * 60 + 12,
            manualDhuhrMinutes = 12 * 60 + 45,
            rejectionDuration = RejectionDuration.M30,
            silentPrePrayerMinutes = 2,
            fajrEnabled = true,
            dhuhrEnabled = true
        )

        val duringFajrCal = Calendar.getInstance().apply {
            set(2026, Calendar.MARCH, 15, 5, 20, 0)
        }
        val active = PrayerTimeCalculator.isCurrentlyInProtectedPrayerWindow(
            prefs,
            duringFajrCal.timeInMillis
        )
        assertEquals(PrayerType.FAJR, active)

        val outsideCal = Calendar.getInstance().apply {
            set(2026, Calendar.MARCH, 15, 9, 0, 0)
        }
        val inactive = PrayerTimeCalculator.isCurrentlyInProtectedPrayerWindow(
            prefs,
            outsideCal.timeInMillis
        )
        assertNull(inactive)
    }

    @Test
    fun countdownComputesRemainingTimeAndFormat() {
        val prefs = NamazPreferences(
            prayerTimeMode = PrayerTimeMode.MANUAL,
            manualFajrMinutes = 5 * 60 + 12,
            manualDhuhrMinutes = 12 * 60 + 45
        )
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.MARCH, 15, 4, 29, 43)
        }
        val (schedule, countdown) = PrayerTimeCalculator.buildScheduleForToday(prefs, cal.timeInMillis)
        assertEquals(5, schedule.size)
        assertEquals(PrayerType.FAJR, countdown.nextPrayer)
        assertEquals("00:42:17", countdown.formattedTimer)
        assertNotNull(schedule.firstOrNull { it.isCurrentOrNext })
    }

    @Test
    fun phoneNormalizationStripsFormatting() {
        assertEquals("8801712345678", NamazCallScreeningService.normalizePhoneNumber("+880 1712-345678"))
        assertEquals("01898765432", NamazCallScreeningService.normalizePhoneNumber("01898 765432"))
    }
}
