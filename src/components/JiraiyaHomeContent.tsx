import { useEffect, useMemo, useState } from 'react';
import {
  ChevronDown,
  ChevronRight,
  Pause,
  Play,
  Search,
  Settings,
  SkipBack,
  SkipForward,
  Snowflake,
  X,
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
import { ShortcutEmblem } from './ShinobiBrand';

/**
 * Jiraiya Edition — The Legendary Toad Sage (browser preview mirror of `ui/jiraiya/*`).
 *
 * Driven strictly by the auto-synced `JiraiyaLegendaryToadSagePack` data & real assets served from
 * `/android-theme-assets/themes/jiraiya_legendary_toad_sage/`.
 */

const SAGE_PARTICLES = Array.from({ length: 20 }, (_, idx) => {
  const seed = (idx + 5) * 47;
  return {
    id: idx,
    left: ((seed * 17) % 90) + 5,
    bottom: (seed * 29) % 82,
    size: 2.2 + ((seed * 13) % 3),
    duration: 5.0 + ((seed * 11) % 36) / 10,
    delay: ((seed * 19) % 42) / 10,
    color:
      idx % 4 === 0
        ? '#F59E0B'
        : idx % 4 === 1
          ? '#EA580C'
          : idx % 4 === 2
            ? '#FAF3E0'
            : '#DC2626',
  };
});

function ToadSageEye({
  size,
  sageModeActive,
  animate,
  eyeUrl,
  onClick,
}: {
  size: number;
  sageModeActive: boolean;
  animate: boolean;
  eyeUrl: string | null;
  onClick?: () => void;
}) {
  const inner = (
    <span
      className={`relative inline-flex items-center justify-center rounded-full shrink-0 transition-all duration-500 ${
        animate && sageModeActive ? 'animate-jiraiya-sage-pulse' : ''
      }`}
      style={{
        width: size,
        height: size,
        boxShadow: sageModeActive
          ? `0 0 ${Math.round(size * 0.55)}px #F59E0BCC, 0 0 ${Math.round(size * 0.25)}px #EA580C`
          : `0 0 ${Math.round(size * 0.26)}px #EA580C66`,
        transform: sageModeActive ? 'scale(1.09)' : 'scale(1)',
      }}
    >
      {sageModeActive && animate && (
        <span
          className="pointer-events-none absolute inset-[-5px] rounded-full border border-dashed animate-rasengan-spin"
          style={{ borderColor: '#F59E0BAA', animationDuration: '18s' }}
        />
      )}
      {eyeUrl ? (
        <img
          src={eyeUrl}
          alt="Toad Sage Mode Eye"
          className="w-full h-full object-contain rounded-full"
        />
      ) : (
        <ShortcutEmblem name="toad_sage_eye" color="#F59E0B" size={Math.round(size * 0.85)} />
      )}
    </span>
  );

  if (!onClick) return inner;
  return (
    <button
      type="button"
      onClick={onClick}
      aria-label={sageModeActive ? 'Deactivate Sage Mode' : 'Activate Sage Mode'}
      className="cursor-pointer focus:outline-none"
    >
      {inner}
    </button>
  );
}

function GiantRasenganLayer({
  size,
  animate,
  sageModeActive,
  rasenganUrl,
}: {
  size: number;
  animate: boolean;
  sageModeActive: boolean;
  rasenganUrl: string | null;
}) {
  return (
    <div
      className="relative inline-flex items-center justify-center pointer-events-none"
      style={{
        width: size,
        height: size,
        filter: sageModeActive
          ? 'drop-shadow(0 0 18px rgba(56,189,248,0.68)) drop-shadow(0 0 28px rgba(245,158,11,0.45))'
          : 'drop-shadow(0 0 12px rgba(56,189,248,0.45))',
      }}
    >
      {rasenganUrl && (
        <img
          src={rasenganUrl}
          alt="Giant Rasengan"
          className={`w-[88%] h-[88%] object-contain ${animate ? 'animate-rasengan-spin-fast' : ''}`}
          style={{ opacity: sageModeActive ? 0.96 : 0.78 }}
        />
      )}
      <svg
        viewBox="0 0 100 100"
        fill="none"
        className={`absolute inset-0 w-full h-full ${animate ? 'animate-rasengan-spin-reverse' : ''}`}
        aria-hidden="true"
      >
        <path
          d="M16 42 A36 36 0 0 1 56 14"
          stroke="#7DD3FC"
          strokeWidth="2.4"
          strokeLinecap="round"
          strokeOpacity={sageModeActive ? 0.85 : 0.55}
        />
        <path
          d="M84 58 A36 36 0 0 1 44 86"
          stroke="#F59E0B"
          strokeWidth="2.2"
          strokeLinecap="round"
          strokeOpacity={sageModeActive ? 0.88 : 0.55}
        />
        <path
          d="M28 74 A32 32 0 0 1 20 36"
          stroke="#FAF3E0"
          strokeWidth="1.6"
          strokeLinecap="round"
          strokeOpacity={0.72}
        />
      </svg>
    </div>
  );
}

export default function JiraiyaHomeContent({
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
  const [now, setNow] = useState(() => new Date());
  const [sageModeActive, setSageModeActive] = useState(false);
  const [isPlaying, setIsPlaying] = useState(false);
  const [musicDialogOpen, setMusicDialogOpen] = useState(false);
  const [internalDrawerOpen, setInternalDrawerOpen] = useState(false);
  const [drawerSearch, setDrawerSearch] = useState('');
  const [drawerCategory, setDrawerCategory] = useState<'all' | AppCategory>('all');

  const drawerOpen = drawerOpenExternal !== undefined ? drawerOpenExternal : internalDrawerOpen;
  const setDrawerOpen = (open: boolean) => {
    setInternalDrawerOpen(open);
    onDrawerOpenChange?.(open);
  };

  useEffect(() => {
    if (miniature) return;
    const t = window.setInterval(() => setNow(new Date()), 15_000);
    return () => window.clearInterval(t);
  }, [miniature]);

  const motionAllowed =
    !miniature &&
    !settings.batterySaver &&
    !settings.reducedMotion &&
    settings.animationIntensity !== 'off';

  const wallpaperUrl = customWallpaperUrl || pack.artworkUrls.homeWallpaper;
  const cutoutUrl = customWallpaperUrl ? null : pack.artworkUrls.characterCutout;
  const gamabuntaUrl = customWallpaperUrl ? null : pack.extraAssets.gamabuntaLayer ?? null;
  const toadsUrl = customWallpaperUrl ? null : pack.extraAssets.fukasakuShima ?? null;
  const rasenganUrl = customWallpaperUrl ? null : pack.extraAssets.rasenganLayer ?? null;
  const sageEyeUrl = pack.extraAssets.sageEye ?? pack.artworkUrls.iconsShowcase ?? null;

  const hhRaw = now.getHours();
  const hourStr = String(
    settings.use24Hour ? hhRaw : hhRaw % 12 === 0 ? 12 : hhRaw % 12
  ).padStart(2, '0');
  const minStr = String(now.getMinutes()).padStart(2, '0');
  const amPm = settings.use24Hour ? '' : hhRaw >= 12 ? 'PM' : 'AM';
  const dateLabel = now
    .toLocaleDateString('en-US', { weekday: 'short', month: 'short', day: 'numeric' })
    .toUpperCase();
  const [quoteIndex, setQuoteIndex] = useState(0);
  useEffect(() => {
    setQuoteIndex(0);
  }, [pack.id]);
  useEffect(() => {
    if (!motionAllowed || pack.motivationalQuotes.length <= 1) return;
    const t = window.setInterval(() => {
      setQuoteIndex((prev) => (prev + 1) % pack.motivationalQuotes.length);
    }, 120_000);
    return () => window.clearInterval(t);
  }, [motionAllowed, pack.id, pack.motivationalQuotes.length]);
  const activeQuote = resolvePackQuote(pack, quoteIndex, hhRaw);

  const selectedMusicApp = useMemo(() => {
    const musicSlotPkg = settings.cardSlots.find((s) => s.slotId === 'music')?.assignedPackage;
    return (
      (musicSlotPkg ? DEMO_INSTALLED_APPS.find((a) => a.packageName === musicSlotPkg) : undefined) ??
      getDemoApp('com.spotify.music') ??
      DEMO_INSTALLED_APPS.find((a) => a.category === 'apps') ??
      null
    );
  }, [settings.cardSlots]);

  const dockApps = useMemo(() => {
    return [
      getDemoApp('com.android.dialer'),
      getDemoApp('com.google.android.apps.messaging'),
      getDemoApp('com.transsion.camera'),
      getDemoApp('com.android.chrome'),
    ].filter((a): a is DemoAppEntry => Boolean(a));
  }, []);

  const filteredDrawerApps = useMemo(() => {
    const q = drawerSearch.trim().toLowerCase();
    return DEMO_INSTALLED_APPS.filter((app) => {
      if (drawerCategory !== 'all' && app.category !== drawerCategory) return false;
      if (!q) return true;
      return app.label.toLowerCase().includes(q) || app.packageName.toLowerCase().includes(q);
    });
  }, [drawerSearch, drawerCategory]);

  const toggleSageMode = () => {
    setSageModeActive((prev) => {
      const next = !prev;
      onShowToast?.(next ? 'Sage Mode Activated · Mount Myoboku' : 'Sage Mode Resting');
      return next;
    });
  };

  const handleLaunchApp = (app: DemoAppEntry) => {
    if (miniature) return;
    if (onLaunchApp) onLaunchApp(app);
    else onShowToast?.(`Launching ${app.label}`);
  };

  const compact = miniature;

  return (
    <div
      className="relative w-full h-full overflow-hidden select-none flex flex-col justify-between"
      style={{ backgroundColor: '#120C0B', color: '#FAF3E0' }}
    >
      {/* 1. Base seamless Mount Myoboku twilight wallpaper */}
      <div
        className={`absolute inset-0 ${motionAllowed ? 'animate-kurama-breath' : ''}`}
        style={{ animationDuration: '14s' }}
      >
        {wallpaperUrl ? (
          <img
            src={wallpaperUrl}
            alt="Jiraiya — The Legendary Toad Sage"
            className="w-full h-full object-cover object-center"
          />
        ) : (
          <CharacterArtworkSlot
            alt="Jiraiya home wallpaper"
            character={pack.character}
            transformation={pack.transformation}
            slotLabel="Home Wallpaper"
            expectedFilename={pack.expectedAssets.homeWallpaper}
            accent={pack.secondaryAccent}
            secondaryAccent={pack.tertiaryAccent}
            variant="wallpaper"
            className="w-full h-full"
          />
        )}
      </div>

      {/* 2. Colossal screen-blended Gamabunta summoning toad atmosphere */}
      {gamabuntaUrl && (
        <img
          src={gamabuntaUrl}
          alt=""
          aria-hidden="true"
          className={`pointer-events-none absolute inset-0 w-full h-full object-cover object-top mix-blend-screen transition-opacity duration-500 ${
            motionAllowed ? 'animate-jiraiya-gamabunta' : ''
          }`}
          style={{ opacity: sageModeActive ? 0.36 : 0.22 }}
        />
      )}

      {/* 3. Sage Mode golden-orange atmospheric surge + transparent foreground portrait */}
      {cutoutUrl && (
        <>
          <div
            className="pointer-events-none absolute inset-0 transition-opacity duration-500"
            style={{
              opacity: sageModeActive ? 1 : 0,
              background:
                'radial-gradient(circle at 50% 42%, rgba(245,158,11,0.28) 0%, rgba(234,88,12,0.16) 46%, rgba(18,12,11,0.34) 100%)',
            }}
          />
          <img
            src={cutoutUrl}
            alt=""
            aria-hidden="true"
            className="pointer-events-none absolute left-1/2 -translate-x-1/2 w-[82%] max-w-[300px] object-contain transition-all duration-500"
            style={{
              top: compact ? '16%' : '18%',
              opacity: sageModeActive ? 0.94 : 0,
              transform: `translate(-50%, ${sageModeActive ? '0px' : '10px'}) scale(${
                sageModeActive ? 1.02 : 0.96
              })`,
              filter: 'drop-shadow(0 0 24px rgba(234,88,12,0.45))',
            }}
          />
        </>
      )}

      {/* 4. Separate floating elder sage toads: Fukasaku (left) & Shima (right) */}
      {toadsUrl && (
        <div
          className={`pointer-events-none absolute left-1/2 -translate-x-1/2 w-[94%] flex justify-center ${
            motionAllowed ? 'animate-jiraiya-toad-float' : ''
          }`}
          style={{
            top: compact ? '29%' : '30%',
            opacity: sageModeActive ? 0.96 : 0.80,
            transition: 'opacity 420ms ease',
            filter: sageModeActive ? 'drop-shadow(0 0 12px rgba(245,158,11,0.42))' : 'none',
          }}
        >
          <img
            src={toadsUrl}
            alt="Fukasaku and Shima"
            className="w-full h-auto max-h-[126px] object-contain"
          />
        </div>
      )}

      {/* 5. Multi-layer rotating Giant Rasengan vortex */}
      {!customWallpaperUrl && (
        <div
          className={`pointer-events-none absolute right-2 ${
            motionAllowed ? 'animate-jiraiya-toad-float' : ''
          }`}
          style={{
            top: compact ? '52%' : '50%',
            animationDuration: '3.9s',
            opacity: sageModeActive ? 0.96 : 0.82,
          }}
        >
          <GiantRasenganLayer
            size={compact ? 54 : sageModeActive ? 82 : 70}
            animate={motionAllowed}
            sageModeActive={sageModeActive}
            rasenganUrl={rasenganUrl}
          />
        </div>
      )}

      {/* 6. Warm summoning smoke wisps + floating golden sage natural-energy motes */}
      {motionAllowed && (
        <div className="pointer-events-none absolute inset-0 overflow-hidden" aria-hidden="true">
          {[0, 1, 2].map((i) => (
            <span
              key={`smoke-${i}`}
              className="absolute rounded-full animate-jiraiya-smoke"
              style={{
                width: 140 + i * 36,
                height: 140 + i * 36,
                left: `${8 + i * 28}%`,
                bottom: '16%',
                background:
                  'radial-gradient(circle, rgba(250,243,224,0.45) 0%, rgba(234,88,12,0.18) 52%, transparent 74%)',
                animationDelay: `${i * 3.1}s`,
                animationDuration: `${9.5 + i * 1.8}s`,
              }}
            />
          ))}
          {SAGE_PARTICLES.map((p) => (
            <span
              key={p.id}
              className="absolute rounded-full animate-kurama-ember"
              style={{
                left: `${p.left}%`,
                bottom: `${p.bottom}%`,
                width: sageModeActive ? p.size * 1.25 : p.size,
                height: sageModeActive ? p.size * 1.25 : p.size,
                backgroundColor: p.color,
                boxShadow: `0 0 8px ${p.color}`,
                animationDuration: `${p.duration}s`,
                animationDelay: `${p.delay}s`,
              }}
            />
          ))}
        </div>
      )}

      {/* 7. Readability charcoal scrims (keeping Jiraiya center clear) */}
      <div
        className="pointer-events-none absolute inset-0"
        style={{
          background:
            'linear-gradient(180deg, rgba(18,12,11,0.82) 0%, rgba(18,12,11,0.24) 24%, rgba(18,12,11,0) 56%, rgba(18,12,11,0.46) 78%, rgba(18,12,11,0.94) 100%)',
        }}
      />

      {/* TOP AREA: Status Bar + Toad Sage Timepiece */}
      <div className={`relative z-10 flex flex-col ${compact ? 'px-3 pt-4 gap-1.5' : 'px-4 pt-6 gap-2.5'}`}>
        <div className="flex items-center justify-between gap-2">
          {settings.showDateWidget ? (
            <div
              className="inline-flex items-center gap-1.5 px-2 py-1 rounded-[9px]"
              style={{
                backgroundColor: 'rgba(27,18,16,0.86)',
                border: `1px solid ${sageModeActive ? 'rgba(245,158,11,0.72)' : 'rgba(234,88,12,0.46)'}`,
              }}
            >
              <ShortcutEmblem
                name="oil_mark"
                color={sageModeActive ? '#F59E0B' : '#EA580C'}
                size={compact ? 11 : 13}
              />
              <span
                className="font-semibold tracking-[0.08em]"
                style={{ fontSize: compact ? 8 : 9.5, color: '#FAF3E0' }}
              >
                {dateLabel}
              </span>
            </div>
          ) : (
            <span />
          )}

          {settings.showBatteryWidget && (
            <div
              className="inline-flex items-center gap-1.5 px-2 py-1 rounded-[9px]"
              style={{
                backgroundColor: 'rgba(27,18,16,0.86)',
                border: '1px solid rgba(153,27,27,0.62)',
              }}
            >
              <div className="w-6 h-1.5 rounded-full bg-[#2D1B17] overflow-hidden">
                <div
                  className="h-full rounded-full"
                  style={{
                    width: `${Math.max(4, Math.min(100, batteryPercent))}%`,
                    background: 'linear-gradient(90deg, #EA580C 0%, #F59E0B 100%)',
                  }}
                />
              </div>
              <span
                className="font-bold tabular-nums"
                style={{ fontSize: compact ? 8 : 9.5, color: '#FAF3E0' }}
              >
                {batteryPercent}%{isCharging ? '⚡' : ''}
              </span>
            </div>
          )}
        </div>

        {/* Toad Sage Clock with interactive Eye Activation */}
        <div className="flex flex-col items-center">
          <div className="inline-flex items-center justify-center gap-2">
            <span
              className="font-extrabold tracking-tight leading-none tabular-nums"
              style={{
                fontSize: compact ? 34 : 50,
                color: '#FAF3E0',
                textShadow: '0 4px 20px rgba(0,0,0,0.65)',
              }}
            >
              {hourStr}
            </span>
            <ToadSageEye
              size={compact ? 30 : 42}
              sageModeActive={sageModeActive}
              animate={motionAllowed}
              eyeUrl={sageEyeUrl}
              onClick={compact ? undefined : toggleSageMode}
            />
            <div className="flex items-end gap-1">
              <span
                className="font-extrabold tracking-tight leading-none tabular-nums transition-colors duration-400"
                style={{
                  fontSize: compact ? 34 : 50,
                  color: sageModeActive ? '#F59E0B' : '#EA580C',
                  textShadow: sageModeActive
                    ? '0 0 22px rgba(245,158,11,0.52)'
                    : '0 4px 18px rgba(0,0,0,0.65)',
                }}
              >
                {minStr}
              </span>
              {amPm && !compact && (
                <span className="text-[9.5px] font-bold tracking-wider pb-1.5 text-[#E7D8C0]">
                  {amPm}
                </span>
              )}
            </div>
          </div>
          {settings.showGreeting && (
            <p
              className="mt-1 font-semibold uppercase tracking-[0.14em] text-center truncate max-w-full"
              style={{
                fontSize: compact ? 7.5 : 9,
                color: sageModeActive ? '#F59E0B' : 'rgba(231,216,192,0.88)',
              }}
            >
              {sageModeActive ? 'Sage Mode · Mount Myoboku Awakened' : activeQuote}
            </p>
          )}
        </div>
      </div>

      {/* LOWER AREA: Unique Rolled Ivory/Crimson Ninja-Scroll Nav + Music Strip + Dock */}
      <div className={`relative z-10 flex flex-col ${compact ? 'px-2.5 pb-2.5 gap-1.5' : 'px-3.5 pb-4 gap-2'}`}>
        {/* Unique Ninja-Scroll Navigation Bar */}
        <div className="flex items-center w-full" style={{ height: compact ? 42 : 52 }}>
          {/* Left scroll pin & crimson roller cap */}
          <div className="flex items-center shrink-0">
            <div
              className="rounded-l-[4px]"
              style={{
                width: compact ? 3 : 5,
                height: compact ? 15 : 20,
                backgroundColor: sageModeActive ? '#F59E0B' : '#D9A648',
              }}
            />
            <div
              className="rounded-l-[8px] rounded-r-[2px]"
              style={{
                width: compact ? 9 : 12,
                height: compact ? 40 : 50,
                background:
                  'linear-gradient(180deg, #2B1312 0%, #991B1B 28%, #450A0A 60%, #1A0C0B 100%)',
                border: `1px solid ${sageModeActive ? 'rgba(245,158,11,0.85)' : 'rgba(234,88,12,0.52)'}`,
              }}
            />
          </div>

          {/* Warm ivory parchment scroll body */}
          <div
            className="flex-1 flex items-center justify-around px-1"
            style={{
              height: compact ? 34 : 42,
              background: 'linear-gradient(180deg, #FAF3E0 0%, #F0E1C6 58%, #DEC8A3 100%)',
              borderTop: '2px solid #991B1B',
              borderBottom: '2px solid #991B1B',
              boxShadow: 'inset 0 1px 0 rgba(255,255,255,0.6), 0 6px 20px rgba(0,0,0,0.55)',
            }}
          >
            <button
              type="button"
              onClick={() => !compact && setDrawerOpen(true)}
              className="flex flex-col items-center justify-center flex-1 py-0.5 cursor-pointer hover:opacity-80"
            >
              <ShortcutEmblem name="oil_mark" color="#7F1D1D" size={compact ? 11 : 14} />
              <span className="font-bold text-[#1F1311] leading-none mt-0.5" style={{ fontSize: compact ? 7 : 8.5 }}>
                Apps
              </span>
            </button>
            <button
              type="button"
              onClick={() => !compact && setMusicDialogOpen(true)}
              className="flex flex-col items-center justify-center flex-1 py-0.5 cursor-pointer hover:opacity-80"
            >
              <ShortcutEmblem name="giant_rasengan" color="#7F1D1D" size={compact ? 11 : 14} />
              <span className="font-bold text-[#1F1311] leading-none mt-0.5" style={{ fontSize: compact ? 7 : 8.5 }}>
                Music
              </span>
            </button>

            {/* Center crimson oil wax seal toggling Sage Mode */}
            <button
              type="button"
              onClick={() => !compact && toggleSageMode()}
              title={sageModeActive ? 'Rest Sage Mode' : 'Activate Sage Mode'}
              className="shrink-0 rounded-full flex items-center justify-center font-extrabold text-[#FAF3E0] cursor-pointer transition-transform active:scale-90"
              style={{
                width: compact ? 26 : 34,
                height: compact ? 26 : 34,
                fontSize: compact ? 11 : 14,
                background: sageModeActive
                  ? 'radial-gradient(circle, #EA580C 0%, #7F1D1D 100%)'
                  : 'radial-gradient(circle, #991B1B 0%, #3E0A0A 100%)',
                border: `1.5px solid ${sageModeActive ? '#F59E0B' : '#231311'}`,
                boxShadow: sageModeActive ? '0 0 12px rgba(245,158,11,0.72)' : '0 2px 6px rgba(0,0,0,0.45)',
              }}
            >
              油
            </button>

            <button
              type="button"
              onClick={() => {
                if (compact) return;
                const gal = getDemoApp('com.google.android.apps.photos') ?? DEMO_INSTALLED_APPS[0];
                if (gal) handleLaunchApp(gal);
              }}
              className="flex flex-col items-center justify-center flex-1 py-0.5 cursor-pointer hover:opacity-80"
            >
              <ShortcutEmblem name="scroll" color="#7F1D1D" size={compact ? 11 : 14} />
              <span className="font-bold text-[#1F1311] leading-none mt-0.5" style={{ fontSize: compact ? 7 : 8.5 }}>
                Gallery
              </span>
            </button>
            <button
              type="button"
              onClick={() => !compact && (onOpenSettings ? onOpenSettings() : onShowToast?.('Opens Settings'))}
              className="flex flex-col items-center justify-center flex-1 py-0.5 cursor-pointer hover:opacity-80"
            >
              <Settings size={compact ? 11 : 13} className="text-[#7F1D1D]" />
              <span className="font-bold text-[#1F1311] leading-none mt-0.5" style={{ fontSize: compact ? 7 : 8.5 }}>
                Settings
              </span>
            </button>
          </div>

          {/* Right crimson roller cap & gold pin */}
          <div className="flex items-center shrink-0">
            <div
              className="rounded-r-[8px] rounded-l-[2px]"
              style={{
                width: compact ? 9 : 12,
                height: compact ? 40 : 50,
                background:
                  'linear-gradient(180deg, #2B1312 0%, #991B1B 28%, #450A0A 60%, #1A0C0B 100%)',
                border: `1px solid ${sageModeActive ? 'rgba(245,158,11,0.85)' : 'rgba(234,88,12,0.52)'}`,
              }}
            />
            <div
              className="rounded-r-[4px]"
              style={{
                width: compact ? 3 : 5,
                height: compact ? 15 : 20,
                backgroundColor: sageModeActive ? '#F59E0B' : '#D9A648',
              }}
            />
          </div>
        </div>

        {/* Warm charcoal-crimson Music Strip */}
        {settings.showMusicWidget && !compact && (
          <div
            className="flex items-center justify-between gap-2 px-2.5 py-1.5 rounded-[13px]"
            style={{
              background: 'linear-gradient(90deg, rgba(40,19,17,0.90) 0%, rgba(18,12,11,0.95) 100%)',
              border: `1px solid ${isPlaying ? 'rgba(245,158,11,0.72)' : 'rgba(153,27,27,0.62)'}`,
            }}
          >
            <button
              type="button"
              onClick={() => selectedMusicApp && handleLaunchApp(selectedMusicApp)}
              className="flex items-center gap-2 min-w-0 flex-1 text-left cursor-pointer"
            >
              {selectedMusicApp ? (
                <SageModeAppIcon app={selectedMusicApp} size="compact" pixelOverride={26} />
              ) : (
                <ShortcutEmblem name="giant_rasengan" color="#F59E0B" size={20} />
              )}
              <div className="min-w-0">
                <p className="text-[11px] font-semibold text-[#FAF3E0] truncate leading-tight">
                  {selectedMusicApp?.label ?? 'Music Player'}
                </p>
                <div className="flex items-center gap-1.5">
                  <span className="inline-flex items-end gap-[2px] h-2">
                    {[0.5, 1, 0.7].map((h, idx) => (
                      <span
                        key={idx}
                        className={`w-[2px] rounded-full ${isPlaying && motionAllowed ? 'animate-music-wave' : ''}`}
                        style={{
                          height: `${isPlaying ? h * 8 : 3}px`,
                          backgroundColor: isPlaying ? '#F59E0B' : '#EA580C',
                          animationDelay: `${idx * 0.16}s`,
                        }}
                      />
                    ))}
                  </span>
                  <span className="text-[9px] text-[#B5A18B] truncate">
                    {isPlaying ? 'Active · Tap to open' : 'Tap to launch'}
                  </span>
                </div>
              </div>
            </button>
            <div className="flex items-center gap-0.5 shrink-0">
              <button
                type="button"
                aria-label="Previous track"
                onClick={() => onShowToast?.('Sent previous media key')}
                className="p-1 text-[#E7D8C0] cursor-pointer hover:text-[#F59E0B]"
              >
                <SkipBack size={13} />
              </button>
              <button
                type="button"
                aria-label={isPlaying ? 'Pause' : 'Play'}
                onClick={() => setIsPlaying((p) => !p)}
                className="w-7 h-7 rounded-[8px] flex items-center justify-center text-[#FAF3E0] cursor-pointer"
                style={{
                  background: 'linear-gradient(135deg, #991B1B 0%, #EA580C 100%)',
                  border: '1px solid rgba(245,158,11,0.65)',
                }}
              >
                {isPlaying ? <Pause size={13} /> : <Play size={13} className="ml-0.5" />}
              </button>
              <button
                type="button"
                aria-label="Next track"
                onClick={() => onShowToast?.('Sent next media key')}
                className="p-1 text-[#E7D8C0] cursor-pointer hover:text-[#F59E0B]"
              >
                <SkipForward size={13} />
              </button>
              <button
                type="button"
                aria-label="Music player options"
                onClick={() => setMusicDialogOpen(true)}
                className="p-0.5 text-[#E7D8C0] cursor-pointer hover:text-[#F59E0B]"
              >
                <ChevronRight size={13} />
              </button>
            </div>
          </div>
        )}

        {/* Toad Sage Dock Bar */}
        <div
          className={`flex items-center justify-between rounded-[15px] ${compact ? 'px-2 py-1.5' : 'px-3 py-2'}`}
          style={{
            background: 'linear-gradient(180deg, rgba(40,20,18,0.90) 0%, rgba(18,12,11,0.96) 100%)',
            border: '1px solid rgba(234,88,12,0.58)',
            boxShadow: 'inset 0 1px 0 rgba(245,158,11,0.22)',
          }}
        >
          {dockApps.map((app) => (
            <button
              key={app.packageName}
              type="button"
              onClick={() => handleLaunchApp(app)}
              className="rounded-[11px] flex items-center justify-center cursor-pointer transition-transform active:scale-90"
              style={{
                width: compact ? 28 : 40,
                height: compact ? 28 : 40,
                backgroundColor: '#1A0F0D',
                border: '1px solid rgba(234,88,12,0.44)',
              }}
              aria-label={app.label}
            >
              <SageModeAppIcon app={app} size="compact" pixelOverride={compact ? 20 : 30} />
            </button>
          ))}
          <button
            type="button"
            onClick={() => !compact && setDrawerOpen(true)}
            className="rounded-[11px] flex items-center justify-center cursor-pointer transition-transform active:scale-90"
            style={{
              width: compact ? 28 : 40,
              height: compact ? 28 : 40,
              backgroundColor: 'rgba(153,27,27,0.40)',
              border: '1px solid rgba(245,158,11,0.78)',
            }}
            aria-label="Open App Drawer"
          >
            {sageEyeUrl ? (
              <img src={sageEyeUrl} alt="" className="w-[62%] h-[62%] object-contain" />
            ) : (
              <ShortcutEmblem name="toad_sage_eye" color="#F59E0B" size={compact ? 14 : 20} />
            )}
          </button>
        </div>
      </div>

      {/* Toad Sage Audio Modal */}
      {musicDialogOpen && !compact && (
        <div className="absolute inset-0 z-40 flex items-center justify-center p-4 bg-black/70 backdrop-blur-sm">
          <div
            className="w-full max-w-[300px] rounded-[18px] p-4 flex flex-col gap-3"
            style={{
              backgroundColor: '#1B1210',
              border: '1px solid rgba(234,88,12,0.62)',
            }}
          >
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <ShortcutEmblem name="oil_mark" color="#F59E0B" size={18} />
                <h3 className="text-sm font-bold text-[#FAF3E0]">Toad Sage Audio</h3>
              </div>
              <button
                type="button"
                onClick={() => setMusicDialogOpen(false)}
                className="text-[#B5A18B] hover:text-[#FAF3E0] cursor-pointer"
                aria-label="Close audio dialog"
              >
                <X size={16} />
              </button>
            </div>
            <div
              className="flex items-center gap-2.5 p-2.5 rounded-[12px]"
              style={{
                backgroundColor: '#120C0B',
                border: '1px solid rgba(234,88,12,0.40)',
              }}
            >
              {selectedMusicApp && <SageModeAppIcon app={selectedMusicApp} size="compact" pixelOverride={34} />}
              <div className="min-w-0">
                <p className="text-[10px] text-[#B5A18B]">Selected Music App</p>
                <p className="text-xs font-semibold text-[#FAF3E0] truncate">
                  {selectedMusicApp?.label ?? 'None selected'}
                </p>
              </div>
            </div>
            <div className="flex items-center justify-center gap-4 py-1">
              <button
                type="button"
                onClick={() => onShowToast?.('Previous track')}
                className="text-[#E7D8C0] cursor-pointer"
                aria-label="Previous"
              >
                <SkipBack size={18} />
              </button>
              <button
                type="button"
                onClick={() => setIsPlaying((p) => !p)}
                className="w-10 h-10 rounded-[12px] flex items-center justify-center text-[#FAF3E0] cursor-pointer"
                style={{
                  backgroundColor: '#991B1B',
                  border: '1px solid rgba(245,158,11,0.75)',
                }}
                aria-label={isPlaying ? 'Pause' : 'Play'}
              >
                {isPlaying ? <Pause size={18} /> : <Play size={18} className="ml-0.5" />}
              </button>
              <button
                type="button"
                onClick={() => onShowToast?.('Next track')}
                className="text-[#E7D8C0] cursor-pointer"
                aria-label="Next"
              >
                <SkipForward size={18} />
              </button>
            </div>
            <button
              type="button"
              onClick={() => {
                setMusicDialogOpen(false);
                if (selectedMusicApp) handleLaunchApp(selectedMusicApp);
              }}
              className="w-full py-2 rounded-[10px] text-xs font-bold text-[#FAF3E0] cursor-pointer"
              style={{ backgroundColor: '#991B1B' }}
            >
              Open {selectedMusicApp?.label ?? 'Music App'}
            </button>
          </div>
        </div>
      )}

      {/* Toad Sage App Drawer Overlay */}
      {drawerOpen && !compact && (
        <div
          className="absolute inset-0 z-30 flex flex-col px-3.5 pt-5 pb-4"
          style={{
            background:
              'linear-gradient(180deg, rgba(18,12,11,0.96) 0%, rgba(36,19,17,0.94) 48%, rgba(18,12,11,0.98) 100%)',
          }}
        >
          <div className="flex items-center justify-between mb-2.5">
            <div>
              <h2 className="text-base font-bold text-[#FAF3E0]">Applications</h2>
              <p className="text-[10px] text-[#B5A18B]">
                {filteredDrawerApps.length} installed · Toad Sage Scroll
              </p>
            </div>
            <button
              type="button"
              onClick={() => setDrawerOpen(false)}
              className="p-1.5 rounded-full bg-[#2A1815] text-[#FAF3E0] cursor-pointer"
              aria-label="Close app drawer"
            >
              <ChevronDown size={16} />
            </button>
          </div>

          <div
            className="flex items-center gap-2 px-3 py-2 rounded-[12px] mb-2.5"
            style={{
              backgroundColor: '#1B1210',
              border: '1px solid rgba(234,88,12,0.52)',
            }}
          >
            <Search size={14} className="text-[#F59E0B] shrink-0" />
            <input
              type="text"
              value={drawerSearch}
              onChange={(e) => setDrawerSearch(e.target.value)}
              placeholder={pack.drawerSpec.searchPlaceholder}
              className="bg-transparent text-xs text-[#FAF3E0] placeholder-[#B5A18B] outline-none w-full"
            />
            {drawerSearch && (
              <button
                type="button"
                onClick={() => setDrawerSearch('')}
                className="text-[#B5A18B] cursor-pointer"
                aria-label="Clear search"
              >
                <X size={13} />
              </button>
            )}
          </div>

          <div className="flex items-center gap-1.5 mb-3 overflow-x-auto pb-0.5">
            {(['all', 'apps', 'games', 'tools'] as const).map((cat) => {
              const active = drawerCategory === cat;
              return (
                <button
                  key={cat}
                  type="button"
                  onClick={() => setDrawerCategory(cat)}
                  className="px-2.5 py-1 rounded-[9px] text-[10px] font-semibold capitalize whitespace-nowrap cursor-pointer"
                  style={{
                    backgroundColor: active ? 'rgba(153,27,27,0.48)' : 'rgba(27,18,16,0.88)',
                    border: `1px solid ${active ? 'rgba(245,158,11,0.78)' : 'rgba(234,88,12,0.34)'}`,
                    color: active ? '#FAF3E0' : '#E7D8C0',
                  }}
                >
                  {cat}
                </button>
              );
            })}
          </div>

          <div className="flex-1 overflow-y-auto grid grid-cols-4 gap-y-3 gap-x-2 content-start pr-0.5">
            {filteredDrawerApps.map((app) => (
              <button
                key={app.packageName}
                type="button"
                onClick={() => {
                  handleLaunchApp(app);
                  setDrawerOpen(false);
                }}
                className="flex flex-col items-center gap-1 text-center cursor-pointer group"
              >
                <div className="relative">
                  <SageModeAppIcon app={app} size="compact" pixelOverride={42} />
                  {app.isFrozen && (
                    <span className="absolute -top-1 -right-1 w-4 h-4 rounded-full bg-sky-900 border border-sky-400 flex items-center justify-center">
                      <Snowflake size={9} className="text-sky-200" />
                    </span>
                  )}
                </div>
                {settings.showDrawerLabels && (
                  <span className="text-[9.5px] text-[#E7D8C0] leading-tight line-clamp-1 max-w-full">
                    {app.label}
                  </span>
                )}
              </button>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
