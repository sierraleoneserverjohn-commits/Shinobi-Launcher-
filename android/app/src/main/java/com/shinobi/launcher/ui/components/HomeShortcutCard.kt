package com.shinobi.launcher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shinobi.launcher.core.data.AssetPresenceChecker
import com.shinobi.launcher.core.model.HomeCardSlotConfig
import com.shinobi.launcher.core.model.HomeCardSlotId
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack

/**
 * Permanent Naruto Sage Mode shortcut card.
 *
 * The card artwork is locked permanently to [config.slotId]:
 *  - [HomeCardSlotId.RASENGAN]: Animated rotating orange/gold/white glowing Rasengan orb.
 *  - [HomeCardSlotId.GALLERY]: Naruto Sage Mode framed gallery scene with subtle chakra glint.
 *  - [HomeCardSlotId.MUSIC]: Naruto Sage Mode audio-wave chakra emblem card.
 *  - [HomeCardSlotId.CUSTOMIZE]: Naruto Sage Mode senjutsu customization scroll-forge emblem card.
 *
 * Reassigning a card to ANY installed app only changes the displayed title and launch action —
 * never replacing the permanent card artwork with a generic launcher icon.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PermanentHomeShortcutCard(
    config: HomeCardSlotConfig,
    subtitle: String,
    animateArtwork: Boolean,
    allowTransparency: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShinobiThemePack.current.palette
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "home_card_press"
    )

    val cardShape = RoundedCornerShape(18.dp)
    val bgAlpha = if (allowTransparency) 0.78f else 0.94f

    val borderBrush = when (config.slotId) {
        HomeCardSlotId.RASENGAN -> Brush.linearGradient(
            0.0f to Color(0xFFFFD87D).copy(alpha = 0.66f),
            0.55f to palette.primaryAccent.copy(alpha = 0.44f),
            1.0f to Color(0xFFFF9838).copy(alpha = 0.56f)
        )
        HomeCardSlotId.GALLERY -> Brush.linearGradient(
            0.0f to palette.secondaryAccent.copy(alpha = 0.44f),
            1.0f to palette.primaryAccent.copy(alpha = 0.28f)
        )
        HomeCardSlotId.MUSIC -> Brush.linearGradient(
            0.0f to palette.primaryAccent.copy(alpha = 0.48f),
            1.0f to palette.secondaryAccent.copy(alpha = 0.30f)
        )
        HomeCardSlotId.CUSTOMIZE -> Brush.linearGradient(
            0.0f to palette.sageAccent.copy(alpha = 0.54f),
            0.55f to palette.secondaryAccent.copy(alpha = 0.36f),
            1.0f to palette.primaryAccent.copy(alpha = 0.34f)
        )
    }

    Box(
        modifier = modifier
            .height(66.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    0.0f to Color(0xFF1A1D27).copy(alpha = bgAlpha),
                    1.0f to Color(0xFF0E1017).copy(alpha = (bgAlpha + 0.10f).coerceAtMost(0.96f))
                )
            )
            .border(width = 1.dp, brush = borderBrush, shape = cardShape)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        // Subtle ambient corner glow behind each permanent artwork medallion
        Canvas(modifier = Modifier.matchParentSize()) {
            val glowColor = when (config.slotId) {
                HomeCardSlotId.RASENGAN -> Color(0xFFFF9429).copy(alpha = 0.24f)
                HomeCardSlotId.GALLERY -> palette.secondaryAccent.copy(alpha = 0.16f)
                HomeCardSlotId.MUSIC -> palette.primaryAccent.copy(alpha = 0.18f)
                HomeCardSlotId.CUSTOMIZE -> palette.sageAccent.copy(alpha = 0.18f)
            }
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to glowColor,
                    1.0f to Color.Transparent,
                    center = Offset(size.width * 0.20f, size.height * 0.50f),
                    radius = size.height * 0.95f
                ),
                center = Offset(size.width * 0.20f, size.height * 0.50f),
                radius = size.height * 0.95f
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PermanentCardArtwork(
                slotId = config.slotId,
                animate = animateArtwork,
                modifier = Modifier.size(46.dp)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = config.displayTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 13.5.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        lineHeight = 13.sp
                    ),
                    color = if (config.slotId == HomeCardSlotId.RASENGAN) {
                        palette.secondaryAccent.copy(alpha = 0.88f)
                    } else {
                        palette.textMuted
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PermanentCardArtwork(
    slotId: HomeCardSlotId,
    animate: Boolean,
    modifier: Modifier = Modifier
) {
    when (slotId) {
        HomeCardSlotId.RASENGAN -> RasenganCardArtwork(animate = animate, modifier = modifier)
        HomeCardSlotId.GALLERY -> GalleryCardArtwork(modifier = modifier)
        HomeCardSlotId.MUSIC -> MusicCardArtwork(animate = animate, modifier = modifier)
        HomeCardSlotId.CUSTOMIZE -> CustomizeCardArtwork(modifier = modifier)
    }
}

/**
 * Card 1: Permanent animated orange, gold, and white-hot Rasengan artwork.
 */
