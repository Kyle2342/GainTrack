/*
 * Exercise.kt
 *
 * Purpose: Defines the Exercise entity for the GainTrack app’s Room database, representing an
 * exercise within a workout, linked to a Workout entity via a foreign key. This entity stores
 * details like exercise name, sets, reps, weight, and the associated workout ID, supporting workout
 * tracking and logging features.
 *
 * Key Components:
 * - Entity Definition: Configures the Exercise as a Room entity with a table name, primary key,
 *   and foreign key to Workout.
 * - Fields: Includes ID, name, sets, reps, weight, and workoutId for exercise data.
 * - Foreign Key: Links to Workout with CASCADE deletion to maintain data integrity.
 *
 * Notes: This entity is accessed via ExerciseDao for CRUD operations (e.g., insert for adding
 * exercises, query for displaying logs). The CASCADE deletion ensures exercises are removed when
 * their parent workout is deleted, maintaining consistency. Consider adding an index on workoutId
 * for query performance in production.
 */

package com.example.gaintrack.data.exercise

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.example.gaintrack.data.workout.Workout

// Defines the Exercise entity for the Room database
@Entity(
    tableName = "exercises", // Table name for exercises
    foreignKeys = [
        ForeignKey(
            entity = Workout::class, // Parent entity (Workout)
            parentColumns = ["id"], // Parent column (Workout ID)
            childColumns = ["workoutId"], // Child column (Exercise’s workout ID)
            onDelete = ForeignKey.CASCADE // Delete exercises if parent workout is deleted
        )
    ]
)
data class Exercise(
    // Primary key with auto-incrementing ID
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0, // Default to 0 for auto-generation
    val name: String, // Name of the exercise (e.g., "Bench Press")
    val sets: Int, // Number of sets performed
    val reps: Int, // Number of repetitions per set
    val weight: Double, // Weight used (in pounds or kilograms)
    val workoutId: Int // Foreign key linking to the parent Workout
)