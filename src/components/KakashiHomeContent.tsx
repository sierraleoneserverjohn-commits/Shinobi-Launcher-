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
 * Kakashi Hatake Edition — The Copy Ninja (interactive browser preview mirroring `ui/kakashi/*`).
 *
 * Driven strictly by the auto-synced `KakashiCopyNinjaPack` data & real assets served from
 * `/android-theme-assets/themes/kakashi_copy_ninja/`.
 */

type KakashiEyeMode = 'sharingan' | 'kamui' | 'double_susanoo';

const EYE_MODE_META: Record<
  KakashiEyeMode,
  { label: string; shortLabel: string; accent: string; next: KakashiEyeMode }
> = {
  sharingan: {
    label: '3-TOMOE SHARINGAN',
    shortLabel: '3-Tomoe Sharingan',
    accent: '#DC2626',
    next: 'kamui',
  },
  kamui: {
    label: 'KAMUI MANGEKYŌ',
    shortLabel: 'Kamui Mangekyō',
    accent: '#A78BFA',
    next: 'double_susanoo',
  },
  double_susanoo: {
    label: 'DOUBLE MANGEKYŌ · SUSANOO',
    shortLabel: 'Double Mangekyō & Susanoo',
    accent: '#38BDF8',
    next: 'sharingan',
  },
};

const ANBU_PARTICLES = Array.from({ length: 20 }, (_, idx) => {
  const seed = (idx + 7) * 53;
  return {
    id: idx,
    left: ((seed * 19) % 90) + 5,
    bottom: (seed * 31) % 84,
    size: 1.8 + ((seed * 11) % 3),
    duration: 4.8 + ((seed * 13) % 34) / 10,
    delay: ((seed * 17) % 40) / 10,
    color:
      idx % 4 === 0
        ? '#38BDF8'
        : idx % 4 === 1
          ? '#A78BFA'
          : idx % 4 === 2
            ? '#CBD5E1'
            : '#DC2626',
  };
});

function KakashiEyeControl({
  eyeMode,
  size,
  animate,
  sharinganUrl,
  mangekyoUrl,
  onClick,
}: {
  eyeMode: KakashiEyeMode;
  size: number;
  animate: boolean;
  sharinganUrl: string | null;
  mangekyoUrl: string | null;
  onClick?: () => void;
}) {
  const isMangekyo = eyeMode !== 'sharingan';
  const isDouble = eyeMode === 'double_susanoo';
  const meta = EYE_MODE_META[eyeMode];

  const inner = isDouble ? (
    <span
      className={`relative inline-flex items-center gap-1 rounded-full px-1.5 py-1 shrink-0 transition-all duration-500 ${
        animate ? 'animate-kakashi-eye' : ''
      }`}
      style={{
        backgroundColor: 'rgba(7, 9, 15, 0.90)',
        border: '1px solid rgba(56, 189, 248, 0.85)',
        boxShadow: '0 0 18px rgba(14, 165, 233, 0.65), 0 0 12px rgba(124, 58, 237, 0.45)',
      }}
    >
      {[0, 1].map((idx) => (
        <span
          key={idx}
          className="inline-flex items-center justify-center rounded-full overflow-hidden"
          style={{ width: Math.round(size * 0.62), height: Math.round(size * 0.62) }}
        >
          {mangekyoUrl ? (
            <img
              src={mangekyoUrl}
              alt={idx === 0 ? 'Left Kamui Mangekyō' : 'Right Kamui Mangekyō'}
              className={`w-full h-full object-contain ${
                animate ? (idx === 0 ? 'animate-rasengan-spin' : 'animate-rasengan-spin-reverse') : ''
              }`}
              style={{ animationDuration: '5.8s' }}
            />
          ) : (
            <ShortcutEmblem name="kamui" color="#38BDF8" size={Math.round(size * 0.56)} />
          )}
        </span>
      ))}
    </span>
  ) : (
    <span
      className={`relative inline-flex items-center justify-center rounded-full shrink-0 transition-all duration-500 ${
        animate ? 'animate-kakashi-eye' : ''
      }`}
      style={{
        width: size,
        height: size,
        background: `radial-gradient(circle, ${meta.accent}44 0%, rgba(7,9,15,0.92) 72%)`,
        border: `1.2px solid ${meta.accent}CC`,
        boxShadow: `0 0 ${Math.round(size * 0.46)}px ${meta.accent}88`,
      }}
    >
      {(isMangekyo ? mangekyoUrl : sharinganUrl) ? (
        <img
          src={(isMangekyo ? mangekyoUrl : sharinganUrl) ?? undefined}
          alt={meta.shortLabel}
          className={`w-[88%] h-[88%] object-contain rounded-full ${
            animate ? 'animate-rasengan-spin' : ''
          }`}
          style={{ animationDuration: isMangekyo ? '8.8s' : '16s' }}
        />
      ) : (
        <ShortcutEmblem
          name={isMangekyo ? 'kamui' : 'kakashi_sharingan'}
          color={meta.accent}
          size={Math.round(size * 0.78)}
        />
      )}
    </span>
  );

  if (!onClick) return inner;
  return (
    <button
      type="button"
      onClick={onClick}
      aria-label={`Cycle ocular mode (current: ${meta.shortLabel})`}
      title={`Tap to switch mode · Current: ${meta.shortLabel}`}
      className="cursor-pointer focus:outline-none hover:scale-105 transition-transform"
    >
      {inner}
    </button>
  );
}

