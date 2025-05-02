package com.example.gaintrackrefactoring.ui.log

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

class LogViewModel(app: Application) : AndroidViewModel(app) {

    private val currentUserId: Int
        get() = UserPrefs.getUserId(getApplication())

    private val db = DatabaseProvider.getDatabase(app)

    // selectable workouts
    var workouts by mutableStateOf<List<Workout>>(emptyList())
    // Workout selected to view
    var workoutDay by mutableStateOf<Workout?>(null)
    // exercises under selected workout
    var exercises by mutableStateOf<List<Exercise>>(emptyList())
    // Loading
    var isLoading by mutableStateOf(false)
    // Exercise being edited
    var exerciseBeingEdited by mutableStateOf<Exercise?>(null)
    // Workout being edited
    var workoutBeingEdited by mutableStateOf<Workout?>(null)


    init {
        fetchWorkouts()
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



    fun onClick(workout: Workout) {
        if(workoutDay == workout) {
            workoutDay = null

        }
        else {
            workoutDay = workout
            viewModelScope.launch {
                isLoading = true
                db.exerciseDao().getExercisesForUserWorkout(workout.id, currentUserId)
                    .collect { exerciseList ->
                        exercises = exerciseList
                        isLoading = false
                    }
            }
        }
    }

    fun onEdit(exercise: Exercise) {
        exerciseBeingEdited = exercise
    }

    fun isWorkoutSelected(workout: Workout): Boolean {
        return this.workoutDay?.id == workout.id
    }

    // Delete
    fun deleteExercise(exercise: Exercise) {
        viewModelScope.launch {
            isLoading = true
            db.exerciseDao().delete(exercise)
            // Fetch workout date and show notification
            val workoutDate = workoutIDToDate(exercise.workoutId)
            NotificationHelper.showExerciseNotification(
                context = getApplication(),
                exercise = exercise,
                action = NotificationHelper.ExerciseAction.DELETED,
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

    // Save edits
    fun updateExercise(updatedExercise: Exercise) {
        viewModelScope.launch {
            isLoading = true
            db.exerciseDao().update(updatedExercise)
            // Fetch workout date and show notification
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

    fun clearSelectedWorkoutDay() {
        workoutDay = null
    }

    fun validateWorkoutDay() {
        if (workoutDay != null && workouts.none { it.id == workoutDay!!.id }) {
            clearSelectedWorkoutDay()
        }
    }

    fun deleteWorkout(workout: Workout) {
        viewModelScope.launch {
            isLoading = true
            db.workoutDao().delete(workout)
            // Show notification for deleted workout
            NotificationHelper.showWorkoutNotification(
                context = getApplication(),
                workout = workout,
                action = NotificationHelper.WorkoutAction.DELETED
            )
            isLoading = false
        }
    }

    // Workout Dialog Dismiss
    fun workoutDialogOnDismiss() {
        workoutBeingEdited = null
    }

    fun onEditWorkout(workout: Workout) {
        workoutBeingEdited = workout
    }

    // Dialog save
    fun onSaveWorkout(updatedWorkout: Workout) {
        updateWorkout(updatedWorkout)
        workoutBeingEdited = null
    }

    fun updateWorkout(updatedWorkout: Workout) {
        viewModelScope.launch {
            isLoading = true
            db.workoutDao().update(updatedWorkout)
            // Show notification for updated workout
            NotificationHelper.showWorkoutNotification(
                context = getApplication(),
                workout = updatedWorkout,
                action = NotificationHelper.WorkoutAction.EDITED
            )
            isLoading = false
        }
    }

    suspend fun workoutIDToDate(id: Int): String {
        isLoading = true
        val date = db.workoutDao().getDateById(id)
        isLoading = false
        return date
    }
}