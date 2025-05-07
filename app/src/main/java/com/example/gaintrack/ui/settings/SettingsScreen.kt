/*
 * SettingsScreen.kt
 *
 * Purpose: Defines the UI screen for managing user settings in the GainTrack app, including dark mode,
 * notifications, logout, and account deletion. This file integrates with the SettingsViewModel to handle
 * user preferences and system interactions.
 *
 * Key Components:
 * - UI: Uses a Column layout with switches for toggling dark mode and notifications, and buttons for logout and account deletion.
 * - Interaction: Manages user actions via dialogs for notification settings and account deletion, with callbacks for logout.
 * - Lifecycle Handling: Updates settings on screen resume using LifecycleEventObserver and loads preferences on initial composition.
 * - Data Display: Shows loading indicators and conditional UI based on user login status.
 *
 * Notes: This screen ensures a seamless user experience for managing app settings, with dialogs for confirmation
 * and system redirects for notification settings. Lifecycle handling keeps preferences up-to-date.
 */

package com.example.gaintrack.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.launch

// Displays the settings screen for managing user preferences
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,           // ViewModel for settings data and logic
    onLogout: () -> Unit,                  // Callback for handling logout
    isDarkTheme: MutableState<Boolean>     // State for dark mode toggle
) {
    // Access the current Android context
    val context = LocalContext.current
    // State for showing the enable notifications dialog
    var showTurnOnDialog by remember { mutableStateOf(false) }
    // State for showing the disable notifications dialog
    var showTurnOffDialog by remember { mutableStateOf(false) }
    // State for showing the delete account dialog
    var showDeleteDialog by remember { mutableStateOf(false) }
    // Coroutine scope for launching asynchronous tasks
    val composableScope = rememberCoroutineScope()
    // Access the lifecycle owner for observing lifecycle events
    val lifecycleOwner = LocalLifecycleOwner.current

    // Load user preferences and notification status on initial composition
    LaunchedEffect(Unit) {
        viewModel.isLoading = true  // Activate loading indicator
        viewModel.notificationsEnabled = viewModel.notificationStatus(context)  // Check notification status
        viewModel.loadUserPreferences()  // Load user preferences
        viewModel.isLoading = false  // Deactivate loading indicator
    }

    // Observe lifecycle events to refresh settings on screen resume
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                composableScope.launch {
                    viewModel.notificationsEnabled = viewModel.notificationStatus(context)  // Update notification status
                    viewModel.loadUserPreferences()  // Reload user preferences
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)  // Add observer to lifecycle

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)  // Remove observer on cleanup
        }
    }

    // Main container for the screen
    Box(modifier = Modifier.fillMaxSize()) {
        // Column for settings options
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()  // Fill available width
        ) {
            // Screen title
            Text(
                text = "Settings",
                fontSize = 36.sp,
                modifier = Modifier.padding(16.dp)
            )

            // Display settings options if user is logged in and not loading
            if (!viewModel.isLoading && viewModel.isUserLoggedIn()) {
                // Dark mode toggle section
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(text = "Dark Mode")  // Label for dark mode toggle
                    Switch(
                        checked = viewModel.isDarkTheme,  // Current dark mode state
                        onCheckedChange = {
                            composableScope.launch {
                                viewModel.isLoading = true  // Activate loading indicator
                                isDarkTheme.value = it      // Update app-wide dark mode state
                                viewModel.isDarkTheme = it  // Update ViewModel state
                                viewModel.onDarkMode()      // Save dark mode preference
                                viewModel.isLoading = false  // Deactivate loading indicator
                            }
                        }
                    )
                }

                // Notifications toggle section
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(text = "Notifications")  // Label for notifications toggle
                    Switch(
                        checked = viewModel.notificationsEnabled,  // Current notification state
                        onCheckedChange = {
                            composableScope.launch {
                                viewModel.isLoading = true  // Activate loading indicator
                                if (it) {
                                    showTurnOnDialog = true  // Show enable notifications dialog
                                } else {
                                    showTurnOffDialog = true  // Show disable notifications dialog
                                }
                                viewModel.isLoading = false  // Deactivate loading indicator
                            }
                        }
                    )
                }

                // Logout button
                Button(
                    onClick = {
                        composableScope.launch {
                            viewModel.isLoading = true  // Activate loading indicator
                            viewModel.onLogout()        // Perform logout logic
                            onLogout()                  // Trigger logout callback
                            viewModel.isLoading = false  // Deactivate loading indicator
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Logout",
                        modifier = Modifier.padding(16.dp)  // Button text padding
                    )
                }

                // Delete account button
                Button(
                    onClick = { showDeleteDialog = true },  // Show delete account dialog
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Delete Account",
                        modifier = Modifier.padding(16.dp)  // Button text padding
                    )
                }
            }
        }

        // Dialog for enabling notifications
        if (showTurnOnDialog) {
            AlertDialog(
                onDismissRequest = { showTurnOnDialog = false },  // Close dialog on dismiss
                title = {
                    Text(
                        text = "Enable Notifications",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                text = {
                    Text(
                        text = "You'll be redirected to enable notifications in system settings.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                confirmButton = {
                    // Button to open system notification settings
                    Button(
                        onClick = {
                            showTurnOnDialog = false  // Close dialog
                            viewModel.openAppNotificationSettings(context)  // Open system settings
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text("Open Settings")  // Button text
                    }
                },
                dismissButton = {
                    // Button to cancel
                    Button(
                        onClick = { showTurnOnDialog = false },  // Close dialog
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) {
                        Text("Cancel")  // Button text
                    }
                }
            )
        }

        // Dialog for disabling notifications
        if (showTurnOffDialog) {
            AlertDialog(
                onDismissRequest = { showTurnOffDialog = false },  // Close dialog on dismiss
                title = {
                    Text(
                        text = "Disable Notifications",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                text = {
                    Text(
                        text = "Do you want to turn off notifications for this app? \nYou'll be taken to Android settings.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                confirmButton = {
                    // Button to open system notification settings
                    Button(
                        onClick = {
                            showTurnOffDialog = false  // Close dialog
                            viewModel.openAppNotificationSettings(context)  // Open system settings
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text("Open Settings")  // Button text
                    }
                },
                dismissButton = {
                    // Button to cancel
                    Button(
                        onClick = { showTurnOffDialog = false },  // Close dialog
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) {
                        Text("Cancel")  // Button text
                    }
                }
            )
        }

        // Dialog for confirming account deletion
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },  // Close dialog on dismiss
                confirmButton = {
                    // Button to confirm deletion
                    Button(
                        onClick = {
                            showDeleteDialog = false  // Close dialog
                            composableScope.launch {
                                viewModel.onDelete()  // Perform delete logic
                                onLogout()           // Trigger logout callback
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Text("Delete")  // Button text
                    }
                },
                dismissButton = {
                    // Button to cancel
                    Button(
                        onClick = { showDeleteDialog = false },  // Close dialog
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text("Cancel")  // Button text
                    }
                },
                text = {
                    Text(
                        text = "Are you sure you want to delete this account?",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            )
        }

        // Show loading indicator if data is being processed
        if (viewModel.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()  // Loading spinner
            }
        }
    }
}