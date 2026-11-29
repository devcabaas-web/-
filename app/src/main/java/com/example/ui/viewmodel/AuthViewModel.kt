package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.AuthEnvironmentMode
import com.example.domain.model.AuthField
import com.example.domain.model.AuthResult
import com.example.domain.model.FirebaseReadinessStatus
import com.example.domain.repository.AuthRepository
import com.example.domain.validation.AuthValidator
import com.example.domain.validation.PasswordValidationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    // Login form
    val loginEmail: String = "",
    val loginPassword: String = "",
    val loginPasswordVisible: Boolean = false,
    val loginEmailError: String? = null,
    val loginPasswordError: String? = null,

    // Register form
    val regFullName: String = "",
    val regEmail: String = "",
    val regPassword: String = "",
    val regConfirmPassword: String = "",
    val regPasswordVisible: Boolean = false,
    val regConfirmPasswordVisible: Boolean = false,
    val regFullNameError: String? = null,
    val regEmailError: String? = null,
    val regPasswordError: String? = null,
    val regConfirmPasswordError: String? = null,
    val passwordEvaluation: PasswordValidationResult = AuthValidator.validatePassword(""),

    // Password recovery check
    val recoveryEmail: String = "",
    val recoveryError: String? = null,
    val recoveryNotice: String? = null,

    // Shared status
    val isLoading: Boolean = false,
    val bannerError: String? = null,
    val authenticatedMode: AuthEnvironmentMode? = null,
    val authSuccessNotice: String? = null,
    val readinessStatus: FirebaseReadinessStatus
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(readinessStatus = authRepository.getFirebaseReadiness())
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onLoginEmailChanged(value: String) {
        _uiState.update {
            it.copy(loginEmail = value, loginEmailError = null, bannerError = null)
        }
    }

    fun onLoginPasswordChanged(value: String) {
        _uiState.update {
            it.copy(loginPassword = value, loginPasswordError = null, bannerError = null)
        }
    }

    fun toggleLoginPasswordVisibility() {
        _uiState.update { it.copy(loginPasswordVisible = !it.loginPasswordVisible) }
    }

    fun onRegFullNameChanged(value: String) {
        _uiState.update {
            it.copy(regFullName = value, regFullNameError = null, bannerError = null)
        }
    }

    fun onRegEmailChanged(value: String) {
        _uiState.update {
            it.copy(regEmail = value, regEmailError = null, bannerError = null)
        }
    }

    fun onRegPasswordChanged(value: String) {
        val eval = AuthValidator.validatePassword(value)
        _uiState.update { state ->
            val confirmErr = if (state.regConfirmPassword.isNotEmpty() && state.regConfirmPassword != value) {
                "Passwords do not match."
            } else {
                null
            }
            state.copy(
                regPassword = value,
                regPasswordError = null,
                regConfirmPasswordError = confirmErr,
                passwordEvaluation = eval,
                bannerError = null
            )
        }
    }

    fun onRegConfirmPasswordChanged(value: String) {
        _uiState.update { state ->
            val confirmErr = if (value.isNotEmpty() && value != state.regPassword) {
                "Passwords do not match."
            } else {
                null
            }
            state.copy(
                regConfirmPassword = value,
                regConfirmPasswordError = confirmErr,
                bannerError = null
            )
        }
    }

    fun toggleRegPasswordVisibility() {
        _uiState.update { it.copy(regPasswordVisible = !it.regPasswordVisible) }
    }

    fun toggleRegConfirmPasswordVisibility() {
        _uiState.update { it.copy(regConfirmPasswordVisible = !it.regConfirmPasswordVisible) }
    }

    fun clearBannerError() {
        _uiState.update { it.copy(bannerError = null) }
    }

    fun consumeAuthNavigation() {
        _uiState.update { it.copy(authenticatedMode = null, authSuccessNotice = null) }
    }

    fun submitLogin() {
        val state = _uiState.value
        val emailCheck = AuthValidator.validateEmail(state.loginEmail)
        val passCheck = AuthValidator.validateLoginPassword(state.loginPassword)

        if (!emailCheck.isValid || !passCheck.isValid) {
            _uiState.update {
                it.copy(
                    loginEmailError = emailCheck.errorMessage,
                    loginPasswordError = passCheck.errorMessage,
                    bannerError = "Please resolve the highlighted fields before signing in."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, bannerError = null) }
            when (val result = authRepository.login(state.loginEmail, state.loginPassword)) {
                is AuthResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loginPassword = "",
                            authenticatedMode = result.mode,
                            authSuccessNotice = result.message
                        )
                    }
                }
                is AuthResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loginEmailError = if (result.field == AuthField.EMAIL) result.message else null,
                            loginPasswordError = if (result.field == AuthField.PASSWORD) result.message else null,
                            bannerError = result.message
                        )
                    }
                }
            }
        }
    }

    fun submitRegistration() {
        val state = _uiState.value
        val nameCheck = AuthValidator.validateFullName(state.regFullName)
        val emailCheck = AuthValidator.validateEmail(state.regEmail)
        val passCheck = AuthValidator.validatePassword(state.regPassword)
        val confirmCheck = AuthValidator.validateConfirmPassword(state.regPassword, state.regConfirmPassword)

        if (!nameCheck.isValid || !emailCheck.isValid || !passCheck.isValid || !confirmCheck.isValid) {
            _uiState.update {
                it.copy(
                    regFullNameError = nameCheck.errorMessage,
                    regEmailError = emailCheck.errorMessage,
                    regPasswordError = passCheck.errorMessage,
                    regConfirmPasswordError = confirmCheck.errorMessage,
                    bannerError = "Complete all required fields with valid inputs."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, bannerError = null) }
            when (
                val result = authRepository.register(
                    fullName = state.regFullName,
                    email = state.regEmail,
                    password = state.regPassword,
                    confirmPassword = state.regConfirmPassword
                )
            ) {
                is AuthResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            regPassword = "",
                            regConfirmPassword = "",
                            authenticatedMode = result.mode,
                            authSuccessNotice = result.message
                        )
                    }
                }
                is AuthResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            regFullNameError = if (result.field == AuthField.FULL_NAME) result.message else null,
                            regEmailError = if (result.field == AuthField.EMAIL) result.message else null,
                            regPasswordError = if (result.field == AuthField.PASSWORD) result.message else null,
                            regConfirmPasswordError = if (result.field == AuthField.CONFIRM_PASSWORD) result.message else null,
                            bannerError = result.message
                        )
                    }
                }
            }
        }
    }

    fun onRecoveryEmailChanged(value: String) {
        _uiState.update { it.copy(recoveryEmail = value, recoveryError = null, recoveryNotice = null) }
    }

    fun clearRecoveryState() {
        _uiState.update { it.copy(recoveryError = null, recoveryNotice = null) }
    }

    fun submitPasswordRecovery() {
        val email = _uiState.value.recoveryEmail
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, recoveryError = null, recoveryNotice = null) }
            when (val res = authRepository.requestPasswordRecovery(email)) {
                is AuthResult.Success -> _uiState.update {
                    it.copy(isLoading = false, recoveryNotice = res.message)
                }
                is AuthResult.Error -> _uiState.update {
                    it.copy(isLoading = false, recoveryError = res.message)
                }
            }
        }
    }
}
