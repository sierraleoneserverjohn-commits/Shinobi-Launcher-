package com.shinobi.launcher.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shinobi.launcher.R
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack

/**
 * Decoupled state model for the Chakra Reserve widget.
 *
 * Currently derived from the real Android battery level via [fromBattery].
 * Kept independent from the composable so a dedicated chakra/gameplay reserve
 * provider can be plugged in later without rewriting the UI component.
 */
data class ChakraReserveState(
    val percent: Int?,
    val isReplenishing: Boolean = false
) {
    val clampedFraction: Float
        get() = percent?.coerceIn(0, 100)?.div(100f) ?: 0f

    val displayPercentText: String
        get() = percent?.coerceIn(0, 100)?.let { "$it%" } ?: "--"

    companion object {
        fun fromBattery(batteryPercent: Int, isCharging: Boolean): ChakraReserveState {
            return ChakraReserveState(
                percent = batteryPercent.takeIf { it in 0..100 },
                isReplenishing = isCharging
            )
        }
    }
}

/**
 * Compact Naruto Sage Mode Chakra Reserve indicator widget.
 * Renders a dark translucent panel with a subtle golden-orange chakra glow,
 * clear CHAKRA RESERVE label, percentage readout, and smooth horizontal energy bar.
 *
 * When Android reports real charging (`isReplenishing == true`), smoothly animates a
 * traveling golden-orange energy sheen and subtle aura pulse — stopping immediately on unplug.
 */
@Composable
fun ChakraReserveWidget(
    state: ChakraReserveState,
    allowTransparency: Boolean = true,
    modifier: Modifier = Modifier
) {
    val palette = LocalShinobiThemePack.current.palette
    val animatedFill by animateFloatAsState(
        targetValue = state.clampedFraction,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "chakra_reserve_fill"
    )

    val chargePulse: Float
    val chargeSheen: Float
    if (state.isReplenishing) {
        val infiniteTransition = rememberInfiniteTransition(label = "chakra_charging")
        val pulse by infiniteTransition.animateFloat(
            initialValue = 0.0f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1_350, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "chakra_pulse"
        )
        val sheen by infiniteTransition.animateFloat(
            initialValue = -0.35f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1_650, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "chakra_sheen"
        )
        chargePulse = pulse
        chargeSheen = sheen
    } else {
        chargePulse = 0f
        chargeSheen = -1f
    }

    val containerShape = RoundedCornerShape(14.dp)
    val trackShape = RoundedCornerShape(4.dp)
    val containerAlpha = if (allowTransparency) 0.68f else 0.90f
    val borderColor = if (state.isReplenishing) {
        palette.secondaryAccent.copy(alpha = 0.42f + chargePulse * 0.34f)
    } else {
        palette.secondaryAccent.copy(alpha = 0.28f)
    }
    val glowColor = palette.secondaryAccent.copy(
        alpha = if (state.isReplenishing) 0.22f + chargePulse * 0.22f else 0.17f
    )
    val warmCoreColor = palette.primaryAccent.copy(
        alpha = if (state.isReplenishing) 0.20f + chargePulse * 0.16f else 0.20f
    )
    val barGradient = Brush.horizontalGradient(
        0.0f to palette.primaryAccent,
        0.60f to palette.secondaryAccent,
        1.0f to Color(0xFFFFE59E)
    )

    Surface(
        modifier = modifier
            .widthIn(min = 148.dp, max = 192.dp)
            .clip(containerShape),
        shape = containerShape,
        color = palette.surfaceGlass.copy(alpha = containerAlpha),
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color.Transparent,
                        1.0f to palette.secondaryAccent.copy(
                            alpha = if (state.isReplenishing) 0.08f + chargePulse * 0.08f else 0.05f
                        )
                    )
                )
                .padding(horizontal = 11.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (state.isReplenishing) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_ui_battery_charging),
                            contentDescription = "Replenishing chakra",
                            tint = Color(0xFFFFDF8A).copy(alpha = 0.72f + chargePulse * 0.28f),
                            modifier = Modifier.size(11.dp)
                        )
                    }
                    Text(
                        text = "CHAKRA RESERVE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            lineHeight = 11.sp,
                            letterSpacing = 0.75.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = palette.textSecondary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                Text(
                    text = state.displayPercentText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (state.isReplenishing) Color(0xFFFFDF8A) else palette.textPrimary,
                    maxLines = 1,
                    softWrap = false
                )
            }

            // Horizontal chakra-energy bar with golden-orange halo and live charging sheen
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .drawBehind {
                        if (animatedFill > 0.01f) {
                            val glowWidth = (size.width * animatedFill).coerceAtLeast(size.height)
                            drawRoundRect(
                                color = glowColor,
                                topLeft = Offset(0f, -2.dp.toPx()),
                                size = Size(glowWidth, size.height + 4.dp.toPx()),
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                            )
                            drawRoundRect(
                                color = warmCoreColor,
                                topLeft = Offset(0f, -1.dp.toPx()),
                                size = Size(glowWidth, size.height + 2.dp.toPx()),
                                cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                            )
                        }
                    }
                    .clip(trackShape)
                    .background(palette.backgroundDeep.copy(alpha = 0.80f))
            ) {
                if (animatedFill > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedFill)
                            .clip(trackShape)
                            .background(barGradient)
                            .drawWithContent {
                                drawContent()
                                if (state.isReplenishing && chargeSheen > -0.35f) {
                                    val sheenWidth = (size.width * 0.42f).coerceAtLeast(18.dp.toPx())
                                    val centerX = size.width * chargeSheen
                                    drawRect(
                                        brush = Brush.horizontalGradient(
                                            0.0f to Color.Transparent,
                                            0.5f to Color(0xFFFFFDF0).copy(alpha = 0.68f),
                                            1.0f to Color.Transparent,
                                            startX = centerX - sheenWidth / 2f,
                                            endX = centerX + sheenWidth / 2f
                                        )
                                    )
                                }
                            }
                    )
                }
            }
        }
    }
}
