package com.shinobi.launcher.ui.sasuke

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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.core.data.AssetPresenceChecker
import com.shinobi.launcher.core.model.AnimationIntensity
import com.shinobi.launcher.theme.packs.SasukeUltimateShadowPack
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

private data class ShadowChakraParticle(
    val xFraction: Float,
    val baseY: Float,
    val radiusDp: Float,
    val speedFactor: Float,
    val swayDp: Float,
    val phase: Float,
    val colorKind: Int // 0 = violet, 1 = electric blue, 2 = crimson, 3 = silver
)

/**
 * Layered cinematic backdrop for Sasuke Uchiha Edition — Ultimate Shadow.
 *
 * Composition layers:
 *  1. Base dark wallpaper (`sasuke_home.webp`) or user custom wallpaper
 *  2. Spectral purple armored **Susanoo** apparition (`sasuke_susanoo.webp`, screen-blended)
 *     breathing smoothly with periodic opacity rise/fade and violet chakra glow
 *  3. Screen-blended **Chidori** plasma burst (`sasuke_chidori.webp`) + live Compose Canvas
 *     branching organic jagged electric-blue lightning arcs flickering irregularly
 *  4. Atmospheric top/bottom obsidian scrims keeping Sasuke's face crystal clear
 *  5. Drifting violet, electric-blue, crimson, and silver chakra motes
 */