@Composable
private fun RasenganCardArtwork(
    animate: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalShinobiThemePack.current.palette
    val rotation = if (animate) {
        val transition = rememberInfiniteTransition(label = "card_rasengan_spin")
        val angle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5_200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "card_rasengan_angle"
        )
        angle
    } else {
        22f
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val r = size.minDimension / 2f

            // Outer fiery gold halo
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color(0xFFFFD87D).copy(alpha = 0.44f),
                    0.55f to palette.primaryAccent.copy(alpha = 0.30f),
                    1.0f to Color.Transparent
                ),
                radius = r,
                center = center
            )
            // Obsidian recess behind the orb
            drawCircle(
                color = Color(0xFF141110),
                radius = r * 0.84f,
                center = center
            )
            // Bright Rasengan core sphere (orange, gold, subtle white center)
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color(0xFFFFFDF7),
                    0.26f to Color(0xFFFFDF8A),
                    0.56f to Color(0xFFF5821F).copy(alpha = 0.90f),
                    0.84f to Color(0xFFD95814).copy(alpha = 0.42f),
                    1.0f to Color.Transparent
                ),
                radius = r * 0.72f,
                center = center
            )

            // Outer chakra swirl ribbons
            val outer = Size(r * 1.32f, r * 1.32f)
            val outerTL = Offset(center.x - outer.width / 2f, center.y - outer.height / 2f)
            rotate(degrees = rotation, pivot = center) {
                drawArc(
                    color = Color(0xFFFFE59E).copy(alpha = 0.92f),
                    startAngle = 10f,
                    sweepAngle = 115f,
                    useCenter = false,
                    topLeft = outerTL,
                    size = outer,
                    style = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = Color(0xFFFF7A24).copy(alpha = 0.88f),
                    startAngle = 165f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = outerTL,
                    size = outer,
                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Counter-rotating inner vortex arcs
            val inner = Size(r * 0.84f, r * 0.84f)
            val innerTL = Offset(center.x - inner.width / 2f, center.y - inner.height / 2f)
            rotate(degrees = -rotation * 1.5f, pivot = center) {
                drawArc(
                    color = Color.White.copy(alpha = 0.92f),
                    startAngle = 35f,
                    sweepAngle = 122f,
                    useCenter = false,
                    topLeft = innerTL,
                    size = inner,
                    style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = Color(0xFFFFC14D).copy(alpha = 0.90f),
                    startAngle = 215f,
                    sweepAngle = 112f,
                    useCenter = false,
                    topLeft = innerTL,
                    size = inner,
                    style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            drawCircle(
                color = Color(0xFFFFFFFF),
                radius = r * 0.16f,
                center = center
            )
        }
    }
}

/**
 * Card 2: Permanent Naruto Sage Mode Gallery artwork (uses bundled theme hero artwork inside
 * a dimensional obsidian-and-gold frame with subtle lens motif — never a generic Gallery icon).
 */
@Composable
private fun GalleryCardArtwork(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val pack = LocalShinobiThemePack.current
    val palette = pack.palette
    val heroBitmap = remember(pack.assets.themePreviewHeroAssetPath) {
        AssetPresenceChecker.loadBitmapOrNull(
            context,
            pack.assets.themePreviewHeroAssetPath,
            maxDimensionPx = 256
        )
    }
    val shape = RoundedCornerShape(13.dp)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(Color(0xFF14161F))
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    0.0f to palette.secondaryAccent.copy(alpha = 0.78f),
                    1.0f to palette.primaryAccent.copy(alpha = 0.54f)
                ),
                shape = shape
            )
    ) {
        if (heroBitmap != null) {
            Image(
                bitmap = heroBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        // Subtle warm vignette + golden gallery frame corner strokes
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.6f to Color(0xFF0A0B10).copy(alpha = 0.18f),
                        1.0f to Color(0xFF0A0B10).copy(alpha = 0.62f)
                    )
                )
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val m = 5.dp.toPx()
            val len = 8.dp.toPx()
            val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
            val gold = Color(0xFFFFD87D).copy(alpha = 0.90f)
            // Top-left & bottom-right Sage viewfinder brackets
            drawLine(gold, Offset(m, m), Offset(m + len, m), strokeWidth = stroke.width, cap = StrokeCap.Round)
            drawLine(gold, Offset(m, m), Offset(m, m + len), strokeWidth = stroke.width, cap = StrokeCap.Round)
            drawLine(gold, Offset(size.width - m, size.height - m), Offset(size.width - m - len, size.height - m), strokeWidth = stroke.width, cap = StrokeCap.Round)
            drawLine(gold, Offset(size.width - m, size.height - m), Offset(size.width - m, size.height - m - len), strokeWidth = stroke.width, cap = StrokeCap.Round)
        }
    }
}

