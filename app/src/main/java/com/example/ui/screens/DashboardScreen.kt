package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.AuthEnvironmentPill
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.CorporateDirectorySheet
import com.example.ui.components.CorporateNavigator
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.FirebaseReadinessBottomSheet
import com.example.ui.components.HimiloNavTab
import com.example.ui.components.HimiloPlatformBottomNav
import com.example.ui.components.HimiloPlatformNavRail
import com.example.ui.components.MrcabaasCrestBadge
import com.example.ui.components.SuccessBannerCard
import com.example.ui.viewmodel.DashboardUiState
import com.example.ui.viewmodel.DashboardViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onSelectNavTab: (HimiloNavTab) -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToEditProfile: () -> Unit,
    onNavigateToContact: () -> Unit = {},
    onNavigateToAdmin: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onLoggedOut: () -> Unit,
    navigator: CorporateNavigator? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val effectiveDark = uiState.darkModeOverride ?: systemDark

    var showLogoutDialog by remember { mutableStateOf(false) }
    var showReadinessSheet by remember { mutableStateOf(false) }
    var showDirectory by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        ConfirmActionDialog(
            title = stringResource(R.string.dialog_logout_title),
            body = stringResource(R.string.dialog_logout_body),
            confirmText = stringResource(R.string.action_sign_out),
            isDestructive = false,
            onConfirm = {
                showLogoutDialog = false
                viewModel.logout(onLoggedOut)
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    if (showReadinessSheet) {
        FirebaseReadinessBottomSheet(
            status = uiState.readinessStatus,
            onDismiss = { showReadinessSheet = false }
        )
    }

    if (showDirectory && navigator != null) {
        CorporateDirectorySheet(
            navigator = navigator,
            onDismiss = { showDirectory = false }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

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
                            MrcabaasCrestBadge(size = 34.dp)
                            Column {
                                Text(
                                    text = stringResource(R.string.brand_title),
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "HIMILO ID · Authenticated Dashboard",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.setDarkModeOverride(!effectiveDark) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (effectiveDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                contentDescription = "Toggle light or dark theme"
                            )
                        }
                        IconButton(
                            onClick = { showLogoutDialog = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("dashboard_logout_icon_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = stringResource(R.string.action_sign_out),
                                tint = MaterialTheme.colorScheme.error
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
                    HimiloPlatformBottomNav(
                        selectedTab = HimiloNavTab.ACCOUNT,
                        onSelectTab = onSelectNavTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .testTag("dashboard_screen")
            ) {
                if (isWideScreen) {
                    HimiloPlatformNavRail(
                        selectedTab = HimiloNavTab.ACCOUNT,
                        onSelectTab = onSelectNavTab
                    )
                }

                val user = uiState.user
                if (user == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "HIMILO ID authentication required.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(
                                onClick = onNavigateToLogin,
                                modifier = Modifier.testTag("dashboard_login_redirect_button")
                            ) {
                                Text("Go to HIMILO ID Sign In")
                            }
                        }
                    }
                } else {
                    DashboardBody(
                        uiState = uiState,
                        isWideScreen = isWideScreen,
                        onOpenReadiness = { showReadinessSheet = true },
                        onRequestEmailVerification = viewModel::requestEmailVerification,
                        onSavePreferences = viewModel::updateAccountPreferences,
                        onClaimSuperAdmin = viewModel::claimInitialSuperAdmin,
                        onMarkNotificationRead = viewModel::markNotificationRead,
                        onNavigateToHome = onNavigateToHome,
                        onNavigateToProfile = onNavigateToProfile,
                        onNavigateToEditProfile = onNavigateToEditProfile,
                        onNavigateToContact = onNavigateToContact,
                        onNavigateToAdmin = onNavigateToAdmin,
                        onRequestLogout = { showLogoutDialog = true }
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardBody(
    uiState: DashboardUiState,
    isWideScreen: Boolean,
    onOpenReadiness: () -> Unit,
    onRequestEmailVerification: () -> Unit,
    onSavePreferences: (Boolean, String) -> Unit,
    onClaimSuperAdmin: (String, String) -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToEditProfile: () -> Unit,
    onNavigateToContact: () -> Unit,
    onNavigateToAdmin: () -> Unit,
    onRequestLogout: () -> Unit
) {
    val user = uiState.user ?: return

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DashboardHeroIdentityCard(
                user = user,
                onRequestEmailVerification = onRequestEmailVerification
            )

            AnimatedVisibility(visible = uiState.actionBannerError != null) {
                ErrorBannerCard(message = uiState.actionBannerError.orEmpty())
            }
            AnimatedVisibility(visible = uiState.actionBannerSuccess != null) {
                SuccessBannerCard(message = uiState.actionBannerSuccess.orEmpty())
            }

            if (user.role.canAccessAdminCenter) {
                DashboardActionTile(
                    icon = Icons.Filled.AdminPanelSettings,
                    title = "Admin Control Center (${user.role.displayName})",
                    subtitle = "Manage users & roles, games, news/dev blog CMS, moderation, media, support & audit logs",
                    testTag = "dashboard_open_admin_button",
                    onClick = onNavigateToAdmin
                )
            }

            AuthEnvironmentPill(
                mode = user.authMode,
                onClick = onOpenReadiness
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecurityTelemetryCard(
                    icon = Icons.Filled.Key,
                    title = if (isWideScreen) "Password Storage" else "Password Hash",
                    value = "PBKDF2-SHA256",
                    subtitle = "Salted 120k · Zero plaintext",
                    modifier = Modifier.weight(1f)
                )
                SecurityTelemetryCard(
                    icon = Icons.Filled.EnhancedEncryption,
                    title = if (isWideScreen) "Session Vault" else "Session Cipher",
                    value = "AES-256-GCM",
                    subtitle = "Token ${uiState.session?.sessionToken?.take(8)?.uppercase() ?: "ACTIVE"}…",
                    modifier = Modifier.weight(1f)
                )
            }

            DashboardPreferencesAndGamesCard(
                user = user,
                isFollowingRoleplay = uiState.isFollowingRoleplay,
                isBusy = uiState.isUpdatingAction,
                onSavePreferences = onSavePreferences
            )

            DashboardActivityAndNotificationsCard(
                notifications = uiState.notifications,
                userTickets = uiState.userTickets,
                userPostsCount = uiState.userPosts.size,
                onMarkNotificationRead = onMarkNotificationRead,
                onNavigateToContact = onNavigateToContact
            )

            if (!uiState.hasSuperAdmin) {
                DashboardSuperAdminSetupCard(
                    isSetupKeyConfigured = uiState.isSetupKeyConfigured,
                    isBusy = uiState.isUpdatingAction,
                    onClaimSuperAdmin = onClaimSuperAdmin
                )
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Session & Account Telemetry",
                        style = MaterialTheme.typography.titleMedium
                    )
                    TelemetryRow("Auth Provider", user.authMode.label)
                    TelemetryRow("Account Role", user.role.displayName)
                    TelemetryRow("Last Sign-In", formatTimestamp(user.lastLoginAtMillis))
                    TelemetryRow("Account Created", formatTimestamp(user.createdAtMillis))
                    if (user.organization.isNotBlank()) {
                        TelemetryRow("Organization", user.organization)
                    }
                }
            }

            Text(
                text = "Quick Actions",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 4.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DashboardActionTile(
                    icon = Icons.Filled.Home,
                    title = "HIMILO GLOBAL Hub",
                    subtitle = "Explore Company Homepage, HIMILO ROLEPLAY, News, and Community",
                    testTag = "dashboard_home_button",
                    onClick = onNavigateToHome
                )
                DashboardActionTile(
                    icon = Icons.Filled.SupportAgent,
                    title = "Contact & Support Desk",
                    subtitle = "Submit support tickets or view staff responses (${uiState.userTickets.size} linked)",
                    testTag = "dashboard_support_button",
                    onClick = onNavigateToContact
                )
                DashboardActionTile(
                    icon = Icons.Filled.Person,
                    title = stringResource(R.string.action_view_profile),
                    subtitle = "Inspect identity details, credentials status, and account options",
                    testTag = "dashboard_manage_profile_button",
                    onClick = onNavigateToProfile
                )
                DashboardActionTile(
                    icon = Icons.Filled.Edit,
                    title = stringResource(R.string.action_edit_profile),
                    subtitle = "Update full name, email, organization, bio, or rotate password",
                    testTag = "dashboard_edit_profile_button",
                    onClick = onNavigateToEditProfile
                )
                DashboardActionTile(
                    icon = Icons.Filled.CloudQueue,
                    title = stringResource(R.string.action_firebase_guide),
                    subtitle = "Compare active Local Vault demo vs Production Firebase Auth setup",
                    testTag = "dashboard_firebase_guide_button",
                    onClick = onOpenReadiness
                )
                DashboardActionTile(
                    icon = Icons.AutoMirrored.Filled.Logout,
                    title = stringResource(R.string.action_sign_out),
                    subtitle = "Clear encrypted session token and return to sign-in",
                    testTag = "dashboard_signout_tile_button",
                    isDestructive = true,
                    onClick = onRequestLogout
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun MrcabaasBottomNav(
    selectedTab: Int,
    onSelectDashboard: () -> Unit,
    onSelectProfile: () -> Unit,
    onSelectEdit: () -> Unit
) {
    NavigationBar(
        windowInsets = WindowInsets.navigationBars,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        NavigationBarItem(
            selected = selectedTab == 0,
            onClick = onSelectDashboard,
            icon = {
                Icon(
                    imageVector = if (selectedTab == 0) Icons.Filled.Dashboard else Icons.Outlined.Dashboard,
                    contentDescription = stringResource(R.string.nav_dashboard)
                )
            },
            label = { Text(stringResource(R.string.nav_dashboard)) },
            modifier = Modifier.testTag("nav_dashboard")
        )
        NavigationBarItem(
            selected = selectedTab == 1,
            onClick = onSelectProfile,
            icon = {
                Icon(
                    imageVector = if (selectedTab == 1) Icons.Filled.Person else Icons.Outlined.Person,
                    contentDescription = stringResource(R.string.nav_profile)
                )
            },
            label = { Text(stringResource(R.string.nav_profile)) },
            modifier = Modifier.testTag("nav_profile")
        )
        NavigationBarItem(
            selected = selectedTab == 2,
            onClick = onSelectEdit,
            icon = {
                Icon(
                    imageVector = if (selectedTab == 2) Icons.Filled.Edit else Icons.Outlined.Edit,
                    contentDescription = stringResource(R.string.nav_edit_profile)
                )
            },
            label = { Text(stringResource(R.string.nav_edit_profile)) },
            modifier = Modifier.testTag("nav_edit_profile")
        )
    }
}

@Composable
fun MrcabaasNavRail(
    selectedTab: Int,
    onSelectDashboard: () -> Unit,
    onSelectProfile: () -> Unit,
    onSelectEdit: () -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxHeight()
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        NavigationRailItem(
            selected = selectedTab == 0,
            onClick = onSelectDashboard,
            icon = {
                Icon(
                    imageVector = if (selectedTab == 0) Icons.Filled.Dashboard else Icons.Outlined.Dashboard,
                    contentDescription = stringResource(R.string.nav_dashboard)
                )
            },
            label = { Text(stringResource(R.string.nav_dashboard)) }
        )
        NavigationRailItem(
            selected = selectedTab == 1,
            onClick = onSelectProfile,
            icon = {
                Icon(
                    imageVector = if (selectedTab == 1) Icons.Filled.Person else Icons.Outlined.Person,
                    contentDescription = stringResource(R.string.nav_profile)
                )
            },
            label = { Text(stringResource(R.string.nav_profile)) }
        )
        NavigationRailItem(
            selected = selectedTab == 2,
            onClick = onSelectEdit,
            icon = {
                Icon(
                    imageVector = if (selectedTab == 2) Icons.Filled.Edit else Icons.Outlined.Edit,
                    contentDescription = stringResource(R.string.nav_edit_profile)
                )
            },
            label = { Text(stringResource(R.string.nav_edit_profile)) }
        )
    }
}

fun formatTimestamp(millis: Long): String {
    if (millis <= 0L) return "—"
    val formatter = SimpleDateFormat("MMM dd, yyyy · HH:mm", Locale.getDefault())
    return formatter.format(Date(millis))
}
