package com.example.gaintrackrefactoring.data.workout

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.example.gaintrackrefactoring.data.user.User

// Represents a Workout linked to a User
@Entity(
    tableName = "workouts",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE // Delete workouts when user is deleted
        )
    ]
)
data class Workout(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val date: String,
    val targetMuscle: String,
    val lengthOfWorkout: String,
    val styleOfTraining: String,
    val description: String,
    val userId: Int // Foreign key to the User
)
