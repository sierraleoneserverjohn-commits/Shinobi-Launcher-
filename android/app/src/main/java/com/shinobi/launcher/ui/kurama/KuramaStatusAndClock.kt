package com.shinobi.launcher.ui.kurama

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
 * Top Area — Kurama Status Bar.
 * Distinct crimson-gold compact date badge + fiery Chakra Reserve gauge driven by real
 * Android BatteryManager readings and charging state.
 */
@Composable
fun KuramaStatusBar(
    settings: LauncherSettings,
    deviceStatus: DeviceStatus,
    animateEnabled: Boolean,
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
                    .background(Color(0xFF14090A).copy(alpha = 0.72f))
                    .border(
                        width = 0.8.dp,
                        color = Color(0xFFFFB627).copy(alpha = 0.30f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 9.dp, vertical = 5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFFC92820))
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.9.sp
                    ),
                    color = Color(0xFFFFF5EB),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Spacer(modifier = Modifier.width(8.dp))
        }

        if (settings.showBatteryWidget) {
            KuramaChakraReserveGauge(
                batteryPercent = deviceStatus.batteryPercent,
                isCharging = deviceStatus.isCharging,
                animateEnabled = animateEnabled
            )
        }
    }
}

@Composable
private fun KuramaChakraReserveGauge(
    batteryPercent: Int,
    isCharging: Boolean,
    animateEnabled: Boolean
) {
    val validPercent = batteryPercent.takeIf { it in 0..100 }
    val fillFraction by animateFloatAsState(
        targetValue = (validPercent ?: 0) / 100f,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "kurama_chakra_fill"
    )
    val shouldAnimateCharge = isCharging && animateEnabled

    val pulse: Float
    val waveX: Float
    if (shouldAnimateCharge) {
        val transition = rememberInfiniteTransition(label = "kurama_charge")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1_050, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "kurama_charge_pulse"
        )
        val w by transition.animateFloat(
            initialValue = -0.35f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(1_400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "kurama_charge_wave"
        )
        pulse = p
        waveX = w
    } else {
        pulse = 0f
        waveX = -1f
    }

    val shape = RoundedCornerShape(8.dp)
    val borderColor = if (isCharging) {
        Color(0xFFFFB627).copy(alpha = 0.58f + pulse * 0.36f)
    } else {
        Color(0xFFC92820).copy(alpha = 0.52f)
    }

    Column(
        modifier = Modifier
            .widthIn(min = 132.dp, max = 168.dp)
            .clip(shape)
            .background(Color(0xFF140809).copy(alpha = 0.80f))
            .border(width = 1.dp, color = borderColor, shape = shape)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                if (isCharging) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_ui_battery_charging),
                        contentDescription = "Charging Kurama reserve",
                        tint = Color(0xFFFFE184).copy(alpha = 0.78f + pulse * 0.22f),
                        modifier = Modifier.size(11.dp)
                    )
                }
                Text(
                    text = if (isCharging) "SURGING" else "CHAKRA",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.1.sp
                    ),
                    color = if (isCharging) Color(0xFFFFE184) else Color(0xFFFFB627),
                    maxLines = 1
                )
            }
            Text(
                text = validPercent?.let { "$it%" } ?: "--",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = Color(0xFFFFF5EB)
            )
        }

        // Fiery crimson -> chakra orange -> molten gold energy meter
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color(0xFF280D0D))
        ) {
            if (fillFraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fillFraction)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            Brush.horizontalGradient(
                                0.0f to Color(0xFF8B1410),
                                0.36f to Color(0xFFC92820),
                                0.72f to Color(0xFFF26419),
                                1.0f to Color(0xFFFFD166)
                            )
                        )
                        .drawWithContent {
                            drawContent()
                            if (shouldAnimateCharge && waveX > -0.35f) {
                                val sheenW = (size.width * 0.45f).coerceAtLeast(18.dp.toPx())
                                val cx = size.width * waveX
                                drawRect(
                                    brush = Brush.horizontalGradient(
                                        0f to Color.Transparent,
                                        0.5f to Color(0xFFFFF6D6).copy(alpha = 0.85f),
                                        1f to Color.Transparent,
                                        startX = cx - sheenW / 2f,
                                        endX = cx + sheenW / 2f
                                    )
                                )
                            }
                        }
                )
            }
        }
    }
}