@Composable
fun SasukeBackdropLayer(
    fallbackWallpaperAssetPath: String,
    fallbackDrawableRes: Int,
    customWallpaperUri: String?,
    effectIntensity: AnimationIntensity,
    susanooEnabled: Boolean,
    chidoriEnabled: Boolean,
    particlesEnabled: Boolean,
    eyeModeActivated: Boolean,
    motionAllowed: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val baseBitmap = remember(fallbackWallpaperAssetPath, customWallpaperUri) {
        if (!customWallpaperUri.isNullOrBlank()) {
            AssetPresenceChecker.loadBitmapFromUriOrNull(context, customWallpaperUri, maxDimensionPx = 1920)
                ?: AssetPresenceChecker.loadBitmapOrNull(context, fallbackWallpaperAssetPath, maxDimensionPx = 1600)
        } else {
            AssetPresenceChecker.loadBitmapOrNull(context, fallbackWallpaperAssetPath, maxDimensionPx = 1600)
        }
    }

    val susanooBitmap = remember(customWallpaperUri) {
        if (customWallpaperUri.isNullOrBlank()) {
            AssetPresenceChecker.loadBitmapOrNull(
                context,
                SasukeUltimateShadowPack.SUSANOO_LAYER_ASSET_PATH,
                maxDimensionPx = 1400
            )
        } else {
            null
        }
    }

    val chidoriBitmap = remember(customWallpaperUri) {
        if (customWallpaperUri.isNullOrBlank()) {
            AssetPresenceChecker.loadBitmapOrNull(
                context,
                SasukeUltimateShadowPack.CHIDORI_LAYER_ASSET_PATH,
                maxDimensionPx = 720
            )
        } else {
            null
        }
    }

    val effectsActive = motionAllowed && effectIntensity != AnimationIntensity.OFF
    val animateSusanoo = effectsActive && susanooEnabled && susanooBitmap != null
    val animateChidori = effectsActive && chidoriEnabled
    val animateParticles = effectsActive && particlesEnabled

    val particleCount = if (animateParticles) {
        when (effectIntensity) {
            AnimationIntensity.OFF -> 0
            AnimationIntensity.SUBTLE -> 12
            AnimationIntensity.BALANCED -> 22
            AnimationIntensity.CINEMATIC -> 34
        }
    } else {
        0
    }

    val particles = remember(particleCount) {
        List(particleCount) { idx ->
            val seed = (idx + 7) * 53
            ShadowChakraParticle(
                xFraction = ((seed * 19) % 94 + 3) / 100f,
                baseY = ((seed * 31) % 100) / 100f,
                radiusDp = 1.3f + ((seed * 11) % 24) / 10f,
                speedFactor = 0.55f + ((seed * 13) % 80) / 100f,
                swayDp = 8f + (idx % 5) * 4f,
                phase = ((seed * 17) % 628) / 100f,
                colorKind = when {
                    idx % 6 == 0 -> 2 // crimson
                    idx % 4 == 0 -> 3 // silver
                    idx % 2 == 0 -> 1 // electric blue
                    else -> 0         // violet
                }
            )
        }
    }

    val bgScale: Float
    val susanooAlpha: Float
    val susanooScale: Float
    val chidoriFlicker: Float
    val lightningCycle: Float
    val auraPulse: Float

    if (effectsActive) {
        val transition = rememberInfiniteTransition(label = "sasuke_shadow_scene")
        val breath by transition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.022f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12_000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sasuke_bg_breath"
        )
        val susAlpha by transition.animateFloat(
            initialValue = if (eyeModeActivated) 0.24f else 0.14f,
            targetValue = if (eyeModeActivated) 0.54f else 0.36f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5_800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sasuke_susanoo_alpha"
        )
        val susScale by transition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.045f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6_400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sasuke_susanoo_scale"
        )
        val cycle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 10_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sasuke_master_cycle"
        )
        val flicker by transition.animateFloat(
            initialValue = 0.28f,
            targetValue = 0.92f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 420, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sasuke_chidori_flicker"
        )
        val pulse by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3_200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sasuke_aura_pulse"
        )
        bgScale = breath
        susanooAlpha = susAlpha
        susanooScale = susScale
        lightningCycle = cycle
        chidoriFlicker = flicker
        auraPulse = pulse
    } else {
        bgScale = 1.0f
        susanooAlpha = if (susanooEnabled) 0.20f else 0f
        susanooScale = 1.0f
        lightningCycle = 0.1f
        chidoriFlicker = 0.35f
        auraPulse = 0.3f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF06070B))
    ) {
        // 1–4. Offscreen compositing layer so Susanoo & Chidori screen-blend cleanly onto the dark wallpaper
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF06070B))
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.Offscreen
                }
        ) {
            // 1. Base obsidian Sasuke home wallpaper
            if (baseBitmap != null) {
                Image(
                    bitmap = baseBitmap,
                    contentDescription = "Sasuke Uchiha Ultimate Shadow wallpaper",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = bgScale
                            scaleY = bgScale
                        }
                )
            } else {
                Image(
                    painter = painterResource(id = fallbackDrawableRes),
                    contentDescription = "Sasuke Uchiha backdrop",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // 2. Spectral armored purple Susanoo overlay (screen-blended onto dark sky)
            if (susanooEnabled && susanooBitmap != null && customWallpaperUri.isNullOrBlank()) {
                val activeSusanooAlpha = if (animateSusanoo) susanooAlpha else 0.18f
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                        .graphicsLayer {
                            scaleX = susanooScale
                            scaleY = susanooScale
                            translationY = (-8f + sin((lightningCycle * 2f * PI).toDouble()).toFloat() * 5f).dp.toPx()
                        }
                ) {
                    val dstW = size.width.roundToInt().coerceAtLeast(1)
                    val dstH = size.height.roundToInt().coerceAtLeast(1)
                    val srcW = susanooBitmap.width.toFloat().coerceAtLeast(1f)
                    val srcH = susanooBitmap.height.toFloat().coerceAtLeast(1f)
                    val cropScale = maxOf(size.width / srcW, size.height / srcH)
                    val drawW = (srcW * cropScale).roundToInt().coerceAtLeast(1)
                    val drawH = (srcH * cropScale).roundToInt().coerceAtLeast(1)
                    val dx = ((dstW - drawW) / 2f).roundToInt()
                    val dy = ((dstH - drawH) / 2f).roundToInt()
                    drawImage(
                        image = susanooBitmap,
                        dstOffset = IntOffset(dx, dy),
                        dstSize = IntSize(drawW, drawH),
                        alpha = activeSusanooAlpha.coerceIn(0f, 1f),
                        blendMode = BlendMode.Screen
                    )
                }
            }

            // 3. Atmospheric violet & crimson radial chakra aura behind hero
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to Color(0xFF7C3AED).copy(alpha = 0.10f + auraPulse * 0.08f + if (eyeModeActivated) 0.08f else 0f),
                        0.50f to Color(0xFF6D28D9).copy(alpha = 0.05f + auraPulse * 0.04f),
                        1.0f to Color.Transparent,
                        center = Offset(w * 0.50f, h * 0.36f),
                        radius = w * 0.72f
                    ),
                    center = Offset(w * 0.50f, h * 0.36f),
                    radius = w * 0.72f
                )
                // Subtle crimson glint halo when Mangekyo eye activation mode is active
                if (eyeModeActivated) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to Color(0xFFDC2626).copy(alpha = 0.14f + auraPulse * 0.08f),
                            0.55f to Color(0xFF7C3AED).copy(alpha = 0.06f),
                            1.0f to Color.Transparent,
                            center = Offset(w * 0.50f, h * 0.30f),
                            radius = w * 0.54f
                        ),
                        center = Offset(w * 0.50f, h * 0.30f),
                        radius = w * 0.54f
                    )
                }
            }

            // 4. Screen-blended Chidori plasma artwork positioned near lower-right/left edge (clear of face)
            if (chidoriEnabled && chidoriBitmap != null && customWallpaperUri.isNullOrBlank()) {
                val activeChidoriAlpha = if (animateChidori) (0.14f + chidoriFlicker * 0.24f) else 0.12f
                val activeChidoriScale = 1.05f + (chidoriFlicker - 0.5f) * 0.06f
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                        .graphicsLayer {
                            scaleX = activeChidoriScale
                            scaleY = activeChidoriScale
                            translationX = (-size.width * 0.04f)
                            translationY = (size.height * 0.18f)
                        }
                ) {
                    val dstW = size.width.roundToInt().coerceAtLeast(1)
                    val dstH = size.height.roundToInt().coerceAtLeast(1)
                    val srcW = chidoriBitmap.width.toFloat().coerceAtLeast(1f)
                    val srcH = chidoriBitmap.height.toFloat().coerceAtLeast(1f)
                    val cropScale = maxOf(size.width / srcW, size.height / srcH)
                    val drawW = (srcW * cropScale).roundToInt().coerceAtLeast(1)
                    val drawH = (srcH * cropScale).roundToInt().coerceAtLeast(1)
                    val dx = ((dstW - drawW) / 2f).roundToInt()
                    val dy = ((dstH - drawH) / 2f).roundToInt()
                    drawImage(
                        image = chidoriBitmap,
                        dstOffset = IntOffset(dx, dy),
                        dstSize = IntSize(drawW, drawH),
                        alpha = activeChidoriAlpha.coerceIn(0f, 1f),
                        blendMode = BlendMode.Screen
                    )
                }
            }
        }

        // 5. Readability Vignettes — crisp face opening in center, strong obsidian top & bottom scrims
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xFF06070B).copy(alpha = 0.88f),
                        0.20f to Color(0xFF06070B).copy(alpha = 0.20f),
                        0.56f to Color(0xFF06070B).copy(alpha = 0.05f),
                        0.76f to Color(0xFF06070B).copy(alpha = 0.68f),
                        1.0f to Color(0xFF06070B).copy(alpha = 0.96f)
                    )
                )
        )

        // 6. Branching organic jagged Chidori lightning arcs (drawn live on Canvas)
        if (animateChidori) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val pulseA = ((sin(lightningCycle * 22.0 * PI) + 1.0) * 0.5).toFloat()
                val pulseB = ((sin(lightningCycle * 15.0 * PI + 1.8) + 1.0) * 0.5).toFloat()
                val intensityMul = when (effectIntensity) {
                    AnimationIntensity.OFF -> 0f
                    AnimationIntensity.SUBTLE -> 0.52f
                    AnimationIntensity.BALANCED -> 0.78f
                    AnimationIntensity.CINEMATIC -> 1.0f
                }

                // Irregular flicker gates so lightning crackles naturally rather than strobing constantly
                if (pulseA > 0.42f) {
                    val alpha = ((pulseA - 0.42f) / 0.58f) * intensityMul
                    drawChidoriBolt(
                        start = Offset(w * 0.04f, h * 0.62f),
                        end = Offset(w * 0.36f, h * 0.44f),
                        seed = (lightningCycle * 37f).toInt(),
                        alpha = alpha
                    )
                }
                if (pulseB > 0.48f) {
                    val alpha = ((pulseB - 0.48f) / 0.52f) * intensityMul
                    drawChidoriBolt(
                        start = Offset(w * 0.96f, h * 0.55f),
                        end = Offset(w * 0.68f, h * 0.36f),
                        seed = (lightningCycle * 29f).toInt() + 11,
                        alpha = alpha * 0.88f
                    )
                }
                if (eyeModeActivated || effectIntensity == AnimationIntensity.CINEMATIC) {
                    val pulseC = ((sin(lightningCycle * 31.0 * PI + 0.7) + 1.0) * 0.5).toFloat()
                    if (pulseC > 0.56f) {
                        val alpha = ((pulseC - 0.56f) / 0.44f) * intensityMul * 0.82f
                        drawChidoriBolt(
                            start = Offset(w * 0.16f, h * 0.24f),
                            end = Offset(w * 0.42f, h * 0.19f),
                            seed = (lightningCycle * 43f).toInt() + 5,
                            alpha = alpha
                        )
                    }
                }
            }
        }

        // 7. Drifting violet, electric-blue, crimson, and silver chakra particles
        if (particles.isNotEmpty()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                particles.forEach { p ->
                    val yRaw = (p.baseY - lightningCycle * p.speedFactor) % 1f
                    val yNorm = if (yRaw < 0f) yRaw + 1f else yRaw
                    val swayPx = sin((yNorm * 2f * PI + p.phase).toDouble()).toFloat() * (p.swayDp * density)
                    val px = (p.xFraction * w + swayPx).coerceIn(0f, w)
                    val py = yNorm * h
                    val alphaFade = (sin(yNorm * PI).toFloat().coerceIn(0f, 1f)) * 0.72f
                    val radiusPx = p.radiusDp * density
                    val color = when (p.colorKind) {
                        1 -> Color(0xFF38BDF8)
                        2 -> Color(0xFFDC2626)
                        3 -> Color(0xFFCBD5E1)
                        else -> Color(0xFF9333EA)
                    }
                    drawCircle(
                        color = color.copy(alpha = alphaFade * 0.26f),
                        radius = radiusPx * 2.7f,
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

private fun DrawScope.drawChidoriBolt(
    start: Offset,
    end: Offset,
    seed: Int,
    alpha: Float
) {
    val segments = 8
    val dx = end.x - start.x
    val dy = end.y - start.y
    val len = kotlin.math.hypot(dx, dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len

    val mainPath = Path().apply {
        moveTo(start.x, start.y)
        for (i in 1 until segments) {
            val t = i.toFloat() / segments.toFloat()
            val hVal = sin((seed * 13.7 + i * 7.31)).toFloat()
            val jitter = hVal * 16.dp.toPx() * (1f - kotlin.math.abs(t - 0.5f))
            lineTo(start.x + dx * t + nx * jitter, start.y + dy * t + ny * jitter)
        }
        lineTo(end.x, end.y)
    }

    // Wide electric blue outer glow
    drawPath(
        path = mainPath,
        color = Color(0xFF0EA5E9).copy(alpha = alpha * 0.34f),
        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    // Bright cyan mid arc
    drawPath(
        path = mainPath,
        color = Color(0xFF38BDF8).copy(alpha = alpha * 0.78f),
        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    // Crisp white-hot lightning core
    drawPath(
        path = mainPath,
        color = Color(0xFFE0F2FE).copy(alpha = alpha * 0.94f),
        style = Stroke(width = 0.95.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Two subtle branching sub-bolts
    for (b in 0 until 2) {
        val bt = if (b == 0) 0.38f else 0.66f
        val bx = start.x + dx * bt
        val by = start.y + dy * bt
        val dir = if ((seed + b) % 2 == 0) 1f else -1f
        val branch = Path().apply {
            moveTo(bx, by)
            val m1 = Offset(bx + nx * dir * 18.dp.toPx() + dx * 0.08f, by + ny * dir * 18.dp.toPx() + dy * 0.08f)
            val tip = Offset(m1.x + nx * dir * 12.dp.toPx() + dx * 0.06f, m1.y + ny * dir * 12.dp.toPx() - dy * 0.03f)
            lineTo(m1.x, m1.y)
            lineTo(tip.x, tip.y)
        }
        drawPath(
            path = branch,
            color = Color(0xFF38BDF8).copy(alpha = alpha * 0.56f),
            style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
