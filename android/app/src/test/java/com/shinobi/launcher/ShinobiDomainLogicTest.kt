package com.shinobi.launcher

import com.shinobi.launcher.core.domain.LaunchableActivityCandidate
import com.shinobi.launcher.core.domain.ShinobiDomainLogic
import com.shinobi.launcher.core.domain.ThemeFilterCategory
import com.shinobi.launcher.core.domain.ThemeInstallState
import com.shinobi.launcher.core.model.AppCategory
import com.shinobi.launcher.core.model.AppEntry
import com.shinobi.launcher.core.model.HomeShortcutType
import com.shinobi.launcher.theme.ThemePackRegistry
import com.shinobi.launcher.theme.resolveMotivationalQuote
import com.shinobi.launcher.theme.packs.ItachiUchihaPack
import com.shinobi.launcher.theme.packs.JiraiyaLegendaryToadSagePack
import com.shinobi.launcher.theme.packs.KakashiCopyNinjaPack
import com.shinobi.launcher.theme.packs.MinatoYellowFlashPack
import com.shinobi.launcher.theme.packs.NarutoKuramaPack
import com.shinobi.launcher.theme.packs.NarutoSageModePack
import com.shinobi.launcher.theme.packs.SasukeUltimateShadowPack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShinobiDomainLogicTest {

    private val sampleApps = listOf(
        AppEntry("com.android.dialer", "com.android.dialer.DialtactsActivity", "Phone", null, true),
        AppEntry("com.google.android.apps.messaging", ".ui.ConversationListActivity", "Messages", null, true),
        AppEntry("com.transsion.camera", ".CameraActivity", "Camera", null, true),
        AppEntry("com.spotify.music", ".MainActivity", "Spotify", null, false),
        AppEntry("com.whatsapp", ".HomeActivity", "WhatsApp", null, false)
    )

    // --- Theme Repository Tests ---

    @Test
    fun registryContainsNarutoSageModeAsDefaultV1Pack() {
        assertTrue(ThemePackRegistry.availablePacks.isNotEmpty())
        assertEquals("naruto_sage_mode", ThemePackRegistry.defaultPack.themeId)
        assertEquals(NarutoSageModePack, ThemePackRegistry.findById("naruto_sage_mode"))
    }

    @Test
    fun registryFallsBackToDefaultForMissingOrUnknownThemeId() {
        assertEquals(ThemePackRegistry.defaultPack, ThemePackRegistry.findById(null))
        assertEquals(ThemePackRegistry.defaultPack, ThemePackRegistry.findById(""))
        assertEquals(ThemePackRegistry.defaultPack, ThemePackRegistry.findById("non_existent_pack"))
    }

    @Test
    fun registryOrganizesAnimeCollectionsWithoutFakeAvailablePacks() {
        val availableCollections = ThemePackRegistry.availableCollections
        assertTrue(availableCollections.any { it.id == "naruto" && it.isAvailable })
        assertTrue(availableCollections.any { it.id == "itachi" && it.isAvailable })

        val narutoPacks = ThemePackRegistry.packsInCollection("naruto")
        assertEquals(
            listOf(
                NarutoSageModePack,
                NarutoKuramaPack,
                MinatoYellowFlashPack,
                SasukeUltimateShadowPack,
                JiraiyaLegendaryToadSagePack,
                KakashiCopyNinjaPack
            ),
            narutoPacks
        )
        assertTrue(narutoPacks.contains(NarutoSageModePack))
        assertTrue(narutoPacks.contains(NarutoKuramaPack))
        assertTrue(narutoPacks.contains(MinatoYellowFlashPack))
        assertTrue(narutoPacks.contains(SasukeUltimateShadowPack))
        assertTrue(narutoPacks.contains(JiraiyaLegendaryToadSagePack))
        assertTrue(narutoPacks.contains(KakashiCopyNinjaPack))
        assertEquals(
            listOf(
                "naruto_sage_mode",
                "naruto_kurama",
                "minato_yellow_flash",
                "sasuke_ultimate_shadow",
                "jiraiya_legendary_toad_sage",
                "kakashi_copy_ninja"
            ),
            narutoPacks.map { it.themeId }
        )

        val itachiPacks = ThemePackRegistry.packsInCollection("itachi")
        assertEquals(listOf(ItachiUchihaPack), itachiPacks)

        assertEquals(NarutoSageModePack, ThemePackRegistry.findById("naruto_sage_mode"))
        assertEquals(NarutoKuramaPack, ThemePackRegistry.findById("naruto_kurama"))
        assertEquals(MinatoYellowFlashPack, ThemePackRegistry.findById("minato_yellow_flash"))
        assertEquals(SasukeUltimateShadowPack, ThemePackRegistry.findById("sasuke_ultimate_shadow"))
        assertEquals(JiraiyaLegendaryToadSagePack, ThemePackRegistry.findById("jiraiya_legendary_toad_sage"))
        assertEquals(KakashiCopyNinjaPack, ThemePackRegistry.findById("kakashi_copy_ninja"))
        assertEquals(ItachiUchihaPack, ThemePackRegistry.findById("itachi_akatsuki"))
        assertEquals(
            listOf(
                NarutoSageModePack,
                NarutoKuramaPack,
                MinatoYellowFlashPack,
                SasukeUltimateShadowPack,
                JiraiyaLegendaryToadSagePack,
                KakashiCopyNinjaPack,
                ItachiUchihaPack
            ),
            ThemePackRegistry.availablePacks
        )

        assertTrue(ThemePackRegistry.packsInCollection("other_anime").isEmpty())
        assertTrue(ThemePackRegistry.collections.any { !it.isAvailable })
    }

    // --- Theme Install / Active State Tests ---

    @Test
    fun resolveInstallStateAccuratelyReflectsActiveInstalledAndMissing() {
        val installed = setOf("naruto_sage_mode", "sasuke_sharingan")

        assertEquals(
            ThemeInstallState.ACTIVE,
            ShinobiDomainLogic.resolveInstallState("naruto_sage_mode", "naruto_sage_mode", installed)
        )
        assertEquals(
            ThemeInstallState.INSTALLED,
            ShinobiDomainLogic.resolveInstallState("sasuke_sharingan", "naruto_sage_mode", installed)
        )
        assertEquals(
            ThemeInstallState.NOT_INSTALLED,
            ShinobiDomainLogic.resolveInstallState("itachi_akatsuki", "naruto_sage_mode", installed)
        )
    }

    // --- Saved Theme Persistence Helper Tests ---

    @Test
    fun toggleSavedThemeAddsAndRemovesThemeId() {
        val added = ShinobiDomainLogic.toggleSavedTheme(emptySet(), "naruto_sage_mode")
        assertTrue(added.isNowSaved)
        assertTrue(added.updatedSavedIds.contains("naruto_sage_mode"))

        val removed = ShinobiDomainLogic.toggleSavedTheme(added.updatedSavedIds, "naruto_sage_mode")
        assertFalse(removed.isNowSaved)
        assertFalse(removed.updatedSavedIds.contains("naruto_sage_mode"))
    }

    @Test
    fun toggleSavedThemeIgnoresBlankThemeId() {
        val result = ShinobiDomainLogic.toggleSavedTheme(setOf("naruto_sage_mode"), "   ")
        assertFalse(result.isNowSaved)
        assertEquals(setOf("naruto_sage_mode"), result.updatedSavedIds)
    }

    // --- Recently Viewed Ordering Tests ---

    @Test
    fun recordRecentlyViewedDeduplicatesAndCapsHistory() {
        val initial = listOf("a", "b", "c")
        val reordered = ShinobiDomainLogic.recordRecentlyViewed(initial, "b", maxEntries = 3)
        assertEquals(listOf("b", "a", "c"), reordered)

        val capped = ShinobiDomainLogic.recordRecentlyViewed(reordered, "d", maxEntries = 3)
        assertEquals(listOf("d", "b", "a"), capped)
    }

    // --- Theme Search & Category Filtering Tests ---

    @Test
    fun filterThemePacksMatchesCharacterTransformationAndCategories() {
        val packs = listOf(NarutoSageModePack)
        val installed = setOf("naruto_sage_mode")

        assertEquals(
            1,
            ShinobiDomainLogic.filterThemePacks(packs, "sage", ThemeFilterCategory.ALL, emptySet(), installed).size
        )
        assertEquals(
            1,
            ShinobiDomainLogic.filterThemePacks(packs, "NARUTO", ThemeFilterCategory.NARUTO, emptySet(), installed).size
        )
        assertEquals(
            0,
            ShinobiDomainLogic.filterThemePacks(packs, "sasuke", ThemeFilterCategory.ALL, emptySet(), installed).size
        )
        assertEquals(
            0,
            ShinobiDomainLogic.filterThemePacks(packs, "", ThemeFilterCategory.SAVED, emptySet(), installed).size
        )
        assertEquals(
            1,
            ShinobiDomainLogic.filterThemePacks(packs, "", ThemeFilterCategory.SAVED, setOf("naruto_sage_mode"), installed).size
        )
    }

    // --- Installed App Search & Mapping Tests ---

    @Test
    fun filterAppsMatchesLabelAndPackageCaseInsensitively() {
        assertEquals(sampleApps.size, ShinobiDomainLogic.filterApps(sampleApps, "   ").size)

        val byLabel = ShinobiDomainLogic.filterApps(sampleApps, "whats")
        assertEquals(listOf("WhatsApp"), byLabel.map { it.label })

        val byPackage = ShinobiDomainLogic.filterApps(sampleApps, "transsion")
        assertEquals(listOf("Camera"), byPackage.map { it.label })

        val noResults = ShinobiDomainLogic.filterApps(sampleApps, "xyznonexistent")
        assertTrue(noResults.isEmpty())
    }

    @Test
    fun appEntryUniqueKeyCombinesPackageAndActivity() {
        val app = sampleApps.first()
        assertEquals("com.android.dialer/com.android.dialer.DialtactsActivity", app.uniqueKey)
    }

    @Test
    fun filterAppsFiltersByRealAppCategoryAndSearchQuery() {
        val categorized = listOf(
            AppEntry("com.zhiliaoapp.musically", ".Main", "TikTok", null, false, AppCategory.APPS),
            AppEntry("com.supercell.clash", ".Game", "Clash", null, false, AppCategory.GAMES),
            AppEntry("com.android.calculator2", ".Calc", "Calculator", null, true, AppCategory.TOOLS)
        )

        assertEquals(3, ShinobiDomainLogic.filterApps(categorized, "", AppCategory.ALL).size)
        assertEquals(listOf("TikTok"), ShinobiDomainLogic.filterApps(categorized, "", AppCategory.APPS).map { it.label })
        assertEquals(listOf("Clash"), ShinobiDomainLogic.filterApps(categorized, "", AppCategory.GAMES).map { it.label })
        assertEquals(listOf("Calculator"), ShinobiDomainLogic.filterApps(categorized, "calc", AppCategory.TOOLS).map { it.label })
        assertTrue(ShinobiDomainLogic.filterApps(categorized, "tiktok", AppCategory.GAMES).isEmpty())
    }

    // --- Asset Validation & Shortcut Mapping Tests ---

    @Test
    fun validateThemeAssetsReportsMissingAndPresentPathsAccurately() {
        val nonePresent = ShinobiDomainLogic.validateThemeAssets(NarutoSageModePack) { false }
        assertFalse(nonePresent.isComplete)
        assertTrue(nonePresent.presentAssets.isEmpty())
        assertEquals(
            ShinobiDomainLogic.collectRequiredAssetPaths(NarutoSageModePack).size,
            nonePresent.missingAssets.size
        )

        val wallpaperOnly = ShinobiDomainLogic.validateThemeAssets(NarutoSageModePack) { path ->
            path == NarutoSageModePack.assets.homeWallpaperAssetPath
        }
        assertFalse(wallpaperOnly.isComplete)
        assertEquals(1, wallpaperOnly.presentAssets.size)
        assertFalse(wallpaperOnly.missingAssets.contains(NarutoSageModePack.assets.homeWallpaperAssetPath))

        val allPresent = ShinobiDomainLogic.validateThemeAssets(NarutoSageModePack) { true }
        assertTrue(allPresent.isComplete)
        assertTrue(allPresent.missingAssets.isEmpty())
    }

    @Test
    fun narutoSageModeShortcutMappingsCoverAllTypesWithDistinctArtwork() {
        val report = ShinobiDomainLogic.verifyShortcutMappings(NarutoSageModePack)
        assertTrue("Missing shortcut types: ${report.missingTypes}", report.missingTypes.isEmpty())
        assertTrue("Duplicate shortcut asset paths: ${report.duplicateAssetPaths}", report.duplicateAssetPaths.isEmpty())
        assertTrue(report.isValid)
        assertEquals(HomeShortcutType.entries.size, NarutoSageModePack.shortcutVisuals.size)
    }

    @Test
    fun frozenAppsRemainDiscoverableAndFlaggedCorrectly() {
        val active = AppEntry("com.example.active", ".Main", "Active App", null, false)
        val frozen = AppEntry("com.example.frozen", ".Main", "Frozen Vault", null, false, isFrozen = true)
        assertFalse(active.isFrozen)
        assertTrue(frozen.isFrozen)

        val filtered = ShinobiDomainLogic.filterApps(listOf(active, frozen), "vault")
        assertEquals(listOf(frozen), filtered)
    }

    @Test
    fun selectLaunchableCandidatesExcludesFrozenDisabledAndSuspendedAppsWhileKeepingEnabledFreezerApp() {
        val candidates = listOf(
            LaunchableActivityCandidate(
                packageName = "com.google.android.youtube",
                activityName = "com.google.android.youtube.HomeActivity",
                isAppEnabled = true,
                isActivityEnabled = true,
                isPrimaryLaunchActivity = true
            ),
            LaunchableActivityCandidate(
                packageName = "com.oem.freezer",
                activityName = "com.oem.freezer.FreezerMainActivity",
                isAppEnabled = true,
                isActivityEnabled = true,
                isPrimaryLaunchActivity = true
            ),
            LaunchableActivityCandidate(
                packageName = "com.frozen.app",
                activityName = ".MainActivity",
                isAppEnabled = false,
                isActivityEnabled = true
            ),
            LaunchableActivityCandidate(
                packageName = "com.disabled.component",
                activityName = ".LauncherAlias",
                isAppEnabled = true,
                isActivityEnabled = false
            ),
            LaunchableActivityCandidate(
                packageName = "com.suspended.app",
                activityName = ".MainActivity",
                isAppEnabled = true,
                isActivityEnabled = true,
                isSuspended = true
            )
        )

        val selected = ShinobiDomainLogic.selectLaunchableCandidates(candidates)
        assertEquals(
            listOf("com.google.android.youtube", "com.oem.freezer"),
            selected.map { it.packageName }
        )
    }

    @Test
    fun selectLaunchableCandidatesDeduplicatesMultipleAliasesPerPackageAndPrefersPrimaryActivity() {
        val candidates = listOf(
            LaunchableActivityCandidate(
                packageName = "com.duolingo",
                activityName = "com.duolingo.IconAliasFire",
                isAppEnabled = true,
                isActivityEnabled = true,
                isActivityAlias = true
            ),
            LaunchableActivityCandidate(
                packageName = "com.duolingo",
                activityName = "com.duolingo.app.LoginActivity",
                isAppEnabled = true,
                isActivityEnabled = true,
                isPrimaryLaunchActivity = true,
                isActivityAlias = false
            ),
            LaunchableActivityCandidate(
                packageName = "com.duolingo",
                activityName = "com.duolingo.IconAliasGold",
                isAppEnabled = true,
                isActivityEnabled = true,
                isActivityAlias = true
            ),
            LaunchableActivityCandidate(
                packageName = "com.frozen.duolingo",
                activityName = "com.frozen.duolingo.AliasOne",
                isAppEnabled = false,
                isActivityEnabled = false,
                isActivityAlias = true
            ),
            LaunchableActivityCandidate(
                packageName = "com.frozen.duolingo",
                activityName = "com.frozen.duolingo.AliasTwo",
                isAppEnabled = false,
                isActivityEnabled = false,
                isActivityAlias = true
            )
        )

        val selected = ShinobiDomainLogic.selectLaunchableCandidates(candidates)
        assertEquals(1, selected.size)
        assertEquals("com.duolingo", selected.single().packageName)
        assertEquals("com.duolingo.app.LoginActivity", selected.single().activityName)
    }

    @Test
    fun selectMusicPlayerCandidatesDiscoversRanksDeduplicatesAndExcludesFrozenOrSelf() {
        val candidates = listOf(
            com.shinobi.launcher.core.domain.MusicAppCandidate(
                packageName = "com.shinobi.launcher",
                activityName = ".MainActivity",
                label = "Shinobi Launcher",
                isAppEnabled = true,
                isActivityEnabled = true,
                isSelfHub = true,
                hasMusicCategoryIntent = true
            ),
            com.shinobi.launcher.core.domain.MusicAppCandidate(
                packageName = "com.frozen.player",
                activityName = ".MainActivity",
                label = "Frozen Player",
                isAppEnabled = false,
                isActivityEnabled = true,
                hasMusicCategoryIntent = true
            ),
            com.shinobi.launcher.core.domain.MusicAppCandidate(
                packageName = "com.example.filemanager",
                activityName = ".AudioViewer",
                label = "Alpha Audio Viewer",
                isAppEnabled = true,
                isActivityEnabled = true,
                handlesAudioView = true
            ),
            com.shinobi.launcher.core.domain.MusicAppCandidate(
                packageName = "com.example.musicbox",
                activityName = ".AliasOne",
                label = "Beta Music Box",
                isAppEnabled = true,
                isActivityEnabled = true,
                handlesAudioView = true
            ),
            com.shinobi.launcher.core.domain.MusicAppCandidate(
                packageName = "com.example.musicbox",
                activityName = ".PlayerMain",
                label = "Beta Music Box",
                isAppEnabled = true,
                isActivityEnabled = true,
                hasMusicCategoryIntent = true,
                hasMusicPlayerAction = true
            ),
            com.shinobi.launcher.core.domain.MusicAppCandidate(
                packageName = "com.example.soundwave",
                activityName = ".PlayerActivity",
                label = "Aardvark SoundWave",
                isAppEnabled = true,
                isActivityEnabled = true,
                hasAudioAppCategory = true
            ),
            com.shinobi.launcher.core.domain.MusicAppCandidate(
                packageName = "com.example.browser",
                activityName = ".BrowserActivity",
                label = "Web Browser",
                isAppEnabled = true,
                isActivityEnabled = true
            )
        )

        val selected = ShinobiDomainLogic.selectMusicPlayerCandidates(candidates)
        // Only the 3 enabled music-capable apps remain; dedicated music apps rank ahead of generic audio viewers
        assertEquals(
            listOf("com.example.soundwave", "com.example.musicbox", "com.example.filemanager"),
            selected.map { it.packageName }
        )
        assertEquals(".PlayerMain", selected.first { it.packageName == "com.example.musicbox" }.activityName)
    }

    @Test
    fun resolvePreferredMusicPackageHonorsSelectionUpdatesAndFallsBackWhenUninstalled() {
        val installedMusicPackages = setOf("com.example.player1", "com.example.player2")

        // User selected player2 -> honors explicit selection
        assertEquals(
            "com.example.player2",
            ShinobiDomainLogic.resolvePreferredMusicPackage(
                preferredPackage = "com.example.player2",
                availableEnabledPackages = installedMusicPackages,
                systemResolvedPackage = "com.example.player1"
            )
        )

        // Changing preference updates immediately
        assertEquals(
            "com.example.player1",
            ShinobiDomainLogic.resolvePreferredMusicPackage(
                preferredPackage = "com.example.player1",
                availableEnabledPackages = installedMusicPackages,
                systemResolvedPackage = "com.example.player2"
            )
        )

        // Preferred app uninstalled/disabled -> safely falls back to system default, then first available
        assertEquals(
            "com.example.player1",
            ShinobiDomainLogic.resolvePreferredMusicPackage(
                preferredPackage = "com.removed.player",
                availableEnabledPackages = installedMusicPackages,
                systemResolvedPackage = "com.example.player1"
            )
        )
        assertEquals(
            "com.example.player2",
            ShinobiDomainLogic.resolvePreferredMusicPackage(
                preferredPackage = "com.removed.player",
                availableEnabledPackages = setOf("com.example.player2"),
                systemResolvedPackage = null
            )
        )

        // No enabled music packages -> null instead of crashing
        assertEquals(
            null,
            ShinobiDomainLogic.resolvePreferredMusicPackage(
                preferredPackage = "com.removed.player",
                availableEnabledPackages = emptySet(),
                systemResolvedPackage = null
            )
        )
    }

    @Test
    fun allFiveThemesDeclareDistinctPageZeroVariantsWhileSharingRegistry() {
        assertEquals(
            com.shinobi.launcher.theme.HomeLayoutVariant.SAGE_MODE,
            NarutoSageModePack.layoutVariant
        )
        assertEquals(
            com.shinobi.launcher.theme.HomeLayoutVariant.KURAMA_ORBIT,
            NarutoKuramaPack.layoutVariant
        )
        assertEquals(
            com.shinobi.launcher.theme.HomeLayoutVariant.MINATO_FLASH,
            MinatoYellowFlashPack.layoutVariant
        )
        assertEquals(
            com.shinobi.launcher.theme.HomeLayoutVariant.SASUKE_SHADOW,
            SasukeUltimateShadowPack.layoutVariant
        )
        assertEquals(
            com.shinobi.launcher.theme.HomeLayoutVariant.JIRAIYA_SAGE,
            JiraiyaLegendaryToadSagePack.layoutVariant
        )
        assertEquals(
            com.shinobi.launcher.theme.HomeLayoutVariant.KAKASHI_COPY_NINJA,
            KakashiCopyNinjaPack.layoutVariant
        )
        assertEquals(
            com.shinobi.launcher.theme.HomeLayoutVariant.ITACHI_MANGEKYO,
            ItachiUchihaPack.layoutVariant
        )
        assertTrue(ThemePackRegistry.availablePacks.all { it.themeId.isNotBlank() })
        assertEquals(HomeShortcutType.entries.size, ItachiUchihaPack.shortcutVisuals.size)
        assertEquals(HomeShortcutType.entries.size, MinatoYellowFlashPack.shortcutVisuals.size)
        assertEquals(HomeShortcutType.entries.size, SasukeUltimateShadowPack.shortcutVisuals.size)
        assertEquals(HomeShortcutType.entries.size, JiraiyaLegendaryToadSagePack.shortcutVisuals.size)
        assertEquals(HomeShortcutType.entries.size, KakashiCopyNinjaPack.shortcutVisuals.size)

        val itachiSearchHits = ShinobiDomainLogic.filterThemePacks(
            packs = ThemePackRegistry.availablePacks,
            rawQuery = "mangeky",
            category = ThemeFilterCategory.ALL,
            savedThemeIds = emptySet(),
            installedThemeIds = setOf("itachi_akatsuki"),
            collectionId = "itachi"
        )
        assertEquals(listOf(ItachiUchihaPack), itachiSearchHits)

        val minatoSearchHits = ShinobiDomainLogic.filterThemePacks(
            packs = ThemePackRegistry.availablePacks,
            rawQuery = "yellow flash",
            category = ThemeFilterCategory.NARUTO,
            savedThemeIds = emptySet(),
            installedThemeIds = setOf("minato_yellow_flash"),
            collectionId = "naruto"
        )
        assertEquals(listOf(MinatoYellowFlashPack), minatoSearchHits)

        val sasukeSearchHits = ShinobiDomainLogic.filterThemePacks(
            packs = ThemePackRegistry.availablePacks,
            rawQuery = "ultimate shadow",
            category = ThemeFilterCategory.NARUTO,
            savedThemeIds = emptySet(),
            installedThemeIds = setOf("sasuke_ultimate_shadow"),
            collectionId = "naruto"
        )
        assertEquals(listOf(SasukeUltimateShadowPack), sasukeSearchHits)

        val jiraiyaSearchHits = ShinobiDomainLogic.filterThemePacks(
            packs = ThemePackRegistry.availablePacks,
            rawQuery = "toad sage",
            category = ThemeFilterCategory.NARUTO,
            savedThemeIds = emptySet(),
            installedThemeIds = setOf("jiraiya_legendary_toad_sage"),
            collectionId = "naruto"
        )
        assertEquals(listOf(JiraiyaLegendaryToadSagePack), jiraiyaSearchHits)

        val kakashiSearchHits = ShinobiDomainLogic.filterThemePacks(
            packs = ThemePackRegistry.availablePacks,
            rawQuery = "copy ninja",
            category = ThemeFilterCategory.NARUTO,
            savedThemeIds = emptySet(),
            installedThemeIds = setOf("kakashi_copy_ninja"),
            collectionId = "naruto"
        )
        assertEquals(listOf(KakashiCopyNinjaPack), kakashiSearchHits)
    }

    @Test
    fun allThemesProvideIsolatedMotivationalQuotesWithSafeRotation() {
        val expectedCounts = mapOf(
            "naruto_sage_mode" to 5,
            "naruto_kurama" to 5,
            "itachi_akatsuki" to 6,
            "minato_yellow_flash" to 5,
            "sasuke_ultimate_shadow" to 5,
            "jiraiya_legendary_toad_sage" to 5,
            "kakashi_copy_ninja" to 6
        )
        val ownersByQuote = mutableMapOf<String, String>()

        ThemePackRegistry.availablePacks.forEach { pack ->
            val expectedCount = expectedCounts[pack.themeId]
            assertEquals("Quote count mismatch for ${pack.themeId}", expectedCount, pack.motivationalQuotes.size)
            assertTrue(pack.motivationalQuotes.all { it.isNotBlank() })
            assertEquals(pack.motivationalQuotes.first(), pack.resolveMotivationalQuote(0))
            assertEquals(pack.motivationalQuotes.first(), pack.resolveMotivationalQuote(pack.motivationalQuotes.size))
            assertEquals(pack.motivationalQuotes.last(), pack.resolveMotivationalQuote(-1))
            pack.motivationalQuotes.forEach { quote ->
                val prevOwner = ownersByQuote.put(quote, pack.themeId)
                assertTrue(
                    "Quote '$quote' duplicated between $prevOwner and ${pack.themeId}",
                    prevOwner == null
                )
            }
        }
    }
}
