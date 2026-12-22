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
