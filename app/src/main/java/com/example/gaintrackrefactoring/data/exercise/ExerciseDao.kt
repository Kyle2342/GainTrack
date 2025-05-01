package com.example.gaintrackrefactoring.data.exercise

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {

    // Insert a new exercise and return its generated ID
    @Insert
    suspend fun insert(exercise: Exercise): Long

    // Get all exercises that belong to particular workouts of a specific user
    @Query("""
    SELECT * FROM exercises 
    WHERE workoutId = :workoutId 
      AND workoutId IN (
          SELECT id FROM workouts WHERE userId = :userId
      )
""")
    fun getExercisesForUserWorkout(workoutId: Int, userId: Int): Flow<List<Exercise>>

    // Get all exercises for all workouts of a specific user
    @Query("""
    SELECT * FROM exercises 
    WHERE workoutId IN (
        SELECT id FROM workouts WHERE userId = :userId
    )
""")
    fun getAllExercisesForUser(userId: Int): Flow<List<Exercise>>

    // Update an existing exercise
    @Update
    suspend fun update(exercise: Exercise)

    // Delete an exercise
    @Delete
    suspend fun delete(exercise: Exercise)
}



