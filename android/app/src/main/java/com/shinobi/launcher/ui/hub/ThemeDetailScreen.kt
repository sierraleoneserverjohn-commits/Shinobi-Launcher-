package com.shinobi.launcher.ui.hub

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.theme.ShinobiThemePack
import com.shinobi.launcher.theme.resolve
import com.shinobi.launcher.ui.designsystem.ShinobiArtworkContainer
import com.shinobi.launcher.ui.designsystem.ShinobiPrimaryButton
import com.shinobi.launcher.ui.designsystem.ShinobiSecondaryButton
import com.shinobi.launcher.ui.designsystem.ShinobiTokens

/**
 * Immersive artwork-led Theme Detail presentation.
 * Features full-bleed top hero, floating back/favourite controls,
 * miniature Home-screen preview, Icon collection, Wallpaper preview,
 * colour identity bar, and fixed bottom Apply Theme action area.
 */
@Composable
fun ThemeDetailScreen(
    pack: ShinobiThemePack,
    isActive: Boolean,
    isSaved: Boolean,
    onBack: () -> Unit,
    onToggleSave: () -> Unit,
    onPreview: () -> Unit,
    onApplyAndOpenHome: () -> Unit
) {
    val palette = pack.palette

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ShinobiTokens.BgObsidian)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Full-bleed cinematic artwork top
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(430.dp)
            ) {
                ShinobiArtworkContainer(
                    assetPath = pack.assets.themePreviewHeroAssetPath,
                    slotLabel = pack.characterName,
                    dimensionsHint = pack.transformationName,
                    contentDescription = pack.editionTitle,
                    accentColor = palette.primaryAccent,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to ShinobiTokens.BgObsidian.copy(alpha = 0.62f),
                                0.35f to Color.Transparent,
                                0.68f to ShinobiTokens.BgObsidian.copy(alpha = 0.72f),
                                1.0f to ShinobiTokens.BgObsidian
                            )
                        )
                )

                // Floating back & favourite controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(ShinobiTokens.BgObsidian.copy(alpha = 0.56f))
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = ShinobiTokens.TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(ShinobiTokens.BgObsidian.copy(alpha = 0.56f))
                            .clickable(onClick = onToggleSave),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isSaved) "Remove from Saved" else "Save theme",
                            tint = if (isSaved) ShinobiTokens.MutedGold else ShinobiTokens.TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Bottom hero character title & status
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = ShinobiTokens.ScreenHorizontalPadding, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isActive) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = ShinobiTokens.StatusSuccess,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = if (isActive) "Active edition" else "Built-in · Ready to apply",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isActive) ShinobiTokens.StatusSuccess else ShinobiTokens.MutedGold
                        )
                    }
                    Text(
                        text = pack.characterName,
                        style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                        color = ShinobiTokens.TextPrimary
                    )
                    Text(
                        text = pack.transformationName,
                        style = MaterialTheme.typography.titleMedium,
                        color = ShinobiTokens.MutedGold
                    )
                }
            }

            // Short editorial description
            Text(
                text = pack.description,
                style = MaterialTheme.typography.bodyLarge,
                color = ShinobiTokens.TextSecondary,
                modifier = Modifier.padding(horizontal = ShinobiTokens.ScreenHorizontalPadding)
            )

            // Home-screen + Wallpaper side-by-side previews
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ShinobiTokens.ScreenHorizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PreviewTile(
                    title = "Home Layout",
                    assetPath = pack.assets.homeWallpaperAssetPath,
                    accent = palette.primaryAccent,
                    showMockClock = true,
                    onClick = onPreview,
                    modifier = Modifier.weight(1f)
                )
                PreviewTile(
                    title = "Wallpaper",
                    assetPath = pack.assets.themePreviewWallpaperAssetPath,
                    accent = palette.secondaryAccent,
                    showMockClock = false,
                    onClick = onPreview,
                    modifier = Modifier.weight(1f)
                )
            }

            // Icon collection preview
            Column(
                modifier = Modifier.padding(horizontal = ShinobiTokens.ScreenHorizontalPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Icon Collection",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = ShinobiTokens.TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    pack.shortcutVisuals.entries.forEach { (type, visual) ->
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = ShinobiTokens.SurfaceCard,
                            border = BorderStroke(
                                1.dp,
                                palette.resolve(visual.tintColorRole).copy(alpha = 0.40f)
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = visual.emblemDrawable),
                                    contentDescription = type.defaultLabel,
                                    tint = palette.resolve(visual.tintColorRole),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Theme colour identity bar
            Column(
                modifier = Modifier.padding(horizontal = ShinobiTokens.ScreenHorizontalPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Colour Identity",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = ShinobiTokens.TextPrimary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(7.dp))
                ) {
                    palette.previewSwatches.forEach { swatch ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .background(swatch)
                        )
                    }
                }
                Text(
                    text = "Custom clock styles · App drawer glass · Ambient motion controls",
                    style = MaterialTheme.typography.labelSmall,
                    color = ShinobiTokens.TextMuted
                )
            }
        }

        // Fixed bottom action bar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = ShinobiTokens.BgObsidian.copy(alpha = 0.96f),
            border = BorderStroke(0.5.dp, ShinobiTokens.BorderHairline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = ShinobiTokens.ScreenHorizontalPadding, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ShinobiSecondaryButton(
                    label = "Preview",
                    onClick = onPreview,
                    modifier = Modifier.weight(0.9f)
                )
                ShinobiPrimaryButton(
                    label = if (isActive) "Active · Open Home" else "Apply Theme",
                    onClick = onApplyAndOpenHome,
                    modifier = Modifier.weight(1.4f)
                )
            }
        }
    }
}

@Composable
private fun PreviewTile(
    title: String,
    assetPath: String,
    accent: Color,
    showMockClock: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(210.dp)
            .clip(RoundedCornerShape(ShinobiTokens.RadiusLarge))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(ShinobiTokens.RadiusLarge),
        color = ShinobiTokens.SurfaceCard,
        border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ShinobiArtworkContainer(
                assetPath = assetPath,
                slotLabel = title,
                dimensionsHint = "Sage Mode",
                contentDescription = title,
                accentColor = accent,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to ShinobiTokens.BgObsidian.copy(alpha = 0.35f),
                            0.6f to ShinobiTokens.BgObsidian.copy(alpha = 0.28f),
                            1f to ShinobiTokens.BgObsidian.copy(alpha = 0.88f)
                        )
                    )
            )

            if (showMockClock) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = "09",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = ShinobiTokens.TextPrimary
                    )
                    Text(
                        text = "41",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = ShinobiTokens.MutedGold
                    )
                }
            }

            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = ShinobiTokens.TextPrimary,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            )
        }
    }
}
