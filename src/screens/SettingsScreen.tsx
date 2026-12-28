import { useEffect, useRef, useState, type ReactNode } from 'react';
import {
  ArrowDown,
  ArrowLeft,
  ArrowUp,
  ChevronRight,
  Clock,
  CloudDownload,
  Cpu,
  FileText,
  Grid,
  Home,
  Image,
  ImagePlus,
  Info,
  Layers,
  LayoutGrid,
  Palette,
  Play,
  Plus,
  RefreshCw,
  Shield,
  SlidersHorizontal,
  Sparkles,
  Trash2,
  Wifi,
} from 'lucide-react';
import {
  APP_IDENTITY,
  getDemoApp,
  type AnimationIntensity,
  type ClockStyle,
  type DockStyle,
  type DrawerAppearance,
  type GridSpacing,
  type HomeCardSlotConfig,
  type IconSize,
  type LauncherSettings,
  type PageTransition,
  type ThemePackItem,
} from '../data/themes';
import { ShinobiWordmark } from '../components/ShinobiBrand';

type SettingsSectionId =
  | 'general'
  | 'appearance'
  | 'home_screen'
  | 'app_drawer'
  | 'widgets'
  | 'animations'
  | 'performance'
  | 'updates'
  | 'about';

interface SectionMeta {
  id: SettingsSectionId;
  title: string;
  subtitle: string;
  icon: ReactNode;
}

const SECTIONS: SectionMeta[] = [
  {
    id: 'general',
    title: 'General',
    subtitle: 'Default home, live preview & splash',
    icon: <SlidersHorizontal className="w-4 h-4" />,
  },
  {
    id: 'appearance',
    title: 'Appearance & Themes',
    subtitle: 'Active theme, clock, icons, dock & wallpaper',
    icon: <Palette className="w-4 h-4" />,
  },
  {
    id: 'home_screen',
    title: 'Home Screen',
    subtitle: 'Pages, shortcuts, grid & transitions',
    icon: <Home className="w-4 h-4" />,
  },
  {
    id: 'app_drawer',
    title: 'App Drawer',
    subtitle: 'Appearance, columns, labels & system apps',
    icon: <Grid className="w-4 h-4" />,
  },
  {
    id: 'widgets',
    title: 'Widgets',
    subtitle: 'Battery, date, music, greeting & weather',
    icon: <LayoutGrid className="w-4 h-4" />,
  },
  {
    id: 'animations',
    title: 'Animations & Effects',
    subtitle: 'Particle intensity & reduced motion',
    icon: <Sparkles className="w-4 h-4" />,
  },
  {
    id: 'performance',
    title: 'Performance',
    subtitle: 'Battery Saver & reset preferences',
    icon: <Cpu className="w-4 h-4" />,
  },
  {
    id: 'updates',
    title: 'Updates',
    subtitle: 'Version check & release feed (preview)',
    icon: <CloudDownload className="w-4 h-4" />,
  },
  {
    id: 'about',
    title: 'About Shinobi Launcher',
    subtitle: `Version ${APP_IDENTITY.version} · Privacy & licenses`,
    icon: <Info className="w-4 h-4" />,
  },
];

function ActionRow({
  icon,
  title,
  subtitle,
  onClick,
  badge,
}: {
  icon: ReactNode;
  title: string;
  subtitle: string;
  onClick: () => void;
  badge?: string;
}) {
  return (
    <button
      type="button"
      onClick={onClick}
      className="w-full min-h-[54px] px-4 py-2.5 flex items-center gap-3 text-left hover:bg-white/4 transition-colors cursor-pointer"
    >
      <span className="text-[#C7BFB0] shrink-0">{icon}</span>
      <span className="flex-1 min-w-0">
        <span className="block text-[12.5px] font-semibold text-[#F5EFE3] truncate">
          {title}
        </span>
        <span className="block text-[10.5px] text-[#888277] truncate">{subtitle}</span>
      </span>
      {badge && (
        <span className="text-[10px] font-semibold text-[#5FA36E] shrink-0">{badge}</span>
      )}
      <ChevronRight className="w-3.5 h-3.5 text-[#888277] shrink-0" />
    </button>
  );
}

function ToggleRow({
  icon,
  title,
  subtitle,
  checked,
  onChange,
}: {
  icon: ReactNode;
  title: string;
  subtitle?: string;
  checked: boolean;
  onChange: (next: boolean) => void;
}) {
  return (
    <button
      type="button"
      onClick={() => onChange(!checked)}
      aria-pressed={checked}
      className="w-full min-h-[48px] px-4 py-2 flex items-center gap-3 text-left hover:bg-white/4 transition-colors cursor-pointer"
    >
      <span className="text-[#C7BFB0] shrink-0">{icon}</span>
      <span className="flex-1 min-w-0">
        <span className="block text-[12px] font-medium text-[#F5EFE3] truncate">{title}</span>
        {subtitle && (
          <span className="block text-[10px] text-[#888277] truncate">{subtitle}</span>
        )}
      </span>
      <span
        className={`w-9 h-5 rounded-full p-0.5 transition-colors shrink-0 flex items-center ${
          checked ? 'bg-[#E05226] justify-end' : 'bg-[#222631] justify-start'
        }`}
      >
        <span className="w-4 h-4 rounded-full bg-[#F5EFE3]" />
      </span>
    </button>
  );
}

