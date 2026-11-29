package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.CommunityPost
import com.example.domain.model.SupportTicket
import com.example.domain.model.SupportTicketStatus
import com.example.domain.model.UserProfile
import com.example.domain.model.UserRole
import com.example.ui.components.BrandTextField
import com.example.ui.components.CorporateDirectorySheet
import com.example.ui.components.CorporateNavigator
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.HimiloSectionHeader
import com.example.ui.components.HimiloStatusBadge
import com.example.ui.components.HimiloTopBar
import com.example.ui.components.SuccessBannerCard
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.Emerald500
import com.example.ui.viewmodel.AdminSection
import com.example.ui.viewmodel.AdminUiState
import com.example.ui.viewmodel.AdminViewModel

@Composable
fun AdminControlCenterScreen(
    viewModel: AdminViewModel,
    darkModeOverride: Boolean?,
    onToggleTheme: (Boolean) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    navigator: CorporateNavigator? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val effectiveDark = darkModeOverride ?: isSystemInDarkTheme()
    val actor = uiState.currentUser
    var showDirectory by remember { mutableStateOf(false) }

    if (showDirectory && navigator != null) {
        CorporateDirectorySheet(
            navigator = navigator,
            onDismiss = { showDirectory = false }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                HimiloTopBar(
                    title = "Admin Control Center",
                    subtitle = actor?.let { "${it.role.displayName} · HIMILO GLOBAL" } ?: "Restricted Access",
                    showBack = true,
                    onBack = onNavigateBack,
                    isDarkTheme = effectiveDark,
                    onToggleTheme = { onToggleTheme(!effectiveDark) },
                    onOpenDirectory = if (navigator != null) { { showDirectory = true } } else null
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .testTag("admin_control_center_screen"),
                contentAlignment = Alignment.TopCenter
            ) {
                if (actor == null || !actor.role.canAccessAdminCenter) {
                    AdminAccessDeniedView(
                        isSignedIn = actor != null,
                        onNavigateBack = onNavigateBack,
                        onNavigateToLogin = onNavigateToLogin
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 1040.dp)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Section switcher tabs
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AdminSection.entries.forEach { section ->
                                FilterChip(
                                    selected = uiState.selectedSection == section,
                                    onClick = { viewModel.selectSection(section) },
                                    label = { Text(section.label) },
                                    modifier = Modifier.testTag("admin_tab_${section.name.lowercase()}")
                                )
                            }
                        }

                        AnimatedVisibility(visible = uiState.statusError != null) {
                            ErrorBannerCard(message = uiState.statusError.orEmpty())
                        }
                        AnimatedVisibility(visible = uiState.statusSuccess != null) {
                            SuccessBannerCard(message = uiState.statusSuccess.orEmpty())
                        }

                        when (uiState.selectedSection) {
                            AdminSection.OVERVIEW -> AdminOverviewPanel(uiState, viewModel::selectSection)
                            AdminSection.USERS -> AdminUsersPanel(actor, uiState, viewModel)
                            AdminSection.GAMES -> AdminGamesPanel(actor, uiState, viewModel)
                            AdminSection.NEWS -> AdminNewsCmsPanel(actor, uiState, viewModel)
                            AdminSection.COMMUNITY -> AdminCommunityModerationPanel(actor, uiState.communityPosts, viewModel::moderateDeletePost)
                            AdminSection.MEDIA -> AdminMediaPanel(actor, uiState, viewModel)
                            AdminSection.SUPPORT -> AdminSupportPanel(actor, uiState.supportTickets, viewModel)
                            AdminSection.PAGES_FAQ -> AdminPagesAndFaqPanel(actor, uiState, viewModel)
                            AdminSection.AUDIT -> AdminAuditLogsPanel(actor, uiState)
                            AdminSection.SYSTEM -> AdminSystemSettingsPanel(uiState)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminAccessDeniedView(
    isSignedIn: Boolean,
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    Column(
        modifier = Modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .padding(24.dp)
            .testTag("admin_access_denied"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(48.dp)
        )
        Text("Restricted Staff Portal", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = if (isSignedIn) {
                "Your current HIMILO ID role does not permit Admin Control Center access. Staff roles (Support Agent, Content Manager, Moderator, Administrator, Super Admin) are required."
            } else {
                "Please sign in with an authorized HIMILO GLOBAL staff account to access governance controls."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(
            onClick = if (isSignedIn) onNavigateBack else onNavigateToLogin,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(if (isSignedIn) "Return to Dashboard" else "Go to HIMILO ID Sign In")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminOverviewPanel(
    uiState: AdminUiState,
    onSelectSection: (AdminSection) -> Unit
) {
    HimiloSectionHeader(
        eyebrow = "Governance Summary",
        title = "Platform Control Overview"
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AdminStatChip("Games", "${uiState.games.size}") { onSelectSection(AdminSection.GAMES) }
        AdminStatChip("CMS Briefs", "${uiState.announcements.size}") { onSelectSection(AdminSection.NEWS) }
        AdminStatChip("Community Posts", "${uiState.communityPosts.size}") { onSelectSection(AdminSection.COMMUNITY) }
        AdminStatChip("Support Tickets", "${uiState.supportTickets.size}") { onSelectSection(AdminSection.SUPPORT) }
        AdminStatChip("FAQs", "${uiState.faqs.size}") { onSelectSection(AdminSection.PAGES_FAQ) }
        AdminStatChip("Media Assets", "${uiState.mediaAssets.size}") { onSelectSection(AdminSection.MEDIA) }
    }
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Role-Based Governance Active", style = MaterialTheme.typography.titleMedium)
            }
            Text(
                text = "All admin changes persist immediately to the Room database and emit security audit entries. Cloud sync requires Firebase/backend provisioning.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AdminStatChip(label: String, count: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.minimumInteractiveComponentSize()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(count, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminUsersPanel(
    actor: UserProfile,
    uiState: AdminUiState,
    viewModel: AdminViewModel
) {
    HimiloSectionHeader(eyebrow = "Identity Governance", title = "Users & Account Roles")
    if (!actor.role.canManageUsersAndRoles) {
        PermissionNoticeCard("Only Administrator and Super Admin roles can manage users and account roles.")
        return
    }
    uiState.users.forEach { target ->
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(target.fullName, style = MaterialTheme.typography.titleMedium)
                        Text(target.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    HimiloStatusBadge(
                        text = if (target.isSuspended) "SUSPENDED" else target.role.badgeCode,
                        accentColor = if (target.isSuspended) MaterialTheme.colorScheme.error else Emerald500
                    )
                }
                if (target.uid != actor.uid) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        UserRole.entries.filter { role ->
                            actor.role.canAssignPrivilegedRoles || (role != UserRole.SUPER_ADMIN && role != UserRole.ADMIN)
                        }.forEach { role ->
                            FilterChip(
                                selected = target.role == role,
                                onClick = { viewModel.updateUserRole(target.uid, role) },
                                label = { Text(role.badgeCode) }
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { viewModel.setUserSuspended(target.uid, !target.isSuspended) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Icon(Icons.Filled.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text(if (target.isSuspended) "  Restore Account" else "  Suspend Account")
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCommunityModerationPanel(
    actor: UserProfile,
    posts: List<CommunityPost>,
    onModerateDelete: (String) -> Unit
) {
    HimiloSectionHeader(eyebrow = "Safety & Guidelines", title = "Community Moderation (${posts.size})")
    if (!actor.role.canModerateCommunity) {
        PermissionNoticeCard("Moderator, Administrator, or Super Admin role is required for moderation.")
        return
    }
    posts.forEach { post ->
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(post.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    TextButton(
                        onClick = { onModerateDelete(post.id) },
                        enabled = !post.isStudioNotice
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Text(if (post.isStudioNotice) "Protected" else "Remove", color = MaterialTheme.colorScheme.error)
                    }
                }
                Text("${post.authorName} · ${post.topic.label}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text(post.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun AdminSupportPanel(
    actor: UserProfile,
    tickets: List<SupportTicket>,
    viewModel: AdminViewModel
) {
    HimiloSectionHeader(eyebrow = "Helpdesk", title = "Customer Support Queue (${tickets.size})")
    if (!actor.role.canManageSupport) {
        PermissionNoticeCard("Support Agent, Administrator, or Super Admin role is required for support ticket management.")
        return
    }
    if (tickets.isEmpty()) {
        Text("No support tickets in the queue yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        return
    }
    tickets.forEach { ticket ->
        var replyText by remember(ticket.id, ticket.adminResponse) { mutableStateOf(ticket.adminResponse) }
        var selectedStatus by remember(ticket.id, ticket.status) { mutableStateOf(ticket.status) }
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    HimiloStatusBadge(ticket.status.label.uppercase(), accentColor = AmberWarning)
                    Text(ticket.id, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                Text(ticket.subject, style = MaterialTheme.typography.titleMedium)
                Text("${ticket.senderName} (${ticket.senderEmail})", style = MaterialTheme.typography.labelSmall)
                Text(ticket.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SupportTicketStatus.entries.forEach { st ->
                        FilterChip(
                            selected = selectedStatus == st,
                            onClick = { selectedStatus = st },
                            label = { Text(st.label) }
                        )
                    }
                }
                BrandTextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    label = "Staff Response",
                    leadingIcon = Icons.Filled.SupportAgent,
                    testTag = "admin_ticket_reply_${ticket.id}",
                    singleLine = false,
                    maxLines = 3
                )
                Button(
                    onClick = { viewModel.respondToTicket(ticket.id, selectedStatus, replyText) },
                    enabled = !viewModel.uiState.collectAsStateWithLifecycle().value.isBusy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Save Support Response & Status")
                }
            }
        }
    }
}

@Composable
private fun AdminAuditLogsPanel(actor: UserProfile, uiState: AdminUiState) {
    HimiloSectionHeader(eyebrow = "Security Telemetry", title = "Security & Audit Logs (${uiState.auditLogs.size})")
    if (!actor.role.canViewSecurityAuditLogs) {
        PermissionNoticeCard("Only Administrator and Super Admin roles can inspect security audit logs.")
        return
    }
    uiState.auditLogs.take(30).forEach { log ->
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(log.action, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(formatTimestamp(log.createdAtMillis), style = MaterialTheme.typography.labelSmall)
                }
                Text("Actor: ${log.actorEmail} (${log.actorRole})", style = MaterialTheme.typography.bodySmall)
                Text("${log.targetType} [${log.targetId}]: ${log.details}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun AdminSystemSettingsPanel(uiState: AdminUiState) {
    HimiloSectionHeader(eyebrow = "Configuration", title = "System Settings & Readiness")
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Platform Environment State", style = MaterialTheme.typography.titleMedium)
            }
            TelemetryRow("Active Mode", uiState.readinessStatus.activeMode.label)
            TelemetryRow("Google Services", if (uiState.readinessStatus.isGoogleServicesConfigured) "Configured" else "Not configured")
            TelemetryRow("Super Admin Initialized", if (uiState.hasSuperAdmin) "Yes" else "Pending setup")
            TelemetryRow("HIMILO_ADMIN_SETUP_KEY", if (uiState.isSetupKeyConfigured) "Present in BuildConfig" else "Unset in Secrets / .env")
            uiState.readinessStatus.checklist.forEach { check ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Security, contentDescription = null, tint = if (check.isReady) Emerald500 else AmberWarning, modifier = Modifier.size(16.dp))
                    Text("${check.title}: ${check.detail}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun PermissionNoticeCard(message: String) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.45f))
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(16.dp)
        )
    }
}
