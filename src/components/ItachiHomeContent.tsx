import { useEffect, useMemo, useState } from 'react';
import {
  ChevronDown,
  Grid,
  Image as ImageIcon,
  Music,
  Pause,
  Play,
  Search,
  Settings,
  SkipBack,
  SkipForward,
  X,
  Zap,
} from 'lucide-react';
import {
  DEMO_INSTALLED_APPS,
  getDemoApp,
  resolvePackQuote,
  type AppCategory,
  type DemoAppEntry,
  type LauncherSettings,
  type ThemePackItem,
} from '../data/themes';
import CharacterArtworkSlot from './CharacterArtworkSlot';
import SageModeAppIcon from './SageModeAppIcon';

/**
 * Itachi Uchiha Edition — The Shinobi of Sacrifice (browser preview mirror of `ui/itachi/*`).
 *
 * Driven strictly by the synced `ItachiUchihaPack` data & real assets served from
 * `/android-theme-assets/themes/itachi_akatsuki/`.
 */

const CRIMSON_EMBERS = Array.from({ length: 18 }, (_, idx) => {
  const seed = (idx + 1) * 47;
  return {
    id: idx,
    left: ((seed * 19) % 92) + 4,
    bottom: (seed * 23) % 72,
    size: 1.8 + ((seed * 5) % 3),
    duration: 5.5 + ((seed * 11) % 45) / 10,
    delay: ((seed * 13) % 50) / 10,
    bright: idx % 3 === 0,
  };
});

function MangekyoCrest({
  size = 38,
  animate = true,
  primary = '#A8172D',
  highlight = '#D92738',
}: {
  size?: number;
  animate?: boolean;
  primary?: string;
  highlight?: string;
}) {
  return (
    <div
      className="relative inline-flex items-center justify-center shrink-0"
      style={{ width: size, height: size }}
    >
      <svg
        width={size}
        height={size}
        viewBox="0 0 48 48"
        fill="none"
        className={animate ? 'animate-rasengan-spin' : ''}
        style={{ animationDuration: '9s' }}
        aria-hidden="true"
      >
        <circle cx="24" cy="24" r="21" fill="#170609" stroke={highlight} strokeWidth="2.2" />
        <circle cx="24" cy="24" r="14.5" fill={primary} fillOpacity="0.92" />
        <path d="M24 6C30 12 31 19 24 24C17 19 18 12 24 6Z" fill="#08090D" />
        <path d="M39.6 33C31 35 25 31 24 24C31 19.5 37 23.5 39.6 33Z" fill="#08090D" />
        <path d="M8.4 33C11 23.5 17 19.5 24 24C23 31 17 35 8.4 33Z" fill="#08090D" />
        <circle cx="24" cy="24" r="3.4" fill={highlight} />
      </svg>
    </div>
  );
}

function CrowGlyph({ size = 20 }: { size?: number }) {
  return (
    <svg width={size} height={Math.round(size * 0.55)} viewBox="0 0 36 20" fill="none" aria-hidden="true">
      <path d="M18 12C13 5 6 3 1 5C6 8 10 11 14 14L18 12Z" fill="#08090D" stroke="#480C18" strokeOpacity="0.6" strokeWidth="0.8" />
      <path d="M18 12C23 5 30 3 35 5C30 8 26 11 22 14L18 12Z" fill="#08090D" stroke="#480C18" strokeOpacity="0.6" strokeWidth="0.8" />
      <ellipse cx="18" cy="12" rx="3.2" ry="1.8" fill="#08090D" />
    </svg>
  );
}

