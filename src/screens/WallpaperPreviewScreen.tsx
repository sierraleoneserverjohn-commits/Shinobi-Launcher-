import { useState } from 'react';
import { ArrowLeft, Bookmark, ChevronRight, ImageOff } from 'lucide-react';
import {
  resolveWallpaperStrict,
  type WallpaperItem,
  type WallpaperTarget,
} from '../data/themes';

const TARGET_OPTIONS: Array<{ id: WallpaperTarget; label: string; description: string }> = [
  { id: 'home', label: 'Home Screen', description: 'Set on your launcher home screen' },
  { id: 'lock', label: 'Lock Screen', description: 'Set on your device lock screen' },
  { id: 'both', label: 'Both Screens', description: 'Apply to home and lock screens together' },
];

export default function WallpaperPreviewScreen({
  wallpapers,
  wallpaperId,
  activeThemeId,
  allowMotion,
  isFavorite,
  onToggleFavorite,
  onApplyStaticTarget,
  onSetLiveWallpaper,
  onBack,
}: {
  wallpapers: WallpaperItem[];
  wallpaperId: string;
  activeThemeId: string;
  allowMotion: boolean;
  isFavorite: boolean;
  onToggleFavorite: (id: string) => void;
  onApplyStaticTarget: (item: WallpaperItem, target: WallpaperTarget) => void;
  onSetLiveWallpaper: (item: WallpaperItem) => void;
  onBack: () => void;
}) {
  const resolution = resolveWallpaperStrict(wallpapers, wallpaperId);
  const [chromeVisible, setChromeVisible] = useState(true);
  const [useFitMode, setUseFitMode] = useState(false);
  const [targetSheetOpen, setTargetSheetOpen] = useState(false);
  const [imgFailed, setImgFailed] = useState(false);

  if (!resolution.ok) {
    return (
      <div className="flex-1 min-h-0 flex flex-col items-center justify-center bg-[#090A0D] px-6 text-center gap-2.5">
        <p className="text-[16px] font-bold text-[#F5EFE3]">Wallpaper not found</p>
        <p className="text-[12px] text-[#888277] leading-relaxed">{resolution.reason}</p>
        <button
          type="button"
          onClick={onBack}
          className="mt-2 min-h-[44px] px-5 rounded-[12px] bg-[#E85A24] text-[12px] font-semibold text-[#F5EFE3] cursor-pointer"
        >
          Go Back
        </button>
      </div>
    );
  }

  const wallpaper = resolution.item;
  const isLiveWallpaper = wallpaper.type === 'live';
  const isSystemLive = wallpaper.implementationStatus === 'system_live_wallpaper';
  const isThemeActive = wallpaper.themeId === activeThemeId;
  const hasImage = Boolean(wallpaper.assetUrl) && !imgFailed;
  const statusText =
    wallpaper.implementationStatus === 'bundled_static'
      ? 'Static'
      : isSystemLive
        ? 'Live Wallpaper Service'
        : 'In-App Animated Backdrop';

  const subtitleHeader = wallpaper.transformation
    ? `${wallpaper.characterName} · ${wallpaper.transformation} · ${statusText}`
    : `${wallpaper.characterName} · ${statusText}`;

  return (
    <div
      className="relative flex-1 min-h-0 w-full bg-[#090A0D] overflow-hidden select-none"
      onClick={() => {
        if (!targetSheetOpen) {
          setChromeVisible((prev) => !prev);
        }
      }}
    >
      {/* Full-screen artwork canvas — strictly renders only the selected WallpaperItem */}
      {hasImage ? (
        <div
          className={`absolute inset-0 transition-transform duration-700 ${
            isLiveWallpaper && allowMotion && !useFitMode ? 'animate-kurama-breath' : ''
          }`}
        >
          <img
            src={wallpaper.assetUrl ?? undefined}
            alt={`${wallpaper.title} preview`}
            referrerPolicy="no-referrer"
            onError={() => setImgFailed(true)}
            className={`w-full h-full ${useFitMode ? 'object-contain' : 'object-cover'}`}
          />
          {isLiveWallpaper && allowMotion && (
            <div
              className="pointer-events-none absolute inset-0"
              style={{
                background: `radial-gradient(circle at 50% 35%, ${wallpaper.accentHex}33 0%, transparent 60%)`,
              }}
            />
          )}
        </div>
      ) : (
        <div
          className="absolute inset-0 flex flex-col items-center justify-center px-6 text-center gap-2"
          style={{
            background: `linear-gradient(180deg, ${wallpaper.accentHex}3B 0%, #090A0D 100%)`,
          }}
        >
          <ImageOff className="w-7 h-7 text-[#C7BFB0]" />
          <p className="text-[15px] font-bold text-[#F5EFE3]">Asset unavailable</p>
          <p className="text-[11.5px] text-[#888277] leading-relaxed">
            Could not load {wallpaper.assetPath}. Your current wallpaper has not been changed.
          </p>
        </div>
      )}

      {/* Top & bottom contrast scrims */}
      <div
        className={`pointer-events-none absolute inset-0 transition-opacity duration-200 ${
          chromeVisible ? 'opacity-100' : 'opacity-0'
        }`}
        style={{
          background:
            'linear-gradient(180deg, rgba(9,10,13,0.82) 0%, rgba(9,10,13,0) 24%, rgba(9,10,13,0) 62%, rgba(9,10,13,0.84) 84%, rgba(9,10,13,0.96) 100%)',
        }}
      />

      {/* Top Header Bar */}
      <div
        onClick={(e) => e.stopPropagation()}
        className={`absolute top-0 inset-x-0 z-10 px-4 pt-11 pb-3 flex items-center gap-2 transition-opacity duration-200 ${
          chromeVisible ? 'opacity-100 pointer-events-auto' : 'opacity-0 pointer-events-none'
        }`}
      >
        <button
          type="button"
          onClick={onBack}
          aria-label="Back to wallpapers"
          className="w-[44px] h-[44px] shrink-0 rounded-full bg-[#090A0D]/70 border border-[rgba(245,239,227,0.16)] flex items-center justify-center text-[#F5EFE3] cursor-pointer hover:bg-[#151820]"
        >
          <ArrowLeft className="w-4 h-4" />
        </button>

        <div className="min-w-0 flex-1">
          <p className="text-[14px] font-bold text-[#F5EFE3] truncate leading-tight">
            {wallpaper.title}
          </p>
          <p
            className={`text-[10px] truncate leading-tight mt-0.5 ${
              isLiveWallpaper ? 'text-[#D9A648]' : 'text-[#C7BFB0]'
            }`}
          >
            {subtitleHeader}
          </p>
        </div>

        <button
          type="button"
          onClick={() => onToggleFavorite(wallpaper.id)}
          aria-label={isFavorite ? 'Remove from favourites' : 'Add to favourites'}
          aria-pressed={isFavorite}
          className={`w-[44px] h-[44px] shrink-0 rounded-full border flex items-center justify-center cursor-pointer transition-colors ${
            isFavorite
              ? 'bg-[#090A0D]/80 border-[#D9A648]/60 text-[#D9A648]'
              : 'bg-[#090A0D]/70 border-[rgba(245,239,227,0.16)] text-[#F5EFE3] hover:bg-[#151820]'
          }`}
        >
          <Bookmark className="w-4 h-4" fill={isFavorite ? 'currentColor' : 'none'} />
        </button>

        <button
          type="button"
          onClick={() => setUseFitMode((prev) => !prev)}
          className="min-h-[44px] px-3 rounded-[10px] bg-[#090A0D]/70 border border-[rgba(245,239,227,0.16)] text-[11px] font-medium text-[#F5EFE3] shrink-0 cursor-pointer hover:bg-[#151820]"
        >
          {useFitMode ? 'Fill' : 'Fit'}
        </button>
      </div>

      {/* Bottom Metadata & Actions */}
      <div
        onClick={(e) => e.stopPropagation()}
        className={`absolute bottom-0 inset-x-0 z-10 px-4 pb-5 pt-4 space-y-3 transition-opacity duration-200 ${
          chromeVisible ? 'opacity-100 pointer-events-auto' : 'opacity-0 pointer-events-none'
        }`}
      >
        <div className="space-y-0.5">
          <p className="text-[12px] text-[#C7BFB0] leading-snug">{wallpaper.subtitle}</p>
          <p className="text-[10px] text-[#888277] leading-snug break-all">
            {isLiveWallpaper
              ? `${wallpaper.motionSummary ?? 'Native Android live wallpaper service.'}${isThemeActive ? ' · Matches active theme.' : ''}`
              : `${wallpaper.dimensionsLabel} · ${wallpaper.aspect === 'portrait' ? 'Portrait' : 'Widescreen'} · ${wallpaper.assetPath}`}
          </p>
        </div>

        {isLiveWallpaper ? (
          <div className="grid grid-cols-2 gap-2.5">
            <button
              type="button"
              disabled={!hasImage}
              onClick={() => setTargetSheetOpen(true)}
              className="min-h-[44px] px-3 rounded-[12px] bg-[#151820]/90 border border-[rgba(245,239,227,0.16)] text-[12px] font-semibold text-[#F5EFE3] cursor-pointer disabled:opacity-45 hover:bg-[#1C202A] transition-colors"
            >
              Set Base Image
            </button>
            <button
              type="button"
              disabled={!hasImage}
              onClick={() => onSetLiveWallpaper(wallpaper)}
              className="min-h-[44px] px-3 rounded-[12px] bg-[#E85A24] text-[12px] font-semibold text-[#F5EFE3] cursor-pointer disabled:opacity-45 hover:bg-[#d64f1c] transition-colors"
            >
              {isSystemLive ? 'Set Live Wallpaper' : 'Activate Theme'}
            </button>
          </div>
        ) : (
          <button
            type="button"
            disabled={!hasImage}
            onClick={() => setTargetSheetOpen(true)}
            className="w-full min-h-[46px] px-4 rounded-[12px] bg-[#E85A24] text-[13px] font-semibold text-[#F5EFE3] cursor-pointer disabled:opacity-45 hover:bg-[#d64f1c] transition-colors"
          >
            Apply Wallpaper
          </button>
        )}
      </div>

      {/* Target Picker Bottom Sheet (Home / Lock / Both) */}
      {targetSheetOpen && (
        <div
          onClick={(e) => {
            e.stopPropagation();
            setTargetSheetOpen(false);
          }}
          className="absolute inset-0 z-20 bg-black/70 backdrop-blur-[2px] flex items-end"
        >
          <div
            onClick={(e) => e.stopPropagation()}
            className="w-full rounded-t-[24px] bg-[#1C202A] border-t border-[rgba(245,239,227,0.13)] px-5 pt-3 pb-6 space-y-3"
          >
            <div className="mx-auto w-9 h-1 rounded-full bg-[#888277]/45" />

            <div>
              <h2 className="text-[15px] font-bold text-[#F5EFE3]">Apply Wallpaper</h2>
              <p className="text-[11px] text-[#C7BFB0] mt-0.5">
                {wallpaper.title} · Choose where to apply
              </p>
              <p className="text-[10px] text-[#888277] mt-1">
                Preview updates the simulated Home Screen. Native Android APK applies via WallpaperManager.
              </p>
            </div>

            <div className="space-y-2">
              {TARGET_OPTIONS.map((target) => (
                <button
                  key={target.id}
                  type="button"
                  onClick={() => {
                    setTargetSheetOpen(false);
                    onApplyStaticTarget(wallpaper, target.id);
                  }}
                  className="w-full min-h-[54px] px-4 py-2.5 rounded-[12px] bg-[#151820] border border-[rgba(245,239,227,0.11)] flex items-center justify-between gap-3 text-left cursor-pointer hover:border-[#E85A24]/55 transition-colors"
                >
                  <div className="min-w-0">
                    <span className="block text-[13px] font-semibold text-[#F5EFE3]">
                      {target.label}
                    </span>
                    <span className="block text-[10.5px] text-[#888277]">
                      {target.description}
                    </span>
                  </div>
                  <ChevronRight className="w-4 h-4 text-[#888277] shrink-0" />
                </button>
              ))}
            </div>

            <button
              type="button"
              onClick={() => setTargetSheetOpen(false)}
              className="w-full min-h-[44px] rounded-[12px] bg-[#151820] border border-[rgba(245,239,227,0.13)] text-[12px] font-semibold text-[#C7BFB0] cursor-pointer hover:text-[#F5EFE3]"
            >
              Cancel
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
