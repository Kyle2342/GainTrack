package com.example.gaintrackrefactoring.ui.exercise

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gaintrackrefactoring.data.DatabaseProvider
import com.example.gaintrackrefactoring.data.UserPrefs
import com.example.gaintrackrefactoring.data.exercise.Exercise
import com.example.gaintrackrefactoring.data.workout.Workout
import com.example.gaintrackrefactoring.worker.NotificationHelper
import kotlinx.coroutines.launch
import kotlin.String

class ExerciseViewModel(app: Application) : AndroidViewModel(app) {

    private val currentUserId: Int
        get() = UserPrefs.getUserId(getApplication())

    private val db = DatabaseProvider.getDatabase(app)

    // UI input states
    var name by mutableStateOf("")
    var sets by mutableStateOf("")
    var reps by mutableStateOf("")
    var weight by mutableStateOf("")
    var workoutId by mutableStateOf<Int?>(null)

    // Selected workout by suer
    var workout by mutableStateOf<Workout?>(null)

    // Error message
    var errorMessage by mutableStateOf<String?>(null)

    // Recent Exercises added
    var exercises by mutableStateOf<List<Exercise>>(emptyList())

    // Exercise edit request
    var exerciseBeingEdited by mutableStateOf<Exercise?>(null)

    // Displays workouts in lazy row
    var workouts by mutableStateOf<List<Workout>>(emptyList())

    // Loading
    var isLoading by mutableStateOf(false)

    init {
        fetchWorkouts()
        fetchExercises()
    }

    fun fetchWorkouts() {
        viewModelScope.launch {
            isLoading = true
            // Collect updates from the database using a Flow
            // This will automatically trigger when the DB changes
            db.workoutDao().getWorkoutsByUserIdOrderedByDate(currentUserId)
                .collect { workoutList ->
                    workouts = workoutList
                    isLoading = false
                }
        }
    }
    fun fetchExercises() {
        viewModelScope.launch {
            isLoading = true
            // Collect updates from the database using a Flow
            // This will automatically trigger when the DB changes
            db.exerciseDao().getAllExercisesForUser(currentUserId)
                .collect { exerciseList ->
                    exercises = exerciseList.reversed()
                    isLoading = false
                }
        }
    }


    fun clearInputs() {
        name = ""
        sets = ""
        reps = ""
        weight = ""
        workoutId = null
        workout = null
        errorMessage = null
    }


    fun onClick(selectedWorkout: Workout) {
        if(workout == selectedWorkout) {
            workout = null
        }
        else {
            workout = selectedWorkout
        }
    }


    fun validateInputs(): Boolean {
        // Clear previous error
        errorMessage = null

        // Validate name
        if (name.isBlank()) {
            errorMessage = "Exercise name cannot be blank."
            return false
        }

        // Validate sets
        val parsedSets = sets.toIntOrNull()
        if (sets.isBlank()) {
            errorMessage = "Please enter the number of sets."
            return false
        }
        if (parsedSets == null) {
            errorMessage = "Sets must be a valid number."
            return false
        }

        // Validate reps
        val parsedReps = reps.toIntOrNull()
        if (reps.isBlank()) {
            errorMessage = "Please enter the number of reps."
            return false
        }
        if (parsedReps == null) {
            errorMessage = "Reps must be a valid number."
            return false
        }

        // Validate weight
        val parsedWeight = weight.toIntOrNull()
        if (weight.isBlank()) {
            errorMessage = "Please enter the weight used."
            return false
        }
        if (parsedWeight == null) {
            errorMessage = "Weight must be a valid number."
            return false
        }

        // Validate workout selection
        if (workout == null) {
            errorMessage = "You must select a workout first."
            return false
        }
        return true
    }


    fun isWorkoutSelected(workout: Workout): Boolean {
        return this.workout?.id == workout.id
    }


    fun addExercise() {
        val newExercise = Exercise(
            name = name,
            sets = sets.toInt(),
            reps = reps.toInt(),
            weight = weight.toInt(),
            workoutId = workout!!.id,
        )
        viewModelScope.launch {
            isLoading = true
            db.exerciseDao().insert(newExercise)
            val workoutDate = workoutIDToDate(newExercise.workoutId)
            // Show notification for added exercise
            NotificationHelper.showExerciseNotification(
                context = getApplication(),
                exercise = newExercise,
                action = NotificationHelper.ExerciseAction.ADDED,
                workoutDate = workoutDate
            )
            isLoading = false
        }
        clearInputs()
    }

    // Delete
    fun deleteExercise(exercise: Exercise) {
        viewModelScope.launch {
            isLoading = true
            db.exerciseDao().delete(exercise)
            val workoutDate = workoutIDToDate(exercise.workoutId)
            // Show notification for deleted exercise
            NotificationHelper.showExerciseNotification(
                context = getApplication(),
                exercise = exercise,
                action = NotificationHelper.ExerciseAction.DELETED,
                workoutDate = workoutDate
            )
            isLoading = false
        }
    }

    // Start editing
    fun onEdit(exercise: Exercise) {
        exerciseBeingEdited = exercise
    }

    // Save edits
    fun updateExercise(updatedExercise: Exercise) {
        viewModelScope.launch {
            isLoading = true
            db.exerciseDao().update(updatedExercise)
            // Show notification for updated exercise
            val workoutDate = workoutIDToDate(updatedExercise.workoutId)
            NotificationHelper.showExerciseNotification(
                context = getApplication(),
                exercise = updatedExercise,
                action = NotificationHelper.ExerciseAction.EDITED,
                workoutDate = workoutDate
            )
            isLoading = false
        }
    }


    // Dialog Dismiss
    fun onDismiss() {
        exerciseBeingEdited = null
    }

    // Dialog save
    fun onSave(updatedExercise: Exercise) {
        updateExercise(updatedExercise)
        exerciseBeingEdited = null
    }


    suspend fun workoutIDToDate(id: Int): String {
        isLoading = true
        val date = db.workoutDao().getDateById(id)
        isLoading = false
        return date
    }
}


