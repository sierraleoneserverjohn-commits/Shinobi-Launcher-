package com.shinobi.launcher.theme.packs

import androidx.compose.ui.graphics.Color
import com.shinobi.launcher.R
import com.shinobi.launcher.core.model.HomeShortcutType
import com.shinobi.launcher.theme.AccentRole
import com.shinobi.launcher.theme.GreetingWindow
import com.shinobi.launcher.theme.HomeLayoutVariant
import com.shinobi.launcher.theme.ShinobiAssetSpec
import com.shinobi.launcher.theme.ShinobiClockSpec
import com.shinobi.launcher.theme.ShinobiDrawerSpec
import com.shinobi.launcher.theme.ShinobiMotionSpec
import com.shinobi.launcher.theme.ShinobiPalette
import com.shinobi.launcher.theme.ShinobiThemePack
import com.shinobi.launcher.theme.ShinobiWidgetSpec
import com.shinobi.launcher.theme.ShortcutVisualSpec

/**
 * KURAMA EDITION — THE NINE-TAILS AWAKENED.
 *
 * Completely independent launcher theme with its own volcanic-black, fiery-crimson,
 * chakra-orange, and molten-gold visual identity — zero forest-green Sage Mode carryover.
 * Uses [HomeLayoutVariant.KURAMA_ORBIT] to render the Nine-Tails Clock, Chakra Orbit
 * navigation arc, fiery Chakra Reserve gauge, and crimson-gold sleek bottom dock.
 */
object NarutoKuramaPack : ShinobiThemePack {

    private const val ASSET_ROOT = "themes/naruto_kurama"

    override val themeId: String = "naruto_kurama"
    override val collectionId: String = "naruto"
    override val collectionName: String = "Naruto"
    override val characterName: String = "Naruto"
    override val transformationName: String = "Kurama Edition"
    override val editionTitle: String = "KURAMA EDITION — THE NINE-TAILS AWAKENED"
    override val tagline: String = "The Nine-Tails Awakened."
    override val description: String =
        "Volcanic obsidian surfaces forged in fiery crimson, chakra orange, and molten gold. " +
            "Features a completely redesigned Nine-Tails Clock, Chakra Orbit shortcut arc, " +
            "fiery charging gauge, crimson-gold dock, and dedicated Kurama app drawer."

    override val layoutVariant: HomeLayoutVariant = HomeLayoutVariant.KURAMA_ORBIT

    override val greetingsByHour: List<GreetingWindow> = listOf(
        GreetingWindow(
            startHourInclusive = 5,
            endHourExclusive = 12,
            line = "The seal awakens.",
            subline = "Dawn ignites the nine-tails reserve."
        ),
        GreetingWindow(
            startHourInclusive = 12,
            endHourExclusive = 17,
            line = "Steady the flame.",
            subline = "Channel raw chakra with precision."
        ),
        GreetingWindow(
            startHourInclusive = 17,
            endHourExclusive = 21,
            line = "Crimson over the horizon.",
            subline = "Kurama's aura intensifies at dusk."
        ),
        GreetingWindow(
            startHourInclusive = 0,
            endHourExclusive = 5,
            line = "Quiet ember watch.",
            subline = "Deep volcanic stillness before dawn."
        ),
        GreetingWindow(
            startHourInclusive = 21,
            endHourExclusive = 24,
            line = "Night chakra active.",
            subline = "The Nine-Tails keeps watch."
        )
    )

    override val motivationalQuotes: List<String> = listOf(
        "TURN YOUR PAIN INTO POWER.",
        "TRUE STRENGTH COMES FROM WITHIN.",
        "RISE BEYOND YOUR LIMITS.",
        "EVEN DARKNESS CAN BECOME LIGHT.",
        "YOUR PAST DOES NOT DEFINE YOU."
    )

    override val palette: ShinobiPalette = ShinobiPalette(
        backgroundDeep = Color(0xFF070506),       // Deep volcanic black
        backgroundMid = Color(0xFF140A0B),        // Charred crimson basalt
        surfaceGlass = Color(0xFF180C0E),         // Smoked obsidian-crimson glass
        surfaceGlassElevated = Color(0xFF231013), // Raised volcanic crimson panel
        borderHairline = Color(0x30FF9B42),       // Warm ember hairline
        primaryAccent = Color(0xFFC92820),        // Fiery crimson
        secondaryAccent = Color(0xFFFFB627),      // Molten gold
        sageAccent = Color(0xFFF26419),           // Chakra orange (replaces Sage forest green completely!)
        textPrimary = Color(0xFFFFF5EB),          // Warm incandescent ivory
        textSecondary = Color(0xFFE0C8B8),        // Ash-warm sand
        textMuted = Color(0xFF9C7B72),            // Smoked cinnabar stone
        particlePrimary = Color(0xFFFFB627),      // Molten gold sparks
        particleSecondary = Color(0xFFE83A28)     // Fiery crimson embers
    )

