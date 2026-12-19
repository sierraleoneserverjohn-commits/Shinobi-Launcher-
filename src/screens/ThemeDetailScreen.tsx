import { ArrowLeft, Bookmark, CheckCircle2, Play } from 'lucide-react';
import type { ThemePackItem } from '../data/themes';
import { ShortcutEmblem } from '../components/ShinobiBrand';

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
      {/* Full-bleed atmospheric cover */}
      <section className="relative w-full h-[380px] sm:h-[460px] overflow-hidden">
        <img
          src={pack.coverImage}
          alt={pack.editionTitle}
          referrerPolicy="no-referrer"
          className="absolute inset-0 w-full h-full object-cover object-top"
        />
        <div
          className="absolute inset-0"
          style={{
            background:
              'linear-gradient(180deg, rgba(9,10,13,0.68) 0%, rgba(9,10,13,0.16) 40%, rgba(9,10,13,0.82) 82%, #090A0D 100%)',
          }}
        />

        <div className="relative z-10 h-full max-w-4xl mx-auto px-5 sm:px-8 pt-6 pb-8 flex flex-col justify-between">
          <div className="flex items-center justify-between">
            <button
              type="button"
              onClick={onBack}
              aria-label="Back"
              className="inline-flex items-center gap-2 px-3.5 h-11 rounded-xl bg-black/45 hover:bg-black/65 border border-white/15 backdrop-blur-md text-xs font-medium text-[#F5EFE3] cursor-pointer transition-colors"
            >
              <ArrowLeft className="w-4 h-4" />
              Back
            </button>
            <button
              type="button"
              onClick={onToggleSave}
              aria-label={isSaved ? 'Remove from saved' : 'Save theme'}
              className="min-w-[44px] min-h-[44px] rounded-xl bg-black/45 hover:bg-black/65 border border-white/15 backdrop-blur-md flex items-center justify-center cursor-pointer transition-colors"
            >
              <Bookmark
                className={`w-5 h-5 ${
                  isSaved ? 'text-[#D9A648] fill-[#D9A648]' : 'text-[#F5EFE3]'
                }`}
              />
            </button>
          </div>

          <div className="space-y-2 max-w-2xl">
            <div className="flex items-center gap-3 text-xs">
              <span className="text-[#D9A648] font-medium">{pack.releaseNote}</span>
              {isActive && (
                <span className="inline-flex items-center gap-1 text-[#6BB57A]">
                  <CheckCircle2 className="w-3.5 h-3.5" />
                  Active
                </span>
              )}
            </div>
            <h1 className="font-display text-3xl sm:text-5xl font-bold tracking-tight text-[#F5EFE3]">
              {pack.character} — {pack.transformation}
            </h1>
            <p className="text-sm sm:text-base text-[#D9A648]">{pack.tagline}</p>
          </div>
        </div>
      </section>

      {/* Details body */}
      <div className="max-w-4xl mx-auto px-5 sm:px-8 space-y-10 mt-2">
        <p className="text-sm sm:text-[15px] text-[#C7BFB0] leading-relaxed max-w-2xl">
          {pack.description}
        </p>

        {/* Color palette */}
        <section className="space-y-3">
          <h2 className="text-xs font-medium text-[#D9A648]">Color Palette</h2>
          <div className="grid grid-cols-2 sm:grid-cols-5 gap-3">
            {pack.palette.map((swatch) => (
              <div
                key={swatch.hex}
                className="rounded-2xl border border-white/10 bg-[#12141A] p-3 space-y-2.5"
              >
                <div
                  className="w-full h-14 rounded-xl border border-white/10"
                  style={{ backgroundColor: swatch.hex }}
                />
                <div>
                  <div className="text-xs font-medium text-[#F5EFE3]">{swatch.name}</div>
                  <div className="text-[11px] font-mono text-[#8C877E] uppercase">
                    {swatch.hex}
                  </div>
                </div>
              </div>
            ))}
          </div>
        </section>

        {/* Custom Icon Emblems */}
        <section className="space-y-3">
          <div className="flex items-baseline justify-between gap-2">
            <h2 className="text-xs font-medium text-[#D9A648]">Custom Shinobi Emblems</h2>
            <span className="text-xs text-[#8C877E]">7 bespoke vector shortcuts</span>
          </div>
          <div className="grid grid-cols-4 sm:grid-cols-7 gap-3">
            {pack.emblems.map((emblem) => (
              <div
                key={emblem.label}
                className="rounded-2xl border border-white/10 bg-[#12141A] py-4 px-2 flex flex-col items-center gap-2"
              >
                <div className="w-11 h-11 rounded-xl bg-[#1A1E28] border border-white/10 flex items-center justify-center">
                  <ShortcutEmblem name={emblem.key} color={emblem.color} size={22} />
                </div>
                <span className="text-[11px] text-[#C7BFB0]">{emblem.label}</span>
              </div>
            ))}
          </div>
        </section>

        {/* Primary action row */}
        <section className="pt-2 flex flex-wrap gap-3">
          <button
            type="button"
            onClick={onPreview}
            className="flex-1 min-w-[150px] h-13 px-6 rounded-2xl border border-white/15 bg-white/5 hover:bg-white/10 text-sm font-medium text-[#F5EFE3] inline-flex items-center justify-center gap-2 cursor-pointer transition-colors"
          >
            <Play className="w-4 h-4 text-[#D9A648]" />
            Preview Home
          </button>
          <button
            type="button"
            onClick={onApply}
            className="flex-[1.3] min-w-[170px] h-13 px-6 rounded-2xl bg-[#E85A24] hover:bg-[#F06834] text-sm font-semibold text-[#F5EFE3] cursor-pointer transition-colors"
          >
            {isActive ? 'Open Active Home' : 'Apply Theme'}
          </button>
        </section>
      </div>
    </div>
  );
}
