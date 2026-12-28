package com.shinobi.launcher.core.update

import java.util.Locale

/**
 * Pure models and parsing/validation helpers for Shinobi Launcher's GitHub Releases updater.
 * All parsing and comparison logic is unit-testable on the JVM without Android framework classes.
 */
data class UpdateReleaseInfo(
    val versionCode: Int,
    val versionName: String,
    val tagName: String,
    val releaseNotes: String,
    val apkFileName: String,
    val apkSizeBytes: Long,
    val sha256: String?,
    val downloadUrl: String,
    val publishedAt: String
)

sealed class UpdateStatus {
    data object Idle : UpdateStatus()
    data class NotConfigured(val message: String) : UpdateStatus()
    data object Checking : UpdateStatus()
    data class UpToDate(val currentVersionName: String, val currentVersionCode: Int) : UpdateStatus()
    data class UpdateAvailable(val release: UpdateReleaseInfo) : UpdateStatus()
    data class Downloading(
        val release: UpdateReleaseInfo,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : UpdateStatus() {
        val progressFraction: Float
            get() = if (totalBytes > 0L) (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
        val progressPercent: Int
            get() = (progressFraction * 100f).toInt().coerceIn(0, 100)
    }
    data class Verifying(val release: UpdateReleaseInfo) : UpdateStatus()
    data class ReadyToInstall(
        val release: UpdateReleaseInfo,
        val apkPath: String,
        val signatureVerified: Boolean,
        val warningMessage: String? = null
    ) : UpdateStatus()
    data class PermissionRequired(
        val release: UpdateReleaseInfo,
        val apkPath: String,
        val message: String
    ) : UpdateStatus()
    data class Error(
        val title: String,
        val message: String,
        val canRetry: Boolean = true
    ) : UpdateStatus()
}

data class UpdateUiState(
    val status: UpdateStatus = UpdateStatus.Idle,
    val lastCheckedEpochMs: Long? = null,
    val configuredRepo: String = ""
)

object UpdateParsers {

    private val REPO_REGEX = Regex("^[A-Za-z0-9._-]+/[A-Za-z0-9._-]+$")
    private val SHA256_REGEX = Regex("\\b([0-9a-fA-F]{64})\\b")
    private val ALLOWED_HOSTS = setOf(
        "api.github.com",
        "github.com",
        "objects.githubusercontent.com",
        "release-assets.githubusercontent.com",
        "raw.githubusercontent.com"
    )

    fun isValidRepo(repo: String?): Boolean {
        if (repo.isNullOrBlank()) return false
        return REPO_REGEX.matches(repo.trim())
    }

    /** Only permits HTTPS URLs hosted on GitHub release domains. */
    fun isAllowedUpdateUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val trimmed = url.trim()
        if (!trimmed.startsWith("https://", ignoreCase = true)) return false
        val withoutScheme = trimmed.substringAfter("://")
        val hostPort = withoutScheme.substringBefore('/').substringBefore('?').substringBefore('#')
        val host = hostPort.substringBefore(':').lowercase(Locale.ROOT)
        return host in ALLOWED_HOSTS
    }

    /**
     * Compares an available release against the currently installed build.
     * Prefers [remoteVersionCode] when positive; otherwise falls back to semantic version comparison.
     */
    fun isNewerRelease(
        installedVersionCode: Int,
        installedVersionName: String,
        remoteVersionCode: Int,
        remoteVersionName: String
    ): Boolean {
        if (remoteVersionCode > 0 && installedVersionCode > 0) {
            if (remoteVersionCode != installedVersionCode) {
                return remoteVersionCode > installedVersionCode
            }
        }
        return compareVersionNames(remoteVersionName, installedVersionName) > 0
    }

    /**
     * Returns positive if [a] > [b], negative if [a] < [b], zero if equal.
     * Strips leading 'v' and pre-release suffixes (e.g. "-debug", "-sage-v1").
     */
    fun compareVersionNames(a: String, b: String): Int {
        val partsA = parseVersionParts(a)
        val partsB = parseVersionParts(b)
        val maxLen = maxOf(partsA.size, partsB.size)
        for (i in 0 until maxLen) {
            val va = partsA.getOrElse(i) { 0 }
            val vb = partsB.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }

    private fun parseVersionParts(raw: String): List<Int> {
        val cleaned = raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('-')
            .substringBefore('+')
        if (cleaned.isEmpty()) return listOf(0)
        return cleaned.split('.').map { token ->
            token.takeWhile { it.isDigit() }.toIntOrNull() ?: 0
        }
    }

    /** Extracts a lowercase 64-char hex SHA-256 checksum from a `.sha256` file or raw string. */
    fun parseSha256(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        return SHA256_REGEX.find(raw)?.groupValues?.getOrNull(1)?.lowercase(Locale.ROOT)
    }

    /** Formats bytes into a concise human-readable string (e.g. "28.4 MB"). */
    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        val kb = 1024.0
        val mb = kb * 1024.0
        val gb = mb * 1024.0
        return when {
            bytes >= gb -> String.format(Locale.US, "%.2f GB", bytes / gb)
            bytes >= mb -> String.format(Locale.US, "%.1f MB", bytes / mb)
            bytes >= kb -> String.format(Locale.US, "%.0f KB", bytes / kb)
            else -> "$bytes B"
        }
    }

    /**
     * Parses `update-manifest.json` generated by the release workflow without org.json
     * dependency so it can be unit-tested cleanly on any JVM.
     */
    fun parseUpdateManifestFields(jsonText: String): UpdateReleaseInfo? {
        val versionCode = extractJsonLong(jsonText, "versionCode")?.toInt() ?: return null
        val versionName = extractJsonString(jsonText, "versionName")?.takeIf { it.isNotBlank() } ?: return null
        val downloadUrl = extractJsonString(jsonText, "downloadUrl")?.takeIf { isAllowedUpdateUrl(it) } ?: return null
        val sha256 = parseSha256(extractJsonString(jsonText, "sha256"))
        val apkSizeBytes = extractJsonLong(jsonText, "apkSizeBytes") ?: 0L
        val apkFileName = extractJsonString(jsonText, "apkFileName") ?: "app-release.apk"
        val releaseNotes = extractJsonString(jsonText, "releaseNotes").orEmpty()
        val tagName = extractJsonString(jsonText, "tagName") ?: "v$versionName"
        val publishedAt = extractJsonString(jsonText, "publishedAt").orEmpty()

        return UpdateReleaseInfo(
            versionCode = versionCode,
            versionName = versionName,
            tagName = tagName,
            releaseNotes = releaseNotes,
            apkFileName = apkFileName,
            apkSizeBytes = apkSizeBytes,
            sha256 = sha256,
            downloadUrl = downloadUrl,
            publishedAt = publishedAt
        )
    }

    private fun extractJsonString(json: String, key: String): String? {
        val pattern = Regex("\"${Regex.escape(key)}\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"")
        val raw = pattern.find(json)?.groupValues?.getOrNull(1) ?: return null
        return raw
            .replace("\\\"", "\"")
            .replace("\\n", "\n")
            .replace("\\r", "")
            .replace("\\t", "\t")
            .replace("\\\\", "\\")
    }

    private fun extractJsonLong(json: String, key: String): Long? {
        val pattern = Regex("\"${Regex.escape(key)}\"\\s*:\\s*([0-9]+)")
        return pattern.find(json)?.groupValues?.getOrNull(1)?.toLongOrNull()
    }
}
