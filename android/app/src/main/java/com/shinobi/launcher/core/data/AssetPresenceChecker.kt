package com.shinobi.launcher.core.data

import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.util.concurrent.ConcurrentHashMap

/**
 * Checks whether licensed character artwork files have been placed inside
 * app/src/main/assets/themes/<themeId>/... and loads them safely into memory.
 *
 * Supports JPG, PNG, and WebP offline directly from APK assets with power-of-two
 * downsampling and a bounded 12 MB LRU bitmap cache tuned for TECNO Spark 20.
 * Returns null if no authorized asset exists so the UI never pretends generic art is Naruto.
 */
object AssetPresenceChecker {

    private const val BITMAP_CACHE_MAX_KB = 12 * 1024

    private val existenceCache = ConcurrentHashMap<String, Boolean>()
    private val bitmapCache = object : LruCache<String, ImageBitmap>(BITMAP_CACHE_MAX_KB) {
        override fun sizeOf(key: String, value: ImageBitmap): Int {
            return ((value.width.toLong() * value.height.toLong() * 4L) / 1024L)
                .coerceAtLeast(1L)
                .toInt()
        }
    }

    fun exists(context: Context, assetPath: String): Boolean {
        return existenceCache.getOrPut(assetPath) {
            runCatching {
                context.assets.open(assetPath).use { true }
            }.getOrDefault(false)
        }
    }

    /**
     * Resolves an exact asset path or a matching `.webp` sibling when optimized
     * WebP files are supplied inside `android/app/src/main/assets/themes/`.
     */
    fun resolveAssetOrWebp(context: Context, assetPath: String): String? {
        if (exists(context, assetPath)) return assetPath
        val dotIdx = assetPath.lastIndexOf('.')
        if (dotIdx > 0) {
            val ext = assetPath.substring(dotIdx).lowercase()
            if (ext != ".webp") {
                val webpSibling = assetPath.substring(0, dotIdx) + ".webp"
                if (exists(context, webpSibling)) return webpSibling
            }
        }
        return null
    }

    fun loadBitmapOrNull(
        context: Context,
        assetPath: String,
        maxDimensionPx: Int = 1600
    ): ImageBitmap? {
        val resolvedPath = resolveAssetOrWebp(context, assetPath) ?: return null
        val cacheKey = "$resolvedPath@$maxDimensionPx"
        bitmapCache.get(cacheKey)?.let { return it }

        return runCatching {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.assets.open(resolvedPath).use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }

            var inSampleSize = 1
            val largestSide = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
            if (largestSide > maxDimensionPx) {
                while ((largestSide / inSampleSize) > maxDimensionPx) {
                    inSampleSize *= 2
                }
            }

            val decodeOpts = BitmapFactory.Options().apply {
                this.inSampleSize = inSampleSize
            }
            val decoded = context.assets.open(resolvedPath).use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)?.asImageBitmap()
            }
            if (decoded != null) {
                bitmapCache.put(cacheKey, decoded)
            }
            decoded
        }.getOrNull()
    }

    fun loadBitmapFromUriOrNull(
        context: Context,
        uriString: String,
        maxDimensionPx: Int = 1920
    ): ImageBitmap? {
        val cacheKey = "uri:$uriString@$maxDimensionPx"
        bitmapCache.get(cacheKey)?.let { return it }

        return runCatching {
            val uri = android.net.Uri.parse(uriString)
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            } ?: return null

            var inSampleSize = 1
            val largestSide = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
            if (largestSide > maxDimensionPx) {
                while ((largestSide / inSampleSize) > maxDimensionPx) {
                    inSampleSize *= 2
                }
            }

            val decodeOpts = BitmapFactory.Options().apply {
                this.inSampleSize = inSampleSize
            }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)?.asImageBitmap()
            }
            if (decoded != null) {
                bitmapCache.put(cacheKey, decoded)
            }
            decoded
        }.getOrNull()
    }

    fun validateThemePack(
        context: Context,
        pack: com.shinobi.launcher.theme.ShinobiThemePack
    ): com.shinobi.launcher.core.domain.ThemeAssetValidationReport {
        return com.shinobi.launcher.core.domain.ShinobiDomainLogic.validateThemeAssets(pack) { path ->
            exists(context, path)
        }
    }

    fun clearCache() {
        existenceCache.clear()
        bitmapCache.evictAll()
    }
}
