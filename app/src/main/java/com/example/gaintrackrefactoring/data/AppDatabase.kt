package com.example.gaintrackrefactoring.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.gaintrackrefactoring.data.exercise.Exercise
import com.example.gaintrackrefactoring.data.exercise.ExerciseDao
import com.example.gaintrackrefactoring.data.user.User
import com.example.gaintrackrefactoring.data.user.UserDao
import com.example.gaintrackrefactoring.data.workout.Workout
import com.example.gaintrackrefactoring.data.workout.WorkoutDao


// Defines the Room database with all entities and their DAOs.
@Database(
    entities = [User::class, Workout::class, Exercise::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun exerciseDao(): ExerciseDao
}
