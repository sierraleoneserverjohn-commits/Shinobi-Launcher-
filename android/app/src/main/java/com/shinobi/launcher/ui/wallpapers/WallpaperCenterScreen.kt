package com.shinobi.launcher.ui.wallpapers

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.R
import com.shinobi.launcher.core.data.WallpaperRegistry
import com.shinobi.launcher.core.model.WallpaperCategory
import com.shinobi.launcher.core.model.WallpaperImplementationStatus
import com.shinobi.launcher.core.model.WallpaperItem
import com.shinobi.launcher.core.model.WallpaperType
import com.shinobi.launcher.ui.designsystem.ShinobiArtworkContainer
import com.shinobi.launcher.ui.designsystem.ShinobiEmptyState
import com.shinobi.launcher.ui.designsystem.ShinobiTokens

/**
 * Central Wallpaper Center screen (Phase 1).
 *
 * Displays all verified static wallpapers and honestly labeled in-app animated launcher
 * backdrops from [WallpaperRegistry] inside Shinobi Launcher's obsidian + chakra visual system.
 */
@Composable
fun WallpaperCenterScreen(
    activeThemeId: String,
    onOpenWallpaperPreview: (WallpaperItem) -> Unit
) {
    var selectedCategoryName by rememberSaveable { mutableStateOf(WallpaperCategory.ALL.name) }
    val selectedCategory = remember(selectedCategoryName) {
        WallpaperCategory.entries.firstOrNull { it.name == selectedCategoryName } ?: WallpaperCategory.ALL
    }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val staticCount = remember { WallpaperRegistry.staticWallpapers.size }
    val liveCount = remember { WallpaperRegistry.liveWallpapers.size }

    val filteredWallpapers = remember(selectedCategory, searchQuery) {
        WallpaperRegistry.filter(selectedCategory, searchQuery)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShinobiTokens.BgObsidian)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ShinobiTokens.ScreenHorizontalPadding, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "Wallpapers",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = ShinobiTokens.TextPrimary
            )
            Text(
                text = "$staticCount static · $liveCount in-app live",
                style = MaterialTheme.typography.labelSmall,
                color = ShinobiTokens.TextMuted
            )
        }

        // Search Bar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ShinobiTokens.ScreenHorizontalPadding),
            shape = RoundedCornerShape(13.dp),
            color = ShinobiTokens.SurfaceCard,
            border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_ui_search),
                    contentDescription = "Search wallpapers",
                    tint = ShinobiTokens.TextMuted,
                    modifier = Modifier.size(18.dp)
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search wallpapers or characters...",
                            style = MaterialTheme.typography.bodySmall,
                            color = ShinobiTokens.TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            color = ShinobiTokens.TextPrimary
                        ),
                        cursorBrush = SolidColor(ShinobiTokens.ChakraOrange),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_ui_close),
                        contentDescription = "Clear search",
                        tint = ShinobiTokens.TextMuted,
                        modifier = Modifier
                            .size(18.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .clickable { searchQuery = "" }
                    )
                }
            }
        }

        // Category Filter Row
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 10.dp),
            contentPadding = PaddingValues(horizontal = ShinobiTokens.ScreenHorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(WallpaperRegistry.categories, key = { it.id }) { category ->
                val isSelected = category == selectedCategory
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { selectedCategoryName = category.name },
                    shape = RoundedCornerShape(999.dp),
                    color = if (isSelected) ShinobiTokens.ChakraOrange else ShinobiTokens.SurfaceCard,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) ShinobiTokens.ChakraOrange else ShinobiTokens.BorderHairline
                    )
                ) {
                    Text(
                        text = category.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (isSelected) ShinobiTokens.TextPrimary else ShinobiTokens.TextSecondary,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Wallpaper Grid
        if (filteredWallpapers.isEmpty()) {
            ShinobiEmptyState(
                title = "No matching wallpapers",
                message = "Try another character filter or clear your search query.",
                actionLabel = "Show All",
                onActionClick = {
                    searchQuery = ""
                    selectedCategoryName = WallpaperCategory.ALL.name
                }
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = ShinobiTokens.ScreenHorizontalPadding,
                    end = ShinobiTokens.ScreenHorizontalPadding,
                    top = 4.dp,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (selectedCategory == WallpaperCategory.LIVE) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(ShinobiTokens.RadiusMedium),
                            color = ShinobiTokens.SurfaceCard,
                            border = BorderStroke(1.dp, ShinobiTokens.BorderStrong)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "In-App Animated Backdrops",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = ShinobiTokens.MutedGold
                                )
                                Text(
                                    text = "These animated backdrops run inside Shinobi Launcher. This build does not bundle Android system WallpaperService live wallpapers yet. You can activate any backdrop as your launcher theme or set its base artwork via Android.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ShinobiTokens.TextSecondary
                                )
                            }
                        }
                    }
                }

                items(filteredWallpapers, key = { it.id }) { item ->
                    WallpaperGridCard(
                        item = item,
                        isActiveThemeBackdrop = item.type == WallpaperType.LIVE && item.themeId == activeThemeId,
                        onClick = { onOpenWallpaperPreview(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun WallpaperGridCard(
    item: WallpaperItem,
    isActiveThemeBackdrop: Boolean,
    onClick: () -> Unit
) {
    val accent = Color(item.accentHex)
    val typeSummary = when (item.implementationStatus) {
        WallpaperImplementationStatus.BUNDLED_STATIC -> "${item.characterName} · Static"
        WallpaperImplementationStatus.IN_APP_ANIMATED_BACKDROP -> "${item.characterName} · In-App Live"
        WallpaperImplementationStatus.SYSTEM_LIVE_WALLPAPER -> "${item.characterName} · System Live"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.68f)
            .clip(RoundedCornerShape(ShinobiTokens.RadiusCard))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(ShinobiTokens.RadiusCard),
        color = ShinobiTokens.SurfaceCard,
        border = BorderStroke(
            width = 1.dp,
            color = if (isActiveThemeBackdrop) accent.copy(alpha = 0.65f) else ShinobiTokens.BorderHairline
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ShinobiArtworkContainer(
                assetPath = item.previewAssetPath,
                slotLabel = item.title,
                dimensionsHint = item.dimensionsLabel,
                contentDescription = "${item.title} (${item.characterName})",
                accentColor = accent,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to ShinobiTokens.BgObsidian.copy(alpha = 0.30f),
                            0.45f to Color.Transparent,
                            0.72f to ShinobiTokens.BgObsidian.copy(alpha = 0.58f),
                            1.0f to ShinobiTokens.BgObsidian.copy(alpha = 0.94f)
                        )
                    )
            )

            // Quiet unboxed top label (only when active theme backdrop or widescreen crop indicator)
            if (isActiveThemeBackdrop) {
                Text(
                    text = "Active Theme",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ShinobiTokens.MutedGold,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = typeSummary,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = if (item.type == WallpaperType.LIVE) ShinobiTokens.MutedGold else ShinobiTokens.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = ShinobiTokens.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.dimensionsLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = ShinobiTokens.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
