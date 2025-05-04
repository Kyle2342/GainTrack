package com.example.gaintrackrefactoring.ui.workout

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
import com.example.gaintrackrefactoring.data.workout.Workout

// Valid options for target muscles and training styles (defined at top level)
val validMuscles = listOf(
    "neck", "traps", "shoulders", "front deltoid", "side deltoid", "rear deltoid", "rotator cuff", "arms", "biceps", "triceps", "forearms", "chest", "upper chest", "lower chest", "serratus", "back", "upper back", "mid back", "lower back", "lats", "rhomboids", "erector spinae", "core", "abs", "obliques", "transverse abdominis", "glutes", "gluteus maximus", "gluteus medius", "gluteus minimus", "hip flexors", "legs", "quads", "hamstrings", "adductors", "abductors", "calves", "tibialis anterior"
).map { it.lowercase() }

val validTrainingStyles = listOf(
    "strength", "hypertrophy", "endurance", "powerlifting", "bodybuilding", "olympic lifting", "circuit training", "high intensity interval training", "low intensity steady state", "crossfit", "functional training", "calisthenics", "plyometrics", "mobility", "flexibility", "yoga", "pilates", "core training", "rehabilitation", "sport-specific", "cardio", "strongman", "metabolic conditioning", "powerbuilding", "tabata", "resistance bands", "bodyweight training", "machine-based training", "free weight training", "kettlebell training", "suspension training"
).map { it.lowercase() }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditWorkoutDialog(
    workout: Workout,
    onDismiss: () -> Unit,
    onSave: (Workout) -> Unit
) {
    var date by remember { mutableStateOf(workout.date) }
    var targetMuscle by remember { mutableStateOf(workout.targetMuscle) }
    var lengthOfWorkout by remember { mutableStateOf(workout.lengthOfWorkout) }
    var styleOfTraining by remember { mutableStateOf(workout.styleOfTraining) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val (dateTf, targetMuscleTf, lengthOfWorkoutTf, styleOfTrainingTf) = remember { FocusRequester.createRefs() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(true) {
        dateTf.requestFocus()
    }

    AlertDialog(
        onDismissRequest = { onDismiss() },
        confirmButton = {
            Button(onClick = {
                val updatedWorkout = workout.copy(
                    date = date,
                    targetMuscle = targetMuscle,
                    lengthOfWorkout = lengthOfWorkout,
                    styleOfTraining = styleOfTraining
                )

                val validationError = validateInputs(updatedWorkout)
                if (validationError == null) {
                    onSave(updatedWorkout)
                } else {
                    errorMessage = validationError
                }
            }) {
                Text("Save")
            }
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
        title = { Text("Edit Workout") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Display error message if present
                errorMessage?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    placeholder = { Text("e.g. 04-25-2025") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().focusRequester(dateTf),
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
                    keyboardActions = KeyboardActions(onNext = { targetMuscleTf.requestFocus() })
                )

                OutlinedTextField(
                    value = targetMuscle,
                    onValueChange = { targetMuscle = it },
                    placeholder = { Text("e.g. Back, Chest, Arms") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().focusRequester(targetMuscleTf),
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
                    keyboardActions = KeyboardActions(onNext = { lengthOfWorkoutTf.requestFocus() })
                )

                OutlinedTextField(
                    value = lengthOfWorkout,
                    onValueChange = { lengthOfWorkout = it },
                    placeholder = { Text("e.g. 1:30, 1 hour, 30 mins") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().focusRequester(lengthOfWorkoutTf),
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
                    keyboardActions = KeyboardActions(onNext = { styleOfTrainingTf.requestFocus() })
                )

                OutlinedTextField(
                    value = styleOfTraining,
                    onValueChange = { styleOfTraining = it },
                    placeholder = { Text("e.g. Strength, Hypertrophy") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().focusRequester(styleOfTrainingTf),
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
                        onDone = { keyboardController?.hide() }
                    )
                )
            }
        }
    )
}

// Validation function (returns error message or null if valid)
private fun validateInputs(workout: Workout): String? {
    // Validate date
    if (workout.date.isBlank()) {
        return "Please enter a workout date."
    }

    // Check date format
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

    // Validate target muscle
    if (workout.targetMuscle.isBlank()) {
        return "Please specify at least one target muscle."
    }
    if (!isValidTargetMuscle(workout.targetMuscle)) {
        return "Enter valid muscle groups, separated by commas."
    }

    // Validate length of workout
    if (workout.lengthOfWorkout.isBlank()) {
        return "Please enter the workout duration."
    }
    if (!isValidLength(workout.lengthOfWorkout)) {
        return "Workout duration format is invalid."
    }

    // Validate style of training
    if (workout.styleOfTraining.isBlank()) {
        return "Please enter the style of training"
    }
    if (!isValidTrainingStyle(workout.styleOfTraining)) {
        return "Style of training is not recognized."
    }

    // No errors
    return null
}


private fun isValidLength(length: String): Boolean {
    val trimmed = length.trim()
    val withUnits = Regex("""^\d+\s*(min|mins|minutes|hr|hrs|hour|hours)$""", RegexOption.IGNORE_CASE)
    val timeFormat = Regex("""^\d{1,2}:\d{2}$""")
    return withUnits.matches(trimmed) || timeFormat.matches(trimmed)
}

private fun isValidTargetMuscle(muscles: String): Boolean {
    val muscleList = muscles.lowercase().split(",").map { it.trim() }.filter { it.isNotEmpty() }
    return muscleList.isNotEmpty() && muscleList.all { it in validMuscles }
}

private fun isValidTrainingStyle(style: String): Boolean {
    val trimmed = style.lowercase().trim()
    return trimmed in validTrainingStyles
}