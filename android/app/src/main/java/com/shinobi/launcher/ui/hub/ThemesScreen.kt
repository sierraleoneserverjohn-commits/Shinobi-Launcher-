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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.R
import com.shinobi.launcher.theme.ShinobiThemePack
import com.shinobi.launcher.theme.ThemePackRegistry
import com.shinobi.launcher.ui.designsystem.ShinobiArtworkContainer
import com.shinobi.launcher.ui.designsystem.ShinobiEmptyState
import com.shinobi.launcher.ui.designsystem.ShinobiPrimaryButton
import com.shinobi.launcher.ui.designsystem.ShinobiSecondaryButton
import com.shinobi.launcher.ui.designsystem.ShinobiTokens
import com.shinobi.launcher.ui.state.LauncherUiState

private const val FILTER_ALL = "all"
private const val FILTER_ACTIVE = "active"
private const val FILTER_SAVED = "saved"

private data class ThemeFilterChip(
    val id: String,
    val label: String
)

/**
 * Screen 2: Themes — Multi-anime theme collection browser.
 *
 * Shows only real bundled theme editions with live Preview, Details, Save, and Active
 * status, grouped by anime collection from [ThemePackRegistry]. Never displays fake
 * downloadable or selectable placeholder transformation cards.
 */
@Composable
fun ThemesScreen(
    uiState: LauncherUiState,
    autoFocusSearch: Boolean = false,
    onSearchFocusedConsumed: () -> Unit = {},
    initialCollectionId: String? = null,
    onCollectionFilterConsumed: () -> Unit = {},
    onOpenThemeDetail: (ShinobiThemePack) -> Unit,
    onPreviewTheme: (ShinobiThemePack) -> Unit,
    onToggleSave: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilterId by remember { mutableStateOf(FILTER_ALL) }
    val searchFocusRequester = remember { FocusRequester() }

    val filterChips = remember {
        buildList {
            add(ThemeFilterChip(FILTER_ALL, "All"))
            ThemePackRegistry.availableCollections.forEach { collection ->
                add(ThemeFilterChip("collection:${collection.id}", collection.name))
            }
            add(ThemeFilterChip(FILTER_ACTIVE, "Active"))
            add(ThemeFilterChip(FILTER_SAVED, "Saved"))
        }
    }

    LaunchedEffect(autoFocusSearch) {
        if (autoFocusSearch) {
            runCatching { searchFocusRequester.requestFocus() }
            onSearchFocusedConsumed()
        }
    }

    LaunchedEffect(initialCollectionId) {
        if (!initialCollectionId.isNullOrBlank()) {
            selectedFilterId = "collection:$initialCollectionId"
            onCollectionFilterConsumed()
        }
    }

    val filteredPacks = remember(
        uiState.availableThemes,
        uiState.activeTheme.themeId,
        uiState.settings.savedThemeIds,
        searchQuery,
        selectedFilterId
    ) {
        val q = searchQuery.trim().lowercase()
        uiState.availableThemes.filter { pack ->
            val filterMatch = when {
                selectedFilterId == FILTER_ALL -> true
                selectedFilterId == FILTER_ACTIVE -> pack.themeId == uiState.activeTheme.themeId
                selectedFilterId == FILTER_SAVED -> uiState.settings.savedThemeIds.contains(pack.themeId)
                selectedFilterId.startsWith("collection:") -> {
                    val colId = selectedFilterId.removePrefix("collection:")
                    pack.collectionId.equals(colId, ignoreCase = true)
                }
                else -> true
            }
            val queryMatch = q.isEmpty() ||
                pack.collectionName.lowercase().contains(q) ||
                pack.characterName.lowercase().contains(q) ||
                pack.transformationName.lowercase().contains(q) ||
                pack.editionTitle.lowercase().contains(q)
            filterMatch && queryMatch
        }
    }

    val groupedByCollection = remember(filteredPacks) {
        filteredPacks.groupBy { it.collectionId to it.collectionName }
    }

    val upcomingCollections = remember {
        ThemePackRegistry.collections.filterNot { it.isAvailable }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShinobiTokens.BgObsidian)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        // Header + search + anime collection filter chips
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = ShinobiTokens.ScreenHorizontalPadding),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Themes",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = ShinobiTokens.TextPrimary
                )
                Text(
                    text = "Anime collections & launcher editions",
                    style = MaterialTheme.typography.labelSmall,
                    color = ShinobiTokens.TextMuted
                )
            }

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
                        painter = painterResource(id = R.drawable.ic_ui_search),
                        contentDescription = null,
                        tint = ShinobiTokens.MutedGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search anime collections or themes...",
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
                            painter = painterResource(id = R.drawable.ic_ui_close),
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
                items(filterChips, key = { it.id }) { chip ->
                    val selected = chip.id == selectedFilterId
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedFilterId = chip.id },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) ShinobiTokens.ChakraOrange else ShinobiTokens.SurfaceCard,
                        border = BorderStroke(
                            1.dp,
                            if (selected) ShinobiTokens.ChakraOrange else ShinobiTokens.BorderHairline
                        )
                    ) {
                        Text(
                            text = chip.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) ShinobiTokens.TextPrimary else ShinobiTokens.TextSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        if (filteredPacks.isEmpty()) {
            ShinobiEmptyState(
                title = "No matching themes",
                message = "Clear your search or switch back to all anime collections.",
                actionLabel = "Reset filters",
                onActionClick = {
                    searchQuery = ""
                    selectedFilterId = FILTER_ALL
                }
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = ShinobiTokens.ScreenHorizontalPadding,
                    end = ShinobiTokens.ScreenHorizontalPadding,
                    top = 8.dp,
                    bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                groupedByCollection.forEach { (key, packs) ->
                    val (_, collectionName) = key
                    item(key = "header_${key.first}") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$collectionName Collection",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = ShinobiTokens.TextPrimary
                            )
                            Text(
                                text = "${packs.size} ${if (packs.size == 1) "edition" else "editions"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ShinobiTokens.MutedGold
                            )
                        }
                    }

                    items(packs, key = { it.themeId }) { pack ->
                        CollectionThemeCard(
                            pack = pack,
                            isActive = pack.themeId == uiState.activeTheme.themeId,
                            isSaved = uiState.settings.savedThemeIds.contains(pack.themeId),
                            onOpenDetails = { onOpenThemeDetail(pack) },
                            onPreview = { onPreviewTheme(pack) },
                            onToggleSave = { onToggleSave(pack.themeId) }
                        )
                    }
                }

                // Single honest non-clickable roadmap footer when browsing All
                if (selectedFilterId == FILTER_ALL && searchQuery.isBlank() && upcomingCollections.isNotEmpty()) {
                    item(key = "upcoming_footer") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(ShinobiTokens.RadiusLarge),
                            color = ShinobiTokens.BgCharcoal,
                            border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "More Anime Collections Coming Soon",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = ShinobiTokens.TextPrimary
                                )
                                Text(
                                    text = "Shinobi Launcher is built to expand with new anime franchises and editions. Only released themes are listed above.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ShinobiTokens.TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CollectionThemeCard(
    pack: ShinobiThemePack,
    isActive: Boolean,
    isSaved: Boolean,
    onOpenDetails: () -> Unit,
    onPreview: () -> Unit,
    onToggleSave: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(ShinobiTokens.RadiusCard))
            .clickable(onClick = onOpenDetails),
        shape = RoundedCornerShape(ShinobiTokens.RadiusCard),
        color = ShinobiTokens.SurfaceCard,
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) ShinobiTokens.MutedGold.copy(alpha = 0.55f) else ShinobiTokens.BorderHairline
        )
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.42f)
            ) {
                ShinobiArtworkContainer(
                    assetPath = pack.assets.themePreviewHeroAssetPath,
                    slotLabel = pack.characterName,
                    dimensionsHint = pack.transformationName,
                    contentDescription = pack.editionTitle,
                    accentColor = pack.palette.primaryAccent,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to ShinobiTokens.BgObsidian.copy(alpha = 0.32f),
                                0.45f to Color.Transparent,
                                1f to ShinobiTokens.BgObsidian.copy(alpha = 0.94f)
                            )
                        )
                )

                // Top status + bookmark toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ShinobiTokens.BgObsidian.copy(alpha = 0.62f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        if (isActive) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_ui_check_circle),
                                contentDescription = null,
                                tint = ShinobiTokens.StatusSuccess,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = if (isActive) "Active edition" else "Built-in · Ready",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isActive) ShinobiTokens.StatusSuccess else ShinobiTokens.TextPrimary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(ShinobiTokens.BgObsidian.copy(alpha = 0.58f))
                            .clickable(onClick = onToggleSave),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(
                                id = if (isSaved) R.drawable.ic_ui_bookmark_filled else R.drawable.ic_ui_bookmark_border
                            ),
                            contentDescription = if (isSaved) "Remove from Saved" else "Save theme",
                            tint = if (isSaved) ShinobiTokens.MutedGold else ShinobiTokens.TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Bottom title overlay
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = pack.collectionName.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = ShinobiTokens.MutedGold
                    )
                    Text(
                        text = "${pack.characterName} — ${pack.transformationName}",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = ShinobiTokens.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = pack.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ShinobiTokens.TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ShinobiSecondaryButton(
                        label = "Preview",
                        onClick = onPreview,
                        modifier = Modifier.weight(1f)
                    )
                    ShinobiPrimaryButton(
                        label = if (isActive) "View Edition" else "Details",
                        onClick = onOpenDetails,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
