import crypto from 'node:crypto';
import fs from 'node:fs';
import path from 'node:path';

export interface ParsedGreetingWindow {
  startHourInclusive: number;
  endHourExclusive: number;
  line: string;
  subline: string;
}

export interface ParsedEmblemSpec {
  slot: string;
  label: string;
  key: 'spiral' | 'scroll' | 'sage' | 'flame' | 'pulse' | 'shuriken' | 'seal' | 'sharingan' | 'raijin' | 'thunder' | 'eternal_mangekyo' | 'rinnegan' | 'chidori' | 'toad_sage_eye' | 'oil_mark' | 'giant_rasengan' | 'kakashi_sharingan' | 'raikiri' | 'kamui';
  color: string;
  colorRole: 'PRIMARY' | 'SECONDARY' | 'SAGE' | 'TEXT_PRIMARY';
  assetPath: string | null;
}

export interface ParsedPalette {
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

export interface ParsedThemeAssetStatus {
  missing: string[];
  verified: string[];
  isComplete: boolean;
}

export interface ParsedThemePack {
  objectName: string;
  sourceFile: string;
  id: string;
  collectionId: string;
  collectionName: string;
  character: string;
  transformation: string;
  editionTitle: string;
  tagline: string;
  description: string;
  layoutVariant: string;
  layoutVariantRaw: string;
  primaryAccent: string;
  secondaryAccent: string;
  tertiaryAccent: string;
  paletteTokens: ParsedPalette;
  palette: Array<{ name: string; hex: string }>;
  greetingsByHour: ParsedGreetingWindow[];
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
  artworkUrls: {
    discoverHero: string | null;
    coverPortrait: string | null;
    detailHero: string | null;
    homeWallpaper: string | null;
    characterCutout: string | null;
    previewWallpaper: string | null;
    iconsShowcase: string | null;
  };
  expectedAssets: {
    discoverHero: string;
    coverPortrait: string;
    detailHero: string;
    homeWallpaper: string;
    characterCutout: string;
    previewWallpaper: string;
    iconsShowcase: string;
  };
  extraAssets: Record<string, string | null>;
  expectedExtraAssets: Record<string, string>;
  assetStatus: ParsedThemeAssetStatus;
  emblems: ParsedEmblemSpec[];
  contentHash: string;
}

export interface ParsedAnimeCollection {
  id: string;
  name: string;
  subtitle: string;
  isAvailable: boolean;
  packCount: number;
  accent: string;
  previewAssetPath: string | null;
  previewAssetUrl: string | null;
}

export interface SyncDiagnostic {
  level: 'error' | 'warning';
  code: string;
  message: string;
  themeId?: string;
  assetPath?: string;
}

export interface ParsedWallpaperItem {
  id: string;
  title: string;
  subtitle: string;
  characterKey: string;
  characterName: string;
  transformation: string;
  collectionId: string;
  themeId: string;
  type: 'static' | 'live';
  aspect: 'portrait' | 'widescreen';
  assetPath: string;
  assetUrl: string | null;
  previewAssetPath: string;
  previewAssetUrl: string | null;
  dimensionsLabel: string;
  implementationStatus: 'bundled_static' | 'in_app_animated_backdrop' | 'system_live_wallpaper';
  supportedTargets: Array<'home' | 'lock' | 'both'>;
  motionSummary: string | null;
  liveServiceClassName: string | null;
  isFeatured: boolean;
  isRecentlyAdded: boolean;
  accentHex: string;
}

export interface SyncedThemeRegistry {
  schemaVersion: number;
  sourceRoot: string;
  registryHash: string;
  defaultPackId: string;
  collections: ParsedAnimeCollection[];
  packs: ParsedThemePack[];
  wallpapers: ParsedWallpaperItem[];
  diagnostics: SyncDiagnostic[];
}

export const ASSET_URL_PREFIX = '/android-theme-assets';
export const DEFAULT_ANDROID_THEME_DIR = 'android/app/src/main/java/com/shinobi/launcher/theme';
export const DEFAULT_ANDROID_ASSETS_DIR = 'android/app/src/main/assets';
export const DEFAULT_ANDROID_WALLPAPER_REGISTRY =
  'android/app/src/main/java/com/shinobi/launcher/core/data/WallpaperRegistry.kt';

function normalizeSlash(value: string): string {
  return value.replace(/\\/g, '/').replace(/^\/+/, '');
}

/** Converts Kotlin Color(0xAARRGGBB) hex literal into CSS #RRGGBB or rgba(...). */
export function kotlinColorToCss(raw: string): string {
  const cleaned = raw.trim().replace(/^0x/i, '').toUpperCase();
  if (cleaned.length === 8) {
    const a = parseInt(cleaned.slice(0, 2), 16);
    const r = parseInt(cleaned.slice(2, 4), 16);
    const g = parseInt(cleaned.slice(4, 6), 16);
    const b = parseInt(cleaned.slice(6, 8), 16);
    if (a === 255) {
      return `#${cleaned.slice(2)}`;
    }
    const alpha = Math.round((a / 255) * 100) / 100;
    return `rgba(${r},${g},${b},${alpha})`;
  }
  if (cleaned.length === 6) {
    return `#${cleaned}`;
  }
  throw new Error(`Invalid Kotlin color literal: ${raw}`);
}

/** Unescapes a Kotlin double-quoted string literal and expands $CONST references. */
function evalKotlinStringExpr(expr: string, constants: Record<string, string>): string {
  const trimmed = expr.trim();
  if (constants[trimmed] !== undefined && !trimmed.startsWith('"')) {
    return constants[trimmed];
  }
  const parts: string[] = [];
  let i = 0;
  while (i < trimmed.length) {
    const ch = trimmed[i];
    if (ch === '"') {
      i += 1;
      let buf = '';
      while (i < trimmed.length && trimmed[i] !== '"') {
        if (trimmed[i] === '\\' && i + 1 < trimmed.length) {
          const next = trimmed[i + 1];
          if (next === 'n') buf += '\n';
          else if (next === 't') buf += '\t';
          else if (next === 'r') buf += '\r';
          else buf += next;
          i += 2;
        } else {
          buf += trimmed[i];
          i += 1;
        }
      }
      i += 1; // closing quote
      const interpolated = buf.replace(/\$\{([A-Za-z0-9_]+)\}|\$([A-Za-z0-9_]+)/g, (match, k1, k2) => {
        const key = k1 || k2;
        return constants[key] !== undefined ? constants[key] : match;
      });
      parts.push(interpolated);
    } else if (/[A-Za-z_]/.test(ch)) {
      let ident = '';
      while (i < trimmed.length && /[A-Za-z0-9_.]/.test(trimmed[i])) {
        ident += trimmed[i];
        i += 1;
      }
      if (constants[ident] !== undefined) {
        parts.push(constants[ident]);
      }
    } else {
      i += 1;
    }
  }
  return parts.join('');
}

/** Finds the matching closing parenthesis for '(' at openIndex, ignoring quotes and comments. */
function findMatchingParen(source: string, openIndex: number): number {
  let depth = 0;
  let inString = false;
  let inLineComment = false;
  let inBlockComment = false;

  for (let i = openIndex; i < source.length; i += 1) {
    const ch = source[i];
    const next = source[i + 1];

    if (inLineComment) {
      if (ch === '\n') inLineComment = false;
      continue;
    }
    if (inBlockComment) {
      if (ch === '*' && next === '/') {
        inBlockComment = false;
        i += 1;
      }
      continue;
    }
    if (inString) {
      if (ch === '\\') {
        i += 1;
      } else if (ch === '"') {
        inString = false;
      }
      continue;
    }
    if (ch === '/' && next === '/') {
      inLineComment = true;
      i += 1;
      continue;
    }
    if (ch === '/' && next === '*') {
      inBlockComment = true;
      i += 1;
      continue;
    }
    if (ch === '"') {
      inString = true;
      continue;
    }
    if (ch === '(') depth += 1;
    else if (ch === ')') {
      depth -= 1;
      if (depth === 0) return i;
    }
  }
  return -1;
}

/** Splits top-level comma-separated arguments respecting parentheses, braces, and strings. */
function splitTopLevelArgs(body: string): string[] {
  const args: string[] = [];
  let start = 0;
  let parenDepth = 0;
  let braceDepth = 0;
  let inString = false;
  let inLineComment = false;
  let inBlockComment = false;

  for (let i = 0; i < body.length; i += 1) {
    const ch = body[i];
    const next = body[i + 1];

    if (inLineComment) {
      if (ch === '\n') inLineComment = false;
      continue;
    }
    if (inBlockComment) {
      if (ch === '*' && next === '/') {
        inBlockComment = false;
        i += 1;
      }
      continue;
    }
    if (inString) {
      if (ch === '\\') {
        i += 1;
      } else if (ch === '"') {
        inString = false;
      }
      continue;
    }
    if (ch === '/' && next === '/') {
      inLineComment = true;
      i += 1;
      continue;
    }
    if (ch === '/' && next === '*') {
      inBlockComment = true;
      i += 1;
      continue;
    }
    if (ch === '"') {
      inString = true;
      continue;
    }
    if (ch === '(') parenDepth += 1;
    else if (ch === ')') parenDepth -= 1;
    else if (ch === '{') braceDepth += 1;
    else if (ch === '}') braceDepth -= 1;
    else if (ch === ',' && parenDepth === 0 && braceDepth === 0) {
      const slice = body.slice(start, i).trim();
      if (slice) args.push(slice);
      start = i + 1;
    }
  }
  const tail = body.slice(start).trim();
  if (tail) args.push(tail);
  return args;
}

function stripComments(source: string): string {
  let out = '';
  let inString = false;
  let inLineComment = false;
  let inBlockComment = false;
  for (let i = 0; i < source.length; i += 1) {
    const ch = source[i];
    const next = source[i + 1];
    if (inLineComment) {
      if (ch === '\n') {
        inLineComment = false;
        out += '\n';
      }
      continue;
    }
    if (inBlockComment) {
      if (ch === '*' && next === '/') {
        inBlockComment = false;
        i += 1;
      }
      continue;
    }
    if (inString) {
      out += ch;
      if (ch === '\\' && i + 1 < source.length) {
        out += source[i + 1];
        i += 1;
      } else if (ch === '"') {
        inString = false;
      }
      continue;
    }
    if (ch === '/' && next === '/') {
      inLineComment = true;
      i += 1;
      continue;
    }
    if (ch === '/' && next === '*') {
      inBlockComment = true;
      i += 1;
      continue;
    }
    if (ch === '"') {
      inString = true;
    }
    out += ch;
  }
  return out;
}

function extractCallBody(source: string, callName: string): string | null {
  const re = new RegExp(`\\b${callName}\\s*\\(`);
  const match = re.exec(source);
  if (!match) return null;
  const openIdx = source.indexOf('(', match.index);
  if (openIdx === -1) return null;
  const closeIdx = findMatchingParen(source, openIdx);
  if (closeIdx === -1) return null;
  return source.slice(openIdx + 1, closeIdx);
}

function extractNamedArgMap(callBody: string): Record<string, string> {
  const map: Record<string, string> = {};
  for (const arg of splitTopLevelArgs(callBody)) {
    const eqIdx = arg.indexOf('=');
    if (eqIdx === -1) continue;
    const key = arg.slice(0, eqIdx).trim();
    const val = arg.slice(eqIdx + 1).trim();
    if (/^[A-Za-z_][A-Za-z0-9_]*$/.test(key)) {
      map[key] = val;
    }
  }
  return map;
}

function extractOverrideProp(source: string, propName: string): string | null {
  const re = new RegExp(
    `override\\s+val\\s+${propName}\\s*(?::\\s*[A-Za-z0-9_<>,\\s?]+)?\\s*=\\s*([\\s\\S]*?)(?=\\n\\s*(?:override\\s+val|private\\s+const|const\\s+val|val\\s|fun\\s|\\}))`
  );
  const match = re.exec(source);
  return match ? match[1].trim() : null;
}

function mapDrawableToEmblemKey(
  drawable: string,
  slot: string
): ParsedEmblemSpec['key'] {
  const d = drawable.toLowerCase();
  if (d.includes('kakashi_sharingan')) return 'kakashi_sharingan';
  if (d.includes('raikiri')) return 'raikiri';
  if (d.includes('kamui')) return 'kamui';
  if (d.includes('toad_sage_eye')) return 'toad_sage_eye';
  if (d.includes('oil_mark')) return 'oil_mark';
  if (d.includes('giant_rasengan')) return 'giant_rasengan';
  if (d.includes('eternal_mangekyo') || d.includes('mangekyo')) return 'eternal_mangekyo';
  if (d.includes('rinnegan')) return 'rinnegan';
  if (d.includes('chidori')) return 'chidori';
  if (d.includes('flying_raijin') || d.includes('raijin')) return 'raijin';
  if (d.includes('sharingan')) return 'sharingan';
  if (d.includes('spiral')) return 'spiral';
  if (d.includes('scroll')) return 'scroll';
  if (d.includes('sage_eye') || d.includes('eye')) return 'sage';
  if (d.includes('flame')) return 'flame';
  if (d.includes('thunder')) return 'thunder';
  if (d.includes('shuriken')) return 'shuriken';
  if (d.includes('settings') || d.includes('gear') || d.includes('seal')) return 'seal';
  const s = slot.toLowerCase();
  if (s === 'messages') return 'scroll';
  if (s === 'camera') return 'sage';
  if (s === 'gallery') return 'flame';
  if (s === 'music') return 'pulse';
  if (s === 'browser') return 'shuriken';
  if (s === 'settings') return 'seal';
  return 'spiral';
}

function resolveColorRole(
  palette: ParsedPalette,
  roleRaw: string
): { role: ParsedEmblemSpec['colorRole']; hex: string } {
  const r = roleRaw.trim();
  if (r.endsWith('SECONDARY')) return { role: 'SECONDARY', hex: palette.secondaryAccent };
  if (r.endsWith('SAGE')) return { role: 'SAGE', hex: palette.sageAccent };
  if (r.endsWith('TEXT_PRIMARY')) return { role: 'TEXT_PRIMARY', hex: palette.textPrimary };
  return { role: 'PRIMARY', hex: palette.primaryAccent };
}

function parseColorValue(raw: string | undefined, fallback: string): string {
  if (!raw) return fallback;
  const m = raw.match(/Color\(\s*(0x[0-9A-Fa-f]{6,8})\s*\)/);
  if (m) return kotlinColorToCss(m[1]);
  return fallback;
}

function parseFloatValue(raw: string | undefined, fallback: number): number {
  if (!raw) return fallback;
  const n = parseFloat(raw.replace(/[fF]$/, '').trim());
  return Number.isFinite(n) ? n : fallback;
}

function parseBoolValue(raw: string | undefined, fallback: boolean): boolean {
  if (!raw) return fallback;
  if (raw.trim() === 'true') return true;
  if (raw.trim() === 'false') return false;
  return fallback;
}

function extractAssetUrl(
  assetsRoot: string,
  relPath: string | null | undefined,
  themeId: string,
  diagnostics: SyncDiagnostic[],
  verifiedSet: Set<string>,
  missingSet: Set<string>,
  slotName: string
): string | null {
  if (!relPath) return null;
  const normalized = normalizeSlash(relPath);
  if (!normalized || normalized.includes('..')) {
    diagnostics.push({
      level: 'error',
      code: 'INVALID_ASSET_PATH',
      themeId,
      assetPath: normalized,
      message: `Theme "${themeId}" declared invalid asset path for ${slotName}: "${relPath}"`,
    });
    missingSet.add(normalized || slotName);
    return null;
  }
  const fullPath = path.join(assetsRoot, normalized);
  if (!fs.existsSync(fullPath)) {
    diagnostics.push({
      level: 'warning',
      code: 'MISSING_ASSET',
      themeId,
      assetPath: normalized,
      message: `Theme "${themeId}" is missing asset for ${slotName}: "${normalized}"`,
    });
    missingSet.add(normalized);
    return null;
  }
  verifiedSet.add(normalized);
  const stat = fs.statSync(fullPath);
  const stamp = Math.floor(stat.mtimeMs).toString(36);
  return `${ASSET_URL_PREFIX}/${normalized}?v=${stamp}`;
}

export function parseThemePackKotlin(
  filePath: string,
  objectName: string,
  assetsRoot: string,
  diagnostics: SyncDiagnostic[],
  workspaceRoot?: string
): ParsedThemePack {
  const rawSource = fs.readFileSync(filePath, 'utf8');
  const source = stripComments(rawSource);

  const constants: Record<string, string> = {};
  const extraAssetConstants: Record<string, string> = {};
  const constRe = /(?:private\s+)?const\s+val\s+([A-Za-z_][A-Za-z0-9_]*)\s*(?::\s*String)?\s*=\s*([^\n]+)/g;
  let cm: RegExpExecArray | null;
  while ((cm = constRe.exec(source)) !== null) {
    const name = cm[1];
    const value = evalKotlinStringExpr(cm[2], constants);
    constants[name] = value;
    if (name.endsWith('_ASSET_PATH')) {
      extraAssetConstants[name] = normalizeSlash(value);
    }
  }

  const readString = (prop: string, fallback = ''): string => {
    const expr = extractOverrideProp(source, prop);
    if (!expr) return fallback;
    return evalKotlinStringExpr(expr, constants);
  };

  const id = readString('themeId');
  if (!id) {
    throw new Error(`Missing override val themeId in ${filePath}`);
  }
  const collectionId = readString('collectionId', 'general');
  const collectionName = readString('collectionName', 'Shinobi Originals');
  const character = readString('characterName', objectName);
  const transformation = readString('transformationName', 'Standard');
  const editionTitle = readString('editionTitle', `${character} — ${transformation}`);
  const tagline = readString('tagline', '');
  const description = readString('description', '');

  const layoutVariantRawFull = extractOverrideProp(source, 'layoutVariant') ?? 'HomeLayoutVariant.SAGE_MODE';
  const layoutVariantRaw = layoutVariantRawFull.replace(/^HomeLayoutVariant\./, '').trim() || 'SAGE_MODE';
  const layoutVariant = layoutVariantRaw.toLowerCase();

  // Palette
  const paletteBody = extractCallBody(source, 'ShinobiPalette') ?? '';
  const paletteArgs = extractNamedArgMap(paletteBody);
  const paletteTokens: ParsedPalette = {
    backgroundDeep: parseColorValue(paletteArgs.backgroundDeep, '#090A0D'),
    backgroundMid: parseColorValue(paletteArgs.backgroundMid, '#15171C'),
    surfaceGlass: parseColorValue(paletteArgs.surfaceGlass, '#18191E'),
    surfaceGlassElevated: parseColorValue(paletteArgs.surfaceGlassElevated, '#222126'),
    borderHairline: parseColorValue(paletteArgs.borderHairline, 'rgba(245,239,227,0.16)'),
    primaryAccent: parseColorValue(paletteArgs.primaryAccent, '#E05226'),
    secondaryAccent: parseColorValue(paletteArgs.secondaryAccent, '#F0B342'),
    sageAccent: parseColorValue(paletteArgs.sageAccent, '#6B8E6E'),
    textPrimary: parseColorValue(paletteArgs.textPrimary, '#F5EFE3'),
    textSecondary: parseColorValue(paletteArgs.textSecondary, '#CBBFA9'),
    textMuted: parseColorValue(paletteArgs.textMuted, '#8B8477'),
    particlePrimary: parseColorValue(paletteArgs.particlePrimary, '#F0B342'),
    particleSecondary: parseColorValue(paletteArgs.particleSecondary, '#8AB58D'),
  };

  // Greetings
  const greetingsByHour: ParsedGreetingWindow[] = [];
  const greetingRe = /GreetingWindow\s*\(/g;
  let gm: RegExpExecArray | null;
  while ((gm = greetingRe.exec(source)) !== null) {
    const openIdx = source.indexOf('(', gm.index);
    const closeIdx = findMatchingParen(source, openIdx);
    if (closeIdx === -1) continue;
    const gArgs = extractNamedArgMap(source.slice(openIdx + 1, closeIdx));
    greetingsByHour.push({
      startHourInclusive: parseInt(gArgs.startHourInclusive ?? '0', 10),
      endHourExclusive: parseInt(gArgs.endHourExclusive ?? '24', 10),
      line: evalKotlinStringExpr(gArgs.line ?? '""', constants),
      subline: evalKotlinStringExpr(gArgs.subline ?? '""', constants),
    });
  }

  // Motivational quotes (falls back to this pack's own greeting lines for future packs omitting the override)
  const rawQuotesExpr = extractOverrideProp(source, 'motivationalQuotes');
  const parsedQuotes: string[] = [];
  if (rawQuotesExpr) {
    const listBody = extractCallBody(rawQuotesExpr, 'listOf');
    if (listBody) {
      for (const item of splitTopLevelArgs(listBody)) {
        const q = evalKotlinStringExpr(item, constants).trim();
        if (q) parsedQuotes.push(q);
      }
    }
  }
  const motivationalQuotes =
    parsedQuotes.length > 0
      ? parsedQuotes
      : Array.from(new Set(greetingsByHour.map((g) => g.line.trim()).filter(Boolean)));

  // Specs
  const clockArgs = extractNamedArgMap(extractCallBody(source, 'ShinobiClockSpec') ?? '');
  const widgetArgs = extractNamedArgMap(extractCallBody(source, 'ShinobiWidgetSpec') ?? '');
  const drawerArgs = extractNamedArgMap(extractCallBody(source, 'ShinobiDrawerSpec') ?? '');
  const motionArgs = extractNamedArgMap(extractCallBody(source, 'ShinobiMotionSpec') ?? '');

  // Assets
  const assetArgs = extractNamedArgMap(extractCallBody(source, 'ShinobiAssetSpec') ?? '');
  const homeWallpaperAsset = normalizeSlash(evalKotlinStringExpr(assetArgs.homeWallpaperAssetPath ?? '', constants));
  const cutoutAsset = normalizeSlash(evalKotlinStringExpr(assetArgs.heroCharacterCutoutAssetPath ?? '', constants));
  const heroAsset = normalizeSlash(evalKotlinStringExpr(assetArgs.themePreviewHeroAssetPath ?? '', constants));
  const previewWallpaperAsset = normalizeSlash(evalKotlinStringExpr(assetArgs.themePreviewWallpaperAssetPath ?? '', constants));
  const iconsAsset = normalizeSlash(evalKotlinStringExpr(assetArgs.themePreviewIconsAssetPath ?? '', constants));
  const brandEmblemDrawable = (assetArgs.brandEmblemDrawable ?? '').replace(/^R\.drawable\./, '').trim();

  const verifiedSet = new Set<string>();
  const missingSet = new Set<string>();

  const expectedAssets = {
    discoverHero: heroAsset,
    coverPortrait: cutoutAsset,
    detailHero: heroAsset,
    homeWallpaper: homeWallpaperAsset,
    characterCutout: cutoutAsset,
    previewWallpaper: previewWallpaperAsset || homeWallpaperAsset,
    iconsShowcase: iconsAsset || heroAsset,
  };

  const artworkUrls = {
    discoverHero: extractAssetUrl(assetsRoot, expectedAssets.discoverHero, id, diagnostics, verifiedSet, missingSet, 'discoverHero'),
    coverPortrait: extractAssetUrl(assetsRoot, expectedAssets.coverPortrait, id, diagnostics, verifiedSet, missingSet, 'coverPortrait'),
    detailHero: extractAssetUrl(assetsRoot, expectedAssets.detailHero, id, diagnostics, verifiedSet, missingSet, 'detailHero'),
    homeWallpaper: extractAssetUrl(assetsRoot, expectedAssets.homeWallpaper, id, diagnostics, verifiedSet, missingSet, 'homeWallpaper'),
    characterCutout: extractAssetUrl(assetsRoot, expectedAssets.characterCutout, id, diagnostics, verifiedSet, missingSet, 'characterCutout'),
    previewWallpaper: extractAssetUrl(assetsRoot, expectedAssets.previewWallpaper, id, diagnostics, verifiedSet, missingSet, 'previewWallpaper'),
    iconsShowcase: extractAssetUrl(assetsRoot, expectedAssets.iconsShowcase, id, diagnostics, verifiedSet, missingSet, 'iconsShowcase'),
  };

  const expectedExtraAssets: Record<string, string> = {};
  const extraAssets: Record<string, string | null> = {};
  for (const [constName, assetPath] of Object.entries(extraAssetConstants)) {
    const key = constName
      .replace(/_ASSET_PATH$/, '')
      .toLowerCase()
      .replace(/_([a-z])/g, (_, ch: string) => ch.toUpperCase());
    expectedExtraAssets[key] = assetPath;
    extraAssets[key] = extractAssetUrl(assetsRoot, assetPath, id, diagnostics, verifiedSet, missingSet, key);
  }

  // Shortcut emblems
  const emblems: ParsedEmblemSpec[] = [];
  const shortcutEntryRe = /HomeShortcutType\.([A-Z_]+)\s+to\s+ShortcutVisualSpec\s*\(/g;
  let sm: RegExpExecArray | null;
  while ((sm = shortcutEntryRe.exec(source)) !== null) {
    const slotKey = sm[1];
    const openIdx = source.indexOf('(', sm.index);
    const closeIdx = findMatchingParen(source, openIdx);
    if (closeIdx === -1) continue;
    const sArgs = extractNamedArgMap(source.slice(openIdx + 1, closeIdx));
    const emblemDrawable = (sArgs.emblemDrawable ?? '').replace(/^R\.drawable\./, '').trim();
    const label = evalKotlinStringExpr(sArgs.symbolLabel ?? `"${slotKey}"`, constants);
    const { role, hex } = resolveColorRole(paletteTokens, sArgs.tintColorRole ?? 'AccentRole.PRIMARY');
    const rawArtPath = sArgs.characterArtAssetPath
      ? normalizeSlash(evalKotlinStringExpr(sArgs.characterArtAssetPath, constants))
      : null;
    emblems.push({
      slot: slotKey.toLowerCase(),
      label,
      key: mapDrawableToEmblemKey(emblemDrawable, slotKey),
      color: hex,
      colorRole: role,
      assetPath: rawArtPath || null,
    });
  }

  const palette = [
    { name: 'Background', hex: paletteTokens.backgroundDeep },
    { name: 'Primary', hex: paletteTokens.primaryAccent },
    { name: 'Secondary', hex: paletteTokens.secondaryAccent },
    { name: 'Accent', hex: paletteTokens.sageAccent },
    { name: 'Foreground', hex: paletteTokens.textPrimary },
  ];

  const hashInput = JSON.stringify({
    id,
    collectionId,
    character,
    transformation,
    editionTitle,
    tagline,
    description,
    layoutVariant,
    paletteTokens,
    greetingsByHour,
    motivationalQuotes,
    expectedAssets,
    expectedExtraAssets,
    artworkUrls,
    extraAssets,
    emblems,
  });
  const contentHash = crypto.createHash('sha256').update(hashInput).digest('hex').slice(0, 12);

  return {
    objectName,
    sourceFile: normalizeSlash(workspaceRoot ? path.relative(workspaceRoot, filePath) : filePath),
    id,
    collectionId,
    collectionName,
    character,
    transformation,
    editionTitle,
    tagline,
    description,
    layoutVariant,
    layoutVariantRaw,
    primaryAccent: paletteTokens.primaryAccent,
    secondaryAccent: paletteTokens.secondaryAccent,
    tertiaryAccent: paletteTokens.sageAccent,
    paletteTokens,
    palette,
    greetingsByHour,
    motivationalQuotes,
    clockSpec: {
      hourColorRole: (clockArgs.hourColorRole ?? 'AccentRole.TEXT_PRIMARY').replace(/^AccentRole\./, ''),
      minuteColorRole: (clockArgs.minuteColorRole ?? 'AccentRole.SECONDARY').replace(/^AccentRole\./, ''),
      letterSpacingSp: parseFloatValue(clockArgs.letterSpacingSp, -1.6),
      dividerEmblem: parseBoolValue(clockArgs.dividerEmblem, true),
    },
    widgetSpec: {
      cornerRadiusDp: parseFloatValue(widgetArgs.cornerRadiusDp, 18),
      glassAlpha: parseFloatValue(widgetArgs.glassAlpha, 0.72),
      borderAlpha: parseFloatValue(widgetArgs.borderAlpha, 0.24),
      useWarmTopScrim: parseBoolValue(widgetArgs.useWarmTopScrim, false),
    },
    drawerSpec: {
      sheetCornerRadiusDp: parseFloatValue(drawerArgs.sheetCornerRadiusDp, 24),
      backdropScrimAlpha: parseFloatValue(drawerArgs.backdropScrimAlpha, 0.86),
      searchPlaceholder: evalKotlinStringExpr(drawerArgs.searchPlaceholder ?? '"Search installed apps..."', constants),
    },
    motionSpec: {
      particleDriftSpeed: parseFloatValue(motionArgs.particleDriftSpeed, 0.35),
      particleSizeMinDp: parseFloatValue(motionArgs.particleSizeMinDp, 1.5),
      particleSizeMaxDp: parseFloatValue(motionArgs.particleSizeMaxDp, 4.0),
      drawerSpringDamping: parseFloatValue(motionArgs.drawerSpringDamping, 0.82),
      onboardingFadeMillis: Math.round(parseFloatValue(motionArgs.onboardingFadeMillis, 500)),
    },
    brandEmblemDrawable,
    artworkUrls,
    expectedAssets,
    extraAssets,
    expectedExtraAssets,
    assetStatus: {
      missing: Array.from(missingSet).sort(),
      verified: Array.from(verifiedSet).sort(),
      isComplete: missingSet.size === 0,
    },
    emblems,
    contentHash,
  };
}

function locatePackFile(packsDir: string, objectName: string): string | null {
  const direct = path.join(packsDir, `${objectName}.kt`);
  if (fs.existsSync(direct)) return direct;
  if (!fs.existsSync(packsDir)) return null;
  for (const entry of fs.readdirSync(packsDir)) {
    if (!entry.endsWith('.kt')) continue;
    const candidate = path.join(packsDir, entry);
    const content = fs.readFileSync(candidate, 'utf8');
    if (new RegExp(`\\bobject\\s+${objectName}\\b`).test(content)) {
      return candidate;
    }
  }
  return null;
}

/**
 * Parses ThemePackRegistry.kt + all referenced pack Kotlin files + checks asset presence on disk.
 * Can be run against any workspace root (including temporary fixtures in tests).
 */
export function buildSyncedThemeRegistry(options?: {
  workspaceRoot?: string;
  androidThemeDir?: string;
  androidAssetsDir?: string;
}): SyncedThemeRegistry {
  const workspaceRoot = options?.workspaceRoot ?? process.cwd();
  const themeDir = path.resolve(workspaceRoot, options?.androidThemeDir ?? DEFAULT_ANDROID_THEME_DIR);
  const assetsRoot = path.resolve(workspaceRoot, options?.androidAssetsDir ?? DEFAULT_ANDROID_ASSETS_DIR);
  const registryPath = path.join(themeDir, 'ThemePackRegistry.kt');
  const packsDir = path.join(themeDir, 'packs');

  if (!fs.existsSync(registryPath)) {
    throw new Error(`ThemePackRegistry.kt not found at ${registryPath}`);
  }

  const diagnostics: SyncDiagnostic[] = [];
  const registrySource = stripComments(fs.readFileSync(registryPath, 'utf8'));

  // Parse availablePacks list order from ThemePackRegistry.kt
  const availablePacksMatch = registrySource.match(/val\s+availablePacks[\s\S]*?listOf\s*\(([\s\S]*?)\)/);
  if (!availablePacksMatch) {
    throw new Error(`Could not find val availablePacks = listOf(...) in ${registryPath}`);
  }
  const packObjectNames = splitTopLevelArgs(availablePacksMatch[1]).map((s) => s.trim()).filter(Boolean);

  // Parse defaultPack object name
  const defaultPackMatch = registrySource.match(/val\s+defaultPack[^=]*=\s*([A-Za-z_][A-Za-z0-9_]*)/);
  const defaultPackObjectName = defaultPackMatch ? defaultPackMatch[1].trim() : packObjectNames[0];

  const packs: ParsedThemePack[] = [];
  const packByObjectName = new Map<string, ParsedThemePack>();
  const seenThemeIds = new Set<string>();

  for (const objectName of packObjectNames) {
    const packFile = locatePackFile(packsDir, objectName);
    if (!packFile) {
      diagnostics.push({
        level: 'error',
        code: 'MISSING_PACK_SOURCE',
        message: `ThemePackRegistry references "${objectName}" but no matching Kotlin file exists in ${packsDir}`,
      });
      continue;
    }
    const parsed = parseThemePackKotlin(packFile, objectName, assetsRoot, diagnostics, workspaceRoot);
    if (seenThemeIds.has(parsed.id)) {
      diagnostics.push({
        level: 'error',
        code: 'DUPLICATE_THEME_ID',
        themeId: parsed.id,
        message: `Duplicate themeId "${parsed.id}" declared by ${objectName}`,
      });
      continue;
    }
    seenThemeIds.add(parsed.id);
    packs.push(parsed);
    packByObjectName.set(objectName, parsed);
  }

  const defaultPackId = packByObjectName.get(defaultPackObjectName)?.id ?? packs[0]?.id ?? '';

  // Parse collections from ThemePackRegistry.kt
  const collections: ParsedAnimeCollection[] = [];
  const collectionsBlockMatch = registrySource.match(/val\s+collections[\s\S]*?listOf\s*\(/);
  if (collectionsBlockMatch && collectionsBlockMatch.index !== undefined) {
    const openIdx = registrySource.indexOf('(', collectionsBlockMatch.index);
    const closeIdx = findMatchingParen(registrySource, openIdx);
    if (closeIdx !== -1) {
      const colBody = registrySource.slice(openIdx + 1, closeIdx);
      const colRe = /AnimeCollection\s*\(/g;
      let cm: RegExpExecArray | null;
      while ((cm = colRe.exec(colBody)) !== null) {
        const cOpen = colBody.indexOf('(', cm.index);
        const cClose = findMatchingParen(colBody, cOpen);
        if (cClose === -1) continue;
        const cArgs = extractNamedArgMap(colBody.slice(cOpen + 1, cClose));
        const colId = evalKotlinStringExpr(cArgs.id ?? '""', {});
        const colName = evalKotlinStringExpr(cArgs.name ?? '""', {});
        const colSubtitle = evalKotlinStringExpr(cArgs.subtitle ?? '""', {});
        const declaredAvailable = parseBoolValue(cArgs.isAvailable, false);
        const matchingPacks = packs.filter(
          (p) => p.collectionId.toLowerCase() === colId.toLowerCase()
        );
        const accentRaw = cArgs.accentHex ?? '0xFFD9A648';
        const accentHex = kotlinColorToCss(accentRaw);

        // Resolve previewAssetPath like ItachiUchihaPack.assets.themePreviewHeroAssetPath
        let previewAssetPath: string | null = null;
        let previewAssetUrl: string | null = null;
        if (cArgs.previewAssetPath) {
          const refMatch = cArgs.previewAssetPath.match(/^([A-Za-z_][A-Za-z0-9_]*)\.assets\.([A-Za-z_][A-Za-z0-9_]*)$/);
          if (refMatch) {
            const refPack = packByObjectName.get(refMatch[1]);
            if (refPack) {
              const field = refMatch[2];
              if (field === 'themePreviewHeroAssetPath') {
                previewAssetPath = refPack.expectedAssets.detailHero;
                previewAssetUrl = refPack.artworkUrls.detailHero;
              } else if (field === 'homeWallpaperAssetPath') {
                previewAssetPath = refPack.expectedAssets.homeWallpaper;
                previewAssetUrl = refPack.artworkUrls.homeWallpaper;
              } else if (field === 'heroCharacterCutoutAssetPath') {
                previewAssetPath = refPack.expectedAssets.characterCutout;
                previewAssetUrl = refPack.artworkUrls.characterCutout;
              }
            }
          } else {
            const literal = normalizeSlash(evalKotlinStringExpr(cArgs.previewAssetPath, {}));
            if (literal) {
              previewAssetPath = literal;
              const full = path.join(assetsRoot, literal);
              if (fs.existsSync(full)) {
                const stamp = Math.floor(fs.statSync(full).mtimeMs).toString(36);
                previewAssetUrl = `${ASSET_URL_PREFIX}/${literal}?v=${stamp}`;
              }
            }
          }
        }
        if (!previewAssetUrl && matchingPacks[0]) {
          previewAssetPath = matchingPacks[0].expectedAssets.detailHero;
          previewAssetUrl = matchingPacks[0].artworkUrls.detailHero;
        }

        collections.push({
          id: colId,
          name: colName,
          subtitle: colSubtitle,
          isAvailable: declaredAvailable && matchingPacks.length > 0,
          packCount: matchingPacks.length,
          accent: accentHex,
          previewAssetPath,
          previewAssetUrl,
        });
      }
    }
  }

  // Ensure any registered pack whose collectionId wasn't explicitly listed still gets discovered automatically
  const knownColIds = new Set(collections.map((c) => c.id.toLowerCase()));
  for (const pack of packs) {
    if (!knownColIds.has(pack.collectionId.toLowerCase())) {
      knownColIds.add(pack.collectionId.toLowerCase());
      collections.unshift({
        id: pack.collectionId,
        name: pack.collectionName,
        subtitle: pack.transformation,
        isAvailable: true,
        packCount: packs.filter((p) => p.collectionId.toLowerCase() === pack.collectionId.toLowerCase()).length,
        accent: pack.primaryAccent,
        previewAssetPath: pack.expectedAssets.detailHero,
        previewAssetUrl: pack.artworkUrls.detailHero,
      });
    }
  }

  // Parse central WallpaperRegistry.kt (if present) so AI Studio preview stays in lockstep
  const wallpapers = parseWallpaperRegistryKotlin(
    path.resolve(workspaceRoot, DEFAULT_ANDROID_WALLPAPER_REGISTRY),
    assetsRoot,
    diagnostics
  );

  const registryHash = crypto
    .createHash('sha256')
    .update(JSON.stringify({ defaultPackId, collections, packs, wallpapers, diagnostics }))
    .digest('hex')
    .slice(0, 12);

  return {
    schemaVersion: 1,
    sourceRoot: DEFAULT_ANDROID_THEME_DIR,
    registryHash,
    defaultPackId,
    collections,
    packs,
    wallpapers,
    diagnostics,
  };
}

function parseWallpaperRegistryKotlin(
  wallpaperRegistryPath: string,
  assetsRoot: string,
  diagnostics: SyncDiagnostic[]
): ParsedWallpaperItem[] {
  if (!fs.existsSync(wallpaperRegistryPath)) {
    return [];
  }
  const source = stripComments(fs.readFileSync(wallpaperRegistryPath, 'utf8'));
  const listMatch = source.match(/val\s+allWallpapers[\s\S]*?listOf\s*\(/);
  if (!listMatch || listMatch.index === undefined) {
    diagnostics.push({
      level: 'warning',
      code: 'WALLPAPER_REGISTRY_EMPTY',
      message: `Could not locate val allWallpapers = listOf(...) in ${wallpaperRegistryPath}`,
    });
    return [];
  }

  const openIdx = source.indexOf('(', listMatch.index);
  const closeIdx = findMatchingParen(source, openIdx);
  if (closeIdx === -1) return [];

  const body = source.slice(openIdx + 1, closeIdx);
  const items: ParsedWallpaperItem[] = [];
  const seenIds = new Set<string>();
  const seenStaticPaths = new Set<string>();
  const itemRe = /WallpaperItem\s*\(/g;
  let m: RegExpExecArray | null;

  while ((m = itemRe.exec(body)) !== null) {
    const iOpen = body.indexOf('(', m.index);
    const iClose = findMatchingParen(body, iOpen);
    if (iClose === -1) continue;
    const args = extractNamedArgMap(body.slice(iOpen + 1, iClose));

    const id = evalKotlinStringExpr(args.id ?? '""', {});
    if (!id) continue;
    if (seenIds.has(id)) {
      diagnostics.push({
        level: 'error',
        code: 'DUPLICATE_WALLPAPER_ID',
        message: `Duplicate wallpaper ID "${id}" in WallpaperRegistry.kt`,
      });
      continue;
    }
    seenIds.add(id);

    const rawType = (args.type ?? 'WallpaperType.STATIC').trim();
    const type: 'static' | 'live' = rawType.endsWith('LIVE') ? 'live' : 'static';

    const rawAspect = (args.aspect ?? 'WallpaperAspect.PORTRAIT').trim();
    const aspect: 'portrait' | 'widescreen' = rawAspect.endsWith('WIDESCREEN') ? 'widescreen' : 'portrait';

    const rawStatus = (args.implementationStatus ?? 'WallpaperImplementationStatus.BUNDLED_STATIC').trim();
    const implementationStatus: ParsedWallpaperItem['implementationStatus'] = rawStatus.endsWith(
      'SYSTEM_LIVE_WALLPAPER'
    )
      ? 'system_live_wallpaper'
      : rawStatus.endsWith('IN_APP_ANIMATED_BACKDROP')
        ? 'in_app_animated_backdrop'
        : 'bundled_static';

    const assetPath = normalizeSlash(evalKotlinStringExpr(args.assetPath ?? '""', {}));
    const previewAssetPath = normalizeSlash(evalKotlinStringExpr(args.previewAssetPath ?? args.assetPath ?? '""', {}));

    if (type === 'static' && assetPath) {
      if (seenStaticPaths.has(assetPath)) {
        diagnostics.push({
          level: 'error',
          code: 'DUPLICATE_STATIC_WALLPAPER_ASSET',
          assetPath,
          message: `Static wallpaper "${id}" duplicates asset path "${assetPath}"`,
        });
      }
      seenStaticPaths.add(assetPath);
    }

    const resolveUrl = (rel: string): string | null => {
      if (!rel) return null;
      const full = path.join(assetsRoot, rel);
      if (!fs.existsSync(full) || !fs.statSync(full).isFile()) {
        diagnostics.push({
          level: 'error',
          code: 'MISSING_WALLPAPER_ASSET',
          assetPath: rel,
          message: `Wallpaper "${id}" references missing file "${rel}"`,
        });
        return null;
      }
      const stamp = Math.floor(fs.statSync(full).mtimeMs).toString(36);
      return `${ASSET_URL_PREFIX}/${rel}?v=${stamp}`;
    };

    const assetUrl = resolveUrl(assetPath);
    const previewAssetUrl = previewAssetPath === assetPath ? assetUrl : resolveUrl(previewAssetPath);

    const motionSummary =
      args.motionSummary && args.motionSummary.trim() !== 'null'
        ? evalKotlinStringExpr(args.motionSummary, {})
        : null;

    const liveServiceClassName =
      args.liveServiceClassName && args.liveServiceClassName.trim() !== 'null'
        ? evalKotlinStringExpr(args.liveServiceClassName, {})
        : null;

    items.push({
      id,
      title: evalKotlinStringExpr(args.title ?? '""', {}),
      subtitle: evalKotlinStringExpr(args.subtitle ?? '""', {}),
      characterKey: evalKotlinStringExpr(args.characterKey ?? '""', {}),
      characterName: evalKotlinStringExpr(args.characterName ?? '""', {}),
      transformation: evalKotlinStringExpr(args.transformation ?? '""', {}),
      collectionId: evalKotlinStringExpr(args.collectionId ?? '""', {}),
      themeId: evalKotlinStringExpr(args.themeId ?? '""', {}),
      type,
      aspect,
      assetPath,
      assetUrl,
      previewAssetPath,
      previewAssetUrl,
      dimensionsLabel: evalKotlinStringExpr(args.dimensionsLabel ?? '""', {}),
      implementationStatus,
      supportedTargets: ['home', 'lock', 'both'],
      motionSummary,
      liveServiceClassName,
      isFeatured: parseBoolValue(args.isFeatured, false),
      isRecentlyAdded: parseBoolValue(args.isRecentlyAdded, false),
      accentHex: kotlinColorToCss(args.accentHex ?? '0xFFE85A24'),
    });
  }

  return items;
}

export function renderGeneratedThemesModule(registry: SyncedThemeRegistry): string {
  const json = (v: unknown) => JSON.stringify(v, null, 2);
  return `/* eslint-disable */
/**
 * AUTO-GENERATED FILE — DO NOT EDIT MANUALLY.
 *
 * Single source of truth generated directly from:
 *   - android/app/src/main/java/com/shinobi/launcher/theme/ThemePackRegistry.kt
 *   - android/app/src/main/java/com/shinobi/launcher/theme/packs/*.kt
 *   - android/app/src/main/java/com/shinobi/launcher/core/data/WallpaperRegistry.kt
 *   - android/app/src/main/assets/themes/**
 *
 * Regenerated automatically by Vite (dev & build) and \`npm run sync:themes\`.
 */

import type {
  AnimeCollection,
  ThemePackItem,
  ThemeSyncDiagnostic,
  WallpaperItem,
} from './themeTypes';

export const GENERATED_REGISTRY_META = ${json({
    schemaVersion: registry.schemaVersion,
    sourceRoot: registry.sourceRoot,
    registryHash: registry.registryHash,
    packCount: registry.packs.length,
    collectionCount: registry.collections.length,
    wallpaperCount: registry.wallpapers.length,
  })} as const;

export const GENERATED_DEFAULT_PACK_ID: string = ${json(registry.defaultPackId)};

export const GENERATED_SYNC_DIAGNOSTICS: ThemeSyncDiagnostic[] = ${json(registry.diagnostics)};

export const GENERATED_ANIME_COLLECTIONS: AnimeCollection[] = ${json(registry.collections)};

export const GENERATED_THEME_PACKS: ThemePackItem[] = ${json(registry.packs)};

export const GENERATED_WALLPAPERS: WallpaperItem[] = ${json(registry.wallpapers)};
`;
}

export function syncThemesToDisk(options?: {
  workspaceRoot?: string;
  outputFile?: string;
}): { registry: SyncedThemeRegistry; changed: boolean; outputPath: string } {
  const workspaceRoot = options?.workspaceRoot ?? process.cwd();
  const outputPath = path.resolve(workspaceRoot, options?.outputFile ?? 'src/data/generatedThemes.ts');
  const registry = buildSyncedThemeRegistry({ workspaceRoot });
  const content = renderGeneratedThemesModule(registry);

  fs.mkdirSync(path.dirname(outputPath), { recursive: true });
  const prev = fs.existsSync(outputPath) ? fs.readFileSync(outputPath, 'utf8') : null;
  if (prev === content) {
    return { registry, changed: false, outputPath };
  }
  fs.writeFileSync(outputPath, content, 'utf8');
  return { registry, changed: true, outputPath };
}
