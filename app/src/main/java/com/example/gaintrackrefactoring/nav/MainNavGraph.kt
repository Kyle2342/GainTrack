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
import androidx.activity.ComponentActivity
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.ExperimentalComposeUiApi
import com.example.gaintrackrefactoring.UserPrefs
import com.example.gaintrackrefactoring.exercise.ExerciseScreen
import com.example.gaintrackrefactoring.exercise.ExerciseViewModel
import com.example.gaintrackrefactoring.log.LogScreen
import com.example.gaintrackrefactoring.log.LogViewModel
import com.example.gaintrackrefactoring.settings.SettingsScreen
import com.example.gaintrackrefactoring.settings.SettingsViewModel

@OptIn(ExperimentalComposeUiApi::class)
@ExperimentalFoundationApi
@Composable
fun MainNavGraph(
    mainNavController: NavHostController,
    appNavController: NavHostController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val userId = remember { UserPrefs.getUserId(context) }

    NavHost(
        navController = mainNavController,
        startDestination = Workout,
        modifier = modifier
    ) {
        composable<Workout> {
            val workoutViewModel: WorkoutViewModel = viewModel(
                viewModelStoreOwner = context as ComponentActivity,
                key = "WorkoutViewModel_user_$userId"
            )
            WorkoutScreen(viewModel = workoutViewModel)
        }

        composable<Exercise> {
            val exerciseViewModel: ExerciseViewModel = viewModel(
                viewModelStoreOwner = context as ComponentActivity,
                key = "ExerciseViewModel_user_$userId"
            )
            ExerciseScreen(viewModel = exerciseViewModel)
        }

        composable<Log> {
            val logViewModel: LogViewModel = viewModel(
                viewModelStoreOwner = context as ComponentActivity,
                key = "LogViewModel_user_$userId"
            )
            LogScreen(viewModel = logViewModel)
        }

        composable<Settings> {
            val settingsViewModel: SettingsViewModel = viewModel(
                viewModelStoreOwner = context as ComponentActivity,
                key = "SettingsViewModel_user_$userId"
            )
            SettingsScreen(
                viewModel = settingsViewModel,
                onLogout = {
                    appNavController.navigate(Auth) {
                        popUpTo(appNavController.graph.startDestinationId) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}
