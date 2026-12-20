package com.shinobi.launcher.ui.itachi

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
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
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
import com.shinobi.launcher.theme.packs.ItachiUchihaPack
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private data class CrowFlightSpec(
    val p0x: Float,
    val p0y: Float,
    val p1x: Float,
    val p1y: Float,
    val p2x: Float,
    val p2y: Float,
    val scale: Float,
    val speedFactor: Float,
    val phaseOffset: Float,
    val flapHz: Float
)

private data class CrowFeatherSpec(
    val baseX: Float,
    val baseY: Float,
    val lengthDp: Float,
    val speedFactor: Float,
    val swayAmplitude: Float,
    val phase: Float
)

private data class CrimsonEmberSpec(
    val xFraction: Float,
    val baseY: Float,
    val radiusDp: Float,
    val speedFactor: Float,
    val phase: Float,
    val isBrightBlood: Boolean
)

/**
 * Atmospheric dark backdrop for Itachi Uchiha Edition.
 *
 * Visual & honesty boundaries:
 * - Renders `itachi_home.webp` (or user-selected custom wallpaper) with restrained non-distorting
 *   cinematic depth breathing so Itachi's face and Mangekyō Sharingan remain sharp and centered.
 * - Composites `itachi_susanoo.webp` behind the foreground vignette via [BlendMode.Screen] with
 *   controlled crimson breathing opacity when [susanooEnabled] is true.
 * - Animates distinct black crows along varied curved quadratic flight paths with articulated
 *   wing-flapping kinematics and smooth fade-in/fade-out edges (never repeating static bird stamps).
 * - Animates drifting crimson chakra embers and obsidian ash feathers when [chakraEffectsEnabled]
 *   is true and reduced motion is off.
 * - Because `itachi_home.webp` is a single unified illustration (no rigged cloak mesh yet),
 *   no synthetic Akatsuki cloth distortion is applied.
 */
