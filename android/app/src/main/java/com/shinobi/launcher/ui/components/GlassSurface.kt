package com.shinobi.launcher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack

/**
 * Dark translucent glass panel tuned for readability over detailed character wallpapers.
 * Automatically lowers transparency overhead when Battery Saver performance mode is active.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp? = null,
    elevated: Boolean = false,
    allowTransparency: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val pack = LocalShinobiThemePack.current
    val palette = pack.palette
    val radius = cornerRadius ?: pack.widgetSpec.cornerRadiusDp.dp
    val shape = RoundedCornerShape(radius)

    val baseColor = if (elevated) palette.surfaceGlassElevated else palette.surfaceGlass
    val alpha = if (allowTransparency) {
        if (elevated) (pack.widgetSpec.glassAlpha + 0.14f).coerceAtMost(0.92f)
        else pack.widgetSpec.glassAlpha
    } else {
        0.92f
    }

    Surface(
        modifier = modifier.clip(shape),
        shape = shape,
        color = baseColor.copy(alpha = alpha),
        border = BorderStroke(
            width = 1.dp,
            color = Color(
                red = palette.borderHairline.red,
                green = palette.borderHairline.green,
                blue = palette.borderHairline.blue,
                alpha = pack.widgetSpec.borderAlpha
            )
        ),
        shadowElevation = 0.dp
    ) {
        Box(content = content)
    }
}
