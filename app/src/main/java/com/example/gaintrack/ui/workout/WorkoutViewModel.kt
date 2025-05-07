/*
 * WorkoutViewModel.kt
 *
 * Purpose: Manages data and business logic for the GainTrack app’s workout screen, handling the creation,
 * editing, deletion, and display of workouts. This file integrates with the Room database for data persistence
 * and provides notifications for user actions.
 *
 * Key Components:
 * - Data Management: Uses Room DAOs to perform Create, Read, Update, Delete operations on workouts.
 * - State Management: Maintains UI state for input fields, workout list, editing status, errors, and loading.
 * - Validation: Validates user inputs for date, target muscle, duration, and training style against predefined formats and lists.
 * - Notifications: Triggers notifications for workout actions (add, edit, delete) via NotificationHelper.
 * - Asynchronous Operations: Uses viewModelScope and Flows for non-blocking database queries.
 *
 * Notes: This ViewModel powers the WorkoutScreen, enabling users to add, edit, and delete workouts. The validation
 * logic ensures data consistency, and Flows provide real-time updates to the workout list.
 */

package com.example.gaintrack.ui.workout

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gaintrack.data.DatabaseProvider
import com.example.gaintrack.data.UserPrefs
import com.example.gaintrack.data.workout.Workout
import com.example.gaintrack.worker.NotificationHelper
import kotlinx.coroutines.launch

// ViewModel for managing workout screen data and logic
class WorkoutViewModel(app: Application) : AndroidViewModel(app) {
    // Retrieve the current user's ID from shared preferences
    private val currentUserId: Int
        get() = UserPrefs.getUserId(getApplication())

    // Initialize Room database instance
    private val db = DatabaseProvider.getDatabase(app)

    // UI input states for new workout
    var date by mutableStateOf("")  // Workout date
    var targetMuscle by mutableStateOf("")  // Target muscle(s)
    var lengthOfWorkout by mutableStateOf("")  // Workout duration
    var styleOfTraining by mutableStateOf("")  // Training style
    var description by mutableStateOf("")  // Workout description

    // State for list of workouts
    var workouts by mutableStateOf<List<Workout>>(emptyList())

    // State for workout currently being edited
    var workoutBeingEdited by mutableStateOf<Workout?>(null)

    // State for validation error messages
    var errorMessage by mutableStateOf<String?>(null)

    // State for loading indicator during async operations
    var isLoading by mutableStateOf(false)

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

    // Initialize ViewModel by fetching workouts
    init {
        fetchWorkouts()  // Load available workouts
    }

    // Fetch workouts for the current user from the database
    fun fetchWorkouts() {
        viewModelScope.launch {
            isLoading = true  // Activate loading indicator
            // Use Flow to collect real-time updates from the database
            db.workoutDao().getWorkoutsByUserId(currentUserId)
                .collect { workoutList ->
                    workouts = workoutList.reversed()  // Reverse list for newest first
                    isLoading = false  // Deactivate loading indicator
                }
        }
    }

    // Clear input fields after adding a workout
    fun clearInputs() {
        date = ""
        targetMuscle = ""
        lengthOfWorkout = ""
        styleOfTraining = ""
        description = ""
        errorMessage = null  // Clear error message
    }

    // Add a new workout to the database
    fun addWorkout() {
        val newWorkout = Workout(
            date = date,
            targetMuscle = targetMuscle,
            lengthOfWorkout = lengthOfWorkout,
            styleOfTraining = styleOfTraining,
            description = description,
            userId = currentUserId
        )
        viewModelScope.launch {
            isLoading = true  // Activate loading indicator
            db.workoutDao().insert(newWorkout)  // Insert new workout
            fetchWorkouts()  // Refresh workout list
            NotificationHelper.showWorkoutNotification(
                context = getApplication(),
                workout = newWorkout,
                action = NotificationHelper.WorkoutAction.ADDED
            )  // Show notification
            isLoading = false  // Deactivate loading indicator
        }
        clearInputs()  // Reset input fields
    }

    // Delete a workout from the database
    fun deleteWorkout(workout: Workout) {
        viewModelScope.launch {
            isLoading = true  // Activate loading indicator
            db.workoutDao().delete(workout)  // Remove workout
            NotificationHelper.showWorkoutNotification(
                context = getApplication(),
                workout = workout,
                action = NotificationHelper.WorkoutAction.DELETED
            )  // Show notification
            isLoading = false  // Deactivate loading indicator
        }
    }

