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
  Snowflake,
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
 * Minato Namikaze Edition — The Yellow Flash (browser preview mirror of `ui/minato/*`).
 *
 * Driven strictly by the synced `MinatoYellowFlashPack` data & real assets served from
 * `/android-theme-assets/themes/minato_yellow_flash/`.
 */

const GOLDEN_PARTICLES = Array.from({ length: 20 }, (_, idx) => {
  const seed = (idx + 1) * 41;
  return {
    id: idx,
    left: ((seed * 17) % 92) + 4,
    bottom: (seed * 29) % 78,
    size: 2 + ((seed * 7) % 3),
    duration: 4.4 + ((seed * 13) % 36) / 10,
    delay: ((seed * 11) % 45) / 10,
    isBlue: idx % 4 === 0,
  };
});

function HiraishinCrest({
  size = 24,
  animate = true,
  primary = '#FFD84D',
  accent = '#38BDF8',
}: {
  size?: number;
  animate?: boolean;
  primary?: string;
  accent?: string;
}) {
  return (
    <div
      className="relative inline-flex items-center justify-center shrink-0"
      style={{ width: size, height: size }}
    >
      <svg
        width={size}
        height={size}
        viewBox="0 0 36 36"
        fill="none"
        className={animate ? 'animate-rasengan-spin' : ''}
        style={{ animationDuration: '14s' }}
        aria-hidden="true"
      >
        <circle cx="18" cy="18" r="15.5" stroke={primary} strokeOpacity="0.32" strokeWidth="1" strokeDasharray="4 4" />
        <path d="M18 3L21 8L18 9.5L15 8Z" fill={accent} fillOpacity="0.7" />
      </svg>
      <svg
        width={Math.round(size * 0.72)}
        height={Math.round(size * 0.72)}
        viewBox="0 0 24 24"
        fill="none"
        className="absolute"
        aria-hidden="true"
      >
        <path d="M12 2L14.8 8.2L12 10.4L9.2 8.2L12 2Z" stroke={primary} strokeWidth="1.7" fill={`${primary}28`} strokeLinejoin="round" />
        <path d="M12 8.2L19.4 5.2L15.6 11.4L12 10.4Z" stroke={primary} strokeWidth="1.5" strokeLinejoin="round" />
        <path d="M12 8.2L4.6 5.2L8.4 11.4L12 10.4Z" stroke={primary} strokeWidth="1.5" strokeLinejoin="round" />
        <path d="M12 10.4V18.8" stroke="#F8FAFC" strokeWidth="1.8" strokeLinecap="round" />
        <circle cx="12" cy="20.4" r="1.5" stroke={primary} strokeWidth="1.4" />
      </svg>
    </div>
  );
}

function RasenganOrb({
  size = 44,
  animate = true,
  blue = '#38BDF8',
}: {
  size?: number;
  animate?: boolean;
  blue?: string;
}) {
  return (
    <div
      className="relative flex items-center justify-center pointer-events-none"
      style={{ width: size, height: size }}
      aria-hidden="true"
    >
      <span
        className="absolute inset-[-32%] rounded-full"
        style={{
          background: `radial-gradient(circle, ${blue}55 0%, ${blue}1C 45%, transparent 72%)`,
        }}
      />
      <svg
        width={size}
        height={size}
        viewBox="0 0 48 48"
        fill="none"
        className={animate ? 'animate-rasengan-spin-fast' : ''}
      >
        <circle cx="24" cy="24" r="18" stroke={blue} strokeWidth="1.6" strokeOpacity="0.8" />
        <path d="M24 6C34 9 39 18 35 28" stroke="#E0F2FE" strokeWidth="1.9" strokeLinecap="round" />
        <path d="M41 24C38 34 29 39 19 35" stroke={blue} strokeWidth="1.8" strokeLinecap="round" />
        <path d="M24 42C14 39 9 30 13 20" stroke="#BAE6FD" strokeWidth="1.7" strokeLinecap="round" />
      </svg>
      <svg
        width={Math.round(size * 0.72)}
        height={Math.round(size * 0.72)}
        viewBox="0 0 36 36"
        fill="none"
        className={`absolute ${animate ? 'animate-rasengan-spin-reverse' : ''}`}
      >
        <circle cx="18" cy="18" r="11" stroke="#F8FAFC" strokeWidth="1.4" strokeDasharray="8 6" />
        <circle cx="18" cy="18" r="5.5" fill="#F8FAFC" fillOpacity="0.92" />
      </svg>
    </div>
  );
}

