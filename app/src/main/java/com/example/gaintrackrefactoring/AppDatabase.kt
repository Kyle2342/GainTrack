package com.example.gaintrackrefactoring

import androidx.room.Database
import androidx.room.RoomDatabase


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
