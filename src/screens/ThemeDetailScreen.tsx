import { ArrowLeft, Bookmark, CheckCircle2 } from 'lucide-react';
import type { ThemePackItem } from '../data/themes';
import { ShortcutEmblem } from '../components/ShinobiBrand';
import CharacterArtworkSlot from '../components/CharacterArtworkSlot';

export default function ThemeDetailScreen({
  pack,
  isActive,
  isSaved,
  onBack,
  onToggleSave,
  onPreview,
  onApply,
}: {
  pack: ThemePackItem;
  isActive: boolean;
  isSaved: boolean;
  onBack: () => void;
  onToggleSave: () => void;
  onPreview: () => void;
  onApply: () => void;
}) {
  return (
    <div className="min-h-screen bg-[#090A0D] pb-28">
      {/* Full-bleed immersive cinematic hero */}
      <section className="relative w-full h-[460px] sm:h-[540px] overflow-hidden">
        <CharacterArtworkSlot
          src={pack.artworkUrls.detailHero}
          alt={pack.editionTitle}
          character={pack.character}
          transformation={pack.transformation}
          slotLabel={`${pack.transformation} hero portrait`}
          expectedFilename={pack.expectedAssets.detailHero}
          variant="hero"
          className="absolute inset-0"
        />
        <div
          className="absolute inset-0 pointer-events-none"
          style={{
            background:
              'linear-gradient(180deg, rgba(9,10,13,0.62) 0%, rgba(9,10,13,0.08) 38%, rgba(9,10,13,0.72) 76%, #090A0D 100%)',
          }}
        />

        <div className="relative z-10 h-full max-w-4xl mx-auto px-5 sm:px-8 pt-5 pb-8 flex flex-col justify-between">
          {/* Floating Back & Favourite controls */}
          <div className="flex items-center justify-between">
            <button
              type="button"
              onClick={onBack}
              aria-label="Back"
              className="w-11 h-11 rounded-full bg-black/52 hover:bg-black/78 border border-white/14 backdrop-blur-md flex items-center justify-center text-[#F5EFE3] cursor-pointer transition-colors"
            >
              <ArrowLeft className="w-5 h-5" />
            </button>
            <button
              type="button"
              onClick={onToggleSave}
              aria-label={isSaved ? 'Remove from saved' : 'Save theme'}
              className="w-11 h-11 rounded-full bg-black/52 hover:bg-black/78 border border-white/14 backdrop-blur-md flex items-center justify-center cursor-pointer transition-colors"
            >
              <Bookmark
                className={`w-5 h-5 ${
                  isSaved ? 'text-[#D9A648] fill-[#D9A648]' : 'text-[#F5EFE3]'
                }`}
              />
            </button>
          </div>

          <div className="space-y-1.5 max-w-2xl">
            <div className="flex items-center gap-1.5 text-xs font-medium">
              {isActive && <CheckCircle2 className="w-3.5 h-3.5 text-[#5FA36E]" />}
              <span className={isActive ? 'text-[#5FA36E]' : 'text-[#D9A648]'}>
                {isActive ? 'Active edition' : 'Built-in · Ready to apply'}
              </span>
            </div>
            <h1 className="font-display text-3xl sm:text-5xl font-bold tracking-tight text-[#F5EFE3] leading-[1.05]">
              {pack.character}
            </h1>
            <p className="text-base font-medium text-[#D9A648]">
              {pack.transformation} Edition
            </p>
          </div>
        </div>
      </section>

      <div className="max-w-4xl mx-auto px-5 sm:px-8 space-y-8 mt-1">
        <p className="text-sm sm:text-[15px] text-[#C7BFB0] leading-relaxed max-w-xl">
          {pack.description}
        </p>

        {/* Home-screen & Wallpaper side-by-side preview */}
        <section className="grid grid-cols-2 gap-3.5 sm:gap-5">
          <button
            type="button"
            onClick={onPreview}
            className="group relative h-[260px] sm:h-[340px] rounded-[22px] overflow-hidden border border-white/12 text-left cursor-pointer"
          >
            <CharacterArtworkSlot
              src={pack.artworkUrls.homeWallpaper}
              alt={`${pack.character} ${pack.transformation} home layout preview`}
              character={pack.character}
              transformation={pack.transformation}
              expectedFilename={pack.expectedAssets.homeWallpaper}
              variant="portrait"
              className="absolute inset-0"
            />
            <div
              className="absolute inset-0 pointer-events-none"
              style={{
                background:
                  'linear-gradient(180deg, rgba(9,10,13,0.34) 0%, rgba(9,10,13,0.16) 50%, rgba(9,10,13,0.92) 100%)',
              }}
            />
            {/* Miniature clock overlay preview */}
            <div className="absolute top-4 left-4 flex flex-col leading-[0.88] font-display font-bold">
              <span className="text-3xl sm:text-4xl text-[#F5EFE3]">09</span>
              <span className="text-3xl sm:text-4xl text-[#D9A648]">41</span>
            </div>
            <div className="absolute bottom-3.5 left-3.5 right-3.5 flex items-center justify-between">
              <span className="text-xs font-semibold text-[#F5EFE3]">Home Layout</span>
              <span className="text-[11px] text-[#D9A648]">Preview</span>
            </div>
          </button>

          <button
            type="button"
            onClick={onPreview}
            className="group relative h-[260px] sm:h-[340px] rounded-[22px] overflow-hidden border border-white/12 text-left cursor-pointer"
          >
            <CharacterArtworkSlot
              src={pack.artworkUrls.previewWallpaper}
              alt={`${pack.character} ${pack.transformation} wallpaper preview`}
              character={pack.character}
              transformation={pack.transformation}
              expectedFilename={pack.expectedAssets.previewWallpaper}
              variant="portrait"
              accent="#D9A648"
              className="absolute inset-0"
            />
            <div
              className="absolute inset-0 pointer-events-none"
              style={{
                background:
                  'linear-gradient(180deg, transparent 42%, rgba(9,10,13,0.92) 100%)',
              }}
            />
            <div className="absolute bottom-3.5 left-3.5 right-3.5 flex items-center justify-between">
              <span className="text-xs font-semibold text-[#F5EFE3]">Wallpaper</span>
              <span className="text-[11px] text-[#D9A648]">HD</span>
            </div>
          </button>
        </section>

        {/* Icon collection preview — real original vector emblems + honest banner slot */}
        <section className="space-y-3.5">
          <div className="flex items-baseline justify-between">
            <h2 className="font-display text-base font-semibold text-[#F5EFE3]">
              Icon Collection
            </h2>
            <span className="text-xs text-[#888277]">7 custom vector emblems</span>
          </div>

          <div className="relative h-28 sm:h-32 rounded-[20px] overflow-hidden border border-white/10">
            <CharacterArtworkSlot
              src={pack.artworkUrls.iconsShowcase}
              alt={`${pack.character} ${pack.transformation} icon showcase`}
              character={pack.character}
              transformation={pack.transformation}
              expectedFilename={pack.expectedAssets.iconsShowcase}
              variant="banner"
              className="absolute inset-0"
            />
            <div
              className="absolute inset-0 pointer-events-none"
              style={{
                background:
                  'linear-gradient(90deg, rgba(9,10,13,0.88) 0%, rgba(9,10,13,0.42) 60%, rgba(9,10,13,0.18) 100%)',
              }}
            />
            <div className="relative z-10 h-full px-5 flex flex-col justify-center gap-0.5">
              <span className="text-sm font-semibold text-[#F5EFE3]">
                Verified Original Vectors
              </span>
              <span className="text-xs text-[#C7BFB0]">
                Composite showcase slot awaiting authorized artwork
              </span>
            </div>
          </div>

          <div className="grid grid-cols-7 gap-2">
            {pack.emblems.map((emblem) => (
              <div
                key={emblem.label}
                title={emblem.label}
                className="aspect-square rounded-[14px] border border-white/10 bg-[#151820] flex items-center justify-center"
              >
                <ShortcutEmblem name={emblem.key} color={emblem.color} size={20} />
              </div>
            ))}
          </div>
        </section>

        {/* Theme colour identity bar */}
        <section className="space-y-2.5">
          <h2 className="font-display text-base font-semibold text-[#F5EFE3]">
            Colour Identity
          </h2>
          <div className="h-3.5 w-full rounded-full overflow-hidden flex border border-white/10">
            {pack.palette.map((c) => (
              <span
                key={c.hex}
                title={`${c.name} ${c.hex}`}
                className="flex-1 h-full"
                style={{ backgroundColor: c.hex }}
              />
            ))}
          </div>
          <p className="text-xs text-[#888277]">
            Custom clock styles · Translucent app drawer · Ambient motion controls
          </p>
        </section>
      </div>

      {/* Fixed bottom Apply Theme bar */}
      <div className="fixed bottom-0 left-0 right-0 z-40 border-t border-white/10 bg-[#090A0D]/95 backdrop-blur-xl">
        <div className="max-w-4xl mx-auto px-5 sm:px-8 py-3 flex items-center gap-3">
          <button
            type="button"
            onClick={onPreview}
            className="flex-[0.8] h-12 rounded-[14px] border border-white/15 bg-white/5 hover:bg-white/10 text-sm font-medium text-[#F5EFE3] cursor-pointer transition-colors"
          >
            Preview
          </button>
          <button
            type="button"
            onClick={onApply}
            className="flex-[1.5] h-12 rounded-[14px] bg-[#E85A24] hover:bg-[#F06834] text-sm font-semibold text-[#F5EFE3] cursor-pointer transition-colors"
          >
            {isActive ? 'Active · Open Home' : 'Apply Theme'}
          </button>
        </div>
      </div>
    </div>
  );
}
