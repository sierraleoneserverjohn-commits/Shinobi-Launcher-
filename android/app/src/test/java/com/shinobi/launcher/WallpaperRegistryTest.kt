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
    fun registryContainsAllExpectedStaticAndInAppLiveWallpapers() {
        assertEquals(30, WallpaperRegistry.allWallpapers.size)
        assertEquals(23, WallpaperRegistry.staticWallpapers.size)
        assertEquals(7, WallpaperRegistry.liveWallpapers.size)
        assertTrue(
            "Phase 1 does not bundle any Android system WallpaperService live wallpapers",
            WallpaperRegistry.systemLiveWallpapers.isEmpty()
        )
    }

    @Test
    fun allRegisteredThemePacksHaveStaticAndInAppLiveCoverage() {
        val registeredThemeIds = ThemePackRegistry.availablePacks.map { it.themeId }.toSet()
        val staticThemeIds = WallpaperRegistry.staticWallpapers.map { it.themeId }.toSet()
        val liveThemeIds = WallpaperRegistry.liveWallpapers.map { it.themeId }.toSet()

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
    fun liveBackdropsAreHonestlyLabeledAsInAppAnimatedBackdrops() {
        WallpaperRegistry.liveWallpapers.forEach { item ->
            assertEquals(WallpaperType.LIVE, item.type)
            assertEquals(
                WallpaperImplementationStatus.IN_APP_ANIMATED_BACKDROP,
                item.implementationStatus
            )
            assertFalse(item.isSystemLiveWallpaper)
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
    fun categoryFilteringAndSearchMatchExpectedCharacters() {
        assertEquals(30, WallpaperRegistry.countForCategory(WallpaperCategory.ALL))
        assertEquals(23, WallpaperRegistry.countForCategory(WallpaperCategory.STATIC))
        assertEquals(7, WallpaperRegistry.countForCategory(WallpaperCategory.LIVE))
        assertEquals(9, WallpaperRegistry.countForCategory(WallpaperCategory.NARUTO))
        assertEquals(4, WallpaperRegistry.countForCategory(WallpaperCategory.ITACHI))
        assertEquals(5, WallpaperRegistry.countForCategory(WallpaperCategory.MINATO))
        assertEquals(4, WallpaperRegistry.countForCategory(WallpaperCategory.SASUKE))
        assertEquals(4, WallpaperRegistry.countForCategory(WallpaperCategory.JIRAIYA))
        assertEquals(4, WallpaperRegistry.countForCategory(WallpaperCategory.KAKASHI))

        val minatoSky = WallpaperRegistry.filter(WallpaperCategory.MINATO, "monument")
        assertEquals(listOf("minato_bg_sky"), minatoSky.map { it.id })

        val empty = WallpaperRegistry.filter(WallpaperCategory.ITACHI, "kamui")
        assertTrue(empty.isEmpty())
    }
}
