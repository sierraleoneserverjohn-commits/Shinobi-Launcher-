/**
 * Shared TypeScript contracts for the auto-generated Shinobi Launcher theme registry.
 * Mirrors native Kotlin definitions in `ShinobiThemePack.kt` and `ThemePackRegistry.kt`.
 */

export type EmblemKey =
  | 'spiral'
  | 'scroll'
  | 'sage'
  | 'flame'
  | 'pulse'
  | 'shuriken'
  | 'seal'
  | 'sharingan'
  | 'raijin'
  | 'thunder'
  | 'eternal_mangekyo'
  | 'rinnegan'
  | 'chidori'
  | 'toad_sage_eye'
  | 'oil_mark'
  | 'giant_rasengan'
  | 'kakashi_sharingan'
  | 'raikiri'
  | 'kamui';

export type AccentRole = 'PRIMARY' | 'SECONDARY' | 'SAGE' | 'TEXT_PRIMARY';

export interface ThemeGreetingWindow {
  startHourInclusive: number;
  endHourExclusive: number;
  line: string;
  subline: string;
}

export interface ThemePaletteTokens {
  backgroundDeep: string;
  backgroundMid: string;
  surfaceGlass: string;
  surfaceGlassElevated: string;
  borderHairline: string;
  primaryAccent: string;
  secondaryAccent: string;
  sageAccent: string;
  textPrimary: string;
  textSecondary: string;
  textMuted: string;
  particlePrimary: string;
  particleSecondary: string;
}

