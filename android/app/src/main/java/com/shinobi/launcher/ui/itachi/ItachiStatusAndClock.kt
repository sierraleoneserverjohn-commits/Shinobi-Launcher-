package com.shinobi.launcher.ui.itachi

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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shinobi.launcher.R
import com.shinobi.launcher.core.model.AnimationIntensity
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
 * Animated geometric Mangekyō Sharingan wheel rendered cleanly in Canvas.
 * Rotates smoothly and pulses its controlled crimson glow according to
 * [intensity] and [animateEnabled].
 */
@Composable
fun MangekyoSharinganCrest(
    size: Dp,
    intensity: AnimationIntensity,
    animateEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val shouldSpin = animateEnabled && intensity != AnimationIntensity.OFF
    val spinDurationMs = when (intensity) {
        AnimationIntensity.OFF -> 20_000
        AnimationIntensity.SUBTLE -> 14_000
        AnimationIntensity.BALANCED -> 9_000
        AnimationIntensity.CINEMATIC -> 5_500
    }

    val angle: Float
    val glowPulse: Float
    if (shouldSpin) {
        val transition = rememberInfiniteTransition(label = "itachi_mangekyo")
        val rot by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = spinDurationMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "itachi_mangekyo_spin"
        )
        val pulse by transition.animateFloat(
            initialValue = 0.0f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2_600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "itachi_mangekyo_glow"
        )
        angle = rot
        glowPulse = pulse
    } else {
        angle = 0f
        glowPulse = 0.30f
    }

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val outerR = this.size.minDimension * 0.48f

        // Soft controlled crimson aura halo
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to Color(0xFFD92738).copy(alpha = 0.30f + glowPulse * 0.25f),
                0.65f to Color(0xFFA8172D).copy(alpha = 0.14f + glowPulse * 0.12f),
                1.0f to Color.Transparent,
                center = center,
                radius = outerR * 1.12f
            ),
            center = center,
            radius = outerR * 1.12f
        )

        // Deep obsidian outer eye rim
        drawCircle(
            color = Color(0xFF08090D),
            radius = outerR * 0.88f,
            center = center
        )

        // Crimson iris radial shading (#480C18 -> #A8172D -> #D92738)
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to Color(0xFFD92738),
                0.55f to Color(0xFFA8172D),
                1.0f to Color(0xFF480C18),
                center = center,
                radius = outerR * 0.78f
            ),
            radius = outerR * 0.78f,
            center = center
        )

        // Subtle outer Sharingan ring
        drawCircle(
            color = Color(0xFFD92738).copy(alpha = 0.70f + glowPulse * 0.25f),
            radius = outerR * 0.82f,
            center = center,
            style = Stroke(width = 1.2.dp.toPx())
        )

        // 3-blade curved Mangekyō pinwheel rotated continuously
        val bladeRadius = outerR * 0.74f
        rotate(degrees = angle, pivot = center) {
            repeat(3) { index ->
                rotate(degrees = index * 120f, pivot = center) {
                    val blade = Path().apply {
                        moveTo(center.x, center.y)
                        cubicTo(
                            center.x + bladeRadius * 0.18f,
                            center.y - bladeRadius * 0.56f,
                            center.x + bladeRadius * 0.66f,
                            center.y - bladeRadius * 0.74f,
                            center.x + bladeRadius * 0.84f,
                            center.y - bladeRadius * 0.48f
                        )
                        cubicTo(
                            center.x + bladeRadius * 0.48f,
                            center.y - bladeRadius * 0.22f,
                            center.x + bladeRadius * 0.22f,
                            center.y - bladeRadius * 0.08f,
                            center.x,
                            center.y
                        )
                        close()
                    }
                    drawPath(path = blade, color = Color(0xFF08090D))
                }
            }

            // Inner orbital Sharingan hairline ring
            drawCircle(
                color = Color(0xFF08090D).copy(alpha = 0.85f),
                radius = outerR * 0.46f,
                center = center,
                style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // Center pupil with pinpoint crimson highlight
        drawCircle(
            color = Color(0xFF08090D),
            radius = outerR * 0.19f,
            center = center
        )
        drawCircle(
            color = Color(0xFFD92738).copy(alpha = 0.78f + glowPulse * 0.22f),
            radius = outerR * 0.19f,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )
        drawCircle(
            color = Color(0xFFD92738),
            radius = outerR * 0.06f,
            center = center
        )
    }
}

