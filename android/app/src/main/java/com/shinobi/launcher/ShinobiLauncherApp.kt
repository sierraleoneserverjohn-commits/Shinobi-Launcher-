package com.shinobi.launcher

import android.app.Application
import com.shinobi.launcher.core.data.AppRepository
import com.shinobi.launcher.core.data.DeviceStatusProvider
import com.shinobi.launcher.core.data.LauncherPreferences
import com.shinobi.launcher.core.data.ShortcutResolver

class ShinobiLauncherApp : Application() {

    lateinit var preferences: LauncherPreferences
        private set

    lateinit var appRepository: AppRepository
        private set

    lateinit var shortcutResolver: ShortcutResolver
        private set

    lateinit var deviceStatusProvider: DeviceStatusProvider
        private set

    override fun onCreate() {
        super.onCreate()
        preferences = LauncherPreferences(this)
        appRepository = AppRepository(this)
        shortcutResolver = ShortcutResolver(this)
        deviceStatusProvider = DeviceStatusProvider(this)
    }
}
