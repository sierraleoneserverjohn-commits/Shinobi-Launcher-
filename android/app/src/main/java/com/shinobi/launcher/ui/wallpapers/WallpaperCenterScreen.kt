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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
 * Central Wallpaper Center screen (Phase 2).
 *
 * Displays all 41 unique static wallpapers and 7 real Android WallpaperService live wallpapers
 * from [WallpaperRegistry] with category filters, character transformation sub-filters,
 * favourites, recently viewed history, and search.
 */
@Composable
fun WallpaperCenterScreen(
    activeThemeId: String,
    favoriteIds: Set<String> = emptySet(),
    recentlyViewedIds: List<String> = emptyList(),
    onToggleFavorite: (String) -> Unit = {},
    onOpenWallpaperPreview: (WallpaperItem) -> Unit
) {
    var selectedCategoryName by rememberSaveable { mutableStateOf(WallpaperCategory.ALL.name) }
    val selectedCategory = remember(selectedCategoryName) {
        WallpaperCategory.entries.firstOrNull { it.name == selectedCategoryName } ?: WallpaperCategory.ALL
    }
    var selectedTransformation by rememberSaveable { mutableStateOf<String?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val staticCount = remember { WallpaperRegistry.staticWallpapers.size }
    val systemLiveCount = remember { WallpaperRegistry.systemLiveWallpapers.size }

    val characterKey = remember(selectedCategory) {
        when (selectedCategory) {
            WallpaperCategory.NARUTO -> "naruto"
            WallpaperCategory.ITACHI -> "itachi"
            WallpaperCategory.MINATO -> "minato"
            WallpaperCategory.SASUKE -> "sasuke"
            WallpaperCategory.JIRAIYA -> "jiraiya"
            WallpaperCategory.KAKASHI -> "kakashi"
            else -> null
        }
    }

    val transformations = remember(characterKey) {
        if (characterKey != null) WallpaperRegistry.transformationsForCharacter(characterKey)
        else emptyList()
    }

    LaunchedEffect(selectedCategory) {
        selectedTransformation = null
    }

    val filteredWallpapers = remember(
        selectedCategory,
        searchQuery,
        selectedTransformation,
        favoriteIds,
        recentlyViewedIds
    ) {
        WallpaperRegistry.filter(
            category = selectedCategory,
            query = searchQuery,
            transformation = selectedTransformation,
            favoriteIds = favoriteIds,
            recentlyViewedIds = recentlyViewedIds
        )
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
                text = "$staticCount static · $systemLiveCount live services",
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
                            text = "Search wallpapers, characters, or forms...",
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

        // Primary Category Filter Row (13 categories)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = if (transformations.size > 1) 6.dp else 10.dp),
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

        // Secondary Transformation / Version Filter Row (visible when a character is chosen)
        if (transformations.size > 1) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                contentPadding = PaddingValues(horizontal = ShinobiTokens.ScreenHorizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item(key = "trans_all") {
                    val isAll = selectedTransformation == null
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { selectedTransformation = null },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isAll) ShinobiTokens.MutedGold.copy(alpha = 0.22f) else ShinobiTokens.BgCharcoal,
                        border = BorderStroke(
                            1.dp,
                            if (isAll) ShinobiTokens.MutedGold.copy(alpha = 0.65f) else ShinobiTokens.BorderHairline
                        )
                    ) {
                        Text(
                            text = "All Forms",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isAll) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = if (isAll) ShinobiTokens.MutedGold else ShinobiTokens.TextSecondary,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                items(transformations, key = { "trans_$it" }) { form ->
                    val isActive = selectedTransformation == form
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { selectedTransformation = if (isActive) null else form },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isActive) ShinobiTokens.MutedGold.copy(alpha = 0.22f) else ShinobiTokens.BgCharcoal,
                        border = BorderStroke(
                            1.dp,
                            if (isActive) ShinobiTokens.MutedGold.copy(alpha = 0.65f) else ShinobiTokens.BorderHairline
                        )
                    ) {
                        Text(
                            text = form,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = if (isActive) ShinobiTokens.MutedGold else ShinobiTokens.TextSecondary,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Wallpaper Grid
        if (filteredWallpapers.isEmpty()) {
            val emptyTitle = when (selectedCategory) {
                WallpaperCategory.FAVOURITES -> "No favourites yet"
                WallpaperCategory.RECENTLY_VIEWED -> "No recently viewed wallpapers"
                else -> "No matching wallpapers"
            }
            val emptyMessage = when (selectedCategory) {
                WallpaperCategory.FAVOURITES -> "Tap the bookmark icon on any wallpaper to save it here."
                WallpaperCategory.RECENTLY_VIEWED -> "Open any wallpaper preview to build your recent history."
                else -> "Try another character form or clear your search query."
            }
            ShinobiEmptyState(
                title = emptyTitle,
                message = emptyMessage,
                actionLabel = "Show All",
                onActionClick = {
                    searchQuery = ""
                    selectedTransformation = null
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
                                    text = "Native Android Live Wallpapers",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = ShinobiTokens.MutedGold
                                )
                                Text(
                                    text = "Each live edition runs as a real Android WallpaperService registered in the system wallpaper chooser. Rendering pauses automatically when hidden and throttles FPS in Battery Saver mode.",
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
                        isFavorite = favoriteIds.contains(item.id),
                        isActiveThemeBackdrop = item.type == WallpaperType.LIVE && item.themeId == activeThemeId,
                        onToggleFavorite = { onToggleFavorite(item.id) },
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
    isFavorite: Boolean,
    isActiveThemeBackdrop: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    val accent = Color(item.accentHex)
    val typeSummary = when (item.implementationStatus) {
        WallpaperImplementationStatus.BUNDLED_STATIC -> "${item.characterName} · Static"
        WallpaperImplementationStatus.IN_APP_ANIMATED_BACKDROP -> "${item.characterName} · In-App Live"
        WallpaperImplementationStatus.SYSTEM_LIVE_WALLPAPER -> "${item.characterName} · Live Service"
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
                            0.0f to ShinobiTokens.BgObsidian.copy(alpha = 0.34f),
                            0.42f to Color.Transparent,
                            0.68f to ShinobiTokens.BgObsidian.copy(alpha = 0.56f),
                            1.0f to ShinobiTokens.BgObsidian.copy(alpha = 0.94f)
                        )
                    )
            )

            if (isActiveThemeBackdrop) {
                Text(
                    text = "Active Theme",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ShinobiTokens.MutedGold,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                )
            } else if (item.isRecentlyAdded) {
                Text(
                    text = "New",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ShinobiTokens.TextPrimary,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                )
            }

            // Favourite toggle (44dp minimum effective touch target)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleFavorite),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = ShinobiTokens.BgObsidian.copy(alpha = 0.62f),
                    border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
                ) {
                    Icon(
                        painter = painterResource(
                            id = if (isFavorite) R.drawable.ic_ui_bookmark_filled
                            else R.drawable.ic_ui_bookmark_border
                        ),
                        contentDescription = if (isFavorite) "Remove from favourites" else "Save to favourites",
                        tint = if (isFavorite) ShinobiTokens.MutedGold else ShinobiTokens.TextPrimary,
                        modifier = Modifier
                            .padding(6.dp)
                            .size(16.dp)
                    )
                }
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
                val metaLine = buildString {
                    if (item.transformation.isNotBlank()) {
                        append(item.transformation)
                        append(" · ")
                    }
                    append(item.dimensionsLabel)
                }
                Text(
                    text = metaLine,
                    style = MaterialTheme.typography.labelSmall,
                    color = ShinobiTokens.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
