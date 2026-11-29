package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.WorkOutline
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
import com.example.ui.components.SuccessBannerCard
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.viewmodel.PlatformViewModel

@Composable
fun HimiloRoleplayScreen(
    viewModel: PlatformViewModel,
    onNavigateBack: () -> Unit,
    onSelectNavTab: (HimiloNavTab) -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToGames: () -> Unit,
    onNavigateToNews: () -> Unit,
    onNavigateToCommunity: () -> Unit,
    onNavigateToContact: () -> Unit,
    navigator: CorporateNavigator? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val effectiveDark = uiState.darkModeOverride ?: isSystemInDarkTheme()
    val flagship = uiState.games.firstOrNull { it.isFlagship }
    var showDirectory by remember { mutableStateOf(false) }

    val resolvedNavigator = navigator ?: CorporateNavigator(
        onHome = onNavigateToHome,
        onAbout = onNavigateToAbout,
        onGames = onNavigateToGames,
        onRoleplay = {},
        onNews = onNavigateToNews,
        onCommunity = onNavigateToCommunity,
        onContact = onNavigateToContact
    )

    if (showDirectory) {
        CorporateDirectorySheet(navigator = resolvedNavigator, onDismiss = { showDirectory = false })
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                HimiloTopBar(
                    title = "HIMILO ROLEPLAY",
                    subtitle = "Mogadishu 2026–2030 · Unreal Engine 5",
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
                        selectedTab = HimiloNavTab.GAMES,
                        onSelectTab = onSelectNavTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .testTag("himilo_roleplay_screen")
            ) {
                if (isWideScreen) {
                    HimiloPlatformNavRail(
                        selectedTab = HimiloNavTab.GAMES,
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
                        // Flagship Hero Presentation
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                                .clip(RoundedCornerShape(26.dp))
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
                                            listOf(Color(0x33090B0A), Color(0xF0090B0A))
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                HimiloStatusBadge(
                                    text = "PLANNING / PRE-PRODUCTION · UPCOMING",
                                    accentColor = AmberWarning
                                )
                                Text(
                                    text = flagship?.title ?: "HIMILO ROLEPLAY",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "First City: Mogadishu · Somali-Inspired Modern City (2026 & 2030 Architecture)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFD1FAE5)
                                )
                            }
                        }

                        // Game Identity Specifications
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Game Identity & Architecture", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                RoleplayTechSpec(Icons.Filled.Memory, "Engine", "Unreal Engine 5")
                                RoleplayTechSpec(Icons.Filled.PhoneAndroid, "Intended Platform", "Android")
                                RoleplayTechSpec(Icons.Filled.Groups, "Genre", "Open World Multiplayer Roleplay")
                                RoleplayTechSpec(Icons.Filled.Public, "First City & Environment", "Mogadishu — Realistic Somali-inspired modern city combining 2026 and 2030 architecture")
                            }
                        }

                        // Follow Toggle
                        Button(
                            onClick = viewModel::toggleRoleplayWatchlist,
                            shape = RoundedCornerShape(16.dp),
                            colors = if (uiState.isFollowingRoleplay) {
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    contentColor = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                ButtonDefaults.buttonColors(
                                    containerColor = Emerald500,
                                    contentColor = Color.White
                                )
                            },
                            border = if (uiState.isFollowingRoleplay) BorderStroke(1.dp, Emerald400) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("roleplay_watchlist_button")
                        ) {
                            Icon(
                                imageVector = if (uiState.isFollowingRoleplay) Icons.Filled.BookmarkAdded else Icons.Filled.BookmarkBorder,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (uiState.isFollowingRoleplay) {
                                    "Following HIMILO ROLEPLAY Pre-Production (Saved Locally)"
                                } else {
                                    "Follow Pre-Production Updates"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (uiState.isFollowingRoleplay) {
                            SuccessBannerCard(
                                message = "Saved in local device preferences. Cloud push alerts activate once Firebase is configured."
                            )
                        }

                        // Transparency Disclaimer
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Planned vs Implemented Boundary",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AmberWarning,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "HIMILO ROLEPLAY is in Planning / Pre-production. The 9 game world and multiplayer features below are planned architectural pillars—no playable 3D client, APK download, or live multiplayer server exists yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // All 9 Planned Features from Phase 3 #6
                        HimiloSectionHeader(
                            eyebrow = "Game Systems",
                            title = "Planned Roleplay Features (${uiState.roleplayFeatureSpecs.size})"
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            uiState.roleplayFeatureSpecs.forEach { spec ->
                                val icon = when (spec.name) {
                                    "Open World" -> Icons.Filled.Public
                                    "Multiplayer Roleplay" -> Icons.Filled.Groups
                                    "Vehicles" -> Icons.Filled.DirectionsCar
                                    "Jobs" -> Icons.Filled.WorkOutline
                                    "Properties" -> Icons.Filled.Apartment
                                    "Economy" -> Icons.Filled.MonetizationOn
                                    "Character System" -> Icons.Filled.Face
                                    "Multiplayer Servers" -> Icons.Filled.Dns
                                    else -> Icons.Filled.AdminPanelSettings
                                }
                                RoleplayFeatureSpecCard(
                                    icon = icon,
                                    title = spec.name,
                                    description = spec.description,
                                    statusLabel = spec.statusLabel
                                )
                            }
                        }

                        // Pre-Production Roadmap Stages
                        HimiloSectionHeader(
                            eyebrow = "Pre-Production Stages",
                            title = "Development Status"
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            uiState.roleplayMilestones.forEach { milestone ->
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(
                                        1.dp,
                                        if (milestone.isCurrent) Emerald400.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = milestone.phase,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            HimiloStatusBadge(
                                                text = milestone.stateLabel,
                                                accentColor = if (milestone.isCurrent) Emerald400 else AmberWarning
                                            )
                                        }
                                        Text(milestone.title, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = milestone.detail,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onNavigateToCommunity,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("roleplay_community_button")
                        ) {
                            Icon(Icons.Filled.Forum, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Share Mogadishu Roleplay Ideas in Community")
                        }

                        HimiloCorporateFooter(
                            onNavigateHome = resolvedNavigator.onHome,
                            onNavigateAbout = resolvedNavigator.onAbout,
                            onNavigateGames = resolvedNavigator.onGames,
                            onNavigateRoleplay = { },
                            onNavigateNews = resolvedNavigator.onNews,
                            onNavigateCommunity = resolvedNavigator.onCommunity,
                            onNavigateContact = resolvedNavigator.onContact,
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
private fun RoleplayTechSpec(icon: ImageVector, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun RoleplayFeatureSpecCard(
    icon: ImageVector,
    title: String,
    description: String,
    statusLabel: String
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    HimiloStatusBadge(
                        text = statusLabel,
                        accentColor = if (statusLabel.contains("READY")) Emerald400 else AmberWarning
                    )
                }
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
