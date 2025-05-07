/*
 * NotificationHelper.kt
 *
 * Purpose: Provides utility functions for displaying notifications in the GainTrack app, triggered by workout
 * and exercise actions (add, edit, delete). This file manages notification channels and builds notifications
 * with intents to open the MainActivity.
 *
 * Key Components:
 * - Notification Channels: Creates separate channels for workout and exercise notifications on Android O+.
 * - Notification Building: Constructs notifications with dynamic titles and messages based on action type.
 * - Action Handling: Defines enums for workout and exercise actions to customize notification content.
 * - System Integration: Uses PendingIntent to link notifications to the MainActivity.
 *
 * Notes: This singleton object ensures consistent notification handling across the app. Notifications auto-cancel
 * when tapped, and unique IDs prevent overlap. The use of ic_launcher_round is noted as a temporary icon.
 */

package com.example.gaintrack.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.gaintrack.MainActivity
import com.example.gaintrack.R
import com.example.gaintrack.data.exercise.Exercise
import com.example.gaintrack.data.workout.Workout

// Singleton object for handling notifications
object NotificationHelper {
    // Channel ID for workout notifications
    private const val WORKOUT_CHANNEL_ID = "edu.towson.cosc435.labsapp.gaintrack.workout.channel"
    // Channel ID for exercise notifications
    private const val EXERCISE_CHANNEL_ID = "edu.towson.cosc435.labsapp.gaintrack.exercise.channel"
    // Base ID for workout notifications
    private const val WORKOUT_NOTIFICATION_ID = 1
    // Base ID for exercise notifications
    private const val EXERCISE_NOTIFICATION_ID = 1000

    // Enum for workout action types
    enum class WorkoutAction {
        ADDED, EDITED, DELETED
    }

    // Enum for exercise action types
    enum class ExerciseAction {
        ADDED, EDITED, DELETED
    }

    // Displays a notification for workout actions (add, edit, delete)
    fun showWorkoutNotification(
        context: Context,          // Application context
        workout: Workout,         // Workout data for notification content
        action: WorkoutAction     // Type of action performed
    ) {
        // Create notification channel for workouts
        createWorkoutNotificationChannel(context)

        // Determine notification title and message based on action
        val (title, message) = when (action) {
            WorkoutAction.ADDED -> Pair(
                "Workout Added!",
                "You logged a ${workout.targetMuscle} workout on ${workout.date}."
            )
            WorkoutAction.EDITED -> Pair(
                "Workout Updated!",
                "Your ${workout.targetMuscle} workout on ${workout.date} was updated."
            )
            WorkoutAction.DELETED -> Pair(
                "Workout Deleted",
                "Your ${workout.targetMuscle} workout on ${workout.date} was removed."
            )
        }

        // Create Intent to open MainActivity
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK  // Clear activity stack
        }

        // Create PendingIntent for notification tap action
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context,
            0,  // Same request code for all workout notifications
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Build the notification
        val builder = NotificationCompat.Builder(context, WORKOUT_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)  // Temporary icon (app launcher)
            .setContentTitle(title)  // Set notification title
            .setContentText(message)  // Set notification message
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)  // Default priority
            .setContentIntent(pendingIntent)  // Link to MainActivity
            .setAutoCancel(true)  // Auto-dismiss on tap

        // Show the notification with a unique ID
        with(NotificationManagerCompat.from(context)) {
            notify(WORKOUT_NOTIFICATION_ID + workout.id, builder.build())  // Unique ID per workout
        }
    }

    // Displays a notification for exercise actions (add, edit, delete)
    fun showExerciseNotification(
        context: Context,          // Application context
        exercise: Exercise,       // Exercise data for notification content
        action: ExerciseAction,   // Type of action performed
        workoutDate: String       // Associated workout date
    ) {
        // Create notification channel for exercises
        createExerciseNotificationChannel(context)

        // Determine notification title and message based on action
        val (title, message) = when (action) {
            ExerciseAction.ADDED -> Pair(
                "Exercise Added!",
                "You logged ${exercise.name} for $workoutDate."
            )
            ExerciseAction.EDITED -> Pair(
                "Exercise Updated!",
                "Your ${exercise.name} exercise for $workoutDate was updated."
            )
            ExerciseAction.DELETED -> Pair(
                "Exercise Deleted",
                "Your ${exercise.name} exercise for $workoutDate was removed."
            )
        }

        // Create Intent to open MainActivity
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK  // Clear activity stack
        }

        // Create PendingIntent for notification tap action
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context,
            exercise.id,  // Unique request code per exercise
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Build the notification
        val builder = NotificationCompat.Builder(context, EXERCISE_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)  // Temporary icon (app launcher)
            .setContentTitle(title)  // Set notification title
            .setContentText(message)  // Set notification message
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)  // Default priority
            .setContentIntent(pendingIntent)  // Link to MainActivity
            .setAutoCancel(true)  // Auto-dismiss on tap

        // Show the notification with a unique ID
        with(NotificationManagerCompat.from(context)) {
            notify(EXERCISE_NOTIFICATION_ID + exercise.id, builder.build())  // Unique ID per exercise
        }
    }

    // Creates a notification channel for workout notifications (Android O+)
    private fun createWorkoutNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "GainTrack Workout Notification"  // Channel name
            val descriptionText = "Notification channel for GainTrack workout actions"  // Channel description
            val importance = NotificationManager.IMPORTANCE_DEFAULT  // Default importance
            val channel = NotificationChannel(WORKOUT_CHANNEL_ID, name, importance).apply {
                description = descriptionText  // Set channel description
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)  // Create channel
        }
    }

    // Creates a notification channel for exercise notifications (Android O+)
    private fun createExerciseNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "GainTrack Exercise Notification"  // Channel name
            val descriptionText = "Notification channel for GainTrack exercise actions"  // Channel description
            val importance = NotificationManager.IMPORTANCE_DEFAULT  // Default importance
            val channel = NotificationChannel(EXERCISE_CHANNEL_ID, name, importance).apply {
                description = descriptionText  // Set channel description
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)  // Create channel
        }
    }
}