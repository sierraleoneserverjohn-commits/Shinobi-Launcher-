import { ArrowLeft, Check } from 'lucide-react';
import {
  DEMO_INSTALLED_APPS,
  DEFAULT_ORBIT_SLOTS,
  type DemoAppEntry,
  type HomeCardSlotConfig,
  type LauncherSettings,
  type OrbitSlotConfig,
  type ThemePackItem,
} from '../data/themes';
import ShinobiHomeContent from '../components/ShinobiHomeContent';
import KuramaHomeContent from '../components/KuramaHomeContent';
import SageModeAppIcon from '../components/SageModeAppIcon';

/**
 * Full-screen Launcher Home & Live Theme Preview wrapper inside PhoneFrame.
 * Dispatches cleanly between Sage Mode (`ShinobiHomeContent`) and Kurama Edition
 * (`KuramaHomeContent`) based on `pack.layoutVariant`.
 */
export default function LauncherHomePreview({
  pack,
  settings,
  batteryPercent,
  isCharging,
  customWallpaperUrl,
  isPreviewOverlay,
  activePageIndex,
  onPageChange,
  onBackToHub,
  onOpenSettings,
  onUpdateSettings,
  onLaunchApp,
  onShowToast,
  assigningSlot,
  onOpenAssignSlot,
  onCloseAssignSlot,
  assigningOrbitSlot,
  onOpenAssignOrbitSlot,
  onCloseAssignOrbitSlot,
  drawerOpen,
  onDrawerOpenChange,
}: {
  pack: ThemePackItem;
  settings: LauncherSettings;
  batteryPercent: number;
  isCharging: boolean;
  customWallpaperUrl?: string | null;
  isPreviewOverlay?: boolean;
  activePageIndex: number;
  onPageChange: (idx: number) => void;
  onBackToHub: () => void;
  onOpenSettings: () => void;
  onUpdateSettings: (patch: Partial<LauncherSettings>) => void;
  onLaunchApp: (app: DemoAppEntry) => void;
  onShowToast: (msg: string) => void;
  assigningSlot: HomeCardSlotConfig | null;
  onOpenAssignSlot: (slot: HomeCardSlotConfig) => void;
  onCloseAssignSlot: () => void;
  assigningOrbitSlot?: OrbitSlotConfig | null;
  onOpenAssignOrbitSlot?: (slot: OrbitSlotConfig) => void;
  onCloseAssignOrbitSlot?: () => void;
  drawerOpen: boolean;
  onDrawerOpenChange: (open: boolean) => void;
}) {
  const selectableApps = DEMO_INSTALLED_APPS.filter((a) => !a.isFrozen);

  const assignPackageToSlot = (packageName: string | null) => {
    if (!assigningSlot) return;
    const nextSlots = settings.cardSlots.map((slot) =>
      slot.slotId === assigningSlot.slotId
        ? { ...slot, assignedPackage: packageName }
        : slot
    );
    onUpdateSettings({ cardSlots: nextSlots });
    const app = selectableApps.find((a) => a.packageName === packageName);
    onShowToast(
      packageName && app
        ? `${assigningSlot.lockedTitle} card now launches ${app.label} (artwork locked)`
        : `${assigningSlot.lockedTitle} card reset to default action`
    );
    onCloseAssignSlot();
  };

  const assignPackageToOrbitSlot = (packageName: string | null) => {
    if (!assigningOrbitSlot) return;
    const baseSlots = settings.kuramaOrbitSlots?.length
      ? settings.kuramaOrbitSlots
      : DEFAULT_ORBIT_SLOTS;
    const nextSlots = baseSlots.map((slot) =>
      slot.slotId === assigningOrbitSlot.slotId
        ? { ...slot, assignedPackage: packageName }
        : slot
    );
    onUpdateSettings({ kuramaOrbitSlots: nextSlots });
    const app = selectableApps.find((a) => a.packageName === packageName);
    onShowToast(
      packageName && app
        ? `Chakra Orbit · ${app.label} assigned`
        : `${assigningOrbitSlot.defaultTitle} orbit slot reset`
    );
    onCloseAssignOrbitSlot?.();
  };

  return (
    <div className="relative flex-1 min-h-0 flex flex-col">
      {pack.layoutVariant === 'kurama_orbit' ? (
        <KuramaHomeContent
          pack={pack}
          settings={settings}
          batteryPercent={batteryPercent}
          isCharging={isCharging}
          customWallpaperUrl={customWallpaperUrl}
          onOpenSettings={onOpenSettings}
          onLaunchApp={onLaunchApp}
          onAssignOrbitSlot={onOpenAssignOrbitSlot}
          onShowToast={onShowToast}
          drawerOpenExternal={drawerOpen}
          onDrawerOpenChange={onDrawerOpenChange}
        />
      ) : (
        <ShinobiHomeContent
          pack={pack}
          settings={settings}
          batteryPercent={batteryPercent}
          isCharging={isCharging}
          customWallpaperUrl={customWallpaperUrl}
          activePageIndex={activePageIndex}
          onPageChange={onPageChange}
          onOpenHub={onBackToHub}
          onOpenSettings={onOpenSettings}
          onUpdateSettings={onUpdateSettings}
          onLaunchApp={onLaunchApp}
          onAssignCardSlot={onOpenAssignSlot}
          onShowToast={onShowToast}
          drawerOpenExternal={drawerOpen}
          onDrawerOpenChange={onDrawerOpenChange}
        />
      )}

      {/* Minimal return bar when viewing in Live Preview mode */}
      {isPreviewOverlay && !drawerOpen && (
        <div
          className="absolute top-1.5 left-1/2 -translate-x-1/2 z-20 flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-[#090A0D]/80 border backdrop-blur-md"
          style={{ borderColor: `${pack.secondaryAccent}66` }}
        >
          <button
            type="button"
            onClick={onBackToHub}
            className="inline-flex items-center gap-1 text-[10px] font-semibold text-[#F5EFE3] cursor-pointer"
          >
            <ArrowLeft className="w-3 h-3" style={{ color: pack.secondaryAccent }} />
            Exit Preview
          </button>
        </div>
      )}

      {/* Sage Mode Permanent Shortcut Card Reassignment Modal */}
      {assigningSlot && (
        <div className="absolute inset-0 z-40 bg-black/78 backdrop-blur-sm flex items-end p-3">
          <div className="w-full max-h-[76%] flex flex-col rounded-[22px] bg-[#151820] border border-[#F0B342]/35 overflow-hidden">
            <div className="px-4 py-3 border-b border-white/10 space-y-0.5 shrink-0">
              <h3 className="font-display text-sm font-bold text-[#F5EFE3]">
                Assign {assigningSlot.lockedTitle} Card
              </h3>
              <p className="text-[10.5px] text-[#888277]">
                Choose which app opens on tap. The permanent Sage Mode card artwork stays locked.
              </p>
            </div>
            <div className="flex-1 min-h-0 overflow-y-auto phone-scroll p-3 space-y-1.5">
              <button
                type="button"
                onClick={() => assignPackageToSlot(null)}
                className="w-full px-3 py-2 rounded-[12px] bg-[#1C202A] hover:bg-[#232836] flex items-center justify-between text-left cursor-pointer"
              >
                <span className="text-xs font-medium text-[#F0B342]">
                  Default ({assigningSlot.slotId === 'rasengan' ? 'App Drawer' : assigningSlot.slotId === 'customize' ? 'Settings' : 'Unassigned'})
                </span>
                {assigningSlot.assignedPackage === null && (
                  <Check className="w-3.5 h-3.5 text-[#5FA36E]" />
                )}
              </button>
              {selectableApps.map((app) => {
                const selected = assigningSlot.assignedPackage === app.packageName;
                return (
                  <button
                    key={app.packageName}
                    type="button"
                    onClick={() => assignPackageToSlot(app.packageName)}
                    className={`w-full px-2.5 py-2 rounded-[12px] flex items-center gap-2.5 text-left cursor-pointer transition-colors ${
                      selected
                        ? 'bg-[#E05226]/18 border border-[#E05226]/45'
                        : 'bg-[#101218] hover:bg-[#1C202A] border border-transparent'
                    }`}
                  >
                    <SageModeAppIcon app={app} pixelOverride={32} />
                    <span className="flex-1 min-w-0">
                      <span className="block text-xs font-semibold text-[#F5EFE3] truncate">
                        {app.label}
                      </span>
                      <span className="block text-[9.5px] font-mono text-[#888277] truncate">
                        {app.packageName}
                      </span>
                    </span>
                    {selected && <Check className="w-3.5 h-3.5 text-[#5FA36E] shrink-0" />}
                  </button>
                );
              })}
            </div>
            <div className="p-3 border-t border-white/10 shrink-0">
              <button
                type="button"
                onClick={onCloseAssignSlot}
                className="w-full h-9 rounded-[11px] bg-white/8 hover:bg-white/14 text-xs font-semibold text-[#F5EFE3] cursor-pointer"
              >
                Cancel
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Kurama Edition Chakra Orbit Slot Reassignment Modal (independent from Sage Mode) */}
      {assigningOrbitSlot && (
        <div className="absolute inset-0 z-40 bg-black/78 backdrop-blur-sm flex items-end p-3">
          <div className="w-full max-h-[76%] flex flex-col rounded-[22px] bg-[#160A0B] border border-[#FFB627]/45 overflow-hidden">
            <div className="px-4 py-3 border-b border-[#C92820]/30 space-y-0.5 shrink-0">
              <h3 className="font-display text-sm font-bold text-[#FFF5EB]">
                Chakra Orbit · {assigningOrbitSlot.defaultTitle}
              </h3>
              <p className="text-[10.5px] text-[#C9A69C]">
                Assign any app to this Kurama orbit slot. Sage Mode cards remain untouched.
              </p>
            </div>
            <div className="flex-1 min-h-0 overflow-y-auto phone-scroll p-3 space-y-1.5">
              <button
                type="button"
                onClick={() => assignPackageToOrbitSlot(null)}
                className="w-full px-3 py-2 rounded-[12px] bg-[#241011] hover:bg-[#2F1517] flex items-center justify-between text-left cursor-pointer"
              >
                <span className="text-xs font-medium text-[#FFB627]">
                  Default ({assigningOrbitSlot.defaultTitle})
                </span>
                {assigningOrbitSlot.assignedPackage === null && (
                  <Check className="w-3.5 h-3.5 text-[#FFB627]" />
                )}
              </button>
              {selectableApps.map((app) => {
                const selected = assigningOrbitSlot.assignedPackage === app.packageName;
                return (
                  <button
                    key={app.packageName}
                    type="button"
                    onClick={() => assignPackageToOrbitSlot(app.packageName)}
                    className={`w-full px-2.5 py-2 rounded-[12px] flex items-center gap-2.5 text-left cursor-pointer transition-colors ${
                      selected
                        ? 'bg-[#C92820]/25 border border-[#FFB627]/55'
                        : 'bg-[#0F0708] hover:bg-[#200D0E] border border-transparent'
                    }`}
                  >
                    <SageModeAppIcon app={app} pixelOverride={32} />
                    <span className="flex-1 min-w-0">
                      <span className="block text-xs font-semibold text-[#FFF5EB] truncate">
                        {app.label}
                      </span>
                      <span className="block text-[9.5px] font-mono text-[#B5948B] truncate">
                        {app.packageName}
                      </span>
                    </span>
                    {selected && <Check className="w-3.5 h-3.5 text-[#FFB627] shrink-0" />}
                  </button>
                );
              })}
            </div>
            <div className="p-3 border-t border-[#C92820]/25 shrink-0">
              <button
                type="button"
                onClick={onCloseAssignOrbitSlot}
                className="w-full h-9 rounded-[11px] bg-white/8 hover:bg-white/14 text-xs font-semibold text-[#FFF5EB] cursor-pointer"
              >
                Cancel
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
