package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.model.GameStatus
import com.example.ui.components.CorporateNavigator
import com.example.ui.components.HimiloNavTab
import com.example.ui.components.HimiloSectionHeader
import com.example.ui.components.HimiloStatusBadge
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.Emerald400
import com.example.ui.viewmodel.PlatformViewModel

@Composable
fun GameDetailsScreen(
    gameId: String,
    viewModel: PlatformViewModel,
    onBack: () -> Unit,
    onSelectNavTab: (HimiloNavTab) -> Unit,
    navigator: CorporateNavigator
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val effectiveDark = uiState.darkModeOverride ?: isSystemInDarkTheme()
    val game = uiState.games.firstOrNull { it.id == gameId } ?: uiState.games.firstOrNull()
    val relatedMedia = uiState.mediaAssets.filter { it.gameId == game?.id }

    HimiloCorporatePageFrame(
        title = game?.title ?: "Game Details",
        subtitle = game?.status?.badgeText ?: "HIMILO GAMES",
        testTag = "game_details_screen",
        selectedTab = HimiloNavTab.GAMES,
        showBack = true,
        onBack = onBack,
        isDarkTheme = effectiveDark,
        onToggleTheme = { viewModel.setDarkModeOverride(!effectiveDark) },
        onSelectNavTab = onSelectNavTab,
        navigator = navigator
    ) {
        if (game == null) {
            Text("Game entry not found.", style = MaterialTheme.typography.bodyLarge)
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(
                        id = if (game.isFlagship) R.drawable.img_himilo_roleplay else R.drawable.img_himilo_hero
                    ),
                    contentDescription = game.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x44090B0A), Color(0xEE090B0A))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HimiloStatusBadge(
                        text = game.status.badgeText,
                        accentColor = if (game.status == GameStatus.RELEASED) Emerald400 else AmberWarning
                    )
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = game.tagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD1FAE5)
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Specifications & Overview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(game.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    SpecDetailLine(Icons.Filled.Memory, "Engine", game.engine)
                    SpecDetailLine(Icons.Filled.PhoneAndroid, "Platform", game.targetPlatforms)
                    SpecDetailLine(Icons.Filled.Public, "Setting", game.environmentInspiration)
                    SpecDetailLine(Icons.Filled.DeveloperBoard, "Category / Genre", "${game.category} · ${game.genre}")
                }
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.CloudDownload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Download Center & Requirements", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    HimiloStatusBadge(
                        text = if (game.status == GameStatus.RELEASED) "DOWNLOAD AVAILABLE" else "NO PLAYABLE DOWNLOAD YET",
                        accentColor = if (game.status == GameStatus.RELEASED) Emerald400 else AmberWarning
                    )
                    Text(game.downloadStatus, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(game.requirementsSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }

            HimiloSectionHeader(eyebrow = "Media Gallery", title = "Screenshots & Concept Media (${relatedMedia.size})")
            if (relatedMedia.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        text = game.mediaNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                relatedMedia.forEach { asset ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.PermMedia, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(asset.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(asset.mediaType, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                if (asset.caption.isNotBlank()) {
                                    Text(asset.caption, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            if (game.isFlagship) {
                Button(
                    onClick = navigator.onRoleplay,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Open Full HIMILO ROLEPLAY Showcase")
                }
            } else {
                OutlinedButton(
                    onClick = navigator.onDevBlog,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("View Development Blog Updates")
                }
            }
        }
    }
}

@Composable
private fun SpecDetailLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(2.dp))
        Text("$label:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
    }
}
