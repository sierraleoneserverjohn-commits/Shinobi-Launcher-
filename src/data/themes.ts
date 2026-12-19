export const MEDIA_ASSETS = {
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
  bannerImage: string;
  palette: Array<{ name: string; hex: string }>;
  emblems: Array<{ label: string; key: 'spiral' | 'scroll' | 'sage' | 'flame' | 'pulse' | 'shuriken' | 'seal'; color: string }>;
}

export const ACTIVE_THEME_PACKS: ThemePackItem[] = [
  {
    id: 'naruto_sage_mode',
    character: 'Naruto',
    transformation: 'Sage Mode',
    editionTitle: 'Naruto — Sage Mode Edition',
    tagline: 'Natural energy. Unshakeable focus.',
    description:
      'Dark frosted glass surfaces accented with Sage cloak vermilion, warm senjutsu gold, and Mount Myoboku moss tones. Crafted for calm portrait clarity and low battery drain.',
    category: 'Naruto',
    status: 'installed',
    releaseNote: 'Version 1 Launch Release',
    coverImage: MEDIA_ASSETS.sageBanner,
    bannerImage: MEDIA_ASSETS.heroDiscover,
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

// Roadmap editions shown honestly as upcoming (not selectable or pretend-installed).
export interface UpcomingEdition {
  id: string;
  character: string;
  transformation: string;
  accent: string;
  backdrop: string;
}

export const UPCOMING_EDITIONS: UpcomingEdition[] = [
  { id: 'naruto_six_paths', character: 'Naruto', transformation: 'Six Paths', accent: '#E5A93C', backdrop: 'from-[#2A1F0E] via-[#131214] to-[#090A0D]' },
  { id: 'naruto_nine_tails', character: 'Naruto', transformation: 'Nine-Tails', accent: '#E04D1F', backdrop: 'from-[#2E130B] via-[#141010] to-[#090A0D]' },
  { id: 'naruto_hokage', character: 'Naruto', transformation: 'Hokage', accent: '#D97736', backdrop: 'from-[#26160D] via-[#121114] to-[#090A0D]' },
  { id: 'sasuke_sharingan', character: 'Sasuke', transformation: 'Sharingan', accent: '#C43737', backdrop: 'from-[#260D12] via-[#131116] to-[#090A0D]' },
  { id: 'sasuke_rinnegan', character: 'Sasuke', transformation: 'Rinnegan', accent: '#7B68A6', backdrop: 'from-[#191426] via-[#111116] to-[#090A0D]' },
  { id: 'itachi_uchiha', character: 'Itachi', transformation: 'Uchiha', accent: '#B83434', backdrop: 'from-[#220B0E] via-[#111013] to-[#090A0D]' },
  { id: 'madara_uchiha', character: 'Madara', transformation: 'Uchiha', accent: '#9E3232', backdrop: 'from-[#1F0B0D] via-[#101012] to-[#090A0D]' },
  { id: 'minato_namikaze', character: 'Minato', transformation: 'Namikaze', accent: '#E5C05C', backdrop: 'from-[#241E0E] via-[#111216] to-[#090A0D]' },
  { id: 'kakashi_hatake', character: 'Kakashi', transformation: 'Hatake', accent: '#6B8CA6', backdrop: 'from-[#101A24] via-[#101216] to-[#090A0D]' },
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
