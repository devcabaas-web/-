package com.example.domain.repository

import com.example.domain.model.AuthResult
import com.example.domain.model.AuthSession
import com.example.domain.model.FirebaseReadinessStatus
import com.example.domain.model.SessionRestoreResult
import com.example.domain.model.UserProfile
import com.example.domain.model.UserRole
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentSession: Flow<AuthSession?>
    val darkModeOverride: Flow<Boolean?>

    fun observeCurrentUser(): Flow<UserProfile?>

    fun observeAllUsers(requesterRole: UserRole): Flow<List<UserProfile>>

    fun observeHasSuperAdmin(): Flow<Boolean>

    fun isAdminSetupKeyConfigured(): Boolean

    suspend fun restoreSession(): SessionRestoreResult

    suspend fun register(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String
    ): AuthResult<UserProfile>

    suspend fun login(
        email: String,
        password: String
    ): AuthResult<UserProfile>

    suspend fun updateProfile(
        uid: String,
        fullName: String,
        email: String,
        phoneNumber: String,
        organization: String,
        bio: String
    ): AuthResult<UserProfile>

    suspend fun updateAccountPreferences(
        uid: String,
        notificationsEnabled: Boolean,
        connectedGameHandle: String
    ): AuthResult<UserProfile>

    suspend fun changePassword(
        uid: String,
        currentPassword: String,
        newPassword: String,
        confirmNewPassword: String
    ): AuthResult<Unit>

    suspend fun requestEmailVerification(uid: String): AuthResult<Unit>

    suspend fun requestPasswordRecovery(email: String): AuthResult<Unit>

    suspend fun claimInitialSuperAdmin(
        uid: String,
        setupKey: String,
        currentPassword: String
    ): AuthResult<UserProfile>

    suspend fun updateUserRole(
        actor: UserProfile,
        targetUid: String,
        newRole: UserRole
    ): AuthResult<UserProfile>

    suspend fun setUserSuspended(
        actor: UserProfile,
        targetUid: String,
        suspended: Boolean
    ): AuthResult<UserProfile>

    suspend fun logout()

    suspend fun deleteAccount(uid: String): AuthResult<Unit>

    suspend fun setDarkModeOverride(isDark: Boolean?)

    fun getFirebaseReadiness(): FirebaseReadinessStatus
}
