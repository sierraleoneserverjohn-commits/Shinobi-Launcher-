package com.shinobi.launcher.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shinobi.launcher.core.model.AnimationIntensity
import com.shinobi.launcher.ui.components.ChakraParticleLayer
import com.shinobi.launcher.ui.designsystem.ShinobiEmblem
import com.shinobi.launcher.ui.designsystem.ShinobiTokens
import kotlinx.coroutines.delay

/**
 * Approved lightweight cinematic splash sequence:
 * 1. Dark background
 * 2. Circular Shinobi emblem scales/fades in
 * 3. Subtle chakra particles surround the emblem
 * 4. Gentle glow blooms behind the emblem
 * 5. SHINOBI LAUNCHER wordmark & tagline fade in
 * 6. Smooth transition into Discover
 *
 * Automatically shortens when animation intensity is OFF or Battery Saver is enabled.
 */
@Composable
fun SplashScreen(
    animationIntensity: AnimationIntensity,
    allowParticles: Boolean,
    onFinished: () -> Unit
) {
    val reducedMotion = !allowParticles || animationIntensity == AnimationIntensity.OFF
    val emblemAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val emblemScale = remember { Animatable(if (reducedMotion) 1f else 0.78f) }
    val glowAlpha = remember { Animatable(if (reducedMotion) 0.25f else 0f) }
    val wordmarkAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(Unit) {
        if (reducedMotion) {
            delay(500)
            onFinished()
            return@LaunchedEffect
        }
        // Step 2: emblem entrance
        emblemAlpha.animateTo(1f, animationSpec = tween(420, easing = FastOutSlowInEasing))
        emblemScale.animateTo(1f, animationSpec = tween(380, easing = FastOutSlowInEasing))
        // Step 4: gentle glow bloom
        glowAlpha.animateTo(0.36f, animationSpec = tween(420))
        // Step 5: wordmark fade in
        wordmarkAlpha.animateTo(1f, animationSpec = tween(440))
        delay(560)
        // Step 6: transition to Discover
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to ShinobiTokens.BgObsidian,
                    0.5f to Color(0xFF101218),
                    1f to ShinobiTokens.BgObsidian
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        ChakraParticleLayer(
            intensity = if (animationIntensity == AnimationIntensity.OFF) {
                AnimationIntensity.OFF
            } else {
                AnimationIntensity.SUBTLE
            },
            enabled = allowParticles
        )

        Column(
            modifier = Modifier.safeDrawingPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.graphicsLayer {
                    alpha = emblemAlpha.value
                    scaleX = emblemScale.value
                    scaleY = emblemScale.value
                }
            ) {
                ShinobiEmblem(
                    size = 96.dp,
                    glowAlpha = glowAlpha.value
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Column(
                modifier = Modifier.graphicsLayer { alpha = wordmarkAlpha.value },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "SHINOBI LAUNCHER",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp
                    ),
                    color = ShinobiTokens.TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Your Home. Your Shinobi World.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        letterSpacing = 0.5.sp
                    ),
                    color = ShinobiTokens.MutedGold
                )
            }
        }
    }
}
