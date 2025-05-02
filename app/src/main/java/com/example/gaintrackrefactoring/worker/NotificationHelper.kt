package com.example.gaintrackrefactoring.worker

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.gaintrackrefactoring.MainActivity
import com.example.gaintrackrefactoring.R
import com.example.gaintrackrefactoring.data.exercise.Exercise
import com.example.gaintrackrefactoring.data.workout.Workout

object NotificationHelper {
    private const val WORKOUT_CHANNEL_ID = "edu.towson.cosc435.labsapp.gaintrack.workout.channel"
    private const val EXERCISE_CHANNEL_ID = "edu.towson.cosc435.labsapp.gaintrack.exercise.channel"
    private const val WORKOUT_NOTIFICATION_ID = 1 // Base ID for workouts
    private const val EXERCISE_NOTIFICATION_ID = 1000 // Base ID for exercises

    enum class WorkoutAction {
        ADDED, EDITED, DELETED
    }

    enum class ExerciseAction {
        ADDED, EDITED, DELETED
    }

    // Shows a notification for workout actions (add, edit, delete)
    fun showWorkoutNotification(
        context: Context,
        workout: Workout,
        action: WorkoutAction
    ) {
        // Ensure the notification channel is created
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

        // Create an Intent to open MainActivity
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        // Create a PendingIntent to handle the tap action
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Build the notification
        val builder = NotificationCompat.Builder(context, WORKOUT_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round) // Using ic_launcher_round for now
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        // Show the notification
        with(NotificationManagerCompat.from(context)) {
            notify(WORKOUT_NOTIFICATION_ID + workout.id, builder.build()) // Unique ID per workout
        }
    }

    // Shows a notification for exercise actions (add, edit, delete)
    fun showExerciseNotification(
        context: Context,
        exercise: Exercise,
        action: ExerciseAction,
        workoutDate: String
    ) {
        // Ensure the notification channel is created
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

        // Create an Intent to open MainActivity
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        // Create a PendingIntent to handle the tap action
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context,
            exercise.id, // Unique request code per exercise
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Build the notification
        val builder = NotificationCompat.Builder(context, EXERCISE_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round) // Using ic_launcher_round for now
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        // Show the notification
        with(NotificationManagerCompat.from(context)) {
            notify(EXERCISE_NOTIFICATION_ID + exercise.id, builder.build()) // Unique ID per exercise
        }
    }

    private fun createWorkoutNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "GainTrack Workout Notification"
            val descriptionText = "Notification channel for GainTrack workout actions"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(WORKOUT_CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createExerciseNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "GainTrack Exercise Notification"
            val descriptionText = "Notification channel for GainTrack exercise actions"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(EXERCISE_CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}