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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shinobi.launcher.core.model.AnimationIntensity
import com.shinobi.launcher.core.model.DockStyle
import com.shinobi.launcher.core.model.ResolvedShortcut
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.theme.resolve

/**
 * Premium cinematic bottom navigation dock featuring refined dark translucent glass,
 * golden-orange border accents, functional app shortcuts, and a central Rasengan-inspired
 * App Drawer button that never blocks neighboring touch targets.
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
    modifier: Modifier = Modifier
) {
    val pack = LocalShinobiThemePack.current
    val palette = pack.palette
    val dockShape = RoundedCornerShape(28.dp)

    val containerAlpha = if (allowTransparency) {
        when (dockStyle) {
            DockStyle.GLASS_GOLD -> 0.80f
            DockStyle.OBSIDIAN_MINIMAL -> 0.90f
            DockStyle.SAGE_AURA -> 0.78f
        }
    } else {
        0.94f
    }

    val backgroundBrush = when (dockStyle) {
        DockStyle.GLASS_GOLD -> Brush.verticalGradient(
            0.0f to Color(0xFF1F222C).copy(alpha = containerAlpha),
            1.0f to palette.backgroundDeep.copy(alpha = (containerAlpha + 0.12f).coerceAtMost(0.96f))
        )
        DockStyle.OBSIDIAN_MINIMAL -> Brush.verticalGradient(
            0.0f to Color(0xFF14161D).copy(alpha = containerAlpha),
            1.0f to palette.backgroundDeep.copy(alpha = 0.96f)
        )
        DockStyle.SAGE_AURA -> Brush.verticalGradient(
            0.0f to palette.sageAccent.copy(alpha = 0.22f),
            0.35f to Color(0xFF181D1A).copy(alpha = containerAlpha),
            1.0f to palette.backgroundDeep.copy(alpha = 0.94f)
        )
    }

    val borderBrush = when (dockStyle) {
        DockStyle.GLASS_GOLD -> Brush.linearGradient(
            0.0f to palette.secondaryAccent.copy(alpha = 0.44f),
            0.5f to palette.borderHairline.copy(alpha = 0.24f),
            1.0f to palette.primaryAccent.copy(alpha = 0.42f)
        )
        DockStyle.OBSIDIAN_MINIMAL -> Brush.linearGradient(
            0.0f to palette.borderHairline.copy(alpha = 0.28f),
            1.0f to palette.borderHairline.copy(alpha = 0.14f)
        )
        DockStyle.SAGE_AURA -> Brush.linearGradient(
            0.0f to palette.sageAccent.copy(alpha = 0.55f),
            0.5f to palette.secondaryAccent.copy(alpha = 0.30f),
            1.0f to palette.primaryAccent.copy(alpha = 0.36f)
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(dockShape)
            .background(backgroundBrush)
            .border(width = 1.dp, brush = borderBrush, shape = dockShape)
            .padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            leftShortcuts.forEach { shortcut ->
                SageDockIconSlot(
                    shortcut = shortcut,
                    iconSize = iconSize,
                    onClick = { onLaunchShortcut(shortcut) },
                    modifier = Modifier.weight(1f)
                )
            }

            RasenganDrawerButton(
                size = (iconSize * 1.06f).coerceIn(50.dp, 62.dp),
                animate = animateRasengan && animationIntensity != AnimationIntensity.OFF,
                onClick = onOpenDrawer,
                modifier = Modifier.weight(1.15f)
            )

            rightShortcuts.forEach { shortcut ->
                SageDockIconSlot(
                    shortcut = shortcut,
                    iconSize = iconSize,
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
    iconSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pack = LocalShinobiThemePack.current
    val visualSpec = pack.shortcutVisuals[shortcut.type] ?: return
    val accent = pack.palette.resolve(visualSpec.tintColorRole)
    val tileSize = (iconSize * 0.88f).coerceIn(40.dp, 50.dp)
    val shape = RoundedCornerShape((tileSize * 0.28f).coerceIn(11.dp, 16.dp))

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
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(tileSize)
                .aspectRatio(1f)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xFF20232E).copy(alpha = 0.90f),
                        1.0f to pack.palette.backgroundDeep.copy(alpha = 0.94f)
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        0.0f to accent.copy(alpha = 0.48f),
                        1.0f to pack.palette.borderHairline.copy(alpha = 0.22f)
                    ),
                    shape = shape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = visualSpec.emblemDrawable),
                contentDescription = shortcut.label,
                tint = accent,
                modifier = Modifier.size(tileSize * 0.50f)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = shortcut.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                lineHeight = 12.sp
            ),
            color = pack.palette.textSecondary,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(56.dp)
        )
    }
}

@Composable
private fun RasenganDrawerButton(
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
        label = "rasengan_press_scale"
    )

    val rotationAngle = if (animate) {
        val transition = rememberInfiniteTransition(label = "rasengan_spin")
        val angle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7_500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "rasengan_angle"
        )
        angle
    } else {
        24f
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
            .padding(vertical = 2.dp),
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

                // Outer Sage Mode golden-orange chakra aura halo
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to palette.secondaryAccent.copy(alpha = 0.24f),
                        0.72f to palette.primaryAccent.copy(alpha = 0.16f),
                        1.0f to Color.Transparent
                    ),
                    radius = radius,
                    center = center
                )

                // Dark obsidian ring housing
                drawCircle(
                    color = Color(0xFF10131A).copy(alpha = 0.92f),
                    radius = radius * 0.86f,
                    center = center
                )
                drawCircle(
                    brush = Brush.linearGradient(
                        0.0f to palette.secondaryAccent.copy(alpha = 0.65f),
                        1.0f to palette.primaryAccent.copy(alpha = 0.55f)
                    ),
                    radius = radius * 0.86f,
                    center = center,
                    style = Stroke(width = 1.2.dp.toPx())
                )

                // Swirling Rasengan chakra sphere core (subtle cyan-white tribute)
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to Color(0xFFF6FDFF),
                        0.32f to Color(0xFF9DE8FF),
                        0.68f to Color(0xFF2FA8E8).copy(alpha = 0.72f),
                        1.0f to Color.Transparent
                    ),
                    radius = radius * 0.66f,
                    center = center
                )

                // Lightweight rotating chakra swirl arcs
                val arcSize1 = Size(radius * 1.18f, radius * 1.18f)
                val topLeft1 = Offset(center.x - arcSize1.width / 2f, center.y - arcSize1.height / 2f)
                val arcSize2 = Size(radius * 0.88f, radius * 0.88f)
                val topLeft2 = Offset(center.x - arcSize2.width / 2f, center.y - arcSize2.height / 2f)

                rotate(degrees = rotationAngle, pivot = center) {
                    drawArc(
                        color = Color(0xFFE5FAFF).copy(alpha = 0.82f),
                        startAngle = 0f,
                        sweepAngle = 115f,
                        useCenter = false,
                        topLeft = topLeft1,
                        size = arcSize1,
                        style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = palette.secondaryAccent.copy(alpha = 0.70f),
                        startAngle = 180f,
                        sweepAngle = 95f,
                        useCenter = false,
                        topLeft = topLeft1,
                        size = arcSize1,
                        style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                rotate(degrees = -rotationAngle * 1.25f, pivot = center) {
                    drawArc(
                        color = Color(0xFFFFFFFF).copy(alpha = 0.88f),
                        startAngle = 60f,
                        sweepAngle = 110f,
                        useCenter = false,
                        topLeft = topLeft2,
                        size = arcSize2,
                        style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFF7DDFFF).copy(alpha = 0.78f),
                        startAngle = 240f,
                        sweepAngle = 100f,
                        useCenter = false,
                        topLeft = topLeft2,
                        size = arcSize2,
                        style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Bright focused core glint
                drawCircle(
                    color = Color.White.copy(alpha = 0.90f),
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
