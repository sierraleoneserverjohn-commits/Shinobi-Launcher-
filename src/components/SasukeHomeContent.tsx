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
 * Sasuke Uchiha Edition — Ultimate Shadow (browser preview mirror of `ui/sasuke/*`).
 *
 * Driven strictly by the synced `SasukeUltimateShadowPack` data & real assets served from
 * `/android-theme-assets/themes/sasuke_ultimate_shadow/`.
 */

type EyeMode = 'mangekyo' | 'rinnegan';

const SHADOW_PARTICLES = Array.from({ length: 22 }, (_, idx) => {
  const seed = (idx + 3) * 53;
  return {
    id: idx,
    left: ((seed * 19) % 92) + 4,
    bottom: (seed * 31) % 82,
    size: 2 + ((seed * 11) % 3),
    duration: 4.8 + ((seed * 13) % 38) / 10,
    delay: ((seed * 17) % 45) / 10,
    kind: idx % 6 === 0 ? 'crimson' : idx % 4 === 0 ? 'silver' : idx % 2 === 0 ? 'blue' : 'violet',
  };
});

function EyeCrest({
  mode,
  size,
  animate,
  activated,
  emsUrl,
  rinneganUrl,
}: {
  mode: EyeMode;
  size: number;
  animate: boolean;
  activated: boolean;
  emsUrl: string | null;
  rinneganUrl: string | null;
}) {
  const src = mode === 'mangekyo' ? emsUrl : rinneganUrl;
  const glowColor = mode === 'mangekyo' ? '#DC2626' : '#9333EA';

  return (
    <div
      className="relative inline-flex items-center justify-center shrink-0 rounded-full"
      style={{
        width: size,
        height: size,
        boxShadow: activated
          ? `0 0 ${Math.round(size * 0.55)}px ${glowColor}BB, 0 0 ${Math.round(size * 0.25)}px ${glowColor}`
          : `0 0 ${Math.round(size * 0.26)}px ${glowColor}66`,
        transition: 'box-shadow 320ms ease, transform 320ms ease',
        transform: activated ? 'scale(1.08)' : 'scale(1)',
      }}
    >
      {mode === 'rinnegan' && animate && activated && (
        <span
          className="pointer-events-none absolute inset-[-6px] rounded-full border animate-sasuke-ripple"
          style={{ borderColor: '#A78BFA' }}
        />
      )}
      {src ? (
        <img
          src={src}
          alt={mode === 'mangekyo' ? 'Eternal Mangekyō Sharingan' : '6-Tomoe Rinnegan'}
          className={`w-full h-full object-contain rounded-full ${
            animate ? 'animate-rasengan-spin' : ''
          }`}
          style={{
            animationDuration:
              mode === 'mangekyo'
                ? activated
                  ? '4.6s'
                  : '12s'
                : activated
                  ? '7s'
                  : '16s',
          }}
        />
      ) : mode === 'mangekyo' ? (
        <svg
          width={size}
          height={size}
          viewBox="0 0 48 48"
          fill="none"
          className={animate ? 'animate-rasengan-spin' : ''}
          style={{ animationDuration: activated ? '4.6s' : '12s' }}
          aria-hidden="true"
        >
          <circle cx="24" cy="24" r="21" fill="#DC2626" stroke="#08090D" strokeWidth="2" />
          <ellipse cx="24" cy="24" rx="7" ry="18.5" stroke="#08090D" strokeWidth="2.8" />
          <ellipse cx="24" cy="24" rx="7" ry="18.5" transform="rotate(60 24 24)" stroke="#08090D" strokeWidth="2.8" />
          <ellipse cx="24" cy="24" rx="7" ry="18.5" transform="rotate(120 24 24)" stroke="#08090D" strokeWidth="2.8" />
          <circle cx="24" cy="24" r="4.5" fill="#DC2626" stroke="#08090D" strokeWidth="2" />
          <circle cx="24" cy="24" r="2.1" fill="#08090D" />
        </svg>
      ) : (
        <svg
          width={size}
          height={size}
          viewBox="0 0 48 48"
          fill="none"
          className={animate ? 'animate-rasengan-spin' : ''}
          style={{ animationDuration: activated ? '7s' : '16s' }}
          aria-hidden="true"
        >
          <circle cx="24" cy="24" r="21" fill="#7C3AED" stroke="#08090D" strokeWidth="2" />
          <circle cx="24" cy="24" r="15.5" stroke="#140926" strokeWidth="1.6" />
          <circle cx="24" cy="24" r="10.2" stroke="#140926" strokeWidth="1.6" />
          <circle cx="24" cy="24" r="5" stroke="#140926" strokeWidth="1.6" />
          <circle cx="24" cy="24" r="2.1" fill="#06070B" />
        </svg>
      )}
    </div>
  );
}

