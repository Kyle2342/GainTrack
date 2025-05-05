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
    val composableScope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                composableScope.launch {
                    viewModel.notificationsEnabled = viewModel.notificationStatus(context)
                    viewModel.onNotifications()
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
                                isDarkTheme.value = it
                                viewModel.isDarkTheme = it
                                viewModel.onDarkMode()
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
                                if (it) {
                                    showTurnOnDialog = true
                                } else {
                                    showTurnOffDialog = true
                                }
                            }
                        }
                    )
                }

                Button(
                    onClick = {
                        composableScope.launch {
                            viewModel.onLogout()
                            onLogout()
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
                    onClick = {
                        composableScope.launch {
                            viewModel.onDelete()
                            onLogout()
                        }
                    },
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
                title = { Text("Enable Notifications") },
                text = { Text("You'll be redirected to enable notifications in system settings.") },
                confirmButton = {
                    TextButton(onClick = {
                        showTurnOnDialog = false
                        viewModel.openAppNotificationSettings(context)
                    }) {
                        Text("Open Settings")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showTurnOnDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }


        if (showTurnOffDialog) {
            AlertDialog(
                onDismissRequest = { showTurnOffDialog = false },
                title = { Text("Disable Notifications") },
                text = { Text("Do you want to turn off notifications for this app? You'll be taken to Android settings.") },
                confirmButton = {
                    TextButton(onClick = {
                        showTurnOffDialog = false
                        viewModel.openAppNotificationSettings(context)
                    }) {
                        Text("Open Settings")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showTurnOffDialog = false }) {
                        Text("Cancel")
                    }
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