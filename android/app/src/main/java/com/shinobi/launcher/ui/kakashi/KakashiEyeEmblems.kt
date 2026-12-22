package com.shinobi.launcher.ui.kakashi

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.R
import com.shinobi.launcher.core.data.AssetPresenceChecker
import com.shinobi.launcher.theme.packs.KakashiCopyNinjaPack

/**
 * Distinct ocular awakening states for Kakashi Hatake Edition.
 *
 * Explicitly separates:
 *  - [NORMAL_SHARINGAN]: Canonical 3-tomoe Sharingan
 *  - [KAMUI_MANGEKYO]: Single 3-blade pinwheel Kamui Mangekyō Sharingan + dimensional vortex
 *  - [DOUBLE_MANGEKYO_SUSANOO]: Twin Kamui Mangekyō eyes + cerulean-violet Susanoo materialization
 */
enum class KakashiEyeMode(val label: String) {
    NORMAL_SHARINGAN("3-TOMOE SHARINGAN"),
    KAMUI_MANGEKYO("KAMUI MANGEKYŌ"),
    DOUBLE_MANGEKYO_SUSANOO("DOUBLE MANGEKYŌ · SUSANOO");

    fun next(): KakashiEyeMode = when (this) {
        NORMAL_SHARINGAN -> KAMUI_MANGEKYO
        KAMUI_MANGEKYO -> DOUBLE_MANGEKYO_SUSANOO
        DOUBLE_MANGEKYO_SUSANOO -> NORMAL_SHARINGAN
    }
}

/**
 * Renders the active ocular crest using canonical bundled artwork — never substituting
 * a plain red circle or mixing the 3-tomoe form with the Double Mangekyō form.
 */
@Composable
fun KakashiEyeEmblem(
    eyeMode: KakashiEyeMode,
    size: Dp,
    motionAllowed: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val sharinganBmp = remember {
        AssetPresenceChecker.loadBitmapOrNull(context, KakashiCopyNinjaPack.SHARINGAN_EYE_ASSET_PATH, maxDimensionPx = 256)
    }
    val mangekyoBmp = remember {
        AssetPresenceChecker.loadBitmapOrNull(context, KakashiCopyNinjaPack.MANGEKYO_EYE_ASSET_PATH, maxDimensionPx = 256)
    }

    val isMangekyo = eyeMode != KakashiEyeMode.NORMAL_SHARINGAN
    val isDouble = eyeMode == KakashiEyeMode.DOUBLE_MANGEKYO_SUSANOO

    val transition = if (motionAllowed) rememberInfiniteTransition(label = "kakashiEyeSpin") else null
    val spinDeg = transition?.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isDouble) 5600 else if (isMangekyo) 8800 else 16000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "kakashiEyeRotation"
    )?.value ?: 0f

    val pulse = transition?.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isDouble) 1400 else 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kakashiEyePulse"
    )?.value ?: 0.85f

    val rimColor by animateColorAsState(
        targetValue = when (eyeMode) {
            KakashiEyeMode.NORMAL_SHARINGAN -> Color(0xFFDC2626)
            KakashiEyeMode.KAMUI_MANGEKYO -> Color(0xFF7C3AED)
            KakashiEyeMode.DOUBLE_MANGEKYO_SUSANOO -> Color(0xFF38BDF8)
        },
        animationSpec = tween(420),
        label = "kakashiEyeRim"
    )

    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    if (isDouble && mangekyoBmp != null) {
        // Visually distinct Double Mangekyō twin-eye awakening emblem
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = modifier
                .clip(RoundedCornerShape(999.dp))
                .background(Color(0xFF07090F).copy(alpha = 0.88f))
                .border(
                    width = 1.2.dp,
                    brush = Brush.horizontalGradient(
                        listOf(Color(0xFF38BDF8).copy(alpha = pulse), Color(0xFF7C3AED).copy(alpha = pulse))
                    ),
                    shape = RoundedCornerShape(999.dp)
                )
                .then(clickMod)
                .padding(horizontal = 4.dp, vertical = 3.dp)
        ) {
            val subSize = (size * 0.64f).coerceAtLeast(18.dp)
            Image(
                bitmap = mangekyoBmp.asImageBitmap(),
                contentDescription = "Left Kamui Mangekyō",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(subSize)
                    .graphicsLayer { rotationZ = spinDeg }
            )
            Image(
                bitmap = mangekyoBmp.asImageBitmap(),
                contentDescription = "Right Kamui Mangekyō",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(subSize)
                    .graphicsLayer { rotationZ = -spinDeg }
            )
        }
    } else {
        val activeBmp = if (isMangekyo) mangekyoBmp else sharinganBmp
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(rimColor.copy(alpha = 0.34f * pulse), Color(0xFF07090F).copy(alpha = 0.88f))
                    )
                )
                .border(1.1.dp, rimColor.copy(alpha = 0.78f * pulse), CircleShape)
                .then(clickMod)
        ) {
            if (activeBmp != null) {
                Image(
                    bitmap = activeBmp.asImageBitmap(),
                    contentDescription = eyeMode.label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(2.dp)
                        .graphicsLayer {
                            rotationZ = spinDeg
                        }
                )
            } else {
                Image(
                    painter = painterResource(
                        id = if (isMangekyo) R.drawable.ic_emblem_kamui else R.drawable.ic_emblem_kakashi_sharingan
                    ),
                    contentDescription = eyeMode.label,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                        .graphicsLayer { rotationZ = spinDeg }
                )
            }
        }
    }
}

