package com.shinobi.launcher.ui.controls

import android.hardware.camera2.CameraManager
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.shinobi.launcher.R
import com.shinobi.launcher.core.system.SystemControlHelper
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.ui.components.ThemeWallpaperLayer

/**
 * Sage Mode Quick Control Centre — a custom in-launcher control sheet backed by
 * real supported Android APIs (flashlight, brightness, DND, auto-rotate) and native
 * Android system panels (Wi-Fi, mobile data, Bluetooth, airplane mode, battery saver).
 *
 * Intentionally does NOT claim to replace Android's OS notification shade or system
 * Quick Settings panel.
 */
@Composable
fun SageControlCenterSheet(
    wallpaperAssetPath: String,
    fallbackWallpaperDrawableRes: Int,
    customWallpaperUri: String?,
    onClose: () -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val palette = LocalShinobiThemePack.current.palette
    val backdropInteraction = remember { MutableInteractionSource() }

    var torchEnabled by remember { mutableStateOf(false) }
    var snapshot by remember { mutableStateOf(SystemControlHelper.readSnapshot(context, torchEnabled)) }
    var sliderValue by remember(snapshot.brightnessFraction) {
        mutableFloatStateOf(snapshot.brightnessFraction)
    }

    // Keep real torch state synced with Android hardware.
    DisposableEffect(context) {
        val cameraManager = context.getSystemService(CameraManager::class.java)
        val targetId = SystemControlHelper.findTorchCameraId(context)
        val callback = object : CameraManager.TorchCallback() {
            override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
                if (targetId == null || cameraId == targetId) {
                    torchEnabled = enabled
                    snapshot = SystemControlHelper.readSnapshot(context, enabled)
                }
            }
        }
        if (cameraManager != null) {
            runCatching { cameraManager.registerTorchCallback(callback, null) }
        }
        onDispose {
            if (cameraManager != null) {
                runCatching { cameraManager.unregisterTorchCallback(callback) }
            }
        }
    }

    // Refresh real system states whenever returning from an Android Settings panel.
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                snapshot = SystemControlHelper.readSnapshot(context, torchEnabled)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = backdropInteraction,
                indication = null,
                onClick = {}
            )
    ) {
        // Active wallpaper preserved underneath with refined dark cinematic overlay
        ThemeWallpaperLayer(
            assetPath = wallpaperAssetPath,
            fallbackDrawableRes = fallbackWallpaperDrawableRes,
            customWallpaperUri = customWallpaperUri,
            showScrim = false,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xFF0A0B0E).copy(alpha = 0.84f),
                        0.5f to Color(0xFF0A0B0E).copy(alpha = 0.80f),
                        1.0f to Color(0xFF0A0B0E).copy(alpha = 0.92f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SAGE CONTROL CENTRE",
                        style = MaterialTheme.typography.titleMedium.copy(
                            letterSpacing = 1.4.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.secondaryAccent
                    )
                    Text(
                        text = "In-launcher controls · System shade remains on top swipe",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_ui_close),
                        contentDescription = "Close control centre",
                        tint = palette.textPrimary
                    )
                }
            }

            // 2-column grid of real hardware toggles & native Android system panels
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ControlTile(
                        iconRes = R.drawable.ic_ui_wifi,
                        label = "Wi-Fi",
                        status = if (snapshot.wifiConnected) "Connected · Panel" else "Open Panel",
                        active = snapshot.wifiConnected,
                        onClick = { SystemControlHelper.openWifiPanel(context) },
                        modifier = Modifier.weight(1f)
                    )
                    ControlTile(
                        iconRes = R.drawable.ic_ui_cellular,
                        label = "Mobile Data",
                        status = if (snapshot.mobileDataConnected) "Active · Panel" else "Open Panel",
                        active = snapshot.mobileDataConnected,
                        onClick = { SystemControlHelper.openInternetPanel(context) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ControlTile(
                        iconRes = R.drawable.ic_ui_bluetooth,
                        label = "Bluetooth",
                        status = when (snapshot.bluetoothEnabled) {
                            true -> "On · Settings"
                            false -> "Off · Settings"
                            null -> "Open Settings"
                        },
                        active = snapshot.bluetoothEnabled == true,
                        onClick = { SystemControlHelper.openBluetoothSettings(context) },
                        modifier = Modifier.weight(1f)
                    )
                    ControlTile(
                        iconRes = R.drawable.ic_ui_flashlight,
                        label = "Flashlight",
                        status = when {
                            !snapshot.hasTorchHardware -> "Unavailable"
                            snapshot.torchEnabled -> "On"
                            else -> "Off"
                        },
                        active = snapshot.torchEnabled,
                        onClick = {
                            if (!snapshot.hasTorchHardware) {
                                onFeedback("No flashlight hardware detected on this device")
                            } else {
                                val next = !snapshot.torchEnabled
                                val ok = SystemControlHelper.setTorchEnabled(context, next)
                                if (ok) {
                                    torchEnabled = next
                                    snapshot = SystemControlHelper.readSnapshot(context, next)
                                } else {
                                    onFeedback("Flashlight is currently in use or unavailable")
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ControlTile(
                        iconRes = R.drawable.ic_ui_airplane,
                        label = "Airplane Mode",
                        status = if (snapshot.airplaneModeOn) "On · Settings" else "Off · Settings",
                        active = snapshot.airplaneModeOn,
                        onClick = { SystemControlHelper.openAirplaneSettings(context) },
                        modifier = Modifier.weight(1f)
                    )
                    ControlTile(
                        iconRes = R.drawable.ic_ui_battery_std,
                        label = "Battery Saver",
                        status = if (snapshot.batterySaverOn) "Active · Settings" else "Off · Settings",
                        active = snapshot.batterySaverOn,
                        onClick = { SystemControlHelper.openBatterySaverSettings(context) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ControlTile(
                        iconRes = R.drawable.ic_ui_dnd,
                        label = "Do Not Disturb",
                        status = when {
                            !snapshot.hasDndPolicyAccess -> "Grant Access"
                            snapshot.dndEnabled -> "On"
                            else -> "Off"
                        },
                        active = snapshot.dndEnabled,
                        onClick = {
                            val next = !snapshot.dndEnabled
                            val ok = SystemControlHelper.toggleDoNotDisturb(context, next)
                            if (ok) {
                                snapshot = SystemControlHelper.readSnapshot(context, torchEnabled)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    ControlTile(
                        iconRes = R.drawable.ic_ui_rotate,
                        label = "Auto-Rotate",
                        status = when {
                            !snapshot.canWriteSystemSettings -> "Open Settings"
                            snapshot.autoRotateEnabled -> "On"
                            else -> "Off"
                        },
                        active = snapshot.autoRotateEnabled,
                        onClick = {
                            val next = !snapshot.autoRotateEnabled
                            val ok = SystemControlHelper.toggleAutoRotate(context, next)
                            if (ok) {
                                snapshot = SystemControlHelper.readSnapshot(context, torchEnabled)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Real Brightness Slider card (honestly requests Modify System Settings when required)
            val cardShape = RoundedCornerShape(18.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(Color(0xFF171A22).copy(alpha = 0.88f))
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            0.0f to palette.secondaryAccent.copy(alpha = 0.34f),
                            1.0f to palette.borderHairline.copy(alpha = 0.22f)
                        ),
                        shape = cardShape
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_ui_brightness),
                            contentDescription = null,
                            tint = palette.secondaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Display Brightness",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                            color = palette.textPrimary
                        )
                    }
                    Text(
                        text = "${(sliderValue * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFeatureSettings = "tnum",
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = palette.secondaryAccent
                    )
                }

                if (snapshot.canWriteSystemSettings) {
                    Slider(
                        value = sliderValue,
                        onValueChange = { next ->
                            sliderValue = next
                            SystemControlHelper.setSystemBrightness(context, next)
                        },
                        valueRange = 0.05f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = palette.secondaryAccent,
                            activeTrackColor = palette.primaryAccent,
                            inactiveTrackColor = palette.backgroundDeep
                        )
                    )
                } else {
                    Text(
                        text = "Android requires \"Modify system settings\" permission to adjust brightness directly.",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textMuted
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.primaryAccent.copy(alpha = 0.20f))
                            .border(1.dp, palette.secondaryAccent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .clickable { SystemControlHelper.openModifySettingsPermission(context) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Enable Brightness Control",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.secondaryAccent
                        )
                    }
                }
            }

            // Notification settings / real system shade access row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(Color(0xFF171A22).copy(alpha = 0.86f))
                    .border(1.dp, palette.borderHairline.copy(alpha = 0.30f), cardShape)
                    .clickable { SystemControlHelper.openNotificationSettings(context) }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(palette.sageAccent.copy(alpha = 0.22f))
                        .border(1.dp, palette.sageAccent.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_ui_notifications),
                        contentDescription = null,
                        tint = palette.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Notifications & System Access",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Swipe down from Android's status bar anytime for the real system shade.",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textMuted
                    )
                }
                Icon(
                    painter = painterResource(id = R.drawable.ic_ui_chevron_right),
                    contentDescription = null,
                    tint = palette.textMuted,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun ControlTile(
    @DrawableRes iconRes: Int,
    label: String,
    status: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShinobiThemePack.current.palette
    val shape = RoundedCornerShape(18.dp)

    val bgBrush = if (active) {
        Brush.linearGradient(
            0.0f to palette.primaryAccent.copy(alpha = 0.34f),
            1.0f to Color(0xFF211815).copy(alpha = 0.92f)
        )
    } else {
        Brush.verticalGradient(
            0.0f to Color(0xFF1A1D26).copy(alpha = 0.88f),
            1.0f to Color(0xFF12141B).copy(alpha = 0.92f)
        )
    }

    val borderBrush = if (active) {
        Brush.linearGradient(
            0.0f to palette.secondaryAccent.copy(alpha = 0.62f),
            1.0f to palette.primaryAccent.copy(alpha = 0.56f)
        )
    } else {
        Brush.linearGradient(
            0.0f to palette.borderHairline.copy(alpha = 0.28f),
            1.0f to palette.borderHairline.copy(alpha = 0.14f)
        )
    }

    Row(
        modifier = modifier
            .clip(shape)
            .background(bgBrush)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                    if (active) palette.primaryAccent else Color(0xFF252936).copy(alpha = 0.85f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                tint = if (active) palette.textPrimary else palette.textSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = status,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = if (active) palette.secondaryAccent else palette.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
