package com.shinobi.launcher.theme

import com.shinobi.launcher.theme.packs.NarutoSageModePack

/**
 * Central registry for Shinobi Theme Packs.
 *
 * VERSION 1 ships exclusively with [NarutoSageModePack].
 * Future packs (e.g., Naruto Six Paths, Naruto Nine-Tails, Hokage, Sasuke Sharingan,
 * Itachi, Madara, Minato, Kakashi) can be registered here as independent implementations
 * of [ShinobiThemePack] without modifying launcher screens or core repositories.
 *
 * Note: We intentionally do NOT expose fake selectable entries for unbuilt themes.
 */
object ThemePackRegistry {

    val availablePacks: List<ShinobiThemePack> = listOf(
        NarutoSageModePack
    )

    val defaultPack: ShinobiThemePack = NarutoSageModePack

    fun findById(themeId: String?): ShinobiThemePack {
        if (themeId.isNullOrBlank()) return defaultPack
        return availablePacks.firstOrNull { it.themeId == themeId } ?: defaultPack
    }
}
