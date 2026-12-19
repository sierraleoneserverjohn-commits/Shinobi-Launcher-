package com.shinobi.launcher.ui.hub

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
 * Full theme detail page reached from Discover, Themes, or Saved.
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShinobiTokens.BgObsidian)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = ShinobiTokens.TextPrimary
                )
            }
            Text(
                text = "Theme Details",
                style = MaterialTheme.typography.titleMedium,
                color = ShinobiTokens.TextPrimary
            )
            IconButton(onClick = onToggleSave) {
                Icon(
                    imageVector = if (isSaved) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (isSaved) "Remove from Saved" else "Save theme",
                    tint = if (isSaved) ShinobiTokens.MutedGold else ShinobiTokens.TextPrimary
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ShinobiTokens.ScreenHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            ShinobiArtworkContainer(
                assetPath = pack.assets.themePreviewHeroAssetPath,
                slotLabel = "${pack.characterName} — ${pack.transformationName}",
                dimensionsHint = "1080 × 1350 px · sage_preview_hero.jpg",
                contentDescription = pack.editionTitle,
                accentColor = palette.primaryAccent,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(ShinobiTokens.SurfaceCard, RoundedCornerShape(ShinobiTokens.RadiusCard))
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isActive) "Active edition · Built-in" else "Available edition · Built-in",
                    style = MaterialTheme.typography.labelMedium,
                    color = ShinobiTokens.MutedGold
                )
                Text(
                    text = "${pack.characterName} — ${pack.transformationName}",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = ShinobiTokens.TextPrimary
                )
                Text(
                    text = pack.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = ShinobiTokens.TextSecondary
                )
            }

            // Palette swatches
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Color Palette",
                    style = MaterialTheme.typography.titleMedium,
                    color = ShinobiTokens.TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    palette.previewSwatches.forEach { swatch ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(30.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = swatch,
                            border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
                        ) {}
                    }
                }
            }

            // Shortcut emblems preview
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Included Custom Shortcut Emblems",
                    style = MaterialTheme.typography.titleMedium,
                    color = ShinobiTokens.TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    pack.shortcutVisuals.entries.forEach { (type, visual) ->
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = RoundedCornerShape(11.dp),
                            color = ShinobiTokens.SurfaceCard,
                            border = BorderStroke(
                                1.dp,
                                palette.resolve(visual.tintColorRole).copy(alpha = 0.45f)
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = visual.emblemDrawable),
                                    contentDescription = type.defaultLabel,
                                    tint = palette.resolve(visual.tintColorRole),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Bottom CTA row
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = ShinobiTokens.BgCharcoal,
            border = BorderStroke(0.5.dp, ShinobiTokens.BorderHairline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ShinobiTokens.ScreenHorizontalPadding, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ShinobiSecondaryButton(
                    label = "Preview",
                    onClick = onPreview,
                    modifier = Modifier.weight(1f)
                )
                ShinobiPrimaryButton(
                    label = if (isActive) "Open Home" else "Apply Theme",
                    onClick = onApplyAndOpenHome,
                    modifier = Modifier.weight(1.3f)
                )
            }
        }
    }
}
