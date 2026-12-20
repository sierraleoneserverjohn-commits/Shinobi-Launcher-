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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.theme.ShinobiThemePack
import com.shinobi.launcher.ui.designsystem.ShinobiEmptyState
import com.shinobi.launcher.ui.designsystem.ShinobiPosterCard
import com.shinobi.launcher.ui.designsystem.ShinobiTokens
import com.shinobi.launcher.ui.designsystem.ShinobiUpcomingCrestCard
import com.shinobi.launcher.ui.state.LauncherUiState

private enum class ThemeCategoryFilter(val label: String) {
    ALL("All"),
    NARUTO("Naruto"),
    UCHIHA("Uchiha"),
    LEGACY("Legacy"),
    INSTALLED("Installed"),
    SAVED("Saved")
}

private data class RoadmapGridItem(
    val id: String,
    val character: String,
    val transformation: String,
    val category: ThemeCategoryFilter,
    val accent: Color,
    val surfaceTop: Color
)

private val ROADMAP_GRID_ITEMS = listOf(
    RoadmapGridItem("naruto_six_paths", "Naruto Uzumaki", "Six Paths Sage Mode", ThemeCategoryFilter.NARUTO, Color(0xFFE5A93C), Color(0xFF281F10)),
    RoadmapGridItem("naruto_kurama", "Naruto Uzumaki", "Nine-Tails / Kurama Mode", ThemeCategoryFilter.NARUTO, Color(0xFFE04D1F), Color(0xFF2C130C)),
    RoadmapGridItem("naruto_hokage", "Naruto Uzumaki", "Hokage", ThemeCategoryFilter.NARUTO, Color(0xFFD97736), Color(0xFF24160E)),
    RoadmapGridItem("sasuke_sharingan", "Sasuke Uchiha", "Sharingan", ThemeCategoryFilter.UCHIHA, Color(0xFFC43737), Color(0xFF250E12)),
    RoadmapGridItem("sasuke_ems", "Sasuke Uchiha", "Eternal Mangekyo Sharingan", ThemeCategoryFilter.UCHIHA, Color(0xFFB8344B), Color(0xFF240E15)),
    RoadmapGridItem("sasuke_rinnegan", "Sasuke Uchiha", "Rinnegan", ThemeCategoryFilter.UCHIHA, Color(0xFF8370B3), Color(0xFF1A1527)),
    RoadmapGridItem("madara_ten_tails", "Madara Uchiha", "Ten-Tails", ThemeCategoryFilter.UCHIHA, Color(0xFF9E3232), Color(0xFF1F0D0F)),
    RoadmapGridItem("itachi_akatsuki", "Itachi Uchiha", "Akatsuki", ThemeCategoryFilter.UCHIHA, Color(0xFFB83434), Color(0xFF210C0F)),
    RoadmapGridItem("minato_yellow_flash", "Minato Namikaze", "Yellow Flash", ThemeCategoryFilter.LEGACY, Color(0xFFE5C05C), Color(0xFF241E0F)),
    RoadmapGridItem("kakashi_hatake", "Kakashi Hatake", "Copy Ninja", ThemeCategoryFilter.LEGACY, Color(0xFF6B8CA6), Color(0xFF111A24))
)

/**
 * Screen 2: Themes — Responsive two-column artwork gallery with search
 * and horizontally scrolling category chips.
 */
