package com.example.gaintrackrefactoring.ui.workout

import android.app.Application
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gaintrackrefactoring.data.DatabaseProvider
import com.example.gaintrackrefactoring.data.UserPrefs
import com.example.gaintrackrefactoring.data.workout.Workout
import com.example.gaintrackrefactoring.worker.NotificationHelper
import kotlinx.coroutines.launch

class WorkoutViewModel(app: Application) : AndroidViewModel(app) {

    private val currentUserId: Int
        get() = UserPrefs.getUserId(getApplication())
    private val db = DatabaseProvider.getDatabase(app)

    // UI input states
    var date by mutableStateOf("")
    var targetMuscle by mutableStateOf("")
    var lengthOfWorkout by mutableStateOf("")
    var styleOfTraining by mutableStateOf("")
    var description by mutableStateOf("")

    var workouts by mutableStateOf<List<Workout>>(emptyList())

    var workoutBeingEdited by mutableStateOf<Workout?>(null)

    var errorMessage by mutableStateOf<String?>(null)
    var isLoading by mutableStateOf(false)

    // Valid options for target muscles and training styles
    val validMuscles = listOf(
        "neck", "traps", "shoulders", "front deltoid", "side deltoid", "rear deltoid", "rotator cuff", "arms", "biceps", "triceps", "forearms", "chest", "upper chest", "lower chest", "serratus", "back", "upper back", "mid back", "lower back", "lats", "rhomboids", "erector spinae", "core", "abs", "obliques", "transverse abdominis", "glutes", "gluteus maximus", "gluteus medius", "gluteus minimus", "hip flexors", "legs", "quads", "hamstrings", "adductors", "abductors", "calves", "tibialis anterior"
    ).map { it.lowercase() }

    val validTrainingStyles = listOf(
        "strength", "hypertrophy", "endurance", "powerlifting", "bodybuilding", "olympic lifting", "circuit training", "high intensity interval training", "low intensity steady state", "crossfit", "functional training", "calisthenics", "plyometrics", "mobility", "flexibility", "yoga", "pilates", "core training", "rehabilitation", "sport-specific", "cardio", "strongman", "metabolic conditioning", "powerbuilding", "tabata", "resistance bands", "bodyweight training", "machine-based training", "free weight training", "kettlebell training", "suspension training"
    ).map { it.lowercase() }


    init {
        fetchWorkouts()
    }

    fun fetchWorkouts() {
        viewModelScope.launch {
            isLoading = true
            // Collect updates from the database using a Flow
            // This will automatically trigger when the DB changes
            db.workoutDao().getWorkoutsByUserId(currentUserId)
                .collect { workoutList ->
                    workouts = workoutList.reversed()
                    isLoading = false
                }
        }
    }

    fun clearInputs() {
        date = ""
        targetMuscle = ""
        lengthOfWorkout = ""
        styleOfTraining = ""
        description = ""
        errorMessage = null
    }

    // 3) Add a new workout
    fun addWorkout() {
        val newWorkout = Workout(
            date            = date,
            targetMuscle    = targetMuscle,
            lengthOfWorkout = lengthOfWorkout,
            styleOfTraining = styleOfTraining,
            description     = description,
            userId          = currentUserId
        )
        viewModelScope.launch {
            isLoading = true
            db.workoutDao().insert(newWorkout)
            fetchWorkouts()
            NotificationHelper.showWorkoutNotification(
                context = getApplication(),
                workout = newWorkout,
                action = NotificationHelper.WorkoutAction.ADDED
            )
            isLoading = false
        }
        clearInputs()
    }

    // 3) Delete
    fun deleteWorkout(workout: Workout) {
        viewModelScope.launch {
            isLoading = true
            db.workoutDao().delete(workout)
            NotificationHelper.showWorkoutNotification(
                context = getApplication(),
                workout = workout,
                action = NotificationHelper.WorkoutAction.DELETED
            )
            isLoading = false
        }
    }

    // 3) Start editing
    fun onEdit(workout: Workout) {
        workoutBeingEdited = workout
    }

    // Save edits
    fun updateWorkout(updatedWorkout: Workout) {
        viewModelScope.launch {
            isLoading = true
            db.workoutDao().update(updatedWorkout)
            NotificationHelper.showWorkoutNotification(
                context = getApplication(),
                workout = updatedWorkout,
                action = NotificationHelper.WorkoutAction.EDITED
            )
            isLoading = false
        }
    }

    // Dialog Dismiss
    fun onDismiss(){
        workoutBeingEdited = null
    }

    // Dialog save
    fun onSave(updatedWorkout: Workout){
        updateWorkout(updatedWorkout)
        workoutBeingEdited = null
    }

    fun validateInputs(): Boolean {
        errorMessage = null

        // Validate date
        if (date.isBlank()) {
            errorMessage = "Please enter a workout date."
            return false
        }

        // Check date format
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

        // Validate target muscle
        if (targetMuscle.isBlank()) {
            errorMessage = "Please specify at least one target muscle."
            return false
        }
        if (!isValidTargetMuscle(targetMuscle)) {
            errorMessage = "Enter valid muscle groups, separated by commas."
            return false
        }

        // Validate length of workout
        if (lengthOfWorkout.isBlank()) {
            errorMessage = "Please enter the workout duration."
            return false
        }
        if (!isValidLength(lengthOfWorkout)) {
            errorMessage = "Workout duration format is invalid."
            return false
        }

        // Validate style of training
        if (styleOfTraining.isBlank()) {
            errorMessage = "Please enter the style of training."
            return false
        }

        if (!isValidTrainingStyle(styleOfTraining)) {
            errorMessage = "Style of training is not recognized."
            return false
        }

        // No errors
        return true
    }


    fun isValidLength(length: String): Boolean {
        val trimmed = length.trim()
        val withUnits = Regex("""^\d+\s*(min|mins|minutes|hr|hrs|hour|hours)$""", RegexOption.IGNORE_CASE)
        val timeFormat = Regex("""^\d{1,2}:\d{2}$""")
        return withUnits.matches(trimmed) || timeFormat.matches(trimmed)
    }

    fun isValidTargetMuscle(muscles: String): Boolean {
        val muscleList = muscles.lowercase().split(",").map { it.trim() }.filter { it.isNotEmpty() }
        return muscleList.isNotEmpty() && muscleList.all { it in validMuscles }
    }

    fun isValidTrainingStyle(style: String): Boolean {
        val trimmed = style.lowercase().trim()
        return trimmed in validTrainingStyles
    }




}