export default function ItachiHomeContent({
  pack,
  settings,
  batteryPercent,
  isCharging,
  customWallpaperUrl,
  miniature = false,
  onOpenSettings,
  onLaunchApp,
  onShowToast,
  drawerOpenExternal,
  onDrawerOpenChange,
}: {
  pack: ThemePackItem;
  settings: LauncherSettings;
  batteryPercent: number;
  isCharging: boolean;
  customWallpaperUrl?: string | null;
  miniature?: boolean;
  onOpenSettings?: () => void;
  onLaunchApp?: (app: DemoAppEntry) => void;
  onShowToast?: (msg: string) => void;
  drawerOpenExternal?: boolean;
  onDrawerOpenChange?: (open: boolean) => void;
}) {
  const [now, setNow] = useState<Date>(() => new Date());
  const [isPlaying, setIsPlaying] = useState(false);
  const [internalDrawerOpen, setInternalDrawerOpen] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [category, setCategory] = useState<'all' | AppCategory>('all');
  const [bgFailed, setBgFailed] = useState(false);

  const drawerOpen = drawerOpenExternal ?? internalDrawerOpen;
  const setDrawerOpen = (next: boolean) => {
    setInternalDrawerOpen(next);
    onDrawerOpenChange?.(next);
  };

  const wallpaperSrc = customWallpaperUrl || pack.artworkUrls.homeWallpaper;
  const susanooSrc = customWallpaperUrl ? null : pack.extraAssets.susanooLayer;

  useEffect(() => {
    setBgFailed(false);
  }, [wallpaperSrc]);

  useEffect(() => {
    if (miniature) return;
    const t = window.setInterval(() => setNow(new Date()), 15_000);
    return () => window.clearInterval(t);
  }, [miniature]);

  const animateEnabled =
    !miniature &&
    !settings.batterySaver &&
    !settings.reducedMotion &&
    settings.animationIntensity !== 'off';

  const hours24 = now.getHours();
  const displayHour = settings.use24Hour
    ? String(hours24).padStart(2, '0')
    : String(hours24 % 12 || 12).padStart(2, '0');
  const displayMin = String(now.getMinutes()).padStart(2, '0');
  const [quoteIndex, setQuoteIndex] = useState(0);
  useEffect(() => {
    setQuoteIndex(0);
  }, [pack.id]);
  useEffect(() => {
    if (!animateEnabled || pack.motivationalQuotes.length <= 1) return;
    const t = window.setInterval(() => {
      setQuoteIndex((prev) => (prev + 1) % pack.motivationalQuotes.length);
    }, 120_000);
    return () => window.clearInterval(t);
  }, [animateEnabled, pack.id, pack.motivationalQuotes.length]);
  const activeQuote = resolvePackQuote(pack, quoteIndex, hours24);
  const dateLabel = now.toLocaleDateString('en-US', {
    weekday: 'short',
    month: 'short',
    day: 'numeric',
  });

  const bgDeep = pack.paletteTokens.backgroundDeep;
  const sharinganRed = pack.paletteTokens.primaryAccent;
  const bloodRed = pack.paletteTokens.secondaryAccent;
  const deepCrimson = pack.paletteTokens.sageAccent;
  const silverAsh = pack.paletteTokens.textSecondary;

  const dockApps = useMemo(
    () =>
      ['com.android.dialer', 'com.android.mms', 'com.android.camera', 'com.android.chrome']
        .map((pkg) => getDemoApp(pkg))
        .filter((a): a is DemoAppEntry => Boolean(a)),
    []
  );

  const filteredDrawerApps = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return DEMO_INSTALLED_APPS.filter((app) => {
      if (app.isFrozen) return false;
      if (!settings.showSystemAppsInDrawer && app.isSystem) return false;
      if (category !== 'all' && app.category !== category) return false;
      if (q && !app.label.toLowerCase().includes(q) && !app.packageName.toLowerCase().includes(q)) {
        return false;
      }
      return true;
    });
  }, [category, searchQuery, settings.showSystemAppsInDrawer]);

  const launchDemo = (app?: DemoAppEntry, fallbackLabel?: string) => {
    if (miniature) return;
    if (app) onLaunchApp?.(app);
    else if (fallbackLabel) onShowToast?.(`Preview · ${fallbackLabel}`);
  };

  return (
    <div
      className="relative flex-1 min-h-0 h-full w-full overflow-hidden flex flex-col select-none"
      style={{ backgroundColor: bgDeep }}
    >
      {/* Backdrop Illustration */}
      {!bgFailed && wallpaperSrc ? (
        <img
          src={wallpaperSrc}
          alt={pack.editionTitle}
          onError={() => setBgFailed(true)}
          className="absolute inset-0 w-full h-full object-cover object-top pointer-events-none"
        />
      ) : (
        <CharacterArtworkSlot
          src={null}
          alt={pack.editionTitle}
          character={pack.character}
          transformation={pack.transformation}
          expectedFilename={pack.expectedAssets.homeWallpaper}
          accent={sharinganRed}
          secondaryAccent={bloodRed}
          variant="wallpaper"
          showLabel={!miniature}
          className="absolute inset-0"
        />
      )}

      {/* Optional Susanoo Spectral Screen-Blend Overlay */}
      {susanooSrc && (
        <img
          src={susanooSrc}
          alt=""
          aria-hidden="true"
          className={`pointer-events-none absolute inset-0 w-full h-full object-cover object-center mix-blend-screen ${
            animateEnabled ? 'animate-itachi-susanoo' : 'opacity-20'
          }`}
        />
      )}

      {/* Animated Crows */}
      {animateEnabled &&
        [0, 1, 2].map((idx) => (
          <div
            key={idx}
            className="animate-itachi-crow pointer-events-none absolute z-[3]"
            style={{
              top: idx === 0 ? '30%' : idx === 1 ? '44%' : '56%',
              left: '-12%',
              animationDuration: `${8.5 + idx * 2.2}s`,
              animationDelay: `${idx * 2.4}s`,
            }}
          >
            <CrowGlyph size={idx === 1 ? 26 : 19} />
          </div>
        ))}

      {/* Crimson Embers */}
      {animateEnabled && (
        <div className="absolute inset-0 overflow-hidden pointer-events-none z-[4]">
          {CRIMSON_EMBERS.slice(0, settings.animationIntensity === 'subtle' ? 8 : 16).map((e) => (
            <span
              key={e.id}
              className="animate-shinobi-float absolute rounded-full"
              style={{
                left: `${e.left}%`,
                bottom: `${e.bottom}%`,
                width: `${e.size}px`,
                height: `${e.size}px`,
                backgroundColor: e.bright ? bloodRed : sharinganRed,
                boxShadow: `0 0 ${e.size * 3.2}px ${bloodRed}`,
                animationDuration: `${e.duration}s`,
                animationDelay: `${e.delay}s`,
              }}
            />
          ))}
        </div>
      )}

      {/* Controlled Obsidian Crimson Contrast Scrim */}
      <div
        className="absolute inset-0 pointer-events-none z-[5]"
        style={{
          background: `linear-gradient(180deg, ${bgDeep}D4 0%, ${bgDeep}44 26%, transparent 45%, ${bgDeep}99 72%, ${bgDeep}FA 100%)`,
        }}
      />

      <div className={`relative z-10 flex-1 min-h-0 flex flex-col justify-between ${miniature ? 'p-2.5' : 'px-4 pt-3 pb-3'}`}>
        {/* TOP: Status + Mangekyō Clock Centerpiece */}
        <div className="space-y-2">
          <div className="flex items-center justify-between">
            {settings.showDateWidget && (
              <span
                className={`px-2 py-0.5 rounded-[8px] border backdrop-blur-md ${miniature ? 'text-[6.5px]' : 'text-[10px] font-medium'}`}
                style={{ backgroundColor: `${bgDeep}B8`, borderColor: `${sharinganRed}66`, color: silverAsh }}
              >
                {dateLabel}
              </span>
            )}
            {settings.showBatteryWidget && (
              <span
                className={`inline-flex items-center gap-1 px-2 py-0.5 rounded-[8px] border backdrop-blur-md ${miniature ? 'text-[6.5px]' : 'text-[10px] font-mono font-semibold'}`}
                style={{
                  backgroundColor: `${bgDeep}B8`,
                  borderColor: `${isCharging ? bloodRed : sharinganRed}66`,
                  color: '#F3EEEC',
                }}
              >
                <Zap className={miniature ? 'w-2 h-2' : 'w-3 h-3'} style={{ color: bloodRed }} />
                {batteryPercent}%
              </span>
            )}
          </div>

          <div className="flex items-center gap-2.5">
            <MangekyoCrest size={miniature ? 22 : 40} animate={animateEnabled} primary={sharinganRed} highlight={bloodRed} />
            <div>
              <div className="flex items-baseline gap-1 leading-none">
                <span className={`font-display font-bold text-[#F3EEEC] tabular-nums ${miniature ? 'text-[20px]' : 'text-[40px]'}`}>
                  {displayHour}
                </span>
                <span className={`font-display font-light ${miniature ? 'text-[16px]' : 'text-[30px]'}`} style={{ color: bloodRed }}>
                  :
                </span>
                <span className={`font-display font-bold tabular-nums ${miniature ? 'text-[20px]' : 'text-[40px]'}`} style={{ color: bloodRed }}>
                  {displayMin}
                </span>
              </div>
              {settings.showGreeting && (
                <div className={`${miniature ? 'text-[6px]' : 'text-[10.5px]'} mt-0.5`} style={{ color: silverAsh }}>
                  {activeQuote}
                </div>
              )}
            </div>
          </div>
        </div>

        <div className="flex-1 min-h-0" />

        {/* LOWER: Circular 4-Destination Sharingan Navigation Ring + Music Strip + Dock */}
        <div className={miniature ? 'space-y-1.5' : 'space-y-2.5'}>
          {/* Sharingan Radial Wheel */}
          <div className={`relative mx-auto flex items-center justify-center ${miniature ? 'w-[86px] h-[86px]' : 'w-[162px] h-[162px]'}`}>
            <div
              className="absolute inset-0 rounded-full border"
              style={{
                background: `radial-gradient(circle, ${deepCrimson}52 0%, #17171DCA 68%, transparent 100%)`,
                borderColor: `${sharinganRed}77`,
              }}
            />
            <div
              className={`absolute ${miniature ? 'inset-[10px]' : 'inset-[18px]'} rounded-full border border-dashed ${
                animateEnabled ? 'animate-rasengan-spin' : ''
              }`}
              style={{ borderColor: `${bloodRed}66`, animationDuration: '18s' }}
            />
            {/* Top: Apps */}
            <button
              type="button"
              aria-label="Open Apps Drawer"
              onClick={() => !miniature && setDrawerOpen(true)}
              className={`absolute top-0 left-1/2 -translate-x-1/2 ${miniature ? 'w-5 h-5' : 'w-9 h-9'} rounded-full border flex items-center justify-center bg-[#101016] cursor-pointer`}
              style={{ borderColor: `${bloodRed}77` }}
            >
              <Grid className={miniature ? 'w-2.5 h-2.5' : 'w-3.5 h-3.5'} style={{ color: '#F3EEEC' }} />
            </button>
            {/* Right: Gallery */}
            <button
              type="button"
              aria-label="Open Gallery"
              onClick={() => launchDemo(getDemoApp('com.android.gallery3d'), 'Gallery')}
              className={`absolute right-0 top-1/2 -translate-y-1/2 ${miniature ? 'w-5 h-5' : 'w-9 h-9'} rounded-full border flex items-center justify-center bg-[#101016] cursor-pointer`}
              style={{ borderColor: `${sharinganRed}88` }}
            >
              <ImageIcon className={miniature ? 'w-2.5 h-2.5' : 'w-3.5 h-3.5'} style={{ color: silverAsh }} />
            </button>
            {/* Bottom: Settings */}
            <button
              type="button"
              aria-label="Open Settings"
              onClick={() => !miniature && onOpenSettings?.()}
              className={`absolute bottom-0 left-1/2 -translate-x-1/2 ${miniature ? 'w-5 h-5' : 'w-9 h-9'} rounded-full border flex items-center justify-center bg-[#101016] cursor-pointer`}
              style={{ borderColor: `${sharinganRed}88` }}
            >
              <Settings className={miniature ? 'w-2.5 h-2.5' : 'w-3.5 h-3.5'} style={{ color: silverAsh }} />
            </button>
            {/* Left: Music */}
            <button
              type="button"
              aria-label="Toggle Music"
              onClick={() => {
                if (miniature) return;
                setIsPlaying((p) => !p);
                onShowToast?.('Sharingan · Sound Sanctuary');
              }}
              className={`absolute left-0 top-1/2 -translate-y-1/2 ${miniature ? 'w-5 h-5' : 'w-9 h-9'} rounded-full border flex items-center justify-center bg-[#101016] cursor-pointer`}
              style={{ borderColor: `${bloodRed}77` }}
            >
              <Music className={miniature ? 'w-2.5 h-2.5' : 'w-3.5 h-3.5'} style={{ color: bloodRed }} />
            </button>
            {/* Center Mangekyō Eye */}
            <button
              type="button"
              aria-label="Tsukuyomi App Drawer"
              onClick={() => !miniature && setDrawerOpen(true)}
              className="rounded-full cursor-pointer"
              style={{ boxShadow: `0 0 22px ${bloodRed}66` }}
            >
              <MangekyoCrest size={miniature ? 28 : 54} animate={animateEnabled} primary={sharinganRed} highlight={bloodRed} />
            </button>
          </div>

          {settings.showMusicWidget && !miniature && (
            <div
              className="flex items-center justify-between gap-2 px-3 py-2 rounded-[14px] border backdrop-blur-md"
              style={{ backgroundColor: '#120C0FE8', borderColor: `${sharinganRed}55` }}
            >
              <div className="flex items-center gap-2 min-w-0">
                <Music className="w-3.5 h-3.5 shrink-0" style={{ color: bloodRed }} />
                <div className="min-w-0">
                  <div className="text-[10.5px] font-semibold text-[#F3EEEC] truncate">
                    {isPlaying ? 'Sound Sanctuary · Playing' : 'Sound Sanctuary'}
                  </div>
                  <div className="text-[9px] truncate" style={{ color: silverAsh }}>
                    Simulated media control
                  </div>
                </div>
              </div>
              <div className="flex items-center gap-1">
                <button
                  type="button"
                  onClick={() => onShowToast?.('Simulated · Previous track')}
                  className="w-6 h-6 rounded-full flex items-center justify-center text-[#F3EEEC] cursor-pointer"
                >
                  <SkipBack className="w-3 h-3" />
                </button>
                <button
                  type="button"
                  onClick={() => setIsPlaying((p) => !p)}
                  className="w-7 h-7 rounded-full flex items-center justify-center text-[#F3EEEC] cursor-pointer"
                  style={{ backgroundColor: sharinganRed }}
                >
                  {isPlaying ? <Pause className="w-3 h-3" /> : <Play className="w-3 h-3 ml-0.5" />}
                </button>
                <button
                  type="button"
                  onClick={() => onShowToast?.('Simulated · Next track')}
                  className="w-6 h-6 rounded-full flex items-center justify-center text-[#F3EEEC] cursor-pointer"
                >
                  <SkipForward className="w-3 h-3" />
                </button>
              </div>
            </div>
          )}

          {/* Obsidian Crimson Dock */}
          <div
            className={`flex items-center justify-around border backdrop-blur-md ${miniature ? 'py-1 px-1.5 rounded-[10px]' : 'py-2 px-2 rounded-[16px]'}`}
            style={{ backgroundColor: `${bgDeep}EE`, borderColor: `${sharinganRed}66` }}
          >
            {dockApps.map((app) => (
              <button
                key={app.packageName}
                type="button"
                aria-label={app.label}
                onClick={() => launchDemo(app)}
                className="flex flex-col items-center cursor-pointer transition-transform active:scale-95"
              >
                <SageModeAppIcon app={app} pixelOverride={miniature ? 16 : 36} />
              </button>
            ))}
          </div>
        </div>
      </div>

      {/* Tsukuyomi App Drawer */}
      {drawerOpen && !miniature && (
        <div
          className="absolute inset-0 z-30 flex flex-col backdrop-blur-xl"
          style={{
            background: `radial-gradient(circle at 50% 0%, ${deepCrimson}88 0%, ${bgDeep}F5 54%, ${bgDeep}FC 100%)`,
          }}
        >
          <div className="px-4 pt-3 pb-2 flex items-center justify-between border-b border-white/10">
            <div className="flex items-center gap-2">
              <MangekyoCrest size={22} animate={animateEnabled} primary={sharinganRed} highlight={bloodRed} />
              <div>
                <div className="font-display text-xs font-bold text-[#F3EEEC]">Tsukuyomi Drawer</div>
                <div className="text-[9.5px]" style={{ color: silverAsh }}>
                  {pack.character} · {pack.transformation}
                </div>
              </div>
            </div>
            <button
              type="button"
              aria-label="Close app drawer"
              onClick={() => setDrawerOpen(false)}
              className="w-8 h-8 rounded-full bg-white/8 flex items-center justify-center text-[#F3EEEC] cursor-pointer"
            >
              <ChevronDown className="w-4 h-4" />
            </button>
          </div>

          <div className="px-4 pt-3 space-y-2.5">
            <div
              className="flex items-center gap-2 h-9 px-3 rounded-[11px] border bg-[#120D10]"
              style={{ borderColor: `${sharinganRed}55` }}
            >
              <Search className="w-3.5 h-3.5" style={{ color: bloodRed }} />
              <input
                type="text"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder={pack.drawerSpec.searchPlaceholder}
                className="flex-1 bg-transparent text-xs text-[#F3EEEC] placeholder:text-[#837874] focus:outline-none"
              />
              {searchQuery && (
                <button type="button" onClick={() => setSearchQuery('')} className="text-[#837874] cursor-pointer">
                  <X className="w-3.5 h-3.5" />
                </button>
              )}
            </div>

            <div className="flex items-center gap-1.5">
              {(['all', 'apps', 'games', 'tools'] as const).map((cat) => (
                <button
                  key={cat}
                  type="button"
                  onClick={() => setCategory(cat)}
                  className="px-2.5 py-1 rounded-full text-[10px] font-semibold capitalize cursor-pointer"
                  style={{
                    backgroundColor: category === cat ? sharinganRed : 'rgba(255,255,255,0.06)',
                    color: '#F3EEEC',
                  }}
                >
                  {cat}
                </button>
              ))}
            </div>
          </div>

          <div className="flex-1 min-h-0 overflow-y-auto phone-scroll p-4">
            <div
              className="grid gap-3"
              style={{ gridTemplateColumns: `repeat(${settings.drawerColumns}, minmax(0, 1fr))` }}
            >
              {filteredDrawerApps.map((app) => (
                <button
                  key={app.packageName}
                  type="button"
                  onClick={() => {
                    onLaunchApp?.(app);
                    setDrawerOpen(false);
                  }}
                  className="flex flex-col items-center gap-1.5 cursor-pointer"
                >
                  <SageModeAppIcon app={app} size={settings.iconSize} />
                  {settings.showDrawerLabels && (
                    <span className="text-[10px] text-[#F3EEEC] truncate w-full text-center">
                      {app.label}
                    </span>
                  )}
                </button>
              ))}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
