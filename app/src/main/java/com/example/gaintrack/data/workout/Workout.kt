/*
 * Workout.kt
 *
 * Purpose: Defines the Workout entity for the GainTrack app’s Room database, representing a user’s
 * workout session with details like date, target muscle, duration, training style, and description.
 * Linked to a User entity via a foreign key, it supports workout tracking and logging features in
 * the app.
 *
 * Key Components:
 * - Entity Definition: Configures the Workout as a Room entity with a table name, primary key, and
 *   foreign key to User.
 * - Fields: Includes ID, date, targetMuscle, lengthOfWorkout, styleOfTraining, description, and
 *   userId for workout data.
 * - Foreign Key: Links to User with CASCADE deletion to maintain data integrity.
 *
 * Notes: This entity is accessed via WorkoutDao for CRUD operations (e.g., insert for new workouts,
 * query for logs). The CASCADE deletion ensures workouts are removed when the user is deleted,
 * maintaining consistency. Consider validating the date format and indexing userId for query
 * performance in production.
 */

package com.example.gaintrack.data.workout

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.example.gaintrack.data.user.User

// Defines the Workout entity for the Room database
@Entity(
    tableName = "workouts", // Table name for workouts
    foreignKeys = [
        ForeignKey(
            entity = User::class, // Parent entity (User)
            parentColumns = ["id"], // Parent column (User ID)
            childColumns = ["userId"], // Child column (Workout’s user ID)
            onDelete = ForeignKey.CASCADE // Delete workouts if parent user is deleted
        )
    ]
)
data class Workout(
    // Primary key with auto-incrementing ID
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0, // Default to 0 for auto-generation
    val date: String, // Date of the workout (e.g., "MM-DD-YYYY")
    val targetMuscle: String, // Muscle group targeted (e.g., "Chest")
    val lengthOfWorkout: String, // Duration of the workout (e.g., "1 hour")
    val styleOfTraining: String, // Training style (e.g., "Strength")
    val description: String, // Additional workout notes
    val userId: Int // Foreign key linking to the parent User
)