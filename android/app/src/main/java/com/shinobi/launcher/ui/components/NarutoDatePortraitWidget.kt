package com.shinobi.launcher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shinobi.launcher.core.data.AssetPresenceChecker
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Compact Naruto Sage Mode circular portrait + live local date pill widget.
 * Positioned between the Home search bar and Media controls without clipping
 * shortcut cards or media controls on 720x1612 portrait displays.
 *
 * Uses the genuine bundled portrait asset (`naruto_sage_portrait.webp` via active theme pack).
 */
@Composable
fun NarutoDatePortraitWidget(
    allowTransparency: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pack = LocalShinobiThemePack.current
    val palette = pack.palette

    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            val millisToNextMinute = (60 - now.second) * 1000L
            delay(millisToNextMinute.coerceIn(5_000L, 60_000L))
        }
    }

    val portraitBitmap = remember(pack.assets.heroCharacterCutoutAssetPath) {
        AssetPresenceChecker.loadBitmapOrNull(
            context,
            pack.assets.heroCharacterCutoutAssetPath,
            maxDimensionPx = 256
        )
    }

    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault())
    }
    val dateText = remember(now.toLocalDate()) {
        now.format(dateFormatter).uppercase(Locale.getDefault())
    }

    val pillShape = RoundedCornerShape(24.dp)

    Row(
        modifier = modifier
            .clip(pillShape)
            .background(Color(0xFF12151E).copy(alpha = if (allowTransparency) 0.72f else 0.92f))
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    0.0f to palette.secondaryAccent.copy(alpha = 0.56f),
                    0.55f to palette.borderHairline.copy(alpha = 0.24f),
                    1.0f to palette.primaryAccent.copy(alpha = 0.36f)
                ),
                shape = pillShape
            )
            .clickable(onClick = onClick)
            .padding(start = 5.dp, end = 14.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Circular Naruto Sage Mode portrait with golden-orange ring & subtle ambient glow
        Box(
            modifier = Modifier
                .size(34.dp)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to palette.primaryAccent.copy(alpha = 0.42f),
                            0.65f to palette.secondaryAccent.copy(alpha = 0.20f),
                            1.0f to Color.Transparent
                        ),
                        radius = size.minDimension * 0.72f,
                        center = Offset(size.width / 2f, size.height / 2f)
                    )
                }
                .clip(CircleShape)
                .background(Color(0xFF1A1614))
                .border(
                    width = 1.4.dp,
                    brush = Brush.linearGradient(
                        0.0f to Color(0xFFFFDF8A),
                        1.0f to palette.primaryAccent
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (portraitBitmap != null) {
                Image(
                    bitmap = portraitBitmap,
                    contentDescription = "${pack.characterName} Sage Mode portrait",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    painter = painterResource(id = pack.assets.brandEmblemDrawable),
                    contentDescription = null,
                    tint = palette.secondaryAccent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Text(
                text = dateText,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = palette.textPrimary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = pack.transformationName,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
                    lineHeight = 11.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = palette.secondaryAccent.copy(alpha = 0.88f),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
