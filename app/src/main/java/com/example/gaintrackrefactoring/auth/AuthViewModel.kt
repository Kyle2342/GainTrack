package com.example.gaintrackrefactoring.auth

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gaintrackrefactoring.DatabaseProvider
import com.example.gaintrackrefactoring.User
import com.example.gaintrackrefactoring.UserPrefs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ViewModel that manages authentication logic
class AuthViewModel(app: Application) : AndroidViewModel(app) {
    private val app = getApplication<Application>()

    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var isRegistering by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var isLoading by mutableStateOf(false)

    private val db = DatabaseProvider.getDatabase(app)

    fun authenticate(onSuccess: (Int?) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            delay(10000)  // <- ADD THIS: simulate a 2 second delay

            if (email.isBlank() || password.isBlank()) {
                errorMessage = "Email and password are required"
                isLoading = false
                onSuccess(null)
                return@launch
            }

            if (isRegistering) {
                val existing = db.userDao().getUserByEmail(email)
                if (existing != null) {
                    errorMessage = "User already exists"
                    isLoading = false
                    onSuccess(null)
                } else {
                    val userId = db.userDao().insert(User(email = email, password = password)).toInt()
                    UserPrefs.saveUserId(app, userId)
                    isLoading = false
                    clearFields()
                    onSuccess(userId)
                }
            } else {
                val user = db.userDao().getUserByEmailAndPassword(email, password)
                if (user != null) {
                    UserPrefs.saveUserId(app, user.id)
                    isLoading = false
                    clearFields()
                    onSuccess(user.id)
                } else {
                    errorMessage = "Invalid email or password"
                    isLoading = false
                    onSuccess(null)
                }
            }
        }
    }

    fun toggleMode() {
        isRegistering = !isRegistering
        email = ""
        password = ""
        errorMessage = null
        isLoading = false
    }

    fun clearFields() {
        email = ""
        password = ""
        errorMessage = null
    }
}
