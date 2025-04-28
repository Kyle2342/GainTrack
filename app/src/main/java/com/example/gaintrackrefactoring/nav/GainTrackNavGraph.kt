package com.example.gaintrackrefactoring.nav

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.gaintrackrefactoring.workout.WorkoutScreen
import com.example.gaintrackrefactoring.workout.WorkoutViewModel
import com.example.gaintrackrefactoring.UserPrefs
import androidx.activity.ComponentActivity
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.ExperimentalComposeUiApi
import com.example.gaintrackrefactoring.MainActivity
import com.example.gaintrackrefactoring.exercise.ExerciseScreen
import com.example.gaintrackrefactoring.exercise.ExerciseViewModel
import com.example.gaintrackrefactoring.log.LogScreen
import com.example.gaintrackrefactoring.log.LogViewModel
import com.example.gaintrackrefactoring.settings.SettingsScreen
import com.example.gaintrackrefactoring.settings.SettingsViewModel

@OptIn(ExperimentalComposeUiApi::class)
@ExperimentalFoundationApi
@Composable
fun GainTrackNavGraph(
    navController: NavHostController,
    mainOrAuthNav : NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Workout,
        modifier = modifier
    ) {
        composable<Workout> {
            val context = LocalContext.current
            val workoutViewModel: WorkoutViewModel = viewModel(viewModelStoreOwner = context as ComponentActivity)
            WorkoutScreen(workoutViewModel)
        }

        composable<Exercise> {
            val context = LocalContext.current
            val exerciseViewModel: ExerciseViewModel = viewModel(viewModelStoreOwner = context as ComponentActivity)
            ExerciseScreen(exerciseViewModel)
        }

        composable<Log> {
            val context = LocalContext.current
            val logViewModel: LogViewModel = viewModel(viewModelStoreOwner = context as ComponentActivity)
            LogScreen(logViewModel)
        }

        composable<Settings> {
            val context = LocalContext.current
            val settingsScreen: SettingsViewModel = viewModel(viewModelStoreOwner = context as ComponentActivity)
            SettingsScreen(settingsScreen, onLogout = {
                mainOrAuthNav.navigate(Auth) {
                    popUpTo(mainOrAuthNav.graph.startDestinationId) { inclusive = true }
                    launchSingleTop = true
                }
            })
        }

    }
}