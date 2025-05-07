/*
 * WorkoutScreen.kt
 *
 * Purpose: Defines the main UI screen for adding and managing workouts in the GainTrack app’s workout feature.
 * This file allows users to input new workout details, validate them, and view recent workouts, integrating with
 * the WorkoutViewModel for data handling and persistence.
 *
 * Key Components:
 * - UI: Uses a Column layout with text fields for entering workout details, a button to add workouts, and a LazyColumn for displaying recent workouts.
 * - Input Handling: Manages keyboard focus and navigation between text fields for date, target muscle, duration, and training style.
 * - Interaction: Supports adding, editing, and deleting workouts via callbacks, with a dialog for editing existing workouts.
 * - Data Display: Shows validation errors, a loading indicator, and a list of recent workouts or a placeholder if none exist.
 *
 * Notes: This screen is central to the workout feature, enabling users to log new workouts and manage existing ones.
 * The clickable Box clears focus when tapping outside text fields, and the EditWorkoutDialog integrates seamlessly for editing.
 */

package com.example.gaintrack.ui.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextFieldDefaults

// Displays the main screen for adding and managing workouts
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(
    viewModel: WorkoutViewModel  // ViewModel for workout data and logic
) {
    // Focus requesters for text field navigation
    val (dateTf, targetMuscleTf, lengthOfWorkoutTf, styleOfTrainingTf) = remember { FocusRequester.createRefs() }
    // Access keyboard controller to hide keyboard
    val keyboardController = LocalSoftwareKeyboardController.current
    // Access focus manager to clear focus
    val focusManager = LocalFocusManager.current

    // Auto-focus the date field on screen load
    LaunchedEffect(true) {
        dateTf.requestFocus()  // Request focus for date field
    }

    // Main container with clickable background to clear focus
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                indication = null, // No ripple animation
                interactionSource = remember { MutableInteractionSource() }
            ) {
                focusManager.clearFocus()  // Clear focus when tapping outside
            }
    ) {
        // Column for screen content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()  // Fill available space
        ) {
            // Screen title
            Text(
                text = "New Workout",
                fontSize = 36.sp,
                modifier = Modifier
                    .padding(16.dp)
                    .focusRequester(dateTf)  // Associate with date field focus
            )

            // Text field for workout date
            OutlinedTextField(
                value = viewModel.date,
                onValueChange = { viewModel.date = it },  // Update date state
                placeholder = { Text("e.g. 04-25-2025") },
                singleLine = true,
                modifier = Modifier
                    .padding(16.dp)
                    .focusRequester(dateTf),
                label = { Text("Date") },
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface,
                    cursorColor = MaterialTheme.colorScheme.onSurface,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedLabelColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurface,
                    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurface
                ),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Text
                ),
                keyboardActions = KeyboardActions(
                    onNext = { targetMuscleTf.requestFocus() }  // Move to target muscle field
                )
            )

            // Text field for target muscle(s)
            OutlinedTextField(
                value = viewModel.targetMuscle,
                onValueChange = { viewModel.targetMuscle = it },  // Update target muscle state
                placeholder = { Text("e.g. Back, Chest, Arms") },
                singleLine = true,
                modifier = Modifier
                    .padding(16.dp)
                    .focusRequester(targetMuscleTf),
                label = { Text("Target Muscle(s)") },
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface,
                    cursorColor = MaterialTheme.colorScheme.onSurface,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedLabelColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurface,
                    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurface
                ),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Text
                ),
                keyboardActions = KeyboardActions(
                    onNext = { lengthOfWorkoutTf.requestFocus() }  // Move to duration field
                )
            )

            // Text field for workout duration
            OutlinedTextField(
                value = viewModel.lengthOfWorkout,
                onValueChange = { viewModel.lengthOfWorkout = it },  // Update duration state
                placeholder = { Text("e.g. 1:30, 1 hour, 30 mins") },
                singleLine = true,
                modifier = Modifier
                    .padding(16.dp)
                    .focusRequester(lengthOfWorkoutTf),
                label = { Text("Duration") },
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface,
                    cursorColor = MaterialTheme.colorScheme.onSurface,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedLabelColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurface,
                    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurface
                ),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Text
                ),
                keyboardActions = KeyboardActions(
                    onNext = { styleOfTrainingTf.requestFocus() }  // Move to training style field
                )
            )

            // Text field for training style
            OutlinedTextField(
                value = viewModel.styleOfTraining,
                onValueChange = { viewModel.styleOfTraining = it },  // Update training style state
                placeholder = { Text("e.g. Strength, Hypertrophy") },
                singleLine = true,
                modifier = Modifier
                    .padding(16.dp)
                    .focusRequester(styleOfTrainingTf),
                label = { Text("Training Style") },
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface,
                    cursorColor = MaterialTheme.colorScheme.onSurface,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedLabelColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurface,
                    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurface
                ),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Done,
                    keyboardType = KeyboardType.Text
                ),
                keyboardActions = KeyboardActions(
                    onDone = { keyboardController?.hide() }  // Hide keyboard
                )
            )

            // Button to add new workout
            Button(
                onClick = {
                    if (viewModel.validateInputs()) {
                        viewModel.addWorkout()  // Add workout if inputs are valid
                    }
                },
                modifier = Modifier.padding(16.dp)
            ) {
                Text("Add")  // Button text
            }

            // Display error message if present
            viewModel.errorMessage?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            // Box for recent workouts list
            Box(
                modifier = Modifier.padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                if (viewModel.workouts.isNotEmpty()) {
                    // List of recent workouts
                    LazyColumn {
                        items(viewModel.workouts) { workout ->
                            WorkoutCard(
                                workout = workout,
                                onDelete = viewModel::deleteWorkout,  // Handle workout deletion
                                onEdit = viewModel::onEdit  // Handle workout edit
                            )
                        }
                    }
                } else {
                    // Placeholder for empty workout list
                    Text(
                        "No Recent Workouts",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            }

            // Show edit dialog if a workout is being edited
            viewModel.workoutBeingEdited?.let { workout ->
                EditWorkoutDialog(
                    workout = workout,
                    onDismiss = viewModel::onDismiss,  // Close dialog
                    onSave = viewModel::onSave  // Save edited workout
                )
            }
        }

        // Show loading indicator if data is being fetched
        if (viewModel.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()  // Loading spinner
            }
        }
    }
}