/*
 * AuthNavGraph.kt
 *
 * Purpose: Defines the navigation graph for the authentication screen in the GainTrack app.
 * This file sets up the composable destination for the Auth route, integrating the AuthScreen
 * UI, AuthViewModel for authentication logic, and a weather API call to display the current
 * temperature in Towson, MD. It handles user login, persists the user ID, and navigates to the
 * main app screen while ensuring a clean navigation stack.
 *
 * Key Components:
 * - Navigation: Uses NavGraphBuilder to define the Auth route and NavHostController for navigation.
 * - UI: Employs Scaffold for layout with a top bar (logo, title, temperature) and padded content.
 * - Authentication: Manages login via AuthViewModel and saves user ID with UserPrefs.
 * - Weather: Fetches temperature data from an external API for display in the top bar.
 *
 * Notes: This file is critical for the app’s authentication flow, ensuring users are
 * properly logged in, their state is persisted, and navigation transitions smoothly to the main
 * app interface. The weather API call has a daily request limit, so errors are handled gracefully.
 */

package com.example.gaintrack.nav

import androidx.activity.ComponentActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.gaintrack.ui.auth.AuthScreen
import com.example.gaintrack.ui.auth.AuthViewModel
import com.example.gaintrack.data.UserPrefs
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.gaintrack.R
import com.example.gaintrack.data.WeatherApiClient

// Builds the navigation graph for the authentication screen
// This function defines the navigation logic for the auth screen, integrating it into the app's navigation system
@OptIn(ExperimentalMaterial3Api::class)
fun NavGraphBuilder.authNavGraph(
    appNavController: NavHostController,    // Controller for app-wide navigation
    isDarkTheme: MutableState<Boolean>      // State to manage dark/light theme
) {
    // Define composable destination for the Auth route
    composable<Auth> {
        // Access current context for ViewModel and preferences
        val context = LocalContext.current
        // Enforce dark theme for the auth screen
        isDarkTheme.value = true
        // Initialize AuthViewModel, scoped to the activity
        val authViewModel: AuthViewModel = viewModel(viewModelStoreOwner = context as ComponentActivity)
        // Create mutable state for storing temperature (in Fahrenheit)
        // Temperature is fetched from an API and displayed in the top bar
        var temp by remember { mutableStateOf<Int?>(null) }

        // Fetch weather data when the composable is first composed
        // LaunchedEffect ensures the API call runs only once, avoiding repeated requests.  There is a max request per day.
        LaunchedEffect(Unit) {
            try {
                // Call weather API with hardcoded coordinates for Towson, MD
                val response = WeatherApiClient.api.getCurrentWeather(
                    lat = 39.388998444,     // Towson, MD latitude
                    lon = -76.602830922,    // Towson, MD longitude
                )
                // Extract temperature in Celsius from API response
                val tempC = response.current.temperature
                // Convert Celsius to Fahrenheit
                temp = ((tempC * 9.0 / 5.0) + 32).toInt()
            } catch (e: Exception) {
                // Set temperature to null if API call fails
                temp = null
            }
        }

        // Scaffold provides top bar and content layout
        Scaffold(
            topBar = {
                // Define top app bar with logo, title, and temperature
                TopAppBar(
                    title = {
                        // Row to arrange logo, title, and temperature horizontally
                        Row(
                            modifier = Modifier.fillMaxWidth(),                 // Fill available width
                            horizontalArrangement = Arrangement.SpaceBetween    // Space elements evenly
                        ) {
                            // Row for logo and title
                            Row {
                                // Display app logo
                                Image(
                                    painter = painterResource(id = R.drawable.gaintrack_logo),  // Load logo resource
                                    contentDescription = "GainTrack Logo",                      // Accessibility description
                                    modifier = Modifier.size(32.dp)                             // Set logo size
                                )
                                // Display app name
                                Text(
                                    text = "GainTrack",                         // App title
                                    modifier = Modifier.padding(start = 8.dp)   // Add padding for spacing
                                )
                            }
                            // Display temperature if available
                            if (temp != null) {
                                // Show temperature in Fahrenheit
                                Text(
                                    text = "${temp}°F",                         // Format temperature with degree symbol
                                    modifier = Modifier.padding(end = 16.dp)    // Add padding for alignment
                                )
                            }
                        }
                    },
                    // Color theme
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                        actionIconContentColor = MaterialTheme.colorScheme.onSecondary
                    )
                )
            }
        ) { pv ->
            // Define content area with padding from Scaffold
            // to avoid overlap with top bar and system insets

            // Display authentication screen with login functionality
            // AuthScreen handles user input and authentication logic
            AuthScreen(
                viewModel = authViewModel,                  // Pass ViewModel for authentication logic
                onLoginSuccess = { userId ->                // Gets passed the user ID on successful logins which it captures in userId
                    // Save user ID to preferences
                    // Persists user login state
                    UserPrefs.saveUserId(context, userId)
                    // Navigate to main screen after successful login
                    appNavController.navigate(Main) {
                        // Clear auth screen from back stack
                        // Ensures user cannot navigate back to auth screen
                        popUpTo(Auth) { inclusive = true }  // Remove all destinations up to and including the Auth screen.
                    }
                },
                modifier = Modifier.padding(pv) // Apply scaffold padding
            )
        }
    }
}