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
 * KAKASHI HATAKE EDITION — THE COPY NINJA.
 *
 * Independent launcher theme edition belonging to the Naruto collection alongside
 * Naruto Sage Mode, Kurama Edition, Minato Yellow Flash, Sasuke Ultimate Shadow,
 * and Jiraiya Legendary Toad Sage.
 *
 * Visual identity: obsidian black (#07090F), electric Raikiri blue (#0EA5E9),
 * deep Kamui violet (#7C3AED), cool ANBU silver (#CBD5E1), and crisp white (#F1F5F9),
 * with restrained Sharingan crimson reserved strictly for the canonical eye crests.
 *
 * Uses [HomeLayoutVariant.KAKASHI_COPY_NINJA] with:
 *  - Atmospheric Kakashi home wallpaper (`kakashi_home.webp`) with clean upper clock zone
 *  - Clean transparent Kakashi cutout (`kakashi_cutout.webp`) for subtle awakening depth
 *  - Distinct widescreen discovery banner (`kakashi_banner.webp`) & detail hero (`kakashi_detail.webp`)
 *  - Screen-blended cerulean-violet samurai Susanoo layer (`kakashi_susanoo.webp`) for Double Mangekyō mode
 *  - Screen-blended branching Raikiri lightning plasma (`kakashi_raikiri.webp`)
 *  - Canonical 3-tomoe Sharingan emblem (`kakashi_sharingan.webp`)
 *  - Distinct canonical 3-blade pinwheel Kamui Mangekyō Sharingan (`kakashi_kamui_mangekyo.webp`)
 *  - Localized rotating blue-violet Kamui dimensional vortex (`kakashi_kamui_vortex.webp`)
 *  - Unique asymmetric ANBU tactical blade navigation bar (`Apps`, `Music`, `Gallery`, `Settings`)
 */
object KakashiCopyNinjaPack : ShinobiThemePack {

    private const val ASSET_ROOT = "themes/kakashi_copy_ninja"
    const val DETAIL_HERO_ASSET_PATH = "$ASSET_ROOT/kakashi_detail.webp"
    const val SUSANOO_LAYER_ASSET_PATH = "$ASSET_ROOT/kakashi_susanoo.webp"
    const val RAIKIRI_LAYER_ASSET_PATH = "$ASSET_ROOT/kakashi_raikiri.webp"
    const val SHARINGAN_EYE_ASSET_PATH = "$ASSET_ROOT/kakashi_sharingan.webp"
    const val MANGEKYO_EYE_ASSET_PATH = "$ASSET_ROOT/kakashi_kamui_mangekyo.webp"
    const val KAMUI_VORTEX_ASSET_PATH = "$ASSET_ROOT/kakashi_kamui_vortex.webp"

    override val themeId: String = "kakashi_copy_ninja"
    override val collectionId: String = "naruto"
    override val collectionName: String = "Naruto"
    override val characterName: String = "Kakashi Hatake"
    override val transformationName: String = "The Copy Ninja"
    override val editionTitle: String = "KAKASHI HATAKE EDITION — THE COPY NINJA"
    override val tagline: String = "Thousand Jutsu. One Unbreakable Bond."
    override val description: String =
        "Stealth ANBU obsidian edition charged with electric-blue Raikiri lightning, " +
            "deep Kamui violet distortion, and cool silver steel accents. Features canonical " +
            "3-tomoe Sharingan awakening, a distinct Double Mangekyō & Susanoo materialization state, " +
            "localized spatial vortex warping, branching Raikiri plasma, and tactical ANBU navigation."

    override val layoutVariant: HomeLayoutVariant = HomeLayoutVariant.KAKASHI_COPY_NINJA

    override val greetingsByHour: List<GreetingWindow> = listOf(
        GreetingWindow(
            startHourInclusive = 5,
            endHourExclusive = 12,
            line = "Morning mist clears over the training ground.",
            subline = "Focus your Sharingan and keep your team close."
        ),
        GreetingWindow(
            startHourInclusive = 12,
            endHourExclusive = 17,
            line = "Sharp instincts cut through every storm.",
            subline = "Raikiri poised — read the battlefield calmly."
        ),
        GreetingWindow(
            startHourInclusive = 17,
            endHourExclusive = 21,
            line = "Dusk falls across the Konoha rooftops.",
            subline = "Kamui hums quietly in the violet twilight."
        ),
        GreetingWindow(
            startHourInclusive = 0,
            endHourExclusive = 5,
            line = "Silent watch beneath the ANBU moon.",
            subline = "Silver steel and electric blue guard the night."
        ),
        GreetingWindow(
            startHourInclusive = 21,
            endHourExclusive = 24,
            line = "Night rain softens the distant thunder.",
            subline = "Reflect on the battles passed and rest steady."
        )
    )

    override val motivationalQuotes: List<String> = listOf(
        "THOSE WHO PROTECT THEIR FRIENDS ARE STRONG.",
        "NEVER ABANDON THE PEOPLE WHO TRUST YOU.",
        "LEARN FROM EVERY BATTLE.",
        "EVEN THE STRONG NEED THEIR TEAM.",
        "YOUR PAST DOES NOT DECIDE YOUR FUTURE.",
        "TRUE STRENGTH BEGINS WITH PROTECTING OTHERS."
    )

    override val palette: ShinobiPalette = ShinobiPalette(
        backgroundDeep = Color(0xFF07090F),       // Obsidian black
        backgroundMid = Color(0xFF101524),        // Deep storm slate
        surfaceGlass = Color(0xFF0E1320),         // ANBU tactical dark glass
        surfaceGlassElevated = Color(0xFF161D30), // Elevated cool steel slate
        borderHairline = Color(0x5238BDF8),       // Electric blue hairline
        primaryAccent = Color(0xFF0EA5E9),        // Raikiri electric blue
        secondaryAccent = Color(0xFF7C3AED),      // Kamui deep violet
        sageAccent = Color(0xFFCBD5E1),           // Silver / ANBU steel
        textPrimary = Color(0xFFF1F5F9),          // Cool white
        textSecondary = Color(0xFFCBD5E1),        // Silver
        textMuted = Color(0xFF94A3B8),            // Cool ash silver
        particlePrimary = Color(0xFF38BDF8),      // Electric blue lightning sparks
        particleSecondary = Color(0xFFA78BFA)     // Violet Kamui chakra motes
    )

    override val assets: ShinobiAssetSpec = ShinobiAssetSpec(
        homeWallpaperAssetPath = "$ASSET_ROOT/kakashi_home.webp",
        heroCharacterCutoutAssetPath = "$ASSET_ROOT/kakashi_cutout.webp",
        themePreviewHeroAssetPath = "$ASSET_ROOT/kakashi_banner.webp",
        themePreviewWallpaperAssetPath = DETAIL_HERO_ASSET_PATH,
        themePreviewIconsAssetPath = SHARINGAN_EYE_ASSET_PATH,
        fallbackWallpaperDrawable = R.drawable.placeholder_sage_wallpaper,
        brandEmblemDrawable = R.drawable.ic_emblem_kakashi_sharingan
    )

    override val clockSpec: ShinobiClockSpec = ShinobiClockSpec(
        hourColorRole = AccentRole.TEXT_PRIMARY,
        minuteColorRole = AccentRole.PRIMARY,
        letterSpacingSp = -1.6f,
        dividerEmblem = true
    )

    override val widgetSpec: ShinobiWidgetSpec = ShinobiWidgetSpec(
        cornerRadiusDp = 12f,
        glassAlpha = 0.82f,
        borderAlpha = 0.36f,
        useWarmTopScrim = false
    )

    override val drawerSpec: ShinobiDrawerSpec = ShinobiDrawerSpec(
        sheetCornerRadiusDp = 22f,
        backdropScrimAlpha = 0.92f,
        searchPlaceholder = "Search the Copy Ninja arsenal..."
    )

    override val motionSpec: ShinobiMotionSpec = ShinobiMotionSpec(
        particleDriftSpeed = 0.44f,
        particleSizeMinDp = 1.4f,
        particleSizeMaxDp = 3.8f,
        drawerSpringDamping = 0.84f,
        onboardingFadeMillis = 460
    )

    override val shortcutVisuals: Map<HomeShortcutType, ShortcutVisualSpec> = mapOf(
        HomeShortcutType.PHONE to ShortcutVisualSpec(
            symbolLabel = "ANBU",
            emblemDrawable = R.drawable.ic_emblem_raikiri,
            characterArtAssetPath = "$ASSET_ROOT/kakashi_cutout.webp",
            tintColorRole = AccentRole.PRIMARY
        ),
        HomeShortcutType.MESSAGES to ShortcutVisualSpec(
            symbolLabel = "Intel",
            emblemDrawable = R.drawable.ic_emblem_scroll,
            characterArtAssetPath = DETAIL_HERO_ASSET_PATH,
            tintColorRole = AccentRole.SAGE
        ),
        HomeShortcutType.CAMERA to ShortcutVisualSpec(
            symbolLabel = "Sharingan",
            emblemDrawable = R.drawable.ic_emblem_kakashi_sharingan,
            characterArtAssetPath = SHARINGAN_EYE_ASSET_PATH,
            tintColorRole = AccentRole.PRIMARY
        ),
        HomeShortcutType.GALLERY to ShortcutVisualSpec(
            symbolLabel = "Susanoo",
            emblemDrawable = R.drawable.ic_emblem_kamui,
            characterArtAssetPath = SUSANOO_LAYER_ASSET_PATH,
            tintColorRole = AccentRole.SECONDARY
        ),
        HomeShortcutType.MUSIC to ShortcutVisualSpec(
            symbolLabel = "Raikiri",
            emblemDrawable = R.drawable.ic_emblem_raikiri,
            characterArtAssetPath = RAIKIRI_LAYER_ASSET_PATH,
            tintColorRole = AccentRole.PRIMARY
        ),
        HomeShortcutType.BROWSER to ShortcutVisualSpec(
            symbolLabel = "Kamui",
            emblemDrawable = R.drawable.ic_emblem_kamui,
            characterArtAssetPath = KAMUI_VORTEX_ASSET_PATH,
            tintColorRole = AccentRole.SECONDARY
        ),
        HomeShortcutType.SETTINGS to ShortcutVisualSpec(
            symbolLabel = "Config",
            emblemDrawable = R.drawable.ic_emblem_settings_gear,
            characterArtAssetPath = MANGEKYO_EYE_ASSET_PATH,
            tintColorRole = AccentRole.TEXT_PRIMARY
        )
    )
}