function ChidoriBolts({
  animate,
  activated,
}: {
  animate: boolean;
  activated: boolean;
}) {
  if (!animate) return null;
  return (
    <svg
      viewBox="0 0 360 740"
      fill="none"
      className="pointer-events-none absolute inset-0 w-full h-full z-[4]"
      aria-hidden="true"
    >
      {/* Left-edge organic branching Chidori bolt */}
      <g className="animate-sasuke-bolt" style={{ animationDelay: '0.3s' }}>
        <path
          d="M6 485 L38 456 L29 434 L68 398 L58 378 L108 332 L124 316"
          stroke="#0EA5E9"
          strokeOpacity="0.45"
          strokeWidth="6"
          strokeLinecap="round"
          strokeLinejoin="round"
        />
        <path
          d="M6 485 L38 456 L29 434 L68 398 L58 378 L108 332 L124 316"
          stroke="#E0F2FE"
          strokeWidth="1.5"
          strokeLinecap="round"
          strokeLinejoin="round"
        />
        <path
          d="M38 456 L66 446 L82 432 M68 398 L94 404 M58 378 L42 356"
          stroke="#38BDF8"
          strokeWidth="1.15"
          strokeLinecap="round"
          strokeLinejoin="round"
        />
      </g>

      {/* Right-edge secondary electric discharge */}
      <g
        className="animate-sasuke-bolt"
        style={{
          animationDelay: activated ? '0.9s' : '1.9s',
          animationDuration: activated ? '2.4s' : '4.2s',
        }}
      >
        <path
          d="M356 410 L322 384 L334 358 L294 328 L302 302 L262 272"
          stroke="#0EA5E9"
          strokeOpacity="0.42"
          strokeWidth="5.5"
          strokeLinecap="round"
          strokeLinejoin="round"
        />
        <path
          d="M356 410 L322 384 L334 358 L294 328 L302 302 L262 272"
          stroke="#E0F2FE"
          strokeWidth="1.4"
          strokeLinecap="round"
          strokeLinejoin="round"
        />
        <path
          d="M322 384 L298 388 M294 328 L272 336"
          stroke="#38BDF8"
          strokeWidth="1.1"
          strokeLinecap="round"
        />
      </g>
    </svg>
  );
}

