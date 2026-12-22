import { useEffect, useMemo, useRef, useState } from 'react';
import {
  Camera,
  ChevronLeft,
  ChevronRight,
  Globe,
  Home,
  Info,
  MessageCircle,
  Pause,
  Phone,
  Play,
  Plus,
  Search,
  SkipBack,
  SkipForward,
  SlidersHorizontal,
  Snowflake,
  Trash2,
  X,
  Zap,
} from 'lucide-react';
import {
  DEMO_INSTALLED_APPS,
  getDemoApp,
  getGridCapacity,
  resolvePackQuote,
  type AppCategory,
  type DemoAppEntry,
  type HomeCardSlotConfig,
  type LauncherSettings,
  type ThemePackItem,
} from '../data/themes';
import SageModeAppIcon from './SageModeAppIcon';

/* -------------------------------------------------------------------------- */
/* Animated Rasengan Orb — mirrors HomeShortcutCard.kt & SageDockBar.kt        */
/* -------------------------------------------------------------------------- */
function RasenganOrb({
  size = 38,
  animate = true,
  fast = false,
}: {
  size?: number;
  animate?: boolean;
  fast?: boolean;
}) {
  return (
    <div
      className="relative flex items-center justify-center shrink-0 pointer-events-none"
      style={{ width: size, height: size }}
    >
      {/* Ambient aura halo */}
      <span
        className="absolute inset-[-26%] rounded-full"
        style={{
          background:
            'radial-gradient(circle, rgba(240,179,66,0.42) 0%, rgba(224,82,38,0.22) 48%, transparent 74%)',
        }}
      />
      {/* Rotating spiral arcs */}
      <svg
        viewBox="0 0 48 48"
        className={`relative w-full h-full ${
          animate ? (fast ? 'animate-rasengan-spin-fast' : 'animate-rasengan-spin') : ''
        }`}
        aria-hidden="true"
      >
        <defs>
          <radialGradient id="rasenganCore" cx="50%" cy="50%" r="50%">
            <stop offset="0%" stopColor="#FFF8E2" />
            <stop offset="35%" stopColor="#FFE59E" />
            <stop offset="68%" stopColor="#F0B342" />
            <stop offset="100%" stopColor="#E05226" stopOpacity="0.35" />
          </radialGradient>
        </defs>
        <circle cx="24" cy="24" r="17" fill="url(#rasenganCore)" opacity="0.28" />
        <path
          d="M24 7 A17 17 0 0 1 40 20"
          stroke="#FFE59E"
          strokeWidth="2.3"
          strokeLinecap="round"
          fill="none"
        />
        <path
          d="M24 41 A17 17 0 0 1 8 28"
          stroke="#E05226"
          strokeWidth="2.2"
          strokeLinecap="round"
          fill="none"
        />
        <path
          d="M12 13 A14 14 0 0 1 36 16"
          stroke="#F0B342"
          strokeWidth="1.9"
          strokeLinecap="round"
          fill="none"
        />
        <circle cx="24" cy="24" r="7.5" fill="#FFF8E2" opacity="0.92" />
        <circle cx="24" cy="24" r="4" fill="#FFE59E" />
      </svg>
    </div>
  );
}

/* -------------------------------------------------------------------------- */
/* Animated 5-bar Music Equalizer — mirrors SageMusicWidget & Music Card       */
/* -------------------------------------------------------------------------- */
function MusicEqualizer({ active, height = 14 }: { active: boolean; height?: number }) {
  const bars = [0.45, 0.92, 0.65, 1.0, 0.58];
  return (
    <div className="flex items-end gap-[2px]" style={{ height }} aria-hidden="true">
      {bars.map((base, idx) => (
        <span
          key={idx}
          className={`w-[2.5px] rounded-full ${active ? 'animate-music-wave' : ''}`}
          style={{
            height: active ? `${Math.round(height * base)}px` : `${Math.round(height * 0.36)}px`,
            background: idx % 2 === 0 ? '#E05226' : '#F0B342',
            animationDelay: `${idx * 0.12}s`,
          }}
        />
      ))}
    </div>
  );
}

/* -------------------------------------------------------------------------- */
/* ChakraReserveWidget — exact mirror of ChakraReserveWidget.kt                */
/* -------------------------------------------------------------------------- */
function ChakraReserveWidget({
  batteryPercent,
  isCharging,
  allowAnimation,
}: {
  batteryPercent: number;
  isCharging: boolean;
  allowAnimation: boolean;
}) {
  const pct = Math.max(0, Math.min(100, Math.round(batteryPercent)));
  return (
    <div
      className="relative flex flex-col gap-1 px-2.5 py-1.5 rounded-[12px] bg-[#0B0D12]/80 backdrop-blur-md min-w-[116px] overflow-hidden"
      style={{
        border: isCharging
          ? '1px solid rgba(255,229,158,0.65)'
          : '1px solid rgba(240,179,66,0.28)',
        boxShadow: isCharging
          ? '0 0 14px rgba(240,179,66,0.28)'
          : '0 4px 12px rgba(0,0,0,0.4)',
      }}
    >
      {isCharging && allowAnimation && (
        <span
          className="pointer-events-none absolute inset-0 rounded-[12px] border border-[#FFE59E]/80 animate-chakra-pulse"
          aria-hidden="true"
        />
      )}
      <div className="relative z-10 flex items-center justify-between gap-2">
        <span className="flex items-center gap-1 text-[8px] font-bold tracking-[0.14em] text-[#F0B342] uppercase">
          {isCharging && <Zap className="w-2.5 h-2.5 text-[#FFE59E] fill-[#FFE59E]" />}
          Chakra Reserve
        </span>
        <span className="text-[10px] font-bold tabular-nums text-[#F5EFE3]">{pct}%</span>
      </div>
      <div className="relative z-10 h-[5px] w-full rounded-full bg-white/10 overflow-hidden">
        <div
          className="relative h-full rounded-full transition-all duration-300 overflow-hidden"
          style={{
            width: `${pct}%`,
            background: 'linear-gradient(90deg, #E05226 0%, #F0B342 68%, #FFE59E 100%)',
            boxShadow: isCharging ? '0 0 8px rgba(255,229,158,0.75)' : '0 0 5px rgba(224,82,38,0.5)',
          }}
        >
          {isCharging && allowAnimation && (
            <span
              className="absolute inset-y-0 w-1/2 animate-chakra-sheen"
              style={{
                background:
                  'linear-gradient(90deg, transparent 0%, rgba(255,255,255,0.85) 50%, transparent 100%)',
              }}
            />
          )}
        </div>
      </div>
    </div>
  );
}

