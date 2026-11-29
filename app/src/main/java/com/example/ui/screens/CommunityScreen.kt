package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.CommunityPost
import com.example.domain.model.CommunityTopic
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
import com.example.ui.viewmodel.PlatformViewModel

@Composable
fun CommunityScreen(
    viewModel: PlatformViewModel,
    onSelectNavTab: (HimiloNavTab) -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToGames: () -> Unit,
    onNavigateToRoleplay: () -> Unit,
    onNavigateToNews: () -> Unit,
    onNavigateToContact: () -> Unit,
    onNavigateToAccount: () -> Unit,
    navigator: CorporateNavigator? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val effectiveDark = uiState.darkModeOverride ?: isSystemInDarkTheme()
    val uriHandler = LocalUriHandler.current
    var showDirectory by remember { mutableStateOf(false) }

    val resolvedNavigator = navigator ?: CorporateNavigator(
        onHome = onNavigateToHome,
        onAbout = onNavigateToAbout,
        onGames = onNavigateToGames,
        onRoleplay = onNavigateToRoleplay,
        onNews = onNavigateToNews,
        onContact = onNavigateToContact,
        onAccount = onNavigateToAccount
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
                    title = "Community",
                    subtitle = "HIMILO GLOBAL · Players & Builders",
                    isDarkTheme = effectiveDark,
                    onToggleTheme = { viewModel.setDarkModeOverride(!effectiveDark) },
                    onOpenDirectory = { showDirectory = true }
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    HimiloPlatformBottomNav(
                        selectedTab = HimiloNavTab.COMMUNITY,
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
                    .testTag("community_screen")
            ) {
                if (isWideScreen) {
                    HimiloPlatformNavRail(
                        selectedTab = HimiloNavTab.COMMUNITY,
                        onSelectTab = onSelectNavTab
                    )
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 880.dp)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // 1. Community Introduction
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Groups,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "HIMILO GLOBAL Community Hub",
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                }
                                Text(
                                    text = "Welcome to the HIMILO GLOBAL community hub founded by DEVCABAAS. This space connects early supporters, roleplay enthusiasts, and software builders following HIMILO ROLEPLAY from pre-production onward.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // 2. Social Channels (Real URLs only when provided; honest placeholders otherwise)
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.testTag("community_social_channels_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Official Social Channels",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    HimiloStatusBadge(
                                        text = "LINKS PENDING",
                                        accentColor = AmberWarning
                                    )
                                }
                                Text(
                                    text = "External social links become active only after official URLs are supplied by HIMILO GLOBAL. Placeholder slots never open fake destinations.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                uiState.socialChannels.forEach { channel ->
                                    val liveUrl = channel.url
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = if (liveUrl != null) {
                                            Modifier
                                                .fillMaxWidth()
                                                .clickable { uriHandler.openUri(liveUrl) }
                                        } else {
                                            Modifier.fillMaxWidth()
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Public,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                                Column {
                                                    Text(
                                                        text = channel.platformName,
                                                        style = MaterialTheme.typography.titleSmall
                                                    )
                                                    Text(
                                                        text = channel.handleOrStatus,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            if (liveUrl != null) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                                    contentDescription = "Open ${channel.platformName}",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            } else {
                                                HimiloStatusBadge(
                                                    text = "UNSET",
                                                    accentColor = AmberWarning
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 2b. Community Events & Roadmap Townhalls
                        if (uiState.communityEvents.isNotEmpty()) {
                            HimiloSectionHeader(
                                eyebrow = "Community Calendar",
                                title = "Community Events & Gatherings"
                            )
                            uiState.communityEvents.forEach { event ->
                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Event,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = event.scheduleLabel,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            HimiloStatusBadge(
                                                text = event.statusLabel,
                                                accentColor = AmberWarning
                                            )
                                        }
                                        Text(
                                            text = event.title,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = event.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // 3. Community Guidelines & Future Player Registration Integration
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Gavel,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Community Guidelines",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                GuidelineLine("Respect every community member—harassment or hate speech is never permitted.")
                                GuidelineLine("Keep HIMILO ROLEPLAY gameplay ideas constructive, realistic, and relevant.")
                                GuidelineLine("Do not share personal passwords, private keys, or misleading studio claims.")
                            }
                        }

                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HimiloStatusBadge(
                                    text = "IDENTITY INTEGRATION READY",
                                    accentColor = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Future Player Registration Integration",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Your MRCABAAS member account is built on salted PBKDF2 hashing and encrypted sessions so it can connect cleanly to future HIMILO ROLEPLAY player registration when multiplayer backend services launch.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = onNavigateToAccount,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("community_account_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AccountCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        if (uiState.currentUser != null) "Open Member Dashboard"
                                        else "Register / Sign In to Member Account"
                                    )
                                }
                            }
                        }

                        // 4. Transparent On-Device Local Board Banner & Composer
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "On-Device Community Board (Local Room Storage)",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "Posts and likes on this board are persisted locally in Room SQLite on your device. Cross-user global sync requires backend integration.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Share Feedback or Roleplay Idea",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "Posting as: ${uiState.currentUser?.fullName ?: "Guest Member"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        CommunityTopic.ROLEPLAY_IDEAS,
                                        CommunityTopic.ENGINEERING,
                                        CommunityTopic.GENERAL
                                    ).forEach { topic ->
                                        FilterChip(
                                            selected = uiState.postTopicInput == topic,
                                            onClick = { viewModel.onPostTopicChanged(topic) },
                                            label = { Text(topic.label) }
                                        )
                                    }
                                }

                                AnimatedVisibility(visible = uiState.postError != null) {
                                    ErrorBannerCard(message = uiState.postError.orEmpty())
                                }

                                AnimatedVisibility(visible = uiState.postSuccessMessage != null) {
                                    SuccessBannerCard(message = uiState.postSuccessMessage.orEmpty())
                                }

                                BrandTextField(
                                    value = uiState.postTitleInput,
                                    onValueChange = viewModel::onPostTitleChanged,
                                    label = "Discussion Title",
                                    leadingIcon = Icons.Filled.Title,
                                    testTag = "community_title_input",
                                    imeAction = ImeAction.Next,
                                    enabled = !uiState.isSubmittingPost
                                )

                                BrandTextField(
                                    value = uiState.postMessageInput,
                                    onValueChange = viewModel::onPostMessageChanged,
                                    label = "Your Feedback / Proposal",
                                    leadingIcon = Icons.Filled.Forum,
                                    testTag = "community_message_input",
                                    imeAction = ImeAction.Done,
                                    singleLine = false,
                                    maxLines = 4,
                                    enabled = !uiState.isSubmittingPost
                                )

                                PrimaryBrandButton(
                                    text = "Publish to Local Board",
                                    onClick = viewModel::submitCommunityPost,
                                    testTag = "community_submit_button",
                                    isLoading = uiState.isSubmittingPost,
                                    loadingText = "Saving post…",
                                    leadingIcon = Icons.AutoMirrored.Filled.Send
                                )
                            }
                        }

                        // 5. Filter & Feed
                        HimiloSectionHeader(
                            eyebrow = "Discussions",
                            title = "Community Board (${uiState.filteredCommunityPosts.size})"
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CommunityTopic.entries.forEach { topic ->
                                FilterChip(
                                    selected = uiState.selectedCommunityTopic == topic,
                                    onClick = { viewModel.selectCommunityTopic(topic) },
                                    label = { Text(topic.label) }
                                )
                            }
                        }

                        uiState.filteredCommunityPosts.forEach { post ->
                            CommunityPostCard(
                                post = post,
                                onUpvote = { viewModel.upvoteCommunityPost(post.id) },
                                onDelete = { viewModel.deleteCommunityPost(post.id) }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onNavigateToContact,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("community_contact_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SupportAgent,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Player Support")
                            }
                            OutlinedButton(
                                onClick = resolvedNavigator.onFaq,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Platform FAQ")
                            }
                        }

                        HimiloCorporateFooter(
                            onNavigateHome = onNavigateToHome,
                            onNavigateAbout = onNavigateToAbout,
                            onNavigateGames = onNavigateToGames,
                            onNavigateRoleplay = onNavigateToRoleplay,
                            onNavigateNews = onNavigateToNews,
                            onNavigateCommunity = { /* Already on Community */ },
                            onNavigateContact = onNavigateToContact,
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

@Composable
private fun GuidelineLine(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "•",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CommunityPostCard(
    post: CommunityPost,
    onUpvote: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HimiloStatusBadge(
                        text = if (post.isStudioNotice) "STUDIO NOTICE" else post.topic.label.uppercase(),
                        accentColor = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = formatTimestamp(post.createdAtMillis),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = post.title,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = post.message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = post.authorName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = onUpvote,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ThumbUp,
                            contentDescription = "Upvote post",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${post.likesCount}")
                    }
                    if (!post.isStudioNotice) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete post",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
