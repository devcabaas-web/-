package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
import com.example.ui.components.PrimaryBrandButton
import com.example.ui.components.SuccessBannerCard
import com.example.ui.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onNavigateToHome: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showReadinessSheet by remember { mutableStateOf(false) }
    var showRecoverySheet by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.authenticatedMode) {
        if (uiState.authenticatedMode != null) {
            viewModel.consumeAuthNavigation()
            onLoginSuccess()
        }
    }

    if (showReadinessSheet) {
        FirebaseReadinessBottomSheet(
            status = uiState.readinessStatus,
            onDismiss = { showReadinessSheet = false }
        )
    }

    if (showRecoverySheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showRecoverySheet = false
                viewModel.clearRecoveryState()
            },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "HIMILO ID Password Recovery",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Password recovery sends reset links only when Firebase Authentication or a configured SMTP service is connected. Local Device Vault accounts rotate passwords after signing in inside Security Settings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AnimatedVisibility(visible = uiState.recoveryError != null) {
                    ErrorBannerCard(message = uiState.recoveryError.orEmpty())
                }
                AnimatedVisibility(visible = uiState.recoveryNotice != null) {
                    SuccessBannerCard(message = uiState.recoveryNotice.orEmpty())
                }
                BrandTextField(
                    value = uiState.recoveryEmail,
                    onValueChange = viewModel::onRecoveryEmailChanged,
                    label = stringResource(R.string.field_email),
                    leadingIcon = Icons.Filled.Email,
                    testTag = "recovery_email_input",
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Done,
                    enabled = !uiState.isLoading
                )
                PrimaryBrandButton(
                    text = "Check Recovery Readiness",
                    onClick = viewModel::submitPasswordRecovery,
                    testTag = "recovery_submit_button",
                    isLoading = uiState.isLoading,
                    loadingText = "Checking backend status…"
                )
                OutlinedButton(
                    onClick = {
                        showRecoverySheet = false
                        viewModel.clearRecoveryState()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Close")
                }
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateToHome,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("login_back_home_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to HIMILO GLOBAL Home"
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
                .testTag("login_screen"),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero Brand Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_himilo_hero),
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xE6090B0A),
                                        Color(0x99090B0A)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        MrcabaasCrestBadge(size = 58.dp)
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.login_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD1FAE5)
                            )
                        }
                    }
                }

                AuthEnvironmentPill(
                    mode = uiState.readinessStatus.activeMode,
                    onClick = { showReadinessSheet = true }
                )

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.login_title),
                            style = MaterialTheme.typography.headlineLarge
                        )

                        AnimatedVisibility(visible = uiState.bannerError != null) {
                            ErrorBannerCard(message = uiState.bannerError.orEmpty())
                        }

                        BrandTextField(
                            value = uiState.loginEmail,
                            onValueChange = viewModel::onLoginEmailChanged,
                            label = stringResource(R.string.field_email),
                            leadingIcon = Icons.Filled.Email,
                            testTag = "login_email_input",
                            errorText = uiState.loginEmailError,
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next,
                            enabled = !uiState.isLoading
                        )

                        BrandTextField(
                            value = uiState.loginPassword,
                            onValueChange = viewModel::onLoginPasswordChanged,
                            label = stringResource(R.string.field_password),
                            leadingIcon = Icons.Filled.Lock,
                            testTag = "login_password_input",
                            errorText = uiState.loginPasswordError,
                            isPassword = true,
                            passwordVisible = uiState.loginPasswordVisible,
                            onTogglePasswordVisibility = viewModel::toggleLoginPasswordVisibility,
                            passwordToggleTag = "login_password_toggle",
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                            onImeAction = viewModel::submitLogin,
                            enabled = !uiState.isLoading
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        PrimaryBrandButton(
                            text = stringResource(R.string.login_cta),
                            onClick = viewModel::submitLogin,
                            testTag = "login_submit_button",
                            isLoading = uiState.isLoading,
                            loadingText = stringResource(R.string.login_loading),
                            leadingIcon = Icons.AutoMirrored.Filled.Login
                        )

                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            TextButton(
                                onClick = { showRecoverySheet = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("login_forgot_password_button")
                            ) {
                                Text(
                                    text = "Forgot Password / Recovery Status",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                LocalVaultDisclosureCard(onOpenReadiness = { showReadinessSheet = true })

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.login_no_account),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = onNavigateToRegister,
                        modifier = Modifier.testTag("go_to_register_button")
                    ) {
                        Text(
                            text = stringResource(R.string.login_go_register),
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
