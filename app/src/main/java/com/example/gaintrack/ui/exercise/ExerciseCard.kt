/*
 * ExerciseCard.kt
 *
 * Purpose: Defines a composable UI component for displaying a single exercise in the GainTrack app.
 * This file creates a card that shows exercise details (name, date, sets, reps, weight) and provides
 * buttons for editing or deleting the exercise, integrating with the ExerciseViewModel for data management.
 *
 * Key Components:
 * - UI: Uses ElevatedCard for a visually distinct layout with rounded corners and elevation.
 * - Interaction: Handles edit and delete actions via callbacks, with a confirmation dialog for deletion.
 * - Data: Displays exercise details and fetches the associated workout date asynchronously.
 *
 * Notes: This component is used in the ExerciseScreen’s exercise list, enabling users to view and manage
 * their exercises. The asynchronous date fetching ensures the UI remains responsive.
 */

package com.example.gaintrack.ui.exercise

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gaintrack.data.exercise.Exercise

// Displays a card for a single exercise with details and edit/delete options
@Composable
fun ExerciseCard(
    exercise: Exercise,                        // Exercise data to display
    onDelete: (Exercise) -> Unit,             // Callback for deleting the exercise
    onEdit: (Exercise) -> Unit,               // Callback for editing the exercise
    workoutIDToDate: suspend (Int) -> String  // Function to convert workout ID to date
) {
    // State to control visibility of the delete confirmation dialog
    var showDialog by remember { mutableStateOf(false) }
    // State to store the workout date, initially set to "Loading..."
    var date by remember { mutableStateOf("Loading...") }

    // Fetch the workout date when the exercise's workoutId changes
    LaunchedEffect(exercise.workoutId) {
        date = workoutIDToDate(exercise.workoutId)  // Update date with fetched value
    }

    // Show a confirmation dialog when deleting an exercise
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },  // Close dialog on dismiss
            confirmButton = {
                // Button to confirm deletion
                Button(
                    onClick = {
                        onDelete(exercise)          // Trigger delete callback
                        showDialog = false          // Close dialog
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Delete")  // Button text
                }
            },
            dismissButton = {
                // Button to cancel deletion
                Button(
                    onClick = { showDialog = false },  // Close dialog
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Cancel")  // Button text
                }
            },
            text = {
                // Dialog message
                Text(
                    "Are you sure you want to delete this exercise?",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        )
    }

    // Card to display exercise details
    ElevatedCard(
        shape = RoundedCornerShape(16.dp),  // Rounded corners for visual style
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),  // Shadow for depth
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth()  // Card padding and width
    ) {
        // Row to organize exercise info and buttons
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),  // Fill card and add padding
            verticalAlignment = Alignment.CenterVertically,     // Center content vertically
            horizontalArrangement = Arrangement.SpaceBetween    // Space content evenly
        ) {
            // Left side: Exercise info
            Column(modifier = Modifier.weight(1f)) {  // Column takes available space
                // Display exercise name and date
                Text(
                    text = "${exercise.name} on $date",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 20.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Spacer for vertical separation
                Spacer(modifier = Modifier.height(8.dp))

                // Display sets, reps, and weight
                Text(
                    text = "${exercise.sets}×${exercise.reps}×${exercise.weight} lb",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            // Right side: Buttons
            Row {  // Row for edit and delete buttons
                // Edit button
                Button(
                    onClick = { onEdit(exercise) },  // Trigger edit callback
                    modifier = Modifier.padding(end = 8.dp),  // Spacing between buttons
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Edit")  // Button text
                }
                // Delete button
                Button(
                    onClick = { showDialog = true },  // Show delete confirmation dialog
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Delete")  // Button text
                }
            }
        }
    }
}