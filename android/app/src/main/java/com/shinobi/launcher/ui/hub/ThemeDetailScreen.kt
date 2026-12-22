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
import com.shinobi.launcher.R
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import com.shinobi.launcher.core.model.DeviceStatus
import com.shinobi.launcher.core.model.HomeCardSlotConfig
import com.shinobi.launcher.core.model.HomeCardSlotId
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.theme.HomeLayoutVariant
import com.shinobi.launcher.theme.ShinobiThemePack
import com.shinobi.launcher.theme.compose.ShinobiComposeTheme
import com.shinobi.launcher.theme.resolve
import com.shinobi.launcher.ui.designsystem.ShinobiArtworkContainer
import com.shinobi.launcher.ui.designsystem.ShinobiPrimaryButton
import com.shinobi.launcher.ui.designsystem.ShinobiSecondaryButton
import com.shinobi.launcher.ui.designsystem.ShinobiTokens
import com.shinobi.launcher.ui.home.ShinobiHomeContent
import com.shinobi.launcher.ui.itachi.ItachiHomeContent
import com.shinobi.launcher.ui.jiraiya.JiraiyaHomeContent
import com.shinobi.launcher.ui.kakashi.KakashiHomeContent
import com.shinobi.launcher.ui.kurama.KuramaHomeContent
import com.shinobi.launcher.ui.minato.MinatoHomeContent
import com.shinobi.launcher.ui.sasuke.SasukeHomeContent

/**
 * Immersive artwork-led Theme Detail presentation.
 * Features full-bleed top hero, floating back/favourite controls,
 * miniature LIVE Home-screen preview driven directly by [ShinobiHomeContent],
 * Icon collection, Wallpaper preview, colour identity bar, and fixed bottom Apply Theme action area.
 */