    override val assets: ShinobiAssetSpec = ShinobiAssetSpec(
        homeWallpaperAssetPath = "$ASSET_ROOT/kurama_home.jpg",
        heroCharacterCutoutAssetPath = "$ASSET_ROOT/kurama_portrait.jpg",
        themePreviewHeroAssetPath = "$ASSET_ROOT/kurama_banner.jpg",
        themePreviewWallpaperAssetPath = "$ASSET_ROOT/kurama_home.jpg",
        themePreviewIconsAssetPath = "$ASSET_ROOT/kurama_banner.jpg",
        fallbackWallpaperDrawable = R.drawable.placeholder_sage_wallpaper,
        brandEmblemDrawable = R.drawable.ic_emblem_flame
    )

    override val clockSpec: ShinobiClockSpec = ShinobiClockSpec(
        hourColorRole = AccentRole.TEXT_PRIMARY,
        minuteColorRole = AccentRole.SECONDARY,
        letterSpacingSp = -1.2f,
        dividerEmblem = true
    )

    override val widgetSpec: ShinobiWidgetSpec = ShinobiWidgetSpec(
        cornerRadiusDp = 14f,
        glassAlpha = 0.72f,
        borderAlpha = 0.28f,
        useWarmTopScrim = false
    )

    override val drawerSpec: ShinobiDrawerSpec = ShinobiDrawerSpec(
        sheetCornerRadiusDp = 24f,
        backdropScrimAlpha = 0.88f,
        searchPlaceholder = "Search apps in Kurama..."
    )

    override val motionSpec: ShinobiMotionSpec = ShinobiMotionSpec(
        particleDriftSpeed = 0.45f,
        particleSizeMinDp = 1.6f,
        particleSizeMaxDp = 4.6f,
        drawerSpringDamping = 0.78f,
        onboardingFadeMillis = 480
    )

    override val shortcutVisuals: Map<HomeShortcutType, ShortcutVisualSpec> = mapOf(
        HomeShortcutType.PHONE to ShortcutVisualSpec(
            symbolLabel = "Call",
            emblemDrawable = R.drawable.ic_emblem_flame,
            characterArtAssetPath = "$ASSET_ROOT/kurama_portrait.jpg",
            tintColorRole = AccentRole.SECONDARY
        ),
        HomeShortcutType.MESSAGES to ShortcutVisualSpec(
            symbolLabel = "Scroll",
            emblemDrawable = R.drawable.ic_emblem_scroll,
            characterArtAssetPath = "$ASSET_ROOT/kurama_portrait.jpg",
            tintColorRole = AccentRole.SAGE
        ),
        HomeShortcutType.CAMERA to ShortcutVisualSpec(
            symbolLabel = "Focus",
            emblemDrawable = R.drawable.ic_emblem_sage_eye,
            characterArtAssetPath = "$ASSET_ROOT/kurama_portrait.jpg",
            tintColorRole = AccentRole.PRIMARY
        ),
        HomeShortcutType.GALLERY to ShortcutVisualSpec(
            symbolLabel = "Vault",
            emblemDrawable = R.drawable.ic_emblem_flame,
            characterArtAssetPath = "$ASSET_ROOT/kurama_portrait.jpg",
            tintColorRole = AccentRole.SECONDARY
        ),
        HomeShortcutType.MUSIC to ShortcutVisualSpec(
            symbolLabel = "Roar",
            emblemDrawable = R.drawable.ic_emblem_thunder,
            characterArtAssetPath = "$ASSET_ROOT/kurama_portrait.jpg",
            tintColorRole = AccentRole.PRIMARY
        ),
        HomeShortcutType.BROWSER to ShortcutVisualSpec(
            symbolLabel = "Hunt",
            emblemDrawable = R.drawable.ic_emblem_shuriken,
            characterArtAssetPath = "$ASSET_ROOT/kurama_portrait.jpg",
            tintColorRole = AccentRole.SAGE
        ),
        HomeShortcutType.SETTINGS to ShortcutVisualSpec(
            symbolLabel = "Seal",
            emblemDrawable = R.drawable.ic_emblem_settings_gear,
            characterArtAssetPath = "$ASSET_ROOT/kurama_portrait.jpg",
            tintColorRole = AccentRole.TEXT_PRIMARY
        )
    )
}
