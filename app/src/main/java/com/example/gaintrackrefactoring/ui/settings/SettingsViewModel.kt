package com.example.gaintrackrefactoring.ui.settings

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gaintrackrefactoring.data.DatabaseProvider
import com.example.gaintrackrefactoring.data.UserPrefs
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsViewModel(app: Application) : AndroidViewModel(app) {


    private val currentUserId: Int
        get() = UserPrefs.getUserId(getApplication())

    private val db = DatabaseProvider.getDatabase(app)
    // Loading
    var isLoading by mutableStateOf(false)

    var isDarkTheme by mutableStateOf(true)

    var notificationsEnabled by mutableStateOf(true)

    init {
        if (isUserLoggedIn()) {
            viewModelScope.launch {
                loadUserPreferences()
            }
        }
    }

    suspend fun onDarkMode() {
        isLoading = true
        withContext(Dispatchers.IO) {
            UserPrefs.saveDarkMode(getApplication(), currentUserId, isDarkTheme)
        }
        isLoading = false
    }

    suspend fun onNotifications() {
        isLoading = true
        withContext(Dispatchers.IO) {
            UserPrefs.saveNotifications(getApplication(), currentUserId, notificationsEnabled)
        }
        isLoading = false
    }

    fun isUserLoggedIn(): Boolean {
        return currentUserId != -1
    }

    suspend fun loadUserPreferences() {
        isLoading = true
        withContext(Dispatchers.IO) {
            isDarkTheme = UserPrefs.getDarkMode(getApplication(), currentUserId)
            notificationsEnabled = UserPrefs.getNotifications(getApplication(), currentUserId)
        }
        isLoading = false
    }

    suspend fun onLogout() {
        isLoading = true
        withContext(Dispatchers.IO) {
            UserPrefs.clearUserId(getApplication())
        }
        isLoading = false
    }

    suspend fun onDelete() {
        isLoading = true
        withContext(Dispatchers.IO) {
            val user = db.userDao().getUserById(currentUserId)
            db.userDao().delete(user)
            UserPrefs.deleteUserAndPreferences(getApplication(), user.id)
        }
        isLoading = false
    }

    fun openAppNotificationSettings(context: Context) {
        val intent = Intent().apply {
            action = Settings.ACTION_APP_NOTIFICATION_SETTINGS
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
        context.startActivity(intent)
    }

    fun notificationStatus(context: Context): Boolean {
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

}