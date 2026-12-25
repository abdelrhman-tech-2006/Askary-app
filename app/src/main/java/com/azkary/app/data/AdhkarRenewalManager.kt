package com.azkary.app.data

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import java.util.Calendar
import java.util.TimeZone

data class RenewalStatus(
    val morningRenewed: Boolean,
    val eveningRenewed: Boolean,
    val lastMorningResetEpoch: Long,
    val lastEveningResetEpoch: Long,
    val nextAsrRenewalEpoch: Long,
    val nextFajrRenewalEpoch: Long
)

object AdhkarRenewalManager {

    private const val TAG = "AdhkarRenewalManager"
    const val PREF_LAST_MORNING_RESET = "last_morning_reset_epoch"
    const val PREF_LAST_EVENING_RESET = "last_evening_reset_epoch"
    const val PREF_LAST_KAHF_RESET = "last_kahf_reset_epoch"
    const val PREF_LAST_MULK_RESET = "last_mulk_reset_epoch"
    const val PREF_LAST_SAJDAH_RESET = "last_sajdah_reset_epoch"
    const val PREF_CITY_NAME = "pref_renewal_city_name"
    const val PREF_LATITUDE = "pref_renewal_lat"
    const val PREF_LONGITUDE = "pref_renewal_lng"
    const val PREF_TIMEZONE = "pref_renewal_tz"

    const val ACTION_RENEW_ADHKAR = "com.azkary.app.ACTION_RENEW_ADHKAR"

    fun getLocationConfig(context: Context): PrayerTimeCalculator.LocationConfig {
        val prefs = context.getSharedPreferences("azkary_prefs", Context.MODE_PRIVATE)
        val defaultLoc = PrayerTimeCalculator.getDefaultLocation(TimeZone.getDefault())

        val cityName = prefs.getString(PREF_CITY_NAME, defaultLoc.cityName) ?: defaultLoc.cityName
        val lat = prefs.getFloat(PREF_LATITUDE, defaultLoc.latitude.toFloat()).toDouble()
        val lng = prefs.getFloat(PREF_LONGITUDE, defaultLoc.longitude.toFloat()).toDouble()
        val tz = prefs.getString(PREF_TIMEZONE, defaultLoc.timezoneId) ?: defaultLoc.timezoneId

        return PrayerTimeCalculator.LocationConfig(cityName, lat, lng, tz)
    }

    fun setLocationConfig(context: Context, location: PrayerTimeCalculator.LocationConfig) {
        val prefs = context.getSharedPreferences("azkary_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putString(PREF_CITY_NAME, location.cityName)
            .putFloat(PREF_LATITUDE, location.latitude.toFloat())
            .putFloat(PREF_LONGITUDE, location.longitude.toFloat())
            .putString(PREF_TIMEZONE, location.timezoneId)
            .apply()

        // Reschedule alarms with new location
        scheduleNextRenewals(context)
    }

    /**
     * Checks if current time has passed Fajr boundary since the last reset,
     * and resets Morning Adhkar, Evening Adhkar, and Surah completions accordingly.
     * Can be called synchronously on foreground resume or from AlarmManager.
     *
     * Morning Adhkar: reset daily at Fajr
     * Evening Adhkar: reset daily at Fajr
     * Surah Al-Kahf: reset every Friday at Fajr only
     * Surah Al-Mulk: reset daily at Fajr
     * Surah As-Sajdah: reset daily at Fajr
     */
    fun checkAndApplyRenewals(context: Context, nowEpochMs: Long = System.currentTimeMillis()): RenewalStatus {
        val prefs = context.getSharedPreferences("azkary_prefs", Context.MODE_PRIVATE)
        val location = getLocationConfig(context)

        val cal = Calendar.getInstance(TimeZone.getTimeZone(location.timezoneId)).apply {
            timeInMillis = nowEpochMs
        }

        // Today's prayers
        val todayPrayers = PrayerTimeCalculator.calculatePrayers(cal, location)

        // Yesterday's prayers
        val yesterdayCal = (cal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, -1)
        }
        val yesterdayPrayers = PrayerTimeCalculator.calculatePrayers(yesterdayCal, location)

        // Tomorrow's prayers
        val tomorrowCal = (cal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 1)
        }
        val tomorrowPrayers = PrayerTimeCalculator.calculatePrayers(tomorrowCal, location)

