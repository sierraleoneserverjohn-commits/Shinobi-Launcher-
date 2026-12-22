package com.shinobi.launcher.ui.jiraiya

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shinobi.launcher.R

/**
 * Unique Jiraiya Ninja-Scroll Navigation Bar.
 *
 * Designed specifically around Mount Myoboku's legendary red summoning scroll:
 * rolled dark-charcoal & crimson scroll handles framing a warm ivory parchment strip
 * with deep crimson seal trim and glowing orange chakra indicators.
 * Distinct from Itachi's Sharingan ring, Minato's Flying Raijin bar, and Sasuke's Shadow arc.
 */
@Composable
fun JiraiyaScrollNav(
    sageModeActive: Boolean,
    hapticsEnabled: Boolean,
    onAppsClick: () -> Unit,
    onMusicClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onToggleSageMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    fun trigger(action: () -> Unit) {
        if (hapticsEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        action()
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(62.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left rolled scroll endcap (dark charcoal wood + deep crimson rim + gold pin)
        ScrollRollerCap(isLeft = true, sageModeActive = sageModeActive)

        // Warm parchment-ivory & dark-ink ninja scroll body
        Box(
            modifier = Modifier
                .weight(1f)
                .height(50.dp)
                .background(
                    brush = Brush.verticalGradient(
                        0.0f to Color(0xFFFAF3E0),
                        0.55f to Color(0xFFF0E1C6),
                        1.0f to Color(0xFFDEC8A3)
                    )
                )
                .border(
                    width = 1.4.dp,
                    color = Color(0xFF991B1B)
                )
        ) {
            // Subtle inner crimson calligraphy border rule
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .align(Alignment.TopCenter)
                    .background(Color(0xFF991B1B).copy(alpha = 0.72f))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .align(Alignment.BottomCenter)
                    .background(Color(0xFF991B1B).copy(alpha = 0.72f))
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ScrollNavItem(
                    label = "Apps",
                    iconRes = R.drawable.ic_emblem_oil_mark,
                    onClick = { trigger(onAppsClick) },
                    modifier = Modifier.weight(1f)
                )
                ScrollNavItem(
                    label = "Music",
                    iconRes = R.drawable.ic_emblem_giant_rasengan,
                    onClick = { trigger(onMusicClick) },
                    modifier = Modifier.weight(1f)
                )

                // Center crimson wax-seal Sage Mode toggle button
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.radialGradient(
                                0.0f to if (sageModeActive) Color(0xFFEA580C) else Color(0xFF991B1B),
                                1.0f to Color(0xFF3E0A0A)
                            )
                        )
                        .border(
                            width = 1.5.dp,
                            color = if (sageModeActive) Color(0xFFF59E0B) else Color(0xFF231311),
                            shape = CircleShape
                        )
                        .clickable { trigger(onToggleSageMode) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "油",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        ),
                        color = Color(0xFFFAF3E0)
                    )
                }

                ScrollNavItem(
                    label = "Gallery",
                    iconRes = R.drawable.ic_emblem_scroll,
                    onClick = { trigger(onGalleryClick) },
                    modifier = Modifier.weight(1f)
                )
                ScrollNavItem(
                    label = "Settings",
                    iconRes = R.drawable.ic_emblem_settings_gear,
                    onClick = { trigger(onSettingsClick) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Right rolled scroll endcap
        ScrollRollerCap(isLeft = false, sageModeActive = sageModeActive)
    }
}

@Composable
private fun ScrollRollerCap(
    isLeft: Boolean,
    sageModeActive: Boolean
) {
    val capShape = if (isLeft) {
        RoundedCornerShape(topStart = 9.dp, bottomStart = 9.dp, topEnd = 3.dp, bottomEnd = 3.dp)
    } else {
        RoundedCornerShape(topStart = 3.dp, bottomStart = 3.dp, topEnd = 9.dp, bottomEnd = 9.dp)
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (isLeft) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(22.dp)
                    .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp))
                    .background(if (sageModeActive) Color(0xFFF59E0B) else Color(0xFFD9A648))
            )
        }
        Box(
            modifier = Modifier
                .width(13.dp)
                .height(60.dp)
                .clip(capShape)
                .background(
                    brush = Brush.verticalGradient(
                        0.0f to Color(0xFF2B1312),
                        0.28f to Color(0xFF991B1B),
                        0.55f to Color(0xFF450A0A),
                        1.0f to Color(0xFF1A0C0B)
                    )
                )
                .border(
                    width = 1.dp,
                    color = if (sageModeActive) Color(0xFFF59E0B).copy(alpha = 0.85f) else Color(0xFFEA580C).copy(alpha = 0.52f),
                    shape = capShape
                )
        )
        if (!isLeft) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(22.dp)
                    .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                    .background(if (sageModeActive) Color(0xFFF59E0B) else Color(0xFFD9A648))
            )
        }
    }
}

@Composable
private fun ScrollNavItem(
    label: String,
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            tint = Color(0xFF7F1D1D),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp,
                letterSpacing = 0.2.sp
            ),
            color = Color(0xFF1F1311),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
