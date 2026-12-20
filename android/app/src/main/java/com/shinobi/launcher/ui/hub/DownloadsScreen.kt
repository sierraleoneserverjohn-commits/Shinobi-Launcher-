package com.shinobi.launcher.ui.hub

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.core.model.DownloadRecord
import com.shinobi.launcher.core.model.DownloadStatus
import com.shinobi.launcher.ui.designsystem.ShinobiArtworkContainer
import com.shinobi.launcher.ui.designsystem.ShinobiSecondaryButton
import com.shinobi.launcher.ui.designsystem.ShinobiSectionHeader
import com.shinobi.launcher.ui.designsystem.ShinobiTokens
import com.shinobi.launcher.ui.state.LauncherUiState

/**
 * Screen 3: Downloads — Compact, strictly honest download manager.
 * Never simulates fake progress bars or claims remote downloads completed.
 */
@Composable
fun DownloadsScreen(
    uiState: LauncherUiState,
    activeDownloads: List<DownloadRecord> = emptyList(),
    failedDownloads: List<DownloadRecord> = emptyList(),
    onRetryDownload: (String) -> Unit = {},
    onCancelDownload: (String) -> Unit = {},
    onOpenInstalledTheme: () -> Unit
) {
    val activePack = uiState.activeTheme

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ShinobiTokens.BgObsidian)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(
            horizontal = ShinobiTokens.ScreenHorizontalPadding,
            vertical = 14.dp
        ),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        item {
            Text(
                text = "Downloads",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = ShinobiTokens.TextPrimary
            )
        }

        // Active queue
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ShinobiSectionHeader(title = "Active")
                if (activeDownloads.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(ShinobiTokens.RadiusLarge),
                        color = ShinobiTokens.SurfaceCard,
                        border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ShinobiTokens.SurfaceElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CloudDownload,
                                    contentDescription = null,
                                    tint = ShinobiTokens.TextMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Queue empty",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                                    color = ShinobiTokens.TextPrimary
                                )
                                Text(
                                    text = "Active transfers appear here when downloading packs.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ShinobiTokens.TextMuted
                                )
                            }
                        }
                    }
                } else {
                    activeDownloads.forEach { item ->
                        CompactDownloadCard(
                            record = item,
                            onCancel = { onCancelDownload(item.themeId) }
                        )
                    }
                }
            }
        }

        // Failed queue (only shown for real failures)
        if (failedDownloads.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ShinobiSectionHeader(title = "Failed")
                    failedDownloads.forEach { record ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(ShinobiTokens.RadiusLarge),
                            color = ShinobiTokens.SurfaceCard,
                            border = BorderStroke(1.dp, ShinobiTokens.StatusError.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = record.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ShinobiTokens.TextPrimary
                                )
                                Text(
                                    text = record.errorMessage ?: "Transfer interrupted.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ShinobiTokens.StatusError
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ShinobiSecondaryButton(
                                        label = "Retry",
                                        onClick = { onRetryDownload(record.themeId) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    ShinobiSecondaryButton(
                                        label = "Cancel",
                                        onClick = { onCancelDownload(record.themeId) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Completed / Installed
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ShinobiSectionHeader(title = "Installed")
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(ShinobiTokens.RadiusLarge))
                        .clickable(onClick = onOpenInstalledTheme),
                    shape = RoundedCornerShape(ShinobiTokens.RadiusLarge),
                    color = ShinobiTokens.SurfaceCard,
                    border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ShinobiArtworkContainer(
                            assetPath = activePack.assets.themePreviewHeroAssetPath,
                            slotLabel = "V1",
                            dimensionsHint = "Sage",
                            contentDescription = activePack.editionTitle,
                            accentColor = activePack.palette.primaryAccent,
                            modifier = Modifier
                                .width(52.dp)
                                .height(68.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = activePack.characterName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = ShinobiTokens.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${activePack.transformationName} · Built-in",
                                style = MaterialTheme.typography.labelSmall,
                                color = ShinobiTokens.MutedGold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = ShinobiTokens.StatusSuccess,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Ready to apply",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ShinobiTokens.StatusSuccess
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Open details",
                            tint = ShinobiTokens.TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactDownloadCard(
    record: DownloadRecord,
    onCancel: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(ShinobiTokens.RadiusLarge),
        color = ShinobiTokens.SurfaceCard,
        border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = record.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = ShinobiTokens.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (record.status == DownloadStatus.QUEUED) "Queued" else record.sizeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = ShinobiTokens.MutedGold
                    )
                }
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.labelMedium,
                    color = ShinobiTokens.TextSecondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onCancel)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            LinearProgressIndicator(
                progress = { record.progressFraction.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = ShinobiTokens.ChakraOrange,
                trackColor = ShinobiTokens.BgObsidian
            )
        }
    }
}