/* -------------------------------------------------------------------------- */
/* SageClockWidget — exact mirror of SageClockWidget.kt                        */
/* -------------------------------------------------------------------------- */
function SageClockWidget({
  clockStyle,
  use24Hour,
  showGreeting,
  now,
  quote,
}: {
  clockStyle: LauncherSettings['clockStyle'];
  use24Hour: boolean;
  showGreeting: boolean;
  now: Date;
  quote: string;
}) {
  const rawHour = now.getHours();
  const displayHour = use24Hour
    ? String(rawHour).padStart(2, '0')
    : String(rawHour % 12 || 12).padStart(2, '0');
  const minutes = String(now.getMinutes()).padStart(2, '0');
  const amPm = rawHour >= 12 ? 'PM' : 'AM';
  const greeting = quote;

  if (clockStyle === 'inline') {
    return (
      <div className="flex flex-col items-center text-center select-none">
        <div className="flex items-baseline gap-1 font-display font-bold tabular-nums leading-none">
          <span className="text-[48px] text-[#F5EFE3] drop-shadow-[0_6px_18px_rgba(0,0,0,0.65)]">
            {displayHour}
          </span>
          <span className="text-[36px] text-[#E05226] -translate-y-1">:</span>
          <span className="text-[48px] text-[#F0B342] drop-shadow-[0_6px_18px_rgba(0,0,0,0.65)]">
            {minutes}
          </span>
          {!use24Hour && (
            <span className="text-[11px] font-semibold tracking-[0.14em] text-[#C7BFB0] ml-1">
              {amPm}
            </span>
          )}
        </div>
        {showGreeting && (
          <p className="mt-1 text-[11px] font-medium tracking-[0.04em] text-[#E5DAC8]">
            {greeting}
          </p>
        )}
      </div>
    );
  }

  if (clockStyle === 'compact') {
    return (
      <div className="flex flex-col items-center text-center select-none">
        <div className="flex items-baseline gap-1 font-display font-bold tabular-nums leading-none">
          <span className="text-[36px] text-[#F5EFE3]">{displayHour}</span>
          <span className="text-[32px] text-[#E05226]">:</span>
          <span className="text-[36px] text-[#F0B342]">{minutes}</span>
          {!use24Hour && (
            <span className="text-[10px] font-semibold tracking-[0.12em] text-[#C7BFB0] ml-0.5">
              {amPm}
            </span>
          )}
        </div>
        {showGreeting && (
          <p className="mt-0.5 text-[10px] font-medium text-[#C7BFB0]">{greeting}</p>
        )}
      </div>
    );
  }

  // Default: EDITORIAL_STACK
  return (
    <div className="flex flex-col items-center text-center select-none">
      <div className="relative flex flex-col items-center font-display font-bold tabular-nums leading-[0.84]">
        <span className="text-[54px] text-[#F5EFE3] tracking-[-0.03em] drop-shadow-[0_8px_22px_rgba(0,0,0,0.72)]">
          {displayHour}
        </span>
        <div className="flex items-baseline gap-1">
          <span className="text-[54px] text-[#F0B342] tracking-[-0.03em] drop-shadow-[0_8px_22px_rgba(0,0,0,0.72)]">
            {minutes}
          </span>
          {!use24Hour && (
            <span className="text-[10px] font-bold tracking-[0.14em] text-[#E05226] -translate-y-1">
              {amPm}
            </span>
          )}
        </div>
      </div>
      {showGreeting && (
        <p className="mt-1.5 text-[11px] font-medium tracking-[0.04em] text-[#E5DAC8] drop-shadow-[0_2px_6px_rgba(0,0,0,0.85)]">
          {greeting}
        </p>
      )}
    </div>
  );
}

