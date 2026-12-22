package com.shinobi.launcher.ui.drawer

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shinobi.launcher.R
import com.shinobi.launcher.core.domain.ShinobiDomainLogic
import com.shinobi.launcher.core.model.AppCategory
import com.shinobi.launcher.core.model.AppEntry
import com.shinobi.launcher.core.model.DrawerAppearance
import com.shinobi.launcher.core.model.GridSpacingScale
import com.shinobi.launcher.theme.HomeLayoutVariant
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.ui.components.SageModeAppIcon
import com.shinobi.launcher.ui.components.ThemeWallpaperLayer

/**
 * Native Android App Drawer powered by real PackageManager discovery of enabled,
 * launchable applications.
 *
 * Supports live long-press drag-and-drop directly onto the Home screen while keeping
 * drawer content mounted invisibly during an active drag so Compose does not cancel
 * the active pointer stream mid-gesture.
 */
@Composable
fun AppDrawerSheet(
    apps: List<AppEntry>,
    totalAppCount: Int,
    isLoading: Boolean,
    searchQuery: String,
    columns: Int,
    appearance: DrawerAppearance,
    showLabels: Boolean,
    iconSize: Dp,
    onSearchChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onClose: () -> Unit,
    targetHomePageTitle: String = "Home",
    onPinToHome: ((AppEntry) -> Unit)? = null,
    onOpenAppInfo: ((String) -> Unit)? = null,
    onStartDragToHome: ((AppEntry, Offset) -> Unit)? = null,
    onDragToHomeMove: ((Offset) -> Unit)? = null,
    onDragToHomeEnd: (() -> Unit)? = null,
    onDragToHomeCancel: (() -> Unit)? = null,
    isDragTransparent: Boolean = false,
    wallpaperAssetPath: String? = null,
    fallbackWallpaperDrawableRes: Int? = null,
    customWallpaperUri: String? = null,
    allInstalledApps: List<AppEntry> = apps,
    gridSpacing: GridSpacingScale = GridSpacingScale.STANDARD,
    autoFocusSearch: Boolean = false
) {
    val pack = LocalShinobiThemePack.current
    val palette = pack.palette
    val isKurama = pack.layoutVariant == HomeLayoutVariant.KURAMA_ORBIT
    val isItachi = pack.layoutVariant == HomeLayoutVariant.ITACHI_MANGEKYO
    val isMinato = pack.layoutVariant == HomeLayoutVariant.MINATO_FLASH
    val isSasuke = pack.layoutVariant == HomeLayoutVariant.SASUKE_SHADOW
    val isJiraiya = pack.layoutVariant == HomeLayoutVariant.JIRAIYA_SAGE
    val isKakashi = pack.layoutVariant == HomeLayoutVariant.KAKASHI_COPY_NINJA
    var selectedForAction by remember { mutableStateOf<AppEntry?>(null) }
    var activeCategory by remember { mutableStateOf(AppCategory.ALL) }
    val drawerInteractionSource = remember { MutableInteractionSource() }
    val searchFocusRequester = remember { FocusRequester() }

    LaunchedEffect(autoFocusSearch) {
        if (autoFocusSearch) {
            runCatching { searchFocusRequester.requestFocus() }
        }
    }

    val categoryCounts = remember(allInstalledApps) {
        mapOf(
            AppCategory.ALL to allInstalledApps.size,
            AppCategory.APPS to allInstalledApps.count { it.category == AppCategory.APPS },
            AppCategory.GAMES to allInstalledApps.count { it.category == AppCategory.GAMES },
            AppCategory.TOOLS to allInstalledApps.count { it.category == AppCategory.TOOLS }
        )
    }

    val displayedApps = remember(apps, activeCategory, searchQuery) {
        if (searchQuery.isNotBlank()) {
            apps
        } else {
            ShinobiDomainLogic.filterApps(apps, "", activeCategory)
        }
    }

    val baseBackdrop = if (appearance.tintWarmth > 0f) {
        androidx.compose.ui.graphics.lerp(palette.backgroundDeep, palette.sageAccent, appearance.tintWarmth)
    } else {
        palette.backgroundDeep
    }
    val overlayAlpha = when (appearance) {
        DrawerAppearance.DARK_GLASS -> 0.74f
        DrawerAppearance.TRANSLUCENT_SAGE -> 0.64f
        DrawerAppearance.HIGH_CONTRAST -> 0.88f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = if (isDragTransparent) 0f else 1f
            }
            .then(
                if (isDragTransparent) {
                    Modifier
                } else {
                    Modifier.clickable(
                        interactionSource = drawerInteractionSource,
                        indication = null,
                        onClick = {}
                    )
                }
            )
    ) {
        // Independent wallpaper layer preserving the user's active wallpaper behind Applications.
        ThemeWallpaperLayer(
            assetPath = wallpaperAssetPath ?: pack.assets.homeWallpaperAssetPath,
            fallbackDrawableRes = fallbackWallpaperDrawableRes ?: pack.assets.fallbackWallpaperDrawable,
            customWallpaperUri = customWallpaperUri,
            showScrim = false,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle dark translucent gradient overlay for crisp icon & text readability.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    when {
                        isKurama -> Brush.verticalGradient(
                            0.0f to Color(0xFF0A0405).copy(alpha = (overlayAlpha + 0.14f).coerceAtMost(0.95f)),
                            0.42f to Color(0xFF1A0708).copy(alpha = (overlayAlpha + 0.04f).coerceAtMost(0.88f)),
                            1.0f to Color(0xFF070506).copy(alpha = 0.96f)
                        )
                        isItachi -> Brush.verticalGradient(
                            0.0f to Color(0xFF08090D).copy(alpha = (overlayAlpha + 0.16f).coerceAtMost(0.96f)),
                            0.45f to Color(0xFF17171D).copy(alpha = (overlayAlpha + 0.06f).coerceAtMost(0.90f)),
                            1.0f to Color(0xFF08090D).copy(alpha = 0.97f)
                        )
                        isMinato -> Brush.verticalGradient(
                            0.0f to Color(0xFF080A10).copy(alpha = (overlayAlpha + 0.16f).coerceAtMost(0.96f)),
                            0.45f to Color(0xFF121622).copy(alpha = (overlayAlpha + 0.06f).coerceAtMost(0.90f)),
                            1.0f to Color(0xFF080A10).copy(alpha = 0.97f)
                        )
                        isSasuke -> Brush.verticalGradient(
                            0.0f to Color(0xFF06070B).copy(alpha = (overlayAlpha + 0.16f).coerceAtMost(0.96f)),
                            0.45f to Color(0xFF120C20).copy(alpha = (overlayAlpha + 0.06f).coerceAtMost(0.90f)),
                            1.0f to Color(0xFF06070B).copy(alpha = 0.97f)
                        )
                        isJiraiya -> Brush.verticalGradient(
                            0.0f to Color(0xFF120C0B).copy(alpha = (overlayAlpha + 0.16f).coerceAtMost(0.96f)),
                            0.45f to Color(0xFF241311).copy(alpha = (overlayAlpha + 0.06f).coerceAtMost(0.90f)),
                            1.0f to Color(0xFF120C0B).copy(alpha = 0.97f)
                        )
                        isKakashi -> Brush.verticalGradient(
                            0.0f to Color(0xFF07090F).copy(alpha = (overlayAlpha + 0.16f).coerceAtMost(0.96f)),
                            0.45f to Color(0xFF101524).copy(alpha = (overlayAlpha + 0.06f).coerceAtMost(0.90f)),
                            1.0f to Color(0xFF07090F).copy(alpha = 0.97f)
                        )
                        else -> Brush.verticalGradient(
                            0.0f to baseBackdrop.copy(alpha = (overlayAlpha + 0.08f).coerceAtMost(0.95f)),
                            0.5f to baseBackdrop.copy(alpha = overlayAlpha),
                            1.0f to baseBackdrop.copy(alpha = (overlayAlpha + 0.12f).coerceAtMost(0.96f))
                        )
                    }
                )
        )
        if (isKurama) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            0.0f to Color(0xFFC92820).copy(alpha = 0.22f),
                            0.62f to Color.Transparent
                        )
                    )
            )
        } else if (isItachi) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            0.0f to Color(0xFFA8172D).copy(alpha = 0.16f),
                            0.58f to Color(0xFF480C18).copy(alpha = 0.08f),
                            1.0f to Color.Transparent
                        )
                    )
            )
        } else if (isMinato) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            0.0f to Color(0xFFF5C542).copy(alpha = 0.14f),
                            0.58f to Color(0xFF38BDF8).copy(alpha = 0.06f),
                            1.0f to Color.Transparent
                        )
                    )
            )
        } else if (isSasuke) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            0.0f to Color(0xFF7C3AED).copy(alpha = 0.16f),
                            0.55f to Color(0xFF38BDF8).copy(alpha = 0.07f),
                            1.0f to Color.Transparent
                        )
                    )
            )
        } else if (isJiraiya) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            0.0f to Color(0xFFEA580C).copy(alpha = 0.16f),
                            0.55f to Color(0xFF991B1B).copy(alpha = 0.09f),
                            1.0f to Color.Transparent
                        )
                    )
            )
        } else if (isKakashi) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            0.0f to Color(0xFF0EA5E9).copy(alpha = 0.15f),
                            0.55f to Color(0xFF7C3AED).copy(alpha = 0.10f),
                            1.0f to Color.Transparent
                        )
                    )
            )
        }

        // Independent app-drawer content layer
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .imePadding()
        ) {
            // Drawer header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Applications",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.textPrimary
                    )
                    Text(
                        text = when {
                            searchQuery.isNotBlank() -> "${displayedApps.size} matching \"$searchQuery\""
                            onStartDragToHome != null ->
                                "$totalAppCount apps · Hold & drag onto $targetHomePageTitle"
                            else -> "$totalAppCount installed apps"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = onClose) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_ui_keyboard_arrow_down),
                        contentDescription = "Close app drawer",
                        tint = palette.textPrimary
                    )
                }
            }

            // Refined search bar
            val searchShape = RoundedCornerShape(16.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .clip(searchShape)
                    .background(
                        when {
                            isKurama -> Color(0xFF190A0B).copy(alpha = 0.92f)
                            isItachi -> Color(0xFF17171D).copy(alpha = 0.94f)
                            isMinato -> Color(0xFF121622).copy(alpha = 0.94f)
                            isSasuke -> Color(0xFF0E0D17).copy(alpha = 0.94f)
                            isJiraiya -> Color(0xFF1B1210).copy(alpha = 0.94f)
                            isKakashi -> Color(0xFF0E1320).copy(alpha = 0.94f)
                            else -> Color(0xFF181B24).copy(alpha = 0.90f)
                        }
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            0.0f to palette.secondaryAccent.copy(
                                alpha = when {
                                    isKurama -> 0.56f
                                    isItachi -> 0.48f
                                    isMinato -> 0.52f
                                    isSasuke -> 0.54f
                                    isJiraiya -> 0.56f
                                    isKakashi -> 0.56f
                                    else -> 0.36f
                                }
                            ),
                            1.0f to palette.primaryAccent.copy(
                                alpha = when {
                                    isKurama -> 0.42f
                                    isItachi -> 0.36f
                                    isMinato -> 0.38f
                                    isSasuke -> 0.46f
                                    isJiraiya -> 0.48f
                                    isKakashi -> 0.50f
                                    else -> 0.24f
                                }
                            )
                        ),
                        shape = searchShape
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_ui_search),
                        contentDescription = null,
                        tint = palette.secondaryAccent,
                        modifier = Modifier.size(18.dp)
                    )

                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = pack.drawerSpec.searchPlaceholder,
                                style = MaterialTheme.typography.bodyLarge,
                                color = palette.textMuted
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = palette.textPrimary
                            ),
                            cursorBrush = SolidColor(palette.secondaryAccent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(searchFocusRequester)
                        )
                    }

                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_ui_close),
                            contentDescription = "Clear search",
                            tint = palette.textSecondary,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable(onClick = onClearSearch)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Real category tabs: All / Apps / Games / Tools
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppCategory.entries.forEach { category ->
                    val count = categoryCounts[category] ?: 0
                    val selected = activeCategory == category && searchQuery.isBlank()
                    val chipShape = RoundedCornerShape(12.dp)
                    Box(
                        modifier = Modifier
                            .clip(chipShape)
                            .background(
                                when {
                                    selected && isKurama -> Color(0xFFC92820).copy(alpha = 0.34f)
                                    selected && isItachi -> Color(0xFFA8172D).copy(alpha = 0.30f)
                                    selected && isMinato -> Color(0xFFF5C542).copy(alpha = 0.26f)
                                    selected && isSasuke -> Color(0xFF6D28D9).copy(alpha = 0.34f)
                                    selected && isJiraiya -> Color(0xFF991B1B).copy(alpha = 0.40f)
                                    selected && isKakashi -> Color(0xFF0EA5E9).copy(alpha = 0.28f)
                                    selected -> palette.primaryAccent.copy(alpha = 0.28f)
                                    isKurama -> Color(0xFF1A0A0B).copy(alpha = 0.80f)
                                    isItachi -> Color(0xFF17171D).copy(alpha = 0.84f)
                                    isMinato -> Color(0xFF121622).copy(alpha = 0.86f)
                                    isSasuke -> Color(0xFF0E0D17).copy(alpha = 0.86f)
                                    isJiraiya -> Color(0xFF1B1210).copy(alpha = 0.86f)
                                    isKakashi -> Color(0xFF0E1320).copy(alpha = 0.86f)
                                    else -> Color(0xFF171A23).copy(alpha = 0.72f)
                                }
                            )
                            .border(
                                width = 1.dp,
                                color = if (selected) palette.secondaryAccent.copy(
                                    alpha = when {
                                        isKurama -> 0.72f
                                        isItachi -> 0.68f
                                        isMinato -> 0.72f
                                        isSasuke -> 0.74f
                                        isJiraiya -> 0.78f
                                        isKakashi -> 0.78f
                                        else -> 0.58f
                                    }
                                ) else when {
                                    isKurama -> Color(0xFFC92820).copy(alpha = 0.28f)
                                    isItachi -> Color(0xFFA8172D).copy(alpha = 0.24f)
                                    isMinato -> Color(0xFFF5C542).copy(alpha = 0.26f)
                                    isSasuke -> Color(0xFF6D28D9).copy(alpha = 0.34f)
                                    isJiraiya -> Color(0xFFEA580C).copy(alpha = 0.34f)
                                    isKakashi -> Color(0xFF38BDF8).copy(alpha = 0.34f)
                                    else -> palette.borderHairline.copy(alpha = 0.24f)
                                },
                                shape = chipShape
                            )
                            .clickable {
                                activeCategory = category
                                if (searchQuery.isNotBlank()) onClearSearch()
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "${category.displayName} ($count)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (selected) palette.secondaryAccent else palette.textSecondary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Installed application grid
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = palette.secondaryAccent)
                    }
                }

                displayedApps.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = when {
                                    searchQuery.isNotBlank() -> "No matching applications"
                                    activeCategory != AppCategory.ALL -> "No ${activeCategory.displayName.lowercase()} found"
                                    else -> "No launchable apps discovered"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                text = when {
                                    searchQuery.isNotBlank() -> "Try a different search keyword."
                                    activeCategory != AppCategory.ALL -> "Tap All above to view every installed application."
                                    else -> "Ensure the MAIN + LAUNCHER <queries> declaration is present in your Android manifest."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                else -> {
                    val safeColumns = columns.coerceIn(3, 5)
                    val horizontalPadding = 14.dp
                    val columnSpacing = gridSpacing.horizontalDp.dp
                    val rowSpacing = gridSpacing.verticalDp.dp

                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val availableWidth = (maxWidth - horizontalPadding * 2 - columnSpacing * (safeColumns - 1))
                            .coerceAtLeast(0.dp)
                        val cellWidth = availableWidth / safeColumns
                        val effectiveIconSize = minOf(iconSize, (cellWidth - 8.dp).coerceAtLeast(38.dp))

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(safeColumns),
                            modifier = Modifier.fillMaxSize(),
                            userScrollEnabled = !isDragTransparent,
                            contentPadding = PaddingValues(
                                start = horizontalPadding,
                                end = horizontalPadding,
                                top = 8.dp,
                                bottom = 28.dp
                            ),
                            horizontalArrangement = Arrangement.spacedBy(columnSpacing),
                            verticalArrangement = Arrangement.spacedBy(rowSpacing)
                        ) {
                            items(displayedApps, key = { it.uniqueKey }) { app ->
                                DrawerAppItem(
                                    entry = app,
                                    iconSize = effectiveIconSize,
                                    showLabel = showLabels,
                                    onClick = { onLaunchApp(app) },
                                    onLongClick = if (onStartDragToHome == null && onPinToHome != null) {
                                        { selectedForAction = app }
                                    } else {
                                        null
                                    },
                                    onStartDragToHome = onStartDragToHome,
                                    onDragToHomeMove = onDragToHomeMove,
                                    onDragToHomeEnd = onDragToHomeEnd,
                                    onDragToHomeCancel = onDragToHomeCancel
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val pendingApp = selectedForAction
    if (pendingApp != null && onPinToHome != null) {
        AlertDialog(
            onDismissRequest = { selectedForAction = null },
            containerColor = palette.surfaceGlassElevated,
            titleContentColor = palette.textPrimary,
            textContentColor = palette.textSecondary,
            title = { Text(pendingApp.label) },
            text = {
                Text("Add a shortcut for ${pendingApp.label} to \"$targetHomePageTitle\" or open it now.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onPinToHome(pendingApp)
                        selectedForAction = null
                    }
                ) {
                    Text("Pin to Home", color = palette.secondaryAccent)
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            selectedForAction = null
                            onLaunchApp(pendingApp)
                        }
                    ) {
                        Text("Open", color = palette.textPrimary)
                    }
                    TextButton(onClick = { selectedForAction = null }) {
                        Text("Cancel", color = palette.textMuted)
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerAppItem(
    entry: AppEntry,
    iconSize: Dp,
    showLabel: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    onStartDragToHome: ((AppEntry, Offset) -> Unit)?,
    onDragToHomeMove: ((Offset) -> Unit)?,
    onDragToHomeEnd: (() -> Unit)?,
    onDragToHomeCancel: (() -> Unit)?
) {
    val palette = LocalShinobiThemePack.current.palette
    var rootTopLeft by remember { mutableStateOf(Offset.Zero) }
    var lastRootPoint by remember { mutableStateOf(Offset.Zero) }
    val latestRootTopLeft by rememberUpdatedState(rootTopLeft)
    val latestOnStart by rememberUpdatedState(onStartDragToHome)
    val latestOnMove by rememberUpdatedState(onDragToHomeMove)
    val latestOnEnd by rememberUpdatedState(onDragToHomeEnd)
    val latestOnCancel by rememberUpdatedState(onDragToHomeCancel)

    val gestureModifier = when {
        onStartDragToHome != null -> Modifier
            .clickable(onClick = onClick)
            .pointerInput(entry.uniqueKey) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { localOffset ->
                        val startRoot = latestRootTopLeft + localOffset
                        lastRootPoint = startRoot
                        latestOnStart?.invoke(entry, startRoot)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        lastRootPoint += dragAmount
                        latestOnMove?.invoke(lastRootPoint)
                    },
                    onDragEnd = {
                        latestOnEnd?.invoke()
                    },
                    onDragCancel = {
                        latestOnCancel?.invoke()
                    }
                )
            }
        onLongClick != null -> Modifier.combinedClickable(
            onClick = onClick,
            onLongClick = onLongClick
        )
        else -> Modifier.clickable(onClick = onClick)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                rootTopLeft = coords.positionInRoot()
            }
            .clip(RoundedCornerShape(14.dp))
            .then(gestureModifier)
            .padding(vertical = 6.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SageModeAppIcon(
            icon = entry.icon,
            label = entry.label,
            size = iconSize,
            isIsolatedGlyph = entry.iconIsIsolatedGlyph,
            elevatedFrame = true
        )

        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = entry.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    lineHeight = 14.sp
                ),
                color = palette.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 28.dp)
            )
        }
    }
}