export default function MinatoHomeContent({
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
  const [cutoutFailed, setCutoutFailed] = useState(false);

  const drawerOpen = drawerOpenExternal ?? internalDrawerOpen;
  const setDrawerOpen = (next: boolean) => {
    setInternalDrawerOpen(next);
    onDrawerOpenChange?.(next);
  };

  const bgSkySrc = customWallpaperUrl || pack.extraAssets.bgSkyLayer || pack.artworkUrls.homeWallpaper;
  const cutoutSrc = customWallpaperUrl ? null : (pack.extraAssets.foregroundCutout || pack.artworkUrls.characterCutout);

  useEffect(() => {
    setBgFailed(false);
    setCutoutFailed(false);
  }, [bgSkySrc, cutoutSrc]);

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

  const particleCount = !animateEnabled
    ? 0
    : settings.animationIntensity === 'subtle'
      ? 8
      : settings.animationIntensity === 'balanced'
        ? 14
        : 20;

  const hours24 = now.getHours();
  const displayHour = settings.use24Hour
    ? String(hours24).padStart(2, '0')
    : String(hours24 % 12 || 12).padStart(2, '0');
  const displayMin = String(now.getMinutes()).padStart(2, '0');
  const amPm = hours24 >= 12 ? 'PM' : 'AM';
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

  const gold = pack.paletteTokens.primaryAccent;
  const flashYellow = pack.paletteTokens.secondaryAccent;
  const rasenganBlue = pack.paletteTokens.sageAccent;
  const bgDeep = pack.paletteTokens.backgroundDeep;

  const launchDemo = (app?: DemoAppEntry, fallbackLabel?: string) => {
    if (miniature) return;
    if (app) {
      onLaunchApp?.(app);
    } else if (fallbackLabel) {
      onShowToast?.(`Preview · ${fallbackLabel}`);
    }
  };

  return (
    <div
      className="relative flex-1 min-h-0 h-full w-full overflow-hidden flex flex-col select-none"
      style={{ backgroundColor: bgDeep }}
    >
      {/* Layer 1: Hokage Monument Night Sky */}
      {!bgFailed && bgSkySrc ? (
        <img
          src={bgSkySrc}
          alt={`${pack.character} night sky backdrop`}
          onError={() => setBgFailed(true)}
          className="absolute inset-0 w-full h-full object-cover object-center pointer-events-none"
        />
      ) : (
        <CharacterArtworkSlot
          src={null}
          alt={pack.editionTitle}
          character={pack.character}
          transformation={pack.transformation}
          expectedFilename={pack.expectedExtraAssets.bgSkyLayer || pack.expectedAssets.homeWallpaper}
          accent={gold}
          secondaryAccent={rasenganBlue}
          variant="wallpaper"
          showLabel={!miniature}
          className="absolute inset-0"
        />
      )}

      {/* Layer 2: Ambient Yellow Flash Streak & Golden Burst behind Minato */}
      {animateEnabled && (
        <div className="absolute inset-0 overflow-hidden pointer-events-none">
          <div
            className="animate-minato-streak absolute top-[38%] left-[-25%] w-[150%] h-[56px]"
            style={{
              background: `linear-gradient(90deg, transparent 0%, ${gold}00 22%, ${flashYellow}88 52%, ${rasenganBlue}44 74%, transparent 100%)`,
              filter: 'blur(6px)',
            }}
          />
          <div
            className="animate-minato-flash absolute top-[30%] left-[22%] w-[190px] h-[190px] rounded-full"
            style={{
              background: `radial-gradient(circle, ${flashYellow}66 0%, ${gold}24 42%, transparent 72%)`,
            }}
          />
        </div>
      )}

      {/* Layer 3: Independent Transparent Minato Foreground Cutout (with genuine teleportation snap) */}
      {cutoutSrc && !cutoutFailed && (
        <img
          src={cutoutSrc}
          alt={pack.editionTitle}
          onError={() => setCutoutFailed(true)}
          className={`pointer-events-none absolute inset-x-0 bottom-[10%] mx-auto h-[68%] w-auto max-w-[94%] object-contain object-bottom ${
            animateEnabled ? 'animate-minato-teleport' : ''
          }`}
        />
      )}

      {/* Layer 4: Multi-layer swirling Rasengan Orb beside Minato */}
      {!miniature && (
        <div className="pointer-events-none absolute right-[12%] top-[44%] z-[3]">
          <RasenganOrb size={46} animate={animateEnabled} blue={rasenganBlue} />
        </div>
      )}

      {/* Layer 5: Flying Raijin Kunai trails */}
      {animateEnabled &&
        [0, 1].map((idx) => (
          <div
            key={idx}
            className="animate-minato-kunai pointer-events-none absolute z-[3]"
            style={{
              top: idx === 0 ? '36%' : '56%',
              left: '-6%',
              animationDuration: idx === 0 ? '7.2s' : '9.4s',
              animationDelay: idx === 0 ? '0.6s' : '3.8s',
            }}
          >
            <div className="flex items-center gap-1">
              <span
                className="block h-[1.5px] w-14 rounded-full"
                style={{
                  background: `linear-gradient(90deg, transparent, ${flashYellow})`,
                }}
              />
              <HiraishinCrest size={20} animate={false} primary={flashYellow} accent={rasenganBlue} />
            </div>
          </div>
        ))}

      {/* Layer 6: Golden Chakra & Electric-Blue Particles */}
      {particleCount > 0 && (
        <div className="absolute inset-0 overflow-hidden pointer-events-none z-[4]">
          {GOLDEN_PARTICLES.slice(0, particleCount).map((p) => (
            <span
              key={p.id}
              className="animate-shinobi-float absolute rounded-full"
              style={{
                left: `${p.left}%`,
                bottom: `${p.bottom}%`,
                width: `${p.size}px`,
                height: `${p.size}px`,
                backgroundColor: p.isBlue ? rasenganBlue : flashYellow,
                boxShadow: `0 0 ${p.size * 3}px ${p.isBlue ? rasenganBlue : gold}`,
                animationDuration: `${p.duration}s`,
                animationDelay: `${p.delay}s`,
              }}
            />
          ))}
        </div>
      )}

      {/* Top/Bottom Contrast Scrims keeping Minato's cloak & face unobstructed */}
      <div
        className="absolute inset-0 pointer-events-none z-[5]"
        style={{
          background: `linear-gradient(180deg, ${bgDeep}CC 0%, ${bgDeep}38 24%, transparent 44%, transparent 58%, ${bgDeep}E0 84%, ${bgDeep}FA 100%)`,
        }}
      />

      {/* Foreground Vertical Layout matching MinatoHomeContent.kt */}
      <div className={`relative z-10 flex-1 min-h-0 flex flex-col justify-between ${miniature ? 'p-2.5' : 'px-4 pt-3 pb-3'}`}>
        {/* TOP: Compact Status Bar + Fourth Hokage Digital Timepiece */}
        <div className="space-y-2">
          <div className="flex items-center justify-between gap-2">
            {settings.showDateWidget && (
              <div
                className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-[10px] border backdrop-blur-md"
                style={{
                  backgroundColor: `${bgDeep}B8`,
                  borderColor: `${gold}55`,
                }}
              >
                <span className="w-1.5 h-1.5 rotate-45" style={{ backgroundColor: flashYellow }} />
                <span className={miniature ? 'text-[7px] font-medium text-[#F8FAFC]' : 'text-[10px] font-semibold tracking-wide text-[#F8FAFC]'}>
                  {dateLabel}
                </span>
              </div>
            )}

            {settings.showBatteryWidget && (
              <div
                className="inline-flex items-center gap-1.5 px-2 py-1 rounded-[10px] border backdrop-blur-md"
                style={{
                  backgroundColor: `${bgDeep}B8`,
                  borderColor: `${isCharging ? flashYellow : rasenganBlue}55`,
                }}
              >
                <Zap className={miniature ? 'w-2 h-2' : 'w-3 h-3'} style={{ color: isCharging ? flashYellow : rasenganBlue }} />
                <span className={miniature ? 'text-[7px] font-mono text-[#F8FAFC]' : 'text-[10px] font-mono font-semibold text-[#F8FAFC] tabular-nums'}>
                  {batteryPercent}%
                </span>
              </div>
            )}
          </div>

          <div className="pt-0.5">
            <div className="flex items-baseline gap-1 leading-none">
              <span
                className={`font-display font-bold tracking-tight text-[#F8FAFC] tabular-nums ${
                  miniature ? 'text-[22px]' : 'text-[46px]'
                }`}
                style={{ textShadow: `0 2px 16px ${bgDeep}` }}
              >
                {displayHour}
              </span>
              <span
                className={`font-display font-light ${miniature ? 'text-[18px]' : 'text-[38px]'}`}
                style={{ color: rasenganBlue }}
              >
                :
              </span>
              <span
                className={`font-display font-bold tracking-tight tabular-nums ${
                  miniature ? 'text-[22px]' : 'text-[46px]'
                }`}
                style={{ color: flashYellow, textShadow: `0 0 18px ${gold}55` }}
              >
                {displayMin}
              </span>
              {!settings.use24Hour && (
                <span className={`font-mono font-semibold uppercase ml-1 ${miniature ? 'text-[6px]' : 'text-[10px]'}`} style={{ color: '#94A3B8' }}>
                  {amPm}
                </span>
              )}
            </div>
            {settings.showGreeting && (
              <div className="mt-1 flex items-center gap-1.5">
                <span className="h-[1px] w-4 rounded-full" style={{ backgroundColor: gold }} />
                <span className={`font-medium truncate ${miniature ? 'text-[6.5px]' : 'text-[11px]'}`} style={{ color: '#E2E8F0' }}>
                  {activeQuote}
                </span>
              </div>
            )}
          </div>
        </div>

        {/* CENTER BREATHING ROOM — keeps Minato's face & cloak clean */}
        <div className="flex-1 min-h-0" />

        {/* LOWER: Horizontal Flying Raijin Seal-Bar + Music Strip + Hokage Dock */}
        <div className={miniature ? 'space-y-1.5' : 'space-y-2.5'}>
          {/* Flying Raijin Horizontal Seal-Bar Navigation */}
          <div
            className={`relative border backdrop-blur-md overflow-hidden ${miniature ? 'px-1.5 py-1.5 rounded-[10px]' : 'px-2.5 py-2.5 rounded-[12px]'}`}
            style={{
              background: `linear-gradient(90deg, ${bgDeep}E6 0%, #141926F0 50%, ${bgDeep}E6 100%)`,
              borderColor: `${gold}88`,
              boxShadow: `0 0 24px ${gold}18`,
            }}
          >
            <div
              className="pointer-events-none absolute left-3 right-3 top-[46%] h-[1.5px]"
              style={{
                background: `linear-gradient(90deg, transparent, ${gold}70, ${flashYellow}, ${rasenganBlue}70, transparent)`,
              }}
            />
            <div className="relative flex items-center justify-between gap-1">
              <button
                type="button"
                onClick={() => !miniature && setDrawerOpen(true)}
                className="flex-1 flex flex-col items-center gap-0.5 cursor-pointer"
              >
                <span
                  className={`${miniature ? 'w-5 h-5' : 'w-8 h-8'} rounded-[7px] border flex items-center justify-center bg-[#0B0E17]/90`}
                  style={{ borderColor: `${gold}66` }}
                >
                  <Grid className={miniature ? 'w-2.5 h-2.5' : 'w-3.5 h-3.5'} style={{ color: flashYellow }} />
                </span>
                {!miniature && <span className="text-[9px] font-semibold text-[#E2E8F0]">Apps</span>}
              </button>

              <button
                type="button"
                onClick={() => {
                  if (miniature) return;
                  setIsPlaying((p) => !p);
                  onShowToast?.('Flying Raijin · Flash Audio');
                }}
                className="flex-1 flex flex-col items-center gap-0.5 cursor-pointer"
              >
                <span
                  className={`${miniature ? 'w-5 h-5' : 'w-8 h-8'} rounded-[7px] border flex items-center justify-center bg-[#0B0E17]/90`}
                  style={{ borderColor: `${rasenganBlue}77` }}
                >
                  <Music className={miniature ? 'w-2.5 h-2.5' : 'w-3.5 h-3.5'} style={{ color: rasenganBlue }} />
                </span>
                {!miniature && <span className="text-[9px] font-semibold text-[#E2E8F0]">Music</span>}
              </button>

              <button
                type="button"
                onClick={() => !miniature && setDrawerOpen(true)}
                aria-label="Open Flying Raijin App Drawer"
                className={`${miniature ? 'w-6 h-6' : 'w-10 h-10'} mx-0.5 rounded-[9px] border bg-[#0B0E17] flex items-center justify-center shrink-0 cursor-pointer`}
                style={{ borderColor: `${flashYellow}B0`, boxShadow: `0 0 12px ${gold}44` }}
              >
                <HiraishinCrest size={miniature ? 15 : 26} animate={animateEnabled} primary={flashYellow} accent={rasenganBlue} />
              </button>

              <button
                type="button"
                onClick={() => launchDemo(getDemoApp('com.android.gallery3d'), 'Gallery')}
                className="flex-1 flex flex-col items-center gap-0.5 cursor-pointer"
              >
                <span
                  className={`${miniature ? 'w-5 h-5' : 'w-8 h-8'} rounded-[7px] border flex items-center justify-center bg-[#0B0E17]/90`}
                  style={{ borderColor: `${gold}66` }}
                >
                  <ImageIcon className={miniature ? 'w-2.5 h-2.5' : 'w-3.5 h-3.5'} style={{ color: flashYellow }} />
                </span>
                {!miniature && <span className="text-[9px] font-semibold text-[#E2E8F0]">Gallery</span>}
              </button>

              <button
                type="button"
                onClick={() => !miniature && onOpenSettings?.()}
                className="flex-1 flex flex-col items-center gap-0.5 cursor-pointer"
              >
                <span
                  className={`${miniature ? 'w-5 h-5' : 'w-8 h-8'} rounded-[7px] border flex items-center justify-center bg-[#0B0E17]/90`}
                  style={{ borderColor: `${gold}66` }}
                >
                  <Settings className={miniature ? 'w-2.5 h-2.5' : 'w-3.5 h-3.5'} style={{ color: '#F8FAFC' }} />
                </span>
                {!miniature && <span className="text-[9px] font-semibold text-[#E2E8F0]">Settings</span>}
              </button>
            </div>
          </div>

          {/* Compact Obsidian-Gold Music Strip */}
          {settings.showMusicWidget && !miniature && (
            <div
              className="flex items-center justify-between gap-2 px-3 py-2 rounded-[12px] border backdrop-blur-md"
              style={{
                backgroundColor: '#0C101AE6',
                borderColor: `${gold}44`,
              }}
            >
              <div className="flex items-center gap-2 min-w-0">
                <span
                  className="w-7 h-7 rounded-[8px] flex items-center justify-center shrink-0"
                  style={{ backgroundColor: `${rasenganBlue}22`, border: `1px solid ${rasenganBlue}55` }}
                >
                  <Music className="w-3.5 h-3.5" style={{ color: rasenganBlue }} />
                </span>
                <div className="min-w-0">
                  <div className="text-[10.5px] font-semibold text-[#F8FAFC] truncate">
                    {isPlaying ? 'Flash Audio · Playing' : 'Flash Audio'}
                  </div>
                  <div className="text-[9px] text-[#94A3B8] truncate">
                    Simulated media control
                  </div>
                </div>
              </div>
              <div className="flex items-center gap-1">
                <button
                  type="button"
                  aria-label="Previous track"
                  onClick={() => onShowToast?.('Simulated · Previous track')}
                  className="w-6 h-6 rounded-full flex items-center justify-center text-[#E2E8F0] hover:bg-white/10 cursor-pointer"
                >
                  <SkipBack className="w-3 h-3" />
                </button>
                <button
                  type="button"
                  aria-label={isPlaying ? 'Pause' : 'Play'}
                  onClick={() => setIsPlaying((p) => !p)}
                  className="w-7 h-7 rounded-full flex items-center justify-center text-[#080A10] cursor-pointer"
                  style={{ backgroundColor: flashYellow }}
                >
                  {isPlaying ? <Pause className="w-3 h-3" /> : <Play className="w-3 h-3 ml-0.5" />}
                </button>
                <button
                  type="button"
                  aria-label="Next track"
                  onClick={() => onShowToast?.('Simulated · Next track')}
                  className="w-6 h-6 rounded-full flex items-center justify-center text-[#E2E8F0] hover:bg-white/10 cursor-pointer"
                >
                  <SkipForward className="w-3 h-3" />
                </button>
              </div>
            </div>
          )}

          {/* Hokage Dock Bar */}
          <div
            className={`flex items-center justify-around border backdrop-blur-md ${miniature ? 'py-1 px-1.5 rounded-[10px]' : 'py-2 px-2 rounded-[16px]'}`}
            style={{
              backgroundColor: `${bgDeep}EC`,
              borderColor: `${gold}58`,
            }}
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

      {/* Flying Raijin App Drawer */}
      {drawerOpen && !miniature && (
        <div
          className="absolute inset-0 z-30 flex flex-col backdrop-blur-xl"
          style={{
            background: `radial-gradient(circle at 50% 0%, ${gold}22 0%, ${bgDeep}F5 52%, ${bgDeep}FC 100%)`,
          }}
        >
          <div className="px-4 pt-3 pb-2 flex items-center justify-between border-b border-white/10">
            <div className="flex items-center gap-2">
              <HiraishinCrest size={22} animate={animateEnabled} primary={flashYellow} accent={rasenganBlue} />
              <div>
                <div className="font-display text-xs font-bold text-[#F8FAFC]">Flying Raijin Drawer</div>
                <div className="text-[9.5px] text-[#94A3B8]">{pack.character} · {pack.transformation}</div>
              </div>
            </div>
            <button
              type="button"
              aria-label="Close app drawer"
              onClick={() => setDrawerOpen(false)}
              className="w-8 h-8 rounded-full bg-white/8 flex items-center justify-center text-[#F8FAFC] cursor-pointer"
            >
              <ChevronDown className="w-4 h-4" />
            </button>
          </div>

          <div className="px-4 pt-3 space-y-2.5">
            <div
              className="flex items-center gap-2 h-9 px-3 rounded-[11px] border bg-[#0E1320]"
              style={{ borderColor: `${gold}44` }}
            >
              <Search className="w-3.5 h-3.5" style={{ color: flashYellow }} />
              <input
                type="text"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder={pack.drawerSpec.searchPlaceholder}
                className="flex-1 bg-transparent text-xs text-[#F8FAFC] placeholder:text-[#94A3B8] focus:outline-none"
              />
              {searchQuery && (
                <button type="button" onClick={() => setSearchQuery('')} className="text-[#94A3B8] cursor-pointer">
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
                    backgroundColor: category === cat ? gold : 'rgba(255,255,255,0.06)',
                    color: category === cat ? bgDeep : '#E2E8F0',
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
                    <span className="text-[10px] text-[#E2E8F0] truncate w-full text-center flex items-center justify-center gap-0.5">
                      {app.isFrozen && <Snowflake className="w-2.5 h-2.5 text-[#38BDF8]" />}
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