/* -------------------------------------------------------------------------- */
/* PermanentHomeShortcutCard — mirrors HomeShortcutCard.kt                     */
/* Artwork stays LOCKED to Sage Mode even when assigned app changes!           */
/* -------------------------------------------------------------------------- */
function PermanentShortcutCard({
  slot,
  pack,
  allowAnimation,
  isPlaying,
  onTap,
  onAssignRequest,
  compactMode = false,
}: {
  slot: HomeCardSlotConfig;
  pack: ThemePackItem;
  allowAnimation: boolean;
  isPlaying: boolean;
  onTap: () => void;
  onAssignRequest?: () => void;
  compactMode?: boolean;
}) {
  const assignedApp = getDemoApp(slot.assignedPackage);
  const title =
    slot.assignedPackage && assignedApp ? assignedApp.label : slot.lockedTitle;
  const subtitle =
    slot.slotId === 'rasengan'
      ? assignedApp
        ? 'Tap to open · Hold'
        : slot.lockedSubtitle
      : slot.slotId === 'customize'
        ? assignedApp
          ? 'Tap to open · Hold'
          : slot.lockedSubtitle
        : assignedApp
          ? slot.lockedSubtitle
          : 'Tap to assign';

  const bgImage =
    slot.slotId === 'gallery'
      ? (pack.artworkUrls.detailHero ?? undefined)
      : slot.slotId === 'music'
        ? (pack.artworkUrls.discoverHero ?? undefined)
        : slot.slotId === 'customize'
          ? (pack.artworkUrls.coverPortrait ?? undefined)
          : null;

  return (
    <div
      className={`group relative overflow-hidden rounded-[17px] border border-[#F0B342]/28 bg-[#12151C]/90 ${
        compactMode ? 'h-[48px]' : 'h-[62px]'
      }`}
      style={{
        boxShadow: 'inset 0 1px 0 rgba(255,229,158,0.12), 0 8px 18px rgba(0,0,0,0.45)',
      }}
    >
      {/* Locked Permanent Sage Mode Artwork */}
      {bgImage && (
        <>
          <img
            src={bgImage}
            alt=""
            referrerPolicy="no-referrer"
            className="absolute inset-0 w-full h-full object-cover object-top opacity-42 group-hover:scale-105 transition-transform duration-300"
          />
          <div
            className="absolute inset-0 pointer-events-none"
            style={{
              background:
                'linear-gradient(100deg, rgba(9,10,13,0.92) 0%, rgba(9,10,13,0.68) 58%, rgba(9,10,13,0.42) 100%)',
            }}
          />
        </>
      )}

      {/* Gallery corner viewfinder brackets */}
      {slot.slotId === 'gallery' && (
        <span
          className="pointer-events-none absolute inset-1.5 rounded-[12px] border border-[#F0B342]/25 border-dashed"
          aria-hidden="true"
        />
      )}

      {compactMode ? (
        <div className="relative z-10 w-full h-full px-2.5 flex items-center gap-2 text-left">
          {slot.slotId === 'rasengan' && (
            <RasenganOrb size={24} animate={allowAnimation} />
          )}
          {slot.slotId === 'gallery' && (
            <div className="w-8 h-8 rounded-[10px] border border-[#F0B342]/45 bg-[#090A0D]/75 flex items-center justify-center shrink-0">
              <span className="text-[11px] font-bold text-[#F0B342]">⊞</span>
            </div>
          )}
          {slot.slotId === 'music' && (
            <div className="w-8 h-8 rounded-[10px] border border-[#E05226]/45 bg-[#090A0D]/75 flex items-center justify-center shrink-0">
              <MusicEqualizer active={isPlaying && allowAnimation} height={15} />
            </div>
          )}
          {slot.slotId === 'customize' && (
            <div className="w-8 h-8 rounded-[10px] border border-[#6B8E6E]/50 bg-[#090A0D]/75 flex items-center justify-center shrink-0">
              <span
                className="w-3.5 h-3.5 rotate-45 rounded-[2px] border-[1.7px] border-[#F0B342] bg-[#E05226]/35"
                aria-hidden="true"
              />
            </div>
          )}

          <div className="min-w-0 flex-1 leading-tight">
            <div className="font-display font-semibold text-[#F5EFE3] truncate text-[10px]">
              {title}
            </div>
          </div>
        </div>
      ) : (
        <button
          type="button"
          onClick={onTap}
          onContextMenu={(e) => {
            if (onAssignRequest) {
              e.preventDefault();
              onAssignRequest();
            }
          }}
          className="relative z-10 w-full h-full px-2.5 flex items-center gap-2 text-left cursor-pointer focus-visible:outline-none focus-visible:ring-1 focus-visible:ring-[#F0B342]"
        >
          {slot.slotId === 'rasengan' && (
            <RasenganOrb size={34} animate={allowAnimation} />
          )}
          {slot.slotId === 'gallery' && (
            <div className="w-8 h-8 rounded-[10px] border border-[#F0B342]/45 bg-[#090A0D]/75 flex items-center justify-center shrink-0">
              <span className="text-[11px] font-bold text-[#F0B342]">⊞</span>
            </div>
          )}
          {slot.slotId === 'music' && (
            <div className="w-8 h-8 rounded-[10px] border border-[#E05226]/45 bg-[#090A0D]/75 flex items-center justify-center shrink-0">
              <MusicEqualizer active={isPlaying && allowAnimation} height={15} />
            </div>
          )}
          {slot.slotId === 'customize' && (
            <div className="w-8 h-8 rounded-[10px] border border-[#6B8E6E]/50 bg-[#090A0D]/75 flex items-center justify-center shrink-0">
              <span
                className="w-3.5 h-3.5 rotate-45 rounded-[2px] border-[1.7px] border-[#F0B342] bg-[#E05226]/35"
                aria-hidden="true"
              />
            </div>
          )}

          <div className="min-w-0 flex-1 leading-tight">
            <div className="font-display font-semibold text-[#F5EFE3] truncate text-[12px]">
              {title}
            </div>
            <div className="text-[9.5px] text-[#CBBFA9]/80 truncate mt-0.5">{subtitle}</div>
          </div>
        </button>
      )}

      {/* Small discrete customize-slot trigger for desktop mouse users (mirrors Android long-press) */}
      {onAssignRequest && !compactMode && (
        <button
          type="button"
          onClick={(e) => {
            e.stopPropagation();
            onAssignRequest();
          }}
          title={`Reassign ${slot.lockedTitle} card`}
          aria-label={`Reassign ${slot.lockedTitle} card`}
          className="absolute top-1.5 right-1.5 z-20 w-5 h-5 rounded-full bg-[#090A0D]/75 border border-white/15 hover:border-[#F0B342]/60 text-[#C7BFB0] hover:text-[#F0B342] flex items-center justify-center opacity-70 hover:opacity-100 cursor-pointer transition-colors"
        >
          <SlidersHorizontal className="w-2.5 h-2.5" />
        </button>
      )}
    </div>
  );
}

/* -------------------------------------------------------------------------- */
/* Main Shared Component: ShinobiHomeContent                                   */
/* Renders full-screen Home, Live Theme Preview, AND miniature ThemeDetail tile*/
/* -------------------------------------------------------------------------- */
export interface ShinobiHomeContentProps {
  pack: ThemePackItem;
  settings: LauncherSettings;
  batteryPercent: number;
  isCharging: boolean;
  customWallpaperUrl?: string | null;
  miniature?: boolean;
  activePageIndex?: number;
  onPageChange?: (index: number) => void;
  onOpenHub?: () => void;
  onOpenSettings?: () => void;
  onLaunchApp?: (app: DemoAppEntry) => void;
  onUpdateSettings?: (patch: Partial<LauncherSettings>) => void;
  onAssignCardSlot?: (slot: HomeCardSlotConfig) => void;
  onShowToast?: (msg: string) => void;
  drawerOpenExternal?: boolean;
  onDrawerOpenChange?: (open: boolean) => void;
}

