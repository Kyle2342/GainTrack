/*
 * User.kt
 *
 * Purpose: Defines the User entity for the GainTrack app’s Room database, representing a user’s
 * profile with an ID, username, and password. This entity is used for authentication, session
 * management, and profile operations, supporting features like login (via AuthNavGraph) and account
 * deletion (via SettingsScreen).
 *
 * Key Components:
 * - Entity Definition: Configures the User as a Room entity with a table name and primary key.
 * - Fields: Includes an auto-generated ID, username, and password for user identification.
 *
 * Notes: This entity is accessed via UserDao for CRUD operations (e.g., insert for sign-up, query for
 * login). The plaintext password field poses a security risk; hashing passwords (e.g., with BCrypt)
 * is recommended for production. Adding a unique index on username can improve query performance
 * and enforce uniqueness.
 */

package com.example.gaintrack.data.user

import androidx.room.Entity
import androidx.room.PrimaryKey

// Defines the User entity for the Room database
@Entity(tableName = "users")
data class User(
    // Primary key with auto-incrementing ID
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0, // Default to 0 for auto-generation
    val username: String, // User’s unique username
    val password: String // User’s password (stored plaintext)
)