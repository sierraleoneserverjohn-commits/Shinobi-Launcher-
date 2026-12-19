package com.shinobi.launcher.ui.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shinobi.launcher.core.model.AnimationIntensity
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.ui.components.ChakraParticleLayer
import kotlinx.coroutines.delay

/**
 * First-launch onboarding Screen 1:
 * Dark cinematic entrance with subtle chakra particles, crisp branding, and
 * zero unnecessary background overhead.
 */
@Composable
fun OnboardingScreen1(
    animationIntensity: AnimationIntensity,
    allowParticles: Boolean,
    onContinue: () -> Unit
) {
    val pack = LocalShinobiThemePack.current
    val palette = pack.palette
    var revealed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(120)
        revealed = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0.0f to palette.backgroundDeep,
                    0.5f to palette.backgroundMid,
                    1.0f to palette.backgroundDeep
                )
            )
    ) {
        // Subtle warm atmospheric halo behind emblem.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            palette.primaryAccent.copy(alpha = 0.16f),
                            palette.secondaryAccent.copy(alpha = 0.06f),
                            palette.backgroundDeep.copy(alpha = 0f)
                        ),
                        radius = 850f
                    )
                )
        )

        ChakraParticleLayer(
            intensity = animationIntensity,
            enabled = allowParticles
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            AnimatedVisibility(
                visible = revealed,
                enter = fadeIn(tween(pack.motionSpec.onboardingFadeMillis)) +
                    slideInVertically(tween(pack.motionSpec.onboardingFadeMillis)) { it / 6 }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Icon(
                        painter = painterResource(id = pack.assets.brandEmblemDrawable),
                        contentDescription = "Shinobi Launcher emblem",
                        tint = palette.secondaryAccent,
                        modifier = Modifier.size(68.dp)
                    )

                    Text(
                        text = "Shinobi Launcher",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.textPrimary,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Transform your Android home screen into a focused, " +
                            "character-driven experience powered by modular Shinobi Theme Packs.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Version 1 · Naruto Sage Mode Edition",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.primaryAccent,
                        textAlign = TextAlign.Center
                    )
                }
            }

            AnimatedVisibility(
                visible = revealed,
                enter = fadeIn(tween(durationMillis = 680, delayMillis = 220))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onContinue,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.primaryAccent,
                            contentColor = palette.textPrimary
                        )
                    ) {
                        Text(
                            text = "Explore Theme Packs",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Text(
                        text = "Native Android launcher · No account required",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textMuted
                    )
                }
            }
        }
    }
}
