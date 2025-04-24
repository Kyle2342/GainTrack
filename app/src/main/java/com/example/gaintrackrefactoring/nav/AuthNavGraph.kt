package com.example.gaintrackrefactoring.nav

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.gaintrackrefactoring.AuthScreen
import com.example.gaintrackrefactoring.AuthViewModel
import com.example.gaintrackrefactoring.UserPrefs

fun NavGraphBuilder.authGraph(navController: NavHostController) {
    composable<Auth> {
        val context = LocalContext.current
        val viewModel: AuthViewModel = viewModel(
            viewModelStoreOwner = context as ComponentActivity
        )
        AuthScreen(
            viewModel = viewModel,
            onLoginSuccess = { userId ->
                UserPrefs.saveUserId(context, userId)
                navController.navigate(Main) {
                    popUpTo(Auth) { inclusive = true }
                }
            }
        )
    }
}
