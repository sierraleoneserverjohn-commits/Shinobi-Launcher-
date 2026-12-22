import type {
  DemoAppEntry,
  HomeCardSlotConfig,
  LauncherSettings,
  OrbitSlotConfig,
  ThemePackItem,
} from '../data/themes';
import ShinobiHomeContent from './ShinobiHomeContent';
import KuramaHomeContent from './KuramaHomeContent';
import ItachiHomeContent from './ItachiHomeContent';
import MinatoHomeContent from './MinatoHomeContent';
import SasukeHomeContent from './SasukeHomeContent';
import JiraiyaHomeContent from './JiraiyaHomeContent';
import KakashiHomeContent from './KakashiHomeContent';
import DynamicThemeHomeContent from './DynamicThemeHomeContent';

export interface ThemeHomeRenderProps {
  pack: ThemePackItem;
  settings: LauncherSettings;
  batteryPercent: number;
  isCharging: boolean;
  customWallpaperUrl?: string | null;
  miniature?: boolean;
  activePageIndex?: number;
  onPageChange?: (idx: number) => void;
  onOpenHub?: () => void;
  onOpenSettings?: () => void;
  onUpdateSettings?: (patch: Partial<LauncherSettings>) => void;
  onLaunchApp?: (app: DemoAppEntry) => void;
  onAssignCardSlot?: (slot: HomeCardSlotConfig) => void;
  onAssignOrbitSlot?: (slot: OrbitSlotConfig) => void;
  onShowToast?: (msg: string) => void;
  drawerOpenExternal?: boolean;
  onDrawerOpenChange?: (open: boolean) => void;
}

const BESPOKE_VARIANT_DESCRIPTIONS: Record<string, string> = {
  sage_mode: 'Live clock styles · Permanent Sage Mode shortcut cards · Translucent drawer',
  kurama_orbit: 'Nine-Tails eye clock · Curved Chakra Orbit arc · Volcanic crimson-gold drawer',
  itachi_mangekyo: 'Mangekyō Sharingan clock · Circular Sharingan ring · Animated crows & Susanoo',
  minato_flash: 'Fourth Hokage timepiece · Flying Raijin seal bar · Yellow Flash teleport & Rasengan',
  sasuke_shadow: 'Eternal Mangekyō & Rinnegan clock · Circular Shadow arc · Susanoo aura & Chidori bolts',
  jiraiya_sage: 'Toad Sage eye clock · Rolled ivory/crimson scroll nav · Fukasaku & Shima, Gamabunta & Giant Rasengan',
  kakashi_copy_ninja: '3-Tomoe / Double Mangekyō clock · Chamfered ANBU tactical blade nav · Raikiri lightning, Kamui vortex & Susanoo',
};

export function describeThemeLayoutVariant(pack: ThemePackItem): string {
  return (
    BESPOKE_VARIANT_DESCRIPTIONS[pack.layoutVariant] ??
    `${pack.character} · ${pack.transformation} · Auto-synced dynamic launcher preview`
  );
}

/**
 * Single centralized renderer dispatcher used across Home, Live Preview,
 * and ThemeDetail miniature tiles.
 *
 * Adding a new theme pack to Android `ThemePackRegistry.kt` works automatically:
 * - Matching bespoke `layoutVariant` renders its dedicated web component.
 * - Any brand-new `layoutVariant` renders via `DynamicThemeHomeContent` using
 *   that pack's real palette, artwork, greetings, specs, and emblems.
 */
