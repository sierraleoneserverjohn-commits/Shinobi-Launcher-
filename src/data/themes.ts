/**
 * Centralized Design Tokens, Single-Source Theme Registry, Settings Schema,
 * and Demo Android Data for the Shinobi Launcher Google AI Studio Live Preview.
 *
 * IMPORTANT:
 * `ACTIVE_THEME_PACKS`, `ANIME_COLLECTIONS`, and `DEFAULT_PACK_ID` are
 * AUTO-GENERATED directly from the native Android Kotlin source of truth:
 *   - android/app/src/main/java/com/shinobi/launcher/theme/ThemePackRegistry.kt
 *   - android/app/src/main/java/com/shinobi/launcher/theme/packs/*.kt
 *   - android/app/src/main/assets/themes/**
 *
 * Never add or duplicate theme entries manually in this file.
 */

import {
  GENERATED_ANIME_COLLECTIONS,
  GENERATED_DEFAULT_PACK_ID,
  GENERATED_REGISTRY_META,
  GENERATED_SYNC_DIAGNOSTICS,
  GENERATED_THEME_PACKS,
  GENERATED_WALLPAPERS,
} from './generatedThemes';
import {
  WALLPAPER_CATEGORIES,
  filterWallpapers,
  getCharacterTransformations,
  getPacksInCollection,
  resolvePackGreeting,
  resolvePackQuote,
  resolveThemePackStrict,
  resolveWallpaperStrict,
  type AccentRole,
  type AnimeCollection,
  type EmblemKey,
  type HomeLayoutVariant,
  type ThemeArtworkMap,
  type ThemeAssetStatus,
  type ThemeExpectedFiles,
  type ThemeGreetingWindow,
  type ThemePackItem,
  type ThemePaletteTokens,
  type ThemeResolutionResult,
  type ThemeSyncDiagnostic,
  type WallpaperAspect,
  type WallpaperCategoryId,
  type WallpaperCategoryItem,
  type WallpaperFilterOptions,
  type WallpaperImplementationStatus,
  type WallpaperItem,
  type WallpaperResolutionResult,
  type WallpaperTarget,
  type WallpaperType,
} from './themeTypes';

export type {
  AccentRole,
  AnimeCollection,
  EmblemKey,
  HomeLayoutVariant,
  ThemeArtworkMap,
  ThemeAssetStatus,
  ThemeExpectedFiles,
  ThemeGreetingWindow,
  ThemePackItem,
  ThemePaletteTokens,
  ThemeResolutionResult,
  ThemeSyncDiagnostic,
  WallpaperAspect,
  WallpaperCategoryId,
  WallpaperCategoryItem,
  WallpaperFilterOptions,
  WallpaperImplementationStatus,
  WallpaperItem,
  WallpaperResolutionResult,
  WallpaperTarget,
  WallpaperType,
};

export {
  WALLPAPER_CATEGORIES,
  filterWallpapers,
  getCharacterTransformations,
  getPacksInCollection,
  resolvePackGreeting,
  resolvePackQuote,
  resolveThemePackStrict,
  resolveWallpaperStrict,
};

export const SHINOBI_TOKENS = {
  bgObsidian: '#090A0D',
  bgCharcoal: '#101218',
  surfaceCard: '#151820',
  surfaceElevated: '#1C202A',
  chakraOrange: '#E85A24',
  chakraOrangePack: '#E05226',
  mutedGold: '#D9A648',
  mutedGoldPack: '#F0B342',
  goldHighlight: '#FFE59E',
  sageMoss: '#6B8E6E',
  textPrimary: '#F5EFE3',
  textSecondary: '#C7BFB0',
  textMuted: '#888277',
  statusSuccess: '#5FA36E',
  statusError: '#E05252',
  borderHairline: 'rgba(245,239,227,0.13)',
  borderStrong: 'rgba(217,166,72,0.22)',
} as const;

