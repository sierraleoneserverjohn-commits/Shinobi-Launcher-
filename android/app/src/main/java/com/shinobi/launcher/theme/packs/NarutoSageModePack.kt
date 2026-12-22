package com.shinobi.launcher.theme.packs

import androidx.compose.ui.graphics.Color
import com.shinobi.launcher.R
import com.shinobi.launcher.core.model.HomeShortcutType
import com.shinobi.launcher.theme.AccentRole
import com.shinobi.launcher.theme.GreetingWindow
import com.shinobi.launcher.theme.ShinobiAssetSpec
import com.shinobi.launcher.theme.ShinobiClockSpec
import com.shinobi.launcher.theme.ShinobiDrawerSpec
import com.shinobi.launcher.theme.ShinobiMotionSpec
import com.shinobi.launcher.theme.ShinobiPalette
import com.shinobi.launcher.theme.ShinobiThemePack
import com.shinobi.launcher.theme.ShinobiWidgetSpec
import com.shinobi.launcher.theme.ShortcutVisualSpec

/**
 * VERSION 1 — Complete Naruto Sage Mode Theme Pack Definition.
 *
 * Visual language draws directly from the Sage Mode red-black cloak, warm amber
 * eye pigment, Mount Myoboku natural stone/sage tones, and deep obsidian dusk sky.
 *
 * Artwork assets are loaded from assets/themes/naruto_sage_mode/ when supplied by the
 * user with properly licensed media (see ASSET_MANIFEST.md). Missing images never
 * masquerade as genuine Naruto artwork — they render labeled placeholder slots.
 */
object NarutoSageModePack : ShinobiThemePack {

    private const val ASSET_ROOT = "themes/naruto_sage_mode"

    override val themeId: String = "naruto_sage_mode"
    override val collectionId: String = "naruto"
    override val collectionName: String = "Naruto"
    override val characterName: String = "Naruto"
    override val transformationName: String = "Sage Mode"
    override val editionTitle: String = "NARUTO — SAGE MODE EDITION"
    override val tagline: String = "Natural energy. Unshakeable focus."
    override val description: String =
        "Dark glass surfaces accented with Sage cloak vermilion, warm senjutsu gold, " +
            "and Mount Myoboku stone tones. Designed for portrait clarity and low battery overhead."

    override val greetingsByHour: List<GreetingWindow> = listOf(
        GreetingWindow(
            startHourInclusive = 5,
            endHourExclusive = 12,
            line = "Dawn training begins.",
            subline = "Natural energy is sharpest at sunrise."
        ),
        GreetingWindow(
            startHourInclusive = 12,
            endHourExclusive = 17,
            line = "Hold your stance.",
            subline = "Calm mind, clear perception."
        ),
        GreetingWindow(
            startHourInclusive = 17,
            endHourExclusive = 21,
            line = "Dusk over the valley.",
            subline = "Quiet focus before nightfall."
        ),
        GreetingWindow(
            startHourInclusive = 0,
            endHourExclusive = 5,
            line = "Stillness in the dark.",
            subline = "Rest restores the reserve."
        ),
        GreetingWindow(
            startHourInclusive = 21,
            endHourExclusive = 24,
            line = "Night watch active.",
            subline = "Conserve energy until morning."
        )
    )

    override val motivationalQuotes: List<String> = listOf(
        "NEVER ABANDON YOUR WAY.",
        "BELIEVE IN THE PATH AHEAD.",
        "YOUR PAIN CAN BECOME YOUR STRENGTH.",
        "NEVER GIVE UP ON YOUR DREAM.",
        "EVEN THE LONELY CAN FIND THEIR WAY."
    )

    override val palette: ShinobiPalette = ShinobiPalette(
        backgroundDeep = Color(0xFF0A0B0E),       // Obsidian dusk base
        backgroundMid = Color(0xFF15171C),        // Deep charcoal slate
        surfaceGlass = Color(0xFF18191E),         // Frosted dark glass tint
        surfaceGlassElevated = Color(0xFF222126), // Raised glass surface
        borderHairline = Color(0x28F6E7CF),       // Warm parchment hairline
        primaryAccent = Color(0xFFE05226),        // Sage cloak vermilion-orange
        secondaryAccent = Color(0xFFF0B342),      // Senjutsu amber gold
        sageAccent = Color(0xFF6B8E6E),           // Mount Myoboku muted sage moss
        textPrimary = Color(0xFFF5EFE3),          // Warm ivory
        textSecondary = Color(0xFFCBBFA9),        // Muted scroll sand
        textMuted = Color(0xFF8B8477),            // Weathered stone
        particlePrimary = Color(0xFFF0B342),      // Warm golden aura motes
        particleSecondary = Color(0xFF8AB58D)     // Subtle natural-energy motes
    )

