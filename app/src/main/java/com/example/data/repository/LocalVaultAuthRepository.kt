package com.example.data.repository

import com.example.data.local.AuditLogDao
import com.example.data.local.AuditLogEntity
import com.example.data.local.UserDao
import com.example.data.local.UserEntity
import com.example.data.local.UserNotificationDao
import com.example.data.local.UserNotificationEntity
import com.example.data.session.SessionStore
import com.example.domain.model.AuthEnvironmentMode
import com.example.domain.model.AuthField
import com.example.domain.model.AuthResult
import com.example.domain.model.AuthSession
import com.example.domain.model.FirebaseReadinessStatus
import com.example.domain.model.SessionRestoreResult
import com.example.domain.model.UserProfile
import com.example.domain.model.UserRole
import com.example.domain.repository.AuthRepository
import com.example.domain.validation.AuthValidator
import com.example.security.PasswordHasher
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class LocalVaultAuthRepository(
    private val userDao: UserDao,
    private val sessionStorage: SessionStore,
    private val passwordHasher: PasswordHasher,
    private val readinessProvider: () -> FirebaseReadinessStatus,
    private val adminSetupKeyProvider: () -> String = { "" },
    private val auditLogDao: AuditLogDao? = null,
    private val userNotificationDao: UserNotificationDao? = null,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : AuthRepository {

    private val secureRandom = SecureRandom()

    override val currentSession: Flow<AuthSession?> = sessionStorage.observeSession()
    override val darkModeOverride: Flow<Boolean?> = sessionStorage.observeDarkModeOverride()

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeCurrentUser(): Flow<UserProfile?> {
        return currentSession.flatMapLatest { session ->
            if (session == null) {
                flowOf(null)
            } else {
                userDao.observeUserById(session.userId).map { entity ->
                    if (entity != null && !entity.isSuspended) entity.toDomain() else null
                }
            }
        }
    }

    override fun observeAllUsers(requesterRole: UserRole): Flow<List<UserProfile>> {
        if (!requesterRole.canManageUsersAndRoles) return flowOf(emptyList())
        return userDao.observeAllUsers().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeHasSuperAdmin(): Flow<Boolean> =
        userDao.observeAllUsers().map { users ->
            users.any { it.role == UserRole.SUPER_ADMIN.name }
        }

    override fun isAdminSetupKeyConfigured(): Boolean =
        adminSetupKeyProvider().trim().isNotEmpty()

    override suspend fun restoreSession(): SessionRestoreResult = withContext(ioDispatcher) {
        val session = sessionStorage.getSession() ?: return@withContext SessionRestoreResult.Unauthenticated
        val user = userDao.getUserById(session.userId)
        if (user == null || user.isSuspended) {
            sessionStorage.clearSession()
            SessionRestoreResult.Unauthenticated
        } else {
            SessionRestoreResult.Authenticated(user = user.toDomain(), session = session)
        }
    }

    override suspend fun register(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String
    ): AuthResult<UserProfile> = withContext(ioDispatcher) {
        val nameValidation = AuthValidator.validateFullName(fullName)
        if (!nameValidation.isValid) {
            return@withContext AuthResult.Error(
                nameValidation.errorMessage ?: "Invalid full name.",
                AuthField.FULL_NAME
            )
        }

        val emailValidation = AuthValidator.validateEmail(email)
        if (!emailValidation.isValid) {
            return@withContext AuthResult.Error(
                emailValidation.errorMessage ?: "Invalid email address.",
                AuthField.EMAIL
            )
        }

        val passwordValidation = AuthValidator.validatePassword(password)
        if (!passwordValidation.isValid) {
            return@withContext AuthResult.Error(
                passwordValidation.errorMessage ?: "Password does not meet security rules.",
                AuthField.PASSWORD
            )
        }

        val confirmValidation = AuthValidator.validateConfirmPassword(password, confirmPassword)
        if (!confirmValidation.isValid) {
            return@withContext AuthResult.Error(
                confirmValidation.errorMessage ?: "Passwords do not match.",
                AuthField.CONFIRM_PASSWORD
            )
        }

        val emailNormalized = AuthValidator.normalizeEmail(email)
        val existing = userDao.getUserByEmail(emailNormalized)
        if (existing != null) {
            return@withContext AuthResult.Error(
                "An account with this email already exists in the local vault.",
                AuthField.EMAIL
            )
        }

        val now = System.currentTimeMillis()
        val uid = "HID-${UUID.randomUUID().toString().take(8).uppercase()}"
        val hashed = passwordHasher.hash(password.toCharArray())

        // Public registration ALWAYS creates a standard MEMBER account—never privileged roles.
        val entity = UserEntity(
            uid = uid,
            fullName = fullName.trim(),
            email = email.trim(),
            emailNormalized = emailNormalized,
            passwordHash = hashed.hashHex,
            passwordSalt = hashed.saltHex,
            authProvider = AuthEnvironmentMode.LOCAL_VAULT_DEMO.name,
            role = UserRole.MEMBER.name,
            emailVerified = false,
            isSuspended = false,
            notificationsEnabled = true,
            connectedGameHandle = "",
            createdAtMillis = now,
            updatedAtMillis = now,
            lastLoginAtMillis = now
        )

        userDao.insertUser(entity)
        val session = createAndSaveSession(uid = uid, now = now)
        val domainUser = entity.toDomain()

        recordAudit(
            actor = domainUser,
            action = "ACCOUNT_REGISTERED",
            targetType = "USER",
            targetId = uid,
            details = "Registered standard MEMBER account in local cryptographic vault."
        )
        userNotificationDao?.insertNotification(
            UserNotificationEntity(
                id = "notif_${UUID.randomUUID()}",
                userId = uid,
                title = "HIMILO ID Created (Local Vault)",
                message = "Welcome to HIMILO GLOBAL. Your credentials are PBKDF2-protected locally. Connect Firebase to enable cloud sync and email verification.",
                category = "Security",
                isRead = false,
                createdAtMillis = now
            )
        )

        AuthResult.Success(
            data = domainUser,
            mode = session.authMode,
            message = "Local HIMILO ID created. Credentials hashed on-device; remote cloud sync awaits Firebase setup."
        )
    }

    override suspend fun login(
        email: String,
        password: String
    ): AuthResult<UserProfile> = withContext(ioDispatcher) {
        val emailValidation = AuthValidator.validateEmail(email)
        if (!emailValidation.isValid) {
            return@withContext AuthResult.Error(
                emailValidation.errorMessage ?: "Invalid email address.",
                AuthField.EMAIL
            )
        }

        val passwordValidation = AuthValidator.validateLoginPassword(password)
        if (!passwordValidation.isValid) {
            return@withContext AuthResult.Error(
                passwordValidation.errorMessage ?: "Password is required.",
                AuthField.PASSWORD
            )
        }

        val emailNormalized = AuthValidator.normalizeEmail(email)
        val existing = userDao.getUserByEmail(emailNormalized)
            ?: return@withContext AuthResult.Error(
                "No local vault account found for that email address.",
                AuthField.EMAIL
            )

        if (existing.isSuspended) {
            return@withContext AuthResult.Error(
                "This account is suspended by an administrator.",
                AuthField.GENERAL
            )
        }

        val verified = passwordHasher.verify(
            password = password.toCharArray(),
            saltHex = existing.passwordSalt,
            expectedHashHex = existing.passwordHash
        )

        if (!verified) {
            return@withContext AuthResult.Error(
                "Incorrect password. Local hash verification failed.",
                AuthField.PASSWORD
            )
        }

        val now = System.currentTimeMillis()
        val updated = existing.copy(lastLoginAtMillis = now)
        userDao.updateUser(updated)
        val session = createAndSaveSession(uid = updated.uid, now = now)
        val domainUser = updated.toDomain()

        recordAudit(
            actor = domainUser,
            action = "USER_LOGIN",
            targetType = "SESSION",
            targetId = updated.uid,
            details = "Authenticated via local PBKDF2 vault verification."
        )

        AuthResult.Success(
            data = domainUser,
            mode = session.authMode,
            message = "Verified against local device vault."
        )
    }

    override suspend fun updateProfile(
        uid: String,
        fullName: String,
        email: String,
        phoneNumber: String,
        organization: String,
        bio: String
    ): AuthResult<UserProfile> = withContext(ioDispatcher) {
        val nameValidation = AuthValidator.validateFullName(fullName)
        if (!nameValidation.isValid) {
            return@withContext AuthResult.Error(
                nameValidation.errorMessage ?: "Invalid full name.",
                AuthField.FULL_NAME
            )
        }

        val emailValidation = AuthValidator.validateEmail(email)
        if (!emailValidation.isValid) {
            return@withContext AuthResult.Error(
                emailValidation.errorMessage ?: "Invalid email address.",
                AuthField.EMAIL
            )
        }

        val phoneValidation = AuthValidator.validateOptionalPhone(phoneNumber)
        if (!phoneValidation.isValid) {
            return@withContext AuthResult.Error(
                phoneValidation.errorMessage ?: "Invalid phone number.",
                AuthField.PHONE
            )
        }

        val current = userDao.getUserById(uid)
            ?: return@withContext AuthResult.Error("Active user record not found.", AuthField.GENERAL)

        val newEmailNormalized = AuthValidator.normalizeEmail(email)
        if (newEmailNormalized != current.emailNormalized) {
            val conflicting = userDao.getUserByEmail(newEmailNormalized)
            if (conflicting != null && conflicting.uid != uid) {
                return@withContext AuthResult.Error(
                    "Another local account already uses this email address.",
                    AuthField.EMAIL
                )
            }
        }

        val now = System.currentTimeMillis()
        val emailChanged = newEmailNormalized != current.emailNormalized
        val updated = current.copy(
            fullName = fullName.trim(),
            email = email.trim(),
            emailNormalized = newEmailNormalized,
            emailVerified = if (emailChanged) false else current.emailVerified,
            phoneNumber = phoneNumber.trim(),
            organization = organization.trim().take(80),
            bio = bio.trim().take(200),
            updatedAtMillis = now
        )
        userDao.updateUser(updated)
        val domainUser = updated.toDomain()

        recordAudit(
            actor = domainUser,
            action = "PROFILE_UPDATED",
            targetType = "USER",
            targetId = uid,
            details = "Updated profile fields."
        )

        AuthResult.Success(
            data = domainUser,
            mode = AuthEnvironmentMode.LOCAL_VAULT_DEMO,
            message = "Profile saved to encrypted local vault."
        )
    }

    override suspend fun updateAccountPreferences(
        uid: String,
        notificationsEnabled: Boolean,
        connectedGameHandle: String
    ): AuthResult<UserProfile> = withContext(ioDispatcher) {
        val current = userDao.getUserById(uid)
            ?: return@withContext AuthResult.Error("Active user record not found.", AuthField.GENERAL)

        val cleanHandle = connectedGameHandle.trim()
        if (cleanHandle.isNotEmpty() && (cleanHandle.length < 3 || cleanHandle.length > 24)) {
            return@withContext AuthResult.Error(
                "Game handle must be 3 to 24 characters.",
                AuthField.GENERAL
            )
        }

        val updated = current.copy(
            notificationsEnabled = notificationsEnabled,
            connectedGameHandle = cleanHandle,
            updatedAtMillis = System.currentTimeMillis()
        )
        userDao.updateUser(updated)
        val domainUser = updated.toDomain()

        AuthResult.Success(
            data = domainUser,
            mode = AuthEnvironmentMode.LOCAL_VAULT_DEMO,
            message = "Account preferences and pre-reserved HIMILO ROLEPLAY handle saved locally."
        )
    }

    override suspend fun changePassword(
        uid: String,
        currentPassword: String,
        newPassword: String,
        confirmNewPassword: String
    ): AuthResult<Unit> = withContext(ioDispatcher) {
        if (currentPassword.isEmpty()) {
            return@withContext AuthResult.Error(
                "Enter your current password to authorize this change.",
                AuthField.CURRENT_PASSWORD
            )
        }

        val newPassValidation = AuthValidator.validatePassword(newPassword)
        if (!newPassValidation.isValid) {
            return@withContext AuthResult.Error(
                newPassValidation.errorMessage ?: "New password does not meet security rules.",
                AuthField.PASSWORD
            )
        }

        val confirmValidation = AuthValidator.validateConfirmPassword(newPassword, confirmNewPassword)
        if (!confirmValidation.isValid) {
            return@withContext AuthResult.Error(
                confirmValidation.errorMessage ?: "New passwords do not match.",
                AuthField.CONFIRM_PASSWORD
            )
        }

        val current = userDao.getUserById(uid)
            ?: return@withContext AuthResult.Error("Active user record not found.", AuthField.GENERAL)

        val currentVerified = passwordHasher.verify(
            password = currentPassword.toCharArray(),
            saltHex = current.passwordSalt,
            expectedHashHex = current.passwordHash
        )
        if (!currentVerified) {
            return@withContext AuthResult.Error(
                "Current password is incorrect.",
                AuthField.CURRENT_PASSWORD
            )
        }

        val newHashed = passwordHasher.hash(newPassword.toCharArray())
        val now = System.currentTimeMillis()
        val updated = current.copy(
            passwordHash = newHashed.hashHex,
            passwordSalt = newHashed.saltHex,
            updatedAtMillis = now
        )
        userDao.updateUser(updated)
        createAndSaveSession(uid = uid, now = now)

        recordAudit(
            actor = updated.toDomain(),
            action = "PASSWORD_ROTATED",
            targetType = "USER",
            targetId = uid,
            details = "Password re-hashed and session token rotated."
        )

        AuthResult.Success(
            data = Unit,
            mode = AuthEnvironmentMode.LOCAL_VAULT_DEMO,
            message = "Password re-hashed and session rotated."
        )
    }

    override suspend fun requestEmailVerification(uid: String): AuthResult<Unit> = withContext(ioDispatcher) {
        val readiness = readinessProvider()
        if (!readiness.isGoogleServicesConfigured) {
            return@withContext AuthResult.Error(
                "Email verification is unavailable in Local Vault mode. Connect Firebase Authentication (google-services.json) or an SMTP verification backend first.",
                AuthField.EMAIL
            )
        }
        AuthResult.Error(
            "Firebase credential detected, but remote FirebaseAuth verification provider is not bound yet.",
            AuthField.EMAIL
        )
    }

    override suspend fun requestPasswordRecovery(email: String): AuthResult<Unit> = withContext(ioDispatcher) {
        val emailCheck = AuthValidator.validateEmail(email)
        if (!emailCheck.isValid) {
            return@withContext AuthResult.Error(
                emailCheck.errorMessage ?: "Enter a valid email address.",
                AuthField.EMAIL
            )
        }
        val readiness = readinessProvider()
        if (!readiness.isGoogleServicesConfigured) {
            return@withContext AuthResult.Error(
                "Remote password recovery emails cannot be sent in Local Device Vault mode. Configure Firebase Authentication or a backend mailer; signed-in members can rotate their password inside Security Settings.",
                AuthField.GENERAL
            )
        }
        AuthResult.Error(
            "Remote FirebaseAuth password reset flow is not bound yet.",
            AuthField.GENERAL
        )
    }

    override suspend fun claimInitialSuperAdmin(
        uid: String,
        setupKey: String,
        currentPassword: String
    ): AuthResult<UserProfile> = withContext(ioDispatcher) {
        val configuredKey = adminSetupKeyProvider().trim()
        if (configuredKey.isEmpty()) {
            return@withContext AuthResult.Error(
                "Controlled Super Admin provisioning is locked: HIMILO_ADMIN_SETUP_KEY is not configured in AI Studio Secrets / .env.",
                AuthField.SETUP_KEY
            )
        }

        if (userDao.countUsersByRole(UserRole.SUPER_ADMIN.name) > 0) {
            return@withContext AuthResult.Error(
                "An initial Super Admin already exists. Additional privileged roles must be assigned by the Super Admin.",
                AuthField.GENERAL
            )
        }

        val current = userDao.getUserById(uid)
            ?: return@withContext AuthResult.Error("Active user record not found.", AuthField.GENERAL)

        val keyMatches = MessageDigest.isEqual(
            configuredKey.toByteArray(Charsets.UTF_8),
            setupKey.trim().toByteArray(Charsets.UTF_8)
        )
        if (!keyMatches) {
            return@withContext AuthResult.Error(
                "Invalid operator setup key.",
                AuthField.SETUP_KEY
            )
        }

        if (currentPassword.isEmpty() || !passwordHasher.verify(
                password = currentPassword.toCharArray(),
                saltHex = current.passwordSalt,
                expectedHashHex = current.passwordHash
            )
        ) {
            return@withContext AuthResult.Error(
                "Current account password verification failed.",
                AuthField.CURRENT_PASSWORD
            )
        }

        val updated = current.copy(
            role = UserRole.SUPER_ADMIN.name,
            updatedAtMillis = System.currentTimeMillis()
        )
        userDao.updateUser(updated)
        val domainUser = updated.toDomain()

        recordAudit(
            actor = domainUser,
            action = "INITIAL_SUPER_ADMIN_CLAIMED",
            targetType = "ROLE",
            targetId = uid,
            details = "Initial Super Admin provisioned through controlled setup key verification."
        )

        AuthResult.Success(
            data = domainUser,
            mode = AuthEnvironmentMode.LOCAL_VAULT_DEMO,
            message = "Initial Super Admin role assigned cleanly to ${domainUser.email}."
        )
    }

    override suspend fun updateUserRole(
        actor: UserProfile,
        targetUid: String,
        newRole: UserRole
    ): AuthResult<UserProfile> = withContext(ioDispatcher) {
        if (!actor.role.canManageUsersAndRoles) {
            return@withContext AuthResult.Error(
                "Permission denied: only Administrator or Super Admin can modify roles.",
                AuthField.GENERAL
            )
        }
        if ((newRole == UserRole.SUPER_ADMIN || newRole == UserRole.ADMIN) && !actor.role.canAssignPrivilegedRoles) {
            return@withContext AuthResult.Error(
                "Permission denied: only Super Admin can grant Administrator or Super Admin roles.",
                AuthField.GENERAL
            )
        }
        val target = userDao.getUserById(targetUid)
            ?: return@withContext AuthResult.Error("Target user not found.", AuthField.GENERAL)

        if (target.role == UserRole.SUPER_ADMIN.name && !actor.role.canAssignPrivilegedRoles) {
            return@withContext AuthResult.Error(
                "Permission denied: cannot modify a Super Admin account.",
                AuthField.GENERAL
            )
        }

        if (target.role == UserRole.SUPER_ADMIN.name &&
            newRole != UserRole.SUPER_ADMIN &&
            userDao.countUsersByRole(UserRole.SUPER_ADMIN.name) <= 1
        ) {
            return@withContext AuthResult.Error(
                "Cannot demote the last remaining Super Admin.",
                AuthField.GENERAL
            )
        }

        val updated = target.copy(
            role = newRole.name,
            updatedAtMillis = System.currentTimeMillis()
        )
        userDao.updateUser(updated)
        val domainTarget = updated.toDomain()

        recordAudit(
            actor = actor,
            action = "USER_ROLE_CHANGED",
            targetType = "USER",
            targetId = targetUid,
            details = "Changed role of ${target.email} from ${target.role} to ${newRole.name}."
        )

        AuthResult.Success(
            data = domainTarget,
            mode = AuthEnvironmentMode.LOCAL_VAULT_DEMO,
            message = "Updated ${domainTarget.fullName} role to ${newRole.displayName}."
        )
    }

    override suspend fun setUserSuspended(
        actor: UserProfile,
        targetUid: String,
        suspended: Boolean
    ): AuthResult<UserProfile> = withContext(ioDispatcher) {
        if (!actor.role.canManageUsersAndRoles) {
            return@withContext AuthResult.Error("Permission denied.", AuthField.GENERAL)
        }
        if (actor.uid == targetUid) {
            return@withContext AuthResult.Error("Cannot suspend your own active account.", AuthField.GENERAL)
        }
        val target = userDao.getUserById(targetUid)
            ?: return@withContext AuthResult.Error("Target user not found.", AuthField.GENERAL)
        if (target.role == UserRole.SUPER_ADMIN.name) {
            return@withContext AuthResult.Error("Super Admin accounts cannot be suspended.", AuthField.GENERAL)
        }

        val updated = target.copy(
            isSuspended = suspended,
            updatedAtMillis = System.currentTimeMillis()
        )
        userDao.updateUser(updated)

        recordAudit(
            actor = actor,
            action = if (suspended) "USER_SUSPENDED" else "USER_REACTIVATED",
            targetType = "USER",
            targetId = targetUid,
            details = "${if (suspended) "Suspended" else "Reactivated"} ${target.email}."
        )

        AuthResult.Success(
            data = updated.toDomain(),
            mode = AuthEnvironmentMode.LOCAL_VAULT_DEMO,
            message = if (suspended) "Account suspended." else "Account reactivated."
        )
    }

    override suspend fun logout() = withContext(ioDispatcher) {
        sessionStorage.clearSession()
    }

    override suspend fun deleteAccount(uid: String): AuthResult<Unit> = withContext(ioDispatcher) {
        userDao.deleteUserById(uid)
        sessionStorage.clearSession()
        AuthResult.Success(
            data = Unit,
            mode = AuthEnvironmentMode.LOCAL_VAULT_DEMO,
            message = "Local account and encrypted session removed."
        )
    }

    override suspend fun setDarkModeOverride(isDark: Boolean?) {
        sessionStorage.setDarkModeOverride(isDark)
    }

    override fun getFirebaseReadiness(): FirebaseReadinessStatus = readinessProvider()

    private suspend fun createAndSaveSession(uid: String, now: Long): AuthSession {
        val tokenBytes = ByteArray(24).apply { secureRandom.nextBytes(this) }
        val token = tokenBytes.joinToString("") { "%02x".format(it) }
        val session = AuthSession(
            userId = uid,
            sessionToken = token,
            authMode = AuthEnvironmentMode.LOCAL_VAULT_DEMO,
            issuedAtMillis = now
        )
        sessionStorage.saveSession(session)
        return session
    }

    private suspend fun recordAudit(
        actor: UserProfile,
        action: String,
        targetType: String,
        targetId: String,
        details: String
    ) {
        auditLogDao?.insertAuditLog(
            AuditLogEntity(
                id = "audit_${UUID.randomUUID()}",
                actorUid = actor.uid,
                actorEmail = actor.email,
                actorRole = actor.role.name,
                action = action,
                targetType = targetType,
                targetId = targetId,
                details = details,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    private fun UserEntity.toDomain(): UserProfile {
        val mode = AuthEnvironmentMode.entries.firstOrNull { it.name == authProvider }
            ?: AuthEnvironmentMode.LOCAL_VAULT_DEMO
        val parsedRole = UserRole.entries.firstOrNull { it.name == role } ?: UserRole.MEMBER
        return UserProfile(
            uid = uid,
            fullName = fullName,
            email = email,
            phoneNumber = phoneNumber,
            organization = organization,
            bio = bio,
            role = parsedRole,
            emailVerified = emailVerified,
            isSuspended = isSuspended,
            notificationsEnabled = notificationsEnabled,
            connectedGameHandle = connectedGameHandle,
            authMode = mode,
            createdAtMillis = createdAtMillis,
            updatedAtMillis = updatedAtMillis,
            lastLoginAtMillis = lastLoginAtMillis
        )
    }
}