@Composable
fun ThemesScreen(
    uiState: LauncherUiState,
    autoFocusSearch: Boolean = false,
    onSearchFocusedConsumed: () -> Unit = {},
    onOpenThemeDetail: (ShinobiThemePack) -> Unit,
    onToggleSave: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ThemeCategoryFilter.ALL) }
    val searchFocusRequester = remember { FocusRequester() }

    LaunchedEffect(autoFocusSearch) {
        if (autoFocusSearch) {
            runCatching { searchFocusRequester.requestFocus() }
            onSearchFocusedConsumed()
        }
    }

    val filteredPacks = remember(uiState.availableThemes, uiState.settings.savedThemeIds, searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        uiState.availableThemes.filter { pack ->
            val categoryMatch = when (selectedCategory) {
                ThemeCategoryFilter.ALL -> true
                ThemeCategoryFilter.NARUTO -> pack.characterName.equals("Naruto", ignoreCase = true)
                ThemeCategoryFilter.UCHIHA, ThemeCategoryFilter.LEGACY -> false
                ThemeCategoryFilter.INSTALLED -> true
                ThemeCategoryFilter.SAVED -> uiState.settings.savedThemeIds.contains(pack.themeId)
            }
            val queryMatch = q.isEmpty() ||
                pack.characterName.lowercase().contains(q) ||
                pack.transformationName.lowercase().contains(q)
            categoryMatch && queryMatch
        }
    }

    val filteredRoadmap = remember(searchQuery, selectedCategory) {
        if (selectedCategory == ThemeCategoryFilter.INSTALLED || selectedCategory == ThemeCategoryFilter.SAVED) {
            emptyList()
        } else {
            val q = searchQuery.trim().lowercase()
            ROADMAP_GRID_ITEMS.filter { item ->
                val catMatch = selectedCategory == ThemeCategoryFilter.ALL || item.category == selectedCategory
                val queryMatch = q.isEmpty() ||
                    item.character.lowercase().contains(q) ||
                    item.transformation.lowercase().contains(q)
                catMatch && queryMatch
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShinobiTokens.BgObsidian)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        // Compact header + search + horizontal category chips
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Themes",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = ShinobiTokens.TextPrimary,
                modifier = Modifier.padding(horizontal = ShinobiTokens.ScreenHorizontalPadding)
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ShinobiTokens.ScreenHorizontalPadding),
                shape = RoundedCornerShape(ShinobiTokens.RadiusMedium),
                color = ShinobiTokens.SurfaceCard,
                border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = ShinobiTokens.MutedGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search characters...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ShinobiTokens.TextMuted
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = ShinobiTokens.TextPrimary),
                            cursorBrush = SolidColor(ShinobiTokens.ChakraOrange),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(searchFocusRequester)
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Clear search",
                            tint = ShinobiTokens.TextSecondary,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { searchQuery = "" }
                        )
                    }
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = ShinobiTokens.ScreenHorizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ThemeCategoryFilter.entries) { cat ->
                    val selected = cat == selectedCategory
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedCategory = cat },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) ShinobiTokens.ChakraOrange else ShinobiTokens.SurfaceCard,
                        border = BorderStroke(
                            1.dp,
                            if (selected) ShinobiTokens.ChakraOrange else ShinobiTokens.BorderHairline
                        )
                    ) {
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) ShinobiTokens.TextPrimary else ShinobiTokens.TextSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        if (filteredPacks.isEmpty() && filteredRoadmap.isEmpty()) {
            ShinobiEmptyState(
                title = "No matching themes",
                message = "Clear your search or choose another category.",
                actionLabel = "Reset filters",
                onActionClick = {
                    searchQuery = ""
                    selectedCategory = ThemeCategoryFilter.ALL
                }
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = ShinobiTokens.ScreenHorizontalPadding,
                    end = ShinobiTokens.ScreenHorizontalPadding,
                    top = 6.dp,
                    bottom = 24.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredPacks, key = { it.themeId }) { pack ->
                    ShinobiPosterCard(
                        pack = pack,
                        isActive = pack.themeId == uiState.activeTheme.themeId,
                        isSaved = uiState.settings.savedThemeIds.contains(pack.themeId),
                        onOpenDetails = { onOpenThemeDetail(pack) },
                        onToggleSave = { onToggleSave(pack.themeId) }
                    )
                }

                items(filteredRoadmap, key = { it.id }) { item ->
                    ShinobiUpcomingCrestCard(
                        characterName = item.character,
                        transformationName = item.transformation,
                        accentColor = item.accent,
                        surfaceTop = item.surfaceTop
                    )
                }
            }
        }
    }
}
