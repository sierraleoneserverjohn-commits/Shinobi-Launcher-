export const MEDIA_ASSETS = {
  sageHeroEdge: '/src/assets/images/sage_hero_edge_1797725411331.jpg',
  sageWallpaperClean: '/src/assets/images/sage_wallpaper_clean_1797725411639.jpg',
  sageIconsShowcase: '/src/assets/images/sage_icons_showcase_1797725412682.jpg',
  sageCloakDetail: '/src/assets/images/sage_cloak_detail_1797725413463.jpg',
  heroDiscover: '/src/assets/images/hero_discover_shinobi_1797720661795.jpg',
  sageBanner: '/src/assets/images/theme_sage_mode_banner_1797720661819.jpg',
  summoningScroll: '/src/assets/images/card_summoning_scroll_1797720662092.jpg',
  valleyDusk: '/src/assets/images/card_valley_dusk_1797720663484.jpg',
} as const;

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
  coverImage: string;
  detailImage: string;
  wallpaperImage: string;
  iconsImage: string;
  bannerImage: string;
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
    character: 'Naruto',
    transformation: 'Sage Mode',
    editionTitle: 'Naruto — Sage Mode Edition',
    tagline: 'Natural energy. Unshakeable focus.',
    description:
      'Dark glass surfaces accented with Sage cloak vermilion, warm senjutsu gold, and Mount Myoboku stone tones.',
    category: 'Naruto',
    status: 'installed',
    releaseNote: 'Version 1 Launch Release',
    coverImage: MEDIA_ASSETS.sageBanner,
    detailImage: MEDIA_ASSETS.sageCloakDetail,
    wallpaperImage: MEDIA_ASSETS.sageWallpaperClean,
    iconsImage: MEDIA_ASSETS.sageIconsShowcase,
    bannerImage: MEDIA_ASSETS.sageHeroEdge,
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

export type CrestMotif = 'orbs' | 'flame' | 'hex' | 'eye' | 'ripple' | 'wing' | 'blade' | 'bolt' | 'fang';

export interface UpcomingEdition {
  id: string;
  character: string;
  transformation: string;
  category: 'Naruto' | 'Uchiha' | 'Legacy';
  accent: string;
  surfaceTop: string;
  motif: CrestMotif;
}

// Roadmap editions represented honestly with unique elemental crests (no reused art, no fake faces).
export const UPCOMING_EDITIONS: UpcomingEdition[] = [
  { id: 'naruto_six_paths', character: 'Naruto', transformation: 'Six Paths', category: 'Naruto', accent: '#E5A93C', surfaceTop: '#2A1F0E', motif: 'orbs' },
  { id: 'naruto_nine_tails', character: 'Naruto', transformation: 'Nine-Tails', category: 'Naruto', accent: '#E04D1F', surfaceTop: '#2E130B', motif: 'flame' },
  { id: 'naruto_hokage', character: 'Naruto', transformation: 'Hokage', category: 'Naruto', accent: '#D97736', surfaceTop: '#26160D', motif: 'hex' },
  { id: 'sasuke_sharingan', character: 'Sasuke', transformation: 'Sharingan', category: 'Uchiha', accent: '#C43737', surfaceTop: '#260D12', motif: 'eye' },
  { id: 'sasuke_rinnegan', character: 'Sasuke', transformation: 'Rinnegan', category: 'Uchiha', accent: '#8F7CC4', surfaceTop: '#1A1429', motif: 'ripple' },
  { id: 'itachi_uchiha', character: 'Itachi', transformation: 'Uchiha', category: 'Uchiha', accent: '#B83434', surfaceTop: '#220B0E', motif: 'wing' },
  { id: 'madara_uchiha', character: 'Madara', transformation: 'Uchiha', category: 'Uchiha', accent: '#9E3232', surfaceTop: '#1F0B0D', motif: 'blade' },
  { id: 'minato_namikaze', character: 'Minato', transformation: 'Namikaze', category: 'Legacy', accent: '#E5C05C', surfaceTop: '#241E0E', motif: 'bolt' },
  { id: 'kakashi_hatake', character: 'Kakashi', transformation: 'Hatake', category: 'Legacy', accent: '#6B8CA6', surfaceTop: '#101A24', motif: 'fang' },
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
