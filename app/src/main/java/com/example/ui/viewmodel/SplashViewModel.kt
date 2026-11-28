package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.SessionRestoreResult
import com.example.domain.repository.AuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SplashDestination {
    data object Loading : SplashDestination
    data object Dashboard : SplashDestination
    data object Login : SplashDestination
}

data class SplashUiState(
    val destination: SplashDestination = SplashDestination.Loading,
    val statusMessage: String = "Verifying encrypted local session…"
)

class SplashViewModel(
    private val authRepository: AuthRepository,
    private val minSplashDelayMs: Long = 850L
) : ViewModel() {

    private val _uiState = MutableStateFlow(SplashUiState())
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    init {
        checkPersistedSession()
    }

    private fun checkPersistedSession() {
        viewModelScope.launch {
            val startTime = System.currentTimeMillis()
            val result = authRepository.restoreSession()
            val elapsed = System.currentTimeMillis() - startTime
            if (elapsed < minSplashDelayMs) {
                delay(minSplashDelayMs - elapsed)
            }
            _uiState.value = when (result) {
                is SessionRestoreResult.Authenticated -> SplashUiState(
                    destination = SplashDestination.Dashboard,
                    statusMessage = "Session verified (${result.user.fullName})"
                )
                SessionRestoreResult.Unauthenticated -> SplashUiState(
                    destination = SplashDestination.Login,
                    statusMessage = "Ready to sign in"
                )
            }
        }
    }
}
