package com.shinobi.launcher.core.update

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.StatFs
import com.shinobi.launcher.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.Locale

/**
 * Checks GitHub Releases for production-signed Shinobi Launcher APKs, streams downloads
 * with live progress, and enforces SHA-256 integrity + package/signature verification.
 *
 * Safeguards:
 * - Strictly refuses non-HTTPS or non-GitHub hosts (including on HTTP redirects).
 * - Writes exclusively to `cacheDir/updates/shinobi-update.apk` (fixed filename; zero path traversal).
 * - Refuses to mark an APK ready if SHA-256 checksum is missing or mismatches.
 * - Detects debug-vs-production signing certificate mismatches before launching the installer.
 * - Never deletes user preferences or Jetpack DataStore files.
 */
object UpdateManager {

    private const val CONNECT_TIMEOUT_MS = 12_000
    private const val READ_TIMEOUT_MS = 25_000
    private const val MAX_REDIRECTS = 5
    private const val MIN_FREE_SPACE_BUFFER_BYTES = 16L * 1024L * 1024L // 16 MB safety margin
    private const val UPDATE_CACHE_DIR = "updates"
    private const val UPDATE_APK_FILENAME = "shinobi-update.apk"

    fun getUpdateDirectory(context: Context): File {
        return File(context.cacheDir, UPDATE_CACHE_DIR).apply { mkdirs() }
    }

    fun getDownloadedApkFile(context: Context): File {
        return File(getUpdateDirectory(context), UPDATE_APK_FILENAME)
    }

    fun cleanupDownloadedApk(context: Context) {
        runCatching {
            val file = getDownloadedApkFile(context)
            if (file.exists()) file.delete()
        }
    }

    fun isNetworkConnected(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    fun isOnWifiOrUnmetered(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }

    suspend fun checkForUpdates(
        context: Context,
        repoOverride: String? = null
    ): UpdateStatus = withContext(Dispatchers.IO) {
        val repo = (repoOverride ?: BuildConfig.UPDATE_REPO).trim()
        if (!UpdateParsers.isValidRepo(repo)) {
            return@withContext UpdateStatus.NotConfigured(
                "No update repository is configured in this build yet. Once GitHub Releases is enabled via CI (UPDATE_REPO), Shinobi Launcher will check for signed updates here."
            )
        }
        if (!isNetworkConnected(context)) {
            return@withContext UpdateStatus.Error(
                title = "No internet connection",
                message = "Reconnect to Wi-Fi or mobile data and try checking for updates again."
            )
        }

        val apiUrl = "https://api.github.com/repos/$repo/releases/latest"
        return@withContext try {
            val responseText = fetchHttpsText(apiUrl)
            val releaseObj = JSONObject(responseText)
            val releaseInfo = parseGitHubRelease(releaseObj)
                ?: return@withContext UpdateStatus.Error(
                    title = "No installable release found",
                    message = "The latest GitHub Release does not contain a production-signed APK asset.",
                    canRetry = true
                )

            val isNewer = UpdateParsers.isNewerRelease(
                installedVersionCode = BuildConfig.VERSION_CODE,
                installedVersionName = BuildConfig.VERSION_NAME,
                remoteVersionCode = releaseInfo.versionCode,
                remoteVersionName = releaseInfo.versionName
            )
            if (isNewer) {
                UpdateStatus.UpdateAvailable(releaseInfo)
            } else {
                UpdateStatus.UpToDate(
                    currentVersionName = BuildConfig.VERSION_NAME,
                    currentVersionCode = BuildConfig.VERSION_CODE
                )
            }
        } catch (e: HttpStatusException) {
            when (e.code) {
                404 -> UpdateStatus.UpToDate(
                    currentVersionName = BuildConfig.VERSION_NAME,
                    currentVersionCode = BuildConfig.VERSION_CODE
                )
                403, 429 -> UpdateStatus.Error(
                    title = "Update check rate-limited",
                    message = "GitHub temporarily limited requests. Wait a minute and try again."
                )
                else -> UpdateStatus.Error(
                    title = "Update server unavailable",
                    message = "GitHub returned HTTP ${e.code}. Please try again shortly."
                )
            }
        } catch (e: IOException) {
            UpdateStatus.Error(
                title = "Connection interrupted",
                message = "Could not reach GitHub Releases (${e.localizedMessage ?: "network error"})."
            )
        } catch (e: Exception) {
            UpdateStatus.Error(
                title = "Could not check updates",
                message = "Unexpected response from update feed (${e.localizedMessage ?: "parse error"})."
            )
        }
    }

    suspend fun downloadAndVerifyUpdate(
        context: Context,
        release: UpdateReleaseInfo,
        wifiOnly: Boolean,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
        onVerifying: () -> Unit
    ): UpdateStatus = withContext(Dispatchers.IO) {
        if (!UpdateParsers.isAllowedUpdateUrl(release.downloadUrl)) {
            return@withContext UpdateStatus.Error(
                title = "Blocked download URL",
                message = "Update downloads are restricted to HTTPS GitHub Releases.",
                canRetry = false
            )
        }
        if (release.sha256.isNullOrBlank()) {
            return@withContext UpdateStatus.Error(
                title = "Missing checksum",
                message = "This release does not publish a SHA-256 verification checksum. Download aborted for safety.",
                canRetry = false
            )
        }
        if (!isNetworkConnected(context)) {
            return@withContext UpdateStatus.Error(
                title = "No internet connection",
                message = "Reconnect to download version ${release.versionName}."
            )
        }
        if (wifiOnly && !isOnWifiOrUnmetered(context)) {
            return@withContext UpdateStatus.Error(
                title = "Wi-Fi required",
                message = "Connect to Wi-Fi or turn off \"Download over Wi-Fi only\" in Updates settings to continue."
            )
        }

        val updateDir = getUpdateDirectory(context)
        val requiredBytes = (if (release.apkSizeBytes > 0L) release.apkSizeBytes else 40L * 1024L * 1024L) +
            MIN_FREE_SPACE_BUFFER_BYTES
        val availableBytes = runCatching {
            StatFs(updateDir.absolutePath).availableBytes
        }.getOrDefault(requiredBytes)
        if (availableBytes < requiredBytes) {
            return@withContext UpdateStatus.Error(
                title = "Not enough storage",
                message = "Free at least ${UpdateParsers.formatBytes(requiredBytes)} to download this update."
            )
        }

        val targetFile = getDownloadedApkFile(context)
        val tempFile = File(updateDir, "$UPDATE_APK_FILENAME.part")
        if (tempFile.exists()) tempFile.delete()

        var connection: HttpURLConnection? = null
        try {
            connection = openValidatedConnection(release.downloadUrl)
            val statusCode = connection.responseCode
            if (statusCode !in 200..299) {
                return@withContext UpdateStatus.Error(
                    title = "Download failed",
                    message = "Server returned HTTP $statusCode while downloading the update APK."
                )
            }

            val totalBytes = connection.contentLengthLong.takeIf { it > 0L } ?: release.apkSizeBytes
            var downloaded = 0L
            val buffer = ByteArray(16 * 1024)
            var lastReportMs = 0L

            connection.inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        val now = System.currentTimeMillis()
                        if (now - lastReportMs >= 120L || (totalBytes > 0L && downloaded >= totalBytes)) {
                            lastReportMs = now
                            onProgress(downloaded, totalBytes)
                        }
                    }
                    output.flush()
                }
            }

