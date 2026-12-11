package com.example.data.model

enum class PrayerType(val defaultTitle: String, val banglaTitle: String) {
    FAJR("Fajr", "ফজর"),
    DHUHR("Dhuhr", "যোহর"),
    ASR("Asr", "আসর"),
    MAGHRIB("Maghrib", "মাগরিব"),
    ISHA("Isha", "ইশা");

    fun displayName(isBangla: Boolean): String = if (isBangla) banglaTitle else defaultTitle
}

enum class PrayerTimeMode(val id: String) {
    AUTOMATIC("automatic"),
    MANUAL("manual")
}

enum class RejectionDuration(val id: String, val chipLabel: String, val minutes: Int) {
    M15("15m", "15m", 15),
    M30("30m", "30m", 30),
    H1("1h", "1h", 60),
    H2("2h", "2h", 120),
    UNTIL_PRAYER_END("until_end", "Until Prayer End", 25);

    fun summaryLabel(isBangla: Boolean): String = when (this) {
        M15 -> if (isBangla) "১৫ মিনিট" else "15 Minutes"
        M30 -> if (isBangla) "৩০ মিনিট" else "30 Minutes"
        H1 -> if (isBangla) "১ ঘণ্টা" else "1 Hour"
        H2 -> if (isBangla) "২ ঘণ্টা" else "2 Hours"
        UNTIL_PRAYER_END -> if (isBangla) "নামাজ শেষ পর্যন্ত" else "Until Prayer End"
    }
}

data class PrayerScheduleItem(
    val type: PrayerType,
    val minutesFromMidnight: Int,
    val formattedTime: String,
    val isEnabled: Boolean,
    val isCurrentOrNext: Boolean = false
)

data class CityLocation(
    val city: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
)

object PresetCities {
    val all = listOf(
        CityLocation("Dhaka", "Bangladesh", 23.8103, 90.4125),
        CityLocation("Chattogram", "Bangladesh", 22.3569, 91.7832),
        CityLocation("Sylhet", "Bangladesh", 24.8949, 91.8687),
        CityLocation("Rajshahi", "Bangladesh", 24.3745, 88.6042),
        CityLocation("Khulna", "Bangladesh", 22.8456, 89.5403),
        CityLocation("Makkah", "Saudi Arabia", 21.4225, 39.8262),
        CityLocation("Madinah", "Saudi Arabia", 24.4672, 39.6112),
        CityLocation("Dubai", "UAE", 25.2048, 55.2708),
        CityLocation("Istanbul", "Türkiye", 41.0082, 28.9784),
        CityLocation("Cairo", "Egypt", 30.0444, 31.2357),
        CityLocation("Kuala Lumpur", "Malaysia", 3.1390, 101.6869),
        CityLocation("Jakarta", "Indonesia", -6.2088, 106.8456),
        CityLocation("London", "United Kingdom", 51.5074, -0.1278),
        CityLocation("New York", "United States", 40.7128, -74.0060),
        CityLocation("Toronto", "Canada", 43.6532, -79.3832)
    )
}
