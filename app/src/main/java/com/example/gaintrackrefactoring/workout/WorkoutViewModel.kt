package com.example.gaintrackrefactoring.workout

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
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

    var recentWorkouts by mutableStateOf<List<Workout>>(emptyList())

    var workoutBeingEdited by mutableStateOf<Workout?>(null)

    var errorMessage by mutableStateOf<String?>(null)
    var isLoading by mutableStateOf(false)

    init {
        viewModelScope.launch {
            isLoading = true
            recentWorkouts = db.workoutDao().getWorkoutsByUserId(currentUserId)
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
            val generatedId = db.workoutDao().insert(newWorkout)
            val savedWorkout = newWorkout.copy(id = generatedId.toInt())
            recentWorkouts += savedWorkout
            isLoading = false
        }
        clearInputs()
    }

    // 3) Delete
    fun deleteWorkout(workout: Workout) {
        viewModelScope.launch {
            isLoading = true
            db.workoutDao().delete(workout)
            recentWorkouts = recentWorkouts.filter { it.id != workout.id }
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

            // Update the in-memory list too
            recentWorkouts = recentWorkouts.map {
                if (it.id == updatedWorkout.id) updatedWorkout else it
            }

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