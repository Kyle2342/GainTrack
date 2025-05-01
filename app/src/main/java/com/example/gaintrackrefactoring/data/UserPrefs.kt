package com.example.gaintrackrefactoring.data

import android.content.Context

// Stores and retrieves the current user's ID using SharedPreferences
object UserPrefs {
    private const val PREFS_NAME = "gaintrack_prefs"
    private const val KEY_USER_ID = "user_id"

    // Access the SharedPreferences instance
    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // Save user ID to SharedPreferences after login/registration
    fun saveUserId(context: Context, userId: Int) {
        prefs(context)
            .edit()
            .putInt(KEY_USER_ID, userId)
            .apply()
    }

    // Retrieve the saved user ID; return null if not found
    fun getUserId(context: Context): Int {
        val id = prefs(context)
            .getInt(KEY_USER_ID, -1)
            //        UserPrefs.clearUserId(context)
        return id
    }

    // Clear stored user ID (e.g. on logout)
    fun clearUserId(context: Context) {
        prefs(context)
            .edit()
            .remove(KEY_USER_ID)
            .apply()
    }
}
