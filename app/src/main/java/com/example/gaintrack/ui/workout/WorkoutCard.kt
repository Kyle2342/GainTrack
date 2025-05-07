/*
 * WorkoutCard.kt
 *
 * Purpose: Defines a composable UI component for displaying a single workout in the GainTrack app’s workout screen.
 * This file creates a card that shows workout details (date and target muscle), provides buttons for editing or
 * deleting the workout, and displays dialogs for deletion confirmation and workout summary.
 *
 * Key Components:
 * - UI: Uses ElevatedCard with a clickable area to show a workout summary dialog and buttons for edit/delete actions.
 * - Interaction: Handles edit and delete actions via callbacks, with a confirmation dialog for deletion.
 * - Data Display: Shows workout date and target muscle, with a summary dialog detailing all workout attributes.
 *
 * Notes: This component is used in the workout screen to manage workouts. The card’s clickable area triggers a summary
 * dialog, while buttons enable editing or deletion, with a confirmation dialog ensuring safe deletion.
 */

package com.example.gaintrack.ui.workout

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.*
import com.example.gaintrack.data.workout.Workout

// Displays a card for a single workout with edit/delete options and summary dialog
@Composable
fun WorkoutCard(
    workout: Workout,                // Workout data to display
    onDelete: (Workout) -> Unit,    // Callback for deleting the workout
    onEdit: (Workout) -> Unit       // Callback for editing the workout
) {
    // State to control visibility of the delete confirmation dialog
    var showDeleteDialog by remember { mutableStateOf(false) }
    // State to control visibility of the workout summary dialog
    var showInfoDialog by remember { mutableStateOf(false) }

    // Dialog for confirming workout deletion
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },  // Close dialog on dismiss
            confirmButton = {
                // Button to confirm deletion
                Button(
                    onClick = {
                        onDelete(workout)  // Trigger delete callback
                        showDeleteDialog = false  // Close dialog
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
                    onClick = { showDeleteDialog = false },  // Close dialog
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Cancel")  // Button text
                }
            },
            text = {
                Text(
                    text = "Are you sure you want to delete this workout?",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        )
    }

    // Dialog for displaying workout summary
    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },  // Close dialog on dismiss
            confirmButton = {
                // Button to close the dialog
                Button(
                    onClick = { showInfoDialog = false }  // Close dialog
                ) {
                    Text("Close")  // Button text
                }
            },
            title = {
                Text(
                    text = "Workout Summary",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            },
            text = {
                Column {
                    // Display workout details
                    Text(
                        text = "On ${workout.date}, you trained ${workout.targetMuscle} for ${workout.lengthOfWorkout}, focusing on ${workout.styleOfTraining}.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        )
    }

    // Card to display workout details
    ElevatedCard(
        shape = RoundedCornerShape(16.dp),  // Rounded corners for visual style
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),  // Shadow for depth
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
            .clickable { showInfoDialog = true },  // Show summary dialog on card click
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface  // Consistent background color
        )
    ) {
        // Row to organize workout info and buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,  // Center content vertically
            horizontalArrangement = Arrangement.SpaceBetween  // Space content evenly
        ) {
            // Left side: Workout info
            Column(
                modifier = Modifier.weight(1f)  // Take available space
            ) {
                // Display workout date
                Text(
                    text = workout.date,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 20.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Spacer for vertical separation
                Spacer(modifier = Modifier.height(6.dp))

                // Display target muscle
                Text(
                    text = workout.targetMuscle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Right side: Buttons
            Row {
                // Edit button
                Button(
                    onClick = { onEdit(workout) },  // Trigger edit callback
                    modifier = Modifier.padding(end = 8.dp)  // Spacing between buttons
                ) {
                    Text(text = "Edit")  // Button text
                }

                // Delete button
                Button(
                    onClick = { showDeleteDialog = true },  // Show delete confirmation dialog
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(text = "Delete")  // Button text
                }
            }
        }
    }
}