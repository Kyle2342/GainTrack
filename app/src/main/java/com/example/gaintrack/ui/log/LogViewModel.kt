/*
 * LogViewModel.kt
 *
 * Purpose: Manages data and business logic for the GainTrack app’s log screen, handling workout and exercise
 * display, selection, and CRUD operations. This file integrates with the Room database for data persistence
 * and provides notifications for user actions.
 *
 * Key Components:
 * - Data Management: Uses Room DAOs to perform Create, Read, Update, Delete operations on workouts and exercises.
 * - State Management: Maintains UI state for workouts, selected workout, exercises, loading status, and edit dialogs.
 * - Notifications: Triggers notifications for workout and exercise actions (edit, delete) via NotificationHelper.
 * - Asynchronous Operations: Uses viewModelScope and Flows for non-blocking database queries.
 *
 * Notes: This ViewModel powers the LogScreen, enabling users to view, select, edit, and delete workouts and exercises.
 * Flows ensure real-time UI updates, and validation checks maintain data integrity.
 */

package com.example.gaintrack.ui.log

// Corrected import typos from 'gaintrackrefacting' to 'gaintrack'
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

// ViewModel for managing log screen data and logic
class LogViewModel(app: Application) : AndroidViewModel(app) {
    // Retrieve the current user's ID from shared preferences
    private val currentUserId: Int
        get() = UserPrefs.getUserId(getApplication())

    // Initialize Room database instance
    private val db = DatabaseProvider.getDatabase(app)

    // State for list of selectable workouts
    var workouts by mutableStateOf<List<Workout>>(emptyList())

    // State for the selected workout to view
    var workoutDay by mutableStateOf<Workout?>(null)

    // State for exercises under the selected workout
    var exercises by mutableStateOf<List<Exercise>>(emptyList())

    // State for loading indicator during async operations
    var isLoading by mutableStateOf(false)

    // State for exercise currently being edited
    var exerciseBeingEdited by mutableStateOf<Exercise?>(null)

    // State for workout currently being edited
    var workoutBeingEdited by mutableStateOf<Workout?>(null)

    // Initialize ViewModel by fetching workouts
    init {
        fetchWorkouts()  // Load available workouts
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

    // Handle workout selection
    fun onClick(workout: Workout) {
        if (workoutDay == workout) {
            workoutDay = null  // Deselect if already selected
        } else {
            workoutDay = workout  // Select the clicked workout
            viewModelScope.launch {
                isLoading = true  // Activate loading indicator
                // Fetch exercises for the selected workout
                db.exerciseDao().getExercisesForUserWorkout(workout.id, currentUserId)
                    .collect { exerciseList ->
                        exercises = exerciseList  // Update exercises state
                        isLoading = false         // Deactivate loading indicator
                    }
            }
        }
    }

    // Initiate editing of an exercise
    fun onEdit(exercise: Exercise) {
        exerciseBeingEdited = exercise  // Set exercise to be edited
    }

    // Check if a workout is currently selected
    fun isWorkoutSelected(workout: Workout): Boolean {
        return this.workoutDay?.id == workout.id  // Compare workout IDs
    }

    // Delete an exercise from the database
    fun deleteExercise(exercise: Exercise) {
        viewModelScope.launch {
            isLoading = true  // Activate loading indicator
            db.exerciseDao().delete(exercise)  // Remove exercise from database
            // Fetch workout date and show notification
            val workoutDate = workoutIDToDate(exercise.workoutId)
            NotificationHelper.showExerciseNotification(
                context = getApplication(),
                exercise = exercise,
                action = NotificationHelper.ExerciseAction.DELETED,
                workoutDate = workoutDate
            )
            isLoading = false  // Deactivate loading indicator
        }
    }

    // Dismiss the exercise edit dialog
    fun onDismiss() {
        exerciseBeingEdited = null  // Clear editing state
    }

    // Save changes to an edited exercise
    fun onSave(updatedExercise: Exercise) {
        updateExercise(updatedExercise)  // Update exercise in database
        exerciseBeingEdited = null      // Clear editing state
    }

    // Update an existing exercise in the database
    fun updateExercise(updatedExercise: Exercise) {
        viewModelScope.launch {
            isLoading = true  // Activate loading indicator
            db.exerciseDao().update(updatedExercise)  // Update exercise in database
            // Fetch workout date and show notification
            val workoutDate = workoutIDToDate(updatedExercise.workoutId)
            NotificationHelper.showExerciseNotification(
                context = getApplication(),
                exercise = updatedExercise,
                action = NotificationHelper.ExerciseAction.EDITED,
                workoutDate = workoutDate
            )
            isLoading = false  // Deactivate loading indicator
        }
    }

    // Clear the selected workout day
    fun clearSelectedWorkoutDay() {
        workoutDay = null  // Reset selected workout
    }

    // Validate if the selected workout day is still valid
    fun validateWorkoutDay() {
        if (workoutDay != null && workouts.none { it.id == workoutDay!!.id }) {
            clearSelectedWorkoutDay()  // Clear if selected workout is no longer in the list
        }
    }

    // Delete a workout from the database
    fun deleteWorkout(workout: Workout) {
        viewModelScope.launch {
            isLoading = true  // Activate loading indicator
            db.workoutDao().delete(workout)  // Remove workout from database
            // Show notification for deleted workout
            NotificationHelper.showWorkoutNotification(
                context = getApplication(),
                workout = workout,
                action = NotificationHelper.WorkoutAction.DELETED
            )
            isLoading = false  // Deactivate loading indicator
        }
    }

    // Dismiss the workout edit dialog
    fun workoutDialogOnDismiss() {
        workoutBeingEdited = null  // Clear editing state
    }

    // Initiate editing of a workout
    fun onEditWorkout(workout: Workout) {
        workoutBeingEdited = workout  // Set workout to be edited
    }

    // Save changes to an edited workout
    fun onSaveWorkout(updatedWorkout: Workout) {
        updateWorkout(updatedWorkout)  // Update workout in database
        workoutBeingEdited = null     // Clear editing state
    }

    // Update an existing workout in the database
    fun updateWorkout(updatedWorkout: Workout) {
        viewModelScope.launch {
            isLoading = true  // Activate loading indicator
            db.workoutDao().update(updatedWorkout)  // Update workout in database
            // Show notification for updated workout
            NotificationHelper.showWorkoutNotification(
                context = getApplication(),
                workout = updatedWorkout,
                action = NotificationHelper.WorkoutAction.EDITED
            )
            isLoading = false  // Deactivate loading indicator
        }
    }

    // Retrieve the date for a given workout ID
    suspend fun workoutIDToDate(id: Int): String {
        isLoading = true  // Activate loading indicator
        val date = db.workoutDao().getDateById(id)  // Fetch date from database
        isLoading = false  // Deactivate loading indicator
        return date  // Return the date
    }
}