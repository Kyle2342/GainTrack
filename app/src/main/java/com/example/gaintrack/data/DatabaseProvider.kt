/*
 * DatabaseProvider.kt
 *
 * Purpose: Provides a singleton instance of the Room database for the GainTrack app, ensuring
 * thread-safe access to the app’s local data storage. It configures and initializes the Room
 * database, which is used to persist workout, exercise, and log data, complementing SharedPreferences
 * (UserPrefs) for user-specific settings.
 *
 * Key Components:
 * - Singleton Pattern: Uses double-checked locking to create a single AppDatabase instance.
 * - Room Configuration: Sets up the database with a specific name and destructive migration strategy
 *   for development.
 * - Thread Safety: Employs @Volatile and synchronized blocks to prevent race conditions.
 *
 * Notes: This file is critical for managing the app’s local database, enabling persistent storage
 * of core data (e.g., workouts, exercises, logs) across app sessions. The destructive migration
 * strategy is suitable for development but should be replaced with proper migrations in production
 * to avoid data loss during schema changes.
 */

package com.example.gaintrack.data

import android.content.Context
import androidx.room.Room

// Singleton object for providing the Room database instance
// Ensures a single, thread-safe database instance for the app
object DatabaseProvider {
    // Volatile variable to store the database instance
    // Prevents partial initialization in multi-threaded environments
    @Volatile
    private var INSTANCE: AppDatabase? = null

    // Retrieve or create the Room database instance
    // Provides access to the app’s local database for data persistence
    fun getDatabase(context: Context): AppDatabase {
        // Return existing instance if available
        return INSTANCE ?: synchronized(this) {
            // Double-checked locking to ensure single instance creation
            // Prevents multiple threads from creating duplicate instances
            val instance = Room.databaseBuilder(
                context.applicationContext, // Use application context to avoid leaks
                AppDatabase::class.java, // Database class
                "gaintrack_db" // Database name
            )
                .fallbackToDestructiveMigration() // Clear DB on schema changes
                .build() // Create database instance
            // Store the created instance
            INSTANCE = instance
            // Return the instance
            instance
        }
    }
}