export const REGISTRY_META = GENERATED_REGISTRY_META;
export const DEFAULT_PACK_ID = GENERATED_DEFAULT_PACK_ID;
export const SYNC_DIAGNOSTICS: ThemeSyncDiagnostic[] = GENERATED_SYNC_DIAGNOSTICS;
export const ANIME_COLLECTIONS: AnimeCollection[] = GENERATED_ANIME_COLLECTIONS;
export const ACTIVE_THEME_PACKS: ThemePackItem[] = GENERATED_THEME_PACKS;
export const WALLPAPER_REGISTRY: WallpaperItem[] = GENERATED_WALLPAPERS;

const availableEditionSummary = ACTIVE_THEME_PACKS.map((p) => p.transformation).join(' · ');

export const APP_IDENTITY = {
  name: 'SHINOBI LAUNCHER',
  tagline: 'Your Home. Your Shinobi World.',
  heroSubtitle: 'Transform your Android experience with immersive anime launcher themes.',
  version: '2.0.0',
  versionCode: 2,
  edition: `Multi-Anime Platform · ${availableEditionSummary}`,
} as const;

// ---------------------------------------------------------------------------
// Settings Schema — mirrors `LauncherSettings` in native Android Kotlin
// ---------------------------------------------------------------------------

export type ClockStyle = 'stacked' | 'inline' | 'compact';
export type IconSize = 'compact' | 'standard' | 'large';
export type DockStyle = 'glass_gold' | 'obsidian_minimal' | 'sage_aura';
export type DrawerAppearance = 'glass' | 'sage' | 'solid';
export type AnimationIntensity = 'off' | 'subtle' | 'balanced' | 'cinematic';
export type GridSpacing = 'tight' | 'balanced' | 'airy';
export type PageTransition = 'smooth_slide' | 'depth_fade' | 'parallax_drift' | 'snap_clean';

export interface HomeCardSlotConfig {
  slotId: 'rasengan' | 'gallery' | 'music' | 'customize';
  label: string;
  subtitle: string;
  assignedPackage: string | null;
  lockedTitle: string;
  lockedSubtitle: string;
}

export const DEFAULT_CARD_SLOTS: HomeCardSlotConfig[] = [
  {
    slotId: 'rasengan',
    label: 'Rasengan',
    subtitle: 'Tap for Apps · Hold',
    assignedPackage: null,
    lockedTitle: 'Rasengan',
    lockedSubtitle: 'Tap for Apps · Hold',
  },
  {
    slotId: 'gallery',
    label: 'Gallery',
    subtitle: 'Photos & art',
    assignedPackage: 'com.android.gallery3d',
    lockedTitle: 'Gallery',
    lockedSubtitle: 'Photos & art',
  },
  {
    slotId: 'music',
    label: 'Music',
    subtitle: 'Audio & rhythm',
    assignedPackage: 'com.spotify.music',
    lockedTitle: 'Music',
    lockedSubtitle: 'Audio & rhythm',
  },
  {
    slotId: 'customize',
    label: 'Customize',
    subtitle: 'Pages & style',
    assignedPackage: null,
    lockedTitle: 'Customize',
    lockedSubtitle: 'Pages & style',
  },
];

export type OrbitSlotId = 'orbit_1' | 'orbit_2' | 'orbit_3' | 'orbit_4' | 'orbit_5' | 'orbit_6';

export interface OrbitSlotConfig {
  slotId: OrbitSlotId;
  defaultTitle: string;
  assignedPackage: string | null;
  fallbackPackage: string | null;
}

export const DEFAULT_ORBIT_SLOTS: OrbitSlotConfig[] = [
  { slotId: 'orbit_1', defaultTitle: 'Phone', assignedPackage: null, fallbackPackage: 'com.android.dialer' },
  { slotId: 'orbit_2', defaultTitle: 'Messages', assignedPackage: null, fallbackPackage: 'com.android.mms' },
  { slotId: 'orbit_3', defaultTitle: 'Camera', assignedPackage: null, fallbackPackage: 'com.android.camera' },
  { slotId: 'orbit_4', defaultTitle: 'Gallery', assignedPackage: null, fallbackPackage: 'com.android.gallery3d' },
  { slotId: 'orbit_5', defaultTitle: 'Music', assignedPackage: null, fallbackPackage: 'com.spotify.music' },
  { slotId: 'orbit_6', defaultTitle: 'Settings', assignedPackage: null, fallbackPackage: 'com.android.settings' },
];

