import { useEffect, useMemo, useState } from 'react';
import { ChevronDown, Grid, Search, Settings, X, Zap } from 'lucide-react';
import {
  DEMO_INSTALLED_APPS,
  getDemoApp,
  resolvePackQuote,
  type DemoAppEntry,
  type LauncherSettings,
  type ThemePackItem,
} from '../data/themes';
import CharacterArtworkSlot from './CharacterArtworkSlot';
import { ShortcutEmblem } from './ShinobiBrand';
import SageModeAppIcon from './SageModeAppIcon';

/**
 * Automatic Config-Driven Preview Renderer for ANY newly registered theme pack
 * whose `layoutVariant` does not yet have a custom bespoke web renderer.
 *
 * Guarantees that every future character/anime theme renders IMMEDIATELY with its
 * own real wallpaper, palette, greetings, emblems, specs, and animations — never
 * impersonating Naruto Sage Mode, Kurama, Itachi, or Minato.
 */
export default function DynamicThemeHomeContent({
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
  const [internalDrawerOpen, setInternalDrawerOpen] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [bgFailed, setBgFailed] = useState(false);

  const drawerOpen = drawerOpenExternal ?? internalDrawerOpen;
  const setDrawerOpen = (next: boolean) => {
    setInternalDrawerOpen(next);
    onDrawerOpenChange?.(next);
  };

  const wallpaperSrc = customWallpaperUrl || pack.artworkUrls.homeWallpaper;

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

  const {
    backgroundDeep,
    surfaceGlass,
    primaryAccent,
    secondaryAccent,
    textPrimary,
    textSecondary,
    particlePrimary,
  } = pack.paletteTokens;

  const dockApps = useMemo(
    () =>
      ['com.android.dialer', 'com.android.mms', 'com.android.camera', 'com.android.chrome']
        .map((pkg) => getDemoApp(pkg))
        .filter((a): a is DemoAppEntry => Boolean(a)),
    []
  );

  const drawerApps = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return DEMO_INSTALLED_APPS.filter(
      (a) =>
        !a.isFrozen &&
        (settings.showSystemAppsInDrawer || !a.isSystem) &&
        (!q || a.label.toLowerCase().includes(q))
    );
  }, [searchQuery, settings.showSystemAppsInDrawer]);

  const radius = Math.min(24, Math.max(10, pack.widgetSpec.cornerRadiusDp));

  return (
    <div
      className="relative flex-1 min-h-0 h-full w-full overflow-hidden flex flex-col select-none"
      style={{ backgroundColor: backgroundDeep }}
    >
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
          accent={primaryAccent}
          secondaryAccent={secondaryAccent}
          variant="wallpaper"
          showLabel={!miniature}
          className="absolute inset-0"
        />
      )}

      {animateEnabled && (
        <div className="absolute inset-0 pointer-events-none overflow-hidden">
          {Array.from({ length: 12 }, (_, idx) => (
            <span
              key={idx}
              className="animate-shinobi-float absolute rounded-full"
              style={{
                left: `${((idx * 29) % 88) + 6}%`,
                bottom: `${(idx * 17) % 70}%`,
                width: `${2 + (idx % 3)}px`,
                height: `${2 + (idx % 3)}px`,
                backgroundColor: particlePrimary,
                animationDuration: `${5 + (idx % 4)}s`,
                animationDelay: `${(idx * 0.45).toFixed(2)}s`,
              }}
            />
          ))}
        </div>
      )}

      <div
        className="absolute inset-0 pointer-events-none"
        style={{
          background: `linear-gradient(180deg, ${backgroundDeep}CC 0%, transparent 40%, ${backgroundDeep}F0 100%)`,
        }}
      />

      <div className={`relative z-10 flex-1 min-h-0 flex flex-col justify-between ${miniature ? 'p-2.5' : 'px-4 pt-3 pb-3'}`}>
        <div className="space-y-2">
          <div className="flex items-center justify-between">
            <span
              className={`px-2 py-0.5 rounded-md border ${miniature ? 'text-[6.5px]' : 'text-[10px] font-medium'}`}
              style={{
                backgroundColor: `${surfaceGlass}CC`,
                borderColor: `${primaryAccent}55`,
                color: textSecondary,
              }}
            >
              {pack.collectionName}
            </span>
            {settings.showBatteryWidget && (
              <span
                className={`inline-flex items-center gap-1 px-2 py-0.5 rounded-md border ${miniature ? 'text-[6.5px]' : 'text-[10px] font-mono'}`}
                style={{
                  backgroundColor: `${surfaceGlass}CC`,
                  borderColor: `${secondaryAccent}55`,
                  color: textPrimary,
                }}
              >
                <Zap className={miniature ? 'w-2 h-2' : 'w-3 h-3'} style={{ color: isCharging ? secondaryAccent : primaryAccent }} />
                {batteryPercent}%
              </span>
            )}
          </div>

          <div>
            <div className="flex items-baseline gap-1 leading-none">
              <span className={`font-display font-bold tabular-nums ${miniature ? 'text-[22px]' : 'text-[44px]'}`} style={{ color: textPrimary }}>
                {displayHour}
              </span>
              <span className={`font-display ${miniature ? 'text-[18px]' : 'text-[34px]'}`} style={{ color: primaryAccent }}>
                :
              </span>
              <span className={`font-display font-bold tabular-nums ${miniature ? 'text-[22px]' : 'text-[44px]'}`} style={{ color: secondaryAccent }}>
                {displayMin}
              </span>
            </div>
            {settings.showGreeting && (
              <div className={`${miniature ? 'text-[6.5px]' : 'text-[11px]'} mt-1`} style={{ color: textSecondary }}>
                {activeQuote}
              </div>
            )}
          </div>
        </div>

        <div className="flex-1 min-h-0" />

        <div className={miniature ? 'space-y-1.5' : 'space-y-2.5'}>
          {/* Emblems action bar auto-generated from pack.emblems */}
          <div
            className={`grid grid-cols-4 gap-1.5 border backdrop-blur-md ${miniature ? 'p-1.5' : 'p-2.5'}`}
            style={{
              borderRadius: `${radius}px`,
              backgroundColor: `${surfaceGlass}CC`,
              borderColor: `${primaryAccent}55`,
            }}
          >
            {pack.emblems.slice(0, 4).map((emblem) => (
              <button
                key={emblem.slot}
                type="button"
                onClick={() => {
                  if (miniature) return;
                  if (emblem.slot === 'settings') onOpenSettings?.();
                  else onShowToast?.(`${pack.character} · ${emblem.label}`);
                }}
                className="flex flex-col items-center gap-1 py-1 cursor-pointer"
              >
                <ShortcutEmblem name={emblem.key} color={emblem.color} size={miniature ? 11 : 17} />
                {!miniature && (
                  <span className="text-[9.5px] font-medium truncate max-w-full" style={{ color: textPrimary }}>
                    {emblem.label}
                  </span>
                )}
              </button>
            ))}
          </div>

          <div
            className={`flex items-center justify-around border backdrop-blur-md ${miniature ? 'py-1 px-1.5' : 'py-2 px-2'}`}
            style={{
              borderRadius: `${radius}px`,
              backgroundColor: `${backgroundDeep}E6`,
              borderColor: `${secondaryAccent}55`,
            }}
          >
            {dockApps.map((app) => (
              <button
                key={app.packageName}
                type="button"
                onClick={() => !miniature && onLaunchApp?.(app)}
                className="cursor-pointer"
              >
                <SageModeAppIcon app={app} pixelOverride={miniature ? 16 : 36} />
              </button>
            ))}
            <button
              type="button"
              aria-label="Open App Drawer"
              onClick={() => !miniature && setDrawerOpen(true)}
              className="flex items-center justify-center rounded-xl border cursor-pointer"
              style={{
                width: miniature ? 16 : 36,
                height: miniature ? 16 : 36,
                backgroundColor: `${primaryAccent}28`,
                borderColor: `${secondaryAccent}66`,
              }}
            >
              <Grid className={miniature ? 'w-2.5 h-2.5' : 'w-4 h-4'} style={{ color: textPrimary }} />
            </button>
          </div>
        </div>
      </div>

      {drawerOpen && !miniature && (
        <div
          className="absolute inset-0 z-30 flex flex-col backdrop-blur-xl"
          style={{ backgroundColor: `${backgroundDeep}F2` }}
        >
          <div className="px-4 pt-3 pb-2 flex items-center justify-between border-b border-white/10">
            <div>
              <div className="font-display text-xs font-bold" style={{ color: textPrimary }}>
                {pack.character} · Apps
              </div>
              <div className="text-[9.5px]" style={{ color: textSecondary }}>
                {pack.transformation}
              </div>
            </div>
            <div className="flex items-center gap-1.5">
              <button
                type="button"
                onClick={() => onOpenSettings?.()}
                className="w-8 h-8 rounded-full bg-white/8 flex items-center justify-center cursor-pointer"
                style={{ color: textPrimary }}
              >
                <Settings className="w-3.5 h-3.5" />
              </button>
              <button
                type="button"
                onClick={() => setDrawerOpen(false)}
                className="w-8 h-8 rounded-full bg-white/8 flex items-center justify-center cursor-pointer"
                style={{ color: textPrimary }}
              >
                <ChevronDown className="w-4 h-4" />
              </button>
            </div>
          </div>

          <div className="px-4 pt-3">
            <div
              className="flex items-center gap-2 h-9 px-3 rounded-[11px] border"
              style={{ backgroundColor: surfaceGlass, borderColor: `${primaryAccent}44` }}
            >
              <Search className="w-3.5 h-3.5" style={{ color: secondaryAccent }} />
              <input
                type="text"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder={pack.drawerSpec.searchPlaceholder}
                className="flex-1 bg-transparent text-xs focus:outline-none"
                style={{ color: textPrimary }}
              />
              {searchQuery && (
                <button type="button" onClick={() => setSearchQuery('')} className="cursor-pointer">
                  <X className="w-3.5 h-3.5" style={{ color: textSecondary }} />
                </button>
              )}
            </div>
          </div>

          <div className="flex-1 min-h-0 overflow-y-auto phone-scroll p-4">
            <div
              className="grid gap-3"
              style={{ gridTemplateColumns: `repeat(${settings.drawerColumns}, minmax(0, 1fr))` }}
            >
              {drawerApps.map((app) => (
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
                    <span className="text-[10px] truncate w-full text-center" style={{ color: textPrimary }}>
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
