package com.example.gaintrackrefactoring.data.exercise

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.example.gaintrackrefactoring.data.workout.Workout

// Represents an Exercise linked to a Workout.
@Entity(
    tableName = "exercises",
    foreignKeys = [
        ForeignKey(
            entity = Workout::class,
            parentColumns = ["id"],
            childColumns = ["workoutId"],
            onDelete = ForeignKey.CASCADE   // If the workout is deleted, delete all its exercises too
        )
    ]
)
data class Exercise(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val sets: Int,
    val reps: Int,
    val weight: Double,
    val workoutId: Int  // Foreign key to the Workout
)
