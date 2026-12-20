import { useEffect, useMemo, useState } from 'react';
import {
  ArrowLeft,
  ChevronUp,
  Pause,
  Play,
  Search,
  SkipBack,
  SkipForward,
  X,
} from 'lucide-react';
import {
  type AppSettings,
  type ThemePackItem,
} from '../data/themes';
import { ShortcutEmblem } from '../components/ShinobiBrand';
import CharacterArtworkSlot from '../components/CharacterArtworkSlot';

const HOME_PARTICLES = [
  { left: 14, top: 72, size: 3, delay: 0, dur: 5.2, gold: true },
  { left: 28, top: 82, size: 4, delay: 0.7, dur: 6.1, gold: false },
  { left: 44, top: 76, size: 3, delay: 0.3, dur: 5.6, gold: true },
  { left: 62, top: 80, size: 3, delay: 1.1, dur: 6.4, gold: true },
  { left: 78, top: 70, size: 4, delay: 0.5, dur: 5.8, gold: false },
  { left: 86, top: 64, size: 3, delay: 1.4, dur: 6.2, gold: true },
];

const DRAWER_APPS: Array<{
  name: string;
  key: 'spiral' | 'scroll' | 'sage' | 'flame' | 'pulse' | 'shuriken' | 'seal';
  color: string;
  category: string;
}> = [
  { name: 'Phone', key: 'spiral', color: '#E85A24', category: 'Communication' },
  { name: 'Messages', key: 'scroll', color: '#D9A648', category: 'Communication' },
  { name: 'Camera', key: 'sage', color: '#D9A648', category: 'Media' },
  { name: 'Gallery', key: 'flame', color: '#E85A24', category: 'Media' },
  { name: 'Music', key: 'pulse', color: '#6B8E6E', category: 'Media' },
  { name: 'Browser', key: 'shuriken', color: '#6B8E6E', category: 'Web' },
  { name: 'Settings', key: 'seal', color: '#F5EFE3', category: 'System' },
  { name: 'Clock', key: 'sage', color: '#D9A648', category: 'Utilities' },
  { name: 'Calendar', key: 'scroll', color: '#E85A24', category: 'Utilities' },
  { name: 'Notes', key: 'flame', color: '#D9A648', category: 'Utilities' },
  { name: 'Maps', key: 'shuriken', color: '#6B8E6E', category: 'Navigation' },
  { name: 'Files', key: 'seal', color: '#C7BFB0', category: 'System' },
];

const TRACKS = [
  { title: 'Mount Myoboku Dawn', artist: 'Sage Mode Ambient' },
  { title: 'Mist Over the Canyon', artist: 'Shinobi Instrumental' },
  { title: 'Stillness Before Battle', artist: 'Natural Energy Loop' },
];

