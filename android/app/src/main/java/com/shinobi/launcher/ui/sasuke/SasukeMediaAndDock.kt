package com.shinobi.launcher.ui.sasuke

import android.content.Context
import android.media.AudioManager
import android.os.SystemClock
import android.view.KeyEvent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shinobi.launcher.R
import com.shinobi.launcher.core.model.AppEntry
import com.shinobi.launcher.core.model.ResolvedShortcut
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.theme.resolve
import com.shinobi.launcher.ui.components.SageModeAppIcon
import kotlinx.coroutines.delay

/**
 * Compact obsidian-violet music bar for Sasuke Uchiha Edition — Ultimate Shadow.
 * Bound dynamically to the user's selected Default Music App and Android [AudioManager].
 */
@Composable
fun SasukeMusicBar(
    musicShortcut: ResolvedShortcut?,
    selectedMusicApp: AppEntry?,
    animateEnabled: Boolean,
    isPreview: Boolean = false,
    onOpenMusicApp: () -> Unit,
    onOpenMusicDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val audioManager = remember(context, isPreview) {
        if (isPreview) null else context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }
    var isPlaying by remember { mutableStateOf(audioManager?.isMusicActive == true) }

    LaunchedEffect(audioManager, isPreview) {
        if (isPreview) return@LaunchedEffect
        while (true) {
            isPlaying = audioManager?.isMusicActive == true
            delay(2_500L)
        }
    }

    val barPhase = if (isPlaying && animateEnabled) {
        val transition = rememberInfiniteTransition(label = "sasuke_media_bars")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(640, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sasuke_bar_pulse"
        )
        p
    } else {
        0f
    }

    fun sendKey(keyCode: Int) {
        if (isPreview) {
            if (keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) isPlaying = !isPlaying
            return
        }
        val mgr = audioManager ?: return
        val now = SystemClock.uptimeMillis()
        mgr.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
        mgr.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
        if (keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) isPlaying = !isPlaying
    }

    val appName = selectedMusicApp?.label
        ?: musicShortcut?.resolvedPackageName?.takeIf { musicShortcut.isAvailable }
        ?: "Music Player"

    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    0f to Color(0xFF140E24).copy(alpha = 0.88f),
                    1f to Color(0xFF06070B).copy(alpha = 0.94f)
                )
            )
            .border(
                width = 1.dp,
                color = if (isPlaying) Color(0xFF38BDF8).copy(alpha = 0.72f)
                else Color(0xFF6D28D9).copy(alpha = 0.44f),
                shape = shape
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onOpenMusicApp)
                .padding(end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (selectedMusicApp != null) {
                SageModeAppIcon(
                    icon = selectedMusicApp.icon,
                    label = appName,
                    size = 28.dp,
                    isIsolatedGlyph = selectedMusicApp.iconIsIsolatedGlyph,
                    elevatedFrame = false
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1D1533)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_emblem_chidori),
                        contentDescription = null,
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = appName,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Color(0xFFE2E8F0),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(1.5.dp),
                        modifier = Modifier.height(9.dp)
                    ) {
                        val baseHeights = listOf(0.45f, 0.95f, 0.65f)
                        baseHeights.forEachIndexed { idx, base ->
                            val frac = if (isPlaying && animateEnabled) {
                                if (idx % 2 == 0) base * (0.45f + barPhase * 0.55f) else base * (1f - barPhase * 0.48f)
                            } else {
                                0.35f
                            }
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .height((9f * frac).dp)
                                    .clip(RoundedCornerShape(1.dp))
                                    .background(if (isPlaying) Color(0xFF38BDF8) else Color(0xFF9333EA))
                            )
                        }
                    }
                    Text(
                        text = if (isPlaying) "Active · Tap to open" else "Tap to launch",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = Color(0xFF94A3B8),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = { sendKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS) },
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_ui_skip_previous),
                    contentDescription = "Previous track",
                    tint = Color(0xFFCBD5E1),
                    modifier = Modifier.size(17.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF6D28D9), Color(0xFF9333EA))
                        )
                    )
                    .border(0.7.dp, Color(0xFF38BDF8).copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                    .clickable { sendKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(
                        id = if (isPlaying) R.drawable.ic_ui_pause else R.drawable.ic_ui_play_arrow
                    ),
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color(0xFFF8FAFC),
                    modifier = Modifier.size(17.dp)
                )
            }
            IconButton(
                onClick = { sendKey(KeyEvent.KEYCODE_MEDIA_NEXT) },
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_ui_skip_next),
                    contentDescription = "Next track",
                    tint = Color(0xFFCBD5E1),
                    modifier = Modifier.size(17.dp)
                )
            }
            IconButton(
                onClick = onOpenMusicDialog,
                modifier = Modifier.size(26.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_ui_chevron_right),
                    contentDescription = "Music player options",
                    tint = Color(0xFFCBD5E1),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

/**
 * Full dark Music Modal opened from Sasuke's Shadow Navigation or Music strip.
 */
@Composable
fun SasukeMusicDialog(
    musicShortcut: ResolvedShortcut?,
    selectedMusicApp: AppEntry?,
    onLaunchMusicApp: () -> Unit,
    onChangeMusicAppInSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }
    var isPlaying by remember { mutableStateOf(audioManager?.isMusicActive == true) }

    fun sendKey(keyCode: Int) {
        val mgr = audioManager ?: return
        val now = SystemClock.uptimeMillis()
        mgr.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
        mgr.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
        if (keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) isPlaying = !isPlaying
    }

    val appTitle = selectedMusicApp?.label
        ?: musicShortcut?.resolvedPackageName?.takeIf { musicShortcut.isAvailable }
        ?: "No music player selected"

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0E0D17),
        titleContentColor = Color(0xFFE2E8F0),
        textContentColor = Color(0xFFCBD5E1),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_emblem_chidori),
                    contentDescription = null,
                    tint = Color(0xFF38BDF8),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Shadow Audio",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF06070B),
                    border = BorderStroke(1.dp, Color(0xFF6D28D9).copy(alpha = 0.56f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (selectedMusicApp != null) {
                            SageModeAppIcon(
                                icon = selectedMusicApp.icon,
                                label = appTitle,
                                size = 40.dp,
                                isIsolatedGlyph = selectedMusicApp.iconIsIsolatedGlyph,
                                elevatedFrame = false
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF1D1533)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_ui_graphic_eq),
                                    contentDescription = null,
                                    tint = Color(0xFF38BDF8),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Selected Music App",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF94A3B8)
                            )
                            Text(
                                text = appTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFFE2E8F0),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { sendKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS) }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_ui_skip_previous),
                            contentDescription = "Previous",
                            tint = Color(0xFFCBD5E1)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF6D28D9))
                            .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                            .clickable { sendKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(
                                id = if (isPlaying) R.drawable.ic_ui_pause else R.drawable.ic_ui_play_arrow
                            ),
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color(0xFFF8FAFC)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    IconButton(onClick = { sendKey(KeyEvent.KEYCODE_MEDIA_NEXT) }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_ui_skip_next),
                            contentDescription = "Next",
                            tint = Color(0xFFCBD5E1)
                        )
                    }
                }

                Button(
                    onClick = {
                        onDismiss()
                        if (selectedMusicApp != null || musicShortcut?.isAvailable == true) {
                            onLaunchMusicApp()
                        } else {
                            onChangeMusicAppInSettings()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6D28D9),
                        contentColor = Color(0xFFF8FAFC)
                    )
                ) {
                    Text(
                        text = if (selectedMusicApp != null || musicShortcut?.isAvailable == true) {
                            "Open $appTitle"
                        } else {
                            "Choose Default Music App"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onDismiss()
                    onChangeMusicAppInSettings()
                }
            ) {
                Text("Change Music App", color = Color(0xFF38BDF8))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Color(0xFF94A3B8))
            }
        }
    )
}