    // Initiate editing of a workout
    fun onEdit(workout: Workout) {
        workoutBeingEdited = workout  // Set workout to be edited
    }

    // Update an existing workout in the database
    fun updateWorkout(updatedWorkout: Workout) {
        viewModelScope.launch {
            isLoading = true  // Activate loading indicator
            db.workoutDao().update(updatedWorkout)  // Update workout
            NotificationHelper.showWorkoutNotification(
                context = getApplication(),
                workout = updatedWorkout,
                action = NotificationHelper.WorkoutAction.EDITED
            )  // Show notification
            isLoading = false  // Deactivate loading indicator
        }
    }

    // Dismiss the edit dialog
    fun onDismiss() {
        workoutBeingEdited = null  // Clear editing state
    }

    // Save changes to an edited workout
    fun onSave(updatedWorkout: Workout) {
        updateWorkout(updatedWorkout)  // Update workout in database
        workoutBeingEdited = null  // Clear editing state
    }

    // Validate input fields for adding a new workout
    fun validateInputs(): Boolean {
        errorMessage = null  // Reset error message

        // Check if date is empty
        if (date.isBlank()) {
            errorMessage = "Please enter a workout date."
            return false
        }

        // Validate date format (MM-DD-YYYY)
        val regex = """^\d{2}-\d{2}-\d{4}$""".toRegex()
        if (!regex.matches(date)) {
            errorMessage = "Date must be in MM-DD-YYYY format."
            return false
        }

        // Parse and validate date components
        val parts = date.split("-")
        val month = parts[0].toIntOrNull()
        val day = parts[1].toIntOrNull()
        val year = parts[2].toIntOrNull()

        if (month == null || month < 1 || month > 12) {
            errorMessage = "Month must be between 01 and 12."
            return false
        }

        if (day == null || day < 1 || day > 31) {
            errorMessage = "Day must be between 01 and 31."
            return false
        }

        if (year == null || year < 2020 || year > 2030) {
            errorMessage = "Year must be between 2020 and 2030."
            return false
        }

        // Check if target muscle is empty
        if (targetMuscle.isBlank()) {
            errorMessage = "Please specify at least one target muscle."
            return false
        }
        // Validate target muscle(s)
        if (!isValidTargetMuscle(targetMuscle)) {
            errorMessage = "Enter valid muscle groups, separated by commas."
            return false
        }

        // Check if workout duration is empty
        if (lengthOfWorkout.isBlank()) {
            errorMessage = "Please enter the workout duration."
            return false
        }
        // Validate workout duration format
        if (!isValidLength(lengthOfWorkout)) {
            errorMessage = "Workout duration format is invalid."
            return false
        }

        // Check if training style is empty
        if (styleOfTraining.isBlank()) {
            errorMessage = "Please enter the style of training."
            return false
        }
        // Validate training style
        if (!isValidTrainingStyle(styleOfTraining)) {
            errorMessage = "Style of training is not recognized."
            return false
        }

        // No validation errors
        return true
    }

    // Check if the workout duration format is valid
    fun isValidLength(length: String): Boolean {
        val trimmed = length.trim()
        // Accepts formats like "30 min", "1 hour", or "1:30"
        val withUnits = Regex("""^\d+\s*(min|mins|minutes|hr|hrs|hour|hours)$""", RegexOption.IGNORE_CASE)
        val timeFormat = Regex("""^\d{1,2}:\d{2}$""")
        return withUnits.matches(trimmed) || timeFormat.matches(trimmed)
    }

    // Check if target muscles are valid
    fun isValidTargetMuscle(muscles: String): Boolean {
        // Split comma-separated muscles and validate against predefined list
        val muscleList = muscles.lowercase().split(",").map { it.trim() }.filter { it.isNotEmpty() }
        return muscleList.isNotEmpty() && muscleList.all { it in validMuscles }
    }

    // Check if training style is valid
    fun isValidTrainingStyle(style: String): Boolean {
        // Validate against predefined list of training styles
        val trimmed = style.lowercase().trim()
        return trimmed in validTrainingStyles
    }
}