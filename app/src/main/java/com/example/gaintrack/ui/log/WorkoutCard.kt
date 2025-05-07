/*
 * WorkoutCard.kt
 *
 * Purpose: Defines a composable UI component for displaying a single workout in the GainTrack app’s log screen.
 * This file creates a card that shows workout details (date and target muscle), supports selection, and provides
 * buttons for editing or deleting the workout, integrating with the LogViewModel for workout management.
 *
 * Key Components:
 * - UI: Uses ElevatedCard with conditional coloring to indicate selection status and a dialog for deletion confirmation.
 * - Interaction: Handles click events for selection, edit, and delete actions via callbacks.
 * - Data Display: Shows workout date and target muscle, with action buttons in a centered layout.
 *
 * Notes: This component is used in the LogScreen’s LazyRow for workout selection and management. The card’s
 * background color changes when selected, and the dialog ensures safe deletion with user confirmation.
 */

package com.example.gaintrack.ui.log

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gaintrack.data.workout.Workout

// Displays a card for a single workout with details and edit/delete options
@Composable
fun WorkoutCard(
    workout: Workout,                        // Workout data to display
    onClick: (Workout) -> Unit,             // Callback for handling selection
    isWorkoutSelected: (Workout) -> Boolean, // Function to check if workout is selected
    onEdit: (Workout) -> Unit,              // Callback for editing the workout
    onDelete: (Workout) -> Unit             // Callback for deleting the workout
) {
    // State to control visibility of the delete confirmation dialog
    var showDialog by remember { mutableStateOf(false) }

    // Show a confirmation dialog when deleting a workout
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },  // Close dialog on dismiss
            confirmButton = {
                // Button to confirm deletion
                Button(
                    onClick = {
                        onDelete(workout)  // Trigger delete callback
                        showDialog = false  // Close dialog
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(text = "Delete")  // Button text
                }
            },
            dismissButton = {
                // Button to cancel deletion
                Button(onClick = { showDialog = false }) {  // Close dialog
                    Text(text = "Cancel")  // Button text
                }
            },
            text = {
                // Dialog message
                Text(
                    text = "Are you sure you want to delete this workout?",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        )
    }

    // Card to display workout details
    ElevatedCard(
        shape = RoundedCornerShape(16.dp),  // Rounded corners for visual style
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),  // Shadow for depth
        colors = CardDefaults.cardColors(
            containerColor = if (isWorkoutSelected(workout)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface  // Highlight if selected
        ),
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onClick(workout) }  // Handle click to select/deselect
    ) {
        // Column to center workout details
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Display workout date
            Text(
                text = workout.date,
                fontSize = 24.sp,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
            // Display target muscle
            Text(
                text = workout.targetMuscle,
                fontSize = 20.sp,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(top = 6.dp)  // Add spacing above
            )

            // Row for edit and delete buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                // Edit button
                Button(
                    onClick = { onEdit(workout) },  // Trigger edit callback
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    modifier = Modifier.padding(top = 8.dp, end = 8.dp)  // Spacing
                ) {
                    Text(text = "Edit")  // Button text
                }
                // Delete button
                Button(
                    onClick = { showDialog = true },  // Show delete confirmation dialog
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.padding(top = 8.dp)  // Spacing
                ) {
                    Text(text = "Delete")  // Button text
                }
            }
        }
    }
}