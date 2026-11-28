package com.example.domain.repository

import com.example.domain.model.AuthResult
import com.example.domain.model.AuthSession
import com.example.domain.model.FirebaseReadinessStatus
import com.example.domain.model.SessionRestoreResult
import com.example.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

/**
 * Production-ready authentication and profile repository contract.
 *
 * Active implementation: [com.example.data.repository.LocalVaultAuthRepository]
 * (PBKDF2 salted credential hashing + Android Keystore AES-256-GCM session storage).
 *
 * Production migration: Bind a FirebaseAuth-backed implementation once `google-services.json`
 * is provisioned and your chosen Firebase Auth providers are enabled in Firebase Console.
 */
interface AuthRepository {
    val currentSession: Flow<AuthSession?>
    val darkModeOverride: Flow<Boolean?>

    fun observeCurrentUser(): Flow<UserProfile?>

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

    suspend fun changePassword(
        uid: String,
        currentPassword: String,
        newPassword: String,
        confirmNewPassword: String
    ): AuthResult<Unit>

    suspend fun logout()

    suspend fun deleteAccount(uid: String): AuthResult<Unit>

    suspend fun setDarkModeOverride(isDark: Boolean?)

    fun getFirebaseReadiness(): FirebaseReadinessStatus
}