@Composable
fun ItachiBackdropLayer(
    assetPath: String,
    fallbackDrawableRes: Int,
    customWallpaperUri: String?,
    sharinganIntensity: AnimationIntensity,
    crowsEnabled: Boolean,
    chakraEffectsEnabled: Boolean,
    susanooEnabled: Boolean,
    motionAllowed: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val bitmap = remember(assetPath, customWallpaperUri) {
        if (!customWallpaperUri.isNullOrBlank()) {
            AssetPresenceChecker.loadBitmapFromUriOrNull(context, customWallpaperUri, maxDimensionPx = 1920)
                ?: AssetPresenceChecker.loadBitmapOrNull(context, assetPath, maxDimensionPx = 1600)
        } else {
            AssetPresenceChecker.loadBitmapOrNull(context, assetPath, maxDimensionPx = 1600)
        }
    }

    val susanooBitmap = remember(susanooEnabled, customWallpaperUri) {
        if (susanooEnabled && customWallpaperUri.isNullOrBlank()) {
            AssetPresenceChecker.loadBitmapOrNull(
                context,
                ItachiUchihaPack.SUSANOO_LAYER_ASSET_PATH,
                maxDimensionPx = 960
            )
        } else {
            null
        }
    }

    val animateBackground = motionAllowed && sharinganIntensity != AnimationIntensity.OFF
    val animateCrows = motionAllowed && crowsEnabled
    val animateChakra = motionAllowed && chakraEffectsEnabled && sharinganIntensity != AnimationIntensity.OFF

    val crowFlights = remember {
        listOf(
            // High sweep left -> upper right across crimson moon
            CrowFlightSpec(-0.08f, 0.28f, 0.42f, 0.16f, 1.08f, 0.24f, scale = 1.00f, speedFactor = 1.0f, phaseOffset = 0.05f, flapHz = 3.2f),
            // Diagonal climb lower-left -> upper-mid sky
            CrowFlightSpec(-0.06f, 0.62f, 0.36f, 0.40f, 1.06f, 0.14f, scale = 0.78f, speedFactor = 0.85f, phaseOffset = 0.42f, flapHz = 3.7f),
            // Right -> upper-left swoop
            CrowFlightSpec(1.08f, 0.36f, 0.56f, 0.22f, -0.08f, 0.18f, scale = 0.92f, speedFactor = 0.92f, phaseOffset = 0.68f, flapHz = 3.4f),
            // Distant mid-sky crossing behind moon silhouette
            CrowFlightSpec(-0.05f, 0.38f, 0.48f, 0.31f, 1.05f, 0.44f, scale = 0.60f, speedFactor = 0.72f, phaseOffset = 0.26f, flapHz = 4.1f),
            // Lower edge crow swooping rightward beneath cloak line
            CrowFlightSpec(1.06f, 0.66f, 0.55f, 0.52f, -0.06f, 0.58f, scale = 0.84f, speedFactor = 0.88f, phaseOffset = 0.84f, flapHz = 3.5f)
        )
    }

    val feathers = remember(animateCrows, animateChakra) {
        if (animateCrows || animateChakra) {
            List(8) { idx ->
                val seed = (idx + 1) * 43
                CrowFeatherSpec(
                    baseX = ((seed * 17) % 92 + 4) / 100f,
                    baseY = ((seed * 23) % 100) / 100f,
                    lengthDp = 9f + (idx % 4) * 2.5f,
                    speedFactor = 0.55f + ((seed * 11) % 45) / 100f,
                    swayAmplitude = 12f + (idx % 3) * 6f,
                    phase = ((seed * 7) % 628) / 100f
                )
            }
        } else {
            emptyList()
        }
    }

    val emberCount = if (animateChakra) {
        when (sharinganIntensity) {
            AnimationIntensity.OFF -> 0
            AnimationIntensity.SUBTLE -> 12
            AnimationIntensity.BALANCED -> 20
            AnimationIntensity.CINEMATIC -> 30
        }
    } else {
        0
    }

    val embers = remember(emberCount) {
        List(emberCount) { idx ->
            val seed = (idx + 3) * 53
            CrimsonEmberSpec(
                xFraction = ((seed * 19) % 96 + 2) / 100f,
                baseY = ((seed * 31) % 100) / 100f,
                radiusDp = 1.3f + ((seed * 5) % 20) / 10f,
                speedFactor = 0.55f + ((seed * 13) % 65) / 100f,
                phase = ((seed * 11) % 628) / 100f,
                isBrightBlood = idx % 3 == 0
            )
        }
    }

    val breathScale: Float
    val crimsonPulse: Float
    val masterCycle: Float

    if (motionAllowed && (animateBackground || animateCrows || animateChakra || susanooEnabled)) {
        val transition = rememberInfiniteTransition(label = "itachi_atmosphere")
        val breath by transition.animateFloat(
            initialValue = 1.0f,
            targetValue = if (animateBackground) 1.024f else 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 13_000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "itachi_breath"
        )
        val pulse by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4_800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "itachi_crimson_pulse"
        )
        val cycle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "itachi_master_cycle"
        )
        breathScale = breath
        crimsonPulse = pulse
        masterCycle = cycle
    } else {
        breathScale = 1.0f
        crimsonPulse = 0.25f
        masterCycle = 0.20f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF08090D))
    ) {
        // Composite wallpaper + screen-blended Susanoo aura cleanly
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF08090D))
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.Offscreen
                }
        ) {
            val imageModifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = breathScale
                    scaleY = breathScale
                }

            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = "Itachi Uchiha wallpaper",
                    contentScale = ContentScale.Crop,
                    modifier = imageModifier
                )
            } else {
                Image(
                    painter = painterResource(id = fallbackDrawableRes),
                    contentDescription = "Itachi backdrop fallback",
                    contentScale = ContentScale.Crop,
                    modifier = imageModifier
                )
            }

            if (susanooBitmap != null && susanooEnabled) {
                val susanooAlpha = if (motionAllowed) {
                    0.14f + crimsonPulse * 0.16f
                } else {
                    0.18f
                }
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val dstW = size.width.roundToInt().coerceAtLeast(1)
                    val dstH = size.height.roundToInt().coerceAtLeast(1)
                    val srcW = susanooBitmap.width.toFloat().coerceAtLeast(1f)
                    val srcH = susanooBitmap.height.toFloat().coerceAtLeast(1f)
                    val scale = maxOf(size.width / srcW, size.height / srcH)
                    val drawW = (srcW * scale).roundToInt()
                    val drawH = (srcH * scale).roundToInt()
                    val dx = ((dstW - drawW) / 2f).roundToInt()
                    val dy = ((dstH - drawH) / 2f).roundToInt()
                    drawImage(
                        image = susanooBitmap,
                        dstOffset = IntOffset(dx, dy),
                        dstSize = IntSize(drawW, drawH),
                        alpha = susanooAlpha,
                        blendMode = BlendMode.Screen
                    )
                }
            }
        }

        // Controlled crimson moon atmospheric aura + readability vignette
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color(0xFFD92738).copy(alpha = 0.06f + crimsonPulse * 0.08f),
                    0.50f to Color(0xFFA8172D).copy(alpha = 0.04f + crimsonPulse * 0.05f),
                    1.0f to Color.Transparent,
                    center = Offset(w * 0.5f, h * 0.34f),
                    radius = w * 0.68f
                ),
                center = Offset(w * 0.5f, h * 0.34f),
                radius = w * 0.68f
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xFF08090D).copy(alpha = 0.84f),
                        0.23f to Color(0xFF08090D).copy(alpha = 0.14f),
                        0.58f to Color(0xFF08090D).copy(alpha = 0.05f),
                        0.76f to Color(0xFF08090D).copy(alpha = 0.64f),
                        1.0f to Color(0xFF08090D).copy(alpha = 0.96f)
                    )
                )
        )

        // Animated Black Crows (curved quadratic Bézier paths + articulated flapping wings)
        if (animateCrows) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                crowFlights.forEach { flight ->
                    val rawT = (masterCycle * flight.speedFactor + flight.phaseOffset) % 1f
                    val invT = 1f - rawT
                    val bx = invT * invT * (flight.p0x * w) +
                        2f * invT * rawT * (flight.p1x * w) +
                        rawT * rawT * (flight.p2x * w)
                    val by = invT * invT * (flight.p0y * h) +
                        2f * invT * rawT * (flight.p1y * h) +
                        rawT * rawT * (flight.p2y * h)

                    // Derivative along trajectory to tilt the crow smoothly in direction of flight
                    val dxdt = 2f * invT * (flight.p1x - flight.p0x) * w + 2f * rawT * (flight.p2x - flight.p1x) * w
                    val dydt = 2f * invT * (flight.p1y - flight.p0y) * h + 2f * rawT * (flight.p2y - flight.p1y) * h
                    val headingDeg = (atan2(dydt, dxdt) * (180.0 / PI)).toFloat()
                    val bankAngle = if (dxdt < 0f) headingDeg + 180f else headingDeg
                    val dirSign = if (dxdt < 0f) -1f else 1f

                    // Smooth fade in and fade out at boundaries
                    val crowAlpha = (sin(rawT * PI).toFloat().coerceIn(0f, 1f)) * 0.88f
                    val wingOsc = sin((masterCycle * 16f * flight.flapHz + flight.phaseOffset * 6.28f).toDouble()).toFloat()
                    val wingSpan = 19.dp.toPx() * flight.scale
                    val wingLift = wingOsc * 9.dp.toPx() * flight.scale
                    val bodyLen = 10.dp.toPx() * flight.scale

                    rotate(degrees = bankAngle * 0.25f, pivot = Offset(bx, by)) {
                        val crowColor = Color(0xFF060609).copy(alpha = crowAlpha)
                        val rimColor = Color(0xFFA8172D).copy(alpha = crowAlpha * 0.42f)

                        // Swept articulated left wing
                        val leftWing = Path().apply {
                            moveTo(bx, by)
                            quadraticTo(
                                bx - wingSpan * 0.55f * dirSign,
                                by - 6.dp.toPx() * flight.scale - wingLift * 1.15f,
                                bx - wingSpan * dirSign,
                                by - wingLift
                            )
                            quadraticTo(
                                bx - wingSpan * 0.45f * dirSign,
                                by + 2.dp.toPx() * flight.scale - wingLift * 0.35f,
                                bx - bodyLen * 0.35f * dirSign,
                                by + 2.dp.toPx() * flight.scale
                            )
                            close()
                        }
                        drawPath(path = leftWing, color = crowColor)
                        drawPath(
                            path = leftWing,
                            color = rimColor,
                            style = Stroke(width = 0.8.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Swept articulated right wing
                        val rightWing = Path().apply {
                            moveTo(bx + 2.dp.toPx() * dirSign, by - 1.dp.toPx())
                            quadraticTo(
                                bx + wingSpan * 0.48f * dirSign,
                                by - 7.dp.toPx() * flight.scale - wingLift * 0.95f,
                                bx + wingSpan * 0.88f * dirSign,
                                by - wingLift * 0.85f
                            )
                            quadraticTo(
                                bx + wingSpan * 0.35f * dirSign,
                                by + 1.5.dp.toPx() * flight.scale - wingLift * 0.3f,
                                bx + bodyLen * 0.35f * dirSign,
                                by + 1.5.dp.toPx() * flight.scale
                            )
                            close()
                        }
                        drawPath(path = rightWing, color = crowColor)

                        // Sleek crow silhouette torso + tail fan
                        val torso = Path().apply {
                            moveTo(bx + bodyLen * 0.72f * dirSign, by - 1.dp.toPx() * flight.scale)
                            lineTo(bx + bodyLen * 0.98f * dirSign, by)
                            lineTo(bx - bodyLen * 0.65f * dirSign, by + 3.dp.toPx() * flight.scale)
                            lineTo(bx - bodyLen * 1.15f * dirSign, by + 5.5.dp.toPx() * flight.scale)
                            lineTo(bx - bodyLen * 0.90f * dirSign, by + 1.dp.toPx() * flight.scale)
                            close()
                        }
                        drawPath(path = torso, color = crowColor)
                    }
                }
            }
        }

        // Drifting crow ash feathers + crimson chakra particles
        if (feathers.isNotEmpty() || embers.isNotEmpty()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                if (animateCrows) {
                    feathers.forEach { f ->
                        val fallRaw = (f.baseY + masterCycle * f.speedFactor) % 1f
                        val swayX = sin((fallRaw * 2f * PI + f.phase).toDouble()).toFloat() * f.swayAmplitude
                        val px = (f.baseX * w + swayX).coerceIn(0f, w)
                        val py = fallRaw * h
                        val fAlpha = (sin(fallRaw * PI).toFloat().coerceIn(0f, 1f)) * 0.72f
                        val yaw = sin((masterCycle * 6.28f + f.phase).toDouble()).toFloat() * 34f
                        val len = f.lengthDp * density

                        rotate(degrees = yaw, pivot = Offset(px, py)) {
                            val featherPath = Path().apply {
                                moveTo(px, py - len * 0.5f)
                                quadraticTo(px + len * 0.28f, py, px, py + len * 0.5f)
                                quadraticTo(px - len * 0.16f, py, px, py - len * 0.5f)
                                close()
                            }
                            drawPath(
                                path = featherPath,
                                color = Color(0xFF0A0A0E).copy(alpha = fAlpha)
                            )
                            drawLine(
                                color = Color(0xFFA8172D).copy(alpha = fAlpha * 0.45f),
                                start = Offset(px, py - len * 0.45f),
                                end = Offset(px, py + len * 0.45f),
                                strokeWidth = 0.7.dp.toPx()
                            )
                        }
                    }
                }

                embers.forEach { ember ->
                    val yRaw = (ember.baseY - masterCycle * ember.speedFactor) % 1f
                    val yNorm = if (yRaw < 0f) yRaw + 1f else yRaw
                    val sway = sin((yNorm * 2f * PI + ember.phase).toDouble()).toFloat() * 14f
                    val alphaFade = (sin(yNorm * PI).toFloat().coerceIn(0f, 1f)) * 0.72f
                    val px = (ember.xFraction * w + sway).coerceIn(0f, w)
                    val py = yNorm * h
                    val color = if (ember.isBrightBlood) Color(0xFFD92738) else Color(0xFFA8172D)
                    val radiusPx = ember.radiusDp * density

                    drawCircle(
                        color = color.copy(alpha = alphaFade * 0.26f),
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
