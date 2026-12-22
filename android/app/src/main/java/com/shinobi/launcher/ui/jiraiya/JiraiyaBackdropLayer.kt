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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.core.data.AssetPresenceChecker
import com.shinobi.launcher.core.model.AnimationIntensity
import com.shinobi.launcher.theme.packs.JiraiyaLegendaryToadSagePack
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

private data class SageMoteParticle(
    val xFraction: Float,
    val baseY: Float,
    val radiusDp: Float,
    val speedFactor: Float,
    val swayDp: Float,
    val phase: Float,
    val colorKind: Int // 0 = golden sage, 1 = warm orange, 2 = ivory ember, 3 = deep crimson
)

/**
 * Layered cinematic backdrop for Jiraiya Edition — The Legendary Toad Sage.
 *
 * Composition layers:
 *  1. Base seamless Mount Myoboku twilight wallpaper (`jiraiya_home.webp`) or user custom wallpaper
 *  2. Colossal screen-blended **Gamabunta** summoning toad atmosphere (`jiraiya_gamabunta.webp`)
 *     with slow breathing loom and warm ivory-orange summoning smoke drift
 *  3. Optional **Sage Mode** foreground cutout (`jiraiya_cutout.webp`) that illuminates cleanly
 *     when Sage Mode eye activation is toggled
 *  4. Separate elder sage toads **Fukasaku & Shima** (`jiraiya_fukasaku_shima.webp`) floating
 *     subtly with gentle atmospheric levitation behind/beside the central hero focal zone
 *  5. Drifting golden sage natural-energy motes & warm summoning smoke puffs
 */
