package com.example.domain.model

enum class AuthEnvironmentMode(val label: String, val isRemoteServer: Boolean) {
    LOCAL_VAULT_DEMO("Local Device Vault (Demo)", false),
    FIREBASE_PRODUCTION("Firebase Authentication (Production)", true)
}

data class UserProfile(
    val uid: String,
    val fullName: String,
    val email: String,
    val phoneNumber: String = "",
    val organization: String = "",
    val bio: String = "",
    val authMode: AuthEnvironmentMode = AuthEnvironmentMode.LOCAL_VAULT_DEMO,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val lastLoginAtMillis: Long
) {
    val initials: String
        get() {
            val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            return when {
                parts.isEmpty() -> "MR"
                parts.size == 1 -> parts[0].take(2).uppercase()
                else -> "${parts.first().first()}${parts.last().first()}".uppercase()
            }
        }
}

data class AuthSession(
    val userId: String,
    val sessionToken: String,
    val authMode: AuthEnvironmentMode,
    val issuedAtMillis: Long
)

data class ReadinessCheckItem(
    val title: String,
    val detail: String,
    val isReady: Boolean
)

data class FirebaseReadinessStatus(
    val isGoogleServicesConfigured: Boolean,
    val activeMode: AuthEnvironmentMode,
    val checklist: List<ReadinessCheckItem>
)

enum class AuthField {
    FULL_NAME,
    EMAIL,
    PASSWORD,
    CONFIRM_PASSWORD,
    CURRENT_PASSWORD,
    PHONE,
    GENERAL
}

sealed interface AuthResult<out T> {
    data class Success<T>(
        val data: T,
        val mode: AuthEnvironmentMode,
        val message: String
    ) : AuthResult<T>

    data class Error(
        val message: String,
        val field: AuthField = AuthField.GENERAL
    ) : AuthResult<Nothing>
}

sealed interface SessionRestoreResult {
    data class Authenticated(
        val user: UserProfile,
        val session: AuthSession
    ) : SessionRestoreResult

    data object Unauthenticated : SessionRestoreResult
}
