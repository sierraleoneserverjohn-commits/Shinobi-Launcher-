package com.shinobi.launcher.ui.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.core.data.AssetPresenceChecker
import com.shinobi.launcher.theme.ShinobiThemePack

/**
 * The 5 official persistent bottom navigation destinations.
 */
enum class MainTab(
    val route: String,
    val label: String,
    val iconSelected: ImageVector,
    val iconUnselected: ImageVector
) {
    DISCOVER("hub_discover", "Discover", Icons.Rounded.Explore, Icons.Outlined.Explore),
    THEMES("hub_themes", "Themes", Icons.Rounded.Palette, Icons.Outlined.Palette),
    DOWNLOADS("hub_downloads", "Downloads", Icons.Rounded.Download, Icons.Outlined.Download),
    SAVED("hub_saved", "Saved", Icons.Rounded.Bookmark, Icons.Outlined.BookmarkBorder),
    SETTINGS("hub_settings", "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings)
}

@Composable
fun ShinobiBottomBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ShinobiTokens.BgObsidian.copy(alpha = 0.96f),
        border = BorderStroke(0.5.dp, ShinobiTokens.BorderHairline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                val contentColor by animateColorAsState(
                    targetValue = if (selected) ShinobiTokens.ChakraOrange else ShinobiTokens.TextMuted,
                    animationSpec = tween(durationMillis = 180),
                    label = "nav_item_color"
                )
                val indicatorBg by animateColorAsState(
                    targetValue = if (selected) ShinobiTokens.ChakraOrange.copy(alpha = 0.14f) else Color.Transparent,
                    animationSpec = tween(durationMillis = 180),
                    label = "nav_item_bg"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(20.dp)
                            .height(2.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (selected) ShinobiTokens.ChakraOrange else Color.Transparent)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(indicatorBg)
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (selected) tab.iconSelected else tab.iconUnselected,
                            contentDescription = tab.label,
                            tint = contentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (selected) ShinobiTokens.TextPrimary else ShinobiTokens.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun ShinobiPrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(ShinobiTokens.RadiusMedium),
        contentPadding = PaddingValues(horizontal = 20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = ShinobiTokens.ChakraOrange,
            contentColor = ShinobiTokens.TextPrimary,
            disabledContainerColor = ShinobiTokens.SurfaceElevated,
            disabledContentColor = ShinobiTokens.TextMuted
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1
        )
    }
}

@Composable
fun ShinobiSecondaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(ShinobiTokens.RadiusMedium),
        border = BorderStroke(1.dp, ShinobiTokens.BorderHairline),
        contentPadding = PaddingValues(horizontal = 18.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = ShinobiTokens.TextPrimary,
            maxLines = 1
        )
    }
}

