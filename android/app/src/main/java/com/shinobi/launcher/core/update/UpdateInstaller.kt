package com.shinobi.launcher.core.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File

/**
 * Handles Android's explicit user-confirmed APK install flow via [FileProvider] and
 * [Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES].
 *
 * Note: Android does not permit silent self-installation for non-system apps.
 * The system installer always displays its confirmation prompt and preserves
 * existing app data/DataStore when the APK is signed with the same key.
 */
object UpdateInstaller {

    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openInstallPermissionSettings(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        return runCatching {
            val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun launchSystemInstaller(context: Context, apkFile: File): Result<Unit> {
        if (!apkFile.exists() || apkFile.length() <= 0L) {
            return Result.failure(IllegalStateException("Downloaded APK file is missing. Please download it again."))
        }
        val expectedDir = UpdateManager.getUpdateDirectory(context).canonicalFile
        val canonicalFile = apkFile.canonicalFile
        if (!canonicalFile.path.startsWith(expectedDir.path + File.separator)) {
            return Result.failure(SecurityException("Refusing to install APK outside the app's update cache directory."))
        }
        if (!canInstallPackages(context)) {
            openInstallPermissionSettings(context)
            return Result.failure(
                IllegalStateException("Allow \"Install unknown apps\" for Shinobi Launcher, then tap Install Update again.")
            )
        }
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                canonicalFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
        }
    }
}
