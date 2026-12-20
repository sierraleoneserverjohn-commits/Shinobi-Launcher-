import { Bookmark, CheckCircle2 } from 'lucide-react';
import type { CrestMotif, ThemePackItem, UpcomingEdition } from '../data/themes';
import CharacterArtworkSlot from './CharacterArtworkSlot';

function ElementalCrest({ motif, color }: { motif: CrestMotif; color: string }) {
  switch (motif) {
    case 'orbs':
      return (
        <svg width="64" height="64" viewBox="0 0 68 68" fill="none" aria-hidden="true">
          <circle cx="34" cy="34" r="24" stroke={color} strokeOpacity="0.32" strokeWidth="1.6" />
          <circle cx="34" cy="10" r="3.4" fill={color} fillOpacity="0.85" />
          <circle cx="55" cy="22" r="3.4" fill={color} fillOpacity="0.65" />
          <circle cx="55" cy="46" r="3.4" fill={color} fillOpacity="0.65" />
          <circle cx="34" cy="58" r="3.4" fill={color} fillOpacity="0.85" />
          <circle cx="13" cy="46" r="3.4" fill={color} fillOpacity="0.65" />
          <circle cx="13" cy="22" r="3.4" fill={color} fillOpacity="0.65" />
          <circle cx="34" cy="34" r="8" stroke={color} strokeWidth="1.8" />
        </svg>
      );
    case 'flame':
      return (
        <svg width="64" height="64" viewBox="0 0 68 68" fill="none" aria-hidden="true">
          <path d="M34 12C40 22 50 28 50 40A16 16 0 1 1 18 40C18 30 24 24 28 19C28 24 31 26 31 26C32 20 34 12 34 12Z" stroke={color} strokeWidth="1.8" strokeOpacity="0.8" strokeLinejoin="round" />
          <circle cx="34" cy="41" r="6" stroke={color} strokeWidth="1.5" strokeOpacity="0.45" />
        </svg>
      );
    case 'hex':
      return (
        <svg width="64" height="64" viewBox="0 0 68 68" fill="none" aria-hidden="true">
          <path d="M34 10L55 22V46L34 58L13 46V22L34 10Z" stroke={color} strokeWidth="1.6" strokeOpacity="0.55" />
          <path d="M34 19L47 26.5V41.5L34 49L21 41.5V26.5L34 19Z" stroke={color} strokeWidth="1.5" strokeOpacity="0.85" />
          <circle cx="34" cy="34" r="4" fill={color} fillOpacity="0.7" />
        </svg>
      );
    case 'eye':
      return (
        <svg width="64" height="64" viewBox="0 0 68 68" fill="none" aria-hidden="true">
          <circle cx="34" cy="34" r="21" stroke={color} strokeWidth="1.7" strokeOpacity="0.65" />
          <circle cx="34" cy="34" r="12" stroke={color} strokeWidth="1.5" strokeOpacity="0.4" />
          <circle cx="34" cy="34" r="4.5" fill={color} fillOpacity="0.88" />
          <circle cx="34" cy="22" r="2.6" fill={color} fillOpacity="0.8" />
          <circle cx="44" cy="40" r="2.6" fill={color} fillOpacity="0.8" />
          <circle cx="24" cy="40" r="2.6" fill={color} fillOpacity="0.8" />
        </svg>
      );
    case 'star':
      return (
        <svg width="64" height="64" viewBox="0 0 68 68" fill="none" aria-hidden="true">
          <circle cx="34" cy="34" r="21" stroke={color} strokeWidth="1.6" strokeOpacity="0.55" />
          <path d="M34 14L40 28L54 34L40 40L34 54L28 40L14 34L28 28L34 14Z" stroke={color} strokeWidth="1.6" strokeOpacity="0.82" strokeLinejoin="round" />
          <circle cx="34" cy="34" r="4" fill={color} fillOpacity="0.85" />
        </svg>
      );
    case 'ripple':
      return (
        <svg width="64" height="64" viewBox="0 0 68 68" fill="none" aria-hidden="true">
          <circle cx="34" cy="34" r="24" stroke={color} strokeWidth="1.4" strokeOpacity="0.35" />
          <circle cx="34" cy="34" r="17" stroke={color} strokeWidth="1.5" strokeOpacity="0.55" />
          <circle cx="34" cy="34" r="10" stroke={color} strokeWidth="1.6" strokeOpacity="0.78" />
          <circle cx="34" cy="34" r="3" fill={color} fillOpacity="0.9" />
        </svg>
      );
    case 'wing':
      return (
        <svg width="64" height="64" viewBox="0 0 68 68" fill="none" aria-hidden="true">
          <path d="M12 40C20 24 30 20 34 26C38 20 48 24 56 40C47 36 40 38 34 48C28 38 21 36 12 40Z" stroke={color} strokeWidth="1.7" strokeOpacity="0.78" strokeLinejoin="round" />
          <circle cx="34" cy="33" r="3" fill={color} fillOpacity="0.85" />
        </svg>
      );
    case 'blade':
      return (
        <svg width="64" height="64" viewBox="0 0 68 68" fill="none" aria-hidden="true">
          <path d="M34 10L41 34L34 58L27 34L34 10Z" stroke={color} strokeWidth="1.6" strokeOpacity="0.82" strokeLinejoin="round" />
          <path d="M14 34L34 29L54 34L34 39L14 34Z" stroke={color} strokeWidth="1.5" strokeOpacity="0.48" strokeLinejoin="round" />
        </svg>
      );
    case 'bolt':
      return (
        <svg width="64" height="64" viewBox="0 0 68 68" fill="none" aria-hidden="true">
          <path d="M38 10L20 37H33L29 58L48 30H35L38 10Z" stroke={color} strokeWidth="1.7" strokeOpacity="0.85" strokeLinejoin="round" />
          <circle cx="34" cy="34" r="24" stroke={color} strokeWidth="1.2" strokeOpacity="0.24" />
        </svg>
      );
    case 'fang':
      return (
        <svg width="64" height="64" viewBox="0 0 68 68" fill="none" aria-hidden="true">
          <path d="M16 48L34 14L52 48" stroke={color} strokeWidth="1.7" strokeOpacity="0.75" strokeLinecap="round" strokeLinejoin="round" />
          <path d="M22 36L46 36" stroke={color} strokeWidth="1.5" strokeOpacity="0.55" strokeLinecap="round" />
          <path d="M26 26L42 46" stroke={color} strokeWidth="1.4" strokeOpacity="0.45" strokeLinecap="round" />
        </svg>
      );
  }
}

