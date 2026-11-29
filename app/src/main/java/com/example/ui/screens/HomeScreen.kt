package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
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
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.viewmodel.PlatformViewModel

@Composable
fun HomeScreen(
    viewModel: PlatformViewModel,
    onSelectNavTab: (HimiloNavTab) -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToGames: () -> Unit,
    onNavigateToRoleplay: () -> Unit,
    onNavigateToNews: () -> Unit,
    onNavigateToCommunity: () -> Unit,
    onNavigateToContact: () -> Unit,
    onNavigateToAccount: () -> Unit,
    navigator: CorporateNavigator? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val effectiveDark = uiState.darkModeOverride ?: isSystemInDarkTheme()
    val latestNews = uiState.newsEntries.firstOrNull() ?: uiState.allNews.firstOrNull()
    var showDirectory by remember { mutableStateOf(false) }

    val resolvedNavigator = navigator ?: CorporateNavigator(
        onAbout = onNavigateToAbout,
        onGames = onNavigateToGames,
        onRoleplay = onNavigateToRoleplay,
        onNews = onNavigateToNews,
        onCommunity = onNavigateToCommunity,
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
                    title = uiState.company.companyName,
                    subtitle = stringResource(R.string.brand_subtitle),
                    isDarkTheme = effectiveDark,
                    onToggleTheme = { viewModel.setDarkModeOverride(!effectiveDark) },
                    onOpenDirectory = { showDirectory = true },
                    extraAction = {
                        Surface(
                            onClick = onNavigateToAccount,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("home_top_account_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (uiState.currentUser != null) {
                                        Icons.Filled.Person
                                    } else {
                                        Icons.AutoMirrored.Filled.Login
                                    },
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = uiState.currentUser?.initials ?: "Sign In",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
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
                    .testTag("home_screen")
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
                            .widthIn(max = 1040.dp)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        // Corporate Hero Section
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(26.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_himilo_hero),
                                contentDescription = stringResource(R.string.cd_hero_banner),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color(0xD1090B0A),
                                                Color(0xF0061710)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(22.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    HimiloStatusBadge(
                                        text = "HIMILO GLOBAL",
                                        accentColor = Emerald400
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color.White.copy(alpha = 0.1f)
                                    ) {
                                        Text(
                                            text = "Founder: ${uiState.company.founderName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "Technology, Gaming, Software & Innovation",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = Color.White
                                )

                                Text(
                                    text = uiState.company.introduction,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFD7E6DE)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = onNavigateToGames,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Emerald500,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("home_explore_games_button")
                                    ) {
                                        Text(
                                            text = "Explore Our Games",
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = onNavigateToAbout,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("home_hero_about_button")
                                    ) {
                                        Text(
                                            text = "About Us",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }

                        // Featured Project: HIMILO ROLEPLAY
                        HimiloSectionHeader(
                            eyebrow = "Featured Upcoming Project",
                            title = "HIMILO ROLEPLAY",
                            actionLabel = "View Details",
                            onActionClick = onNavigateToRoleplay
                        )

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onNavigateToRoleplay)
                                .testTag("home_roleplay_spotlight_card"),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(176.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_himilo_roleplay),
                                        contentDescription = stringResource(R.string.cd_roleplay_banner),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(
                                                        Color.Transparent,
                                                        Color(0xE0090B0A)
                                                    )
                                                )
                                            )
                                    )
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        HimiloStatusBadge(
                                            text = "PLANNING / PRE-PRODUCTION",
                                            accentColor = AmberWarning
                                        )
                                        HimiloStatusBadge(
                                            text = "UNREAL ENGINE 5",
                                            accentColor = Emerald400
                                        )
                                    }
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(16.dp)
                                    ) {
                                        Text(
                                            text = "HIMILO ROLEPLAY",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Realistic 3D open-world multiplayer roleplay · Mogadishu-inspired · Android target",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFD1FAE5)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (uiState.isFollowingRoleplay) {
                                                "Saved to your local development watchlist"
                                            } else {
                                                "Vehicles, jobs, properties & economy · Concept presentation"
                                            },
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Open HIMILO ROLEPLAY",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        // Latest Company Announcements
                        if (latestNews != null) {
                            HimiloSectionHeader(
                                eyebrow = "Company Announcements",
                                title = "News & Platform Briefs",
                                actionLabel = "Open Feed",
                                onActionClick = onNavigateToNews
                            )
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onNavigateToNews)
                                    .testTag("home_latest_news_card"),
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
                                        HimiloStatusBadge(
                                            text = latestNews.statusBadge,
                                            accentColor = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = latestNews.publishedDateLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = latestNews.title,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = latestNews.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Corporate Directory
                        HimiloSectionHeader(
                            eyebrow = "Explore HIMILO GLOBAL",
                            title = "Platform Sections",
                            actionLabel = "All 16 Pages",
                            onActionClick = { showDirectory = true }
                        )

                        if (isWideScreen) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                DirectoryCard(
                                    icon = Icons.Filled.Apartment,
                                    title = "About Us",
                                    subtitle = "Vision, mission, values & DEVCABAAS",
                                    testTag = "home_dir_about",
                                    onClick = onNavigateToAbout,
                                    modifier = Modifier.weight(1f)
                                )
                                DirectoryCard(
                                    icon = Icons.Filled.SportsEsports,
                                    title = "Our Games",
                                    subtitle = "HIMILO ROLEPLAY catalogue & specs",
                                    testTag = "home_dir_games",
                                    onClick = onNavigateToGames,
                                    modifier = Modifier.weight(1f)
                                )
                                DirectoryCard(
                                    icon = Icons.Filled.Newspaper,
                                    title = "News & Dev Blog",
                                    subtitle = "CMS announcements & engineering logs",
                                    testTag = "home_dir_news",
                                    onClick = onNavigateToNews,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                DirectoryCard(
                                    icon = Icons.Filled.Forum,
                                    title = "Community",
                                    subtitle = "Guidelines, events & board",
                                    testTag = "home_dir_community",
                                    onClick = onNavigateToCommunity,
                                    modifier = Modifier.weight(1f)
                                )
                                DirectoryCard(
                                    icon = Icons.Filled.Email,
                                    title = "Support & Contact",
                                    subtitle = "Support tickets & inquiries",
                                    testTag = "home_dir_contact",
                                    onClick = onNavigateToContact,
                                    modifier = Modifier.weight(1f)
                                )
                                DirectoryCard(
                                    icon = Icons.Filled.Work,
                                    title = "Services & Divisions",
                                    subtitle = "6 HIMILO divisions, products & careers",
                                    testTag = "home_dir_services",
                                    onClick = resolvedNavigator.onServices,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                DirectoryCard(
                                    icon = Icons.Filled.Apartment,
                                    title = "About Us",
                                    subtitle = "Vision & DEVCABAAS",
                                    testTag = "home_dir_about",
                                    onClick = onNavigateToAbout,
                                    modifier = Modifier.weight(1f)
                                )
                                DirectoryCard(
                                    icon = Icons.Filled.SportsEsports,
                                    title = "Our Games",
                                    subtitle = "HIMILO ROLEPLAY",
                                    testTag = "home_dir_games",
                                    onClick = onNavigateToGames,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                DirectoryCard(
                                    icon = Icons.Filled.Newspaper,
                                    title = "News & Dev Blog",
                                    subtitle = "CMS platform briefs",
                                    testTag = "home_dir_news",
                                    onClick = onNavigateToNews,
                                    modifier = Modifier.weight(1f)
                                )
                                DirectoryCard(
                                    icon = Icons.Filled.Forum,
                                    title = "Community",
                                    subtitle = "Events & guidelines",
                                    testTag = "home_dir_community",
                                    onClick = onNavigateToCommunity,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                DirectoryCard(
                                    icon = Icons.Filled.Email,
                                    title = "Contact & Support",
                                    subtitle = "Tickets & inquiries",
                                    testTag = "home_dir_contact",
                                    onClick = onNavigateToContact,
                                    modifier = Modifier.weight(1f)
                                )
                                DirectoryCard(
                                    icon = Icons.Filled.Work,
                                    title = "Services & Divisions",
                                    subtitle = "HIMILO ecosystem",
                                    testTag = "home_dir_services",
                                    onClick = resolvedNavigator.onServices,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Member Account Status Banner
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onNavigateToAccount)
                                .testTag("home_account_card"),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Shield,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    val user = uiState.currentUser
                                    Text(
                                        text = if (user != null) {
                                            "HIMILO ID: ${user.fullName} (${user.role.badgeCode})"
                                        } else {
                                            "HIMILO ID & Security Vault"
                                        },
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = if (user != null) {
                                            "Open your User Dashboard, notifications, connected games & support desk"
                                        } else {
                                            "Create or access your centralized HIMILO ID account protected by PBKDF2 + AES-256-GCM"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Open HIMILO ID Dashboard",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        HimiloCorporateFooter(
                            onNavigateHome = {},
                            onNavigateAbout = onNavigateToAbout,
                            onNavigateGames = onNavigateToGames,
                            onNavigateRoleplay = onNavigateToRoleplay,
                            onNavigateNews = onNavigateToNews,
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

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DirectoryCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
