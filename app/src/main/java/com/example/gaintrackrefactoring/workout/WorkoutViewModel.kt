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
}