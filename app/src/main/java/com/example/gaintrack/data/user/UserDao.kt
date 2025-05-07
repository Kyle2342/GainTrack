/*
 * UserDao.kt
 *
 * Purpose: Defines the Data Access Object (DAO) for the User entity in the GainTrack app’s Room
 * database, providing methods for performing CRUD operations (Create, Read, Update, Delete) on user
 * data. It supports user authentication, profile management, and account deletion, enabling features
 * like login (via AuthNavGraph) and user settings management.
 *
 * Key Components:
 * - CRUD Operations: Includes methods to insert, query, and delete User entities.
 * - Authentication: Provides queries for validating usernames and passwords during login.
 * - User Retrieval: Supports fetching user data by ID or username for profile and session management.
 *
 * Notes: This DAO is used by ViewModels (e.g., AuthViewModel) to manage user data during
 * authentication and profile operations. It integrates with AppDatabase and DatabaseProvider for
 * database access. Ensure proper indexing on username for efficient queries in production, and
 * consider hashing passwords for security instead of storing them plaintext.
 */

package com.example.gaintrack.data.user

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

// Defines the DAO for the User entity in the Room database
@Dao
interface UserDao {

    // Inserts a new user and returns the auto-generated ID
    @Insert
    suspend fun insert(user: User): Long

    // Retrieves a user by their username, returning null if not found
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    // Authenticates a user by username and password, returning null if credentials don’t match
    @Query("SELECT * FROM users WHERE username = :username AND password = :password LIMIT 1")
    suspend fun getUserByUsernameAndPassword(username: String, password: String): User?

    // Deletes a user from the database
    @Delete
    suspend fun delete(user: User)

    // Retrieves a user by their ID, returning the user object
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Int): User
}