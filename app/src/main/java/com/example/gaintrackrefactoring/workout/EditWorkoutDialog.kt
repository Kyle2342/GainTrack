package com.example.gaintrackrefactoring.workout

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.gaintrackrefactoring.Workout

@Composable
fun EditWorkoutDialog(
    workout: Workout,
    onDismiss: () -> Unit,
    onSave: (Workout) -> Unit
) {
    var date by remember { mutableStateOf(workout.date) }
    var targetMuscle by remember { mutableStateOf(workout.targetMuscle) }
    var lengthOfWorkout by remember { mutableStateOf(workout.lengthOfWorkout) }
    var styleOfTraining by remember { mutableStateOf(workout.styleOfTraining) }
    var description by remember { mutableStateOf(workout.description) }

    AlertDialog(
        onDismissRequest = { onDismiss() },
        confirmButton = {
            Button(onClick = {
                val updatedWorkout = workout.copy(
                    date = date,
                    targetMuscle = targetMuscle,
                    lengthOfWorkout = lengthOfWorkout,
                    styleOfTraining = styleOfTraining,
                    description = description
                )

                onSave(updatedWorkout)
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            Button(
                onClick = { onDismiss() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                )
            ) {
                Text("Cancel")
            }
        },
        title = { Text("Edit Workout") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Date") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = targetMuscle,
                    onValueChange = { targetMuscle = it },
                    label = { Text("Target Muscle(s)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = lengthOfWorkout,
                    onValueChange = { lengthOfWorkout = it },
                    label = { Text("Length of Workout") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = styleOfTraining,
                    onValueChange = { styleOfTraining = it },
                    label = { Text("Style of Training") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    )
}