package com.shinobi.launcher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.core.model.AnimationIntensity
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class ChakraMote(
    val baseX: Float,
    val baseY: Float,
    val speed: Float,
    val sizeDp: Float,
    val phase: Float,
    val alpha: Float,
    val isSecondary: Boolean
)

/**
 * Lightweight, lifecycle-scoped Canvas ambient particle layer representing
 * Mount Myoboku natural-energy motes.
 *
 * Automatically pauses/skips rendering when [intensity] is OFF or [enabled] is false
 * (e.g., when Battery Saver performance mode is selected).
 */
@Composable
fun ChakraParticleLayer(
    intensity: AnimationIntensity,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled || intensity == AnimationIntensity.OFF || intensity.particleCount <= 0) {
        return
    }

    val pack = LocalShinobiThemePack.current
    val motes = remember(intensity.particleCount, pack.themeId) {
        val rng = Random(pack.themeId.hashCode())
        List(intensity.particleCount) { idx ->
            ChakraMote(
                baseX = rng.nextFloat(),
                baseY = rng.nextFloat(),
                speed = 0.25f + rng.nextFloat() * 0.55f,
                sizeDp = pack.motionSpec.particleSizeMinDp +
                    rng.nextFloat() * (pack.motionSpec.particleSizeMaxDp - pack.motionSpec.particleSizeMinDp),
                phase = rng.nextFloat() * 2f * PI.toFloat(),
                alpha = 0.16f + rng.nextFloat() * 0.34f,
                isSecondary = idx % 3 == 0
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "chakra_motes")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "chakra_phase"
    )

    val primaryColor = pack.palette.particlePrimary
    val secondaryColor = pack.palette.particleSecondary

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val angle = progress * 2f * PI.toFloat()

        motes.forEach { mote ->
            val yTravel = (mote.baseY - (progress * mote.speed)) % 1f
            val wrappedY = if (yTravel < 0f) yTravel + 1f else yTravel
            val xDrift = sin(angle + mote.phase) * 0.025f

            val x = (mote.baseX + xDrift).coerceIn(0f, 1f) * width
            val y = wrappedY * height
            val pulse = 0.65f + 0.35f * sin(angle * 2f + mote.phase)
            val color = (if (mote.isSecondary) secondaryColor else primaryColor)
                .copy(alpha = mote.alpha * pulse)

            drawCircle(
                color = color,
                radius = mote.sizeDp.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}