export default function ShinobiHomeContent({
  pack,
  settings,
  batteryPercent,
  isCharging,
  customWallpaperUrl,
  miniature = false,
  activePageIndex,
  onPageChange,
  onOpenHub,
  onOpenSettings,
  onLaunchApp,
  onUpdateSettings,
  onAssignCardSlot,
  onShowToast,
  drawerOpenExternal,
  onDrawerOpenChange,
}: ShinobiHomeContentProps) {
  const [internalPage, setInternalPage] = useState(
    Math.min(settings.defaultPageIndex, Math.max(0, settings.homePages.length - 1))
  );
  const currentPage = activePageIndex ?? internalPage;
  const setPage = (idx: number) => {
    const bounded = Math.max(0, Math.min(settings.homePages.length - 1, idx));
    if (onPageChange) onPageChange(bounded);
    else setInternalPage(bounded);
  };

  const [internalDrawerOpen, setInternalDrawerOpen] = useState(false);
  const drawerOpen = drawerOpenExternal ?? internalDrawerOpen;
  const setDrawerOpen = (open: boolean) => {
    if (onDrawerOpenChange) onDrawerOpenChange(open);
    else setInternalDrawerOpen(open);
  };

  const [drawerSearch, setDrawerSearch] = useState('');
  const [drawerCategory, setDrawerCategory] = useState<'all' | AppCategory>('all');
  const [isPlaying, setIsPlaying] = useState(false);
  const [trackPulseMsg, setTrackPulseMsg] = useState<string | null>(null);
  const [inspectApp, setInspectApp] = useState<DemoAppEntry | null>(null);
  const [now, setNow] = useState(() => new Date());
  const searchInputRef = useRef<HTMLInputElement>(null);

  useEffect(() => {
    const id = window.setInterval(() => setNow(new Date()), 30000);
    return () => window.clearInterval(id);
  }, []);

  useEffect(() => {
    if (drawerOpen) {
      const t = window.setTimeout(() => {
        if (searchInputRef.current && drawerSearch === '') {
          // Focus only if user clicked search bar? Keep non-intrusive on mobile
        }
      }, 150);
      return () => window.clearTimeout(t);
    }
  }, [drawerOpen, drawerSearch]);

  const allowAnimation =
    !settings.batterySaver &&
    !settings.reducedMotion &&
    settings.animationIntensity !== 'off';
  const [quoteIndex, setQuoteIndex] = useState(0);
  useEffect(() => {
    setQuoteIndex(0);
  }, [pack.id]);
  useEffect(() => {
    if (miniature || !allowAnimation || pack.motivationalQuotes.length <= 1) return;
    const t = window.setInterval(() => {
      setQuoteIndex((prev) => (prev + 1) % pack.motivationalQuotes.length);
    }, 120_000);
    return () => window.clearInterval(t);
  }, [miniature, allowAnimation, pack.id, pack.motivationalQuotes.length]);
  const activeQuote = resolvePackQuote(pack, quoteIndex, now.getHours());

  const wallpaper = customWallpaperUrl || pack.artworkUrls.homeWallpaper || undefined;
  const dateLabel = useMemo(
    () =>
      now.toLocaleDateString('en-US', {
        weekday: 'short',
        month: 'short',
        day: 'numeric',
      }),
    [now]
  );

  const pages = settings.homePages.length > 0 ? settings.homePages : [
    { id: 'page_hero', title: 'Sage Home', type: 'sage_hero' as const, appPackages: [] },
  ];
  const safePageIndex = Math.min(currentPage, pages.length - 1);
  const activePage = pages[safePageIndex];

  const transitionClass = !allowAnimation || settings.pageTransition === 'snap_clean'
    ? ''
    : settings.pageTransition === 'depth_fade'
      ? 'animate-page-depth'
      : settings.pageTransition === 'parallax_drift'
        ? 'animate-page-parallax'
        : 'animate-page-slide';

  const drawerFilteredApps = useMemo(() => {
    return DEMO_INSTALLED_APPS.filter((app) => {
      if (!settings.showSystemAppsInDrawer && app.isSystem) return false;
      if (drawerCategory !== 'all' && app.category !== drawerCategory) return false;
      if (
        drawerSearch.trim() &&
        !app.label.toLowerCase().includes(drawerSearch.trim().toLowerCase())
      ) {
        return false;
      }
      return true;
    });
  }, [drawerCategory, drawerSearch, settings.showSystemAppsInDrawer]);

  const handleLaunch = (app: DemoAppEntry) => {
    if (app.packageName === 'com.shinobi.launcher.hub') {
      setDrawerOpen(false);
      onOpenHub?.();
      return;
    }
    if (app.packageName === 'com.android.settings') {
      setDrawerOpen(false);
      onOpenSettings?.();
      return;
    }
    if (app.isFrozen) {
      setInspectApp(app);
      onShowToast?.(`${app.label} is frozen/disabled on Android — inspect App Info.`);
      return;
    }
    onLaunchApp?.(app);
  };

  const handlePinToAppsPage = (app: DemoAppEntry) => {
    if (!onUpdateSettings) return;
    const targetIdx = pages.findIndex((p) => p.type === 'apps_grid');
    if (targetIdx === -1) {
      onShowToast?.('Add an Apps Grid page in Settings first.');
      return;
    }
    const target = pages[targetIdx];
    const cap = getGridCapacity(settings.gridColumns, settings.gridRows);
    if (target.appPackages.includes(app.packageName)) {
      onShowToast?.(`${app.label} is already on ${target.title}.`);
      return;
    }
    if (target.appPackages.length >= cap) {
      onShowToast?.(`${target.title} is full (${cap}/${cap}).`);
      return;
    }
    const nextPages = pages.map((p, idx) =>
      idx === targetIdx ? { ...p, appPackages: [...p.appPackages, app.packageName] } : p
    );
    onUpdateSettings({ homePages: nextPages });
    onShowToast?.(`Pinned ${app.label} to ${target.title}`);
    setDrawerOpen(false);
    setPage(targetIdx);
  };

  const handleRemoveFromPage = (pageIdx: number, packageName: string) => {
    if (!onUpdateSettings) return;
    const nextPages = pages.map((p, idx) =>
      idx === pageIdx
        ? { ...p, appPackages: p.appPackages.filter((pkg) => pkg !== packageName) }
        : p
    );
    onUpdateSettings({ homePages: nextPages });
    const app = getDemoApp(packageName);
    onShowToast?.(`Removed ${app?.label ?? 'shortcut'} from page`);
  };

  const triggerCardTap = (slot: HomeCardSlotConfig) => {
    if (slot.slotId === 'rasengan') {
      if (slot.assignedPackage) {
        const app = getDemoApp(slot.assignedPackage);
        if (app) return handleLaunch(app);
      }
      setDrawerOpen(true);
      return;
    }
    if (slot.slotId === 'customize') {
      if (slot.assignedPackage) {
        const app = getDemoApp(slot.assignedPackage);
        if (app) return handleLaunch(app);
      }
      onOpenSettings?.();
      return;
    }
    if (slot.assignedPackage) {
      const app = getDemoApp(slot.assignedPackage);
      if (app) return handleLaunch(app);
    }
    onAssignCardSlot?.(slot);
  };

  const triggerMediaControl = (label: string, togglePlay = false) => {
    if (togglePlay) {
      setIsPlaying((prev) => {
        const next = !prev;
        setTrackPulseMsg(next ? 'Simulated playback active' : 'Playback paused');
        return next;
      });
    } else {
      setTrackPulseMsg(`Sent ${label} media key`);
    }
    window.setTimeout(() => setTrackPulseMsg(null), 1600);
  };

  const dockBgStyle =
    settings.dockStyle === 'obsidian_minimal'
      ? 'bg-[#090A0D]/90 border-white/10'
      : settings.dockStyle === 'sage_aura'
        ? 'bg-[#0E1612]/86 border-[#6B8E6E]/42 shadow-[0_0_24px_rgba(107,142,110,0.18)]'
        : 'bg-[#0E1016]/84 border-[#F0B342]/30 shadow-[0_10px_28px_rgba(0,0,0,0.6),0_0_20px_rgba(224,82,38,0.12)]';

  const gridGapClass =
    settings.gridSpacing === 'tight'
      ? 'gap-2'
      : settings.gridSpacing === 'airy'
        ? 'gap-4'
        : 'gap-3';

  return (
    <div className="relative w-full h-full flex flex-col overflow-hidden bg-[#090A0D] select-none">
      {/* Live Wallpaper Layer */}
      <img
        src={wallpaper}
        alt=""
        referrerPolicy="no-referrer"
        className="absolute inset-0 w-full h-full object-cover object-top"
      />
      {/* Cinematic readability vignette */}
      <div
        className="absolute inset-0 pointer-events-none"
        style={{
          background:
            'linear-gradient(180deg, rgba(9,10,13,0.62) 0%, rgba(9,10,13,0.28) 32%, rgba(9,10,13,0.58) 68%, rgba(9,10,13,0.92) 100%)',
        }}
      />

      {/* Ambient chakra embers */}
      {allowAnimation && !miniature && settings.animationIntensity === 'cinematic' && (
        <div className="pointer-events-none absolute inset-0 overflow-hidden">
          {[18, 34, 52, 71, 84].map((left, idx) => (
            <span
              key={left}
              className="absolute w-1 h-1 rounded-full animate-shinobi-float"
              style={{
                left: `${left}%`,
                bottom: '16%',
                backgroundColor: idx % 2 === 0 ? '#F0B342' : '#E05226',
                animationDelay: `${idx * 0.7}s`,
                animationDuration: `${4.2 + idx * 0.45}s`,
              }}
            />
          ))}
        </div>
      )}

      {/* Content Area */}
      <div
        className={`relative z-10 flex-1 min-h-0 flex flex-col ${
          miniature ? 'px-2 pt-2 pb-1.5 justify-between' : 'px-3.5 pt-1.5 pb-1.5 justify-between'
        }`}
      >
        {/* PAGE 0: Sage Mode Hero Home Screen */}
        {activePage.type === 'sage_hero' ? (
          <div key={activePage.id} className={`flex-1 min-h-0 flex flex-col justify-between ${transitionClass}`}>
            {/* TopStatusWidgetBar: Date (left) + ChakraReserveWidget (right) */}
            <div className="flex items-start justify-between gap-2">
              {settings.showDateWidget ? (
                <div className="pt-1 text-left">
                  <div
                    className={`font-display font-semibold text-[#F5EFE3] leading-tight ${
                      miniature ? 'text-[9px]' : 'text-[12px]'
                    }`}
                  >
                    {dateLabel}
                  </div>
                  {!miniature && (
                    <div className="text-[9px] font-medium tracking-[0.08em] text-[#F0B342] uppercase">
                      Sage Mode
                    </div>
                  )}
                </div>
              ) : (
                <div />
              )}

              {settings.showBatteryWidget && !miniature && (
                <ChakraReserveWidget
                  batteryPercent={batteryPercent}
                  isCharging={isCharging}
                  allowAnimation={allowAnimation}
                />
              )}
            </div>

            {/* Centered Clock */}
            <div className={miniature ? 'my-auto scale-[0.58] origin-center' : 'mt-1'}>
              <SageClockWidget
                clockStyle={settings.clockStyle}
                use24Hour={settings.use24Hour}
                showGreeting={settings.showGreeting && !miniature}
                now={now}
                quote={activeQuote}
              />
            </div>

            {/* Middle & Lower Sage Widgets */}
            {!miniature ? (
              <div className="space-y-2.5">
                {/* Search Bar */}
                <button
                  type="button"
                  onClick={() => {
                    setDrawerOpen(true);
                    window.setTimeout(() => searchInputRef.current?.focus(), 140);
                  }}
                  className="w-full h-9 rounded-full px-3.5 flex items-center gap-2 bg-[#0B0D12]/80 backdrop-blur-md text-left cursor-pointer"
                  style={{
                    border: '1px solid rgba(240,179,66,0.3)',
                    boxShadow: '0 6px 18px rgba(0,0,0,0.45)',
                  }}
                >
                  <Search className="w-3.5 h-3.5 text-[#F0B342] shrink-0" />
                  <span className="text-[11.5px] text-[#C7BFB0] truncate flex-1">
                    Search apps & tools...
                  </span>
                </button>

                {/* NarutoDatePortraitWidget Pill */}
                <button
                  type="button"
                  onClick={onOpenHub}
                  className="mx-auto flex items-center gap-2 pl-1 pr-3 py-1 rounded-full bg-[#0C0E14]/82 border border-[#F0B342]/32 backdrop-blur-md cursor-pointer hover:border-[#F0B342]/60 transition-colors"
                >
                  <span className="w-7 h-7 rounded-full overflow-hidden ring-[1.5px] ring-[#F0B342] shrink-0">
                    <img
                      src={pack.artworkUrls.characterCutout ?? undefined}
                      alt={pack.editionTitle}
                      referrerPolicy="no-referrer"
                      className="w-full h-full object-cover object-top"
                    />
                  </span>
                  <span className="flex flex-col text-left leading-tight">
                    <span className="text-[9.5px] font-bold tracking-[0.06em] uppercase text-[#F5EFE3]">
                      {dateLabel}
                    </span>
                    <span className="text-[8.5px] font-medium text-[#F0B342]">
                      Sage Mode · Open Hub
                    </span>
                  </span>
                </button>

                {/* Reserved Weather Slot (only when explicitly enabled in Settings) */}
                {settings.showWeatherWidget && (
                  <div className="px-3 py-1.5 rounded-[12px] bg-[#0C0E14]/75 border border-white/10 flex items-center justify-between text-[10px]">
                    <span className="text-[#C7BFB0]">Weather slot</span>
                    <span className="text-[#888277]">No live feed linked</span>
                  </div>
                )}

                {/* SageMusicWidget — Honest controls without fake song titles */}
                {settings.showMusicWidget && (
                  <div
                    className="px-3 py-2 rounded-[16px] bg-[#0D1016]/84 backdrop-blur-md border border-[#F0B342]/24 flex items-center gap-2.5"
                    style={{
                      boxShadow: isPlaying
                        ? '0 0 18px rgba(224,82,38,0.22)'
                        : '0 8px 18px rgba(0,0,0,0.45)',
                    }}
                  >
                    <div className="w-8 h-8 rounded-[10px] bg-[#161922] border border-[#E05226]/35 flex items-center justify-center shrink-0">
                      <MusicEqualizer active={isPlaying && allowAnimation} height={14} />
                    </div>
                    <div className="min-w-0 flex-1 leading-tight">
                      <div className="text-[11px] font-semibold text-[#F5EFE3] truncate">
                        {isPlaying ? 'Audio playing' : 'Media controls'}
                      </div>
                      <div className="text-[9.5px] text-[#888277] truncate">
                        {trackPulseMsg ?? (isPlaying ? 'Active media session' : 'Tap to control playback')}
                      </div>
                    </div>
                    <div className="flex items-center gap-1 shrink-0">
                      <button
                        type="button"
                        aria-label="Previous track"
                        onClick={() => triggerMediaControl('previous')}
                        className="w-7 h-7 rounded-full hover:bg-white/10 flex items-center justify-center text-[#C7BFB0] cursor-pointer"
                      >
                        <SkipBack className="w-3.5 h-3.5" />
                      </button>
                      <button
                        type="button"
                        aria-label={isPlaying ? 'Pause' : 'Play'}
                        onClick={() => triggerMediaControl('play-pause', true)}
                        className="w-8 h-8 rounded-full flex items-center justify-center text-[#090A0D] cursor-pointer transition-transform active:scale-95"
                        style={{
                          background: 'linear-gradient(135deg, #E05226 0%, #F0B342 100%)',
                          boxShadow: isPlaying
                            ? '0 0 14px rgba(240,179,66,0.55)'
                            : '0 4px 10px rgba(224,82,38,0.35)',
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
                        onClick={() => triggerMediaControl('next')}
                        className="w-7 h-7 rounded-full hover:bg-white/10 flex items-center justify-center text-[#C7BFB0] cursor-pointer"
                      >
                        <SkipForward className="w-3.5 h-3.5" />
                      </button>
                    </div>
                  </div>
                )}

                {/* 2x2 Permanent Customizable Shortcut Cards */}
                <div className="grid grid-cols-2 gap-2">
                  {settings.cardSlots.map((slot) => (
                    <PermanentShortcutCard
                      key={slot.slotId}
                      slot={slot}
                      pack={pack}
                      allowAnimation={allowAnimation}
                      isPlaying={isPlaying}
                      onTap={() => triggerCardTap(slot)}
                      onAssignRequest={
                        onAssignCardSlot ? () => onAssignCardSlot(slot) : undefined
                      }
                    />
                  ))}
                </div>
              </div>
            ) : (
              /* Miniature tile card preview inside ThemeDetailScreen */
              <div className="grid grid-cols-2 gap-1.5 mt-1">
                {settings.cardSlots.map((slot) => (
                  <PermanentShortcutCard
                    key={slot.slotId}
                    slot={slot}
                    pack={pack}
                    allowAnimation={false}
                    isPlaying={false}
                    compactMode
                    onTap={() => undefined}
                  />
                ))}
              </div>
            )}
          </div>
        ) : (
          /* PAGE 1+: Custom Apps Grid Page */
          <div key={activePage.id} className={`flex-1 min-h-0 flex flex-col ${transitionClass}`}>
            <div className="flex items-center justify-between pt-1 pb-3">
              <div>
                <h3 className="font-display text-sm font-bold text-[#F5EFE3]">
                  {activePage.title}
                </h3>
                <p className="text-[10px] text-[#C7BFB0] tabular-nums">
                  {activePage.appPackages.length}/{getGridCapacity(settings.gridColumns, settings.gridRows)} apps
                </p>
              </div>
              <button
                type="button"
                onClick={() => setDrawerOpen(true)}
                className="inline-flex items-center gap-1 px-2.5 py-1.5 rounded-full bg-[#151820]/85 border border-[#F0B342]/30 text-[10px] font-semibold text-[#F0B342] cursor-pointer hover:bg-[#1C202A]"
              >
                <Plus className="w-3 h-3" />
                Add
              </button>
            </div>

            {activePage.appPackages.length === 0 ? (
              <div className="flex-1 flex flex-col items-center justify-center text-center px-6 gap-2.5">
                <div className="w-12 h-12 rounded-2xl border border-dashed border-[#F0B342]/40 bg-[#0D1016]/75 flex items-center justify-center">
                  <Plus className="w-5 h-5 text-[#F0B342]" />
                </div>
                <p className="text-xs font-semibold text-[#F5EFE3]">This page is empty</p>
                <p className="text-[10.5px] text-[#888277]">
                  Open the App Drawer and pin apps to customize this page.
                </p>
              </div>
            ) : (
              <div
                className={`grid ${gridGapClass} content-start pt-1`}
                style={{ gridTemplateColumns: `repeat(${settings.gridColumns}, minmax(0, 1fr))` }}
              >
                {activePage.appPackages.map((pkg) => {
                  const app = getDemoApp(pkg);
                  if (!app) return null;
                  return (
                    <div key={pkg} className="group relative flex flex-col items-center gap-1">
                      <button
                        type="button"
                        onClick={() => handleLaunch(app)}
                        className="flex flex-col items-center gap-1 cursor-pointer focus-visible:outline-none"
                      >
                        <SageModeAppIcon app={app} size={settings.iconSize} />
                        <span className="text-[9.5px] font-medium text-[#F5EFE3] truncate max-w-[66px]">
                          {app.label}
                        </span>
                      </button>
                      {onUpdateSettings && !miniature && (
                        <button
                          type="button"
                          onClick={() => handleRemoveFromPage(safePageIndex, pkg)}
                          title={`Remove ${app.label}`}
                          className="absolute -top-1 right-0 w-4 h-4 rounded-full bg-[#090A0D] border border-white/20 text-[#C7BFB0] hover:text-[#E05252] flex items-center justify-center opacity-0 group-hover:opacity-100 cursor-pointer transition-opacity"
                        >
                          <Trash2 className="w-2.5 h-2.5" />
                        </button>
                      )}
                    </div>
                  );
                })}
              </div>
            )}
          </div>
        )}

        {/* Page Indicator Dots */}
        {!miniature && settings.showPageIndicator && (
          <div className="flex items-center justify-center gap-2 py-1.5">
            {pages.length > 1 && (
              <button
                type="button"
                aria-label="Previous page"
                disabled={safePageIndex === 0}
                onClick={() => setPage(safePageIndex - 1)}
                className="w-5 h-5 rounded-full flex items-center justify-center text-[#C7BFB0] disabled:opacity-25 cursor-pointer"
              >
                <ChevronLeft className="w-3.5 h-3.5" />
              </button>
            )}
            <div className="flex items-center gap-1.5">
              {pages.map((p, idx) => {
                const isActive = idx === safePageIndex;
                const isDefault = idx === settings.defaultPageIndex;
                return (
                  <button
                    key={p.id}
                    type="button"
                    aria-label={`Go to page ${idx + 1}: ${p.title}`}
                    onClick={() => setPage(idx)}
                    className={`flex items-center justify-center transition-all cursor-pointer ${
                      isActive ? 'text-[#F0B342]' : 'text-[#F5EFE3]/40'
                    }`}
                  >
                    {isDefault && p.type === 'sage_hero' ? (
                      <Home className={isActive ? 'w-3 h-3' : 'w-2.5 h-2.5'} />
                    ) : (
                      <span
                        className={`block h-[5px] rounded-full transition-all ${
                          isActive ? 'w-4 bg-[#F0B342]' : 'w-[5px] bg-[#F5EFE3]/38'
                        }`}
                      />
                    )}
                  </button>
                );
              })}
            </div>
            {pages.length > 1 && (
              <button
                type="button"
                aria-label="Next page"
                disabled={safePageIndex === pages.length - 1}
                onClick={() => setPage(safePageIndex + 1)}
                className="w-5 h-5 rounded-full flex items-center justify-center text-[#C7BFB0] disabled:opacity-25 cursor-pointer"
              >
                <ChevronRight className="w-3.5 h-3.5" />
              </button>
            )}
          </div>
        )}

        {/* SageDockBar — Phone | Messages | Rasengan Drawer | Camera | Browser */}
        {!miniature && (
          <div
            className={`relative flex items-center justify-around px-2 py-1.5 rounded-[22px] border backdrop-blur-xl ${dockBgStyle}`}
          >
            {[
              { label: 'Phone', pkg: 'com.android.dialer', icon: Phone, color: '#6B8E6E' },
              { label: 'Messages', pkg: 'com.android.mms', icon: MessageCircle, color: '#F0B342' },
            ].map(({ label, pkg, icon: Icon, color }) => (
              <button
                key={label}
                type="button"
                aria-label={label}
                onClick={() => {
                  const app = getDemoApp(pkg);
                  if (app) handleLaunch(app);
                }}
                className="w-10 h-10 rounded-[13px] bg-[#14171F]/80 border border-[#F0B342]/18 flex items-center justify-center cursor-pointer active:scale-95 transition-transform"
              >
                <Icon className="w-[18px] h-[18px]" style={{ color }} strokeWidth={1.9} />
              </button>
            ))}

            {/* Central Rasengan App Drawer Button */}
            <button
              type="button"
              aria-label="Open App Drawer"
              onClick={() => setDrawerOpen(true)}
              className="relative -mt-3 flex flex-col items-center justify-center cursor-pointer active:scale-95 transition-transform"
            >
              <div className="w-12 h-12 rounded-full bg-[#090A0D]/90 border border-[#F0B342]/55 flex items-center justify-center shadow-[0_0_18px_rgba(224,82,38,0.35)]">
                <RasenganOrb size={38} animate={allowAnimation} fast />
              </div>
            </button>

            {[
              { label: 'Camera', pkg: 'com.android.camera', icon: Camera, color: '#F5EFE3' },
              { label: 'Browser', pkg: 'com.android.chrome', icon: Globe, color: '#F0B342' },
            ].map(({ label, pkg, icon: Icon, color }) => (
              <button
                key={label}
                type="button"
                aria-label={label}
                onClick={() => {
                  const app = getDemoApp(pkg);
                  if (app) handleLaunch(app);
                }}
                className="w-10 h-10 rounded-[13px] bg-[#14171F]/80 border border-[#F0B342]/18 flex items-center justify-center cursor-pointer active:scale-95 transition-transform"
              >
                <Icon className="w-[18px] h-[18px]" style={{ color }} strokeWidth={1.9} />
              </button>
            ))}
          </div>
        )}
      </div>

      {/* App Drawer Bottom Sheet — mirrors AppDrawerSheet.kt */}
      {drawerOpen && !miniature && (
        <div
          className={`absolute inset-0 z-30 flex flex-col ${
            settings.drawerAppearance === 'solid'
              ? 'bg-[#090A0D]'
              : settings.drawerAppearance === 'sage'
                ? 'bg-[#0C1410]/94 backdrop-blur-xl'
                : 'bg-[#090A0D]/90 backdrop-blur-xl'
          }`}
        >
          {/* Drawer Header */}
          <div className="px-4 pt-2.5 pb-2 space-y-2.5 border-b border-white/10">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <span className="font-display text-sm font-bold text-[#F5EFE3]">App Drawer</span>
                <span className="text-[10px] text-[#888277] tabular-nums">
                  {drawerFilteredApps.length}
                </span>
              </div>
              <button
                type="button"
                aria-label="Close App Drawer"
                onClick={() => setDrawerOpen(false)}
                className="w-8 h-8 rounded-full bg-white/6 hover:bg-white/12 flex items-center justify-center text-[#F5EFE3] cursor-pointer"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            {/* Search */}
            <div className="flex items-center gap-2 h-9 px-3 rounded-full bg-[#151820] border border-[#F0B342]/24">
              <Search className="w-3.5 h-3.5 text-[#888277] shrink-0" />
              <input
                ref={searchInputRef}
                type="text"
                value={drawerSearch}
                onChange={(e) => setDrawerSearch(e.target.value)}
                placeholder="Search installed apps..."
                className="flex-1 min-w-0 bg-transparent text-xs text-[#F5EFE3] placeholder:text-[#888277] focus:outline-none"
              />
              {drawerSearch && (
                <button
                  type="button"
                  aria-label="Clear search"
                  onClick={() => setDrawerSearch('')}
                  className="text-[#888277] hover:text-[#F5EFE3] cursor-pointer"
                >
                  <X className="w-3.5 h-3.5" />
                </button>
              )}
            </div>

            {/* Category filter chips */}
            <div className="flex items-center gap-1.5 overflow-x-auto phone-scroll pb-0.5">
              {(
                [
                  ['all', 'All'],
                  ['apps', 'Apps'],
                  ['games', 'Games'],
                  ['tools', 'Tools'],
                ] as const
              ).map(([id, label]) => (
                <button
                  key={id}
                  type="button"
                  onClick={() => setDrawerCategory(id)}
                  className={`px-3 py-1 rounded-full text-[11px] font-medium whitespace-nowrap cursor-pointer transition-colors ${
                    drawerCategory === id
                      ? 'bg-[#E05226] text-[#F5EFE3]'
                      : 'bg-[#151820] text-[#C7BFB0] hover:text-[#F5EFE3]'
                  }`}
                >
                  {label}
                </button>
              ))}
            </div>
          </div>

          {/* Drawer Grid */}
          <div className="flex-1 min-h-0 overflow-y-auto phone-scroll px-3.5 py-4">
            <div
              className="grid gap-y-4 gap-x-2"
              style={{
                gridTemplateColumns: `repeat(${settings.drawerColumns}, minmax(0, 1fr))`,
              }}
            >
              {drawerFilteredApps.map((app) => (
                <div key={app.packageName} className="group relative flex flex-col items-center">
                  <button
                    type="button"
                    onClick={() => handleLaunch(app)}
                    className="flex flex-col items-center gap-1.5 cursor-pointer focus-visible:outline-none"
                  >
                    <SageModeAppIcon app={app} size={settings.iconSize} />
                    {settings.showDrawerLabels && (
                      <span className="text-[10px] font-medium text-[#F5EFE3]/92 text-center leading-tight line-clamp-1 max-w-[66px]">
                        {app.label}
                      </span>
                    )}
                  </button>
                  {/* Desktop-friendly quick actions: Pin to Apps Page or Inspect Frozen */}
                  {!app.isFrozen && onUpdateSettings && (
                    <button
                      type="button"
                      title={`Pin ${app.label} to Apps page`}
                      onClick={() => handlePinToAppsPage(app)}
                      className="absolute -top-1 right-1 w-4 h-4 rounded-full bg-[#1C202A] border border-[#F0B342]/45 text-[#F0B342] flex items-center justify-center opacity-0 group-hover:opacity-100 cursor-pointer transition-opacity"
                    >
                      <Plus className="w-2.5 h-2.5" />
                    </button>
                  )}
                  {app.isFrozen && (
                    <button
                      type="button"
                      title="Inspect frozen app"
                      onClick={() => setInspectApp(app)}
                      className="absolute -top-1 right-1 w-4 h-4 rounded-full bg-[#1C2A40] border border-[#8BB8FF]/60 text-[#8BB8FF] flex items-center justify-center cursor-pointer"
                    >
                      <Info className="w-2.5 h-2.5" />
                    </button>
                  )}
                </div>
              ))}
            </div>

            {drawerFilteredApps.length === 0 && (
              <p className="text-center text-xs text-[#888277] py-12">
                No matching demo apps found.
              </p>
            )}
          </div>
        </div>
      )}

      {/* Frozen App Info Modal inside phone frame */}
      {inspectApp && (
        <div className="absolute inset-0 z-40 bg-black/75 backdrop-blur-sm flex items-center justify-center p-5">
          <div className="w-full rounded-[20px] bg-[#1C202A] border border-white/15 p-5 space-y-3">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-[12px] bg-[#131B26] border border-[#8BB8FF]/45 flex items-center justify-center">
                <Snowflake className="w-5 h-5 text-[#8BB8FF]" />
              </div>
              <div className="min-w-0">
                <h4 className="font-display text-sm font-bold text-[#F5EFE3] truncate">
                  {inspectApp.label}
                </h4>
                <p className="text-[10px] font-mono text-[#888277] truncate">
                  {inspectApp.packageName}
                </p>
              </div>
            </div>
            <p className="text-xs text-[#C7BFB0] leading-relaxed">
              This app is marked frozen/disabled. In the native Android APK, Shinobi Launcher
              keeps it visible with a frozen badge and opens Android App Info so you can enable it.
            </p>
            <div className="flex justify-end gap-2 pt-1">
              <button
                type="button"
                onClick={() => setInspectApp(null)}
                className="px-3.5 py-2 rounded-[10px] bg-[#E05226] text-xs font-semibold text-[#F5EFE3] cursor-pointer"
              >
                Close
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
