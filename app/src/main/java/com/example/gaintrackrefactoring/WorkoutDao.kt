package com.example.gaintrackrefactoring

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface WorkoutDao {

    // Insert a new workout
    @Insert
    suspend fun insert(workout: Workout): Long

    // Get all workouts for a given user
    @Query("SELECT * FROM workouts WHERE userId = :userId")
    suspend fun getWorkoutsByUserId(userId: Int): List<Workout>

    // Update a workout
    @Update
    suspend fun update(workout: Workout)

    // Delete a workout
    @Delete
    suspend fun delete(workout: Workout)

    // Return just the date string (or null if no such row)
    @Query("SELECT date FROM workouts WHERE id = :id")
    suspend fun getDateById(id: Int): String?

}
