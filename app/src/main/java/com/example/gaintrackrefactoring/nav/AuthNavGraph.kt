package com.example.gaintrackrefactoring.nav

import androidx.activity.ComponentActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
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
import com.example.gaintrackrefactoring.ui.auth.AuthScreen
import com.example.gaintrackrefactoring.ui.auth.AuthViewModel
import com.example.gaintrackrefactoring.data.UserPrefs
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.MutableState
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.gaintrackrefactoring.R

@OptIn(ExperimentalMaterial3Api::class)
fun NavGraphBuilder.authNavGraph(appNavController: NavHostController, isDarkTheme: MutableState<Boolean>) {

    composable<Auth> {
        val context = LocalContext.current
        isDarkTheme.value = UserPrefs.getDarkMode(context, UserPrefs.getUserId(context))
        val authViewModel: AuthViewModel = viewModel(viewModelStoreOwner = context as ComponentActivity)



        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row {
                            Image(
                                painter = painterResource(id = R.drawable.gaintrack_logo),
                                contentDescription = "GainTrack Logo",
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "GainTrack",
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    },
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