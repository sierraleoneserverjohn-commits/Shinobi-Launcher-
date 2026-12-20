package com.shinobi.launcher.ui.hub

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shinobi.launcher.R
import com.shinobi.launcher.theme.AnimeCollection
import com.shinobi.launcher.theme.ShinobiThemePack
import com.shinobi.launcher.theme.ThemePackRegistry
import com.shinobi.launcher.ui.designsystem.ShinobiArtworkContainer
import com.shinobi.launcher.ui.designsystem.ShinobiFullLogo
import com.shinobi.launcher.ui.designsystem.ShinobiPosterCard
import com.shinobi.launcher.ui.designsystem.ShinobiPrimaryButton
import com.shinobi.launcher.ui.designsystem.ShinobiSecondaryButton
import com.shinobi.launcher.ui.designsystem.ShinobiSectionHeader
import com.shinobi.launcher.ui.designsystem.ShinobiTokens
import com.shinobi.launcher.ui.state.LauncherUiState

/**
 * Screen 1: Discover — Multi-anime launcher platform home screen for Shinobi Launcher.
 *
 * Sections:
 *  A. Brand Hero ("Your Home. Your Shinobi World.")
 *  B. Active Launcher (current active theme with Preview + Customize)
 *  C. Explore Anime Collections (available collections + tasteful Coming Soon cards)
 *  D. Recently Viewed & Saved (real DataStore-backed items only, never duplicated)
 */
