package com.shinobi.launcher.ui.minato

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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.core.data.AssetPresenceChecker
import com.shinobi.launcher.core.model.AnimationIntensity
import com.shinobi.launcher.theme.packs.MinatoYellowFlashPack
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private data class RaijinKunaiSpec(
    val p0x: Float,
    val p0y: Float,
    val p1x: Float,
    val p1y: Float,
    val p2x: Float,
    val p2y: Float,
    val scale: Float,
    val speedFactor: Float,
    val phaseOffset: Float,
    val spinSpeed: Float
)

private data class GoldenChakraParticleSpec(
    val xFraction: Float,
    val baseY: Float,
    val radiusDp: Float,
    val speedFactor: Float,
    val driftSwayDp: Float,
    val phase: Float,
    val isElectricBlue: Boolean,
    val isFlashStreak: Boolean
)

/**
 * Animated cinematic backdrop for Minato Namikaze Edition — The Yellow Flash.
 *
 * Layered visual & animation architecture:
 *  - Layers `minato_bg_sky.webp` (Konoha Hokage Monument at night) independently behind
 *    `minato_cutout.webp` (transparent RGBA Minato character sprite) when no custom photo is set.
 *  - **Yellow Flash Teleportation**: Genuine cutout visibility/opacity snap (`alpha -> 0f`),
 *    golden speedlight streak trail, brief displaced Hiraishin reappearance with origin/destination
 *    golden flash bursts, and smooth snap back to center (never distorting flat images).
 *  - **Flying Raijin Kunai & Seals**: Animated three-pronged Flying Raijin kunai + Hiraishin seal rings
 *    gliding along curved paths with luminous golden energy trails.
 *  - **Rasengan**: Multi-layered counter-rotating swirling electric-blue chakra orb with depth rings
 *    and luminous white-blue core positioned beside Minato without obstructing his face.
 *  - **Golden Chakra Particles**: Drifting particles with varied sizes, speeds, upward/lateral motion,
 *    and soft opacity fades.
 */
