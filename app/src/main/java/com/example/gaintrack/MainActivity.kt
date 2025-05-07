package com.example.gaintrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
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
            GaintrackTheme(darkTheme = isDarkTheme.value, dynamicColor = false) {
                AppNavGraph(
                    isDarkTheme = isDarkTheme
                )
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    GaintrackTheme {
        Greeting("Android")
    }
}