package com.example.gaintrackrefactoring.nav

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ImageAspectRatio
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun BottomBar(mainNavController: NavHostController) {
    val backStackEntry = mainNavController.currentBackStackEntryAsState().value
    val currentDestination = backStackEntry?.destination

    NavigationBar {
        NavigationBarItem(
            icon = { Icon(Icons.Default.FitnessCenter, contentDescription = "Workout") },
            label = { Text("New Workout") },
            selected = currentDestination?.hierarchy?.any { it.route == Workout::class.java.canonicalName } == true,
            onClick = {
                mainNavController.navigate(Workout) {
                    launchSingleTop = true
                    popUpTo(mainNavController.graph.startDestinationId) {
                        inclusive = false
                    }
                }
            },
        )

        NavigationBarItem(
            icon = { Icon(Icons.Default.FitnessCenter, contentDescription = "Exercise") },
            label = { Text("New Exercise") },
            selected = currentDestination?.hierarchy?.any { it.route == Exercise::class.java.canonicalName } == true,
            onClick = {
                mainNavController.navigate(Exercise) {
                    launchSingleTop = true
                    popUpTo(mainNavController.graph.startDestinationId) {
                        inclusive = false
                    }
                }
            },
        )

        NavigationBarItem(
            icon = { Icon(Icons.Default.History, contentDescription = "Log") },
            label = { Text("Log") },
            selected = currentDestination?.hierarchy?.any { it.route == Log::class.java.canonicalName } == true,
            onClick = {
                mainNavController.navigate(Log) {
                    launchSingleTop = true
                    popUpTo(mainNavController.graph.startDestinationId) {
                        inclusive = false
                    }
                }
            },
        )

        NavigationBarItem(
            icon = { Icon(Icons.Default.ImageAspectRatio, "Settings") },
            label = { Text("Settings") },
            selected = currentDestination?.hierarchy?.any { it.route == Settings::class.java.canonicalName } == true,
            onClick = {
                mainNavController.navigate(Settings) {
                    launchSingleTop = true
                    popUpTo(mainNavController.graph.startDestinationId) {
                        inclusive = false
                    }
                }
            },
        )
    }
}
