# Build, Install & Test Guide — Shinobi Launcher V1 (Android)

## Why No APK Was Compiled in the Cloud Workspace
The AI Studio container runs Node.js/Vite only — it does **not** include a JDK, Gradle runtime, Kotlin compiler, or Android SDK. Therefore, no Gradle build or installable APK was executed there, and no device test results are claimed.

## Prerequisites on Your Computer
1. **Android Studio Ladybug (2024.2+) or newer** (bundles JDK 17 and Gradle)
2. **Android SDK Platform 35** (`compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`)
3. **Optional**: A USB data cable and a physical Android phone such as a **TECNO Spark 20** (Android 13 / HiOS 13) with **Developer Options → USB Debugging** enabled.

## Step 1: Add Your Licensed Naruto Sage Mode Artwork (Optional Before First Build)
See `ASSET_MANIFEST.md` for the exact dimensions and paths inside `app/src/main/assets/themes/naruto_sage_mode/`.
The project builds and runs even before you supply artwork — missing slots honestly display labeled placeholder frames.

## Step 2: Open and Build in Android Studio
1. Unzip the downloaded `android/` folder.
2. Open **Android Studio → Open** and select the `android/` folder (the directory containing `settings.gradle.kts`).
3. Let Android Studio sync Gradle (it downloads Gradle 8.9 and AndroidX Compose dependencies automatically).
4. Once sync completes, click **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. Output APK location:
   ```
   android/app/build/outputs/apk/debug/app-debug.apk
   ```

### Command-Line Alternative (if Gradle & Android SDK are installed)
```bash
cd android
gradle wrapper --gradle-version 8.9   # first time only (generates gradlew / jar)
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Step 3: Install & Select as Default Home on TECNO Spark 20 (Android 13 / HiOS 13)
1. Copy `app-debug.apk` to your phone (or install directly via Android Studio **Run ▶**).
2. Tap the APK to install (allow **Install unknown apps** for your file manager if prompted).
3. Open **Shinobi Launcher** from your app list:
   - Screen 1: Onboarding introduction
   - Screen 2: **Naruto — Sage Mode Edition** card → tap **Preview** or **Apply Theme**
   - Screen 3: Tap **Set as Default Launcher** (invokes Android `RoleManager.ROLE_HOME`).
4. If HiOS suppresses the quick role sheet, tap **Open System Home Settings**, then choose **Settings → Apps → Default apps → Home app → Shinobi Launcher**.
5. Press the **Home** button (or swipe up from the bottom gesture bar) to confirm Shinobi Launcher opens as your default home screen.

## How to Verify All 13 Checklist Items on Device
1. Gradle sync & `assembleDebug` succeed with zero errors.
2. First launch opens Screen 1 onboarding (not Home directly).
3. Theme Gallery shows Naruto — Sage Mode Edition (no fake extra themes).
4. Apply Theme, force-close Shinobi Launcher, reopen → stays on Home with Sage Mode active.
5. `Set as Default Launcher` opens Android's native `ROLE_HOME` prompt.
6. Pressing Home returns to Shinobi Launcher.
7. Date, battery percentage, clock, greeting, shortcut tiles, and dock render without clipping or overlapping system bars.
8. Swipe up or tap **Apps** → real installed apps and real app icons appear.
9. Tap Phone, Messages, Camera, Gallery, Music, Browser, Settings → launches your device's real apps.
10. Type in the App Drawer search bar → filters installed apps live.
11. Open Settings → change Clock Style, 24h toggle, Widget toggles, Icon Size, Drawer columns, Animation intensity, Battery Saver → changes reflect immediately.
12. Add licensed `sage_wallpaper_home.jpg` → rebuild/reinstall → wallpaper fills the home screen cleanly.
13. Reboot the phone → Shinobi Launcher remains the default home screen and keeps your saved DataStore settings.

## Adding Future Shinobi Theme Packs (No Engine Rewrite)
1. Create a new file under `app/src/main/java/com/shinobi/launcher/theme/packs/`, implementing `ShinobiThemePack`.
2. Add its artwork under `app/src/main/assets/themes/<your_pack_id>/`.
3. Append the new pack object to `ThemePackRegistry.availablePacks`.
4. The Theme Gallery, Settings, Home Screen, Clock, Glass Surfaces, Particles, and App Drawer automatically consume it.