function SegmentRow<T extends string>({
  label,
  options,
  selected,
  onSelect,
}: {
  label: string;
  options: Array<[T, string]>;
  selected: T;
  onSelect: (next: T) => void;
}) {
  return (
    <div className="px-4 py-2 space-y-1.5">
      <div className="text-[10.5px] text-[#888277]">{label}</div>
      <div
        className="grid gap-1 p-1 rounded-[10px] bg-[#151820]"
        style={{ gridTemplateColumns: `repeat(${options.length}, minmax(0, 1fr))` }}
      >
        {options.map(([id, title]) => (
          <button
            key={id}
            type="button"
            onClick={() => onSelect(id)}
            className={`min-h-[34px] py-1.5 text-[10.5px] font-medium rounded-[7px] transition-colors cursor-pointer whitespace-nowrap truncate px-1 ${
              selected === id
                ? 'bg-[#E05226] text-[#F5EFE3]'
                : 'text-[#C7BFB0] hover:text-[#F5EFE3]'
            }`}
          >
            {title}
          </button>
        ))}
      </div>
    </div>
  );
}

type DemoUpdateState =
  | { phase: 'idle' }
  | { phase: 'checking' }
  | { phase: 'up_to_date' }
  | { phase: 'available'; version: string; sizeLabel: string; notes: string }
  | { phase: 'downloading'; progress: number }
  | { phase: 'ready'; version: string };

/**
 * 9-Section Settings Hub + Focused Sub-Pages — mirrors `ui/settings/SettingsScreen.kt` (Phase 2).
 * (1) General, (2) Appearance & Themes, (3) Home Screen, (4) App Drawer,
 * (5) Widgets, (6) Animations & Effects, (7) Performance, (8) Updates, (9) About.
 */
