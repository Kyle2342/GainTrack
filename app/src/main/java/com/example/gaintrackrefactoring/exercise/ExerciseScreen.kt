package com.example.gaintrackrefactoring.exercise

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.Alignment


@Composable
fun ExerciseScreen(
    viewModel: ExerciseViewModel,
) {

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text("Add Exercise", style = MaterialTheme.typography.headlineSmall)
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = viewModel.name,
            onValueChange = { viewModel.name = it },
            label = { Text("Exercise Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = viewModel.sets,
                onValueChange = { viewModel.sets = it },
                label = { Text("Sets") },
                modifier = Modifier.weight(1f).padding(end = 4.dp)
            )
            OutlinedTextField(
                value = viewModel.reps,
                onValueChange = { viewModel.reps = it },
                label = { Text("Reps") },
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
            )
            OutlinedTextField(
                value = viewModel.weight,
                onValueChange = { viewModel.weight = it },
                label = { Text("Weight (lb)") },
                modifier = Modifier.weight(1f).padding(start = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text("Select Workout", style = MaterialTheme.typography.titleMedium)
        }

        if (viewModel.workouts.isEmpty()) {
            Text(
                text = "No workouts found. Please create a workout before adding exercises.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        } else {
            LazyRow {
                items(viewModel.workouts) { workout ->
                    WorkoutSelectedCard(
                        workout = workout,
                        onClick = viewModel::onClick,
                        isWorkoutSelected = viewModel::isWorkoutSelected
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))


        Button(onClick = {
            if (viewModel.validateInputs()) {
                viewModel.addExercise()
            }
            // If false, errorMessage is already set and shown in the UI
        }) {
            Text("Add")
        }


        viewModel.errorMessage?.let {
            Spacer(modifier = Modifier.height(12.dp))
            Text("Error: $it", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
        }


        Spacer(modifier = Modifier.height(16.dp))
        Text("Your Recent Exercises", style = MaterialTheme.typography.headlineSmall)


        LazyColumn {
            items(viewModel.recentExercises) { exercise ->
                ExerciseCard(
                    exercise = exercise,
                    onDelete = viewModel::deleteExercise,
                    onEdit = viewModel::onEdit,
                    workoutIDToDate = { id -> viewModel.workoutIDToDate(id) }
                )
            }
        }


        viewModel.exerciseBeingEdited?.let { exercise ->
            EditExerciseDialog(
                exercise = exercise,
                onDismiss = viewModel::onDismiss,
                onSave = viewModel::onSave
            )
        }




    }
}
