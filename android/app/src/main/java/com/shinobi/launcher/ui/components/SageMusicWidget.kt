package com.shinobi.launcher.ui.components

import android.content.Context
import android.media.AudioManager
import android.os.SystemClock
import android.view.KeyEvent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import kotlinx.coroutines.delay

/**
 * Lightweight native media-control widget for the home screen.
 *
 * Uses Android's standard AudioManager media key dispatch so it works with
 * installed music players without requiring invasive notification-listener access
 * or fabricating fake song titles / album covers.
 */
@Composable
fun SageMusicWidget(
    allowTransparency: Boolean,
    onOpenMusicApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pack = LocalShinobiThemePack.current
    val palette = pack.palette
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }

    var isPlaying by remember { mutableStateOf(audioManager?.isMusicActive == true) }

    // Periodically refresh only while this composable is active on screen.
    LaunchedEffect(audioManager) {
        while (true) {
            isPlaying = audioManager?.isMusicActive == true
            delay(2_500L)
        }
    }

    fun sendMediaKey(keyCode: Int) {
        val manager = audioManager ?: return
        val now = SystemClock.uptimeMillis()
        manager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
        manager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
        if (keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) {
            isPlaying = !isPlaying
        }
    }

    GlassSurface(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        allowTransparency = allowTransparency
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenMusicApp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.GraphicEq,
                    contentDescription = "Audio playback",
                    tint = if (isPlaying) palette.secondaryAccent else palette.textMuted,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = if (isPlaying) "Audio playing" else "Media controls",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Tap to open music app",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textMuted
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { sendMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS) },
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SkipPrevious,
                        contentDescription = "Previous track",
                        tint = palette.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = { sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = palette.secondaryAccent,
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(
                    onClick = { sendMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT) },
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SkipNext,
                        contentDescription = "Next track",
                        tint = palette.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
