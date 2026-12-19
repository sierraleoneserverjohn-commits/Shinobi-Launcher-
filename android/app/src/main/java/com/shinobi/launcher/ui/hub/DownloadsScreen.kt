package com.shinobi.launcher.ui.hub

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.core.model.DownloadRecord
import com.shinobi.launcher.core.model.DownloadStatus
import com.shinobi.launcher.ui.designsystem.ShinobiSecondaryButton
import com.shinobi.launcher.ui.designsystem.ShinobiSectionHeader
import com.shinobi.launcher.ui.designsystem.ShinobiTokens
import com.shinobi.launcher.ui.state.LauncherUiState

/**
 * Screen 3: Downloads
 * Strictly honest download manager. Never fabricates fake progress bars or
 * simulated completed remote downloads. Naruto Sage Mode is listed honestly
 * as built-in with the Version 1 APK.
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
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Downloads",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = ShinobiTokens.TextPrimary
                )
                Text(
                    text = "Manage installed and downloadable Shinobi Theme Packs",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ShinobiTokens.TextMuted
                )
            }
        }

        // Active Downloads section
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ShinobiSectionHeader(title = "Active Downloads")
                if (activeDownloads.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(ShinobiTokens.RadiusLarge),
                        color = ShinobiTokens.SurfaceCard,
                        border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "No active downloads",
                                style = MaterialTheme.typography.titleMedium,
                                color = ShinobiTokens.TextPrimary
                            )
                            Text(
                                text = "When future remote theme packs are hosted, live transfer progress, pause, and cancel controls will appear here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ShinobiTokens.TextMuted
                            )
                        }
                    }
                } else {
                    activeDownloads.forEach { item ->
                        DownloadProgressCard(
                            record = item,
                            onCancel = { onCancelDownload(item.themeId) }
                        )
                    }
                }
            }
        }

        // Failed Downloads section (only shown when real failures exist)
        if (failedDownloads.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ShinobiSectionHeader(title = "Failed")
                    failedDownloads.forEach { record ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(ShinobiTokens.RadiusLarge),
                            color = ShinobiTokens.SurfaceCard,
                            border = BorderStroke(1.dp, ShinobiTokens.StatusError.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = record.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ShinobiTokens.TextPrimary
                                )
                                Text(
                                    text = record.errorMessage ?: "Download interrupted.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ShinobiTokens.StatusError
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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

        // Built-in / Completed section
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ShinobiSectionHeader(title = "Installed Packages")
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(ShinobiTokens.RadiusLarge),
                    color = ShinobiTokens.SurfaceCard,
                    border = BorderStroke(1.dp, ShinobiTokens.BorderStrong)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${activePack.characterName} — ${activePack.transformationName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ShinobiTokens.TextPrimary
                                )
                                Text(
                                    text = "Built into Version 1 APK · Pack ID: ${activePack.themeId}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ShinobiTokens.TextMuted
                                )
                            }
                            Text(
                                text = "Built-in",
                                style = MaterialTheme.typography.labelMedium,
                                color = ShinobiTokens.StatusSuccess
                            )
                        }
                        Text(
                            text = if (uiState.hasRealHomeWallpaper) {
                                "Licensed wallpaper artwork detected inside assets/."
                            } else {
                                "Using placeholder backdrop until licensed artwork is placed per ASSET_MANIFEST.md."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = ShinobiTokens.TextSecondary
                        )
                        ShinobiSecondaryButton(
                            label = "Open Theme Details",
                            onClick = onOpenInstalledTheme,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadProgressCard(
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
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = record.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = ShinobiTokens.TextPrimary
                )
                Text(
                    text = if (record.status == DownloadStatus.QUEUED) "Queued" else record.sizeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = ShinobiTokens.MutedGold
                )
            }
            LinearProgressIndicator(
                progress = { record.progressFraction.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = ShinobiTokens.ChakraOrange,
                trackColor = ShinobiTokens.BgObsidian
            )
            ShinobiSecondaryButton(
                label = "Cancel",
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
