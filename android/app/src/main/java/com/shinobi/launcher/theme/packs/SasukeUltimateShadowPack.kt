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
 * SASUKE UCHIHA EDITION — ULTIMATE SHADOW.
 *
 * Independent launcher theme edition belonging to the Naruto collection alongside
 * Naruto Sage Mode, Kurama Edition, and Minato Namikaze Edition — The Yellow Flash.
 * Built around obsidian black (#06070B), deep violet chakra (#6D28D9 / #9333EA),
 * Mangekyō crimson (#DC2626), electric Chidori blue (#38BDF8), and subtle silver (#CBD5E1).
 *
 * Uses [HomeLayoutVariant.SASUKE_SHADOW] with:
 *  - Dedicated dark-sky Sasuke home wallpaper (`sasuke_home.webp`)
 *  - Screen-blended armored purple Susanoo apparition (`sasuke_susanoo.webp`)
 *  - Screen-blended electric-blue Chidori plasma layer (`sasuke_chidori.webp`) + live Canvas lightning bolts
 *  - Canonical Eternal Mangekyō Sharingan (`sasuke_mangekyo.webp` + interactive Canvas crest)
 *  - Canonical 6-Tomoe Rinnegan (`sasuke_rinnegan.webp` + interactive Canvas crest)
 *  - Dedicated portrait cutout (`sasuke_cutout.webp`), widescreen banner (`sasuke_banner.webp`),
 *    and detail showcase artwork (`sasuke_detail.webp`)
 *  - Obsidian-glass circular Mangekyō-ring Shadow Navigation (`Apps`, `Music`, `Gallery`, `Settings`)
 */
object SasukeUltimateShadowPack : ShinobiThemePack {

    private const val ASSET_ROOT = "themes/sasuke_ultimate_shadow"
    const val DETAIL_HERO_ASSET_PATH = "$ASSET_ROOT/sasuke_detail.webp"
    const val SUSANOO_LAYER_ASSET_PATH = "$ASSET_ROOT/sasuke_susanoo.webp"
    const val CHIDORI_LAYER_ASSET_PATH = "$ASSET_ROOT/sasuke_chidori.webp"
    const val MANGEKYO_EYE_ASSET_PATH = "$ASSET_ROOT/sasuke_mangekyo.webp"
    const val RINNEGAN_EYE_ASSET_PATH = "$ASSET_ROOT/sasuke_rinnegan.webp"

    override val themeId: String = "sasuke_ultimate_shadow"
    override val collectionId: String = "naruto"
    override val collectionName: String = "Naruto"
    override val characterName: String = "Sasuke Uchiha"
    override val transformationName: String = "Ultimate Shadow"
    override val editionTitle: String = "SASUKE UCHIHA EDITION — ULTIMATE SHADOW"
    override val tagline: String = "Shadow Hokage. Eternal Eyes."
    override val description: String =
        "Obsidian sanctuary forged from deep Susanoo violet, razor-sharp Eternal Mangekyō crimson, " +
            "and crackling electric-blue Chidori. Features interactive Eternal Mangekyō & 6-Tomoe Rinnegan " +
            "eye activation, breathing spectral Susanoo armor, branching Chidori lightning, and custom Shadow ring navigation."

    override val layoutVariant: HomeLayoutVariant = HomeLayoutVariant.SASUKE_SHADOW

    override val greetingsByHour: List<GreetingWindow> = listOf(
        GreetingWindow(
            startHourInclusive = 5,
            endHourExclusive = 12,
            line = "Dawn cuts through shadow.",
            subline = "Silent vigil beyond the walls of Konoha."
        ),
        GreetingWindow(
            startHourInclusive = 12,
            endHourExclusive = 17,
            line = "Lightning holds no mercy.",
            subline = "Chidori hums softly along the blade edge."
        ),
        GreetingWindow(
            startHourInclusive = 17,
            endHourExclusive = 21,
            line = "Dusk awakens the Rinnegan.",
            subline = "Violet chakra ripples across the horizon."
        ),
        GreetingWindow(
            startHourInclusive = 0,
            endHourExclusive = 5,
            line = "Ultimate Shadow walks alone.",
            subline = "Eternal Mangekyō watching through the midnight storm."
        ),
        GreetingWindow(
            startHourInclusive = 21,
            endHourExclusive = 24,
            line = "Susanoo guards the night.",
            subline = "Crimson steel, violet armor, electric silence."
        )
    )

    override val motivationalQuotes: List<String> = listOf(
        "FORGE YOUR OWN DESTINY.",
        "STRENGTH IS BORN THROUGH STRUGGLE.",
        "NEVER LET YOUR PAST CONTROL YOU.",
        "FIND YOUR OWN REASON TO FIGHT.",
        "POWER WITHOUT PURPOSE IS EMPTY."
    )

    override val palette: ShinobiPalette = ShinobiPalette(
        backgroundDeep = Color(0xFF06070B),       // Deep obsidian black
        backgroundMid = Color(0xFF120C20),        // Shadowed violet midnight
        surfaceGlass = Color(0xFF0E0D17),         // Obsidian violet glass
        surfaceGlassElevated = Color(0xFF171326), // Elevated Susanoo slate card
        borderHairline = Color(0x529333EA),       // Controlled violet hairline
        primaryAccent = Color(0xFF6D28D9),        // Deep Susanoo violet
        secondaryAccent = Color(0xFF38BDF8),      // Electric Chidori blue
        sageAccent = Color(0xFFDC2626),           // Eternal Mangekyō crimson accent
        textPrimary = Color(0xFFE2E8F0),          // Crisp cool silver white
        textSecondary = Color(0xFFCBD5E1),        // Subtle silver highlight
        textMuted = Color(0xFF94A3B8),            // Cool ash silver
        particlePrimary = Color(0xFF9333EA),      // Violet Susanoo chakra embers
        particleSecondary = Color(0xFF38BDF8)     // Electric blue Chidori sparks
    )

    override val assets: ShinobiAssetSpec = ShinobiAssetSpec(
        homeWallpaperAssetPath = "$ASSET_ROOT/sasuke_home.webp",
        heroCharacterCutoutAssetPath = "$ASSET_ROOT/sasuke_cutout.webp",
        themePreviewHeroAssetPath = "$ASSET_ROOT/sasuke_banner.webp",
        themePreviewWallpaperAssetPath = DETAIL_HERO_ASSET_PATH,
        themePreviewIconsAssetPath = MANGEKYO_EYE_ASSET_PATH,
        fallbackWallpaperDrawable = R.drawable.placeholder_sage_wallpaper,
        brandEmblemDrawable = R.drawable.ic_emblem_eternal_mangekyo
    )

    override val clockSpec: ShinobiClockSpec = ShinobiClockSpec(
        hourColorRole = AccentRole.TEXT_PRIMARY,
        minuteColorRole = AccentRole.SECONDARY,
        letterSpacingSp = -1.6f,
        dividerEmblem = true
    )

    override val widgetSpec: ShinobiWidgetSpec = ShinobiWidgetSpec(
        cornerRadiusDp = 18f,
        glassAlpha = 0.80f,
        borderAlpha = 0.36f,
        useWarmTopScrim = false
    )

    override val drawerSpec: ShinobiDrawerSpec = ShinobiDrawerSpec(
        sheetCornerRadiusDp = 24f,
        backdropScrimAlpha = 0.90f,
        searchPlaceholder = "Search the Shadow drawer..."
    )

    override val motionSpec: ShinobiMotionSpec = ShinobiMotionSpec(
        particleDriftSpeed = 0.38f,
        particleSizeMinDp = 1.4f,
        particleSizeMaxDp = 4.0f,
        drawerSpringDamping = 0.82f,
        onboardingFadeMillis = 500
    )

    override val shortcutVisuals: Map<HomeShortcutType, ShortcutVisualSpec> = mapOf(
        HomeShortcutType.PHONE to ShortcutVisualSpec(
            symbolLabel = "Chidori",
            emblemDrawable = R.drawable.ic_emblem_chidori,
            characterArtAssetPath = "$ASSET_ROOT/sasuke_cutout.webp",
            tintColorRole = AccentRole.SECONDARY
        ),
        HomeShortcutType.MESSAGES to ShortcutVisualSpec(
            symbolLabel = "Scroll",
            emblemDrawable = R.drawable.ic_emblem_scroll,
            characterArtAssetPath = "$ASSET_ROOT/sasuke_cutout.webp",
            tintColorRole = AccentRole.PRIMARY
        ),
        HomeShortcutType.CAMERA to ShortcutVisualSpec(
            symbolLabel = "Mangekyō",
            emblemDrawable = R.drawable.ic_emblem_eternal_mangekyo,
            characterArtAssetPath = MANGEKYO_EYE_ASSET_PATH,
            tintColorRole = AccentRole.SAGE
        ),
        HomeShortcutType.GALLERY to ShortcutVisualSpec(
            symbolLabel = "Rinnegan",
            emblemDrawable = R.drawable.ic_emblem_rinnegan,
            characterArtAssetPath = RINNEGAN_EYE_ASSET_PATH,
            tintColorRole = AccentRole.PRIMARY
        ),
        HomeShortcutType.MUSIC to ShortcutVisualSpec(
            symbolLabel = "Voltage",
            emblemDrawable = R.drawable.ic_emblem_chidori,
            characterArtAssetPath = CHIDORI_LAYER_ASSET_PATH,
            tintColorRole = AccentRole.SECONDARY
        ),
        HomeShortcutType.BROWSER to ShortcutVisualSpec(
            symbolLabel = "Portal",
            emblemDrawable = R.drawable.ic_emblem_rinnegan,
            characterArtAssetPath = RINNEGAN_EYE_ASSET_PATH,
            tintColorRole = AccentRole.PRIMARY
        ),
        HomeShortcutType.SETTINGS to ShortcutVisualSpec(
            symbolLabel = "Crest",
            emblemDrawable = R.drawable.ic_emblem_settings_gear,
            characterArtAssetPath = "$ASSET_ROOT/sasuke_cutout.webp",
            tintColorRole = AccentRole.TEXT_PRIMARY
        )
    )
}
