import { useState, type ReactNode } from 'react';
import {
  Bell,
  ChevronRight,
  Clock,
  Home,
  Info,
  Play,
  RefreshCw,
  Sparkles,
  Trash2,
  Wifi,
} from 'lucide-react';
import type {
  AnimationIntensity,
  AppSettings,
  ClockStyle,
  DrawerAppearance,
  IconSize,
} from '../data/themes';
import { ShinobiWordmark } from '../components/ShinobiBrand';

function SectionLabel({ children }: { children: ReactNode }) {
  return (
    <h2 className="text-xs font-semibold text-[#D9A648] px-5 sm:px-8 pt-5 pb-1.5">
      {children}
    </h2>
  );
}

function Divider() {
  return <div className="h-px bg-white/8 mx-5 sm:mx-8 my-2" />;
}

function ActionRow({
  icon,
  title,
  subtitle,
  onClick,
}: {
  icon: ReactNode;
  title: string;
  subtitle: string;
  onClick: () => void;
}) {
  return (
    <button
      type="button"
      onClick={onClick}
      className="w-full px-5 sm:px-8 py-3 flex items-center gap-3.5 text-left hover:bg-white/4 transition-colors cursor-pointer"
    >
      <span className="text-[#C7BFB0] shrink-0">{icon}</span>
      <span className="flex-1 min-w-0">
        <span className="block text-sm font-medium text-[#F5EFE3] truncate">
          {title}
        </span>
        <span className="block text-xs text-[#888277] truncate">{subtitle}</span>
      </span>
      <ChevronRight className="w-4 h-4 text-[#888277] shrink-0" />
    </button>
  );
}

