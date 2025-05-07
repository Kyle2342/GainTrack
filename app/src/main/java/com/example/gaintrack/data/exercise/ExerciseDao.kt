/*
 * ExerciseDao.kt
 *
 * Purpose: Defines the Data Access Object (DAO) for the Exercise entity in the GainTrack app’s Room
 * database, providing methods for performing CRUD operations (Create, Read, Update, Delete) on
 * exercise data. It supports adding, retrieving, updating, and deleting exercises, with queries
 * tailored to fetch exercises for specific workouts or users, enabling features like workout logging
 * and exercise management.
 *
 * Key Components:
 * - CRUD Operations: Includes methods to insert, update, delete, and query Exercise entities.
 * - Reactive Queries: Uses Flow to emit lists of exercises for real-time UI updates.
 * - User-Specific Queries: Retrieves exercises linked to a user’s workouts for personalized data.
 *
 * Notes: This DAO is used by ViewModels (e.g., ExerciseViewModel) to manage exercise data in screens
 * like ExerciseScreen and LogScreen. The queries join exercises with workouts to filter by user,
 * ensuring data privacy. Consider indexing workoutId for faster queries in production.
 */

package com.example.gaintrack.data.exercise

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// Defines the DAO for the Exercise entity in the Room database
@Dao
interface ExerciseDao {

    // Inserts a new exercise and returns the auto-generated ID
    @Insert
    suspend fun insert(exercise: Exercise): Long

    // Retrieves all exercises for a specific workout and user, emitted as a Flow
    @Query("""
    SELECT * FROM exercises 
    WHERE workoutId = :workoutId 
      AND workoutId IN (
          SELECT id FROM workouts WHERE userId = :userId
      )
""")
    fun getExercisesForUserWorkout(workoutId: Int, userId: Int): Flow<List<Exercise>>

    // Retrieves all exercises for all workouts of a specific user, emitted as a Flow
    @Query("""
    SELECT * FROM exercises 
    WHERE workoutId IN (
        SELECT id FROM workouts WHERE userId = :userId
    )
""")
    fun getAllExercisesForUser(userId: Int): Flow<List<Exercise>>

    // Updates an existing exercise in the database
    @Update
    suspend fun update(exercise: Exercise)

    // Deletes an exercise from the database
    @Delete
    suspend fun delete(exercise: Exercise)
}