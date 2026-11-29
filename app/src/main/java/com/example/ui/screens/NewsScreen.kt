package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.AnnouncementKind
import com.example.domain.model.NewsArticle
import com.example.domain.model.NewsCategory
import com.example.ui.components.CorporateDirectorySheet
import com.example.ui.components.CorporateNavigator
import com.example.ui.components.HimiloCorporateFooter
import com.example.ui.components.HimiloNavTab
import com.example.ui.components.HimiloPlatformBottomNav
import com.example.ui.components.HimiloPlatformNavRail
import com.example.ui.components.HimiloSectionHeader
import com.example.ui.components.HimiloStatusBadge
import com.example.ui.components.HimiloTopBar
import com.example.ui.theme.AmberWarning
import com.example.ui.viewmodel.PlatformViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsScreen(
    viewModel: PlatformViewModel,
    onSelectNavTab: (HimiloNavTab) -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToGames: () -> Unit,
    onNavigateToRoleplay: () -> Unit,
    onNavigateToCommunity: () -> Unit,
    onNavigateToContact: () -> Unit,
    navigator: CorporateNavigator? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val effectiveDark = uiState.darkModeOverride ?: isSystemInDarkTheme()
    val selectedArticle = uiState.selectedNewsArticle
    var showDirectory by remember { mutableStateOf(false) }

    val resolvedNavigator = navigator ?: CorporateNavigator(
        onHome = onNavigateToHome,
        onAbout = onNavigateToAbout,
        onGames = onNavigateToGames,
        onRoleplay = onNavigateToRoleplay,
        onCommunity = onNavigateToCommunity,
        onContact = onNavigateToContact
    )

    if (showDirectory) {
        CorporateDirectorySheet(
            navigator = resolvedNavigator,
            onDismiss = { showDirectory = false }
        )
    }

    if (selectedArticle != null) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.openNewsArticle(null) },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HimiloStatusBadge(
                        text = selectedArticle.category.label.uppercase(),
                        accentColor = MaterialTheme.colorScheme.primary
                    )
                    HimiloStatusBadge(
                        text = selectedArticle.statusBadge,
                        accentColor = AmberWarning
                    )
                }
                Text(
                    text = selectedArticle.publishedDateLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = selectedArticle.title,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "By ${selectedArticle.author}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (selectedArticle.isAdminPlaceholder) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Structured brief reflecting verified studio status—not a fabricated live press release.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                selectedArticle.bodyParagraphs.forEach { paragraph ->
                    Text(
                        text = paragraph,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = { viewModel.openNewsArticle(null) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("close_news_sheet_button")
                ) {
                    Text("Close Announcement Details")
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                HimiloTopBar(
                    title = "News & Updates",
                    subtitle = "HIMILO GLOBAL · CMS Announcements",
                    isDarkTheme = effectiveDark,
                    onToggleTheme = { viewModel.setDarkModeOverride(!effectiveDark) },
                    onOpenDirectory = { showDirectory = true }
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    HimiloPlatformBottomNav(
                        selectedTab = HimiloNavTab.NEWS,
                        onSelectTab = onSelectNavTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .testTag("news_screen")
            ) {
                if (isWideScreen) {
                    HimiloPlatformNavRail(
                        selectedTab = HimiloNavTab.NEWS,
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
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Live Room CMS Notice + Dev Blog Shortcut
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AdminPanelSettings,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "Room CMS-Backed Announcements Feed",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = "Announcements published via the Admin Control Center appear here immediately. Drafts remain hidden until published. Dedicated engineering notes live in the Development Blog.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = resolvedNavigator.onDevBlog,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Open Updates & Development Blog (${uiState.devBlogEntries.size})")
                                }
                            }
                        }

                        HimiloSectionHeader(
                            eyebrow = "Editorial & Studio Briefs",
                            title = "Published News (${uiState.filteredNews.size})"
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NewsCategory.entries.forEach { category ->
                                FilterChip(
                                    selected = uiState.selectedNewsCategory == category,
                                    onClick = { viewModel.selectNewsCategory(category) },
                                    label = { Text(category.label) }
                                )
                            }
                        }

                        uiState.filteredNews.forEach { article ->
                            NewsArticleCard(
                                article = article,
                                onClick = { viewModel.openNewsArticle(article) }
                            )
                        }

                        HimiloCorporateFooter(
                            onNavigateHome = onNavigateToHome,
                            onNavigateAbout = onNavigateToAbout,
                            onNavigateGames = onNavigateToGames,
                            onNavigateRoleplay = onNavigateToRoleplay,
                            onNavigateNews = { /* Already on News */ },
                            onNavigateCommunity = onNavigateToCommunity,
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
private fun NewsArticleCard(
    article: NewsArticle,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("news_card_${article.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                HimiloStatusBadge(
                    text = if (article.kind == AnnouncementKind.DEV_BLOG) "DEV BLOG" else article.category.label.uppercase(),
                    accentColor = MaterialTheme.colorScheme.primary
                )
                HimiloStatusBadge(
                    text = article.statusBadge,
                    accentColor = AmberWarning
                )
            }
            Text(
                text = article.publishedDateLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = article.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = article.author,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Read full announcement",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
