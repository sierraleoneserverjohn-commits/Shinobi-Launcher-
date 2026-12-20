# Preview Sync Architecture — Shinobi Launcher

Google AI Studio Preview serves the **React + Vite web preview** (`index.html` → `/src/main.tsx` → `/src/App.tsx`), while GitHub Actions builds the **native Android APK** from `/android/app/`.

To prevent the preview from falling behind native Android updates, every change to a native Kotlin screen or token below should be mirrored in its paired `/src/` file.

## 1:1 Native ↔ Preview Mapping

| Native Android Kotlin (`/android/app/src/main/java/com/shinobi/launcher/...`) | AI Studio Web Preview (`/src/...`) |
| --- | --- |
| `theme/ShinobiDesignTokens.kt`, `theme/NarutoSageModePack.kt`, `theme/ThemePackRegistry.kt` | `src/data/themes.ts` (`SHINOBI_TOKENS`, `ACTIVE_THEME_PACKS`, `ANIME_COLLECTIONS`) |
| `core/model/LauncherModels.kt`, `data/AppRepository.kt` | `src/data/themes.ts` (`LauncherSettings`, `DEFAULT_HOME_PAGES`, `DEFAULT_CARD_SLOTS`, `DEMO_INSTALLED_APPS`) |
| `ui/home/ShinobiHomeContent.kt` | `src/components/ShinobiHomeContent.tsx` (shared across Home, Preview, and ThemeDetail miniature tile) |
| `ui/home/ChakraReserveWidget.kt` | `ChakraReserveWidget` inside `src/components/ShinobiHomeContent.tsx` |
| `ui/home/SageClockWidget.kt` | `SageClockWidget` inside `src/components/ShinobiHomeContent.tsx` |
| `ui/home/HomeShortcutCard.kt` | `PermanentShortcutCard` inside `src/components/ShinobiHomeContent.tsx` |
| `ui/home/SageMusicWidget.kt` | `SageMusicWidget` section inside `src/components/ShinobiHomeContent.tsx` |
| `ui/home/SageDockBar.kt` | Dock section inside `src/components/ShinobiHomeContent.tsx` |
| `ui/home/SageModeAppIcon.kt` | `src/components/SageModeAppIcon.tsx` |
| `ui/hub/ShinobiComponents.kt` (4-tab nav) | `src/components/BottomNav.tsx` |
| `ui/hub/DiscoverScreen.kt` | `src/screens/DiscoverScreen.tsx` |
| `ui/hub/ThemesScreen.kt` | `src/screens/ThemesScreen.tsx` |
| `ui/hub/SavedScreen.kt` | `src/screens/SavedScreen.tsx` |
| `ui/hub/ThemeDetailScreen.kt` | `src/screens/ThemeDetailScreen.tsx` (embeds miniature `ShinobiHomeContent`) |
| `ui/settings/SettingsScreen.kt` (8 sections) | `src/screens/SettingsScreen.tsx` |
| `ui/hub/SplashScreen.kt` | `src/components/SplashScreen.tsx` |

## What Is Simulated in the Browser Preview

Because browsers cannot access Android system APIs:
- **Battery % & Charging**: Driven by the external Preview Controls slider/toggle (renders live Chakra Reserve sheen & border pulse).
- **Default Home Role (`ROLE_HOME`)**: Simulated toggle in Preview Controls and Settings.
- **Installed Apps & Frozen Apps**: Curated demo entries in `DEMO_INSTALLED_APPS`, including `"Shinobi Hub"` and a frozen `"Vault (Frozen)"` entry.
- **Media Playback**: Interactive Play/Pause/Prev/Next states and active pulse without fabricated song titles.
- **Real APK Builds**: Remain completely untouched inside `/android/app/`, `/android/installtest/`, and `.github/workflows/android-apk.yml`.
