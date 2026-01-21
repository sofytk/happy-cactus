package ru.sochasapps.happycactus.data.preferences

import android.content.Context

class AppPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("cactus_prefs", Context.MODE_PRIVATE)

    var lastDailyReset: Long
        get() = prefs.getLong("last_daily_reset", 0)
        set(value) = prefs.edit().putLong("last_daily_reset", value).apply()

    var lastMoodUpdate: Long
        get() = prefs.getLong("last_mood_update", System.currentTimeMillis())
        set(value) = prefs.edit().putLong("last_mood_update", value).apply()

    var hasSeenTutorial: Boolean
        get() = prefs.getBoolean("has_seen_tutorial", false)
        set(value) = prefs.edit().putBoolean("has_seen_tutorial", value).apply()

    fun clear() = prefs.edit().clear().apply()
}