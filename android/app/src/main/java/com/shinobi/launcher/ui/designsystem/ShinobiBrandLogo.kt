package com.shinobi.launcher.ui.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shinobi.launcher.R

/**
 * Reusable circular Shinobi Launcher emblem (emblem-only mark).
 */
@Composable
fun ShinobiEmblem(
    size: Dp = 64.dp,
    glowAlpha: Float = 0.28f,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        if (glowAlpha > 0f) {
            Canvas(modifier = Modifier.size(size * 1.45f)) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ShinobiTokens.ChakraOrange.copy(alpha = glowAlpha),
                            ShinobiTokens.MutedGold.copy(alpha = glowAlpha * 0.45f),
                            Color.Transparent
                        )
                    )
                )
            }
        }
        Image(
            painter = painterResource(id = R.drawable.ic_shinobi_emblem),
            contentDescription = "Shinobi Launcher emblem",
            modifier = Modifier.size(size)
        )
    }
}

/**
 * Complete Shinobi Launcher lockup: emblem + wordmark + official tagline.
 */
@Composable
fun ShinobiFullLogo(
    emblemSize: Dp = 56.dp,
    horizontal: Boolean = false,
    showTagline: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (horizontal) {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ShinobiEmblem(size = emblemSize, glowAlpha = 0.16f)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "SHINOBI LAUNCHER",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp
                    ),
                    color = ShinobiTokens.TextPrimary
                )
                if (showTagline) {
                    Text(
                        text = "Your Home. Your Shinobi World.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ShinobiTokens.MutedGold
                    )
                }
            }
        }
    } else {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ShinobiEmblem(size = emblemSize, glowAlpha = 0.28f)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "SHINOBI LAUNCHER",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.4.sp
                ),
                color = ShinobiTokens.TextPrimary,
                textAlign = TextAlign.Center
            )
            if (showTagline) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Your Home. Your Shinobi World.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        letterSpacing = 0.4.sp
                    ),
                    color = ShinobiTokens.MutedGold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
