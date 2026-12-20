package com.shinobi.launcher.ui.itachi

import android.view.SoundEffectConstants
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shinobi.launcher.R
import com.shinobi.launcher.core.model.AnimationIntensity
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Navigation ability destinations accessed via Itachi's circular Sharingan ring.
 */
enum class SharinganDestination(
    val label: String,
    @DrawableRes val iconRes: Int
) {
    APPS("Apps", R.drawable.ic_dock_drawer),
    MUSIC("Music", R.drawable.ic_ui_graphic_eq),
    GALLERY("Gallery", R.drawable.ic_ui_wallpaper),
    SETTINGS("Settings", R.drawable.ic_ui_settings)
}

/**
 * Circular Sharingan-inspired radial navigation ring for Itachi Uchiha Edition.
 *
 * Distinct from both Sage Mode's 2x2 rectangular cards and Kurama Edition's 6-node crescent arc:
 * features a centered rotating Mangekyō Sharingan core ringed by an outer crimson orbital halo
 * and 4 cardinal Sharingan nodes for **Apps**, **Music**, **Gallery**, and **Settings**.
 */
@Composable
fun ItachiSharinganNav(
    sharinganIntensity: AnimationIntensity,
    animateEnabled: Boolean,
    hapticEnabled: Boolean,
    soundEnabled: Boolean,
    onSelectDestination: (SharinganDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

    fun triggerAction(destination: SharinganDestination) {
        if (hapticEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        if (soundEnabled) {
            view.playSoundEffect(SoundEffectConstants.CLICK)
        }
        onSelectDestination(destination)
    }

    val ringRotateDeg: Float
    val ringPulse: Float
    if (animateEnabled && sharinganIntensity != AnimationIntensity.OFF) {
        val transition = rememberInfiniteTransition(label = "sharingan_wheel")
        val rot by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 18_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sharingan_wheel_rot"
        )
        val pulse by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3_200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sharingan_wheel_pulse"
        )
        ringRotateDeg = rot
        ringPulse = pulse
    } else {
        ringRotateDeg = 0f
        ringPulse = 0.25f
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(174.dp),
        contentAlignment = Alignment.Center
    ) {
        val density = LocalDensity.current
        val wPx = with(density) { maxWidth.toPx() }
        val hPx = with(density) { maxHeight.toPx() }
        val center = Offset(wPx / 2f, hPx / 2f)

        val compact = maxWidth < 340.dp
        val orbitRadiusDp = if (compact) 54.dp else 60.dp
        val orbitRadiusPx = with(density) { orbitRadiusDp.toPx() }
        val coreSize = if (compact) 52.dp else 58.dp
        val nodeSize = if (compact) 38.dp else 42.dp

        // Sharingan outer dark glass disc, crimson orbital ring, and 3 rotating cardinal segments
        Canvas(modifier = Modifier.fillMaxSize()) {
            val discRadius = orbitRadiusPx + with(density) { 18.dp.toPx() }

            // Soft obsidian charcoal glass sphere behind the circular ring
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color(0xFF480C18).copy(alpha = 0.22f + ringPulse * 0.14f),
                    0.68f to Color(0xFF17171D).copy(alpha = 0.78f),
                    1.0f to Color(0xFF08090D).copy(alpha = 0.10f),
                    center = center,
                    radius = discRadius
                ),
                center = center,
                radius = discRadius
            )

            // Main Sharingan red orbital track linking the 4 ability nodes
            drawCircle(
                color = Color(0xFFA8172D).copy(alpha = 0.42f + ringPulse * 0.22f),
                radius = orbitRadiusPx,
                center = center,
                style = Stroke(width = 1.2.dp.toPx())
            )

            // Rotating inner crimson orbital arcs
            val innerArcDiameter = orbitRadiusPx * 1.48f
            val arcTopLeft = Offset(
                center.x - innerArcDiameter / 2f,
                center.y - innerArcDiameter / 2f
            )
            rotate(degrees = ringRotateDeg, pivot = center) {
                repeat(3) { idx ->
                    drawArc(
                        color = Color(0xFFD92738).copy(alpha = 0.45f + ringPulse * 0.24f),
                        startAngle = idx * 120f + 16f,
                        sweepAngle = 56f,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = Size(innerArcDiameter, innerArcDiameter),
                        style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }

        // Center Mangekyō Eye Core (opens Apps Drawer with subtle pulse)
        Box(
            modifier = Modifier
                .size(coreSize)
                .clip(CircleShape)
                .background(Color(0xFF08090D).copy(alpha = 0.90f))
                .border(
                    width = 1.dp,
                    color = Color(0xFFD92738).copy(alpha = 0.56f),
                    shape = CircleShape
                )
                .clickable { triggerAction(SharinganDestination.APPS) },
            contentAlignment = Alignment.Center
        ) {
            MangekyoSharinganCrest(
                size = coreSize - 10.dp,
                intensity = sharinganIntensity,
                animateEnabled = animateEnabled
            )
        }

        // 4 Radial Ability Nodes positioned cleanly around the Sharingan Ring
        val nodeAngles = listOf(
            SharinganDestination.APPS to -90f,     // Top (12 o'clock)
            SharinganDestination.MUSIC to 180f,    // Left (9 o'clock)
            SharinganDestination.GALLERY to 0f,    // Right (3 o'clock)
            SharinganDestination.SETTINGS to 90f   // Bottom (6 o'clock)
        )
        val halfBoxWidthPx = with(density) { ((nodeSize + 24.dp) / 2).toPx() }
        val halfNodeHeightPx = with(density) { ((nodeSize + 16.dp) / 2).toPx() }

        nodeAngles.forEach { (destination, angleDeg) ->
            val rad = Math.toRadians(angleDeg.toDouble())
            val nx = center.x + (cos(rad) * orbitRadiusPx).toFloat()
            val ny = center.y + (sin(rad) * orbitRadiusPx).toFloat()

            SharinganAbilityNode(
                destination = destination,
                circleSize = nodeSize,
                onClick = { triggerAction(destination) },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset {
                        IntOffset(
                            (nx - halfBoxWidthPx).roundToInt(),
                            (ny - halfNodeHeightPx).roundToInt()
                        )
                    }
            )
        }
    }
}

@Composable
private fun SharinganAbilityNode(
    destination: SharinganDestination,
    circleSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(stiffness = 680f),
        label = "sharingan_node_scale"
    )

    Column(
        modifier = modifier
            .size(width = circleSize + 24.dp, height = circleSize + 18.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Box(
            modifier = Modifier
                .size(circleSize)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        0.0f to Color(0xFF480C18).copy(alpha = 0.72f),
                        0.72f to Color(0xFF17171D).copy(alpha = 0.96f),
                        1.0f to Color(0xFF08090D)
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        0.0f to Color(0xFFD92738).copy(alpha = 0.78f),
                        1.0f to Color(0xFFA8172D).copy(alpha = 0.45f)
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = destination.iconRes),
                contentDescription = destination.label,
                tint = Color(0xFFF3EEEC),
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = destination.label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 8.5.sp,
                lineHeight = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            ),
            color = Color(0xFFB7A9A0)
        )
    }
}
