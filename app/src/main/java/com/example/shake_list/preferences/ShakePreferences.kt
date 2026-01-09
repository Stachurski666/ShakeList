package com.example.shake_list.preferences

import android.content.Context
import android.content.SharedPreferences

class ShakePreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("shake_prefs", Context.MODE_PRIVATE)

    companion object {
        const val KEY_SHAKE_THRESHOLD = "shake_threshold"
        const val DEFAULT_SHAKE_THRESHOLD = 12f
    }

    fun getShakeThreshold(): Float {
        return prefs.getFloat(KEY_SHAKE_THRESHOLD, DEFAULT_SHAKE_THRESHOLD)
    }

    fun setShakeThreshold(threshold: Float) {
        prefs.edit().putFloat(KEY_SHAKE_THRESHOLD, threshold).apply()
    }
}