            onVerifying()

            // Verify SHA-256 checksum before trusting the APK file.
            val actualHash = computeSha256(tempFile)
            val expectedHash = release.sha256.lowercase(Locale.ROOT)
            if (actualHash != expectedHash) {
                tempFile.delete()
                return@withContext UpdateStatus.Error(
                    title = "Checksum verification failed",
                    message = "The downloaded APK did not match its published SHA-256 checksum and was deleted for your safety."
                )
            }

            // Replace old cached APK atomically.
            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }

            // Verify archive package name, version, and signing certificate match this installed app.
            val verifyError = verifyApkArchive(context, targetFile)
            if (verifyError != null) {
                return@withContext verifyError
            }

            if (!UpdateInstaller.canInstallPackages(context)) {
                UpdateStatus.PermissionRequired(
                    release = release,
                    apkPath = targetFile.absolutePath,
                    message = "Android requires permission to install updates from Shinobi Launcher. Your existing launcher data and preferences are kept."
                )
            } else {
                UpdateStatus.ReadyToInstall(
                    release = release,
                    apkPath = targetFile.absolutePath,
                    signatureVerified = true
                )
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            tempFile.delete()
            throw e
        } catch (e: IOException) {
            tempFile.delete()
            UpdateStatus.Error(
                title = "Download interrupted",
                message = "Could not finish downloading the update (${e.localizedMessage ?: "network error"})."
            )
        } catch (e: Exception) {
            tempFile.delete()
            UpdateStatus.Error(
                title = "Update verification failed",
                message = e.localizedMessage ?: "Unexpected error verifying the downloaded APK."
            )
        } finally {
            connection?.disconnect()
        }
    }

    private fun verifyApkArchive(context: Context, apkFile: File): UpdateStatus.Error? {
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            @Suppress("DEPRECATION")
            PackageManager.GET_SIGNATURES
        }

        val archiveInfo: PackageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.PackageInfoFlags.of(flags.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageArchiveInfo(apkFile.absolutePath, flags)
        } ?: run {
            apkFile.delete()
            return UpdateStatus.Error(
                title = "Invalid APK file",
                message = "The downloaded file could not be read as a valid Android package and was deleted."
            )
        }

        if (archiveInfo.packageName != context.packageName) {
            apkFile.delete()
            return UpdateStatus.Error(
                title = "Package mismatch",
                message = "Expected ${context.packageName} but downloaded APK is for ${archiveInfo.packageName}. Update blocked.",
                canRetry = false
            )
        }

        val installedInfo: PackageInfo = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(flags.toLong()))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, flags)
            }
        }.getOrNull() ?: return null

        val installedCerts = extractCertDigests(installedInfo)
        val archiveCerts = extractCertDigests(archiveInfo)
        if (installedCerts.isNotEmpty() && archiveCerts.isNotEmpty() && installedCerts != archiveCerts) {
            apkFile.delete()
            return UpdateStatus.Error(
                title = "Signature mismatch",
                message = "The downloaded update was signed with a different key than this installed build (for example, debug vs production). Android cannot install it as an in-place upgrade.",
                canRetry = false
            )
        }
        return null
    }

    private fun extractCertDigests(info: PackageInfo): Set<String> {
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.signingInfo?.apkContentsSigners
        } else {
            @Suppress("DEPRECATION")
            info.signatures
        } ?: return emptySet()

        val md = MessageDigest.getInstance("SHA-256")
        return signatures.mapNotNull { sig ->
            runCatching {
                md.reset()
                md.digest(sig.toByteArray()).joinToString("") { "%02x".format(it) }
            }.getOrNull()
        }.toSet()
    }

    private fun parseGitHubRelease(releaseObj: JSONObject): UpdateReleaseInfo? {
        val tagName = releaseObj.optString("tag_name").orEmpty()
        val body = releaseObj.optString("body").orEmpty()
        val publishedAt = releaseObj.optString("published_at").orEmpty()
        val assets = releaseObj.optJSONArray("assets") ?: JSONArray()

        var manifestUrl: String? = null
        var apkUrl: String? = null
        var apkName = "app-release.apk"
        var apkSize = 0L
        var shaUrl: String? = null

        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name").orEmpty()
            val url = asset.optString("browser_download_url").orEmpty()
            if (!UpdateParsers.isAllowedUpdateUrl(url)) continue
            when {
                name.equals("update-manifest.json", ignoreCase = true) -> manifestUrl = url
                name.endsWith(".apk", ignoreCase = true) &&
                    !name.contains("TEST-ONLY", ignoreCase = true) &&
                    !name.contains("unsigned", ignoreCase = true) &&
                    !name.contains("debug", ignoreCase = true) &&
                    !name.contains("installtest", ignoreCase = true) -> {
                    apkUrl = url
                    apkName = name
                    apkSize = asset.optLong("size", 0L)
                }
                name.endsWith(".apk.sha256", ignoreCase = true) &&
                    !name.contains("TEST-ONLY", ignoreCase = true) &&
                    !name.contains("debug", ignoreCase = true) -> {
                    shaUrl = url
                }
            }
        }

        // Prefer the structured update-manifest.json generated by CI.
        if (manifestUrl != null) {
            val parsed = runCatching {
                val manifestText = fetchHttpsText(manifestUrl)
                UpdateParsers.parseUpdateManifestFields(manifestText)
            }.getOrNull()
            if (parsed != null) {
                return parsed.copy(
                    tagName = parsed.tagName.ifBlank { tagName },
                    releaseNotes = parsed.releaseNotes.ifBlank { body },
                    publishedAt = parsed.publishedAt.ifBlank { publishedAt }
                )
            }
        }

        val resolvedApkUrl = apkUrl ?: return null
        val sha256 = shaUrl?.let { url ->
            runCatching { UpdateParsers.parseSha256(fetchHttpsText(url)) }.getOrNull()
        }
        val versionName = tagName.removePrefix("v").removePrefix("V").ifBlank { "0.0.0" }

        return UpdateReleaseInfo(
            versionCode = 0,
            versionName = versionName,
            tagName = tagName,
            releaseNotes = body,
            apkFileName = apkName,
            apkSizeBytes = apkSize,
            sha256 = sha256,
            downloadUrl = resolvedApkUrl,
            publishedAt = publishedAt
        )
    }

    private fun fetchHttpsText(urlString: String): String {
        val conn = openValidatedConnection(urlString)
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw HttpStatusException(code)
            }
            return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun openValidatedConnection(startUrl: String): HttpURLConnection {
        var currentUrl = startUrl
        for (attempt in 0..MAX_REDIRECTS) {
            if (!UpdateParsers.isAllowedUpdateUrl(currentUrl)) {
                throw IOException("Disallowed redirect host or scheme")
            }
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                requestMethod = "GET"
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "ShinobiLauncher/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            if (code in 301..308 && code != 304) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) throw IOException("Empty redirect location")
                currentUrl = URL(URL(currentUrl), location).toString()
                continue
            }
            return conn
        }
        throw IOException("Too many redirects while contacting update server")
    }

    private fun computeSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(16 * 1024)
        FileInputStream(file).use { input ->
            while (true) {
                val read = input.read(buffer)
                if (read == -1) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private class HttpStatusException(val code: Int) : IOException("HTTP $code")
}
