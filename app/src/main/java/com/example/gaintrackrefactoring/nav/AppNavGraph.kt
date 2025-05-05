package com.example.gaintrackrefactoring.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.gaintrackrefactoring.data.UserPrefs

@Composable
fun AppNavGraph(
    isDarkTheme: MutableState<Boolean>
) {
    val appNavController = rememberNavController()
    val context = LocalContext.current
    val startDest = if (UserPrefs.getUserId(context) == -1) Auth else Main

    NavHost(navController = appNavController, startDestination = startDest) {
        authNavGraph(
            appNavController = appNavController,
            isDarkTheme = isDarkTheme,
        )
        composable<Main> {
            MainScreen(
                appNavController = appNavController,
                isDarkTheme = isDarkTheme,
            )
        }
    }
}