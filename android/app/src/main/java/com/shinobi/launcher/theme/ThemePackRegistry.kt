package com.shinobi.launcher.theme

import com.shinobi.launcher.theme.packs.ItachiUchihaPack
import com.shinobi.launcher.theme.packs.JiraiyaLegendaryToadSagePack
import com.shinobi.launcher.theme.packs.KakashiCopyNinjaPack
import com.shinobi.launcher.theme.packs.MinatoYellowFlashPack
import com.shinobi.launcher.theme.packs.NarutoKuramaPack
import com.shinobi.launcher.theme.packs.NarutoSageModePack
import com.shinobi.launcher.theme.packs.SasukeUltimateShadowPack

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
 * Kurama Edition, Minato Namikaze Edition — The Yellow Flash, Sasuke Ultimate Shadow,
 * Jiraiya Legendary Toad Sage, Kakashi Hatake Copy Ninja, and Itachi Uchiha Edition
 * are registered as completely independent selectable themes with their own layout variants,
 * preference snapshots, and artwork assets.
 */
object ThemePackRegistry {

    val availablePacks: List<ShinobiThemePack> = listOf(
        NarutoSageModePack,
        NarutoKuramaPack,
        MinatoYellowFlashPack,
        SasukeUltimateShadowPack,
        JiraiyaLegendaryToadSagePack,
        KakashiCopyNinjaPack,
        ItachiUchihaPack
    )

    val defaultPack: ShinobiThemePack = NarutoSageModePack

    val collections: List<AnimeCollection> = listOf(
        AnimeCollection(
            id = "naruto",
            name = "Naruto",
            subtitle = "Sage Mode, Kurama, Yellow Flash, Shadow, Toad Sage & Copy Ninja",
            isAvailable = true,
            previewAssetPath = NarutoKuramaPack.assets.themePreviewHeroAssetPath,
            accentHex = 0xFFE85A24
        ),
        AnimeCollection(
            id = "itachi",
            name = "Itachi Uchiha",
            subtitle = "Mangekyō Awakening",
            isAvailable = true,
            previewAssetPath = ItachiUchihaPack.assets.themePreviewHeroAssetPath,
            accentHex = 0xFFD92738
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
