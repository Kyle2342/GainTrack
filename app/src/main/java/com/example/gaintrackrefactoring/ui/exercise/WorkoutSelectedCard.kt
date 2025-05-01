package com.example.gaintrackrefactoring.ui.exercise

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import com.example.gaintrackrefactoring.data.workout.Workout

@Composable
fun WorkoutSelectedCard(
    workout: Workout,
    onClick: (Workout) -> Unit,
    isWorkoutSelected: (Workout) -> Boolean
) {


    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isWorkoutSelected(workout)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clickable { onClick(workout) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = workout.date,
                fontSize = 20.sp,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = workout.targetMuscle,
                fontSize = 16.sp,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

    }
}