package com.shinobi.launcher.ui.hub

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.theme.ShinobiThemePack
import com.shinobi.launcher.ui.designsystem.ShinobiArtworkContainer
import com.shinobi.launcher.ui.designsystem.ShinobiFullLogo
import com.shinobi.launcher.ui.designsystem.ShinobiPosterCard
import com.shinobi.launcher.ui.designsystem.ShinobiPrimaryButton
import com.shinobi.launcher.ui.designsystem.ShinobiSectionHeader
import com.shinobi.launcher.ui.designsystem.ShinobiTokens
import com.shinobi.launcher.ui.designsystem.ShinobiUpcomingCrestCard
import com.shinobi.launcher.ui.state.LauncherUiState

private data class UpcomingPreview(
    val id: String,
    val character: String,
    val transformation: String,
    val accent: Color,
    val surfaceTop: Color
)

private val UPCOMING_TRANSFORMATIONS = listOf(
    UpcomingPreview("naruto_six_paths", "Naruto Uzumaki", "Six Paths Sage Mode", Color(0xFFE5A93C), Color(0xFF281F10)),
    UpcomingPreview("naruto_kurama", "Naruto Uzumaki", "Nine-Tails / Kurama Mode", Color(0xFFE04D1F), Color(0xFF2C130C)),
    UpcomingPreview("naruto_hokage", "Naruto Uzumaki", "Hokage", Color(0xFFD97736), Color(0xFF24160E)),
    UpcomingPreview("sasuke_sharingan", "Sasuke Uchiha", "Sharingan", Color(0xFFC43737), Color(0xFF250E12)),
    UpcomingPreview("sasuke_ems", "Sasuke Uchiha", "Eternal Mangekyo Sharingan", Color(0xFFB8344B), Color(0xFF240E15)),
    UpcomingPreview("sasuke_rinnegan", "Sasuke Uchiha", "Rinnegan", Color(0xFF8370B3), Color(0xFF1A1527)),
    UpcomingPreview("madara_ten_tails", "Madara Uchiha", "Ten-Tails", Color(0xFF9E3232), Color(0xFF1F0D0F)),
    UpcomingPreview("itachi_akatsuki", "Itachi Uchiha", "Akatsuki", Color(0xFFB83434), Color(0xFF210C0F)),
    UpcomingPreview("minato_yellow_flash", "Minato Namikaze", "Yellow Flash", Color(0xFFE5C05C), Color(0xFF241E0F)),
    UpcomingPreview("kakashi_hatake", "Kakashi Hatake", "Copy Ninja", Color(0xFF6B8CA6), Color(0xFF111A24))
)

/**
 * Screen 1: Discover — Artwork-first editorial home inspired by Zedge and Niagara.
 * Clean compact top bar (emblem + search), edge-to-edge hero, and horizontal collections.
 */
