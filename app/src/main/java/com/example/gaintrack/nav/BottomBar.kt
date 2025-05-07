/*
 * BottomBar.kt
 *
 * Purpose: Defines the bottom navigation bar for the GainTrack app, providing quick access to the
 * main app screens (Workout, Exercise, Log, and Settings). It integrates with the navigation system
 * to switch between screens, tracks the current screen for selection state, and persists the last
 * visited screen using UserPrefs for a personalized user experience.
 *
 * Key Components:
 * - Navigation: Uses NavHostController to navigate between main app screens and tracks the current
 *   destination for highlighting the active item.
 * - UI: Employs Material3 NavigationBar with NavigationBarItems for a consistent, themed interface.
 * - State Persistence: Saves the last visited screen to UserPrefs to restore the user’s preferred
 *   screen on app restart.
 *
 * Notes: This file is critical for the app’s main navigation interface, enabling users to
 * seamlessly switch between core features while maintaining navigation state and user preferences.
 * It ensures a smooth and intuitive user experience by preventing duplicate screen instances and
 * clearing the back stack appropriately.
 */

package com.example.gaintrack.nav

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.gaintrack.data.UserPrefs

// Defines the bottom navigation bar for main app screens
// Provides quick access to Workout, Exercise, Log, and Settings screens
@Composable
fun BottomBar(
    mainNavController: NavHostController        // Controller for navigating between main app screens
) {
    // Track the current navigation back stack entry
    // Used to determine the active screen for highlighting
    val backStackEntry = mainNavController.currentBackStackEntryAsState().value
    // Get the current navigation destination
    val currentDestination = backStackEntry?.destination
    // Access current context for user preferences
    val context = LocalContext.current
    // Retrieve and remember the current user ID
    // Ensures user-specific preferences are applied
    val userId = remember { UserPrefs.getUserId(context) }

    // Create navigation bar with themed colors
    // NavigationBar provides the container for bottom navigation items
    NavigationBar(
        // Color theme
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ) {
        // Navigation item for the Workout screen
        NavigationBarItem(
            icon = { Icon(Icons.Filled.AddCircle, contentDescription = "New Workout") },    // Display Workout icon
            label = { Text("New Workout", color = MaterialTheme.colorScheme.onPrimary)},    // Display Workout label
            selected = currentDestination?.hierarchy?.any { it.route == Workout::class.java.canonicalName } == true,    // Highlight if Workout is active
            onClick = {
                // Save Workout as the last visited screen
                // Persists user’s navigation preference
                UserPrefs.saveLastVisitedScreen(context, userId, "Workout")
                // Navigate to the Workout screen
                // Ensures single instance and clears back stack
                mainNavController.navigate(Workout) {
                    launchSingleTop = true      // Prevent multiple instances
                    popUpTo(mainNavController.graph.startDestinationId) { inclusive = true }    // Clear back stack to start destination
                }
            },
        )

        // Navigation item for the Exercise screen
        NavigationBarItem(
            icon = { Icon(Icons.Filled.FitnessCenter, contentDescription = "New Exercise") },   // Display Exercise icon
            label = { Text("New Exercise", color = MaterialTheme.colorScheme.onPrimary) },      // Display Exercise label
            selected = currentDestination?.hierarchy?.any { it.route == Exercise::class.java.canonicalName } == true,   // Highlight if Exercise is active
            onClick = {
                // Save Exercise as the last visited screen
                // Persists user’s navigation preference
                UserPrefs.saveLastVisitedScreen(context, userId, "Exercise")
                // Navigate to the Exercise screen
                // Ensures single instance and clears back stack
                mainNavController.navigate(Exercise) {
                    launchSingleTop = true  // Prevent multiple instances
                    popUpTo(mainNavController.graph.startDestinationId) { inclusive = true }    // Clear back stack to start destination
                }
            },
        )

        // Navigation item for the Log screen
        NavigationBarItem(
            icon = { Icon(Icons.Filled.History, contentDescription = "Log") }, // Display Log icon
            label = { Text("Log", color = MaterialTheme.colorScheme.onPrimary) }, // Display Log label
            selected = currentDestination?.hierarchy?.any { it.route == Log::class.java.canonicalName } == true, // Highlight if Log is active
            onClick = {
                // Save Log as the last visited screen
                // Persists user’s navigation preference
                UserPrefs.saveLastVisitedScreen(context, userId, "Log")
                // Navigate to the Log screen
                // Ensures single instance and clears back stack
                mainNavController.navigate(Log) {
                    launchSingleTop = true // Prevent multiple instances
                    popUpTo(mainNavController.graph.startDestinationId) { inclusive = true } // Clear back stack to start destination
                }
            }
        )

        // Navigation item for the Settings screen
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Settings, contentDescription = "Settings") }, // Display Settings icon
            label = { Text("Settings", color = MaterialTheme.colorScheme.onPrimary) }, // Display Settings label
            selected = currentDestination?.hierarchy?.any { it.route == Settings::class.java.canonicalName } == true, // Highlight if Settings is active
            onClick = {
                // Save Settings as the last visited screen
                // Persists user’s navigation preference
                UserPrefs.saveLastVisitedScreen(context, userId, "Settings")
                // Navigate to the Settings screen
                // Ensures single instance and clears back stack
                mainNavController.navigate(Settings) {
                    launchSingleTop = true // Prevent multiple instances
                    popUpTo(mainNavController.graph.startDestinationId) { inclusive = true } // Clear back stack to start destination
                }
            }
        )
    }
}