import { useState } from 'react';
import type {
  AnimationIntensity,
  AppSettings,
  ClockStyle,
  DrawerAppearance,
  IconSize,
} from '../data/themes';
import { ShinobiWordmark } from '../components/ShinobiBrand';

function ToggleRow({
  title,
  subtitle,
  checked,
  onChange,
}: {
  title: string;
  subtitle: string;
  checked: boolean;
  onChange: (next: boolean) => void;
}) {
  return (
    <button
      type="button"
      onClick={() => onChange(!checked)}
      className="w-full flex items-center justify-between gap-4 py-2 text-left cursor-pointer"
    >
      <div className="space-y-0.5">
        <div className="text-sm font-medium text-[#F5EFE3]">{title}</div>
        <div className="text-xs text-[#8C877E]">{subtitle}</div>
      </div>
      <span
        className={`w-11 h-6 rounded-full p-0.5 transition-colors shrink-0 flex items-center ${
          checked ? 'bg-[#E85A24] justify-end' : 'bg-[#262A34] justify-start'
        }`}
      >
        <span className="w-5 h-5 rounded-full bg-[#F5EFE3] shadow-sm" />
      </span>
    </button>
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
    <div className="max-w-3xl mx-auto px-5 sm:px-8 pt-6 pb-28 space-y-7">
      <header className="space-y-1">
        <h1 className="font-display text-3xl font-bold tracking-tight text-[#F5EFE3]">
          Settings
        </h1>
        <p className="text-sm text-[#9C9588]">
          Customize appearance, motion, downloads, storage, and notifications
        </p>
      </header>

      {/* Appearance */}
      <section className="space-y-3">
        <h2 className="text-xs font-medium text-[#D9A648]">Application Appearance</h2>
        <div className="rounded-2xl border border-white/10 bg-[#12141A] p-5 space-y-5">
          <div className="space-y-2">
            <div className="text-sm font-medium text-[#F5EFE3]">Clock style</div>
            <div className="grid grid-cols-3 gap-2">
              {(
                [
                  ['stacked', 'Stacked'],
                  ['inline', 'Inline'],
                  ['compact', 'Compact'],
                ] as Array<[ClockStyle, string]>
              ).map(([id, label]) => (
                <button
                  key={id}
                  type="button"
                  onClick={() => onUpdate({ clockStyle: id })}
                  className={`py-2.5 text-xs font-medium rounded-xl cursor-pointer transition-colors ${
                    settings.clockStyle === id
                      ? 'bg-[#E85A24] text-[#F5EFE3]'
                      : 'bg-[#191C24] text-[#B8B0A2] hover:text-[#F5EFE3]'
                  }`}
                >
                  {label}
                </button>
              ))}
            </div>
          </div>

          <div className="space-y-2">
            <div className="text-sm font-medium text-[#F5EFE3]">Icon size</div>
            <div className="grid grid-cols-3 gap-2">
              {(
                [
                  ['compact', 'Compact'],
                  ['standard', 'Standard'],
                  ['large', 'Large'],
                ] as Array<[IconSize, string]>
              ).map(([id, label]) => (
                <button
                  key={id}
                  type="button"
                  onClick={() => onUpdate({ iconSize: id })}
                  className={`py-2.5 text-xs font-medium rounded-xl cursor-pointer transition-colors ${
                    settings.iconSize === id
                      ? 'bg-[#E85A24] text-[#F5EFE3]'
                      : 'bg-[#191C24] text-[#B8B0A2] hover:text-[#F5EFE3]'
                  }`}
                >
                  {label}
                </button>
              ))}
            </div>
          </div>

          <div className="space-y-2">
            <div className="text-sm font-medium text-[#F5EFE3]">App drawer style</div>
            <div className="grid grid-cols-3 gap-2">
              {(
                [
                  ['glass', 'Dark Glass'],
                  ['sage', 'Sage Tint'],
                  ['solid', 'Obsidian'],
                ] as Array<[DrawerAppearance, string]>
              ).map(([id, label]) => (
                <button
                  key={id}
                  type="button"
                  onClick={() => onUpdate({ drawerAppearance: id })}
                  className={`py-2.5 text-xs font-medium rounded-xl cursor-pointer transition-colors ${
                    settings.drawerAppearance === id
                      ? 'bg-[#E85A24] text-[#F5EFE3]'
                      : 'bg-[#191C24] text-[#B8B0A2] hover:text-[#F5EFE3]'
                  }`}
                >
                  {label}
                </button>
              ))}
            </div>
          </div>

          <div className="border-t border-white/10 pt-2 divide-y divide-white/5">
            <ToggleRow
              title="24-hour clock"
              subtitle="Display hours in 00–23 format"
              checked={settings.use24Hour}
              onChange={(use24Hour) => onUpdate({ use24Hour })}
            />
            <ToggleRow
              title="Show music controls"
              subtitle="Lightweight playback bar on the Home screen"
              checked={settings.showMusicWidget}
              onChange={(showMusicWidget) => onUpdate({ showMusicWidget })}
            />
            <ToggleRow
              title="Show greeting line"
              subtitle="Time-of-day Sage Mode greeting below the clock"
              checked={settings.showGreeting}
              onChange={(showGreeting) => onUpdate({ showGreeting })}
            />
          </div>

          <button
            type="button"
            onClick={onOpenHome}
            className="w-full h-11 rounded-xl border border-white/15 bg-white/5 hover:bg-white/10 text-xs font-medium text-[#F5EFE3] cursor-pointer"
          >
            Preview Changes on Home Screen
          </button>
        </div>
      </section>

      {/* Animation Preferences */}
      <section className="space-y-3">
        <h2 className="text-xs font-medium text-[#D9A648]">Animation Preferences</h2>
        <div className="rounded-2xl border border-white/10 bg-[#12141A] p-5 space-y-4">
          <div className="space-y-2">
            <div className="text-sm font-medium text-[#F5EFE3]">Chakra particle intensity</div>
            <div className="grid grid-cols-4 gap-2">
              {(['off', 'subtle', 'balanced', 'cinematic'] as AnimationIntensity[]).map((lvl) => (
                <button
                  key={lvl}
                  type="button"
                  onClick={() => onUpdate({ animationIntensity: lvl })}
                  className={`py-2.5 text-xs font-medium capitalize rounded-xl cursor-pointer transition-colors ${
                    settings.animationIntensity === lvl
                      ? 'bg-[#E85A24] text-[#F5EFE3]'
                      : 'bg-[#191C24] text-[#B8B0A2] hover:text-[#F5EFE3]'
                  }`}
                >
                  {lvl}
                </button>
              ))}
            </div>
          </div>

          <ToggleRow
            title="Battery Saver mode"
            subtitle="Reduces ambient motion and glass transparency overhead"
            checked={settings.batterySaver}
            onChange={(batterySaver) => onUpdate({ batterySaver })}
          />

          <button
            type="button"
            onClick={onReplaySplash}
            className="w-full h-11 rounded-xl border border-white/15 bg-white/5 hover:bg-white/10 text-xs font-medium text-[#F5EFE3] cursor-pointer"
          >
            Replay Opening Splash Animation
          </button>
        </div>
      </section>

      {/* Download Preferences */}
      <section className="space-y-3">
        <h2 className="text-xs font-medium text-[#D9A648]">Download Preferences</h2>
        <div className="rounded-2xl border border-white/10 bg-[#12141A] p-5 divide-y divide-white/5">
          <ToggleRow
            title="Wi-Fi only downloads"
            subtitle="Avoid mobile data usage when downloading future packs"
            checked={settings.wifiOnlyDownloads}
            onChange={(wifiOnlyDownloads) => onUpdate({ wifiOnlyDownloads })}
          />
          <ToggleRow
            title="Auto-check for updates"
            subtitle="Check for updated theme assets when connected"
            checked={settings.autoCheckUpdates}
            onChange={(autoCheckUpdates) => onUpdate({ autoCheckUpdates })}
          />
        </div>
      </section>

      {/* Storage Management */}
      <section className="space-y-3">
        <h2 className="text-xs font-medium text-[#D9A648]">Storage Management</h2>
        <div className="rounded-2xl border border-white/10 bg-[#12141A] p-5 space-y-4">
          <p className="text-xs text-[#9C9588] leading-relaxed">
            Clear your locally stored viewing history and cached preferences.
          </p>
          <button
            type="button"
            onClick={() => setConfirmClear(true)}
            className="w-full h-11 rounded-xl border border-white/15 bg-white/5 hover:bg-white/10 text-xs font-medium text-[#F5EFE3] cursor-pointer"
          >
            Clear Saved History &amp; Reset Cache
          </button>
        </div>
      </section>

      {/* Notification Preferences */}
      <section className="space-y-3">
        <h2 className="text-xs font-medium text-[#D9A648]">Notifications</h2>
        <div className="rounded-2xl border border-white/10 bg-[#12141A] p-5">
          <ToggleRow
            title="New theme pack alerts"
            subtitle="Notify when new Shinobi editions are published"
            checked={settings.notifyNewPacks}
            onChange={(notifyNewPacks) => onUpdate({ notifyNewPacks })}
          />
        </div>
      </section>

      {/* About Shinobi Launcher */}
      <section className="space-y-3">
        <h2 className="text-xs font-medium text-[#D9A648]">About Shinobi Launcher</h2>
        <div className="rounded-2xl border border-white/10 bg-[#12141A] p-6 space-y-4">
          <ShinobiWordmark emblemSize={46} horizontal showTagline />
          <div className="border-t border-white/10 pt-4 text-xs text-[#9C9588] space-y-1">
            <div className="text-[#F5EFE3] font-medium">Version 1.0.0 — Sage Mode Edition</div>
            <div>Modular theme architecture · Native Android edition in project</div>
          </div>
        </div>
      </section>

      {confirmClear && (
        <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-5">
          <div className="w-full max-w-sm rounded-2xl border border-white/15 bg-[#181B23] p-6 space-y-4">
            <h3 className="font-display text-lg font-semibold text-[#F5EFE3]">
              Clear local history?
            </h3>
            <p className="text-sm text-[#B8B0A2]">
              This resets your recently viewed themes and cached UI preferences.
            </p>
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setConfirmClear(false)}
                className="px-4 py-2 rounded-xl text-xs font-medium text-[#C7BFB0] cursor-pointer"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={() => {
                  onClearHistory();
                  setConfirmClear(false);
                }}
                className="px-4 py-2 rounded-xl bg-[#E85A24] text-xs font-semibold text-[#F5EFE3] cursor-pointer"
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
