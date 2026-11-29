package com.example.data.repository

import com.example.data.local.UserDao
import com.example.data.local.UserEntity
import com.example.data.session.SessionStore
import com.example.domain.model.AuthEnvironmentMode
import com.example.domain.model.AuthField
import com.example.domain.model.AuthResult
import com.example.domain.model.AuthSession
import com.example.domain.model.FirebaseReadinessStatus
import com.example.domain.model.SessionRestoreResult
import com.example.domain.model.UserProfile
import com.example.domain.repository.AuthRepository
import com.example.domain.validation.AuthValidator
import com.example.security.PasswordHasher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.security.SecureRandom
import java.util.UUID

class LocalVaultAuthRepository(
    private val userDao: UserDao,
    private val sessionStorage: SessionStore,
    private val passwordHasher: PasswordHasher,
    private val readinessProvider: () -> FirebaseReadinessStatus,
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
                    entity?.toDomain()
                }
            }
        }
    }

    override suspend fun restoreSession(): SessionRestoreResult = withContext(ioDispatcher) {
        val session = sessionStorage.getSession() ?: return@withContext SessionRestoreResult.Unauthenticated
        val user = userDao.getUserById(session.userId)
        if (user == null) {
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
        val uid = "MRC-${UUID.randomUUID().toString().take(8).uppercase()}"
        val hashed = passwordHasher.hash(password.toCharArray())

        val entity = UserEntity(
            uid = uid,
            fullName = fullName.trim(),
            email = email.trim(),
            emailNormalized = emailNormalized,
            passwordHash = hashed.hashHex,
            passwordSalt = hashed.saltHex,
            authProvider = AuthEnvironmentMode.LOCAL_VAULT_DEMO.name,
            createdAtMillis = now,
            updatedAtMillis = now,
            lastLoginAtMillis = now
        )

        userDao.insertUser(entity)
        val session = createAndSaveSession(uid = uid, now = now)
        AuthResult.Success(
            data = entity.toDomain(),
            mode = session.authMode,
            message = "Local vault account created. Credentials hashed on-device; not synced to a remote server."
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

        AuthResult.Success(
            data = updated.toDomain(),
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
        val updated = current.copy(
            fullName = fullName.trim(),
            email = email.trim(),
            emailNormalized = newEmailNormalized,
            phoneNumber = phoneNumber.trim(),
            organization = organization.trim().take(80),
            bio = bio.trim().take(200),
            updatedAtMillis = now
        )
        userDao.updateUser(updated)

        AuthResult.Success(
            data = updated.toDomain(),
            mode = AuthEnvironmentMode.LOCAL_VAULT_DEMO,
            message = "Profile saved to encrypted local vault."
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

        AuthResult.Success(
            data = Unit,
            mode = AuthEnvironmentMode.LOCAL_VAULT_DEMO,
            message = "Password re-hashed and session rotated."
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

    private fun UserEntity.toDomain(): UserProfile {
        val mode = AuthEnvironmentMode.entries.firstOrNull { it.name == authProvider }
            ?: AuthEnvironmentMode.LOCAL_VAULT_DEMO
        return UserProfile(
            uid = uid,
            fullName = fullName,
            email = email,
            phoneNumber = phoneNumber,
            organization = organization,
            bio = bio,
            authMode = mode,
            createdAtMillis = createdAtMillis,
            updatedAtMillis = updatedAtMillis,
            lastLoginAtMillis = lastLoginAtMillis
        )
    }
}
