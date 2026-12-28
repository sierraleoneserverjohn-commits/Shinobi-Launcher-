package com.shinobi.launcher

import com.shinobi.launcher.core.update.UpdateParsers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateManagerTest {

    @Test
    fun validatesGitHubRepoFormat() {
        assertTrue(UpdateParsers.isValidRepo("owner/shinobi-launcher"))
        assertTrue(UpdateParsers.isValidRepo("Org_1/repo.android"))
        assertFalse(UpdateParsers.isValidRepo(""))
        assertFalse(UpdateParsers.isValidRepo(null))
        assertFalse(UpdateParsers.isValidRepo("only-one-segment"))
        assertFalse(UpdateParsers.isValidRepo("https://github.com/owner/repo"))
        assertFalse(UpdateParsers.isValidRepo("owner/repo/extra"))
    }

    @Test
    fun enforcesHttpsAndGitHubDomainAllowlist() {
        assertTrue(UpdateParsers.isAllowedUpdateUrl("https://api.github.com/repos/a/b/releases/latest"))
        assertTrue(UpdateParsers.isAllowedUpdateUrl("https://github.com/a/b/releases/download/v2.1.0/app.apk"))
        assertTrue(UpdateParsers.isAllowedUpdateUrl("https://objects.githubusercontent.com/some/path"))
        assertTrue(UpdateParsers.isAllowedUpdateUrl("https://release-assets.githubusercontent.com/some/path"))
        assertTrue(UpdateParsers.isAllowedUpdateUrl("https://raw.githubusercontent.com/a/b/main/file"))

        assertFalse(UpdateParsers.isAllowedUpdateUrl("http://github.com/a/b/releases/download/v2.1.0/app.apk"))
        assertFalse(UpdateParsers.isAllowedUpdateUrl("https://evil.example.com/app.apk"))
        assertFalse(UpdateParsers.isAllowedUpdateUrl("https://github.com.evil.example/app.apk"))
        assertFalse(UpdateParsers.isAllowedUpdateUrl("file:///data/local/tmp/app.apk"))
        assertFalse(UpdateParsers.isAllowedUpdateUrl(""))
        assertFalse(UpdateParsers.isAllowedUpdateUrl(null))
    }

    @Test
    fun comparesVersionCodesAndSemanticNamesAccurately() {
        assertTrue(UpdateParsers.isNewerRelease(2, "2.0.0", 3, "2.0.1"))
        assertTrue(UpdateParsers.isNewerRelease(2, "2.0.0", 3, "2.0.0"))
        assertFalse(UpdateParsers.isNewerRelease(2, "2.0.0", 2, "2.0.0"))
        assertFalse(UpdateParsers.isNewerRelease(3, "2.1.0", 2, "2.0.0"))

        assertTrue(UpdateParsers.isNewerRelease(0, "2.0.0", 0, "v2.1.0"))
        assertTrue(UpdateParsers.isNewerRelease(0, "2.0.0", 0, "2.0.1"))
        assertFalse(UpdateParsers.isNewerRelease(0, "2.1.0", 0, "2.0.9"))
        assertEquals(0, UpdateParsers.compareVersionNames("v2.0.0-sage", "2.0.0"))
    }

    @Test
    fun extractsSha256AndFormatsBytes() {
        val hex = "a".repeat(64)
        assertEquals(hex, UpdateParsers.parseSha256("${hex.uppercase()}  shinobi-release.apk"))
        assertNull(UpdateParsers.parseSha256("not-a-valid-checksum"))
        assertNull(UpdateParsers.parseSha256(""))

        assertEquals("0 B", UpdateParsers.formatBytes(0))
        assertEquals("512 B", UpdateParsers.formatBytes(512))
        assertEquals("2 KB", UpdateParsers.formatBytes(2048))
        assertEquals("1.5 MB", UpdateParsers.formatBytes(1_572_864))
    }

    @Test
    fun parsesValidManifestAndRejectsUntrustedDownloadUrl() {
        val sha = "0123456789abcdef".repeat(4)
        val validJson = """
            {
              "versionCode": 3,
              "versionName": "2.1.0",
              "tagName": "v2.1.0",
              "apkFileName": "shinobi-2.1.0.apk",
              "apkSizeBytes": 29360128,
              "sha256": "$sha",
              "downloadUrl": "https://github.com/owner/repo/releases/download/v2.1.0/shinobi-2.1.0.apk",
              "releaseNotes": "Line 1\nLine 2",
              "publishedAt": "2026-12-28T00:00:00Z"
            }
        """.trimIndent()

        val parsed = UpdateParsers.parseUpdateManifestFields(validJson)
        assertNotNull(parsed)
        assertEquals(3, parsed?.versionCode)
        assertEquals("2.1.0", parsed?.versionName)
        assertEquals(sha, parsed?.sha256)
        assertEquals("Line 1\nLine 2", parsed?.releaseNotes)

        val untrustedJson = validJson.replace(
            "https://github.com/owner/repo/releases/download/v2.1.0/shinobi-2.1.0.apk",
            "https://untrusted.example.com/shinobi.apk"
        )
        assertNull(UpdateParsers.parseUpdateManifestFields(untrustedJson))
    }
}