@Composable
fun JiraiyaBackdropLayer(
    fallbackWallpaperAssetPath: String,
    fallbackDrawableRes: Int,
    customWallpaperUri: String?,
    effectIntensity: AnimationIntensity,
    sageModeActive: Boolean,
    sageModeEnabled: Boolean,
    toadSagesEnabled: Boolean,
    rasenganEnabled: Boolean,
    summoningEnabled: Boolean,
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

    val gamabuntaBitmap = remember(customWallpaperUri) {
        if (customWallpaperUri.isNullOrBlank()) {
            AssetPresenceChecker.loadBitmapOrNull(
                context,
                JiraiyaLegendaryToadSagePack.GAMABUNTA_LAYER_ASSET_PATH,
                maxDimensionPx = 1400
            )
        } else null
    }

    val sageCutoutBitmap = remember(customWallpaperUri) {
        if (customWallpaperUri.isNullOrBlank()) {
            AssetPresenceChecker.loadBitmapOrNull(
                context,
                JiraiyaLegendaryToadSagePack.ASSET_ROOT_CUTOUT_PATH,
                maxDimensionPx = 1100
            )
        } else null
    }

    val toadSagesBitmap = remember(customWallpaperUri) {
        if (customWallpaperUri.isNullOrBlank()) {
            AssetPresenceChecker.loadBitmapOrNull(
                context,
                JiraiyaLegendaryToadSagePack.FUKASAKU_SHIMA_ASSET_PATH,
                maxDimensionPx = 1024
            )
        } else null
    }

    val effectsActive = motionAllowed && effectIntensity != AnimationIntensity.OFF
    val showGamabunta = summoningEnabled && gamabuntaBitmap != null && customWallpaperUri.isNullOrBlank()
    val showToadSages = toadSagesEnabled && toadSagesBitmap != null && customWallpaperUri.isNullOrBlank()
    val showSageCutout = sageModeEnabled && sageCutoutBitmap != null && customWallpaperUri.isNullOrBlank()

    val sageBlend by animateFloatAsState(
        targetValue = if (sageModeActive && showSageCutout) 1f else 0f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "jiraiyaSageBlend"
    )

    val transition = if (effectsActive) rememberInfiniteTransition(label = "jiraiyaAtmosphere") else null
    val gamabuntaBreath = transition?.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gamabuntaBreath"
    )?.value ?: 0.5f

    val toadFloat = transition?.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "toadFloat"
    )?.value ?: 0f

    val smokeCycle = transition?.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "smokeCycle"
    )?.value ?: 0.25f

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
            SageMoteParticle(
                xFraction = ((idx * 37 + 11) % 94) / 100f + 0.03f,
                baseY = ((idx * 53 + 19) % 100) / 100f,
                radiusDp = 1.6f + (idx % 4) * 0.72f,
                speedFactor = 0.72f + (idx % 5) * 0.16f,
                swayDp = 8f + (idx % 4) * 5f,
                phase = idx * 0.85f,
                colorKind = idx % 4
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF120C0B))
    ) {
        // 1 & 2. Base wallpaper + Screen-blended Gamabunta summoning boss inside an offscreen compositing layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF120C0B))
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.Offscreen
                }
        ) {
            if (baseBitmap != null) {
                Image(
                    bitmap = baseBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val s = if (effectsActive) 1.0f + 0.025f * gamabuntaBreath else 1.0f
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

            if (showGamabunta && gamabuntaBitmap != null) {
                val gamabuntaAlpha = (0.20f + 0.14f * gamabuntaBreath) * if (sageModeActive) 1.25f else 1.0f
                val gamabuntaScale = 1.04f + 0.045f * gamabuntaBreath
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                        .graphicsLayer {
                            scaleX = gamabuntaScale
                            scaleY = gamabuntaScale
                            translationY = (-14f * gamabuntaBreath)
                        }
                ) {
                    val dstW = size.width.roundToInt().coerceAtLeast(1)
                    val dstH = size.height.roundToInt().coerceAtLeast(1)
                    val srcW = gamabuntaBitmap.width.toFloat().coerceAtLeast(1f)
                    val srcH = gamabuntaBitmap.height.toFloat().coerceAtLeast(1f)
                    val cropScale = maxOf(size.width / srcW, size.height / srcH)
                    val drawW = (srcW * cropScale).roundToInt().coerceAtLeast(1)
                    val drawH = (srcH * cropScale).roundToInt().coerceAtLeast(1)
                    val dx = ((dstW - drawW) / 2f).roundToInt()
                    val dy = ((dstH - drawH) / 2f).roundToInt()
                    drawImage(
                        image = gamabuntaBitmap,
                        dstOffset = IntOffset(dx, dy),
                        dstSize = IntSize(drawW, drawH),
                        alpha = gamabuntaAlpha.coerceIn(0f, 1f),
                        blendMode = BlendMode.Screen
                    )
                }
            }
        }

        // 3. Sage Mode golden-orange atmospheric pulse + foreground portrait crossfade
        if (sageBlend > 0.02f && sageCutoutBitmap != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            0.0f to Color(0xFFF59E0B).copy(alpha = 0.24f * sageBlend),
                            0.48f to Color(0xFFEA580C).copy(alpha = 0.16f * sageBlend),
                            1.0f to Color(0xFF120C0B).copy(alpha = 0.28f * sageBlend)
                        )
                    )
            )
            Image(
                bitmap = sageCutoutBitmap,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(0.84f)
                    .padding(top = 42.dp, bottom = 92.dp)
                    .graphicsLayer {
                        alpha = 0.90f * sageBlend
                        val s = 0.98f + 0.03f * sageBlend + (if (effectsActive) 0.015f * gamabuntaBreath else 0f)
                        scaleX = s
                        scaleY = s
                    }
            )
        }

        // 4. Separate elder sage toads — Fukasaku (left) & Shima (right) floating cleanly
        if (showToadSages && toadSagesBitmap != null) {
            Image(
                bitmap = toadSagesBitmap,
                contentDescription = "Fukasaku and Shima",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(0.94f)
                    .height(148.dp)
                    .padding(horizontal = 4.dp)
                    .graphicsLayer {
                        translationY = -72.dp.toPx() + (toadFloat * 5.dp.toPx())
                        alpha = if (sageModeActive) 0.96f else 0.78f
                    }
            )
        }

        // 5. Optional floating Giant Rasengan vortex near lower-right flank
        if (rasenganEnabled && customWallpaperUri.isNullOrBlank()) {
            GiantRasenganOrb(
                size = if (sageModeActive) 86.dp else 72.dp,
                motionAllowed = effectsActive,
                sageModeActive = sageModeActive,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 14.dp, top = 112.dp)
                    .graphicsLayer {
                        translationY = toadFloat * 6.dp.toPx()
                        alpha = if (sageModeActive) 0.95f else 0.76f
                    }
            )
        }

        // 6. Restrained warm ivory-orange summoning smoke wisps + golden sage natural-energy motes
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            if (summoningEnabled) {
                for (i in 0 until 4) {
                    val drift = ((smokeCycle + i * 0.25f) % 1f)
                    val cx = w * (0.14f + i * 0.24f) + sin((drift * 2f * PI).toDouble()).toFloat() * 18.dp.toPx()
                    val cy = h * (0.82f - drift * 0.28f)
                    val rad = w * (0.24f + 0.08f * i)
                    val smokeAlpha = sin(drift * PI).toFloat() * (if (sageModeActive) 0.14f else 0.09f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to Color(0xFFFAF3E0).copy(alpha = smokeAlpha),
                            0.55f to Color(0xFFEA580C).copy(alpha = smokeAlpha * 0.45f),
                            1.0f to Color.Transparent,
                            center = Offset(cx, cy),
                            radius = rad
                        ),
                        radius = rad,
                        center = Offset(cx, cy)
                    )
                }
            }

            if (particles.isNotEmpty()) {
                particles.forEach { p ->
                    val cycle = (smokeCycle * p.speedFactor + p.phase / (2f * PI.toFloat())) % 1f
                    val yPos = h * ((p.baseY - cycle + 1f) % 1f)
                    val sway = sin((cycle * 2f * PI + p.phase).toDouble()).toFloat() * p.swayDp.dp.toPx()
                    val xPos = w * p.xFraction + sway
                    val fade = sin(cycle * PI).toFloat().coerceIn(0f, 1f)
                    val col = when (p.colorKind) {
                        0 -> Color(0xFFF59E0B)
                        1 -> Color(0xFFEA580C)
                        2 -> Color(0xFFFAF3E0)
                        else -> Color(0xFFDC2626)
                    }
                    val alpha = fade * (if (sageModeActive) 0.88f else 0.60f)
                    val r = p.radiusDp.dp.toPx() * (if (sageModeActive) 1.18f else 1.0f)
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

        // 7. Subtle dark charcoal top & bottom readability scrims (leaving Jiraiya's center crystal clear)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xFF120C0B).copy(alpha = 0.82f),
                        0.26f to Color(0xFF120C0B).copy(alpha = 0.24f),
                        0.60f to Color.Transparent,
                        0.78f to Color(0xFF120C0B).copy(alpha = 0.42f),
                        1.0f to Color(0xFF120C0B).copy(alpha = 0.90f)
                    )
                )
        )
    }
}

private val JiraiyaLegendaryToadSagePack.ASSET_ROOT_CUTOUT_PATH: String
    get() = assets.heroCharacterCutoutAssetPath
