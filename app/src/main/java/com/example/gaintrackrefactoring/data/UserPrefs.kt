package com.example.gaintrackrefactoring.data

import android.content.Context

object UserPrefs {
    private const val PREFS_NAME = "gaintrack_prefs"
    private const val KEY_USER_ID = "user_id"
    private const val DARK_MODE_KEY_PREFIX = "dark_mode_"
    private const val NOTIFICATIONS_KEY_PREFIX = "notifications_"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveUserId(context: Context, userId: Int) {
        prefs(context).edit().putInt(KEY_USER_ID, userId).apply()
    }

    fun getUserId(context: Context): Int {
        return prefs(context).getInt(KEY_USER_ID, -1)
    }

    fun clearUserId(context: Context) {
        prefs(context).edit()
            .remove(KEY_USER_ID)
            .apply()
    }

    fun saveDarkMode(context: Context, userId: Int, enabled: Boolean) {
        prefs(context).edit().putBoolean("$DARK_MODE_KEY_PREFIX$userId", enabled).apply()
    }

    fun getDarkMode(context: Context, userId: Int): Boolean {
        return prefs(context).getBoolean("$DARK_MODE_KEY_PREFIX$userId", true)
    }

    /*
    fun saveNotifications(context: Context, userId: Int, enabled: Boolean) {
        prefs(context).edit().putBoolean("$NOTIFICATIONS_KEY_PREFIX$userId", enabled).apply()
    }

    fun getNotifications(context: Context, userId: Int): Boolean? {
        val key = "$NOTIFICATIONS_KEY_PREFIX$userId"
        return if (prefs(context).contains(key)) {
            prefs(context).getBoolean(key, false) // default won't be used because key exists
        } else {
            null
        }
    }

     */

    fun deleteUserAndPreferences(context: Context, userId: Int) {
        prefs(context).edit()
            .remove(KEY_USER_ID)
            .remove("$DARK_MODE_KEY_PREFIX$userId")
            .remove("$NOTIFICATIONS_KEY_PREFIX$userId")
            .remove("last_screen_user_$userId")
            .apply()
    }

    fun saveLastVisitedScreen(context: Context, userId: Int, screen: String) {
        prefs(context).edit().putString("last_screen_user_$userId", screen).apply()
    }

    fun getLastVisitedScreen(context: Context, userId: Int): String? {
        return prefs(context).getString("last_screen_user_$userId", null)
    }
}
