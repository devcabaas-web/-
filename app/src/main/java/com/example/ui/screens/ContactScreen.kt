package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.ContactTopic
import com.example.domain.model.SupportTicketStatus
import com.example.ui.components.BrandTextField
import com.example.ui.components.CorporateDirectorySheet
import com.example.ui.components.CorporateNavigator
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.HimiloCorporateFooter
import com.example.ui.components.HimiloNavTab
import com.example.ui.components.HimiloPlatformBottomNav
import com.example.ui.components.HimiloPlatformNavRail
import com.example.ui.components.HimiloSectionHeader
import com.example.ui.components.HimiloStatusBadge
import com.example.ui.components.HimiloTopBar
import com.example.ui.components.PrimaryBrandButton
import com.example.ui.components.SuccessBannerCard
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.Emerald500
import com.example.ui.viewmodel.PlatformViewModel

@Composable
fun ContactScreen(
    viewModel: PlatformViewModel,
    onNavigateBack: () -> Unit,
    onSelectNavTab: (HimiloNavTab) -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToGames: () -> Unit,
    onNavigateToRoleplay: () -> Unit,
    onNavigateToNews: () -> Unit,
    onNavigateToCommunity: () -> Unit,
    navigator: CorporateNavigator? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val effectiveDark = uiState.darkModeOverride ?: isSystemInDarkTheme()
    val savedInquiry = uiState.contactSuccessInquiry
    val savedTicket = uiState.ticketSuccess
    var isSupportTicketMode by remember { mutableStateOf(true) }
    var showDirectory by remember { mutableStateOf(false) }

    val resolvedNavigator = navigator ?: CorporateNavigator(
        onHome = onNavigateToHome,
        onAbout = onNavigateToAbout,
        onGames = onNavigateToGames,
        onRoleplay = onNavigateToRoleplay,
        onNews = onNavigateToNews,
        onCommunity = onNavigateToCommunity
    )

    if (showDirectory) {
        CorporateDirectorySheet(
            navigator = resolvedNavigator,
            onDismiss = { showDirectory = false }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                HimiloTopBar(
                    title = "Contact & Support",
                    subtitle = "HIMILO GLOBAL · Support Desk & Inquiries",
                    showBack = true,
                    onBack = onNavigateBack,
                    isDarkTheme = effectiveDark,
                    onToggleTheme = { viewModel.setDarkModeOverride(!effectiveDark) },
                    onOpenDirectory = { showDirectory = true }
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    HimiloPlatformBottomNav(
                        selectedTab = HimiloNavTab.HOME,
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
                    .testTag("contact_screen")
            ) {
                if (isWideScreen) {
                    HimiloPlatformNavRail(
                        selectedTab = HimiloNavTab.HOME,
                        onSelectTab = onSelectNavTab
                    )
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 820.dp)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Honest Business & Email Contact Placeholders Card
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Business & Contact Channels",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    HimiloStatusBadge(
                                        text = "PLACEHOLDERS",
                                        accentColor = AmberWarning
                                    )
                                }
                                Text(
                                    text = "${uiState.company.companyName} · Founder: ${uiState.company.founderName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Email,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Column {
                                            Text(
                                                text = "Official Email",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = uiState.company.contactEmailPlaceholder,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.BusinessCenter,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Column {
                                            Text(
                                                text = "Business & Partnerships",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = uiState.company.businessDeskPlaceholder,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = "No domain email or remote mail endpoint has been connected yet. Real contact details will appear here once published.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Support Ticket & Inquiry Desk Card
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = isSupportTicketMode,
                                        onClick = { isSupportTicketMode = true },
                                        leadingIcon = {
                                            Icon(Icons.Filled.SupportAgent, contentDescription = null)
                                        },
                                        label = { Text("Support Ticket") },
                                        modifier = Modifier.testTag("contact_mode_ticket")
                                    )
                                    FilterChip(
                                        selected = !isSupportTicketMode,
                                        onClick = { isSupportTicketMode = false },
                                        leadingIcon = {
                                            Icon(Icons.Filled.Email, contentDescription = null)
                                        },
                                        label = { Text("Inquiry Draft") },
                                        modifier = Modifier.testTag("contact_mode_draft")
                                    )
                                }

                                Text(
                                    text = if (isSupportTicketMode) {
                                        "Submit a Customer Support Ticket"
                                    } else {
                                        "Contact Inquiry Draft"
                                    },
                                    style = MaterialTheme.typography.titleLarge
                                )

                                Text(
                                    text = if (isSupportTicketMode) {
                                        "Persisted to the local Room Support Queue with status tracking and Admin Control Center responses. Includes validation, URL-flood checks, and cooldown anti-spam protection. Remote email dispatch requires backend SMTP/API setup."
                                    } else {
                                        "Validates your details and saves a local offline draft on this device. No fake remote submission is claimed."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ContactTopic.entries.forEach { topic ->
                                        FilterChip(
                                            selected = uiState.contactTopicInput == topic,
                                            onClick = { viewModel.onContactTopicChanged(topic) },
                                            label = { Text(topic.label) }
                                        )
                                    }
                                }

                                AnimatedVisibility(visible = uiState.contactError != null) {
                                    ErrorBannerCard(message = uiState.contactError.orEmpty())
                                }

                                AnimatedVisibility(visible = savedTicket != null) {
                                    SuccessBannerCard(
                                        message = "Ticket ${savedTicket?.id.orEmpty()} queued in local Room Support Desk (Status: ${savedTicket?.status?.label.orEmpty()}). Remote email delivery is not configured yet."
                                    )
                                }

                                AnimatedVisibility(visible = savedInquiry != null) {
                                    SuccessBannerCard(
                                        message = "Saved locally as an offline draft. Remote submission requires backend mail/API integration (not yet configured)."
                                    )
                                }

                                BrandTextField(
                                    value = uiState.contactNameInput,
                                    onValueChange = viewModel::onContactNameChanged,
                                    label = "Your Name",
                                    leadingIcon = Icons.Filled.Badge,
                                    testTag = "contact_name_input",
                                    imeAction = ImeAction.Next,
                                    enabled = !uiState.isSavingContact
                                )

                                BrandTextField(
                                    value = uiState.contactEmailInput,
                                    onValueChange = viewModel::onContactEmailChanged,
                                    label = "Your Email Address",
                                    leadingIcon = Icons.Filled.Email,
                                    testTag = "contact_email_input",
                                    keyboardType = KeyboardType.Email,
                                    imeAction = ImeAction.Next,
                                    enabled = !uiState.isSavingContact
                                )

                                if (isSupportTicketMode) {
                                    BrandTextField(
                                        value = uiState.contactSubjectInput,
                                        onValueChange = viewModel::onContactSubjectChanged,
                                        label = "Ticket Subject",
                                        leadingIcon = Icons.Filled.Title,
                                        testTag = "support_subject_input",
                                        imeAction = ImeAction.Next,
                                        enabled = !uiState.isSavingContact
                                    )
                                }

                                BrandTextField(
                                    value = uiState.contactMessageInput,
                                    onValueChange = viewModel::onContactMessageChanged,
                                    label = if (isSupportTicketMode) "Describe Your Issue or Request" else "Inquiry Message",
                                    leadingIcon = Icons.Filled.Info,
                                    testTag = "contact_message_input",
                                    imeAction = ImeAction.Done,
                                    singleLine = false,
                                    maxLines = 4,
                                    enabled = !uiState.isSavingContact
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Shield,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Protected by client validation, URL limits, and 15s cooldown rate-limiting.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                PrimaryBrandButton(
                                    text = if (isSupportTicketMode) {
                                        "Submit Support Ticket to Queue"
                                    } else {
                                        "Validate & Save Local Draft"
                                    },
                                    onClick = {
                                        if (isSupportTicketMode) viewModel.submitSupportTicket()
                                        else viewModel.submitContactInquiry()
                                    },
                                    testTag = "contact_submit_button",
                                    isLoading = uiState.isSavingContact,
                                    loadingText = if (isSupportTicketMode) "Creating support ticket…" else "Saving local draft…",
                                    leadingIcon = Icons.AutoMirrored.Filled.Send
                                )
                            }
                        }

                        // Support Ticket History & Admin Responses
                        if (uiState.supportTickets.isNotEmpty()) {
                            HimiloSectionHeader(
                                eyebrow = "Support Tracking",
                                title = "Support Ticket History (${uiState.supportTickets.size})"
                            )
                            uiState.supportTickets.forEach { ticket ->
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.testTag("support_ticket_${ticket.id}")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            HimiloStatusBadge(
                                                text = "${ticket.id} · ${ticket.status.label.uppercase()}",
                                                accentColor = when (ticket.status) {
                                                    SupportTicketStatus.RESPONDED, SupportTicketStatus.CLOSED -> Emerald500
                                                    SupportTicketStatus.IN_REVIEW -> AmberWarning
                                                    SupportTicketStatus.OPEN -> MaterialTheme.colorScheme.primary
                                                }
                                            )
                                            Text(
                                                text = formatTimestamp(ticket.createdAtMillis),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = ticket.subject,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = "${ticket.topic.label} · ${ticket.senderName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = ticket.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (ticket.adminResponse.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.surfaceContainer,
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(12.dp),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        text = "Staff Response (${ticket.respondedBy.ifBlank { "HIMILO Support" }})",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = ticket.adminResponse,
                                                        style = MaterialTheme.typography.bodySmall
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (uiState.savedInquiries.isNotEmpty()) {
                            HimiloSectionHeader(
                                eyebrow = "On-Device Storage",
                                title = "Saved Local Drafts (${uiState.savedInquiries.size})"
                            )
                            uiState.savedInquiries.forEach { inquiry ->
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            HimiloStatusBadge(
                                                text = inquiry.topic.label.uppercase(),
                                                accentColor = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "LOCAL DRAFT · ${formatTimestamp(inquiry.createdAtMillis)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = "${inquiry.senderName} (${inquiry.senderEmail})",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = inquiry.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        HimiloCorporateFooter(
                            onNavigateHome = onNavigateToHome,
                            onNavigateAbout = onNavigateToAbout,
                            onNavigateGames = onNavigateToGames,
                            onNavigateRoleplay = onNavigateToRoleplay,
                            onNavigateNews = onNavigateToNews,
                            onNavigateCommunity = onNavigateToCommunity,
                            onNavigateContact = { /* Already on Contact */ },
                            onNavigateVisionMission = resolvedNavigator.onVisionMission,
                            onNavigateFounder = resolvedNavigator.onFounder,
                            onNavigateServices = resolvedNavigator.onServices,
                            onNavigateProducts = resolvedNavigator.onProducts,
                            onNavigateDevBlog = resolvedNavigator.onDevBlog,
                            onNavigateCareers = resolvedNavigator.onCareers,
                            onNavigateFaq = resolvedNavigator.onFaq,
                            onNavigatePrivacy = resolvedNavigator.onPrivacy,
                            onNavigateTerms = resolvedNavigator.onTerms
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}
