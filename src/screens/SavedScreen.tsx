import { useState } from 'react';
import { Bookmark } from 'lucide-react';
import type { ThemePackItem } from '../data/themes';
import { ShinobiEmblem } from '../components/ShinobiBrand';

export default function SavedScreen({
  savedPacks,
  onExploreThemes,
  onOpenTheme,
  onRemoveSaved,
}: {
  savedPacks: ThemePackItem[];
  onExploreThemes: () => void;
  onOpenTheme: (pack: ThemePackItem) => void;
  onRemoveSaved: (id: string) => void;
}) {
  const [confirmRemove, setConfirmRemove] = useState<ThemePackItem | null>(null);

  return (
    <div className="max-w-4xl mx-auto px-5 sm:px-8 pt-6 pb-28 space-y-6">
      <header className="space-y-1">
        <h1 className="font-display text-3xl font-bold tracking-tight text-[#F5EFE3]">
          Saved
        </h1>
        <p className="text-sm text-[#9C9588]">
          {savedPacks.length === 0
            ? 'Your favourite Shinobi editions'
            : `${savedPacks.length} saved ${savedPacks.length === 1 ? 'theme' : 'themes'}`}
        </p>
      </header>

      {savedPacks.length === 0 ? (
        <div className="rounded-3xl border border-white/10 bg-[#12141A] px-6 py-20 flex flex-col items-center text-center gap-4">
          <ShinobiEmblem size={64} glow={false} />
          <div className="space-y-1.5 max-w-sm">
            <h2 className="font-display text-xl font-semibold text-[#F5EFE3]">
              No saved themes yet
            </h2>
            <p className="text-sm text-[#8C877E] leading-relaxed">
              Tap the bookmark icon on Naruto Sage Mode in Discover or Themes to save it to your personal collection.
            </p>
          </div>
          <button
            type="button"
            onClick={onExploreThemes}
            className="mt-2 px-6 py-3 rounded-xl bg-[#E85A24] hover:bg-[#F06834] text-sm font-semibold text-[#F5EFE3] cursor-pointer min-h-[44px]"
          >
            Explore Themes
          </button>
        </div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-5">
          {savedPacks.map((pack) => (
            <article
              key={pack.id}
              className="rounded-3xl overflow-hidden border border-[#D9A648]/35 bg-[#12141A]"
            >
              <button
                type="button"
                onClick={() => onOpenTheme(pack)}
                className="relative w-full h-60 overflow-hidden block text-left cursor-pointer"
              >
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
                      'linear-gradient(180deg, transparent 42%, rgba(9,10,13,0.92) 100%)',
                  }}
                />
                <div className="relative z-10 h-full p-5 flex flex-col justify-end">
                  <div className="text-xs text-[#D9A648]">Saved · Built-in</div>
                  <div className="font-display text-2xl font-bold text-[#F5EFE3]">
                    {pack.character} — {pack.transformation}
                  </div>
                </div>
              </button>

              <div className="p-4 flex items-center justify-between gap-3">
                <button
                  type="button"
                  onClick={() => onOpenTheme(pack)}
                  className="px-4 py-2 rounded-xl bg-[#E85A24] hover:bg-[#F06834] text-xs font-semibold text-[#F5EFE3] cursor-pointer min-h-[40px]"
                >
                  Open Details
                </button>
                <button
                  type="button"
                  onClick={() => setConfirmRemove(pack)}
                  className="inline-flex items-center gap-1.5 px-3 py-2 rounded-xl border border-white/10 text-xs text-[#C7BFB0] hover:text-[#F5EFE3] cursor-pointer min-h-[40px]"
                >
                  <Bookmark className="w-3.5 h-3.5 text-[#D9A648] fill-[#D9A648]" />
                  Remove
                </button>
              </div>
            </article>
          ))}
        </div>
      )}

      {confirmRemove && (
        <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-5">
          <div className="w-full max-w-sm rounded-2xl border border-white/15 bg-[#181B23] p-6 space-y-4">
            <h3 className="font-display text-lg font-semibold text-[#F5EFE3]">
              Remove from Saved?
            </h3>
            <p className="text-sm text-[#B8B0A2]">
              Remove {confirmRemove.character} — {confirmRemove.transformation} from your saved collection?
            </p>
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setConfirmRemove(null)}
                className="px-4 py-2 rounded-xl text-xs font-medium text-[#C7BFB0] hover:bg-white/5 cursor-pointer"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={() => {
                  onRemoveSaved(confirmRemove.id);
                  setConfirmRemove(null);
                }}
                className="px-4 py-2 rounded-xl bg-[#E85A24] text-xs font-semibold text-[#F5EFE3] cursor-pointer"
              >
                Remove
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
