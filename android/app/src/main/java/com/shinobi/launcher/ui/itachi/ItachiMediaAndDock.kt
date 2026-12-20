package com.shinobi.launcher.ui.itachi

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
 * Compact dark music strip integrated into Itachi Uchiha Edition.
 *
 * Displays the user's selected **Default Music App** dynamically (real app icon + real app label
 * resolved via `ShortcutResolver` / `installedApps`, never hardcoded) and uses Android's real
 * [AudioManager] media key events & playback active state.
 */
@Composable
fun ItachiMusicBar(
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
        val transition = rememberInfiniteTransition(label = "itachi_media_bars")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(720, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "itachi_bar_pulse"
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
                    0f to Color(0xFF17171D).copy(alpha = 0.88f),
                    1f to Color(0xFF08090D).copy(alpha = 0.94f)
                )
            )
            .border(
                width = 1.dp,
                color = if (isPlaying) Color(0xFFD92738).copy(alpha = 0.62f)
                else Color(0xFFA8172D).copy(alpha = 0.34f),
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
                        .background(Color(0xFF480C18).copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_ui_graphic_eq),
                        contentDescription = null,
                        tint = Color(0xFFD92738),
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
                    color = Color(0xFFF3EEEC),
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
                                    .background(if (isPlaying) Color(0xFFD92738) else Color(0xFFA8172D))
                            )
                        }
                    }
                    Text(
                        text = if (isPlaying) "Active · Tap to open" else "Tap to launch",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = Color(0xFFB7A9A0),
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
                    tint = Color(0xFFB7A9A0),
                    modifier = Modifier.size(17.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFA8172D), Color(0xFFD92738))
                        )
                    )
                    .clickable { sendKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(
                        id = if (isPlaying) R.drawable.ic_ui_pause else R.drawable.ic_ui_play_arrow
                    ),
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color(0xFFF3EEEC),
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
                    tint = Color(0xFFB7A9A0),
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
                    tint = Color(0xFFB7A9A0),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

/**
 * Full dark Music Modal opened from Itachi's circular Sharingan Music destination or Music bar.
 * Shows the globally configured Default Music App and lets the user control media or launch it.
 */
@Composable
fun ItachiMusicDialog(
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
        containerColor = Color(0xFF17171D),
        titleContentColor = Color(0xFFF3EEEC),
        textContentColor = Color(0xFFB7A9A0),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_ui_graphic_eq),
                    contentDescription = null,
                    tint = Color(0xFFD92738),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Sound Sanctuary",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF08090D),
                    border = BorderStroke(1.dp, Color(0xFFA8172D).copy(alpha = 0.50f))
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
                                    .background(Color(0xFF480C18).copy(alpha = 0.7f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_ui_graphic_eq),
                                    contentDescription = null,
                                    tint = Color(0xFFD92738),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Selected Music App",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFB7A9A0)
                            )
                            Text(
                                text = appTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFFF3EEEC),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Playback controls strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { sendKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS) }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_ui_skip_previous),
                            contentDescription = "Previous",
                            tint = Color(0xFFB7A9A0)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFD92738))
                            .clickable { sendKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(
                                id = if (isPlaying) R.drawable.ic_ui_pause else R.drawable.ic_ui_play_arrow
                            ),
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    IconButton(onClick = { sendKey(KeyEvent.KEYCODE_MEDIA_NEXT) }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_ui_skip_next),
                            contentDescription = "Next",
                            tint = Color(0xFFB7A9A0)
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
                        containerColor = Color(0xFFA8172D),
                        contentColor = Color(0xFFF3EEEC)
                    )
                ) {
                    Text(
                        text = if (selectedMusicApp != null || musicShortcut?.isAvailable == true) {
                            "Open $appTitle"
                        } else {
                            "Choose Default Music App"
                        }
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
                Text("Change Music App", color = Color(0xFFD92738))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Color(0xFFB7A9A0))
            }
        }
    )
}

/**
 * Bottom Area — Itachi Dark Glass Application Dock.
 * Displays real installed application icons over obsidian charcoal glass with subtle crimson trim.
 */
@Composable
fun ItachiDockBar(
    shortcuts: List<ResolvedShortcut>,
    installedAppsByPackage: Map<String, AppEntry>,
    iconSize: Dp,
    onLaunchShortcut: (ResolvedShortcut) -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pack = LocalShinobiThemePack.current
    val dockShape = RoundedCornerShape(16.dp)
    val effectiveIconSize = (iconSize * 0.80f).coerceIn(38.dp, 44.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(dockShape)
            .background(
                Brush.verticalGradient(
                    0f to Color(0xFF17171D).copy(alpha = 0.86f),
                    1f to Color(0xFF08090D).copy(alpha = 0.95f)
                )
            )
            .border(
                width = 0.9.dp,
                brush = Brush.horizontalGradient(
                    0f to Color(0xFFA8172D).copy(alpha = 0.45f),
                    0.5f to Color(0xFFD92738).copy(alpha = 0.65f),
                    1f to Color(0xFFA8172D).copy(alpha = 0.45f)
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
                val accent = visual?.let { pack.palette.resolve(it.tintColorRole) } ?: Color(0xFFD92738)
                val interactionSource = remember { MutableInteractionSource() }
                val pressed by interactionSource.collectIsPressedAsState()
                val scale by animateFloatAsState(
                    targetValue = if (pressed) 0.88f else 1f,
                    animationSpec = spring(stiffness = 700f),
                    label = "itachi_dock_icon"
                )

                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .size(effectiveIconSize + 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0E0F14))
                        .border(
                            width = 0.8.dp,
                            color = Color(0xFFA8172D).copy(alpha = 0.28f),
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

            // Minimal right-side App Drawer trigger button
            Box(
                modifier = Modifier
                    .size(effectiveIconSize + 6.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF480C18).copy(alpha = 0.55f))
                    .border(
                        width = 0.9.dp,
                        color = Color(0xFFD92738).copy(alpha = 0.58f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable(onClick = onOpenDrawer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_dock_drawer),
                    contentDescription = "Open App Drawer",
                    tint = Color(0xFFF3EEEC),
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}