export default function LauncherHomePreview({
  pack,
  settings,
  onExit,
  onOpenSettings,
  onNotify,
}: {
  pack: ThemePackItem;
  settings: AppSettings;
  onExit: () => void;
  onOpenSettings: () => void;
  onNotify: (msg: string) => void;
}) {
  const [now, setNow] = useState(() => new Date());
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [drawerQuery, setDrawerQuery] = useState('');
  const [isPlaying, setIsPlaying] = useState(false);
  const [trackIndex, setTrackIndex] = useState(0);

  useEffect(() => {
    const id = setInterval(() => setNow(new Date()), 15000);
    return () => clearInterval(id);
  }, []);

  const formattedTime = useMemo(() => {
    const hours = now.getHours();
    const mins = String(now.getMinutes()).padStart(2, '0');
    if (settings.use24Hour) {
      return { hh: String(hours).padStart(2, '0'), mm: mins, period: '' };
    }
    const period = hours >= 12 ? 'PM' : 'AM';
    const h12 = String(hours % 12 || 12).padStart(2, '0');
    return { hh: h12, mm: mins, period };
  }, [now, settings.use24Hour]);

  const dateLine = useMemo(
    () =>
      now.toLocaleDateString(undefined, {
        weekday: 'long',
        month: 'short',
        day: 'numeric',
      }),
    [now],
  );

  const greeting = useMemo(() => {
    const h = now.getHours();
    if (h < 12) return 'Calm morning · Focus your chakra';
    if (h < 18) return 'Steady afternoon · Sage balance';
    return 'Evening stillness · Rest the blade';
  }, [now]);

  const particleCount =
    settings.batterySaver || settings.animationIntensity === 'off'
      ? 0
      : settings.animationIntensity === 'subtle'
      ? 2
      : settings.animationIntensity === 'balanced'
      ? 4
      : HOME_PARTICLES.length;

  const tileBoxClass =
    settings.iconSize === 'compact'
      ? 'w-11 h-11'
      : settings.iconSize === 'large'
      ? 'w-14 h-14'
      : 'w-12 h-12';

  const emblemPx =
    settings.iconSize === 'compact' ? 19 : settings.iconSize === 'large' ? 25 : 22;

  const drawerBgClass =
    settings.drawerAppearance === 'sage'
      ? 'bg-[#101612]/94 border-[#6B8E6E]/25'
      : settings.drawerAppearance === 'solid'
      ? 'bg-[#090A0D] border-white/10'
      : 'bg-[#0D0F14]/88 backdrop-blur-2xl border-white/12';

  const gridColsClass =
    settings.drawerColumns === 3
      ? 'grid-cols-3'
      : settings.drawerColumns === 5
      ? 'grid-cols-5'
      : 'grid-cols-4';

  const filteredApps = useMemo(() => {
    const q = drawerQuery.trim().toLowerCase();
    if (!q) return DRAWER_APPS;
    return DRAWER_APPS.filter(
      (a) =>
        a.name.toLowerCase().includes(q) || a.category.toLowerCase().includes(q),
    );
  }, [drawerQuery]);

  const track = TRACKS[trackIndex];

  return (
    <div className="fixed inset-0 z-40 overflow-hidden bg-[#090A0D] text-[#F5EFE3]">
      {/* Honest Naruto Sage Mode wallpaper slot (no empty mountain stand-in) */}
      <CharacterArtworkSlot
        src={pack.artworkUrls.homeWallpaper}
        alt={`${pack.character} ${pack.transformation} home wallpaper`}
        character={pack.character}
        transformation={pack.transformation}
        expectedFilename={pack.expectedAssets.homeWallpaper}
        variant="wallpaper"
        showLabel={!drawerOpen}
        className="absolute inset-0"
      />
      <div
        className="absolute inset-0 pointer-events-none"
        style={{
          background:
            'linear-gradient(180deg, rgba(9,10,13,0.42) 0%, rgba(9,10,13,0.12) 44%, rgba(9,10,13,0.68) 80%, rgba(9,10,13,0.92) 100%)',
        }}
      />

      {/* Ambient chakra motes */}
      {particleCount > 0 && (
        <div className="absolute inset-0 overflow-hidden pointer-events-none">
          {HOME_PARTICLES.slice(0, particleCount).map((p, idx) => (
            <span
              key={idx}
              className="absolute rounded-full animate-shinobi-float"
              style={{
                left: `${p.left}%`,
                top: `${p.top}%`,
                width: p.size,
                height: p.size,
                backgroundColor: p.gold ? '#D9A648' : '#E85A24',
                animationDelay: `${p.delay}s`,
                animationDuration: `${p.dur}s`,
              }}
            />
          ))}
        </div>
      )}

      {/* Home canvas layout */}
      <div className="relative z-10 h-full max-w-md mx-auto px-5 pt-5 pb-6 flex flex-col justify-between">
        {/* Top bar: Exit to Hub + subtle theme label */}
        <div className="flex items-center justify-between">
          <button
            type="button"
            onClick={onExit}
            className="inline-flex items-center gap-1.5 px-3.5 h-10 rounded-xl bg-black/45 hover:bg-black/65 border border-white/15 backdrop-blur-md text-xs font-medium text-[#F5EFE3] cursor-pointer"
          >
            <ArrowLeft className="w-3.5 h-3.5" />
            Hub
          </button>
          <span className="text-[11px] font-medium text-[#D9A648] tracking-wide">
            {pack.character} · {pack.transformation}
          </span>
        </div>

        {/* Center-upper clock & greeting */}
        <div className="flex-1 flex flex-col justify-between py-6">
          <div className="space-y-2 pt-2">
            {settings.clockStyle === 'stacked' && (
              <div className="flex flex-col leading-[0.88] font-display font-bold tracking-tight">
                <span className="text-[76px] text-[#F5EFE3]">{formattedTime.hh}</span>
                <span className="text-[76px] text-[#D9A648]">{formattedTime.mm}</span>
              </div>
            )}

            {settings.clockStyle === 'inline' && (
              <div className="flex items-baseline gap-2 font-display font-bold tracking-tight">
                <span className="text-6xl text-[#F5EFE3]">
                  {formattedTime.hh}:{formattedTime.mm}
                </span>
                {formattedTime.period && (
                  <span className="text-base text-[#D9A648] font-medium">
                    {formattedTime.period}
                  </span>
                )}
              </div>
            )}

            {settings.clockStyle === 'compact' && (
              <div className="inline-flex items-baseline gap-2 px-4 py-2 rounded-2xl bg-black/38 border border-white/12 backdrop-blur-md">
                <span className="font-display text-3xl font-bold text-[#F5EFE3]">
                  {formattedTime.hh}:{formattedTime.mm}
                </span>
                {formattedTime.period && (
                  <span className="text-xs text-[#D9A648]">{formattedTime.period}</span>
                )}
              </div>
            )}

            <div className="text-sm font-medium text-[#E5DFD3] pt-1">{dateLine}</div>
            {settings.showGreeting && (
              <div className="text-xs text-[#D9A648]">{greeting}</div>
            )}
          </div>

          {/* Lower widgets + shortcut tiles */}
          <div className="space-y-4">
            {settings.showMusicWidget && (
              <div className="rounded-2xl border border-white/12 bg-[#12141A]/78 backdrop-blur-xl px-4 py-3 flex items-center justify-between gap-3">
                <div className="min-w-0">
                  <div className="text-xs font-semibold text-[#F5EFE3] truncate">
                    {track.title}
                  </div>
                  <div className="text-[11px] text-[#A8A195] truncate">{track.artist}</div>
                </div>
                <div className="flex items-center gap-1 shrink-0">
                  <button
                    type="button"
                    aria-label="Previous track"
                    onClick={() =>
                      setTrackIndex((i) => (i - 1 + TRACKS.length) % TRACKS.length)
                    }
                    className="w-9 h-9 rounded-lg hover:bg-white/10 flex items-center justify-center cursor-pointer text-[#D4CCC0]"
                  >
                    <SkipBack className="w-4 h-4" />
                  </button>
                  <button
                    type="button"
                    aria-label={isPlaying ? 'Pause' : 'Play'}
                    onClick={() => {
                      setIsPlaying((p) => !p);
                      onNotify(
                        isPlaying
                          ? 'Playback paused'
                          : `Previewing "${track.title}"`,
                      );
                    }}
                    className="w-9 h-9 rounded-lg bg-[#E85A24] hover:bg-[#F06834] flex items-center justify-center cursor-pointer text-[#F5EFE3]"
                  >
                    {isPlaying ? (
                      <Pause className="w-4 h-4" />
                    ) : (
                      <Play className="w-4 h-4" />
                    )}
                  </button>
                  <button
                    type="button"
                    aria-label="Next track"
                    onClick={() => setTrackIndex((i) => (i + 1) % TRACKS.length)}
                    className="w-9 h-9 rounded-lg hover:bg-white/10 flex items-center justify-center cursor-pointer text-[#D4CCC0]"
                  >
                    <SkipForward className="w-4 h-4" />
                  </button>
                </div>
              </div>
            )}

            {/* Quick shortcut tiles */}
            <div className="grid grid-cols-4 gap-3 pt-1">
              {[
                { label: 'Gallery', key: 'flame' as const, color: '#E85A24', action: () => onNotify('Launches Gallery on Android') },
                { label: 'Music', key: 'pulse' as const, color: '#6B8E6E', action: () => onNotify('Launches Music on Android') },
                { label: 'Settings', key: 'seal' as const, color: '#F5EFE3', action: onOpenSettings },
                { label: 'Hub', key: 'sage' as const, color: '#D9A648', action: onExit },
              ].map((tile) => (
                <button
                  key={tile.label}
                  type="button"
                  onClick={tile.action}
                  className="flex flex-col items-center gap-1.5 cursor-pointer group"
                >
                  <span
                    className={`${tileBoxClass} rounded-2xl bg-[#12141A]/75 border border-white/12 backdrop-blur-md group-hover:border-[#D9A648]/50 flex items-center justify-center transition-colors`}
                  >
                    <ShortcutEmblem
                      name={tile.key}
                      color={tile.color}
                      size={emblemPx}
                    />
                  </span>
                  <span className="text-[11px] text-[#E5DFD3]">{tile.label}</span>
                </button>
              ))}
            </div>
          </div>
        </div>

        {/* Bottom Dock + App Drawer trigger */}
        <div className="space-y-2">
          <button
            type="button"
            onClick={() => setDrawerOpen(true)}
            className="mx-auto flex items-center gap-1 text-[11px] text-[#C7BFB0] hover:text-[#F5EFE3] cursor-pointer py-1"
          >
            <ChevronUp className="w-3.5 h-3.5" />
            All apps
          </button>

          <div className="rounded-3xl border border-white/14 bg-[#12141A]/82 backdrop-blur-2xl px-3 py-2.5 grid grid-cols-5 items-center">
            {[
              { label: 'Phone', key: 'spiral' as const, color: '#E85A24' },
              { label: 'Messages', key: 'scroll' as const, color: '#D9A648' },
            ].map((item) => (
              <button
                key={item.label}
                type="button"
                aria-label={item.label}
                onClick={() => onNotify(`Launches ${item.label} on Android`)}
                className="flex flex-col items-center justify-center h-12 rounded-2xl hover:bg-white/8 cursor-pointer"
              >
                <ShortcutEmblem name={item.key} color={item.color} size={22} />
              </button>
            ))}

            <button
              type="button"
              aria-label="Open app drawer"
              onClick={() => setDrawerOpen(true)}
              className="mx-auto w-12 h-12 rounded-2xl bg-[#E85A24]/90 hover:bg-[#F06834] border border-[#D9A648]/40 flex items-center justify-center cursor-pointer transition-colors"
            >
              <ShortcutEmblem name="drawer" color="#F5EFE3" size={20} />
            </button>

            {[
              { label: 'Camera', key: 'sage' as const, color: '#D9A648' },
              { label: 'Browser', key: 'shuriken' as const, color: '#6B8E6E' },
            ].map((item) => (
              <button
                key={item.label}
                type="button"
                aria-label={item.label}
                onClick={() => onNotify(`Launches ${item.label} on Android`)}
                className="flex flex-col items-center justify-center h-12 rounded-2xl hover:bg-white/8 cursor-pointer"
              >
                <ShortcutEmblem name={item.key} color={item.color} size={22} />
              </button>
            ))}
          </div>
        </div>
      </div>

      {/* Interactive Searchable App Drawer */}
      {drawerOpen && (
        <div className="fixed inset-0 z-50 bg-black/55 backdrop-blur-sm flex items-end justify-center">
          <div
            className={`w-full max-w-md h-[82vh] rounded-t-3xl border-t border-x p-5 flex flex-col gap-5 ${drawerBgClass}`}
          >
            <div className="flex items-center justify-between">
              <h2 className="font-display text-lg font-semibold text-[#F5EFE3]">
                App Drawer
              </h2>
              <button
                type="button"
                aria-label="Close app drawer"
                onClick={() => setDrawerOpen(false)}
                className="w-9 h-9 rounded-xl bg-white/8 hover:bg-white/14 flex items-center justify-center cursor-pointer text-[#F5EFE3]"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            <div className="relative">
              <Search className="w-4 h-4 text-[#D9A648] absolute left-3.5 top-1/2 -translate-y-1/2" />
              <input
                type="text"
                value={drawerQuery}
                onChange={(e) => setDrawerQuery(e.target.value)}
                placeholder="Search installed apps..."
                className="w-full h-11 rounded-xl bg-white/6 border border-white/12 pl-10 pr-9 text-sm text-[#F5EFE3] placeholder:text-[#8C877E] focus:outline-none focus:border-[#E85A24]"
              />
              {drawerQuery && (
                <button
                  type="button"
                  aria-label="Clear app search"
                  onClick={() => setDrawerQuery('')}
                  className="absolute right-2.5 top-1/2 -translate-y-1/2 p-1 text-[#9C9588] cursor-pointer"
                >
                  <X className="w-3.5 h-3.5" />
                </button>
              )}
            </div>

            <div className={`grid ${gridColsClass} gap-4 overflow-y-auto pb-6`}>
              {filteredApps.map((app) => (
                <button
                  key={app.name}
                  type="button"
                  onClick={() => {
                    if (app.name === 'Settings') {
                      setDrawerOpen(false);
                      onOpenSettings();
                    } else {
                      onNotify(`Launches ${app.name} on Android`);
                    }
                  }}
                  className="flex flex-col items-center gap-2 py-2 rounded-2xl hover:bg-white/6 cursor-pointer"
                >
                  <span className="w-12 h-12 rounded-2xl bg-[#181B23] border border-white/10 flex items-center justify-center">
                    <ShortcutEmblem name={app.key} color={app.color} size={22} />
                  </span>
                  <span className="text-[11px] text-[#E5DFD3] truncate w-full text-center">
                    {app.name}
                  </span>
                </button>
              ))}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