export interface ThemeArtworkMap {
  discoverHero: string | null;
  coverPortrait: string | null;
  detailHero: string | null;
  homeWallpaper: string | null;
  characterCutout: string | null;
  previewWallpaper: string | null;
  iconsShowcase: string | null;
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

export interface ThemeAssetStatus {
  missing: string[];
  verified: string[];
  isComplete: boolean;
}

export interface ThemeSyncDiagnostic {
  level: 'error' | 'warning';
  code: string;
  message: string;
  themeId?: string;
  assetPath?: string;
}

/**
 * Known layout variants have bespoke browser preview renderers.
 * Any future layout variant string from Android is accepted automatically
 * and rendered by `DynamicThemeHomeContent` using the theme's real palette,
 * artwork, greetings, clock/widget/drawer specs, and emblems.
 */
export type HomeLayoutVariant =
  | 'sage_mode'
  | 'kurama_orbit'
  | 'itachi_mangekyo'
  | 'minato_flash'
  | (string & {});

export interface ThemePackItem {
  objectName?: string;
  sourceFile?: string;
  id: string;
  collectionId: string;
  collectionName: string;
  character: string;
  transformation: string;
  editionTitle: string;
  tagline: string;
  description: string;
  layoutVariant: HomeLayoutVariant;
  layoutVariantRaw?: string;
  primaryAccent: string;
  secondaryAccent: string;
  tertiaryAccent: string;
  paletteTokens: ThemePaletteTokens;
  palette: Array<{ name: string; hex: string }>;
  greetingsByHour: ThemeGreetingWindow[];
  motivationalQuotes: string[];
  clockSpec: {
    hourColorRole: string;
    minuteColorRole: string;
    letterSpacingSp: number;
    dividerEmblem: boolean;
  };
  widgetSpec: {
    cornerRadiusDp: number;
    glassAlpha: number;
    borderAlpha: number;
    useWarmTopScrim: boolean;
  };
  drawerSpec: {
    sheetCornerRadiusDp: number;
    backdropScrimAlpha: number;
    searchPlaceholder: string;
  };
  motionSpec: {
    particleDriftSpeed: number;
    particleSizeMinDp: number;
    particleSizeMaxDp: number;
    drawerSpringDamping: number;
    onboardingFadeMillis: number;
  };
  brandEmblemDrawable: string;
  artworkUrls: ThemeArtworkMap;
  expectedAssets: ThemeExpectedFiles;
  extraAssets: Record<string, string | null>;
  expectedExtraAssets: Record<string, string>;
  assetStatus: ThemeAssetStatus;
  emblems: Array<{
    slot: string;
    label: string;
    key: EmblemKey;
    color: string;
    colorRole: AccentRole;
    assetPath: string | null;
  }>;
  contentHash: string;
}

export interface AnimeCollection {
  id: string;
  name: string;
  subtitle: string;
  isAvailable: boolean;
  packCount: number;
  accent: string;
  previewAssetPath: string | null;
  previewAssetUrl: string | null;
}

export type ThemeResolutionResult =
  | { ok: true; pack: ThemePackItem }
  | { ok: false; requestedId: string; reason: string; availableIds: string[] };

/**
 * Strictly resolves a theme ID against the provided registry without EVER
 * silently substituting another character's theme.
 */
export function resolveThemePackStrict(
  packs: ThemePackItem[],
  themeId: string | null | undefined
): ThemeResolutionResult {
  const availableIds = packs.map((p) => p.id);
  const requestedId = (themeId ?? '').trim();
  if (!requestedId) {
    return {
      ok: false,
      requestedId: '(empty)',
      reason: 'No theme ID was specified for this view.',
      availableIds,
    };
  }
  const match = packs.find((p) => p.id === requestedId);
  if (!match) {
    return {
      ok: false,
      requestedId,
      reason: `Theme "${requestedId}" is not registered in ThemePackRegistry.kt.`,
      availableIds,
    };
  }
  return { ok: true, pack: match };
}

/** Resolves a theme's time-of-day greeting window directly from its Kotlin definition. */
export function resolvePackGreeting(
  pack: ThemePackItem,
  hour: number
): { line: string; subline: string } {
  const safeHour = ((Math.floor(hour) % 24) + 24) % 24;
  const match = pack.greetingsByHour.find(
    (g) => safeHour >= g.startHourInclusive && safeHour < g.endHourExclusive
  );
  if (match) return { line: match.line, subline: match.subline };
  return { line: pack.tagline, subline: pack.transformation };
}

/**
 * Resolves a single character-scoped motivational quote for the given rotation index.
 * Wraps safely around the pack's own quote list and never borrows another character's quote.
 */
export function resolvePackQuote(
  pack: ThemePackItem,
  rotationIndex: number,
  fallbackHour: number = 12
): string {
  const quotes = (pack.motivationalQuotes ?? []).filter((q) => q.trim().length > 0);
  if (quotes.length > 0) {
    const safeIndex = ((Math.trunc(rotationIndex) % quotes.length) + quotes.length) % quotes.length;
    return quotes[safeIndex];
  }
  return resolvePackGreeting(pack, fallbackHour).line;
}

/** Filters packs for a collection ID (or 'all'). */
export function getPacksInCollection(
  packs: ThemePackItem[],
  collectionId: string
): ThemePackItem[] {
  if (collectionId === 'all') return packs;
  return packs.filter((p) => p.collectionId.toLowerCase() === collectionId.toLowerCase());
}

// ---------------------------------------------------------------------------
// Central Wallpaper Registry — mirrored from Android `WallpaperRegistry.kt`
// ---------------------------------------------------------------------------

export type WallpaperType = 'static' | 'live';
export type WallpaperAspect = 'portrait' | 'widescreen';
export type WallpaperImplementationStatus =
  | 'bundled_static'
  | 'in_app_animated_backdrop'
  | 'system_live_wallpaper';
export type WallpaperTarget = 'home' | 'lock' | 'both';
export type WallpaperCategoryId =
  | 'all'
  | 'static'
  | 'live'
  | 'featured'
  | 'recent_added'
  | 'favourites'
  | 'recently_viewed'
  | 'naruto'
  | 'itachi'
  | 'minato'
  | 'sasuke'
  | 'jiraiya'
  | 'kakashi';

export interface WallpaperItem {
  id: string;
  title: string;
  subtitle: string;
  characterKey: string;
  characterName: string;
  transformation: string;
  collectionId: string;
  themeId: string;
  type: WallpaperType;
  aspect: WallpaperAspect;
  assetPath: string;
  assetUrl: string | null;
  previewAssetPath: string;
  previewAssetUrl: string | null;
  dimensionsLabel: string;
  implementationStatus: WallpaperImplementationStatus;
  supportedTargets: WallpaperTarget[];
  motionSummary: string | null;
  liveServiceClassName: string | null;
  isFeatured: boolean;
  isRecentlyAdded: boolean;
  accentHex: string;
}

export interface WallpaperCategoryItem {
  id: WallpaperCategoryId;
  label: string;
}

export const WALLPAPER_CATEGORIES: WallpaperCategoryItem[] = [
  { id: 'all', label: 'All' },
  { id: 'static', label: 'Static' },
  { id: 'live', label: 'Live' },
  { id: 'featured', label: 'Featured' },
  { id: 'recent_added', label: 'Recently Added' },
  { id: 'favourites', label: 'Favourites' },
  { id: 'recently_viewed', label: 'Recently Viewed' },
  { id: 'naruto', label: 'Naruto' },
  { id: 'itachi', label: 'Itachi' },
  { id: 'minato', label: 'Minato' },
  { id: 'sasuke', label: 'Sasuke' },
  { id: 'jiraiya', label: 'Jiraiya' },
  { id: 'kakashi', label: 'Kakashi' },
];

export type WallpaperResolutionResult =
  | { ok: true; item: WallpaperItem }
  | { ok: false; requestedId: string; reason: string };

/** Strictly resolves a wallpaper ID without ever substituting another character's artwork. */
export function resolveWallpaperStrict(
  wallpapers: WallpaperItem[],
  wallpaperId: string | null | undefined
): WallpaperResolutionResult {
  const requestedId = (wallpaperId ?? '').trim();
  if (!requestedId) {
    return { ok: false, requestedId: '(empty)', reason: 'No wallpaper ID was specified.' };
  }
  const found = wallpapers.find((w) => w.id === requestedId);
  if (!found) {
    return {
      ok: false,
      requestedId,
      reason: `Wallpaper "${requestedId}" is not registered in WallpaperRegistry.kt.`,
    };
  }
  return { ok: true, item: found };
}

/** Returns sorted unique transformation labels available for a given character key. */
export function getCharacterTransformations(
  wallpapers: WallpaperItem[],
  characterKey: string
): string[] {
  const target = characterKey.trim().toLowerCase();
  const unique = new Set<string>();
  for (const item of wallpapers) {
    if (item.characterKey.toLowerCase() === target && item.transformation.trim().length > 0) {
      unique.add(item.transformation);
    }
  }
  return Array.from(unique);
}

export interface WallpaperFilterOptions {
  transformation?: string | null;
  favoriteIds?: string[];
  recentlyViewedIds?: string[];
}

export function filterWallpapers(
  wallpapers: WallpaperItem[],
  category: WallpaperCategoryId,
  query: string = '',
  options: WallpaperFilterOptions = {}
): WallpaperItem[] {
  const q = query.trim().toLowerCase();
  const transformation = options.transformation?.trim() || null;
  const favSet = new Set(options.favoriteIds ?? []);
  const recentOrder = options.recentlyViewedIds ?? [];

  let base: WallpaperItem[];
  if (category === 'recently_viewed') {
    const byId = new Map(wallpapers.map((w) => [w.id, w]));
    base = recentOrder.map((id) => byId.get(id)).filter((w): w is WallpaperItem => Boolean(w));
  } else {
    base = wallpapers.filter((item) => {
      switch (category) {
        case 'all':
          return true;
        case 'static':
          return item.type === 'static';
        case 'live':
          return item.type === 'live';
        case 'featured':
          return item.isFeatured;
        case 'recent_added':
          return item.isRecentlyAdded;
        case 'favourites':
          return favSet.has(item.id);
        default:
          return item.characterKey.toLowerCase() === category;
      }
    });
  }

  return base.filter((item) => {
    if (transformation && item.transformation.toLowerCase() !== transformation.toLowerCase()) {
      return false;
    }
    if (!q) return true;
    return (
      item.title.toLowerCase().includes(q) ||
      item.subtitle.toLowerCase().includes(q) ||
      item.characterName.toLowerCase().includes(q) ||
      item.transformation.toLowerCase().includes(q) ||
      item.themeId.toLowerCase().includes(q)
    );
  });
}

