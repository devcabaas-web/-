package com.example.domain.model

enum class AuthEnvironmentMode(val label: String, val isRemoteServer: Boolean) {
    LOCAL_VAULT_DEMO("Local Device Vault (Demo)", false),
    FIREBASE_PRODUCTION("Firebase Authentication (Production)", true)
}

enum class UserRole(
    val displayName: String,
    val badgeCode: String,
    val hierarchyLevel: Int
) {
    MEMBER("Member", "MEMBER", 0),
    SUPPORT_AGENT("Support Agent", "SUPPORT", 1),
    CONTENT_MANAGER("Content Manager", "CONTENT", 2),
    MODERATOR("Moderator", "MOD", 3),
    ADMIN("Administrator", "ADMIN", 4),
    SUPER_ADMIN("Super Admin", "SUPER ADMIN", 5);

    val canAccessAdminCenter: Boolean
        get() = this != MEMBER

    val canManageUsersAndRoles: Boolean
        get() = this == SUPER_ADMIN || this == ADMIN

    val canAssignPrivilegedRoles: Boolean
        get() = this == SUPER_ADMIN

    val canManageContentAndGames: Boolean
        get() = this == SUPER_ADMIN || this == ADMIN || this == CONTENT_MANAGER

    val canModerateCommunity: Boolean
        get() = this == SUPER_ADMIN || this == ADMIN || this == MODERATOR

    val canManageSupport: Boolean
        get() = this == SUPER_ADMIN || this == ADMIN || this == SUPPORT_AGENT

    val canViewSecurityAuditLogs: Boolean
        get() = this == SUPER_ADMIN || this == ADMIN
}

data class UserProfile(
    val uid: String,
    val fullName: String,
    val email: String,
    val phoneNumber: String = "",
    val organization: String = "",
    val bio: String = "",
    val role: UserRole = UserRole.MEMBER,
    val emailVerified: Boolean = false,
    val isSuspended: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val connectedGameHandle: String = "",
    val authMode: AuthEnvironmentMode = AuthEnvironmentMode.LOCAL_VAULT_DEMO,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val lastLoginAtMillis: Long
) {
    val initials: String
        get() {
            val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            return when {
                parts.isEmpty() -> "HG"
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
    SETUP_KEY,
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
