package com.shinobi.launcher.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.R
import com.shinobi.launcher.core.model.AppEntry
import com.shinobi.launcher.core.model.HomeShortcutType
import com.shinobi.launcher.core.model.ResolvedShortcut
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.ui.components.ChakraParticleLayer
import com.shinobi.launcher.ui.components.CharacterIntegratedShortcutTile
import com.shinobi.launcher.ui.components.DockShortcutButton
import com.shinobi.launcher.ui.components.GlassSurface
import com.shinobi.launcher.ui.components.SageClockWidget
import com.shinobi.launcher.ui.components.SageMusicWidget
import com.shinobi.launcher.ui.components.ThemeArtworkSlot
import com.shinobi.launcher.ui.components.ThemeWallpaperLayer
import com.shinobi.launcher.ui.components.TopStatusWidgetBar
import com.shinobi.launcher.ui.drawer.AppDrawerSheet
import com.shinobi.launcher.ui.state.LauncherUiState

/**
 * Primary Naruto Sage Mode Launcher Home Screen.
 *
 * Layout zones (optimized for portrait devices including TECNO Spark 20 720x1612 HD+):
 *  - Top: Date, weather slot, battery + quick Settings button
 *  - Center: Large digital clock, character-inspired greeting, centerpiece artwork slot
 *  - Lower: Character-integrated shortcut tiles (Gallery, Music, Settings)
 *  - Bottom: Translucent glass dock (Phone, Messages, App Drawer, Camera, Browser)
 *
 * Swipe up anywhere on the home surface to open the native App Drawer.
 */
