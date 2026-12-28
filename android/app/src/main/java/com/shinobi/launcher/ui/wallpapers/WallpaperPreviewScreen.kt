package com.shinobi.launcher.ui.wallpapers

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.R
import com.shinobi.launcher.core.data.AssetPresenceChecker
import com.shinobi.launcher.core.model.WallpaperApplyResult
import com.shinobi.launcher.core.model.WallpaperImplementationStatus
import com.shinobi.launcher.core.model.WallpaperItem
import com.shinobi.launcher.core.model.WallpaperTarget
import com.shinobi.launcher.core.model.WallpaperType
import com.shinobi.launcher.ui.designsystem.ShinobiEmptyState
import com.shinobi.launcher.ui.designsystem.ShinobiPrimaryButton
import com.shinobi.launcher.ui.designsystem.ShinobiSecondaryButton
import com.shinobi.launcher.ui.designsystem.ShinobiTokens

/**
 * Full-screen wallpaper preview for the exact selected [WallpaperItem].
 * Never substitutes another character's wallpaper.
 *
 * - For static wallpapers: Apply Wallpaper opens a target picker (Home Screen / Lock Screen / Both)
 *   backed by Android [android.app.WallpaperManager] and only reports success after confirmation.
 * - For in-app animated backdrops: honestly states it is not an Android WallpaperService and
 *   offers activating the character theme backdrop inside Shinobi Launcher OR applying the
 *   underlying static base artwork via WallpaperManager.
 */
