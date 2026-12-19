package com.shinobi.launcher.ui.settings

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.core.model.AnimationIntensity
import com.shinobi.launcher.core.model.ClockStyle
import com.shinobi.launcher.core.model.DrawerAppearance
import com.shinobi.launcher.core.model.IconSizeScale
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.core.model.PerformanceMode
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.ui.components.GlassSurface
import com.shinobi.launcher.ui.components.ThemeArtworkSlot
import com.shinobi.launcher.ui.state.LauncherUiState

/**
 * Fully functional customization settings screen backed by Jetpack DataStore.
 * Every control directly mutates real launcher state and persists across restarts.
 */
@Composable
fun SettingsScreen(
    uiState: LauncherUiState,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onRequestDefaultHome: () -> Unit,
    onOpenThemeGallery: () -> Unit,
    onRefreshCaches: () -> Unit,
    onBack: () -> Unit
) {
    val pack = LocalShinobiThemePack.current
    val palette = pack.palette
    val settings = uiState.settings
    val context = LocalContext.current

    val wallpaperPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onUpdateSettings { it.copy(customWallpaperUri = uri.toString()) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.backgroundDeep)
            .safeDrawingPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back to home",
                    tint = palette.textPrimary
                )
            }
            Text(
                text = "Launcher Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.textPrimary
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Current Theme & Wallpaper Preview
            SectionTitle("Active Shinobi Theme Pack")
            GlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ThemeArtworkSlot(
                            assetPath = pack.assets.homeWallpaperAssetPath,
                            slotTitle = "Wallpaper",
                            dimensionsHint = "720×1612",
                            contentDescription = "Current wallpaper preview",
                            modifier = Modifier
                                .fillMaxWidth(0.28f)
                                .aspectRatio(9f / 16f)
                                .clip(RoundedCornerShape(12.dp)),
                            showMissingLabel = false
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${pack.characterName} — ${pack.transformationName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Pack ID: ${pack.themeId}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textMuted
                            )
                            Text(
                                text = when {
                                    !settings.customWallpaperUri.isNullOrBlank() ->
                                        "Using custom wallpaper selected from device storage."
                                    uiState.hasRealHomeWallpaper ->
                                        "Bundled Sage Mode wallpaper asset loaded."
                                    else ->
                                        "Using placeholder backdrop. Pick a wallpaper below or supply licensed assets per ASSET_MANIFEST.md."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { wallpaperPicker.launch(arrayOf("image/*")) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, palette.borderHairline)
                        ) {
                            Text("Choose Wallpaper", color = palette.textPrimary)
                        }
                        if (!settings.customWallpaperUri.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = { onUpdateSettings { it.copy(customWallpaperUri = null) } },
                                modifier = Modifier.weight(0.9f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, palette.borderHairline)
                            ) {
                                Text("Reset", color = palette.secondaryAccent)
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onOpenThemeGallery,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, palette.borderHairline)
                        ) {
                            Text("Theme Gallery", color = palette.textPrimary)
                        }
                        if (!uiState.isDefaultHome) {
                            Button(
                                onClick = onRequestDefaultHome,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.primaryAccent,
                                    contentColor = palette.textPrimary
                                )
                            ) {
                                Text("Set Default")
                            }
                        }
                    }
                }
            }

            // 2. Clock Customization
            SectionTitle("Clock Appearance")
            GlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ClockStyle.entries.forEachIndexed { index, style ->
                        SelectableOptionRow(
                            title = style.displayName,
                            subtitle = style.description,
                            selected = settings.clockStyle == style,
                            onClick = { onUpdateSettings { it.copy(clockStyle = style) } }
                        )
                        if (index < ClockStyle.entries.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = palette.borderHairline
                            )
                        }
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = palette.borderHairline
                    )
                    SwitchOptionRow(
                        title = "Use 24-hour format",
                        subtitle = "Display hours as 00–23",
                        checked = settings.use24HourClock,
                        onCheckedChange = { checked ->
                            onUpdateSettings { it.copy(use24HourClock = checked) }
                        }
                    )
                }
            }

            // 3. Widget Visibility
            SectionTitle("Home Screen Widgets")
            GlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SwitchOptionRow(
                        title = "Show date",
                        subtitle = "Top-left day and date readout",
                        checked = settings.showDateWidget,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(showDateWidget = c) } }
                    )
                    SwitchOptionRow(
                        title = "Show weather slot",
                        subtitle = "Displays honest unlinked status until connected",
                        checked = settings.showWeatherWidget,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(showWeatherWidget = c) } }
                    )
                    SwitchOptionRow(
                        title = "Show battery percentage",
                        subtitle = "Live Android battery & charging state",
                        checked = settings.showBatteryWidget,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(showBatteryWidget = c) } }
                    )
                    SwitchOptionRow(
                        title = "Show music controls",
                        subtitle = "Play/pause/skip widget using Android media keys",
                        checked = settings.showMusicWidget,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(showMusicWidget = c) } }
                    )
                    SwitchOptionRow(
                        title = "Show character greeting",
                        subtitle = "Time-of-day Sage Mode line under the clock",
                        checked = settings.showGreeting,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(showGreeting = c) } }
                    )
                }
            }

            // 4. Icon Size
            SectionTitle("Icon Size")
            GlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconSizeScale.entries.forEach { size ->
                        val selected = settings.iconSizeScale == size
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onUpdateSettings { it.copy(iconSizeScale = size) } },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) palette.primaryAccent else palette.backgroundDeep,
                            border = BorderStroke(
                                1.dp,
                                if (selected) palette.secondaryAccent else palette.borderHairline
                            )
                        ) {
                            Text(
                                text = size.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textPrimary,
                                modifier = Modifier.padding(vertical = 12.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }

            // 5. App Drawer Settings
            SectionTitle("App Drawer")
            GlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Grid columns",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(3, 4, 5).forEach { cols ->
                            val selected = settings.drawerColumns == cols
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onUpdateSettings { it.copy(drawerColumns = cols) } },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) palette.primaryAccent else palette.backgroundDeep,
                                border = BorderStroke(1.dp, palette.borderHairline)
                            ) {
                                Text(
                                    text = "$cols columns",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.textPrimary,
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                    SwitchOptionRow(
                        title = "Show app labels",
                        subtitle = "Display application names below icons",
                        checked = settings.showDrawerLabels,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(showDrawerLabels = c) } }
                    )
                    SwitchOptionRow(
                        title = "Include system apps",
                        subtitle = "Show preinstalled launchable Android apps",
                        checked = settings.showSystemAppsInDrawer,
                        onCheckedChange = { c ->
                            onUpdateSettings { it.copy(showSystemAppsInDrawer = c) }
                        }
                    )
                    HorizontalDivider(color = palette.borderHairline)
                    Text(
                        text = "Drawer appearance",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DrawerAppearance.entries.forEach { style ->
                            val selected = settings.drawerAppearance == style
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        onUpdateSettings { it.copy(drawerAppearance = style) }
                                    },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) palette.primaryAccent else palette.backgroundDeep,
                                border = BorderStroke(1.dp, palette.borderHairline)
                            ) {
                                Text(
                                    text = style.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textPrimary,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // 6. Animation & Performance
            SectionTitle("Animation & Performance")
            GlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Ambient chakra particles",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AnimationIntensity.entries.forEach { level ->
                            val selected = settings.animationIntensity == level
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        onUpdateSettings { it.copy(animationIntensity = level) }
                                    },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) palette.primaryAccent else palette.backgroundDeep,
                                border = BorderStroke(1.dp, palette.borderHairline)
                            ) {
                                Text(
                                    text = level.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textPrimary,
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = palette.borderHairline)

                    PerformanceMode.entries.forEach { mode ->
                        SelectableOptionRow(
                            title = mode.displayName,
                            subtitle = if (mode == PerformanceMode.BATTERY_SAVER) {
                                "Disables particles and lowers glass transparency overhead"
                            } else {
                                "Balanced dark glass surfaces and gentle chakra motes"
                            },
                            selected = settings.performanceMode == mode,
                            onClick = { onUpdateSettings { it.copy(performanceMode = mode) } }
                        )
                    }

                    OutlinedButton(
                        onClick = onRefreshCaches,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, palette.borderHairline)
                    ) {
                        Text("Refresh App Icons & Artwork Cache", color = palette.textPrimary)
                    }
                }
            }

            // 7. About / Theme Pack Info
            SectionTitle("About This Edition")
            GlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Shinobi Launcher · Version 1.0.0",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Theme pack engine ready for future editions. Active: ${pack.editionTitle}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                    Text(
                        text = "Default Home status: ${if (uiState.isDefaultHome) "Active" else "Not set"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = LocalShinobiThemePack.current.palette.secondaryAccent
    )
}

@Composable
private fun SwitchOptionRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalShinobiThemePack.current.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = palette.textMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.textPrimary,
                checkedTrackColor = palette.primaryAccent,
                uncheckedThumbColor = palette.textSecondary,
                uncheckedTrackColor = palette.backgroundDeep
            )
        )
    }
}

@Composable
private fun SelectableOptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalShinobiThemePack.current.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = palette.textMuted)
        }
        Text(
            text = if (selected) "Selected" else "Choose",
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) palette.secondaryAccent else palette.textMuted
        )
    }
}
