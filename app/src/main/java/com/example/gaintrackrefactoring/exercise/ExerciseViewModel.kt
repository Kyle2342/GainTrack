package com.example.gaintrackrefactoring.exercise

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gaintrackrefactoring.DatabaseProvider
import com.example.gaintrackrefactoring.Exercise
import com.example.gaintrackrefactoring.UserPrefs
import com.example.gaintrackrefactoring.Workout
import kotlinx.coroutines.launch
import kotlin.String
import kotlin.collections.plus

class ExerciseViewModel(app: Application) : AndroidViewModel(app) {

    private val currentUserId = UserPrefs.getUserId(app)
    private val db = DatabaseProvider.getDatabase(app)

    // UI input states
    var name by mutableStateOf("")
    var sets by mutableStateOf("")
    var reps by mutableStateOf("")
    var weight by mutableStateOf("")
    var workoutId by mutableStateOf<Int?>(null)

    // Error message
    var errorMessage by mutableStateOf<String?>(null)

    var recentExercises by mutableStateOf<List<Exercise>>(emptyList())
    var exerciseBeingEdited by mutableStateOf<Exercise?>(null)


    var workout by mutableStateOf<Workout?>(null)
    var workouts by mutableStateOf<List<Workout>>(emptyList())


    var isLoading by mutableStateOf(false)


    init{
        viewModelScope.launch {
            isLoading = true
            workouts = db.workoutDao().getWorkoutsByUserId(currentUserId)
            isLoading = false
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
        workout = selectedWorkout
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



    fun isWorkoutSelected(workoutId: Int): Boolean {
        return workout?.id == workoutId
    }





    fun addExercise() {
        val newExercise = Exercise(
            name        = name,
            sets        = sets.toInt(),
            reps        = reps.toInt(),
            weight      = weight.toInt(),
            workoutId   = workout!!.id,
        )
        viewModelScope.launch {
            isLoading = true
            val generatedId = db.exerciseDao().insert(newExercise)
            val savedExercise = newExercise.copy(id = generatedId.toInt())
            recentExercises += savedExercise
            isLoading = false
        }
        clearInputs()
    }

    // 3) Delete
    fun deleteExercise(exercise: Exercise) {
        viewModelScope.launch {
            isLoading = true
            db.exerciseDao().delete(exercise)
            isLoading = false
        }
    }

    // 3) Start editing
    fun onEdit(exercise: Exercise) {
        exerciseBeingEdited = exercise
    }

    // Save edits
    fun updateExercise(updatedExercise: Exercise) {
        viewModelScope.launch {
            isLoading = true
            db.exerciseDao().update(updatedExercise)

            // Update the in-memory list too
            recentExercises = recentExercises.map {
                if (it.id == updatedExercise.id) updatedExercise else it
            }

            isLoading = false
        }
    }


    // Dialog Dismiss
    fun onDismiss(){
        exerciseBeingEdited = null
    }

    // Dialog save
    fun onSave(updatedExercise: Exercise){
        updateExercise(updatedExercise)
        exerciseBeingEdited = null
    }


    suspend fun getWorkoutDateById(id: Int): String? =
        db.workoutDao().getDateById(id)





}
