package com.example.gaintrackrefactoring.workout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment


@Composable
fun WorkoutScreen(
    viewModel: WorkoutViewModel,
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
            Text("Add Workout", style = MaterialTheme.typography.headlineSmall)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text("Date")
        OutlinedTextField(
            value = viewModel.date,
            onValueChange = { viewModel.date = it },
            label = { Text("e.g. 2025-03-20") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))
        Text("Target Muscle(s)")
        OutlinedTextField(
            value = viewModel.targetMuscle,
            onValueChange = { viewModel.targetMuscle = it },
            label = { Text("Muscle(s)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))
        Text("Length of Workout")
        OutlinedTextField(
            value = viewModel.lengthOfWorkout,
            onValueChange = { viewModel.lengthOfWorkout = it },
            label = { Text("Time") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))
        Text("Style of Training")
        OutlinedTextField(
            value = viewModel.styleOfTraining,
            onValueChange = { viewModel.styleOfTraining = it },
            label = { Text("Style") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))
        Text("Description")
        OutlinedTextField(
            value = viewModel.description,
            onValueChange = { viewModel.description = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier
            .height(12.dp)
        )
        Button(onClick = {
            viewModel.addWorkout()
        },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Add")
        }

        Spacer(modifier = Modifier.height(16.dp))
        viewModel.recentWorkouts?.let {
            Text("Your Recent Workouts", style = MaterialTheme.typography.headlineSmall)
            LazyColumn {
                items(viewModel.recentWorkouts) { workout ->
                    WorkoutSummaryCard(
                        workout = workout,
                        onDelete =  viewModel::deleteWorkout,
                        onEdit =  viewModel::onEdit
                    )
                }
            }
        } ?: run {
            Text("No Recent Workouts", style = MaterialTheme.typography.headlineSmall)
        }


        viewModel.workoutBeingEdited?.let { workout ->
            EditWorkoutDialog(
                workout = workout,
                onDismiss = viewModel::onDismiss,
                onSave = viewModel::onSave
            )
        }
    }
}