package com.example.gaintrackrefactoring.data.workout

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

    // Insert a new workout
    @Insert
    suspend fun insert(workout: Workout): Long

    // Get all workouts for a given user
    @Query("SELECT * FROM workouts WHERE userId = :userId")
    fun getWorkoutsByUserId(userId: Int): Flow<List<Workout>>

    // Update a workout
    @Update
    suspend fun update(workout: Workout)

    // Delete a workout
    @Delete
    suspend fun delete(workout: Workout)

    // Return just the date string
    @Query("SELECT date FROM workouts WHERE id = :id")
    suspend fun getDateById(id: Int): String

    // Sorts Workouts by date
    @Query("""
    SELECT * FROM workouts 
    WHERE userId = :userId 
    ORDER BY 
        substr(date, 7, 4),   -- year
        substr(date, 1, 2),   -- month
        substr(date, 4, 2)    -- day
""")
    fun getWorkoutsByUserIdOrderedByDate(userId: Int): Flow<List<Workout>>
}
