// data/User.kt
package com.shinki.store.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fullName: String,
    val phoneNumber: String,
    val email: String,
    val passwordHash: String, // В реальном приложении хэшируйте пароль
    val isLoggedIn: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

// data/LoginRequest.kt
data class LoginRequest(
    val phoneNumber: String,
    val password: String
)

data class RegisterRequest(
    val fullName: String,
    val phoneNumber: String,
    val email: String,
    val password: String
)

data class AuthResponse(
    val success: Boolean,
    val message: String,
    val userId: Long? = null,
    val user: User? = null
)