package com.shinobi.launcher.ui.sasuke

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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shinobi.launcher.R
import com.shinobi.launcher.core.model.AnimationIntensity

/**
 * Navigation destinations for Sasuke's Ultimate Shadow circular arc navigation.
 */
enum class SasukeShadowDestination(
    val label: String,
    @DrawableRes val iconRes: Int,
    val accentHex: Long
) {
    APPS("Apps", R.drawable.ic_dock_drawer, 0xFF9333EA),
    MUSIC("Music", R.drawable.ic_ui_graphic_eq, 0xFF38BDF8),
    GALLERY("Gallery", R.drawable.ic_ui_wallpaper, 0xFFDC2626),
    SETTINGS("Settings", R.drawable.ic_ui_settings, 0xFFCBD5E1)
}

/**
 * Distinctive obsidian-glass arc navigation built for Sasuke Uchiha Edition — Ultimate Shadow.
 *
 * Visually distinct from:
 *  - Itachi's flat crimson cardinal Sharingan wheel
 *  - Minato's chamfered horizontal gold Flying Raijin bar
 *  - Kurama's fiery crescent orbit arc
 *
 * Features concentric violet Rinnegan chakra arcs, electric-blue Chidori edge glow,
 * circular Mangekyō-ring action nodes flanking a central interactive Eye Power Core button.
 */
@Composable
fun SasukeShadowNav(
    eyeMode: SasukeEyeMode,
    eyeActivated: Boolean,
    intensity: AnimationIntensity,
    animateEnabled: Boolean,
    hapticEnabled: Boolean,
    onToggleEyePower: () -> Unit,
    onSelectDestination: (SasukeShadowDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    fun trigger(dest: SasukeShadowDestination) {
        if (hapticEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        onSelectDestination(dest)
    }

    val pulse: Float
    val ringRot: Float
    if (animateEnabled && intensity != AnimationIntensity.OFF) {
        val transition = rememberInfiniteTransition(label = "sasuke_nav_rings")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2_400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sasuke_nav_pulse"
        )
        val r by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 18_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sasuke_nav_rot"
        )
        pulse = p
        ringRot = r
    } else {
        pulse = 0.35f
        ringRot = 0f
    }

    val shellShape = RoundedCornerShape(30.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shellShape)
            .background(
                Brush.horizontalGradient(
                    0.0f to Color(0xFF0A0812).copy(alpha = 0.90f),
                    0.5f to Color(0xFF140D24).copy(alpha = 0.94f),
                    1.0f to Color(0xFF0A0812).copy(alpha = 0.90f)
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    0.0f to Color(0xFF6D28D9).copy(alpha = 0.56f),
                    0.5f to Color(0xFF38BDF8).copy(alpha = 0.62f + pulse * 0.24f),
                    1.0f to Color(0xFFDC2626).copy(alpha = 0.48f)
                ),
                shape = shellShape
            )
            .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
        // Subtle sweeping Rinnegan chakra arc spanning across the pill container
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .align(Alignment.Center)
        ) {
            val arcW = size.width * 0.96f
            val arcH = size.height * 2.2f
            val left = (size.width - arcW) * 0.5f
            val top = size.height * 0.42f - arcH * 0.5f
            drawArc(
                brush = Brush.horizontalGradient(
                    0.0f to Color.Transparent,
                    0.22f to Color(0xFF9333EA).copy(alpha = 0.34f + pulse * 0.24f),
                    0.50f to Color(0xFF38BDF8).copy(alpha = 0.58f),
                    0.78f to Color(0xFFDC2626).copy(alpha = 0.34f + pulse * 0.20f),
                    1.0f to Color.Transparent
                ),
                startAngle = 198f,
                sweepAngle = 144f,
                useCenter = false,
                topLeft = Offset(left, top),
                size = Size(arcW, arcH),
                style = Stroke(width = 1.25.dp.toPx(), cap = StrokeCap.Round)
            )

            // Center rotating Mangekyo/Rinnegan halo ring behind core button
            val center = Offset(size.width / 2f, size.height / 2f)
            val coreR = 26.dp.toPx()
            rotate(degrees = ringRot, pivot = center) {
                drawArc(
                    color = if (eyeMode == SasukeEyeMode.MANGEKYO) Color(0xFFDC2626).copy(alpha = 0.55f)
                    else Color(0xFFA78BFA).copy(alpha = 0.62f),
                    startAngle = 0f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(center.x - coreR, center.y - coreR),
                    size = Size(coreR * 2f, coreR * 2f),
                    style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = Color(0xFF38BDF8).copy(alpha = 0.50f),
                    startAngle = 180f,
                    sweepAngle = 95f,
                    useCenter = false,
                    topLeft = Offset(center.x - coreR, center.y - coreR),
                    size = Size(coreR * 2f, coreR * 2f),
                    style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ShadowOrbNavButton(
                destination = SasukeShadowDestination.APPS,
                pulse = pulse,
                onClick = { trigger(SasukeShadowDestination.APPS) },
                modifier = Modifier.weight(1f)
            )
            ShadowOrbNavButton(
                destination = SasukeShadowDestination.MUSIC,
                pulse = pulse,
                onClick = { trigger(SasukeShadowDestination.MUSIC) },
                modifier = Modifier.weight(1f)
            )

            // Central interactive Eye Power Core (toggles Mangekyō <-> Rinnegan + activates aura burst)
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF06070B))
                    .border(
                        width = 1.1.dp,
                        color = if (eyeMode == SasukeEyeMode.MANGEKYO) {
                            Color(0xFFDC2626).copy(alpha = 0.72f + pulse * 0.24f)
                        } else {
                            Color(0xFF9333EA).copy(alpha = 0.78f + pulse * 0.20f)
                        },
                        shape = CircleShape
                    )
                    .clickable {
                        if (hapticEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleEyePower()
                    },
                contentAlignment = Alignment.Center
            ) {
                if (eyeMode == SasukeEyeMode.MANGEKYO) {
                    EternalMangekyoCrest(
                        size = 34.dp,
                        intensity = intensity,
                        animateEnabled = animateEnabled,
                        activated = eyeActivated
                    )
                } else {
                    RinneganCrest(
                        size = 34.dp,
                        intensity = intensity,
                        animateEnabled = animateEnabled,
                        activated = eyeActivated
                    )
                }
            }

            ShadowOrbNavButton(
                destination = SasukeShadowDestination.GALLERY,
                pulse = pulse,
                onClick = { trigger(SasukeShadowDestination.GALLERY) },
                modifier = Modifier.weight(1f)
            )
            ShadowOrbNavButton(
                destination = SasukeShadowDestination.SETTINGS,
                pulse = pulse,
                onClick = { trigger(SasukeShadowDestination.SETTINGS) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ShadowOrbNavButton(
    destination: SasukeShadowDestination,
    pulse: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.89f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "sasuke_orb_scale"
    )
    val accent = Color(destination.accentHex)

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
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        0.0f to Color(0xFF1F1835),
                        1.0f to Color(0xFF0A0912)
                    )
                )
                .border(
                    width = 1.dp,
                    color = accent.copy(alpha = 0.56f + pulse * 0.24f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = destination.iconRes),
                contentDescription = destination.label,
                tint = Color(0xFFE2E8F0),
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = destination.label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 8.5.sp,
                lineHeight = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            ),
            color = accent.copy(alpha = 0.94f)
        )
    }
}