export function PosterThemeCard({
  pack,
  isActive,
  isSaved,
  onOpen,
  onToggleSave,
  artworkOverride,
  expectedFilenameOverride,
  className = '',
}: {
  pack: ThemePackItem;
  isActive: boolean;
  isSaved: boolean;
  onOpen: () => void;
  onToggleSave: () => void;
  artworkOverride?: string | null;
  expectedFilenameOverride?: string;
  className?: string;
}) {
  return (
    <article
      className={`group relative aspect-[3/4] rounded-[22px] overflow-hidden bg-[#151820] border transition-colors duration-200 ${
        isActive ? 'border-[#D9A648]/45' : 'border-white/10 hover:border-white/25'
      } ${className}`}
    >
      <button
        type="button"
        onClick={onOpen}
        className="absolute inset-0 w-full h-full text-left cursor-pointer focus-visible:outline-none"
      >
        <CharacterArtworkSlot
          src={artworkOverride ?? pack.artworkUrls.coverPortrait}
          alt={pack.editionTitle}
          character={pack.character}
          transformation={pack.transformation}
          expectedFilename={expectedFilenameOverride ?? pack.expectedAssets.coverPortrait}
          variant="portrait"
          className="absolute inset-0"
        />
        <div
          className="absolute inset-0 pointer-events-none"
          style={{
            background:
              'linear-gradient(180deg, rgba(9,10,13,0.42) 0%, rgba(9,10,13,0.02) 34%, rgba(9,10,13,0.52) 68%, rgba(9,10,13,0.96) 100%)',
          }}
        />
        <div className="absolute top-3 left-3 flex items-center gap-1 text-[11px] font-medium text-[#F5EFE3]">
          {isActive && <CheckCircle2 className="w-3.5 h-3.5 text-[#5FA36E]" />}
          <span>{isActive ? 'Active' : 'Installed'}</span>
        </div>
        <div className="absolute bottom-3 left-3 right-3 space-y-0.5">
          <div className="font-display text-base font-bold leading-tight text-[#F5EFE3] truncate">
            {pack.character}
          </div>
          <div className="text-xs font-medium text-[#D9A648] truncate">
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
        className="absolute top-2.5 right-2.5 z-10 w-9 h-9 rounded-full bg-black/50 hover:bg-black/75 backdrop-blur-md flex items-center justify-center cursor-pointer transition-colors"
      >
        <Bookmark
          className={`w-4 h-4 ${
            isSaved ? 'text-[#D9A648] fill-[#D9A648]' : 'text-[#F5EFE3]'
          }`}
        />
      </button>
    </article>
  );
}

export function UpcomingCrestCard({
  item,
  className = '',
}: {
  item: UpcomingEdition;
  className?: string;
}) {
  return (
    <div
      className={`relative aspect-[3/4] rounded-[22px] overflow-hidden border border-white/10 p-3.5 flex flex-col justify-between ${className}`}
      style={{
        background: `linear-gradient(180deg, ${item.surfaceTop} 0%, #101218 58%, #090A0D 100%)`,
      }}
    >
      {item.artworkUrl ? (
        <>
          <img
            src={item.artworkUrl}
            alt={`${item.character} — ${item.transformation}`}
            referrerPolicy="no-referrer"
            className="absolute inset-0 w-full h-full object-cover object-top"
          />
          <div
            className="absolute inset-0"
            style={{
              background:
                'linear-gradient(180deg, rgba(9,10,13,0.42) 0%, rgba(9,10,13,0.06) 38%, rgba(9,10,13,0.95) 100%)',
            }}
          />
        </>
      ) : null}

      <div className="relative z-10 flex items-center justify-between gap-2">
        <span className="text-[10px] font-medium text-[#9C9588]">Planned</span>
        {!item.artworkUrl && (
          <span className="text-[10px] text-[#888277]">No art yet</span>
        )}
      </div>

      {!item.artworkUrl && (
        <div className="relative z-10 flex flex-col items-center justify-center py-2 gap-1.5">
          <ElementalCrest motif={item.motif} color={item.accent} />
          <span className="text-[9px] font-mono text-[#7D776C] truncate max-w-full">
            {item.expectedDirectory}
          </span>
        </div>
      )}

      <div className="relative z-10 space-y-0.5">
        <div className="font-display text-sm sm:text-base font-semibold leading-tight text-[#F5EFE3] truncate">
          {item.character}
        </div>
        <div
          className="text-[11px] font-medium truncate"
          style={{ color: item.accent }}
        >
          {item.transformation}
        </div>
      </div>
    </div>
  );
}
