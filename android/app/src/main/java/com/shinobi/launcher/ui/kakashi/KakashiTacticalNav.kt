package com.shinobi.launcher.ui.kakashi

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shinobi.launcher.R

/**
 * Unique Kakashi Hatake navigation system:
 * An asymmetric ANBU Tactical Blade Strip with chamfered silver-obsidian cut corners,
 * a glowing electric-blue Raikiri top rail, and an integrated Sharingan/Kamui mode key.
 *
 * Distinct from:
 *  - Itachi (floating radial Sharingan ring)
 *  - Minato (flat Kunai diamond bar)
 *  - Sasuke (curved obsidian Susanoo arc)
 *  - Jiraiya (rolled ivory/crimson ninja scroll)
 */
@Composable
fun KakashiTacticalNav(
    eyeMode: KakashiEyeMode,
    hapticsEnabled: Boolean,
    motionAllowed: Boolean,
    onAppsClick: () -> Unit,
    onMusicClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onCycleEyeMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    fun triggerHaptic() {
        if (hapticsEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        }
    }

    val bladeShape = CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp, topEnd = 4.dp, bottomStart = 4.dp)
    val railBrush = when (eyeMode) {
        KakashiEyeMode.NORMAL_SHARINGAN -> Brush.horizontalGradient(
            listOf(Color(0xFF0EA5E9), Color(0xFFCBD5E1), Color(0xFF7C3AED))
        )
        KakashiEyeMode.KAMUI_MANGEKYO -> Brush.horizontalGradient(
            listOf(Color(0xFF7C3AED), Color(0xFFA78BFA), Color(0xFF0EA5E9))
        )
        KakashiEyeMode.DOUBLE_MANGEKYO_SUSANOO -> Brush.horizontalGradient(
            listOf(Color(0xFF38BDF8), Color(0xFFE0F2FE), Color(0xFF7C3AED))
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(bladeShape)
            .background(
                Brush.linearGradient(
                    0f to Color(0xFF131B2E).copy(alpha = 0.94f),
                    0.5f to Color(0xFF0B0F1A).copy(alpha = 0.95f),
                    1f to Color(0xFF141126).copy(alpha = 0.94f)
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        Color(0xFF38BDF8).copy(alpha = 0.65f),
                        Color(0xFFCBD5E1).copy(alpha = 0.32f),
                        Color(0xFF7C3AED).copy(alpha = 0.62f)
                    )
                ),
                shape = bladeShape
            )
    ) {
        // Glowing Raikiri electric-blue top tactical rail
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(railBrush)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            TacticalBladeItem(
                label = "Apps",
                iconRes = R.drawable.ic_emblem_raikiri,
                accentColor = Color(0xFF38BDF8),
                onClick = {
                    triggerHaptic()
                    onAppsClick()
                },
                modifier = Modifier.weight(1f)
            )
            TacticalBladeDivider()
            TacticalBladeItem(
                label = "Music",
                iconRes = R.drawable.ic_ui_graphic_eq,
                accentColor = Color(0xFFCBD5E1),
                onClick = {
                    triggerHaptic()
                    onMusicClick()
                },
                modifier = Modifier.weight(1f)
            )
            // Center asymmetric ocular switch key
            KakashiEyeEmblem(
                eyeMode = eyeMode,
                size = if (eyeMode == KakashiEyeMode.DOUBLE_MANGEKYO_SUSANOO) 34.dp else 30.dp,
                motionAllowed = motionAllowed,
                onClick = {
                    triggerHaptic()
                    onCycleEyeMode()
                },
                modifier = Modifier.padding(horizontal = 3.dp)
            )
            TacticalBladeItem(
                label = "Gallery",
                iconRes = R.drawable.ic_emblem_kamui,
                accentColor = Color(0xFFA78BFA),
                onClick = {
                    triggerHaptic()
                    onGalleryClick()
                },
                modifier = Modifier.weight(1f)
            )
            TacticalBladeDivider()
            TacticalBladeItem(
                label = "Settings",
                iconRes = R.drawable.ic_emblem_settings_gear,
                accentColor = Color(0xFFF1F5F9),
                onClick = {
                    triggerHaptic()
                    onSettingsClick()
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TacticalBladeDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(22.dp)
            .background(Color(0xFFCBD5E1).copy(alpha = 0.22f))
    )
}

@Composable
private fun TacticalBladeItem(
    label: String,
    iconRes: Int,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(stiffness = 780f),
        label = "kakashi_nav_press"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(6.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 3.dp)
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            tint = accentColor,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            ),
            color = Color(0xFFE2E8F0),
            maxLines = 1
        )
    }
}
