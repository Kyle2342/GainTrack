/*
 * ExerciseScreen.kt
 *
 * Purpose: Defines the main UI screen for adding, viewing, and managing exercises in the GainTrack app.
 * This file provides a form for inputting new exercises, selecting workouts, and displaying a list of recent
 * exercises, integrating with the ExerciseViewModel for data handling and validation.
 *
 * Key Components:
 * - UI: Uses a Column layout with text fields for exercise details, a LazyRow for workout selection, and a LazyColumn for exercise cards.
 * - Input Handling: Manages keyboard focus and validation for exercise name, sets, reps, and weight inputs.
 * - Data Display: Shows recent exercises via ExerciseCard and workouts via WorkoutCard, with loading states and error messages.
 * - Interaction: Supports adding exercises, selecting workouts, and editing/deleting via dialogs.
 *
 * Notes: This screen is central to the exercise tracking feature, ensuring a smooth user experience for inputting
 * and managing exercises. Keyboard focus management and click-to-dismiss enhance usability on mobile devices.
 */

package com.example.gaintrack.ui.exercise

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.sp

// Displays the main screen for adding, viewing, and managing exercises
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseScreen(
    viewModel: ExerciseViewModel,  // ViewModel for exercise data and logic
) {
    // Create focus requesters for text fields to manage keyboard navigation
    val (nameTf, setTf, repTf, weightTf) = remember { FocusRequester.createRefs() }
    // Access keyboard controller to hide keyboard
    val keyboardController = LocalSoftwareKeyboardController.current
    // Access focus manager to clear focus
    val focusManager = LocalFocusManager.current
    // Auto-focus the name text field on screen load
    LaunchedEffect(true) {
        nameTf.requestFocus()  // Request focus for exercise name field
    }

    // Box to handle click-to-dismiss keyboard
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                indication = null, // No ripple animation
                interactionSource = remember { MutableInteractionSource() }
            ) {
                focusManager.clearFocus()  // Clear focus when clicking outside
            }
    ) {
        // Main column for screen content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()  // Fill available space
        ) {
            // Screen title
            Text(
                text = "New Exercise",
                fontSize = 36.sp,
                modifier = Modifier
                    .padding(16.dp)
                    .focusRequester(nameTf)  // Associate with name field focus
            )

            // Text field for exercise name
            OutlinedTextField(
                value = viewModel.name,
                onValueChange = { viewModel.name = it },  // Update ViewModel
                placeholder = { Text("Exercise Name") },
                singleLine = true,
                modifier = Modifier.padding(16.dp).focusRequester(nameTf),
                label = { Text("Exercise Name") },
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
                keyboardActions = KeyboardActions(onNext = { setTf.requestFocus() })  // Move to sets field
            )

            // Row for sets, reps, and weight inputs
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
            ) {
                // Text field for sets
                OutlinedTextField(
                    value = viewModel.sets,
                    onValueChange = { viewModel.sets = it },  // Update ViewModel
                    placeholder = { Text("Sets") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(setTf)
                        .padding(16.dp),
                    label = { Text("Sets") },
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
                        keyboardType = KeyboardType.Number
                    ),
                    keyboardActions = KeyboardActions(onNext = { repTf.requestFocus() })  // Move to reps field
                )

                // Text field for reps
                OutlinedTextField(
                    value = viewModel.reps,
                    onValueChange = { viewModel.reps = it },  // Update ViewModel
                    placeholder = { Text("Reps") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(repTf)
                        .padding(16.dp),
                    label = { Text("Reps") },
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
                        keyboardType = KeyboardType.Number
                    ),
                    keyboardActions = KeyboardActions(onNext = { weightTf.requestFocus() })  // Move to weight field
                )

                // Text field for weight
                OutlinedTextField(
                    value = viewModel.weight,
                    onValueChange = { viewModel.weight = it },  // Update ViewModel
                    placeholder = { Text("Weight (lb)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).focusRequester(weightTf).padding(16.dp),
                    label = { Text("Weight") },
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
                        keyboardType = KeyboardType.Number
                    ),
                    keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() })  // Hide keyboard
                )
            }

            // Display message if no workouts are available
            if (viewModel.workouts.isEmpty()) {
                Text(
                    text = "No Workouts Found\nCreate New Workout",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                // Column for workout selection and add button
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Horizontal list of workout cards
                    LazyRow {
                        items(viewModel.workouts) { workout ->
                            WorkoutCard(
                                workout = workout,
                                onClick = viewModel::onClick,  // Handle workout selection
                                isWorkoutSelected = viewModel::isWorkoutSelected  // Check if selected
                            )
                        }
                    }
                }

                // Button to add a new exercise
                Button(
                    onClick = {
                        if (viewModel.validateInputs()) {
                            viewModel.addExercise()  // Add exercise if inputs are valid
                        }
                    },
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("Add")  // Button text
                }
            }

            // Display error message if present and workouts exist
            if (viewModel.workouts.isNotEmpty()) {
                viewModel.errorMessage?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }

            // Display list of recent exercises or a placeholder
            Box(
                modifier = Modifier
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                if (viewModel.exercises.isNotEmpty()) {
                    // Vertical list of exercise cards
                    LazyColumn {
                        items(viewModel.exercises) { exercise ->
                            ExerciseCard(
                                exercise = exercise,
                                onDelete = viewModel::deleteExercise,  // Handle deletion
                                onEdit = viewModel::onEdit,           // Handle edit
                                workoutIDToDate = viewModel::workoutIDToDate  // Convert workout ID to date
                            )
                        }
                    }
                } else {
                    // Placeholder for no exercises
                    Text("No Recent Exercises", style = MaterialTheme.typography.headlineSmall)
                }
            }

            // Show edit dialog if an exercise is being edited
            viewModel.exerciseBeingEdited?.let { exercise ->
                EditExerciseDialog(
                    exercise = exercise,
                    onDismiss = viewModel::onDismiss,  // Close dialog
                    onSave = viewModel::onSave        // Save edited exercise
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