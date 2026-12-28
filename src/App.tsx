import { useCallback, useEffect, useState } from 'react';
import {
  BatteryCharging,
  Compass,
  Grid,
  Home,
  Image,
  Palette,
  RotateCcw,
  Settings,
  SlidersHorizontal,
  Smartphone,
  X,
  Bookmark,
  Play,
  Info,
} from 'lucide-react';
import {
  ACTIVE_THEME_PACKS,
  ANIME_COLLECTIONS,
  DEFAULT_PACK_ID,
  DEFAULT_SETTINGS,
  WALLPAPER_REGISTRY,
  resolveThemePackStrict,
  type ClockStyle,
  type DemoAppEntry,
  type DockStyle,
  type HomeCardSlotConfig,
  type IconSize,
  type LauncherSettings,
  type OrbitSlotConfig,
  type PageTransition,
  type ThemePreferencesSnapshot,
} from './data/themes';
import PhoneFrame from './components/PhoneFrame';
import BottomNav, { type NavTab } from './components/BottomNav';
import SplashScreen from './components/SplashScreen';
import ThemeMissingState from './components/ThemeMissingState';
import DiscoverScreen from './screens/DiscoverScreen';
import ThemesScreen from './screens/ThemesScreen';
import WallpaperCenterScreen from './screens/WallpaperCenterScreen';
import WallpaperPreviewScreen from './screens/WallpaperPreviewScreen';
import SavedScreen from './screens/SavedScreen';
import SettingsScreen from './screens/SettingsScreen';
import ThemeDetailScreen from './screens/ThemeDetailScreen';
import LauncherHomePreview from './screens/LauncherHomePreview';

type ViewMode =
  | { kind: 'splash' }
  | { kind: 'home'; previewOverlay: boolean }
  | { kind: 'hub'; tab: NavTab }
  | { kind: 'detail'; packId: string }
  | { kind: 'wallpaper_preview'; wallpaperId: string };

const STORAGE_KEYS = {
  settings: 'shinobi_preview_v2_settings',
  saved: 'shinobi_preview_v2_saved',
  recent: 'shinobi_preview_v2_recent',
  defaultHome: 'shinobi_preview_v2_default_home',
  activeTheme: 'shinobi_preview_v2_active_theme',
  themeSnapshots: 'shinobi_preview_v2_theme_snapshots',
  favoriteWallpapers: 'shinobi_preview_v2_favorite_wallpapers',
  recentlyViewedWallpapers: 'shinobi_preview_v2_recent_wallpapers',
} as const;

function readStorage<T>(key: string, fallback: T): T {
  try {
    const raw = window.localStorage.getItem(key);
    return raw ? (JSON.parse(raw) as T) : fallback;
  } catch {
    return fallback;
  }
}

