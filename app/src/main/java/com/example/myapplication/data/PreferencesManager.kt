package com.example.myapplication.data

import android.content.Context
import android.content.SharedPreferences

enum class TriggerMode(val label: String, val description: String) {
    SINGLE_PRESS("Single Press", "Puts device to sleep on a single volume press"),
    DOUBLE_PRESS("Double Press", "Requires 2 quick presses to sleep (preserves single press volume)"),
    LONG_PRESS("Long Press", "Hold volume button for 0.5s to put device to sleep")
}

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("volume_sleep_prefs", Context.MODE_PRIVATE)

    var isServiceEnabled: Boolean
        get() = prefs.getBoolean(KEY_SERVICE_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_SERVICE_ENABLED, value).apply()

    var mapVolDown: Boolean
        get() = prefs.getBoolean(KEY_MAP_VOL_DOWN, true)
        set(value) = prefs.edit().putBoolean(KEY_MAP_VOL_DOWN, value).apply()

    var mapVolUp: Boolean
        get() = prefs.getBoolean(KEY_MAP_VOL_UP, false)
        set(value) = prefs.edit().putBoolean(KEY_MAP_VOL_UP, value).apply()

    var triggerMode: TriggerMode
        get() {
            val name = prefs.getString(KEY_TRIGGER_MODE, TriggerMode.SINGLE_PRESS.name)
            return try {
                TriggerMode.valueOf(name ?: TriggerMode.SINGLE_PRESS.name)
            } catch (e: Exception) {
                TriggerMode.SINGLE_PRESS
            }
        }
        set(value) = prefs.edit().putString(KEY_TRIGGER_MODE, value.name).apply()

    var vibrateOnSleep: Boolean
        get() = prefs.getBoolean(KEY_VIBRATE_ON_SLEEP, true)
        set(value) = prefs.edit().putBoolean(KEY_VIBRATE_ON_SLEEP, value).apply()

    companion object {
        private const val KEY_SERVICE_ENABLED = "pref_service_enabled"
        private const val KEY_MAP_VOL_DOWN = "pref_map_vol_down"
        private const val KEY_MAP_VOL_UP = "pref_map_vol_up"
        private const val KEY_TRIGGER_MODE = "pref_trigger_mode"
        private const val KEY_VIBRATE_ON_SLEEP = "pref_vibrate_on_sleep"
    }
}
