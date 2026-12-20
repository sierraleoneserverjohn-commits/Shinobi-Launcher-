package com.shinobi.launcher.ui.settings

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import com.shinobi.launcher.R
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.core.domain.HomeLayoutLogic
import com.shinobi.launcher.core.model.AnimationIntensity
import com.shinobi.launcher.core.model.ClockStyle
import com.shinobi.launcher.core.model.DockStyle
import com.shinobi.launcher.core.model.DrawerAppearance
import com.shinobi.launcher.core.model.GridSpacingScale
import com.shinobi.launcher.core.model.IconSizeScale
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.core.model.PageTransitionStyle
import com.shinobi.launcher.core.model.PerformanceMode
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.ui.components.GlassSurface
import com.shinobi.launcher.ui.components.ThemeArtworkSlot
import com.shinobi.launcher.ui.state.LauncherUiState

/**
 * Fully functional customization settings screen backed by Jetpack DataStore.
 * Organized into 9 clear sections covering every launcher capability:
 *   1. Theme and wallpaper
 *   2. Home-screen layout
 *   3. Clock appearance
 *   4. Widgets
 *   5. App icons
 *   6. App drawer
 *   7. Animations
 *   8. Performance
 *   9. Default launcher
 */
@Composable
fun SettingsScreen(
    uiState: LauncherUiState,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onAddHomePage: () -> Unit,
    onRemoveHomePage: (Int) -> Unit,
    onSetDefaultHomePage: (Int) -> Unit,
    onMoveHomePage: (Int, Int) -> Unit,
    onSetHomeGrid: (Int, Int) -> Unit,
    onSetPageTransitionStyle: (PageTransitionStyle) -> Unit,
    onRequestDefaultHome: () -> Unit,
    onOpenThemeGallery: () -> Unit,
    onRefreshCaches: () -> Unit,
    onBack: () -> Unit
) {
    val pack = LocalShinobiThemePack.current
    val palette = pack.palette
    val settings = uiState.settings
    val context = LocalContext.current

    val pages = HomeLayoutLogic.normalize(settings.homePages, settings.defaultHomePageIndex).first
    val safeDefaultIndex = HomeLayoutLogic.clampDefaultPageIndex(settings.defaultHomePageIndex, pages.size)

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
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_ui_arrow_back),
                    contentDescription = "Back to home",
                    tint = palette.textPrimary
                )
            }
            Column {
                Text(
                    text = "Launcher Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.textPrimary
                )
                Text(
                    text = "${pack.characterName} · ${pack.transformationName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.secondaryAccent
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Theme and wallpaper
            SectionTitle("1 · Theme & Wallpaper")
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
                                text = pack.editionTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.secondaryAccent
                            )
                            Text(
                                text = when {
                                    !settings.customWallpaperUri.isNullOrBlank() ->
                                        "Using custom wallpaper from device storage."
                                    uiState.hasRealHomeWallpaper ->
                                        "Bundled Naruto Sage Mode wallpaper active."
                                    else ->
                                        "Fallback backdrop active. Pick a custom photo below."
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
                            Text("Choose Photo", color = palette.textPrimary)
                        }
                        if (!settings.customWallpaperUri.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = { onUpdateSettings { it.copy(customWallpaperUri = null) } },
                                modifier = Modifier.weight(0.85f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, palette.borderHairline)
                            ) {
                                Text("Reset", color = palette.secondaryAccent)
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenThemeGallery,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, palette.secondaryAccent.copy(alpha = 0.5f))
                    ) {
                        Text("Open Theme Gallery", color = palette.secondaryAccent)
                    }
                }
            }

            // 2. Home-screen layout
            SectionTitle("2 · Home-Screen Layout")
            GlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Home Pages (${pages.size}/${HomeLayoutLogic.MAX_PAGES})",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Swipe horizontally on Home. Only empty pages can be deleted.",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textMuted
                            )
                        }
                        Button(
                            onClick = onAddHomePage,
                            enabled = pages.size < HomeLayoutLogic.MAX_PAGES,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.primaryAccent,
                                contentColor = palette.textPrimary,
                                disabledContainerColor = palette.backgroundDeep,
                                disabledContentColor = palette.textMuted
                            )
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_ui_add),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Add")
                        }
                    }

                    // Manage each page: set default, reorder up/down, delete if empty
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        pages.forEachIndexed { index, page ->
                            val isDefault = index == safeDefaultIndex
                            val isEmpty = page.shortcuts.isEmpty()
                            val canDelete = pages.size > HomeLayoutLogic.MIN_PAGES && isEmpty

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = palette.backgroundDeep.copy(alpha = 0.72f),
                                border = BorderStroke(
                                    1.dp,
                                    if (isDefault) palette.secondaryAccent.copy(alpha = 0.6f)
                                    else palette.borderHairline
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${index + 1}. ${page.title}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = buildString {
                                                append(
                                                    if (isEmpty) "Empty"
                                                    else "${page.shortcuts.size} shortcut${if (page.shortcuts.size == 1) "" else "s"}"
                                                )
                                                if (isDefault) append(" · Default Home")
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isDefault) palette.secondaryAccent else palette.textMuted
                                        )
                                    }

                                    IconButton(
                                        onClick = { onSetDefaultHomePage(index) },
                                        enabled = !isDefault,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_ui_home),
                                            contentDescription = "Set ${page.title} as default page",
                                            tint = if (isDefault) palette.secondaryAccent else palette.textSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onMoveHomePage(index, index - 1) },
                                        enabled = index > 0,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_ui_keyboard_arrow_up),
                                            contentDescription = "Move ${page.title} earlier",
                                            tint = if (index > 0) palette.textPrimary else palette.textMuted.copy(alpha = 0.4f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onMoveHomePage(index, index + 1) },
                                        enabled = index < pages.lastIndex,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_ui_keyboard_arrow_down),
                                            contentDescription = "Move ${page.title} later",
                                            tint = if (index < pages.lastIndex) palette.textPrimary else palette.textMuted.copy(alpha = 0.4f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onRemoveHomePage(index) },
                                        enabled = canDelete,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_ui_delete_outline),
                                            contentDescription = "Delete empty page ${page.title}",
                                            tint = if (canDelete) palette.primaryAccent else palette.textMuted.copy(alpha = 0.35f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = palette.borderHairline)

                    SwitchOptionRow(
                        title = "Show page indicator",
                        subtitle = "Display active and default page markers above the dock",
                        checked = settings.showPageIndicator,
                        onCheckedChange = { checked ->
                            onUpdateSettings { it.copy(showPageIndicator = checked) }
                        }
                    )

                    Text(
                        text = "Page grid size",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(3 to 4, 4 to 4, 4 to 5, 5 to 5).forEach { (cols, rows) ->
                            val selected = settings.homeGridColumns == cols && settings.homeGridRows == rows
                            SegmentChip(
                                label = "${cols}×${rows}",
                                selected = selected,
                                onClick = { onSetHomeGrid(cols, rows) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Text(
                        text = "Horizontal page transition",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    PageTransitionStyle.entries.forEachIndexed { idx, style ->
                        SelectableOptionRow(
                            title = style.displayName,
                            subtitle = style.description,
                            selected = settings.pageTransitionStyle == style,
                            onClick = { onSetPageTransitionStyle(style) }
                        )
                        if (idx < PageTransitionStyle.entries.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 4.dp),
                                color = palette.borderHairline
                            )
                        }
                    }
                }
            }

            // 3. Clock appearance
            SectionTitle("3 · Clock Appearance")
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

            // 4. Widgets
            SectionTitle("4 · Widgets")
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
                        subtitle = "Honest offline status until a provider is linked",
                        checked = settings.showWeatherWidget,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(showWeatherWidget = c) } }
                    )
                    SwitchOptionRow(
                        title = "Show Chakra Reserve",
                        subtitle = "Compact Sage Mode widget backed by live Android battery level",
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

            // 5. App icons
            SectionTitle("5 · App Icons")
            GlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Shortcut & drawer icon scale",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconSizeScale.entries.forEach { size ->
                            SegmentChip(
                                label = size.displayName,
                                selected = settings.iconSizeScale == size,
                                onClick = { onUpdateSettings { it.copy(iconSizeScale = size) } },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    HorizontalDivider(color = palette.borderHairline)
                    Text(
                        text = "Grid spacing",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GridSpacingScale.entries.forEach { spacing ->
                            SegmentChip(
                                label = spacing.displayName,
                                selected = settings.gridSpacingScale == spacing,
                                onClick = { onUpdateSettings { it.copy(gridSpacingScale = spacing) } },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    HorizontalDivider(color = palette.borderHairline)
                    Text(
                        text = "Dock appearance",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DockStyle.entries.forEach { style ->
                            SegmentChip(
                                label = style.displayName,
                                selected = settings.dockStyle == style,
                                onClick = { onUpdateSettings { it.copy(dockStyle = style) } },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Text(
                        text = "Hold any app in the App Drawer to pin it to the active home page.",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textMuted
                    )
                }
            }

            // 6. App drawer
            SectionTitle("6 · App Drawer")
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
                            SegmentChip(
                                label = "$cols cols",
                                selected = settings.drawerColumns == cols,
                                onClick = { onUpdateSettings { it.copy(drawerColumns = cols) } },
                                modifier = Modifier.weight(1f)
                            )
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
                            SegmentChip(
                                label = style.displayName,
                                selected = settings.drawerAppearance == style,
                                onClick = { onUpdateSettings { it.copy(drawerAppearance = style) } },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 7. Animations
            SectionTitle("7 · Animations")
            GlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Ambient chakra particles",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AnimationIntensity.entries.forEach { level ->
                            SegmentChip(
                                label = level.displayName,
                                selected = settings.animationIntensity == level,
                                onClick = { onUpdateSettings { it.copy(animationIntensity = level) } },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Text(
                        text = "Page swipe motion is controlled under Home-Screen Layout (currently ${settings.pageTransitionStyle.displayName}).",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textMuted
                    )
                }
            }

            // 8. Performance
            SectionTitle("8 · Performance")
            GlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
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

            // 9. Default launcher
            SectionTitle("9 · Default Launcher")
            GlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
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
                                text = "Shinobi Launcher · v1.0.0",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                text = if (uiState.isDefaultHome) {
                                    "Active as your default Android Home app."
                                } else {
                                    "Not yet set as default Home launcher."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (uiState.isDefaultHome) palette.secondaryAccent else palette.textSecondary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (uiState.isDefaultHome) {
                                palette.secondaryAccent.copy(alpha = 0.2f)
                            } else {
                                palette.backgroundDeep
                            },
                            border = BorderStroke(1.dp, palette.borderHairline)
                        ) {
                            Text(
                                text = if (uiState.isDefaultHome) "Active" else "Optional",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (uiState.isDefaultHome) palette.secondaryAccent else palette.textMuted,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    if (!uiState.isDefaultHome) {
                        Button(
                            onClick = onRequestDefaultHome,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.primaryAccent,
                                contentColor = palette.textPrimary
                            )
                        ) {
                            Text("Set as Default Home Launcher")
                        }
                    }

                    Text(
                        text = "Active edition: ${pack.editionTitle}. All preferences persist automatically in DataStore.",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = LocalShinobiThemePack.current.palette.secondaryAccent
    )
}

@Composable
private fun SegmentChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShinobiThemePack.current.palette
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(11.dp),
        color = if (selected) palette.primaryAccent else palette.backgroundDeep,
        border = BorderStroke(
            1.dp,
            if (selected) palette.secondaryAccent.copy(alpha = 0.7f) else palette.borderHairline
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
        )
    }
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
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (selected) palette.secondaryAccent.copy(alpha = 0.16f)
                    else palette.backgroundDeep.copy(alpha = 0.5f)
                )
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = if (selected) "Selected" else "Choose",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = if (selected) palette.secondaryAccent else palette.textMuted
            )
        }
    }
}
