package com.shinobi.launcher.core.domain

import com.shinobi.launcher.core.model.AppCategory
import com.shinobi.launcher.core.model.AppEntry
import com.shinobi.launcher.core.model.HomeShortcutType
import com.shinobi.launcher.theme.ShinobiThemePack

enum class ThemeInstallState {
    ACTIVE,
    INSTALLED,
    NOT_INSTALLED
}

enum class ThemeFilterCategory {
    ALL,
    NARUTO,
    INSTALLED,
    SAVED
}

data class SavedToggleResult(
    val updatedSavedIds: Set<String>,
    val isNowSaved: Boolean
)

data class ThemeAssetValidationReport(
    val themeId: String,
    val presentAssets: List<String>,
    val missingAssets: List<String>
) {
    val isComplete: Boolean get() = missingAssets.isEmpty()
}

data class ShortcutMappingReport(
    val missingTypes: List<HomeShortcutType>,
    val duplicateAssetPaths: List<String>
) {
    val isValid: Boolean get() = missingTypes.isEmpty() && duplicateAssetPaths.isEmpty()
}

data class LaunchableActivityCandidate(
    val packageName: String,
    val activityName: String,
    val isSelfHub: Boolean = false,
    val isAppEnabled: Boolean = true,
    val isActivityEnabled: Boolean = true,
    val isSuspended: Boolean = false,
    val isPrimaryLaunchActivity: Boolean = false,
    val isExplicitlyEnabledComponent: Boolean = false,
    val isActivityAlias: Boolean = false,
    val isDefaultMatch: Boolean = false,
    val priority: Int = 0
)

data class MusicAppCandidate(
    val packageName: String,
    val activityName: String,
    val label: String,
    val isSelfHub: Boolean = false,
    val isAppEnabled: Boolean = true,
    val isActivityEnabled: Boolean = true,
    val isSuspended: Boolean = false,
    val hasMusicCategoryIntent: Boolean = false,
    val hasMusicPlayerAction: Boolean = false,
    val hasAudioAppCategory: Boolean = false,
    val handlesAudioView: Boolean = false
) {
    val isDedicatedMusicSignal: Boolean
        get() = hasMusicCategoryIntent || hasMusicPlayerAction || hasAudioAppCategory

    val isMusicCapable: Boolean
        get() = isDedicatedMusicSignal || handlesAudioView
}

/**
 * Pure, Android-free domain logic shared by ViewModel, Hub screens, and JVM unit tests.
 */
object ShinobiDomainLogic {

    fun filterApps(apps: List<AppEntry>, rawQuery: String): List<AppEntry> {
        val query = rawQuery.trim().lowercase()
        if (query.isEmpty()) return apps
        return apps.filter { entry ->
            entry.label.lowercase().contains(query) ||
                entry.packageName.lowercase().contains(query)
        }
    }

    fun filterApps(
        apps: List<AppEntry>,
        rawQuery: String,
        category: AppCategory
    ): List<AppEntry> {
        val byCategory = if (category == AppCategory.ALL) {
            apps
        } else {
            apps.filter { it.category == category }
        }
        return filterApps(byCategory, rawQuery)
    }

    fun filterThemePacks(
        packs: List<ShinobiThemePack>,
        rawQuery: String,
        category: ThemeFilterCategory,
        savedThemeIds: Set<String>,
        installedThemeIds: Set<String>,
        collectionId: String? = null
    ): List<ShinobiThemePack> {
        val query = rawQuery.trim().lowercase()
        return packs.filter { pack ->
            val collectionMatch = collectionId.isNullOrBlank() ||
                pack.collectionId.equals(collectionId, ignoreCase = true)
            val categoryMatch = when (category) {
                ThemeFilterCategory.ALL -> true
                ThemeFilterCategory.NARUTO -> pack.collectionId.equals("naruto", ignoreCase = true) ||
                    pack.characterName.equals("Naruto", ignoreCase = true)
                ThemeFilterCategory.INSTALLED -> installedThemeIds.contains(pack.themeId)
                ThemeFilterCategory.SAVED -> savedThemeIds.contains(pack.themeId)
            }
            val queryMatch = query.isEmpty() ||
                pack.collectionName.lowercase().contains(query) ||
                pack.characterName.lowercase().contains(query) ||
                pack.transformationName.lowercase().contains(query) ||
                pack.editionTitle.lowercase().contains(query) ||
                pack.description.lowercase().contains(query) ||
                pack.themeId.lowercase().contains(query)
            collectionMatch && categoryMatch && queryMatch
        }
    }

    fun toggleSavedTheme(currentSavedIds: Set<String>, themeId: String): SavedToggleResult {
        val trimmed = themeId.trim()
        if (trimmed.isEmpty()) return SavedToggleResult(currentSavedIds, false)
        val next = currentSavedIds.toMutableSet()
        return if (next.add(trimmed)) {
            SavedToggleResult(next, true)
        } else {
            next.remove(trimmed)
            SavedToggleResult(next, false)
        }
    }

    fun recordRecentlyViewed(
        currentRecentIds: List<String>,
        themeId: String,
        maxEntries: Int = 10
    ): List<String> {
        val trimmed = themeId.trim()
        if (trimmed.isEmpty() || maxEntries <= 0) return currentRecentIds
        return (listOf(trimmed) + currentRecentIds.filterNot { it == trimmed }).take(maxEntries)
    }

