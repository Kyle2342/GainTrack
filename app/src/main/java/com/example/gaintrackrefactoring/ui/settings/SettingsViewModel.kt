package com.example.gaintrackrefactoring.ui.settings

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gaintrackrefactoring.data.DatabaseProvider
import com.example.gaintrackrefactoring.data.UserPrefs
import kotlinx.coroutines.launch

class SettingsViewModel(app: Application) : AndroidViewModel(app) {


    private val currentUserId: Int
        get() = UserPrefs.getUserId(getApplication())

    private val db = DatabaseProvider.getDatabase(app)
    // Loading
    var isLoading by mutableStateOf(false)


    fun onLogout() {
        viewModelScope.launch {
            isLoading = true
            UserPrefs.clearUserId(getApplication())
            isLoading = false
        }
    }

    fun onDelete() {
        viewModelScope.launch {
            isLoading = true
            val user = db.userDao().getUserById(currentUserId)
            db.userDao().delete(user)
            UserPrefs.clearUserId(getApplication())
            isLoading = false
        }
    }




}