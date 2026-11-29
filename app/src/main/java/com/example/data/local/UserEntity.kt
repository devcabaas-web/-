package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["emailNormalized"], unique = true)]
)
data class UserEntity(
    @PrimaryKey val uid: String,
    val fullName: String,
    val email: String,
    val emailNormalized: String,
    val phoneNumber: String = "",
    val organization: String = "",
    val bio: String = "",
    val passwordHash: String,
    val passwordSalt: String,
    val authProvider: String,
    val role: String = "MEMBER",
    val emailVerified: Boolean = false,
    val isSuspended: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val connectedGameHandle: String = "",
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val lastLoginAtMillis: Long
)
