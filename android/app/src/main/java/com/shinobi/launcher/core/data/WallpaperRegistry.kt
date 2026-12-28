package com.shinobi.launcher.core.data

import com.shinobi.launcher.core.model.WallpaperAspect
import com.shinobi.launcher.core.model.WallpaperCategory
import com.shinobi.launcher.core.model.WallpaperImplementationStatus
import com.shinobi.launcher.core.model.WallpaperItem
import com.shinobi.launcher.core.model.WallpaperTarget
import com.shinobi.launcher.core.model.WallpaperType

/**
 * Single central registry for all verified existing Shinobi Launcher wallpapers.
 *
 * Phase 1 inventory notes:
 * - Static wallpapers: 23 verified genuine artwork assets across all 7 registered theme packs
 *   (portrait home wallpapers, scenic background variation, vertical portraits/detail views,
 *   and widescreen hero/banner variations).
 * - Live entries: 7 existing in-app Compose animated theme backdrops, explicitly marked
 *   [WallpaperImplementationStatus.IN_APP_ANIMATED_BACKDROP] because the current Android
 *   project does NOT contain any system [android.service.wallpaper.WallpaperService] services.
 * - Excluded non-wallpaper assets (decorative overlays, transparent cutouts, and icon emblems):
 *   `minato_cutout.webp`, `sasuke_cutout.webp`, `jiraiya_cutout.webp`, `kakashi_cutout.webp`,
 *   `jiraiya_fukasaku_shima.webp`, `itachi_susanoo.webp`, `sasuke_susanoo.webp`,
 *   `sasuke_chidori.webp`, `jiraiya_gamabunta.webp`, `kakashi_susanoo.webp`,
 *   `kakashi_raikiri.webp`, `sasuke_mangekyo.webp`, `sasuke_rinnegan.webp`,
 *   `jiraiya_rasengan.webp`, `jiraiya_sage_eye.webp`, `kakashi_sharingan.webp`,
 *   `kakashi_kamui_mangekyo.webp`, `kakashi_kamui_vortex.webp`, and vector drawables.
 */
object WallpaperRegistry {

    private val ALL_STATIC_TARGETS: Set<WallpaperTarget> = setOf(
        WallpaperTarget.HOME,
        WallpaperTarget.LOCK,
        WallpaperTarget.BOTH
    )

