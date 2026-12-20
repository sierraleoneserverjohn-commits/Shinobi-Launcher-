import { useState } from 'react';
import { Bookmark } from 'lucide-react';
import type { ThemePackItem } from '../data/themes';
import { PosterThemeCard } from '../components/ThemeCards';

/** Mirrors `ui/hub/SavedScreen.kt` — bookmarked collections with in-phone removal confirmation. */
export default function SavedScreen({
  packs,
  activePackId,
  savedIds,
  onOpenPack,
  onRemoveSaved,
  onExplore,
}: {
  packs: ThemePackItem[];
  activePackId: string;
  savedIds: string[];
  onOpenPack: (id: string) => void;
  onRemoveSaved: (id: string) => void;
  onExplore: () => void;
}) {
  const [confirmId, setConfirmId] = useState<string | null>(null);
  const savedPacks = packs.filter((p) => savedIds.includes(p.id));
  const pendingPack = packs.find((p) => p.id === confirmId);

  return (
    <div className="relative flex-1 min-h-0 overflow-y-auto phone-scroll px-4 pt-3 pb-6 space-y-4">
      <header className="space-y-1">
        <h1 className="font-display text-2xl font-bold tracking-tight text-[#F5EFE3]">
          Saved
        </h1>
        <p className="text-xs text-[#888277]">
          Bookmarked launcher theme collections
        </p>
      </header>

      {savedPacks.length === 0 ? (
        <div className="py-16 flex flex-col items-center text-center gap-3 px-4">
          <div className="w-12 h-12 rounded-2xl bg-[#151820] border border-white/10 flex items-center justify-center">
            <Bookmark className="w-5 h-5 text-[#D9A648]" />
          </div>
          <div className="space-y-1">
            <p className="text-sm font-semibold text-[#F5EFE3]">No saved collections yet</p>
            <p className="text-xs text-[#888277] leading-relaxed">
              Bookmark any anime launcher theme to keep it ready for quick preview or activation.
            </p>
          </div>
          <button
            type="button"
            onClick={onExplore}
            className="mt-1 px-4 py-2 rounded-[11px] bg-[#E05226] text-xs font-semibold text-[#F5EFE3] cursor-pointer"
          >
            Browse Themes
          </button>
        </div>
      ) : (
        <div className="grid grid-cols-2 gap-3">
          {savedPacks.map((pack) => (
            <PosterThemeCard
              key={pack.id}
              pack={pack}
              isActive={pack.id === activePackId}
              isSaved
              onOpen={() => onOpenPack(pack.id)}
              onToggleSave={() => setConfirmId(pack.id)}
            />
          ))}
        </div>
      )}

      {pendingPack && (
        <div className="fixed sm:absolute inset-0 z-40 bg-black/75 backdrop-blur-sm flex items-center justify-center p-5">
          <div className="w-full max-w-[300px] rounded-[20px] bg-[#1C202A] border border-white/15 p-5 space-y-3.5">
            <h3 className="font-display text-base font-bold text-[#F5EFE3]">
              Remove from Saved?
            </h3>
            <p className="text-xs text-[#C7BFB0] leading-relaxed">
              Remove <span className="text-[#F5EFE3] font-semibold">{pendingPack.collectionName}</span> from your saved list? It stays installed on the launcher.
            </p>
            <div className="flex justify-end gap-2 pt-1">
              <button
                type="button"
                onClick={() => setConfirmId(null)}
                className="px-3.5 py-2 rounded-[10px] text-xs font-medium text-[#C7BFB0] hover:bg-white/5 cursor-pointer"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={() => {
                  onRemoveSaved(pendingPack.id);
                  setConfirmId(null);
                }}
                className="px-3.5 py-2 rounded-[10px] bg-[#E05226] text-xs font-semibold text-[#F5EFE3] cursor-pointer"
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