@Composable
fun DiscoverScreen(
    uiState: LauncherUiState,
    onExploreThemes: () -> Unit,
    onOpenCollection: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenThemeDetail: (ShinobiThemePack) -> Unit,
    onPreviewTheme: (ShinobiThemePack) -> Unit,
    onCustomizeActiveTheme: () -> Unit,
    onToggleSave: (String) -> Unit
) {
    val activePack = uiState.activeTheme
    val collections = remember { ThemePackRegistry.collections }

    val savedPacks = remember(uiState.availableThemes, uiState.settings.savedThemeIds) {
        uiState.availableThemes.filter { uiState.settings.savedThemeIds.contains(it.themeId) }
    }
    val recentlyViewedPacks = remember(uiState.availableThemes, uiState.settings.recentlyViewedThemeIds) {
        uiState.settings.recentlyViewedThemeIds
            .distinct()
            .mapNotNull { id -> uiState.availableThemes.firstOrNull { it.themeId == id } }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ShinobiTokens.BgObsidian),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(26.dp)
    ) {
        // A. Brand Hero
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(388.dp)
            ) {
                ShinobiArtworkContainer(
                    assetPath = activePack.assets.themePreviewWallpaperAssetPath,
                    slotLabel = "Shinobi Launcher",
                    dimensionsHint = "Your Home. Your Shinobi World.",
                    contentDescription = "Shinobi Launcher showcase artwork",
                    accentColor = ShinobiTokens.ChakraOrange,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to ShinobiTokens.BgObsidian.copy(alpha = 0.78f),
                                0.34f to ShinobiTokens.BgObsidian.copy(alpha = 0.24f),
                                0.68f to ShinobiTokens.BgObsidian.copy(alpha = 0.74f),
                                1.0f to ShinobiTokens.BgObsidian
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = ShinobiTokens.ScreenHorizontalPadding, vertical = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Compact brand top bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ShinobiFullLogo(emblemSize = 30.dp, horizontal = true, showTagline = false)
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(ShinobiTokens.BgObsidian.copy(alpha = 0.56f))
                                .clickable(onClick = onOpenSearch),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_ui_search),
                                contentDescription = "Search themes",
                                tint = ShinobiTokens.TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Platform brand identity + actions
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "SHINOBI LAUNCHER",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.6.sp
                            ),
                            color = ShinobiTokens.MutedGold
                        )
                        Text(
                            text = "Your Home. Your Shinobi World.",
                            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                            color = ShinobiTokens.TextPrimary
                        )
                        Text(
                            text = "Transform your Android experience with immersive anime launcher themes.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ShinobiTokens.TextSecondary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            ShinobiPrimaryButton(
                                label = "Explore Themes",
                                onClick = onExploreThemes
                            )
                            ShinobiSecondaryButton(
                                label = "Preview Home",
                                onClick = { onPreviewTheme(activePack) }
                            )
                        }
                    }
                }
            }
        }

        // B. Active Launcher
        item {
            Column(
                modifier = Modifier.padding(horizontal = ShinobiTokens.ScreenHorizontalPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShinobiSectionHeader(title = "Active Launcher")
                ActiveLauncherCard(
                    pack = activePack,
                    isDefaultHome = uiState.isDefaultHome,
                    onOpenDetails = { onOpenThemeDetail(activePack) },
                    onPreview = { onPreviewTheme(activePack) },
                    onCustomize = onCustomizeActiveTheme
                )
            }
        }

        // C. Explore Anime Collections
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ShinobiSectionHeader(
                    title = "Explore Anime Collections",
                    actionLabel = "All themes",
                    onActionClick = onExploreThemes,
                    modifier = Modifier.padding(horizontal = ShinobiTokens.ScreenHorizontalPadding)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = ShinobiTokens.ScreenHorizontalPadding),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(collections, key = { it.id }) { collection ->
                        val count = remember(collection.id) {
                            ThemePackRegistry.packsInCollection(collection.id).size
                        }
                        AnimeCollectionCard(
                            collection = collection,
                            editionCount = count,
                            onClick = {
                                if (collection.isAvailable) {
                                    onOpenCollection(collection.id)
                                }
                            }
                        )
                    }
                }
            }
        }

        // D. Saved & Recently Viewed (real user state only, no duplicates)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ShinobiSectionHeader(
                    title = "Saved & Recently Viewed",
                    modifier = Modifier.padding(horizontal = ShinobiTokens.ScreenHorizontalPadding)
                )

                if (savedPacks.isEmpty() && recentlyViewedPacks.isEmpty()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = ShinobiTokens.ScreenHorizontalPadding),
                        shape = RoundedCornerShape(ShinobiTokens.RadiusLarge),
                        color = ShinobiTokens.SurfaceCard,
                        border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "No saved or recent themes yet",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = ShinobiTokens.TextPrimary
                                )
                                Text(
                                    text = "Themes you open or bookmark will appear here.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ShinobiTokens.TextMuted
                                )
                            }
                            Text(
                                text = "Browse",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = ShinobiTokens.MutedGold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onExploreThemes)
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                } else {
                    val combinedRecent = remember(savedPacks, recentlyViewedPacks) {
                        (recentlyViewedPacks + savedPacks).distinctBy { it.themeId }
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = ShinobiTokens.ScreenHorizontalPadding),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(combinedRecent, key = { "recent_saved_${it.themeId}" }) { pack ->
                            ShinobiPosterCard(
                                pack = pack,
                                isActive = pack.themeId == activePack.themeId,
                                isSaved = uiState.settings.savedThemeIds.contains(pack.themeId),
                                onOpenDetails = { onOpenThemeDetail(pack) },
                                onToggleSave = { onToggleSave(pack.themeId) },
                                modifier = Modifier.width(156.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveLauncherCard(
    pack: ShinobiThemePack,
    isDefaultHome: Boolean,
    onOpenDetails: () -> Unit,
    onPreview: () -> Unit,
    onCustomize: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(ShinobiTokens.RadiusCard),
        color = ShinobiTokens.SurfaceCard,
        border = BorderStroke(1.dp, ShinobiTokens.BorderStrong)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenDetails),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShinobiArtworkContainer(
                    assetPath = pack.assets.heroCharacterCutoutAssetPath,
                    slotLabel = pack.characterName,
                    dimensionsHint = pack.transformationName,
                    contentDescription = pack.editionTitle,
                    accentColor = pack.palette.primaryAccent,
                    modifier = Modifier
                        .width(72.dp)
                        .height(92.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_ui_check_circle),
                            contentDescription = null,
                            tint = ShinobiTokens.StatusSuccess,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Active edition",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = ShinobiTokens.StatusSuccess
                        )
                    }
                    Text(
                        text = "${pack.characterName} — ${pack.transformationName}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = ShinobiTokens.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Collection: ${pack.collectionName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ShinobiTokens.MutedGold
                    )
                    Text(
                        text = if (isDefaultHome) {
                            "Set as your default Android Home app."
                        } else {
                            "Ready to preview before setting as default Home."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = ShinobiTokens.TextMuted,
                        maxLines = 2
                    )
                }
            }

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
                    label = "Customize",
                    onClick = onCustomize,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AnimeCollectionCard(
    collection: AnimeCollection,
    editionCount: Int,
    onClick: () -> Unit
) {
    val accent = Color(collection.accentHex)

    Surface(
        modifier = Modifier
            .width(if (collection.isAvailable) 204.dp else 160.dp)
            .height(142.dp)
            .clip(RoundedCornerShape(ShinobiTokens.RadiusLarge))
            .then(if (collection.isAvailable) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(ShinobiTokens.RadiusLarge),
        color = ShinobiTokens.SurfaceCard,
        border = BorderStroke(
            width = 1.dp,
            color = if (collection.isAvailable) accent.copy(alpha = 0.45f) else ShinobiTokens.BorderHairline
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (collection.isAvailable && !collection.previewAssetPath.isNullOrBlank()) {
                ShinobiArtworkContainer(
                    assetPath = collection.previewAssetPath,
                    slotLabel = collection.name,
                    dimensionsHint = collection.subtitle,
                    contentDescription = "${collection.name} theme collection",
                    accentColor = accent,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to ShinobiTokens.BgObsidian.copy(alpha = 0.30f),
                                0.55f to ShinobiTokens.BgObsidian.copy(alpha = 0.45f),
                                1f to ShinobiTokens.BgObsidian.copy(alpha = 0.94f)
                            )
                        )
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to accent.copy(alpha = 0.14f),
                                0.65f to ShinobiTokens.BgCharcoal,
                                1f to ShinobiTokens.BgObsidian
                            )
                        )
                )
                Canvas(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(14.dp)
                        .size(44.dp)
                ) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val r = size.minDimension * 0.40f
                    drawCircle(
                        color = accent.copy(alpha = 0.28f),
                        radius = r,
                        center = center,
                        style = Stroke(width = 1.6.dp.toPx())
                    )
                    drawLine(
                        color = accent.copy(alpha = 0.48f),
                        start = Offset(center.x - r * 0.6f, center.y),
                        end = Offset(center.x + r * 0.6f, center.y),
                        strokeWidth = 1.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            // Quiet status label
            Text(
                text = if (collection.isAvailable) {
                    "Available · $editionCount ${if (editionCount == 1) "edition" else "editions"}"
                } else {
                    "Coming Soon"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = if (collection.isAvailable) ShinobiTokens.StatusSuccess else ShinobiTokens.TextMuted,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            )

            // Bottom title
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = collection.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = ShinobiTokens.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = collection.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (collection.isAvailable) ShinobiTokens.MutedGold else ShinobiTokens.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
