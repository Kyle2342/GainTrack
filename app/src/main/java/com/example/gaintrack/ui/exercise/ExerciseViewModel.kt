/*
 * ExerciseViewModel.kt
 *
 * Purpose: Manages exercise-related data and business logic for the GainTrack app’s exercise tracking feature.
 * This file handles CRUD operations for exercises, workout selection, input validation, and notifications,
 * integrating with the Room database for data persistence and real-time UI updates.
 *
 * Key Components:
 * - Data Management: Uses Room DAOs to perform Create, Read, Update, Delete operations on exercises and workouts.
 * - State Management: Maintains UI state for input fields, selected workout, exercise list, and loading status.
 * - Validation: Validates exercise inputs against a predefined list of valid names and numeric constraints.
 * - Notifications: Triggers notifications for exercise actions (add, edit, delete) via NotificationHelper.
 * - Asynchronous Operations: Uses viewModelScope and Flows for non-blocking database queries.
 *
 * Notes: This ViewModel powers the ExerciseScreen, ensuring data integrity through validation and providing
 * feedback via notifications and error messages. Flows enable real-time UI updates from database changes.
 */

package com.example.gaintrack.ui.exercise

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gaintrack.data.DatabaseProvider
import com.example.gaintrack.data.UserPrefs
import com.example.gaintrack.data.exercise.Exercise
import com.example.gaintrack.data.workout.Workout
import com.example.gaintrack.worker.NotificationHelper
import kotlinx.coroutines.launch
import kotlin.String

// ViewModel for managing exercise data and logic for the ExerciseScreen
class ExerciseViewModel(app: Application) : AndroidViewModel(app) {
    // Retrieve the current user's ID from shared preferences
    private val currentUserId: Int
        get() = UserPrefs.getUserId(getApplication())

    // Initialize Room database instance
    private val db = DatabaseProvider.getDatabase(app)

    // State for exercise input fields
    var name by mutableStateOf("")           // Exercise name input
    var sets by mutableStateOf("")           // Number of sets input
    var reps by mutableStateOf("")           // Number of reps input
    var weight by mutableStateOf("")         // Weight used input
    var workoutId by mutableStateOf<Int?>(null)  // ID of selected workout

    // State for the currently selected workout
    var workout by mutableStateOf<Workout?>(null)  // Selected workout object

    // State for validation error messages
    var errorMessage by mutableStateOf<String?>(null)

    // State for list of recent exercises
    var exercises by mutableStateOf<List<Exercise>>(emptyList())

    // State for exercise currently being edited
    var exerciseBeingEdited by mutableStateOf<Exercise?>(null)

    // State for list of available workouts
    var workouts by mutableStateOf<List<Workout>>(emptyList())

    // State for loading indicator during async operations
    var isLoading by mutableStateOf(false)

