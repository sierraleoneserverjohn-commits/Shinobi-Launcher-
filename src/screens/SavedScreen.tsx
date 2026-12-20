import { useState } from 'react';
import type { ThemePackItem } from '../data/themes';
import { ShinobiEmblem } from '../components/ShinobiBrand';
import { PosterThemeCard } from '../components/ThemeCards';

export default function SavedScreen({
  savedPacks,
  activeThemeId,
  onExploreThemes,
  onOpenTheme,
  onRemoveSaved,
}: {
  savedPacks: ThemePackItem[];
  activeThemeId: string;
  onExploreThemes: () => void;
  onOpenTheme: (pack: ThemePackItem) => void;
  onRemoveSaved: (id: string) => void;
}) {
  const [confirmRemove, setConfirmRemove] = useState<ThemePackItem | null>(null);

  return (
    <div className="max-w-6xl mx-auto px-5 sm:px-8 pt-5 pb-24 space-y-5">
      <header className="space-y-0.5">
        <h1 className="font-display text-3xl font-bold tracking-tight text-[#F5EFE3]">
          Saved
        </h1>
        {savedPacks.length > 0 && (
          <p className="text-xs text-[#888277]">
            {savedPacks.length} {savedPacks.length === 1 ? 'edition' : 'editions'}
          </p>
        )}
      </header>

      {savedPacks.length === 0 ? (
        <div className="py-24 px-6 flex flex-col items-center text-center gap-4">
          <ShinobiEmblem size={60} glow={false} />
          <div className="space-y-1 max-w-xs">
            <h2 className="font-display text-lg font-semibold text-[#F5EFE3]">
              No saved themes
            </h2>
            <p className="text-sm text-[#888277]">
              Tap the bookmark icon on any character edition to keep it here.
            </p>
          </div>
          <button
            type="button"
            onClick={onExploreThemes}
            className="mt-1 h-12 px-6 rounded-[14px] bg-[#E85A24] hover:bg-[#F06834] text-sm font-semibold text-[#F5EFE3] cursor-pointer"
          >
            Explore Themes
          </button>
        </div>
      ) : (
        <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-3.5 sm:gap-4">
          {savedPacks.map((pack) => (
            <PosterThemeCard
              key={pack.id}
              pack={pack}
              isActive={pack.id === activeThemeId}
              isSaved
              onOpen={() => onOpenTheme(pack)}
              onToggleSave={() => setConfirmRemove(pack)}
            />
          ))}
        </div>
      )}

      {confirmRemove && (
        <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-5">
          <div className="w-full max-w-sm rounded-[20px] border border-white/15 bg-[#1C202A] p-6 space-y-4">
            <h3 className="font-display text-lg font-semibold text-[#F5EFE3]">
              Remove from Saved?
            </h3>
            <p className="text-sm text-[#C7BFB0]">
              Remove {confirmRemove.character} — {confirmRemove.transformation} from your saved collection?
            </p>
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setConfirmRemove(null)}
                className="px-4 py-2 rounded-[10px] text-xs font-medium text-[#C7BFB0] hover:bg-white/5 cursor-pointer"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={() => {
                  onRemoveSaved(confirmRemove.id);
                  setConfirmRemove(null);
                }}
                className="px-4 py-2 rounded-[10px] bg-[#E85A24] text-xs font-semibold text-[#F5EFE3] cursor-pointer"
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
