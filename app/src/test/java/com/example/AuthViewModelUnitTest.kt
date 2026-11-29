package com.example

import com.example.data.local.UserDao
import com.example.data.local.UserEntity
import com.example.data.repository.LocalVaultAuthRepository
import com.example.data.session.SessionStore
import com.example.domain.model.AuthEnvironmentMode
import com.example.domain.model.AuthSession
import com.example.domain.model.FirebaseReadinessStatus
import com.example.domain.validation.PasswordStrength
import com.example.security.PasswordHasher
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.SplashDestination
import com.example.ui.viewmodel.SplashViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelUnitTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: LocalVaultAuthRepository

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = LocalVaultAuthRepository(
            userDao = FakeUserDao(),
            sessionStorage = FakeSessionStore(),
            passwordHasher = PasswordHasher(),
            readinessProvider = {
                FirebaseReadinessStatus(
                    isGoogleServicesConfigured = false,
                    activeMode = AuthEnvironmentMode.LOCAL_VAULT_DEMO,
                    checklist = emptyList()
                )
            },
            ioDispatcher = testDispatcher
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `splash routes to Login when unauthenticated and Dashboard after registration`() = runTest(testDispatcher) {
        val initialSplash = SplashViewModel(repository, minSplashDelayMs = 0L)
        advanceUntilIdle()
        assertEquals(SplashDestination.Login, initialSplash.uiState.value.destination)

        val authVm = AuthViewModel(repository)
        authVm.onRegFullNameChanged("Amina Hassan")
        authVm.onRegEmailChanged("amina@mrcabaas.org")
        authVm.onRegPasswordChanged("Mrcabaas@2026")
        authVm.onRegConfirmPasswordChanged("Mrcabaas@2026")
        assertEquals(PasswordStrength.FORTRESS, authVm.uiState.value.passwordEvaluation.strength)

        authVm.submitRegistration()
        advanceUntilIdle()

        assertEquals(AuthEnvironmentMode.LOCAL_VAULT_DEMO, authVm.uiState.value.authenticatedMode)
        assertNull(authVm.uiState.value.bannerError)

        val restoredSplash = SplashViewModel(repository, minSplashDelayMs = 0L)
        advanceUntilIdle()
        assertEquals(SplashDestination.Dashboard, restoredSplash.uiState.value.destination)
    }

    @Test
    fun `login validates empty fields and toggles password visibility`() = runTest(testDispatcher) {
        val authVm = AuthViewModel(repository)
        assertFalse(authVm.uiState.value.loginPasswordVisible)
        authVm.toggleLoginPasswordVisibility()
        assertTrue(authVm.uiState.value.loginPasswordVisible)

        authVm.submitLogin()
        assertNotNull(authVm.uiState.value.loginEmailError)
        assertNotNull(authVm.uiState.value.loginPasswordError)
        assertNotNull(authVm.uiState.value.bannerError)
    }

    private class FakeUserDao : UserDao {
        private val map = MutableStateFlow<Map<String, UserEntity>>(emptyMap())
        override fun observeUserById(uid: String): Flow<UserEntity?> = map.map { it[uid] }
        override fun observeAllUsers(): Flow<List<UserEntity>> = map.map { it.values.toList() }
        override suspend fun getUserById(uid: String): UserEntity? = map.value[uid]
        override suspend fun getUserByEmail(emailNormalized: String): UserEntity? =
            map.value.values.firstOrNull { it.emailNormalized == emailNormalized }
        override suspend fun insertUser(user: UserEntity) { map.value = map.value + (user.uid to user) }
        override suspend fun updateUser(user: UserEntity) { map.value = map.value + (user.uid to user) }
        override suspend fun deleteUserById(uid: String) { map.value = map.value - uid }
        override suspend fun countUsers(): Int = map.value.size
        override suspend fun countUsersByRole(role: String): Int =
            map.value.values.count { it.role == role }
    }

    private class FakeSessionStore : SessionStore {
        private val session = MutableStateFlow<AuthSession?>(null)
        private val theme = MutableStateFlow<Boolean?>(null)
        override fun observeSession(): Flow<AuthSession?> = session
        override suspend fun getSession(): AuthSession? = session.value
        override suspend fun saveSession(session: AuthSession) { this.session.value = session }
        override suspend fun clearSession() { this.session.value = null }
        override fun observeDarkModeOverride(): Flow<Boolean?> = theme
        override suspend fun setDarkModeOverride(isDark: Boolean?) { theme.value = isDark }
    }
}