@Composable
fun DiscoverScreen(
    uiState: LauncherUiState,
    onExploreThemes: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenThemeDetail: (ShinobiThemePack) -> Unit,
    onToggleSave: (String) -> Unit,
    onOpenHomeLauncher: () -> Unit
) {
    val featuredPack = uiState.activeTheme
    val recentlyViewedPacks = uiState.settings.recentlyViewedThemeIds
        .mapNotNull { id -> uiState.availableThemes.firstOrNull { it.themeId == id } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ShinobiTokens.BgObsidian),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(26.dp)
    ) {
        // Edge-to-edge cinematic hero
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(396.dp)
            ) {
                ShinobiArtworkContainer(
                    assetPath = "themes/naruto_sage_mode/naruto_sage_hero.webp",
                    slotLabel = "Naruto Uzumaki — Sage Mode",
                    dimensionsHint = "naruto_sage_hero.webp",
                    contentDescription = "Naruto Uzumaki in Sage Mode hero artwork",
                    accentColor = ShinobiTokens.ChakraOrange,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to ShinobiTokens.BgObsidian.copy(alpha = 0.68f),
                                0.36f to ShinobiTokens.BgObsidian.copy(alpha = 0.14f),
                                0.72f to ShinobiTokens.BgObsidian.copy(alpha = 0.68f),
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
                    // Compact top bar: brand mark + functional search trigger
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ShinobiFullLogo(emblemSize = 32.dp, horizontal = true, showTagline = false)
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(ShinobiTokens.BgObsidian.copy(alpha = 0.48f))
                                .clickable(onClick = onOpenSearch),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "Search themes",
                                tint = ShinobiTokens.TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Minimal hero headline + subtitle + primary action
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Sage Mode Edition",
                            style = MaterialTheme.typography.labelMedium,
                            color = ShinobiTokens.MutedGold
                        )
                        Text(
                            text = "Awaken Your Shinobi World.",
                            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                            color = ShinobiTokens.TextPrimary
                        )
                        Text(
                            text = "Curated dark character editions for Android.",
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
                            Text(
                                text = "Preview Home",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                color = ShinobiTokens.TextPrimary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onOpenHomeLauncher)
                                    .padding(horizontal = 12.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }

        // Featured Shinobi — Horizontal Collection
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ShinobiSectionHeader(
                    title = "Featured Shinobi",
                    actionLabel = "See all",
                    onActionClick = onExploreThemes,
                    modifier = Modifier.padding(horizontal = ShinobiTokens.ScreenHorizontalPadding)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = ShinobiTokens.ScreenHorizontalPadding),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        ShinobiPosterCard(
                            pack = featuredPack,
                            isActive = true,
                            isSaved = uiState.settings.savedThemeIds.contains(featuredPack.themeId),
                            onOpenDetails = { onOpenThemeDetail(featuredPack) },
                            onToggleSave = { onToggleSave(featuredPack.themeId) },
                            modifier = Modifier.width(168.dp)
                        )
                    }
                    items(UPCOMING_TRANSFORMATIONS.take(3), key = { "feat_${it.id}" }) { upcoming ->
                        ShinobiUpcomingCrestCard(
                            characterName = upcoming.character,
                            transformationName = upcoming.transformation,
                            accentColor = upcoming.accent,
                            surfaceTop = upcoming.surfaceTop,
                            modifier = Modifier.width(156.dp)
                        )
                    }
                }
            }
        }

        // Popular Transformations — Horizontal Collection
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ShinobiSectionHeader(
                    title = "Popular Transformations",
                    modifier = Modifier.padding(horizontal = ShinobiTokens.ScreenHorizontalPadding)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = ShinobiTokens.ScreenHorizontalPadding),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(UPCOMING_TRANSFORMATIONS.drop(2), key = { "pop_${it.id}" }) { upcoming ->
                        ShinobiUpcomingCrestCard(
                            characterName = upcoming.character,
                            transformationName = upcoming.transformation,
                            accentColor = upcoming.accent,
                            surfaceTop = upcoming.surfaceTop,
                            modifier = Modifier.width(142.dp)
                        )
                    }
                }
            }
        }

        // New Releases — Wide artwork strip
        item {
            Column(
                modifier = Modifier.padding(horizontal = ShinobiTokens.ScreenHorizontalPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShinobiSectionHeader(title = "New Releases")
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(ShinobiTokens.RadiusCard))
                        .clickable { onOpenThemeDetail(featuredPack) },
                    shape = RoundedCornerShape(ShinobiTokens.RadiusCard),
                    color = ShinobiTokens.SurfaceCard
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        ShinobiArtworkContainer(
                            assetPath = "themes/naruto_sage_mode/naruto_sage_banner.webp",
                            slotLabel = "Naruto Uzumaki — Sage Mode",
                            dimensionsHint = "naruto_sage_banner.webp",
                            contentDescription = "New release Naruto Uzumaki Sage Mode",
                            accentColor = featuredPack.palette.secondaryAccent,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        0f to ShinobiTokens.BgObsidian.copy(alpha = 0.88f),
                                        0.65f to ShinobiTokens.BgObsidian.copy(alpha = 0.42f),
                                        1f to Color.Transparent
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Version 1 Launch",
                                style = MaterialTheme.typography.labelSmall,
                                color = ShinobiTokens.MutedGold
                            )
                            Text(
                                text = featuredPack.characterName,
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = ShinobiTokens.TextPrimary
                            )
                            Text(
                                text = featuredPack.transformationName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ShinobiTokens.TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Featured Theme Packs — Compact horizontal artwork strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ShinobiSectionHeader(
                    title = "Featured Theme Packs",
                    modifier = Modifier.padding(horizontal = ShinobiTokens.ScreenHorizontalPadding)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = ShinobiTokens.ScreenHorizontalPadding),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        PackStripCard(
                            title = "${featuredPack.characterName} · ${featuredPack.transformationName}",
                            subtitle = "Wallpaper, icons & clock",
                            assetPath = featuredPack.assets.themePreviewIconsAssetPath,
                            accent = featuredPack.palette.primaryAccent,
                            onClick = { onOpenThemeDetail(featuredPack) }
                        )
                    }
                    item {
                        PackStripCard(
                            title = "Home Wallpaper",
                            subtitle = "${featuredPack.characterName} · ${featuredPack.transformationName}",
                            assetPath = featuredPack.assets.homeWallpaperAssetPath,
                            accent = featuredPack.palette.secondaryAccent,
                            onClick = onOpenHomeLauncher
                        )
                    }
                }
            }
        }

        // Recently Viewed — Horizontal artwork row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ShinobiSectionHeader(
                    title = "Recently Viewed",
                    modifier = Modifier.padding(horizontal = ShinobiTokens.ScreenHorizontalPadding)
                )
                if (recentlyViewedPacks.isEmpty()) {
                    Text(
                        text = "Opened themes appear here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ShinobiTokens.TextMuted,
                        modifier = Modifier.padding(horizontal = ShinobiTokens.ScreenHorizontalPadding)
                    )
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = ShinobiTokens.ScreenHorizontalPadding),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(recentlyViewedPacks, key = { "rec_${it.themeId}" }) { pack ->
                            ShinobiPosterCard(
                                pack = pack,
                                isActive = pack.themeId == uiState.activeTheme.themeId,
                                isSaved = uiState.settings.savedThemeIds.contains(pack.themeId),
                                onOpenDetails = { onOpenThemeDetail(pack) },
                                onToggleSave = { onToggleSave(pack.themeId) },
                                modifier = Modifier.width(146.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PackStripCard(
    title: String,
    subtitle: String,
    assetPath: String,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(236.dp)
            .height(136.dp)
            .clip(RoundedCornerShape(ShinobiTokens.RadiusLarge))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(ShinobiTokens.RadiusLarge),
        color = ShinobiTokens.SurfaceCard
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ShinobiArtworkContainer(
                assetPath = assetPath,
                slotLabel = title,
                dimensionsHint = subtitle,
                contentDescription = title,
                accentColor = accent,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.55f to ShinobiTokens.BgObsidian.copy(alpha = 0.35f),
                            1f to ShinobiTokens.BgObsidian.copy(alpha = 0.90f)
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = ShinobiTokens.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = ShinobiTokens.MutedGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
