package com.shinobi.launcher.ui.kakashi

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shinobi.launcher.R
import com.shinobi.launcher.core.model.ClockStyle
import com.shinobi.launcher.core.model.DeviceStatus
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.theme.resolveMotivationalQuote
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

/**
 * Top obsidian-silver-electric-blue tactical status bar for Kakashi Hatake Edition.
 */
@Composable
fun KakashiStatusBar(
    settings: LauncherSettings,
    deviceStatus: DeviceStatus,
    eyeMode: KakashiEyeMode,
    modifier: Modifier = Modifier
) {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(30_000L)
        }
    }
    val dateText = remember(now) {
        SimpleDateFormat("EEE · MMM d", Locale.getDefault()).format(now).uppercase(Locale.getDefault())
    }
    val accentBorder = when (eyeMode) {
        KakashiEyeMode.NORMAL_SHARINGAN -> Color(0xFF38BDF8).copy(alpha = 0.45f)
        KakashiEyeMode.KAMUI_MANGEKYO -> Color(0xFF7C3AED).copy(alpha = 0.72f)
        KakashiEyeMode.DOUBLE_MANGEKYO_SUSANOO -> Color(0xFF0EA5E9).copy(alpha = 0.85f)
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (settings.showDateWidget) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF0E1320).copy(alpha = 0.86f))
                    .border(0.9.dp, accentBorder, RoundedCornerShape(8.dp))
                    .padding(horizontal = 9.dp, vertical = 5.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_emblem_raikiri),
                    contentDescription = null,
                    tint = Color(0xFF38BDF8),
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.9.sp,
                        fontSize = 10.sp
                    ),
                    color = Color(0xFFF1F5F9),
                    maxLines = 1
                )
            }
        } else {
            Spacer(modifier = Modifier.width(8.dp))
        }

        if (settings.showBatteryWidget) {
            val pct = deviceStatus.batteryPercent.coerceIn(0, 100)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF0E1320).copy(alpha = 0.86f))
                    .border(0.9.dp, Color(0xFFCBD5E1).copy(alpha = 0.34f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 9.dp, vertical = 5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(26.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFF1E293B))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(pct / 100f)
                            .height(6.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF0EA5E9), Color(0xFF7C3AED))
                                )
                            )
                    )
                }
                Text(
                    text = if (deviceStatus.isCharging) "$pct%⚡" else "$pct%",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                        fontSize = 10.sp
                    ),
                    color = Color(0xFFF1F5F9),
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Copy Ninja Timepiece with interactive ocular mode switcher:
 * taps cycle `3-Tomoe Sharingan` → `Kamui Mangekyō` → `Double Mangekyō · Susanoo`.
 * Keeps the exact compact motivational quote slot & 8s rotation contract.
 */
@Composable
fun KakashiCopyNinjaClock(
    settings: LauncherSettings,
    eyeMode: KakashiEyeMode,
    animateEnabled: Boolean,
    onCycleEyeMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pack = LocalShinobiThemePack.current
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(15_000L)
        }
    }
    val currentHour = remember(now) {
        Calendar.getInstance().apply { time = now }.get(Calendar.HOUR_OF_DAY)
    }
    var quoteIndex by remember(pack.themeId) { mutableStateOf(0) }
    LaunchedEffect(pack.themeId, pack.motivationalQuotes.size, animateEnabled) {
        if (!animateEnabled || pack.motivationalQuotes.size <= 1) return@LaunchedEffect
        while (true) {
            delay(120_000L)
            quoteIndex = (quoteIndex + 1) % pack.motivationalQuotes.size
        }
    }
    val activeQuote = remember(currentHour, pack.themeId, quoteIndex) {
        pack.resolveMotivationalQuote(rotationIndex = quoteIndex, fallbackHour = currentHour)
    }

    val hourFmt = remember(settings.use24HourClock) {
        SimpleDateFormat(if (settings.use24HourClock) "HH" else "hh", Locale.getDefault())
    }
    val minFmt = remember { SimpleDateFormat("mm", Locale.getDefault()) }
    val amPmFmt = remember { SimpleDateFormat("a", Locale.getDefault()) }

    val hourText = hourFmt.format(now)
    val minText = minFmt.format(now)
    val amPmText = if (settings.use24HourClock) "" else amPmFmt.format(now)

    val minuteTint by animateColorAsState(
        targetValue = when (eyeMode) {
            KakashiEyeMode.NORMAL_SHARINGAN -> Color(0xFF0EA5E9)
            KakashiEyeMode.KAMUI_MANGEKYO -> Color(0xFFA78BFA)
            KakashiEyeMode.DOUBLE_MANGEKYO_SUSANOO -> Color(0xFF38BDF8)
        },
        animationSpec = tween(420),
        label = "kakashiClockMinute"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (settings.clockStyle) {
            ClockStyle.CLASSIC_INLINE -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.clickable(onClick = onCycleEyeMode)
                ) {
                    Text(
                        text = "$hourText:$minText",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-1.2).sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = Color(0xFFF1F5F9)
                    )
                    KakashiEyeEmblem(
                        eyeMode = eyeMode,
                        size = 36.dp,
                        motionAllowed = animateEnabled,
                        onClick = onCycleEyeMode
                    )
                }
            }
            ClockStyle.MINIMAL_COMPACT -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0E1320).copy(alpha = 0.80f))
                        .border(0.9.dp, Color(0xFF38BDF8).copy(alpha = 0.44f), RoundedCornerShape(10.dp))
                        .clickable(onClick = onCycleEyeMode)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    KakashiEyeEmblem(
                        eyeMode = eyeMode,
                        size = 24.dp,
                        motionAllowed = animateEnabled
                    )
                    Text(
                        text = "$hourText:$minText",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = Color(0xFFF1F5F9)
                    )
                }
            }
            ClockStyle.EDITORIAL_STACK -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = hourText,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 58.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-2.0).sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = Color(0xFFF1F5F9)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    KakashiEyeEmblem(
                        eyeMode = eyeMode,
                        size = 42.dp,
                        motionAllowed = animateEnabled,
                        onClick = onCycleEyeMode
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = minText,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 58.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-2.0).sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = minuteTint
                        )
                        if (amPmText.isNotEmpty()) {
                            Text(
                                text = amPmText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp,
                                    fontSize = 9.5.sp
                                ),
                                color = Color(0xFFCBD5E1)
                            )
                        }
                    }
                }
            }
        }

        if (settings.showGreeting) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (eyeMode == KakashiEyeMode.NORMAL_SHARINGAN) activeQuote else eyeMode.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
                    letterSpacing = 1.5.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = when (eyeMode) {
                    KakashiEyeMode.NORMAL_SHARINGAN -> Color(0xFFCBD5E1).copy(alpha = 0.88f)
                    KakashiEyeMode.KAMUI_MANGEKYO -> Color(0xFFA78BFA)
                    KakashiEyeMode.DOUBLE_MANGEKYO_SUSANOO -> Color(0xFF38BDF8)
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