export default function SasukeHomeContent({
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
  const [eyeMode, setEyeMode] = useState<EyeMode>('mangekyo');
  const [eyeActivated, setEyeActivated] = useState(false);
  const [internalDrawerOpen, setInternalDrawerOpen] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [category, setCategory] = useState<'all' | AppCategory>('all');
  const [bgFailed, setBgFailed] = useState(false);

  const drawerOpen = drawerOpenExternal ?? internalDrawerOpen;
  const setDrawerOpen = (next: boolean) => {
    setInternalDrawerOpen(next);
    onDrawerOpenChange?.(next);
  };

  const homeSrc = customWallpaperUrl || pack.artworkUrls.homeWallpaper;
  const susanooSrc = customWallpaperUrl ? null : (pack.extraAssets.susanooLayer ?? null);
  const chidoriSrc = customWallpaperUrl ? null : (pack.extraAssets.chidoriLayer ?? null);
  const emsUrl = pack.extraAssets.mangekyoEye ?? pack.artworkUrls.iconsShowcase ?? null;
  const rinneganUrl = pack.extraAssets.rinneganEye ?? null;

  useEffect(() => {
    setBgFailed(false);
  }, [homeSrc]);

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
      ? 10
      : settings.animationIntensity === 'balanced'
        ? 16
        : 22;

  const toggleEyePower = () => {
    if (miniature) return;
    if (!eyeActivated) {
      setEyeActivated(true);
      onShowToast?.(
        eyeMode === 'mangekyo'
          ? 'Eternal Mangekyō Sharingan Activated'
          : '6-Tomoe Rinnegan Activated'
      );
    } else if (eyeMode === 'mangekyo') {
      setEyeMode('rinnegan');
      onShowToast?.('6-Tomoe Rinnegan Activated');
    } else {
      setEyeActivated(false);
      setEyeMode('mangekyo');
      onShowToast?.('Ultimate Shadow · Eyes resting');
    }
  };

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

  const bgDeep = pack.paletteTokens.backgroundDeep;
  const violet = pack.paletteTokens.primaryAccent;
  const electricBlue = pack.paletteTokens.secondaryAccent;
  const crimson = pack.paletteTokens.sageAccent;
  const silver = pack.paletteTokens.textSecondary;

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
      {/* Layer 1: Base Sasuke Ultimate Shadow wallpaper */}
      {!bgFailed && homeSrc ? (
        <img
          src={homeSrc}
          alt={pack.editionTitle}
          onError={() => setBgFailed(true)}
          className="absolute inset-0 w-full h-full object-cover object-center pointer-events-none"
        />
      ) : (
        <CharacterArtworkSlot
          src={null}
          alt={pack.editionTitle}
          character={pack.character}
          transformation={pack.transformation}
          expectedFilename={pack.expectedAssets.homeWallpaper}
          accent={violet}
          secondaryAccent={electricBlue}
          variant="wallpaper"
          showLabel={!miniature}
          className="absolute inset-0"
        />
      )}

      {/* Layer 2: Translucent purple Susanoo armored samurai overlay (screen-blended) */}
      {susanooSrc && (
        <img
          src={susanooSrc}
          alt="Purple Susanoo aura"
          aria-hidden="true"
          className={`pointer-events-none absolute inset-0 w-full h-full object-cover object-center mix-blend-screen ${
            animateEnabled ? 'animate-sasuke-susanoo' : ''
          }`}
          style={{
            opacity: animateEnabled ? (eyeActivated ? 0.44 : 0.28) : 0.18,
          }}
        />
      )}

      {/* Layer 3: Electric-blue Chidori plasma overlay (screen-blended, kept clear of face) */}
      {chidoriSrc && (
        <img
          src={chidoriSrc}
          alt="Chidori lightning aura"
          aria-hidden="true"
          className={`pointer-events-none absolute left-[-10%] bottom-[16%] w-[64%] h-auto object-contain mix-blend-screen ${
            animateEnabled ? 'animate-sasuke-chidori' : ''
          }`}
          style={{
            opacity: animateEnabled ? (eyeActivated ? 0.62 : 0.42) : 0.22,
          }}
        />
      )}

      {/* Layer 4: Organic branching SVG Chidori lightning bolts */}
      <ChidoriBolts animate={animateEnabled} activated={eyeActivated} />

      {/* Layer 5: Violet / Crimson atmospheric activation halo */}
      <div
        className="pointer-events-none absolute inset-0 z-[2] transition-opacity duration-500"
        style={{
          background:
            eyeMode === 'mangekyo'
              ? `radial-gradient(circle at 50% 34%, ${crimson}2E 0%, ${violet}1E 42%, transparent 74%)`
              : `radial-gradient(circle at 50% 34%, #9333EA42 0%, ${electricBlue}1C 45%, transparent 74%)`,
          opacity: eyeActivated ? 0.95 : 0.45,
        }}
      />

      {/* Layer 6: Violet, electric-blue, crimson, and silver chakra particles */}
      {particleCount > 0 && (
        <div className="absolute inset-0 overflow-hidden pointer-events-none z-[4]">
          {SHADOW_PARTICLES.slice(0, particleCount).map((p) => {
            const c =
              p.kind === 'blue'
                ? electricBlue
                : p.kind === 'crimson'
                  ? crimson
                  : p.kind === 'silver'
                    ? silver
                    : '#9333EA';
            return (
              <span
                key={p.id}
                className="animate-shinobi-float absolute rounded-full"
                style={{
                  left: `${p.left}%`,
                  bottom: `${p.bottom}%`,
                  width: `${p.size}px`,
                  height: `${p.size}px`,
                  backgroundColor: c,
                  boxShadow: `0 0 ${p.size * 3.2}px ${c}`,
                  animationDuration: `${p.duration}s`,
                  animationDelay: `${p.delay}s`,
                }}
              />
            );
          })}
        </div>
      )}

      {/* Top/bottom obsidian readability scrims keeping Sasuke's face crystal clear */}
      <div
        className="absolute inset-0 pointer-events-none z-[5]"
        style={{
          background: `linear-gradient(180deg, ${bgDeep}DC 0%, ${bgDeep}3B 22%, transparent 42%, transparent 57%, ${bgDeep}D6 80%, ${bgDeep}FA 100%)`,
        }}
      />

      {/* Foreground Vertical Layout mirroring SasukeHomeContent.kt */}
      <div className={`relative z-10 flex-1 min-h-0 flex flex-col justify-between ${miniature ? 'p-2.5' : 'px-4 pt-3 pb-3'}`}>
        {/* TOP: Obsidian-violet Status Bar + Shadow Timepiece w/ Interactive Eye Crest */}
        <div className="space-y-2">
          <div className="flex items-center justify-between gap-2">
            {settings.showDateWidget && (
              <div
                className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-[10px] border backdrop-blur-md"
                style={{
                  backgroundColor: '#0E0D17D6',
                  borderColor: eyeMode === 'mangekyo' ? `${crimson}77` : '#9333EA88',
                }}
              >
                <span
                  className="w-1.5 h-1.5 rounded-full"
                  style={{ backgroundColor: eyeMode === 'mangekyo' ? crimson : '#A78BFA' }}
                />
                <span className={miniature ? 'text-[7px] font-medium text-[#E2E8F0]' : 'text-[10px] font-semibold tracking-wide text-[#E2E8F0]'}>
                  {dateLabel}
                </span>
              </div>
            )}

            {settings.showBatteryWidget && (
              <div
                className="inline-flex items-center gap-1.5 px-2 py-1 rounded-[10px] border backdrop-blur-md"
                style={{
                  backgroundColor: '#0E0D17D6',
                  borderColor: isCharging ? `${electricBlue}99` : `${violet}88`,
                }}
              >
                <Zap className={miniature ? 'w-2 h-2' : 'w-3 h-3'} style={{ color: electricBlue }} />
                <span className={miniature ? 'text-[7px] font-mono text-[#E2E8F0]' : 'text-[10px] font-mono font-semibold text-[#E2E8F0] tabular-nums'}>
                  {batteryPercent}%
                </span>
              </div>
            )}
          </div>

          {/* Cinematic Shadow Clock + Interactive Eternal Mangekyō / Rinnegan Toggle */}
          <div className="pt-0.5 flex flex-col items-center">
            <div className="flex items-center gap-2 leading-none">
              <span
                className={`font-display font-light tracking-tight text-[#E2E8F0] tabular-nums ${
                  miniature ? 'text-[22px]' : 'text-[46px]'
                }`}
                style={{ textShadow: `0 2px 18px ${bgDeep}` }}
              >
                {displayHour}
              </span>

              <button
                type="button"
                onClick={toggleEyePower}
                title="Tap to cycle Eternal Mangekyō Sharingan & 6-Tomoe Rinnegan"
                aria-label="Toggle Sasuke eye power"
                className="inline-flex items-center justify-center rounded-full cursor-pointer"
              >
                <EyeCrest
                  mode={eyeMode}
                  size={miniature ? 20 : 38}
                  animate={animateEnabled}
                  activated={eyeActivated}
                  emsUrl={emsUrl}
                  rinneganUrl={rinneganUrl}
                />
              </button>

              <div className="flex items-baseline">
                <span
                  className={`font-display font-semibold tracking-tight tabular-nums ${
                    miniature ? 'text-[22px]' : 'text-[46px]'
                  }`}
                  style={{ color: electricBlue, textShadow: `0 0 18px ${electricBlue}55` }}
                >
                  {displayMin}
                </span>
                {!settings.use24Hour && (
                  <span
                    className={`font-mono font-bold uppercase ml-1 ${miniature ? 'text-[6px]' : 'text-[9.5px]'}`}
                    style={{ color: eyeMode === 'mangekyo' ? crimson : '#A78BFA' }}
                  >
                    {amPm}
                  </span>
                )}
              </div>
            </div>

            {settings.showGreeting && (
              <div className="mt-1 flex items-center gap-1.5">
                <span className="h-[1px] w-4 rounded-full" style={{ backgroundColor: '#9333EA' }} />
                <span className={`font-medium uppercase tracking-[0.12em] truncate ${miniature ? 'text-[6px]' : 'text-[9.5px]'}`} style={{ color: silver }}>
                  {activeQuote}
                </span>
                <span className="h-[1px] w-4 rounded-full" style={{ backgroundColor: electricBlue }} />
              </div>
            )}
          </div>
        </div>

        {/* CENTER BREATHING ROOM — Sasuke's face, Susanoo eyes & Chidori clear */}
        <div className="flex-1 min-h-0" />

        {/* LOWER: Circular Obsidian-Glass Shadow Arc Nav + Music Strip + Gradient Dock */}
        <div className={miniature ? 'space-y-1.5' : 'space-y-2.5'}>
          {/* Custom Circular Mangekyō/Rinnegan Shadow Arc Navigation */}
          <div
            className={`relative border backdrop-blur-md overflow-hidden ${miniature ? 'px-1.5 py-1.5 rounded-full' : 'px-2.5 py-2.5 rounded-[28px]'}`}
            style={{
              background: 'linear-gradient(90deg, #0A0812E8 0%, #140D24F0 50%, #0A0812E8 100%)',
              borderColor: eyeActivated ? `${electricBlue}99` : `${violet}99`,
              boxShadow: `0 0 26px ${violet}28`,
            }}
          >
            {/* Subtle sweeping chakra arc line */}
            <div
              className="pointer-events-none absolute left-4 right-4 top-[48%] h-[1.5px] rounded-full"
              style={{
                background: `linear-gradient(90deg, transparent, #9333EA80, ${electricBlue}AA, ${crimson}70, transparent)`,
              }}
            />
            <div className="relative flex items-center justify-between gap-1">
              <button
                type="button"
                onClick={() => !miniature && setDrawerOpen(true)}
                className="flex-1 flex flex-col items-center gap-0.5 cursor-pointer"
              >
                <span
                  className={`${miniature ? 'w-5 h-5' : 'w-8 h-8'} rounded-full border flex items-center justify-center bg-[#0A0912]/90`}
                  style={{ borderColor: '#9333EA88' }}
                >
                  <Grid className={miniature ? 'w-2.5 h-2.5' : 'w-3.5 h-3.5'} style={{ color: '#A78BFA' }} />
                </span>
                {!miniature && <span className="text-[8.5px] font-bold uppercase tracking-wider text-[#C4B5FD]">Apps</span>}
              </button>

              <button
                type="button"
                onClick={() => {
                  if (miniature) return;
                  setIsPlaying((p) => !p);
                  onShowToast?.('Ultimate Shadow · Shadow Audio');
                }}
                className="flex-1 flex flex-col items-center gap-0.5 cursor-pointer"
              >
                <span
                  className={`${miniature ? 'w-5 h-5' : 'w-8 h-8'} rounded-full border flex items-center justify-center bg-[#0A0912]/90`}
                  style={{ borderColor: `${electricBlue}88` }}
                >
                  <Music className={miniature ? 'w-2.5 h-2.5' : 'w-3.5 h-3.5'} style={{ color: electricBlue }} />
                </span>
                {!miniature && <span className="text-[8.5px] font-bold uppercase tracking-wider text-[#38BDF8]">Music</span>}
              </button>

              {/* Center Interactive Eye Power Core */}
              <button
                type="button"
                onClick={toggleEyePower}
                aria-label="Cycle Eternal Mangekyō and Rinnegan"
                className={`${miniature ? 'w-6 h-6' : 'w-11 h-11'} mx-0.5 rounded-full border bg-[#06070B] flex items-center justify-center shrink-0 cursor-pointer`}
                style={{
                  borderColor: eyeMode === 'mangekyo' ? `${crimson}C0` : '#9333EAC8',
                }}
              >
                <EyeCrest
                  mode={eyeMode}
                  size={miniature ? 16 : 32}
                  animate={animateEnabled}
                  activated={eyeActivated}
                  emsUrl={emsUrl}
                  rinneganUrl={rinneganUrl}
                />
              </button>

              <button
                type="button"
                onClick={() => launchDemo(getDemoApp('com.android.gallery3d'), 'Gallery')}
                className="flex-1 flex flex-col items-center gap-0.5 cursor-pointer"
              >
                <span
                  className={`${miniature ? 'w-5 h-5' : 'w-8 h-8'} rounded-full border flex items-center justify-center bg-[#0A0912]/90`}
                  style={{ borderColor: `${crimson}88` }}
                >
                  <ImageIcon className={miniature ? 'w-2.5 h-2.5' : 'w-3.5 h-3.5'} style={{ color: crimson }} />
                </span>
                {!miniature && <span className="text-[8.5px] font-bold uppercase tracking-wider text-[#F87171]">Gallery</span>}
              </button>

              <button
                type="button"
                onClick={() => !miniature && onOpenSettings?.()}
                className="flex-1 flex flex-col items-center gap-0.5 cursor-pointer"
              >
                <span
                  className={`${miniature ? 'w-5 h-5' : 'w-8 h-8'} rounded-full border flex items-center justify-center bg-[#0A0912]/90`}
                  style={{ borderColor: `${silver}66` }}
                >
                  <Settings className={miniature ? 'w-2.5 h-2.5' : 'w-3.5 h-3.5'} style={{ color: '#E2E8F0' }} />
                </span>
                {!miniature && <span className="text-[8.5px] font-bold uppercase tracking-wider text-[#CBD5E1]">Settings</span>}
              </button>
            </div>
          </div>

          {/* Compact Obsidian-Violet Music Strip */}
          {settings.showMusicWidget && !miniature && (
            <div
              className="flex items-center justify-between gap-2 px-3 py-2 rounded-[13px] border backdrop-blur-md"
              style={{
                background: 'linear-gradient(90deg, #140E24E6 0%, #06070BF0 100%)',
                borderColor: isPlaying ? `${electricBlue}99` : `${violet}77`,
              }}
            >
              <div className="flex items-center gap-2 min-w-0">
                <span
                  className="w-7 h-7 rounded-[8px] flex items-center justify-center shrink-0"
                  style={{ backgroundColor: '#1D1533', border: `1px solid ${electricBlue}55` }}
                >
                  <Music className="w-3.5 h-3.5" style={{ color: electricBlue }} />
                </span>
                <div className="min-w-0">
                  <div className="text-[10.5px] font-semibold text-[#E2E8F0] truncate">
                    {isPlaying ? 'Shadow Audio · Playing' : 'Shadow Audio'}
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
                  className="w-6 h-6 rounded-full flex items-center justify-center text-[#CBD5E1] hover:bg-white/10 cursor-pointer"
                >
                  <SkipBack className="w-3 h-3" />
                </button>
                <button
                  type="button"
                  aria-label={isPlaying ? 'Pause' : 'Play'}
                  onClick={() => setIsPlaying((p) => !p)}
                  className="w-7 h-7 rounded-full flex items-center justify-center text-[#F8FAFC] border cursor-pointer"
                  style={{ backgroundColor: violet, borderColor: `${electricBlue}88` }}
                >
                  {isPlaying ? <Pause className="w-3 h-3" /> : <Play className="w-3 h-3 ml-0.5" />}
                </button>
                <button
                  type="button"
                  aria-label="Next track"
                  onClick={() => onShowToast?.('Simulated · Next track')}
                  className="w-6 h-6 rounded-full flex items-center justify-center text-[#CBD5E1] hover:bg-white/10 cursor-pointer"
                >
                  <SkipForward className="w-3 h-3" />
                </button>
              </div>
            </div>
          )}

          {/* Obsidian-Violet Gradient Dock */}
          <div
            className={`flex items-center justify-around border backdrop-blur-md ${miniature ? 'py-1 px-1.5 rounded-[10px]' : 'py-2 px-2 rounded-[16px]'}`}
            style={{
              background: 'linear-gradient(180deg, #140D24E8 0%, #06070BF6 100%)',
              borderColor: `${violet}88`,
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

      {/* Shadow App Drawer */}
      {drawerOpen && !miniature && (
        <div
          className="absolute inset-0 z-30 flex flex-col backdrop-blur-xl"
          style={{
            background: `radial-gradient(circle at 50% 0%, ${violet}33 0%, ${bgDeep}F6 52%, ${bgDeep}FC 100%)`,
          }}
        >
          <div className="px-4 pt-3 pb-2 flex items-center justify-between border-b border-white/10">
            <div className="flex items-center gap-2">
              <EyeCrest
                mode={eyeMode}
                size={24}
                animate={animateEnabled}
                activated={eyeActivated}
                emsUrl={emsUrl}
                rinneganUrl={rinneganUrl}
              />
              <div>
                <div className="font-display text-xs font-bold text-[#E2E8F0]">Ultimate Shadow Drawer</div>
                <div className="text-[9.5px] text-[#94A3B8]">{pack.character} · {pack.transformation}</div>
              </div>
            </div>
            <button
              type="button"
              aria-label="Close app drawer"
              onClick={() => setDrawerOpen(false)}
              className="w-8 h-8 rounded-full bg-white/8 flex items-center justify-center text-[#E2E8F0] cursor-pointer"
            >
              <ChevronDown className="w-4 h-4" />
            </button>
          </div>

          <div className="px-4 pt-3 space-y-2.5">
            <div
              className="flex items-center gap-2 h-9 px-3 rounded-[11px] border bg-[#0E0D17]"
              style={{ borderColor: `${violet}66` }}
            >
              <Search className="w-3.5 h-3.5" style={{ color: electricBlue }} />
              <input
                type="text"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder={pack.drawerSpec.searchPlaceholder}
                className="flex-1 bg-transparent text-xs text-[#E2E8F0] placeholder:text-[#94A3B8] focus:outline-none"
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
                    backgroundColor: category === cat ? violet : 'rgba(255,255,255,0.06)',
                    color: category === cat ? '#F8FAFC' : '#CBD5E1',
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
