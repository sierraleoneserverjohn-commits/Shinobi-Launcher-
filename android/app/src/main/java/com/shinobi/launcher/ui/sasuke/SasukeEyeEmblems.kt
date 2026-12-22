package com.shinobi.launcher.ui.sasuke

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
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.core.model.AnimationIntensity
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Canonical Eternal Mangekyō Sharingan crest rendered via layered Compose Canvas.
 *
 * Distinct geometry:
 *  - Crimson radial iris (#F87171 -> #DC2626 -> #3B060D)
 *  - Three overlapping straight-edged elliptical black-bordered blades forming the
 *    iconic 6-point Eternal Mangekyō star
 *  - Interwoven inner 3 curved black blades sweeping from the pupil
 *  - Continuous controlled rotation, chakra glow pulse, and tap-to-activate burst
 */
@Composable
fun EternalMangekyoCrest(
    size: Dp,
    intensity: AnimationIntensity,
    animateEnabled: Boolean,
    activated: Boolean = false,
    modifier: Modifier = Modifier
) {
    val active = animateEnabled && intensity != AnimationIntensity.OFF
    val rotDeg: Float
    val pulse: Float
    if (active) {
        val transition = rememberInfiniteTransition(label = "sasuke_ems_crest")
        val rot by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = if (activated) 4_800 else 11_000,
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "ems_rot"
        )
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = if (activated) 1_100 else 2_400,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ems_pulse"
        )
        rotDeg = rot
        pulse = p
    } else {
        rotDeg = 0f
        pulse = if (activated) 0.85f else 0.30f
    }

    val surge by animateFloatAsState(
        targetValue = if (activated) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 260f),
        label = "ems_surge"
    )

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val irisR = this.size.minDimension * 0.38f

        // Layered crimson chakra aura
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to Color(0xFFDC2626).copy(alpha = 0.34f + pulse * 0.24f + surge * 0.26f),
                0.6f to Color(0xFF991B1B).copy(alpha = 0.16f + pulse * 0.10f + surge * 0.12f),
                1.0f to Color.Transparent,
                center = center,
                radius = irisR * (1.35f + surge * 0.22f)
            ),
            center = center,
            radius = irisR * (1.35f + surge * 0.22f)
        )

        // Outer activation ripple ring
        if (surge > 0.02f) {
            drawCircle(
                color = Color(0xFFDC2626).copy(alpha = (0.55f + pulse * 0.35f) * surge),
                radius = irisR * (1.16f + pulse * 0.10f * surge),
                center = center,
                style = Stroke(width = 1.2.dp.toPx())
            )
        }

        // Iris dark outer rim
        drawCircle(
            color = Color(0xFF08090D),
            radius = irisR * 1.07f,
            center = center
        )

        // Crimson iris base
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to Color(0xFFF87171),
                0.36f to Color(0xFFDC2626),
                0.80f to Color(0xFF8A0E1C),
                1.0f to Color(0xFF3B060D),
                center = center,
                radius = irisR
            ),
            radius = irisR,
            center = center
        )

        val clipIris = Path().apply {
            addOval(
                androidx.compose.ui.geometry.Rect(
                    center = center,
                    radius = irisR
                )
            )
        }

        clipPath(clipIris) {
            rotate(degrees = rotDeg, pivot = center) {
                // Dark obsidian negative field inside iris
                drawCircle(
                    color = Color(0xFF08090D).copy(alpha = 0.90f),
                    radius = irisR * 0.92f,
                    center = center
                )

                // Three overlapping crimson pointed ovals forming Sasuke's 6-point straight-edged star
                listOf(0f, 60f, 120f).forEach { deg ->
                    rotate(degrees = deg, pivot = center) {
                        val halfL = irisR * 0.93f
                        val halfW = irisR * 0.255f
                        val petal = Path().apply {
                            moveTo(center.x - halfL, center.y)
                            quadraticTo(center.x, center.y - halfW * 1.48f, center.x + halfL, center.y)
                            quadraticTo(center.x, center.y + halfW * 1.48f, center.x - halfL, center.y)
                            close()
                        }
                        drawPath(
                            path = petal,
                            brush = Brush.radialGradient(
                                0.0f to Color(0xFFEF4444),
                                0.7f to Color(0xFFDC2626),
                                1.0f to Color(0xFF991B1B),
                                center = center,
                                radius = irisR
                            )
                        )
                    }
                }

                // Black ribbing borders outlining each star blade crisply
                listOf(0f, 60f, 120f).forEach { deg ->
                    rotate(degrees = deg, pivot = center) {
                        val halfL = irisR * 0.93f
                        val halfW = irisR * 0.255f
                        val rib = Path().apply {
                            moveTo(center.x - halfL, center.y)
                            quadraticTo(center.x, center.y - halfW * 1.48f, center.x + halfL, center.y)
                            quadraticTo(center.x, center.y + halfW * 1.48f, center.x - halfL, center.y)
                            close()
                        }
                        drawPath(
                            path = rib,
                            color = Color(0xFF08090D),
                            style = Stroke(width = (irisR * 0.085f).coerceAtLeast(1.1f), join = StrokeJoin.Miter)
                        )
                    }
                }

                // Interwoven inner 3 curved black blades
                listOf(0f, 120f, 240f).forEach { deg ->
                    rotate(degrees = deg, pivot = center) {
                        val blade = Path().apply {
                            moveTo(center.x, center.y - irisR * 0.14f)
                            quadraticTo(
                                center.x + irisR * 0.16f,
                                center.y - irisR * 0.48f,
                                center.x,
                                center.y - irisR * 0.74f
                            )
                            quadraticTo(
                                center.x - irisR * 0.06f,
                                center.y - irisR * 0.45f,
                                center.x - irisR * 0.09f,
                                center.y - irisR * 0.14f
                            )
                            close()
                        }
                        drawPath(path = blade, color = Color(0xFF08090D))
                    }
                }

                // Center ring & pure black pupil
                drawCircle(color = Color(0xFF08090D), radius = irisR * 0.24f, center = center)
                drawCircle(color = Color(0xFFDC2626), radius = irisR * 0.16f, center = center)
                drawCircle(color = Color(0xFF06070B), radius = irisR * 0.095f, center = center)
            }
        }

        // Outer luminous crimson edge line
        drawCircle(
            color = Color(0xFFDC2626).copy(alpha = 0.65f + pulse * 0.30f),
            radius = irisR * 1.07f,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

/**
 * Canonical 6-Tomoe Rinnegan crest rendered via layered Compose Canvas.
 *
 * Distinct geometry:
 *  - Concentric violet ripple rings (#DDD6FE -> #7C3AED -> #4C1D95)
 *  - Exactly 6 symmetrically spaced black tomoe on inner two ripple rings
 *  - Dimensional distortion ripple ring & violet aura pulse
 */
@Composable
fun RinneganCrest(
    size: Dp,
    intensity: AnimationIntensity,
    animateEnabled: Boolean,
    activated: Boolean = false,
    modifier: Modifier = Modifier
) {
    val active = animateEnabled && intensity != AnimationIntensity.OFF
    val rotDeg: Float
    val pulse: Float
    val ripplePhase: Float
    if (active) {
        val transition = rememberInfiniteTransition(label = "sasuke_rinnegan_crest")
        val rot by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = if (activated) 7_000 else 16_000,
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "rin_rot"
        )
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = if (activated) 1_400 else 2_800,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "rin_pulse"
        )
        val rip by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2_600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "rin_ripple"
        )
        rotDeg = rot
        pulse = p
        ripplePhase = rip
    } else {
        rotDeg = 0f
        pulse = if (activated) 0.85f else 0.30f
        ripplePhase = 0f
    }

    val surge by animateFloatAsState(
        targetValue = if (activated) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 260f),
        label = "rin_surge"
    )

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val irisR = this.size.minDimension * 0.38f

        // Layered violet chakra glow
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to Color(0xFF9333EA).copy(alpha = 0.34f + pulse * 0.24f + surge * 0.26f),
                0.6f to Color(0xFF6D28D9).copy(alpha = 0.16f + pulse * 0.10f + surge * 0.12f),
                1.0f to Color.Transparent,
                center = center,
                radius = irisR * (1.35f + surge * 0.22f)
            ),
            center = center,
            radius = irisR * (1.35f + surge * 0.22f)
        )

        // Dimensional distortion ripple ring expanding outward
        if (active && (activated || intensity == AnimationIntensity.CINEMATIC)) {
            val ripR = irisR * (1.02f + ripplePhase * 0.44f)
            drawCircle(
                color = Color(0xFFA78BFA).copy(alpha = (1f - ripplePhase) * (0.45f + surge * 0.40f)),
                radius = ripR,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
        }

        // Dark outer rim
        drawCircle(color = Color(0xFF08090D), radius = irisR * 1.07f, center = center)

        // Violet radial iris gradient
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to Color(0xFFDDD6FE),
                0.32f to Color(0xFFA78BFA),
                0.72f to Color(0xFF7C3AED),
                1.0f to Color(0xFF4C1D95),
                center = center,
                radius = irisR
            ),
            radius = irisR,
            center = center
        )

        // Concentric dark ripple rings
        val ringFracs = listOf(0.24f, 0.46f, 0.69f, 0.89f)
        ringFracs.forEach { frac ->
            drawCircle(
                color = Color(0xFF140926).copy(alpha = 0.90f),
                radius = irisR * frac,
                center = center,
                style = Stroke(width = (irisR * 0.042f).coerceAtLeast(0.9f))
            )
        }

        // Center pupil
        drawCircle(color = Color(0xFF06070B), radius = irisR * 0.10f, center = center)

        // 6 symmetrical black tomoe (3 on ring 0.46, 3 offset by 60 deg on ring 0.69)
        rotate(degrees = rotDeg, pivot = center) {
            val tomoeR = (irisR * 0.088f).coerceAtLeast(1.4f)
            listOf(0.46f to -90.0, 0.69f to -30.0).forEach { (ringFrac, offsetDeg) ->
                val ringR = irisR * ringFrac
                for (k in 0 until 3) {
                    val angRad = (offsetDeg + k * 120.0) * (PI / 180.0)
                    val cx = center.x + (ringR * cos(angRad)).toFloat()
                    val cy = center.y + (ringR * sin(angRad)).toFloat()
                    val head = Offset(cx, cy)
                    drawCircle(color = Color(0xFF06070B), radius = tomoeR, center = head)
                    val tangDeg = (offsetDeg + k * 120.0 + 90.0).toFloat()
                    rotate(degrees = tangDeg, pivot = head) {
                        drawArc(
                            color = Color(0xFF06070B),
                            startAngle = -140f,
                            sweepAngle = 155f,
                            useCenter = false,
                            topLeft = Offset(head.x - tomoeR * 0.8f, head.y - tomoeR * 1.45f),
                            size = Size(tomoeR * 2.2f, tomoeR * 2.2f),
                            style = Stroke(width = tomoeR * 0.52f, cap = StrokeCap.Round)
                        )
                    }
                }
            }
        }

        // Crisp luminous violet rim
        drawCircle(
            color = Color(0xFFA78BFA).copy(alpha = 0.68f + pulse * 0.28f),
            radius = irisR * 1.07f,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )
    }
}
