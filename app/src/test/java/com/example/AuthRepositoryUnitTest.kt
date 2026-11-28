package com.example

import com.example.data.local.UserDao
import com.example.data.local.UserEntity
import com.example.data.repository.LocalVaultAuthRepository
import com.example.data.session.SessionStore
import com.example.domain.model.AuthEnvironmentMode
import com.example.domain.model.AuthResult
import com.example.domain.model.AuthSession
import com.example.domain.model.FirebaseReadinessStatus
import com.example.domain.model.SessionRestoreResult
import com.example.security.PasswordHasher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AuthRepositoryUnitTest {

    private lateinit var userDao: InMemoryUserDao
    private lateinit var sessionStore: InMemorySessionStore
    private lateinit var repository: LocalVaultAuthRepository

    @Before
    fun setup() {
        userDao = InMemoryUserDao()
        sessionStore = InMemorySessionStore()
        repository = LocalVaultAuthRepository(
            userDao = userDao,
            sessionStorage = sessionStore,
            passwordHasher = PasswordHasher(),
            readinessProvider = {
                FirebaseReadinessStatus(
                    isGoogleServicesConfigured = false,
                    activeMode = AuthEnvironmentMode.LOCAL_VAULT_DEMO,
                    checklist = emptyList()
                )
            }
        )
    }

    @Test
    fun `register login restoreSession updateProfile changePassword and deleteAccount work end-to-end`() = runTest {
        val reg = repository.register(
            fullName = "Hodan Warsame",
            email = "Hodan@Mrcabaas.com",
            password = "StrongPass@2026",
            confirmPassword = "StrongPass@2026"
        )
        assertTrue(reg is AuthResult.Success)
        val user = (reg as AuthResult.Success).data
        assertEquals(AuthEnvironmentMode.LOCAL_VAULT_DEMO, reg.mode)

        // Password never stored in plaintext
        val stored = userDao.getUserById(user.uid)!!
        assertFalse(stored.passwordHash.contains("StrongPass@2026"))
        assertTrue(stored.passwordSalt.isNotBlank())

        // Duplicate email blocked
        val dup = repository.register(
            fullName = "Duplicate",
            email = "hodan@mrcabaas.com",
            password = "StrongPass@2026",
            confirmPassword = "StrongPass@2026"
        )
        assertTrue(dup is AuthResult.Error)

        // Persistent session restore succeeds
        val restored = repository.restoreSession()
        assertTrue(restored is SessionRestoreResult.Authenticated)

        // Logout clears persistent session
        repository.logout()
        assertTrue(repository.restoreSession() is SessionRestoreResult.Unauthenticated)

        // Wrong password rejected; correct password accepted
        assertTrue(repository.login("hodan@mrcabaas.com", "Wrong@123") is AuthResult.Error)
        assertTrue(repository.login("hodan@mrcabaas.com", "StrongPass@2026") is AuthResult.Success)

        // Edit profile persists updates
        val edited = repository.updateProfile(
            uid = user.uid,
            fullName = "Hodan Farah",
            email = "hodan@mrcabaas.com",
            phoneNumber = "+252615112233",
            organization = "MRCABAAS",
            bio = "Identity Admin"
        )
        assertTrue(edited is AuthResult.Success)
        assertEquals("Hodan Farah", (edited as AuthResult.Success).data.fullName)

        // Password rotation invalidates old password
        val rotated = repository.changePassword(
            uid = user.uid,
            currentPassword = "StrongPass@2026",
            newPassword = "NewStrongPass#2026",
            confirmNewPassword = "NewStrongPass#2026"
        )
        assertTrue(rotated is AuthResult.Success)
        repository.logout()
        assertTrue(repository.login("hodan@mrcabaas.com", "StrongPass@2026") is AuthResult.Error)
        assertTrue(repository.login("hodan@mrcabaas.com", "NewStrongPass#2026") is AuthResult.Success)

        // Delete account removes user and clears session
        assertTrue(repository.deleteAccount(user.uid) is AuthResult.Success)
        assertTrue(repository.restoreSession() is SessionRestoreResult.Unauthenticated)
    }

    private class InMemoryUserDao : UserDao {
        private val records = MutableStateFlow<Map<String, UserEntity>>(emptyMap())

        override fun observeUserById(uid: String): Flow<UserEntity?> =
            records.map { it[uid] }

        override suspend fun getUserById(uid: String): UserEntity? = records.value[uid]

        override suspend fun getUserByEmail(emailNormalized: String): UserEntity? =
            records.value.values.firstOrNull { it.emailNormalized == emailNormalized }

        override suspend fun insertUser(user: UserEntity) {
            records.value = records.value + (user.uid to user)
        }

        override suspend fun updateUser(user: UserEntity) {
            records.value = records.value + (user.uid to user)
        }

        override suspend fun deleteUserById(uid: String) {
            records.value = records.value - uid
        }

        override suspend fun countUsers(): Int = records.value.size
    }

    private class InMemorySessionStore : SessionStore {
        private val sessionFlow = MutableStateFlow<AuthSession?>(null)
        private val themeFlow = MutableStateFlow<Boolean?>(null)

        override fun observeSession(): Flow<AuthSession?> = sessionFlow
        override suspend fun getSession(): AuthSession? = sessionFlow.value
        override suspend fun saveSession(session: AuthSession) {
            sessionFlow.value = session
        }

        override suspend fun clearSession() {
            sessionFlow.value = null
        }

        override fun observeDarkModeOverride(): Flow<Boolean?> = themeFlow
        override suspend fun setDarkModeOverride(isDark: Boolean?) {
            themeFlow.value = isDark
        }
    }
}
