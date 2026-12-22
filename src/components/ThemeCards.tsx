import { Bookmark, CheckCircle2 } from 'lucide-react';
import type { ThemePackItem } from '../data/themes';
import CharacterArtworkSlot from './CharacterArtworkSlot';

/**
 * Mirrors native `ThemePackCard` inside `ThemesScreen.kt` / `SavedScreen.kt`.
 * Displays real collection artwork, active status, collection name, and save toggle.
 */
export function PosterThemeCard({
  pack,
  isActive,
  isSaved,
  onOpen,
  onToggleSave,
  className = '',
}: {
  pack: ThemePackItem;
  isActive: boolean;
  isSaved: boolean;
  onOpen: () => void;
  onToggleSave: () => void;
  className?: string;
}) {
  return (
    <article
      className={`group relative aspect-[3/4] rounded-[20px] overflow-hidden bg-[#151820] border transition-colors duration-200 ${
        isActive ? 'border-[#D9A648]/48' : 'border-white/10 hover:border-white/25'
      } ${className}`}
      style={{
        backgroundImage: `radial-gradient(circle at 50% 35%, ${pack.primaryAccent}33 0%, ${pack.secondaryAccent}16 40%, ${pack.paletteTokens.backgroundDeep} 82%)`,
      }}
    >
      <button
        type="button"
        onClick={onOpen}
        className="absolute inset-0 w-full h-full text-left cursor-pointer focus-visible:outline-none"
      >
        <CharacterArtworkSlot
          src={pack.artworkUrls.coverPortrait}
          alt={pack.editionTitle}
          character={pack.character}
          transformation={pack.transformation}
          expectedFilename={pack.expectedAssets.coverPortrait}
          accent={pack.primaryAccent}
          secondaryAccent={pack.secondaryAccent}
          variant="portrait"
          className="absolute inset-0"
        />
        <div
          className="absolute inset-0 pointer-events-none"
          style={{
            background:
              'linear-gradient(180deg, rgba(9,10,13,0.48) 0%, rgba(9,10,13,0.04) 36%, rgba(9,10,13,0.56) 68%, rgba(9,10,13,0.96) 100%)',
          }}
        />
        <div className="absolute top-2.5 left-2.5 flex items-center gap-1 text-[10px] font-semibold text-[#F5EFE3]">
          {isActive && <CheckCircle2 className="w-3 h-3 text-[#5FA36E]" />}
          <span>{isActive ? 'Active' : 'Built-in'}</span>
        </div>
        <div className="absolute bottom-2.5 left-2.5 right-2.5 space-y-0.5">
          <div className="text-[9.5px] font-medium uppercase tracking-[0.08em] text-[#C7BFB0] truncate">
            {pack.collectionName}
          </div>
          <div className="font-display text-sm font-bold leading-tight text-[#F5EFE3] truncate">
            {pack.character}
          </div>
          <div className="text-[11px] font-medium text-[#D9A648] truncate">
            {pack.transformation}
          </div>
        </div>
      </button>

      <button
        type="button"
        aria-label={isSaved ? 'Remove from saved' : 'Save theme'}
        onClick={(e) => {
          e.stopPropagation();
          onToggleSave();
        }}
        className="absolute top-2 right-2 z-10 w-8 h-8 rounded-full bg-black/55 hover:bg-black/80 backdrop-blur-md flex items-center justify-center cursor-pointer transition-colors"
      >
        <Bookmark
          className={`w-3.5 h-3.5 ${
            isSaved ? 'text-[#D9A648] fill-[#D9A648]' : 'text-[#F5EFE3]'
          }`}
        />
      </button>
    </article>
  );
}
