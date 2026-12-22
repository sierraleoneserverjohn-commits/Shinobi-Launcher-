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
 * JIRAIYA EDITION — THE LEGENDARY TOAD SAGE.
 *
 * Independent launcher theme edition belonging to the Naruto collection alongside
 * Naruto Sage Mode, Kurama Edition, Minato Yellow Flash, and Sasuke Ultimate Shadow.
 * Built around warm orange (#EA580C), deep crimson (#991B1B), ivory white (#FAF3E0),
 * dark charcoal (#120C0B), and subtle golden sage energy (#F59E0B).
 *
 * Uses [HomeLayoutVariant.JIRAIYA_SAGE] with:
 *  - Seamless twilight Mount Myoboku Jiraiya home wallpaper (`jiraiya_home.webp`)
 *  - Interactive Sage Mode portrait cutout with red eye pigmentation (`jiraiya_cutout.webp`)
 *  - Distinct discovery widescreen banner (`jiraiya_banner.webp`) & detail hero (`jiraiya_detail.webp`)
 *  - Separate elder sage toads Fukasaku & Shima (`jiraiya_fukasaku_shima.webp`)
 *  - Screen-blended colossal Gamabunta summoning atmosphere (`jiraiya_gamabunta.webp`)
 *  - Multi-layer rotating Giant Rasengan vortex (`jiraiya_rasengan.webp`)
 *  - Canonical Toad Sage Mode Eye emblem (`jiraiya_sage_eye.webp`)
 *  - Unique ivory & crimson ninja-scroll navigation bar (`Apps`, `Music`, `Gallery`, `Settings`)
 */
object JiraiyaLegendaryToadSagePack : ShinobiThemePack {

    private const val ASSET_ROOT = "themes/jiraiya_legendary_toad_sage"
    const val DETAIL_HERO_ASSET_PATH = "$ASSET_ROOT/jiraiya_detail.webp"
    const val FUKASAKU_SHIMA_ASSET_PATH = "$ASSET_ROOT/jiraiya_fukasaku_shima.webp"
    const val GAMABUNTA_LAYER_ASSET_PATH = "$ASSET_ROOT/jiraiya_gamabunta.webp"
    const val RASENGAN_LAYER_ASSET_PATH = "$ASSET_ROOT/jiraiya_rasengan.webp"
    const val SAGE_EYE_ASSET_PATH = "$ASSET_ROOT/jiraiya_sage_eye.webp"

    override val themeId: String = "jiraiya_legendary_toad_sage"
    override val collectionId: String = "naruto"
    override val collectionName: String = "Naruto"
    override val characterName: String = "Jiraiya"
    override val transformationName: String = "The Legendary Toad Sage"
    override val editionTitle: String = "JIRAIYA EDITION — THE LEGENDARY TOAD SAGE"
    override val tagline: String = "Gallant Sage. Unyielding Will."
    override val description: String =
        "Warm Mount Myoboku sanctuary crafted in crimson haori, ivory scroll parchment, " +
            "dark charcoal stone, and golden natural energy. Features interactive Sage Mode eye activation, " +
            "Fukasaku & Shima floating guardians, screen-blended Gamabunta summoning mist, " +
            "a multi-layer rotating Giant Rasengan, and unique ninja-scroll navigation."

    override val layoutVariant: HomeLayoutVariant = HomeLayoutVariant.JIRAIYA_SAGE

    override val greetingsByHour: List<GreetingWindow> = listOf(
        GreetingWindow(
            startHourInclusive = 5,
            endHourExclusive = 12,
            line = "Morning mist over Mount Myoboku.",
            subline = "Gather natural energy and write a gallant chapter."
        ),
        GreetingWindow(
            startHourInclusive = 12,
            endHourExclusive = 17,
            line = "The Tale of the Gutsy Ninja continues.",
            subline = "Summoning scroll ready — keep your spirit burning."
        ),
        GreetingWindow(
            startHourInclusive = 17,
            endHourExclusive = 21,
            line = "Sunset gilds the Toad Sage peaks.",
            subline = "Fukasaku and Shima stand guard beside your chakra."
        ),
        GreetingWindow(
            startHourInclusive = 0,
            endHourExclusive = 5,
            line = "Quiet ink beneath the lantern.",
            subline = "Gamabunta watches calmly through the midnight smoke."
        ),
        GreetingWindow(
            startHourInclusive = 21,
            endHourExclusive = 24,
            line = "Lantern light and sage stillness.",
            subline = "Warm embers guard the path of true peace."
        )
    )

    override val motivationalQuotes: List<String> = listOf(
        "RISE AGAIN, NO MATTER WHAT.",
        "NEVER STOP BELIEVING IN TOMORROW.",
        "A TRUE LEGEND NEVER GIVES UP.",
        "YOUR JOURNEY IS YOUR GREATEST STORY.",
        "PASS YOUR HOPE TO THE NEXT GENERATION."
    )

    override val palette: ShinobiPalette = ShinobiPalette(
        backgroundDeep = Color(0xFF120C0B),       // Deep dark charcoal ink
        backgroundMid = Color(0xFF231311),        // Warm crimson-charcoal twilight
        surfaceGlass = Color(0xFF1B1210),         // Charred cedar-scroll dark glass
        surfaceGlassElevated = Color(0xFF2A1815), // Elevated crimson-ember panel
        borderHairline = Color(0x66EA580C),       // Warm orange chakra hairline
        primaryAccent = Color(0xFF991B1B),        // Deep Jiraiya haori crimson
        secondaryAccent = Color(0xFFEA580C),      // Warm Toad Sage orange
        sageAccent = Color(0xFFF59E0B),           // Golden natural sage energy
        textPrimary = Color(0xFFFAF3E0),          // Warm ivory scroll white
        textSecondary = Color(0xFFE7D8C0),        // Aged parchment cream
        textMuted = Color(0xFFB5A18B),            // Muted warm sandstone
        particlePrimary = Color(0xFFF59E0B),      // Golden sage motes
        particleSecondary = Color(0xFFEA580C)     // Warm orange chakra sparks
    )

    override val assets: ShinobiAssetSpec = ShinobiAssetSpec(
        homeWallpaperAssetPath = "$ASSET_ROOT/jiraiya_home.webp",
        heroCharacterCutoutAssetPath = "$ASSET_ROOT/jiraiya_cutout.webp",
        themePreviewHeroAssetPath = "$ASSET_ROOT/jiraiya_banner.webp",
        themePreviewWallpaperAssetPath = DETAIL_HERO_ASSET_PATH,
        themePreviewIconsAssetPath = SAGE_EYE_ASSET_PATH,
        fallbackWallpaperDrawable = R.drawable.placeholder_sage_wallpaper,
        brandEmblemDrawable = R.drawable.ic_emblem_toad_sage_eye
    )

    override val clockSpec: ShinobiClockSpec = ShinobiClockSpec(
        hourColorRole = AccentRole.TEXT_PRIMARY,
        minuteColorRole = AccentRole.SAGE,
        letterSpacingSp = -1.4f,
        dividerEmblem = true
    )

    override val widgetSpec: ShinobiWidgetSpec = ShinobiWidgetSpec(
        cornerRadiusDp = 16f,
        glassAlpha = 0.80f,
        borderAlpha = 0.40f,
        useWarmTopScrim = true
    )

    override val drawerSpec: ShinobiDrawerSpec = ShinobiDrawerSpec(
        sheetCornerRadiusDp = 24f,
        backdropScrimAlpha = 0.90f,
        searchPlaceholder = "Search the Toad Sage scroll..."
    )

    override val motionSpec: ShinobiMotionSpec = ShinobiMotionSpec(
        particleDriftSpeed = 0.34f,
        particleSizeMinDp = 1.6f,
        particleSizeMaxDp = 4.2f,
        drawerSpringDamping = 0.82f,
        onboardingFadeMillis = 520
    )

    override val shortcutVisuals: Map<HomeShortcutType, ShortcutVisualSpec> = mapOf(
        HomeShortcutType.PHONE to ShortcutVisualSpec(
            symbolLabel = "Scroll",
            emblemDrawable = R.drawable.ic_emblem_oil_mark,
            characterArtAssetPath = "$ASSET_ROOT/jiraiya_cutout.webp",
            tintColorRole = AccentRole.SECONDARY
        ),
        HomeShortcutType.MESSAGES to ShortcutVisualSpec(
            symbolLabel = "Tales",
            emblemDrawable = R.drawable.ic_emblem_scroll,
            characterArtAssetPath = FUKASAKU_SHIMA_ASSET_PATH,
            tintColorRole = AccentRole.SAGE
        ),
        HomeShortcutType.CAMERA to ShortcutVisualSpec(
            symbolLabel = "Sage Eye",
            emblemDrawable = R.drawable.ic_emblem_toad_sage_eye,
            characterArtAssetPath = SAGE_EYE_ASSET_PATH,
            tintColorRole = AccentRole.SECONDARY
        ),
        HomeShortcutType.GALLERY to ShortcutVisualSpec(
            symbolLabel = "Summon",
            emblemDrawable = R.drawable.ic_emblem_oil_mark,
            characterArtAssetPath = GAMABUNTA_LAYER_ASSET_PATH,
            tintColorRole = AccentRole.PRIMARY
        ),
        HomeShortcutType.MUSIC to ShortcutVisualSpec(
            symbolLabel = "Rasengan",
            emblemDrawable = R.drawable.ic_emblem_giant_rasengan,
            characterArtAssetPath = RASENGAN_LAYER_ASSET_PATH,
            tintColorRole = AccentRole.SAGE
        ),
        HomeShortcutType.BROWSER to ShortcutVisualSpec(
            symbolLabel = "Myoboku",
            emblemDrawable = R.drawable.ic_emblem_oil_mark,
            characterArtAssetPath = DETAIL_HERO_ASSET_PATH,
            tintColorRole = AccentRole.SECONDARY
        ),
        HomeShortcutType.SETTINGS to ShortcutVisualSpec(
            symbolLabel = "Seal",
            emblemDrawable = R.drawable.ic_emblem_settings_gear,
            characterArtAssetPath = "$ASSET_ROOT/jiraiya_cutout.webp",
            tintColorRole = AccentRole.TEXT_PRIMARY
        )
    )
}
