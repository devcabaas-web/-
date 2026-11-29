package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.NewsArticle
import com.example.ui.components.CorporateNavigator
import com.example.ui.components.HimiloNavTab
import com.example.ui.components.HimiloSectionHeader
import com.example.ui.components.HimiloStatusBadge
import com.example.ui.theme.AmberWarning
import com.example.ui.viewmodel.PlatformViewModel

@Composable
fun CareersScreen(
    viewModel: PlatformViewModel,
    onBack: () -> Unit,
    onSelectNavTab: (HimiloNavTab) -> Unit,
    navigator: CorporateNavigator
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val effectiveDark = uiState.darkModeOverride ?: isSystemInDarkTheme()

    HimiloCorporatePageFrame(
        title = "Careers",
        subtitle = "HIMILO GLOBAL · Future Talent Pipeline",
        testTag = "careers_screen",
        selectedTab = HimiloNavTab.HOME,
        showBack = true,
        onBack = onBack,
        isDarkTheme = effectiveDark,
        onToggleTheme = { viewModel.setDarkModeOverride(!effectiveDark) },
        onSelectNavTab = onSelectNavTab,
        navigator = navigator
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = "HIMILO GLOBAL is currently founder-led in pre-production and is not advertising active paid openings yet. Below are the planned future division tracks.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        HimiloSectionHeader(eyebrow = "Planned Tracks", title = "Division Career Paths")
        uiState.careers.forEach { track ->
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
                            Icon(Icons.Filled.WorkOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(track.division, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        HimiloStatusBadge(track.statusLabel, AmberWarning)
                    }
                    Text(track.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(track.location, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(track.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        OutlinedButton(
            onClick = navigator.onContact,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Send General Introduction via Contact")
        }
    }
}

@Composable
fun FaqScreen(
    viewModel: PlatformViewModel,
    onBack: () -> Unit,
    onSelectNavTab: (HimiloNavTab) -> Unit,
    navigator: CorporateNavigator
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val effectiveDark = uiState.darkModeOverride ?: isSystemInDarkTheme()
    val categories = remember(uiState.faqs) { listOf("All") + uiState.faqs.map { it.category }.distinct() }
    var selectedCategory by remember { mutableStateOf("All") }
    var expandedId by remember { mutableStateOf<String?>(null) }

    val filteredFaqs = remember(uiState.faqs, selectedCategory) {
        if (selectedCategory == "All") uiState.faqs else uiState.faqs.filter { it.category == selectedCategory }
    }

    HimiloCorporatePageFrame(
        title = "FAQ",
        subtitle = "Frequently Asked Questions (CMS Managed)",
        testTag = "faq_screen",
        selectedTab = HimiloNavTab.HOME,
        showBack = true,
        onBack = onBack,
        isDarkTheme = effectiveDark,
        onToggleTheme = { viewModel.setDarkModeOverride(!effectiveDark) },
        onSelectNavTab = onSelectNavTab,
        navigator = navigator
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) }
                )
            }
        }

        filteredFaqs.forEach { faq ->
            val isExpanded = expandedId == faq.id
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedId = if (isExpanded) null else faq.id }
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text(faq.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(faq.question, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                        Icon(
                            imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = if (isExpanded) "Collapse" else "Expand"
                        )
                    }
                    AnimatedVisibility(visible = isExpanded) {
                        Text(
                            text = faq.answer,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LegalDocumentScreen(
    slug: String,
    fallbackTitle: String,
    viewModel: PlatformViewModel,
    onBack: () -> Unit,
    onSelectNavTab: (HimiloNavTab) -> Unit,
    navigator: CorporateNavigator
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val effectiveDark = uiState.darkModeOverride ?: isSystemInDarkTheme()
    val cmsPage = uiState.cmsPages.firstOrNull { it.slug == slug }

    HimiloCorporatePageFrame(
        title = cmsPage?.title ?: fallbackTitle,
        subtitle = cmsPage?.subtitle ?: "HIMILO GLOBAL · Governance",
        testTag = "legal_screen_$slug",
        selectedTab = HimiloNavTab.HOME,
        showBack = true,
        onBack = onBack,
        isDarkTheme = effectiveDark,
        onToggleTheme = { viewModel.setDarkModeOverride(!effectiveDark) },
        onSelectNavTab = onSelectNavTab,
        navigator = navigator
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Gavel, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(cmsPage?.title ?: fallbackTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                }
                if (cmsPage != null) {
                    Text(
                        text = "Last updated by: ${cmsPage.updatedBy}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = cmsPage.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "CMS document record loading from local database.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevBlogScreen(
    viewModel: PlatformViewModel,
    onBack: () -> Unit,
    onSelectNavTab: (HimiloNavTab) -> Unit,
    navigator: CorporateNavigator
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val effectiveDark = uiState.darkModeOverride ?: isSystemInDarkTheme()
    var selectedPost by remember { mutableStateOf<NewsArticle?>(null) }

    selectedPost?.let { post ->
        ModalBottomSheet(
            onDismissRequest = { selectedPost = null },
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
                HimiloStatusBadge(post.statusBadge, MaterialTheme.colorScheme.primary)
                Text(post.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("By ${post.author} · ${post.publishedDateLabel}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                post.bodyParagraphs.forEach { para ->
                    Text(para, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedButton(
                    onClick = { selectedPost = null },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Close Engineering Note")
                }
            }
        }
    }

    HimiloCorporatePageFrame(
        title = "Development Blog",
        subtitle = "HIMILO GLOBAL · Updates & Engineering Notes",
        testTag = "dev_blog_screen",
        selectedTab = HimiloNavTab.NEWS,
        showBack = true,
        onBack = onBack,
        isDarkTheme = effectiveDark,
        onToggleTheme = { viewModel.setDarkModeOverride(!effectiveDark) },
        onSelectNavTab = onSelectNavTab,
        navigator = navigator
    ) {
        HimiloSectionHeader(eyebrow = "Engineering Log", title = "Updates & Development Blog (${uiState.devBlogEntries.size})")
        uiState.devBlogEntries.forEach { post ->
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth().clickable { selectedPost = post }
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.Code, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(post.publishedDateLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        HimiloStatusBadge(post.statusBadge, AmberWarning)
                    }
                    Text(post.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(post.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(post.author, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Read note", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}
