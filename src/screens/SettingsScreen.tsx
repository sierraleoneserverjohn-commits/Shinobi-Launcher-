import { useRef, useState, type ReactNode } from 'react';
import {
  ArrowDown,
  ArrowUp,
  ChevronRight,
  Clock,
  FileText,
  Home,
  ImagePlus,
  Info,
  Layers,
  Play,
  Plus,
  Shield,
  Sparkles,
  Trash2,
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
} from '../data/themes';
import { ShinobiWordmark } from '../components/ShinobiBrand';

function SectionLabel({ children }: { children: ReactNode }) {
  return (
    <h2 className="text-[11px] font-bold uppercase tracking-[0.12em] text-[#D9A648] px-4 pt-5 pb-1.5">
      {children}
    </h2>
  );
}

function Divider() {
  return <div className="h-px bg-white/8 mx-4 my-2" />;
}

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
      className="w-full px-4 py-2.5 flex items-center gap-3 text-left hover:bg-white/4 transition-colors cursor-pointer"
    >
      <span className="text-[#C7BFB0] shrink-0">{icon}</span>
      <span className="flex-1 min-w-0">
        <span className="block text-xs font-semibold text-[#F5EFE3] truncate">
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
      className="w-full px-4 py-2 flex items-center gap-3 text-left hover:bg-white/4 transition-colors cursor-pointer"
    >
      <span className="text-[#C7BFB0] shrink-0">{icon}</span>
      <span className="flex-1 min-w-0">
        <span className="block text-xs font-medium text-[#F5EFE3] truncate">{title}</span>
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
    <div className="px-4 py-1.5 space-y-1">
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
            className={`py-1.5 text-[10.5px] font-medium rounded-[7px] transition-colors cursor-pointer whitespace-nowrap truncate px-1 ${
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

/**
 * Unified 8-Section Settings — mirrors `ui/settings/SettingsScreen.kt` (Phase 2).
 * A. Launcher   B. Appearance   C. Home Screen   D. Widgets
 * E. App Drawer F. Animation & Effects  G. Performance  H. About Shinobi Launcher
 */
export default function SettingsScreen({
  settings,
  isDefaultHome,
  customWallpaperUrl,
  onUpdate,
  onToggleDefaultHome,
  onWallpaperUpload,
  onClearWallpaper,
  onReplaySplash,
  onClearHistory,
  onOpenHome,
  onRequestAssignSlot,
  onShowToast,
}: {
  settings: LauncherSettings;
  isDefaultHome: boolean;
  customWallpaperUrl: string | null;
  onUpdate: (patch: Partial<LauncherSettings>) => void;
  onToggleDefaultHome: () => void;
  onWallpaperUpload: (url: string) => void;
  onClearWallpaper: () => void;
  onReplaySplash: () => void;
  onClearHistory: () => void;
  onOpenHome: () => void;
  onRequestAssignSlot: (slot: HomeCardSlotConfig) => void;
  onShowToast: (msg: string) => void;
}) {
  const [confirmClear, setConfirmClear] = useState(false);
  const [infoModal, setInfoModal] = useState<'privacy' | 'licenses' | null>(null);
  const fileInputRef = useRef<HTMLInputElement>(null);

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

  return (
    <div className="relative flex-1 min-h-0 overflow-y-auto phone-scroll pb-6">
      <header className="px-4 pt-3 pb-1">
        <h1 className="font-display text-2xl font-bold tracking-tight text-[#F5EFE3]">
          Settings
        </h1>
        <p className="text-[11px] text-[#888277]">Unified launcher configuration</p>
      </header>

      {/* A. Launcher */}
      <SectionLabel>Launcher</SectionLabel>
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
      <Divider />

      {/* B. Appearance */}
      <SectionLabel>Appearance</SectionLabel>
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
      <input
        ref={fileInputRef}
        type="file"
        accept="image/*"
        className="hidden"
        onChange={handleFileChange}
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
        <div className="px-4 pb-1">
          <button
            type="button"
            onClick={onClearWallpaper}
            className="text-[11px] font-medium text-[#E05226] hover:underline cursor-pointer"
          >
            Reset to Naruto Sage Mode wallpaper
          </button>
        </div>
      )}
      <Divider />

      {/* C. Home Screen */}
      <SectionLabel>Home Screen</SectionLabel>
      <div className="px-4 py-1.5 space-y-2">
        <div className="flex items-center justify-between">
          <span className="text-[10.5px] font-medium text-[#888277]">
            Home pages ({settings.homePages.length})
          </span>
          <button
            type="button"
            onClick={handleAddPage}
            className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full bg-[#E05226]/18 border border-[#E05226]/40 text-[10px] font-semibold text-[#F0B342] cursor-pointer"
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
                className={`px-2 py-0.5 rounded-full text-[9.5px] font-semibold cursor-pointer ${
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
                className="p-1 text-[#888277] hover:text-[#F5EFE3] disabled:opacity-25 cursor-pointer"
              >
                <ArrowUp className="w-3 h-3" />
              </button>
              <button
                type="button"
                aria-label="Move page down"
                disabled={idx === settings.homePages.length - 1}
                onClick={() => handleMovePage(idx, 1)}
                className="p-1 text-[#888277] hover:text-[#F5EFE3] disabled:opacity-25 cursor-pointer"
              >
                <ArrowDown className="w-3 h-3" />
              </button>
              {p.type !== 'sage_hero' && (
                <button
                  type="button"
                  aria-label="Delete empty page"
                  onClick={() => handleRemovePage(idx)}
                  className="p-1 text-[#888277] hover:text-[#E05252] cursor-pointer"
                >
                  <Trash2 className="w-3 h-3" />
                </button>
              )}
            </div>
          ))}
        </div>
      </div>

      {/* Permanent Shortcut Cards assignment shortcut */}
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
                className="px-2.5 py-2 rounded-[11px] bg-[#151820] border border-white/10 hover:border-[#F0B342]/45 text-left cursor-pointer"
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
      <Divider />

      {/* D. Widgets */}
      <SectionLabel>Widgets</SectionLabel>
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
      <Divider />

      {/* E. App Drawer */}
      <SectionLabel>App Drawer</SectionLabel>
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
      <Divider />

      {/* F. Animation & Effects */}
      <SectionLabel>Animation & Effects</SectionLabel>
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
      <Divider />

      {/* G. Performance */}
      <SectionLabel>Performance</SectionLabel>
      <ToggleRow
        icon={<Sparkles className="w-4 h-4" />}
        title="Battery Saver mode"
        subtitle="Pauses particle and charging loop effects"
        checked={settings.batterySaver}
        onChange={(batterySaver) => onUpdate({ batterySaver })}
      />
      <ActionRow
        icon={<Trash2 className="w-4 h-4" />}
        title="Reset preferences & history"
        subtitle="Clears saved preview settings and recent items"
        onClick={() => setConfirmClear(true)}
      />
      <Divider />

      {/* H. About Shinobi Launcher */}
      <SectionLabel>About Shinobi Launcher</SectionLabel>
      <div className="px-4 py-2 space-y-2">
        <ShinobiWordmark emblemSize={34} horizontal showTagline />
        <p className="text-[10.5px] text-[#888277]">
          Version {APP_IDENTITY.version} · {APP_IDENTITY.edition}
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

      {/* Confirm Reset Dialog */}
      {confirmClear && (
        <div className="fixed sm:absolute inset-0 z-40 bg-black/75 backdrop-blur-sm flex items-center justify-center p-5">
          <div className="w-full max-w-[300px] rounded-[20px] border border-white/15 bg-[#1C202A] p-5 space-y-3.5">
            <h3 className="font-display text-base font-bold text-[#F5EFE3]">
              Reset preview preferences?
            </h3>
            <p className="text-xs text-[#C7BFB0] leading-relaxed">
              This resets clock style, home pages, card assignments, and recently viewed items
              back to defaults.
            </p>
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setConfirmClear(false)}
                className="px-3.5 py-2 rounded-[10px] text-xs font-medium text-[#C7BFB0] hover:bg-white/5 cursor-pointer"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={() => {
                  onClearHistory();
                  setConfirmClear(false);
                }}
                className="px-3.5 py-2 rounded-[10px] bg-[#E05226] text-xs font-semibold text-[#F5EFE3] cursor-pointer"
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
                ? 'Shinobi Launcher stores layout preferences locally on device with zero cloud account tracking, zero analytics SDKs, and zero background ad requests.'
                : 'Native Android APK: Kotlin, Jetpack Compose, Material 3, AndroidX DataStore & Navigation. Web Live Preview: React 19, Vite, Tailwind CSS, Lucide Icons.'}
            </p>
            <div className="flex justify-end">
              <button
                type="button"
                onClick={() => setInfoModal(null)}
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