    // List of valid exercise names for input validation
    val validExercises = listOf(
        "bench", "bench press", "incline bench press", "decline bench press", "flat bench press", "dumbbell bench press",
        "incline dumbbell press", "decline dumbbell press", "smith bench press", "smith incline press", "close grip bench press",
        "spoto press", "push-up", "wide push-up", "diamond push-up", "archer push-up", "deficit push-up", "clap push-up",
        "banded push-up", "resistance push-up", "machine chest press", "pec deck", "cable chest fly", "low to high cable fly",
        "high to low cable fly", "dumbbell fly", "incline dumbbell fly", "decline dumbbell fly", "chest dip", "assisted dip", "ring dip",
        "shoulder press", "overhead press", "dumbbell shoulder press", "seated dumbbell press", "barbell overhead press",
        "arnold press", "machine shoulder press", "smith overhead press", "military press", "landmine press", "behind the neck press",
        "cable shoulder press", "lateral raise", "dumbbell lateral raise", "cable lateral raise", "machine lateral raise",
        "seated lateral raise", "lying lateral raise", "front raise", "barbell front raise", "plate front raise", "cable front raise",
        "rear delt fly", "reverse pec deck", "bent-over rear delt fly", "cable rear delt fly", "face pull", "upright row",
        "barbell upright row", "dumbbell upright row",
        "pull-up", "chin-up", "neutral grip pull-up", "wide grip pull-up", "assisted pull-up", "banded pull-up", "weighted pull-up",
        "lat pulldown", "close grip lat pulldown", "wide grip lat pulldown", "behind the neck pulldown", "straight arm pulldown",
        "barbell row", "pendlay row", "dumbbell row", "one arm dumbbell row", "t-bar row", "seated cable row", "v-bar cable row",
        "chest-supported row", "inverted row", "smith machine row", "machine row", "landmine row", "meadows row",
        "deadlift", "sumo deadlift", "romanian deadlift", "conventional deadlift", "stiff-leg deadlift", "trap bar deadlift",
        "snatch grip deadlift", "block pull", "rack pull", "deficit deadlift", "smith deadlift",
        "squat", "barbell back squat", "high bar squat", "low bar squat", "front squat", "smith machine squat", "box squat",
        "pause squat", "zombie squat", "overhead squat", "goblet squat", "dumbbell squat", "split squat", "bulgarian split squat",
        "rear foot elevated squat", "hack squat", "leg press", "narrow stance leg press", "wide stance leg press", "single leg press",
        "machine squat press", "step-up", "barbell step-up", "dumbbell step-up", "lunge", "forward lunge", "reverse lunge",
        "walking lunge", "side lunge", "curtsy lunge", "smith lunge",
        "leg extension", "single leg extension", "machine leg curl", "lying leg curl", "seated leg curl", "standing leg curl",
        "glute bridge", "barbell glute bridge", "hip thrust", "barbell hip thrust", "smith machine hip thrust", "cable pull-through",
        "kickback", "glute kickback", "cable glute kickback", "donkey kick", "fire hydrant", "frog pump", "stepmill",
        "calf raise", "seated calf raise", "standing calf raise", "donkey calf raise", "smith calf raise", "leg press calf raise",
        "single leg calf raise",
        "barbell curl", "dumbbell curl", "alternating dumbbell curl", "preacher curl", "machine preacher curl", "spider curl",
        "cable curl", "rope curl", "hammer curl", "crossbody hammer curl", "zottman curl", "concentration curl", "ez bar curl", "21s",
        "tricep pushdown", "rope tricep pushdown", "straight bar pushdown", "v-bar pushdown", "reverse grip pushdown",
        "overhead tricep extension", "dumbbell overhead extension", "barbell overhead extension", "skullcrusher",
        "close grip bench press", "bench dips", "cable overhead extension", "kickback", "tricep kickback",
        "plank", "side plank", "weighted plank", "plank to push-up", "rkc plank", "crunch", "bicycle crunch", "reverse crunch",
        "sit-up", "decline sit-up", "v-up", "flutter kick", "mountain climber", "leg raise", "hanging leg raise", "cable crunch",
        "ab wheel rollout", "machine crunch", "russian twist", "seated twist", "toe touch", "jackknife", "dragon flag",
        "running", "treadmill running", "outdoor running", "jogging", "sprinting", "cycling", "spin bike", "rowing", "air bike",
        "stair climber", "elliptical", "jump rope", "jumping jack", "burpee", "mountain climber", "box jump", "high knees",
        "butt kicks", "sled push", "sled pull", "battle ropes",
        "kettlebell swing", "kettlebell clean", "kettlebell press", "kettlebell snatch", "kettlebell goblet squat",
        "kettlebell lunge", "turkish get-up", "man maker", "thruster", "wall ball", "medicine ball slam", "sandbag carry",
        "farmers carry", "yoke carry", "log press", "atlas stone lift", "tire flip", "sledgehammer swing", "sled drag",
        "weighted carry",
        "yoga", "downward dog", "cobra pose", "cat cow", "pigeon pose", "bridge pose", "seated twist", "child’s pose", "plow pose",
        "thread the needle", "sun salutation", "lizard pose", "hamstring stretch", "quad stretch", "hip flexor stretch",
        "shoulder dislocate", "thoracic rotation",
        "foam rolling", "resistance band stretch", "ankle mobility drill", "hip opener", "wall ankle dorsiflexion",
        "shoulder wall slide", "scapular push-up", "band pull-apart", "shoulder external rotation", "shoulder internal rotation",
    ).map { it.lowercase() }

    // Initialize ViewModel by fetching workouts and exercises
    init {
        fetchWorkouts()   // Load available workouts
        fetchExercises()  // Load recent exercises
    }

    // Fetch workouts for the current user from the database
    fun fetchWorkouts() {
        viewModelScope.launch {
            isLoading = true  // Activate loading indicator
            // Use Flow to collect real-time updates from the database
            db.workoutDao().getWorkoutsByUserIdOrderedByDate(currentUserId)
                .collect { workoutList ->
                    workouts = workoutList  // Update workouts state
                    isLoading = false       // Deactivate loading indicator
                }
        }
    }

    // Fetch exercises for the current user from the database
    fun fetchExercises() {
        viewModelScope.launch {
            isLoading = true  // Activate loading indicator
            // Use Flow to collect real-time updates from the database
            db.exerciseDao().getAllExercisesForUser(currentUserId)
                .collect { exerciseList ->
                    exercises = exerciseList.reversed()  // Reverse for newest first
                    isLoading = false                    // Deactivate loading indicator
                }
        }
    }

    // Clear all input fields and reset related state
    fun clearInputs() {
        name = ""         // Reset exercise name
        sets = ""         // Reset sets
        reps = ""         // Reset reps
        weight = ""       // Reset weight
        workoutId = null  // Reset workout ID
        workout = null    // Reset selected workout
        errorMessage = null  // Clear any error message
    }

    // Toggle selection of a workout
    fun onClick(selectedWorkout: Workout) {
        if (workout == selectedWorkout) {
            workout = null  // Deselect if already selected
        } else {
            workout = selectedWorkout  // Select the clicked workout
        }
    }

