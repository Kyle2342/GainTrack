package com.example.gaintrackrefactoring.data

import android.content.Context
import androidx.room.Room

// Singleton object that provides the Room database instance.
object DatabaseProvider {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        // Double-checked locking to ensure only one instance is created.
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "gaintrack_db"
            )
                .fallbackToDestructiveMigration() // Clears DB if schema changes (useful in dev)
                .build()
            INSTANCE = instance
            instance
        }
    }
}