/**
 * Card 3: Permanent Naruto Sage Mode Music artwork (obsidian chakra badge with warm banner
 * undertone and luminous golden-orange waveform crests).
 */
@Composable
private fun MusicCardArtwork(
    animate: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pack = LocalShinobiThemePack.current
    val palette = pack.palette
    val bannerBitmap = remember(pack.assets.themePreviewWallpaperAssetPath) {
        AssetPresenceChecker.loadBitmapOrNull(
            context,
            pack.assets.themePreviewWallpaperAssetPath,
            maxDimensionPx = 256
        )
    }
    val wavePhase = if (animate) {
        val transition = rememberInfiniteTransition(label = "card_music_wave")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1_800, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "card_music_phase"
        )
        p
    } else {
        0.5f
    }

    val shape = RoundedCornerShape(13.dp)
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(Color(0xFF141118))
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    0.0f to palette.primaryAccent.copy(alpha = 0.78f),
                    1.0f to palette.secondaryAccent.copy(alpha = 0.56f)
                ),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (bannerBitmap != null) {
            Image(
                bitmap = bannerBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = 0.36f }
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        0.0f to palette.primaryAccent.copy(alpha = 0.32f),
                        1.0f to Color(0xFF0A0A0F).copy(alpha = 0.80f)
                    )
                )
        )
        Canvas(modifier = Modifier.fillMaxSize().padding(9.dp)) {
            val w = size.width
            val h = size.height
            val barWidth = w * 0.13f
            val heights = listOf(
                0.38f + wavePhase * 0.24f,
                0.82f - wavePhase * 0.20f,
                0.56f + wavePhase * 0.32f,
                0.76f - wavePhase * 0.28f,
                0.34f + wavePhase * 0.22f
            )
            val gap = (w - barWidth * heights.size) / (heights.size - 1)
            heights.forEachIndexed { idx, frac ->
                val barH = (h * frac).coerceIn(h * 0.22f, h * 0.94f)
                val x = idx * (barWidth + gap)
                val y = (h - barH) / 2f
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0.0f to Color(0xFFFFE59E),
                        0.5f to Color(0xFFFFB240),
                        1.0f to palette.primaryAccent
                    ),
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barH),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                )
            }
        }
    }
}

/**
 * Card 4: Permanent Naruto Sage Mode Customize artwork (obsidian forge badge with golden-sage
 * diamond crest and precision senjutsu lines).
 */
@Composable
private fun CustomizeCardArtwork(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val pack = LocalShinobiThemePack.current
    val palette = pack.palette
    val portraitBitmap = remember(pack.assets.heroCharacterCutoutAssetPath) {
        AssetPresenceChecker.loadBitmapOrNull(
            context,
            pack.assets.heroCharacterCutoutAssetPath,
            maxDimensionPx = 256
        )
    }
    val shape = RoundedCornerShape(13.dp)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(Color(0xFF101514))
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    0.0f to palette.sageAccent.copy(alpha = 0.80f),
                    0.5f to palette.secondaryAccent.copy(alpha = 0.60f),
                    1.0f to palette.primaryAccent.copy(alpha = 0.56f)
                ),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (portraitBitmap != null) {
            Image(
                bitmap = portraitBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = 0.28f }
            )
        }
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = size.minDimension / 2f

            // Outer rotated senjutsu seal diamond
            val outer = Path().apply {
                moveTo(cx, cy - r * 0.92f)
                lineTo(cx + r * 0.92f, cy)
                lineTo(cx, cy + r * 0.92f)
                lineTo(cx - r * 0.92f, cy)
                close()
            }
            drawPath(
                path = outer,
                brush = Brush.linearGradient(
                    0.0f to Color(0xFFFFD87D),
                    0.5f to palette.sageAccent,
                    1.0f to palette.primaryAccent
                ),
                style = Stroke(width = 1.8.dp.toPx(), join = StrokeJoin.Round)
            )
            // Inner golden ring + sage pupil bar
            drawCircle(
                color = Color(0xFFFFD87D),
                radius = r * 0.42f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawRoundRect(
                color = palette.primaryAccent,
                topLeft = Offset(cx - r * 0.26f, cy - r * 0.08f),
                size = Size(r * 0.52f, r * 0.16f),
                cornerRadius = CornerRadius(r * 0.08f, r * 0.08f)
            )
        }
    }
}
