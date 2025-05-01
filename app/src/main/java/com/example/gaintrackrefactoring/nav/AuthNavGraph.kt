package com.example.gaintrackrefactoring.nav

import androidx.activity.ComponentActivity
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
import com.example.gaintrackrefactoring.auth.AuthScreen
import com.example.gaintrackrefactoring.auth.AuthViewModel
import com.example.gaintrackrefactoring.UserPrefs
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import com.example.gaintrackrefactoring.exercise.ExerciseViewModel

@OptIn(ExperimentalMaterial3Api::class)
fun NavGraphBuilder.authGraph(appNavController: NavHostController) {

    composable<Auth> {
        val context = LocalContext.current
        val authViewModel: AuthViewModel = viewModel(viewModelStoreOwner = context as ComponentActivity)

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("GainTrack") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                        actionIconContentColor = MaterialTheme.colorScheme.onSecondary
                    )
                )
            }
        ) { pv ->
            AuthScreen(
                viewModel = authViewModel,
                onLoginSuccess =
                { userId ->
                    UserPrefs.saveUserId(context, userId)

                    appNavController.navigate(Main)
                    {
                        popUpTo(Auth) { inclusive = true }  // Remove all destinations up to and including the Auth screen.
                    }
                },
                modifier = Modifier.padding(pv)
            )
        }
    }
}