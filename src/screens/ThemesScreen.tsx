import { useEffect, useMemo, useState } from 'react';
import { Bookmark, CheckCircle2, Eye, Search, Sparkles, X } from 'lucide-react';
import {
  ANIME_COLLECTIONS,
  type AnimeCollection,
  type ThemePackItem,
} from '../data/themes';
import CharacterArtworkSlot from '../components/CharacterArtworkSlot';

/**
 * Mirrors `ui/hub/ThemesScreen.kt` — Dynamically derives anime collections,
 * filter chips, and cards strictly from the single-source ThemePackRegistry.
 */
export default function ThemesScreen({
  packs,
  collections = ANIME_COLLECTIONS,
  initialFilter = 'all',
  activePackId,
  savedIds,
  onOpenPack,
  onPreviewPack,
  onToggleSave,
}: {
  packs: ThemePackItem[];
  collections?: AnimeCollection[];
  initialFilter?: string;
  activePackId: string;
  savedIds: string[];
  onOpenPack: (id: string) => void;
  onPreviewPack: (id: string) => void;
  onToggleSave: (id: string) => void;
}) {
  const [query, setQuery] = useState('');
  const [filter, setFilter] = useState<string>(initialFilter);

  useEffect(() => {
    setFilter(initialFilter);
  }, [initialFilter]);

  const filterChips = useMemo(() => {
    const availableCollections = collections.filter((c) => c.isAvailable);
    const chips: Array<{ id: string; label: string }> = [{ id: 'all', label: 'All' }];
    for (const col of availableCollections) {
      chips.push({ id: `col:${col.id}`, label: col.name });
    }
    chips.push({ id: 'active', label: 'Active' });
    chips.push({ id: 'saved', label: 'Saved' });
    return chips;
  }, [collections]);

  const filteredPacks = useMemo(() => {
    const q = query.trim().toLowerCase();
    return packs.filter((p) => {
      if (filter.startsWith('col:')) {
        const colId = filter.slice(4);
        if (p.collectionId.toLowerCase() !== colId.toLowerCase()) return false;
      } else if (filter === 'active' && p.id !== activePackId) {
        return false;
      } else if (filter === 'saved' && !savedIds.includes(p.id)) {
        return false;
      }

      if (
        q &&
        !p.character.toLowerCase().includes(q) &&
        !p.transformation.toLowerCase().includes(q) &&
        !p.collectionName.toLowerCase().includes(q) &&
        !p.editionTitle.toLowerCase().includes(q) &&
        !p.tagline.toLowerCase().includes(q) &&
        !p.id.toLowerCase().includes(q)
      ) {
        return false;
      }
      return true;
    });
  }, [activePackId, filter, packs, query, savedIds]);

  return (
    <div className="flex-1 min-h-0 overflow-y-auto phone-scroll px-4 pt-3 pb-6 space-y-4">
      <header className="space-y-1">
        <h1 className="font-display text-2xl font-bold tracking-tight text-[#F5EFE3]">
          Themes
        </h1>
        <p className="text-xs text-[#888277]">
          Browse curated anime launcher collections
        </p>
      </header>

      {/* Search */}
      <div className="flex items-center gap-2 h-10 px-3 rounded-[13px] bg-[#151820] border border-white/10 focus-within:border-[#F0B342]/45">
        <Search className="w-4 h-4 text-[#888277] shrink-0" />
        <input
          type="text"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          placeholder="Search collections or themes..."
          className="flex-1 min-w-0 bg-transparent text-xs text-[#F5EFE3] placeholder:text-[#888277] focus:outline-none"
        />
        {query && (
          <button
            type="button"
            aria-label="Clear search"
            onClick={() => setQuery('')}
            className="text-[#888277] hover:text-[#F5EFE3] cursor-pointer"
          >
            <X className="w-3.5 h-3.5" />
          </button>
        )}
      </div>

      {/* Dynamic Collection Filter Chips */}
      <div className="flex items-center gap-1.5 overflow-x-auto phone-scroll pb-0.5">
        {filterChips.map(({ id, label }) => (
          <button
            key={id}
            type="button"
            onClick={() => setFilter(id)}
            className={`px-3.5 py-1.5 rounded-full text-[11px] font-medium whitespace-nowrap cursor-pointer transition-colors ${
              filter === id
                ? 'bg-[#E05226] text-[#F5EFE3]'
                : 'bg-[#151820] text-[#C7BFB0] hover:text-[#F5EFE3]'
            }`}
          >
            {label}
          </button>
        ))}
      </div>

      {/* Collection Cards */}
      {filteredPacks.length === 0 ? (
        <div className="py-12 text-center space-y-1.5">
          <p className="text-xs font-semibold text-[#F5EFE3]">No matching themes</p>
          <p className="text-[11px] text-[#888277]">Try clearing your search or filter.</p>
        </div>
      ) : (
        <div className="space-y-3.5">
          {filteredPacks.map((pack) => {
            const isActive = pack.id === activePackId;
            const isSaved = savedIds.includes(pack.id);
            return (
              <article
                key={pack.id}
                className="relative overflow-hidden rounded-[22px] border bg-[#151820]"
                style={{ borderColor: `${pack.secondaryAccent}4D` }}
              >
                <div className="relative h-[196px]">
                  <CharacterArtworkSlot
                    src={pack.artworkUrls.discoverHero}
                    alt={pack.editionTitle}
                    character={pack.character}
                    transformation={pack.transformation}
                    expectedFilename={pack.expectedAssets.discoverHero}
                    accent={pack.primaryAccent}
                    secondaryAccent={pack.secondaryAccent}
                    variant="banner"
                    className="absolute inset-0"
                  />
                  <div
                    className="absolute inset-0 pointer-events-none"
                    style={{
                      background:
                        'linear-gradient(180deg, rgba(9,10,13,0.4) 0%, rgba(9,10,13,0.12) 38%, rgba(9,10,13,0.94) 100%)',
                    }}
                  />
                  <div className="absolute top-3 left-3 flex items-center gap-1.5 text-[10.5px] font-semibold">
                    {isActive && <CheckCircle2 className="w-3.5 h-3.5 text-[#5FA36E]" />}
                    <span
                      style={{ color: isActive ? '#5FA36E' : pack.secondaryAccent }}
                    >
                      {isActive ? 'Active Collection' : 'Built-in'}
                    </span>
                  </div>
                  <button
                    type="button"
                    aria-label={isSaved ? 'Remove from saved' : 'Save theme'}
                    onClick={() => onToggleSave(pack.id)}
                    className="absolute top-2.5 right-2.5 w-8 h-8 rounded-full bg-black/55 hover:bg-black/80 backdrop-blur-md flex items-center justify-center cursor-pointer"
                  >
                    <Bookmark
                      className={`w-3.5 h-3.5 ${
                        isSaved ? 'text-[#F0B342] fill-[#F0B342]' : 'text-[#F5EFE3]'
                      }`}
                    />
                  </button>
                  <div className="absolute bottom-3 left-3.5 right-3.5 space-y-0.5">
                    <div
                      className="text-[10px] font-semibold uppercase tracking-[0.12em]"
                      style={{ color: pack.secondaryAccent }}
                    >
                      {pack.collectionName}
                    </div>
                    <h2 className="font-display text-lg font-bold text-[#F5EFE3] leading-tight">
                      {pack.character} · {pack.transformation}
                    </h2>
                    <p className="text-[11px] text-[#C7BFB0] line-clamp-1">
                      {pack.tagline}
                    </p>
                  </div>
                </div>
                <div className="p-3 flex items-center gap-2 bg-[#101218]">
                  <button
                    type="button"
                    onClick={() => onPreviewPack(pack.id)}
                    className="flex-1 h-9 rounded-[11px] text-xs font-semibold text-[#F5EFE3] inline-flex items-center justify-center gap-1.5 cursor-pointer"
                    style={{
                      backgroundColor: pack.primaryAccent,
                      color: pack.id === 'minato_yellow_flash' ? '#080A10' : '#F5EFE3',
                    }}
                  >
                    <Eye className="w-3.5 h-3.5" />
                    Preview
                  </button>
                  <button
                    type="button"
                    onClick={() => onOpenPack(pack.id)}
                    className="flex-1 h-9 rounded-[11px] border border-white/14 bg-white/5 hover:bg-white/10 text-xs font-medium text-[#F5EFE3] cursor-pointer"
                  >
                    Details
                  </button>
                </div>
              </article>
            );
          })}
        </div>
      )}

      {/* Honest Coming Soon Footer */}
      <div className="rounded-[18px] border border-white/8 bg-[#101218]/80 px-4 py-4 flex items-start gap-3">
        <span className="w-8 h-8 rounded-[10px] bg-[#D9A648]/12 border border-[#D9A648]/25 flex items-center justify-center shrink-0">
          <Sparkles className="w-4 h-4 text-[#D9A648]" />
        </span>
        <div className="space-y-0.5">
          <div className="text-xs font-semibold text-[#F5EFE3]">
            More Anime Collections Coming Soon
          </div>
          <p className="text-[11px] text-[#888277] leading-relaxed">
            Additional anime theme packs registered in ThemePackRegistry.kt appear here automatically.
          </p>
        </div>
      </div>
    </div>
  );
}
