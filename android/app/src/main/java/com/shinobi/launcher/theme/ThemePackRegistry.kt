package com.shinobi.launcher.theme

import com.shinobi.launcher.theme.packs.NarutoKuramaPack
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
 * Naruto Sage Mode remains unchanged as the original default pack.
 * Kurama Edition — The Nine-Tails Awakened is registered as a completely independent
 * selectable theme with its own layout variant, persistence snapshot, and assets.
 */
object ThemePackRegistry {

    val availablePacks: List<ShinobiThemePack> = listOf(
        NarutoSageModePack,
        NarutoKuramaPack
    )

    val defaultPack: ShinobiThemePack = NarutoSageModePack

    val collections: List<AnimeCollection> = listOf(
        AnimeCollection(
            id = "naruto",
            name = "Naruto",
            subtitle = "Sage Mode & Kurama Edition",
            isAvailable = true,
            previewAssetPath = NarutoKuramaPack.assets.themePreviewHeroAssetPath,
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
