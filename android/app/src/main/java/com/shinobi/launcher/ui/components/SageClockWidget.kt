package com.shinobi.launcher.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import com.shinobi.launcher.R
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shinobi.launcher.core.model.AnimationIntensity
import com.shinobi.launcher.core.model.ClockStyle
import com.shinobi.launcher.core.model.DeviceStatus
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.theme.resolve
import com.shinobi.launcher.theme.resolveMotivationalQuote
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TopStatusWidgetBar(
    settings: LauncherSettings,
    deviceStatus: DeviceStatus,
    modifier: Modifier = Modifier
) {
    val pack = LocalShinobiThemePack.current
    var now by remember { mutableStateOf(LocalDateTime.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            val millisToNextMinute = (60 - now.second) * 1000L
            delay(millisToNextMinute.coerceIn(1_000L, 60_000L))
        }
    }

    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault())
    }
    val chakraState = remember(deviceStatus.batteryPercent, deviceStatus.isCharging) {
        ChakraReserveState.fromBattery(
            batteryPercent = deviceStatus.batteryPercent,
            isCharging = deviceStatus.isCharging
        )
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (settings.showDateWidget) {
            Text(
                text = now.format(dateFormatter),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = pack.palette.textPrimary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 10.dp)
            )
        } else {
            Spacer(modifier = Modifier.width(1.dp))
        }

        if (settings.showBatteryWidget) {
            ChakraReserveWidget(
                state = chakraState,
                allowTransparency = settings.performanceMode.allowGlassBlur
            )
        }
    }
}

@Composable
fun SageClockWidget(
    settings: LauncherSettings,
    modifier: Modifier = Modifier
) {
    val pack = LocalShinobiThemePack.current
    var now by remember { mutableStateOf(LocalDateTime.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            val millisToNextMinute = (60 - now.second) * 1000L
            delay(millisToNextMinute.coerceIn(1_000L, 60_000L))
        }
    }

    val hourText = remember(now, settings.use24HourClock) {
        val pattern = if (settings.use24HourClock) "HH" else "hh"
        now.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
    }
    val minuteText = remember(now) {
        now.format(DateTimeFormatter.ofPattern("mm", Locale.getDefault()))
    }
    val periodText = remember(now, settings.use24HourClock) {
        if (settings.use24HourClock) "" else now.format(DateTimeFormatter.ofPattern("a", Locale.getDefault()))
    }

    val greeting = remember(now.hour, pack.themeId) {
        pack.greetingsByHour.firstOrNull {
            now.hour >= it.startHourInclusive && now.hour < it.endHourExclusive
        } ?: pack.greetingsByHour.first()
    }
    var quoteIndex by remember(pack.themeId) { mutableStateOf(0) }
    LaunchedEffect(pack.themeId, pack.motivationalQuotes.size, settings.animationIntensity, settings.performanceMode) {
        if (pack.motivationalQuotes.size <= 1) return@LaunchedEffect
        if (settings.animationIntensity == AnimationIntensity.OFF || !settings.performanceMode.allowAmbientParticles) {
            return@LaunchedEffect
        }
        while (true) {
            delay(120_000L)
            quoteIndex = (quoteIndex + 1) % pack.motivationalQuotes.size
        }
    }
    val activeQuote = remember(pack.themeId, quoteIndex, now.hour) {
        pack.resolveMotivationalQuote(rotationIndex = quoteIndex, fallbackHour = now.hour)
    }

    val hourColor = pack.palette.resolve(pack.clockSpec.hourColorRole)
    val minuteColor = pack.palette.resolve(pack.clockSpec.minuteColorRole)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (settings.clockStyle) {
            ClockStyle.EDITORIAL_STACK -> {
                Text(
                    text = hourText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 56.sp,
                        lineHeight = 52.sp,
                        fontFeatureSettings = "tnum",
                        letterSpacing = pack.clockSpec.letterSpacingSp.sp
                    ),
                    color = hourColor
                )
                Text(
                    text = minuteText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 56.sp,
                        lineHeight = 50.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                        letterSpacing = pack.clockSpec.letterSpacingSp.sp
                    ),
                    color = minuteColor
                )
                if (periodText.isNotEmpty()) {
                    Text(
                        text = periodText,
                        style = MaterialTheme.typography.labelSmall,
                        color = pack.palette.textMuted,
                        modifier = Modifier.padding(top = 1.dp)
                    )
                }
            }

            ClockStyle.CLASSIC_INLINE -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = hourText,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 54.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = hourColor
                    )
                    if (pack.clockSpec.dividerEmblem) {
                        Icon(
                            painter = painterResource(id = pack.assets.brandEmblemDrawable),
                            contentDescription = null,
                            tint = pack.palette.primaryAccent,
                            modifier = Modifier
                                .padding(horizontal = 8.dp)
                                .size(20.dp)
                        )
                    } else {
                        Text(
                            text = ":",
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 48.sp),
                            color = pack.palette.primaryAccent
                        )
                    }
                    Text(
                        text = minuteText,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 54.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = minuteColor
                    )
                }
            }

            ClockStyle.MINIMAL_COMPACT -> {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "$hourText:$minuteText",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = 42.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = hourColor
                    )
                    if (periodText.isNotEmpty()) {
                        Text(
                            text = periodText,
                            style = MaterialTheme.typography.labelMedium,
                            color = minuteColor,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }
            }
        }

        if (settings.showGreeting) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = activeQuote,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                color = pack.palette.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = greeting.subline,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = pack.palette.textSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
