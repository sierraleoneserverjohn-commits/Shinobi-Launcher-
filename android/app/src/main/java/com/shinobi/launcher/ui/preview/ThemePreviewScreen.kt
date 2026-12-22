package com.shinobi.launcher.ui.preview

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.core.model.DeviceStatus
import com.shinobi.launcher.core.model.HomeCardSlotConfig
import com.shinobi.launcher.core.model.HomeCardSlotId
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.theme.HomeLayoutVariant
import com.shinobi.launcher.theme.ShinobiThemePack
import com.shinobi.launcher.theme.compose.ShinobiComposeTheme
import com.shinobi.launcher.ui.home.ShinobiHomeContent
import com.shinobi.launcher.ui.itachi.ItachiHomeContent
import com.shinobi.launcher.ui.jiraiya.JiraiyaHomeContent
import com.shinobi.launcher.ui.kakashi.KakashiHomeContent
import com.shinobi.launcher.ui.kurama.KuramaHomeContent
import com.shinobi.launcher.ui.minato.MinatoHomeContent
import com.shinobi.launcher.ui.sasuke.SasukeHomeContent
import kotlinx.coroutines.launch

/**
 * Full-screen interactive Theme Preview backed directly by [ShinobiHomeContent].
 *
 * Shows the exact real launcher layout — wallpaper, Date & Chakra Reserve, large clock,
 * search bar, Naruto portrait/date widget, media controls, 4 permanent shortcut cards,
 * page indicator, and dock — with safe demo labels so previewing never launches real apps
 * or requires switching the default Android HOME launcher first.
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
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val previewSettings = remember(settings) {
        settings.copy(
            homeCardSlots = listOf(
                HomeCardSlotConfig(HomeCardSlotId.RASENGAN, assignedLabel = "Rasengan"),
                HomeCardSlotConfig(HomeCardSlotId.GALLERY, assignedLabel = "Gallery"),
                HomeCardSlotConfig(HomeCardSlotId.MUSIC, assignedLabel = "Music"),
                HomeCardSlotConfig(HomeCardSlotId.CUSTOMIZE, assignedLabel = "Customize")
            )
        )
    }

    ShinobiComposeTheme(themePack = pack) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Exact live home-screen composable in safe interactive preview mode
            if (pack.layoutVariant == HomeLayoutVariant.KURAMA_ORBIT) {
                KuramaHomeContent(
                    settings = previewSettings,
                    deviceStatus = deviceStatus,
                    shortcuts = emptyList(),
                    installedApps = emptyList(),
                    isPreview = true,
                    isMiniPreview = false,
                    onPreviewInteraction = { message ->
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(message)
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 66.dp)
                )
            } else if (pack.layoutVariant == HomeLayoutVariant.ITACHI_MANGEKYO) {
                ItachiHomeContent(
                    settings = previewSettings,
                    deviceStatus = deviceStatus,
                    shortcuts = emptyList(),
                    installedApps = emptyList(),
                    isPreview = true,
                    isMiniPreview = false,
                    onPreviewInteraction = { message ->
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(message)
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 66.dp)
                )
            } else if (pack.layoutVariant == HomeLayoutVariant.MINATO_FLASH) {
                MinatoHomeContent(
                    settings = previewSettings,
                    deviceStatus = deviceStatus,
                    shortcuts = emptyList(),
                    installedApps = emptyList(),
                    isPreview = true,
                    isMiniPreview = false,
                    onPreviewInteraction = { message ->
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(message)
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 66.dp)
                )
            } else if (pack.layoutVariant == HomeLayoutVariant.SASUKE_SHADOW) {
                SasukeHomeContent(
                    settings = previewSettings,
                    deviceStatus = deviceStatus,
                    shortcuts = emptyList(),
                    installedApps = emptyList(),
                    isPreview = true,
                    isMiniPreview = false,
                    onPreviewInteraction = { message ->
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(message)
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 66.dp)
                )
            } else if (pack.layoutVariant == HomeLayoutVariant.JIRAIYA_SAGE) {
                JiraiyaHomeContent(
                    settings = previewSettings,
                    deviceStatus = deviceStatus,
                    shortcuts = emptyList(),
                    installedApps = emptyList(),
                    isPreview = true,
                    isMiniPreview = false,
                    onPreviewInteraction = { message ->
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(message)
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 66.dp)
                )
            } else if (pack.layoutVariant == HomeLayoutVariant.KAKASHI_COPY_NINJA) {
                KakashiHomeContent(
                    settings = previewSettings,
                    deviceStatus = deviceStatus,
                    shortcuts = emptyList(),
                    installedApps = emptyList(),
                    isPreview = true,
                    isMiniPreview = false,
                    onPreviewInteraction = { message ->
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(message)
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 66.dp)
                )
            } else {
                ShinobiHomeContent(
                    settings = previewSettings,
                    deviceStatus = deviceStatus,
                    shortcuts = emptyList(),
                    installedApps = emptyList(),
                    isPreview = true,
                    isMiniPreview = false,
                    onPreviewInteraction = { message ->
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(message)
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 66.dp)
                )
            }

            // Compact top preview badge
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 42.dp),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF0E1017).copy(alpha = 0.84f),
                border = BorderStroke(1.dp, palette.secondaryAccent.copy(alpha = 0.45f))
            ) {
                Text(
                    text = "Live Preview · ${pack.characterName} — ${pack.transformationName}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.secondaryAccent,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }

            // Bottom Back / Apply action bar sitting cleanly below the preview dock
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color(0xFF090A0E).copy(alpha = 0.94f)),
                color = Color(0xFF090A0E).copy(alpha = 0.94f),
                border = BorderStroke(0.5.dp, palette.borderHairline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier
                            .weight(0.9f)
                            .height(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, palette.borderHairline)
                    ) {
                        Text(text = "Back", color = palette.textPrimary)
                    }
                    Button(
                        onClick = onApply,
                        modifier = Modifier
                            .weight(1.4f)
                            .height(44.dp),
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

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 148.dp, start = 16.dp, end = 16.dp)
            )
        }
    }
}
