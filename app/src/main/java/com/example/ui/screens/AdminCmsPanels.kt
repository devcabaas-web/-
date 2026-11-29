package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.model.AnnouncementKind
import com.example.domain.model.GameStatus
import com.example.domain.model.NewsCategory
import com.example.domain.model.PublishStatus
import com.example.domain.model.UserProfile
import com.example.ui.components.BrandTextField
import com.example.ui.components.HimiloSectionHeader
import com.example.ui.components.HimiloStatusBadge
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.Emerald500
import com.example.ui.viewmodel.AdminUiState
import com.example.ui.viewmodel.AdminViewModel

@Composable
fun AdminGamesPanel(actor: UserProfile, uiState: AdminUiState, viewModel: AdminViewModel) {
    HimiloSectionHeader(eyebrow = "Gaming Platform", title = "Games Catalogue Management")
    if (!actor.role.canManageContentAndGames) {
        PermissionNoticeCard("Content Manager, Administrator, or Super Admin role is required to edit games.")
        return
    }
    uiState.games.forEach { game ->
        var tagline by remember(game.id, game.tagline) { mutableStateOf(game.tagline) }
        var downloadStatus by remember(game.id, game.downloadStatus) { mutableStateOf(game.downloadStatus) }
        var status by remember(game.id, game.status) { mutableStateOf(game.status) }
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(game.title, style = MaterialTheme.typography.titleMedium)
                    HimiloStatusBadge(game.status.filterLabel.uppercase(), accentColor = MaterialTheme.colorScheme.primary)
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GameStatus.entries.forEach { st ->
                        FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st.filterLabel) })
                    }
                }
                BrandTextField(
                    value = tagline,
                    onValueChange = { tagline = it },
                    label = "Tagline",
                    leadingIcon = Icons.Filled.SportsEsports,
                    testTag = "admin_game_tagline_${game.id}"
                )
                BrandTextField(
                    value = downloadStatus,
                    onValueChange = { downloadStatus = it },
                    label = "Download Center Status",
                    leadingIcon = Icons.Filled.Title,
                    testTag = "admin_game_download_${game.id}",
                    singleLine = false,
                    maxLines = 2
                )
                Button(
                    onClick = { viewModel.updateGame(game.copy(tagline = tagline, downloadStatus = downloadStatus, status = status)) },
                    enabled = !uiState.isBusy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Save ${game.title} Changes")
                }
            }
        }
    }
}

