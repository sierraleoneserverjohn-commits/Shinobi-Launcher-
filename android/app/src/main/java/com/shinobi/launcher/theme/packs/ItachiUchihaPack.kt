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
 * ITACHI UCHIHA EDITION — THE SHINOBI OF SACRIFICE.
 *
 * Independent launcher theme collection built on obsidian black (#08090D),
 * deep crimson (#480C18), Sharingan red (#A8172D), blood-red highlights (#D92738),
 * silver ash (#B7A9A0), and subtle charcoal (#17171D).
 *
 * Uses [HomeLayoutVariant.ITACHI_MANGEKYO] to render the rotating Mangekyo Sharingan
 * clock centerpiece, circular 4-destination Sharingan navigation ring (Apps, Music,
 * Gallery, Settings), flapping crow backdrop flight paths, drifting crimson chakra
 * atmosphere, optional Susanoo spectral overlay, dark glass dock, and dark theme drawer.
 */
object ItachiUchihaPack : ShinobiThemePack {

    private const val ASSET_ROOT = "themes/itachi_akatsuki"
    const val SUSANOO_LAYER_ASSET_PATH = "$ASSET_ROOT/itachi_susanoo.webp"

    override val themeId: String = "itachi_akatsuki"
    override val collectionId: String = "itachi"
    override val collectionName: String = "Itachi Uchiha"
    override val characterName: String = "Itachi Uchiha"
    override val transformationName: String = "Mangekyō Awakening"
    override val editionTitle: String = "ITACHI UCHIHA EDITION — THE SHINOBI OF SACRIFICE"
    override val tagline: String = "The Shinobi of Sacrifice."
    override val description: String =
        "Dark obsidian-charcoal sanctuary illuminated by controlled Mangekyō Sharingan crimson " +
            "and silver ash. Features a rotating Mangekyō clock centerpiece, circular Sharingan " +
            "ability navigation, animated crows, and optional spectral Susanoo atmosphere."

    override val layoutVariant: HomeLayoutVariant = HomeLayoutVariant.ITACHI_MANGEKYO

    override val greetingsByHour: List<GreetingWindow> = listOf(
        GreetingWindow(
            startHourInclusive = 5,
            endHourExclusive = 12,
            line = "Forgive me, another dawn.",
            subline = "Silent resolve before the village stirs."
        ),
        GreetingWindow(
            startHourInclusive = 12,
            endHourExclusive = 17,
            line = "Measure every illusion.",
            subline = "Sharp stillness beneath quiet shadows."
        ),
        GreetingWindow(
            startHourInclusive = 17,
            endHourExclusive = 21,
            line = "Crimson moon ascending.",
            subline = "Crows gather as twilight deepens."
        ),
        GreetingWindow(
            startHourInclusive = 0,
            endHourExclusive = 5,
            line = "Under the shadow of the leaf.",
            subline = "Tsukuyomi watch in unbroken silence."
        ),
        GreetingWindow(
            startHourInclusive = 21,
            endHourExclusive = 24,
            line = "Mangekyō watch.",
            subline = "Dark skies guard what remains unseen."
        )
    )

    override val motivationalQuotes: List<String> = listOf(
        "MEASURE EVERY ILLUSION.",
        "SOMETIMES SILENCE SPEAKS LOUDER.",
        "TRUE STRENGTH LIVES BEHIND SACRIFICE.",
        "SEE BEYOND WHAT YOUR EYES REVEAL.",
        "NOT EVERY BATTLE IS WON BY FIGHTING.",
        "THE HARDEST PATHS HIDE THE DEEPEST PURPOSE."
    )

    override val palette: ShinobiPalette = ShinobiPalette(
        backgroundDeep = Color(0xFF08090D),       // Obsidian black
        backgroundMid = Color(0xFF17171D),        // Subtle charcoal
        surfaceGlass = Color(0xFF17171D),         // Smoked obsidian charcoal glass
        surfaceGlassElevated = Color(0xFF1F1217), // Deep crimson-tinted charcoal panel
        borderHairline = Color(0x40A8172D),       // Controlled Sharingan red hairline
        primaryAccent = Color(0xFFA8172D),        // Sharingan red
        secondaryAccent = Color(0xFFD92738),      // Blood-red highlight
        sageAccent = Color(0xFF480C18),           // Deep crimson shadow
        textPrimary = Color(0xFFF3EEEC),          // Soft moonlight alabaster
        textSecondary = Color(0xFFB7A9A0),        // Silver ash
        textMuted = Color(0xFF837874),            // Weathered slate ash
        particlePrimary = Color(0xFFD92738),      // Blood-red chakra sparks
        particleSecondary = Color(0xFFA8172D)     // Deep Sharingan embers
    )

    override val assets: ShinobiAssetSpec = ShinobiAssetSpec(
        homeWallpaperAssetPath = "$ASSET_ROOT/itachi_home.webp",
        heroCharacterCutoutAssetPath = "$ASSET_ROOT/itachi_portrait.webp",
        themePreviewHeroAssetPath = "$ASSET_ROOT/itachi_banner.webp",
        themePreviewWallpaperAssetPath = "$ASSET_ROOT/itachi_home.webp",
        themePreviewIconsAssetPath = "$ASSET_ROOT/itachi_banner.webp",
        fallbackWallpaperDrawable = R.drawable.placeholder_sage_wallpaper,
        brandEmblemDrawable = R.drawable.ic_emblem_sharingan
    )

    override val clockSpec: ShinobiClockSpec = ShinobiClockSpec(
        hourColorRole = AccentRole.TEXT_PRIMARY,
        minuteColorRole = AccentRole.SECONDARY,
        letterSpacingSp = -1.6f,
        dividerEmblem = true
    )

    override val widgetSpec: ShinobiWidgetSpec = ShinobiWidgetSpec(
        cornerRadiusDp = 16f,
        glassAlpha = 0.78f,
        borderAlpha = 0.28f,
        useWarmTopScrim = false
    )

    override val drawerSpec: ShinobiDrawerSpec = ShinobiDrawerSpec(
        sheetCornerRadiusDp = 24f,
        backdropScrimAlpha = 0.90f,
        searchPlaceholder = "Search in Tsukuyomi archive..."
    )

    override val motionSpec: ShinobiMotionSpec = ShinobiMotionSpec(
        particleDriftSpeed = 0.28f,
        particleSizeMinDp = 1.4f,
        particleSizeMaxDp = 3.8f,
        drawerSpringDamping = 0.86f,
        onboardingFadeMillis = 560
    )

    override val shortcutVisuals: Map<HomeShortcutType, ShortcutVisualSpec> = mapOf(
        HomeShortcutType.PHONE to ShortcutVisualSpec(
            symbolLabel = "Call",
            emblemDrawable = R.drawable.ic_emblem_spiral,
            characterArtAssetPath = "$ASSET_ROOT/itachi_portrait.webp",
            tintColorRole = AccentRole.SECONDARY
        ),
        HomeShortcutType.MESSAGES to ShortcutVisualSpec(
            symbolLabel = "Cipher",
            emblemDrawable = R.drawable.ic_emblem_scroll,
            characterArtAssetPath = "$ASSET_ROOT/itachi_portrait.webp",
            tintColorRole = AccentRole.PRIMARY
        ),
        HomeShortcutType.CAMERA to ShortcutVisualSpec(
            symbolLabel = "Sharingan",
            emblemDrawable = R.drawable.ic_emblem_sharingan,
            characterArtAssetPath = "$ASSET_ROOT/itachi_portrait.webp",
            tintColorRole = AccentRole.SECONDARY
        ),
        HomeShortcutType.GALLERY to ShortcutVisualSpec(
            symbolLabel = "Memory",
            emblemDrawable = R.drawable.ic_emblem_sage_eye,
            characterArtAssetPath = "$ASSET_ROOT/itachi_portrait.webp",
            tintColorRole = AccentRole.PRIMARY
        ),
        HomeShortcutType.MUSIC to ShortcutVisualSpec(
            symbolLabel = "Echo",
            emblemDrawable = R.drawable.ic_emblem_thunder,
            characterArtAssetPath = "$ASSET_ROOT/itachi_portrait.webp",
            tintColorRole = AccentRole.SECONDARY
        ),
        HomeShortcutType.BROWSER to ShortcutVisualSpec(
            symbolLabel = "Crow",
            emblemDrawable = R.drawable.ic_emblem_shuriken,
            characterArtAssetPath = "$ASSET_ROOT/itachi_portrait.webp",
            tintColorRole = AccentRole.TEXT_PRIMARY
        ),
        HomeShortcutType.SETTINGS to ShortcutVisualSpec(
            symbolLabel = "Seal",
            emblemDrawable = R.drawable.ic_emblem_settings_gear,
            characterArtAssetPath = "$ASSET_ROOT/itachi_portrait.webp",
            tintColorRole = AccentRole.TEXT_PRIMARY
        )
    )
}
