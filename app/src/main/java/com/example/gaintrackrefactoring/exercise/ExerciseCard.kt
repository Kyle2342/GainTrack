package com.example.gaintrackrefactoring.exercise

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gaintrackrefactoring.Exercise

@Composable
fun ExerciseCard(
    exercise: Exercise,
    onDelete: (Exercise) -> Unit,
    onEdit: (Exercise) -> Unit,
    workoutIDToDate: suspend (Int) -> String  // <- suspend function
) {
    var showDialog by remember { mutableStateOf(false) }
    var date by remember { mutableStateOf("Loading...") }

    LaunchedEffect(exercise.workoutId) {
        date = workoutIDToDate(exercise.workoutId)
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(exercise)
                        showDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                Button(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            },
            text = {
                Text(
                    "Are you sure you want to delete this exercise?",
                    style = MaterialTheme.typography.titleLarge
                )
            }
        )
    }

    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
            .clickable { /* Future action */ }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { /* Future action */ }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left side: Exercise info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Date: $date",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${exercise.sets}×${exercise.reps}×${exercise.weight} lb",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp)
                )
            }
            // Right side: Buttons
            Row {
                Button(
                    onClick = { onEdit(exercise) },
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text("Edit")
                }
                Button(
                    onClick = { showDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Delete")
                }
            }
        }
    }
}