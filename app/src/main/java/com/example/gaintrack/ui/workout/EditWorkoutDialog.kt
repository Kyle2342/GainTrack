/*
 * EditWorkoutDialog.kt
 *
 * Purpose: Defines a composable UI dialog for editing workout details in the GainTrack app. This file allows
 * users to modify a workout’s date, target muscle, duration, and training style, with input validation to ensure
 * data integrity.
 *
 * Key Components:
 * - UI: Uses an AlertDialog with text fields for editing workout attributes and buttons for saving or canceling.
 * - Input Handling: Manages keyboard focus and validation for date, target muscle, duration, and training style.
 * - Validation: Checks inputs against predefined lists (muscles, training styles) and formats (date, duration).
 * - Data Management: Updates workout data via a callback when inputs are valid.
 *
 * Notes: This dialog is used in the log screen for editing workouts. It ensures user inputs are valid before saving,
 * displaying error messages for invalid entries. The predefined lists of valid muscles and training styles enforce
 * consistency in workout data.
 */

package com.example.gaintrack.ui.workout

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.gaintrack.data.workout.Workout

// Predefined lists of valid muscle groups and training styles
val validMuscles = listOf(
    "neck", "traps", "shoulders", "front deltoid", "side deltoid", "rear deltoid", "rotator cuff", "arms", "biceps",
    "triceps", "forearms", "chest", "upper chest", "lower chest", "serratus", "back", "upper back", "mid back",
    "lower back", "lats", "rhomboids", "erector spinae", "core", "abs", "obliques", "transverse abdominis", "glutes",
    "gluteus maximus", "gluteus medius", "gluteus minimus", "hip flexors", "legs", "quads", "hamstrings", "adductors",
    "abductors", "calves", "tibialis anterior"
).map { it.lowercase() }

val validTrainingStyles = listOf(
    "strength", "hypertrophy", "endurance", "powerlifting", "bodybuilding", "olympic lifting", "circuit training",
    "high intensity interval training", "low intensity steady state", "crossfit", "functional training",
    "calisthenics", "plyometrics", "mobility", "flexibility", "yoga", "pilates", "core training", "rehabilitation",
    "sport-specific", "cardio", "strongman", "metabolic conditioning", "powerbuilding", "tabata", "resistance bands",
    "bodyweight training", "machine-based training", "free weight training", "kettlebell training", "suspension training"
).map { it.lowercase() }