export default function App() {
  const [settings, setSettings] = useState<LauncherSettings>(() => ({
    ...DEFAULT_SETTINGS,
    ...readStorage<Partial<LauncherSettings>>(STORAGE_KEYS.settings, {}),
  }));
  const [savedIds, setSavedIds] = useState<string[]>(() =>
    readStorage<string[]>(STORAGE_KEYS.saved, [DEFAULT_PACK_ID])
  );
  const [recentIds, setRecentIds] = useState<string[]>(() =>
    readStorage<string[]>(STORAGE_KEYS.recent, [DEFAULT_PACK_ID])
  );
  const [isDefaultHome, setIsDefaultHome] = useState<boolean>(() =>
    readStorage<boolean>(STORAGE_KEYS.defaultHome, true)
  );
  const [activePackId, setActivePackId] = useState<string>(() =>
    readStorage<string>(STORAGE_KEYS.activeTheme, DEFAULT_PACK_ID)
  );
  const [themeSnapshots, setThemeSnapshots] = useState<Record<string, ThemePreferencesSnapshot>>(
    () => readStorage<Record<string, ThemePreferencesSnapshot>>(STORAGE_KEYS.themeSnapshots, {})
  );
  const [favoriteWallpaperIds, setFavoriteWallpaperIds] = useState<string[]>(() =>
    readStorage<string[]>(STORAGE_KEYS.favoriteWallpapers, [])
  );
  const [recentlyViewedWallpaperIds, setRecentlyViewedWallpaperIds] = useState<string[]>(() =>
    readStorage<string[]>(STORAGE_KEYS.recentlyViewedWallpapers, [])
  );
  const [previewPackId, setPreviewPackId] = useState<string | null>(null);
  const [themesFilter, setThemesFilter] = useState<string>('all');

  // Simulated Android system state (browser cannot read hardware battery/ROLE_HOME)
  const [batteryPercent, setBatteryPercent] = useState<number>(84);
  const [isCharging, setIsCharging] = useState<boolean>(true);
  const [customWallpaperUrl, setCustomWallpaperUrl] = useState<string | null>(null);

  // Navigation & interactive phone state
  const [view, setView] = useState<ViewMode>({ kind: 'home', previewOverlay: false });
  const [activePageIndex, setActivePageIndex] = useState<number>(0);
  const [drawerOpen, setDrawerOpen] = useState<boolean>(false);
  const [assigningSlot, setAssigningSlot] = useState<HomeCardSlotConfig | null>(null);
  const [assigningOrbitSlot, setAssigningOrbitSlot] = useState<OrbitSlotConfig | null>(null);
  const [toast, setToast] = useState<string | null>(null);
  const [mobileControlsOpen, setMobileControlsOpen] = useState<boolean>(false);

  const showToast = useCallback((message: string) => {
    setToast(message);
  }, []);

  useEffect(() => {
    if (!toast) return;
    const t = window.setTimeout(() => setToast(null), 2400);
    return () => window.clearTimeout(t);
  }, [toast]);

  useEffect(() => {
    try {
      window.localStorage.setItem(STORAGE_KEYS.settings, JSON.stringify(settings));
    } catch {
      // Ignore storage quota issues
    }
  }, [settings]);

  useEffect(() => {
    try {
      window.localStorage.setItem(STORAGE_KEYS.saved, JSON.stringify(savedIds));
    } catch {
      // Ignore storage quota issues
    }
  }, [savedIds]);

  useEffect(() => {
    try {
      window.localStorage.setItem(STORAGE_KEYS.recent, JSON.stringify(recentIds));
    } catch {
      // Ignore storage quota issues
    }
  }, [recentIds]);

  useEffect(() => {
    try {
      window.localStorage.setItem(STORAGE_KEYS.defaultHome, JSON.stringify(isDefaultHome));
    } catch {
      // Ignore storage quota issues
    }
  }, [isDefaultHome]);

  useEffect(() => {
    try {
      window.localStorage.setItem(STORAGE_KEYS.activeTheme, JSON.stringify(activePackId));
    } catch {
      // Ignore storage quota issues
    }
  }, [activePackId]);

  useEffect(() => {
    try {
      window.localStorage.setItem(STORAGE_KEYS.themeSnapshots, JSON.stringify(themeSnapshots));
    } catch {
      // Ignore storage quota issues
    }
  }, [themeSnapshots]);

  useEffect(() => {
    try {
      window.localStorage.setItem(
        STORAGE_KEYS.favoriteWallpapers,
        JSON.stringify(favoriteWallpaperIds)
      );
    } catch {
      // Ignore storage quota issues
    }
  }, [favoriteWallpaperIds]);

  useEffect(() => {
    try {
      window.localStorage.setItem(
        STORAGE_KEYS.recentlyViewedWallpapers,
        JSON.stringify(recentlyViewedWallpaperIds)
      );
    } catch {
      // Ignore storage quota issues
    }
  }, [recentlyViewedWallpaperIds]);

  const activeResolution = resolveThemePackStrict(ACTIVE_THEME_PACKS, activePackId);
  const displayedHomeResolution = previewPackId
    ? resolveThemePackStrict(ACTIVE_THEME_PACKS, previewPackId)
    : activeResolution;
  const activePack = activeResolution.ok ? activeResolution.pack : null;

  const applyThemeWithSnapshot = useCallback(
    (targetThemeId: string) => {
      const targetResolution = resolveThemePackStrict(ACTIVE_THEME_PACKS, targetThemeId);
      if (!targetResolution.ok) {
        showToast(`Theme not registered: ${targetThemeId}`);
        return;
      }
      if (targetThemeId === activePackId) {
        setPreviewPackId(null);
        return;
      }
      const nextPack = targetResolution.pack;

      // Snapshot outgoing theme's appearance preferences before restoring incoming theme
      const outgoingSnapshot: ThemePreferencesSnapshot = {
        clockStyle: settings.clockStyle,
        use24Hour: settings.use24Hour,
        iconSize: settings.iconSize,
        dockStyle: settings.dockStyle,
        drawerAppearance: settings.drawerAppearance,
        animationIntensity: settings.animationIntensity,
        showBatteryWidget: settings.showBatteryWidget,
        showDateWidget: settings.showDateWidget,
        showMusicWidget: settings.showMusicWidget,
        showGreeting: settings.showGreeting,
      };
      setThemeSnapshots((prev) => ({
        ...prev,
        [activePackId]: outgoingSnapshot,
      }));

      const incoming = themeSnapshots[targetThemeId];
      if (incoming) {
        setSettings((prev) => ({ ...prev, ...incoming }));
      }
      setActivePackId(targetThemeId);
      setPreviewPackId(null);
      setDrawerOpen(false);
      setAssigningSlot(null);
      setAssigningOrbitSlot(null);
      showToast(`Applied ${nextPack.character} — ${nextPack.transformation}`);
    },
    [activePackId, settings, showToast, themeSnapshots]
  );

  const updateSettings = useCallback((patch: Partial<LauncherSettings>) => {
    setSettings((prev) => ({ ...prev, ...patch }));
  }, []);

  const toggleSave = useCallback(
    (id: string) => {
      setSavedIds((prev) => {
        const exists = prev.includes(id);
        showToast(exists ? 'Removed from Saved' : 'Saved collection');
        return exists ? prev.filter((item) => item !== id) : [...prev, id];
      });
    },
    [showToast]
  );

  const toggleFavoriteWallpaper = useCallback(
    (id: string) => {
      setFavoriteWallpaperIds((prev) => {
        const exists = prev.includes(id);
        showToast(exists ? 'Removed from Favourites' : 'Added to Favourites');
        return exists ? prev.filter((item) => item !== id) : [id, ...prev];
      });
    },
    [showToast]
  );

  const recordWallpaperViewed = useCallback((id: string) => {
    setRecentlyViewedWallpaperIds((prev) => [id, ...prev.filter((item) => item !== id)].slice(0, 24));
  }, []);

  const openDetail = useCallback((packId: string) => {
    setRecentIds((prev) => [packId, ...prev.filter((id) => id !== packId)].slice(0, 6));
    setDrawerOpen(false);
    setView({ kind: 'detail', packId });
  }, []);

  const openHome = useCallback((previewOverlay = false, openDrawer = false, overridePackId?: string) => {
    setPreviewPackId(previewOverlay && overridePackId ? overridePackId : null);
    setDrawerOpen(openDrawer);
    setView({ kind: 'home', previewOverlay });
  }, []);

  const openHub = useCallback((tab: NavTab, collectionFilter?: string) => {
    setDrawerOpen(false);
    setPreviewPackId(null);
    setAssigningSlot(null);
    setAssigningOrbitSlot(null);
    if (tab === 'themes') {
      setThemesFilter(collectionFilter ? `col:${collectionFilter}` : 'all');
    }
    setView({ kind: 'hub', tab });
  }, []);

  const handleLaunchApp = useCallback(
    (app: DemoAppEntry) => {
      showToast(`Simulated launch: ${app.label}`);
    },
    [showToast]
  );

  const handleClearHistory = useCallback(() => {
    setSettings(DEFAULT_SETTINGS);
    setThemeSnapshots({});
    setActivePackId(DEFAULT_PACK_ID);
    setPreviewPackId(null);
    setRecentIds([]);
    setSavedIds([DEFAULT_PACK_ID]);
    setFavoriteWallpaperIds([]);
    setRecentlyViewedWallpaperIds([]);
    setCustomWallpaperUrl(null);
    setActivePageIndex(0);
    setIsDefaultHome(true);
    setThemesFilter('all');
    showToast('Reset preview preferences to defaults');
  }, [showToast]);

  const isStatusBarTransparent =
    view.kind === 'home' || view.kind === 'detail' || view.kind === 'wallpaper_preview';

  const ControlsPanel = (
    <div className="space-y-5">
      {/* Header */}
      <div className="space-y-1">
        <div className="flex items-center gap-2 text-[#F0B342]">
          <Smartphone className="w-4 h-4" />
          <span className="font-display text-xs font-bold uppercase tracking-[0.16em]">
            Live Preview Controls
          </span>
        </div>
        <p className="text-xs text-[#888277] leading-relaxed">
          Mirrors the latest native Kotlin Compose launcher inside a portrait Android frame.
        </p>
      </div>

      {/* Dynamic Theme Edition Switcher — auto-populated from ThemePackRegistry.kt */}
      <section className="space-y-2">
        <div className="flex items-center justify-between">
          <h3 className="text-[11px] font-semibold uppercase tracking-[0.1em] text-[#C7BFB0]">
            Active Edition
          </h3>
          <span className="text-[10px] font-mono text-[#888277]">
            {ACTIVE_THEME_PACKS.length} packs
          </span>
        </div>
        <div className="grid grid-cols-2 gap-1.5">
          {ACTIVE_THEME_PACKS.map((pack) => {
            const isSelected = pack.id === activePackId;
            return (
              <button
                key={pack.id}
                type="button"
                onClick={() => {
                  applyThemeWithSnapshot(pack.id);
                  openHome(false, false);
                  setMobileControlsOpen(false);
                }}
                className="h-11 px-2.5 rounded-[11px] border text-left cursor-pointer transition-colors"
                style={{
                  backgroundColor: isSelected ? `${pack.primaryAccent}2E` : '#12151C',
                  borderColor: isSelected ? `${pack.secondaryAccent}99` : 'rgba(255,255,255,0.08)',
                }}
              >
                <span className="block text-[11px] font-bold text-[#F5EFE3] truncate">
                  {pack.character}
                </span>
                <span
                  className="block text-[9px] truncate"
                  style={{ color: isSelected ? pack.secondaryAccent : '#888277' }}
                >
                  {pack.transformation}
                </span>
              </button>
            );
          })}
        </div>
      </section>

      {/* Screen Switcher */}
      <section className="space-y-2">
        <h3 className="text-[11px] font-semibold uppercase tracking-[0.1em] text-[#C7BFB0]">
          Screens
        </h3>
        <div className="grid grid-cols-2 gap-1.5">
          {(
            [
              {
                label: 'Home Screen',
                icon: Home,
                active: view.kind === 'home' && !drawerOpen,
                onClick: () => openHome(false, false),
              },
              {
                label: 'App Drawer',
                icon: Grid,
                active: view.kind === 'home' && drawerOpen,
                onClick: () => openHome(false, true),
              },
              {
                label: 'Hub: Discover',
                icon: Compass,
                active: view.kind === 'hub' && view.tab === 'discover',
                onClick: () => openHub('discover'),
              },
              {
                label: 'Hub: Themes',
                icon: Palette,
                active: view.kind === 'hub' && view.tab === 'themes',
                onClick: () => openHub('themes'),
              },
              {
                label: 'Hub: Wallpapers',
                icon: Image,
                active: (view.kind === 'hub' && view.tab === 'wallpapers') || view.kind === 'wallpaper_preview',
                onClick: () => openHub('wallpapers'),
              },
              {
                label: 'Hub: Saved',
                icon: Bookmark,
                active: view.kind === 'hub' && view.tab === 'saved',
                onClick: () => openHub('saved'),
              },
              {
                label: 'Hub: Settings',
                icon: Settings,
                active: view.kind === 'hub' && view.tab === 'settings',
                onClick: () => openHub('settings'),
              },
              {
                label: 'Theme Detail',
                icon: Info,
                active: view.kind === 'detail',
                onClick: () => openDetail(activePackId),
              },
              {
                label: 'Replay Splash',
                icon: Play,
                active: view.kind === 'splash',
                onClick: () => setView({ kind: 'splash' }),
              },
            ] as const
          ).map(({ label, icon: Icon, active, onClick }) => (
            <button
              key={label}
              type="button"
              onClick={() => {
                onClick();
                setMobileControlsOpen(false);
              }}
              className={`h-9 px-2.5 rounded-[10px] border text-[11.5px] font-medium flex items-center gap-2 cursor-pointer transition-colors ${
                active
                  ? 'bg-[#E05226]/20 border-[#E05226]/55 text-[#F5EFE3]'
                  : 'bg-[#12151C] border-white/8 text-[#C7BFB0] hover:border-white/20 hover:text-[#F5EFE3]'
              }`}
            >
              <Icon className="w-3.5 h-3.5 shrink-0" />
              <span className="truncate">{label}</span>
            </button>
          ))}
        </div>
      </section>

      {/* Simulated Android State */}
      <section className="space-y-3 rounded-[14px] border border-white/10 bg-[#101218] p-3.5">
        <div className="flex items-center justify-between">
          <span className="text-[11px] font-semibold uppercase tracking-[0.1em] text-[#D9A648]">
            Simulated Android State
          </span>
          <span className="text-[10px] text-[#888277]">Demo</span>
        </div>

        <div className="space-y-1.5">
          <div className="flex items-center justify-between text-xs">
            <span className="text-[#C7BFB0]">Chakra Reserve (Battery)</span>
            <span className="font-mono font-semibold text-[#F5EFE3] tabular-nums">
              {batteryPercent}%
            </span>
          </div>
          <input
            type="range"
            min={0}
            max={100}
            value={batteryPercent}
            onChange={(e) => setBatteryPercent(Number(e.target.value))}
            className="w-full accent-[#E05226] cursor-pointer"
          />
        </div>

        <div className="flex items-center justify-between gap-2">
          <button
            type="button"
            onClick={() => setIsCharging((prev) => !prev)}
            className={`flex-1 h-8 rounded-[9px] border text-[11px] font-semibold inline-flex items-center justify-center gap-1.5 cursor-pointer transition-colors ${
              isCharging
                ? 'bg-[#F0B342]/18 border-[#F0B342]/55 text-[#FFE59E]'
                : 'bg-[#151820] border-white/10 text-[#C7BFB0]'
            }`}
          >
            <BatteryCharging className="w-3.5 h-3.5" />
            {isCharging ? 'Charging ON' : 'Charging OFF'}
          </button>
          <button
            type="button"
            onClick={() => setIsDefaultHome((prev) => !prev)}
            className={`flex-1 h-8 rounded-[9px] border text-[11px] font-semibold cursor-pointer transition-colors ${
              isDefaultHome
                ? 'bg-[#5FA36E]/18 border-[#5FA36E]/45 text-[#88D498]'
                : 'bg-[#151820] border-white/10 text-[#C7BFB0]'
            }`}
          >
            {isDefaultHome ? 'Default Home' : 'Not Default'}
          </button>
        </div>
      </section>

      {/* Quick Layout & Performance Toggles */}
      <section className="space-y-2.5">
        <h3 className="text-[11px] font-semibold uppercase tracking-[0.1em] text-[#C7BFB0]">
          Quick Customizations
        </h3>

        <div className="space-y-1">
          <span className="text-[10.5px] text-[#888277]">Clock style</span>
          <div className="grid grid-cols-3 gap-1 p-1 rounded-[10px] bg-[#12151C]">
            {(['stacked', 'inline', 'compact'] as ClockStyle[]).map((style) => (
              <button
                key={style}
                type="button"
                onClick={() => updateSettings({ clockStyle: style })}
                className={`py-1.5 rounded-[7px] text-[10.5px] font-medium capitalize cursor-pointer ${
                  settings.clockStyle === style
                    ? 'bg-[#E05226] text-[#F5EFE3]'
                    : 'text-[#C7BFB0] hover:text-[#F5EFE3]'
                }`}
              >
                {style}
              </button>
            ))}
          </div>
        </div>

        <div className="space-y-1">
          <span className="text-[10.5px] text-[#888277]">Icon size</span>
          <div className="grid grid-cols-3 gap-1 p-1 rounded-[10px] bg-[#12151C]">
            {(['compact', 'standard', 'large'] as IconSize[]).map((size) => (
              <button
                key={size}
                type="button"
                onClick={() => updateSettings({ iconSize: size })}
                className={`py-1.5 rounded-[7px] text-[10.5px] font-medium capitalize cursor-pointer ${
                  settings.iconSize === size
                    ? 'bg-[#E05226] text-[#F5EFE3]'
                    : 'text-[#C7BFB0] hover:text-[#F5EFE3]'
                }`}
              >
                {size}
              </button>
            ))}
          </div>
        </div>

        <div className="space-y-1">
          <span className="text-[10.5px] text-[#888277]">Dock style</span>
          <div className="grid grid-cols-3 gap-1 p-1 rounded-[10px] bg-[#12151C]">
            {(
              [
                ['glass_gold', 'Gold'],
                ['obsidian_minimal', 'Minimal'],
                ['sage_aura', 'Sage'],
              ] as Array<[DockStyle, string]>
            ).map(([id, label]) => (
              <button
                key={id}
                type="button"
                onClick={() => updateSettings({ dockStyle: id })}
                className={`py-1.5 rounded-[7px] text-[10.5px] font-medium cursor-pointer ${
                  settings.dockStyle === id
                    ? 'bg-[#E05226] text-[#F5EFE3]'
                    : 'text-[#C7BFB0] hover:text-[#F5EFE3]'
                }`}
              >
                {label}
              </button>
            ))}
          </div>
        </div>

        <div className="space-y-1">
          <span className="text-[10.5px] text-[#888277]">Page transition</span>
          <div className="grid grid-cols-4 gap-1 p-1 rounded-[10px] bg-[#12151C]">
            {(
              [
                ['smooth_slide', 'Slide'],
                ['depth_fade', 'Depth'],
                ['parallax_drift', 'Parallax'],
                ['snap_clean', 'Snap'],
              ] as Array<[PageTransition, string]>
            ).map(([id, label]) => (
              <button
                key={id}
                type="button"
                onClick={() => updateSettings({ pageTransition: id })}
                className={`py-1.5 rounded-[7px] text-[10px] font-medium cursor-pointer ${
                  settings.pageTransition === id
                    ? 'bg-[#E05226] text-[#F5EFE3]'
                    : 'text-[#C7BFB0] hover:text-[#F5EFE3]'
                }`}
              >
                {label}
              </button>
            ))}
          </div>
        </div>

        <div className="flex items-center gap-2 pt-1">
          <button
            type="button"
            onClick={() => updateSettings({ batterySaver: !settings.batterySaver })}
            className={`flex-1 h-8 rounded-[9px] border text-[11px] font-medium cursor-pointer ${
              settings.batterySaver
                ? 'bg-[#D9A648]/18 border-[#D9A648]/50 text-[#FFE59E]'
                : 'bg-[#12151C] border-white/10 text-[#C7BFB0]'
            }`}
          >
            Battery Saver: {settings.batterySaver ? 'ON' : 'OFF'}
          </button>
          <button
            type="button"
            onClick={handleClearHistory}
            className="h-8 px-3 rounded-[9px] border border-white/10 bg-[#12151C] hover:bg-[#1C202A] text-[11px] font-medium text-[#C7BFB0] inline-flex items-center gap-1 cursor-pointer"
          >
            <RotateCcw className="w-3 h-3" />
            Reset
          </button>
        </div>
      </section>

      {/* Honest Preview Note */}
      <p className="text-[10.5px] leading-relaxed text-[#7E786E] border-t border-white/8 pt-3">
        Browser preview uses simulated apps, battery level, charging state, media keys,
        and default-home role. Real APK builds remain in <code className="font-mono text-[#C7BFB0]">/android/app/</code>.
      </p>
    </div>
  );

  return (
    <div className="min-h-[100dvh] w-full bg-[#07080B] text-[#F5EFE3] flex items-center justify-center sm:px-6 sm:py-4">
      {/* Ambient backdrop glow (desktop only) */}
      <div
        className="hidden sm:block pointer-events-none fixed inset-0"
        style={{
          background:
            'radial-gradient(circle at 38% 35%, rgba(224,82,38,0.08) 0%, rgba(240,179,66,0.04) 30%, transparent 62%)',
        }}
      />

      <div className="relative z-10 w-full max-w-[920px] flex items-center justify-center gap-8">
        {/* Centered Portrait Android Phone Frame */}
        <PhoneFrame
          batteryPercent={batteryPercent}
          isCharging={isCharging}
          statusBarTransparent={isStatusBarTransparent}
        >
          {view.kind === 'splash' && (
            <SplashScreen
              allowParticles={!settings.batterySaver && !settings.reducedMotion && settings.animationIntensity !== 'off'}
              onComplete={() => openHome(false, false)}
            />
          )}

          {view.kind === 'home' &&
            (displayedHomeResolution.ok ? (
              <LauncherHomePreview
                pack={displayedHomeResolution.pack}
                settings={settings}
                batteryPercent={batteryPercent}
                isCharging={isCharging}
                customWallpaperUrl={customWallpaperUrl}
                isPreviewOverlay={view.previewOverlay}
                activePageIndex={activePageIndex}
                onPageChange={setActivePageIndex}
                onBackToHub={() => openHub('discover')}
                onOpenSettings={() => openHub('settings')}
                onUpdateSettings={updateSettings}
                onLaunchApp={handleLaunchApp}
                onShowToast={showToast}
                assigningSlot={assigningSlot}
                onOpenAssignSlot={setAssigningSlot}
                onCloseAssignSlot={() => setAssigningSlot(null)}
                assigningOrbitSlot={assigningOrbitSlot}
                onOpenAssignOrbitSlot={setAssigningOrbitSlot}
                onCloseAssignOrbitSlot={() => setAssigningOrbitSlot(null)}
                drawerOpen={drawerOpen}
                onDrawerOpenChange={setDrawerOpen}
              />
            ) : (
              <ThemeMissingState
                requestedId={displayedHomeResolution.requestedId}
                reason={displayedHomeResolution.reason}
                availableIds={displayedHomeResolution.availableIds}
                onReturnToThemes={() => openHub('themes')}
                onSelectValidTheme={(id) => {
                  applyThemeWithSnapshot(id);
                  openHome(false, false);
                }}
              />
            ))}

          {view.kind === 'hub' && (
            <div className="flex-1 min-h-0 flex flex-col bg-[#090A0D]">
              {view.tab === 'discover' && (
                <DiscoverScreen
                  packs={ACTIVE_THEME_PACKS}
                  collections={ANIME_COLLECTIONS}
                  activePackId={activePackId}
                  savedIds={savedIds}
                  recentIds={recentIds}
                  isDefaultHome={isDefaultHome}
                  onExploreThemes={() => openHub('themes')}
                  onPreviewHome={() => openHome(true, false, activePackId)}
                  onOpenPack={openDetail}
                  onOpenCustomize={() => openHub('settings')}
                  onToggleSave={toggleSave}
                  onOpenCollection={(collectionId) => openHub('themes', collectionId)}
                />
              )}
              {view.tab === 'themes' && (
                <ThemesScreen
                  packs={ACTIVE_THEME_PACKS}
                  collections={ANIME_COLLECTIONS}
                  initialFilter={themesFilter}
                  activePackId={activePackId}
                  savedIds={savedIds}
                  onOpenPack={openDetail}
                  onPreviewPack={(id) => openHome(true, false, id)}
                  onToggleSave={toggleSave}
                />
              )}
              {view.tab === 'wallpapers' && (
                <WallpaperCenterScreen
                  wallpapers={WALLPAPER_REGISTRY}
                  activeThemeId={activePackId}
                  favoriteIds={favoriteWallpaperIds}
                  recentlyViewedIds={recentlyViewedWallpaperIds}
                  onToggleFavorite={toggleFavoriteWallpaper}
                  onOpenWallpaperPreview={(item) => {
                    recordWallpaperViewed(item.id);
                    setView({ kind: 'wallpaper_preview', wallpaperId: item.id });
                  }}
                />
              )}
              {view.tab === 'saved' && (
                <SavedScreen
                  packs={ACTIVE_THEME_PACKS}
                  activePackId={activePackId}
                  savedIds={savedIds}
                  onOpenPack={openDetail}
                  onRemoveSaved={toggleSave}
                  onExplore={() => openHub('themes')}
                />
              )}
              {view.tab === 'settings' && (
                <SettingsScreen
                  settings={settings}
                  activePack={activePack}
                  isDefaultHome={isDefaultHome}
                  customWallpaperUrl={customWallpaperUrl}
                  onUpdate={updateSettings}
                  onToggleDefaultHome={() => {
                    setIsDefaultHome((prev) => {
                      const next = !prev;
                      showToast(
                        next
                          ? 'Simulated: Shinobi Launcher set as Default Home'
                          : 'Simulated: Default Home role cleared'
                      );
                      return next;
                    });
                  }}
                  onWallpaperUpload={(url) => {
                    setCustomWallpaperUrl(url);
                    showToast('Custom preview wallpaper applied');
                  }}
                  onClearWallpaper={() => {
                    setCustomWallpaperUrl(null);
                    showToast(`Restored ${activePack?.character ?? 'theme'} wallpaper`);
                  }}
                  onReplaySplash={() => setView({ kind: 'splash' })}
                  onClearHistory={handleClearHistory}
                  onOpenHome={() => openHome(false, false)}
                  onOpenThemes={() => openHub('themes')}
                  onOpenWallpapers={() => openHub('wallpapers')}
                  onRequestAssignSlot={(slot) => {
                    setAssigningSlot(slot);
                    openHome(false, false);
                  }}
                  onShowToast={showToast}
                />
              )}

              <BottomNav
                activeTab={view.tab}
                savedCount={savedIds.length}
                onSelect={(tab) => openHub(tab)}
              />
            </div>
          )}

          {view.kind === 'detail' &&
            (() => {
              const detailResolution = resolveThemePackStrict(ACTIVE_THEME_PACKS, view.packId);
              if (!detailResolution.ok) {
                return (
                  <ThemeMissingState
                    requestedId={detailResolution.requestedId}
                    reason={detailResolution.reason}
                    availableIds={detailResolution.availableIds}
                    onReturnToThemes={() => openHub('themes')}
                    onSelectValidTheme={(id) => openDetail(id)}
                  />
                );
              }
              return (
                <ThemeDetailScreen
                  pack={detailResolution.pack}
                  settings={settings}
                  batteryPercent={batteryPercent}
                  isCharging={isCharging}
                  customWallpaperUrl={customWallpaperUrl}
                  isActive={detailResolution.pack.id === activePackId}
                  isSaved={savedIds.includes(detailResolution.pack.id)}
                  onBack={() => openHub('themes')}
                  onToggleSave={() => toggleSave(detailResolution.pack.id)}
                  onPreview={() => openHome(true, false, detailResolution.pack.id)}
                  onApply={() => {
                    applyThemeWithSnapshot(detailResolution.pack.id);
                    openHome(false, false);
                  }}
                />
              );
            })()}

          {view.kind === 'wallpaper_preview' && (
            <WallpaperPreviewScreen
              wallpapers={WALLPAPER_REGISTRY}
              wallpaperId={view.wallpaperId}
              activeThemeId={activePackId}
              allowMotion={
                !settings.batterySaver &&
                !settings.reducedMotion &&
                settings.animationIntensity !== 'off'
              }
              isFavorite={favoriteWallpaperIds.includes(view.wallpaperId)}
              onToggleFavorite={toggleFavoriteWallpaper}
              onApplyStaticTarget={(item, target) => {
                if (item.assetUrl) {
                  setCustomWallpaperUrl(item.assetUrl);
                  const targetLabel =
                    target === 'home'
                      ? 'Home Screen'
                      : target === 'lock'
                        ? 'Lock Screen'
                        : 'Both Screens';
                  showToast(`Preview applied (${targetLabel}): ${item.title}`);
                } else {
                  showToast('Wallpaper asset unavailable in preview');
                }
              }}
              onSetLiveWallpaper={(item) => {
                if (item.implementationStatus === 'system_live_wallpaper') {
                  showToast(`Opens Android Live Wallpaper picker for ${item.title}`);
                } else {
                  setCustomWallpaperUrl(null);
                  applyThemeWithSnapshot(item.themeId);
                  openHome(false, false);
                }
              }}
              onBack={() => openHub('wallpapers')}
            />
          )}

          {/* In-phone Toast Feedback */}
          {toast && (
            <div className="pointer-events-none absolute bottom-[78px] left-1/2 -translate-x-1/2 z-50 max-w-[90%] px-3.5 py-2 rounded-full bg-[#1C202A]/95 border border-[#F0B342]/38 text-[11px] font-medium text-[#F5EFE3] shadow-lg whitespace-nowrap truncate">
              {toast}
            </div>
          )}
        </PhoneFrame>

        {/* Desktop Companion Controls Rail (outside the Android screen) */}
        <aside className="hidden lg:block w-[320px] shrink-0 rounded-[24px] border border-white/10 bg-[#0D0F15]/95 p-5 shadow-2xl max-h-[812px] overflow-y-auto phone-scroll">
          {ControlsPanel}
        </aside>
      </div>

      {/* Narrow Screen Toggle Button for Preview Controls */}
      <button
        type="button"
        onClick={() => setMobileControlsOpen(true)}
        aria-label="Open preview controls"
        className="lg:hidden fixed top-3 right-3 z-50 w-9 h-9 rounded-full bg-[#151820]/90 border border-[#F0B342]/40 backdrop-blur-md flex items-center justify-center text-[#F0B342] shadow-lg cursor-pointer"
      >
        <SlidersHorizontal className="w-4 h-4" />
      </button>

      {/* Narrow Screen Drawer for Preview Controls */}
      {mobileControlsOpen && (
        <div className="lg:hidden fixed inset-0 z-50 bg-black/75 backdrop-blur-sm flex justify-end">
          <div className="w-[300px] max-w-[88vw] h-full bg-[#0D0F15] border-l border-white/10 p-5 overflow-y-auto">
            <div className="flex justify-end mb-2">
              <button
                type="button"
                aria-label="Close preview controls"
                onClick={() => setMobileControlsOpen(false)}
                className="w-8 h-8 rounded-full bg-white/6 flex items-center justify-center text-[#F5EFE3] cursor-pointer"
              >
                <X className="w-4 h-4" />
              </button>
            </div>
            {ControlsPanel}
          </div>
        </div>
      )}
    </div>
  );
}
