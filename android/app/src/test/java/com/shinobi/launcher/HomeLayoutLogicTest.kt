package com.shinobi.launcher

import com.shinobi.launcher.core.domain.HomeLayoutLogic
import com.shinobi.launcher.core.model.HomePageData
import com.shinobi.launcher.core.model.HomePageShortcut
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeLayoutLogicTest {

    private val whatsapp = HomePageShortcut("com.whatsapp", ".HomeActivity", "WhatsApp")
    private val spotify = HomePageShortcut("com.spotify.music", ".MainActivity", "Spotify")
    private val camera = HomePageShortcut("com.transsion.camera", ".CameraActivity", "Camera")

    @Test
    fun addPageAppendsUpToMaxPagesAndBlocksOverflow() {
        var pages = HomeLayoutLogic.defaultPages()
        var defaultIdx = 0
        while (pages.size < HomeLayoutLogic.MAX_PAGES) {
            val res = HomeLayoutLogic.addPage(pages, defaultIdx)
            assertTrue(res.changed)
            pages = res.pages
            defaultIdx = res.defaultPageIndex
        }
        assertEquals(HomeLayoutLogic.MAX_PAGES, pages.size)

        val overflow = HomeLayoutLogic.addPage(pages, defaultIdx, "Extra")
        assertFalse(overflow.changed)
        assertEquals(HomeLayoutLogic.MAX_PAGES, overflow.pages.size)
    }

    @Test
    fun removeEmptyPageDeletesTargetAndAdjustsDefaultIndex() {
        val pages = listOf(
            HomePageData("p1", "Page 1", emptyList()),
            HomePageData("p2", "Page 2", emptyList()),
            HomePageData("p3", "Page 3", listOf(whatsapp))
        )
        // Default points to index 2 ("p3"). Removing index 0 shifts default to index 1.
        val res = HomeLayoutLogic.removeEmptyPage(pages, defaultPageIndex = 2, pageIndex = 0)
        assertTrue(res.changed)
        assertEquals(listOf("p2", "p3"), res.pages.map { it.id })
        assertEquals(1, res.defaultPageIndex)
        assertEquals("p3", res.pages[res.defaultPageIndex].id)
    }

    @Test
    fun removeEmptyPageRefusesNonEmptyAndLastRemainingPage() {
        val withShortcut = listOf(
            HomePageData("p1", "Home", listOf(whatsapp)),
            HomePageData("p2", "Apps", emptyList())
        )
        val blocked = HomeLayoutLogic.removeEmptyPage(withShortcut, 0, pageIndex = 0)
        assertFalse(blocked.changed)
        assertEquals(2, blocked.pages.size)

        val single = listOf(HomePageData("only", "Only Page", emptyList()))
        val lastBlocked = HomeLayoutLogic.removeEmptyPage(single, 0, pageIndex = 0)
        assertFalse(lastBlocked.changed)
        assertEquals(1, lastBlocked.pages.size)
    }

    @Test
    fun setDefaultPageValidatesAndClampsInvalidIndices() {
        val pages = HomeLayoutLogic.defaultPages()
        val valid = HomeLayoutLogic.setDefaultPage(pages, 1)
        assertTrue(valid.changed)
        assertEquals(1, valid.defaultPageIndex)

        val negative = HomeLayoutLogic.setDefaultPage(pages, -5)
        assertFalse(negative.changed)
        assertEquals(0, negative.defaultPageIndex)

        val overflow = HomeLayoutLogic.setDefaultPage(pages, 99)
        assertFalse(overflow.changed)
        assertEquals(pages.lastIndex, overflow.defaultPageIndex)
    }

    @Test
    fun movePageReordersAndTracksLogicalDefaultPage() {
        val pages = listOf(
            HomePageData("p1", "First", emptyList()),
            HomePageData("p2", "Second", listOf(spotify)),
            HomePageData("p3", "Third", emptyList())
        )
        // Default is "p2" (index 1). Move "p2" to index 0 -> default index becomes 0.
        val res = HomeLayoutLogic.movePage(pages, defaultPageIndex = 1, fromIndex = 1, toIndex = 0)
        assertTrue(res.changed)
        assertEquals(listOf("p2", "p1", "p3"), res.pages.map { it.id })
        assertEquals(0, res.defaultPageIndex)
        assertEquals("p2", res.pages[res.defaultPageIndex].id)
    }

    @Test
    fun placeMoveAndRemoveShortcutBehaveSafely() {
        val initial = HomeLayoutLogic.defaultPages()
        val placed = HomeLayoutLogic.placeShortcut(initial, 0, 1, whatsapp)
        assertTrue(placed.changed)
        assertEquals(listOf(whatsapp), placed.pages[1].shortcuts)

        val duplicate = HomeLayoutLogic.placeShortcut(placed.pages, 0, 1, whatsapp)
        assertFalse(duplicate.changed)

        val placedSecond = HomeLayoutLogic.placeShortcut(placed.pages, 0, 1, camera)
        assertTrue(placedSecond.changed)

        val moved = HomeLayoutLogic.moveShortcutToPage(
            pages = placedSecond.pages,
            defaultPageIndex = 0,
            fromPageIndex = 1,
            shortcutKey = whatsapp.uniqueKey,
            toPageIndex = 0
        )
        assertTrue(moved.changed)
        assertEquals(listOf(whatsapp), moved.pages[0].shortcuts)
        assertEquals(listOf(camera), moved.pages[1].shortcuts)

        val invalidMove = HomeLayoutLogic.moveShortcutToPage(
            pages = moved.pages,
            defaultPageIndex = 0,
            fromPageIndex = 0,
            shortcutKey = whatsapp.uniqueKey,
            toPageIndex = 9
        )
        assertFalse(invalidMove.changed)

        val removed = HomeLayoutLogic.removeShortcutFromPage(
            pages = moved.pages,
            defaultPageIndex = 0,
            pageIndex = 0,
            shortcutKey = whatsapp.uniqueKey
        )
        assertTrue(removed.changed)
        assertTrue(removed.pages[0].shortcuts.isEmpty())
        assertEquals(listOf(camera), removed.pages[1].shortcuts)
    }

    @Test
    fun encodeAndDecodeRoundTripsPagesShortcutsAndEscapedCharacters() {
        val special = HomePageShortcut(
            packageName = "com.example.app",
            activityName = ".Main|Activity;1",
            label = "Shinobi\\Hub | Notes; v1"
        )
        val pages = listOf(
            HomePageData("sage_home", "Sage | Home", listOf(whatsapp)),
            HomePageData("apps_2", "Tools; Media", listOf(spotify, special))
        )
        val encoded = HomeLayoutLogic.encodePages(pages)
        val restored = HomeLayoutLogic.decodePages(encoded)
        assertEquals(pages, restored)
    }

    @Test
    fun decodeAndNormalizeRecoverGracefullyFromCorruptDataAndInvalidGrid() {
        assertEquals(HomeLayoutLogic.defaultPages(), HomeLayoutLogic.decodePages(null))
        assertEquals(HomeLayoutLogic.defaultPages(), HomeLayoutLogic.decodePages(""))
        assertEquals(HomeLayoutLogic.defaultPages(), HomeLayoutLogic.decodePages("corrupt_payload"))
        assertEquals(HomeLayoutLogic.defaultPages(), HomeLayoutLogic.decodePages("v99\nfoo|bar"))

        val (normPages, normDefault) = HomeLayoutLogic.normalize(emptyList(), defaultPageIndex = 12)
        assertEquals(HomeLayoutLogic.defaultPages().size, normPages.size)
        assertEquals(normPages.lastIndex, normDefault)

        assertEquals(HomeLayoutLogic.MIN_GRID, HomeLayoutLogic.clampGridColumns(0))
        assertEquals(HomeLayoutLogic.MAX_GRID, HomeLayoutLogic.clampGridColumns(10))
        assertEquals(HomeLayoutLogic.MIN_GRID, HomeLayoutLogic.clampGridRows(-2))
        assertEquals(HomeLayoutLogic.MAX_GRID, HomeLayoutLogic.clampGridRows(99))
    }

    @Test
    fun reorderShortcutOnPageAndCrossPageInsertWorkDeterministically() {
        val pages = listOf(
            HomePageData("p0", "Sage Home", emptyList()),
            HomePageData("p1", "Apps", listOf(whatsapp, spotify, camera)),
            HomePageData("p2", "Games", emptyList())
        )
        val reordered = HomeLayoutLogic.reorderShortcutOnPage(pages, 0, pageIndex = 1, fromIndex = 2, toIndex = 0)
        assertTrue(reordered.changed)
        assertEquals(listOf(camera, whatsapp, spotify), reordered.pages[1].shortcuts)

        val moved = HomeLayoutLogic.moveShortcutToPageAt(
            pages = reordered.pages,
            defaultPageIndex = 0,
            fromPageIndex = 1,
            shortcutKey = spotify.uniqueKey,
            toPageIndex = 2,
            targetIndex = 0
        )
        assertTrue(moved.changed)
        assertEquals(listOf(camera, whatsapp), moved.pages[1].shortcuts)
        assertEquals(listOf(spotify), moved.pages[2].shortcuts)

        val extra = HomePageShortcut("com.google.android.youtube", ".Home", "YouTube")
        val inserted = HomeLayoutLogic.placeShortcutAt(
            pages = moved.pages,
            defaultPageIndex = 0,
            pageIndex = 1,
            shortcut = extra,
            targetIndex = 1
        )
        assertTrue(inserted.changed)
        assertEquals(listOf(camera, extra, whatsapp), inserted.pages[1].shortcuts)
    }

    @Test
    fun permanentCardSlotsPersistCustomAppAssignmentsAndResetSafely() {
        val defaults = HomeLayoutLogic.defaultCardSlots()
        assertEquals(4, defaults.size)
        assertTrue(defaults.none { it.isCustomAssigned })

        val assigned = HomeLayoutLogic.assignCardSlot(
            slots = defaults,
            slotId = com.shinobi.launcher.core.model.HomeCardSlotId.RASENGAN,
            packageName = "com.whatsapp",
            activityName = ".HomeActivity",
            label = "WhatsApp"
        )
        val rasenganSlot = assigned.first { it.slotId == com.shinobi.launcher.core.model.HomeCardSlotId.RASENGAN }
        assertTrue(rasenganSlot.isCustomAssigned)
        assertEquals("WhatsApp", rasenganSlot.displayTitle)
        assertEquals("com.whatsapp", rasenganSlot.assignedPackageName)

        val encoded = HomeLayoutLogic.encodeCardSlots(assigned)
        val decoded = HomeLayoutLogic.decodeCardSlots(encoded)
        assertEquals(assigned, decoded)

        val reset = HomeLayoutLogic.resetCardSlot(decoded, com.shinobi.launcher.core.model.HomeCardSlotId.RASENGAN)
        val resetSlot = reset.first { it.slotId == com.shinobi.launcher.core.model.HomeCardSlotId.RASENGAN }
        assertFalse(resetSlot.isCustomAssigned)
        assertEquals("Rasengan", resetSlot.displayTitle)

        // Corrupt / empty strings recover cleanly to defaults
        assertEquals(defaults, HomeLayoutLogic.decodeCardSlots(null))
        assertEquals(defaults, HomeLayoutLogic.decodeCardSlots("invalid_header"))
    }

    @Test
    fun dragBeyondLastPageCreatesNewPagePlacesOrMovesShortcutAndRespectsMaxPages() {
        val basePages = HomeLayoutLogic.defaultPages()

        // Placing from drawer onto a newly created overflow page
        val createdFromDrawer = HomeLayoutLogic.createPageAndPlaceShortcut(
            pages = basePages,
            defaultPageIndex = 0,
            shortcut = spotify
        )
        assertTrue(createdFromDrawer.changed)
        assertEquals(3, createdFromDrawer.pages.size)
        assertEquals(listOf(spotify), createdFromDrawer.pages[2].shortcuts)

        // Add WhatsApp onto page 1, then drag WhatsApp beyond last page -> creates page 4 and moves it
        val withWhatsappOnApps = HomeLayoutLogic.placeShortcut(
            pages = createdFromDrawer.pages,
            defaultPageIndex = 0,
            pageIndex = 1,
            shortcut = whatsapp
        )
        assertTrue(withWhatsappOnApps.changed)

        val movedToOverflow = HomeLayoutLogic.createPageAndMoveShortcut(
            pages = withWhatsappOnApps.pages,
            defaultPageIndex = 0,
            fromPageIndex = 1,
            shortcutKey = whatsapp.uniqueKey
        )
        assertTrue(movedToOverflow.changed)
        assertEquals(4, movedToOverflow.pages.size)
        assertTrue(movedToOverflow.pages[1].shortcuts.isEmpty())
        assertEquals(listOf(whatsapp), movedToOverflow.pages[3].shortcuts)

        // Fill up to MAX_PAGES and verify overflow page creation is blocked safely without modifying pages
        var maxedPages = movedToOverflow.pages
        while (maxedPages.size < HomeLayoutLogic.MAX_PAGES) {
            maxedPages = HomeLayoutLogic.addPage(maxedPages, 0).pages
        }
        val blockedOverflow = HomeLayoutLogic.createPageAndPlaceShortcut(maxedPages, 0, camera)
        assertFalse(blockedOverflow.changed)
        assertEquals(HomeLayoutLogic.MAX_PAGES, blockedOverflow.pages.size)
        assertTrue(blockedOverflow.pages.none { page -> page.shortcuts.any { it.uniqueKey == camera.uniqueKey } })
    }

    @Test
    fun dragLastShortcutFromExtraOverflowPageToNewOverflowCleansUpEmptiedPage() {
        val pages = listOf(
            HomePageData("p0", "Sage Home", emptyList()),
            HomePageData("p1", "Apps", listOf(camera)),
            HomePageData("p2", "Page 3", listOf(spotify))
        )
        val result = HomeLayoutLogic.createPageAndMoveShortcut(
            pages = pages,
            defaultPageIndex = 0,
            fromPageIndex = 2,
            shortcutKey = spotify.uniqueKey
        )
        assertTrue(result.changed)
        // Old empty overflow page 2 is cleaned up so we still have 3 pages, with Spotify now on the new trailing page
        assertEquals(3, result.pages.size)
        assertEquals("page_4", result.pages.last().id)
        assertEquals(listOf(spotify), result.pages.last().shortcuts)
    }

    @Test
    fun cleanupEmptyOverflowPagePreservesHeroAppsDefaultAndNonEmptyPages() {
        val pages = listOf(
            HomePageData("p0", "Sage Home", emptyList()),
            HomePageData("p1", "Apps", emptyList()),
            HomePageData("p2", "Extra Empty", emptyList()),
            HomePageData("p3", "Default Extra Empty", emptyList()),
            HomePageData("p4", "Populated Extra", listOf(whatsapp))
        )

        // Index 0 and Index 1 are preserved even when empty
        assertFalse(HomeLayoutLogic.cleanupEmptyOverflowPage(pages, defaultPageIndex = 3, candidatePageIndex = 0).changed)
        assertFalse(HomeLayoutLogic.cleanupEmptyOverflowPage(pages, defaultPageIndex = 3, candidatePageIndex = 1).changed)

        // Default page (index 3) and non-empty page (index 4) are preserved
        assertFalse(HomeLayoutLogic.cleanupEmptyOverflowPage(pages, defaultPageIndex = 3, candidatePageIndex = 3).changed)
        assertFalse(HomeLayoutLogic.cleanupEmptyOverflowPage(pages, defaultPageIndex = 3, candidatePageIndex = 4).changed)

        // Extra non-default empty overflow page (index 2) is cleaned up and defaultPageIndex shifts cleanly from 3 -> 2
        val cleaned = HomeLayoutLogic.cleanupEmptyOverflowPage(pages, defaultPageIndex = 3, candidatePageIndex = 2)
        assertTrue(cleaned.changed)
        assertEquals(listOf("p0", "p1", "p3", "p4"), cleaned.pages.map { it.id })
        assertEquals(2, cleaned.defaultPageIndex)
        assertEquals("p3", cleaned.pages[cleaned.defaultPageIndex].id)
    }

    @Test
    fun resolveShortcutMatchAndPruneHandleUpdatedAndUninstalledAppsSafely() {
        val appsByKey = mapOf(
            "com.whatsapp/.MainAliasV2" to "WhatsAppUpdated",
            "com.spotify.music/.MainActivity" to "Spotify"
        )
        val appsByPkg = mapOf(
            "com.whatsapp" to "WhatsAppUpdated",
            "com.spotify.music" to "Spotify"
        )

        // Exact key matches Spotify
        assertEquals("Spotify", HomeLayoutLogic.resolveShortcutMatch(spotify, appsByKey, appsByPkg))
        // Activity rename falls back cleanly by packageName without crashing
        assertEquals("WhatsAppUpdated", HomeLayoutLogic.resolveShortcutMatch(whatsapp, appsByKey, appsByPkg))
        // Uninstalled app returns null safely
        assertEquals(null, HomeLayoutLogic.resolveShortcutMatch(camera, appsByKey, appsByPkg))

        // Pruning uninstalled package strips Camera safely while keeping installed pages intact
        val pages = listOf(
            HomePageData("p0", "Sage Home", emptyList()),
            HomePageData("p1", "Apps", listOf(whatsapp, camera, spotify))
        )
        val pruned = HomeLayoutLogic.pruneUnavailableShortcuts(
            pages = pages,
            defaultPageIndex = 1,
            installedPackages = setOf("com.whatsapp", "com.spotify.music")
        )
        assertTrue(pruned.changed)
        assertEquals(listOf(whatsapp, spotify), pruned.pages[1].shortcuts)
        assertEquals(1, pruned.defaultPageIndex)
    }

    @Test
    fun sharedPagesPersistAcrossThemeSwitchingAndMultiPageEncodeDecodeRestart() {
        val customPages = listOf(
            HomePageData("page_sage_home", "Sage Home", emptyList()),
            HomePageData("page_apps_1", "Apps", listOf(whatsapp, camera)),
            HomePageData("page_3", "Media", listOf(spotify))
        )
        val encoded = HomeLayoutLogic.encodePages(customPages)
        val restored = HomeLayoutLogic.decodePages(encoded)
        assertEquals(customPages, restored)

        val sageSettings = com.shinobi.launcher.core.model.LauncherSettings(
            activeThemeId = "naruto_sage_mode",
            homePages = restored,
            defaultHomePageIndex = 1,
            defaultMusicAppPackage = "com.spotify.music"
        )
        val kuramaSettings = sageSettings.copy(activeThemeId = "naruto_kurama")
        assertEquals(sageSettings.homePages, kuramaSettings.homePages)
        assertEquals(sageSettings.defaultHomePageIndex, kuramaSettings.defaultHomePageIndex)
        assertEquals(sageSettings.defaultMusicAppPackage, kuramaSettings.defaultMusicAppPackage)

        val itachiSettings = kuramaSettings.copy(
            activeThemeId = "itachi_akatsuki",
            itachiCrowsEnabled = false,
            itachiSusanooEnabled = false,
            itachiReducedMotion = true
        )
        assertEquals(sageSettings.homePages, itachiSettings.homePages)
        assertEquals(sageSettings.defaultHomePageIndex, itachiSettings.defaultHomePageIndex)
        assertEquals(sageSettings.defaultMusicAppPackage, itachiSettings.defaultMusicAppPackage)
        assertEquals(sageSettings.homeCardSlots, itachiSettings.homeCardSlots)
        assertEquals(sageSettings.kuramaOrbitSlots, itachiSettings.kuramaOrbitSlots)
        assertTrue(itachiSettings.itachiReducedMotion)
        assertFalse(itachiSettings.itachiCrowsEnabled)

        val minatoSettings = itachiSettings.copy(
            activeThemeId = "minato_yellow_flash",
            minatoTeleportEnabled = false,
            minatoRasenganEnabled = false,
            minatoReducedMotion = true
        )
        assertEquals(sageSettings.homePages, minatoSettings.homePages)
        assertEquals(sageSettings.defaultHomePageIndex, minatoSettings.defaultHomePageIndex)
        assertEquals(sageSettings.defaultMusicAppPackage, minatoSettings.defaultMusicAppPackage)
        assertEquals(sageSettings.homeCardSlots, minatoSettings.homeCardSlots)
        assertEquals(sageSettings.kuramaOrbitSlots, minatoSettings.kuramaOrbitSlots)
        assertTrue(minatoSettings.minatoReducedMotion)
        assertFalse(minatoSettings.minatoTeleportEnabled)
        assertFalse(minatoSettings.minatoRasenganEnabled)
        assertTrue(minatoSettings.minatoRaijinSealsEnabled)

        val sasukeSettings = minatoSettings.copy(
            activeThemeId = "sasuke_ultimate_shadow",
            sasukeSusanooEnabled = false,
            sasukeChidoriEnabled = false,
            sasukeReducedMotion = true
        )
        assertEquals(sageSettings.homePages, sasukeSettings.homePages)
        assertEquals(sageSettings.defaultHomePageIndex, sasukeSettings.defaultHomePageIndex)
        assertEquals(sageSettings.defaultMusicAppPackage, sasukeSettings.defaultMusicAppPackage)
        assertEquals(sageSettings.homeCardSlots, sasukeSettings.homeCardSlots)
        assertEquals(sageSettings.kuramaOrbitSlots, sasukeSettings.kuramaOrbitSlots)
        assertTrue(sasukeSettings.sasukeReducedMotion)
        assertFalse(sasukeSettings.sasukeSusanooEnabled)
        assertFalse(sasukeSettings.sasukeChidoriEnabled)
        assertTrue(sasukeSettings.sasukeMangekyoEnabled)
        assertTrue(sasukeSettings.sasukeRinneganEnabled)

        val jiraiyaSettings = sasukeSettings.copy(
            activeThemeId = "jiraiya_legendary_toad_sage",
            jiraiyaSummoningEnabled = false,
            jiraiyaRasenganEnabled = false,
            jiraiyaReducedMotion = true
        )
        assertEquals(sageSettings.homePages, jiraiyaSettings.homePages)
        assertEquals(sageSettings.defaultHomePageIndex, jiraiyaSettings.defaultHomePageIndex)
        assertEquals(sageSettings.defaultMusicAppPackage, jiraiyaSettings.defaultMusicAppPackage)
        assertEquals(sageSettings.homeCardSlots, jiraiyaSettings.homeCardSlots)
        assertEquals(sageSettings.kuramaOrbitSlots, jiraiyaSettings.kuramaOrbitSlots)
        assertTrue(jiraiyaSettings.jiraiyaReducedMotion)
        assertFalse(jiraiyaSettings.jiraiyaSummoningEnabled)
        assertFalse(jiraiyaSettings.jiraiyaRasenganEnabled)
        assertTrue(jiraiyaSettings.jiraiyaSageModeEnabled)
        assertTrue(jiraiyaSettings.jiraiyaToadSagesEnabled)

        val kakashiSettings = jiraiyaSettings.copy(
            activeThemeId = "kakashi_copy_ninja",
            kakashiRaikiriEnabled = false,
            kakashiSusanooEnabled = false,
            kakashiReducedMotion = true
        )
        assertEquals(sageSettings.homePages, kakashiSettings.homePages)
        assertEquals(sageSettings.defaultHomePageIndex, kakashiSettings.defaultHomePageIndex)
        assertEquals(sageSettings.defaultMusicAppPackage, kakashiSettings.defaultMusicAppPackage)
        assertEquals(sageSettings.homeCardSlots, kakashiSettings.homeCardSlots)
        assertEquals(sageSettings.kuramaOrbitSlots, kakashiSettings.kuramaOrbitSlots)
        assertTrue(kakashiSettings.kakashiReducedMotion)
        assertFalse(kakashiSettings.kakashiRaikiriEnabled)
        assertFalse(kakashiSettings.kakashiSusanooEnabled)
        assertTrue(kakashiSettings.kakashiSharinganEnabled)
        assertTrue(kakashiSettings.kakashiKamuiEnabled)
    }
}
