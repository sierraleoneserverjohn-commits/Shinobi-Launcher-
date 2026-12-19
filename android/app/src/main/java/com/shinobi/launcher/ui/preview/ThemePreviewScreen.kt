package com.shinobi.launcher.ui.preview

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.core.model.DeviceStatus
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.theme.ShinobiThemePack
import com.shinobi.launcher.ui.components.ChakraParticleLayer
import com.shinobi.launcher.ui.components.GlassSurface
import com.shinobi.launcher.ui.components.SageClockWidget
import com.shinobi.launcher.ui.components.ThemeArtworkSlot
import com.shinobi.launcher.ui.components.ThemeWallpaperLayer
import com.shinobi.launcher.ui.components.TopStatusWidgetBar

/**
 * Full-screen interactive preview of a ShinobiThemePack before applying it.
 */
@Composable
fun ThemePreviewScreen(
    pack: ShinobiThemePack,
    settings: LauncherSettings,
    deviceStatus: DeviceStatus,
    onBack: () -> Unit,
    onApply: () -> Unit
) {
    val palette = pack.palette

    Box(modifier = Modifier.fillMaxSize()) {
        ThemeWallpaperLayer(
            assetPath = pack.assets.homeWallpaperAssetPath,
            fallbackDrawableRes = pack.assets.fallbackWallpaperDrawable
        )

        ChakraParticleLayer(
            intensity = settings.animationIntensity,
            enabled = settings.performanceMode.allowAmbientParticles
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "Preview · ${pack.characterName} — ${pack.transformationName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.secondaryAccent
                )
                TopStatusWidgetBar(
                    settings = settings,
                    deviceStatus = deviceStatus
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                SageClockWidget(settings = settings)

                ThemeArtworkSlot(
                    assetPath = pack.assets.heroCharacterCutoutAssetPath,
                    slotTitle = "Character Centerpiece Cutout",
                    dimensionsHint = "900 × 900 px · Transparent PNG",
                    contentDescription = "Character centerpiece preview",
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .height(210.dp)
                )
            }

            GlassSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                elevated = true
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = pack.tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onBack,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, palette.borderHairline)
                        ) {
                            Text(text = "Back", color = palette.textPrimary)
                        }
                        Button(
                            onClick = onApply,
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.primaryAccent,
                                contentColor = palette.textPrimary
                            )
                        ) {
                            Text(text = "Apply Theme")
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(1.dp))
    }
}
