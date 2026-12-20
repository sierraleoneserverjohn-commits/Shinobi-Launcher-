package com.shinobi.launcher.ui.kurama

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.shinobi.launcher.core.data.AssetPresenceChecker
import com.shinobi.launcher.core.model.AnimationIntensity
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import kotlin.math.PI
import kotlin.math.sin

private data class KuramaEmber(
    val xFraction: Float,
    val baseY: Float,
    val radiusDp: Float,
    val speedFactor: Float,
    val phase: Float,
    val isGoldSpark: Boolean
)

/**
 * Atmospheric volcanic backdrop layer for Kurama Edition.
 *
 * Honesty note: The bundled artwork is a flat composite image (no separate transparent
 * cloak/tail layers exist yet). To avoid warping Naruto's or Kurama's faces, this layer
 * implements only clean non-distorting cinematic motion:
 *  - Slow restrained breathing zoom (`1.00f -> 1.032f`)
 *  - Subtle crimson/gold sky lighting pulse behind Kurama
 *  - Drifting volcanic embers and lower-mid golden chakra sparks around Naruto
 */
@Composable
fun KuramaBackdropLayer(
    assetPath: String,
    fallbackDrawableRes: Int,
    customWallpaperUri: String?,
    animationIntensity: AnimationIntensity,
    animateEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pack = LocalShinobiThemePack.current
    val bitmap = remember(assetPath, customWallpaperUri) {
        if (!customWallpaperUri.isNullOrBlank()) {
            AssetPresenceChecker.loadBitmapFromUriOrNull(context, customWallpaperUri, maxDimensionPx = 1920)
                ?: AssetPresenceChecker.loadBitmapOrNull(context, assetPath, maxDimensionPx = 1920)
        } else {
            AssetPresenceChecker.loadBitmapOrNull(context, assetPath, maxDimensionPx = 1920)
        }
    }

    val shouldAnimate = animateEnabled && animationIntensity != AnimationIntensity.OFF
    val emberCount = if (shouldAnimate) {
        when (animationIntensity) {
            AnimationIntensity.OFF -> 0
            AnimationIntensity.SUBTLE -> 12
            AnimationIntensity.BALANCED -> 22
            AnimationIntensity.CINEMATIC -> 32
        }
    } else {
        0
    }

    val embers = remember(emberCount) {
        List(emberCount) { idx ->
            val seed = (idx + 1) * 37
            KuramaEmber(
                xFraction = ((seed * 19) % 100) / 100f,
                baseY = ((seed * 29) % 100) / 100f,
                radiusDp = 1.4f + ((seed * 7) % 24) / 10f,
                speedFactor = 0.65f + ((seed * 13) % 70) / 100f,
                phase = ((seed * 11) % 628) / 100f,
                isGoldSpark = idx % 3 != 0
            )
        }
    }

    val breathScale: Float
    val auraPulse: Float
    val driftProgress: Float

    if (shouldAnimate) {
        val transition = rememberInfiniteTransition(label = "kurama_atmosphere")
        val breath by transition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.032f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12_000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "kurama_breath"
        )
        val aura by transition.animateFloat(
            initialValue = 0.0f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4_200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "kurama_aura_pulse"
        )
        val drift by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 9_500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "kurama_ember_drift"
        )
        breathScale = breath
        auraPulse = aura
        driftProgress = drift
    } else {
        breathScale = 1.0f
        auraPulse = 0.25f
        driftProgress = 0f
    }

    Box(modifier = modifier.fillMaxSize()) {
        // 1. Flat Naruto & Kurama key visual with subtle breathing scale (zero face distortion)
        val imageModifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = breathScale
                scaleY = breathScale
            }
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Naruto and Kurama wallpaper",
                contentScale = ContentScale.Crop,
                modifier = imageModifier
            )
        } else {
            Image(
                painter = painterResource(id = fallbackDrawableRes),
                contentDescription = "Kurama backdrop placeholder",
                contentScale = ContentScale.Crop,
                modifier = imageModifier
            )
        }

        // 2. Dynamic atmospheric crimson-gold lighting pulse over volcanic sky
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color(0xFFC92820).copy(alpha = 0.08f + auraPulse * 0.14f),
                    0.55f to Color(0xFFF26419).copy(alpha = 0.04f + auraPulse * 0.07f),
                    1.0f to Color.Transparent,
                    center = Offset(w * 0.5f, h * 0.36f),
                    radius = w * 0.72f
                ),
                center = Offset(w * 0.5f, h * 0.36f),
                radius = w * 0.72f
            )
            // Lower chakra glow around Naruto foreground
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color(0xFFFFB627).copy(alpha = 0.06f + auraPulse * 0.10f),
                    1.0f to Color.Transparent,
                    center = Offset(w * 0.5f, h * 0.62f),
                    radius = w * 0.44f
                ),
                center = Offset(w * 0.5f, h * 0.62f),
                radius = w * 0.44f
            )
        }

        // 3. Careful readability vignette keeping Naruto & Kurama faces wide open
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xFF070506).copy(alpha = 0.76f),
                        0.22f to Color(0xFF070506).copy(alpha = 0.18f),
                        0.60f to Color(0xFF070506).copy(alpha = 0.06f),
                        0.78f to Color(0xFF0A0506).copy(alpha = 0.58f),
                        1.0f to Color(0xFF070506).copy(alpha = 0.94f)
                    )
                )
        )

        // 4. Drifting volcanic embers & golden chakra sparks
        if (embers.isNotEmpty()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                embers.forEach { ember ->
                    val yRaw = (ember.baseY - driftProgress * ember.speedFactor) % 1f
                    val yNorm = if (yRaw < 0f) yRaw + 1f else yRaw
                    val sway = sin((yNorm * 2f * PI + ember.phase).toDouble()).toFloat() * 16f
                    val alphaFade = (sin((yNorm * PI).toDouble()).toFloat().coerceIn(0f, 1f)) * 0.78f
                    val px = (ember.xFraction * w + sway).coerceIn(0f, w)
                    val py = yNorm * h
                    val color = if (ember.isGoldSpark) {
                        pack.palette.secondaryAccent
                    } else {
                        pack.palette.primaryAccent
                    }
                    val radiusPx = ember.radiusDp * density
                    drawCircle(
                        color = color.copy(alpha = alphaFade * 0.30f),
                        radius = radiusPx * 2.4f,
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = color.copy(alpha = alphaFade),
                        radius = radiusPx,
                        center = Offset(px, py)
                    )
                }
            }
        }
    }
}
