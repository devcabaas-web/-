package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.BrandTextField
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.PasswordStrengthPanel
import com.example.ui.components.PrimaryBrandButton
import com.example.ui.components.SuccessBannerCard
import com.example.ui.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    viewModel: ProfileViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToDashboard: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.resetEditFormFromCurrentUser()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.edit_profile_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier.testTag("edit_profile_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    MrcabaasBottomNav(
                        selectedTab = 2,
                        onSelectDashboard = onNavigateToDashboard,
                        onSelectProfile = onNavigateToProfile,
                        onSelectEdit = {}
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .testTag("edit_profile_screen")
            ) {
                if (isWideScreen) {
                    MrcabaasNavRail(
                        selectedTab = 2,
                        onSelectDashboard = onNavigateToDashboard,
                        onSelectProfile = onNavigateToProfile,
                        onSelectEdit = {}
                    )
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Profile Details Card
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = "Personal & Contact Details",
                                    style = MaterialTheme.typography.titleLarge
                                )

                                AnimatedVisibility(visible = uiState.profileBannerError != null) {
                                    ErrorBannerCard(message = uiState.profileBannerError.orEmpty())
                                }

                                AnimatedVisibility(visible = uiState.profileSavedSuccess) {
                                    SuccessBannerCard(message = "Profile saved to your encrypted local vault.")
                                }

                                BrandTextField(
                                    value = uiState.editFullName,
                                    onValueChange = viewModel::onFullNameChanged,
                                    label = stringResource(R.string.field_full_name),
                                    leadingIcon = Icons.Filled.Badge,
                                    testTag = "edit_fullname_input",
                                    errorText = uiState.fullNameError,
                                    imeAction = ImeAction.Next,
                                    enabled = !uiState.isSavingProfile
                                )

                                BrandTextField(
                                    value = uiState.editEmail,
                                    onValueChange = viewModel::onEmailChanged,
                                    label = stringResource(R.string.field_email),
                                    leadingIcon = Icons.Filled.Email,
                                    testTag = "edit_email_input",
                                    errorText = uiState.emailError,
                                    keyboardType = KeyboardType.Email,
                                    imeAction = ImeAction.Next,
                                    enabled = !uiState.isSavingProfile
                                )

                                BrandTextField(
                                    value = uiState.editPhone,
                                    onValueChange = viewModel::onPhoneChanged,
                                    label = stringResource(R.string.field_phone),
                                    leadingIcon = Icons.Filled.Phone,
                                    testTag = "edit_phone_input",
                                    errorText = uiState.phoneError,
                                    keyboardType = KeyboardType.Phone,
                                    imeAction = ImeAction.Next,
                                    enabled = !uiState.isSavingProfile
                                )

                                BrandTextField(
                                    value = uiState.editOrganization,
                                    onValueChange = viewModel::onOrganizationChanged,
                                    label = stringResource(R.string.field_organization),
                                    leadingIcon = Icons.Filled.Business,
                                    testTag = "edit_organization_input",
                                    imeAction = ImeAction.Next,
                                    enabled = !uiState.isSavingProfile
                                )

                                BrandTextField(
                                    value = uiState.editBio,
                                    onValueChange = viewModel::onBioChanged,
                                    label = stringResource(R.string.field_bio),
                                    leadingIcon = Icons.Filled.Info,
                                    testTag = "edit_bio_input",
                                    imeAction = ImeAction.Done,
                                    onImeAction = viewModel::saveProfile,
                                    singleLine = false,
                                    maxLines = 3,
                                    enabled = !uiState.isSavingProfile
                                )

                                PrimaryBrandButton(
                                    text = stringResource(R.string.action_save_changes),
                                    onClick = viewModel::saveProfile,
                                    testTag = "save_profile_button",
                                    isLoading = uiState.isSavingProfile,
                                    loadingText = "Saving profile…",
                                    leadingIcon = Icons.Filled.Save
                                )
                            }
                        }

                        // Rotate / Change Password Card
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = "Update Password",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "Verify your current password to derive a new salted PBKDF2 hash and rotate your session token.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                AnimatedVisibility(visible = uiState.passwordErrorBanner != null) {
                                    ErrorBannerCard(message = uiState.passwordErrorBanner.orEmpty())
                                }

                                AnimatedVisibility(visible = uiState.passwordStatusMessage != null) {
                                    SuccessBannerCard(message = uiState.passwordStatusMessage.orEmpty())
                                }

                                BrandTextField(
                                    value = uiState.currentPassword,
                                    onValueChange = viewModel::onCurrentPasswordChanged,
                                    label = stringResource(R.string.field_current_password),
                                    leadingIcon = Icons.Filled.Key,
                                    testTag = "edit_current_password_input",
                                    errorText = uiState.currentPasswordError,
                                    isPassword = true,
                                    passwordVisible = uiState.currentPasswordVisible,
                                    onTogglePasswordVisibility = viewModel::toggleCurrentPasswordVisibility,
                                    passwordToggleTag = "edit_current_password_toggle",
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Next,
                                    enabled = !uiState.isUpdatingPassword
                                )

                                BrandTextField(
                                    value = uiState.newPassword,
                                    onValueChange = viewModel::onNewPasswordChanged,
                                    label = stringResource(R.string.field_new_password),
                                    leadingIcon = Icons.Filled.Lock,
                                    testTag = "edit_new_password_input",
                                    errorText = uiState.newPasswordError,
                                    isPassword = true,
                                    passwordVisible = uiState.newPasswordVisible,
                                    onTogglePasswordVisibility = viewModel::toggleNewPasswordVisibility,
                                    passwordToggleTag = "edit_new_password_toggle",
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Next,
                                    enabled = !uiState.isUpdatingPassword
                                )

                                PasswordStrengthPanel(evaluation = uiState.newPasswordEvaluation)

                                BrandTextField(
                                    value = uiState.confirmNewPassword,
                                    onValueChange = viewModel::onConfirmNewPasswordChanged,
                                    label = stringResource(R.string.field_confirm_new_password),
                                    leadingIcon = Icons.Filled.Lock,
                                    testTag = "edit_confirm_new_password_input",
                                    errorText = uiState.confirmNewPasswordError,
                                    isPassword = true,
                                    passwordVisible = uiState.confirmNewPasswordVisible,
                                    onTogglePasswordVisibility = viewModel::toggleConfirmNewPasswordVisibility,
                                    passwordToggleTag = "edit_confirm_new_password_toggle",
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done,
                                    onImeAction = viewModel::submitPasswordChange,
                                    enabled = !uiState.isUpdatingPassword
                                )

                                PrimaryBrandButton(
                                    text = stringResource(R.string.action_update_password),
                                    onClick = viewModel::submitPasswordChange,
                                    testTag = "update_password_button",
                                    isLoading = uiState.isUpdatingPassword,
                                    loadingText = "Re-hashing password…",
                                    leadingIcon = Icons.Filled.Key
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}
