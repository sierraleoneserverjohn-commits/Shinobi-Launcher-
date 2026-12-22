package com.shinobi.launcher.ui.jiraiya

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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.core.data.AssetPresenceChecker
import com.shinobi.launcher.theme.packs.JiraiyaLegendaryToadSagePack
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Interactive Toad Sage Mode eye emblem combining the canonical bundled artwork
 * (`jiraiya_sage_eye.webp`) with live orange pigmentation pulse and activation glow.
 */
@Composable
fun ToadSageEyeCrest(
    size: Dp = 44.dp,
    sageModeActive: Boolean,
    motionAllowed: Boolean,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val eyeBitmap = remember {
        AssetPresenceChecker.loadBitmapOrNull(
            context,
            JiraiyaLegendaryToadSagePack.SAGE_EYE_ASSET_PATH,
            maxDimensionPx = 512
        )
    }

    val activationProgress by animateFloatAsState(
        targetValue = if (sageModeActive) 1f else 0f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "sageEyeActivation"
    )
    val transition = if (motionAllowed) rememberInfiniteTransition(label = "toadSageEyePulse") else null
    val pulse = transition?.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eyePulse"
    )?.value ?: 0.86f
    val ringSpin = transition?.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "eyeRingSpin"
    )?.value ?: 0f

    val interactionSource = remember { MutableInteractionSource() }
    val clickMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            role = Role.Button,
            onClick = onClick
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(size)
            .semantics {
                contentDescription = if (sageModeActive) "Sage Mode active" else "Activate Sage Mode"
            }
            .then(clickMod),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = center
            val r = this.size.minDimension * 0.5f
            val auraAlpha = (0.18f + 0.42f * activationProgress) * pulse
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color(0xFFF59E0B).copy(alpha = auraAlpha),
                    0.55f to Color(0xFFEA580C).copy(alpha = auraAlpha * 0.72f),
                    1.0f to Color.Transparent,
                    center = c,
                    radius = r * 1.18f
                ),
                radius = r * 1.18f,
                center = c
            )

            if (activationProgress > 0.05f) {
                rotate(degrees = ringSpin, pivot = c) {
                    val strokeW = r * 0.05f
                    for (i in 0 until 3) {
                        drawArc(
                            color = Color(0xFFF59E0B).copy(alpha = 0.65f * activationProgress * pulse),
                            startAngle = i * 120f + 16f,
                            sweepAngle = 56f,
                            useCenter = false,
                            topLeft = Offset(c.x - r * 0.92f, c.y - r * 0.92f),
                            size = Size(r * 1.84f, r * 1.84f),
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )
                    }
                }
            }
        }

        if (eyeBitmap != null) {
            Image(
                bitmap = eyeBitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize(0.86f)
                    .graphicsLayer {
                        val s = 0.92f + 0.12f * activationProgress + (if (sageModeActive && motionAllowed) 0.03f * (pulse - 0.86f) else 0f)
                        scaleX = s
                        scaleY = s
                        alpha = 0.80f + 0.20f * activationProgress
                    }
            )
        } else {
            // Pure Compose vector fallback matching the Toad Sage eye pigmentation and horizontal pupil
            Canvas(modifier = Modifier.fillMaxSize(0.82f)) {
                val c = center
                val r = this.size.minDimension * 0.5f
                drawCircle(color = Color(0xFFEA580C), radius = r * 0.92f, center = c)
                drawCircle(color = Color(0xFF1A0A06), radius = r * 0.72f, center = c)
                drawCircle(color = Color(0xFFF59E0B), radius = r * 0.58f, center = c)
                drawRoundRect(
                    color = Color(0xFF0D0807),
                    topLeft = Offset(c.x - r * 0.34f, c.y - r * 0.10f),
                    size = Size(r * 0.68f, r * 0.20f),
                    cornerRadius = CornerRadius(r * 0.06f, r * 0.06f)
                )
            }
        }
    }
}

/**
 * Multi-layer Giant Rasengan orb combining the bundled high-detail swirling Rasengan asset
 * (`jiraiya_rasengan.webp`) with counter-rotating Canvas vortex trails, golden sage arcs,
 * and orbiting energy sparks.
 */
