package com.example.di

import android.content.Context
import com.example.data.local.MrcabaasDatabase
import com.example.data.repository.FirebaseReadinessInspector
import com.example.data.repository.LocalVaultAuthRepository
import com.example.data.session.SessionStorage
import com.example.domain.repository.AuthRepository
import com.example.security.AndroidKeystoreSessionEncryptor
import com.example.security.PasswordHasher

class AppContainer(context: Context) {
    private val database: MrcabaasDatabase by lazy {
        MrcabaasDatabase.getInstance(context)
    }

    private val passwordHasher: PasswordHasher by lazy { PasswordHasher() }

    private val sessionEncryptor by lazy { AndroidKeystoreSessionEncryptor() }

    private val sessionStorage: SessionStorage by lazy {
        SessionStorage(context = context.applicationContext, encryptor = sessionEncryptor)
    }

    private val readinessInspector: FirebaseReadinessInspector by lazy {
        FirebaseReadinessInspector(context.applicationContext)
    }

    // Swap this binding to a FirebaseAuth-backed AuthRepository once google-services.json
    // and Firebase Authentication providers are configured in Firebase Console.
    val authRepository: AuthRepository by lazy {
        LocalVaultAuthRepository(
            userDao = database.userDao(),
            sessionStorage = sessionStorage,
            passwordHasher = passwordHasher,
            readinessProvider = readinessInspector::inspect
        )
    }
}
