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
}
