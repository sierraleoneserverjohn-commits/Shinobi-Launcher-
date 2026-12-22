package com.shinobi.launcher.ui.minato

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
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
 * Geometric Hiraishin / Flying Raijin kunai-and-seal emblem rendered crisply in Canvas.
 * Glows in Hokage gold (#F5C542 / #FFD84D) with subtle electric-blue pulse highlights.
 */
@Composable
fun HiraishinSealCrest(
    size: Dp,
    intensity: AnimationIntensity,
    animateEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val active = animateEnabled && intensity != AnimationIntensity.OFF
    val haloRot: Float
    val pulse: Float
    if (active) {
        val transition = rememberInfiniteTransition(label = "minato_hiraishin_crest")
        val rot by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "hiraishin_halo_rot"
        )
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2_400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "hiraishin_glow_pulse"
        )
        haloRot = rot
        pulse = p
    } else {
        haloRot = 0f
        pulse = 0.35f
    }

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val r = this.size.minDimension * 0.48f

        // Golden Yellow Flash aura
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to Color(0xFFFFD84D).copy(alpha = 0.32f + pulse * 0.24f),
                0.65f to Color(0xFFF5C542).copy(alpha = 0.14f + pulse * 0.10f),
                1.0f to Color.Transparent,
                center = center,
                radius = r * 1.15f
            ),
            center = center,
            radius = r * 1.15f
        )

        // Rotating Hiraishin seal track
        rotate(degrees = haloRot, pivot = center) {
            drawCircle(
                color = Color(0xFFF5C542).copy(alpha = 0.45f + pulse * 0.25f),
                radius = r * 0.88f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            // Subtle opposing electric-blue ticks on ring
            repeat(2) { idx ->
                val deg = idx * 180f
                val rad = Math.toRadians(deg.toDouble())
                val ox = center.x + (kotlin.math.cos(rad) * r * 0.88f).toFloat()
                val oy = center.y + (kotlin.math.sin(rad) * r * 0.88f).toFloat()
                drawCircle(
                    color = Color(0xFF38BDF8).copy(alpha = 0.85f),
                    radius = r * 0.09f,
                    center = Offset(ox, oy)
                )
            }
        }

        // Upright three-pronged Flying Raijin Kunai silhouette inside crest
        val k = r * 0.72f
        val kunai = Path().apply {
            moveTo(center.x, center.y - k * 0.90f)
            lineTo(center.x + k * 0.28f, center.y - k * 0.22f)
            lineTo(center.x + k * 0.62f, center.y - k * 0.32f)
            lineTo(center.x + k * 0.34f, center.y + k * 0.12f)
            lineTo(center.x + k * 0.15f, center.y + k * 0.20f)
            lineTo(center.x + k * 0.15f, center.y + k * 0.56f)
            lineTo(center.x - k * 0.15f, center.y + k * 0.56f)
            lineTo(center.x - k * 0.15f, center.y + k * 0.20f)
            lineTo(center.x - k * 0.34f, center.y + k * 0.12f)
            lineTo(center.x - k * 0.62f, center.y - k * 0.32f)
            lineTo(center.x - k * 0.28f, center.y - k * 0.22f)
            close()
        }
        drawPath(
            path = kunai,
            color = Color(0xFFFFD84D)
        )
        drawPath(
            path = kunai,
            color = Color(0xFFF8FAFC).copy(alpha = 0.75f),
            style = Stroke(width = 0.7.dp.toPx(), join = StrokeJoin.Round)
        )
        drawCircle(
            color = Color(0xFFF5C542),
            radius = k * 0.16f,
            center = Offset(center.x, center.y + k * 0.74f),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

/**
 * Top Area — Minato Hokage Status Bar.
 * Clean obsidian-gold date capsule paired with a gold & electric-blue battery reserve chip.
 */
@Composable
fun MinatoStatusBar(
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
                    .background(Color(0xFF121620).copy(alpha = 0.82f))
                    .border(
                        width = 0.8.dp,
                        color = Color(0xFFF5C542).copy(alpha = 0.45f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 9.dp, vertical = 5.dp)
            ) {
                HiraishinSealCrest(
                    size = 14.dp,
                    intensity = settings.minatoEffectIntensity,
                    animateEnabled = animateEnabled
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.9.sp
                    ),
                    color = Color(0xFFE2E8F0),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Spacer(modifier = Modifier.width(8.dp))
        }

        if (settings.showBatteryWidget) {
            MinatoBatteryReserveChip(
                batteryPercent = deviceStatus.batteryPercent,
                isCharging = deviceStatus.isCharging,
                animateEnabled = animateEnabled
            )
        }
    }
}

@Composable
private fun MinatoBatteryReserveChip(
    batteryPercent: Int,
    isCharging: Boolean,
    animateEnabled: Boolean
) {
    val validPercent = batteryPercent.takeIf { it in 0..100 }
    val fillFraction by animateFloatAsState(
        targetValue = (validPercent ?: 0) / 100f,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "minato_battery_fill"
    )
    val pulse = if (isCharging && animateEnabled) {
        val transition = rememberInfiniteTransition(label = "minato_charge")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1_100, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "minato_charge_pulse"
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
            .background(Color(0xFF121620).copy(alpha = 0.82f))
            .border(
                width = 0.8.dp,
                color = if (isCharging) Color(0xFF38BDF8).copy(alpha = 0.70f + pulse * 0.25f)
                else Color(0xFFF5C542).copy(alpha = 0.42f),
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
                tint = Color(0xFFFFD84D),
                modifier = Modifier.size(11.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF5C542))
            )
        }

        Box(
            modifier = Modifier
                .width(34.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xFF1F2737))
        ) {
            if (fillFraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fillFraction)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            Brush.horizontalGradient(
                                0f to Color(0xFF38BDF8),
                                0.55f to Color(0xFFF5C542),
                                1f to Color(0xFFFFD84D)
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
            color = Color(0xFFF8FAFC)
        )
    }
}

/**
 * Center-Top Clock Area — Fourth Hokage Digital Timepiece.
 * Crisp white hours, rotating Hiraishin kunai seal emblem divider, warm Hokage gold minutes,
 * and glowing golden whisper underline so Minato's face remains completely clear below.
 */
@Composable
fun MinatoHokageClock(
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

    val sealSize = when (settings.clockStyle) {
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
                color = Color(0xFFF8FAFC)
            )

            HiraishinSealCrest(
                size = sealSize,
                intensity = settings.minatoEffectIntensity,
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
                    color = Color(0xFFFFD84D)
                )
                if (!settings.use24HourClock) {
                    Text(
                        text = amPmStr,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        ),
                        color = Color(0xFF38BDF8),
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
                        .width(22.dp)
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, Color(0xFFF5C542))
                            )
                        )
                )
                Text(
                    text = greetingLine.uppercase(Locale.getDefault()),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.5.sp
                    ),
                    color = Color(0xFFE2E8F0),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .width(22.dp)
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFF5C542), Color.Transparent)
                            )
                        )
                )
            }
        }
    }
}
