/*
 * MainNavGraph.kt
 *
 * Purpose: Manages the navigation graph for the GainTrack app’s main screens (Workout, Exercise,
 * Log, and Settings), enabling seamless transitions via the bottom navigation bar. It restores the
 * user’s last visited screen, applies user-specific theme settings, and handles logout or account
 * deletion by navigating back to the authentication screen. Operating under the root AppNavGraph,
 * it ensures a personalized and cohesive user experience.
 *
 * Key Components:
 * - Navigation: Utilizes NavHost and dual NavHostControllers (mainNavController for main screens,
 *   appNavController for logout/account deletion) to manage routes.
 * - State Persistence: Leverages UserPrefs to retrieve user ID, dark mode preference, and last
 *   visited screen for personalization.
 * - ViewModels: Initializes user-scoped ViewModels to manage screen-specific data securely.
 * - Logout/Account Deletion: Navigates to the Auth screen, clearing the back stack for a clean reset.
 * - Theme Management: Synchronizes dark/light theme settings with user preferences.
 *
 * Notes: This file is essential for the main app’s navigation, user personalization, and session
 * management. It ensures users resume where they left off, their data is securely scoped, and logout
 * or account deletion transitions smoothly to the auth flow, maintaining navigation integrity and
 * UI consistency.
 */

package com.example.gaintrack.nav

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.gaintrack.ui.workout.WorkoutScreen
import com.example.gaintrack.ui.workout.WorkoutViewModel
import androidx.activity.ComponentActivity
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import com.example.gaintrack.data.UserPrefs
import com.example.gaintrack.ui.exercise.ExerciseScreen
import com.example.gaintrack.ui.exercise.ExerciseViewModel
import com.example.gaintrack.ui.log.LogScreen
import com.example.gaintrack.ui.log.LogViewModel
import com.example.gaintrack.ui.settings.SettingsScreen
import com.example.gaintrack.ui.settings.SettingsViewModel

// Defines the navigation graph for main app screens (Workout, Exercise, Log, Settings)
// Manages navigation within the main app interface, used with the bottom navigation bar
@OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
@Composable
fun MainNavGraph(
    mainNavController: NavHostController,   // Controller for navigating between main app screens
    appNavController: NavHostController,    // Controller for app-wide navigation for logging out or deleting account
    modifier: Modifier = Modifier,          // Modifier for the NavHost layout
    isDarkTheme: MutableState<Boolean>,     // State to manage dark/light theme in settings screen
) {
    // Access current context for user preferences
    val context = LocalContext.current
    // Apply saved dark mode preference for the user
    // Ensures theme consistency based on user settings
    // Defaults to dark
    isDarkTheme.value = UserPrefs.getDarkMode(context, UserPrefs.getUserId(context))
    // Retrieve and remember the current user ID
    // Enables user-specific preferences and ViewModel scoping
    val userId = remember { UserPrefs.getUserId(context) }
    // Set default start destination to Workout
    val defaultStart = Workout
    // Retrieve the last visited screen for the user
    // Restores user’s preferred screen for a personalized experience
    val lastVisited = remember { UserPrefs.getLastVisitedScreen(context, userId) }
    // Determine start destination based on last visited screen
    // Enhances UX by resuming where the user left off
    val startDestination = when (lastVisited) {
        "Workout" -> Workout        // Start at Workout if last visited
        "Exercise" -> Exercise      // Start at Exercise if last visited
        "Log" -> Log                // Start at Log if last visited
        "Settings" -> Settings      // Start at Settings if last visited
        else -> defaultStart        // Fallback to Workout if no valid last visited screen
    }

    // Set up navigation host for main app screens
    // NavHost manages routes for Workout, Exercise, Log, and Settings
    NavHost(
        navController = mainNavController,      // Use mainNavController for logout and delete account to go back to auth
        startDestination = startDestination,    // Set starting screen
        modifier = modifier                     // Apply padding so it doesn't interfere with bottom and top bar
    ) {
        // Define composable for the Workout route
        composable<Workout> {
            // Initialize WorkoutViewModel with user-specific key to prevent a user from using a previous users viewmodel
            // Scopes ViewModel to user for personalized data
            val workoutViewModel: WorkoutViewModel = viewModel(
                viewModelStoreOwner = context as ComponentActivity, // Scope to activity
                key = "WorkoutViewModel_user_$userId"               // Unique key for user
            )
            // Display Workout screen with its ViewModel
            WorkoutScreen(viewModel = workoutViewModel)
        }

        // Define composable for the Exercise route
        composable<Exercise> {
            // Initialize ExerciseViewModel with user-specific key to prevent a user from using a previous users viewmodel
            // Scopes ViewModel to user for personalized data
            val exerciseViewModel: ExerciseViewModel = viewModel(
                viewModelStoreOwner = context as ComponentActivity, // Scope to activity
                key = "ExerciseViewModel_user_$userId"              // Unique key for user
            )
            // Display Exercise screen with its ViewModel
            ExerciseScreen(viewModel = exerciseViewModel)
        }

        // Define composable for the Log route
        composable<Log> {
            // Initialize LogViewModel with user-specific key to prevent a user from using a previous users viewmodel
            // Scopes ViewModel to user for personalized data
            val logViewModel: LogViewModel = viewModel(
                viewModelStoreOwner = context as ComponentActivity, // Scope to activity
                key = "LogViewModel_user_$userId"                   // Unique key for user
            )
            // Display Log screen with its ViewModel
            LogScreen(viewModel = logViewModel)
        }

        // Define composable for the Settings route
        composable<Settings> {
            // Initialize SettingsViewModel with user-specific key to prevent a user from using a previous users viewmodel
            // Scopes ViewModel to user for personalized data
            val settingsViewModel: SettingsViewModel = viewModel(
                viewModelStoreOwner = context as ComponentActivity, // Scope to activity
                key = "SettingsViewModel_user_$userId"              // Unique key for user
            )
            // Display Settings screen with logout and theme controls
            // Handles user settings and logout navigation
            SettingsScreen(
                viewModel = settingsViewModel,  // Pass ViewModel for settings logic
                onLogout = {
                    // Navigate to Auth screen on logout
                    // Clears main app screens and resets to auth flow
                    appNavController.navigate(Auth) {
                        popUpTo(appNavController.graph.startDestinationId) { inclusive = true } // Clear back stack to start
                        launchSingleTop = true  // Prevent multiple Auth instances
                    }
                    // Reset to dark theme on logout
                    // Ensures consistent theme for Auth screen
                    isDarkTheme.value = true
                },
                isDarkTheme = isDarkTheme,  // Pass theme state for user control
            )
        }
    }
}