/*
 * WorkoutDao.kt
 *
 * Purpose: Defines the Data Access Object (DAO) for the Workout entity in the GainTrack app’s Room
 * database, providing methods for performing CRUD operations (Create, Read, Update, Delete) on
 * workout data. It supports adding, retrieving, updating, and deleting workouts, with queries to
 * fetch user-specific workouts and sort by date, enabling features like workout logging and history
 * display.
 *
 * Key Components:
 * - CRUD Operations: Includes methods to insert, update, delete, and query Workout entities.
 * - Reactive Queries: Uses Flow to emit lists of workouts for real-time UI updates.
 * - Date Sorting: Provides a query to sort workouts by date for organized display.
 * - User-Specific Queries: Filters workouts by user ID for personalized data.
 *
 * Notes: This DAO is used by ViewModels (e.g., WorkoutViewModel) to manage workout data in screens
 * like WorkoutScreen and LogScreen. The date sorting query assumes a specific date format
 * (MM-DD-YYYY); ensure consistency in data entry. Consider indexing userId for faster queries in
 * production.
 */

package com.example.gaintrack.data.workout

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// Defines the DAO for the Workout entity in the Room database
@Dao
interface WorkoutDao {

    // Inserts a new workout and returns the auto-generated ID
    @Insert
    suspend fun insert(workout: Workout): Long

    // Retrieves all workouts for a specific user, emitted as a Flow
    @Query("SELECT * FROM workouts WHERE userId = :userId")
    fun getWorkoutsByUserId(userId: Int): Flow<List<Workout>>

    // Updates an existing workout in the database
    @Update
    suspend fun update(workout: Workout)

    // Deletes a workout from the database
    @Delete
    suspend fun delete(workout: Workout)

    // Retrieves the date of a specific workout by its ID
    @Query("SELECT date FROM workouts WHERE id = :id")
    suspend fun getDateById(id: Int): String

    // Retrieves all workouts for a specific user, sorted by date (MM-DD-YYYY format)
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