package com.shinobi.launcher.theme.compose

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.shinobi.launcher.theme.ShinobiThemePack
import com.shinobi.launcher.theme.ThemePackRegistry

val LocalShinobiThemePack = staticCompositionLocalOf<ShinobiThemePack> {
    ThemePackRegistry.defaultPack
}

private val ShinobiTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 68.sp,
        lineHeight = 68.sp,
        letterSpacing = (-2.5).sp
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.8).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.6.sp
    )
)

@Composable
fun ShinobiComposeTheme(
    themePack: ShinobiThemePack,
    content: @Composable () -> Unit
) {
    val palette = themePack.palette
    val colorScheme = darkColorScheme(
        primary = palette.primaryAccent,
        secondary = palette.secondaryAccent,
        tertiary = palette.sageAccent,
        background = palette.backgroundDeep,
        surface = palette.surfaceGlass,
        surfaceVariant = palette.surfaceGlassElevated,
        onPrimary = palette.backgroundDeep,
        onSecondary = palette.backgroundDeep,
        onTertiary = palette.backgroundDeep,
        onBackground = palette.textPrimary,
        onSurface = palette.textPrimary,
        onSurfaceVariant = palette.textSecondary,
        outline = palette.borderHairline
    )

    CompositionLocalProvider(LocalShinobiThemePack provides themePack) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ShinobiTypography,
            content = content
        )
    }
}