/**
 * Clock Area — Nine-Tails Clock.
 *
 * Completely distinct from Sage Mode's stacked editorial block:
 * wide crisp white-and-molten-gold digital typography split by a subtle pulsing
 * Kurama vertical-slit eye emblem, anchored cleanly in the upper obsidian sky.
 */
@Composable
fun NineTailsClockWidget(
    settings: LauncherSettings,
    animateEnabled: Boolean,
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

    val hourFormat = remember(settings.use24HourClock) {
        SimpleDateFormat(if (settings.use24HourClock) "HH" else "hh", Locale.getDefault())
    }
    val minuteFormat = remember { SimpleDateFormat("mm", Locale.getDefault()) }
    val amPmFormat = remember { SimpleDateFormat("a", Locale.getDefault()) }

    val hourStr = hourFormat.format(now)
    val minuteStr = minuteFormat.format(now)
    val amPmStr = amPmFormat.format(now).uppercase(Locale.getDefault())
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
    val greetingLine = remember(currentHour, pack.themeId, quoteIndex) {
        pack.resolveMotivationalQuote(rotationIndex = quoteIndex, fallbackHour = currentHour)
    }

    val eyePulse = if (animateEnabled) {
        val transition = rememberInfiniteTransition(label = "kurama_eye")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2_800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "kurama_eye_glow"
        )
        p
    } else {
        0.3f
    }

    val digitSize = when (settings.clockStyle) {
        ClockStyle.MINIMAL_COMPACT -> 38.sp
        ClockStyle.CLASSIC_INLINE -> 52.sp
        ClockStyle.EDITORIAL_STACK -> 56.sp
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = hourStr,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = digitSize,
                    lineHeight = digitSize,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1.5).sp,
                    fontFeatureSettings = "tnum"
                ),
                color = Color(0xFFFFF5EB)
            )

            // Signature Kurama vertical-slit eye emblem divider
            Canvas(modifier = Modifier.size(width = 24.dp, height = 34.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                // Outer chakra halo
                drawCircle(
                    brush = Brush.radialGradient(
                        0f to Color(0xFFC92820).copy(alpha = 0.42f + eyePulse * 0.34f),
                        0.65f to Color(0xFFF26419).copy(alpha = 0.16f + eyePulse * 0.16f),
                        1f to Color.Transparent,
                        center = Offset(cx, cy),
                        radius = size.minDimension * 0.85f
                    ),
                    center = Offset(cx, cy),
                    radius = size.minDimension * 0.85f
                )
                // Almond iris ring
                val eyePath = Path().apply {
                    moveTo(2f, cy)
                    quadraticTo(cx, cy - 11.dp.toPx(), size.width - 2f, cy)
                    quadraticTo(cx, cy + 11.dp.toPx(), 2f, cy)
                    close()
                }
                drawPath(
                    path = eyePath,
                    color = Color(0xFFC92820).copy(alpha = 0.85f)
                )
                drawPath(
                    path = eyePath,
                    color = Color(0xFFFFB627).copy(alpha = 0.65f + eyePulse * 0.30f),
                    style = Stroke(width = 1.4.dp.toPx())
                )
                // Vertical fox slit pupil
                val slitPath = Path().apply {
                    moveTo(cx, cy - 7.dp.toPx())
                    quadraticTo(cx + 2.8.dp.toPx(), cy, cx, cy + 7.dp.toPx())
                    quadraticTo(cx - 2.8.dp.toPx(), cy, cx, cy - 7.dp.toPx())
                    close()
                }
                drawPath(path = slitPath, color = Color(0xFF0A0303))
            }

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = minuteStr,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = digitSize,
                        lineHeight = digitSize,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1.5).sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = Color(0xFFFFB627)
                )
                if (!settings.use24HourClock) {
                    Text(
                        text = amPmStr,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp
                        ),
                        color = Color(0xFFE84A38),
                        modifier = Modifier.padding(start = 4.dp, bottom = 7.dp)
                    )
                }
            }
        }

        if (settings.showGreeting) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, Color(0xFFC92820))
                            )
                        )
                )
                Text(
                    text = greetingLine.uppercase(Locale.getDefault()),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.5.sp
                    ),
                    color = Color(0xFFE8CBB8)
                )
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFC92820), Color.Transparent)
                            )
                        )
                )
            }
        }
    }
}
