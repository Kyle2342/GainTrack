package com.example.gaintrackrefactoring.nav

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.gaintrackrefactoring.ui.workout.WorkoutScreen
import com.example.gaintrackrefactoring.ui.workout.WorkoutViewModel
import androidx.activity.ComponentActivity
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import com.example.gaintrackrefactoring.data.UserPrefs
import com.example.gaintrackrefactoring.ui.exercise.ExerciseScreen
import com.example.gaintrackrefactoring.ui.exercise.ExerciseViewModel
import com.example.gaintrackrefactoring.ui.log.LogScreen
import com.example.gaintrackrefactoring.ui.log.LogViewModel
import com.example.gaintrackrefactoring.ui.settings.SettingsScreen
import com.example.gaintrackrefactoring.ui.settings.SettingsViewModel
import android.widget.Toast

@OptIn(ExperimentalComposeUiApi::class)
@ExperimentalFoundationApi
@Composable
fun MainNavGraph(
    mainNavController: NavHostController,
    appNavController: NavHostController,
    modifier: Modifier = Modifier,
    isDarkTheme: MutableState<Boolean>,
) {
    val context = LocalContext.current
    isDarkTheme.value = UserPrefs.getDarkMode(context, UserPrefs.getUserId(context))
    val userId = remember { UserPrefs.getUserId(context) }
    val defaultStart = Workout
    val lastVisited = remember { UserPrefs.getLastVisitedScreen(context, userId) }
    val startDestination = when (lastVisited) {
        "Workout" -> Workout
        "Exercise" -> Exercise
        "Log" -> Log
        "Settings" -> Settings
        else -> defaultStart
    }

    NavHost(
        navController = mainNavController,
        startDestination = startDestination,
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
                    isDarkTheme.value = true
                },
                isDarkTheme = isDarkTheme,
            )
        }
    }
}
