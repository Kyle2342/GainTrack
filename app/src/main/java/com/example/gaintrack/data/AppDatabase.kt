/*
 * AppDatabase.kt
 *
 * Purpose: Defines the Room database for the GainTrack app, serving as the central hub for local
 * data storage of user profiles, workouts, and exercises. It specifies the database entities and
 * provides access to their corresponding Data Access Objects (DAOs) for CRUD operations, working
 * in conjunction with DatabaseProvider to ensure a singleton instance.
 *
 * Key Components:
 * - Entities: Includes User, Workout, and Exercise entities for storing user data, workout records,
 *   and exercise details.
 * - DAOs: Provides UserDao, WorkoutDao, and ExerciseDao for database operations.
 * - Room Configuration: Configures the database with a version and entity list.
 *
 * Notes: This file is critical for the app’s data persistence, enabling storage and retrieval
 * of core data (user profiles, workouts, exercises) used by screens like WorkoutScreen, ExerciseScreen,
 * and LogScreen. It integrates with DatabaseProvider for thread-safe access and complements
 * UserPrefs for lightweight settings, ensuring a robust data management system. The database version
 * must be incremented with schema changes, and migrations should be added for production to avoid
 * data loss.
 */

package com.example.gaintrack.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.gaintrack.data.exercise.Exercise
import com.example.gaintrack.data.exercise.ExerciseDao
import com.example.gaintrack.data.user.User
import com.example.gaintrack.data.user.UserDao
import com.example.gaintrack.data.workout.Workout
import com.example.gaintrack.data.workout.WorkoutDao

// Defines the Room database for the GainTrack app
// Central hub for storing user, workout, and exercise data
@Database(
    entities = [User::class, Workout::class, Exercise::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    // Provide access to User DAO for user data operations
    // Enables CRUD operations for user profiles
    abstract fun userDao(): UserDao

    // Provide access to Workout DAO for workout data operations
    // Enables CRUD operations for workout records
    abstract fun workoutDao(): WorkoutDao

    // Provide access to Exercise DAO for exercise data operations
    // Enables CRUD operations for exercise details
    abstract fun exerciseDao(): ExerciseDao
}