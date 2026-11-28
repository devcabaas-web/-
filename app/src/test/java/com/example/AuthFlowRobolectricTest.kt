package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.MrcabaasDatabase
import com.example.data.repository.FirebaseReadinessInspector
import com.example.data.repository.LocalVaultAuthRepository
import com.example.data.session.SessionStorage
import com.example.domain.model.AuthEnvironmentMode
import com.example.domain.model.AuthResult
import com.example.domain.model.SessionRestoreResult
import com.example.security.AndroidKeystoreSessionEncryptor
import com.example.security.PasswordHasher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AuthFlowRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: MrcabaasDatabase
    private lateinit var repository: LocalVaultAuthRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, MrcabaasDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val sessionStorage = SessionStorage(context, AndroidKeystoreSessionEncryptor())
        repository = LocalVaultAuthRepository(
            userDao = db.userDao(),
            sessionStorage = sessionStorage,
            passwordHasher = PasswordHasher(),
            readinessProvider = FirebaseReadinessInspector(context)::inspect
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `register login session persistence profile update and logout flow`() = runTest {
        // 1. Register a user
        val regResult = repository.register(
            fullName = "Halima Farah",
            email = "Halima@Mrcabaas.com",
            password = "VaultPass@2026",
            confirmPassword = "VaultPass@2026"
        )
        assertTrue(regResult is AuthResult.Success)
        val registeredUser = (regResult as AuthResult.Success).data
        assertEquals(AuthEnvironmentMode.LOCAL_VAULT_DEMO, regResult.mode)
        assertEquals("Halima Farah", registeredUser.fullName)

        // 2. Verify no plaintext password stored in Room entity
        val storedEntity = db.userDao().getUserById(registeredUser.uid)!!
        assertFalse(storedEntity.passwordHash.contains("VaultPass@2026"))
        assertTrue(storedEntity.passwordSalt.length == 32)

        // 3. Verify duplicate email is rejected
        val duplicate = repository.register(
            fullName = "Halima Two",
            email = "halima@mrcabaas.com",
            password = "VaultPass@2026",
            confirmPassword = "VaultPass@2026"
        )
        assertTrue(duplicate is AuthResult.Error)

        // 4. Verify persistent session restores on startup
        val restored = repository.restoreSession()
        assertTrue(restored is SessionRestoreResult.Authenticated)
        assertEquals(registeredUser.uid, (restored as SessionRestoreResult.Authenticated).user.uid)

        // 5. Logout clears session
        repository.logout()
        val afterLogout = repository.restoreSession()
        assertTrue(afterLogout is SessionRestoreResult.Unauthenticated)

        // 6. Wrong password fails login; right password succeeds
        val badLogin = repository.login("halima@mrcabaas.com", "WrongPassword1!")
        assertTrue(badLogin is AuthResult.Error)

        val goodLogin = repository.login("halima@mrcabaas.com", "VaultPass@2026")
        assertTrue(goodLogin is AuthResult.Success)

        // 7. Update profile persists changes
        val updated = repository.updateProfile(
            uid = registeredUser.uid,
            fullName = "Halima Warsame",
            email = "halima@mrcabaas.com",
            phoneNumber = "+252615001122",
            organization = "MRCABAAS Identity",
            bio = "Lead Security Engineer"
        )
        assertTrue(updated is AuthResult.Success)
        assertEquals("Halima Warsame", (updated as AuthResult.Success).data.fullName)
        assertEquals("MRCABAAS Identity", updated.data.organization)

        // 8. Change password rotates credential
        val passChange = repository.changePassword(
            uid = registeredUser.uid,
            currentPassword = "VaultPass@2026",
            newPassword = "NewVaultPass#2026",
            confirmNewPassword = "NewVaultPass#2026"
        )
        assertTrue(passChange is AuthResult.Success)

        repository.logout()
        assertTrue(repository.login("halima@mrcabaas.com", "VaultPass@2026") is AuthResult.Error)
        assertTrue(repository.login("halima@mrcabaas.com", "NewVaultPass#2026") is AuthResult.Success)
    }
}