        // Determine most recent Fajr boundary (used for both Morning and Evening Adhkar renewal)
        val mostRecentFajr = if (nowEpochMs >= todayPrayers.fajrEpochMs) {
            todayPrayers.fajrEpochMs
        } else {
            yesterdayPrayers.fajrEpochMs
        }

        // Next upcoming Fajr boundary
        val nextFajr = if (nowEpochMs < todayPrayers.fajrEpochMs) {
            todayPrayers.fajrEpochMs
        } else {
            tomorrowPrayers.fajrEpochMs
        }

        // For RenewalStatus backward compatibility: nextAsrRenewalEpoch = nextFajr (Asr no longer used for morning)
        val nextAsr = nextFajr

        var lastMorningReset = prefs.getLong(PREF_LAST_MORNING_RESET, 0L)
        var lastEveningReset = prefs.getLong(PREF_LAST_EVENING_RESET, 0L)
        var lastKahfReset = prefs.getLong(PREF_LAST_KAHF_RESET, 0L)
        var lastMulkReset = prefs.getLong(PREF_LAST_MULK_RESET, 0L)
        var lastSajdahReset = prefs.getLong(PREF_LAST_SAJDAH_RESET, 0L)

        val editor = prefs.edit()
        var morningRenewed = false
        var eveningRenewed = false

        // ===== Morning Adhkar: reset daily at Fajr =====
        if (lastMorningReset == 0L) {
            // First time running app: initialize to most recent Fajr
            lastMorningReset = mostRecentFajr
            editor.putLong(PREF_LAST_MORNING_RESET, lastMorningReset)
        } else if (lastMorningReset < mostRecentFajr) {
            // Fajr boundary has passed since last morning reset! Reset Morning Adhkar
            Log.d(TAG, "Fajr renewal boundary reached. Resetting Morning Adhkar.")
            AzkaryRepository.ALL_DHIKR.filter { it.categoryId == AzkaryRepository.CAT_MORNING }.forEach {
                editor.remove("count_${it.id}")
            }
            lastMorningReset = nowEpochMs
            editor.putLong(PREF_LAST_MORNING_RESET, lastMorningReset)
            morningRenewed = true
        }

        // ===== Evening Adhkar: reset daily at Fajr (unchanged) =====
        if (lastEveningReset == 0L) {
            // First time running app: initialize to most recent Fajr
            lastEveningReset = mostRecentFajr
            editor.putLong(PREF_LAST_EVENING_RESET, lastEveningReset)
        } else if (lastEveningReset < mostRecentFajr) {
            // Fajr boundary has passed since last evening reset! Reset Evening Adhkar
            Log.d(TAG, "Fajr renewal boundary reached. Resetting Evening Adhkar.")
            AzkaryRepository.ALL_DHIKR.filter { it.categoryId == AzkaryRepository.CAT_EVENING }.forEach {
                editor.remove("count_${it.id}")
            }
            lastEveningReset = nowEpochMs
            editor.putLong(PREF_LAST_EVENING_RESET, lastEveningReset)
            eveningRenewed = true
        }

        // ===== Surah Al-Mulk: reset daily at Fajr =====
        if (lastMulkReset == 0L) {
            lastMulkReset = mostRecentFajr
            editor.putLong(PREF_LAST_MULK_RESET, lastMulkReset)
        } else if (lastMulkReset < mostRecentFajr) {
            Log.d(TAG, "Fajr renewal boundary reached. Resetting Surah Al-Mulk completion.")
            editor.remove("surah_completed_${SurahRepository.SURAH_MULK_ID}")
            lastMulkReset = nowEpochMs
            editor.putLong(PREF_LAST_MULK_RESET, lastMulkReset)
        }

