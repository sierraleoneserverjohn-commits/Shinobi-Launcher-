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
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.theme.ShinobiThemePack
import com.shinobi.launcher.ui.designsystem.ShinobiEmptyState
import com.shinobi.launcher.ui.designsystem.ShinobiThemeCard
import com.shinobi.launcher.ui.designsystem.ShinobiTokens
import com.shinobi.launcher.ui.state.LauncherUiState

private enum class ThemeCategoryFilter(val label: String) {
    ALL("All"),
    NARUTO("Naruto"),
    INSTALLED("Installed"),
    SAVED("Saved")
}

/**
 * Screen 2: Themes
 * Dedicated character theme gallery with working search, category filters,
 * availability status, save toggle, and tap-through to ThemeDetailScreen.
 */
@Composable
fun ThemesScreen(
    uiState: LauncherUiState,
    onOpenThemeDetail: (ShinobiThemePack) -> Unit,
    onToggleSave: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ThemeCategoryFilter.ALL) }

    val filteredPacks = remember(uiState.availableThemes, uiState.settings.savedThemeIds, searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        uiState.availableThemes.filter { pack ->
            val categoryMatch = when (selectedCategory) {
                ThemeCategoryFilter.ALL -> true
                ThemeCategoryFilter.NARUTO -> pack.characterName.equals("Naruto", ignoreCase = true)
                ThemeCategoryFilter.INSTALLED -> true // V1 packs are built-in
                ThemeCategoryFilter.SAVED -> uiState.settings.savedThemeIds.contains(pack.themeId)
            }
            val queryMatch = q.isEmpty() ||
                pack.characterName.lowercase().contains(q) ||
                pack.transformationName.lowercase().contains(q) ||
                pack.description.lowercase().contains(q)
            categoryMatch && queryMatch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShinobiTokens.BgObsidian)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ShinobiTokens.ScreenHorizontalPadding, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Themes",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = ShinobiTokens.TextPrimary
                )
                Text(
                    text = "${uiState.availableThemes.size} available edition in Version 1",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ShinobiTokens.TextMuted
                )
            }

            // Search bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(ShinobiTokens.RadiusMedium),
                color = ShinobiTokens.SurfaceCard,
                border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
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
                                text = "Search characters or transformations...",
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
                            modifier = Modifier.fillMaxWidth()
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

            // Category filter tabs
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeCategoryFilter.entries.forEach { cat ->
                    val selected = cat == selectedCategory
                    Surface(
                        modifier = Modifier.clickable { selectedCategory = cat },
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
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        if (filteredPacks.isEmpty()) {
            ShinobiEmptyState(
                title = "No matching themes",
                message = "Try clearing your search or switching category filters.",
                actionLabel = "Reset filters",
                onActionClick = {
                    searchQuery = ""
                    selectedCategory = ThemeCategoryFilter.ALL
                }
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = ShinobiTokens.ScreenHorizontalPadding,
                    vertical = 8.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredPacks, key = { it.themeId }) { pack ->
                    ShinobiThemeCard(
                        pack = pack,
                        isActive = pack.themeId == uiState.activeTheme.themeId,
                        isSaved = uiState.settings.savedThemeIds.contains(pack.themeId),
                        onOpenDetails = { onOpenThemeDetail(pack) },
                        onToggleSave = { onToggleSave(pack.themeId) }
                    )
                }

                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(ShinobiTokens.RadiusLarge),
                        color = ShinobiTokens.BgCharcoal,
                        border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Future Shinobi Editions",
                                style = MaterialTheme.typography.titleMedium,
                                color = ShinobiTokens.TextPrimary
                            )
                            Text(
                                text = "Version 1 ships exclusively with Naruto Sage Mode. New theme packs are added independently through ThemePackRegistry once real artwork and configs are ready.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ShinobiTokens.TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}
