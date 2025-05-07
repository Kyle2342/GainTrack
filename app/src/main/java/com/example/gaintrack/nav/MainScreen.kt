/*
 * MainScreen.kt
 *
 * Purpose: Serves as the primary interface for logged-in users in the GainTrack app, hosting the
 * main navigation graph and providing a consistent layout with a top bar (displaying the app logo,
 * title, and current weather) and a bottom navigation bar. It orchestrates navigation between main
 * app screens (Workout, Exercise, Log, Settings) and integrates with the root navigation graph for
 * seamless app-wide transitions.
 *
 * Key Components:
 * - UI Layout: Uses Scaffold to structure the screen with a top bar, bottom bar, and content area.
 * - Weather Display: Fetches and displays the current temperature for Towson, MD, in the top bar.
 * - Navigation: Manages main app screen navigation via MainNavGraph and supports app-wide navigation.
 * - Theme Management: Passes the dark/light theme state for consistent UI styling.
 *
 * Notes: This file is critical for delivering the core user experience, providing a unified
 * interface for logged-in users, integrating weather data, and ensuring smooth navigation across
 * main app screens. The weather API call has a daily request limit, so errors are handled gracefully
 * to maintain UI stability.
 */

package com.example.gaintrack.nav

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.gaintrack.R
import com.example.gaintrack.data.WeatherApiClient

// Defines the main app screen for logged-in users
// Hosts the main navigation graph and provides top/bottom bar UI
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    appNavController: NavHostController,    // Controller for app-wide navigation logout and delete account
    isDarkTheme: MutableState<Boolean>      // State to manage dark/light theme
) {
    // Create navigation controller for main app screens
    // Manages navigation between Workout, Exercise, Log, and Settings
    val mainNavController = rememberNavController()
    // Create mutable state for storing temperature (in Fahrenheit)
    // Displays weather data in the top bar
    var temp by remember { mutableStateOf<Int?>(null) }

    // Fetch weather data when the composable is first composed
    // Runs once to avoid exceeding API request limits
    LaunchedEffect(Unit) {
        try {
            // Call weather API with coordinates for Towson, MD
            val response = WeatherApiClient.api.getCurrentWeather(
                lat = 39.388998444, // Towson, MD latitude
                lon = -76.602830922 // Towson, MD longitude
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

    // Create scaffold to provide top bar, bottom bar, and content layout
    // Structures the main screen’s UI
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
        },
        // Define bottom navigation bar
        // Provides quick access to main app screens
        bottomBar = { BottomBar(mainNavController = mainNavController) }
    ) { pv ->
        // Define content area with padding from Scaffold
        // Applies padding to avoid overlap with top/bottom bars
        MainNavGraph(
            mainNavController = mainNavController,  // Pass controller for main screen navigation
            appNavController = appNavController,    // Pass controller for app-wide navigation e.g. logout and delete account
            modifier = Modifier.padding(pv),        // Apply scaffold padding
            isDarkTheme = isDarkTheme,              // Pass theme state for the user to change in settings
        )
    }
}