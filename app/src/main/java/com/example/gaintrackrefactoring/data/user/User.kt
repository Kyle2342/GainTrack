package com.example.gaintrackrefactoring.data.user

import androidx.room.Entity
import androidx.room.PrimaryKey

// Represents a User entity with auto-generated ID.
@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val username: String,
    val password: String
)

