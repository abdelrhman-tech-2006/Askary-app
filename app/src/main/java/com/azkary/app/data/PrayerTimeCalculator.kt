package com.azkary.app.data

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.*

/**
 * High-precision offline astronomical prayer time calculator.
 * Standard calculation algorithms matching Egyptian General Authority & Umm Al-Qura conventions.
 */
object PrayerTimeCalculator {

    data class LocationConfig(
        val cityName: String,
        val latitude: Double,
        val longitude: Double,
        val timezoneId: String
    )

    data class DailyPrayers(
        val fajrEpochMs: Long,
        val sunriseEpochMs: Long,
        val dhuhrEpochMs: Long,
        val asrEpochMs: Long,
        val maghribEpochMs: Long,
        val ishaEpochMs: Long
    )

    // Standard regional presets
    val DEFAULT_LOCATIONS = listOf(
        LocationConfig("مكة المكرمة", 21.4225, 39.8262, "Asia/Riyadh"),
        LocationConfig("المدينة المنورة", 24.4672, 39.6111, "Asia/Riyadh"),
        LocationConfig("القاهرة", 30.0444, 31.2357, "Africa/Cairo"),
        LocationConfig("الرياض", 24.7136, 46.6753, "Asia/Riyadh"),
        LocationConfig("دبي", 25.2048, 55.2708, "Asia/Dubai"),
        LocationConfig("القدس الشريف", 31.7683, 35.2137, "Asia/Jerusalem"),
        LocationConfig("عَمّان", 31.9539, 35.9106, "Asia/Amman"),
        LocationConfig("بغداد", 33.3152, 44.3661, "Asia/Baghdad"),
        LocationConfig("دمشق", 33.5138, 36.2765, "Asia/Damascus"),
        LocationConfig("الكويت", 29.3759, 47.9774, "Asia/Kuwait"),
        LocationConfig("الدوحة", 25.2854, 51.5310, "Asia/Qatar"),
        LocationConfig("مسقط", 23.5880, 58.3829, "Asia/Muscat"),
        LocationConfig("الخرطوم", 15.5007, 32.5599, "Africa/Khartoum"),
        LocationConfig("الدار البيضاء", 33.5731, -7.5898, "Africa/Casablanca"),
        LocationConfig("تونس", 36.8065, 10.1815, "Africa/Tunis"),
        LocationConfig("الجزائر", 36.7538, 3.0588, "Africa/Algiers")
    )

    fun getDefaultLocation(timeZone: TimeZone = TimeZone.getDefault()): LocationConfig {
        val id = timeZone.id
        val matched = DEFAULT_LOCATIONS.firstOrNull { it.timezoneId.equals(id, ignoreCase = true) }
        if (matched != null) return matched

        return when {
            id.contains("Cairo", ignoreCase = true) || id.contains("Egypt", ignoreCase = true) ->
                DEFAULT_LOCATIONS.first { it.cityName == "القاهرة" }
            id.contains("Riyadh", ignoreCase = true) || id.contains("Saudi", ignoreCase = true) ->
                DEFAULT_LOCATIONS.first { it.cityName == "الرياض" }
            id.contains("Dubai", ignoreCase = true) || id.contains("Emirates", ignoreCase = true) ->
                DEFAULT_LOCATIONS.first { it.cityName == "دبي" }
            id.contains("Casablanca", ignoreCase = true) || id.contains("Morocco", ignoreCase = true) ->
                DEFAULT_LOCATIONS.first { it.cityName == "الدار البيضاء" }
            else -> DEFAULT_LOCATIONS.first { it.cityName == "القاهرة" }
        }
    }

