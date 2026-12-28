package com.shinobi.launcher.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.BuildConfig
import com.shinobi.launcher.R
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.core.update.UpdateParsers
import com.shinobi.launcher.core.update.UpdateReleaseInfo
import com.shinobi.launcher.core.update.UpdateStatus
import com.shinobi.launcher.core.update.UpdateUiState
import com.shinobi.launcher.ui.designsystem.ShinobiPrimaryButton
import com.shinobi.launcher.ui.designsystem.ShinobiSecondaryButton
import com.shinobi.launcher.ui.designsystem.ShinobiTokens
import java.text.DateFormat
import java.util.Date

/**
 * Dedicated Updates sub-page inside the redesigned Settings Hub.
 *
 * Displays exact installed version (`BuildConfig.VERSION_NAME` / `VERSION_CODE`),
 * GitHub Releases check/download progress, SHA-256 verification state, unknown-app
 * install permission flow, and clear honest messaging about Android's installer rules.
 */
@Composable
fun UpdatesSettingsPage(
    settings: LauncherSettings,
    updateState: UpdateUiState,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onCheckForUpdates: () -> Unit,
    onDownloadUpdate: (UpdateReleaseInfo) -> Unit,
    onCancelDownload: () -> Unit,
    onInstallUpdate: (UpdateReleaseInfo, String) -> Unit,
    onOpenInstallPermission: () -> Unit,
    onResetUpdateState: () -> Unit
) {
    val status = updateState.status
    val lastCheckedText = updateState.lastCheckedEpochMs?.let { epoch ->
        "Last checked ${DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(epoch))}"
    } ?: "Not checked yet this session"

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Installed version card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(ShinobiTokens.RadiusLarge),
            color = ShinobiTokens.SurfaceCard,
            border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_ui_cloud_download),
                        contentDescription = null,
                        tint = ShinobiTokens.MutedGold,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Shinobi Launcher ${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = ShinobiTokens.TextPrimary
                        )
                        Text(
                            text = "Build ${BuildConfig.VERSION_CODE} · $lastCheckedText",
                            style = MaterialTheme.typography.labelSmall,
                            color = ShinobiTokens.TextMuted
                        )
                    }
                }

                when (status) {
                    is UpdateStatus.Idle -> {
                        ShinobiPrimaryButton(
                            label = "Check for Updates",
                            onClick = onCheckForUpdates,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is UpdateStatus.NotConfigured -> {
                        StatusNoteBox(
                            title = "Update feed not configured",
                            message = status.message,
                            accent = ShinobiTokens.MutedGold
                        )
                        ShinobiSecondaryButton(
                            label = "Check Again",
                            onClick = onCheckForUpdates,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is UpdateStatus.Checking -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                color = ShinobiTokens.ChakraOrange,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "   Checking GitHub Releases...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ShinobiTokens.TextPrimary
                            )
                        }
                    }

                    is UpdateStatus.UpToDate -> {
                        StatusNoteBox(
                            title = "You are up to date",
                            message = "Shinobi Launcher ${status.currentVersionName} (build ${status.currentVersionCode}) is the latest published release.",
                            accent = ShinobiTokens.StatusSuccess
                        )
                        ShinobiSecondaryButton(
                            label = "Check Again",
                            onClick = onCheckForUpdates,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is UpdateStatus.UpdateAvailable -> {
                        ReleaseSummaryBlock(release = status.release)
                        ShinobiPrimaryButton(
                            label = "Download Update (${UpdateParsers.formatBytes(status.release.apkSizeBytes)})",
                            onClick = { onDownloadUpdate(status.release) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is UpdateStatus.Downloading -> {
                        ReleaseSummaryBlock(release = status.release)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            LinearProgressIndicator(
                                progress = { status.progressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = ShinobiTokens.ChakraOrange,
                                trackColor = ShinobiTokens.BgCharcoal
                            )
                            Text(
                                text = "${status.progressPercent}% · ${UpdateParsers.formatBytes(status.downloadedBytes)} / ${UpdateParsers.formatBytes(status.totalBytes)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ShinobiTokens.TextSecondary
                            )
                        }
                        ShinobiSecondaryButton(
                            label = "Cancel Download",
                            onClick = onCancelDownload,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is UpdateStatus.Verifying -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                color = ShinobiTokens.MutedGold,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "   Verifying SHA-256 & signing key...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ShinobiTokens.TextPrimary
                            )
                        }
                    }

                    is UpdateStatus.PermissionRequired -> {
                        StatusNoteBox(
                            title = "Install permission needed",
                            message = status.message,
                            accent = ShinobiTokens.MutedGold
                        )
                        ShinobiPrimaryButton(
                            label = "Allow Unknown App Installs",
                            onClick = onOpenInstallPermission,
                            modifier = Modifier.fillMaxWidth()
                        )
                        ShinobiSecondaryButton(
                            label = "Try Install Again",
                            onClick = { onInstallUpdate(status.release, status.apkPath) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is UpdateStatus.ReadyToInstall -> {
                        ReleaseSummaryBlock(release = status.release)
                        StatusNoteBox(
                            title = "Verified & ready to install",
                            message = "SHA-256 checksum and signing key verified. Android will show its confirmation prompt — silent background installs are not permitted on Android. Your launcher data and settings will be preserved.",
                            accent = ShinobiTokens.StatusSuccess
                        )
                        ShinobiPrimaryButton(
                            label = "Install Update",
                            onClick = { onInstallUpdate(status.release, status.apkPath) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is UpdateStatus.Error -> {
                        StatusNoteBox(
                            title = status.title,
                            message = status.message,
                            accent = ShinobiTokens.StatusError
                        )
                        if (status.canRetry) {
                            ShinobiPrimaryButton(
                                label = "Retry",
                                onClick = onCheckForUpdates,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            ShinobiSecondaryButton(
                                label = "Dismiss",
                                onClick = onResetUpdateState,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // Update preferences card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(ShinobiTokens.RadiusLarge),
            color = ShinobiTokens.SurfaceCard,
            border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Update Preferences",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ShinobiTokens.TextPrimary
                )
                UpdateSwitchRow(
                    title = "Auto-check for updates",
                    subtitle = "Look for new production-signed releases on launch",
                    checked = settings.autoCheckUpdates,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(autoCheckUpdates = c) } }
                )
                HorizontalDivider(color = ShinobiTokens.BorderHairline)
                UpdateSwitchRow(
                    title = "Download over Wi-Fi only",
                    subtitle = "Avoid mobile data charges when fetching APK updates",
                    checked = settings.wifiOnlyDownloads,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(wifiOnlyDownloads = c) } }
                )
                HorizontalDivider(color = ShinobiTokens.BorderHairline)
                UpdateSwitchRow(
                    title = "Notify on new theme packs",
                    subtitle = "Preference stored locally for future pack announcements",
                    checked = settings.notifyNewPacks,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(notifyNewPacks = c) } }
                )
            }
        }

        // Transparent signing & Android install rules card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(ShinobiTokens.RadiusLarge),
            color = ShinobiTokens.SurfaceCard,
            border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Integrity & Upgrade Safety",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ShinobiTokens.TextPrimary
                )
                Text(
                    text = "Every update is downloaded over HTTPS from GitHub Releases, checked against its published SHA-256 checksum, and verified to match this app's package name and signing key before opening Android's installer. Debug or unsigned test builds cannot upgrade a production-signed app in place.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ShinobiTokens.TextSecondary
                )
                Text(
                    text = if (updateState.configuredRepo.isNotBlank()) {
                        "Feed repository: ${updateState.configuredRepo}"
                    } else {
                        "Feed repository: Not configured in this build"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = ShinobiTokens.TextMuted
                )
            }
        }
    }
}

@Composable
private fun ReleaseSummaryBlock(release: UpdateReleaseInfo) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ShinobiTokens.BgCharcoal)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "Version ${release.versionName}${if (release.versionCode > 0) " (build ${release.versionCode})" else ""}",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = ShinobiTokens.MutedGold
        )
        Text(
            text = buildString {
                if (release.apkSizeBytes > 0L) {
                    append(UpdateParsers.formatBytes(release.apkSizeBytes))
                    append(" · ")
                }
                append(if (release.sha256 != null) "SHA-256 published" else "No checksum")
            },
            style = MaterialTheme.typography.labelSmall,
            color = ShinobiTokens.TextMuted
        )
        if (release.releaseNotes.isNotBlank()) {
            Text(
                text = release.releaseNotes.take(400),
                style = MaterialTheme.typography.bodySmall,
                color = ShinobiTokens.TextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun StatusNoteBox(
    title: String,
    message: String,
    accent: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.42f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = accent
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = ShinobiTokens.TextSecondary
            )
        }
    }
}

@Composable
private fun UpdateSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                color = ShinobiTokens.TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = ShinobiTokens.TextMuted
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ShinobiTokens.TextPrimary,
                checkedTrackColor = ShinobiTokens.ChakraOrange,
                uncheckedThumbColor = ShinobiTokens.TextSecondary,
                uncheckedTrackColor = ShinobiTokens.BgCharcoal
            )
        )
    }
}
