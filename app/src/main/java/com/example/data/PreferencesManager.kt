package com.example.data

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("amino_aimbot_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_ACTIVATED = "is_app_activated"
        private const val KEY_ACTIVATION_DATE = "app_activation_timestamp"
    }

    var isActivated: Boolean
        get() = prefs.getBoolean(KEY_ACTIVATED, false)
        set(value) = prefs.edit().putBoolean(KEY_ACTIVATED, value).apply()

    var activationDate: Long
        get() = prefs.getLong(KEY_ACTIVATION_DATE, 0L)
        set(value) = prefs.edit().putLong(KEY_ACTIVATION_DATE, value).apply()

    fun resetActivation() {
        prefs.edit().remove(KEY_ACTIVATED).remove(KEY_ACTIVATION_DATE).apply()
    }
}
