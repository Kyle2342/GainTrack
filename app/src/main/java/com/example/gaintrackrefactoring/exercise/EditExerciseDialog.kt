package com.example.gaintrackrefactoring.exercise

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.gaintrackrefactoring.Exercise

@Composable
fun EditExerciseDialog(
    exercise: Exercise,
    onDismiss: () -> Unit,
    onSave: (Exercise) -> Unit
) {
    var name by remember { mutableStateOf(exercise.name) }
    var sets by remember { mutableStateOf(exercise.sets.toString()) }
    var reps by remember { mutableStateOf(exercise.reps.toString()) }
    var weight by remember { mutableStateOf(exercise.weight.toString()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = {
                val parsedSets = sets.toIntOrNull()
                val parsedReps = reps.toIntOrNull()
                val parsedWeight = weight.toIntOrNull()

                when {
                    name.isBlank() -> errorMessage = "Name cannot be empty"
                    parsedSets == null || parsedSets <= 0 -> errorMessage = "Invalid sets"
                    parsedReps == null || parsedReps <= 0 -> errorMessage = "Invalid reps"
                    parsedWeight == null || parsedWeight < 0 -> errorMessage = "Invalid weight"
                    else -> {
                        onSave(exercise.copy(
                            name = name,
                            sets = parsedSets,
                            reps = parsedReps,
                            weight = parsedWeight
                        ))
                    }
                }
            }) { Text("Save") }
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
        title = { Text("Edit Exercise") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Exercise Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sets,
                        onValueChange = { sets = it },
                        label = { Text("Sets") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = reps,
                        onValueChange = { reps = it },
                        label = { Text("Reps") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = it },
                        label = { Text("Weight (lb)") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    )
}