export default function KakashiHomeContent({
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
  const [quoteIndex, setQuoteIndex] = useState(0);
  const [eyeMode, setEyeMode] = useState<KakashiEyeMode>('sharingan');
  const [drawerOpenInternal, setDrawerOpenInternal] = useState(false);
  const [musicOpen, setMusicOpen] = useState(false);
  const [isPlaying, setIsPlaying] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [activeCategory, setActiveCategory] = useState<'all' | AppCategory>('all');

  const drawerOpen = drawerOpenExternal ?? drawerOpenInternal;
  const setDrawerOpen = (open: boolean) => {
    setDrawerOpenInternal(open);
    onDrawerOpenChange?.(open);
  };

  const animate =
    !miniature &&
    !settings.batterySaver &&
    !settings.reducedMotion &&
    settings.animationIntensity !== 'off';

  useEffect(() => {
    const timer = window.setInterval(() => setNow(new Date()), 15_000);
    return () => window.clearInterval(timer);
  }, []);

  useEffect(() => {
    const count = pack.motivationalQuotes?.length ?? 0;
    if (!animate || count <= 1) return;
    const timer = window.setInterval(() => {
      setQuoteIndex((prev) => (prev + 1) % count);
    }, 120_000);
    return () => window.clearInterval(timer);
  }, [animate, pack.id, pack.motivationalQuotes]);

  const hhRaw = now.getHours();
  const displayHour = settings.use24Hour
    ? String(hhRaw).padStart(2, '0')
    : String(hhRaw % 12 || 12).padStart(2, '0');
  const displayMinute = String(now.getMinutes()).padStart(2, '0');
  const amPm = settings.use24Hour ? '' : hhRaw >= 12 ? 'PM' : 'AM';
  const dateLabel = now
    .toLocaleDateString('en-US', { weekday: 'short', month: 'short', day: 'numeric' })
    .toUpperCase();

  const activeQuote = resolvePackQuote(pack, quoteIndex, hhRaw);
  const eyeMeta = EYE_MODE_META[eyeMode];
  const isKamuiActive = eyeMode !== 'sharingan';
  const isSusanooActive = eyeMode === 'double_susanoo';

  const wallpaperUrl = customWallpaperUrl || pack.artworkUrls.homeWallpaper;
  const cutoutUrl = pack.artworkUrls.characterCutout;
  const susanooUrl = pack.extraAssets.susanooLayer ?? null;
  const raikiriUrl = pack.extraAssets.raikiriLayer ?? null;
  const sharinganUrl = pack.extraAssets.sharinganEye ?? null;
  const mangekyoUrl = pack.extraAssets.mangekyoEye ?? null;
  const kamuiVortexUrl = pack.extraAssets.kamuiVortex ?? null;

  const musicApp = useMemo(
    () =>
      getDemoApp('com.spotify.music') ??
      DEMO_INSTALLED_APPS.find((a) => a.packageName === 'com.shinobi.music') ??
      DEMO_INSTALLED_APPS[0],
    []
  );

  const dockApps = useMemo(
    () => [
      DEMO_INSTALLED_APPS.find((a) => a.packageName === 'com.android.dialer'),
      DEMO_INSTALLED_APPS.find((a) => a.packageName === 'com.android.mms'),
      DEMO_INSTALLED_APPS.find((a) => a.packageName === 'com.android.camera'),
      DEMO_INSTALLED_APPS.find((a) => a.packageName === 'com.android.chrome'),
    ].filter(Boolean) as DemoAppEntry[],
    []
  );

  const filteredApps = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return DEMO_INSTALLED_APPS.filter((app) => {
      if (activeCategory !== 'all' && app.category !== activeCategory) return false;
      if (!q) return true;
      return app.label.toLowerCase().includes(q) || app.packageName.toLowerCase().includes(q);
    });
  }, [activeCategory, searchQuery]);

  const cycleEyeMode = () => {
    const next = EYE_MODE_META[eyeMode].next;
    setEyeMode(next);
    onShowToast?.(EYE_MODE_META[next].label);
  };

  const handleLaunch = (app: DemoAppEntry) => {
    if (app.isFrozen) {
      onShowToast?.(`${app.label} is frozen — unfreeze in Drawer before launching`);
      return;
    }
    if (onLaunchApp) onLaunchApp(app);
    else onShowToast?.(`Launched ${app.label}`);
  };

  const padX = miniature ? 'px-2.5' : 'px-4';

  return (
    <div
      className="relative w-full h-full overflow-hidden select-none flex flex-col justify-between"
      style={{ backgroundColor: '#07090F' }}
    >
      {/* 1. Base obsidian Kakashi wallpaper */}
      <div
        className={`absolute inset-0 w-full h-full transition-transform duration-[6800ms] ease-in-out ${
          animate ? 'scale-[1.02]' : 'scale-100'
        }`}
      >
        {wallpaperUrl ? (
          <img
            src={wallpaperUrl}
            alt={`${pack.character} — ${pack.transformation}`}
            className="w-full h-full object-cover object-center"
          />
        ) : (
          <CharacterArtworkSlot
            alt={`${pack.character} home wallpaper`}
            character={pack.character}
            transformation={pack.transformation}
            slotLabel="Home Wallpaper"
            expectedFilename={pack.expectedAssets.homeWallpaper}
            accent={pack.primaryAccent}
            secondaryAccent={pack.secondaryAccent}
            variant="wallpaper"
            className="w-full h-full"
          />
        )}
      </div>

      {/* 2. Translucent cerulean-blue & deep-violet samurai Susanoo materializing behind Kakashi */}
      {!customWallpaperUrl && susanooUrl && (
        <div
          className={`pointer-events-none absolute inset-0 transition-opacity duration-700 ease-in-out ${
            isSusanooActive ? 'opacity-100' : 'opacity-0'
          }`}
        >
          <div
            className="absolute inset-0"
            style={{
              background:
                'radial-gradient(circle at 50% 44%, rgba(14,165,233,0.28) 0%, rgba(124,58,237,0.18) 46%, rgba(7,9,15,0.34) 100%)',
            }}
          />
          <img
            src={susanooUrl}
            alt="Kakashi Susanoo"
            className={`w-full h-full object-cover ${animate && isSusanooActive ? 'animate-kakashi-susanoo' : ''}`}
            style={{
              mixBlendMode: 'screen',
              opacity: isSusanooActive ? 0.66 : 0,
            }}
          />
        </div>
      )}

      {/* 3. Localized rotating Kamui dimensional spatial vortex (never distorts UI/text) */}
      {!customWallpaperUrl && kamuiVortexUrl && (
        <div
          className="pointer-events-none absolute right-[2%] top-[34%] transition-all duration-500 flex items-center justify-center"
          style={{
            width: miniature ? 52 : isKamuiActive ? 112 : 76,
            height: miniature ? 52 : isKamuiActive ? 112 : 76,
            opacity: isKamuiActive ? 0.96 : 0.34,
          }}
        >
          <div
            className="absolute inset-0 rounded-full"
            style={{
              background:
                'radial-gradient(circle, rgba(14,165,233,0.32) 0%, rgba(124,58,237,0.24) 48%, rgba(49,46,129,0.14) 76%, transparent 100%)',
              border: '1px solid rgba(167,139,250,0.40)',
            }}
          />
          <img
            src={kamuiVortexUrl}
            alt="Kamui Vortex"
            className={`relative w-[92%] h-[92%] object-contain ${animate ? 'animate-kakashi-kamui' : ''}`}
          />
        </div>
      )}

      {/* 4. Subtle foreground Kakashi depth cutout during awakened eye modes */}
      {!customWallpaperUrl && cutoutUrl && eyeMode !== 'sharingan' && (
        <img
          src={cutoutUrl}
          alt=""
          aria-hidden="true"
          className="pointer-events-none absolute inset-x-0 mx-auto bottom-[14%] h-[68%] object-contain transition-opacity duration-700"
          style={{
            opacity: isSusanooActive ? 0.68 : 0.28,
            filter: isSusanooActive ? 'drop-shadow(0 0 18px rgba(56,189,248,0.42))' : undefined,
          }}
        />
      )}

      {/* 5. Screen-blended Raikiri plasma orb near left mid-flank */}
      {!customWallpaperUrl && raikiriUrl && (
        <img
          src={raikiriUrl}
          alt="Raikiri"
          className={`pointer-events-none absolute left-[-2%] top-[46%] object-contain ${
            animate ? 'animate-kakashi-raikiri' : ''
          }`}
          style={{
            width: miniature ? 56 : 132,
            height: miniature ? 56 : 132,
            mixBlendMode: 'screen',
            opacity: isSusanooActive ? 0.94 : 0.78,
          }}
        />
      )}

      {/* 6. Branching electric-blue Raikiri SVG lightning arcs + ANBU particles */}
      {!miniature && (
        <svg
          viewBox="0 0 360 760"
          fill="none"
          aria-hidden="true"
          className="pointer-events-none absolute inset-0 w-full h-full"
        >
          <path
            d="M48 470 L88 424 L68 386 L124 340 L104 298 L152 258"
            stroke="#0EA5E9"
            strokeWidth="5"
            strokeLinecap="round"
            strokeLinejoin="round"
            strokeOpacity="0.34"
            className={animate ? 'animate-kakashi-bolt' : ''}
          />
          <path
            d="M48 470 L88 424 L68 386 L124 340 L104 298 L152 258"
            stroke="#E0F2FE"
            strokeWidth="1.6"
            strokeLinecap="round"
            strokeLinejoin="round"
            className={animate ? 'animate-kakashi-bolt' : ''}
          />
          <path
            d="M88 424 L112 452 L138 440"
            stroke="#38BDF8"
            strokeWidth="1.3"
            strokeLinecap="round"
            strokeLinejoin="round"
            strokeOpacity="0.78"
            className={animate ? 'animate-kakashi-bolt' : ''}
          />
          <path
            d="M312 276 L274 320 L292 364 L240 404 L264 448"
            stroke={isKamuiActive ? '#7C3AED' : '#0EA5E9'}
            strokeWidth="4"
            strokeLinecap="round"
            strokeLinejoin="round"
            strokeOpacity="0.36"
            className={animate ? 'animate-kakashi-bolt' : ''}
            style={{ animationDelay: '-0.8s' }}
          />
          <path
            d="M312 276 L274 320 L292 364 L240 404 L264 448"
            stroke="#E0F2FE"
            strokeWidth="1.25"
            strokeLinecap="round"
            strokeLinejoin="round"
            className={animate ? 'animate-kakashi-bolt' : ''}
            style={{ animationDelay: '-0.8s' }}
          />
        </svg>
      )}

      {animate &&
        ANBU_PARTICLES.map((p) => (
          <span
            key={p.id}
            className="pointer-events-none absolute rounded-full animate-shinobi-float"
            style={{
              left: `${p.left}%`,
              bottom: `${p.bottom}%`,
              width: p.size,
              height: p.size,
              backgroundColor: p.color,
              boxShadow: `0 0 ${p.size * 2.4}px ${p.color}`,
              animationDuration: `${p.duration}s`,
              animationDelay: `${p.delay}s`,
              opacity: isSusanooActive ? 0.88 : 0.62,
            }}
          />
        ))}

      {/* 7. Discreet ANBU silver tactical corner brackets */}
      {!miniature && (
        <>
          <span className="pointer-events-none absolute top-3 left-3 w-4 h-4 border-t border-l border-[#CBD5E1]/30" />
          <span className="pointer-events-none absolute top-3 right-3 w-4 h-4 border-t border-r border-[#CBD5E1]/30" />
          <span className="pointer-events-none absolute left-1.5 top-[44%] h-6 w-[2px] bg-[#38BDF8]/30" />
          <span className="pointer-events-none absolute right-1.5 top-[44%] h-6 w-[2px] bg-[#7C3AED]/30" />
        </>
      )}

      {/* 8. Controlled obsidian readability scrims keeping central Kakashi sharp */}
      <div
        className="pointer-events-none absolute inset-0"
        style={{
          background:
            'linear-gradient(180deg, rgba(7,9,15,0.88) 0%, rgba(7,9,15,0.24) 28%, rgba(7,9,15,0) 58%, rgba(7,9,15,0.44) 78%, rgba(7,9,15,0.95) 100%)',
        }}
      />

      {/* TOP AREA: Status Bar + Copy Ninja Timepiece */}
      <div className={`relative z-10 ${padX} ${miniature ? 'pt-2.5 space-y-1.5' : 'pt-4 space-y-3'}`}>
        <div className="flex items-center justify-between gap-2">
          {settings.showDateWidget ? (
            <div
              className="inline-flex items-center gap-1.5 rounded-lg px-2 py-1"
              style={{
                backgroundColor: 'rgba(14, 19, 32, 0.86)',
                border: `1px solid ${isKamuiActive ? 'rgba(124,58,237,0.68)' : 'rgba(56,189,248,0.42)'}`,
              }}
            >
              <ShortcutEmblem name="raikiri" color="#38BDF8" size={miniature ? 10 : 12} />
              <span
                className={`${miniature ? 'text-[7px]' : 'text-[9.5px]'} font-semibold tracking-[0.09em] text-[#F1F5F9]`}
              >
                {dateLabel}
              </span>
            </div>
          ) : (
            <span />
          )}

          {settings.showBatteryWidget && (
            <div
              className="inline-flex items-center gap-1.5 rounded-lg px-2 py-1"
              style={{
                backgroundColor: 'rgba(14, 19, 32, 0.86)',
                border: '1px solid rgba(203, 213, 225, 0.30)',
              }}
            >
              <div className="w-6 h-1.5 rounded-sm bg-[#1E293B] overflow-hidden">
                <div
                  className="h-full"
                  style={{
                    width: `${Math.max(4, Math.min(100, batteryPercent))}%`,
                    background: 'linear-gradient(90deg, #0EA5E9 0%, #7C3AED 100%)',
                  }}
                />
              </div>
              <span
                className={`${miniature ? 'text-[7px]' : 'text-[9.5px]'} font-bold tabular-nums text-[#F1F5F9]`}
              >
                {batteryPercent}%{isCharging ? '⚡' : ''}
              </span>
            </div>
          )}
        </div>

        {/* Clock */}
        <div className="flex flex-col items-center">
          <div className="inline-flex items-center justify-center gap-2">
            <span
              className={`${
                miniature ? 'text-[26px]' : 'text-[54px]'
              } font-extrabold leading-none tracking-[-0.04em] tabular-nums text-[#F1F5F9]`}
            >
              {displayHour}
            </span>
            <KakashiEyeControl
              eyeMode={eyeMode}
              size={miniature ? 20 : 38}
              animate={animate}
              sharinganUrl={sharinganUrl}
              mangekyoUrl={mangekyoUrl}
              onClick={miniature ? undefined : cycleEyeMode}
            />
            <div className="flex items-start gap-1">
              <span
                className={`${
                  miniature ? 'text-[26px]' : 'text-[54px]'
                } font-extrabold leading-none tracking-[-0.04em] tabular-nums transition-colors duration-500`}
                style={{
                  color:
                    eyeMode === 'sharingan'
                      ? '#0EA5E9'
                      : eyeMode === 'kamui'
                        ? '#A78BFA'
                        : '#38BDF8',
                }}
              >
                {displayMinute}
              </span>
              {amPm && !miniature && (
                <span className="text-[9.5px] font-bold tracking-[0.12em] text-[#CBD5E1] pt-1.5">
                  {amPm}
                </span>
              )}
            </div>
          </div>

          {settings.showGreeting && (
            <p
              className={`${
                miniature ? 'text-[6.5px] tracking-[0.10em]' : 'text-[9.5px] tracking-[0.14em]'
              } mt-1 max-w-full truncate font-semibold text-center transition-colors duration-300`}
              style={{
                color: eyeMode === 'sharingan' ? 'rgba(203,213,225,0.88)' : eyeMeta.accent,
              }}
            >
              {eyeMode === 'sharingan' ? activeQuote : eyeMeta.label}
            </p>
          )}
        </div>
      </div>

      {/* CENTER: Unobstructed Kakashi focal zone */}
      <div className="flex-1" />

      {/* LOWER AREA: Unique ANBU Tactical Blade Navigation + Music Bar + Dock */}
      <div className={`relative z-10 ${padX} ${miniature ? 'pb-2.5 space-y-1.5' : 'pb-4 space-y-2'}`}>
        {/* Unique Kakashi Chamfered ANBU Tactical Blade Bar */}
        {!miniature && (
          <div
            className="overflow-hidden"
            style={{
              clipPath:
                'polygon(12px 0%, 100% 0%, 100% calc(100% - 12px), calc(100% - 12px) 100%, 0% 100%, 0% 12px)',
              background:
                'linear-gradient(110deg, rgba(19,27,46,0.94) 0%, rgba(11,15,26,0.95) 52%, rgba(20,17,38,0.94) 100%)',
              border: '1px solid rgba(56,189,248,0.45)',
            }}
          >
            {/* Glowing Raikiri top rail */}
            <div
              className="h-[2px] w-full"
              style={{
                background:
                  eyeMode === 'double_susanoo'
                    ? 'linear-gradient(90deg, #38BDF8 0%, #E0F2FE 50%, #7C3AED 100%)'
                    : eyeMode === 'kamui'
                      ? 'linear-gradient(90deg, #7C3AED 0%, #A78BFA 50%, #0EA5E9 100%)'
                      : 'linear-gradient(90deg, #0EA5E9 0%, #CBD5E1 50%, #7C3AED 100%)',
              }}
            />
            <div className="flex items-center justify-between px-2 py-1.5 gap-1">
              <button
                type="button"
                onClick={() => setDrawerOpen(true)}
                className="flex-1 flex flex-col items-center gap-0.5 py-1 rounded hover:bg-white/5 transition-colors cursor-pointer"
              >
                <ShortcutEmblem name="raikiri" color="#38BDF8" size={14} />
                <span className="text-[8px] font-bold tracking-[0.09em] text-[#E2E8F0] uppercase">
                  Apps
                </span>
              </button>
              <span className="w-px h-5 bg-[#CBD5E1]/20" />
              <button
                type="button"
                onClick={() => setMusicOpen(true)}
                className="flex-1 flex flex-col items-center gap-0.5 py-1 rounded hover:bg-white/5 transition-colors cursor-pointer"
              >
                <ShortcutEmblem name="pulse" color="#CBD5E1" size={14} />
                <span className="text-[8px] font-bold tracking-[0.09em] text-[#E2E8F0] uppercase">
                  Music
                </span>
              </button>
              <div className="px-1">
                <KakashiEyeControl
                  eyeMode={eyeMode}
                  size={28}
                  animate={animate}
                  sharinganUrl={sharinganUrl}
                  mangekyoUrl={mangekyoUrl}
                  onClick={cycleEyeMode}
                />
              </div>
              <button
                type="button"
                onClick={() => {
                  const gallery = DEMO_INSTALLED_APPS.find(
                    (a) => a.packageName === 'com.google.android.apps.photos'
                  );
                  if (gallery) handleLaunch(gallery);
                  else onShowToast?.('Copy Ninja · Opens Gallery');
                }}
                className="flex-1 flex flex-col items-center gap-0.5 py-1 rounded hover:bg-white/5 transition-colors cursor-pointer"
              >
                <ShortcutEmblem name="kamui" color="#A78BFA" size={14} />
                <span className="text-[8px] font-bold tracking-[0.09em] text-[#E2E8F0] uppercase">
                  Gallery
                </span>
              </button>
              <span className="w-px h-5 bg-[#CBD5E1]/20" />
              <button
                type="button"
                onClick={() =>
                  onOpenSettings ? onOpenSettings() : onShowToast?.('Opens Kakashi Settings')
                }
                className="flex-1 flex flex-col items-center gap-0.5 py-1 rounded hover:bg-white/5 transition-colors cursor-pointer"
              >
                <Settings size={13} className="text-[#F1F5F9]" />
                <span className="text-[8px] font-bold tracking-[0.09em] text-[#E2E8F0] uppercase">
                  Settings
                </span>
              </button>
            </div>
          </div>
        )}

        {/* Obsidian-Blue Music Strip */}
        {!miniature && settings.showMusicWidget && (
          <div
            className="flex items-center gap-2 rounded-[10px] px-2.5 py-1.5"
            style={{
              background: 'linear-gradient(90deg, rgba(14,21,40,0.92) 0%, rgba(7,9,15,0.96) 100%)',
              border: `1px solid ${isPlaying ? 'rgba(56,189,248,0.68)' : 'rgba(203,213,225,0.26)'}`,
            }}
          >
            <button
              type="button"
              onClick={() => handleLaunch(musicApp)}
              className="flex items-center gap-2 flex-1 min-w-0 text-left cursor-pointer"
            >
              <SageModeAppIcon app={musicApp} size="compact" pixelOverride={26} />
              <div className="min-w-0 flex-1">
                <p className="text-[11px] font-semibold text-[#F1F5F9] truncate">{musicApp.label}</p>
                <p className="text-[9px] text-[#94A3B8] truncate">
                  {isPlaying ? 'Active · Tap to open' : 'Tap to launch'}
                </p>
              </div>
            </button>
            <div className="flex items-center gap-0.5 shrink-0">
              <button
                type="button"
                onClick={() => onShowToast?.('Previous track')}
                className="p-1 text-[#CBD5E1] hover:text-white cursor-pointer"
                aria-label="Previous track"
              >
                <SkipBack size={14} />
              </button>
              <button
                type="button"
                onClick={() => setIsPlaying((p) => !p)}
                className="w-7 h-7 rounded-md inline-flex items-center justify-center text-[#F1F5F9] cursor-pointer"
                style={{
                  background: 'linear-gradient(135deg, #0EA5E9 0%, #7C3AED 100%)',
                }}
                aria-label={isPlaying ? 'Pause' : 'Play'}
              >
                {isPlaying ? <Pause size={13} /> : <Play size={13} className="ml-0.5" />}
              </button>
              <button
                type="button"
                onClick={() => onShowToast?.('Next track')}
                className="p-1 text-[#CBD5E1] hover:text-white cursor-pointer"
                aria-label="Next track"
              >
                <SkipForward size={14} />
              </button>
              <button
                type="button"
                onClick={() => setMusicOpen(true)}
                className="p-1 text-[#CBD5E1] hover:text-white cursor-pointer"
                aria-label="Music options"
              >
                <ChevronRight size={13} />
              </button>
            </div>
          </div>
        )}

        {/* Silver-trimmed Obsidian Dock */}
        <div
          className={`flex items-center justify-between ${miniature ? 'px-2 py-1.5' : 'px-3 py-2'}`}
          style={{
            clipPath:
              'polygon(10px 0%, 100% 0%, 100% calc(100% - 10px), calc(100% - 10px) 100%, 0% 100%, 0% 10px)',
            background:
              'linear-gradient(180deg, rgba(19,27,46,0.90) 0%, rgba(7,9,15,0.96) 100%)',
            border: '1px solid rgba(56,189,248,0.45)',
          }}
        >
          {dockApps.map((app) => (
            <button
              key={app.packageName}
              type="button"
              onClick={() => handleLaunch(app)}
              className="rounded-lg p-1 bg-[#0E1320] border border-[#CBD5E1]/20 hover:border-[#38BDF8]/65 transition-all active:scale-90 cursor-pointer"
              aria-label={app.label}
            >
              <SageModeAppIcon app={app} size="compact" pixelOverride={miniature ? 18 : 30} />
            </button>
          ))}
          <button
            type="button"
            onClick={() => setDrawerOpen(true)}
            className="inline-flex items-center justify-center rounded-lg bg-[#0EA5E9]/20 border border-[#38BDF8]/70 hover:bg-[#0EA5E9]/30 transition-all active:scale-90 cursor-pointer"
            style={{ width: miniature ? 26 : 38, height: miniature ? 26 : 38 }}
            aria-label="Open Copy Ninja App Drawer"
          >
            <ShortcutEmblem name="kakashi_sharingan" color="#38BDF8" size={miniature ? 14 : 20} />
          </button>
        </div>
      </div>

      {/* App Drawer Modal */}
      {drawerOpen && !miniature && (
        <div
          className="absolute inset-0 z-30 flex flex-col p-4"
          style={{
            background:
              'linear-gradient(180deg, rgba(7,9,15,0.95) 0%, rgba(16,21,36,0.94) 48%, rgba(7,9,15,0.98) 100%)',
            backdropFilter: 'blur(14px)',
          }}
        >
          <div className="flex items-center justify-between mb-3">
            <div>
              <p className="text-[10px] tracking-[0.18em] text-[#38BDF8] font-bold uppercase">
                ANBU Arsenal
              </p>
              <h3 className="text-sm font-bold text-[#F1F5F9]">Copy Ninja Apps</h3>
            </div>
            <button
              type="button"
              onClick={() => setDrawerOpen(false)}
              className="p-1.5 rounded-lg bg-[#161D30] text-[#CBD5E1] hover:text-white cursor-pointer"
              aria-label="Close drawer"
            >
              <ChevronDown size={16} />
            </button>
          </div>

          <div className="relative mb-3">
            <Search size={13} className="absolute left-3 top-1/2 -translate-y-1/2 text-[#94A3B8]" />
            <input
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder={pack.drawerSpec.searchPlaceholder}
              className="w-full rounded-lg bg-[#0E1320] border border-[#38BDF8]/40 pl-8 pr-8 py-2 text-xs text-[#F1F5F9] placeholder-[#94A3B8] focus:outline-none focus:border-[#38BDF8]"
            />
            {searchQuery && (
              <button
                type="button"
                onClick={() => setSearchQuery('')}
                className="absolute right-2.5 top-1/2 -translate-y-1/2 text-[#94A3B8] hover:text-white cursor-pointer"
                aria-label="Clear search"
              >
                <X size={13} />
              </button>
            )}
          </div>

          <div className="flex items-center gap-1.5 mb-3 overflow-x-auto pb-1">
            {(['all', 'apps', 'games', 'tools'] as Array<'all' | AppCategory>).map((cat) => (
              <button
                key={cat}
                type="button"
                onClick={() => setActiveCategory(cat)}
                className={`px-2.5 py-1 rounded-md text-[10px] font-bold tracking-[0.08em] uppercase cursor-pointer transition-colors ${
                  activeCategory === cat
                    ? 'bg-[#0EA5E9]/25 text-[#38BDF8] border border-[#38BDF8]/70'
                    : 'bg-[#0E1320] text-[#94A3B8] border border-[#CBD5E1]/15'
                }`}
              >
                {cat}
              </button>
            ))}
          </div>

          <div className="grid grid-cols-4 gap-3 overflow-y-auto flex-1 pr-0.5">
            {filteredApps.map((app) => (
              <button
                key={app.packageName}
                type="button"
                onClick={() => handleLaunch(app)}
                className="relative flex flex-col items-center gap-1.5 p-1.5 rounded-lg hover:bg-white/5 cursor-pointer"
              >
                <SageModeAppIcon app={app} size="compact" pixelOverride={38} />
                {app.isFrozen && (
                  <Snowflake size={10} className="absolute top-1 right-1 text-[#38BDF8]" />
                )}
                <span className="text-[10px] text-[#E2E8F0] truncate w-full text-center">
                  {app.label}
                </span>
              </button>
            ))}
          </div>
        </div>
      )}

      {/* Audio Options Modal */}
      {musicOpen && !miniature && (
        <div
          className="absolute inset-0 z-40 flex items-center justify-center p-4 bg-black/75 backdrop-blur-sm"
          onClick={() => setMusicOpen(false)}
        >
          <div
            className="w-full rounded-xl p-4 space-y-3"
            style={{
              backgroundColor: '#0E1320',
              border: '1px solid rgba(56,189,248,0.52)',
            }}
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <ShortcutEmblem name="raikiri" color="#38BDF8" size={16} />
                <h4 className="text-sm font-bold text-[#F1F5F9]">Copy Ninja Audio</h4>
              </div>
              <button
                type="button"
                onClick={() => setMusicOpen(false)}
                className="text-[#94A3B8] hover:text-white cursor-pointer"
                aria-label="Close audio dialog"
              >
                <X size={16} />
              </button>
            </div>
            <div className="flex items-center gap-3 p-2.5 rounded-lg bg-[#07090F] border border-[#CBD5E1]/20">
              <SageModeAppIcon app={musicApp} size="compact" pixelOverride={36} />
              <div className="min-w-0 flex-1">
                <p className="text-[10px] text-[#94A3B8]">Selected Music App</p>
                <p className="text-xs font-semibold text-[#F1F5F9] truncate">{musicApp.label}</p>
              </div>
            </div>
            <div className="flex items-center justify-center gap-3">
              <button
                type="button"
                onClick={() => onShowToast?.('Previous track')}
                className="p-2 text-[#CBD5E1] hover:text-white cursor-pointer"
                aria-label="Previous"
              >
                <SkipBack size={18} />
              </button>
              <button
                type="button"
                onClick={() => setIsPlaying((p) => !p)}
                className="w-10 h-10 rounded-lg inline-flex items-center justify-center text-[#F1F5F9] cursor-pointer"
                style={{ background: 'linear-gradient(135deg, #0EA5E9 0%, #7C3AED 100%)' }}
                aria-label={isPlaying ? 'Pause' : 'Play'}
              >
                {isPlaying ? <Pause size={18} /> : <Play size={18} className="ml-0.5" />}
              </button>
              <button
                type="button"
                onClick={() => onShowToast?.('Next track')}
                className="p-2 text-[#CBD5E1] hover:text-white cursor-pointer"
                aria-label="Next"
              >
                <SkipForward size={18} />
              </button>
            </div>
            <button
              type="button"
              onClick={() => {
                setMusicOpen(false);
                handleLaunch(musicApp);
              }}
              className="w-full py-2 rounded-lg text-xs font-bold text-[#07090F] bg-[#0EA5E9] hover:bg-[#38BDF8] transition-colors cursor-pointer"
            >
              Open {musicApp.label}
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
