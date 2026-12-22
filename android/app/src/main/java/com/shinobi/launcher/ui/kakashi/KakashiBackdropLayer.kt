package com.shinobi.launcher.ui.kakashi

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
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
import com.shinobi.launcher.theme.packs.KakashiCopyNinjaPack
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

private data class KakashiParticle(
    val xFraction: Float,
    val baseY: Float,
    val radiusDp: Float,
    val speedFactor: Float,
    val swayDp: Float,
    val phase: Float,
    val colorKind: Int // 0 = electric blue, 1 = deep violet, 2 = cool silver, 3 = subtle crimson spark
)

/**
 * Layered cinematic backdrop for Kakashi Hatake Edition — The Copy Ninja.
 *
 * Visual layers:
 *  1. Obsidian atmospheric home wallpaper (`kakashi_home.webp`) or user custom wallpaper
 *  2. Gradual cerulean-blue & deep-violet samurai Susanoo materialization (`kakashi_susanoo.webp`)
 *     behind Kakashi when Double Mangekyō mode is active
 *  3. Optional transparent Kakashi cutout depth layer (`kakashi_cutout.webp`)
 *  4. Localized rotating blue-violet **Kamui** spatial vortex (never distorting UI or text)
 *  5. Signature **Raikiri** electric-blue plasma (`kakashi_raikiri.webp`) + irregular flickering
 *     branching Canvas lightning arcs with layered energy trails
 *  6. ANBU silver/blue/violet floating atmospheric particles & discreet corner mask-line details
 *  7. Controlled obsidian top & bottom readability scrims preserving the central Kakashi silhouette
 */
