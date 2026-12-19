package com.shinobi.launcher.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.core.data.AssetPresenceChecker
import com.shinobi.launcher.core.model.ResolvedShortcut
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.theme.resolve

/**
 * Character-integrated home-screen shortcut tile.
 *
 * Each shortcut binds to its own dedicated ninja emblem drawable AND its own
 * independent character illustration asset slot (never duplicating the same image).
 */
@Composable
fun CharacterIntegratedShortcutTile(
    shortcut: ResolvedShortcut,
    iconSize: Dp,
    allowTransparency: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pack = LocalShinobiThemePack.current
    val context = LocalContext.current
    val visualSpec = pack.shortcutVisuals[shortcut.type] ?: return
    val accent = pack.palette.resolve(visualSpec.tintColorRole)

    val characterBitmap = remember(visualSpec.characterArtAssetPath) {
        AssetPresenceChecker.loadBitmapOrNull(
            context,
            visualSpec.characterArtAssetPath,
            maxDimensionPx = 256
        )
    }

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(stiffness = 600f),
        label = "shortcut_tile_press"
    )

    GlassSurface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        cornerRadius = 18.dp,
        elevated = false,
        allowTransparency = allowTransparency
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Left: Custom ninja emblem badge integrated over character artwork slot when provided.
            Surface(
                modifier = Modifier.size(iconSize * 0.88f),
                shape = RoundedCornerShape(14.dp),
                color = pack.palette.backgroundDeep.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (characterBitmap != null) {
                        Image(
                            bitmap = characterBitmap,
                            contentDescription = "${shortcut.label} illustration",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0f to pack.palette.backgroundDeep.copy(alpha = 0.10f),
                                        1f to pack.palette.backgroundDeep.copy(alpha = 0.68f)
                                    )
                                )
                        )
                    }
                    Icon(
                        painter = painterResource(id = visualSpec.emblemDrawable),
                        contentDescription = shortcut.label,
                        tint = accent,
                        modifier = Modifier.size(iconSize * 0.44f)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = shortcut.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = pack.palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = visualSpec.symbolLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = pack.palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Compact custom emblem icon used inside the bottom dock.
 */
@Composable
fun DockShortcutButton(
    shortcut: ResolvedShortcut,
    iconSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pack = LocalShinobiThemePack.current
    val visualSpec = pack.shortcutVisuals[shortcut.type] ?: return
    val accent = pack.palette.resolve(visualSpec.tintColorRole)

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "dock_icon_press"
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(iconSize * 0.92f),
            shape = RoundedCornerShape(15.dp),
            color = pack.palette.surfaceGlassElevated.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.40f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(id = visualSpec.emblemDrawable),
                    contentDescription = shortcut.label,
                    tint = accent,
                    modifier = Modifier.size(iconSize * 0.46f)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = shortcut.label,
            style = MaterialTheme.typography.labelSmall,
            color = pack.palette.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(56.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}
