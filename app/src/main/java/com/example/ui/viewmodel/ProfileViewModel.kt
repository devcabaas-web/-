package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.AuthField
import com.example.domain.model.AuthResult
import com.example.domain.model.FirebaseReadinessStatus
import com.example.domain.model.UserProfile
import com.example.domain.repository.AuthRepository
import com.example.domain.validation.AuthValidator
import com.example.domain.validation.PasswordValidationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: UserProfile? = null,
    val readinessStatus: FirebaseReadinessStatus,

    // Edit Profile fields
    val editFullName: String = "",
    val editEmail: String = "",
    val editPhone: String = "",
    val editOrganization: String = "",
    val editBio: String = "",
    val fullNameError: String? = null,
    val emailError: String? = null,
    val phoneError: String? = null,
    val isSavingProfile: Boolean = false,
    val profileBannerError: String? = null,
    val profileSavedSuccess: Boolean = false,

    // Change Password fields
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmNewPassword: String = "",
    val currentPasswordVisible: Boolean = false,
    val newPasswordVisible: Boolean = false,
    val confirmNewPasswordVisible: Boolean = false,
    val currentPasswordError: String? = null,
    val newPasswordError: String? = null,
    val confirmNewPasswordError: String? = null,
    val newPasswordEvaluation: PasswordValidationResult = AuthValidator.validatePassword(""),
    val isUpdatingPassword: Boolean = false,
    val passwordStatusMessage: String? = null,
    val passwordErrorBanner: String? = null,

    val isDeletingAccount: Boolean = false
)

class ProfileViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ProfileUiState(readinessStatus = authRepository.getFirebaseReadiness())
    )
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private var formInitializedForUid: String? = null

    init {
        viewModelScope.launch {
            authRepository.observeCurrentUser().collect { profile ->
                _uiState.update { state ->
                    if (profile != null && formInitializedForUid != profile.uid) {
                        formInitializedForUid = profile.uid
                        state.copy(
                            user = profile,
                            editFullName = profile.fullName,
                            editEmail = profile.email,
                            editPhone = profile.phoneNumber,
                            editOrganization = profile.organization,
                            editBio = profile.bio
                        )
                    } else {
                        state.copy(user = profile)
                    }
                }
            }
        }
    }

    fun resetEditFormFromCurrentUser() {
        val profile = _uiState.value.user ?: return
        _uiState.update {
            it.copy(
                editFullName = profile.fullName,
                editEmail = profile.email,
                editPhone = profile.phoneNumber,
                editOrganization = profile.organization,
                editBio = profile.bio,
                fullNameError = null,
                emailError = null,
                phoneError = null,
                profileBannerError = null,
                profileSavedSuccess = false
            )
        }
    }

    fun onFullNameChanged(value: String) {
        _uiState.update { it.copy(editFullName = value, fullNameError = null, profileBannerError = null) }
    }

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(editEmail = value, emailError = null, profileBannerError = null) }
    }

    fun onPhoneChanged(value: String) {
        _uiState.update { it.copy(editPhone = value, phoneError = null, profileBannerError = null) }
    }

    fun onOrganizationChanged(value: String) {
        _uiState.update { it.copy(editOrganization = value, profileBannerError = null) }
    }

    fun onBioChanged(value: String) {
        _uiState.update { it.copy(editBio = value, profileBannerError = null) }
    }

    fun consumeProfileSavedSuccess() {
        _uiState.update { it.copy(profileSavedSuccess = false) }
    }

    fun saveProfile() {
        val state = _uiState.value
        val uid = state.user?.uid ?: return

        val nameCheck = AuthValidator.validateFullName(state.editFullName)
        val emailCheck = AuthValidator.validateEmail(state.editEmail)
        val phoneCheck = AuthValidator.validateOptionalPhone(state.editPhone)

        if (!nameCheck.isValid || !emailCheck.isValid || !phoneCheck.isValid) {
            _uiState.update {
                it.copy(
                    fullNameError = nameCheck.errorMessage,
                    emailError = emailCheck.errorMessage,
                    phoneError = phoneCheck.errorMessage,
                    profileBannerError = "Please fix the highlighted profile fields."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSavingProfile = true, profileBannerError = null) }
            when (
                val result = authRepository.updateProfile(
                    uid = uid,
                    fullName = state.editFullName,
                    email = state.editEmail,
                    phoneNumber = state.editPhone,
                    organization = state.editOrganization,
                    bio = state.editBio
                )
            ) {
                is AuthResult.Success -> {
                    _uiState.update {
                        it.copy(
                            user = result.data,
                            isSavingProfile = false,
                            profileSavedSuccess = true,
                            profileBannerError = null
                        )
                    }
                }
                is AuthResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSavingProfile = false,
                            fullNameError = if (result.field == AuthField.FULL_NAME) result.message else null,
                            emailError = if (result.field == AuthField.EMAIL) result.message else null,
                            phoneError = if (result.field == AuthField.PHONE) result.message else null,
                            profileBannerError = result.message
                        )
                    }
                }
            }
        }
    }

    fun onCurrentPasswordChanged(value: String) {
        _uiState.update {
            it.copy(currentPassword = value, currentPasswordError = null, passwordErrorBanner = null, passwordStatusMessage = null)
        }
    }

    fun onNewPasswordChanged(value: String) {
        val eval = AuthValidator.validatePassword(value)
        _uiState.update { state ->
            val confirmErr = if (state.confirmNewPassword.isNotEmpty() && state.confirmNewPassword != value) {
                "New passwords do not match."
            } else {
                null
            }
            state.copy(
                newPassword = value,
                newPasswordError = null,
                confirmNewPasswordError = confirmErr,
                newPasswordEvaluation = eval,
                passwordErrorBanner = null,
                passwordStatusMessage = null
            )
        }
    }

    fun onConfirmNewPasswordChanged(value: String) {
        _uiState.update { state ->
            val confirmErr = if (value.isNotEmpty() && value != state.newPassword) {
                "New passwords do not match."
            } else {
                null
            }
            state.copy(
                confirmNewPassword = value,
                confirmNewPasswordError = confirmErr,
                passwordErrorBanner = null,
                passwordStatusMessage = null
            )
        }
    }

    fun toggleCurrentPasswordVisibility() {
        _uiState.update { it.copy(currentPasswordVisible = !it.currentPasswordVisible) }
    }

    fun toggleNewPasswordVisibility() {
        _uiState.update { it.copy(newPasswordVisible = !it.newPasswordVisible) }
    }

    fun toggleConfirmNewPasswordVisibility() {
        _uiState.update { it.copy(confirmNewPasswordVisible = !it.confirmNewPasswordVisible) }
    }

    fun submitPasswordChange() {
        val state = _uiState.value
        val uid = state.user?.uid ?: return

        val currentErr = if (state.currentPassword.isEmpty()) "Enter your current password." else null
        val newEval = AuthValidator.validatePassword(state.newPassword)
        val confirmCheck = AuthValidator.validateConfirmPassword(state.newPassword, state.confirmNewPassword)

        if (currentErr != null || !newEval.isValid || !confirmCheck.isValid) {
            _uiState.update {
                it.copy(
                    currentPasswordError = currentErr,
                    newPasswordError = newEval.errorMessage,
                    confirmNewPasswordError = confirmCheck.errorMessage,
                    passwordErrorBanner = "Please resolve the password requirements below."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isUpdatingPassword = true, passwordErrorBanner = null, passwordStatusMessage = null)
            }
            when (
                val result = authRepository.changePassword(
                    uid = uid,
                    currentPassword = state.currentPassword,
                    newPassword = state.newPassword,
                    confirmNewPassword = state.confirmNewPassword
                )
            ) {
                is AuthResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isUpdatingPassword = false,
                            currentPassword = "",
                            newPassword = "",
                            confirmNewPassword = "",
                            newPasswordEvaluation = AuthValidator.validatePassword(""),
                            passwordStatusMessage = result.message,
                            passwordErrorBanner = null
                        )
                    }
                }
                is AuthResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isUpdatingPassword = false,
                            currentPasswordError = if (result.field == AuthField.CURRENT_PASSWORD) result.message else null,
                            newPasswordError = if (result.field == AuthField.PASSWORD) result.message else null,
                            confirmNewPasswordError = if (result.field == AuthField.CONFIRM_PASSWORD) result.message else null,
                            passwordErrorBanner = result.message
                        )
                    }
                }
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onLoggedOut()
        }
    }

    fun deleteAccount(onDeleted: () -> Unit) {
        val uid = _uiState.value.user?.uid ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isDeletingAccount = true) }
            authRepository.deleteAccount(uid)
            _uiState.update { it.copy(isDeletingAccount = false) }
            onDeleted()
        }
    }
}
