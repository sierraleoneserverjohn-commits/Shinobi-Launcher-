package com.shinobi.launcher.ui.minato

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.shape.CutCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
 * Navigation destinations for Minato's Flying Raijin Navigation Strip.
 */
enum class RaijinDestination(
    val label: String,
    @DrawableRes val iconRes: Int,
    val isBlueAccent: Boolean = false
) {
    APPS("Apps", R.drawable.ic_dock_drawer),
    MUSIC("Music", R.drawable.ic_ui_graphic_eq, isBlueAccent = true),
    GALLERY("Gallery", R.drawable.ic_ui_wallpaper),
    SETTINGS("Settings", R.drawable.ic_ui_settings)
}

/**
 * Distinct Flying Raijin Seal-Bar Navigation for Minato Namikaze Edition.
 *
 * Visually distinct from both Itachi's circular orbital Sharingan wheel and Kurama's crescent arc:
 * renders an architectural obsidian glass seal bar bisected by a luminous gold Hiraishin track,
 * featuring chamfered kunai-inspired action seals for **Apps**, **Music**, **Gallery**, and
 * **Settings**, flanking a glowing center Flying Raijin kunai crest.
 */
@Composable
fun MinatoRaijinNav(
    intensity: AnimationIntensity,
    animateEnabled: Boolean,
    hapticEnabled: Boolean,
    onSelectDestination: (RaijinDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    fun trigger(dest: RaijinDestination) {
        if (hapticEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        onSelectDestination(dest)
    }

    val goldGlow = if (animateEnabled && intensity != AnimationIntensity.OFF) {
        val transition = rememberInfiniteTransition(label = "raijin_nav_glow")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2_600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "raijin_nav_pulse"
        )
        p
    } else {
        0.35f
    }

    val barShape = CutCornerShape(
        topStart = 12.dp,
        topEnd = 12.dp,
        bottomStart = 12.dp,
        bottomEnd = 12.dp
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(barShape)
            .background(
                Brush.horizontalGradient(
                    0.0f to Color(0xFF0A0D16).copy(alpha = 0.88f),
                    0.5f to Color(0xFF141926).copy(alpha = 0.92f),
                    1.0f to Color(0xFF0A0D16).copy(alpha = 0.88f)
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    0.0f to Color(0xFFF5C542).copy(alpha = 0.36f),
                    0.5f to Color(0xFFFFD84D).copy(alpha = 0.72f + goldGlow * 0.20f),
                    1.0f to Color(0xFF38BDF8).copy(alpha = 0.44f)
                ),
                shape = barShape
            )
            .padding(horizontal = 10.dp, vertical = 10.dp)
    ) {
        // Horizontal Flying Raijin energy conduit line spanning behind all 4 seals
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .align(Alignment.TopCenter)
        ) {
            val midY = size.height * 0.44f
            drawLine(
                brush = Brush.horizontalGradient(
                    0.0f to Color.Transparent,
                    0.18f to Color(0xFFF5C542).copy(alpha = 0.35f + goldGlow * 0.28f),
                    0.50f to Color(0xFFFFD84D).copy(alpha = 0.78f),
                    0.82f to Color(0xFF38BDF8).copy(alpha = 0.35f + goldGlow * 0.22f),
                    1.0f to Color.Transparent
                ),
                start = Offset(0f, midY),
                end = Offset(size.width, midY),
                strokeWidth = 1.4.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            RaijinNavSealButton(
                destination = RaijinDestination.APPS,
                pulse = goldGlow,
                onClick = { trigger(RaijinDestination.APPS) },
                modifier = Modifier.weight(1f)
            )
            RaijinNavSealButton(
                destination = RaijinDestination.MUSIC,
                pulse = goldGlow,
                onClick = { trigger(RaijinDestination.MUSIC) },
                modifier = Modifier.weight(1f)
            )

            // Center Hiraishin Formula Beacon (launches Apps Drawer)
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .size(40.dp)
                    .clip(CutCornerShape(10.dp))
                    .background(Color(0xFF0B0E17))
                    .border(
                        width = 1.1.dp,
                        color = Color(0xFFFFD84D).copy(alpha = 0.65f + goldGlow * 0.28f),
                        shape = CutCornerShape(10.dp)
                    )
                    .clickable { trigger(RaijinDestination.APPS) },
                contentAlignment = Alignment.Center
            ) {
                HiraishinSealCrest(
                    size = 26.dp,
                    intensity = intensity,
                    animateEnabled = animateEnabled
                )
            }

            RaijinNavSealButton(
                destination = RaijinDestination.GALLERY,
                pulse = goldGlow,
                onClick = { trigger(RaijinDestination.GALLERY) },
                modifier = Modifier.weight(1f)
            )
            RaijinNavSealButton(
                destination = RaijinDestination.SETTINGS,
                pulse = goldGlow,
                onClick = { trigger(RaijinDestination.SETTINGS) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun RaijinNavSealButton(
    destination: RaijinDestination,
    pulse: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "raijin_seal_scale"
    )
    val accent = if (destination.isBlueAccent) Color(0xFF38BDF8) else Color(0xFFFFD84D)
    val sealShape = CutCornerShape(9.dp)

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(10.dp))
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
                .clip(sealShape)
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xFF1A2030),
                        1.0f to Color(0xFF0B0E17)
                    )
                )
                .border(
                    width = 1.dp,
                    color = accent.copy(alpha = 0.56f + pulse * 0.24f),
                    shape = sealShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = destination.iconRes),
                contentDescription = destination.label,
                tint = Color(0xFFF8FAFC),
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
            color = accent.copy(alpha = 0.92f)
        )
    }
}
