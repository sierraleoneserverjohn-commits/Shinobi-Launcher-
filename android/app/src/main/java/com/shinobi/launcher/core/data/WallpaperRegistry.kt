package com.shinobi.launcher.core.data

import com.shinobi.launcher.core.model.WallpaperAspect
import com.shinobi.launcher.core.model.WallpaperCategory
import com.shinobi.launcher.core.model.WallpaperImplementationStatus
import com.shinobi.launcher.core.model.WallpaperItem
import com.shinobi.launcher.core.model.WallpaperTarget
import com.shinobi.launcher.core.model.WallpaperType

/**
 * Single central registry for all verified Shinobi Launcher wallpapers.
 *
 * Phase 2 inventory:
 * - Static wallpapers: 41 genuinely unique artwork assets across all 6 character collections
 *   (23 original assets + 18 newly generated 768×1376 portrait character transformation editions).
 * - Live wallpapers: 7 real Android [android.service.wallpaper.WallpaperService] services
 *   registered in AndroidManifest.xml with dedicated metadata XMLs and battery-conscious
 *   Canvas rendering engines.
 * - Zero duplicate static asset paths; zero decorative cutouts/overlays/emblems registered.
 */
object WallpaperRegistry {

    private val ALL_STATIC_TARGETS: Set<WallpaperTarget> = setOf(
        WallpaperTarget.HOME,
        WallpaperTarget.LOCK,
        WallpaperTarget.BOTH
    )

