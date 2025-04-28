package com.example.gaintrackrefactoring.nav

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.gaintrackrefactoring.UserPrefs

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val startDest = if (UserPrefs.getUserId(context) == -1) Auth else Main

    NavHost(navController = navController, startDestination = startDest) {
        authGraph(navController)
        composable<Main> {
            MainScreen(navController)
        }
    }
}