// Dialog for editing workout details
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditWorkoutDialog(
    workout: Workout,              // Workout data to edit
    onDismiss: () -> Unit,        // Callback to dismiss the dialog
    onSave: (Workout) -> Unit     // Callback to save the updated workout
) {
    // State for workout input fields
    var date by remember { mutableStateOf(workout.date) }
    var targetMuscle by remember { mutableStateOf(workout.targetMuscle) }
    var lengthOfWorkout by remember { mutableStateOf(workout.lengthOfWorkout) }
    var styleOfTraining by remember { mutableStateOf(workout.styleOfTraining) }
    // State for validation error messages
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Focus requesters for text field navigation
    val (dateTf, targetMuscleTf, lengthOfWorkoutTf, styleOfTrainingTf) = remember { FocusRequester.createRefs() }
    // Access keyboard controller to hide keyboard
    val keyboardController = LocalSoftwareKeyboardController.current

    // Auto-focus the date field on dialog open
    LaunchedEffect(true) {
        dateTf.requestFocus()  // Request focus for date field
    }

    // Dialog for editing workout details
    AlertDialog(
        onDismissRequest = { onDismiss() },  // Close dialog on dismiss
        confirmButton = {
            // Button to save changes
            Button(onClick = {
                // Create updated workout object
                val updatedWorkout = workout.copy(
                    date = date,
                    targetMuscle = targetMuscle,
                    lengthOfWorkout = lengthOfWorkout,
                    styleOfTraining = styleOfTraining
                )

                // Validate inputs
                val validationError = validateInputs(updatedWorkout)
                if (validationError == null) {
                    onSave(updatedWorkout)  // Save if valid
                } else {
                    errorMessage = validationError  // Show error if invalid
                }
            }) {
                Text("Save")  // Button text
            }
        },
        dismissButton = {
            // Button to cancel editing
            Button(
                onClick = { onDismiss() },  // Close dialog
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                )
            ) {
                Text("Cancel")  // Button text
            }
        },
        title = { Text("Edit Workout") },  // Dialog title
        text = {
            // Column for input fields
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)  // Space between fields
            ) {
                // Display error message if present
                errorMessage?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                // Text field for workout date
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },  // Update date state
                    placeholder = { Text("e.g. 04-25-2025") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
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
                    value = targetMuscle,
                    onValueChange = { targetMuscle = it },  // Update target muscle state
                    placeholder = { Text("e.g. Back, Chest, Arms") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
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

                // Text field for length of workout
                OutlinedTextField(
                    value = lengthOfWorkout,
                    onValueChange = { lengthOfWorkout = it },  // Update duration state
                    placeholder = { Text("e.g. 1:30, 1 hour, 30 mins") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(lengthOfWorkoutTf),
                    label = { Text("Length of Workout") },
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

                // Text field for style of training
                OutlinedTextField(
                    value = styleOfTraining,
                    onValueChange = { styleOfTraining = it },  // Update training style state
                    placeholder = { Text("e.g. Strength, Hypertrophy") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(styleOfTrainingTf),
                    label = { Text("Style of Training") },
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
            }
        }
    )
}

// Validates workout inputs, returning an error message or null if valid
private fun validateInputs(workout: Workout): String? {
    // Check if date is empty
    if (workout.date.isBlank()) {
        return "Please enter a workout date."
    }

    // Validate date format (MM-DD-YYYY)
    val regex = """^\d{2}-\d{2}-\d{4}$""".toRegex()
    if (!regex.matches(workout.date)) {
        return "Date must be in MM-DD-YYYY format."
    }

    // Parse and validate date components
    val parts = workout.date.split("-")
    val month = parts[0].toIntOrNull()
    val day = parts[1].toIntOrNull()
    val year = parts[2].toIntOrNull()

    if (month == null || month < 1 || month > 12) {
        return "Month must be between 01 and 12."
    }

    if (day == null || day < 1 || day > 31) {
        return "Day must be between 01 and 31."
    }

    if (year == null || year < 2020 || year > 2030) {
        return "Year must be between 2020 and 2030."
    }

    // Check if target muscle is empty
    if (workout.targetMuscle.isBlank()) {
        return "Please specify at least one target muscle."
    }
    // Validate target muscle(s)
    if (!isValidTargetMuscle(workout.targetMuscle)) {
        return "Enter valid muscle groups, separated by commas."
    }

    // Check if workout duration is empty
    if (workout.lengthOfWorkout.isBlank()) {
        return "Please enter the workout duration."
    }
    // Validate workout duration format
    if (!isValidLength(workout.lengthOfWorkout)) {
        return "Workout duration format is invalid."
    }

    // Check if training style is empty
    if (workout.styleOfTraining.isBlank()) {
        return "Please enter the style of training"
    }
    // Validate training style
    if (!isValidTrainingStyle(workout.styleOfTraining)) {
        return "Style of training is not recognized."
    }

    // No validation errors
    return null
}

// Checks if the workout duration format is valid
private fun isValidLength(length: String): Boolean {
    val trimmed = length.trim()
    // Accepts formats like "30 min", "1 hour", or "1:30"
    val withUnits = Regex("""^\d+\s*(min|mins|minutes|hr|hrs|hour|hours)$""", RegexOption.IGNORE_CASE)
    val timeFormat = Regex("""^\d{1,2}:\d{2}$""")
    return withUnits.matches(trimmed) || timeFormat.matches(trimmed)
}

// Checks if target muscles are valid
private fun isValidTargetMuscle(muscles: String): Boolean {
    // Split comma-separated muscles and validate against predefined list
    val muscleList = muscles.lowercase().split(",").map { it.trim() }.filter { it.isNotEmpty() }
    return muscleList.isNotEmpty() && muscleList.all { it in validMuscles }
}

// Checks if training style is valid
private fun isValidTrainingStyle(style: String): Boolean {
    // Validate against predefined list of training styles
    val trimmed = style.lowercase().trim()
    return trimmed in validTrainingStyles
}