    val allWallpapers: List<WallpaperItem> = listOf(
        // =========================================================================
        // NARUTO COLLECTION (10 unique static editions across Young, Shippuden, Sage, Kurama, Six Paths)
        // =========================================================================
        WallpaperItem(
            id = "naruto_young_bridge",
            title = "Young Naruto Sunrise",
            subtitle = "Childhood Konoha bridge edition",
            characterKey = "naruto",
            characterName = "Naruto",
            transformation = "Young Naruto",
            collectionId = "naruto",
            themeId = "naruto_sage_mode",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/naruto_sage_mode/naruto_young_bridge.jpg",
            previewAssetPath = "themes/naruto_sage_mode/naruto_young_bridge.jpg",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            isFeatured = true,
            isRecentlyAdded = true,
            accentHex = 0xFFF59E0B
        ),
        WallpaperItem(
            id = "naruto_shippuden_rooftop",
            title = "Shippuden Dusk Watch",
            subtitle = "Village rooftop sunset edition",
            characterKey = "naruto",
            characterName = "Naruto",
            transformation = "Shippuden",
            collectionId = "naruto",
            themeId = "naruto_sage_mode",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/naruto_sage_mode/naruto_shippuden_rooftop.jpg",
            previewAssetPath = "themes/naruto_sage_mode/naruto_shippuden_rooftop.jpg",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            isFeatured = true,
            isRecentlyAdded = true,
            accentHex = 0xFFE85A24
        ),
        WallpaperItem(
            id = "naruto_sage_home",
            title = "Sage Mode Home",
            subtitle = "Mount Myoboku portrait edition",
            characterKey = "naruto",
            characterName = "Naruto",
            transformation = "Sage Mode",
            collectionId = "naruto",
            themeId = "naruto_sage_mode",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/naruto_sage_mode/naruto_sage_home.webp",
            previewAssetPath = "themes/naruto_sage_mode/naruto_sage_home.webp",
            dimensionsLabel = "1080 × 1920",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            isFeatured = true,
            accentHex = 0xFFE05226
        ),
        WallpaperItem(
            id = "naruto_sage_portrait",
            title = "Sage Mode Portrait",
            subtitle = "Vertical senjutsu focus artwork",
            characterKey = "naruto",
            characterName = "Naruto",
            transformation = "Sage Mode",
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
            transformation = "Sage Mode",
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
            transformation = "Sage Mode",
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
        WallpaperItem(
            id = "naruto_kurama_home",
            title = "Kurama Awakened",
            subtitle = "Nine-Tails portrait home edition",
            characterKey = "naruto",
            characterName = "Naruto",
            transformation = "Kurama",
            collectionId = "naruto",
            themeId = "naruto_kurama",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/naruto_kurama/kurama_home.jpg",
            previewAssetPath = "themes/naruto_kurama/kurama_home.jpg",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            isFeatured = true,
            accentHex = 0xFFE83A24
        ),
        WallpaperItem(
            id = "naruto_kurama_portrait",
            title = "Kurama Portrait",
            subtitle = "Vertical crimson chakra poster",
            characterKey = "naruto",
            characterName = "Naruto",
            transformation = "Kurama",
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
            transformation = "Kurama",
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
        WallpaperItem(
            id = "naruto_six_paths",
            title = "Six Paths Starlight",
            subtitle = "Truth-seeking orbs & golden cloak",
            characterKey = "naruto",
            characterName = "Naruto",
            transformation = "Six Paths",
            collectionId = "naruto",
            themeId = "naruto_kurama",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/naruto_kurama/naruto_six_paths.jpg",
            previewAssetPath = "themes/naruto_kurama/naruto_six_paths.jpg",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            isFeatured = true,
            isRecentlyAdded = true,
            accentHex = 0xFFF5C542
        ),

        // =========================================================================
        // ITACHI UCHIHA COLLECTION (6 unique static editions)
        // =========================================================================
        WallpaperItem(
            id = "itachi_young_prodigy",
            title = "Young Itachi Shrine",
            subtitle = "Autumn torii twilight edition",
            characterKey = "itachi",
            characterName = "Itachi",
            transformation = "Young Itachi",
            collectionId = "itachi",
            themeId = "itachi_akatsuki",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/itachi_akatsuki/itachi_young_prodigy.jpg",
            previewAssetPath = "themes/itachi_akatsuki/itachi_young_prodigy.jpg",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            isRecentlyAdded = true,
            accentHex = 0xFFD92738
        ),
        WallpaperItem(
            id = "itachi_anbu_rooftop",
            title = "Anbu Rain & Moon",
            subtitle = "Stealth rooftop porcelain mask",
            characterKey = "itachi",
            characterName = "Itachi",
            transformation = "Anbu",
            collectionId = "itachi",
            themeId = "itachi_akatsuki",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/itachi_akatsuki/itachi_anbu_rooftop.jpg",
            previewAssetPath = "themes/itachi_akatsuki/itachi_anbu_rooftop.jpg",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            isFeatured = true,
            isRecentlyAdded = true,
            accentHex = 0xFF94A3B8
        ),
        WallpaperItem(
            id = "itachi_susanoo_crimson",
            title = "Crimson Susanoo Rise",
            subtitle = "Volcanic spectral samurai aura",
            characterKey = "itachi",
            characterName = "Itachi",
            transformation = "Susanoo",
            collectionId = "itachi",
            themeId = "itachi_akatsuki",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/itachi_akatsuki/itachi_susanoo_crimson.jpg",
            previewAssetPath = "themes/itachi_akatsuki/itachi_susanoo_crimson.jpg",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            isFeatured = true,
            isRecentlyAdded = true,
            accentHex = 0xFFEF4444
        ),
        WallpaperItem(
            id = "itachi_home",
            title = "Itachi Nightfall",
            subtitle = "Obsidian portrait home edition",
            characterKey = "itachi",
            characterName = "Itachi",
            transformation = "Akatsuki",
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
            transformation = "Akatsuki",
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
            transformation = "Mangekyō",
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

        // =========================================================================
        // MINATO NAMIKAZE COLLECTION (7 unique static editions)
        // =========================================================================
        WallpaperItem(
            id = "minato_hokage_dawn",
            title = "Fourth Hokage Dawn",
            subtitle = "White cloak above Konoha sunrise",
            characterKey = "minato",
            characterName = "Minato",
            transformation = "Hokage",
            collectionId = "naruto",
            themeId = "minato_yellow_flash",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/minato_yellow_flash/minato_hokage_dawn.jpg",
            previewAssetPath = "themes/minato_yellow_flash/minato_hokage_dawn.jpg",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            isFeatured = true,
            isRecentlyAdded = true,
            accentHex = 0xFFF5B700
        ),
        WallpaperItem(
            id = "minato_flying_thunder_god",
            title = "Flying Thunder God",
            subtitle = "Midnight golden lightning flash",
            characterKey = "minato",
            characterName = "Minato",
            transformation = "Flying Thunder God",
            collectionId = "naruto",
            themeId = "minato_yellow_flash",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/minato_yellow_flash/minato_flying_thunder_god.jpg",
            previewAssetPath = "themes/minato_yellow_flash/minato_flying_thunder_god.jpg",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            isFeatured = true,
            isRecentlyAdded = true,
            accentHex = 0xFFFFD84D
        ),
        WallpaperItem(
            id = "minato_kcm_golden",
            title = "Kurama Mode Minato",
            subtitle = "Radiant golden chakra flame cloak",
            characterKey = "minato",
            characterName = "Minato",
            transformation = "Kurama Mode",
            collectionId = "naruto",
            themeId = "minato_yellow_flash",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/minato_yellow_flash/minato_kcm_golden.jpg",
            previewAssetPath = "themes/minato_yellow_flash/minato_kcm_golden.jpg",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            isRecentlyAdded = true,
            accentHex = 0xFFF5C542
        ),
        WallpaperItem(
            id = "minato_home",
            title = "Yellow Flash Home",
            subtitle = "Fourth Hokage portrait edition",
            characterKey = "minato",
            characterName = "Minato",
            transformation = "Yellow Flash",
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
            transformation = "Yellow Flash",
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
            transformation = "Hokage",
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
            transformation = "Yellow Flash",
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

        // =========================================================================
        // SASUKE UCHIHA COLLECTION (6 unique static editions)
        // =========================================================================
        WallpaperItem(
            id = "sasuke_young_valley",
            title = "Young Sasuke Storm",
            subtitle = "Rain-swept dusk lake edition",
            characterKey = "sasuke",
            characterName = "Sasuke",
            transformation = "Young Sasuke",
            collectionId = "naruto",
            themeId = "sasuke_ultimate_shadow",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/sasuke_ultimate_shadow/sasuke_young_valley.jpg",
            previewAssetPath = "themes/sasuke_ultimate_shadow/sasuke_young_valley.jpg",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            isRecentlyAdded = true,
            accentHex = 0xFF3B82F6
        ),
        WallpaperItem(
            id = "sasuke_hebi_taka",
            title = "Hebi Twilight Canyon",
            subtitle = "White robe & purple aura stance",
            characterKey = "sasuke",
            characterName = "Sasuke",
            transformation = "Hebi / Taka",
            collectionId = "naruto",
            themeId = "sasuke_ultimate_shadow",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/sasuke_ultimate_shadow/sasuke_hebi_taka.jpg",
            previewAssetPath = "themes/sasuke_ultimate_shadow/sasuke_hebi_taka.jpg",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            isFeatured = true,
            isRecentlyAdded = true,
            accentHex = 0xFF9333EA
        ),
        WallpaperItem(
            id = "sasuke_rinnegan_night",
            title = "Rinnegan Shadow Storm",
            subtitle = "6-Tomoe violet eye & Chidori",
            characterKey = "sasuke",
            characterName = "Sasuke",
            transformation = "Rinnegan",
            collectionId = "naruto",
            themeId = "sasuke_ultimate_shadow",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/sasuke_ultimate_shadow/sasuke_rinnegan_night.jpg",
            previewAssetPath = "themes/sasuke_ultimate_shadow/sasuke_rinnegan_night.jpg",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            isFeatured = true,
            isRecentlyAdded = true,
            accentHex = 0xFF7C3AED
        ),
        WallpaperItem(
            id = "sasuke_home",
            title = "Ultimate Shadow Home",
            subtitle = "Dark sky portrait home edition",
            characterKey = "sasuke",
            characterName = "Sasuke",
            transformation = "Eternal Mangekyō",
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
            transformation = "Eternal Mangekyō",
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
            transformation = "Susanoo",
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

        // =========================================================================
        // JIRAIYA COLLECTION (6 unique static editions)
        // =========================================================================
        WallpaperItem(
            id = "jiraiya_young_training",
            title = "Young Jiraiya Bamboo",
            subtitle = "Sunlit forest training edition",
            characterKey = "jiraiya",
            characterName = "Jiraiya",
            transformation = "Young Jiraiya",
            collectionId = "naruto",
            themeId = "jiraiya_legendary_toad_sage",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/jiraiya_legendary_toad_sage/jiraiya_young_training.jpg",
            previewAssetPath = "themes/jiraiya_legendary_toad_sage/jiraiya_young_training.jpg",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            isRecentlyAdded = true,
            accentHex = 0xFF5FA36E
        ),
        WallpaperItem(
            id = "jiraiya_sannin_rain",
            title = "Sannin Hidden Rain",
            subtitle = "Storm tower watch & giant scroll",
            characterKey = "jiraiya",
            characterName = "Jiraiya",
            transformation = "Legendary Sannin",
            collectionId = "naruto",
            themeId = "jiraiya_legendary_toad_sage",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/jiraiya_legendary_toad_sage/jiraiya_sannin_rain.jpg",
            previewAssetPath = "themes/jiraiya_legendary_toad_sage/jiraiya_sannin_rain.jpg",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            isFeatured = true,
            isRecentlyAdded = true,
            accentHex = 0xFFDC2626
        ),
        WallpaperItem(
            id = "jiraiya_rasengan_forge",
            title = "Sage Rasengan Canyon",
            subtitle = "Cyan vortex lighting dark stone",
            characterKey = "jiraiya",
            characterName = "Jiraiya",
            transformation = "Rasengan",
            collectionId = "naruto",
            themeId = "jiraiya_legendary_toad_sage",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/jiraiya_legendary_toad_sage/jiraiya_rasengan_forge.jpg",
            previewAssetPath = "themes/jiraiya_legendary_toad_sage/jiraiya_rasengan_forge.jpg",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            isFeatured = true,
            isRecentlyAdded = true,
            accentHex = 0xFF06B6D4
        ),
        WallpaperItem(
            id = "jiraiya_home",
            title = "Mount Myoboku Twilight",
            subtitle = "Legendary Toad Sage home edition",
            characterKey = "jiraiya",
            characterName = "Jiraiya",
            transformation = "Toad Sage",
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
            transformation = "Mount Myoboku",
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
            transformation = "Toad Sage",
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

        // =========================================================================
        // KAKASHI HATAKE COLLECTION (6 unique static editions)
        // =========================================================================
        WallpaperItem(
            id = "kakashi_young_lightning",
            title = "Young Kakashi Dusk",
            subtitle = "Cedar forest lightning prodigy",
            characterKey = "kakashi",
            characterName = "Kakashi",
            transformation = "Young Kakashi",
            collectionId = "naruto",
            themeId = "kakashi_copy_ninja",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/kakashi_copy_ninja/kakashi_young_lightning.jpg",
            previewAssetPath = "themes/kakashi_copy_ninja/kakashi_young_lightning.jpg",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            isRecentlyAdded = true,
            accentHex = 0xFF38BDF8
        ),
        WallpaperItem(
            id = "kakashi_anbu_moon",
            title = "Anbu Silver Mist",
            subtitle = "Moonlit cedar stealth edition",
            characterKey = "kakashi",
            characterName = "Kakashi",
            transformation = "Anbu",
            collectionId = "naruto",
            themeId = "kakashi_copy_ninja",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/kakashi_copy_ninja/kakashi_anbu_moon.jpg",
            previewAssetPath = "themes/kakashi_copy_ninja/kakashi_anbu_moon.jpg",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            isFeatured = true,
            isRecentlyAdded = true,
            accentHex = 0xFF94A3B8
        ),
        WallpaperItem(
            id = "kakashi_double_ms_susanoo",
            title = "Double MS Susanoo",
            subtitle = "Cerulean-violet samurai & arcs",
            characterKey = "kakashi",
            characterName = "Kakashi",
            transformation = "Double Mangekyō",
            collectionId = "naruto",
            themeId = "kakashi_copy_ninja",
            type = WallpaperType.STATIC,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/kakashi_copy_ninja/kakashi_double_ms_susanoo.jpg",
            previewAssetPath = "themes/kakashi_copy_ninja/kakashi_double_ms_susanoo.jpg",
            dimensionsLabel = "768 × 1376",
            implementationStatus = WallpaperImplementationStatus.BUNDLED_STATIC,
            supportedTargets = ALL_STATIC_TARGETS,
            isFeatured = true,
            isRecentlyAdded = true,
            accentHex = 0xFF0EA5E9
        ),
        WallpaperItem(
            id = "kakashi_home",
            title = "Copy Ninja Obsidian",
            subtitle = "Atmospheric portrait home edition",
            characterKey = "kakashi",
            characterName = "Kakashi",
            transformation = "Copy Ninja",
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
            transformation = "Sharingan",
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
            transformation = "Copy Ninja",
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

        // =========================================================================
        // REAL ANDROID SYSTEM LIVE WALLPAPERS (7 WallpaperService implementations)
        // =========================================================================
        WallpaperItem(
            id = "live_naruto_sage_mode",
            title = "Sage Mode Live",
            subtitle = "Android WallpaperService live wallpaper",
            characterKey = "naruto",
            characterName = "Naruto",
            transformation = "Sage Mode",
            collectionId = "naruto",
            themeId = "naruto_sage_mode",
            type = WallpaperType.LIVE,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/naruto_sage_mode/naruto_sage_home.webp",
            previewAssetPath = "themes/naruto_sage_mode/naruto_sage_home.webp",
            dimensionsLabel = "Live Service",
            implementationStatus = WallpaperImplementationStatus.SYSTEM_LIVE_WALLPAPER,
            supportedTargets = ALL_STATIC_TARGETS,
            isFeatured = true,
            isRecentlyAdded = true,
            liveServiceClassName = "com.shinobi.launcher.wallpaper.NarutoSageLiveWallpaperService",
            motionSummary = "Natural-energy particles, subtle golden sage glow & gentle parallax drift. Runs natively via Android WallpaperService and pauses when hidden or in Battery Saver.",
            accentHex = 0xFFE05226
        ),
        WallpaperItem(
            id = "live_naruto_kurama",
            title = "Kurama Chakra Live",
            subtitle = "Android WallpaperService live wallpaper",
            characterKey = "naruto",
            characterName = "Naruto",
            transformation = "Kurama",
            collectionId = "naruto",
            themeId = "naruto_kurama",
            type = WallpaperType.LIVE,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/naruto_kurama/kurama_home.jpg",
            previewAssetPath = "themes/naruto_kurama/kurama_home.jpg",
            dimensionsLabel = "Live Service",
            implementationStatus = WallpaperImplementationStatus.SYSTEM_LIVE_WALLPAPER,
            supportedTargets = ALL_STATIC_TARGETS,
            isFeatured = true,
            isRecentlyAdded = true,
            liveServiceClassName = "com.shinobi.launcher.wallpaper.NarutoKuramaLiveWallpaperService",
            motionSummary = "Pulsing crimson chakra veil, rising embers & controlled warmth. Runs natively via Android WallpaperService and scales down in Battery Saver.",
            accentHex = 0xFFE83A24
        ),
        WallpaperItem(
            id = "live_itachi_akatsuki",
            title = "Itachi Crows Live",
            subtitle = "Android WallpaperService live wallpaper",
            characterKey = "itachi",
            characterName = "Itachi",
            transformation = "Akatsuki",
            collectionId = "itachi",
            themeId = "itachi_akatsuki",
            type = WallpaperType.LIVE,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/itachi_akatsuki/itachi_home.webp",
            previewAssetPath = "themes/itachi_akatsuki/itachi_home.webp",
            dimensionsLabel = "Live Service",
            implementationStatus = WallpaperImplementationStatus.SYSTEM_LIVE_WALLPAPER,
            supportedTargets = ALL_STATIC_TARGETS,
            isFeatured = true,
            isRecentlyAdded = true,
            liveServiceClassName = "com.shinobi.launcher.wallpaper.ItachiLiveWallpaperService",
            motionSummary = "Drifting dark crow silhouettes, subtle crimson haze & Sharingan ring pulse. Native Android WallpaperService with automatic pause when hidden.",
            accentHex = 0xFFD92738
        ),
        WallpaperItem(
            id = "live_minato_yellow_flash",
            title = "Yellow Flash Live",
            subtitle = "Android WallpaperService live wallpaper",
            characterKey = "minato",
            characterName = "Minato",
            transformation = "Yellow Flash",
            collectionId = "naruto",
            themeId = "minato_yellow_flash",
            type = WallpaperType.LIVE,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/minato_yellow_flash/minato_home.webp",
            previewAssetPath = "themes/minato_yellow_flash/minato_home.webp",
            dimensionsLabel = "Live Service",
            implementationStatus = WallpaperImplementationStatus.SYSTEM_LIVE_WALLPAPER,
            supportedTargets = ALL_STATIC_TARGETS,
            isFeatured = true,
            isRecentlyAdded = true,
            liveServiceClassName = "com.shinobi.launcher.wallpaper.MinatoLiveWallpaperService",
            motionSummary = "Golden chakra motes, restrained yellow flash streaks & subtle horizon shimmer. Native Android WallpaperService tuned for low battery use.",
            accentHex = 0xFFF5B700
        ),
        WallpaperItem(
            id = "live_sasuke_ultimate_shadow",
            title = "Shadow Chidori Live",
            subtitle = "Android WallpaperService live wallpaper",
            characterKey = "sasuke",
            characterName = "Sasuke",
            transformation = "Rinnegan",
            collectionId = "naruto",
            themeId = "sasuke_ultimate_shadow",
            type = WallpaperType.LIVE,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/sasuke_ultimate_shadow/sasuke_home.webp",
            previewAssetPath = "themes/sasuke_ultimate_shadow/sasuke_home.webp",
            dimensionsLabel = "Live Service",
            implementationStatus = WallpaperImplementationStatus.SYSTEM_LIVE_WALLPAPER,
            supportedTargets = ALL_STATIC_TARGETS,
            isRecentlyAdded = true,
            liveServiceClassName = "com.shinobi.launcher.wallpaper.SasukeLiveWallpaperService",
            motionSummary = "Controlled Chidori lightning filaments, violet shadow aura & slow drifting sparks. Native Android WallpaperService.",
            accentHex = 0xFF9333EA
        ),
        WallpaperItem(
            id = "live_jiraiya_legendary_toad_sage",
            title = "Toad Sage Mist Live",
            subtitle = "Android WallpaperService live wallpaper",
            characterKey = "jiraiya",
            characterName = "Jiraiya",
            transformation = "Toad Sage",
            collectionId = "naruto",
            themeId = "jiraiya_legendary_toad_sage",
            type = WallpaperType.LIVE,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/jiraiya_legendary_toad_sage/jiraiya_home.webp",
            previewAssetPath = "themes/jiraiya_legendary_toad_sage/jiraiya_home.webp",
            dimensionsLabel = "Live Service",
            implementationStatus = WallpaperImplementationStatus.SYSTEM_LIVE_WALLPAPER,
            supportedTargets = ALL_STATIC_TARGETS,
            isRecentlyAdded = true,
            liveServiceClassName = "com.shinobi.launcher.wallpaper.JiraiyaLiveWallpaperService",
            motionSummary = "Warm sage energy motes, soft golden mist & atmospheric depth. Native Android WallpaperService with Battery Saver throttling.",
            accentHex = 0xFFEA580C
        ),
        WallpaperItem(
            id = "live_kakashi_copy_ninja",
            title = "Raikiri Mist Live",
            subtitle = "Android WallpaperService live wallpaper",
            characterKey = "kakashi",
            characterName = "Kakashi",
            transformation = "Copy Ninja",
            collectionId = "naruto",
            themeId = "kakashi_copy_ninja",
            type = WallpaperType.LIVE,
            aspect = WallpaperAspect.PORTRAIT,
            assetPath = "themes/kakashi_copy_ninja/kakashi_home.webp",
            previewAssetPath = "themes/kakashi_copy_ninja/kakashi_home.webp",
            dimensionsLabel = "Live Service",
            implementationStatus = WallpaperImplementationStatus.SYSTEM_LIVE_WALLPAPER,
            supportedTargets = ALL_STATIC_TARGETS,
            isRecentlyAdded = true,
            liveServiceClassName = "com.shinobi.launcher.wallpaper.KakashiLiveWallpaperService",
            motionSummary = "Restrained electric-blue lightning arcs, cool mist & subtle silver sheen. Native Android WallpaperService.",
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

    /** Returns ordered unique transformation labels for the given character key. */
    fun transformationsForCharacter(characterKey: String): List<String> {
        val key = characterKey.trim().lowercase()
        return allWallpapers
            .filter { it.characterKey.equals(key, ignoreCase = true) && it.transformation.isNotBlank() }
            .map { it.transformation }
            .distinct()
    }

    fun filter(
        category: WallpaperCategory,
        query: String = "",
        transformation: String? = null,
        favoriteIds: Set<String> = emptySet(),
        recentlyViewedIds: List<String> = emptyList()
    ): List<WallpaperItem> {
        val q = query.trim().lowercase()
        val t = transformation?.trim()?.takeIf { it.isNotEmpty() }

        val baseList = when (category) {
            WallpaperCategory.RECENTLY_VIEWED -> recentlyViewedIds.mapNotNull { id ->
                allWallpapers.firstOrNull { it.id == id }
            }
            else -> allWallpapers
        }

        return baseList.filter { item ->
            val matchesCategory = when (category) {
                WallpaperCategory.ALL -> true
                WallpaperCategory.STATIC -> item.type == WallpaperType.STATIC
                WallpaperCategory.LIVE -> item.type == WallpaperType.LIVE
                WallpaperCategory.FEATURED -> item.isFeatured
                WallpaperCategory.RECENTLY_ADDED -> item.isRecentlyAdded
                WallpaperCategory.FAVOURITES -> favoriteIds.contains(item.id)
                WallpaperCategory.RECENTLY_VIEWED -> true
                WallpaperCategory.NARUTO -> item.characterKey == "naruto"
                WallpaperCategory.ITACHI -> item.characterKey == "itachi"
                WallpaperCategory.MINATO -> item.characterKey == "minato"
                WallpaperCategory.SASUKE -> item.characterKey == "sasuke"
                WallpaperCategory.JIRAIYA -> item.characterKey == "jiraiya"
                WallpaperCategory.KAKASHI -> item.characterKey == "kakashi"
            }
            if (!matchesCategory) return@filter false
            if (t != null && !item.transformation.equals(t, ignoreCase = true)) return@filter false
            if (q.isEmpty()) return@filter true
            item.title.lowercase().contains(q) ||
                item.subtitle.lowercase().contains(q) ||
                item.characterName.lowercase().contains(q) ||
                item.transformation.lowercase().contains(q) ||
                item.themeId.lowercase().contains(q) ||
                item.implementationStatus.label.lowercase().contains(q)
        }
    }

    fun countForCategory(
        category: WallpaperCategory,
        favoriteIds: Set<String> = emptySet(),
        recentlyViewedIds: List<String> = emptyList()
    ): Int = filter(category = category, favoriteIds = favoriteIds, recentlyViewedIds = recentlyViewedIds).size
}
