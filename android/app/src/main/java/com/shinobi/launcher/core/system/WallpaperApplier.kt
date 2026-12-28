package com.shinobi.launcher.core.system

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import com.shinobi.launcher.core.data.AssetPresenceChecker
import com.shinobi.launcher.core.model.WallpaperApplyResult
import com.shinobi.launcher.core.model.WallpaperItem
import com.shinobi.launcher.core.model.WallpaperTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Applies verified static wallpaper assets via Android's [WallpaperManager].
 *
 * Guarantees:
 * - Decodes directly from the selected wallpaper's verified asset path inside `assets/`.
 * - Supports Home Screen, Lock Screen, and Both (using [WallpaperManager.FLAG_SYSTEM] and
 *   [WallpaperManager.FLAG_LOCK] on Android 7.0+ / API 24+; `minSdk = 26`).
 * - Never reports success until [WallpaperManager.setBitmap] returns without throwing.
 * - Preserves the user's existing wallpaper if decoding, permission checks, or system APIs fail.
 */
object WallpaperApplier {

    private const val MAX_DECODE_DIMENSION_PX = 2400

    suspend fun applyWallpaper(
        context: Context,
        wallpaper: WallpaperItem,
        target: WallpaperTarget
    ): WallpaperApplyResult = withContext(Dispatchers.IO) {
        if (!wallpaper.supportedTargets.contains(target)) {
            return@withContext WallpaperApplyResult.Failure(
                wallpaperId = wallpaper.id,
                target = target,
                message = "${target.label} is not supported for this wallpaper."
            )
        }

        val resolvedPath = AssetPresenceChecker.resolveAssetOrWebp(context, wallpaper.assetPath)
            ?: return@withContext WallpaperApplyResult.Failure(
                wallpaperId = wallpaper.id,
                target = target,
                message = "Artwork file not found: ${wallpaper.assetPath}. Existing wallpaper preserved."
            )

        val wallpaperManager = WallpaperManager.getInstance(context)
        if (!wallpaperManager.isWallpaperSupported) {
            return@withContext WallpaperApplyResult.Failure(
                wallpaperId = wallpaper.id,
                target = target,
                message = "This device does not support changing the system wallpaper."
            )
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && !wallpaperManager.isSetWallpaperAllowed) {
            return@withContext WallpaperApplyResult.Failure(
                wallpaperId = wallpaper.id,
                target = target,
                message = "Changing the wallpaper is restricted by your device policy. Existing wallpaper preserved."
            )
        }

        var decodedBitmap: Bitmap? = null
        try {
            decodedBitmap = decodeAssetBitmap(context, resolvedPath)
                ?: return@withContext WallpaperApplyResult.Failure(
                    wallpaperId = wallpaper.id,
                    target = target,
                    message = "Could not decode wallpaper image. Existing wallpaper preserved."
                )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                val flags = when (target) {
                    WallpaperTarget.HOME -> WallpaperManager.FLAG_SYSTEM
                    WallpaperTarget.LOCK -> WallpaperManager.FLAG_LOCK
                    WallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                }
                val resultId = wallpaperManager.setBitmap(decodedBitmap, null, true, flags)
                if (resultId == 0) {
                    return@withContext WallpaperApplyResult.Failure(
                        wallpaperId = wallpaper.id,
                        target = target,
                        message = "Android did not confirm applying the wallpaper. Existing wallpaper preserved."
                    )
                }
            } else {
                if (target == WallpaperTarget.LOCK) {
                    return@withContext WallpaperApplyResult.Failure(
                        wallpaperId = wallpaper.id,
                        target = target,
                        message = "Setting a separate Lock Screen wallpaper requires Android 7.0 or higher."
                    )
                }
                wallpaperManager.setBitmap(decodedBitmap)
            }

            WallpaperApplyResult.Success(
                wallpaperId = wallpaper.id,
                wallpaperTitle = wallpaper.title,
                target = target,
                message = when (target) {
                    WallpaperTarget.HOME -> "Applied \"${wallpaper.title}\" to Home Screen."
                    WallpaperTarget.LOCK -> "Applied \"${wallpaper.title}\" to Lock Screen."
                    WallpaperTarget.BOTH -> "Applied \"${wallpaper.title}\" to Home and Lock screens."
                }
            )
        } catch (e: SecurityException) {
            WallpaperApplyResult.Failure(
                wallpaperId = wallpaper.id,
                target = target,
                message = "Permission denied while setting wallpaper. Existing wallpaper preserved."
            )
        } catch (e: IOException) {
            WallpaperApplyResult.Failure(
                wallpaperId = wallpaper.id,
                target = target,
                message = "Failed to write wallpaper image (${e.localizedMessage ?: "I/O error"}). Existing wallpaper preserved."
            )
        } catch (e: OutOfMemoryError) {
            WallpaperApplyResult.Failure(
                wallpaperId = wallpaper.id,
                target = target,
                message = "Not enough memory to apply this wallpaper right now. Existing wallpaper preserved."
            )
        } catch (e: Exception) {
            WallpaperApplyResult.Failure(
                wallpaperId = wallpaper.id,
                target = target,
                message = "Could not apply wallpaper (${e.localizedMessage ?: "unexpected error"}). Existing wallpaper preserved."
            )
        } finally {
            if (decodedBitmap != null && !decodedBitmap.isRecycled) {
                decodedBitmap.recycle()
            }
        }
    }

    private fun decodeAssetBitmap(context: Context, assetPath: String): Bitmap? {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.assets.open(assetPath).use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val largestSide = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
        if (largestSide <= 0) return null

        var inSampleSize = 1
        while ((largestSide / inSampleSize) > MAX_DECODE_DIMENSION_PX) {
            inSampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
            this.inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return context.assets.open(assetPath).use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
    }
}