    fun resolveInstallState(
        themeId: String,
        activeThemeId: String,
        installedThemeIds: Set<String>
    ): ThemeInstallState {
        return when {
            themeId == activeThemeId && installedThemeIds.contains(themeId) -> ThemeInstallState.ACTIVE
            installedThemeIds.contains(themeId) -> ThemeInstallState.INSTALLED
            else -> ThemeInstallState.NOT_INSTALLED
        }
    }

    fun collectRequiredAssetPaths(pack: ShinobiThemePack): List<String> {
        val base = listOf(
            pack.assets.homeWallpaperAssetPath,
            pack.assets.heroCharacterCutoutAssetPath,
            pack.assets.themePreviewHeroAssetPath,
            pack.assets.themePreviewWallpaperAssetPath,
            pack.assets.themePreviewIconsAssetPath
        )
        val shortcuts = HomeShortcutType.entries.mapNotNull { type ->
            pack.shortcutVisuals[type]?.characterArtAssetPath
        }
        return (base + shortcuts).distinct()
    }

    fun validateThemeAssets(
        pack: ShinobiThemePack,
        assetExists: (String) -> Boolean
    ): ThemeAssetValidationReport {
        val required = collectRequiredAssetPaths(pack)
        val present = mutableListOf<String>()
        val missing = mutableListOf<String>()
        required.forEach { path ->
            if (path.isNotBlank() && assetExists(path)) {
                present += path
            } else {
                missing += path
            }
        }
        return ThemeAssetValidationReport(
            themeId = pack.themeId,
            presentAssets = present,
            missingAssets = missing
        )
    }

    fun verifyShortcutMappings(pack: ShinobiThemePack): ShortcutMappingReport {
        val missingTypes = HomeShortcutType.entries.filter { type ->
            !pack.shortcutVisuals.containsKey(type)
        }
        val pathCounts = pack.shortcutVisuals.values
            .groupingBy { it.characterArtAssetPath }
            .eachCount()
        val duplicates = pathCounts.filter { it.value > 1 }.keys.toList()
        return ShortcutMappingReport(
            missingTypes = missingTypes,
            duplicateAssetPaths = duplicates
        )
    }

    /**
     * Filters out disabled, frozen, or suspended launcher entries and deduplicates
     * packages that expose multiple launcher activity aliases, preferring the primary
     * enabled launcher activity.
     */
    fun selectLaunchableCandidates(
        candidates: List<LaunchableActivityCandidate>
    ): List<LaunchableActivityCandidate> {
        val rankComparator = compareByDescending<LaunchableActivityCandidate> { it.isPrimaryLaunchActivity }
            .thenByDescending { it.isExplicitlyEnabledComponent }
            .thenBy { it.isActivityAlias }
            .thenByDescending { it.isDefaultMatch }
            .thenByDescending { it.priority }
            .thenBy { it.activityName }

        return candidates
            .asSequence()
            .filter { candidate ->
                candidate.isSelfHub ||
                    (candidate.isAppEnabled && candidate.isActivityEnabled && !candidate.isSuspended)
            }
            .groupBy { it.packageName }
            .values
            .mapNotNull { perPackage -> perPackage.minWithOrNull(rankComparator) }
            .toList()
    }

    /**
     * Filters and ranks installed music-capable applications without hardcoding player names.
     * Excludes disabled/frozen/suspended apps and the launcher itself, deduplicates by package,
     * and ranks explicit music-player capabilities ahead of generic audio viewers.
     */
    fun selectMusicPlayerCandidates(
        candidates: List<MusicAppCandidate>
    ): List<MusicAppCandidate> {
        val rankComparator = compareByDescending<MusicAppCandidate> { it.isDedicatedMusicSignal }
            .thenByDescending { it.hasMusicCategoryIntent }
            .thenByDescending { it.hasMusicPlayerAction }
            .thenByDescending { it.hasAudioAppCategory }
            .thenBy { it.label.lowercase() }
            .thenBy { it.packageName }

        return candidates
            .asSequence()
            .filter { candidate ->
                !candidate.isSelfHub &&
                    candidate.isAppEnabled &&
                    candidate.isActivityEnabled &&
                    !candidate.isSuspended &&
                    candidate.isMusicCapable
            }
            .groupBy { it.packageName }
            .values
            .mapNotNull { perPackage -> perPackage.minWithOrNull(rankComparator) }
            .sortedWith(
                compareByDescending<MusicAppCandidate> { it.isDedicatedMusicSignal }
                    .thenBy { it.label.lowercase() }
            )
            .toList()
    }

    /**
     * Selects the active music package from user preference with safe fallback if the
     * chosen app was uninstalled or disabled.
     */
    fun resolvePreferredMusicPackage(
        preferredPackage: String?,
        availableEnabledPackages: Set<String>,
        systemResolvedPackage: String?
    ): String? {
        val cleanPreferred = preferredPackage?.trim()?.takeIf { it.isNotEmpty() }
        if (cleanPreferred != null && cleanPreferred in availableEnabledPackages) {
            return cleanPreferred
        }
        return systemResolvedPackage?.trim()?.takeIf { it.isNotEmpty() && it in availableEnabledPackages }
            ?: availableEnabledPackages.firstOrNull()
    }
}
