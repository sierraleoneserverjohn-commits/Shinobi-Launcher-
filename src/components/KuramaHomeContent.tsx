import { useEffect, useMemo, useState } from 'react';
import {
  ChevronDown,
  Grid,
  Music,
  Pause,
  Play,
  Search,
  SkipBack,
  SkipForward,
  Snowflake,
  X,
  Zap,
} from 'lucide-react';
import {
  DEMO_INSTALLED_APPS,
  DEFAULT_ORBIT_SLOTS,
  getDemoApp,
  resolvePackQuote,
  type AppCategory,
  type DemoAppEntry,
  type LauncherSettings,
  type OrbitSlotConfig,
  type ThemePackItem,
} from '../data/themes';
import SageModeAppIcon from './SageModeAppIcon';

/**
 * Kurama Edition — The Nine-Tails Awakened (1:1 mirror of `ui/kurama/KuramaHomeContent.kt`).
 *
 * Completely different vertical cinematic layout from Sage Mode:
 * - TOP: Compact crimson-gold date badge + fiery Chakra Reserve gauge + Nine-Tails slit-eye clock
 * - CENTER: Wide open breathing zone showcasing Naruto & towering colossal Kurama (zero overlap!)
 * - LOWER: Curved Chakra Orbit arc navigation + central rotating seal emblem + compact media bar + sleek crimson-gold dock
 * - DRAWER: Volcanic black + radial crimson wash, molten-gold search, fiery crimson category chips
 */

const EMBER_SEEDS = Array.from({ length: 24 }, (_, idx) => {
  const seed = (idx + 1) * 37;
  return {
    id: idx,
    left: ((seed * 19) % 94) + 3,
    bottom: (seed * 23) % 72,
    size: 2 + ((seed * 7) % 3),
    duration: 5.5 + ((seed * 13) % 45) / 10,
    delay: ((seed * 11) % 50) / 10,
    isGold: idx % 3 !== 0,
  };
});