@Composable
fun ShinobiSectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = ShinobiTokens.TextPrimary
        )
        if (!actionLabel.isNullOrBlank() && onActionClick != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = ShinobiTokens.MutedGold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun ShinobiArtworkContainer(
    assetPath: String,
    slotLabel: String,
    dimensionsHint: String,
    contentDescription: String,
    accentColor: Color = ShinobiTokens.MutedGold,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bitmap = remember(assetPath) {
        AssetPresenceChecker.loadBitmapOrNull(context, assetPath, maxDimensionPx = 1200)
    }

    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    0f to ShinobiTokens.SurfaceElevated,
                    0.5f to ShinobiTokens.BgCharcoal,
                    1f to ShinobiTokens.BgObsidian
                )
            )
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.24f),
                                Color.Transparent
                            ),
                            radius = 480f
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    ShinobiEmblem(size = 38.dp, glowAlpha = 0.14f)
                    Text(
                        text = slotLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = ShinobiTokens.TextPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = dimensionsHint,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = ShinobiTokens.TextMuted,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Artwork-first vertical poster card inspired by Zedge and Niagara Launcher.
 * Keeps copy tight: artwork, character name, transformation name, quiet status, and bookmark toggle.
 */
@Composable
fun ShinobiPosterCard(
    pack: ShinobiThemePack,
    isActive: Boolean,
    isSaved: Boolean,
    onOpenDetails: () -> Unit,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier,
    assetPathOverride: String? = null
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.72f)
            .clip(RoundedCornerShape(ShinobiTokens.RadiusCard))
            .clickable(onClick = onOpenDetails),
        shape = RoundedCornerShape(ShinobiTokens.RadiusCard),
        color = ShinobiTokens.SurfaceCard,
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) ShinobiTokens.MutedGold.copy(alpha = 0.45f) else ShinobiTokens.BorderHairline
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ShinobiArtworkContainer(
                assetPath = assetPathOverride ?: pack.assets.heroCharacterCutoutAssetPath,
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
                            0.0f to ShinobiTokens.BgObsidian.copy(alpha = 0.35f),
                            0.35f to Color.Transparent,
                            0.65f to ShinobiTokens.BgObsidian.copy(alpha = 0.45f),
                            1.0f to ShinobiTokens.BgObsidian.copy(alpha = 0.94f)
                        )
                    )
            )

            // Top row: quiet availability status + bookmark action
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isActive) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Installed",
                            tint = ShinobiTokens.StatusSuccess,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = if (isActive) "Active" else "Installed",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = if (isActive) ShinobiTokens.TextPrimary else ShinobiTokens.TextSecondary
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ShinobiTokens.BgObsidian.copy(alpha = 0.52f))
                        .clickable(onClick = onToggleSave),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isSaved) "Remove from saved" else "Save theme",
                        tint = if (isSaved) ShinobiTokens.MutedGold else ShinobiTokens.TextPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            // Bottom overlay: crisp character & transformation title
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = pack.characterName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = ShinobiTokens.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = pack.transformationName,
                    style = MaterialTheme.typography.labelSmall,
                    color = ShinobiTokens.MutedGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Distinct non-interactive geometric crest card for upcoming roadmap editions.
 * Never reuses Naruto artwork and never fabricates AI faces.
 */
@Composable
fun ShinobiUpcomingCrestCard(
    characterName: String,
    transformationName: String,
    accentColor: Color,
    surfaceTop: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.76f),
        shape = RoundedCornerShape(ShinobiTokens.RadiusCard),
        color = ShinobiTokens.BgCharcoal,
        border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to surfaceTop,
                        0.6f to ShinobiTokens.BgCharcoal,
                        1f to ShinobiTokens.BgObsidian
                    )
                )
        ) {
            Canvas(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 26.dp)
                    .size(64.dp)
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val r = size.minDimension * 0.40f
                drawCircle(
                    color = accentColor.copy(alpha = 0.28f),
                    radius = r,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = accentColor.copy(alpha = 0.55f),
                    radius = r * 0.52f,
                    center = center,
                    style = Stroke(width = 1.6.dp.toPx())
                )
                drawLine(
                    color = accentColor.copy(alpha = 0.72f),
                    start = Offset(center.x - r * 0.85f, center.y),
                    end = Offset(center.x + r * 0.85f, center.y),
                    strokeWidth = 1.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            Text(
                text = "Planned",
                style = MaterialTheme.typography.labelSmall,
                color = ShinobiTokens.TextMuted,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = characterName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = ShinobiTokens.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = transformationName,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor.copy(alpha = 0.90f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ShinobiEmptyState(
    title: String,
    message: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ShinobiEmblem(size = 56.dp, glowAlpha = 0.14f)
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = ShinobiTokens.TextPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = ShinobiTokens.TextMuted,
            textAlign = TextAlign.Center
        )
        if (!actionLabel.isNullOrBlank() && onActionClick != null) {
            Spacer(modifier = Modifier.height(6.dp))
            ShinobiPrimaryButton(label = actionLabel, onClick = onActionClick)
        }
    }
}

@Composable
fun ShinobiLoadingIndicator(
    label: String = "Loading...",
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = ShinobiTokens.ChakraOrange,
            strokeWidth = 2.5.dp,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = ShinobiTokens.TextSecondary
        )
    }
}

@Composable
fun ShinobiConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ShinobiTokens.SurfaceElevated,
        titleContentColor = ShinobiTokens.TextPrimary,
        textContentColor = ShinobiTokens.TextSecondary,
        title = { Text(text = title, style = MaterialTheme.typography.titleMedium) },
        text = { Text(text = message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = confirmLabel, color = ShinobiTokens.ChakraOrange)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel", color = ShinobiTokens.TextSecondary)
            }
        }
    )
}