/**
 * Localized rotating blue-violet Kamui dimensional spatial vortex.
 * Warps only its own circular portal region so surrounding text/UI remains crisp.
 */
@Composable
fun KamuiVortexOrb(
    size: Dp,
    intensity: Float,
    motionAllowed: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val vortexBmp = remember {
        AssetPresenceChecker.loadBitmapOrNull(context, KakashiCopyNinjaPack.KAMUI_VORTEX_ASSET_PATH, maxDimensionPx = 384)
    }

    val transition = if (motionAllowed) rememberInfiniteTransition(label = "kamuiVortexSpin") else null
    val rotation = transition?.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "kamuiRotation"
    )?.value ?: 0f

    val warpBreath = transition?.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kamuiWarpBreath"
    )?.value ?: 1f

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .graphicsLayer {
                alpha = intensity.coerceIn(0f, 1f)
                scaleX = warpBreath
                scaleY = warpBreath
            }
    ) {
        // Subtle outer spatial distortion halo (strictly localized to vortex)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = this.size.minDimension * 0.48f
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color(0xFF0EA5E9).copy(alpha = 0.30f),
                    0.48f to Color(0xFF7C3AED).copy(alpha = 0.24f),
                    0.78f to Color(0xFF312E81).copy(alpha = 0.14f),
                    1.0f to Color.Transparent
                ),
                radius = r
            )
            drawCircle(
                color = Color(0xFFA78BFA).copy(alpha = 0.36f),
                radius = r * 0.86f,
                style = Stroke(width = 1.4.dp.toPx())
            )
        }

        if (vortexBmp != null) {
            Image(
                bitmap = vortexBmp.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
                    .graphicsLayer {
                        rotationZ = -rotation
                    }
            )
        }
    }
}

/**
 * Discreet silver ANBU tactical corner accent framing the dark shinobi atmosphere.
 */
@Composable
fun AnbuTacticalCorners(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFFCBD5E1).copy(alpha = 0.22f)
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val len = 18.dp.toPx()
        val pad = 12.dp.toPx()
        val stroke = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Square)

        // Top-left angular slash
        drawPath(
            path = Path().apply {
                moveTo(pad, pad + len)
                lineTo(pad, pad + 5.dp.toPx())
                lineTo(pad + 5.dp.toPx(), pad)
                lineTo(pad + len, pad)
            },
            color = color,
            style = stroke
        )
        // Top-right angular slash
        drawPath(
            path = Path().apply {
                moveTo(size.width - pad - len, pad)
                lineTo(size.width - pad - 5.dp.toPx(), pad)
                lineTo(size.width - pad, pad + 5.dp.toPx())
                lineTo(size.width - pad, pad + len)
            },
            color = color,
            style = stroke
        )
        // Small silver diamond center ticks on left/right edges
        val midY = size.height * 0.44f
        drawLine(
            color = Color(0xFF38BDF8).copy(alpha = 0.20f),
            start = Offset(pad * 0.55f, midY - 12.dp.toPx()),
            end = Offset(pad * 0.55f, midY + 12.dp.toPx()),
            strokeWidth = 1.2.dp.toPx()
        )
        drawLine(
            color = Color(0xFF7C3AED).copy(alpha = 0.22f),
            start = Offset(size.width - pad * 0.55f, midY - 12.dp.toPx()),
            end = Offset(size.width - pad * 0.55f, midY + 12.dp.toPx()),
            strokeWidth = 1.2.dp.toPx()
        )
    }
}