/**
 * Bottom Area — Ultimate Shadow Dock Bar.
 * Deep obsidian glass trimmed with violet-to-electric-blue chakra gradient and Mangekyō drawer icon.
 */
@Composable
fun SasukeDockBar(
    shortcuts: List<ResolvedShortcut>,
    installedAppsByPackage: Map<String, AppEntry>,
    iconSize: Dp,
    onLaunchShortcut: (ResolvedShortcut) -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pack = LocalShinobiThemePack.current
    val dockShape = RoundedCornerShape(18.dp)
    val effectiveIconSize = (iconSize * 0.80f).coerceIn(38.dp, 44.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(dockShape)
            .background(
                Brush.verticalGradient(
                    0f to Color(0xFF140D24).copy(alpha = 0.88f),
                    1f to Color(0xFF06070B).copy(alpha = 0.96f)
                )
            )
            .border(
                width = 0.9.dp,
                brush = Brush.horizontalGradient(
                    0f to Color(0xFF6D28D9).copy(alpha = 0.56f),
                    0.5f to Color(0xFF38BDF8).copy(alpha = 0.66f),
                    1f to Color(0xFFDC2626).copy(alpha = 0.52f)
                ),
                shape = dockShape
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            shortcuts.take(4).forEach { shortcut ->
                val matchedApp = shortcut.resolvedPackageName?.let { installedAppsByPackage[it] }
                val visual = pack.shortcutVisuals[shortcut.type]
                val accent = visual?.let { pack.palette.resolve(it.tintColorRole) } ?: Color(0xFF9333EA)
                val interactionSource = remember { MutableInteractionSource() }
                val pressed by interactionSource.collectIsPressedAsState()
                val scale by animateFloatAsState(
                    targetValue = if (pressed) 0.88f else 1f,
                    animationSpec = spring(stiffness = 700f),
                    label = "sasuke_dock_icon"
                )

                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .size(effectiveIconSize + 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0C0A15))
                        .border(
                            width = 0.8.dp,
                            color = Color(0xFF6D28D9).copy(alpha = 0.42f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { onLaunchShortcut(shortcut) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    SageModeAppIcon(
                        icon = matchedApp?.icon,
                        label = shortcut.label,
                        size = effectiveIconSize - 4.dp,
                        isIsolatedGlyph = matchedApp?.iconIsIsolatedGlyph ?: false,
                        elevatedFrame = false,
                        fallbackEmblemRes = visual?.emblemDrawable,
                        fallbackTint = accent
                    )
                }
            }

            // Right-side Eternal Mangekyō App Drawer trigger
            Box(
                modifier = Modifier
                    .size(effectiveIconSize + 6.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF6D28D9).copy(alpha = 0.24f))
                    .border(
                        width = 1.dp,
                        color = Color(0xFFDC2626).copy(alpha = 0.72f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable(onClick = onOpenDrawer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_emblem_eternal_mangekyo),
                    contentDescription = "Open App Drawer",
                    tint = Color(0xFFE2E8F0),
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}
