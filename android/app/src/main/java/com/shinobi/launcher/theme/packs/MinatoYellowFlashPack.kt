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
 * MINATO NAMIKAZE EDITION — THE YELLOW FLASH.
 *
 * Independent launcher theme edition belonging to the Naruto collection alongside
 * Naruto Sage Mode and Kurama Edition, built around Hokage gold (#F5C542),
 * chakra yellow (#FFD84D), midnight obsidian (#080A10), clean Hokage cloak white (#F8FAFC),
 * and subtle electric-blue Rasengan accents (#38BDF8).
 *
 * Uses [HomeLayoutVariant.MINATO_FLASH] with:
 *  - Layered Hokage Monument night sky (`minato_bg_sky.webp`) + transparent foreground Minato
 *    cutout (`minato_cutout.webp`) supporting genuine Yellow Flash teleportation bursts
 *  - Animated three-pronged Flying Raijin kunai + Hiraishin seal trails
 *  - Multi-layer rotating swirling Rasengan chakra sphere
 *  - Drifting golden chakra particles across depth layers
 *  - Fourth Hokage Digital Timepiece + compact obsidian-gold status bar
 *  - Flying Raijin horizontal diamond-seal navigation bar (Apps, Music, Gallery, Settings)
 *  - Dark obsidian-gold Music bar + Hokage cloak dock trim
 */
object MinatoYellowFlashPack : ShinobiThemePack {

    private const val ASSET_ROOT = "themes/minato_yellow_flash"
    const val BG_SKY_LAYER_ASSET_PATH = "$ASSET_ROOT/minato_bg_sky.webp"
    const val FOREGROUND_CUTOUT_ASSET_PATH = "$ASSET_ROOT/minato_cutout.webp"

    override val themeId: String = "minato_yellow_flash"
    override val collectionId: String = "naruto"
    override val collectionName: String = "Naruto"
    override val characterName: String = "Minato Namikaze"
    override val transformationName: String = "The Yellow Flash"
    override val editionTitle: String = "MINATO NAMIKAZE EDITION — THE YELLOW FLASH"
    override val tagline: String = "The Yellow Flash of the Leaf."
    override val description: String =
        "Midnight Hokage sanctuary charged with brilliant Yellow Flash gold, crisp white coat contrast, " +
            "and electric-blue Rasengan energy. Features real Yellow Flash teleportation bursts, rotating " +
            "Flying Raijin kunai & Hiraishin seals, swirling Rasengan depth core, and Flying Raijin navigation."

    override val layoutVariant: HomeLayoutVariant = HomeLayoutVariant.MINATO_FLASH

    override val greetingsByHour: List<GreetingWindow> = listOf(
        GreetingWindow(
            startHourInclusive = 5,
            endHourExclusive = 12,
            line = "Faster than first light.",
            subline = "Yellow Flash watch above the Hokage Monument."
        ),
        GreetingWindow(
            startHourInclusive = 12,
            endHourExclusive = 17,
            line = "Marked by Flying Raijin.",
            subline = "Instantaneous precision across every formula seal."
        ),
        GreetingWindow(
            startHourInclusive = 17,
            endHourExclusive = 21,
            line = "Fourth Hokage's resolve.",
            subline = "Golden chakra illuminates the village dusk."
        ),
        GreetingWindow(
            startHourInclusive = 0,
            endHourExclusive = 5,
            line = "Flash in the midnight sky.",
            subline = "Rasengan hums beneath silent Konoha cliffs."
        ),
        GreetingWindow(
            startHourInclusive = 21,
            endHourExclusive = 24,
            line = "Konoha's Yellow Flash.",
            subline = "Hiraishin markers stand ready at every corner."
        )
    )

    override val motivationalQuotes: List<String> = listOf(
        "PROTECT WHAT MATTERS MOST.",
        "SPEED MEANS NOTHING WITHOUT PURPOSE.",
        "BE THE LIGHT IN SOMEONE'S DARKNESS.",
        "GREATNESS BEGINS WITH RESPONSIBILITY.",
        "LEAVE A LEGACY WORTH REMEMBERING."
    )

    override val palette: ShinobiPalette = ShinobiPalette(
        backgroundDeep = Color(0xFF080A10),       // Midnight obsidian black
        backgroundMid = Color(0xFF121622),        // Deep night slate-indigo
        surfaceGlass = Color(0xFF121620),         // Obsidian glass panel
        surfaceGlassElevated = Color(0xFF1A1F2D), // Elevated Hokage slate card
        borderHairline = Color(0x4DF5C542),       // Controlled Hokage gold hairline
        primaryAccent = Color(0xFFF5C542),        // Brilliant Hokage gold
        secondaryAccent = Color(0xFFFFD84D),      // Warm chakra yellow flash
        sageAccent = Color(0xFF38BDF8),           // Subtle electric blue Rasengan accent
        textPrimary = Color(0xFFF8FAFC),          // Crisp Hokage white
        textSecondary = Color(0xFFE2E8F0),        // Bright cool alabaster
        textMuted = Color(0xFF94A3B8),            // Cool silver slate
        particlePrimary = Color(0xFFFFD84D),      // Golden Yellow Flash sparks
        particleSecondary = Color(0xFF38BDF8)     // Electric blue Rasengan wisps
    )

    override val assets: ShinobiAssetSpec = ShinobiAssetSpec(
        homeWallpaperAssetPath = "$ASSET_ROOT/minato_home.webp",
        heroCharacterCutoutAssetPath = FOREGROUND_CUTOUT_ASSET_PATH,
        themePreviewHeroAssetPath = "$ASSET_ROOT/minato_banner.webp",
        themePreviewWallpaperAssetPath = "$ASSET_ROOT/minato_home.webp",
        themePreviewIconsAssetPath = "$ASSET_ROOT/minato_banner.webp",
        fallbackWallpaperDrawable = R.drawable.placeholder_sage_wallpaper,
        brandEmblemDrawable = R.drawable.ic_emblem_flying_raijin
    )

    override val clockSpec: ShinobiClockSpec = ShinobiClockSpec(
        hourColorRole = AccentRole.TEXT_PRIMARY,
        minuteColorRole = AccentRole.SECONDARY,
        letterSpacingSp = -1.6f,
        dividerEmblem = true
    )

    override val widgetSpec: ShinobiWidgetSpec = ShinobiWidgetSpec(
        cornerRadiusDp = 16f,
        glassAlpha = 0.80f,
        borderAlpha = 0.34f,
        useWarmTopScrim = false
    )

    override val drawerSpec: ShinobiDrawerSpec = ShinobiDrawerSpec(
        sheetCornerRadiusDp = 24f,
        backdropScrimAlpha = 0.88f,
        searchPlaceholder = "Search via Flying Raijin..."
    )

    override val motionSpec: ShinobiMotionSpec = ShinobiMotionSpec(
        particleDriftSpeed = 0.42f,
        particleSizeMinDp = 1.4f,
        particleSizeMaxDp = 4.0f,
        drawerSpringDamping = 0.80f,
        onboardingFadeMillis = 480
    )

    override val shortcutVisuals: Map<HomeShortcutType, ShortcutVisualSpec> = mapOf(
        HomeShortcutType.PHONE to ShortcutVisualSpec(
            symbolLabel = "Flash",
            emblemDrawable = R.drawable.ic_emblem_flying_raijin,
            characterArtAssetPath = "$ASSET_ROOT/minato_portrait.webp",
            tintColorRole = AccentRole.SECONDARY
        ),
        HomeShortcutType.MESSAGES to ShortcutVisualSpec(
            symbolLabel = "Scroll",
            emblemDrawable = R.drawable.ic_emblem_scroll,
            characterArtAssetPath = "$ASSET_ROOT/minato_portrait.webp",
            tintColorRole = AccentRole.PRIMARY
        ),
        HomeShortcutType.CAMERA to ShortcutVisualSpec(
            symbolLabel = "Sight",
            emblemDrawable = R.drawable.ic_emblem_sage_eye,
            characterArtAssetPath = "$ASSET_ROOT/minato_portrait.webp",
            tintColorRole = AccentRole.SAGE
        ),
        HomeShortcutType.GALLERY to ShortcutVisualSpec(
            symbolLabel = "Legacy",
            emblemDrawable = R.drawable.ic_emblem_flame,
            characterArtAssetPath = "$ASSET_ROOT/minato_portrait.webp",
            tintColorRole = AccentRole.PRIMARY
        ),
        HomeShortcutType.MUSIC to ShortcutVisualSpec(
            symbolLabel = "Pulse",
            emblemDrawable = R.drawable.ic_emblem_thunder,
            characterArtAssetPath = "$ASSET_ROOT/minato_portrait.webp",
            tintColorRole = AccentRole.SAGE
        ),
        HomeShortcutType.BROWSER to ShortcutVisualSpec(
            symbolLabel = "Spiral",
            emblemDrawable = R.drawable.ic_emblem_spiral,
            characterArtAssetPath = "$ASSET_ROOT/minato_portrait.webp",
            tintColorRole = AccentRole.SECONDARY
        ),
        HomeShortcutType.SETTINGS to ShortcutVisualSpec(
            symbolLabel = "Seal",
            emblemDrawable = R.drawable.ic_emblem_settings_gear,
            characterArtAssetPath = "$ASSET_ROOT/minato_portrait.webp",
            tintColorRole = AccentRole.TEXT_PRIMARY
        )
    )
}
