/**
 * Centralized Design Tokens, Theme Registry, Settings Schema, and Demo Android Data
 * for the Shinobi Launcher Google AI Studio Live Preview.
 *
 * 1:1 Mirror of Native Android Kotlin Source:
 * - theme/ShinobiDesignTokens.kt   -> SHINOBI_TOKENS
 * - theme/packs/NarutoSageModePack.kt -> ACTIVE_THEME_PACKS[0]
 * - theme/packs/NarutoKuramaPack.kt   -> ACTIVE_THEME_PACKS[1]
 * - theme/ThemePackRegistry.kt     -> ANIME_COLLECTIONS, ACTIVE_THEME_PACKS
 * - core/model/KuramaOrbitModels.kt -> OrbitSlotConfig, ThemeSnapshot
 * - core/model/LauncherSettings.kt -> LauncherSettings, HomePageData, HomeCardSlot, DemoAppEntry
 * - data/AppRepository.kt          -> DEMO_INSTALLED_APPS (includes "Shinobi Hub" + frozen demo app)
 */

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

export const APP_IDENTITY = {
  name: 'SHINOBI LAUNCHER',
  tagline: 'Your Home. Your Shinobi World.',
  heroSubtitle: 'Transform your Android experience with immersive anime launcher themes.',
  version: '1.0.0',
  edition: 'Multi-Anime Platform · Sage Mode & Kurama Edition',
} as const;

export interface ThemeArtworkMap {
  discoverHero: string;
  coverPortrait: string;
  detailHero: string;
  homeWallpaper: string;
  characterCutout: string;
  previewWallpaper: string;
  iconsShowcase: string;
}

export interface ThemeExpectedFiles {
  discoverHero: string;
  coverPortrait: string;
  detailHero: string;
  homeWallpaper: string;
  characterCutout: string;
  previewWallpaper: string;
  iconsShowcase: string;
}

export type HomeLayoutVariant = 'sage_mode' | 'kurama_orbit';

export interface ThemePackItem {
  id: string;
  collectionId: string;
  collectionName: string;
  character: string;
  transformation: string;
  editionTitle: string;
  tagline: string;
  description: string;
  layoutVariant: HomeLayoutVariant;
  primaryAccent: string;
  secondaryAccent: string;
  tertiaryAccent: string;
  artworkUrls: ThemeArtworkMap;
  expectedAssets: ThemeExpectedFiles;
  palette: Array<{ name: string; hex: string }>;
  emblems: Array<{
    label: string;
    key: 'spiral' | 'scroll' | 'sage' | 'flame' | 'pulse' | 'shuriken' | 'seal';
    color: string;
  }>;
}

/**
 * Mirrors `ThemePackRegistry.kt` — `AnimeCollection` entries.
 * Only Naruto has an active built-in pack; future anime franchises are
 * honestly marked Coming Soon and non-clickable.
 */
export interface AnimeCollection {
  id: string;
  name: string;
  subtitle: string;
  isAvailable: boolean;
  packCount: number;
  accent: string;
}

export const ANIME_COLLECTIONS: AnimeCollection[] = [
  {
    id: 'naruto',
    name: 'Naruto',
    subtitle: 'Sage Mode & Kurama Edition',
    isAvailable: true,
    packCount: 2,
    accent: '#E05226',
  },
  {
    id: 'other_anime',
    name: 'Other Anime',
    subtitle: 'Expanding launcher universes',
    isAvailable: false,
    packCount: 0,
    accent: '#D9A648',
  },
  {
    id: 'new_collections',
    name: 'New Collections',
    subtitle: 'Curated seasonal drops',
    isAvailable: false,
    packCount: 0,
    accent: '#6B8E6E',
  },
];

