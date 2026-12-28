package com.shinobi.launcher

import com.shinobi.launcher.core.data.WallpaperRegistry
import com.shinobi.launcher.core.model.WallpaperCategory
import com.shinobi.launcher.core.model.WallpaperImplementationStatus
import com.shinobi.launcher.core.model.WallpaperTarget
import com.shinobi.launcher.core.model.WallpaperType
import com.shinobi.launcher.theme.ThemePackRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WallpaperRegistryTest {

    @Test
    fun registryContainsAllExpectedStaticAndSystemLiveWallpapers() {
        assertEquals(48, WallpaperRegistry.allWallpapers.size)
        assertEquals(41, WallpaperRegistry.staticWallpapers.size)
        assertEquals(7, WallpaperRegistry.liveWallpapers.size)
        assertEquals(7, WallpaperRegistry.systemLiveWallpapers.size)
    }

    @Test
    fun allRegisteredThemePacksHaveStaticAndSystemLiveCoverage() {
        val registeredThemeIds = ThemePackRegistry.availablePacks.map { it.themeId }.toSet()
        val staticThemeIds = WallpaperRegistry.staticWallpapers.map { it.themeId }.toSet()
        val liveThemeIds = WallpaperRegistry.systemLiveWallpapers.map { it.themeId }.toSet()

        assertEquals(7, registeredThemeIds.size)
        assertEquals(registeredThemeIds, staticThemeIds)
        assertEquals(registeredThemeIds, liveThemeIds)
    }

    @Test
    fun wallpaperIdsAndStaticAssetPathsAreUnique() {
        val ids = WallpaperRegistry.allWallpapers.map { it.id }
        assertEquals("Duplicate wallpaper IDs found", ids.size, ids.toSet().size)

        val staticPaths = WallpaperRegistry.staticWallpapers.map { it.assetPath }
        assertEquals(
            "Duplicate static wallpaper asset paths found",
            staticPaths.size,
            staticPaths.toSet().size
        )
    }

    @Test
    fun strictLookupNeverFallsBackToAnotherCharacter() {
        WallpaperRegistry.allWallpapers.forEach { expected ->
            val resolved = WallpaperRegistry.findStrict(expected.id)
            assertNotNull("Expected to resolve ${expected.id}", resolved)
            assertEquals(expected.id, resolved?.id)
            assertEquals(expected.characterKey, resolved?.characterKey)
            assertEquals(expected.assetPath, resolved?.assetPath)
        }

        assertNull(WallpaperRegistry.findStrict(null))
        assertNull(WallpaperRegistry.findStrict(""))
        assertNull(WallpaperRegistry.findStrict("   "))
        assertNull(WallpaperRegistry.findStrict("nonexistent_wallpaper_id"))
    }

    @Test
    fun liveWallpapersMapToDedicatedSystemWallpaperServices() {
        WallpaperRegistry.liveWallpapers.forEach { item ->
            assertEquals(WallpaperType.LIVE, item.type)
            assertEquals(
                WallpaperImplementationStatus.SYSTEM_LIVE_WALLPAPER,
                item.implementationStatus
            )
            assertTrue(item.isSystemLiveWallpaper)
            assertFalse(item.liveServiceClassName.isNullOrBlank())
            assertTrue(item.liveServiceClassName!!.startsWith("com.shinobi.launcher.wallpaper."))
            assertFalse(item.motionSummary.isNullOrBlank())
        }
    }

    @Test
    fun staticWallpapersSupportHomeLockAndBothTargets() {
        val expectedTargets = setOf(
            WallpaperTarget.HOME,
            WallpaperTarget.LOCK,
            WallpaperTarget.BOTH
        )
        WallpaperRegistry.staticWallpapers.forEach { item ->
            assertEquals(WallpaperType.STATIC, item.type)
            assertEquals(WallpaperImplementationStatus.BUNDLED_STATIC, item.implementationStatus)
            assertEquals(expectedTargets, item.supportedTargets)
            assertTrue(item.canApplyStaticImage)
            assertTrue(
                "Asset path must stay inside its theme folder: ${item.assetPath}",
                item.assetPath.startsWith("themes/${item.themeId}/")
            )
        }
    }

    @Test
    fun categoryFilteringTransformationsAndSearchWorkAsExpected() {
        assertEquals(13, WallpaperCategory.entries.size)
        assertEquals(48, WallpaperRegistry.countForCategory(WallpaperCategory.ALL))
        assertEquals(41, WallpaperRegistry.countForCategory(WallpaperCategory.STATIC))
        assertEquals(7, WallpaperRegistry.countForCategory(WallpaperCategory.LIVE))
        assertEquals(12, WallpaperRegistry.countForCategory(WallpaperCategory.NARUTO))
        assertEquals(7, WallpaperRegistry.countForCategory(WallpaperCategory.ITACHI))
        assertEquals(8, WallpaperRegistry.countForCategory(WallpaperCategory.MINATO))
        assertEquals(7, WallpaperRegistry.countForCategory(WallpaperCategory.SASUKE))
        assertEquals(7, WallpaperRegistry.countForCategory(WallpaperCategory.JIRAIYA))
        assertEquals(7, WallpaperRegistry.countForCategory(WallpaperCategory.KAKASHI))

        assertTrue(WallpaperRegistry.countForCategory(WallpaperCategory.FEATURED) > 0)
        assertTrue(WallpaperRegistry.countForCategory(WallpaperCategory.RECENTLY_ADDED) >= 18)

        val minatoSky = WallpaperRegistry.filter(WallpaperCategory.MINATO, "monument")
        assertEquals(listOf("minato_bg_sky"), minatoSky.map { it.id })

        val narutoForms = WallpaperRegistry.transformationsForCharacter("naruto")
        assertTrue(narutoForms.size > 1)

        val favIds = setOf("itachi_anbu_rooftop", "kakashi_anbu_moon")
        val favFiltered = WallpaperRegistry.filter(
            category = WallpaperCategory.FAVOURITES,
            query = "",
            favoriteIds = favIds
        )
        assertEquals(favIds, favFiltered.map { it.id }.toSet())

        val recentOrder = listOf("sasuke_rinnegan_night", "minato_hokage_dawn")
        val recentFiltered = WallpaperRegistry.filter(
            category = WallpaperCategory.RECENTLY_VIEWED,
            query = "",
            recentlyViewedIds = recentOrder
        )
        assertEquals(recentOrder, recentFiltered.map { it.id })

        val empty = WallpaperRegistry.filter(WallpaperCategory.ITACHI, "kamui")
        assertTrue(empty.isEmpty())
    }
}
