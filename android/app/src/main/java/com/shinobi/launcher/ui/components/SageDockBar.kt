package com.shinobi.launcher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shinobi.launcher.core.model.AnimationIntensity
import com.shinobi.launcher.core.model.AppEntry
import com.shinobi.launcher.core.model.DockStyle
import com.shinobi.launcher.core.model.ResolvedShortcut
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.theme.resolve

/**
 * Premium cinematic Naruto Sage Mode bottom navigation dock.
 *
 * Renders the real installed app icons for each resolved shortcut (Phone, Messages,
 * Camera, Browser) via [SageModeAppIcon] so every shortcut stays immediately recognizable,
 * flanking a sculpted orange-and-gold Sage Mode Rasengan App Drawer centerpiece.
 */
@Composable
fun SageDockBar(
    leftShortcuts: List<ResolvedShortcut>,
    rightShortcuts: List<ResolvedShortcut>,
    iconSize: Dp,
    dockStyle: DockStyle,
    animationIntensity: AnimationIntensity,
    allowTransparency: Boolean,
    animateRasengan: Boolean,
    onLaunchShortcut: (ResolvedShortcut) -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier,
    installedAppsByPackage: Map<String, AppEntry> = emptyMap()
) {
    val palette = LocalShinobiThemePack.current.palette
    val dockShape = RoundedCornerShape(30.dp)

    val containerAlpha = if (allowTransparency) {
        when (dockStyle) {
            DockStyle.GLASS_GOLD -> 0.84f
            DockStyle.OBSIDIAN_MINIMAL -> 0.93f
            DockStyle.SAGE_AURA -> 0.82f
        }
    } else {
        0.95f
    }

    val backgroundBrush = when (dockStyle) {
        DockStyle.GLASS_GOLD -> Brush.verticalGradient(
            0.0f to Color(0xFF21242F).copy(alpha = containerAlpha),
            0.52f to Color(0xFF11131A).copy(alpha = (containerAlpha + 0.08f).coerceAtMost(0.96f)),
            1.0f to Color(0xFF090A0E).copy(alpha = 0.96f)
        )
        DockStyle.OBSIDIAN_MINIMAL -> Brush.verticalGradient(
            0.0f to Color(0xFF15171F).copy(alpha = containerAlpha),
            1.0f to Color(0xFF08090C).copy(alpha = 0.97f)
        )
        DockStyle.SAGE_AURA -> Brush.verticalGradient(
            0.0f to palette.sageAccent.copy(alpha = 0.24f),
            0.40f to Color(0xFF151A17).copy(alpha = containerAlpha),
            1.0f to Color(0xFF090B0B).copy(alpha = 0.96f)
        )
    }

    val borderBrush = when (dockStyle) {
        DockStyle.GLASS_GOLD -> Brush.linearGradient(
            0.0f to palette.secondaryAccent.copy(alpha = 0.56f),
            0.48f to palette.sageAccent.copy(alpha = 0.24f),
            1.0f to palette.primaryAccent.copy(alpha = 0.54f)
        )
        DockStyle.OBSIDIAN_MINIMAL -> Brush.linearGradient(
            0.0f to palette.borderHairline.copy(alpha = 0.34f),
            1.0f to palette.primaryAccent.copy(alpha = 0.22f)
        )
        DockStyle.SAGE_AURA -> Brush.linearGradient(
            0.0f to palette.sageAccent.copy(alpha = 0.62f),
            0.5f to palette.secondaryAccent.copy(alpha = 0.38f),
            1.0f to palette.primaryAccent.copy(alpha = 0.44f)
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(dockShape)
            .background(backgroundBrush)
            .border(width = 1.dp, brush = borderBrush, shape = dockShape)
    ) {
        // Subtle inner top specular reflection and lower warm chakra bounce light
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.verticalGradient(
                    0.0f to Color.White.copy(alpha = 0.08f),
                    0.28f to Color.Transparent
                ),
                size = Size(w, h)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to palette.primaryAccent.copy(alpha = 0.16f),
                    1.0f to Color.Transparent,
                    center = Offset(w / 2f, h * 0.95f),
                    radius = w * 0.32f
                ),
                center = Offset(w / 2f, h * 0.95f),
                radius = w * 0.32f
            )
        }

        // Responsive sizing so 4 icons + central Rasengan align cleanly on 360dp TECNO Spark 20
        val slotBudget = ((maxWidth - 24.dp) / 5.2f).coerceAtLeast(48.dp)
        val dockIconSize = minOf((iconSize * 0.90f).coerceIn(42.dp, 50.dp), slotBudget - 8.dp)
        val rasenganSize = (dockIconSize * 1.18f).coerceIn(50.dp, 60.dp)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            leftShortcuts.forEach { shortcut ->
                SageDockIconSlot(
                    shortcut = shortcut,
                    matchedApp = shortcut.resolvedPackageName?.let { installedAppsByPackage[it] },
                    iconSize = dockIconSize,
                    onClick = { onLaunchShortcut(shortcut) },
                    modifier = Modifier.weight(1f)
                )
            }

            SageRasenganDrawerButton(
                size = rasenganSize,
                animate = animateRasengan && animationIntensity != AnimationIntensity.OFF,
                onClick = onOpenDrawer,
                modifier = Modifier.weight(1.22f)
            )

            rightShortcuts.forEach { shortcut ->
                SageDockIconSlot(
                    shortcut = shortcut,
                    matchedApp = shortcut.resolvedPackageName?.let { installedAppsByPackage[it] },
                    iconSize = dockIconSize,
                    onClick = { onLaunchShortcut(shortcut) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SageDockIconSlot(
    shortcut: ResolvedShortcut,
    matchedApp: AppEntry?,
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
        label = "sage_dock_slot_scale"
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
            .padding(vertical = 2.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SageModeAppIcon(
            icon = matchedApp?.icon,
            label = shortcut.label,
            size = iconSize,
            isIsolatedGlyph = matchedApp?.iconIsIsolatedGlyph ?: false,
            elevatedFrame = true,
            fallbackEmblemRes = visualSpec.emblemDrawable,
            fallbackTint = accent
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = shortcut.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                lineHeight = 12.sp,
                fontWeight = FontWeight.Medium
            ),
            color = pack.palette.textSecondary,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Central Sage Mode Rasengan App Drawer centerpiece harmonized to the warm
 * chakra-orange, senjutsu-gold, and subtle sage-green palette.
 */
@Composable
private fun SageRasenganDrawerButton(
    size: Dp,
    animate: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShinobiThemePack.current.palette
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.91f else 1f,
        animationSpec = spring(stiffness = 650f),
        label = "sage_rasengan_press_scale"
    )

    val rotationAngle = if (animate) {
        val transition = rememberInfiniteTransition(label = "sage_rasengan_spin")
        val angle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sage_rasengan_angle"
        )
        angle
    } else {
        18f
    }

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 1.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .aspectRatio(1f)
                .clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                val radius = this.size.minDimension / 2f

                // Outer golden-orange chakra aura halo with whisper of Mount Myoboku sage energy
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to Color(0xFFFFC14D).copy(alpha = 0.36f),
                        0.56f to palette.primaryAccent.copy(alpha = 0.28f),
                        0.84f to palette.sageAccent.copy(alpha = 0.14f),
                        1.0f to Color.Transparent
                    ),
                    radius = radius,
                    center = center
                )

                // Dark obsidian orbital collar
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to Color(0xFF1A1410),
                        0.85f to Color(0xFF0C0D12),
                        1.0f to Color(0xFF08090C)
                    ),
                    radius = radius * 0.86f,
                    center = center
                )

                // Dual-tone machined orbital rim (gold + chakra orange)
                drawCircle(
                    brush = Brush.linearGradient(
                        0.0f to Color(0xFFFFDA80).copy(alpha = 0.82f),
                        0.52f to palette.sageAccent.copy(alpha = 0.34f),
                        1.0f to palette.primaryAccent.copy(alpha = 0.80f),
                        start = Offset(center.x - radius, center.y - radius),
                        end = Offset(center.x + radius, center.y + radius)
                    ),
                    radius = radius * 0.86f,
                    center = center,
                    style = Stroke(width = 1.3.dp.toPx())
                )

                // Radiant warm Sage Mode Rasengan sphere core
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to Color(0xFFFFF8E6),
                        0.28f to Color(0xFFFFD166),
                        0.60f to Color(0xFFF07F1E).copy(alpha = 0.86f),
                        0.86f to palette.primaryAccent.copy(alpha = 0.44f),
                        1.0f to Color.Transparent
                    ),
                    radius = radius * 0.68f,
                    center = center
                )

                // Outer spiral chakra ribbons (orange & senjutsu gold)
                val outerArc = Size(radius * 1.24f, radius * 1.24f)
                val outerTL = Offset(center.x - outerArc.width / 2f, center.y - outerArc.height / 2f)

                rotate(degrees = rotationAngle, pivot = center) {
                    drawArc(
                        color = Color(0xFFFFE59E).copy(alpha = 0.88f),
                        startAngle = 0f,
                        sweepAngle = 112f,
                        useCenter = false,
                        topLeft = outerTL,
                        size = outerArc,
                        style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFFFF7A29).copy(alpha = 0.86f),
                        startAngle = 128f,
                        sweepAngle = 98f,
                        useCenter = false,
                        topLeft = outerTL,
                        size = outerArc,
                        style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = palette.sageAccent.copy(alpha = 0.62f),
                        startAngle = 250f,
                        sweepAngle = 82f,
                        useCenter = false,
                        topLeft = outerTL,
                        size = outerArc,
                        style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Counter-rotating mid golden vortex arcs
                val midArc = Size(radius * 0.90f, radius * 0.90f)
                val midTL = Offset(center.x - midArc.width / 2f, center.y - midArc.height / 2f)

                rotate(degrees = -rotationAngle * 1.35f, pivot = center) {
                    drawArc(
                        color = Color(0xFFFFF3CC).copy(alpha = 0.92f),
                        startAngle = 40f,
                        sweepAngle = 104f,
                        useCenter = false,
                        topLeft = midTL,
                        size = midArc,
                        style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = palette.secondaryAccent.copy(alpha = 0.90f),
                        startAngle = 215f,
                        sweepAngle = 106f,
                        useCenter = false,
                        topLeft = midTL,
                        size = midArc,
                        style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Inner tight incandescent vortex ring
                val innerArc = Size(radius * 0.54f, radius * 0.54f)
                val innerTL = Offset(center.x - innerArc.width / 2f, center.y - innerArc.height / 2f)

                rotate(degrees = rotationAngle * 2.1f, pivot = center) {
                    drawArc(
                        color = Color.White.copy(alpha = 0.94f),
                        startAngle = 15f,
                        sweepAngle = 130f,
                        useCenter = false,
                        topLeft = innerTL,
                        size = innerArc,
                        style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFFFFB74D).copy(alpha = 0.88f),
                        startAngle = 195f,
                        sweepAngle = 120f,
                        useCenter = false,
                        topLeft = innerTL,
                        size = innerArc,
                        style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Bright incandescent core glint
                drawCircle(
                    color = Color(0xFFFFFDF7),
                    radius = radius * 0.16f,
                    center = center
                )
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = "Apps",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                lineHeight = 12.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = palette.secondaryAccent,
            maxLines = 1,
            softWrap = false
        )
    }
}
