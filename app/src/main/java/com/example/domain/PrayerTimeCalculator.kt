package com.example.domain

import com.example.data.model.PrayerScheduleItem
import com.example.data.model.PrayerTimeMode
import com.example.data.model.PrayerType
import com.example.data.prefs.NamazPreferences
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class NextPrayerCountdown(
    val nextPrayer: PrayerType,
    val activeWindowPrayer: PrayerType?,
    val hours: Int,
    val minutes: Int,
    val seconds: Int,
    val progressFraction: Float
) {
    val formattedTimer: String
        get() = "%02d:%02d:%02d".format(hours, minutes, seconds)
}

object PrayerTimeCalculator {

    private fun deg2rad(d: Double): Double = d * PI / 180.0
    private fun rad2deg(r: Double): Double = r * 180.0 / PI

    private fun fixAngle(a: Double): Double {
        var res = a - 360.0 * floor(a / 360.0)
        if (res < 0) res += 360.0
        return res
    }

    private fun fixHour(h: Double): Double {
        var res = h - 24.0 * floor(h / 24.0)
        if (res < 0) res += 24.0
        return res
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(deg2rad(g)) + 0.020 * sin(deg2rad(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = rad2deg(atan2(cos(deg2rad(e)) * sin(deg2rad(l)), cos(deg2rad(l)))) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = rad2deg(asin(sin(deg2rad(e)) * sin(deg2rad(l))))
        return decl to eqt
    }

    private fun midDay(jd: Double, longitude: Double, timezone: Double): Double {
        val (_, eqt) = sunPosition(jd)
        return fixHour(12.0 - eqt + timezone - longitude / 15.0)
    }

    private fun sunAngleTime(
        jd: Double,
        latitude: Double,
        longitude: Double,
        timezone: Double,
        angle: Double,
        isMorning: Boolean
    ): Double {
        val (decl, _) = sunPosition(jd)
        val noon = midDay(jd, longitude, timezone)
        val num = -sin(deg2rad(angle)) - sin(deg2rad(decl)) * sin(deg2rad(latitude))
        val den = cos(deg2rad(decl)) * cos(deg2rad(latitude))
        val ratio = (num / den).coerceIn(-1.0, 1.0)
        val t = rad2deg(acos(ratio)) / 15.0
        return noon + if (isMorning) -t else t
    }

    private fun asrTime(
        jd: Double,
        latitude: Double,
        longitude: Double,
        timezone: Double,
        shadowFactor: Double = 1.0
    ): Double {
        val (decl, _) = sunPosition(jd)
        val noon = midDay(jd, longitude, timezone)
        val angle = -rad2deg(atan(1.0 / (shadowFactor + tan(deg2rad(kotlin.math.abs(latitude - decl))))))
        val num = -sin(deg2rad(angle)) - sin(deg2rad(decl)) * sin(deg2rad(latitude))
        val den = cos(deg2rad(decl)) * cos(deg2rad(latitude))
        val ratio = (num / den).coerceIn(-1.0, 1.0)
        val t = rad2deg(acos(ratio)) / 15.0
        return noon + t
    }

    /**
     * Computes prayer times (minutes from midnight) for the given calendar day and coordinates
     * using Muslim World League / Karachi-compatible angles (Fajr 18 deg, Isha 18 deg).
     */
    fun calculateAutomaticMinutes(
        calendar: Calendar,
        latitude: Double,
        longitude: Double
    ): Map<PrayerType, Int> {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val tzOffsetHours = calendar.timeZone.getOffset(calendar.timeInMillis) / 3_600_000.0
        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)

        val fajrH = sunAngleTime(jd + 5.0 / 24.0, latitude, longitude, tzOffsetHours, 18.0, isMorning = true)
        val dhuhrH = midDay(jd + 12.0 / 24.0, longitude, tzOffsetHours) + 2.0 / 60.0
        val asrH = asrTime(jd + 15.0 / 24.0, latitude, longitude, tzOffsetHours, shadowFactor = 1.0)
        val maghribH = sunAngleTime(jd + 18.0 / 24.0, latitude, longitude, tzOffsetHours, 0.833, isMorning = false)
        val ishaH = sunAngleTime(jd + 20.0 / 24.0, latitude, longitude, tzOffsetHours, 18.0, isMorning = false)

        fun toMins(hours: Double): Int = ((fixHour(hours) * 60.0).toInt()).coerceIn(0, 23 * 60 + 59)

        return mapOf(
            PrayerType.FAJR to toMins(fajrH),
            PrayerType.DHUHR to toMins(dhuhrH),
            PrayerType.ASR to toMins(asrH),
            PrayerType.MAGHRIB to toMins(maghribH),
            PrayerType.ISHA to toMins(ishaH)
        )
    }

    fun formatMinutes12Hour(minutesFromMidnight: Int): String {
        val clamped = minutesFromMidnight.coerceIn(0, 23 * 60 + 59)
        val h24 = clamped / 60
        val m = clamped % 60
        val amPm = if (h24 < 12) "AM" else "PM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return "$h12:${"%02d".format(m)} $amPm"
    }

    fun buildScheduleForToday(
        prefs: NamazPreferences,
        nowMillis: Long = System.currentTimeMillis()
    ): Pair<List<PrayerScheduleItem>, NextPrayerCountdown> {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val minutesMap = if (prefs.prayerTimeMode == PrayerTimeMode.AUTOMATIC) {
            calculateAutomaticMinutes(cal, prefs.latitude, prefs.longitude)
        } else {
            PrayerType.entries.associateWith { prefs.manualMinutes(it) }
        }

        val currentTotalSec = cal.get(Calendar.HOUR_OF_DAY) * 3600 +
            cal.get(Calendar.MINUTE) * 60 +
            cal.get(Calendar.SECOND)

        val ordered = PrayerType.entries.map { type ->
            val mins = minutesMap[type] ?: 0
            type to mins
        }

        // Determine if we are currently inside an enabled prayer's rejection window
        val durationSec = prefs.rejectionDuration.minutes * 60
        val preSec = prefs.silentPrePrayerMinutes * 60
        var activeWindowPrayer: PrayerType? = null
        for ((type, mins) in ordered) {
            if (!prefs.isPrayerEnabled(type)) continue
            val startSec = mins * 60 - preSec
            val endSec = mins * 60 + durationSec
            if (currentTotalSec in startSec..endSec) {
                activeWindowPrayer = type
                break
            }
        }

        // Determine next prayer
        var nextEntry = ordered.firstOrNull { (_, mins) -> mins * 60 > currentTotalSec }
        var isTomorrow = false
        if (nextEntry == null) {
            nextEntry = ordered.first()
            isTomorrow = true
        }

        val (nextPrayer, nextMins) = nextEntry
        val nextSec = nextMins * 60 + if (isTomorrow) 24 * 3600 else 0
        val remainingSec = (nextSec - currentTotalSec).coerceAtLeast(0)

        // Compute previous prayer time for progress ring arc
        val nextIndex = ordered.indexOfFirst { it.first == nextPrayer }
        val prevMins = if (nextIndex == 0) {
            if (isTomorrow) ordered.last().second else ordered.last().second - 24 * 60
        } else {
            ordered[nextIndex - 1].second
        }
        val prevSec = prevMins * 60
        val totalSpan = (nextSec - prevSec).coerceAtLeast(1)
        val elapsed = (currentTotalSec - prevSec).coerceIn(0, totalSpan)
        val progressFraction = (elapsed.toFloat() / totalSpan.toFloat()).coerceIn(0.05f, 1f)

        val hrs = remainingSec / 3600
        val mins = (remainingSec % 3600) / 60
        val secs = remainingSec % 60

        val highlightedPrayer = activeWindowPrayer ?: nextPrayer
        val items = ordered.map { (type, m) ->
            PrayerScheduleItem(
                type = type,
                minutesFromMidnight = m,
                formattedTime = formatMinutes12Hour(m),
                isEnabled = prefs.isPrayerEnabled(type),
                isCurrentOrNext = type == highlightedPrayer
            )
        }

        return items to NextPrayerCountdown(
            nextPrayer = nextPrayer,
            activeWindowPrayer = activeWindowPrayer,
            hours = hrs,
            minutes = mins,
            seconds = secs,
            progressFraction = progressFraction
        )
    }

    fun isCurrentlyInProtectedPrayerWindow(
        prefs: NamazPreferences,
        nowMillis: Long = System.currentTimeMillis()
    ): PrayerType? {
        val (_, countdown) = buildScheduleForToday(prefs, nowMillis)
        return countdown.activeWindowPrayer
    }
}