@Composable
fun GiantRasenganOrb(
    size: Dp = 104.dp,
    motionAllowed: Boolean,
    sageModeActive: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val rasenganBitmap = remember {
        AssetPresenceChecker.loadBitmapOrNull(
            context,
            JiraiyaLegendaryToadSagePack.RASENGAN_LAYER_ASSET_PATH,
            maxDimensionPx = 512
        )
    }

    val transition = if (motionAllowed) rememberInfiniteTransition(label = "giantRasengan") else null
    val spinFast = transition?.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rasenganSpinFast"
    )?.value ?: 0f
    val spinReverse = transition?.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rasenganSpinReverse"
    )?.value ?: 0f
    val breath = transition?.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rasenganBreath"
    )?.value ?: 1f

    val sageGlow = if (sageModeActive) 1.0f else 0.72f

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = center
            val r = this.size.minDimension * 0.5f
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color(0xFFFAF3E0).copy(alpha = 0.42f * sageGlow),
                    0.35f to Color(0xFF38BDF8).copy(alpha = 0.34f * sageGlow),
                    0.68f to Color(0xFFEA580C).copy(alpha = if (sageModeActive) 0.24f else 0.08f),
                    1.0f to Color.Transparent,
                    center = c,
                    radius = r * 1.15f
                ),
                radius = r * 1.15f,
                center = c
            )
        }

        if (rasenganBitmap != null) {
            Image(
                bitmap = rasenganBitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize(0.88f)
                    .graphicsLayer {
                        rotationZ = spinFast
                        scaleX = breath
                        scaleY = breath
                        alpha = 0.92f
                    }
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = center
            val r = this.size.minDimension * 0.5f

            rotate(degrees = spinReverse, pivot = c) {
                for (i in 0 until 4) {
                    val start = i * 90f + 12f
                    drawArc(
                        color = if (i % 2 == 0) {
                            Color(0xFF7DD3FC).copy(alpha = 0.52f * sageGlow)
                        } else {
                            Color(0xFFF59E0B).copy(alpha = 0.55f * sageGlow)
                        },
                        startAngle = start,
                        sweepAngle = 48f,
                        useCenter = false,
                        topLeft = Offset(c.x - r * 0.78f, c.y - r * 0.78f),
                        size = Size(r * 1.56f, r * 1.56f),
                        style = Stroke(width = r * 0.042f, cap = StrokeCap.Round)
                    )
                }
            }

            rotate(degrees = spinFast * 1.35f, pivot = c) {
                for (i in 0 until 6) {
                    val rad = (i * 60.0) * PI / 180.0
                    val dist = r * (0.72f + (i % 3) * 0.09f)
                    val sx = c.x + cos(rad).toFloat() * dist
                    val sy = c.y + sin(rad).toFloat() * dist
                    drawCircle(
                        color = if (i % 2 == 0) Color(0xFFFAF3E0) else Color(0xFFF59E0B),
                        radius = r * (0.025f + (i % 2) * 0.015f),
                        center = Offset(sx, sy),
                        alpha = 0.85f * sageGlow
                    )
                }
            }
        }
    }
}

/**
 * Compact Mount Myoboku scroll seal crest drawn cleanly with Compose Canvas.
 */
@Composable
fun OilSealCrest(
    size: Dp = 20.dp,
    tint: Color = Color(0xFFEA580C),
    accent: Color = Color(0xFFF59E0B),
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(
            color = tint.copy(alpha = 0.22f),
            topLeft = Offset(w * 0.14f, h * 0.14f),
            size = Size(w * 0.72f, h * 0.72f),
            cornerRadius = CornerRadius(w * 0.18f, h * 0.18f)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.14f, h * 0.14f),
            size = Size(w * 0.72f, h * 0.72f),
            cornerRadius = CornerRadius(w * 0.18f, h * 0.18f),
            style = Stroke(width = w * 0.075f)
        )
        drawCircle(
            color = accent,
            radius = w * 0.14f,
            center = Offset(w * 0.5f, h * 0.5f)
        )
    }
}
