package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.AuthEnvironmentPill
import com.example.ui.components.BrandTextField
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.FirebaseReadinessBottomSheet
import com.example.ui.components.LocalVaultDisclosureCard
import com.example.ui.components.MrcabaasCrestBadge
import com.example.ui.components.PasswordStrengthPanel
import com.example.ui.components.PrimaryBrandButton
import com.example.ui.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onNavigateBackToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showReadinessSheet by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.authenticatedMode) {
        if (uiState.authenticatedMode != null) {
            viewModel.consumeAuthNavigation()
            onRegisterSuccess()
        }
    }

    if (showReadinessSheet) {
        FirebaseReadinessBottomSheet(
            status = uiState.readinessStatus,
            onDismiss = { showReadinessSheet = false }
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MrcabaasCrestBadge(size = 32.dp)
                        Text(
                            text = stringResource(R.string.register_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBackToLogin,
                        modifier = Modifier.testTag("register_back_button")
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
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .testTag("register_screen"),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.register_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                AuthEnvironmentPill(
                    mode = uiState.readinessStatus.activeMode,
                    onClick = { showReadinessSheet = true }
                )

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AnimatedVisibility(visible = uiState.bannerError != null) {
                            ErrorBannerCard(message = uiState.bannerError.orEmpty())
                        }

                        BrandTextField(
                            value = uiState.regFullName,
                            onValueChange = viewModel::onRegFullNameChanged,
                            label = stringResource(R.string.field_full_name),
                            leadingIcon = Icons.Filled.Badge,
                            testTag = "register_fullname_input",
                            errorText = uiState.regFullNameError,
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next,
                            enabled = !uiState.isLoading
                        )

                        BrandTextField(
                            value = uiState.regEmail,
                            onValueChange = viewModel::onRegEmailChanged,
                            label = stringResource(R.string.field_email),
                            leadingIcon = Icons.Filled.Email,
                            testTag = "register_email_input",
                            errorText = uiState.regEmailError,
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next,
                            enabled = !uiState.isLoading
                        )

                        BrandTextField(
                            value = uiState.regPassword,
                            onValueChange = viewModel::onRegPasswordChanged,
                            label = stringResource(R.string.field_password),
                            leadingIcon = Icons.Filled.Lock,
                            testTag = "register_password_input",
                            errorText = uiState.regPasswordError,
                            isPassword = true,
                            passwordVisible = uiState.regPasswordVisible,
                            onTogglePasswordVisibility = viewModel::toggleRegPasswordVisibility,
                            passwordToggleTag = "register_password_toggle",
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Next,
                            enabled = !uiState.isLoading
                        )

                        PasswordStrengthPanel(evaluation = uiState.passwordEvaluation)

                        BrandTextField(
                            value = uiState.regConfirmPassword,
                            onValueChange = viewModel::onRegConfirmPasswordChanged,
                            label = stringResource(R.string.field_confirm_password),
                            leadingIcon = Icons.Filled.Lock,
                            testTag = "register_confirm_password_input",
                            errorText = uiState.regConfirmPasswordError,
                            isPassword = true,
                            passwordVisible = uiState.regConfirmPasswordVisible,
                            onTogglePasswordVisibility = viewModel::toggleRegConfirmPasswordVisibility,
                            passwordToggleTag = "register_confirm_password_toggle",
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                            onImeAction = viewModel::submitRegistration,
                            enabled = !uiState.isLoading
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        PrimaryBrandButton(
                            text = stringResource(R.string.register_cta),
                            onClick = viewModel::submitRegistration,
                            testTag = "register_submit_button",
                            isLoading = uiState.isLoading,
                            loadingText = stringResource(R.string.register_loading),
                            leadingIcon = Icons.Filled.PersonAdd
                        )
                    }
                }

                LocalVaultDisclosureCard(onOpenReadiness = { showReadinessSheet = true })

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.register_has_account),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = onNavigateBackToLogin,
                        modifier = Modifier.testTag("go_to_login_button")
                    ) {
                        Text(
                            text = stringResource(R.string.register_go_login),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
