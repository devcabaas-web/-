package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.AuthSession
import com.example.domain.model.FirebaseReadinessStatus
import com.example.domain.model.UserProfile
import com.example.domain.repository.AuthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
    val user: UserProfile? = null,
    val session: AuthSession? = null,
    val readinessStatus: FirebaseReadinessStatus,
    val darkModeOverride: Boolean? = null
)

class DashboardViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val initialReadiness = authRepository.getFirebaseReadiness()

    val uiState: StateFlow<DashboardUiState> = combine(
        authRepository.observeCurrentUser(),
        authRepository.currentSession,
        authRepository.darkModeOverride
    ) { user, session, darkOverride ->
        DashboardUiState(
            user = user,
            session = session,
            readinessStatus = initialReadiness,
            darkModeOverride = darkOverride
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState(readinessStatus = initialReadiness)
    )

    fun setDarkModeOverride(isDark: Boolean?) {
        viewModelScope.launch {
            authRepository.setDarkModeOverride(isDark)
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onLoggedOut()
        }
    }
}