@Composable
fun ThemeDetailScreen(
    pack: ShinobiThemePack,
    settings: LauncherSettings = LauncherSettings(),
    deviceStatus: DeviceStatus = DeviceStatus(),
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
                            painter = painterResource(id = R.drawable.ic_ui_arrow_back),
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
                            painter = painterResource(
                                id = if (isSaved) R.drawable.ic_ui_bookmark_filled else R.drawable.ic_ui_bookmark_border
                            ),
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
                                painter = painterResource(id = R.drawable.ic_ui_check_circle),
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

            // Live miniature Home-screen preview + Wallpaper preview side-by-side
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ShinobiTokens.ScreenHorizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LiveMiniHomePreviewTile(
                    pack = pack,
                    settings = settings,
                    deviceStatus = deviceStatus,
                    onClick = onPreview,
                    modifier = Modifier.weight(1f)
                )
                WallpaperPreviewTile(
                    title = "Wallpaper",
                    hint = pack.transformationName,
                    assetPath = pack.assets.themePreviewWallpaperAssetPath,
                    accent = palette.secondaryAccent,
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
private fun LiveMiniHomePreviewTile(
    pack: ShinobiThemePack,
    settings: LauncherSettings,
    deviceStatus: DeviceStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewSettings = settings.copy(
        homeCardSlots = listOf(
            HomeCardSlotConfig(HomeCardSlotId.RASENGAN, assignedLabel = "Rasengan"),
            HomeCardSlotConfig(HomeCardSlotId.GALLERY, assignedLabel = "Gallery"),
            HomeCardSlotConfig(HomeCardSlotId.MUSIC, assignedLabel = "Music"),
            HomeCardSlotConfig(HomeCardSlotId.CUSTOMIZE, assignedLabel = "Customize")
        )
    )

    Surface(
        modifier = modifier
            .height(260.dp)
            .clip(RoundedCornerShape(ShinobiTokens.RadiusLarge))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(ShinobiTokens.RadiusLarge),
        color = ShinobiTokens.SurfaceCard,
        border = BorderStroke(1.dp, pack.palette.secondaryAccent.copy(alpha = 0.36f))
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val virtualWidth = 360.dp
            val virtualHeight = 760.dp
            val scaleX = (maxWidth / virtualWidth).coerceAtLeast(0.1f)
            val scaleY = (maxHeight / virtualHeight).coerceAtLeast(0.1f)
            val uniformScale = minOf(scaleX, scaleY)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(pack.palette.backgroundDeep),
                contentAlignment = Alignment.TopCenter
            ) {
                ShinobiComposeTheme(themePack = pack) {
                    val miniModifier = Modifier
                        .requiredSize(width = virtualWidth, height = virtualHeight)
                        .graphicsLayer {
                            this.scaleX = uniformScale
                            this.scaleY = uniformScale
                            transformOrigin = TransformOrigin(0.5f, 0f)
                        }
                    if (pack.layoutVariant == HomeLayoutVariant.KURAMA_ORBIT) {
                        KuramaHomeContent(
                            settings = previewSettings,
                            deviceStatus = deviceStatus,
                            shortcuts = emptyList(),
                            installedApps = emptyList(),
                            isPreview = true,
                            isMiniPreview = true,
                            modifier = miniModifier
                        )
                    } else if (pack.layoutVariant == HomeLayoutVariant.ITACHI_MANGEKYO) {
                        ItachiHomeContent(
                            settings = previewSettings,
                            deviceStatus = deviceStatus,
                            shortcuts = emptyList(),
                            installedApps = emptyList(),
                            isPreview = true,
                            isMiniPreview = true,
                            modifier = miniModifier
                        )
                    } else if (pack.layoutVariant == HomeLayoutVariant.MINATO_FLASH) {
                        MinatoHomeContent(
                            settings = previewSettings,
                            deviceStatus = deviceStatus,
                            shortcuts = emptyList(),
                            installedApps = emptyList(),
                            isPreview = true,
                            isMiniPreview = true,
                            modifier = miniModifier
                        )
                    } else if (pack.layoutVariant == HomeLayoutVariant.SASUKE_SHADOW) {
                        SasukeHomeContent(
                            settings = previewSettings,
                            deviceStatus = deviceStatus,
                            shortcuts = emptyList(),
                            installedApps = emptyList(),
                            isPreview = true,
                            isMiniPreview = true,
                            modifier = miniModifier
                        )
                    } else if (pack.layoutVariant == HomeLayoutVariant.JIRAIYA_SAGE) {
                        JiraiyaHomeContent(
                            settings = previewSettings,
                            deviceStatus = deviceStatus,
                            shortcuts = emptyList(),
                            installedApps = emptyList(),
                            isPreview = true,
                            isMiniPreview = true,
                            modifier = miniModifier
                        )
                    } else if (pack.layoutVariant == HomeLayoutVariant.KAKASHI_COPY_NINJA) {
                        KakashiHomeContent(
                            settings = previewSettings,
                            deviceStatus = deviceStatus,
                            shortcuts = emptyList(),
                            installedApps = emptyList(),
                            isPreview = true,
                            isMiniPreview = true,
                            modifier = miniModifier
                        )
                    } else {
                        ShinobiHomeContent(
                            settings = previewSettings,
                            deviceStatus = deviceStatus,
                            shortcuts = emptyList(),
                            installedApps = emptyList(),
                            isPreview = true,
                            isMiniPreview = true,
                            modifier = miniModifier
                        )
                    }
                }
            }

            // Bottom label scrim + full-tile tap interceptor
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.74f to Color.Transparent,
                            1.0f to ShinobiTokens.BgObsidian.copy(alpha = 0.88f)
                        )
                    )
                    .clickable(onClick = onClick)
            )

            Text(
                text = "Home Layout",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = ShinobiTokens.TextPrimary,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            )
        }
    }
}

@Composable
private fun WallpaperPreviewTile(
    title: String,
    hint: String,
    assetPath: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(260.dp)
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
                dimensionsHint = hint,
                contentDescription = title,
                accentColor = accent,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to ShinobiTokens.BgObsidian.copy(alpha = 0.25f),
                            0.72f to Color.Transparent,
                            1f to ShinobiTokens.BgObsidian.copy(alpha = 0.88f)
                        )
                    )
            )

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
