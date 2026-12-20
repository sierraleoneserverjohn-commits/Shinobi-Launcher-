package com.shinobi.launcher.ui.kurama

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.R
import com.shinobi.launcher.core.model.AppEntry
import com.shinobi.launcher.core.model.ResolvedShortcut
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.theme.resolve
import com.shinobi.launcher.ui.components.SageModeAppIcon

/**
 * Redesigned Kurama Edition bottom navigation dock.
 *
 * Completely different silhouette from Sage Mode's rounded floating pill + central Rasengan:
 * sleek flat volcanic-black architectural bar with crimson top hairline, subtle gold accent edge,
 * evenly spaced recognizable installed app icons, and a minimal App Drawer trigger on the right.
 */
@Composable
fun KuramaDockBar(
    shortcuts: List<ResolvedShortcut>,
    installedAppsByPackage: Map<String, AppEntry>,
    iconSize: Dp,
    onLaunchShortcut: (ResolvedShortcut) -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pack = LocalShinobiThemePack.current
    val dockShape = RoundedCornerShape(14.dp)
    val effectiveIconSize = (iconSize * 0.80f).coerceIn(38.dp, 44.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(dockShape)
            .background(
                Brush.verticalGradient(
                    0f to Color(0xFF190A0B).copy(alpha = 0.90f),
                    1f to Color(0xFF080506).copy(alpha = 0.96f)
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    0f to Color(0xFFC92820).copy(alpha = 0.65f),
                    0.5f to Color(0xFFFFB627).copy(alpha = 0.42f),
                    1f to Color(0xFFC92820).copy(alpha = 0.65f)
                ),
                shape = dockShape
            )
    ) {
        // Fine crimson energy highlight across top rim
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.5.dp)
                .background(
                    Brush.horizontalGradient(
                        0f to Color.Transparent,
                        0.3f to Color(0xFFC92820),
                        0.5f to Color(0xFFFFB627),
                        0.7f to Color(0xFFC92820),
                        1f to Color.Transparent
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            shortcuts.take(4).forEach { shortcut ->
                val matchedApp = shortcut.resolvedPackageName?.let { installedAppsByPackage[it] }
                val visual = pack.shortcutVisuals[shortcut.type]
                val accent = visual?.let { pack.palette.resolve(it.tintColorRole) } ?: Color(0xFFFFB627)
                val interactionSource = remember { MutableInteractionSource() }
                val pressed by interactionSource.collectIsPressedAsState()
                val scale by animateFloatAsState(
                    targetValue = if (pressed) 0.88f else 1f,
                    animationSpec = spring(stiffness = 700f),
                    label = "kurama_dock_icon"
                )

                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .size(effectiveIconSize + 6.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(Color(0xFF14090A))
                        .border(
                            width = 0.8.dp,
                            color = Color(0xFFFFB627).copy(alpha = 0.28f),
                            shape = RoundedCornerShape(11.dp)
                        )
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { onLaunchShortcut(shortcut) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    SageModeAppIcon(
                        icon = matchedApp?.icon,
                        label = shortcut.label,
                        size = effectiveIconSize - 4.dp,
                        isIsolatedGlyph = matchedApp?.iconIsIsolatedGlyph ?: false,
                        elevatedFrame = false,
                        fallbackEmblemRes = visual?.emblemDrawable,
                        fallbackTint = accent
                    )
                }
            }

            // Minimal right-side drawer grid button
            Box(
                modifier = Modifier
                    .size(effectiveIconSize + 6.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color(0xFFC92820).copy(alpha = 0.22f))
                    .border(
                        width = 1.dp,
                        color = Color(0xFFFFB627).copy(alpha = 0.52f),
                        shape = RoundedCornerShape(11.dp)
                    )
                    .clickable(onClick = onOpenDrawer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_dock_drawer),
                    contentDescription = "Open Kurama App Drawer",
                    tint = Color(0xFFFFB627),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
