package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.Emerald400
import com.example.ui.theme.ObsidianBlack

enum class HimiloNavTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME(R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    GAMES(R.string.nav_games, Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "nav_games"),
    NEWS(R.string.nav_news, Icons.Filled.Newspaper, Icons.Outlined.Newspaper, "nav_news"),
    COMMUNITY(R.string.nav_community, Icons.Filled.Forum, Icons.Outlined.Forum, "nav_community"),
    ACCOUNT(R.string.nav_account, Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle, "nav_account")
}

data class CorporateNavigator(
    val onHome: () -> Unit = {},
    val onAbout: () -> Unit = {},
    val onVisionMission: () -> Unit = {},
    val onFounder: () -> Unit = {},
    val onServices: () -> Unit = {},
    val onProducts: () -> Unit = {},
    val onGames: () -> Unit = {},
    val onRoleplay: () -> Unit = {},
    val onNews: () -> Unit = {},
    val onDevBlog: () -> Unit = {},
    val onCommunity: () -> Unit = {},
    val onCareers: () -> Unit = {},
    val onContact: () -> Unit = {},
    val onFaq: () -> Unit = {},
    val onPrivacy: () -> Unit = {},
    val onTerms: () -> Unit = {},
    val onAccount: () -> Unit = {},
    val onAdmin: (() -> Unit)? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HimiloTopBar(
    title: String,
    subtitle: String? = null,
    showBack: Boolean = false,
    onBack: (() -> Unit)? = null,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenDirectory: (() -> Unit)? = null,
    extraAction: (@Composable () -> Unit)? = null
) {
    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!showBack) {
                    MrcabaasCrestBadge(size = 34.dp)
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        },
        navigationIcon = {
            if (showBack && onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("top_bar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back)
                    )
                }
            }
        },
        actions = {
            extraAction?.invoke()
            if (onOpenDirectory != null) {
                IconButton(
                    onClick = onOpenDirectory,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("corporate_directory_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Apps,
                        contentDescription = "Open HIMILO GLOBAL site directory"
                    )
                }
            }
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("theme_toggle_button")
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = "Toggle light or dark theme"
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CorporateDirectorySheet(
    navigator: CorporateNavigator,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MrcabaasCrestBadge(size = 36.dp)
                Column {
                    Text("HIMILO GLOBAL Directory", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "All 16 Corporate Platform Sections & Portals",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            DirectoryGroup("Company & Governance") {
                DirectoryChip("Home") { onDismiss(); navigator.onHome() }
                DirectoryChip("About HIMILO GLOBAL") { onDismiss(); navigator.onAbout() }
                DirectoryChip("Vision & Mission") { onDismiss(); navigator.onVisionMission() }
                DirectoryChip("Founder (DEVCABAAS)") { onDismiss(); navigator.onFounder() }
                DirectoryChip("Services & Divisions") { onDismiss(); navigator.onServices() }
                DirectoryChip("Our Products") { onDismiss(); navigator.onProducts() }
                DirectoryChip("Careers") { onDismiss(); navigator.onCareers() }
            }

            DirectoryGroup("Gaming & Media") {
                DirectoryChip("Our Games Library") { onDismiss(); navigator.onGames() }
                DirectoryChip("HIMILO ROLEPLAY") { onDismiss(); navigator.onRoleplay() }
                DirectoryChip("News & Announcements") { onDismiss(); navigator.onNews() }
                DirectoryChip("Development Blog") { onDismiss(); navigator.onDevBlog() }
                DirectoryChip("Community") { onDismiss(); navigator.onCommunity() }
            }

            DirectoryGroup("Support, Account & Legal") {
                DirectoryChip("HIMILO ID / Dashboard") { onDismiss(); navigator.onAccount() }
                if (navigator.onAdmin != null) {
                    DirectoryChip("Admin Control Center") { onDismiss(); navigator.onAdmin.invoke() }
                }
                DirectoryChip("Contact & Support") { onDismiss(); navigator.onContact() }
                DirectoryChip("FAQ") { onDismiss(); navigator.onFaq() }
                DirectoryChip("Privacy Policy") { onDismiss(); navigator.onPrivacy() }
                DirectoryChip("Terms of Service") { onDismiss(); navigator.onTerms() }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DirectoryGroup(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun DirectoryChip(label: String, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
        )
    }
}

@Composable
fun HimiloPlatformBottomNav(
    selectedTab: HimiloNavTab?,
    onSelectTab: (HimiloNavTab) -> Unit
) {
    NavigationBar(
        windowInsets = WindowInsets.navigationBars,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        HimiloNavTab.entries.forEach { tab ->
            val selected = selectedTab == tab
            val label = stringResource(tab.labelRes)
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text = label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier.testTag(tab.testTag)
            )
        }
    }
}

@Composable
fun HimiloPlatformNavRail(
    selectedTab: HimiloNavTab?,
    onSelectTab: (HimiloNavTab) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxHeight()
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        HimiloNavTab.entries.forEach { tab ->
            val selected = selectedTab == tab
            val label = stringResource(tab.labelRes)
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text = label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier.testTag("${tab.testTag}_rail")
            )
        }
    }
}

@Composable
fun HimiloStatusBadge(
    text: String,
    accentColor: Color = Emerald400,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = accentColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = accentColor,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun HimiloSectionHeader(
    eyebrow: String,
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = eyebrow.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge
            )
        }
        if (!actionLabel.isNullOrBlank() && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HimiloCorporateFooter(
    onNavigateHome: () -> Unit,
    onNavigateAbout: () -> Unit,
    onNavigateGames: () -> Unit,
    onNavigateRoleplay: () -> Unit,
    onNavigateNews: () -> Unit,
    onNavigateCommunity: () -> Unit,
    onNavigateContact: () -> Unit,
    onNavigateVisionMission: (() -> Unit)? = null,
    onNavigateFounder: (() -> Unit)? = null,
    onNavigateServices: (() -> Unit)? = null,
    onNavigateProducts: (() -> Unit)? = null,
    onNavigateDevBlog: (() -> Unit)? = null,
    onNavigateCareers: (() -> Unit)? = null,
    onNavigateFaq: (() -> Unit)? = null,
    onNavigatePrivacy: (() -> Unit)? = null,
    onNavigateTerms: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("himilo_corporate_footer"),
        shape = RoundedCornerShape(22.dp),
        color = ObsidianBlack,
        border = BorderStroke(1.dp, Emerald400.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MrcabaasCrestBadge(size = 36.dp)
                Column {
                    Text(
                        text = "HIMILO GLOBAL",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Founder: DEVCABAAS · Technology, Gaming & Software",
                        style = MaterialTheme.typography.labelSmall,
                        color = Emerald400
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FooterLinkChip("Home", onNavigateHome)
                FooterLinkChip("About Us", onNavigateAbout)
                onNavigateVisionMission?.let { FooterLinkChip("Vision & Mission", it) }
                onNavigateFounder?.let { FooterLinkChip("Founder", it) }
                onNavigateServices?.let { FooterLinkChip("Services & Divisions", it) }
                onNavigateProducts?.let { FooterLinkChip("Products", it) }
                FooterLinkChip("Our Games", onNavigateGames)
                FooterLinkChip("HIMILO ROLEPLAY", onNavigateRoleplay)
                FooterLinkChip("News", onNavigateNews)
                onNavigateDevBlog?.let { FooterLinkChip("Dev Blog", it) }
                FooterLinkChip("Community", onNavigateCommunity)
                onNavigateCareers?.let { FooterLinkChip("Careers", it) }
                FooterLinkChip("Contact & Support", onNavigateContact)
                onNavigateFaq?.let { FooterLinkChip("FAQ", it) }
                onNavigatePrivacy?.let { FooterLinkChip("Privacy Policy", it) }
                onNavigateTerms?.let { FooterLinkChip("Terms of Service", it) }
            }

            Text(
                text = "Upcoming flagship concept: HIMILO ROLEPLAY (Planning / Pre-production · Unreal Engine 5 · Android target · Mogadishu 2026–2030). Protected by the MRCABAAS cryptographic vault.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFA7B8AF)
            )
        }
    }
}

@Composable
private fun FooterLinkChip(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        modifier = Modifier.minimumInteractiveComponentSize()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}
