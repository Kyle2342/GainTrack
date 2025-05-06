package com.example.gaintrackrefactoring.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onLogout: () -> Unit,
    isDarkTheme: MutableState<Boolean>,
) {
    val context = LocalContext.current
    var showTurnOnDialog by remember { mutableStateOf(false) }
    var showTurnOffDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val composableScope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Load once when the screen first composes
    LaunchedEffect(Unit) {
        viewModel.isLoading = true
        viewModel.notificationsEnabled = viewModel.notificationStatus(context)
        viewModel.loadUserPreferences()
        viewModel.isLoading = false
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                composableScope.launch {
                    viewModel.notificationsEnabled = viewModel.notificationStatus(context)
                    viewModel.loadUserPreferences()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(modifier = Modifier.fillMaxSize())
    {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(text = "Settings", fontSize = 36.sp, modifier = Modifier.padding(16.dp))

            if (!viewModel.isLoading && viewModel.isUserLoggedIn()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(text = "Dark Mode")
                    Switch(
                        checked = viewModel.isDarkTheme,
                        onCheckedChange = {
                            composableScope.launch {
                                viewModel.isLoading = true
                                isDarkTheme.value = it
                                viewModel.isDarkTheme = it
                                viewModel.onDarkMode()
                                viewModel.isLoading = false
                            }
                        }
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(text = "Notifications")
                    Switch(
                        checked = viewModel.notificationsEnabled,
                        onCheckedChange = {
                            composableScope.launch {
                                viewModel.isLoading = true
                                if (it) {
                                    showTurnOnDialog = true
                                } else {
                                    showTurnOffDialog = true
                                }
                                viewModel.isLoading = false
                            }
                        }
                    )
                }

                Button(
                    onClick = {
                        composableScope.launch {
                            viewModel.isLoading = true
                            viewModel.onLogout()
                            onLogout()
                            viewModel.isLoading = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(text = "Logout", modifier = Modifier.padding(16.dp))
                }

                Button(
                    onClick = { showDeleteDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(text = "Delete Account", modifier = Modifier.padding(16.dp))
                }
            }

        }

        if (showTurnOnDialog) {
            AlertDialog(
                onDismissRequest = { showTurnOnDialog = false },
                title = { Text(text = "Enable Notifications", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimary) },
                text = { Text(text = "You'll be redirected to enable notifications in system settings.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onPrimary,) },
                confirmButton = {
                    Button(
                        onClick = {
                        showTurnOnDialog = false
                        viewModel.openAppNotificationSettings(context)
                    },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                        ) {
                        Text("Open Settings")
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { showTurnOnDialog = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) { Text("Cancel") }
                }
            )
        }


        if (showTurnOffDialog) {
            AlertDialog(
                onDismissRequest = { showTurnOffDialog = false },
                title = { Text(text = "Disable Notifications", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimary) },
                text = { Text(text = "Do you want to turn off notifications for this app? \nYou'll be taken to Android settings.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onPrimary,) },
                confirmButton = {
                    Button(
                        onClick = {
                            showTurnOffDialog = false
                            viewModel.openAppNotificationSettings(context)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text("Open Settings")
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { showTurnOffDialog = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) { Text("Cancel") }
                }
            )
        }

        // Delete confirmation AlertDialog
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                confirmButton = {
                    Button(
                        onClick = {
                            showDeleteDialog = false
                            composableScope.launch {
                                viewModel.onDelete()
                                onLogout()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { showDeleteDialog = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text("Cancel")
                    }
                },
                text = {
                    Text(
                        text = "Are you sure you want to delete this account?",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            )
        }

        if (viewModel.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

    }
}