export default function SettingsScreen({
  settings,
  activePack,
  isDefaultHome,
  customWallpaperUrl,
  onUpdate,
  onToggleDefaultHome,
  onWallpaperUpload,
  onClearWallpaper,
  onReplaySplash,
  onClearHistory,
  onOpenHome,
  onOpenThemes,
  onOpenWallpapers,
  onRequestAssignSlot,
  onShowToast,
}: {
  settings: LauncherSettings;
  activePack?: ThemePackItem | null;
  isDefaultHome: boolean;
  customWallpaperUrl: string | null;
  onUpdate: (patch: Partial<LauncherSettings>) => void;
  onToggleDefaultHome: () => void;
  onWallpaperUpload: (url: string) => void;
  onClearWallpaper: () => void;
  onReplaySplash: () => void;
  onClearHistory: () => void;
  onOpenHome: () => void;
  onOpenThemes?: () => void;
  onOpenWallpapers?: () => void;
  onRequestAssignSlot: (slot: HomeCardSlotConfig) => void;
  onShowToast: (msg: string) => void;
}) {
  const [activeSection, setActiveSection] = useState<SettingsSectionId | null>(null);
  const [confirmClear, setConfirmClear] = useState(false);
  const [infoModal, setInfoModal] = useState<'privacy' | 'licenses' | null>(null);
  const fileInputRef = useRef<HTMLInputElement>(null);

  // Local preview-only state for the Updates demo sub-page
  const [autoCheckUpdates, setAutoCheckUpdates] = useState(true);
  const [wifiOnlyDownloads, setWifiOnlyDownloads] = useState(true);
  const [demoUpdate, setDemoUpdate] = useState<DemoUpdateState>({ phase: 'idle' });
  const checkCountRef = useRef(0);

  useEffect(() => {
    if (demoUpdate.phase !== 'checking') return;
    const t = window.setTimeout(() => {
      checkCountRef.current += 1;
      if (checkCountRef.current % 2 === 1) {
        setDemoUpdate({
          phase: 'available',
          version: '2.1.0-demo',
          sizeLabel: '28.4 MB',
          notes: 'Demo preview release notes. Real signed APKs are delivered via GitHub Releases inside the Android app.',
        });
      } else {
        setDemoUpdate({ phase: 'up_to_date' });
      }
    }, 850);
    return () => window.clearTimeout(t);
  }, [demoUpdate.phase]);

  useEffect(() => {
    if (demoUpdate.phase !== 'downloading') return;
    const t = window.setTimeout(() => {
      if (demoUpdate.progress >= 100) {
        setDemoUpdate({ phase: 'ready', version: '2.1.0-demo' });
      } else {
        setDemoUpdate({ phase: 'downloading', progress: Math.min(100, demoUpdate.progress + 20) });
      }
    }, 260);
    return () => window.clearTimeout(t);
  }, [demoUpdate]);

  const handleAddPage = () => {
    const num = settings.homePages.length;
    const next = [
      ...settings.homePages,
      {
        id: `page_custom_${Date.now()}`,
        title: `Apps ${num}`,
        type: 'apps_grid' as const,
        appPackages: [],
      },
    ];
    onUpdate({ homePages: next });
    onShowToast(`Added page "${`Apps ${num}`}"`);
  };

  const handleRemovePage = (idx: number) => {
    const page = settings.homePages[idx];
    if (page.type === 'sage_hero') return;
    if (page.appPackages.length > 0) {
      onShowToast('Remove pinned apps before deleting this page.');
      return;
    }
    const next = settings.homePages.filter((_, i) => i !== idx);
    const nextDefault = Math.min(settings.defaultPageIndex, next.length - 1);
    onUpdate({ homePages: next, defaultPageIndex: Math.max(0, nextDefault) });
    onShowToast(`Removed empty page "${page.title}"`);
  };

  const handleMovePage = (idx: number, dir: -1 | 1) => {
    const target = idx + dir;
    if (target < 0 || target >= settings.homePages.length) return;
    const next = [...settings.homePages];
    const temp = next[idx];
    next[idx] = next[target];
    next[target] = temp;
    let nextDefault = settings.defaultPageIndex;
    if (nextDefault === idx) nextDefault = target;
    else if (nextDefault === target) nextDefault = idx;
    onUpdate({ homePages: next, defaultPageIndex: nextDefault });
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      if (typeof reader.result === 'string') {
        onWallpaperUpload(reader.result);
      }
    };
    reader.readAsDataURL(file);
    e.target.value = '';
  };

  const currentMeta = activeSection ? SECTIONS.find((s) => s.id === activeSection) : null;

  return (
    <div className="relative flex-1 min-h-0 flex flex-col bg-[#090A0D]">
      <input
        ref={fileInputRef}
        type="file"
        accept="image/*"
        className="hidden"
        onChange={handleFileChange}
      />

      {/* Sticky Header: Hub or Sub-Page */}
      <header className="px-4 pt-3 pb-2.5 shrink-0 border-b border-white/6 flex items-center gap-2.5">
        {currentMeta ? (
          <>
            <button
              type="button"
              onClick={() => setActiveSection(null)}
              aria-label="Back to settings"
              className="w-[44px] h-[44px] -ml-2 rounded-full flex items-center justify-center text-[#F5EFE3] hover:bg-white/6 cursor-pointer shrink-0"
            >
              <ArrowLeft className="w-4 h-4" />
            </button>
            <div className="min-w-0">
              <h1 className="font-display text-[19px] font-bold tracking-tight text-[#F5EFE3] truncate">
                {currentMeta.title}
              </h1>
              <p className="text-[10.5px] text-[#888277] truncate">{currentMeta.subtitle}</p>
            </div>
          </>
        ) : (
          <div>
            <h1 className="font-display text-2xl font-bold tracking-tight text-[#F5EFE3]">
              Settings
            </h1>
            <p className="text-[11px] text-[#888277]">
              9 sections · {activePack ? `${activePack.character} active` : 'Launcher hub'}
            </p>
          </div>
        )}
      </header>

      {/* Scrollable Body */}
      <div className="flex-1 min-h-0 overflow-y-auto phone-scroll pb-6">
        {activeSection === null && (
          <div className="px-3 pt-2.5 space-y-1">
            {SECTIONS.map((section) => (
              <button
                key={section.id}
                type="button"
                onClick={() => setActiveSection(section.id)}
                className="w-full min-h-[60px] px-3.5 py-2.5 rounded-[14px] bg-[#12151C] border border-white/7 hover:border-[#D9A648]/35 flex items-center gap-3 text-left transition-colors cursor-pointer"
              >
                <span className="w-9 h-9 rounded-[11px] bg-[#1C202A] border border-white/8 flex items-center justify-center text-[#D9A648] shrink-0">
                  {section.icon}
                </span>
                <span className="flex-1 min-w-0">
                  <span className="block text-[13px] font-semibold text-[#F5EFE3] truncate">
                    {section.title}
                  </span>
                  <span className="block text-[10.5px] text-[#888277] truncate">
                    {section.subtitle}
                  </span>
                </span>
                <ChevronRight className="w-4 h-4 text-[#888277] shrink-0" />
              </button>
            ))}
          </div>
        )}

        {/* 1. General */}
        {activeSection === 'general' && (
          <div className="pt-2">
            <ActionRow
              icon={<Home className="w-4 h-4" />}
              title="Default Home App"
              subtitle={
                isDefaultHome
                  ? 'Simulated as active Android home launcher'
                  : 'Tap to simulate setting as Default Home'
              }
              badge={isDefaultHome ? 'Active' : undefined}
              onClick={onToggleDefaultHome}
            />
            <ActionRow
              icon={<Sparkles className="w-4 h-4" />}
              title="Open Live Home Screen"
              subtitle="Preview pages, dock, cards & App Drawer"
              onClick={onOpenHome}
            />
            <ActionRow
              icon={<Play className="w-4 h-4" />}
              title="Replay Splash Animation"
              subtitle="Preview opening emblem transition"
              onClick={onReplaySplash}
            />
          </div>
        )}

        {/* 2. Appearance & Themes */}
        {activeSection === 'appearance' && (
          <div className="pt-2 space-y-1">
            {activePack && (
              <div className="mx-4 mt-1 mb-2 p-3.5 rounded-[14px] bg-[#151820] border border-[rgba(217,166,72,0.22)] space-y-2.5">
                <div className="flex items-center justify-between gap-2">
                  <div className="min-w-0">
                    <div className="text-[10px] font-semibold uppercase tracking-[0.12em] text-[#D9A648]">
                      Active Theme
                    </div>
                    <div className="text-[13.5px] font-bold text-[#F5EFE3] truncate">
                      {activePack.character}
                    </div>
                    <div className="text-[10.5px] text-[#C7BFB0] truncate">
                      {activePack.transformation} · Only active theme options apply
                    </div>
                  </div>
                  <span
                    className="w-4 h-4 rounded-full shrink-0 border border-white/20"
                    style={{ backgroundColor: activePack.primaryAccent }}
                  />
                </div>
                {(onOpenThemes || onOpenWallpapers) && (
                  <div className="grid grid-cols-2 gap-2">
                    {onOpenThemes && (
                      <button
                        type="button"
                        onClick={onOpenThemes}
                        className="min-h-[38px] px-3 rounded-[10px] bg-[#1C202A] border border-white/10 text-[11px] font-semibold text-[#F5EFE3] flex items-center justify-center gap-1.5 cursor-pointer hover:border-[#E05226]/60"
                      >
                        <Palette className="w-3.5 h-3.5 text-[#D9A648]" />
                        Themes
                      </button>
                    )}
                    {onOpenWallpapers && (
                      <button
                        type="button"
                        onClick={onOpenWallpapers}
                        className="min-h-[38px] px-3 rounded-[10px] bg-[#1C202A] border border-white/10 text-[11px] font-semibold text-[#F5EFE3] flex items-center justify-center gap-1.5 cursor-pointer hover:border-[#E05226]/60"
                      >
                        <Image className="w-3.5 h-3.5 text-[#D9A648]" />
                        Wallpapers
                      </button>
                    )}
                  </div>
                )}
              </div>
            )}

            <SegmentRow<ClockStyle>
              label="Clock style"
              options={[
                ['stacked', 'Stacked'],
                ['inline', 'Inline'],
                ['compact', 'Compact'],
              ]}
              selected={settings.clockStyle}
              onSelect={(clockStyle) => onUpdate({ clockStyle })}
            />
            <ToggleRow
              icon={<Clock className="w-4 h-4" />}
              title="24-hour clock"
              checked={settings.use24Hour}
              onChange={(use24Hour) => onUpdate({ use24Hour })}
            />
            <SegmentRow<IconSize>
              label="Icon size"
              options={[
                ['compact', 'Compact'],
                ['standard', 'Standard'],
                ['large', 'Large'],
              ]}
              selected={settings.iconSize}
              onSelect={(iconSize) => onUpdate({ iconSize })}
            />
            <SegmentRow<DockStyle>
              label="Dock style"
              options={[
                ['glass_gold', 'Glass Gold'],
                ['obsidian_minimal', 'Minimal'],
                ['sage_aura', 'Sage Aura'],
              ]}
              selected={settings.dockStyle}
              onSelect={(dockStyle) => onUpdate({ dockStyle })}
            />
            <ActionRow
              icon={<ImagePlus className="w-4 h-4" />}
              title={customWallpaperUrl ? 'Change Custom Wallpaper' : 'Use Custom Wallpaper'}
              subtitle={
                customWallpaperUrl
                  ? 'Local preview wallpaper loaded'
                  : 'Pick an image from your device'
              }
              onClick={() => fileInputRef.current?.click()}
            />
            {customWallpaperUrl && (
              <div className="px-4 pb-2">
                <button
                  type="button"
                  onClick={onClearWallpaper}
                  className="min-h-[36px] text-[11px] font-medium text-[#E05226] hover:underline cursor-pointer"
                >
                  Reset to {activePack?.character ?? 'theme'} wallpaper
                </button>
              </div>
            )}
          </div>
        )}

        {/* 3. Home Screen */}
        {activeSection === 'home_screen' && (
          <div className="pt-2 space-y-2">
            <div className="px-4 py-1.5 space-y-2">
              <div className="flex items-center justify-between">
                <span className="text-[10.5px] font-medium text-[#888277]">
                  Home pages ({settings.homePages.length})
                </span>
                <button
                  type="button"
                  onClick={handleAddPage}
                  className="min-h-[32px] inline-flex items-center gap-1 px-3 rounded-full bg-[#E05226]/18 border border-[#E05226]/40 text-[10.5px] font-semibold text-[#F0B342] cursor-pointer"
                >
                  <Plus className="w-3 h-3" />
                  Add Page
                </button>
              </div>

              <div className="space-y-1.5">
                {settings.homePages.map((p, idx) => (
                  <div
                    key={p.id}
                    className="flex items-center gap-2 px-3 py-2 rounded-[12px] bg-[#151820] border border-white/8"
                  >
                    <Layers className="w-3.5 h-3.5 text-[#D9A648] shrink-0" />
                    <div className="flex-1 min-w-0">
                      <div className="text-[11px] font-semibold text-[#F5EFE3] truncate">
                        {p.title}
                      </div>
                      <div className="text-[9.5px] text-[#888277] tabular-nums">
                        {p.type === 'sage_hero' ? 'Hero page' : `${p.appPackages.length} apps`}
                      </div>
                    </div>
                    <button
                      type="button"
                      onClick={() => onUpdate({ defaultPageIndex: idx })}
                      className={`px-2 py-1 rounded-full text-[9.5px] font-semibold cursor-pointer ${
                        settings.defaultPageIndex === idx
                          ? 'bg-[#5FA36E]/20 text-[#5FA36E]'
                          : 'bg-white/6 text-[#888277] hover:text-[#F5EFE3]'
                      }`}
                    >
                      {settings.defaultPageIndex === idx ? 'Default' : 'Set'}
                    </button>
                    <button
                      type="button"
                      aria-label="Move page up"
                      disabled={idx === 0}
                      onClick={() => handleMovePage(idx, -1)}
                      className="p-1.5 text-[#888277] hover:text-[#F5EFE3] disabled:opacity-25 cursor-pointer"
                    >
                      <ArrowUp className="w-3 h-3" />
                    </button>
                    <button
                      type="button"
                      aria-label="Move page down"
                      disabled={idx === settings.homePages.length - 1}
                      onClick={() => handleMovePage(idx, 1)}
                      className="p-1.5 text-[#888277] hover:text-[#F5EFE3] disabled:opacity-25 cursor-pointer"
                    >
                      <ArrowDown className="w-3 h-3" />
                    </button>
                    {p.type !== 'sage_hero' && (
                      <button
                        type="button"
                        aria-label="Delete empty page"
                        onClick={() => handleRemovePage(idx)}
                        className="p-1.5 text-[#888277] hover:text-[#E05252] cursor-pointer"
                      >
                        <Trash2 className="w-3 h-3" />
                      </button>
                    )}
                  </div>
                ))}
              </div>
            </div>

            <div className="px-4 py-1.5 space-y-1.5">
              <div className="text-[10.5px] text-[#888277]">
                Permanent shortcut cards (artwork locked)
              </div>
              <div className="grid grid-cols-2 gap-1.5">
                {settings.cardSlots.map((slot) => {
                  const assigned = getDemoApp(slot.assignedPackage);
                  return (
                    <button
                      key={slot.slotId}
                      type="button"
                      onClick={() => onRequestAssignSlot(slot)}
                      className="min-h-[48px] px-2.5 py-2 rounded-[11px] bg-[#151820] border border-white/10 hover:border-[#F0B342]/45 text-left cursor-pointer"
                    >
                      <div className="text-[10.5px] font-semibold text-[#F5EFE3] truncate">
                        {slot.lockedTitle}
                      </div>
                      <div className="text-[9.5px] text-[#F0B342] truncate">
                        {assigned ? assigned.label : 'Default action'}
                      </div>
                    </button>
                  );
                })}
              </div>
            </div>

            <SegmentRow<'3' | '4' | '5'>
              label="App grid columns"
              options={[
                ['3', '3 cols'],
                ['4', '4 cols'],
                ['5', '5 cols'],
              ]}
              selected={String(settings.gridColumns) as '3' | '4' | '5'}
              onSelect={(v) => onUpdate({ gridColumns: Number(v) as 3 | 4 | 5 })}
            />
            <SegmentRow<'4' | '5'>
              label="App grid rows"
              options={[
                ['4', '4 rows'],
                ['5', '5 rows'],
              ]}
              selected={String(settings.gridRows) as '4' | '5'}
              onSelect={(v) => onUpdate({ gridRows: Number(v) as 4 | 5 })}
            />
            <SegmentRow<GridSpacing>
              label="Grid spacing"
              options={[
                ['tight', 'Tight'],
                ['balanced', 'Balanced'],
                ['airy', 'Airy'],
              ]}
              selected={settings.gridSpacing}
              onSelect={(gridSpacing) => onUpdate({ gridSpacing })}
            />
            <SegmentRow<PageTransition>
              label="Page transition"
              options={[
                ['smooth_slide', 'Slide'],
                ['depth_fade', 'Depth'],
                ['parallax_drift', 'Parallax'],
                ['snap_clean', 'Snap'],
              ]}
              selected={settings.pageTransition}
              onSelect={(pageTransition) => onUpdate({ pageTransition })}
            />
            <ToggleRow
              icon={<Layers className="w-4 h-4" />}
              title="Show page indicator"
              checked={settings.showPageIndicator}
              onChange={(showPageIndicator) => onUpdate({ showPageIndicator })}
            />
          </div>
        )}

        {/* 4. App Drawer */}
        {activeSection === 'app_drawer' && (
          <div className="pt-2 space-y-1">
            <SegmentRow<DrawerAppearance>
              label="Drawer appearance"
              options={[
                ['glass', 'Glass'],
                ['sage', 'Sage'],
                ['solid', 'Solid'],
              ]}
              selected={settings.drawerAppearance}
              onSelect={(drawerAppearance) => onUpdate({ drawerAppearance })}
            />
            <SegmentRow<'3' | '4' | '5'>
              label="Drawer columns"
              options={[
                ['3', '3'],
                ['4', '4'],
                ['5', '5'],
              ]}
              selected={String(settings.drawerColumns) as '3' | '4' | '5'}
              onSelect={(v) => onUpdate({ drawerColumns: Number(v) as 3 | 4 | 5 })}
            />
            <ToggleRow
              icon={<Layers className="w-4 h-4" />}
              title="Show app labels"
              checked={settings.showDrawerLabels}
              onChange={(showDrawerLabels) => onUpdate({ showDrawerLabels })}
            />
            <ToggleRow
              icon={<Home className="w-4 h-4" />}
              title="Show system apps"
              checked={settings.showSystemAppsInDrawer}
              onChange={(showSystemAppsInDrawer) => onUpdate({ showSystemAppsInDrawer })}
            />
          </div>
        )}

        {/* 5. Widgets */}
        {activeSection === 'widgets' && (
          <div className="pt-2">
            <ToggleRow
              icon={<Sparkles className="w-4 h-4" />}
              title="Chakra Reserve widget"
              subtitle="Battery bar with charging sheen"
              checked={settings.showBatteryWidget}
              onChange={(showBatteryWidget) => onUpdate({ showBatteryWidget })}
            />
            <ToggleRow
              icon={<Clock className="w-4 h-4" />}
              title="Date widget"
              checked={settings.showDateWidget}
              onChange={(showDateWidget) => onUpdate({ showDateWidget })}
            />
            <ToggleRow
              icon={<Sparkles className="w-4 h-4" />}
              title="Music controls"
              checked={settings.showMusicWidget}
              onChange={(showMusicWidget) => onUpdate({ showMusicWidget })}
            />
            <ToggleRow
              icon={<Info className="w-4 h-4" />}
              title="Character greeting"
              checked={settings.showGreeting}
              onChange={(showGreeting) => onUpdate({ showGreeting })}
            />
            <ToggleRow
              icon={<Info className="w-4 h-4" />}
              title="Weather slot (reserved)"
              subtitle="Off by default — no feed linked"
              checked={settings.showWeatherWidget}
              onChange={(showWeatherWidget) => onUpdate({ showWeatherWidget })}
            />
          </div>
        )}

        {/* 6. Animations & Effects */}
        {activeSection === 'animations' && (
          <div className="pt-2 space-y-1">
            <SegmentRow<AnimationIntensity>
              label="Chakra particles & motion"
              options={[
                ['off', 'Off'],
                ['subtle', 'Subtle'],
                ['balanced', 'Balanced'],
                ['cinematic', 'Full'],
              ]}
              selected={settings.animationIntensity}
              onSelect={(animationIntensity) => onUpdate({ animationIntensity })}
            />
            <ToggleRow
              icon={<Sparkles className="w-4 h-4" />}
              title="Reduced motion"
              subtitle="Disables ambient spin & sheen animations"
              checked={settings.reducedMotion}
              onChange={(reducedMotion) => onUpdate({ reducedMotion })}
            />
          </div>
        )}

        {/* 7. Performance */}
        {activeSection === 'performance' && (
          <div className="pt-2">
            <ToggleRow
              icon={<Cpu className="w-4 h-4" />}
              title="Battery Saver mode"
              subtitle="Pauses particle and charging loop effects"
              checked={settings.batterySaver}
              onChange={(batterySaver) => onUpdate({ batterySaver })}
            />
            <ActionRow
              icon={<Trash2 className="w-4 h-4" />}
              title="Reset preferences & history"
              subtitle="Clears saved preview settings, favourites & recent items"
              onClick={() => setConfirmClear(true)}
            />
          </div>
        )}

        {/* 8. Updates (clearly labeled Preview / Demo) */}
        {activeSection === 'updates' && (
          <div className="px-4 pt-3 space-y-3">
            <div className="rounded-[14px] bg-[#151820] border border-[rgba(217,166,72,0.22)] p-3.5 space-y-1.5">
              <div className="flex items-center justify-between gap-2">
                <span className="text-[11px] font-semibold uppercase tracking-[0.1em] text-[#D9A648]">
                  Preview / Demo
                </span>
                <span className="text-[11px] font-mono text-[#C7BFB0] tabular-nums">
                  v{APP_IDENTITY.version} (build {APP_IDENTITY.versionCode})
                </span>
              </div>
              <p className="text-[11px] text-[#C7BFB0] leading-relaxed">
                This web preview simulates the update flow only. Real signed APK downloads,
                checksum checks, and Android install prompts run inside the native Android app.
              </p>
            </div>

            <div className="rounded-[14px] bg-[#12151C] border border-white/8 p-4 space-y-3">
              {demoUpdate.phase === 'idle' && (
                <>
                  <p className="text-[13px] font-semibold text-[#F5EFE3]">
                    Ready to check for updates
                  </p>
                  <p className="text-[11px] text-[#888277]">
                    In the Android APK, checks read the configured GitHub Releases feed over HTTPS.
                  </p>
                </>
              )}

              {demoUpdate.phase === 'checking' && (
                <div className="flex items-center gap-2.5 text-[#F5EFE3]">
                  <RefreshCw className="w-4 h-4 text-[#D9A648] animate-spin" />
                  <span className="text-[12.5px] font-medium">Checking demo release feed...</span>
                </div>
              )}

              {demoUpdate.phase === 'up_to_date' && (
                <>
                  <p className="text-[13px] font-semibold text-[#5FA36E]">Up to date (demo)</p>
                  <p className="text-[11px] text-[#888277]">
                    You are on the latest simulated version (v{APP_IDENTITY.version}).
                  </p>
                </>
              )}

              {demoUpdate.phase === 'available' && (
                <>
                  <div className="flex items-baseline justify-between gap-2">
                    <p className="text-[13px] font-bold text-[#F5EFE3]">
                      Demo Update {demoUpdate.version}
                    </p>
                    <span className="text-[10.5px] text-[#888277] tabular-nums">
                      {demoUpdate.sizeLabel}
                    </span>
                  </div>
                  <p className="text-[11px] text-[#C7BFB0] leading-relaxed">{demoUpdate.notes}</p>
                  <button
                    type="button"
                    onClick={() => setDemoUpdate({ phase: 'downloading', progress: 0 })}
                    className="w-full min-h-[44px] rounded-[11px] bg-[#E85A24] text-[12px] font-semibold text-[#F5EFE3] cursor-pointer hover:bg-[#d64f1c]"
                  >
                    Simulate Download
                  </button>
                </>
              )}

              {demoUpdate.phase === 'downloading' && (
                <div className="space-y-2">
                  <div className="flex items-center justify-between text-[11.5px]">
                    <span className="text-[#F5EFE3] font-medium">Simulating download...</span>
                    <span className="text-[#D9A648] font-mono tabular-nums">
                      {demoUpdate.progress}%
                    </span>
                  </div>
                  <div className="w-full h-2 rounded-full bg-white/10 overflow-hidden">
                    <div
                      className="h-full rounded-full bg-[#E85A24] transition-all duration-200"
                      style={{ width: `${demoUpdate.progress}%` }}
                    />
                  </div>
                  <button
                    type="button"
                    onClick={() => setDemoUpdate({ phase: 'idle' })}
                    className="min-h-[36px] text-[11px] font-medium text-[#C7BFB0] hover:text-[#F5EFE3] cursor-pointer"
                  >
                    Cancel simulation
                  </button>
                </div>
              )}

              {demoUpdate.phase === 'ready' && (
                <>
                  <p className="text-[13px] font-semibold text-[#5FA36E]">
                    Demo download complete ({demoUpdate.version})
                  </p>
                  <p className="text-[11px] text-[#888277] leading-relaxed">
                    No APK was downloaded or installed. On Android, the app verifies the file
                    checksum and signing certificate before opening Android&apos;s installer.
                  </p>
                  <button
                    type="button"
                    onClick={() => {
                      setDemoUpdate({ phase: 'idle' });
                      onShowToast('Demo only — real install runs on Android APK');
                    }}
                    className="w-full min-h-[44px] rounded-[11px] bg-[#1C202A] border border-white/12 text-[12px] font-semibold text-[#F5EFE3] cursor-pointer"
                  >
                    Reset Demo
                  </button>
                </>
              )}

              {(demoUpdate.phase === 'idle' || demoUpdate.phase === 'up_to_date') && (
                <button
                  type="button"
                  onClick={() => setDemoUpdate({ phase: 'checking' })}
                  className="w-full min-h-[44px] rounded-[11px] bg-[#E85A24] text-[12px] font-semibold text-[#F5EFE3] cursor-pointer hover:bg-[#d64f1c]"
                >
                  Check for Updates (Demo)
                </button>
              )}
            </div>

            <div className="rounded-[14px] bg-[#12151C] border border-white/8 overflow-hidden">
              <ToggleRow
                icon={<RefreshCw className="w-4 h-4" />}
                title="Auto-check on launch"
                subtitle="Preview toggle (Android stores preference)"
                checked={autoCheckUpdates}
                onChange={setAutoCheckUpdates}
              />
              <ToggleRow
                icon={<Wifi className="w-4 h-4" />}
                title="Wi-Fi only downloads"
                subtitle="Preview toggle (Android stores preference)"
                checked={wifiOnlyDownloads}
                onChange={setWifiOnlyDownloads}
              />
            </div>
          </div>
        )}

        {/* 9. About Shinobi Launcher */}
        {activeSection === 'about' && (
          <div className="pt-3">
            <div className="px-4 pb-3 space-y-2">
              <ShinobiWordmark emblemSize={34} horizontal showTagline />
              <p className="text-[11px] text-[#888277] leading-relaxed">
                Version {APP_IDENTITY.version} (build {APP_IDENTITY.versionCode}) ·{' '}
                {APP_IDENTITY.edition}
              </p>
            </div>
            <ActionRow
              icon={<Shield className="w-4 h-4" />}
              title="Privacy Policy"
              subtitle="Local-first launcher architecture"
              onClick={() => setInfoModal('privacy')}
            />
            <ActionRow
              icon={<FileText className="w-4 h-4" />}
              title="Open-Source Notices"
              subtitle="Libraries used in the Android & web preview"
              onClick={() => setInfoModal('licenses')}
            />
          </div>
        )}
      </div>

      {/* Confirm Reset Dialog */}
      {confirmClear && (
        <div className="fixed sm:absolute inset-0 z-40 bg-black/75 backdrop-blur-sm flex items-center justify-center p-5">
          <div className="w-full max-w-[300px] rounded-[20px] border border-white/15 bg-[#1C202A] p-5 space-y-3.5">
            <h3 className="font-display text-base font-bold text-[#F5EFE3]">
              Reset preview preferences?
            </h3>
            <p className="text-xs text-[#C7BFB0] leading-relaxed">
              This resets clock style, home pages, card assignments, favourite wallpapers, and
              recently viewed items back to defaults.
            </p>
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setConfirmClear(false)}
                className="min-h-[40px] px-3.5 py-2 rounded-[10px] text-xs font-medium text-[#C7BFB0] hover:bg-white/5 cursor-pointer"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={() => {
                  onClearHistory();
                  setConfirmClear(false);
                }}
                className="min-h-[40px] px-3.5 py-2 rounded-[10px] bg-[#E05226] text-xs font-semibold text-[#F5EFE3] cursor-pointer"
              >
                Reset
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Privacy / Open Source Notice Modal */}
      {infoModal && (
        <div className="fixed sm:absolute inset-0 z-40 bg-black/75 backdrop-blur-sm flex items-center justify-center p-5">
          <div className="w-full max-w-[300px] rounded-[20px] border border-white/15 bg-[#1C202A] p-5 space-y-3">
            <h3 className="font-display text-base font-bold text-[#F5EFE3]">
              {infoModal === 'privacy' ? 'Privacy Policy' : 'Open-Source Notices'}
            </h3>
            <p className="text-xs text-[#C7BFB0] leading-relaxed">
              {infoModal === 'privacy'
                ? 'Shinobi Launcher stores layout preferences and wallpaper favourites locally on device with zero cloud account tracking, zero analytics SDKs, and zero background ad requests.'
                : 'Native Android APK: Kotlin, Jetpack Compose, Material 3, AndroidX DataStore, Navigation & WallpaperService. Web Live Preview: React 19, Vite, Tailwind CSS, Lucide Icons.'}
            </p>
            <div className="flex justify-end">
              <button
                type="button"
                onClick={() => setInfoModal(null)}
                className="min-h-[40px] px-3.5 py-2 rounded-[10px] bg-[#E05226] text-xs font-semibold text-[#F5EFE3] cursor-pointer"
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
