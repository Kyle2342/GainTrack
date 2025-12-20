/*
 * UserPrefs.kt
 *
 * Purpose: Manages user preferences and state persistence for the GainTrack app using Android’s
 * SharedPreferences. It handles user ID, dark mode settings, last visited screen, and provides
 * functionality for clearing preferences on logout or account deletion. This utility is integral to
 * maintaining a personalized user experience across app sessions.
 *
 * Key Components:
 * - User ID: Stores and retrieves the logged-in user’s ID for session management.
 * - Dark Mode: Persists user-specific dark/light theme preferences.
 * - Last Visited Screen: Saves the last screen visited to restore the user’s navigation state.
 * - Account Deletion: Clears all user-specific preferences when an account is deleted or user logs out.
 *
 * Notes: This file is critical for preserving user state (e.g., login status, theme, navigation
 * preferences) across app sessions, ensuring a seamless and personalized experience. It is used
 * extensively by navigation graphs (e.g., AppNavGraph, MainNavGraph) and UI components (e.g.,
 * SettingsScreen) to maintain consistency and support features like logout and account deletion.
 */

package com.example.gaintrack.data

import android.content.Context
import android.content.SharedPreferences

// Singleton object for managing user preferences via SharedPreferences
// Provides a centralized utility for persisting user state
object UserPrefs {
    // Define the name of the SharedPreferences file
    private const val PREFS_NAME = "gaintrack_prefs"
    // Key for storing the user ID
    private const val KEY_USER_ID = "user_id"
    // Prefix for dark mode preference keys, appended with user ID
    private const val DARK_MODE_KEY_PREFIX = "dark_mode_"
    // Prefix for notifications preference keys, appended with user ID
    private const val NOTIFICATIONS_KEY_PREFIX = "notifications_"

    private const val LAST_SCREEN_KEY_PREFIX = "last_screen_user_"

    // Opens (or creates if it doesn’t exist) the app’s private SharedPreferences file
    private fun prefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // Save the user ID to SharedPreferences
    // Persists the logged-in user’s ID for session management
    fun saveUserId(context: Context, userId: Int) {
        prefs(context).edit().putInt(KEY_USER_ID, userId).apply()
    }

    // Retrieve the user ID from SharedPreferences
    // Returns -1 if no user is logged in, used for navigation decisions
    fun getUserId(context: Context): Int {
        return prefs(context).getInt(KEY_USER_ID, -1)
    }

    // Clear the user ID from SharedPreferences
    // Used during logout to reset login state
    fun clearUserId(context: Context) {
        prefs(context).edit().remove(KEY_USER_ID).apply()
    }

    // Save dark mode preference for a specific user
    // Persists user-specific theme settings
    fun saveDarkMode(context: Context, userId: Int, enabled: Boolean) {
        prefs(context).edit().putBoolean("$DARK_MODE_KEY_PREFIX$userId", enabled).apply()
    }

    // Retrieve dark mode preference for a specific user
    // Defaults to true (dark mode) for new users
    fun getDarkMode(context: Context, userId: Int): Boolean {
        return prefs(context).getBoolean("$DARK_MODE_KEY_PREFIX$userId", true)
    }

    // Save the last visited screen for a specific user
    // Persists navigation state for personalized UX
    fun saveLastVisitedScreen(context: Context, userId: Int, screen: String) {
        prefs(context).edit().putString("last_screen_user_$userId", screen).apply()
    }

    // Retrieve the last visited screen for a specific user
    // Returns null if no screen is saved, used to restore navigation
    fun getLastVisitedScreen(context: Context, userId: Int): String? {
        return prefs(context).getString("last_screen_user_$userId", null)
    }

    // Clear all preferences for a specific user
    // Used for logout or account deletion to reset user state
    fun deleteUserAndPreferences(context: Context, userId: Int) {
        prefs(context).edit()
            .remove(KEY_USER_ID) // Clear user ID
            .remove("$DARK_MODE_KEY_PREFIX$userId") // Clear dark mode preference
            .remove("$NOTIFICATIONS_KEY_PREFIX$userId") // Clear notifications preference
            .remove("last_screen_user_$userId") // Clear last visited screen
            .apply() // Apply changes asynchronously
    }
}