package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.CorporateDirectorySheet
import com.example.ui.components.CorporateNavigator
import com.example.ui.components.HimiloCorporateFooter
import com.example.ui.components.HimiloNavTab
import com.example.ui.components.HimiloPlatformBottomNav
import com.example.ui.components.HimiloPlatformNavRail
import com.example.ui.components.HimiloSectionHeader
import com.example.ui.components.HimiloStatusBadge
import com.example.ui.components.HimiloTopBar
import com.example.ui.theme.Emerald500
import com.example.ui.viewmodel.PlatformViewModel

@Composable
fun AboutScreen(
    viewModel: PlatformViewModel,
    onNavigateBack: () -> Unit,
    onSelectNavTab: (HimiloNavTab) -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToGames: () -> Unit,
    onNavigateToRoleplay: () -> Unit,
    onNavigateToNews: () -> Unit,
    onNavigateToCommunity: () -> Unit,
    onNavigateToContact: () -> Unit,
    navigator: CorporateNavigator? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val effectiveDark = uiState.darkModeOverride ?: isSystemInDarkTheme()
    var showDirectory by remember { mutableStateOf(false) }

    val resolvedNavigator = navigator ?: CorporateNavigator(
        onHome = onNavigateToHome,
        onGames = onNavigateToGames,
        onRoleplay = onNavigateToRoleplay,
        onNews = onNavigateToNews,
        onCommunity = onNavigateToCommunity,
        onContact = onNavigateToContact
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
                    title = "About Us",
                    subtitle = "HIMILO GLOBAL · Founded by DEVCABAAS",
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
                    .testTag("about_screen")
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
                            .widthIn(max = 960.dp)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Corporate Identity Introduction
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                HimiloStatusBadge(text = uiState.company.industry.uppercase())
                                Text(
                                    text = "About HIMILO GLOBAL",
                                    style = MaterialTheme.typography.headlineLarge
                                )
                                Text(
                                    text = uiState.company.introduction,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Vision & Mission Cards
                        if (isWideScreen) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                StatementCard(
                                    icon = Icons.Filled.Lightbulb,
                                    label = "OUR VISION",
                                    body = uiState.company.visionStatement,
                                    modifier = Modifier.weight(1f)
                                )
                                StatementCard(
                                    icon = Icons.Filled.Flag,
                                    label = "OUR MISSION",
                                    body = uiState.company.missionStatement,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            StatementCard(
                                icon = Icons.Filled.Lightbulb,
                                label = "OUR VISION",
                                body = uiState.company.visionStatement
                            )
                            StatementCard(
                                icon = Icons.Filled.Flag,
                                label = "OUR MISSION",
                                body = uiState.company.missionStatement
                            )
                        }

                        // Founder Spotlight
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(Emerald500),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "DC",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "FOUNDER",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = uiState.company.founderName,
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Founder of HIMILO GLOBAL, guiding the company's technology, gaming, software engineering, and innovation direction—including the upcoming HIMILO ROLEPLAY concept.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        HimiloSectionHeader(
                            eyebrow = "Focus Areas",
                            title = "Technology, Gaming & Innovation"
                        )

                        PillarCard(
                            icon = Icons.Filled.SportsEsports,
                            title = "Gaming & 3D Open-World Concepts",
                            description = "Leading pre-production planning for HIMILO ROLEPLAY in Unreal Engine 5, targeting Android with a Mogadishu-inspired multiplayer world."
                        )
                        PillarCard(
                            icon = Icons.Filled.Code,
                            title = "Software & Native Android Architecture",
                            description = "Building clean, responsive Kotlin and Jetpack Compose applications engineered for reliability across mobile, tablet, and desktop layouts."
                        )
                        PillarCard(
                            icon = Icons.Filled.Security,
                            title = "Identity & Vault Engineering",
                            description = "Powered by the preserved MRCABAAS security foundation: PBKDF2-HMAC-SHA256 credential hashing, Android Keystore AES-256-GCM sessions, and Firebase-ready boundaries."
                        )

                        HimiloSectionHeader(
                            eyebrow = "Principles",
                            title = "Company Values"
                        )

                        uiState.company.values.forEach { value ->
                            PillarCard(
                                icon = Icons.Filled.Verified,
                                title = value.title,
                                description = value.description
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = resolvedNavigator.onVisionMission,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Vision & Mission")
                            }
                            OutlinedButton(
                                onClick = resolvedNavigator.onFounder,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Founder Page")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = resolvedNavigator.onServices,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Services & Divisions")
                            }
                            OutlinedButton(
                                onClick = resolvedNavigator.onProducts,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Our Products")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = onNavigateToGames,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("about_explore_games_button")
                            ) {
                                Text("Explore Our Games")
                            }
                            OutlinedButton(
                                onClick = onNavigateToContact,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("about_contact_button")
                            ) {
                                Text("Contact Us")
                            }
                        }

                        HimiloCorporateFooter(
                            onNavigateHome = onNavigateToHome,
                            onNavigateAbout = {},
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
private fun StatementCard(
    icon: ImageVector,
    label: String,
    body: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PillarCard(
    icon: ImageVector,
    title: String,
    description: String
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
