package com.shinobi.launcher.ui.kurama

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shinobi.launcher.core.model.AppEntry
import com.shinobi.launcher.core.model.HomeShortcutType
import com.shinobi.launcher.core.model.OrbitSlotConfig
import com.shinobi.launcher.core.model.ResolvedShortcut
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.theme.resolve
import com.shinobi.launcher.ui.components.SageModeAppIcon
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * APP NAVIGATION — CHAKRA ORBIT.
 *
 * Replaces Sage Mode's 2x2 shortcut card grid with a central Kurama chakra seal emblem
 * surrounded by a curved crescent arc of circular obsidian/crimson/gold app containers.
 *
 * Responsive design:
 *  - Narrow phones (`< 340dp`) render 4 cleanly spaced arc positions.
 *  - Standard & large phones (`>= 340dp`) render all 6 arc positions.
 *  - Central emblem sits low-center so Naruto's face & Kurama's face remain unobstructed.
 */
@Composable
fun ChakraOrbitNav(
    slots: List<OrbitSlotConfig>,
    shortcutsByType: Map<HomeShortcutType, ResolvedShortcut>,
    appsByKey: Map<String, AppEntry>,
    appsByPackage: Map<String, AppEntry>,
    animateEnabled: Boolean,
    onOrbitClick: (OrbitSlotConfig) -> Unit,
    onOrbitLongClick: (OrbitSlotConfig) -> Unit,
    onCenterDrawerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(178.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        val density = androidx.compose.ui.platform.LocalDensity.current
        val maxWidthPx = with(density) { maxWidth.toPx() }
        val maxHeightPx = with(density) { maxHeight.toPx() }

        // Responsive slot count prevents crowding on compact devices
        val visibleSlots = if (maxWidth < 340.dp) slots.take(4) else slots.take(6)
        val centerEmblemSize = if (maxWidth < 340.dp) 58.dp else 66.dp
        val orbitItemSize = if (maxWidth < 340.dp) 44.dp else 46.dp

        val pivotX = maxWidthPx / 2f
        val pivotY = maxHeightPx - with(density) { (centerEmblemSize / 2 + 16.dp).toPx() }
        val radiusX = (maxWidthPx * 0.41f).coerceAtMost(with(density) { 154.dp.toPx() })
        val radiusY = with(density) { 102.dp.toPx() }

        // Subtle curved orbit guide arc behind the circular shortcut nodes
        Canvas(modifier = Modifier.fillMaxSize()) {
            val arcRectTopLeft = Offset(pivotX - radiusX, pivotY - radiusY)
            val arcSize = Size(radiusX * 2f, radiusY * 2f)
            drawArc(
                brush = Brush.horizontalGradient(
                    0.0f to Color(0xFFC92820).copy(alpha = 0.08f),
                    0.28f to Color(0xFFF26419).copy(alpha = 0.36f),
                    0.50f to Color(0xFFFFB627).copy(alpha = 0.56f),
                    0.72f to Color(0xFFF26419).copy(alpha = 0.36f),
                    1.0f to Color(0xFFC92820).copy(alpha = 0.08f)
                ),
                startAngle = 194f,
                sweepAngle = 152f,
                useCenter = false,
                topLeft = arcRectTopLeft,
                size = arcSize,
                style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // Arrange circular shortcut containers along upper crescent arc (202° -> 338°)
        val startDeg = 200f
        val endDeg = 340f
        val step = if (visibleSlots.size > 1) (endDeg - startDeg) / (visibleSlots.size - 1) else 0f
        val halfNodePx = with(density) { (orbitItemSize / 2 + 4.dp).toPx() }

        visibleSlots.forEachIndexed { idx, slot ->
            val angleDeg = startDeg + step * idx
            val rad = angleDeg * (PI / 180.0)
            val x = pivotX + (cos(rad) * radiusX).toFloat()
            val y = pivotY + (sin(rad) * radiusY).toFloat()

            val matchedApp = if (!slot.assignedPackageName.isNullOrBlank()) {
                slot.assignedActivityName?.let { act -> appsByKey["${slot.assignedPackageName}/$act"] }
                    ?: appsByPackage[slot.assignedPackageName]
            } else {
                shortcutsByType[slot.slotId.fallbackShortcutType]?.resolvedPackageName?.let { pkg ->
                    appsByPackage[pkg]
                }
            }

            OrbitShortcutNode(
                slot = slot,
                matchedApp = matchedApp,
                fallbackShortcut = shortcutsByType[slot.slotId.fallbackShortcutType],
                size = orbitItemSize,
                onClick = { onOrbitClick(slot) },
                onLongClick = { onOrbitLongClick(slot) },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset {
                        IntOffset(
                            (x - halfNodePx).roundToInt(),
                            (y - halfNodePx).roundToInt()
                        )
                    }
            )
        }

        // Central Kurama Chakra Emblem (opens App Drawer)
        KuramaOrbitCenterEmblem(
            size = centerEmblemSize,
            animate = animateEnabled,
            onClick = onCenterDrawerClick,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-6).dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun OrbitShortcutNode(
    slot: OrbitSlotConfig,
    matchedApp: AppEntry?,
    fallbackShortcut: ResolvedShortcut?,
    size: Dp,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pack = LocalShinobiThemePack.current
    val visual = pack.shortcutVisuals[slot.slotId.fallbackShortcutType]
    val accent = visual?.let { pack.palette.resolve(it.tintColorRole) } ?: Color(0xFFFFB627)

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "orbit_node_scale"
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        0f to Color(0xFF2B1011),
                        0.72f to Color(0xFF120809),
                        1f to Color(0xFF070506)
                    )
                )
                .border(
                    width = 1.3.dp,
                    brush = Brush.linearGradient(
                        0f to Color(0xFFFFB627).copy(alpha = 0.78f),
                        0.55f to Color(0xFFF26419).copy(alpha = 0.62f),
                        1f to Color(0xFFC92820).copy(alpha = 0.82f)
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            SageModeAppIcon(
                icon = matchedApp?.icon,
                label = if (slot.isCustomAssigned) slot.displayTitle else (fallbackShortcut?.label ?: slot.displayTitle),
                size = size - 10.dp,
                isIsolatedGlyph = matchedApp?.iconIsIsolatedGlyph ?: false,
                elevatedFrame = false,
                fallbackEmblemRes = visual?.emblemDrawable,
                fallbackTint = accent
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = if (slot.isCustomAssigned) slot.displayTitle else (fallbackShortcut?.label ?: slot.displayTitle),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                lineHeight = 10.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = Color(0xFFFFF0E0),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.size(width = size + 12.dp, height = 12.dp)
        )
    }
}

@Composable
private fun KuramaOrbitCenterEmblem(
    size: Dp,
    animate: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(stiffness = 620f),
        label = "kurama_center_scale"
    )

    val angle = if (animate) {
        val transition = rememberInfiniteTransition(label = "kurama_seal_spin")
        val a by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 8_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "kurama_seal_angle"
        )
        a
    } else {
        0f
    }

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                val r = this.size.minDimension / 2f

                // Outer fiery aura
                drawCircle(
                    brush = Brush.radialGradient(
                        0f to Color(0xFFFFB627).copy(alpha = 0.42f),
                        0.55f to Color(0xFFC92820).copy(alpha = 0.34f),
                        1f to Color.Transparent
                    ),
                    radius = r,
                    center = center
                )

                // Dark volcanic seal disc
                drawCircle(
                    color = Color(0xFF100708),
                    radius = r * 0.80f,
                    center = center
                )

                // Outer rotating nine-tails seal arcs
                val outerArc = Size(r * 1.56f, r * 1.56f)
                val outerTL = Offset(center.x - outerArc.width / 2f, center.y - outerArc.height / 2f)
                rotate(degrees = angle, pivot = center) {
                    drawArc(
                        color = Color(0xFFFFB627).copy(alpha = 0.90f),
                        startAngle = 0f,
                        sweepAngle = 70f,
                        useCenter = false,
                        topLeft = outerTL,
                        size = outerArc,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFFC92820).copy(alpha = 0.90f),
                        startAngle = 120f,
                        sweepAngle = 70f,
                        useCenter = false,
                        topLeft = outerTL,
                        size = outerArc,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFFF26419).copy(alpha = 0.88f),
                        startAngle = 240f,
                        sweepAngle = 70f,
                        useCenter = false,
                        topLeft = outerTL,
                        size = outerArc,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Counter-rotating inner seal ring
                val innerArc = Size(r * 1.06f, r * 1.06f)
                val innerTL = Offset(center.x - innerArc.width / 2f, center.y - innerArc.height / 2f)
                rotate(degrees = -angle * 1.4f, pivot = center) {
                    drawArc(
                        color = Color(0xFFFFE184).copy(alpha = 0.88f),
                        startAngle = 30f,
                        sweepAngle = 110f,
                        useCenter = false,
                        topLeft = innerTL,
                        size = innerArc,
                        style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFFE83A28).copy(alpha = 0.88f),
                        startAngle = 210f,
                        sweepAngle = 110f,
                        useCenter = false,
                        topLeft = innerTL,
                        size = innerArc,
                        style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Incandescent molten gold core
                drawCircle(
                    brush = Brush.radialGradient(
                        0f to Color(0xFFFFF8E0),
                        0.45f to Color(0xFFFFB627),
                        1f to Color(0xFFC92820)
                    ),
                    radius = r * 0.24f,
                    center = center
                )
            }
        }
        Text(
            text = "APPS",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 8.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.3.sp
            ),
            color = Color(0xFFFFB627)
        )
    }
}