    /**
     * Calculates prayer times for a specific date and location.
     */
    fun calculatePrayers(
        calendar: Calendar,
        location: LocationConfig,
        fajrAngle: Double = 19.5, // Egyptian General Authority / MWL standard
        ishaAngle: Double = 17.5
    ): DailyPrayers {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val tz = TimeZone.getTimeZone(location.timezoneId)
        val tzCal = Calendar.getInstance(tz).apply {
            set(year, month - 1, day, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val tzOffsetHours = tz.getOffset(tzCal.timeInMillis).toDouble() / (1000.0 * 60.0 * 60.0)

        // Julian Date
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        val jd = floor(365.25 * (y + 4716.0)) + floor(30.6001 * (m + 1.0)) + day + b - 1524.5

        val d = jd - 2451545.0 // Days since J2000.0

        // Mean anomaly of Sun (degrees)
        val g = fixAngle(357.529 + 0.98560028 * d)
        // Mean longitude of Sun (degrees)
        val q = fixAngle(280.459 + 0.98564736 * d)
        // Apparent longitude of Sun (degrees)
        val l = fixAngle(q + 1.915 * sin(degToRad(g)) + 0.020 * sin(degToRad(2.0 * g)))

        // Obliquity of the ecliptic (degrees)
        val e = 23.439 - 0.00000036 * d

        // Sun declination (degrees)
        val sinDec = sin(degToRad(e)) * sin(degToRad(l))
        val dec = radToDeg(asin(sinDec))

        // Right ascension in hours (0..24)
        var ra = radToDeg(atan2(cos(degToRad(e)) * sin(degToRad(l)), cos(degToRad(l)))) / 15.0
        ra = fixHour(ra)

        // Equation of time in hours
        val eqT = (q / 15.0) - ra

        // Solar noon (Dhuhr) in local hours
        val dhuhrHour = fixHour(12.0 + tzOffsetHours - (location.longitude / 15.0) - eqT)

        // Sun elevation helper
        fun hourAngle(angle: Double): Double {
            val sinLat = sin(degToRad(location.latitude))
            val cosLat = cos(degToRad(location.latitude))
            val sinDecLocal = sin(degToRad(dec))
            val cosDecLocal = cos(degToRad(dec))

            val cosHa = (sin(degToRad(angle)) - sinLat * sinDecLocal) / (cosLat * cosDecLocal)
            val clamped = max(-1.0, min(1.0, cosHa))
            return radToDeg(acos(clamped)) / 15.0
        }

        // Fajr (angle below horizon: -fajrAngle)
        val fajrHa = hourAngle(-fajrAngle)
        val fajrHour = fixHour(dhuhrHour - fajrHa)

        // Sunrise (angle: -0.8333)
        val sunriseHa = hourAngle(-0.8333)
        val sunriseHour = fixHour(dhuhrHour - sunriseHa)

        // Asr (standard shadow ratio = 1)
        val asrElevation = radToDeg(atan(1.0 / (1.0 + tan(degToRad(abs(location.latitude - dec))))))
        val asrHa = hourAngle(asrElevation)
        val asrHour = fixHour(dhuhrHour + asrHa)

        // Maghrib / Sunset (angle: -0.8333)
        val maghribHour = fixHour(dhuhrHour + sunriseHa)

        // Isha (angle: -ishaAngle)
        val ishaHa = hourAngle(-ishaAngle)
        val ishaHour = fixHour(dhuhrHour + ishaHa)

        fun toEpochMs(hours: Double): Long {
            val totalMinutes = (hours * 60.0).roundToInt()
            val cal = (tzCal.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, totalMinutes / 60)
                set(Calendar.MINUTE, totalMinutes % 60)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return cal.timeInMillis
        }

        return DailyPrayers(
            fajrEpochMs = toEpochMs(fajrHour),
            sunriseEpochMs = toEpochMs(sunriseHour),
            dhuhrEpochMs = toEpochMs(dhuhrHour),
            asrEpochMs = toEpochMs(asrHour),
            maghribEpochMs = toEpochMs(maghribHour),
            ishaEpochMs = toEpochMs(ishaHour)
        )
    }

    private fun fixAngle(a: Double): Double {
        var res = a % 360.0
        if (res < 0) res += 360.0
        return res
    }

    private fun fixHour(h: Double): Double {
        var res = h % 24.0
        if (res < 0) res += 24.0
        return res
    }

    private fun degToRad(deg: Double): Double = deg * (PI / 180.0)
    private fun radToDeg(rad: Double): Double = rad * (180.0 / PI)
}
