# Shinobi Launcher — Native Android (Version 1: Naruto Sage Mode)

A native Android home launcher built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Jetpack DataStore**, and **Gradle**.

## What Is Included in Version 1
- **Onboarding Flow**: Cinematic entrance (`OnboardingScreen1`), Theme Gallery showing only Naruto — Sage Mode Edition (`ThemeGalleryScreen`), Full-screen interactive Theme Preview (`ThemePreviewScreen`), and `RoleManager.ROLE_HOME` default-home prompt (`DefaultHomePromptScreen`).
- **Naruto Sage Mode Home Screen**: Wallpaper layer (custom user photo picker, bundled licensed asset, or honest obsidian/vermilion/sage placeholder), live date, honest weather slot, real battery percentage, 3 clock styles, greeting, lightweight **Media Controls Widget** (`SageMusicWidget` via `AudioManager`), character-integrated shortcut tiles with distinct vector emblems, and bottom dock.
- **Native App Drawer**: Real installed launchable apps via `PackageManager` (`QUERY_ALL_PACKAGES`), real app icons with bounded LRU cache, live search, configurable 3–5 columns, labels toggle, system-app filter, and 3 appearance modes (`Dark Glass`, `Translucent Sage`, `Solid Obsidian`).
- **Modular Theme Engine**: Add future Shinobi Theme Packs by implementing `ShinobiThemePack` and adding them to `ThemePackRegistry` without rewriting launcher screens.
- **GitHub Actions Ready**: `.github/workflows/build-android.yml` builds `app/build/outputs/apk/debug/app-debug.apk` automatically on push or manual dispatch.

## Quick Start: Build APK with GitHub Actions
1. Unzip the exported project archive.
2. Upload its contents (including `.github/workflows/build-android.yml`, `settings.gradle.kts`, and `app/`) to a new GitHub repository.
3. Open the **Actions** tab on GitHub and run **Build Shinobi Launcher Debug APK**.
4. When the workflow finishes, download the **`shinobi-launcher-debug-apk`** artifact and extract `app-debug.apk`.
5. Install `app-debug.apk` on your TECNO Spark 20 (or any Android 8.0–15 device) and select **Shinobi Launcher** under **Settings → Apps → Default apps → Home app**.

## Licensed Artwork
No copyrighted Naruto artwork or generic AI anime faces are bundled. See `ASSET_MANIFEST.md` for exact filenames, paths, and dimensions under `app/src/main/assets/themes/naruto_sage_mode/`.