export default function KuramaHomeContent({
  pack,
  settings,
  batteryPercent,
  isCharging,
  customWallpaperUrl,
  miniature = false,
  onOpenSettings,
  onLaunchApp,
  onAssignOrbitSlot,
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
  onAssignOrbitSlot?: (slot: OrbitSlotConfig) => void;
  onShowToast?: (msg: string) => void;
  drawerOpenExternal?: boolean;
  onDrawerOpenChange?: (open: boolean) => void;
}) {
  const [now, setNow] = useState<Date>(() => new Date());
  const [isPlaying, setIsPlaying] = useState(false);
  const [internalDrawerOpen, setInternalDrawerOpen] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [category, setCategory] = useState<'all' | AppCategory>('all');
  const [frozenDialogApp, setFrozenDialogApp] = useState<DemoAppEntry | null>(null);

  const drawerOpen = drawerOpenExternal ?? internalDrawerOpen;
  const setDrawerOpen = (next: boolean) => {
    setInternalDrawerOpen(next);
    onDrawerOpenChange?.(next);
  };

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

  const emberCount = !animateEnabled
    ? 0
    : settings.animationIntensity === 'subtle'
      ? 10
      : settings.animationIntensity === 'balanced'
        ? 18
        : 24;

  const orbitSlots = settings.kuramaOrbitSlots?.length
    ? settings.kuramaOrbitSlots
    : DEFAULT_ORBIT_SLOTS;

  const hours24 = now.getHours();
  const displayHour = settings.use24Hour
    ? String(hours24).padStart(2, '0')
    : String(hours24 % 12 || 12).padStart(2, '0');
  const displayMin = String(now.getMinutes()).padStart(2, '0');
  const amPm = hours24 >= 12 ? 'PM' : 'AM';
  const dateLabel = now
    .toLocaleDateString(undefined, { weekday: 'short', month: 'short', day: 'numeric' })
    .toUpperCase();

  const dockApps = useMemo(
    () =>
      [
        getDemoApp('com.android.dialer'),
        getDemoApp('com.android.mms'),
        getDemoApp('com.android.camera'),
        getDemoApp('com.android.chrome'),
      ].filter((a): a is DemoAppEntry => Boolean(a)),
    []
  );

  const drawerApps = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return DEMO_INSTALLED_APPS.filter((app) => {
      if (!settings.showSystemAppsInDrawer && app.isSystem) return false;
      if (q) return app.label.toLowerCase().includes(q) || app.packageName.toLowerCase().includes(q);
      if (category !== 'all' && app.category !== category) return false;
      return true;
    });
  }, [category, searchQuery, settings.showSystemAppsInDrawer]);

  const categoryCounts = useMemo(() => {
    const base = settings.showSystemAppsInDrawer
      ? DEMO_INSTALLED_APPS
      : DEMO_INSTALLED_APPS.filter((a) => !a.isSystem);
    return {
      all: base.length,
      apps: base.filter((a) => a.category === 'apps').length,
      games: base.filter((a) => a.category === 'games').length,
      tools: base.filter((a) => a.category === 'tools').length,
    };
  }, [settings.showSystemAppsInDrawer]);

  const handleOrbitTap = (slot: OrbitSlotConfig) => {
    if (miniature) return;
    if (slot.slotId === 'orbit_6' && !slot.assignedPackage) {
      onOpenSettings?.();
      return;
    }
    const target = getDemoApp(slot.assignedPackage ?? slot.fallbackPackage);
    if (target) {
      onLaunchApp?.(target);
    } else {
      onAssignOrbitSlot?.(slot);
    }
  };

  const handleLaunchDrawerApp = (app: DemoAppEntry) => {
    if (app.isFrozen) {
      setFrozenDialogApp(app);
      return;
    }
    if (app.packageName === 'com.shinobi.launcher.hub') {
      setDrawerOpen(false);
      onShowToast?.('Opening Shinobi Hub');
      onOpenSettings?.();
      return;
    }
    setDrawerOpen(false);
    setSearchQuery('');
    onLaunchApp?.(app);
  };

  // Arc math for 6 responsive nodes along an upper crescent over the central seal
  const arcPositions = useMemo(() => {
    const startDeg = 200;
    const endDeg = 340;
    const count = orbitSlots.length;
    const step = count > 1 ? (endDeg - startDeg) / (count - 1) : 0;
    return orbitSlots.map((slot, idx) => {
      const deg = startDeg + step * idx;
      const rad = (deg * Math.PI) / 180;
      // Normalized container coordinates (%) inside 100% × 148px orbit box
      const xPct = 50 + Math.cos(rad) * 43;
      const yPct = 80 + Math.sin(rad) * 63;
      return { slot, xPct, yPct };
    });
  }, [orbitSlots]);

  const wallpaperSrc = customWallpaperUrl || pack.artworkUrls.homeWallpaper || undefined;

  const content = (
    <div
      className={`relative flex-1 min-h-0 flex flex-col overflow-hidden bg-[#070506] text-[#FFF5EB] ${
        miniature ? 'w-[340px] h-[720px]' : 'w-full h-full'
      }`}
    >
      {/* 1. Flat Naruto & Kurama key visual with non-distorting volcanic breathing */}
      <img
        src={wallpaperSrc}
        alt="Naruto and Kurama wallpaper"
        referrerPolicy="no-referrer"
        className={`absolute inset-0 w-full h-full object-cover object-center ${
          animateEnabled ? 'animate-kurama-breath' : ''
        }`}
      />

      {/* 2. Subtle crimson-gold volcanic sky pulse */}
      <div
        className={`absolute inset-0 pointer-events-none ${animateEnabled ? 'animate-kurama-aura' : ''}`}
        style={{
          background:
            'radial-gradient(circle at 50% 34%, rgba(201,40,32,0.22) 0%, rgba(242,100,25,0.10) 42%, transparent 72%), radial-gradient(circle at 50% 62%, rgba(255,182,39,0.16) 0%, transparent 45%)',
        }}
      />

      {/* 3. Readability vignette keeping central Naruto & Kurama faces wide open */}
      <div
        className="absolute inset-0 pointer-events-none"
        style={{
          background:
            'linear-gradient(180deg, rgba(7,5,6,0.78) 0%, rgba(7,5,6,0.18) 22%, rgba(7,5,6,0.05) 58%, rgba(10,5,6,0.62) 78%, rgba(7,5,6,0.95) 100%)',
        }}
      />

      {/* 4. Drifting volcanic embers & golden chakra sparks */}
      {emberCount > 0 && (
        <div className="absolute inset-0 overflow-hidden pointer-events-none">
          {EMBER_SEEDS.slice(0, emberCount).map((e) => (
            <span
              key={e.id}
              className="absolute rounded-full animate-kurama-ember"
              style={{
                left: `${e.left}%`,
                bottom: `${e.bottom}%`,
                width: `${e.size}px`,
                height: `${e.size}px`,
                backgroundColor: e.isGold ? '#FFB627' : '#C92820',
                boxShadow: e.isGold ? '0 0 8px #FFB627' : '0 0 8px #C92820',
                animationDuration: `${e.duration}s`,
                animationDelay: `${e.delay}s`,
              }}
            />
          ))}
        </div>
      )}

      {/* 5. Vertical cinematic layout */}
      <div className="relative z-10 flex-1 min-h-0 flex flex-col justify-between px-3.5 pt-2.5 pb-2.5">
        {/* TOP BLOCK: Compact Date Badge + Fiery Chakra Reserve + Nine-Tails Clock */}
        <div className="space-y-3">
          <div className="flex items-center justify-between gap-2">
            {settings.showDateWidget ? (
              <div className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-[9px] bg-[#14090A]/75 border border-[#FFB627]/30 backdrop-blur-sm">
                <span className="w-1.5 h-1.5 rounded-[2px] bg-[#C92820]" />
                <span className="text-[9.5px] font-bold tracking-[0.09em] text-[#FFF5EB]">
                  {dateLabel}
                </span>
              </div>
            ) : (
              <span />
            )}

            {settings.showBatteryWidget && (
              <div
                className={`relative min-w-[126px] px-2.5 py-1 rounded-[8px] bg-[#140809]/82 border ${
                  isCharging
                    ? `border-[#FFB627]/75 ${animateEnabled ? 'animate-chakra-pulse' : ''}`
                    : 'border-[#C92820]/55'
                }`}
              >
                <div className="flex items-center justify-between text-[8.5px] font-extrabold tracking-[0.11em]">
                  <span
                    className={`inline-flex items-center gap-1 ${
                      isCharging ? 'text-[#FFE184]' : 'text-[#FFB627]'
                    }`}
                  >
                    {isCharging && <Zap className="w-2.5 h-2.5 fill-[#FFE184]" />}
                    {isCharging ? 'SURGING' : 'CHAKRA'}
                  </span>
                  <span className="text-[10.5px] text-[#FFF5EB] tabular-nums">
                    {batteryPercent}%
                  </span>
                </div>
                <div className="mt-1 relative h-[5px] rounded-full bg-[#280D0D] overflow-hidden">
                  <div
                    className="relative h-full rounded-full transition-all duration-300 overflow-hidden"
                    style={{
                      width: `${Math.max(4, Math.min(100, batteryPercent))}%`,
                      background:
                        'linear-gradient(90deg, #8B1410 0%, #C92820 38%, #F26419 72%, #FFD166 100%)',
                    }}
                  >
                    {isCharging && animateEnabled && (
                      <span
                        className="absolute inset-y-0 w-10 animate-chakra-sheen"
                        style={{
                          background:
                            'linear-gradient(90deg, transparent, rgba(255,246,214,0.88), transparent)',
                        }}
                      />
                    )}
                  </div>
                </div>
              </div>
            )}
          </div>

          {/* Nine-Tails Clock with vertical-slit Kurama eye divider */}
          <div className="flex flex-col items-center gap-1 pt-0.5">
            <div className="flex items-center gap-2.5">
              <span
                className={`font-display font-bold tracking-tight text-[#FFF5EB] tabular-nums leading-none ${
                  settings.clockStyle === 'compact' ? 'text-[38px]' : 'text-[52px]'
                }`}
              >
                {displayHour}
              </span>

              {/* Signature pulsing vertical-slit Kurama eye */}
              <svg
                width="24"
                height="34"
                viewBox="0 0 24 34"
                className={animateEnabled ? 'animate-kurama-eye' : ''}
                aria-hidden="true"
              >
                <defs>
                  <radialGradient id="kuramaEyeGlow" cx="50%" cy="50%" r="50%">
                    <stop offset="0%" stopColor="#C92820" stopOpacity="0.65" />
                    <stop offset="65%" stopColor="#F26419" stopOpacity="0.22" />
                    <stop offset="100%" stopColor="#F26419" stopOpacity="0" />
                  </radialGradient>
                </defs>
                <circle cx="12" cy="17" r="12" fill="url(#kuramaEyeGlow)" />
                <path
                  d="M2 17 Q12 7 22 17 Q12 27 2 17 Z"
                  fill="#C92820"
                  stroke="#FFB627"
                  strokeWidth="1.4"
                />
                <path d="M12 10 Q14.8 17 12 24 Q9.2 17 12 10 Z" fill="#0A0303" />
              </svg>

              <div className="flex items-end gap-1">
                <span
                  className={`font-display font-bold tracking-tight text-[#FFB627] tabular-nums leading-none ${
                    settings.clockStyle === 'compact' ? 'text-[38px]' : 'text-[52px]'
                  }`}
                >
                  {displayMin}
                </span>
                {!settings.use24Hour && (
                  <span className="text-[10px] font-extrabold tracking-[0.12em] text-[#E84A38] pb-1.5">
                    {amPm}
                  </span>
                )}
              </div>
            </div>

            {settings.showGreeting && (
              <div className="flex items-center gap-2">
                <span className="w-4 h-px bg-gradient-to-r from-transparent to-[#C92820]" />
                <span className="text-[9px] font-semibold uppercase tracking-[0.15em] text-[#E8CBB8]">
                  {resolvePackQuote(pack, quoteIndex, hours24)}
                </span>
                <span className="w-4 h-px bg-gradient-to-l from-transparent to-[#C92820]" />
              </div>
            )}
          </div>
        </div>

        {/* CENTER BREATHING ZONE — unobstructed Naruto & Kurama artwork */}
        <div className="flex-1 min-h-[120px]" />

        {/* LOWER BLOCK: Chakra Orbit + Compact Media Bar + Flat Crimson-Gold Dock */}
        <div className="space-y-2">
          {/* Chakra Orbit Curved Arc Navigation */}
          <div className="relative w-full h-[150px] select-none">
            {/* Guide arc SVG */}
            <svg
              viewBox="0 0 100 100"
              preserveAspectRatio="none"
              className="absolute inset-0 w-full h-full pointer-events-none"
            >
              <defs>
                <linearGradient id="kuramaArcGrad" x1="0%" y1="0%" x2="100%" y2="0%">
                  <stop offset="0%" stopColor="#C92820" stopOpacity="0.08" />
                  <stop offset="28%" stopColor="#F26419" stopOpacity="0.4" />
                  <stop offset="50%" stopColor="#FFB627" stopOpacity="0.65" />
                  <stop offset="72%" stopColor="#F26419" stopOpacity="0.4" />
                  <stop offset="100%" stopColor="#C92820" stopOpacity="0.08" />
                </linearGradient>
              </defs>
              <path
                d="M 9 56 Q 50 -2 91 56"
                fill="none"
                stroke="url(#kuramaArcGrad)"
                strokeWidth="0.8"
                strokeLinecap="round"
              />
            </svg>

            {/* Orbit shortcut nodes */}
            {arcPositions.map(({ slot, xPct, yPct }) => {
              const target = getDemoApp(slot.assignedPackage ?? slot.fallbackPackage);
              const label = target?.label ?? slot.defaultTitle;
              return (
                <button
                  key={slot.slotId}
                  type="button"
                  onClick={() => handleOrbitTap(slot)}
                  onContextMenu={(e) => {
                    if (miniature) return;
                    e.preventDefault();
                    onAssignOrbitSlot?.(slot);
                  }}
                  title="Tap to open · Right-click to reassign"
                  className="absolute -translate-x-1/2 -translate-y-1/2 flex flex-col items-center gap-0.5 group cursor-pointer active:scale-90 transition-transform"
                  style={{ left: `${xPct}%`, top: `${yPct}%` }}
                >
                  <span className="w-[42px] h-[42px] rounded-full p-[1.5px] bg-gradient-to-br from-[#FFB627] via-[#F26419] to-[#C92820] shadow-[0_0_12px_rgba(201,40,32,0.45)] flex items-center justify-center">
                    <span className="w-full h-full rounded-full bg-[#120809] flex items-center justify-center overflow-hidden">
                      {target ? (
                        <SageModeAppIcon app={target} pixelOverride={28} />
                      ) : (
                        <Grid className="w-4 h-4 text-[#FFB627]" />
                      )}
                    </span>
                  </span>
                  <span className="text-[8.5px] font-semibold text-[#FFF0E0] max-w-[52px] truncate drop-shadow">
                    {label}
                  </span>
                </button>
              );
            })}

            {/* Central rotating Kurama Chakra Seal Emblem (opens App Drawer) */}
            <button
              type="button"
              onClick={() => !miniature && setDrawerOpen(true)}
              aria-label="Open Kurama App Drawer"
              className="absolute left-1/2 bottom-0 -translate-x-1/2 flex flex-col items-center cursor-pointer active:scale-90 transition-transform"
            >
              <span className="relative w-[62px] h-[62px] rounded-full flex items-center justify-center">
                <span
                  className="absolute inset-0 rounded-full"
                  style={{
                    background:
                      'radial-gradient(circle, rgba(255,182,39,0.42) 0%, rgba(201,40,32,0.34) 52%, transparent 72%)',
                  }}
                />
                <span className="relative w-[50px] h-[50px] rounded-full bg-[#100708] flex items-center justify-center">
                  <svg
                    viewBox="0 0 60 60"
                    className={`w-full h-full ${animateEnabled ? 'animate-kurama-seal' : ''}`}
                  >
                    <circle
                      cx="30"
                      cy="30"
                      r="25"
                      fill="none"
                      stroke="#FFB627"
                      strokeWidth="2.2"
                      strokeDasharray="30 22"
                      strokeLinecap="round"
                    />
                    <circle
                      cx="30"
                      cy="30"
                      r="25"
                      fill="none"
                      stroke="#C92820"
                      strokeWidth="2.2"
                      strokeDasharray="24 28"
                      strokeDashoffset="26"
                      strokeLinecap="round"
                    />
                  </svg>
                  <svg
                    viewBox="0 0 60 60"
                    className={`absolute inset-0 w-full h-full ${
                      animateEnabled ? 'animate-kurama-seal-reverse' : ''
                    }`}
                  >
                    <circle
                      cx="30"
                      cy="30"
                      r="16"
                      fill="none"
                      stroke="#FFE184"
                      strokeWidth="1.6"
                      strokeDasharray="28 22"
                      strokeLinecap="round"
                    />
                  </svg>
                  <span
                    className="absolute w-3.5 h-3.5 rounded-full"
                    style={{
                      background:
                        'radial-gradient(circle, #FFF8E0 0%, #FFB627 48%, #C92820 100%)',
                      boxShadow: '0 0 12px rgba(255,182,39,0.85)',
                    }}
                  />
                </span>
              </span>
              <span className="text-[8px] font-extrabold tracking-[0.16em] text-[#FFB627] -mt-0.5">
                APPS
              </span>
            </button>
          </div>

          {/* Ultra-compact Kurama Media Player (zero fabricated song metadata) */}
          {settings.showMusicWidget && (
            <div
              className={`flex items-center justify-between gap-2 px-2.5 py-1.5 rounded-[11px] bg-gradient-to-r from-[#1A0A0B]/88 to-[#0E0708]/92 border ${
                isPlaying ? 'border-[#FFB627]/55' : 'border-[#C92820]/38'
              }`}
            >
              <button
                type="button"
                onClick={() => {
                  const music = getDemoApp('com.spotify.music');
                  if (!miniature && music) onLaunchApp?.(music);
                }}
                className="flex items-center gap-2 min-w-0 cursor-pointer text-left"
              >
                <span className="flex items-end gap-[2px] h-3.5 shrink-0">
                  {[0.45, 0.95, 0.6, 0.85].map((h, i) => (
                    <span
                      key={i}
                      className={`w-[2.5px] rounded-full ${
                        isPlaying && animateEnabled ? 'animate-music-wave' : ''
                      }`}
                      style={{
                        height: `${isPlaying ? h * 14 : 4}px`,
                        backgroundColor: i % 2 === 0 ? '#C92820' : '#FFB627',
                        animationDelay: `${i * 0.14}s`,
                      }}
                    />
                  ))}
                </span>
                <span className="min-w-0">
                  <span className="block text-[10.5px] font-semibold text-[#FFF5EB] leading-tight truncate">
                    {isPlaying ? 'Audio Active' : 'Media Ready'}
                  </span>
                  <span className="block text-[8.5px] text-[#B5948B] leading-tight truncate">
                    {isPlaying ? 'Tap to open player' : 'Tap to launch music'}
                  </span>
                </span>
              </button>

              <div className="flex items-center gap-1 shrink-0">
                <button
                  type="button"
                  aria-label="Previous track"
                  onClick={() => !miniature && onShowToast?.('Previous track')}
                  className="w-6 h-6 flex items-center justify-center text-[#E0C8B8] hover:text-[#FFF5EB] cursor-pointer"
                >
                  <SkipBack className="w-3.5 h-3.5" />
                </button>
                <button
                  type="button"
                  aria-label={isPlaying ? 'Pause' : 'Play'}
                  onClick={() => !miniature && setIsPlaying((p) => !p)}
                  className="w-7 h-7 rounded-[8px] flex items-center justify-center text-[#0A0404] cursor-pointer"
                  style={{
                    background: 'linear-gradient(135deg, #C92820 0%, #F26419 52%, #FFB627 100%)',
                  }}
                >
                  {isPlaying ? (
                    <Pause className="w-3.5 h-3.5 fill-current" />
                  ) : (
                    <Play className="w-3.5 h-3.5 fill-current ml-0.5" />
                  )}
                </button>
                <button
                  type="button"
                  aria-label="Next track"
                  onClick={() => !miniature && onShowToast?.('Next track')}
                  className="w-6 h-6 flex items-center justify-center text-[#E0C8B8] hover:text-[#FFF5EB] cursor-pointer"
                >
                  <SkipForward className="w-3.5 h-3.5" />
                </button>
              </div>
            </div>
          )}

          {/* Sleek Flat Volcanic-Black Crimson/Gold Dock (no floating pill / no center Rasengan) */}
          <div className="relative overflow-hidden rounded-[13px] bg-gradient-to-b from-[#190A0B]/92 to-[#080506]/96 border border-[#C92820]/55 px-2.5 py-2">
            {/* Top crimson-gold highlight hairline */}
            <div
              className="absolute inset-x-0 top-0 h-[1.5px] pointer-events-none"
              style={{
                background:
                  'linear-gradient(90deg, transparent 0%, #C92820 28%, #FFB627 50%, #C92820 72%, transparent 100%)',
              }}
            />
            <div className="flex items-center justify-between gap-2">
              {dockApps.map((app) => (
                <button
                  key={app.packageName}
                  type="button"
                  onClick={() => !miniature && onLaunchApp?.(app)}
                  aria-label={app.label}
                  className="w-[42px] h-[42px] rounded-[11px] bg-[#14090A] border border-[#FFB627]/28 hover:border-[#FFB627]/65 flex items-center justify-center cursor-pointer active:scale-90 transition-all"
                >
                  <SageModeAppIcon app={app} pixelOverride={32} />
                </button>
              ))}
              <button
                type="button"
                aria-label="Open App Drawer"
                onClick={() => !miniature && setDrawerOpen(true)}
                className="w-[42px] h-[42px] rounded-[11px] bg-[#C92820]/22 border border-[#FFB627]/52 hover:bg-[#C92820]/35 flex items-center justify-center text-[#FFB627] cursor-pointer active:scale-90 transition-all"
              >
                <Grid className="w-4 h-4" />
              </button>
            </div>
          </div>
        </div>
      </div>

      {/* Theme-Aware Kurama App Drawer (deep volcanic black + crimson wash + molten gold search) */}
      {!miniature && drawerOpen && (
        <div className="absolute inset-0 z-30 flex flex-col bg-[#070506] overflow-hidden">
          <img
            src={wallpaperSrc}
            alt=""
            className="absolute inset-0 w-full h-full object-cover opacity-30 pointer-events-none"
          />
          <div
            className="absolute inset-0 pointer-events-none"
            style={{
              background:
                'radial-gradient(circle at 50% 25%, rgba(201,40,32,0.28) 0%, transparent 62%), linear-gradient(180deg, rgba(10,4,5,0.88) 0%, rgba(26,7,8,0.80) 45%, rgba(7,5,6,0.96) 100%)',
            }}
          />

          <div className="relative z-10 flex-1 min-h-0 flex flex-col px-4 pt-3 pb-3">
            <div className="flex items-center justify-between mb-2.5">
              <div>
                <h2 className="font-display text-lg font-bold text-[#FFF5EB] leading-tight">
                  Applications
                </h2>
                <p className="text-[10px] text-[#C9A69C]">
                  {drawerApps.length} installed · Kurama Edition
                </p>
              </div>
              <button
                type="button"
                aria-label="Close drawer"
                onClick={() => setDrawerOpen(false)}
                className="w-8 h-8 rounded-full bg-[#1C0B0C]/80 border border-[#FFB627]/35 flex items-center justify-center text-[#FFB627] cursor-pointer"
              >
                <ChevronDown className="w-4 h-4" />
              </button>
            </div>

            {/* Molten-gold Search Bar */}
            <div className="flex items-center gap-2 h-10 px-3 rounded-[14px] bg-[#190A0B]/92 border border-[#FFB627]/50 focus-within:border-[#FFB627]">
              <Search className="w-4 h-4 text-[#FFB627] shrink-0" />
              <input
                type="text"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder="Search installed apps..."
                className="flex-1 min-w-0 bg-transparent text-xs text-[#FFF5EB] placeholder:text-[#A98880] focus:outline-none"
              />
              {searchQuery && (
                <button
                  type="button"
                  onClick={() => setSearchQuery('')}
                  className="text-[#E0C8B8] cursor-pointer"
                >
                  <X className="w-3.5 h-3.5" />
                </button>
              )}
            </div>

            {/* Fiery Crimson Category Chips */}
            <div className="flex items-center gap-1.5 mt-2.5 overflow-x-auto phone-scroll shrink-0">
              {(
                [
                  ['all', `All (${categoryCounts.all})`],
                  ['apps', `Apps (${categoryCounts.apps})`],
                  ['games', `Games (${categoryCounts.games})`],
                  ['tools', `Tools (${categoryCounts.tools})`],
                ] as Array<['all' | AppCategory, string]>
              ).map(([id, label]) => {
                const selected = category === id && !searchQuery;
                return (
                  <button
                    key={id}
                    type="button"
                    onClick={() => {
                      setCategory(id);
                      if (searchQuery) setSearchQuery('');
                    }}
                    className={`px-3 py-1 rounded-[10px] text-[10.5px] font-semibold whitespace-nowrap border cursor-pointer transition-colors ${
                      selected
                        ? 'bg-[#C92820]/35 border-[#FFB627]/72 text-[#FFE184]'
                        : 'bg-[#1A0A0B]/80 border-[#C92820]/28 text-[#D8B8AE] hover:border-[#C92820]/55'
                    }`}
                  >
                    {label}
                  </button>
                );
              })}
            </div>

            {/* App Grid */}
            <div className="flex-1 min-h-0 overflow-y-auto phone-scroll mt-3">
              {drawerApps.length === 0 ? (
                <div className="py-10 text-center space-y-1">
                  <Music className="w-5 h-5 text-[#FFB627]/60 mx-auto" />
                  <p className="text-xs font-semibold text-[#FFF5EB]">No matching applications</p>
                </div>
              ) : (
                <div
                  className="grid gap-y-3 gap-x-2 pb-4"
                  style={{ gridTemplateColumns: `repeat(${settings.drawerColumns}, minmax(0, 1fr))` }}
                >
                  {drawerApps.map((app) => (
                    <button
                      key={app.packageName}
                      type="button"
                      onClick={() => handleLaunchDrawerApp(app)}
                      className="flex flex-col items-center gap-1.5 cursor-pointer group active:scale-95 transition-transform"
                    >
                      <span className="relative">
                        <span className={app.isFrozen ? 'opacity-45 block' : 'block'}>
                          <SageModeAppIcon app={app} size={settings.iconSize} />
                        </span>
                        {app.isFrozen && (
                          <span className="absolute -bottom-1 left-1/2 -translate-x-1/2 px-1 py-0.5 rounded bg-[#0E1622] border border-[#7BC8FF]/70 text-[7px] font-bold text-[#9ED8FF] tracking-wide">
                            FROZEN
                          </span>
                        )}
                      </span>
                      {settings.showDrawerLabels && (
                        <span
                          className={`text-[10px] leading-tight text-center line-clamp-2 max-w-full ${
                            app.isFrozen ? 'text-[#B5948B]' : 'text-[#FFF5EB]'
                          }`}
                        >
                          {app.label}
                        </span>
                      )}
                    </button>
                  ))}
                </div>
              )}
            </div>
          </div>

          {/* Frozen app inspection dialog */}
          {frozenDialogApp && (
            <div className="absolute inset-0 z-40 bg-black/78 backdrop-blur-sm flex items-center justify-center p-5">
              <div className="w-full rounded-[18px] bg-[#180B0C] border border-[#FFB627]/40 p-4 space-y-2.5">
                <div className="flex items-center gap-2 text-[#9ED8FF]">
                  <Snowflake className="w-4 h-4" />
                  <h3 className="text-sm font-bold text-[#FFF5EB]">
                    {frozenDialogApp.label} is frozen
                  </h3>
                </div>
                <p className="text-[11px] text-[#C9A69C] leading-relaxed">
                  This app is disabled or suspended by Android. Open App Info to inspect or re-enable it.
                </p>
                <div className="flex justify-end gap-2 pt-1">
                  <button
                    type="button"
                    onClick={() => setFrozenDialogApp(null)}
                    className="px-3 py-1.5 rounded-[9px] text-[11px] font-semibold text-[#C9A69C] cursor-pointer"
                  >
                    Close
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      onShowToast?.(`Opened App Info: ${frozenDialogApp.packageName}`);
                      setFrozenDialogApp(null);
                    }}
                    className="px-3 py-1.5 rounded-[9px] bg-[#C92820] text-[11px] font-semibold text-[#FFF5EB] cursor-pointer"
                  >
                    App Info
                  </button>
                </div>
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  );

  if (miniature) {
    return (
      <div className="w-full h-full overflow-hidden flex items-start justify-center bg-[#070506]">
        <div style={{ transform: 'scale(0.46)', transformOrigin: 'top center' }}>{content}</div>
      </div>
    );
  }

  return content;
}
