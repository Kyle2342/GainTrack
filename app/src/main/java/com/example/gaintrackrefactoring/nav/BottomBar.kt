package com.example.gaintrackrefactoring.nav

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ImageAspectRatio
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.gaintrackrefactoring.data.UserPrefs


@Composable
fun BottomBar(mainNavController: NavHostController) {
    val backStackEntry = mainNavController.currentBackStackEntryAsState().value
    val currentDestination = backStackEntry?.destination
    val context = LocalContext.current
    val userId = remember { UserPrefs.getUserId(context) }

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ) {


        NavigationBarItem(
            icon = { Icon(Icons.Filled.AddCircle, contentDescription = "New Workout") },
            label = { Text("New Workout", color = MaterialTheme.colorScheme.onPrimary)},
            selected = currentDestination?.hierarchy?.any { it.route == Workout::class.java.canonicalName } == true,
            onClick = {
                UserPrefs.saveLastVisitedScreen(context, userId, "Workout")
                mainNavController.navigate(Workout) {
                    launchSingleTop = true
                    popUpTo(mainNavController.graph.startDestinationId) {
                        inclusive = true
                    }
                }
            },
        )

        NavigationBarItem(
            icon = { Icon(Icons.Filled.FitnessCenter, contentDescription = "New Exercise") },
            label = { Text("New Exercise", color = MaterialTheme.colorScheme.onPrimary) },
            selected = currentDestination?.hierarchy?.any { it.route == Exercise::class.java.canonicalName } == true,
            onClick = {
                UserPrefs.saveLastVisitedScreen(context, userId, "Exercise")
                mainNavController.navigate(Exercise) {
                    launchSingleTop = true
                    popUpTo(mainNavController.graph.startDestinationId) {
                        inclusive = true
                    }
                }
            },
        )

        NavigationBarItem(
            icon = { Icon(Icons.Filled.History, contentDescription = "Log") },
            label = { Text("Log", color = MaterialTheme.colorScheme.onPrimary) },
            selected = currentDestination?.hierarchy?.any { it.route == Log::class.java.canonicalName } == true,
            onClick = {
                UserPrefs.saveLastVisitedScreen(context, userId, "Log")
                mainNavController.navigate(Log) {
                    launchSingleTop = true
                    popUpTo(mainNavController.graph.startDestinationId) {
                        inclusive = true
                    }
                }
            },
        )

        NavigationBarItem(
            icon = { Icon(Icons.Filled.Settings, contentDescription = "Settings") },
            label = { Text("Settings", color = MaterialTheme.colorScheme.onPrimary) },
            selected = currentDestination?.hierarchy?.any { it.route == Settings::class.java.canonicalName } == true,
            onClick = {
                UserPrefs.saveLastVisitedScreen(context, userId, "Settings")
                mainNavController.navigate(Settings) {
                    launchSingleTop = true
                    popUpTo(mainNavController.graph.startDestinationId) {
                        inclusive = true
                    }
                }
            },
        )
    }
}
