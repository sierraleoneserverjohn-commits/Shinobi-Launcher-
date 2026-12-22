package com.shinobi.launcher.ui.jiraiya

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
 * Top warm charcoal-ivory-crimson status bar for Jiraiya Edition.
 * Displays date pill with Mount Myoboku oil seal + golden chakra battery gauge.
 */
@Composable
fun JiraiyaStatusBar(
    settings: LauncherSettings,
    deviceStatus: DeviceStatus,
    sageModeActive: Boolean,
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
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1B1210).copy(alpha = 0.86f))
                    .border(
                        width = 0.9.dp,
                        color = if (sageModeActive) Color(0xFFF59E0B).copy(alpha = 0.72f) else Color(0xFFEA580C).copy(alpha = 0.45f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 9.dp, vertical = 5.dp)
            ) {
                OilSealCrest(
                    size = 13.dp,
                    tint = if (sageModeActive) Color(0xFFF59E0B) else Color(0xFFEA580C),
                    accent = Color(0xFFFAF3E0)
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.9.sp,
                        fontSize = 10.sp
                    ),
                    color = Color(0xFFFAF3E0),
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
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1B1210).copy(alpha = 0.86f))
                    .border(
                        width = 0.9.dp,
                        color = Color(0xFF991B1B).copy(alpha = 0.58f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 9.dp, vertical = 5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(26.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF2D1B17))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(pct / 100f)
                            .height(6.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFEA580C), Color(0xFFF59E0B))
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
                    color = Color(0xFFFAF3E0),
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Toad Sage Timepiece with interactive Toad Sage Mode eye toggle.
 * Tapping the glowing orange eye emblem smoothly activates/deactivates Sage Mode illumination.
 */
@Composable
fun JiraiyaSageClock(
    settings: LauncherSettings,
    sageModeActive: Boolean,
    animateEnabled: Boolean,
    onToggleSageMode: () -> Unit,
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
        targetValue = if (sageModeActive) Color(0xFFF59E0B) else Color(0xFFEA580C),
        animationSpec = tween(420),
        label = "jiraiyaClockMinute"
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
                    modifier = Modifier.clickable(onClick = onToggleSageMode)
                ) {
                    Text(
                        text = "$hourText:$minText",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-1.2).sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = Color(0xFFFAF3E0)
                    )
                    ToadSageEyeCrest(
                        size = 38.dp,
                        sageModeActive = sageModeActive,
                        motionAllowed = animateEnabled,
                        onClick = onToggleSageMode
                    )
                }
            }
            ClockStyle.MINIMAL_COMPACT -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF1B1210).copy(alpha = 0.78f))
                        .border(0.9.dp, Color(0xFFEA580C).copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .clickable(onClick = onToggleSageMode)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    ToadSageEyeCrest(
                        size = 24.dp,
                        sageModeActive = sageModeActive,
                        motionAllowed = animateEnabled
                    )
                    Text(
                        text = "$hourText:$minText",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = Color(0xFFFAF3E0)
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
                        color = Color(0xFFFAF3E0)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    ToadSageEyeCrest(
                        size = 44.dp,
                        sageModeActive = sageModeActive,
                        motionAllowed = animateEnabled,
                        onClick = onToggleSageMode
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
                                color = Color(0xFFE7D8C0)
                            )
                        }
                    }
                }
            }
        }

        if (settings.showGreeting) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (sageModeActive) "SAGE MODE · MOUNT MYOBOKU AWAKENED" else activeQuote,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
                    letterSpacing = 1.5.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = if (sageModeActive) Color(0xFFF59E0B) else Color(0xFFE7D8C0).copy(alpha = 0.88f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