@Composable
fun AdminNewsCmsPanel(actor: UserProfile, uiState: AdminUiState, viewModel: AdminViewModel) {
    HimiloSectionHeader(eyebrow = "Editorial CMS", title = "News, Announcements & Dev Blog")
    if (!actor.role.canManageContentAndGames) {
        PermissionNoticeCard("Content Manager, Administrator, or Super Admin role is required for News CMS.")
        return
    }

    var title by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var selectedKind by remember { mutableStateOf(AnnouncementKind.NEWS) }
    var selectedCategory by remember { mutableStateOf(NewsCategory.STUDIO) }
    var publishImmediately by remember { mutableStateOf(true) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Create Announcement or Dev Blog Entry", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AnnouncementKind.entries.forEach { kind ->
                    FilterChip(selected = selectedKind == kind, onClick = { selectedKind = kind }, label = { Text(kind.label) })
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(NewsCategory.STUDIO, NewsCategory.HIMILO_ROLEPLAY, NewsCategory.ENGINEERING).forEach { cat ->
                    FilterChip(selected = selectedCategory == cat, onClick = { selectedCategory = cat }, label = { Text(cat.label) })
                }
            }
            BrandTextField(value = title, onValueChange = { title = it }, label = "Headline", leadingIcon = Icons.Filled.Title, testTag = "admin_news_title_input")
            BrandTextField(value = summary, onValueChange = { summary = it }, label = "Summary", leadingIcon = Icons.AutoMirrored.Filled.Article, testTag = "admin_news_summary_input", singleLine = false, maxLines = 2)
            BrandTextField(value = body, onValueChange = { body = it }, label = "Full Article Paragraphs", leadingIcon = Icons.AutoMirrored.Filled.Article, testTag = "admin_news_body_input", singleLine = false, maxLines = 4)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Publish Immediately", style = MaterialTheme.typography.titleSmall)
                Switch(checked = publishImmediately, onCheckedChange = { publishImmediately = it })
            }
            Button(
                onClick = {
                    viewModel.saveAnnouncement(
                        id = null,
                        title = title,
                        kind = selectedKind,
                        category = selectedCategory,
                        summary = summary,
                        bodyText = body,
                        publishStatus = if (publishImmediately) PublishStatus.PUBLISHED else PublishStatus.DRAFT
                    )
                    if (title.isNotBlank() && summary.isNotBlank()) {
                        title = ""
                        summary = ""
                        body = ""
                    }
                },
                enabled = !uiState.isBusy,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_save_news_button")
            ) {
                Text("Save CMS Entry")
            }
        }
    }

    uiState.announcements.forEach { item ->
        val isPublished = item.publishStatus == PublishStatus.PUBLISHED
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    HimiloStatusBadge(
                        text = "${item.kind.label.uppercase()} · ${item.publishStatus.label.uppercase()}",
                        accentColor = if (isPublished) Emerald500 else AmberWarning
                    )
                    Row {
                        TextButton(onClick = { viewModel.togglePublishAnnouncement(item.id, !isPublished) }) {
                            Text(if (isPublished) "Unpublish" else "Publish")
                        }
                        TextButton(onClick = { viewModel.deleteAnnouncement(item.id) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
                Text(item.title, style = MaterialTheme.typography.titleSmall)
                Text(item.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun AdminMediaPanel(actor: UserProfile, uiState: AdminUiState, viewModel: AdminViewModel) {
    HimiloSectionHeader(eyebrow = "Media Library", title = "Screenshots & Concept Artwork (${uiState.mediaAssets.size})")
    if (!actor.role.canManageContentAndGames) {
        PermissionNoticeCard("Content Manager, Administrator, or Super Admin role is required for Media Management.")
        return
    }
    var title by remember { mutableStateOf("") }
    var caption by remember { mutableStateOf("") }
    var pickedUri by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedUri = uri.toString()
        }
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Register Media Asset (Zero-Permission Photo Picker)", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(
                onClick = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                Text(if (pickedUri.isBlank()) "  Select Image via Android Photo Picker" else "  Selected: ${pickedUri.takeLast(28)}")
            }
            BrandTextField(value = title, onValueChange = { title = it }, label = "Media Title", leadingIcon = Icons.Filled.Title, testTag = "admin_media_title_input")
            BrandTextField(value = caption, onValueChange = { caption = it }, label = "Caption", leadingIcon = Icons.AutoMirrored.Filled.Article, testTag = "admin_media_caption_input")
            Button(
                onClick = {
                    viewModel.addMediaAsset(
                        title = title,
                        gameId = "himilo-roleplay",
                        mediaType = if (pickedUri.isBlank()) "Concept Artwork" else "Picked Image",
                        caption = caption,
                        sourceUri = pickedUri.ifBlank { "drawable://img_himilo_roleplay" }
                    )
                    if (title.isNotBlank()) {
                        title = ""
                        caption = ""
                        pickedUri = ""
                    }
                },
                enabled = !uiState.isBusy,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Add to Media Library")
            }
        }
    }

    uiState.mediaAssets.forEach { media ->
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${media.title} (${media.mediaType})", style = MaterialTheme.typography.titleSmall)
                    Text(media.caption, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(media.sourceUri, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                TextButton(onClick = { viewModel.deleteMediaAsset(media.id) }) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun AdminPagesAndFaqPanel(actor: UserProfile, uiState: AdminUiState, viewModel: AdminViewModel) {
    HimiloSectionHeader(eyebrow = "Website Content", title = "FAQs & Corporate Pages")
    if (!actor.role.canManageContentAndGames) {
        PermissionNoticeCard("Content Manager, Administrator, or Super Admin role is required to edit Website Content.")
        return
    }
    var faqQuestion by remember { mutableStateOf("") }
    var faqAnswer by remember { mutableStateOf("") }
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Add FAQ Entry", style = MaterialTheme.typography.titleMedium)
            BrandTextField(value = faqQuestion, onValueChange = { faqQuestion = it }, label = "Question", leadingIcon = Icons.AutoMirrored.Filled.HelpOutline, testTag = "admin_faq_question_input")
            BrandTextField(value = faqAnswer, onValueChange = { faqAnswer = it }, label = "Answer", leadingIcon = Icons.AutoMirrored.Filled.Article, testTag = "admin_faq_answer_input", singleLine = false, maxLines = 3)
            Button(
                onClick = {
                    viewModel.saveFaq(null, "General", faqQuestion, faqAnswer, true)
                    if (faqQuestion.isNotBlank() && faqAnswer.isNotBlank()) {
                        faqQuestion = ""
                        faqAnswer = ""
                    }
                },
                enabled = !uiState.isBusy,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Save FAQ Item")
            }
        }
    }

    uiState.faqs.forEach { faq ->
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(faq.question, style = MaterialTheme.typography.titleSmall)
                    Text(faq.answer, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = { viewModel.deleteFaq(faq.id) }) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete FAQ", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    uiState.cmsPages.forEach { page ->
        var subtitle by remember(page.slug, page.subtitle) { mutableStateOf(page.subtitle) }
        var body by remember(page.slug, page.body) { mutableStateOf(page.body) }
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Page: ${page.title} (/${page.slug})", style = MaterialTheme.typography.titleSmall)
                BrandTextField(value = subtitle, onValueChange = { subtitle = it }, label = "Subtitle", leadingIcon = Icons.Filled.Title, testTag = "admin_page_sub_${page.slug}")
                BrandTextField(value = body, onValueChange = { body = it }, label = "Content", leadingIcon = Icons.AutoMirrored.Filled.Article, testTag = "admin_page_body_${page.slug}", singleLine = false, maxLines = 4)
                OutlinedButton(
                    onClick = { viewModel.saveCmsPage(page.copy(subtitle = subtitle, body = body)) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Update ${page.title}")
                }
            }
        }
    }
}