@Composable
fun KakashiBackdropLayer(
    fallbackWallpaperAssetPath: String,
    fallbackDrawableRes: Int,
    customWallpaperUri: String?,
    effectIntensity: AnimationIntensity,
    eyeMode: KakashiEyeMode,
    sharinganEnabled: Boolean,
    raikiriEnabled: Boolean,
    kamuiEnabled: Boolean,
    susanooEnabled: Boolean,
    particlesEnabled: Boolean,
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

    val cutoutBitmap = remember(customWallpaperUri) {
        if (customWallpaperUri.isNullOrBlank()) {
            AssetPresenceChecker.loadBitmapOrNull(
                context,
                KakashiCopyNinjaPack.assets.heroCharacterCutoutAssetPath,
                maxDimensionPx = 1100
            )
        } else null
    }

    val susanooBitmap = remember(customWallpaperUri) {
        if (customWallpaperUri.isNullOrBlank()) {
            AssetPresenceChecker.loadBitmapOrNull(
                context,
                KakashiCopyNinjaPack.SUSANOO_LAYER_ASSET_PATH,
                maxDimensionPx = 1400
            )
        } else null
    }

    val raikiriBitmap = remember(customWallpaperUri) {
        if (customWallpaperUri.isNullOrBlank()) {
            AssetPresenceChecker.loadBitmapOrNull(
                context,
                KakashiCopyNinjaPack.RAIKIRI_LAYER_ASSET_PATH,
                maxDimensionPx = 640
            )
        } else null
    }

    val effectsActive = motionAllowed && effectIntensity != AnimationIntensity.OFF
    val isKamuiActive = kamuiEnabled && eyeMode != KakashiEyeMode.NORMAL_SHARINGAN
    val isSusanooActive = susanooEnabled && eyeMode == KakashiEyeMode.DOUBLE_MANGEKYO_SUSANOO

    val susanooBlend by animateFloatAsState(
        targetValue = if (isSusanooActive && customWallpaperUri.isNullOrBlank()) 1f else 0f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "kakashiSusanooBlend"
    )

    val kamuiBlend by animateFloatAsState(
        targetValue = when {
            !kamuiEnabled || !customWallpaperUri.isNullOrBlank() -> 0f
            isSusanooActive -> 0.85f
            isKamuiActive -> 1f
            else -> 0.24f
        },
        animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing),
        label = "kakashiKamuiBlend"
    )

    val transition = if (effectsActive) rememberInfiniteTransition(label = "kakashiAtmosphere") else null

    val breathPhase = transition?.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kakashiBreath"
    )?.value ?: 0.5f

    val boltClock = transition?.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "kakashiBoltClock"
    )?.value ?: 0.3f

    val particleClock = transition?.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "kakashiParticles"
    )?.value ?: 0.2f

    // Irregular Raikiri flicker factor derived smoothly without jarring strobing
    val flicker = if (effectsActive) {
        val w1 = sin(boltClock * 2f * PI * 3.0).toFloat()
        val w2 = sin(boltClock * 2f * PI * 7.0 + 1.3).toFloat()
        (0.55f + 0.30f * w1 + 0.20f * w2).coerceIn(0.18f, 1.0f)
    } else 0.52f

    val particleCount = if (effectsActive && particlesEnabled) {
        when (effectIntensity) {
            AnimationIntensity.OFF -> 0
            AnimationIntensity.SUBTLE -> 12
            AnimationIntensity.BALANCED -> 20
            AnimationIntensity.CINEMATIC -> 32
        }
    } else 0

    val particles = remember(particleCount) {
        List(particleCount) { idx ->
            KakashiParticle(
                xFraction = ((idx * 41 + 9) % 94) / 100f + 0.03f,
                baseY = ((idx * 59 + 17) % 100) / 100f,
                radiusDp = 1.4f + (idx % 4) * 0.65f,
                speedFactor = 0.75f + (idx % 5) * 0.18f,
                swayDp = 7f + (idx % 4) * 4.5f,
                phase = idx * 0.92f,
                colorKind = idx % 4
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF07090F))
    ) {
        // 1–5. Offscreen compositing layer so Susanoo and Raikiri screen-blend cleanly onto the dark backdrop
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF07090F))
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.Offscreen
                }
        ) {
            // 1. Base obsidian Kakashi wallpaper
            if (baseBitmap != null) {
                Image(
                    bitmap = baseBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val s = if (effectsActive) 1.0f + 0.022f * breathPhase else 1.0f
                            scaleX = s
                            scaleY = s
                        }
                )
            } else {
                Image(
                    painter = painterResource(id = fallbackDrawableRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // 2. Translucent cerulean-blue & violet samurai Susanoo materializing behind Kakashi
            if (susanooBlend > 0.01f && susanooBitmap != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                0.0f to Color(0xFF0EA5E9).copy(alpha = 0.24f * susanooBlend),
                                0.46f to Color(0xFF7C3AED).copy(alpha = 0.18f * susanooBlend),
                                1.0f to Color(0xFF07090F).copy(alpha = 0.34f * susanooBlend)
                            )
                        )
                )
                val susanooAlpha = (0.48f + 0.22f * breathPhase) * susanooBlend
                val susanooScale = 1.03f + 0.04f * breathPhase
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                        .graphicsLayer {
                            scaleX = susanooScale
                            scaleY = susanooScale
                            translationY = -12f * breathPhase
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
                        alpha = susanooAlpha.coerceIn(0f, 1f),
                        blendMode = BlendMode.Screen
                    )
                }
            }

            // 3. Localized Kamui rotating dimensional spatial vortex (right upper-mid flank)
            if (kamuiBlend > 0.04f && customWallpaperUri.isNullOrBlank()) {
                KamuiVortexOrb(
                    size = if (isKamuiActive) 136.dp else 94.dp,
                    intensity = kamuiBlend,
                    motionAllowed = effectsActive,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 10.dp, bottom = 92.dp)
                )
            }

            // 4. Clean foreground Kakashi depth cutout during awakened eye modes
            if (cutoutBitmap != null && customWallpaperUri.isNullOrBlank() && eyeMode != KakashiEyeMode.NORMAL_SHARINGAN && sharinganEnabled) {
                val cutoutAlpha = if (isSusanooActive) 0.72f else 0.32f
                Image(
                    bitmap = cutoutBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth(0.84f)
                        .padding(top = 56.dp, bottom = 96.dp)
                        .graphicsLayer {
                            alpha = cutoutAlpha * (0.85f + 0.15f * breathPhase)
                            val s = 1.0f + 0.015f * breathPhase
                            scaleX = s
                            scaleY = s
                        }
                )
            }

            // 5. Screen-blended Raikiri plasma orb near left lower-mid flank
            if (raikiriEnabled && raikiriBitmap != null && customWallpaperUri.isNullOrBlank()) {
                val raikiriAlpha = (0.48f + 0.42f * flicker) * if (isSusanooActive) 1.0f else 0.84f
                val raikiriScale = 0.94f + 0.10f * flicker
                val raikiriAspect = (raikiriBitmap.width.toFloat() / raikiriBitmap.height.toFloat().coerceAtLeast(1f)).coerceAtLeast(0.1f)
                Canvas(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 6.dp, top = 84.dp)
                        .fillMaxWidth(0.42f)
                        .aspectRatio(raikiriAspect)
                        .graphicsLayer {
                            scaleX = raikiriScale
                            scaleY = raikiriScale
                        }
                ) {
                    val dstW = size.width.roundToInt().coerceAtLeast(1)
                    val dstH = size.height.roundToInt().coerceAtLeast(1)
                    val srcW = raikiriBitmap.width.toFloat().coerceAtLeast(1f)
                    val srcH = raikiriBitmap.height.toFloat().coerceAtLeast(1f)
                    val fitScale = minOf(size.width / srcW, size.height / srcH)
                    val drawW = (srcW * fitScale).roundToInt().coerceAtLeast(1)
                    val drawH = (srcH * fitScale).roundToInt().coerceAtLeast(1)
                    val dx = ((dstW - drawW) / 2f).roundToInt()
                    val dy = ((dstH - drawH) / 2f).roundToInt()
                    drawImage(
                        image = raikiriBitmap,
                        dstOffset = IntOffset(dx, dy),
                        dstSize = IntSize(drawW, drawH),
                        alpha = raikiriAlpha.coerceIn(0f, 1f),
                        blendMode = BlendMode.Screen
                    )
                }
            }
        }

        // 6. Signature branching electric-blue Raikiri lightning bolts & ANBU atmospheric particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            if (raikiriEnabled) {
                val mainAlpha = (0.42f + 0.48f * flicker) * if (isSusanooActive) 1.0f else 0.85f
                val pulseShift = sin(boltClock * 2f * PI).toFloat() * 10.dp.toPx()

                // Primary left-to-center jagged Raikiri arc
                val boltA = Path().apply {
                    moveTo(w * 0.14f, h * 0.62f)
                    lineTo(w * 0.24f + pulseShift * 0.4f, h * 0.56f)
                    lineTo(w * 0.19f, h * 0.51f)
                    lineTo(w * 0.34f - pulseShift * 0.3f, h * 0.45f)
                    lineTo(w * 0.29f, h * 0.39f)
                    lineTo(w * 0.42f + pulseShift * 0.2f, h * 0.34f)
                }
                // Secondary upper-right violet-blue arc
                val boltB = Path().apply {
                    moveTo(w * 0.86f, h * 0.36f)
                    lineTo(w * 0.76f - pulseShift * 0.4f, h * 0.42f)
                    lineTo(w * 0.81f, h * 0.48f)
                    lineTo(w * 0.67f + pulseShift * 0.3f, h * 0.53f)
                    lineTo(w * 0.73f, h * 0.59f)
                }
                // Branch fork from boltA
                val branchA = Path().apply {
                    moveTo(w * 0.24f + pulseShift * 0.4f, h * 0.56f)
                    lineTo(w * 0.31f, h * 0.60f)
                    lineTo(w * 0.38f, h * 0.58f)
                }

                // Glow halo layer
                drawPath(
                    path = boltA,
                    color = Color(0xFF0EA5E9).copy(alpha = mainAlpha * 0.40f),
                    style = Stroke(width = 5.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = boltA,
                    color = Color(0xFFE0F2FE).copy(alpha = mainAlpha),
                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = branchA,
                    color = Color(0xFF38BDF8).copy(alpha = mainAlpha * 0.75f),
                    style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                val altAlpha = ((1.0f - flicker) * 0.68f + (if (isKamuiActive) 0.24f else 0.08f)).coerceIn(0.10f, 0.90f)
                drawPath(
                    path = boltB,
                    color = (if (isKamuiActive) Color(0xFF7C3AED) else Color(0xFF0EA5E9)).copy(alpha = altAlpha * 0.42f),
                    style = Stroke(width = 4.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = boltB,
                    color = Color(0xFFE0F2FE).copy(alpha = altAlpha * 0.92f),
                    style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            if (particles.isNotEmpty()) {
                particles.forEach { p ->
                    val cycle = (particleClock * p.speedFactor + p.phase / (2f * PI.toFloat())) % 1f
                    val yPos = h * ((p.baseY - cycle + 1f) % 1f)
                    val sway = sin((cycle * 2f * PI + p.phase).toDouble()).toFloat() * p.swayDp.dp.toPx()
                    val xPos = w * p.xFraction + sway
                    val fade = sin(cycle * PI).toFloat().coerceIn(0f, 1f)
                    val col = when (p.colorKind) {
                        0 -> Color(0xFF38BDF8)
                        1 -> Color(0xFFA78BFA)
                        2 -> Color(0xFFCBD5E1)
                        else -> if (eyeMode == KakashiEyeMode.NORMAL_SHARINGAN) Color(0xFFDC2626) else Color(0xFF0EA5E9)
                    }
                    val alpha = fade * (if (isSusanooActive) 0.90f else 0.64f)
                    val r = p.radiusDp.dp.toPx() * (if (isSusanooActive) 1.15f else 1.0f)
                    drawCircle(
                        color = col.copy(alpha = alpha * 0.34f),
                        radius = r * 2.5f,
                        center = Offset(xPos, yPos)
                    )
                    drawCircle(
                        color = col.copy(alpha = alpha),
                        radius = r,
                        center = Offset(xPos, yPos)
                    )
                }
            }
        }

        // 7. Subtle ANBU tactical frame lines
        AnbuTacticalCorners()

        // 8. Controlled obsidian readability scrims (top for clock, bottom for nav/dock)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xFF07090F).copy(alpha = 0.86f),
                        0.28f to Color(0xFF07090F).copy(alpha = 0.24f),
                        0.60f to Color.Transparent,
                        0.78f to Color(0xFF07090F).copy(alpha = 0.44f),
                        1.0f to Color(0xFF07090F).copy(alpha = 0.94f)
                    )
                )
        )
    }
}
