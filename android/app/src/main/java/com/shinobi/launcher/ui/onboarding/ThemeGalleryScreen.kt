package com.shinobi.launcher.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.theme.ShinobiThemePack
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.theme.resolve
import com.shinobi.launcher.ui.components.GlassSurface
import com.shinobi.launcher.ui.components.ThemeArtworkSlot

/**
 * First-launch onboarding Screen 2:
 * Displays ONLY real, implemented Shinobi Theme Packs (V1: Naruto Sage Mode).
 * Future editions are architecturally supported by ThemePackRegistry without
 * rendering fake selectable cards.
 */
@Composable
fun ThemeGalleryScreen(
    availableThemes: List<ShinobiThemePack>,
    onPreviewTheme: (ShinobiThemePack) -> Unit,
    onApplyTheme: (ShinobiThemePack) -> Unit
) {
    val activePack = LocalShinobiThemePack.current
    val palette = activePack.palette

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.backgroundDeep)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Shinobi Theme Packs",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.textPrimary
            )
            Text(
                text = "Select your starting launcher theme. Version 1 ships with the Naruto Sage Mode edition.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
        }

        availableThemes.forEach { pack ->
            ThemePackShowcaseCard(
                pack = pack,
                onPreview = { onPreviewTheme(pack) },
                onApply = { onApplyTheme(pack) }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Theme Engine Architecture",
            style = MaterialTheme.typography.titleMedium,
            color = palette.textSecondary
        )
        Text(
            text = "Additional character and transformation packs can be registered independently " +
                "in ThemePackRegistry without modifying the launcher core.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textMuted
        )
    }
}

@Composable
private fun ThemePackShowcaseCard(
    pack: ShinobiThemePack,
    onPreview: () -> Unit,
    onApply: () -> Unit
) {
    val palette = pack.palette

    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        elevated = true
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Large character artwork slot (shows real asset if supplied, honest slot otherwise).
            ThemeArtworkSlot(
                assetPath = pack.assets.themePreviewHeroAssetPath,
                slotTitle = "Naruto Sage Mode Hero Artwork",
                dimensionsHint = "1080 × 1350 px · JPG/PNG",
                contentDescription = "${pack.characterName} ${pack.transformationName} preview artwork",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 5f)
                    .clip(RoundedCornerShape(18.dp))
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = pack.editionTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.secondaryAccent
                )
                Text(
                    text = "${pack.characterName} — ${pack.transformationName}",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary
                )
                Text(
                    text = pack.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }

            // Color palette preview
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Color Palette",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textMuted
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    palette.previewSwatches.forEach { swatch ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(26.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = swatch,
                            border = BorderStroke(1.dp, palette.borderHairline)
                        ) {}
                    }
                }
            }

            // Wallpaper & Interface miniature previews
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Wallpaper Preview",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textMuted
                    )
                    ThemeArtworkSlot(
                        assetPath = pack.assets.themePreviewWallpaperAssetPath,
                        slotTitle = "Wallpaper",
                        dimensionsHint = "720×1612",
                        contentDescription = "Wallpaper preview",
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(9f / 16f)
                            .clip(RoundedCornerShape(12.dp)),
                        showMissingLabel = false
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Interface Preview",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textMuted
                    )
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(9f / 16f),
                        shape = RoundedCornerShape(12.dp),
                        color = palette.backgroundDeep,
                        border = BorderStroke(1.dp, palette.borderHairline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Sat · 24%",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textMuted
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "09",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "42",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = palette.secondaryAccent
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                pack.shortcutVisuals.values.take(4).forEach { visual ->
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(palette.surfaceGlassElevated),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(id = visual.emblemDrawable),
                                            contentDescription = null,
                                            tint = palette.resolve(visual.tintColorRole),
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Custom icon emblem preview strip
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Custom Shortcut Emblems",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textMuted
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    pack.shortcutVisuals.entries.forEach { (type, spec) ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(38.dp),
                                shape = RoundedCornerShape(11.dp),
                                color = palette.backgroundDeep,
                                border = BorderStroke(
                                    1.dp,
                                    palette.resolve(spec.tintColorRole).copy(alpha = 0.45f)
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(id = spec.emblemDrawable),
                                        contentDescription = type.defaultLabel,
                                        tint = palette.resolve(spec.tintColorRole),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onPreview,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.borderHairline)
                ) {
                    Text(
                        text = "Preview",
                        color = palette.textPrimary
                    )
                }

                Button(
                    onClick = onApply,
                    modifier = Modifier
                        .weight(1.25f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primaryAccent,
                        contentColor = palette.textPrimary
                    )
                ) {
                    Text(text = "Apply Theme")
                }
            }
        }
    }
}