    val allWallpapers: List<WallpaperItem> = listOf(
        // --- Naruto Sage Mode (4 verified static wallpapers) ---
        WallpaperItem(
            id = "naruto_sage_home",
            title = "Sage Mode Home",
            subtitle = "Mount Myoboku portrait edition",
            characterKey = "naruto",
            characterName = "Naruto",
            collectionId = "naruto",
            themeId = "naruto_sage_mode",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/naruto_sage_mode/naruto_sage_home.webp",
            previewAssetPath = "themes/naruto_sage_mode/naruto_sage_home.webp",
            dimensionsLabel = "1080 × 1920",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            accentHex = 0xFFE05226
        ),
        WallpaperItem(
            id = "naruto_sage_portrait",
            title = "Sage Mode Portrait",
            subtitle = "Vertical senjutsu focus artwork",
            characterKey = "naruto",
            characterName = "Naruto",
            collectionId = "naruto",
            themeId = "naruto_sage_mode",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/naruto_sage_mode/naruto_sage_portrait.webp",
            previewAssetPath = "themes/naruto_sage_mode/naruto_sage_portrait.webp",
            dimensionsLabel = "900 × 1200",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            accentHex = 0xFFF0B342
        ),
        WallpaperItem(
            id = "naruto_sage_hero",
            title = "Sage Mode Horizon",
            subtitle = "Widescreen sage dusk scene",
            characterKey = "naruto",
            characterName = "Naruto",
            collectionId = "naruto",
            themeId = "naruto_sage_mode",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.WIDESCREEN,
            assetPath = "themes/naruto_sage_mode/naruto_sage_hero.webp",
            previewAssetPath = "themes/naruto_sage_mode/naruto_sage_hero.webp",
            dimensionsLabel = "1280 × 720",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            accentHex = 0xFFE05226
        ),
        WallpaperItem(
            id = "naruto_sage_banner",
            title = "Sage Mode Banner",
            subtitle = "Widescreen edition showcase",
            characterKey = "naruto",
            characterName = "Naruto",
            collectionId = "naruto",
            themeId = "naruto_sage_mode",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.WIDESCREEN,
            assetPath = "themes/naruto_sage_mode/naruto_sage_banner.webp",
            previewAssetPath = "themes/naruto_sage_mode/naruto_sage_banner.webp",
            dimensionsLabel = "1280 × 720",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            accentHex = 0xFF6B8E6E
        ),

        // --- Naruto Kurama Edition (3 verified static wallpapers) ---
        WallpaperItem(
            id = "naruto_kurama_home",
            title = "Kurama Awakened",
            subtitle = "Nine-Tails portrait home edition",
            characterKey = "naruto",
            characterName = "Naruto",
            collectionId = "naruto",
            themeId = "naruto_kurama",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/naruto_kurama/kurama_home.jpg",
            previewAssetPath = "themes/naruto_kurama/kurama_home.jpg",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            accentHex = 0xFFE83A24
        ),
        WallpaperItem(
            id = "naruto_kurama_portrait",
            title = "Kurama Portrait",
            subtitle = "Vertical crimson chakra poster",
            characterKey = "naruto",
            characterName = "Naruto",
            collectionId = "naruto",
            themeId = "naruto_kurama",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/naruto_kurama/kurama_portrait.jpg",
            previewAssetPath = "themes/naruto_kurama/kurama_portrait.jpg",
            dimensionsLabel = "896 × 1200",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            accentHex = 0xFFFFB020
        ),
        WallpaperItem(
            id = "naruto_kurama_banner",
            title = "Kurama Unleashed",
            subtitle = "Widescreen fiery aura artwork",
            characterKey = "naruto",
            characterName = "Naruto",
            collectionId = "naruto",
            themeId = "naruto_kurama",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.WIDESCREEN,
            assetPath = "themes/naruto_kurama/kurama_banner.jpg",
            previewAssetPath = "themes/naruto_kurama/kurama_banner.jpg",
            dimensionsLabel = "1376 × 768",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            accentHex = 0xFFE83A24
        ),

        // --- Itachi Uchiha Edition (3 verified static wallpapers) ---
        WallpaperItem(
            id = "itachi_home",
            title = "Itachi Nightfall",
            subtitle = "Obsidian portrait home edition",
            characterKey = "itachi",
            characterName = "Itachi",
            collectionId = "itachi",
            themeId = "itachi_akatsuki",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/itachi_akatsuki/itachi_home.webp",
            previewAssetPath = "themes/itachi_akatsuki/itachi_home.webp",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            accentHex = 0xFFD92738
        ),
        WallpaperItem(
            id = "itachi_portrait",
            title = "Itachi Akatsuki",
            subtitle = "Vertical crimson silhouette",
            characterKey = "itachi",
            characterName = "Itachi",
            collectionId = "itachi",
            themeId = "itachi_akatsuki",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/itachi_akatsuki/itachi_portrait.webp",
            previewAssetPath = "themes/itachi_akatsuki/itachi_portrait.webp",
            dimensionsLabel = "896 × 1200",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            accentHex = 0xFFB91C1C
        ),
        WallpaperItem(
            id = "itachi_banner",
            title = "Itachi Crimson Moon",
            subtitle = "Widescreen Mangekyō banner",
            characterKey = "itachi",
            characterName = "Itachi",
            collectionId = "itachi",
            themeId = "itachi_akatsuki",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.WIDESCREEN,
            assetPath = "themes/itachi_akatsuki/itachi_banner.webp",
            previewAssetPath = "themes/itachi_akatsuki/itachi_banner.webp",
            dimensionsLabel = "1280 × 714",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            accentHex = 0xFFD92738
        ),

        // --- Minato Namikaze Edition (4 verified static wallpapers incl. clean scenic sky) ---
        WallpaperItem(
            id = "minato_home",
            title = "Yellow Flash Home",
            subtitle = "Fourth Hokage portrait edition",
            characterKey = "minato",
            characterName = "Minato",
            collectionId = "naruto",
            themeId = "minato_yellow_flash",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/minato_yellow_flash/minato_home.webp",
            previewAssetPath = "themes/minato_yellow_flash/minato_home.webp",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            accentHex = 0xFFF5B700
        ),
        WallpaperItem(
            id = "minato_bg_sky",
            title = "Hokage Monument Sky",
            subtitle = "Clean night sky scenic variation",
            characterKey = "minato",
            characterName = "Minato",
            collectionId = "naruto",
            themeId = "minato_yellow_flash",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/minato_yellow_flash/minato_bg_sky.webp",
            previewAssetPath = "themes/minato_yellow_flash/minato_bg_sky.webp",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            accentHex = 0xFF38BDF8
        ),
        WallpaperItem(
            id = "minato_portrait",
            title = "Fourth Hokage Portrait",
            subtitle = "Vertical golden flash artwork",
            characterKey = "minato",
            characterName = "Minato",
            collectionId = "naruto",
            themeId = "minato_yellow_flash",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/minato_yellow_flash/minato_portrait.webp",
            previewAssetPath = "themes/minato_yellow_flash/minato_portrait.webp",
            dimensionsLabel = "896 × 1200",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            accentHex = 0xFFF5B700
        ),
        WallpaperItem(
            id = "minato_banner",
            title = "Yellow Flash Banner",
            subtitle = "Widescreen Konoha flash artwork",
            characterKey = "minato",
            characterName = "Minato",
            collectionId = "naruto",
            themeId = "minato_yellow_flash",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.WIDESCREEN,
            assetPath = "themes/minato_yellow_flash/minato_banner.webp",
            previewAssetPath = "themes/minato_yellow_flash/minato_banner.webp",
            dimensionsLabel = "1280 × 714",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            accentHex = 0xFFEAB308
        ),

        // --- Sasuke Uchiha Edition (3 verified static wallpapers) ---
        WallpaperItem(
            id = "sasuke_home",
            title = "Ultimate Shadow Home",
            subtitle = "Dark sky portrait home edition",
            characterKey = "sasuke",
            characterName = "Sasuke",
            collectionId = "naruto",
            themeId = "sasuke_ultimate_shadow",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/sasuke_ultimate_shadow/sasuke_home.webp",
            previewAssetPath = "themes/sasuke_ultimate_shadow/sasuke_home.webp",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            accentHex = 0xFF9333EA
        ),
        WallpaperItem(
            id = "sasuke_detail",
            title = "Shadow Awakening",
            subtitle = "Vertical lightning & violet portrait",
            characterKey = "sasuke",
            characterName = "Sasuke",
            collectionId = "naruto",
            themeId = "sasuke_ultimate_shadow",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/sasuke_ultimate_shadow/sasuke_detail.webp",
            previewAssetPath = "themes/sasuke_ultimate_shadow/sasuke_detail.webp",
            dimensionsLabel = "768 × 1024",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            accentHex = 0xFF38BDF8
        ),
        WallpaperItem(
            id = "sasuke_banner",
            title = "Ultimate Shadow Banner",
            subtitle = "Widescreen Susanoo & Chidori",
            characterKey = "sasuke",
            characterName = "Sasuke",
            collectionId = "naruto",
            themeId = "sasuke_ultimate_shadow",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.WIDESCREEN,
            assetPath = "themes/sasuke_ultimate_shadow/sasuke_banner.webp",
            previewAssetPath = "themes/sasuke_ultimate_shadow/sasuke_banner.webp",
            dimensionsLabel = "1280 × 714",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            accentHex = 0xFF7C3AED
        ),

        // --- Jiraiya Edition (3 verified static wallpapers) ---
        WallpaperItem(
            id = "jiraiya_home",
            title = "Mount Myoboku Twilight",
            subtitle = "Legendary Toad Sage home edition",
            characterKey = "jiraiya",
            characterName = "Jiraiya",
            collectionId = "naruto",
            themeId = "jiraiya_legendary_toad_sage",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/jiraiya_legendary_toad_sage/jiraiya_home.webp",
            previewAssetPath = "themes/jiraiya_legendary_toad_sage/jiraiya_home.webp",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            accentHex = 0xFFEA580C
        ),
        WallpaperItem(
            id = "jiraiya_detail",
            title = "Toad Sage Sunset",
            subtitle = "Vertical stone-toad showcase",
            characterKey = "jiraiya",
            characterName = "Jiraiya",
            collectionId = "naruto",
            themeId = "jiraiya_legendary_toad_sage",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/jiraiya_legendary_toad_sage/jiraiya_detail.webp",
            previewAssetPath = "themes/jiraiya_legendary_toad_sage/jiraiya_detail.webp",
            dimensionsLabel = "768 × 1024",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            accentHex = 0xFFF59E0B
        ),
        WallpaperItem(
            id = "jiraiya_banner",
            title = "Legendary Toad Sage",
            subtitle = "Widescreen scroll & sage banner",
            characterKey = "jiraiya",
            characterName = "Jiraiya",
            collectionId = "naruto",
            themeId = "jiraiya_legendary_toad_sage",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.WIDESCREEN,
            assetPath = "themes/jiraiya_legendary_toad_sage/jiraiya_banner.webp",
            previewAssetPath = "themes/jiraiya_legendary_toad_sage/jiraiya_banner.webp",
            dimensionsLabel = "1280 × 714",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            accentHex = 0xFFDC2626
        ),

        // --- Kakashi Hatake Edition (3 verified static wallpapers) ---
        WallpaperItem(
            id = "kakashi_home",
            title = "Copy Ninja Obsidian",
            subtitle = "Atmospheric portrait home edition",
            characterKey = "kakashi",
            characterName = "Kakashi",
            collectionId = "naruto",
            themeId = "kakashi_copy_ninja",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/kakashi_copy_ninja/kakashi_home.webp",
            previewAssetPath = "themes/kakashi_copy_ninja/kakashi_home.webp",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            accentHex = 0xFF0EA5E9
        ),
        WallpaperItem(
            id = "kakashi_detail",
            title = "Raikiri & Susanoo",
            subtitle = "Vertical lightning blade showcase",
            characterKey = "kakashi",
            characterName = "Kakashi",
            collectionId = "naruto",
            themeId = "kakashi_copy_ninja",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/kakashi_copy_ninja/kakashi_detail.webp",
            previewAssetPath = "themes/kakashi_copy_ninja/kakashi_detail.webp",
            dimensionsLabel = "768 × 1024",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            accentHex = 0xFF7C3AED
        ),
        WallpaperItem(
            id = "kakashi_banner",
            title = "Copy Ninja Banner",
            subtitle = "Widescreen Sharingan & Raikiri",
            characterKey = "kakashi",
            characterName = "Kakashi",
            collectionId = "naruto",
            themeId = "kakashi_copy_ninja",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.WIDESCREEN,
            assetPath = "themes/kakashi_copy_ninja/kakashi_banner.webp",
            previewAssetPath = "themes/kakashi_copy_ninja/kakashi_banner.webp",
            dimensionsLabel = "1280 × 714",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            accentHex = 0xFF38BDF8
        ),

        // --- Existing In-App Animated Backdrops (NOT Android WallpaperService live wallpapers) ---
        WallpaperItem(
            id = "live_naruto_sage_mode",
            title = "Sage Mode Live Backdrop",
            subtitle = "In-app animated launcher backdrop",
            characterKey = "naruto",
            characterName = "Naruto",
            collectionId = "naruto",
            themeId = "naruto_sage_mode",
            type = WallpaperType.LIVE,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/naruto_sage_mode/naruto_sage_home.webp",
            previewAssetPath = "themes/naruto_sage_mode/naruto_sage_home.webp",
            dimensionsLabel = "In-App Motion",
            implementationStatus = WallpaperImplementationStatus.IN_APP_ANIMATED_BACKDROP,
            supportedTargets = ALL_STATIC_TARGETS,
            motionSummary = "Natural-energy particles & subtle dusk glow inside Shinobi Launcher. Not a system WallpaperService.",
            accentHex = 0xFFE05226
        ),
        WallpaperItem(
            id = "live_naruto_kurama",
            title = "Kurama Live Backdrop",
            subtitle = "In-app animated launcher backdrop",
            characterKey = "naruto",
            characterName = "Naruto",
            collectionId = "naruto",
            themeId = "naruto_kurama",
            type = WallpaperType.LIVE,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/naruto_kurama/kurama_home.jpg",
            previewAssetPath = "themes/naruto_kurama/kurama_home.jpg",
            dimensionsLabel = "In-App Motion",
            implementationStatus = WallpaperImplementationStatus.IN_APP_ANIMATED_BACKDROP,
            supportedTargets = ALL_STATIC_TARGETS,
            motionSummary = "Rising embers, breathing zoom & fiery chakra lighting inside Shinobi Launcher. Not a system WallpaperService.",
            accentHex = 0xFFE83A24
        ),
        WallpaperItem(
            id = "live_itachi_akatsuki",
            title = "Itachi Live Backdrop",
            subtitle = "In-app animated launcher backdrop",
            characterKey = "itachi",
            characterName = "Itachi",
            collectionId = "itachi",
            themeId = "itachi_akatsuki",
            type = WallpaperType.LIVE,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/itachi_akatsuki/itachi_home.webp",
            previewAssetPath = "themes/itachi_akatsuki/itachi_home.webp",
            dimensionsLabel = "In-App Motion",
            implementationStatus = WallpaperImplementationStatus.IN_APP_ANIMATED_BACKDROP,
            supportedTargets = ALL_STATIC_TARGETS,
            motionSummary = "Animated crows, screen-blended Susanoo aura & crimson embers inside Shinobi Launcher. Not a system WallpaperService.",
            accentHex = 0xFFD92738
        ),
        WallpaperItem(
            id = "live_minato_yellow_flash",
            title = "Yellow Flash Live Backdrop",
            subtitle = "In-app animated launcher backdrop",
            characterKey = "minato",
            characterName = "Minato",
            collectionId = "naruto",
            themeId = "minato_yellow_flash",
            type = WallpaperType.LIVE,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/minato_yellow_flash/minato_home.webp",
            previewAssetPath = "themes/minato_yellow_flash/minato_home.webp",
            dimensionsLabel = "In-App Motion",
            implementationStatus = WallpaperImplementationStatus.IN_APP_ANIMATED_BACKDROP,
            supportedTargets = ALL_STATIC_TARGETS,
            motionSummary = "Teleportation flash, Flying Raijin seals & golden chakra motes inside Shinobi Launcher. Not a system WallpaperService.",
            accentHex = 0xFFF5B700
        ),
        WallpaperItem(
            id = "live_sasuke_ultimate_shadow",
            title = "Ultimate Shadow Live Backdrop",
            subtitle = "In-app animated launcher backdrop",
            characterKey = "sasuke",
            characterName = "Sasuke",
            collectionId = "naruto",
            themeId = "sasuke_ultimate_shadow",
            type = WallpaperType.LIVE,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/sasuke_ultimate_shadow/sasuke_home.webp",
            previewAssetPath = "themes/sasuke_ultimate_shadow/sasuke_home.webp",
            dimensionsLabel = "In-App Motion",
            implementationStatus = WallpaperImplementationStatus.IN_APP_ANIMATED_BACKDROP,
            supportedTargets = ALL_STATIC_TARGETS,
            motionSummary = "Breathing purple Susanoo, Chidori plasma & branching lightning inside Shinobi Launcher. Not a system WallpaperService.",
            accentHex = 0xFF9333EA
        ),
        WallpaperItem(
            id = "live_jiraiya_legendary_toad_sage",
            title = "Toad Sage Live Backdrop",
            subtitle = "In-app animated launcher backdrop",
            characterKey = "jiraiya",
            characterName = "Jiraiya",
            collectionId = "naruto",
            themeId = "jiraiya_legendary_toad_sage",
            type = WallpaperType.LIVE,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/jiraiya_legendary_toad_sage/jiraiya_home.webp",
            previewAssetPath = "themes/jiraiya_legendary_toad_sage/jiraiya_home.webp",
            dimensionsLabel = "In-App Motion",
            implementationStatus = WallpaperImplementationStatus.IN_APP_ANIMATED_BACKDROP,
            supportedTargets = ALL_STATIC_TARGETS,
            motionSummary = "Gamabunta summoning mist, Fukasaku & Shima float & golden motes inside Shinobi Launcher. Not a system WallpaperService.",
            accentHex = 0xFFEA580C
        ),
        WallpaperItem(
            id = "live_kakashi_copy_ninja",
            title = "Copy Ninja Live Backdrop",
            subtitle = "In-app animated launcher backdrop",
            characterKey = "kakashi",
            characterName = "Kakashi",
            collectionId = "naruto",
            themeId = "kakashi_copy_ninja",
            type = WallpaperType.LIVE,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/kakashi_copy_ninja/kakashi_home.webp",
            previewAssetPath = "themes/kakashi_copy_ninja/kakashi_home.webp",
            dimensionsLabel = "In-App Motion",
            implementationStatus = WallpaperImplementationStatus.IN_APP_ANIMATED_BACKDROP,
            supportedTargets = ALL_STATIC_TARGETS,
            motionSummary = "Raikiri lightning, Kamui vortex & Double Mangekyō Susanoo inside Shinobi Launcher. Not a system WallpaperService.",
            accentHex = 0xFF0EA5E9
        )
    )