@Composable
fun WallpaperPreviewScreen(
    wallpaper: WallpaperItem?,
    activeThemeId: String,
    isApplying: Boolean,
    applyResult: WallpaperApplyResult?,
    onClearResult: () -> Unit,
    onApplyStaticTarget: (WallpaperItem, WallpaperTarget) -> Unit,
    onActivateThemeBackdrop: (WallpaperItem) -> Unit,
    onBack: () -> Unit
) {
    if (wallpaper == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ShinobiTokens.BgObsidian),
            contentAlignment = Alignment.Center
        ) {
            ShinobiEmptyState(
                title = "Wallpaper not found",
                message = "The requested wallpaper is not registered in the central Wallpaper Center.",
                actionLabel = "Go Back",
                onActionClick = onBack
            )
        }
        return
    }

    val context = LocalContext.current
    val bitmap = remember(wallpaper.assetPath) {
        AssetPresenceChecker.loadBitmapOrNull(context, wallpaper.assetPath, maxDimensionPx = 2048)
    }

    var chromeVisible by remember(wallpaper.id) { mutableStateOf(true) }
    var targetSheetVisible by remember(wallpaper.id) { mutableStateOf(false) }
    var useFitMode by remember(wallpaper.id) { mutableStateOf(false) }
    val accent = Color(wallpaper.accentHex)
    val isLiveBackdrop = wallpaper.type == WallpaperType.LIVE
    val isThemeAlreadyActive = wallpaper.themeId == activeThemeId

    val statusText = when (wallpaper.implementationStatus) {
        WallpaperImplementationStatus.BUNDLED_STATIC -> "Static Wallpaper"
        WallpaperImplementationStatus.IN_APP_ANIMATED_BACKDROP -> "In-App Animated Backdrop"
        WallpaperImplementationStatus.SYSTEM_LIVE_WALLPAPER -> "System Live Wallpaper"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ShinobiTokens.BgObsidian)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (!targetSheetVisible) {
                    chromeVisible = !chromeVisible
                }
            }
    ) {
        // Artwork canvas — displays ONLY the selected wallpaper's verified asset
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "${wallpaper.title} preview",
                contentScale = if (useFitMode) ContentScale.Fit else ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to accent.copy(alpha = 0.25f),
                            1f to ShinobiTokens.BgObsidian
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                ShinobiEmptyState(
                    title = "Asset unavailable",
                    message = "Could not load ${wallpaper.assetPath}. Your current wallpaper has not been changed.",
                    actionLabel = "Go Back",
                    onActionClick = onBack
                )
            }
        }

        // Top & Bottom Scrims (hidden when user taps to inspect clean artwork)
        AnimatedVisibility(
            visible = chromeVisible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to ShinobiTokens.BgObsidian.copy(alpha = 0.78f),
                            0.22f to Color.Transparent,
                            0.64f to Color.Transparent,
                            0.84f to ShinobiTokens.BgObsidian.copy(alpha = 0.80f),
                            1.0f to ShinobiTokens.BgObsidian.copy(alpha = 0.96f)
                        )
                    )
            )
        }

        // Top Header Bar
        AnimatedVisibility(
            visible = chromeVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBack),
                    shape = CircleShape,
                    color = ShinobiTokens.BgObsidian.copy(alpha = 0.68f),
                    border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_ui_arrow_back),
                            contentDescription = "Back",
                            tint = ShinobiTokens.TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = wallpaper.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = ShinobiTokens.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${wallpaper.characterName} · $statusText",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isLiveBackdrop) ShinobiTokens.MutedGold else ShinobiTokens.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Crop / Fit toggle for widescreen & vertical inspection
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { useFitMode = !useFitMode },
                    shape = RoundedCornerShape(10.dp),
                    color = ShinobiTokens.BgObsidian.copy(alpha = 0.68f),
                    border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
                ) {
                    Text(
                        text = if (useFitMode) "Fill" else "Fit",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = ShinobiTokens.TextPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Bottom Metadata & Actions
        AnimatedVisibility(
            visible = chromeVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Status feedback banner after Android confirms/rejects applying
                if (applyResult != null) {
                    val isSuccess = applyResult is WallpaperApplyResult.Success
                    val message = when (applyResult) {
                        is WallpaperApplyResult.Success -> applyResult.message
                        is WallpaperApplyResult.Failure -> applyResult.message
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(ShinobiTokens.RadiusMedium),
                        color = ShinobiTokens.SurfaceCard.copy(alpha = 0.94f),
                        border = BorderStroke(
                            1.dp,
                            if (isSuccess) ShinobiTokens.StatusSuccess.copy(alpha = 0.6f)
                            else ShinobiTokens.StatusError.copy(alpha = 0.6f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isSuccess) ShinobiTokens.TextPrimary else Color(0xFFFFB4B4),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Dismiss",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = ShinobiTokens.MutedGold,
                                modifier = Modifier
                                    .clickable(onClick = onClearResult)
                                    .padding(4.dp)
                            )
                        }
                    }
                }

                // Wallpaper Info
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = wallpaper.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = ShinobiTokens.TextSecondary
                    )
                    Text(
                        text = if (isLiveBackdrop) {
                            wallpaper.motionSummary ?: "In-app animated launcher backdrop."
                        } else {
                            "${wallpaper.dimensionsLabel} · ${wallpaper.aspect.label} · ${wallpaper.assetPath}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = ShinobiTokens.TextMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Action buttons
                if (isLiveBackdrop) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShinobiSecondaryButton(
                            label = "Set Base Image",
                            onClick = {
                                onClearResult()
                                targetSheetVisible = true
                            },
                            modifier = Modifier.weight(1f)
                        )
                        ShinobiPrimaryButton(
                            label = if (isThemeAlreadyActive) "Backdrop Active" else "Activate Theme",
                            enabled = !isApplying && bitmap != null,
                            onClick = { onActivateThemeBackdrop(wallpaper) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    ShinobiPrimaryButton(
                        label = if (isApplying) "Applying..." else "Apply Wallpaper",
                        enabled = !isApplying && bitmap != null,
                        onClick = {
                            onClearResult()
                            targetSheetVisible = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Target Selection Bottom Sheet Overlay (Home / Lock / Both)
        AnimatedVisibility(
            visible = targetSheetVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.68f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (!isApplying) targetSheetVisible = false
                    },
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { /* consume clicks inside sheet */ },
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = ShinobiTokens.SurfaceElevated,
                    border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .size(width = 38.dp, height = 4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(ShinobiTokens.TextMuted.copy(alpha = 0.45f))
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Apply Wallpaper",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = ShinobiTokens.TextPrimary
                            )
                            Text(
                                text = "${wallpaper.title} · Choose where to apply",
                                style = MaterialTheme.typography.bodySmall,
                                color = ShinobiTokens.TextSecondary
                            )
                        }

                        if (isApplying) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    color = ShinobiTokens.ChakraOrange,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "  Applying via Android...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ShinobiTokens.TextPrimary
                                )
                            }
                        } else {
                            WallpaperTarget.entries.forEach { target ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(ShinobiTokens.RadiusMedium))
                                        .clickable {
                                            targetSheetVisible = false
                                            onApplyStaticTarget(wallpaper, target)
                                        },
                                    shape = RoundedCornerShape(ShinobiTokens.RadiusMedium),
                                    color = ShinobiTokens.SurfaceCard,
                                    border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = target.label,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = ShinobiTokens.TextPrimary
                                            )
                                            Text(
                                                text = target.description,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ShinobiTokens.TextMuted
                                            )
                                        }
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_ui_chevron_right),
                                            contentDescription = null,
                                            tint = ShinobiTokens.TextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        ShinobiSecondaryButton(
                            label = "Cancel",
                            onClick = { if (!isApplying) targetSheetVisible = false },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