/** Mirrors `NarutoSageModePack.kt` — the active launch theme collection. */
export const ACTIVE_THEME_PACKS: ThemePackItem[] = [
  {
    id: 'naruto_sage_mode',
    collectionId: 'naruto',
    collectionName: 'Naruto Collection',
    character: 'Naruto Uzumaki',
    transformation: 'Sage Mode',
    editionTitle: 'Naruto Uzumaki — Sage Mode Edition',
    tagline: 'Natural energy. Unshakeable focus.',
    description:
      'Dark obsidian surfaces accented with Sage cloak vermilion, warm senjutsu gold, and Mount Myoboku moss tones.',
    layoutVariant: 'sage_mode',
    primaryAccent: '#E05226',
    secondaryAccent: '#F0B342',
    tertiaryAccent: '#6B8E6E',
    artworkUrls: {
      discoverHero: '/src/assets/images/naruto_sage_hero_1797729110830.jpg',
      coverPortrait: '/src/assets/images/naruto_sage_portrait_1797729114133.jpg',
      detailHero: '/src/assets/images/naruto_sage_banner_1797729113643.jpg',
      homeWallpaper: '/src/assets/images/naruto_sage_home_1797729113666.jpg',
      characterCutout: '/src/assets/images/naruto_sage_portrait_1797729114133.jpg',
      previewWallpaper: '/src/assets/images/naruto_sage_hero_1797729110830.jpg',
      iconsShowcase: '/src/assets/images/naruto_sage_banner_1797729113643.jpg',
    },
    expectedAssets: {
      discoverHero: 'naruto_sage_hero.webp',
      coverPortrait: 'naruto_sage_portrait.webp',
      detailHero: 'naruto_sage_banner.webp',
      homeWallpaper: 'naruto_sage_home.webp',
      characterCutout: 'naruto_sage_portrait.webp',
      previewWallpaper: 'naruto_sage_hero.webp',
      iconsShowcase: 'naruto_sage_banner.webp',
    },
    palette: [
      { name: 'Obsidian', hex: '#090A0D' },
      { name: 'Chakra Orange', hex: '#E05226' },
      { name: 'Senjutsu Gold', hex: '#F0B342' },
      { name: 'Myoboku Moss', hex: '#6B8E6E' },
      { name: 'Warm Ivory', hex: '#F5EFE3' },
    ],
    emblems: [
      { label: 'Phone', key: 'spiral', color: '#E85A24' },
      { label: 'Messages', key: 'scroll', color: '#D9A648' },
      { label: 'Camera', key: 'sage', color: '#D9A648' },
      { label: 'Gallery', key: 'flame', color: '#E85A24' },
      { label: 'Music', key: 'pulse', color: '#6B8E6E' },
      { label: 'Browser', key: 'shuriken', color: '#6B8E6E' },
      { label: 'Settings', key: 'seal', color: '#F5EFE3' },
    ],
  },
  {
    id: 'naruto_kurama',
    collectionId: 'naruto',
    collectionName: 'Naruto Collection',
    character: 'Naruto & Kurama',
    transformation: 'The Nine-Tails Awakened',
    editionTitle: 'Kurama Edition — The Nine-Tails Awakened',
    tagline: 'Nine tails unleashed. Molten chakra focus.',
    description:
      'Independent volcanic-black launcher featuring the colossal Nine-Tails towering behind Kurama Chakra Mode Naruto, Nine-Tails slit-eye clock, curved Chakra Orbit arc navigation, fiery charging reserve gauge, and a sleek crimson-gold dock.',
    layoutVariant: 'kurama_orbit',
    primaryAccent: '#C92820',
    secondaryAccent: '#FFB627',
    tertiaryAccent: '#F26419',
    artworkUrls: {
      discoverHero: '/src/assets/images/naruto_kurama_banner_1797795711026.jpg',
      coverPortrait: '/src/assets/images/naruto_kurama_portrait_1797795710517.jpg',
      detailHero: '/src/assets/images/naruto_kurama_banner_1797795711026.jpg',
      homeWallpaper: '/src/assets/images/naruto_kurama_home_1797795710211.jpg',
      characterCutout: '/src/assets/images/naruto_kurama_portrait_1797795710517.jpg',
      previewWallpaper: '/src/assets/images/naruto_kurama_home_1797795710211.jpg',
      iconsShowcase: '/src/assets/images/naruto_kurama_banner_1797795711026.jpg',
    },
    expectedAssets: {
      discoverHero: 'themes/naruto_kurama/kurama_banner.jpg',
      coverPortrait: 'themes/naruto_kurama/kurama_portrait.jpg',
      detailHero: 'themes/naruto_kurama/kurama_banner.jpg',
      homeWallpaper: 'themes/naruto_kurama/kurama_home.jpg',
      characterCutout: 'themes/naruto_kurama/kurama_portrait.jpg',
      previewWallpaper: 'themes/naruto_kurama/kurama_home.jpg',
      iconsShowcase: 'themes/naruto_kurama/kurama_banner.jpg',
    },
    palette: [
      { name: 'Volcanic Black', hex: '#070506' },
      { name: 'Dark Crimson', hex: '#5E1110' },
      { name: 'Fiery Crimson', hex: '#C92820' },
      { name: 'Chakra Orange', hex: '#F26419' },
      { name: 'Molten Gold', hex: '#FFB627' },
    ],
    emblems: [
      { label: 'Phone', key: 'flame', color: '#C92820' },
      { label: 'Messages', key: 'scroll', color: '#FFB627' },
      { label: 'Camera', key: 'seal', color: '#F26419' },
      { label: 'Gallery', key: 'flame', color: '#FFB627' },
      { label: 'Music', key: 'pulse', color: '#C92820' },
      { label: 'Browser', key: 'shuriken', color: '#FFE184' },
      { label: 'Settings', key: 'seal', color: '#FFB627' },
    ],
  },
];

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
  showBatteryWidget: boolean; // Chakra Reserve widget
  showDateWidget: boolean;
  showMusicWidget: boolean;
  showGreeting: boolean;
  showWeatherWidget: boolean; // Reserved slot (off/honest by default)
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
