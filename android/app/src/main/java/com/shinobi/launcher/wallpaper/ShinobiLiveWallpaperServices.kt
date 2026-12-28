package com.shinobi.launcher.wallpaper

/**
 * Concrete Android [android.service.wallpaper.WallpaperService] implementations registered
 * in `AndroidManifest.xml` for each Shinobi Launcher character edition.
 */

class NarutoSageLiveWallpaperService : ShinobiLiveWallpaperService(
    LiveWallpaperSpec(
        wallpaperId = "live_naruto_sage_mode",
        title = "Sage Mode Live",
        assetPath = "themes/naruto_sage_mode/naruto_sage_home.webp",
        primaryHex = 0xFFE05226.toInt(),
        secondaryHex = 0xFFF0B342.toInt(),
        hazeHex = 0xFFD97706.toInt(),
        effect = LiveWallpaperEffect.SAGE_PARTICLES
    )
)

class NarutoKuramaLiveWallpaperService : ShinobiLiveWallpaperService(
    LiveWallpaperSpec(
        wallpaperId = "live_naruto_kurama",
        title = "Kurama Chakra Live",
        assetPath = "themes/naruto_kurama/kurama_home.jpg",
        primaryHex = 0xFFE83A24.toInt(),
        secondaryHex = 0xFFFFB020.toInt(),
        hazeHex = 0xFFDC2626.toInt(),
        effect = LiveWallpaperEffect.KURAMA_EMBERS
    )
)

class ItachiLiveWallpaperService : ShinobiLiveWallpaperService(
    LiveWallpaperSpec(
        wallpaperId = "live_itachi_akatsuki",
        title = "Itachi Crows Live",
        assetPath = "themes/itachi_akatsuki/itachi_home.webp",
        primaryHex = 0xFFD92738.toInt(),
        secondaryHex = 0xFF94A3B8.toInt(),
        hazeHex = 0xFF991B1B.toInt(),
        effect = LiveWallpaperEffect.ITACHI_CROWS
    )
)

class MinatoLiveWallpaperService : ShinobiLiveWallpaperService(
    LiveWallpaperSpec(
        wallpaperId = "live_minato_yellow_flash",
        title = "Yellow Flash Live",
        assetPath = "themes/minato_yellow_flash/minato_home.webp",
        primaryHex = 0xFFF5B700.toInt(),
        secondaryHex = 0xFFFFD84D.toInt(),
        hazeHex = 0xFFCA8A04.toInt(),
        effect = LiveWallpaperEffect.MINATO_FLASH
    )
)

class SasukeLiveWallpaperService : ShinobiLiveWallpaperService(
    LiveWallpaperSpec(
        wallpaperId = "live_sasuke_ultimate_shadow",
        title = "Shadow Chidori Live",
        assetPath = "themes/sasuke_ultimate_shadow/sasuke_home.webp",
        primaryHex = 0xFF9333EA.toInt(),
        secondaryHex = 0xFF38BDF8.toInt(),
        hazeHex = 0xFF6B21A8.toInt(),
        effect = LiveWallpaperEffect.SASUKE_CHIDORI
    )
)

class JiraiyaLiveWallpaperService : ShinobiLiveWallpaperService(
    LiveWallpaperSpec(
        wallpaperId = "live_jiraiya_legendary_toad_sage",
        title = "Toad Sage Mist Live",
        assetPath = "themes/jiraiya_legendary_toad_sage/jiraiya_home.webp",
        primaryHex = 0xFFEA580C.toInt(),
        secondaryHex = 0xFFF59E0B.toInt(),
        hazeHex = 0xFFB45309.toInt(),
        effect = LiveWallpaperEffect.JIRAIYA_MIST
    )
)

class KakashiLiveWallpaperService : ShinobiLiveWallpaperService(
    LiveWallpaperSpec(
        wallpaperId = "live_kakashi_copy_ninja",
        title = "Raikiri Mist Live",
        assetPath = "themes/kakashi_copy_ninja/kakashi_home.webp",
        primaryHex = 0xFF0EA5E9.toInt(),
        secondaryHex = 0xFF7C3AED.toInt(),
        hazeHex = 0xFF0284C7.toInt(),
        effect = LiveWallpaperEffect.KAKASHI_RAIKIRI
    )
)
