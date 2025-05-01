package com.example.gaintrackrefactoring.nav

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.gaintrackrefactoring.data.UserPrefs

@Composable
fun AppNavGraph() {
    val appNavController = rememberNavController()
    val context = LocalContext.current
    val startDest = if (UserPrefs.getUserId(context) == -1) Auth else Main

    NavHost(navController = appNavController, startDestination = startDest) {
        authGraph(appNavController = appNavController)
        composable<Main> {
            MainScreen(appNavController = appNavController)
        }
    }
}