/*
 * AuthViewModel.kt
 *
 * Purpose: Manages the authentication logic for the GainTrack app’s login and registration process,
 * handling user input, validating credentials, and interacting with the Room database via UserDao.
 * It persists user state using UserPrefs and provides feedback (e.g., errors, loading state) to
 * the AuthScreen UI.
 *
 * Key Components:
 * - State Management: Tracks username, password, registration mode, errors, and loading state.
 * - Authentication: Validates inputs and performs login or registration using UserDao.
 * - Persistence: Saves user ID and initial preferences (e.g., dark mode) via UserPrefs.
 * - Coroutines: Uses viewModelScope for asynchronous database operations with delays for UX.
 *
 * Notes: This ViewModel is critical for the authentication flow, ensuring secure user access and
 * state persistence. The plaintext password storage and comparison are insecure; hashing passwords
 * (e.g., with BCrypt) is recommended for production. The artificial delays improve UX but should
 * be optimized for performance in production.
 */

package com.example.gaintrack.ui.auth

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gaintrack.data.DatabaseProvider
import com.example.gaintrack.data.user.User
import com.example.gaintrack.data.UserPrefs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ViewModel that manages authentication logic
class AuthViewModel(app: Application) : AndroidViewModel(app) {
    // Reference to the application context
    private val app = getApplication<Application>()

    // Mutable state for username input
    var username by mutableStateOf("")
    // Mutable state for password input
    var password by mutableStateOf("")
    // Mutable state for authentication mode (true for register, false for login)
    var isRegistering by mutableStateOf(false)
    // Mutable state for error messages (null if no error)
    var errorMessage by mutableStateOf<String?>(null)
    // Mutable state for loading indicator
    var isLoading by mutableStateOf(false)

    // Initialize Room database instance
    private val db = DatabaseProvider.getDatabase(app)

    // Performs authentication (login or registration) and invokes callback with user ID
    fun authenticate(onSuccess: (Int?) -> Unit) {
        viewModelScope.launch {
            // Set loading state to true
            isLoading = true
            // Clear any existing error message
            errorMessage = null

            // Validate input fields
            if (username.isBlank() || password.isBlank()) {
                delay(1000L) // Artificial delay for UX
                errorMessage = "Username and password are required" // Set error message
                onSuccess(null) // Invoke callback with null
                isLoading = false // Reset loading state
                return@launch
            }

            // Handle registration mode
            if (isRegistering) {
                // Check for existing user by username
                val existing = db.userDao().getUserByUsername(username)
                if (existing != null) {
                    delay(1000L) // Artificial delay for UX
                    errorMessage = "User already exists" // Set error message
                    onSuccess(null) // Invoke callback with null
                    isLoading = false // Reset loading state
                } else {
                    // Insert new user and get generated ID
                    val userId = db.userDao().insert(User(username = username, password = password)).toInt()
                    // Save user ID to preferences
                    UserPrefs.saveUserId(app, userId)
                    // Set initial dark mode preference for new user
                    UserPrefs.saveDarkMode(app, userId, true)
                    delay(1000L) // Artificial delay for UX
                    isRegistering = false // Switch back to login mode
                    clearFields() // Clear input fields
                    onSuccess(userId) // Invoke callback with user ID
                    isLoading = false // Reset loading state
                }
            } else {
                // Handle login mode
                // Check credentials
                val user = db.userDao().getUserByUsernameAndPassword(username, password)
                if (user != null) {
                    // Save user ID to preferences
                    UserPrefs.saveUserId(app, user.id)
                    delay(1000L) // Artificial delay for UX
                    clearFields() // Clear input fields
                    onSuccess(user.id) // Invoke callback with user ID
                    isLoading = false // Reset loading state
                } else {
                    delay(1000L) // Artificial delay for UX
                    errorMessage = "Invalid username or password" // Set error message
                    onSuccess(null) // Invoke callback with null
                    isLoading = false // Reset loading state
                }
            }
        }
    }

    // Toggles between login and registration modes
    fun toggleMode() {
        viewModelScope.launch {
            // Set loading state to true
            isLoading = true
            delay(300L) // Short delay for UX
            // Toggle authentication mode
            isRegistering = !isRegistering
            // Clear input fields
            username = ""
            password = ""
            // Clear error message
            errorMessage = null
            // Reset loading state
            isLoading = false
        }
    }

    // Clears input fields and error message
    fun clearFields() {
        username = "" // Reset username
        password = "" // Reset password
        errorMessage = null // Clear error message
    }
}