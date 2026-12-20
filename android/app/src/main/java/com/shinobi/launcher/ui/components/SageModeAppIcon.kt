package com.shinobi.launcher.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack

/**
 * Dimensional Premium Cinematic Naruto Sage Mode application icon renderer.
 *
 * Layered construction (obsidian black + chakra orange + golden yellow + subtle sage green):
 *  1. Soft ambient ground shadow & subtle warm lower undertone
 *  2. Sculpted multi-stop obsidian rounded-square base with radial ambient depth
 *  3. Real installed Android app glyph (isolated AdaptiveIconDrawable foreground floating
 *     directly inside the obsidian glass at balanced weight, OR full legacy icon fitted
 *     flush to the inner bevel lens — never squeezed, stretched, or boxed like a sticker)
 *  4. Subtle inner glass vignette + upper specular rim highlight
 *  5. Machined metallic gold/sage/chakra-orange rim with delicate corner precision accents
 */
@Composable
fun SageModeAppIcon(
    icon: ImageBitmap?,
    label: String,
    size: Dp,
    modifier: Modifier = Modifier,
    isIsolatedGlyph: Boolean = false,
    elevatedFrame: Boolean = true,
    @DrawableRes fallbackEmblemRes: Int? = null,
    fallbackTint: Color? = null
) {
    val palette = LocalShinobiThemePack.current.palette
    val cornerRadius = (size * 0.27f).coerceIn(11.dp, 19.dp)
    val outerShape = RoundedCornerShape(cornerRadius)
    val innerCorner = (cornerRadius - 2.5.dp).coerceAtLeast(8.dp)
    val innerShape = RoundedCornerShape(innerCorner)
    val glyphPadding = (size * 0.14f).coerceIn(5.dp, 9.dp)

    Box(
        modifier = modifier
            .size(size)
            .aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        // Layers 1 & 2: Dimensional obsidian base, ambient sage/chakra core depth, and soft undertone
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cr = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
            val inset = 1.dp.toPx()

            // Subtle lower ground depth glow
            drawRoundRect(
                brush = Brush.radialGradient(
                    0.0f to palette.primaryAccent.copy(alpha = if (elevatedFrame) 0.24f else 0.12f),
                    1.0f to Color.Transparent,
                    center = Offset(w * 0.5f, h * 0.92f),
                    radius = w * 0.55f
                ),
                topLeft = Offset(0f, 0f),
                size = Size(w, h),
                cornerRadius = cr
            )

            // Sculpted obsidian body
            drawRoundRect(
                brush = Brush.verticalGradient(
                    0.0f to Color(0xFF282C3A),
                    0.38f to Color(0xFF151822),
                    0.82f to Color(0xFF0C0E14),
                    1.0f to Color(0xFF08090D)
                ),
                topLeft = Offset(inset, inset),
                size = Size(w - inset * 2f, h - inset * 2f),
                cornerRadius = CornerRadius(
                    (cornerRadius.toPx() - inset).coerceAtLeast(4f),
                    (cornerRadius.toPx() - inset).coerceAtLeast(4f)
                )
            )

            // Subtle Mount Myoboku sage-green bottom-left atmospheric glow
            drawRoundRect(
                brush = Brush.radialGradient(
                    0.0f to palette.sageAccent.copy(alpha = 0.20f),
                    1.0f to Color.Transparent,
                    center = Offset(w * 0.18f, h * 0.86f),
                    radius = w * 0.62f
                ),
                topLeft = Offset(inset, inset),
                size = Size(w - inset * 2f, h - inset * 2f),
                cornerRadius = cr
            )

            // Warm golden-orange upper-right senjutsu core illumination behind glyph
            if (isIsolatedGlyph || icon == null) {
                drawRoundRect(
                    brush = Brush.radialGradient(
                        0.0f to palette.secondaryAccent.copy(alpha = 0.16f),
                        0.55f to palette.primaryAccent.copy(alpha = 0.08f),
                        1.0f to Color.Transparent,
                        center = Offset(w * 0.58f, h * 0.36f),
                        radius = w * 0.62f
                    ),
                    topLeft = Offset(inset, inset),
                    size = Size(w - inset * 2f, h - inset * 2f),
                    cornerRadius = cr
                )
            }
        }

        // Layer 3: Recognizable real Android application glyph / icon
        if (icon != null) {
            if (isIsolatedGlyph) {
                // Soft dark contact shadow directly under isolated glyph for tactile depth
                Image(
                    bitmap = icon,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    alpha = 0.42f,
                    colorFilter = ColorFilter.tint(Color.Black, BlendMode.SrcIn),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(glyphPadding)
                        .graphicsLayer {
                            translationY = 1.8.dp.toPx()
                            scaleX = 1.02f
                            scaleY = 1.02f
                        }
                )
                // Primary full-color recognizable app glyph
                Image(
                    bitmap = icon,
                    contentDescription = label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(glyphPadding)
                )
            } else {
                // Full/legacy icon fitted flush inside the concentric inner bevel lens (no sticker gap)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(2.5.dp)
                        .clip(innerShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = icon,
                        contentDescription = label,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        } else if (fallbackEmblemRes != null) {
            Icon(
                painter = painterResource(id = fallbackEmblemRes),
                contentDescription = label,
                tint = fallbackTint ?: palette.secondaryAccent,
                modifier = Modifier.size(size * 0.48f)
            )
        } else {
            Text(
                text = label.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = palette.secondaryAccent
            )
        }

        // Layers 4 & 5: Subtle glass lens sheen, machined gold/sage/orange rim & corner precision ticks
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(outerShape)
        ) {
            val w = this.size.width
            val h = this.size.height
            val strokeW = 1.15.dp.toPx()
            val inset = strokeW / 2f
            val r = (cornerRadius.toPx() - inset).coerceAtLeast(4f)
            val cr = CornerRadius(r, r)

            // Gentle dark-edge integration vignette for legacy opaque icons
            if (icon != null && !isIsolatedGlyph) {
                drawRoundRect(
                    brush = Brush.radialGradient(
                        0.58f to Color.Transparent,
                        1.0f to Color(0xFF06070A).copy(alpha = 0.40f),
                        center = Offset(w / 2f, h / 2f),
                        radius = w * 0.72f
                    ),
                    topLeft = Offset.Zero,
                    size = Size(w, h),
                    cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
                )
            }

            // Delicate top glass specular highlight
            drawRoundRect(
                brush = Brush.verticalGradient(
                    0.0f to Color.White.copy(alpha = 0.14f),
                    0.26f to Color.White.copy(alpha = 0.03f),
                    0.45f to Color.Transparent
                ),
                topLeft = Offset(inset, inset),
                size = Size(w - strokeW, h - strokeW),
                cornerRadius = cr
            )

            // Subtle inner dark recessed bevel hairline
            val innerInset = 2.6.dp.toPx()
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.45f),
                topLeft = Offset(innerInset, innerInset),
                size = Size(w - innerInset * 2f, h - innerInset * 2f),
                cornerRadius = CornerRadius(
                    (cornerRadius.toPx() - innerInset).coerceAtLeast(3f),
                    (cornerRadius.toPx() - innerInset).coerceAtLeast(3f)
                ),
                style = Stroke(width = 0.7.dp.toPx())
            )

            // Signature machined metallic rim: golden highlight -> sage mid -> chakra orange edge
            drawRoundRect(
                brush = Brush.linearGradient(
                    0.0f to palette.secondaryAccent.copy(alpha = if (elevatedFrame) 0.78f else 0.56f),
                    0.46f to palette.sageAccent.copy(alpha = 0.36f),
                    1.0f to palette.primaryAccent.copy(alpha = if (elevatedFrame) 0.74f else 0.52f),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                ),
                topLeft = Offset(inset, inset),
                size = Size(w - strokeW, h - strokeW),
                cornerRadius = cr,
                style = Stroke(width = strokeW)
            )

            // Ultra-subtle golden top-left & chakra-orange bottom-right precision accent ticks
            val tickInset = 1.6.dp.toPx()
            val tickLen = (w * 0.16f).coerceIn(6f, 14f)
            drawLine(
                color = Color(0xFFFFDF94).copy(alpha = 0.65f),
                start = Offset(r * 0.85f, tickInset),
                end = Offset(r * 0.85f + tickLen, tickInset),
                strokeWidth = 1.3.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = palette.primaryAccent.copy(alpha = 0.72f),
                start = Offset(w - r * 0.85f - tickLen, h - tickInset),
                end = Offset(w - r * 0.85f, h - tickInset),
                strokeWidth = 1.3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}
