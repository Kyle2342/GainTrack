/*
 * AppNavGraph.kt
 *
 * Purpose: Serves as the root navigation graph for the GainTrack app, acting as the central
 * navigation controller that manages transitions between the authentication flow (login screen)
 * and the main app interface (screens like Workout, Exercise, Log, and Settings). It dynamically
 * selects the starting screen based on the user’s login status and ensures seamless integration
 * of child navigation graphs for authentication and main app functionality.
 *
 * Key Components:
 * - Navigation: Utilizes NavHost and NavHostController to define and manage app-wide navigation routes.
 * - Authentication Check: Uses UserPrefs to check the user’s login status and determine whether to
 *   start at the Auth or Main screen.
 * - Theme Management: Propagates the dark/light theme state to child graphs for consistent UI styling.
 *
 * Notes: This file is pivotal for initializing the app’s navigation flow, ensuring users are
 * directed to the appropriate screen based on their login state (logged in or not), and maintaining
 * a unified navigation and theme experience. It sets the foundation for the app’s user journey,
 * connecting authentication with the core app interface.
 */

package com.example.gaintrack.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.gaintrack.data.UserPrefs

// Defines the root navigation graph for the app
// Orchestrates navigation between authentication and main app screens
@Composable
fun AppNavGraph(
    isDarkTheme: MutableState<Boolean>  // State to manage dark/light theme across the app
) {
    // Create navigation controller for app-wide navigation
    // Manages transitions between Auth and Main destinations
    val appNavController = rememberNavController()
    // Access current context for user preferences
    val context = LocalContext.current
    // Determine starting screen based on user login status
    // Checks UserPrefs for user ID; -1 indicates no logged-in user
    val startDest = if (UserPrefs.getUserId(context) == -1) Auth else Main

    // Set up navigation host with starting destination
    // NavHost is the core component for managing navigation routes
    NavHost(navController = appNavController, startDestination = startDest) {
        // Include authentication navigation graph
        // Handles login screen and related navigation logic
        authNavGraph(
            appNavController = appNavController,    // Pass navigation controller.  For when user successfully logs in
            isDarkTheme = isDarkTheme,              // Pass theme state for auth screens
        )
        // Define composable for the Main route
        composable<Main> {
            // Display main app screen with bottom navigation
            // MainScreen is the primary interface for logged-in users
            MainScreen(
                appNavController = appNavController,    // Pass navigation controller.  For when user logout or delete account
                isDarkTheme = isDarkTheme,              // Pass theme state for user-controlled theme changes in the settings
            )
        }
    }
}