        // ===== Surah As-Sajdah: reset daily at Fajr =====
        if (lastSajdahReset == 0L) {
            lastSajdahReset = mostRecentFajr
            editor.putLong(PREF_LAST_SAJDAH_RESET, lastSajdahReset)
        } else if (lastSajdahReset < mostRecentFajr) {
            Log.d(TAG, "Fajr renewal boundary reached. Resetting Surah As-Sajdah completion.")
            editor.remove("surah_completed_${SurahRepository.SURAH_SAJDAH_ID}")
            lastSajdahReset = nowEpochMs
            editor.putLong(PREF_LAST_SAJDAH_RESET, lastSajdahReset)
        }

        // ===== Surah Al-Kahf: reset ONLY on Fridays at Fajr =====
        // mostRecentFajr belongs to "today" (if Fajr has passed) or "yesterday".
        // We need to check if mostRecentFajr falls on a Friday.
        val fajrCal = Calendar.getInstance(TimeZone.getTimeZone(location.timezoneId)).apply {
            timeInMillis = mostRecentFajr
        }
        val isMostRecentFajrOnFriday = fajrCal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY

        if (lastKahfReset == 0L) {
            // Initialize: if today's Fajr is on Friday and has passed, set to today's Fajr; else set to a prior time
            lastKahfReset = if (isMostRecentFajrOnFriday) mostRecentFajr else 0L
            // Use a sentinel value of 1L (not 0) so we don't re-initialize next time
            editor.putLong(PREF_LAST_KAHF_RESET, if (lastKahfReset == 0L) 1L else lastKahfReset)
        } else if (isMostRecentFajrOnFriday && lastKahfReset < mostRecentFajr) {
            // It's Friday, Fajr has passed, and we haven't reset since this Friday's Fajr
            Log.d(TAG, "Friday Fajr renewal boundary reached. Resetting Surah Al-Kahf completion.")
            editor.remove("surah_completed_${SurahRepository.SURAH_KAHF_ID}")
            lastKahfReset = nowEpochMs
            editor.putLong(PREF_LAST_KAHF_RESET, lastKahfReset)
        }

        editor.apply()

        // Schedule next AlarmManager triggers (only Fajr needed now)
        scheduleNextRenewals(context, nextFajr)

        return RenewalStatus(
            morningRenewed = morningRenewed,
            eveningRenewed = eveningRenewed,
            lastMorningResetEpoch = lastMorningReset,
            lastEveningResetEpoch = lastEveningReset,
            nextAsrRenewalEpoch = nextAsr,
            nextFajrRenewalEpoch = nextFajr
        )
    }

    /**
     * Schedules the next renewal trigger using Android AlarmManager.
     * Since both Morning and Evening Adhkar now reset at Fajr, we only need one alarm.
     */
    fun scheduleNextRenewals(context: Context, nextFajrMs: Long? = null) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val fajrTarget = nextFajrMs ?: run {
            val location = getLocationConfig(context)
            val cal = Calendar.getInstance(TimeZone.getTimeZone(location.timezoneId))
            val today = PrayerTimeCalculator.calculatePrayers(cal, location)
            val now = System.currentTimeMillis()
            if (now < today.fajrEpochMs) today.fajrEpochMs else {
                cal.add(Calendar.DAY_OF_YEAR, 1)
                PrayerTimeCalculator.calculatePrayers(cal, location).fajrEpochMs
            }
        }

        if (fajrTarget <= System.currentTimeMillis()) return

        val intent = Intent(context, AdhkarRenewalReceiver::class.java).apply {
            action = ACTION_RENEW_ADHKAR
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pendingIntent = PendingIntent.getBroadcast(context, 1001, intent, flags)

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, fajrTarget, pendingIntent)
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, fajrTarget, pendingIntent)
            }
            Log.d(TAG, "Scheduled next Adhkar renewal for Fajr: $fajrTarget")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule renewal alarm: ${e.message}")
        }
    }
}

/**
 * BroadcastReceiver triggered by AlarmManager or system boot.
 */
class AdhkarRenewalReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        Log.d("AdhkarRenewalReceiver", "Received intent: ${intent?.action}")
        AdhkarRenewalManager.checkAndApplyRenewals(context)
    }
}
