package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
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
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.Emerald500
import com.example.ui.viewmodel.PlatformViewModel

@Composable
fun HimiloCorporatePageFrame(
    title: String,
    subtitle: String,
    testTag: String,
    selectedTab: HimiloNavTab?,
    showBack: Boolean,
    onBack: () -> Unit,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onSelectNavTab: (HimiloNavTab) -> Unit,
    navigator: CorporateNavigator,
    content: @Composable ColumnScope.() -> Unit
) {
    var showDirectory by remember { mutableStateOf(false) }

    if (showDirectory) {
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
                HimiloTopBar(
                    title = title,
                    subtitle = subtitle,
                    showBack = showBack,
                    onBack = onBack,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme,
                    onOpenDirectory = { showDirectory = true }
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    HimiloPlatformBottomNav(
                        selectedTab = selectedTab,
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
                    .testTag(testTag)
            ) {
                if (isWideScreen) {
                    HimiloPlatformNavRail(
                        selectedTab = selectedTab,
                        onSelectTab = onSelectNavTab
                    )
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 920.dp)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        content()
                        HimiloCorporateFooter(
                            onNavigateHome = navigator.onHome,
                            onNavigateAbout = navigator.onAbout,
                            onNavigateGames = navigator.onGames,
                            onNavigateRoleplay = navigator.onRoleplay,
                            onNavigateNews = navigator.onNews,
                            onNavigateCommunity = navigator.onCommunity,
                            onNavigateContact = navigator.onContact,
                            onNavigateVisionMission = navigator.onVisionMission,
                            onNavigateFounder = navigator.onFounder,
                            onNavigateServices = navigator.onServices,
                            onNavigateProducts = navigator.onProducts,
                            onNavigateDevBlog = navigator.onDevBlog,
                            onNavigateCareers = navigator.onCareers,
                            onNavigateFaq = navigator.onFaq,
                            onNavigatePrivacy = navigator.onPrivacy,
                            onNavigateTerms = navigator.onTerms
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun VisionMissionScreen(
    viewModel: PlatformViewModel,
    onBack: () -> Unit,
    onSelectNavTab: (HimiloNavTab) -> Unit,
    navigator: CorporateNavigator
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val effectiveDark = uiState.darkModeOverride ?: isSystemInDarkTheme()

    HimiloCorporatePageFrame(
        title = "Vision & Mission",
        subtitle = "HIMILO GLOBAL · Strategic Direction",
        testTag = "vision_mission_screen",
        selectedTab = HimiloNavTab.HOME,
        showBack = true,
        onBack = onBack,
        isDarkTheme = effectiveDark,
        onToggleTheme = { viewModel.setDarkModeOverride(!effectiveDark) },
        onSelectNavTab = onSelectNavTab,
        navigator = navigator
    ) {
        CorporateStatementCard(
            icon = Icons.Filled.Lightbulb,
            eyebrow = "OUR VISION",
            title = "Global Interactive & Software Craft",
            body = uiState.company.visionStatement
        )
        CorporateStatementCard(
            icon = Icons.Filled.Flag,
            eyebrow = "OUR MISSION",
            title = "Discipline, Security & Transparency",
            body = uiState.company.missionStatement
        )

        HimiloSectionHeader(eyebrow = "Core Principles", title = "Company Values")
        uiState.company.values.forEach { value ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(value.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        value.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun FounderScreen(
    viewModel: PlatformViewModel,
    onBack: () -> Unit,
    onSelectNavTab: (HimiloNavTab) -> Unit,
    navigator: CorporateNavigator
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val effectiveDark = uiState.darkModeOverride ?: isSystemInDarkTheme()

    HimiloCorporatePageFrame(
        title = "Founder",
        subtitle = "DEVCABAAS · HIMILO GLOBAL",
        testTag = "founder_screen",
        selectedTab = HimiloNavTab.HOME,
        showBack = true,
        onBack = onBack,
        isDarkTheme = effectiveDark,
        onToggleTheme = { viewModel.setDarkModeOverride(!effectiveDark) },
        onSelectNavTab = onSelectNavTab,
        navigator = navigator
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Emerald500),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    Column {
                        HimiloStatusBadge("FOUNDER & CREATIVE DIRECTOR", MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(uiState.company.founderName, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    }
                }
                Text(
                    text = "DEVCABAAS founded HIMILO GLOBAL to unite modern software engineering with ambitious 3D open-world gaming concepts—starting with HIMILO ROLEPLAY and the MRCABAAS cryptographic identity vault.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        CorporateStatementCard(
            icon = Icons.Filled.SportsEsports,
            eyebrow = "CREATIVE DIRECTION",
            title = "Leading HIMILO ROLEPLAY",
            body = "Directing the Mogadishu-inspired 2026–2030 Unreal Engine 5 open-world roleplay vision, prioritizing grounded mechanics across vehicles, jobs, properties, and civic economy."
        )
        CorporateStatementCard(
            icon = Icons.Filled.Shield,
            eyebrow = "ENGINEERING STANDARDS",
            title = "Honest Architecture Before Scale",
            body = "Committed to transparent development milestones—shipping verifiable native code, non-simulated security foundations, and zero fabricated claims."
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = navigator.onRoleplay,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text("Explore HIMILO ROLEPLAY")
            }
            OutlinedButton(
                onClick = navigator.onContact,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text("Contact Studio")
            }
        }
    }
}

@Composable
fun ServicesDivisionsScreen(
    viewModel: PlatformViewModel,
    onBack: () -> Unit,
    onSelectNavTab: (HimiloNavTab) -> Unit,
    navigator: CorporateNavigator
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val effectiveDark = uiState.darkModeOverride ?: isSystemInDarkTheme()

    HimiloCorporatePageFrame(
        title = "Services & Divisions",
        subtitle = "HIMILO GLOBAL · Capabilities & Ecosystem",
        testTag = "services_divisions_screen",
        selectedTab = HimiloNavTab.HOME,
        showBack = true,
        onBack = onBack,
        isDarkTheme = effectiveDark,
        onToggleTheme = { viewModel.setDarkModeOverride(!effectiveDark) },
        onSelectNavTab = onSelectNavTab,
        navigator = navigator
    ) {
        HimiloSectionHeader(eyebrow = "Our Services", title = "Engineering & Studio Capabilities")
        uiState.services.forEach { service ->
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Build, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(service.divisionName, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        HimiloStatusBadge(
                            text = service.availabilityLabel,
                            accentColor = if (service.availabilityLabel.contains("CORE")) MaterialTheme.colorScheme.primary else AmberWarning
                        )
                    }
                    Text(service.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(service.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        HimiloSectionHeader(
            eyebrow = "Company Structure",
            title = "Future HIMILO GLOBAL Divisions"
        )
        Text(
            text = "Structured roadmap for specialized business units as engineering and cloud infrastructure scale. Planned divisions are clearly labeled and not claimed as active commercial branches.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        uiState.company.divisions.forEach { division ->
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Apartment, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(division.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        HimiloStatusBadge(
                            text = division.statusLabel,
                            accentColor = if (division.statusLabel.contains("ACTIVE")) MaterialTheme.colorScheme.primary else AmberWarning
                        )
                    }
                    Text(division.tagline, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(division.focusSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductsScreen(
    viewModel: PlatformViewModel,
    onBack: () -> Unit,
    onSelectNavTab: (HimiloNavTab) -> Unit,
    navigator: CorporateNavigator
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val effectiveDark = uiState.darkModeOverride ?: isSystemInDarkTheme()

    HimiloCorporatePageFrame(
        title = "Our Products",
        subtitle = "HIMILO GLOBAL · Software & Interactive Projects",
        testTag = "products_screen",
        selectedTab = HimiloNavTab.HOME,
        showBack = true,
        onBack = onBack,
        isDarkTheme = effectiveDark,
        onToggleTheme = { viewModel.setDarkModeOverride(!effectiveDark) },
        onSelectNavTab = onSelectNavTab,
        navigator = navigator
    ) {
        Text(
            text = "Only verified software architecture built in this platform and our official upcoming pre-production game are listed—never fabricated commercial releases.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        uiState.products.forEach { product ->
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Layers, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(product.division, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        HimiloStatusBadge(
                            text = product.statusLabel,
                            accentColor = if (product.statusLabel.contains("ACTIVE")) MaterialTheme.colorScheme.primary else AmberWarning
                        )
                    }
                    Text(product.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(product.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        product.capabilities.forEach { cap ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                    Text(cap, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CorporateStatementCard(
    icon: ImageVector,
    eyebrow: String,
    title: String,
    body: String
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(eyebrow, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
