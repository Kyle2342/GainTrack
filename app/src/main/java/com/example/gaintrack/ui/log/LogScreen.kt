/*
 * LogScreen.kt
 *
 * Purpose: Defines the main UI screen for viewing and managing workouts and exercises in the GainTrack app’s log feature.
 * This file displays a list of workouts and their associated exercises, allowing users to select workouts, view exercises,
 * and edit or delete them, integrating with the LogViewModel for data handling.
 *
 * Key Components:
 * - UI: Uses a Column layout with a LazyRow for workouts and a LazyColumn for exercises, with placeholders for empty states.
 * - Interaction: Supports workout selection, editing, and deletion via callbacks, with dialogs for editing workouts and exercises.
 * - Data Display: Shows workouts and exercises using WorkoutCard and ExerciseCard, with a loading indicator for async operations.
 *
 * Notes: This screen is central to the log feature, providing a clear overview of past workouts and exercises. The use of
 * LazyRow and LazyColumn ensures efficient rendering of lists, and dialogs enhance user interaction for editing and deletion.
 */

package com.example.gaintrack.ui.log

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
import com.example.gaintrack.ui.exercise.EditExerciseDialog
import com.example.gaintrack.ui.workout.EditWorkoutDialog

// Displays the main screen for viewing and managing workouts and exercises in the log
@Composable
fun LogScreen(
    viewModel: LogViewModel  // ViewModel for log data and logic
) {
    // Main column for screen content
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()  // Fill available space
    ) {
        // Screen title
        Text(
            "Log",
            fontSize = 36.sp,
            modifier = Modifier.padding(16.dp)
        )

        // Display message if no workouts are available
        if (viewModel.workouts.isEmpty()) {
            Text(
                "No Workouts",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            // Box for workout list
            Box(
                modifier = Modifier.padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                // Horizontal list of workout cards
                LazyRow {
                    items(viewModel.workouts) { workout ->
                        WorkoutCard(
                            workout = workout,
                            onClick = viewModel::onClick,  // Handle workout selection
                            isWorkoutSelected = viewModel::isWorkoutSelected,  // Check if selected
                            onEdit = viewModel::onEditWorkout,  // Handle workout edit
                            onDelete = viewModel::deleteWorkout  // Handle workout deletion
                        )
                    }
                }
            }
        }

        // Display message if no exercises are available
        if (viewModel.exercises.isEmpty()) {
            Text(
                "No Exercises",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            // Box for exercise list
            Box(
                modifier = Modifier.padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                // Validate selected workout day
                viewModel.validateWorkoutDay()
                // Display exercises if a workout day is selected
                viewModel.workoutDay?.let {
                    LazyColumn {
                        items(viewModel.exercises) { exercise ->
                            ExerciseCard(
                                exercise = exercise,
                                onDelete = viewModel::deleteExercise,  // Handle exercise deletion
                                onEdit = viewModel::onEdit  // Handle exercise edit
                            )
                        }
                    }
                } ?: run {
                    // Placeholder if no workout is selected
                    Text(
                        "Select a Workout",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        // Show edit workout dialog if a workout is being edited
        viewModel.workoutBeingEdited?.let { workout ->
            EditWorkoutDialog(
                workout = workout,
                onDismiss = viewModel::workoutDialogOnDismiss,  // Close dialog
                onSave = viewModel::onSaveWorkout  // Save edited workout
            )
        }

        // Show edit exercise dialog if an exercise is being edited
        viewModel.exerciseBeingEdited?.let { exercise ->
            EditExerciseDialog(
                exercise = exercise,
                onDismiss = viewModel::onDismiss,  // Close dialog
                onSave = viewModel::onSave  // Save edited exercise
            )
        }

        // Show loading indicator if data is being fetched
        if (viewModel.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()  // Loading spinner
            }
        }
    }
}