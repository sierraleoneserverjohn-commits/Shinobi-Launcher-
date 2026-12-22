package com.shinobi.launcher.theme

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.shinobi.launcher.core.model.HomeShortcutType

/**
 * Modular contract defining a Shinobi Theme Pack.
 *
 * The launcher engine consumes only this interface — never hardcoded Naruto colors,
 * greetings, asset paths, or drawer styles. New character/transformation packs can
 * be plugged into [ThemePackRegistry] independently without touching UI or engine code.
 */
interface ShinobiThemePack {
    val themeId: String
    val collectionId: String get() = "general"
    val collectionName: String get() = "Shinobi Originals"
    val characterName: String
    val transformationName: String
    val editionTitle: String
    val tagline: String
    val description: String
    val greetingsByHour: List<GreetingWindow>
    val motivationalQuotes: List<String>
        get() = greetingsByHour.map { it.line }.distinct()
    val palette: ShinobiPalette
    val assets: ShinobiAssetSpec
    val clockSpec: ShinobiClockSpec
    val widgetSpec: ShinobiWidgetSpec
    val drawerSpec: ShinobiDrawerSpec
    val motionSpec: ShinobiMotionSpec
    val shortcutVisuals: Map<HomeShortcutType, ShortcutVisualSpec>
    val layoutVariant: HomeLayoutVariant get() = HomeLayoutVariant.SAGE_MODE
}

enum class HomeLayoutVariant {
    SAGE_MODE,
    KURAMA_ORBIT,
    ITACHI_MANGEKYO,
    MINATO_FLASH,
    SASUKE_SHADOW,
    JIRAIYA_SAGE,
    KAKASHI_COPY_NINJA
}

data class GreetingWindow(
    val startHourInclusive: Int,
    val endHourExclusive: Int,
    val line: String,
    val subline: String
)

data class ShinobiPalette(
    val backgroundDeep: Color,
    val backgroundMid: Color,
    val surfaceGlass: Color,
    val surfaceGlassElevated: Color,
    val borderHairline: Color,
    val primaryAccent: Color,      // Sage Cloak Vermilion / Orange
    val secondaryAccent: Color,    // Natural Energy Gold
    val sageAccent: Color,         // Mount Myoboku Sage Green / Ochre
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val particlePrimary: Color,
    val particleSecondary: Color
) {
    /** Preview swatch strip displayed in the theme gallery. */
    val previewSwatches: List<Color>
        get() = listOf(backgroundDeep, primaryAccent, secondaryAccent, sageAccent, textPrimary)
}

/**
 * Asset paths inside app/src/main/assets/ and optional compiled vector fallbacks.
 * Keeping artwork slots distinct ensures no single portrait is reused across every app icon.
 */
data class ShinobiAssetSpec(
    val homeWallpaperAssetPath: String,
    val heroCharacterCutoutAssetPath: String,
    val themePreviewHeroAssetPath: String,
    val themePreviewWallpaperAssetPath: String,
    val themePreviewIconsAssetPath: String,
    @DrawableRes val fallbackWallpaperDrawable: Int,
    @DrawableRes val brandEmblemDrawable: Int
)

data class ShinobiClockSpec(
    val hourColorRole: AccentRole = AccentRole.TEXT_PRIMARY,
    val minuteColorRole: AccentRole = AccentRole.SECONDARY,
    val letterSpacingSp: Float = -2f,
    val dividerEmblem: Boolean = true
)

data class ShinobiWidgetSpec(
    val cornerRadiusDp: Float = 20f,
    val glassAlpha: Float = 0.56f,
    val borderAlpha: Float = 0.14f,
    val useWarmTopScrim: Boolean = true
)

data class ShinobiDrawerSpec(
    val sheetCornerRadiusDp: Float = 28f,
    val backdropScrimAlpha: Float = 0.78f,
    val searchPlaceholder: String = "Search installed apps..."
)

data class ShinobiMotionSpec(
    val particleDriftSpeed: Float = 0.35f,
    val particleSizeMinDp: Float = 1.5f,
    val particleSizeMaxDp: Float = 4.2f,
    val drawerSpringDamping: Float = 0.82f,
    val onboardingFadeMillis: Int = 520
)

/**
 * Unique visual definition per home-screen shortcut so each tile carries its own
 * ninja symbol and dedicated character-illustration asset slot.
 */
data class ShortcutVisualSpec(
    val symbolLabel: String,
    @DrawableRes val emblemDrawable: Int,
    val characterArtAssetPath: String,
    val tintColorRole: AccentRole
)

enum class AccentRole {
    PRIMARY,
    SECONDARY,
    SAGE,
    TEXT_PRIMARY
}

fun ShinobiPalette.resolve(role: AccentRole): Color = when (role) {
    AccentRole.PRIMARY -> primaryAccent
    AccentRole.SECONDARY -> secondaryAccent
    AccentRole.SAGE -> sageAccent
    AccentRole.TEXT_PRIMARY -> textPrimary
}

/**
 * Resolves a single character-scoped motivational quote for the given rotation index.
 * Wraps safely around the pack's own quote list and never borrows quotes from another character.
 */
fun ShinobiThemePack.resolveMotivationalQuote(
    rotationIndex: Int,
    fallbackHour: Int = 12
): String {
    val quotes = motivationalQuotes.filter { it.isNotBlank() }
    if (quotes.isNotEmpty()) {
        val safeIndex = ((rotationIndex % quotes.size) + quotes.size) % quotes.size
        return quotes[safeIndex]
    }
    return greetingsByHour.firstOrNull {
        fallbackHour in it.startHourInclusive until it.endHourExclusive
    }?.line ?: tagline
}