export interface ThemePreferencesSnapshot {
  clockStyle: ClockStyle;
  use24Hour: boolean;
  iconSize: IconSize;
  dockStyle: DockStyle;
  drawerAppearance: DrawerAppearance;
  animationIntensity: AnimationIntensity;
  showBatteryWidget: boolean;
  showDateWidget: boolean;
  showMusicWidget: boolean;
  showGreeting: boolean;
}

export interface HomePageData {
  id: string;
  title: string;
  type: 'sage_hero' | 'apps_grid';
  appPackages: string[];
}

export const DEFAULT_HOME_PAGES: HomePageData[] = [
  {
    id: 'page_hero',
    title: 'Sage Home',
    type: 'sage_hero',
    appPackages: [],
  },
  {
    id: 'page_apps_1',
    title: 'Essentials',
    type: 'apps_grid',
    appPackages: [
      'com.whatsapp',
      'com.google.android.youtube',
      'com.instagram.android',
      'com.zhiliaoapp.musically',
      'com.android.chrome',
      'com.android.vending',
      'com.google.android.apps.maps',
      'com.shinobi.launcher.hub',
    ],
  },
];

export interface LauncherSettings {
  clockStyle: ClockStyle;
  use24Hour: boolean;
  iconSize: IconSize;
  dockStyle: DockStyle;
  gridColumns: 3 | 4 | 5;
  gridRows: 4 | 5;
  gridSpacing: GridSpacing;
  pageTransition: PageTransition;
  showPageIndicator: boolean;
  drawerColumns: 3 | 4 | 5;
  drawerAppearance: DrawerAppearance;
  showDrawerLabels: boolean;
  showSystemAppsInDrawer: boolean;
  showBatteryWidget: boolean;
  showDateWidget: boolean;
  showMusicWidget: boolean;
  showGreeting: boolean;
  showWeatherWidget: boolean;
  animationIntensity: AnimationIntensity;
  batterySaver: boolean;
  reducedMotion: boolean;
  defaultPageIndex: number;
  homePages: HomePageData[];
  cardSlots: HomeCardSlotConfig[];
  kuramaOrbitSlots: OrbitSlotConfig[];
}

export const DEFAULT_SETTINGS: LauncherSettings = {
  clockStyle: 'stacked',
  use24Hour: false,
  iconSize: 'standard',
  dockStyle: 'glass_gold',
  gridColumns: 4,
  gridRows: 4,
  gridSpacing: 'balanced',
  pageTransition: 'smooth_slide',
  showPageIndicator: true,
  drawerColumns: 4,
  drawerAppearance: 'glass',
  showDrawerLabels: true,
  showSystemAppsInDrawer: true,
  showBatteryWidget: true,
  showDateWidget: true,
  showMusicWidget: true,
  showGreeting: true,
  showWeatherWidget: false,
  animationIntensity: 'balanced',
  batterySaver: false,
  reducedMotion: false,
  defaultPageIndex: 0,
  homePages: DEFAULT_HOME_PAGES,
  cardSlots: DEFAULT_CARD_SLOTS,
  kuramaOrbitSlots: DEFAULT_ORBIT_SLOTS,
};

// ---------------------------------------------------------------------------
// Simulated Android Installed Apps — mirrors `AppRepository.kt`
// Clearly demo entries for browser preview; real APK queries PackageManager.
// ---------------------------------------------------------------------------

export type AppCategory = 'apps' | 'games' | 'tools';

export interface DemoAppEntry {
  packageName: string;
  label: string;
  category: AppCategory;
  isSystem: boolean;
  isFrozen?: boolean;
  accent: string;
  glyph:
    | 'hub'
    | 'whatsapp'
    | 'youtube'
    | 'instagram'
    | 'tiktok'
    | 'chrome'
    | 'play'
    | 'phone'
    | 'messages'
    | 'camera'
    | 'gallery'
    | 'music'
    | 'maps'
    | 'calculator'
    | 'clock'
    | 'files'
    | 'settings'
    | 'game'
    | 'frozen';
}