function ToggleRow({
  icon,
  title,
  checked,
  onChange,
}: {
  icon: ReactNode;
  title: string;
  checked: boolean;
  onChange: (next: boolean) => void;
}) {
  return (
    <button
      type="button"
      onClick={() => onChange(!checked)}
      className="w-full px-5 sm:px-8 py-2.5 flex items-center gap-3.5 text-left hover:bg-white/4 transition-colors cursor-pointer"
    >
      <span className="text-[#C7BFB0] shrink-0">{icon}</span>
      <span className="flex-1 text-sm font-medium text-[#F5EFE3]">{title}</span>
      <span
        className={`w-10 h-6 rounded-full p-0.5 transition-colors shrink-0 flex items-center ${
          checked ? 'bg-[#E85A24] justify-end' : 'bg-[#222631] justify-start'
        }`}
      >
        <span className="w-5 h-5 rounded-full bg-[#F5EFE3]" />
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
    <div className="px-5 sm:px-8 py-2 space-y-1.5">
      <div className="text-xs text-[#888277]">{label}</div>
      <div className="grid gap-1 p-1 rounded-[10px] bg-[#151820]" style={{ gridTemplateColumns: `repeat(${options.length}, minmax(0, 1fr))` }}>
        {options.map(([id, title]) => (
          <button
            key={id}
            type="button"
            onClick={() => onSelect(id)}
            className={`py-2 text-xs font-medium rounded-[8px] transition-colors cursor-pointer whitespace-nowrap ${
              selected === id
                ? 'bg-[#E85A24] text-[#F5EFE3]'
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

export default function SettingsScreen({
  settings,
  onUpdate,
  onReplaySplash,
  onClearHistory,
  onOpenHome,
}: {
  settings: AppSettings;
  onUpdate: (patch: Partial<AppSettings>) => void;
  onReplaySplash: () => void;
  onClearHistory: () => void;
  onOpenHome: () => void;
}) {
  const [confirmClear, setConfirmClear] = useState(false);

  return (
    <div className="max-w-3xl mx-auto pt-5 pb-24">
      <header className="px-5 sm:px-8 pb-2">
        <h1 className="font-display text-3xl font-bold tracking-tight text-[#F5EFE3]">
          Settings
        </h1>
      </header>

      {/* Appearance */}
      <SectionLabel>Appearance</SectionLabel>
      <ActionRow
        icon={<Home className="w-[18px] h-[18px]" />}
        title="Open Home Screen"
        subtitle="Preview active Sage Mode launcher layout"
        onClick={onOpenHome}
      />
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
      <SegmentRow<DrawerAppearance>
        label="App drawer style"
        options={[
          ['glass', 'Glass'],
          ['sage', 'Sage'],
          ['solid', 'Solid'],
        ]}
        selected={settings.drawerAppearance}
        onSelect={(drawerAppearance) => onUpdate({ drawerAppearance })}
      />
      <ToggleRow
        icon={<Clock className="w-[18px] h-[18px]" />}
        title="24-hour clock"
        checked={settings.use24Hour}
        onChange={(use24Hour) => onUpdate({ use24Hour })}
      />
      <ToggleRow
        icon={<Sparkles className="w-[18px] h-[18px]" />}
        title="Music controls on Home"
        checked={settings.showMusicWidget}
        onChange={(showMusicWidget) => onUpdate({ showMusicWidget })}
      />
      <Divider />

      {/* Animation */}
      <SectionLabel>Animation</SectionLabel>
      <SegmentRow<AnimationIntensity>
        label="Chakra particles"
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
        icon={<Sparkles className="w-[18px] h-[18px]" />}
        title="Battery Saver mode"
        checked={settings.batterySaver}
        onChange={(batterySaver) => onUpdate({ batterySaver })}
      />
      <ActionRow
        icon={<Play className="w-[18px] h-[18px]" />}
        title="Replay splash animation"
        subtitle="Preview the opening emblem transition"
        onClick={onReplaySplash}
      />
      <Divider />

      {/* Downloads */}
      <SectionLabel>Downloads</SectionLabel>
      <ToggleRow
        icon={<Wifi className="w-[18px] h-[18px]" />}
        title="Wi-Fi only downloads"
        checked={settings.wifiOnlyDownloads}
        onChange={(wifiOnlyDownloads) => onUpdate({ wifiOnlyDownloads })}
      />
      <ToggleRow
        icon={<RefreshCw className="w-[18px] h-[18px]" />}
        title="Auto-check pack updates"
        checked={settings.autoCheckUpdates}
        onChange={(autoCheckUpdates) => onUpdate({ autoCheckUpdates })}
      />
      <Divider />

      {/* Storage */}
      <SectionLabel>Storage</SectionLabel>
      <ActionRow
        icon={<Trash2 className="w-[18px] h-[18px]" />}
        title="Clear history & reset preferences"
        subtitle="Removes recently viewed items and cached settings"
        onClick={() => setConfirmClear(true)}
      />
      <Divider />

      {/* Notifications */}
      <SectionLabel>Notifications</SectionLabel>
      <ToggleRow
        icon={<Bell className="w-[18px] h-[18px]" />}
        title="New theme pack alerts"
        checked={settings.notifyNewPacks}
        onChange={(notifyNewPacks) => onUpdate({ notifyNewPacks })}
      />
      <Divider />

      {/* About */}
      <SectionLabel>About</SectionLabel>
      <div className="px-5 sm:px-8 py-3 space-y-2.5">
        <ShinobiWordmark emblemSize={38} horizontal showTagline />
        <div className="flex items-center gap-2 text-xs text-[#888277]">
          <Info className="w-3.5 h-3.5" />
          <span>Version 1.0.0 · Sage Mode Edition</span>
        </div>
      </div>

      {confirmClear && (
        <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-5">
          <div className="w-full max-w-sm rounded-[20px] border border-white/15 bg-[#1C202A] p-6 space-y-4">
            <h3 className="font-display text-lg font-semibold text-[#F5EFE3]">
              Clear local history?
            </h3>
            <p className="text-sm text-[#C7BFB0]">
              This resets your recently viewed themes and saved preferences.
            </p>
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setConfirmClear(false)}
                className="px-4 py-2 rounded-[10px] text-xs font-medium text-[#C7BFB0] hover:bg-white/5 cursor-pointer"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={() => {
                  onClearHistory();
                  setConfirmClear(false);
                }}
                className="px-4 py-2 rounded-[10px] bg-[#E85A24] text-xs font-semibold text-[#F5EFE3] cursor-pointer"
              >
                Clear
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
