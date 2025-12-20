package com.example.gaintrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.gaintrack.nav.AppNavGraph
import com.example.gaintrack.ui.theme.GaintrackTheme


// Main entry point of the Android application
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Set up the UI using Jetpack Compose
        setContent {
            // Manage theme state, defaulting to dark theme
            val isDarkTheme = rememberSaveable { mutableStateOf( true ) }
            // Apply custom theme and initialize navigation
            GaintrackTheme(darkTheme = isDarkTheme.value) {
                AppNavGraph(
                    isDarkTheme = isDarkTheme
                )
            }
        }
    }
}