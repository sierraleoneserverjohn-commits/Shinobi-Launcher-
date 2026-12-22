# Preview Sync Architecture — Shinobi Launcher

Google AI Studio Preview serves the **React + Vite web preview** (`index.html` → `/src/main.tsx` → `/src/App.tsx`), while GitHub Actions builds the **native Android APK** from `/android/app/`.

## Single Source of Truth (Automatic Sync)

Theme packs and anime collections are defined **once** inside the native Android project:

- `android/app/src/main/java/com/shinobi/launcher/theme/ThemePackRegistry.kt`
- `android/app/src/main/java/com/shinobi/launcher/theme/packs/*.kt`
- `android/app/src/main/assets/themes/<themeId>/**`

The web preview automatically syncs from those sources via `scripts/themeSyncCore.ts`:

- **Generated registry**: `src/data/generatedThemes.ts` (re-exported by `src/data/themes.ts`). Never edit manually.
- **Live Vite integration** (`vite.config.ts`):
  - Regenerates `src/data/generatedThemes.ts` automatically on every `dev` and `build` start.
  - Serves `android/app/src/main/assets/*` directly at `/android-theme-assets/*` with `Cache-Control: no-store` during dev/preview.
  - Copies `android/app/src/main/assets/themes/` to `dist/android-theme-assets/themes/` during production builds.
  - Watches `theme/` and `assets/themes/` when HMR is enabled.
- **NPM hooks** (`package.json`): `predev`, `prebuild`, `pretest`, and `npm run sync:themes`.
- **Renderer dispatch** (`src/components/ThemeRendererRegistry.tsx`):
  - `sage_mode` → `ShinobiHomeContent.tsx`
  - `kurama_orbit` → `KuramaHomeContent.tsx`
  - `itachi_mangekyo` → `ItachiHomeContent.tsx`
  - `minato_flash` → `MinatoHomeContent.tsx`
  - `sasuke_shadow` → `SasukeHomeContent.tsx`
  - `jiraiya_sage` → `JiraiyaHomeContent.tsx`
  - Any future `layoutVariant` → `DynamicThemeHomeContent.tsx` (automatically renders that pack's real palette, wallpaper, greetings, emblems, and specs).
- **Strict resolution & honest missing-asset handling**:
  - Unknown theme IDs show `ThemeMissingState.tsx` with the exact missing ID rather than silently substituting Naruto Sage Mode.
  - Missing artwork files report explicit diagnostics and render `CharacterArtworkSlot.tsx` instead of another character's image.

## Adding a Future Theme Pack

1. Create `android/app/src/main/java/com/shinobi/launcher/theme/packs/<NewPack>.kt`.
2. Add artwork under `android/app/src/main/assets/themes/<themeId>/`.
3. Register `<NewPack>` in `ThemePackRegistry.kt`.
4. The AI Studio preview automatically discovers it in **Discover**, **Collections**, **Themes**, **Theme Detail**, **Preview**, and the **Active Edition** switcher.

## What Is Simulated in the Browser Preview

Because browsers cannot access Android system APIs:
- **Battery % & Charging**: Driven by the external Preview Controls slider/toggle.
- **Default Home Role (`ROLE_HOME`)**: Simulated toggle in Preview Controls and Settings.
- **Installed Apps & Frozen Apps**: Curated demo entries in `DEMO_INSTALLED_APPS`.
- **Media Playback**: Interactive Play/Pause/Prev/Next states without fabricated song titles.
- **Real APK Builds**: Remain inside `/android/app/`, `/android/installtest/`, and `.github/workflows/android-apk.yml`.
