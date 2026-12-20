package com.shinobi.launcher.core.data

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.util.concurrent.ConcurrentHashMap

/**
 * Checks whether licensed character artwork files have been placed inside
 * app/src/main/assets/themes/<themeId>/... and loads them safely into memory.
 *
 * Returns null if the real asset is absent so the UI can explicitly display
 * an honest placeholder frame instead of pretending generic art is Naruto.
 */
object AssetPresenceChecker {

    private val existenceCache = ConcurrentHashMap<String, Boolean>()

    fun exists(context: Context, assetPath: String): Boolean {
        return existenceCache.getOrPut(assetPath) {
            runCatching {
                context.assets.open(assetPath).use { true }
            }.getOrDefault(false)
        }
    }

    fun loadBitmapOrNull(
        context: Context,
        assetPath: String,
        maxDimensionPx: Int = 1600
    ): ImageBitmap? {
        if (!exists(context, assetPath)) return null
        return runCatching {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.assets.open(assetPath).use { stream ->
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
            context.assets.open(assetPath).use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)?.asImageBitmap()
            }
        }.getOrNull()
    }

    fun loadBitmapFromUriOrNull(
        context: Context,
        uriString: String,
        maxDimensionPx: Int = 1920
    ): ImageBitmap? {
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
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)?.asImageBitmap()
            }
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
    }
}