@Composable
fun MinatoBackdropLayer(
    fallbackWallpaperAssetPath: String,
    fallbackDrawableRes: Int,
    customWallpaperUri: String?,
    effectIntensity: AnimationIntensity,
    teleportEnabled: Boolean,
    raijinSealsEnabled: Boolean,
    rasenganEnabled: Boolean,
    particlesEnabled: Boolean,
    motionAllowed: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val customOrFallbackBitmap = remember(fallbackWallpaperAssetPath, customWallpaperUri) {
        if (!customWallpaperUri.isNullOrBlank()) {
            AssetPresenceChecker.loadBitmapFromUriOrNull(context, customWallpaperUri, maxDimensionPx = 1920)
                ?: AssetPresenceChecker.loadBitmapOrNull(context, fallbackWallpaperAssetPath, maxDimensionPx = 1600)
        } else {
            null
        }
    }

    val bgSkyBitmap = remember(customWallpaperUri) {
        if (customWallpaperUri.isNullOrBlank()) {
            AssetPresenceChecker.loadBitmapOrNull(
                context,
                MinatoYellowFlashPack.BG_SKY_LAYER_ASSET_PATH,
                maxDimensionPx = 1600
            )
        } else {
            null
        }
    }

    val cutoutBitmap = remember(customWallpaperUri) {
        if (customWallpaperUri.isNullOrBlank()) {
            AssetPresenceChecker.loadBitmapOrNull(
                context,
                MinatoYellowFlashPack.FOREGROUND_CUTOUT_ASSET_PATH,
                maxDimensionPx = 1400
            )
        } else {
            null
        }
    }

    val effectsActive = motionAllowed && effectIntensity != AnimationIntensity.OFF
    val animateTeleport = effectsActive && teleportEnabled && cutoutBitmap != null
    val animateRaijin = effectsActive && raijinSealsEnabled
    val animateRasengan = effectsActive && rasenganEnabled
    val animateParticles = effectsActive && particlesEnabled

    val kunaiSpecs = remember {
        listOf(
            // High sweep left -> right across Hokage night sky
            RaijinKunaiSpec(-0.08f, 0.25f, 0.45f, 0.16f, 1.08f, 0.27f, scale = 1.0f, speedFactor = 1.0f, phaseOffset = 0.08f, spinSpeed = 160f),
            // Sweeping low arc right -> left beneath Rasengan shoulder line
            RaijinKunaiSpec(1.06f, 0.56f, 0.52f, 0.64f, -0.08f, 0.49f, scale = 0.88f, speedFactor = 0.88f, phaseOffset = 0.46f, spinSpeed = -180f),
            // Rising diagonal trajectory left -> upper center
            RaijinKunaiSpec(-0.06f, 0.62f, 0.36f, 0.36f, 1.05f, 0.19f, scale = 0.78f, speedFactor = 0.76f, phaseOffset = 0.74f, spinSpeed = 140f)
        )
    }

    val particleCount = if (animateParticles) {
        when (effectIntensity) {
            AnimationIntensity.OFF -> 0
            AnimationIntensity.SUBTLE -> 12
            AnimationIntensity.BALANCED -> 22
            AnimationIntensity.CINEMATIC -> 32
        }
    } else {
        0
    }

    val particles = remember(particleCount) {
        List(particleCount) { idx ->
            val seed = (idx + 5) * 47
            GoldenChakraParticleSpec(
                xFraction = ((seed * 17) % 94 + 3) / 100f,
                baseY = ((seed * 29) % 100) / 100f,
                radiusDp = 1.3f + ((seed * 7) % 24) / 10f,
                speedFactor = 0.60f + ((seed * 13) % 75) / 100f,
                driftSwayDp = 8f + (idx % 4) * 5f,
                phase = ((seed * 11) % 628) / 100f,
                isElectricBlue = idx % 5 == 0,
                isFlashStreak = idx % 6 == 0
            )
        }
    }

    val bgBreathScale: Float
    val fgBreathScale: Float
    val goldPulse: Float
    val rasenganAngleDeg: Float
    val masterCycle: Float

    if (effectsActive) {
        val transition = rememberInfiniteTransition(label = "minato_flash_scene")
        val bgBreath by transition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.020f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12_000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "minato_bg_breath"
        )
        val fgBreath by transition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.013f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 8_500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "minato_fg_breath"
        )
        val pulse by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3_400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "minato_gold_pulse"
        )
        val rasenganSpin by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2_400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "minato_rasengan_spin"
        )
        val cycle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 11_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "minato_master_cycle"
        )
        bgBreathScale = bgBreath
        fgBreathScale = fgBreath
        goldPulse = pulse
        rasenganAngleDeg = rasenganSpin
        masterCycle = cycle
    } else {
        bgBreathScale = 1.0f
        fgBreathScale = 1.0f
        goldPulse = 0.25f
        rasenganAngleDeg = 0f
        masterCycle = 0.0f
    }

    // Compute genuine Yellow Flash teleportation state from masterCycle
    // Window A: [0.22..0.33] flashes right (+42dp); Window B: [0.68..0.79] flashes left (-36dp)
    val teleportState = remember(masterCycle, animateTeleport) {
        if (!animateTeleport) {
            MinatoTeleportFrame(
                cutoutAlpha = 1f,
                shiftXDp = 0f,
                shiftYDp = 0f,
                originFlashAlpha = 0f,
                destFlashAlpha = 0f,
                streakDirection = 0f,
                streakProgress = 0f
            )
        } else {
            computeTeleportFrame(masterCycle)
        }
    }

    val fgFloatY = if (effectsActive) {
        sin((masterCycle * 2f * PI).toDouble()).toFloat() * 2.5f
    } else {
        0f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF080A10))
    ) {
        // 1. Background sky layer (Konoha Hokage Monument at night) or user-chosen wallpaper
        val bgModifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = bgBreathScale
                scaleY = bgBreathScale
            }

        when {
            customOrFallbackBitmap != null -> {
                Image(
                    bitmap = customOrFallbackBitmap,
                    contentDescription = "Minato Namikaze custom wallpaper",
                    contentScale = ContentScale.Crop,
                    modifier = bgModifier
                )
            }
            bgSkyBitmap != null -> {
                Image(
                    bitmap = bgSkyBitmap,
                    contentDescription = "Konoha Hokage Monument night sky",
                    contentScale = ContentScale.Crop,
                    modifier = bgModifier
                )
            }
            else -> {
                Image(
                    painter = painterResource(id = fallbackDrawableRes),
                    contentDescription = "Minato Namikaze backdrop",
                    contentScale = ContentScale.Crop,
                    modifier = bgModifier
                )
            }
        }

        // Subtle golden & electric blue atmospheric depth glow behind Minato cutout
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color(0xFFFFD84D).copy(alpha = 0.08f + goldPulse * 0.07f),
                    0.55f to Color(0xFFF5C542).copy(alpha = 0.04f + goldPulse * 0.04f),
                    1.0f to Color.Transparent,
                    center = Offset(w * 0.5f, h * 0.39f),
                    radius = w * 0.65f
                ),
                center = Offset(w * 0.5f, h * 0.39f),
                radius = w * 0.65f
            )
            // Soft subtle Hiraishin seal rings embossed faintly in background night sky
            if (raijinSealsEnabled) {
                val sealCenter = Offset(w * 0.50f, h * 0.40f)
                val sealRadius = w * 0.34f
                drawCircle(
                    color = Color(0xFFF5C542).copy(alpha = 0.07f + goldPulse * 0.06f),
                    radius = sealRadius,
                    center = sealCenter,
                    style = Stroke(width = 1.dp.toPx())
                )
                rotate(degrees = masterCycle * 45f, pivot = sealCenter) {
                    drawArc(
                        color = Color(0xFFFFD84D).copy(alpha = 0.14f + goldPulse * 0.10f),
                        startAngle = 15f,
                        sweepAngle = 70f,
                        useCenter = false,
                        topLeft = Offset(sealCenter.x - sealRadius * 1.12f, sealCenter.y - sealRadius * 1.12f),
                        size = Size(sealRadius * 2.24f, sealRadius * 2.24f),
                        style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFF38BDF8).copy(alpha = 0.10f + goldPulse * 0.08f),
                        startAngle = 195f,
                        sweepAngle = 65f,
                        useCenter = false,
                        topLeft = Offset(sealCenter.x - sealRadius * 1.12f, sealCenter.y - sealRadius * 1.12f),
                        size = Size(sealRadius * 2.24f, sealRadius * 2.24f),
                        style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }

        // 2. Transparent Minato Character Cutout Foreground + Authentic Yellow Flash Teleportation
        if (cutoutBitmap != null) {
            // Origin / destination golden flash streak canvas behind/around cutout
            if (teleportState.originFlashAlpha > 0.01f || teleportState.destFlashAlpha > 0.01f) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val centerPos = Offset(w * 0.50f, h * 0.43f)
                    val shiftedPos = Offset(
                        w * 0.50f + teleportState.shiftXDp.dp.toPx(),
                        h * 0.43f + teleportState.shiftYDp.dp.toPx()
                    )

                    if (teleportState.originFlashAlpha > 0.01f) {
                        drawYellowFlashBurst(
                            center = centerPos,
                            baseRadius = w * 0.34f,
                            alpha = teleportState.originFlashAlpha,
                            streakDir = teleportState.streakDirection,
                            streakProgress = teleportState.streakProgress
                        )
                    }

                    if (teleportState.destFlashAlpha > 0.01f) {
                        drawYellowFlashBurst(
                            center = shiftedPos,
                            baseRadius = w * 0.29f,
                            alpha = teleportState.destFlashAlpha,
                            streakDir = -teleportState.streakDirection,
                            streakProgress = 1f - teleportState.streakProgress
                        )
                    }
                }
            }

            // Cutout rendered framed cleanly so Minato's face & cloak fill center breathing area on 720x1612 & 1080x2400
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = teleportState.cutoutAlpha
                        translationX = teleportState.shiftXDp.dp.toPx()
                        translationY = (teleportState.shiftYDp + fgFloatY).dp.toPx()
                        scaleX = fgBreathScale
                        scaleY = fgBreathScale
                    }
            ) {
                val srcW = cutoutBitmap.width.toFloat().coerceAtLeast(1f)
                val srcH = cutoutBitmap.height.toFloat().coerceAtLeast(1f)
                // Fit character sprite comfortably within 58%..62% height centered cleanly below clock
                val targetHeight = size.height * 0.59f
                val scale = targetHeight / srcH
                val drawW = (srcW * scale).roundToInt().coerceAtLeast(1)
                val drawH = (srcH * scale).roundToInt().coerceAtLeast(1)
                val dx = ((size.width - drawW) * 0.5f).roundToInt()
                val dy = (size.height * 0.165f).roundToInt()

                drawImage(
                    image = cutoutBitmap,
                    dstOffset = IntOffset(dx, dy),
                    dstSize = IntSize(drawW, drawH)
                )
            }
        }

        // 3. Swirling Multi-Layer Rasengan Orb (positioned cleanly near lower-left chakra focus, non-obstructing)
        if (rasenganEnabled && customWallpaperUri.isNullOrBlank()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width * 0.20f, size.height * 0.525f)
                val baseRadius = 24.dp.toPx()
                val spin = if (animateRasengan) rasenganAngleDeg else 18f
                val pressure = if (animateRasengan) goldPulse else 0.35f

                // Outer electric-blue luminous field glow
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to Color(0xFFE0F2FE).copy(alpha = 0.26f + pressure * 0.14f),
                        0.45f to Color(0xFF38BDF8).copy(alpha = 0.22f + pressure * 0.12f),
                        0.80f to Color(0xFF0EA5E9).copy(alpha = 0.09f),
                        1.0f to Color.Transparent,
                        center = center,
                        radius = baseRadius * 2.15f
                    ),
                    center = center,
                    radius = baseRadius * 2.15f
                )

                // Outer swirling chakra shell (clockwise spin)
                rotate(degrees = spin, pivot = center) {
                    repeat(4) { i ->
                        val arcR = baseRadius * (0.94f - i * 0.04f)
                        drawArc(
                            color = Color(0xFF38BDF8).copy(alpha = 0.72f - i * 0.08f),
                            startAngle = i * 90f,
                            sweepAngle = 62f,
                            useCenter = false,
                            topLeft = Offset(center.x - arcR, center.y - arcR),
                            size = Size(arcR * 2f, arcR * 2f),
                            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                // Counter-rotating mid chakra orbital arcs (crossed tilt)
                rotate(degrees = -spin * 1.45f + 35f, pivot = center) {
                    val midW = baseRadius * 1.46f
                    val midH = baseRadius * 0.88f
                    drawArc(
                        color = Color(0xFF7DD3FC).copy(alpha = 0.76f),
                        startAngle = 10f,
                        sweepAngle = 125f,
                        useCenter = false,
                        topLeft = Offset(center.x - midW / 2f, center.y - midH / 2f),
                        size = Size(midW, midH),
                        style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFFE0F2FE).copy(alpha = 0.68f),
                        startAngle = 190f,
                        sweepAngle = 120f,
                        useCenter = false,
                        topLeft = Offset(center.x - midW / 2f, center.y - midH / 2f),
                        size = Size(midW, midH),
                        style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Opposite tilted elliptical chakra vortex band
                rotate(degrees = spin * 1.25f - 48f, pivot = center) {
                    val innerW = baseRadius * 1.24f
                    val innerH = baseRadius * 0.72f
                    drawArc(
                        color = Color(0xFFBAE6FD).copy(alpha = 0.80f),
                        startAngle = 0f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(center.x - innerW / 2f, center.y - innerH / 2f),
                        size = Size(innerW, innerH),
                        style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Luminous compressed Rasengan core sphere
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to Color.White.copy(alpha = 0.96f),
                        0.40f to Color(0xFFBAE6FD).copy(alpha = 0.88f),
                        0.82f to Color(0xFF38BDF8).copy(alpha = 0.68f),
                        1.0f to Color(0xFF0EA5E9).copy(alpha = 0.15f),
                        center = Offset(center.x - baseRadius * 0.12f, center.y - baseRadius * 0.12f),
                        radius = baseRadius * 0.56f
                    ),
                    center = center,
                    radius = baseRadius * 0.54f
                )
            }
        }

        // 4. Readability Vignettes (sharp center opening for Minato's face and cloak)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xFF080A10).copy(alpha = 0.86f),
                        0.21f to Color(0xFF080A10).copy(alpha = 0.16f),
                        0.58f to Color(0xFF080A10).copy(alpha = 0.04f),
                        0.76f to Color(0xFF080A10).copy(alpha = 0.66f),
                        1.0f to Color(0xFF080A10).copy(alpha = 0.96f)
                    )
                )
        )

        // 5. Flying Raijin Kunai Trajectories & Hiraishin Energy Trails
        if (animateRaijin) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                kunaiSpecs.forEach { spec ->
                    val rawT = (masterCycle * spec.speedFactor + spec.phaseOffset) % 1f
                    val invT = 1f - rawT
                    val px = invT * invT * (spec.p0x * w) +
                        2f * invT * rawT * (spec.p1x * w) +
                        rawT * rawT * (spec.p2x * w)
                    val py = invT * invT * (spec.p0y * h) +
                        2f * invT * rawT * (spec.p1y * h) +
                        rawT * rawT * (spec.p2y * h)

                    // Trailing tangent vector for energy streak
                    val dxdt = 2f * invT * (spec.p1x - spec.p0x) * w + 2f * rawT * (spec.p2x - spec.p1x) * w
                    val dydt = 2f * invT * (spec.p1y - spec.p0y) * h + 2f * rawT * (spec.p2y - spec.p1y) * h
                    val len = kotlin.math.hypot(dxdt, dydt).coerceAtLeast(1f)
                    val ux = dxdt / len
                    val uy = dydt / len

                    val kunaiAlpha = sin(rawT * PI).toFloat().coerceIn(0f, 1f) * 0.86f
                    val trailLen = 58.dp.toPx() * spec.scale

                    // Golden Yellow Flash kunai trail
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFFFD84D).copy(alpha = kunaiAlpha * 0.72f),
                                Color(0xFFF5C542).copy(alpha = kunaiAlpha * 0.28f),
                                Color.Transparent
                            ),
                            start = Offset(px, py),
                            end = Offset(px - ux * trailLen, py - uy * trailLen)
                        ),
                        start = Offset(px, py),
                        end = Offset(px - ux * trailLen, py - uy * trailLen),
                        strokeWidth = 2.2.dp.toPx() * spec.scale,
                        cap = StrokeCap.Round
                    )

                    val headingDeg = (atan2(dydt, dxdt) * (180.0 / PI)).toFloat() + 90f
                    val rotDeg = headingDeg + (masterCycle * spec.spinSpeed * 0.08f)
                    val kSize = 14.dp.toPx() * spec.scale

                    rotate(degrees = rotDeg, pivot = Offset(px, py)) {
                        // Three-pronged Flying Raijin kunai outline
                        val kunaiPath = Path().apply {
                            moveTo(px, py - kSize)
                            lineTo(px + kSize * 0.34f, py - kSize * 0.25f)
                            lineTo(px + kSize * 0.74f, py - kSize * 0.38f)
                            lineTo(px + kSize * 0.42f, py + kSize * 0.14f)
                            lineTo(px + kSize * 0.18f, py + kSize * 0.25f)
                            lineTo(px + kSize * 0.18f, py + kSize * 0.74f)
                            lineTo(px - kSize * 0.18f, py + kSize * 0.74f)
                            lineTo(px - kSize * 0.18f, py + kSize * 0.25f)
                            lineTo(px - kSize * 0.42f, py + kSize * 0.14f)
                            lineTo(px - kSize * 0.74f, py - kSize * 0.38f)
                            lineTo(px - kSize * 0.34f, py - kSize * 0.25f)
                            close()
                        }
                        drawPath(
                            path = kunaiPath,
                            color = Color(0xFFFFD84D).copy(alpha = kunaiAlpha * 0.24f)
                        )
                        drawPath(
                            path = kunaiPath,
                            color = Color(0xFFF5C542).copy(alpha = kunaiAlpha),
                            style = Stroke(width = 1.25.dp.toPx(), join = StrokeJoin.Round)
                        )
                        drawCircle(
                            color = Color(0xFFFFD84D).copy(alpha = kunaiAlpha),
                            radius = kSize * 0.18f,
                            center = Offset(px, py + kSize * 0.94f),
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                    }
                }
            }
        }

        // 6. Golden Chakra Particles & Flash Sparks
        if (particles.isNotEmpty()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                particles.forEach { p ->
                    val yRaw = (p.baseY - masterCycle * p.speedFactor) % 1f
                    val yNorm = if (yRaw < 0f) yRaw + 1f else yRaw
                    val swayPx = sin((yNorm * 2f * PI + p.phase).toDouble()).toFloat() * (p.driftSwayDp * density)
                    val px = (p.xFraction * w + swayPx).coerceIn(0f, w)
                    val py = yNorm * h
                    val alphaFade = (sin(yNorm * PI).toFloat().coerceIn(0f, 1f)) * 0.78f
                    val radiusPx = p.radiusDp * density
                    val color = if (p.isElectricBlue) Color(0xFF38BDF8) else Color(0xFFFFD84D)

                    if (p.isFlashStreak) {
                        val streakH = radiusPx * 5.2f
                        drawLine(
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    color.copy(alpha = alphaFade * 0.85f),
                                    Color.Transparent
                                ),
                                startY = py - streakH,
                                endY = py + streakH
                            ),
                            start = Offset(px + swayPx * 0.15f, py - streakH),
                            end = Offset(px - swayPx * 0.15f, py + streakH),
                            strokeWidth = (radiusPx * 0.75f).coerceAtLeast(1.2f),
                            cap = StrokeCap.Round
                        )
                    } else {
                        drawCircle(
                            color = color.copy(alpha = alphaFade * 0.28f),
                            radius = radiusPx * 2.5f,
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
}

private data class MinatoTeleportFrame(
    val cutoutAlpha: Float,
    val shiftXDp: Float,
    val shiftYDp: Float,
    val originFlashAlpha: Float,
    val destFlashAlpha: Float,
    val streakDirection: Float,
    val streakProgress: Float
)

private fun computeTeleportFrame(t: Float): MinatoTeleportFrame {
    // Window A: [0.22 .. 0.34] -> teleport right (+40dp, -10dp)
    // Window B: [0.68 .. 0.80] -> teleport left (-36dp, -8dp)
    val window = when {
        t in 0.22f..0.34f -> (t - 0.22f) / 0.12f to 1f
        t in 0.68f..0.80f -> (t - 0.68f) / 0.12f to -1f
        else -> return MinatoTeleportFrame(1f, 0f, 0f, 0f, 0f, 0f, 0f)
    }

    val p = window.first.coerceIn(0f, 1f)
    val dir = window.second
    val targetX = 40f * dir
    val targetY = -10f

    return when {
        // 0.00..0.18: Snap fade-out at center with Yellow Flash burst & streak
        p < 0.18f -> {
            val u = p / 0.18f
            MinatoTeleportFrame(
                cutoutAlpha = (1f - u).coerceIn(0f, 1f),
                shiftXDp = targetX * 0.22f * u,
                shiftYDp = targetY * 0.22f * u,
                originFlashAlpha = sin(u * PI).toFloat().coerceIn(0f, 1f) * 0.90f,
                destFlashAlpha = u * 0.35f,
                streakDirection = dir,
                streakProgress = u
            )
        }
        // 0.18..0.34: Reappear sharply at displaced Hiraishin destination
        p < 0.34f -> {
            val u = (p - 0.18f) / 0.16f
            MinatoTeleportFrame(
                cutoutAlpha = u.coerceIn(0f, 1f),
                shiftXDp = targetX,
                shiftYDp = targetY,
                originFlashAlpha = (1f - u) * 0.35f,
                destFlashAlpha = (1f - u * 0.65f) * 0.88f,
                streakDirection = dir,
                streakProgress = 1f
            )
        }
        // 0.34..0.70: Hold briefly at destination with poised glow
        p < 0.70f -> {
            MinatoTeleportFrame(
                cutoutAlpha = 1f,
                shiftXDp = targetX,
                shiftYDp = targetY,
                originFlashAlpha = 0f,
                destFlashAlpha = 0.16f,
                streakDirection = dir,
                streakProgress = 1f
            )
        }
        // 0.70..0.85: Flash out from offset
        p < 0.85f -> {
            val u = (p - 0.70f) / 0.15f
            MinatoTeleportFrame(
                cutoutAlpha = (1f - u).coerceIn(0f, 1f),
                shiftXDp = targetX * (1f - u * 0.25f),
                shiftYDp = targetY * (1f - u * 0.25f),
                originFlashAlpha = u * 0.45f,
                destFlashAlpha = sin(u * PI).toFloat().coerceIn(0f, 1f) * 0.85f,
                streakDirection = -dir,
                streakProgress = u
            )
        }
        // 0.85..1.00: Instantaneous golden snap back to center
        else -> {
            val u = (p - 0.85f) / 0.15f
            MinatoTeleportFrame(
                cutoutAlpha = u.coerceIn(0f, 1f),
                shiftXDp = 0f,
                shiftYDp = 0f,
                originFlashAlpha = (1f - u) * 0.82f,
                destFlashAlpha = 0f,
                streakDirection = -dir,
                streakProgress = 1f - u
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawYellowFlashBurst(
    center: Offset,
    baseRadius: Float,
    alpha: Float,
    streakDir: Float,
    streakProgress: Float
) {
    // Soft golden core burst
    drawCircle(
        brush = Brush.radialGradient(
            0.0f to Color.White.copy(alpha = alpha * 0.85f),
            0.35f to Color(0xFFFFD84D).copy(alpha = alpha * 0.65f),
            0.75f to Color(0xFFF5C542).copy(alpha = alpha * 0.25f),
            1.0f to Color.Transparent,
            center = center,
            radius = baseRadius
        ),
        center = center,
        radius = baseRadius
    )

    // Crisp golden speedlight streaks indicating instantaneous Hiraishin displacement
    val dir = if (streakDir == 0f) 1f else streakDir
    val streakLen = baseRadius * (0.65f + streakProgress * 0.95f)
    listOf(-0.22f, -0.08f, 0.08f, 0.22f).forEach { yMul ->
        val y = center.y + baseRadius * yMul
        drawLine(
            brush = Brush.horizontalGradient(
                listOf(
                    Color(0xFFFFD84D).copy(alpha = alpha * 0.85f),
                    Color(0xFFF5C542).copy(alpha = alpha * 0.45f),
                    Color.Transparent
                )
            ),
            start = Offset(center.x - dir * baseRadius * 0.15f, y),
            end = Offset(center.x + dir * streakLen, y),
            strokeWidth = (2.2f - kotlin.math.abs(yMul) * 3f).dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}
