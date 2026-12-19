package com.shinobi.launcher.ui.hub

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.theme.ShinobiThemePack
import com.shinobi.launcher.ui.designsystem.ShinobiArtworkContainer
import com.shinobi.launcher.ui.designsystem.ShinobiFullLogo
import com.shinobi.launcher.ui.designsystem.ShinobiPrimaryButton
import com.shinobi.launcher.ui.designsystem.ShinobiSecondaryButton
import com.shinobi.launcher.ui.designsystem.ShinobiSectionHeader
import com.shinobi.launcher.ui.designsystem.ShinobiThemeCard
import com.shinobi.launcher.ui.designsystem.ShinobiTokens
import com.shinobi.launcher.ui.state.LauncherUiState

/**
 * Screen 1: Discover
 * Premium cinematic landing screen with hero artwork slot, Shinobi Launcher branding,
 * Featured theme, New Releases, Popular Shinobi, and real Recently Viewed history.
 */
@Composable
fun DiscoverScreen(
    uiState: LauncherUiState,
    onExploreThemes: () -> Unit,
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
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(ShinobiTokens.SectionSpacing)
    ) {
        // Hero cinematic banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            ) {
                ShinobiArtworkContainer(
                    assetPath = "themes/naruto_sage_mode/hero_discover_banner.jpg",
                    slotLabel = "Cinematic Hero Artwork",
                    dimensionsHint = "1080 × 1200 px · hero_discover_banner.jpg",
                    contentDescription = "Shinobi Launcher hero banner",
                    accentColor = ShinobiTokens.ChakraOrange,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to ShinobiTokens.BgObsidian.copy(alpha = 0.55f),
                                0.45f to ShinobiTokens.BgObsidian.copy(alpha = 0.30f),
                                1.0f to ShinobiTokens.BgObsidian
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = ShinobiTokens.ScreenHorizontalPadding, vertical = 16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    ShinobiFullLogo(emblemSize = 36.dp, horizontal = true, showTagline = false)

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Awaken Your Shinobi World.",
                            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                            color = ShinobiTokens.TextPrimary
                        )
                        Text(
                            text = "Transform your Android home screen with curated character editions built for speed and portrait clarity.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ShinobiTokens.TextSecondary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            ShinobiPrimaryButton(
                                label = "Explore Themes",
                                onClick = onExploreThemes
                            )
                            ShinobiSecondaryButton(
                                label = "Open Home",
                                onClick = onOpenHomeLauncher
                            )
                        }
                    }
                }
            }
        }

        // Featured Theme Card
        item {
            Column(
                modifier = Modifier.padding(horizontal = ShinobiTokens.ScreenHorizontalPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShinobiSectionHeader(
                    title = "Featured Edition",
                    actionLabel = "View all",
                    onActionClick = onExploreThemes
                )
                ShinobiThemeCard(
                    pack = featuredPack,
                    isActive = true,
                    isSaved = uiState.settings.savedThemeIds.contains(featuredPack.themeId),
                    onOpenDetails = { onOpenThemeDetail(featuredPack) },
                    onToggleSave = { onToggleSave(featuredPack.themeId) },
                    featured = true
                )
            }
        }

        // New Releases (honestly lists V1 release only)
        item {
            Column(
                modifier = Modifier.padding(horizontal = ShinobiTokens.ScreenHorizontalPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShinobiSectionHeader(title = "New Releases")
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenThemeDetail(featuredPack) },
                    shape = RoundedCornerShape(ShinobiTokens.RadiusLarge),
                    color = ShinobiTokens.SurfaceCard,
                    border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ShinobiArtworkContainer(
                            assetPath = featuredPack.assets.themePreviewWallpaperAssetPath,
                            slotLabel = "V1",
                            dimensionsHint = "Sage Mode",
                            contentDescription = featuredPack.editionTitle,
                            accentColor = featuredPack.palette.secondaryAccent,
                            modifier = Modifier
                                .width(72.dp)
                                .height(92.dp)
                                .background(ShinobiTokens.BgObsidian, RoundedCornerShape(12.dp))
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Version 1 Launch Release",
                                style = MaterialTheme.typography.labelSmall,
                                color = ShinobiTokens.MutedGold
                            )
                            Text(
                                text = "${featuredPack.characterName} — ${featuredPack.transformationName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = ShinobiTokens.TextPrimary
                            )
                            Text(
                                text = "Built-in · Ready to apply",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ShinobiTokens.TextMuted
                            )
                        }
                    }
                }
            }
        }

        // Popular Shinobi (truthful roadmap note — no fake selectable packs)
        item {
            Column(
                modifier = Modifier.padding(horizontal = ShinobiTokens.ScreenHorizontalPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShinobiSectionHeader(title = "Popular Shinobi")
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(ShinobiTokens.RadiusLarge),
                    color = ShinobiTokens.BgCharcoal,
                    border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Naruto Sage Mode leads Version 1",
                            style = MaterialTheme.typography.titleMedium,
                            color = ShinobiTokens.TextPrimary
                        )
                        Text(
                            text = "Additional character packs (Six Paths, Nine-Tails, Hokage, Sasuke, Itachi, Madara, Minato, Kakashi) are architecturally supported and will appear here only when their licensed artwork and implementations are ready.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ShinobiTokens.TextMuted
                        )
                    }
                }
            }
        }

        // Recently Viewed (real DataStore-persisted history)
        item {
            Column(
                modifier = Modifier.padding(horizontal = ShinobiTokens.ScreenHorizontalPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShinobiSectionHeader(title = "Recently Viewed")
                if (recentlyViewedPacks.isEmpty()) {
                    Text(
                        text = "Themes you open in Discover or Themes will appear here automatically.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ShinobiTokens.TextMuted
                    )
                } else {
                    recentlyViewedPacks.forEach { pack ->
                        ShinobiThemeCard(
                            pack = pack,
                            isActive = pack.themeId == uiState.activeTheme.themeId,
                            isSaved = uiState.settings.savedThemeIds.contains(pack.themeId),
                            onOpenDetails = { onOpenThemeDetail(pack) },
                            onToggleSave = { onToggleSave(pack.themeId) }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}