    override val assets: ShinobiAssetSpec = ShinobiAssetSpec(
        homeWallpaperAssetPath = "$ASSET_ROOT/naruto_sage_home.webp",
        heroCharacterCutoutAssetPath = "$ASSET_ROOT/naruto_sage_portrait.webp",
        themePreviewHeroAssetPath = "$ASSET_ROOT/naruto_sage_banner.webp",
        themePreviewWallpaperAssetPath = "$ASSET_ROOT/naruto_sage_hero.webp",
        themePreviewIconsAssetPath = "$ASSET_ROOT/naruto_sage_banner.webp",
        fallbackWallpaperDrawable = R.drawable.placeholder_sage_wallpaper,
        brandEmblemDrawable = R.drawable.ic_emblem_sage_eye
    )

    override val clockSpec: ShinobiClockSpec = ShinobiClockSpec(
        hourColorRole = AccentRole.TEXT_PRIMARY,
        minuteColorRole = AccentRole.SECONDARY,
        letterSpacingSp = -2.5f,
        dividerEmblem = true
    )

    override val widgetSpec: ShinobiWidgetSpec = ShinobiWidgetSpec(
        cornerRadiusDp = 20f,
        glassAlpha = 0.56f,
        borderAlpha = 0.14f,
        useWarmTopScrim = true
    )

    override val drawerSpec: ShinobiDrawerSpec = ShinobiDrawerSpec(
        sheetCornerRadiusDp = 28f,
        backdropScrimAlpha = 0.82f,
        searchPlaceholder = "Search installed apps..."
    )

    override val motionSpec: ShinobiMotionSpec = ShinobiMotionSpec(
        particleDriftSpeed = 0.30f,
        particleSizeMinDp = 1.6f,
        particleSizeMaxDp = 4.0f,
        drawerSpringDamping = 0.84f,
        onboardingFadeMillis = 520
    )

    /**
     * Each shortcut binds to its own unique vector emblem AND its own independent
     * character-illustration asset path so no single image is ever repeated.
     */
    override val shortcutVisuals: Map<HomeShortcutType, ShortcutVisualSpec> = mapOf(
        HomeShortcutType.PHONE to ShortcutVisualSpec(
            symbolLabel = "Signal",
            emblemDrawable = R.drawable.ic_emblem_spiral,
            characterArtAssetPath = "$ASSET_ROOT/shortcuts/art_phone_sage.png",
            tintColorRole = AccentRole.PRIMARY
        ),
        HomeShortcutType.MESSAGES to ShortcutVisualSpec(
            symbolLabel = "Scroll",
            emblemDrawable = R.drawable.ic_emblem_scroll,
            characterArtAssetPath = "$ASSET_ROOT/shortcuts/art_messages_scroll.png",
            tintColorRole = AccentRole.SECONDARY
        ),
        HomeShortcutType.CAMERA to ShortcutVisualSpec(
            symbolLabel = "Lens",
            emblemDrawable = R.drawable.ic_emblem_sage_eye,
            characterArtAssetPath = "$ASSET_ROOT/shortcuts/art_camera_eye.png",
            tintColorRole = AccentRole.SECONDARY
        ),
        HomeShortcutType.GALLERY to ShortcutVisualSpec(
            symbolLabel = "Archive",
            emblemDrawable = R.drawable.ic_emblem_flame,
            characterArtAssetPath = "$ASSET_ROOT/shortcuts/art_gallery_cloak.png",
            tintColorRole = AccentRole.PRIMARY
        ),
        HomeShortcutType.MUSIC to ShortcutVisualSpec(
            symbolLabel = "Pulse",
            emblemDrawable = R.drawable.ic_emblem_thunder,
            characterArtAssetPath = "$ASSET_ROOT/shortcuts/art_music_myoboku.png",
            tintColorRole = AccentRole.SAGE
        ),
        HomeShortcutType.BROWSER to ShortcutVisualSpec(
            symbolLabel = "Scout",
            emblemDrawable = R.drawable.ic_emblem_shuriken,
            characterArtAssetPath = "$ASSET_ROOT/shortcuts/art_browser_horizon.png",
            tintColorRole = AccentRole.SAGE
        ),
        HomeShortcutType.SETTINGS to ShortcutVisualSpec(
            symbolLabel = "Forge",
            emblemDrawable = R.drawable.ic_emblem_settings_gear,
            characterArtAssetPath = "$ASSET_ROOT/shortcuts/art_settings_seal.png",
            tintColorRole = AccentRole.TEXT_PRIMARY
        )
    )
}
