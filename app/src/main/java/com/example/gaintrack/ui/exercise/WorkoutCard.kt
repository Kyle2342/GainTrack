/*
 * WorkoutCard.kt
 *
 * Purpose: Defines a composable UI component for displaying a single workout in the GainTrack app.
 * This file creates a card that shows workout details (date and target muscle) and supports selection,
 * integrating with the ExerciseViewModel for workout selection in the exercise tracking feature.
 *
 * Key Components:
 * - UI: Uses ElevatedCard with conditional coloring to indicate selection status.
 * - Interaction: Handles click events to select or deselect a workout via a callback.
 * - Data Display: Shows workout date and target muscle in a centered column layout.
 *
 * Notes: This component is used in the ExerciseScreen’s LazyRow for workout selection, providing
 * visual feedback when a workout is selected by changing the card’s background color.
 */

package com.example.gaintrack.ui.exercise

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gaintrack.data.workout.Workout

// Displays a card for a single workout with date and target muscle
@Composable
fun WorkoutCard(
    workout: Workout,                        // Workout data to display
    onClick: (Workout) -> Unit,             // Callback for handling click events
    isWorkoutSelected: (Workout) -> Boolean  // Function to check if workout is selected
) {
    // Card to display workout details
    ElevatedCard(
        shape = RoundedCornerShape(16.dp),  // Rounded corners for visual style
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),  // Shadow for depth
        colors = CardDefaults.cardColors(
            containerColor = if (isWorkoutSelected(workout)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface  // Highlight if selected
        ),
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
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
                fontSize = 20.sp,
                style = MaterialTheme.typography.titleMedium
            )
            // Display target muscle
            Text(
                text = workout.targetMuscle,
                fontSize = 16.sp,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 6.dp)  // Add spacing above
            )
        }
    }
}