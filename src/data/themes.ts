/**
 * Theme Pack & Asset Registry for the Shinobi Launcher visual preview.
 *
 * COPYRIGHT & IDENTITY POLICY:
 * - No generic anime stand-ins, anonymous shinobi, landscapes, or scrolls are
 *   assigned to Naruto Shippuden character placements.
 * - Every artwork slot below maps 1:1 to android/app/src/main/assets/asset_manifest.json.
 * - Set an artworkUrl only after placing a properly licensed / owner-supplied
 *   image depicting the exact named character and transformation.
 */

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

export interface ThemePackItem {
  id: string;
  character: string;
  transformation: string;
  editionTitle: string;
  tagline: string;
  description: string;
  category: 'Naruto' | 'Uchiha' | 'Legacy';
  status: 'installed' | 'upcoming';
  releaseNote: string;
  artworkUrls: ThemeArtworkMap;
  expectedAssets: ThemeExpectedFiles;
  palette: Array<{ name: string; hex: string }>;
  emblems: Array<{
    label: string;
    key: 'spiral' | 'scroll' | 'sage' | 'flame' | 'pulse' | 'shuriken' | 'seal';
    color: string;
  }>;
}

export const ACTIVE_THEME_PACKS: ThemePackItem[] = [
  {
    id: 'naruto_sage_mode',
    character: 'Naruto Uzumaki',
    transformation: 'Sage Mode',
    editionTitle: 'Naruto Uzumaki — Sage Mode Edition',
    tagline: 'Natural energy. Unshakeable focus.',
    description:
      'Dark glass surfaces accented with Sage cloak vermilion, warm senjutsu gold, and Mount Myoboku stone tones.',
    category: 'Naruto',
    status: 'installed',
    releaseNote: 'Version 1 Launch Release',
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
      { name: 'Chakra Orange', hex: '#E85A24' },
      { name: 'Senjutsu Gold', hex: '#D9A648' },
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
];

export type CrestMotif = 'orbs' | 'flame' | 'hex' | 'eye' | 'star' | 'ripple' | 'wing' | 'blade' | 'bolt' | 'fang';

export interface UpcomingEdition {
  id: string;
  character: string;
  transformation: string;
  category: 'Naruto' | 'Uchiha' | 'Legacy';
  accent: string;
  surfaceTop: string;
  motif: CrestMotif;
  expectedDirectory: string;
  artworkUrl: string | null;
}

// All 10 planned future editions matching android/app/src/main/assets/asset_manifest.json 1:1.
// No reused art, no generic landscapes, and no unverified character images.
export const UPCOMING_EDITIONS: UpcomingEdition[] = [
  { id: 'naruto_six_paths', character: 'Naruto Uzumaki', transformation: 'Six Paths Sage Mode', category: 'Naruto', accent: '#E5A93C', surfaceTop: '#2A1F0E', motif: 'orbs', expectedDirectory: 'naruto_six_paths/', artworkUrl: null },
  { id: 'naruto_kurama', character: 'Naruto Uzumaki', transformation: 'Nine-Tails / Kurama Mode', category: 'Naruto', accent: '#E04D1F', surfaceTop: '#2E130B', motif: 'flame', expectedDirectory: 'naruto_kurama/', artworkUrl: null },
  { id: 'naruto_hokage', character: 'Naruto Uzumaki', transformation: 'Hokage', category: 'Naruto', accent: '#D97736', surfaceTop: '#26160D', motif: 'hex', expectedDirectory: 'naruto_hokage/', artworkUrl: null },
  { id: 'sasuke_sharingan', character: 'Sasuke Uchiha', transformation: 'Sharingan', category: 'Uchiha', accent: '#C43737', surfaceTop: '#260D12', motif: 'eye', expectedDirectory: 'sasuke_sharingan/', artworkUrl: null },
  { id: 'sasuke_ems', character: 'Sasuke Uchiha', transformation: 'Eternal Mangekyo Sharingan', category: 'Uchiha', accent: '#B8344B', surfaceTop: '#240E15', motif: 'star', expectedDirectory: 'sasuke_ems/', artworkUrl: null },
  { id: 'sasuke_rinnegan', character: 'Sasuke Uchiha', transformation: 'Rinnegan', category: 'Uchiha', accent: '#8F7CC4', surfaceTop: '#1A1429', motif: 'ripple', expectedDirectory: 'sasuke_rinnegan/', artworkUrl: null },
  { id: 'madara_ten_tails', character: 'Madara Uchiha', transformation: 'Ten-Tails', category: 'Uchiha', accent: '#9E3232', surfaceTop: '#1F0B0D', motif: 'blade', expectedDirectory: 'madara_ten_tails/', artworkUrl: null },
  { id: 'itachi_akatsuki', character: 'Itachi Uchiha', transformation: 'Akatsuki', category: 'Uchiha', accent: '#B83434', surfaceTop: '#220B0E', motif: 'wing', expectedDirectory: 'itachi_akatsuki/', artworkUrl: null },
  { id: 'minato_yellow_flash', character: 'Minato Namikaze', transformation: 'Yellow Flash', category: 'Legacy', accent: '#E5C05C', surfaceTop: '#241E0E', motif: 'bolt', expectedDirectory: 'minato_yellow_flash/', artworkUrl: null },
  { id: 'kakashi_hatake', character: 'Kakashi Hatake', transformation: 'Copy Ninja', category: 'Legacy', accent: '#6B8CA6', surfaceTop: '#101A24', motif: 'fang', expectedDirectory: 'kakashi_hatake/', artworkUrl: null },
];

export type ClockStyle = 'stacked' | 'inline' | 'compact';
export type IconSize = 'compact' | 'standard' | 'large';
export type DrawerAppearance = 'glass' | 'sage' | 'solid';
export type AnimationIntensity = 'off' | 'subtle' | 'balanced' | 'cinematic';

export interface AppSettings {
  clockStyle: ClockStyle;
  use24Hour: boolean;
  iconSize: IconSize;
  drawerColumns: 3 | 4 | 5;
  drawerAppearance: DrawerAppearance;
  showMusicWidget: boolean;
  showDateWidget: boolean;
  showBatteryWidget: boolean;
  showGreeting: boolean;
  animationIntensity: AnimationIntensity;
  batterySaver: boolean;
  wifiOnlyDownloads: boolean;
  autoCheckUpdates: boolean;
  notifyNewPacks: boolean;
}

export const DEFAULT_SETTINGS: AppSettings = {
  clockStyle: 'stacked',
  use24Hour: false,
  iconSize: 'standard',
  drawerColumns: 4,
  drawerAppearance: 'glass',
  showMusicWidget: true,
  showDateWidget: true,
  showBatteryWidget: true,
  showGreeting: true,
  animationIntensity: 'balanced',
  batterySaver: false,
  wifiOnlyDownloads: true,
  autoCheckUpdates: false,
  notifyNewPacks: true,
};