export function ThemeHomeRenderer(props: ThemeHomeRenderProps) {
  const { pack } = props;

  switch (pack.layoutVariant) {
    case 'kurama_orbit':
      return (
        <KuramaHomeContent
          pack={pack}
          settings={props.settings}
          batteryPercent={props.batteryPercent}
          isCharging={props.isCharging}
          customWallpaperUrl={props.customWallpaperUrl}
          miniature={props.miniature}
          onOpenSettings={props.onOpenSettings}
          onLaunchApp={props.onLaunchApp}
          onAssignOrbitSlot={props.onAssignOrbitSlot}
          onShowToast={props.onShowToast}
          drawerOpenExternal={props.drawerOpenExternal}
          onDrawerOpenChange={props.onDrawerOpenChange}
        />
      );

    case 'itachi_mangekyo':
      return (
        <ItachiHomeContent
          pack={pack}
          settings={props.settings}
          batteryPercent={props.batteryPercent}
          isCharging={props.isCharging}
          customWallpaperUrl={props.customWallpaperUrl}
          miniature={props.miniature}
          onOpenSettings={props.onOpenSettings}
          onLaunchApp={props.onLaunchApp}
          onShowToast={props.onShowToast}
          drawerOpenExternal={props.drawerOpenExternal}
          onDrawerOpenChange={props.onDrawerOpenChange}
        />
      );

    case 'minato_flash':
      return (
        <MinatoHomeContent
          pack={pack}
          settings={props.settings}
          batteryPercent={props.batteryPercent}
          isCharging={props.isCharging}
          customWallpaperUrl={props.customWallpaperUrl}
          miniature={props.miniature}
          onOpenSettings={props.onOpenSettings}
          onLaunchApp={props.onLaunchApp}
          onShowToast={props.onShowToast}
          drawerOpenExternal={props.drawerOpenExternal}
          onDrawerOpenChange={props.onDrawerOpenChange}
        />
      );

    case 'sasuke_shadow':
      return (
        <SasukeHomeContent
          pack={pack}
          settings={props.settings}
          batteryPercent={props.batteryPercent}
          isCharging={props.isCharging}
          customWallpaperUrl={props.customWallpaperUrl}
          miniature={props.miniature}
          onOpenSettings={props.onOpenSettings}
          onLaunchApp={props.onLaunchApp}
          onShowToast={props.onShowToast}
          drawerOpenExternal={props.drawerOpenExternal}
          onDrawerOpenChange={props.onDrawerOpenChange}
        />
      );

    case 'jiraiya_sage':
      return (
        <JiraiyaHomeContent
          pack={pack}
          settings={props.settings}
          batteryPercent={props.batteryPercent}
          isCharging={props.isCharging}
          customWallpaperUrl={props.customWallpaperUrl}
          miniature={props.miniature}
          onOpenSettings={props.onOpenSettings}
          onLaunchApp={props.onLaunchApp}
          onShowToast={props.onShowToast}
          drawerOpenExternal={props.drawerOpenExternal}
          onDrawerOpenChange={props.onDrawerOpenChange}
        />
      );

    case 'kakashi_copy_ninja':
      return (
        <KakashiHomeContent
          pack={pack}
          settings={props.settings}
          batteryPercent={props.batteryPercent}
          isCharging={props.isCharging}
          customWallpaperUrl={props.customWallpaperUrl}
          miniature={props.miniature}
          onOpenSettings={props.onOpenSettings}
          onLaunchApp={props.onLaunchApp}
          onShowToast={props.onShowToast}
          drawerOpenExternal={props.drawerOpenExternal}
          onDrawerOpenChange={props.onDrawerOpenChange}
        />
      );

    case 'sage_mode':
      return (
        <ShinobiHomeContent
          pack={pack}
          settings={props.settings}
          batteryPercent={props.batteryPercent}
          isCharging={props.isCharging}
          customWallpaperUrl={props.customWallpaperUrl}
          miniature={props.miniature}
          activePageIndex={props.activePageIndex}
          onPageChange={props.onPageChange}
          onOpenHub={props.onOpenHub}
          onOpenSettings={props.onOpenSettings}
          onUpdateSettings={props.onUpdateSettings}
          onLaunchApp={props.onLaunchApp}
          onAssignCardSlot={props.onAssignCardSlot}
          onShowToast={props.onShowToast}
          drawerOpenExternal={props.drawerOpenExternal}
          onDrawerOpenChange={props.onDrawerOpenChange}
        />
      );

    default:
      return (
        <DynamicThemeHomeContent
          pack={pack}
          settings={props.settings}
          batteryPercent={props.batteryPercent}
          isCharging={props.isCharging}
          customWallpaperUrl={props.customWallpaperUrl}
          miniature={props.miniature}
          onOpenSettings={props.onOpenSettings}
          onLaunchApp={props.onLaunchApp}
          onShowToast={props.onShowToast}
          drawerOpenExternal={props.drawerOpenExternal}
          onDrawerOpenChange={props.onDrawerOpenChange}
        />
      );
  }
}