    // Validate exercise input fields
    fun validateInputs(): Boolean {
        errorMessage = null  // Clear previous error

        // Check if exercise name is empty
        if (name.isBlank()) {
            errorMessage = "Exercise name cannot be blank."
            return false
        }

        // Check if exercise name is valid
        if (!isValidExerciseName(name)) {
            errorMessage = "Enter valid exercise name."
            return false
        }

        // Validate sets input
        val parsedSets = sets.toIntOrNull()
        if (sets.isBlank()) {
            errorMessage = "Please enter the number of sets."
            return false
        }
        if (parsedSets == null || parsedSets < 1 || parsedSets > 9) {
            errorMessage = "Please enter a valid number of sets."
            return false
        }

        // Validate reps input
        val parsedReps = reps.toIntOrNull()
        if (reps.isBlank()) {
            errorMessage = "Please enter the number of reps."
            return false
        }
        if (parsedReps == null || parsedReps < 1 || parsedReps > 99) {
            errorMessage = "Please enter a valid number of reps."
            return false
        }

        // Validate weight input
        val parsedWeight = weight.toDoubleOrNull()
        if (weight.isBlank()) {
            errorMessage = "Please enter the weight used."
            return false
        }
        if (parsedWeight == null || parsedWeight < 0 || parsedWeight > 999) {
            errorMessage = "Please enter a valid weight."
            return false
        }

        // Check if a workout is selected
        if (workout == null) {
            errorMessage = "Please select a workout."
            return false
        }
        return true  // All inputs are valid
    }

    // Check if an exercise name is in the valid list
    fun isValidExerciseName(exercise: String): Boolean {
        val trimmed = exercise.lowercase().trim()  // Normalize input
        return trimmed in validExercises           // Verify against valid list
    }

    // Check if a workout is currently selected
    fun isWorkoutSelected(workout: Workout): Boolean {
        return this.workout?.id == workout.id  // Compare workout IDs
    }

    // Add a new exercise to the database
    fun addExercise() {
        // Create a new exercise object from input fields
        val newExercise = Exercise(
            name = name,
            sets = sets.toInt(),
            reps = reps.toInt(),
            weight = weight.toDouble(),
            workoutId = workout!!.id,
        )
        viewModelScope.launch {
            isLoading = true  // Activate loading indicator
            db.exerciseDao().insert(newExercise)  // Insert exercise into database
            val workoutDate = workoutIDToDate(newExercise.workoutId)  // Fetch workout date
            // Show notification for added exercise
            NotificationHelper.showExerciseNotification(
                context = getApplication(),
                exercise = newExercise,
                action = NotificationHelper.ExerciseAction.ADDED,
                workoutDate = workoutDate
            )
            isLoading = false  // Deactivate loading indicator
        }
        clearInputs()  // Reset input fields after adding
    }

    // Delete an exercise from the database
    fun deleteExercise(exercise: Exercise) {
        viewModelScope.launch {
            isLoading = true  // Activate loading indicator
            db.exerciseDao().delete(exercise)  // Remove exercise from database
            val workoutDate = workoutIDToDate(exercise.workoutId)  // Fetch workout date
            // Show notification for deleted exercise
            NotificationHelper.showExerciseNotification(
                context = getApplication(),
                exercise = exercise,
                action = NotificationHelper.ExerciseAction.DELETED,
                workoutDate = workoutDate
            )
            isLoading = false  // Deactivate loading indicator
        }
    }

    // Initiate editing of an exercise
    fun onEdit(exercise: Exercise) {
        exerciseBeingEdited = exercise  // Set exercise to be edited
    }

    // Update an existing exercise in the database
    fun updateExercise(updatedExercise: Exercise) {
        viewModelScope.launch {
            isLoading = true  // Activate loading indicator
            db.exerciseDao().update(updatedExercise)  // Update exercise in database
            // Show notification for updated exercise
            val workoutDate = workoutIDToDate(updatedExercise.workoutId)  // Fetch workout date
            NotificationHelper.showExerciseNotification(
                context = getApplication(),
                exercise = updatedExercise,
                action = NotificationHelper.ExerciseAction.EDITED,
                workoutDate = workoutDate
            )
            isLoading = false  // Deactivate loading indicator
        }
    }

    // Dismiss the edit dialog
    fun onDismiss() {
        exerciseBeingEdited = null  // Clear editing state
    }

    // Save changes to an edited exercise
    fun onSave(updatedExercise: Exercise) {
        updateExercise(updatedExercise)  // Update exercise in database
        exerciseBeingEdited = null      // Clear editing state
    }

    // Retrieve the date for a given workout ID
    suspend fun workoutIDToDate(id: Int): String {
        isLoading = true  // Activate loading indicator
        val date = db.workoutDao().getDateById(id)  // Fetch date from database
        isLoading = false  // Deactivate loading indicator
        return date  // Return the date
    }
}