    val staticWallpapers: List<WallpaperItem>
        get() = allWallpapers.filter { it.type == WallpaperType.STATIC }

    val liveWallpapers: List<WallpaperItem>
        get() = allWallpapers.filter { it.type == WallpaperType.LIVE }

    val systemLiveWallpapers: List<WallpaperItem>
        get() = allWallpapers.filter { it.isSystemLiveWallpaper }

    val categories: List<WallpaperCategory> = WallpaperCategory.entries

    /** Strict lookup — returns null instead of substituting another character's wallpaper. */
    fun findStrict(wallpaperId: String?): WallpaperItem? {
        if (wallpaperId.isNullOrBlank()) return null
        return allWallpapers.firstOrNull { it.id == wallpaperId }
    }

    fun filter(
        category: WallpaperCategory,
        query: String = ""
    ): List<WallpaperItem> {
        val q = query.trim().lowercase()
        return allWallpapers.filter { item ->
            val matchesCategory = when (category) {
                WallpaperCategory.ALL -> true
                WallpaperCategory.STATIC -> item.type == WallpaperType.STATIC
                WallpaperCategory.LIVE -> item.type == WallpaperType.LIVE
                WallpaperCategory.NARUTO -> item.characterKey == "naruto"
                WallpaperCategory.ITACHI -> item.characterKey == "itachi"
                WallpaperCategory.MINATO -> item.characterKey == "minato"
                WallpaperCategory.SASUKE -> item.characterKey == "sasuke"
                WallpaperCategory.JIRAIYA -> item.characterKey == "jiraiya"
                WallpaperCategory.KAKASHI -> item.characterKey == "kakashi"
            }
            if (!matchesCategory) return@filter false
            if (q.isEmpty()) return@filter true
            item.title.lowercase().contains(q) ||
                item.subtitle.lowercase().contains(q) ||
                item.characterName.lowercase().contains(q) ||
                item.themeId.lowercase().contains(q) ||
                item.implementationStatus.label.lowercase().contains(q)
        }
    }

    fun countForCategory(category: WallpaperCategory): Int = filter(category).size
}
