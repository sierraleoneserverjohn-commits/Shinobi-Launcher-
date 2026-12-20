package com.shinobi.launcher.theme

import com.shinobi.launcher.theme.packs.NarutoSageModePack

/**
 * Represents a top-level anime collection in Shinobi Launcher.
 *
 * Only collections with [isAvailable] = true host selectable [ShinobiThemePack] editions.
 * Upcoming entries are strictly non-selectable roadmap placeholders and are never mixed
 * into [ThemePackRegistry.availablePacks].
 */
data class AnimeCollection(
    val id: String,
    val name: String,
    val subtitle: String,
    val isAvailable: Boolean,
    val previewAssetPath: String? = null,
    val accentHex: Long = 0xFFD9A648
)

/**
 * Central registry for Shinobi Launcher anime collections and theme packs.
 *
 * Naruto Sage Mode is the first available theme collection — NOT the identity of
 * the entire application. Future anime collections and theme editions can be added
 * here as independent [ShinobiThemePack] implementations without redesigning screens.
 *
 * Note: We intentionally do NOT expose fake selectable entries for unbuilt themes.
 */
object ThemePackRegistry {

    val availablePacks: List<ShinobiThemePack> = listOf(
        NarutoSageModePack
    )

    val defaultPack: ShinobiThemePack = NarutoSageModePack

    val collections: List<AnimeCollection> = listOf(
        AnimeCollection(
            id = "naruto",
            name = "Naruto",
            subtitle = "Sage Mode available",
            isAvailable = true,
            previewAssetPath = NarutoSageModePack.assets.themePreviewHeroAssetPath,
            accentHex = 0xFFE85A24
        ),
        AnimeCollection(
            id = "other_anime",
            name = "Other Anime",
            subtitle = "Coming soon",
            isAvailable = false,
            accentHex = 0xFFD9A648
        ),
        AnimeCollection(
            id = "new_collections",
            name = "New Collections",
            subtitle = "Planned future editions",
            isAvailable = false,
            accentHex = 0xFF6B8E6E
        )
    )

    val availableCollections: List<AnimeCollection>
        get() = collections.filter { it.isAvailable }

    fun findById(themeId: String?): ShinobiThemePack {
        if (themeId.isNullOrBlank()) return defaultPack
        return availablePacks.firstOrNull { it.themeId == themeId } ?: defaultPack
    }

    fun packsInCollection(collectionId: String): List<ShinobiThemePack> {
        return availablePacks.filter { it.collectionId.equals(collectionId, ignoreCase = true) }
    }
}
