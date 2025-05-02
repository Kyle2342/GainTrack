package com.example.gaintrackrefactoring.ui.log

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import com.example.gaintrackrefactoring.ui.exercise.EditExerciseDialog
import com.example.gaintrackrefactoring.ui.workout.EditWorkoutDialog


@Composable
fun LogScreen(
    viewModel: LogViewModel,
) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()
    ) {

        Text("Log", fontSize = 36.sp, modifier = Modifier.padding(16.dp))


        if (viewModel.workouts.isEmpty()) {
            Text(
                "No Workouts",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(16.dp)
            )
        }
        else{
            Text(
                "Workouts",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(16.dp)
            )

            Box(
                modifier = Modifier.padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                LazyRow {
                    items(viewModel.workouts) { workout ->
                        WorkoutCard(
                            workout = workout,
                            onClick = viewModel::onClick,
                            isWorkoutSelected = viewModel::isWorkoutSelected,
                            onEdit = viewModel::onEditWorkout,
                            onDelete = viewModel::deleteWorkout
                        )
                    }
                }
            }

        }


        if (viewModel.exercises.isEmpty()) {
            Text(
                "No Exercises",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(16.dp)
            )
        }
        else {
            Box(
                modifier = Modifier.padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                viewModel.validateWorkoutDay()
                viewModel.workoutDay?.let {
                    LazyColumn {
                        items(viewModel.exercises) { exercise ->
                            ExerciseCard(
                                exercise = exercise,
                                onDelete = viewModel::deleteExercise,
                                onEdit = viewModel::onEdit,
                            )
                        }
                    }

                } ?: run {
                    Text(
                        "Select a Workout",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }


        // EDIT WORKOUT DIALOG
        viewModel.workoutBeingEdited?.let { workout ->
            EditWorkoutDialog(
                workout = workout,
                onDismiss = viewModel::workoutDialogOnDismiss,
                onSave = viewModel::onSaveWorkout
            )
        }


        // EDIT EXERCISE DIALOG
        viewModel.exerciseBeingEdited?.let { exercise ->
            EditExerciseDialog(
                exercise = exercise,
                onDismiss = viewModel::onDismiss,
                onSave = viewModel::onSave
            )
        }

        if (viewModel.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}