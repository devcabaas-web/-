package com.example.di

import android.content.Context
import com.example.BuildConfig
import com.example.data.local.MrcabaasDatabase
import com.example.data.repository.FirebaseReadinessInspector
import com.example.data.repository.LocalVaultAuthRepository
import com.example.data.repository.RoomPlatformRepository
import com.example.data.session.PlatformPreferencesStorage
import com.example.data.session.SessionStorage
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.PlatformRepository
import com.example.security.AndroidKeystoreSessionEncryptor
import com.example.security.PasswordHasher

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database: MrcabaasDatabase by lazy {
        MrcabaasDatabase.getInstance(appContext)
    }

    private val passwordHasher: PasswordHasher by lazy { PasswordHasher() }

    private val sessionEncryptor by lazy { AndroidKeystoreSessionEncryptor() }

    private val sessionStorage: SessionStorage by lazy {
        SessionStorage(context = appContext, encryptor = sessionEncryptor)
    }

    private val platformPreferencesStorage: PlatformPreferencesStorage by lazy {
        PlatformPreferencesStorage(context = appContext)
    }

    private val readinessInspector: FirebaseReadinessInspector by lazy {
        FirebaseReadinessInspector(appContext)
    }

    val authRepository: AuthRepository by lazy {
        LocalVaultAuthRepository(
            userDao = database.userDao(),
            sessionStorage = sessionStorage,
            passwordHasher = passwordHasher,
            readinessProvider = readinessInspector::inspect,
            adminSetupKeyProvider = { BuildConfig.HIMILO_ADMIN_SETUP_KEY },
            auditLogDao = database.auditLogDao(),
            userNotificationDao = database.userNotificationDao()
        )
    }

    val platformRepository: PlatformRepository by lazy {
        RoomPlatformRepository(
            communityDao = database.communityDao(),
            contactInquiryDao = database.contactInquiryDao(),
            preferencesStore = platformPreferencesStorage,
            cmsDao = database.cmsDao(),
            supportTicketDao = database.supportTicketDao(),
            auditLogDao = database.auditLogDao(),
            userNotificationDao = database.userNotificationDao()
        )
    }
}
