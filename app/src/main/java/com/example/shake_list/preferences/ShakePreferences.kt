package com.example.shake_list.preferences

import android.content.Context
import android.content.SharedPreferences
import java.util.Calendar
import java.util.Locale

class ShakePreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("shake_prefs", Context.MODE_PRIVATE)

    companion object {
        // Shake
        const val KEY_SHAKE_THRESHOLD = "shake_threshold"
        const val DEFAULT_SHAKE_THRESHOLD = 12f

        // Language
        const val KEY_APP_LANGUAGE = "app_language" // "pl" or "en"

        // Notifications
        const val KEY_NOTIF_ENABLED = "notif_enabled"
        const val KEY_NOTIF_HOUR = "notif_hour"
        const val KEY_NOTIF_MINUTE = "notif_minute"
    }

    // -----------------------
    // Shake threshold
    // -----------------------
    fun getShakeThreshold(): Float {
        return prefs.getFloat(KEY_SHAKE_THRESHOLD, DEFAULT_SHAKE_THRESHOLD)
    }

    fun setShakeThreshold(threshold: Float) {
        prefs.edit().putFloat(KEY_SHAKE_THRESHOLD, threshold).apply()
    }

    // -----------------------
    // App language (PL/EN)
    // -----------------------
    private fun defaultLanguageTag(): String {
        return if (Locale.getDefault().language.lowercase() == "en") "en" else "pl"
    }

    fun getAppLanguageTag(): String {
        return prefs.getString(KEY_APP_LANGUAGE, defaultLanguageTag()) ?: defaultLanguageTag()
    }

    fun setAppLanguageTag(tag: String) {
        val normalized = if (tag.lowercase() == "en") "en" else "pl"
        prefs.edit().putString(KEY_APP_LANGUAGE, normalized).apply()
    }

    // -----------------------
    // Notifications
    // -----------------------
    fun getNotificationsEnabled(): Boolean {
        return prefs.getBoolean(KEY_NOTIF_ENABLED, false)
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NOTIF_ENABLED, enabled).apply()
    }

    private fun defaultHour(): Int {
        // Domyślnie 20:00
        return 20
    }

    private fun defaultMinute(): Int {
        return 0
    }

    fun getNotificationHour(): Int {
        return prefs.getInt(KEY_NOTIF_HOUR, defaultHour())
    }

    fun getNotificationMinute(): Int {
        return prefs.getInt(KEY_NOTIF_MINUTE, defaultMinute())
    }

    fun setNotificationTime(hour: Int, minute: Int) {
        val h = hour.coerceIn(0, 23)
        val m = minute.coerceIn(0, 59)
        prefs.edit()
            .putInt(KEY_NOTIF_HOUR, h)
            .putInt(KEY_NOTIF_MINUTE, m)
            .apply()
    }
}
