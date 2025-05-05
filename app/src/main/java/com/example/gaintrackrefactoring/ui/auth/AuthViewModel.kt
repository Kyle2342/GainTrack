package com.example.gaintrackrefactoring.ui.auth

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gaintrackrefactoring.data.DatabaseProvider
import com.example.gaintrackrefactoring.data.user.User
import com.example.gaintrackrefactoring.data.UserPrefs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ViewModel that manages authentication logic
class AuthViewModel(app: Application) : AndroidViewModel(app) {
    private val app = getApplication<Application>()

    var username by mutableStateOf("")
    var password by mutableStateOf("")
    var isRegistering by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var isLoading by mutableStateOf(false)

    private val db = DatabaseProvider.getDatabase(app)

    fun authenticate(onSuccess: (Int?) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            if (username.isBlank() || password.isBlank()) {
                errorMessage = "Username and password are required"
                onSuccess(null)
                delay(1000L)
                isLoading = false
                return@launch
            }

            if (isRegistering) {
                val existing = db.userDao().getUserByUsername(username)
                if (existing != null) {
                    delay(1000L)
                    errorMessage = "User already exists"
                    onSuccess(null)
                    isLoading = false
                } else {
                    val userId = db.userDao().insert(User(username = username, password = password)).toInt()
                    UserPrefs.saveUserId(app, userId)
                    // Set initial preferences for new user
                    UserPrefs.saveDarkMode(app, userId, true)
                    UserPrefs.saveNotifications(app, userId, false)
                    delay(1000L)
                    isRegistering = false // When return shows sign in
                    clearFields()
                    onSuccess(userId)
                    isLoading = false
                }
            } else {
                val user = db.userDao().getUserByUsernameAndPassword(username, password)
                if (user != null) {
                    UserPrefs.saveUserId(app, user.id)
                    delay(1000L)
                    clearFields()
                    onSuccess(user.id)
                    isLoading = false
                } else {
                    delay(1000L)
                    errorMessage = "Invalid username or password"
                    onSuccess(null)
                    isLoading = false
                }
            }
        }
    }

    fun toggleMode() {
        viewModelScope.launch {
            isLoading = true
            delay(300L)
            isRegistering = !isRegistering
            username = ""
            password = ""
            errorMessage = null
            isLoading = false
        }
    }

    fun clearFields() {
        username = ""
        password = ""
        errorMessage = null
    }


}
