/*
 * AuthScreen.kt
 *
 * Purpose: Defines the UI for the authentication screen in the GainTrack app, providing a form for
 * users to log in or register with a username and password. It integrates with AuthViewModel to
 * handle authentication logic and navigates to the main app screen on successful login or
 * registration, displaying errors and loading states as needed.
 *
 * Key Components:
 * - UI Layout: Uses a Box with a Column for the form (username, password fields, buttons) and a
 *   loading overlay for feedback.
 * - Input Handling: Manages focus, keyboard actions, and text input for a smooth user experience.
 * - Authentication: Triggers login or registration via AuthViewModel and handles success/failure.
 * - Error Display: Shows error messages from AuthViewModel for invalid inputs or authentication failures.
 *
 * Notes: This screen is critical for the app’s authentication flow, used within AuthNavGraph to
 * manage user access. It ensures a responsive UI with focus management and keyboard handling.
 * The plaintext password input is insecure; consider masking passwords and using hashed passwords
 * in production via AuthViewModel.
 */

package com.example.gaintrack.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Defines the authentication screen UI for login and registration
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    viewModel: AuthViewModel, // ViewModel for authentication logic
    onLoginSuccess: (Int) -> Unit, // Callback for successful login or registration with user ID
    modifier: Modifier = Modifier // Modifier for layout customization
) {
    // Create focus requesters for username and password fields
    val (usernameTf, passwordTf) = remember { FocusRequester.createRefs() }
    // Access keyboard controller for hiding the keyboard
    val keyboardController = LocalSoftwareKeyboardController.current
    // Access focus manager for clearing focus
    val focusManager = LocalFocusManager.current

    // Request focus on username field when screen is first composed
    LaunchedEffect(true) {
        usernameTf.requestFocus()
    }

    // Outer container that clears focus when clicked
    Box(
        modifier = modifier
            .fillMaxSize() // Fill entire screen
            .clickable(
                indication = null, // No ripple effect
                interactionSource = remember { MutableInteractionSource() } // Custom interaction source
            ) {
                focusManager.clearFocus() // Clear focus on click
            }
    ) {
        // Column for form elements, centered horizontally
        Column(
            horizontalAlignment = Alignment.CenterHorizontally, // Center form elements
            modifier = Modifier.fillMaxWidth() // Fill available width
        ) {
            // Display title (Login or Register) based on mode
            Text(
                text = if (viewModel.isRegistering) "Register" else "Login", // Toggle title
                fontSize = 36.sp, // Large font size for title
                style = MaterialTheme.typography.headlineSmall, // Apply headline style
                modifier = Modifier
                    .padding(16.dp) // Add padding around title
                    .focusRequester(usernameTf) // Tie to username focus
            )

            // Username input field
            OutlinedTextField(
                value = viewModel.username, // Current username value
                onValueChange = { viewModel.username = it }, // Update username in ViewModel
                placeholder = { Text(text = "username") }, // Placeholder text
                singleLine = true, // Restrict to single line
                modifier = Modifier
                    .padding(16.dp) // Add padding around field
                    .focusRequester(usernameTf), // Tie to username focus
                label = { Text(text = "username") }, // Label for field
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary, // Border color when focused
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface, // Border color when unfocused
                    cursorColor = MaterialTheme.colorScheme.onSurface, // Cursor color
                    focusedTextColor = MaterialTheme.colorScheme.onSurface, // Text color when focused
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface, // Text color when unfocused
                    focusedLabelColor = MaterialTheme.colorScheme.onSurface, // Label color when focused
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurface, // Label color when unfocused
                    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurface, // Placeholder color when focused
                    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurface // Placeholder color when unfocused
                ),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Next, // Show "Next" action on keyboard
                    keyboardType = KeyboardType.Text // Text input type
                ),
                keyboardActions = KeyboardActions(
                    onNext = { passwordTf.requestFocus() } // Move focus to password field
                )
            )

            // Password input field
            OutlinedTextField(
                value = viewModel.password, // Current password value
                onValueChange = { viewModel.password = it }, // Update password in ViewModel
                placeholder = { Text(text = "Password") }, // Placeholder text
                singleLine = true, // Restrict to single line
                modifier = Modifier
                    .padding(16.dp) // Add padding around field
                    .focusRequester(passwordTf), // Tie to password focus
                label = { Text(text = "Password") }, // Label for field
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary, // Border color when focused
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface, // Border color when unfocused
                    cursorColor = MaterialTheme.colorScheme.onSurface, // Cursor color
                    focusedTextColor = MaterialTheme.colorScheme.onSurface, // Text color when focused
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface, // Text color when unfocused
                    focusedLabelColor = MaterialTheme.colorScheme.onSurface, // Label color when focused
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurface, // Label color when unfocused
                    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurface, // Placeholder color when focused
                    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurface // Placeholder color when unfocused
                ),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Done, // Show "Done" action on keyboard
                    keyboardType = KeyboardType.Text // Text input type (not password-specific)
                ),
                keyboardActions = KeyboardActions(
                    onDone = { keyboardController?.hide() } // Hide keyboard on "Done"
                )
            )

            // Login or Register button
            Button(
                onClick = {
                    focusManager.clearFocus() // Clear focus before authentication
                    viewModel.authenticate { userId -> // Trigger authentication
                        if (userId != null) onLoginSuccess(userId) // Call success callback if userId is valid
                    }
                },
                modifier = Modifier.padding(8.dp) // Add padding around button
            ) {
                Text(
                    text = if (viewModel.isRegistering) "Register" else "Login" // Toggle button text
                )
            }

            // Toggle between Login and Register modes
            TextButton(
                onClick = {
                    viewModel.toggleMode() // Switch authentication mode
                    usernameTf.requestFocus() // Refocus on username field
                },
                modifier = Modifier.padding(4.dp) // Add padding around button
            ) {
                Text(
                    text = if (viewModel.isRegistering) "Already have an account? Log in"
                    else "No account? Register" // Toggle button text
                )
            }

            // Display error message if present
            viewModel.errorMessage?.let {
                Text(
                    text = it, // Error message from ViewModel
                    color = MaterialTheme.colorScheme.error, // Error color
                    modifier = Modifier.padding(16.dp) // Add padding around text
                )
            }
        }

        // Show loading overlay if authentication is in progress
        if (viewModel.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize() // Cover entire screen
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.7f)), // Semi-transparent background
                contentAlignment = Alignment.Center // Center loading indicator
            ) {
                CircularProgressIndicator() // Display loading spinner
            }
        }
    }
}