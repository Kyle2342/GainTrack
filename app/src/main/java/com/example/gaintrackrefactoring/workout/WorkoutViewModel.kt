package com.example.gaintrackrefactoring.workout

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gaintrackrefactoring.DatabaseProvider
import com.example.gaintrackrefactoring.UserPrefs
import com.example.gaintrackrefactoring.Workout
import kotlinx.coroutines.launch

class WorkoutViewModel(app: Application) : AndroidViewModel(app) {

    private val currentUserId = UserPrefs.getUserId(app)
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
                }
            isLoading = false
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
            isLoading = false
        }
        clearInputs()
    }

    // 3) Delete
    fun deleteWorkout(workout: Workout) {
        viewModelScope.launch {
            isLoading = true
            db.workoutDao().delete(workout)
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
        // Clear previous error
        errorMessage = null

        // Validate date
        if (date.isBlank()) {
            errorMessage = "Date cannot be blank."
            return false
        }

        if (!isValidDateFormat(date)) {
            errorMessage = "Invalid date format. Use MM-DD-YYYY."
            return false
        }

        // Validate target muscle
        if (targetMuscle.isBlank()) {
            errorMessage = "Target Muscle(s) cannot be blank."
            return false
        }

        // Validate length of workout
        if (lengthOfWorkout.isBlank()) {
            errorMessage = "Length of Workout cannot be blank."
            return false
        }

        if (!isValidLength(lengthOfWorkout)) {
            errorMessage = "Length must be a valid number (e.g., 60 min)."
            return false
        }

        // Validate style of training
        if (styleOfTraining.isBlank()) {
            errorMessage = "Style of Training cannot be blank."
            return false
        }

        // Description is optional, so no validation required
        return true
    }

    fun isValidDateFormat(date: String): Boolean {
        val regex = """^\d{2}-\d{2}-\d{4}$""".toRegex()
        return regex.matches(date)
    }

    fun isValidLength(length: String): Boolean {
        return length.toIntOrNull() != null || length.matches("""^\d+\s*(min|mins|minutes|hr|hrs|hour|hours)$""".toRegex())
    }
}