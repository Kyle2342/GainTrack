/*
 * SettingsViewModel.kt
 *
 * Purpose: Manages data and business logic for the GainTrack app’s settings screen, handling user preferences
 * for dark mode, notifications, logout, and account deletion. This file integrates with Room database and
 * UserPrefs for persistence and interacts with Android system settings for notifications.
 *
 * Key Components:
 * - Data Management: Uses Room DAOs for user deletion and UserPrefs for storing/retrieving preferences.
 * - State Management: Maintains UI state for loading status, dark mode, and notification settings.
 * - System Integration: Provides methods to open Android notification settings and check notification status.
 * - Asynchronous Operations: Uses viewModelScope and coroutines for non-blocking database and preference operations.
 *
 * Notes: This ViewModel powers the SettingsScreen, ensuring user preferences are saved and loaded efficiently.
 * The absence of notification preference saving (previously commented out) suggests notifications are managed
 * solely via system settings.
 */

package com.example.gaintrack.ui.settings

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.gaintrack.data.DatabaseProvider
import com.example.gaintrack.data.UserPrefs
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// ViewModel for managing settings screen data and logic
class SettingsViewModel(app: Application) : AndroidViewModel(app) {
    // Retrieve the current user's ID from shared preferences
    private val currentUserId: Int
        get() = UserPrefs.getUserId(getApplication())

    // Initialize Room database instance
    private val db = DatabaseProvider.getDatabase(app)

    // State for loading indicator during async operations
    var isLoading by mutableStateOf(false)

    // State for dark mode preference
    var isDarkTheme by mutableStateOf(true)

    // State for notification enabled status
    var notificationsEnabled by mutableStateOf(true)

    // Save dark mode preference
    suspend fun onDarkMode() {
        isLoading = true  // Activate loading indicator
        withContext(Dispatchers.IO) {
            UserPrefs.saveDarkMode(getApplication(), currentUserId, isDarkTheme)  // Save preference
        }
        isLoading = false  // Deactivate loading indicator
    }

    // Check if a user is logged in
    fun isUserLoggedIn(): Boolean {
        return currentUserId != -1  // Return true if user ID is valid
    }

    // Load user preferences
    suspend fun loadUserPreferences() {
        isLoading = true  // Activate loading indicator
        withContext(Dispatchers.IO) {
            isDarkTheme = UserPrefs.getDarkMode(getApplication(), currentUserId)  // Load dark mode preference
        }
        isLoading = false  // Deactivate loading indicator
    }

    // Perform logout operation
    suspend fun onLogout() {
        isLoading = true  // Activate loading indicator
        withContext(Dispatchers.IO) {
            UserPrefs.clearUserId(getApplication())  // Clear user ID from preferences
        }
        isLoading = false  // Deactivate loading indicator
    }

    // Delete user account and associated data
    suspend fun onDelete() {
        isLoading = true  // Activate loading indicator
        withContext(Dispatchers.IO) {
            val user = db.userDao().getUserById(currentUserId)  // Fetch user data
            db.userDao().delete(user)  // Delete user from database
            UserPrefs.deleteUserAndPreferences(getApplication(), user.id)  // Clear preferences
        }
        isLoading = false  // Deactivate loading indicator
    }

    // Open Android notification settings for the app
    fun openAppNotificationSettings(context: Context) {
        val intent = Intent().apply {
            action = Settings.ACTION_APP_NOTIFICATION_SETTINGS
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)  // Specify app package
        }
        context.startActivity(intent)  // Launch settings activity
    }

    // Check if notifications are enabled for the app
    fun notificationStatus(context: Context): Boolean {
        return NotificationManagerCompat.from(context).areNotificationsEnabled()  // Query system notification status
    }
}