package com.shinobi.launcher.ui.kurama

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import kotlinx.coroutines.delay

/**
 * Compact Kurama Edition media bar.
 * Uses Android's real AudioManager playback state and media-key events — never fabricates
 * track titles or artist metadata. Animates its fiery equalizer bars ONLY during real playback.
 */
@Composable
fun KuramaMediaWidget(
    onOpenMusicApp: () -> Unit,
    animateEnabled: Boolean,
    isPreview: Boolean = false,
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
        val transition = rememberInfiniteTransition(label = "kurama_media_bars")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(680, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "kurama_bar_pulse"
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

    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    0f to Color(0xFF1A0A0B).copy(alpha = 0.86f),
                    1f to Color(0xFF0E0708).copy(alpha = 0.90f)
                )
            )
            .border(
                width = 1.dp,
                color = if (isPlaying) {
                    Color(0xFFFFB627).copy(alpha = 0.56f)
                } else {
                    Color(0xFFC92820).copy(alpha = 0.36f)
                },
                shape = shape
            )
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Equalizer indicator (animates only when real playback active)
        Row(
            modifier = Modifier
                .clickable(onClick = onOpenMusicApp)
                .padding(end = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.height(14.dp)
            ) {
                val baseHeights = listOf(0.45f, 0.95f, 0.6f, 0.85f)
                baseHeights.forEachIndexed { idx, base ->
                    val hFrac = if (isPlaying && animateEnabled) {
                        if (idx % 2 == 0) base * (0.5f + barPhase * 0.5f) else base * (1f - barPhase * 0.48f)
                    } else {
                        0.32f
                    }
                    Box(
                        modifier = Modifier
                            .width(2.5.dp)
                            .height((14f * hFrac).dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (idx % 2 == 0) Color(0xFFC92820) else Color(0xFFFFB627))
                    )
                }
            }

            Column {
                Text(
                    text = if (isPlaying) "Audio Active" else "Media Ready",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Color(0xFFFFF5EB),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isPlaying) "Tap to open player" else "Tap to launch music",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = Color(0xFFB5948B),
                    maxLines = 1
                )
            }
        }

        Box(modifier = Modifier.weight(1f))

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = { sendKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS) },
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_ui_skip_previous),
                    contentDescription = "Previous track",
                    tint = Color(0xFFE0C8B8),
                    modifier = Modifier.size(17.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFC92820), Color(0xFFF26419), Color(0xFFFFB627))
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
                    tint = Color(0xFF0A0404),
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
                    tint = Color(0xFFE0C8B8),
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}
