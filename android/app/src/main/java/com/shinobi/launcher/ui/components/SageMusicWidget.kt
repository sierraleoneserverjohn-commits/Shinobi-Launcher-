package com.shinobi.launcher.ui.components

import android.content.Context
import android.media.AudioManager
import android.os.SystemClock
import android.view.KeyEvent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shinobi.launcher.R
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import kotlinx.coroutines.delay

/**
 * Refined native media-control bar for the Sage Mode home screen.
 *
 * Uses Android's standard AudioManager playback detection and media-key dispatch so it
 * works cleanly with installed players without requesting Notification Listener access
 * or fabricating fake song titles, artists, or album art.
 */
@Composable
fun SageMusicWidget(
    allowTransparency: Boolean,
    onOpenMusicApp: () -> Unit,
    modifier: Modifier = Modifier,
    isPreview: Boolean = false
) {
    val context = LocalContext.current
    val pack = LocalShinobiThemePack.current
    val palette = pack.palette
    val audioManager = remember(context, isPreview) {
        if (isPreview) null else context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }

    var isPlaying by remember { mutableStateOf(audioManager?.isMusicActive == true) }

    // Periodically refresh only while this composable is active on screen.
    LaunchedEffect(audioManager, isPreview) {
        if (isPreview) return@LaunchedEffect
        while (true) {
            isPlaying = audioManager?.isMusicActive == true
            delay(2_500L)
        }
    }

    val activePulse = if (isPlaying) {
        val transition = rememberInfiniteTransition(label = "media_active_pulse")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1_100, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "media_pulse_alpha"
        )
        p
    } else {
        0f
    }

    fun sendMediaKey(keyCode: Int) {
        if (isPreview) return
        val manager = audioManager ?: return
        val now = SystemClock.uptimeMillis()
        manager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
        manager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
        if (keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) {
            isPlaying = !isPlaying
        }
    }

    val cardShape = RoundedCornerShape(18.dp)
    val bgAlpha = if (allowTransparency) 0.78f else 0.94f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                Brush.horizontalGradient(
                    0.0f to Color(0xFF1A1C26).copy(alpha = bgAlpha),
                    0.65f to Color(0xFF12141C).copy(alpha = bgAlpha),
                    1.0f to Color(0xFF17131A).copy(alpha = (bgAlpha + 0.08f).coerceAtMost(0.96f))
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    0.0f to if (isPlaying) {
                        palette.primaryAccent.copy(alpha = 0.56f + activePulse * 0.24f)
                    } else {
                        palette.secondaryAccent.copy(alpha = 0.34f)
                    },
                    1.0f to palette.primaryAccent.copy(alpha = if (isPlaying) 0.48f else 0.24f)
                ),
                shape = cardShape
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 8.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenMusicApp)
                    .padding(vertical = 2.dp, horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(
                            Brush.radialGradient(
                                0.0f to (if (isPlaying) palette.primaryAccent else palette.secondaryAccent)
                                    .copy(alpha = if (isPlaying) 0.36f else 0.16f),
                                1.0f to Color(0xFF0E1016)
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = (if (isPlaying) Color(0xFFFFDF8A) else palette.secondaryAccent)
                                .copy(alpha = if (isPlaying) 0.65f else 0.32f),
                            shape = RoundedCornerShape(11.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_ui_graphic_eq),
                        contentDescription = "Audio playback",
                        tint = if (isPlaying) Color(0xFFFFDF8A) else palette.secondaryAccent.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = if (isPlaying) "Audio playing" else "Media controls",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 13.5.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isPlaying) "Tap to open player" else "Tap to open music app",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.5.sp,
                            lineHeight = 13.sp
                        ),
                        color = if (isPlaying) palette.secondaryAccent.copy(alpha = 0.90f) else palette.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = { sendMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS) },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_ui_skip_previous),
                        contentDescription = "Previous track",
                        tint = palette.textSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                0.0f to palette.primaryAccent.copy(alpha = if (isPlaying) 0.92f else 0.78f),
                                1.0f to Color(0xFFFFB240).copy(alpha = if (isPlaying) 0.95f else 0.80f)
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = Color(0xFFFFE59E).copy(alpha = 0.56f),
                            shape = CircleShape
                        )
                        .clickable { sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(
                            id = if (isPlaying) R.drawable.ic_ui_pause else R.drawable.ic_ui_play_arrow
                        ),
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color(0xFF0E0F14),
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = { sendMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT) },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_ui_skip_next),
                        contentDescription = "Next track",
                        tint = palette.textSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}
