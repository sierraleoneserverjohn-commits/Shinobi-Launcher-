package com.shinobi.launcher.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.ui.components.GlassSurface

/**
 * Guides the user through Android's native ROLE_HOME default launcher request.
 * Never claims the launcher is default unless [isDefaultHome] is truly reported by Android.
 */
@Composable
fun DefaultHomePromptScreen(
    isDefaultHome: Boolean,
    onRequestDefaultHome: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onContinueToHome: () -> Unit
) {
    val pack = LocalShinobiThemePack.current
    val palette = pack.palette

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.backgroundDeep)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Icon(
                painter = painterResource(id = pack.assets.brandEmblemDrawable),
                contentDescription = null,
                tint = palette.secondaryAccent,
                modifier = Modifier.size(56.dp)
            )

            Text(
                text = if (isDefaultHome) "Default Home Active" else "Set as Default Home Screen",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.textPrimary,
                textAlign = TextAlign.Center
            )

            Text(
                text = if (isDefaultHome) {
                    "Shinobi Launcher is configured as your Android HOME app. Pressing the home button " +
                        "or swiping up from the bottom will now return here."
                } else {
                    "Allow Android to set Shinobi Launcher as your default Home app so pressing Home " +
                        "opens your Shinobi Launcher workspace."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textSecondary,
                textAlign = TextAlign.Center
            )

            GlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Tip for TECNO Spark 20 (HiOS)",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.secondaryAccent
                    )
                    Text(
                        text = "If Android does not show the quick dialog, tap \"Open System Home Settings\" " +
                            "and select Shinobi Launcher under Default Home App.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!isDefaultHome) {
                Button(
                    onClick = onRequestDefaultHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primaryAccent,
                        contentColor = palette.textPrimary
                    )
                ) {
                    Text(text = "Set as Default Launcher")
                }

                OutlinedButton(
                    onClick = onOpenHomeSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(15.dp),
                    border = BorderStroke(1.dp, palette.borderHairline)
                ) {
                    Text(text = "Open System Home Settings", color = palette.textPrimary)
                }
            }

            Button(
                onClick = onContinueToHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDefaultHome) palette.primaryAccent else palette.surfaceGlassElevated,
                    contentColor = palette.textPrimary
                )
            ) {
                Text(text = if (isDefaultHome) "Enter Home Screen" else "Continue for Now")
            }
        }
    }
}
