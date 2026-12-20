package com.shinobi.launcher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.core.data.AssetPresenceChecker
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack

/**
 * Loads a genuine licensed character/wallpaper asset from Android assets/.
 * If the asset file has not been supplied yet, displays an explicit, tastefully
 * styled placeholder frame with the exact expected file path — never pretending
 * generic or unrelated artwork is Naruto.
 */
@Composable
fun ThemeWallpaperLayer(
    assetPath: String,
    fallbackDrawableRes: Int,
    modifier: Modifier = Modifier,
    customWallpaperUri: String? = null,
    showScrim: Boolean = true
) {
    val context = LocalContext.current
    val pack = LocalShinobiThemePack.current
    val bitmap = remember(assetPath, customWallpaperUri) {
        if (!customWallpaperUri.isNullOrBlank()) {
            AssetPresenceChecker.loadBitmapFromUriOrNull(context, customWallpaperUri, maxDimensionPx = 1920)
                ?: AssetPresenceChecker.loadBitmapOrNull(context, assetPath, maxDimensionPx = 1920)
        } else {
            AssetPresenceChecker.loadBitmapOrNull(context, assetPath, maxDimensionPx = 1920)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "${pack.characterName} ${pack.transformationName} wallpaper",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Image(
                painter = painterResource(id = fallbackDrawableRes),
                contentDescription = "Atmospheric placeholder backdrop awaiting licensed Sage Mode wallpaper",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (showScrim) {
            // Measured readability scrim so widgets and clock maintain strong contrast while keeping Sage Mode art prominent.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to pack.palette.backgroundDeep.copy(alpha = 0.56f),
                            0.28f to pack.palette.backgroundDeep.copy(alpha = 0.14f),
                            0.58f to pack.palette.backgroundDeep.copy(alpha = 0.30f),
                            1.0f to pack.palette.backgroundDeep.copy(alpha = 0.86f)
                        )
                    )
            )
        }
    }
}

@Composable
fun ThemeArtworkSlot(
    assetPath: String,
    slotTitle: String,
    dimensionsHint: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    showMissingLabel: Boolean = true
) {
    val context = LocalContext.current
    val pack = LocalShinobiThemePack.current
    val bitmap = remember(assetPath) {
        AssetPresenceChecker.loadBitmapOrNull(context, assetPath, maxDimensionPx = 1024)
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(18.dp),
            color = pack.palette.surfaceGlass.copy(alpha = 0.48f),
            border = BorderStroke(1.dp, pack.palette.borderHairline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(id = pack.assets.brandEmblemDrawable),
                    contentDescription = null,
                    tint = pack.palette.secondaryAccent.copy(alpha = 0.82f),
                    modifier = Modifier.size(34.dp)
                )
                if (showMissingLabel) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = slotTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = pack.palette.textPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Asset slot · $dimensionsHint",
                        style = MaterialTheme.typography.labelSmall,
                        color = pack.palette.textMuted,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = assetPath,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFB39B76),
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