export const DEMO_INSTALLED_APPS: DemoAppEntry[] = [
  { packageName: 'com.shinobi.launcher.hub', label: 'Shinobi Hub', category: 'tools', isSystem: false, accent: '#E85A24', glyph: 'hub' },
  { packageName: 'com.whatsapp', label: 'WhatsApp', category: 'apps', isSystem: false, accent: '#25D366', glyph: 'whatsapp' },
  { packageName: 'com.google.android.youtube', label: 'YouTube', category: 'apps', isSystem: false, accent: '#FF3333', glyph: 'youtube' },
  { packageName: 'com.instagram.android', label: 'Instagram', category: 'apps', isSystem: false, accent: '#E1306C', glyph: 'instagram' },
  { packageName: 'com.zhiliaoapp.musically', label: 'TikTok', category: 'apps', isSystem: false, accent: '#25F4EE', glyph: 'tiktok' },
  { packageName: 'com.android.chrome', label: 'Chrome', category: 'apps', isSystem: true, accent: '#F0B342', glyph: 'chrome' },
  { packageName: 'com.android.vending', label: 'Play Store', category: 'apps', isSystem: true, accent: '#4FA8F5', glyph: 'play' },
  { packageName: 'com.android.dialer', label: 'Phone', category: 'tools', isSystem: true, accent: '#5FA36E', glyph: 'phone' },
  { packageName: 'com.android.mms', label: 'Messages', category: 'apps', isSystem: true, accent: '#4FA8F5', glyph: 'messages' },
  { packageName: 'com.android.camera', label: 'Camera', category: 'tools', isSystem: true, accent: '#D9A648', glyph: 'camera' },
  { packageName: 'com.android.gallery3d', label: 'Gallery', category: 'apps', isSystem: true, accent: '#E85A24', glyph: 'gallery' },
  { packageName: 'com.spotify.music', label: 'Music', category: 'apps', isSystem: false, accent: '#1DB954', glyph: 'music' },
  { packageName: 'com.google.android.apps.maps', label: 'Maps', category: 'tools', isSystem: true, accent: '#5FA36E', glyph: 'maps' },
  { packageName: 'com.android.calculator2', label: 'Calculator', category: 'tools', isSystem: true, accent: '#C7BFB0', glyph: 'calculator' },
  { packageName: 'com.android.deskclock', label: 'Clock', category: 'tools', isSystem: true, accent: '#D9A648', glyph: 'clock' },
  { packageName: 'com.android.documentsui', label: 'Files', category: 'tools', isSystem: true, accent: '#E08F42', glyph: 'files' },
  { packageName: 'com.android.settings', label: 'Settings', category: 'tools', isSystem: true, accent: '#9DA5B4', glyph: 'settings' },
  { packageName: 'com.ninjastorm.demo', label: 'Ninja Storm', category: 'games', isSystem: false, accent: '#E05226', glyph: 'game' },
  { packageName: 'com.example.frozen.vault', label: 'Vault (Frozen)', category: 'tools', isSystem: false, isFrozen: true, accent: '#76A9FA', glyph: 'frozen' },
];

export function getDemoApp(packageName: string | null | undefined): DemoAppEntry | undefined {
  if (!packageName) return undefined;
  return DEMO_INSTALLED_APPS.find((app) => app.packageName === packageName);
}

/** Time-of-day Sage Mode greeting matching `SageClockWidget.kt` */
export function getSageGreeting(hour: number): string {
  if (hour >= 5 && hour < 10) return 'Dawn training begins.';
  if (hour >= 10 && hour < 17) return 'Hold your stance.';
  if (hour >= 17 && hour < 20) return 'Dusk over the valley.';
  if (hour >= 20 && hour < 23) return 'Stillness in the dark.';
  return 'Night watch active.';
}

/** Time-of-day Kurama Edition greeting matching `NarutoKuramaPack.kt` */
export function getKuramaGreeting(hour: number): string {
  if (hour >= 5 && hour < 10) return 'Nine-tails awakens at dawn';
  if (hour >= 10 && hour < 17) return 'Crimson chakra unleashed';
  if (hour >= 17 && hour < 20) return 'Volcanic dusk rises';
  if (hour >= 20 && hour < 23) return 'Embers guard the night';
  return 'Seal holds in shadow';
}

export function getGridCapacity(columns: number, rows: number): number {
  return Math.max(6, Math.min(25, columns * rows));
}