/**
 * Top Area — Itachi Status Bar.
 * Subtle charcoal-obsidian capsule with Sharingan indicator dot, quiet date display,
 * and minimal battery / system reserve indicator without duplicating system-bar clutter.
 */
@Composable
fun ItachiStatusBar(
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
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF17171D).copy(alpha = 0.80f))
                    .border(
                        width = 0.8.dp,
                        color = Color(0xFFA8172D).copy(alpha = 0.44f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 9.dp, vertical = 5.dp)
            ) {
                MangekyoSharinganCrest(
                    size = 13.dp,
                    intensity = settings.itachiSharinganIntensity,
                    animateEnabled = animateEnabled
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.9.sp
                    ),
                    color = Color(0xFFB7A9A0),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Spacer(modifier = Modifier.width(8.dp))
        }

        if (settings.showBatteryWidget) {
            ItachiMinimalBatteryChip(
                batteryPercent = deviceStatus.batteryPercent,
                isCharging = deviceStatus.isCharging,
                animateEnabled = animateEnabled
            )
        }
    }
}

@Composable
private fun ItachiMinimalBatteryChip(
    batteryPercent: Int,
    isCharging: Boolean,
    animateEnabled: Boolean
) {
    val validPercent = batteryPercent.takeIf { it in 0..100 }
    val fillFraction by animateFloatAsState(
        targetValue = (validPercent ?: 0) / 100f,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "itachi_battery_fill"
    )
    val pulse = if (isCharging && animateEnabled) {
        val transition = rememberInfiniteTransition(label = "itachi_charge")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1_200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "itachi_charge_pulse"
        )
        p
    } else {
        0f
    }

    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .widthIn(min = 96.dp)
            .clip(shape)
            .background(Color(0xFF17171D).copy(alpha = 0.80f))
            .border(
                width = 0.8.dp,
                color = if (isCharging) Color(0xFFD92738).copy(alpha = 0.65f + pulse * 0.25f)
                else Color(0xFFA8172D).copy(alpha = 0.36f),
                shape = shape
            )
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (isCharging) {
            Icon(
                painter = painterResource(id = R.drawable.ic_ui_battery_charging),
                contentDescription = "Charging",
                tint = Color(0xFFD92738),
                modifier = Modifier.size(11.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFA8172D))
            )
        }

        // Compact crimson reserve bar
        Box(
            modifier = Modifier
                .width(34.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xFF281217))
        ) {
            if (fillFraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fillFraction)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            Brush.horizontalGradient(
                                0f to Color(0xFF480C18),
                                0.55f to Color(0xFFA8172D),
                                1f to Color(0xFFD92738)
                            )
                        )
                )
            }
        }

        Text(
            text = validPercent?.let { "$it%" } ?: "--",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = Color(0xFFF3EEEC)
        )
    }
}

/**
 * Center-Top Clock Area — Mangekyō Digital Timepiece.
 * Refined alabaster & blood-red typography integrated with the rotating Mangekyō Sharingan crest,
 * obsidian shadows, and silver-ash whisper line.
 */
@Composable
fun ItachiMangekyoClock(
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

    val digitSize = when (settings.clockStyle) {
        ClockStyle.MINIMAL_COMPACT -> 40.sp
        ClockStyle.CLASSIC_INLINE -> 50.sp
        ClockStyle.EDITORIAL_STACK -> 56.sp
    }

    val sharinganSize = when (settings.clockStyle) {
        ClockStyle.MINIMAL_COMPACT -> 24.dp
        ClockStyle.CLASSIC_INLINE -> 28.dp
        ClockStyle.EDITORIAL_STACK -> 32.dp
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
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
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-1.6).sp,
                    fontFeatureSettings = "tnum"
                ),
                color = Color(0xFFF3EEEC)
            )

            // Rotating Mangekyō Sharingan crest centered cleanly in the clock
            MangekyoSharinganCrest(
                size = sharinganSize,
                intensity = settings.itachiSharinganIntensity,
                animateEnabled = animateEnabled
            )

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = minuteStr,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = digitSize,
                        lineHeight = digitSize,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-1.6).sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = Color(0xFFD92738)
                )
                if (!settings.use24HourClock) {
                    Text(
                        text = amPmStr,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        ),
                        color = Color(0xFFB7A9A0),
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
                        .width(20.dp)
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, Color(0xFFA8172D))
                            )
                        )
                )
                Text(
                    text = greetingLine.uppercase(Locale.getDefault()),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.6.sp
                    ),
                    color = Color(0xFFB7A9A0),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFA8172D), Color.Transparent)
                            )
                        )
                )
            }
        }
    }
}
