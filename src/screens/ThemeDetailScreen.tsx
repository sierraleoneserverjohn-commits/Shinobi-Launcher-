import { ArrowLeft, Bookmark, CheckCircle2, AlertTriangle } from 'lucide-react';
import type { LauncherSettings, ThemePackItem } from '../data/themes';
import { ShortcutEmblem } from '../components/ShinobiBrand';
import CharacterArtworkSlot from '../components/CharacterArtworkSlot';
import {
  describeThemeLayoutVariant,
  ThemeHomeRenderer,
} from '../components/ThemeRendererRegistry';

/**
 * Mirrors `ui/hub/ThemeDetailScreen.kt`:
 * Renders the REAL shared layout component from `ThemeRendererRegistry`
 * (`Sage Mode`, `Kurama`, `Itachi`, `Minato`, or `DynamicThemeHomeContent` for future packs).
 */
export default function ThemeDetailScreen({
  pack,
  settings,
  batteryPercent,
  isCharging,
  customWallpaperUrl,
  isActive,
  isSaved,
  onBack,
  onToggleSave,
  onPreview,
  onApply,
}: {
  pack: ThemePackItem;
  settings: LauncherSettings;
  batteryPercent: number;
  isCharging: boolean;
  customWallpaperUrl?: string | null;
  isActive: boolean;
  isSaved: boolean;
  onBack: () => void;
  onToggleSave: () => void;
  onPreview: () => void;
  onApply: () => void;
}) {
  return (
    <div className="relative flex-1 min-h-0 flex flex-col bg-[#090A0D]">
      <div className="flex-1 min-h-0 overflow-y-auto phone-scroll pb-4">
        {/* Full-bleed cinematic hero */}
        <section className="relative w-full h-[290px] overflow-hidden">
          <CharacterArtworkSlot
            src={pack.artworkUrls.detailHero}
            alt={pack.editionTitle}
            character={pack.character}
            transformation={pack.transformation}
            slotLabel={`${pack.transformation} hero portrait`}
            expectedFilename={pack.expectedAssets.detailHero}
            accent={pack.primaryAccent}
            secondaryAccent={pack.secondaryAccent}
            variant="hero"
            className="absolute inset-0"
          />
          <div
            className="absolute inset-0 pointer-events-none"
            style={{
              background:
                'linear-gradient(180deg, rgba(9,10,13,0.62) 0%, rgba(9,10,13,0.1) 38%, rgba(9,10,13,0.78) 78%, #090A0D 100%)',
            }}
          />

          <div className="relative z-10 h-full px-4 pt-3 pb-5 flex flex-col justify-between">
            <div className="flex items-center justify-between">
              <button
                type="button"
                onClick={onBack}
                aria-label="Back"
                className="w-9 h-9 rounded-full bg-black/55 hover:bg-black/80 border border-white/15 backdrop-blur-md flex items-center justify-center text-[#F5EFE3] cursor-pointer"
              >
                <ArrowLeft className="w-4 h-4" />
              </button>
              <button
                type="button"
                onClick={onToggleSave}
                aria-label={isSaved ? 'Remove from saved' : 'Save theme'}
                className="w-9 h-9 rounded-full bg-black/55 hover:bg-black/80 border border-white/15 backdrop-blur-md flex items-center justify-center cursor-pointer"
              >
                <Bookmark
                  className={`w-4 h-4 ${
                    isSaved ? 'text-[#F0B342] fill-[#F0B342]' : 'text-[#F5EFE3]'
                  }`}
                />
              </button>
            </div>

            <div className="space-y-1">
              <div className="flex items-center gap-1.5 text-[10.5px] font-semibold">
                {isActive && <CheckCircle2 className="w-3.5 h-3.5 text-[#5FA36E]" />}
                <span style={{ color: isActive ? '#5FA36E' : pack.secondaryAccent }}>
                  {isActive ? 'Active collection' : 'Built-in · Ready to apply'}
                </span>
              </div>
              <h1 className="font-display text-2xl font-bold tracking-tight text-[#F5EFE3] leading-tight">
                {pack.character}
              </h1>
              <p className="text-xs font-medium" style={{ color: pack.secondaryAccent }}>
                {pack.collectionName} · {pack.transformation}
              </p>
            </div>
          </div>
        </section>

        <div className="px-4 space-y-5 mt-1">
          <p className="text-xs text-[#C7BFB0] leading-relaxed">{pack.description}</p>

          {!pack.assetStatus.isComplete && (
            <div className="rounded-[14px] border border-[#E05252]/40 bg-[#E05252]/10 p-3 flex items-start gap-2.5">
              <AlertTriangle className="w-4 h-4 text-[#E05252] shrink-0 mt-0.5" />
              <div className="text-[11px] text-[#F5EFE3] leading-relaxed">
                Missing asset{pack.assetStatus.missing.length === 1 ? '' : 's'} in{' '}
                <span className="font-mono text-[#E0C8B8]">android/app/src/main/assets/</span>:{' '}
                <span className="font-mono text-[#FCA5A5] break-all">
                  {pack.assetStatus.missing.join(', ')}
                </span>
              </div>
            </div>
          )}

          {/* Side-by-side Live Home Layout (shared ThemeHomeRenderer!) & Wallpaper */}
          <section className="grid grid-cols-2 gap-3">
            <div
              role="button"
              tabIndex={0}
              aria-label={`Preview ${pack.character} live home layout`}
              onClick={onPreview}
              onKeyDown={(e) => {
                if (e.key === 'Enter' || e.key === ' ') {
                  e.preventDefault();
                  onPreview();
                }
              }}
              className="group relative h-[215px] rounded-[18px] overflow-hidden border text-left cursor-pointer focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#F0B342]"
              style={{ borderColor: `${pack.secondaryAccent}58` }}
            >
              <div className="absolute inset-0 pointer-events-none" aria-hidden="true" inert>
                <ThemeHomeRenderer
                  pack={pack}
                  settings={settings}
                  batteryPercent={batteryPercent}
                  isCharging={isCharging}
                  customWallpaperUrl={customWallpaperUrl}
                  miniature
                />
              </div>
              <div
                className="absolute inset-x-0 bottom-0 h-14 pointer-events-none"
                style={{
                  background:
                    'linear-gradient(180deg, transparent 0%, rgba(9,10,13,0.92) 100%)',
                }}
              />
              <div className="absolute bottom-2.5 left-2.5 right-2.5 flex items-center justify-between">
                <span className="text-[11px] font-semibold text-[#F5EFE3]">Live Home</span>
                <span className="text-[10px] font-medium" style={{ color: pack.secondaryAccent }}>
                  Open
                </span>
              </div>
            </div>

            <button
              type="button"
              onClick={onPreview}
              className="group relative h-[215px] rounded-[18px] overflow-hidden border border-white/12 text-left cursor-pointer"
            >
              <CharacterArtworkSlot
                src={customWallpaperUrl || pack.artworkUrls.previewWallpaper}
                alt={`${pack.character} wallpaper preview`}
                character={pack.character}
                transformation={pack.transformation}
                expectedFilename={pack.expectedAssets.previewWallpaper}
                accent={pack.primaryAccent}
                secondaryAccent={pack.secondaryAccent}
                variant="wallpaper"
                className="absolute inset-0"
              />
              <div
                className="absolute inset-0 pointer-events-none"
                style={{
                  background:
                    'linear-gradient(180deg, transparent 48%, rgba(9,10,13,0.92) 100%)',
                }}
              />
              <div className="absolute bottom-2.5 left-2.5 right-2.5 flex items-center justify-between">
                <span className="text-[11px] font-semibold text-[#F5EFE3]">Wallpaper</span>
                <span className="text-[10px] font-medium" style={{ color: pack.secondaryAccent }}>
                  HD
                </span>
              </div>
            </button>
          </section>

          {/* Icon Collection */}
          <section className="space-y-2.5">
            <div className="flex items-baseline justify-between">
              <h2 className="font-display text-sm font-semibold text-[#F5EFE3]">
                Icon Collection
              </h2>
              <span className="text-[10.5px] text-[#888277]">
                {pack.emblems.length} custom emblems
              </span>
            </div>
            <div className="grid grid-cols-7 gap-1.5">
              {pack.emblems.map((emblem) => (
                <div
                  key={`${emblem.slot}-${emblem.label}`}
                  title={emblem.label}
                  className="aspect-square rounded-[11px] border bg-[#151820] flex items-center justify-center"
                  style={{ borderColor: `${pack.secondaryAccent}33` }}
                >
                  <ShortcutEmblem name={emblem.key} color={emblem.color} size={16} />
                </div>
              ))}
            </div>
          </section>

          {/* Colour Identity */}
          <section className="space-y-2">
            <h2 className="font-display text-sm font-semibold text-[#F5EFE3]">
              Colour Identity
            </h2>
            <div className="h-3 w-full rounded-full overflow-hidden flex border border-white/10">
              {pack.palette.map((c) => (
                <span
                  key={`${c.name}-${c.hex}`}
                  title={`${c.name} ${c.hex}`}
                  className="flex-1 h-full"
                  style={{ backgroundColor: c.hex }}
                />
              ))}
            </div>
            <p className="text-[10.5px] text-[#888277]">
              {describeThemeLayoutVariant(pack)}
            </p>
          </section>
        </div>
      </div>

      {/* Bottom Action Bar anchored inside phone frame */}
      <div className="border-t border-white/10 bg-[#090A0D]/95 backdrop-blur-xl px-4 py-2.5 flex items-center gap-2.5 shrink-0">
        <button
          type="button"
          onClick={onPreview}
          className="flex-[0.8] h-10 rounded-[12px] border border-white/15 bg-white/5 hover:bg-white/10 text-xs font-medium text-[#F5EFE3] cursor-pointer"
        >
          Preview
        </button>
        <button
          type="button"
          onClick={onApply}
          className="flex-[1.4] h-10 rounded-[12px] text-xs font-semibold cursor-pointer"
          style={{
            backgroundColor: pack.primaryAccent,
            color: pack.id === 'minato_yellow_flash' ? '#080A10' : '#F5EFE3',
          }}
        >
          {isActive ? 'Open Active Home' : 'Apply Theme'}
        </button>
      </div>
    </div>
  );
}