@Composable
fun HomeScreen(
    uiState: LauncherUiState,
    onLaunchShortcut: (ResolvedShortcut) -> Unit,
    onLaunchApp: (AppEntry) -> Boolean,
    onSearchChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenThemeGallery: () -> Unit,
    onClearFeedback: () -> Unit
) {
    val pack = LocalShinobiThemePack.current
    val palette = pack.palette
    val settings = uiState.settings
    val iconSize = settings.iconSizeScale.dpValue.dp
    val allowGlass = settings.performanceMode.allowGlassBlur

    var drawerOpen by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = drawerOpen) {
        drawerOpen = false
        onClearSearch()
    }
    BackHandler(enabled = !drawerOpen && uiState.isDefaultHome) {
        // Real default Android home launchers stay on the home screen on back press.
    }

    LaunchedEffect(uiState.lastFeedbackMessage) {
        val msg = uiState.lastFeedbackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onClearFeedback()
        }
    }

    val byType = remember(uiState.shortcuts) {
        uiState.shortcuts.associateBy { it.type }
    }

    val lowerGridShortcuts = remember(byType) {
        listOfNotNull(
            byType[HomeShortcutType.GALLERY],
            byType[HomeShortcutType.MUSIC],
            byType[HomeShortcutType.SETTINGS]
        )
    }

    val leftDockShortcuts = remember(byType) {
        listOfNotNull(
            byType[HomeShortcutType.PHONE],
            byType[HomeShortcutType.MESSAGES]
        )
    }

    val rightDockShortcuts = remember(byType) {
        listOfNotNull(
            byType[HomeShortcutType.CAMERA],
            byType[HomeShortcutType.BROWSER]
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(drawerOpen) {
                if (!drawerOpen) {
                    var cumulativeDrag = 0f
                    detectVerticalDragGestures(
                        onDragStart = { cumulativeDrag = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            cumulativeDrag += dragAmount
                            if (cumulativeDrag < -80f) {
                                drawerOpen = true
                                cumulativeDrag = 0f
                            }
                        }
                    )
                }
            }
    ) {
        // 1. Full-screen character wallpaper (or custom user URI / honest placeholder backdrop)
        ThemeWallpaperLayer(
            assetPath = pack.assets.homeWallpaperAssetPath,
            fallbackDrawableRes = pack.assets.fallbackWallpaperDrawable,
            customWallpaperUri = settings.customWallpaperUri
        )

        // 2. Subtle chakra ambient motes respecting Battery Saver & animation intensity
        ChakraParticleLayer(
            intensity = settings.animationIntensity,
            enabled = settings.performanceMode.allowAmbientParticles && !drawerOpen
        )

        // 3. Main responsive portrait layout with full system bar inset handling
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // TOP: Date, weather, battery + settings affordance
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TopStatusWidgetBar(
                    settings = settings,
                    deviceStatus = uiState.deviceStatus,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = "Launcher settings",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // CENTER: Digital clock, greeting, and character centerpiece artwork slot
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                SageClockWidget(settings = settings)

                if (!uiState.hasRealHomeWallpaper && settings.customWallpaperUri.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    ThemeArtworkSlot(
                        assetPath = pack.assets.heroCharacterCutoutAssetPath,
                        slotTitle = "Naruto Sage Mode Artwork",
                        dimensionsHint = "900 × 900 px PNG",
                        contentDescription = "Naruto Sage Mode centerpiece artwork",
                        modifier = Modifier
                            .fillMaxWidth(0.76f)
                            .height(140.dp)
                            .clickable(onClick = onOpenThemeGallery)
                    )
                }
            }

            // LOWER: Optional music widget + character-integrated app shortcut tiles
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (settings.showMusicWidget) {
                    val musicShortcut = byType[HomeShortcutType.MUSIC]
                    SageMusicWidget(
                        allowTransparency = allowGlass,
                        onOpenMusicApp = {
                            if (musicShortcut != null) onLaunchShortcut(musicShortcut)
                        }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    lowerGridShortcuts.take(2).forEach { shortcut ->
                        CharacterIntegratedShortcutTile(
                            shortcut = shortcut,
                            iconSize = iconSize,
                            allowTransparency = allowGlass,
                            onClick = { onLaunchShortcut(shortcut) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                val settingsShortcut = lowerGridShortcuts.getOrNull(2)
                if (settingsShortcut != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CharacterIntegratedShortcutTile(
                            shortcut = settingsShortcut,
                            iconSize = iconSize,
                            allowTransparency = allowGlass,
                            onClick = { onLaunchShortcut(settingsShortcut) },
                            modifier = Modifier.weight(1f)
                        )
                        GlassSurface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(onClick = onOpenSettings),
                            cornerRadius = 18.dp,
                            allowTransparency = allowGlass
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(iconSize * 0.88f),
                                    shape = RoundedCornerShape(14.dp),
                                    color = palette.backgroundDeep.copy(alpha = 0.72f),
                                    border = BorderStroke(1.dp, palette.secondaryAccent.copy(alpha = 0.42f))
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            painter = painterResource(id = pack.assets.brandEmblemDrawable),
                                            contentDescription = "Launcher Customization",
                                            tint = palette.secondaryAccent,
                                            modifier = Modifier.size(iconSize * 0.44f)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = "Customize",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = "Sage V1",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textMuted
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // BOTTOM: Translucent glass dock with centered App Drawer button
                GlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 26.dp,
                    elevated = true,
                    allowTransparency = allowGlass
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        leftDockShortcuts.forEach { shortcut ->
                            DockShortcutButton(
                                shortcut = shortcut,
                                iconSize = iconSize,
                                onClick = { onLaunchShortcut(shortcut) }
                            )
                        }

                        // Central App Drawer trigger button
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable { drawerOpen = true }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(iconSize),
                                shape = RoundedCornerShape(18.dp),
                                color = palette.primaryAccent,
                                border = BorderStroke(1.dp, palette.secondaryAccent.copy(alpha = 0.65f))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_dock_drawer),
                                        contentDescription = "Open app drawer",
                                        tint = palette.textPrimary,
                                        modifier = Modifier.size(iconSize * 0.48f)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Apps",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textPrimary
                            )
                        }

                        rightDockShortcuts.forEach { shortcut ->
                            DockShortcutButton(
                                shortcut = shortcut,
                                iconSize = iconSize,
                                onClick = { onLaunchShortcut(shortcut) }
                            )
                        }
                    }
                }
            }
        }

        // 4. Native App Drawer overlay with smooth spring transition
        AnimatedVisibility(
            visible = drawerOpen,
            enter = fadeIn() + slideInVertically(
                animationSpec = spring(dampingRatio = pack.motionSpec.drawerSpringDamping),
                initialOffsetY = { it / 2 }
            ),
            exit = fadeOut() + slideOutVertically(
                targetOffsetY = { it / 2 }
            )
        ) {
            AppDrawerSheet(
                apps = uiState.filteredApps,
                totalAppCount = uiState.installedApps.size,
                isLoading = uiState.isLoadingApps,
                searchQuery = uiState.appSearchQuery,
                columns = settings.drawerColumns,
                appearance = settings.drawerAppearance,
                showLabels = settings.showDrawerLabels,
                iconSize = iconSize,
                onSearchChange = onSearchChange,
                onClearSearch = onClearSearch,
                onLaunchApp = { entry ->
                    if (onLaunchApp(entry)) {
                        drawerOpen = false
                        onClearSearch()
                    }
                },
                onClose = {
                    drawerOpen = false
                    onClearSearch()
                }
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 96.dp, start = 16.dp, end = 16.dp)
        )
    }
}
