package com.shinobi.launcher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack

/**
 * Unified Premium Sage Mode application icon treatment.
 *
 * Always renders the real installed Android application icon as the identity source
 * (TikTok, YouTube, Instagram, WhatsApp, Chrome, Play Store, etc.) inside a consistent
 * obsidian dark rounded-square frame accented with a refined golden-orange hairline rim.
 * Never stretches, crops, distorts, or replaces real application icons.
 */
@Composable
fun SageModeAppIcon(
    icon: ImageBitmap?,
    label: String,
    size: Dp,
    modifier: Modifier = Modifier,
    elevatedFrame: Boolean = true
) {
    val palette = LocalShinobiThemePack.current.palette
    val cornerRadius = (size * 0.27f).coerceIn(10.dp, 18.dp)
    val shape = RoundedCornerShape(cornerRadius)
    val iconPadding = (size * 0.11f).coerceIn(4.dp, 7.dp)

    val frameBackground = Brush.verticalGradient(
        0.0f to Color(0xFF1D202A).copy(alpha = if (elevatedFrame) 0.94f else 0.84f),
        0.55f to palette.surfaceGlass.copy(alpha = 0.92f),
        1.0f to Color(0xFF0C0E13).copy(alpha = 0.96f)
    )
    val rimBorder = Brush.linearGradient(
        0.0f to palette.secondaryAccent.copy(alpha = 0.48f),
        0.45f to palette.sageAccent.copy(alpha = 0.26f),
        1.0f to palette.primaryAccent.copy(alpha = 0.42f)
    )
    val innerSheen = Brush.verticalGradient(
        0.0f to Color.White.copy(alpha = 0.08f),
        0.38f to Color.Transparent,
        1.0f to palette.secondaryAccent.copy(alpha = 0.04f)
    )

    Box(
        modifier = modifier
            .size(size)
            .aspectRatio(1f)
            .clip(shape)
            .background(frameBackground)
            .border(width = 1.dp, brush = rimBorder, shape = shape),
        contentAlignment = Alignment.Center
    ) {
        // Subtle dark-glass lens highlight
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(innerSheen)
        )

        if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = label,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(iconPadding)
            )
        } else {
            Text(
                text = label.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = palette.secondaryAccent
            )
        }
    }
}
