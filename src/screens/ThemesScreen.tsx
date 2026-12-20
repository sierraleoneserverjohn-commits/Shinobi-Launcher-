import { useEffect, useMemo, useRef, useState } from 'react';
import { Search, X } from 'lucide-react';
import {
  type ThemePackItem,
  UPCOMING_EDITIONS,
} from '../data/themes';
import { ShinobiEmblem } from '../components/ShinobiBrand';
import { PosterThemeCard, UpcomingCrestCard } from '../components/ThemeCards';

type FilterCategory = 'All' | 'Naruto' | 'Uchiha' | 'Legacy' | 'Installed' | 'Saved';

const CATEGORIES: FilterCategory[] = ['All', 'Naruto', 'Uchiha', 'Legacy', 'Installed', 'Saved'];

export default function ThemesScreen({
  packs,
  activeThemeId,
  savedIds,
  autoFocusSearch = false,
  onSearchFocusedConsumed,
  onOpenTheme,
  onToggleSave,
}: {
  packs: ThemePackItem[];
  activeThemeId: string;
  savedIds: string[];
  autoFocusSearch?: boolean;
  onSearchFocusedConsumed?: () => void;
  onOpenTheme: (pack: ThemePackItem) => void;
  onToggleSave: (id: string) => void;
}) {
  const [query, setQuery] = useState('');
  const [category, setCategory] = useState<FilterCategory>('All');
  const searchInputRef = useRef<HTMLInputElement>(null);

  useEffect(() => {
    if (autoFocusSearch) {
      searchInputRef.current?.focus();
      onSearchFocusedConsumed?.();
    }
  }, [autoFocusSearch, onSearchFocusedConsumed]);

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    return packs.filter((p) => {
      const catOk =
        category === 'All' ||
        category === 'Installed' ||
        (category === 'Naruto' && p.character === 'Naruto') ||
        (category === 'Saved' && savedIds.includes(p.id));
      const textOk =
        !q ||
        p.character.toLowerCase().includes(q) ||
        p.transformation.toLowerCase().includes(q);
      return catOk && textOk;
    });
  }, [packs, savedIds, query, category]);

  const filteredUpcoming = useMemo(() => {
    if (category === 'Installed' || category === 'Saved') return [];
    const q = query.trim().toLowerCase();
    return UPCOMING_EDITIONS.filter((u) => {
      const catOk = category === 'All' || u.category === category;
      const textOk =
        !q ||
        u.character.toLowerCase().includes(q) ||
        u.transformation.toLowerCase().includes(q);
      return catOk && textOk;
    });
  }, [query, category]);

  return (
    <div className="max-w-6xl mx-auto pt-5 pb-24 space-y-5">
      <header className="px-5 sm:px-8 space-y-3.5">
        <h1 className="font-display text-3xl font-bold tracking-tight text-[#F5EFE3]">
          Themes
        </h1>

        <div className="relative">
          <Search className="w-4 h-4 text-[#D9A648] absolute left-4 top-1/2 -translate-y-1/2" />
          <input
            ref={searchInputRef}
            type="text"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search characters..."
            className="w-full h-11 rounded-[14px] bg-[#151820] border border-white/10 pl-11 pr-10 text-sm text-[#F5EFE3] placeholder:text-[#888277] focus:outline-none focus:border-[#E85A24]"
          />
          {query && (
            <button
              type="button"
              onClick={() => setQuery('')}
              aria-label="Clear search"
              className="absolute right-2.5 top-1/2 -translate-y-1/2 p-1.5 text-[#9C9588] hover:text-[#F5EFE3] cursor-pointer"
            >
              <X className="w-4 h-4" />
            </button>
          )}
        </div>
      </header>

      {/* Horizontally scrolling category chips */}
      <div className="flex gap-2 overflow-x-auto px-5 sm:px-8 pb-1 [scrollbar-width:none] [&::-webkit-scrollbar]:hidden">
        {CATEGORIES.map((cat) => (
          <button
            key={cat}
            type="button"
            onClick={() => setCategory(cat)}
            className={`px-4 h-9 text-xs font-medium rounded-[10px] shrink-0 whitespace-nowrap transition-colors cursor-pointer ${
              category === cat
                ? 'bg-[#E85A24] text-[#F5EFE3]'
                : 'bg-[#151820] text-[#C7BFB0] border border-white/10 hover:text-[#F5EFE3]'
            }`}
          >
            {cat}
          </button>
        ))}
      </div>

      {/* Responsive two-column portrait gallery on mobile, scales cleanly on desktop */}
      {filtered.length === 0 && filteredUpcoming.length === 0 ? (
        <div className="py-20 px-6 flex flex-col items-center text-center gap-3">
          <ShinobiEmblem size={54} glow={false} />
          <h2 className="font-display text-lg font-semibold text-[#F5EFE3]">
            No matching themes
          </h2>
          <p className="text-sm text-[#888277]">
            Clear your search or choose another category.
          </p>
          <button
            type="button"
            onClick={() => {
              setQuery('');
              setCategory('All');
            }}
            className="mt-1 h-11 px-5 text-sm font-medium bg-[#E85A24] text-[#F5EFE3] rounded-[12px] cursor-pointer"
          >
            Reset filters
          </button>
        </div>
      ) : (
        <div className="px-5 sm:px-8 grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-3.5 sm:gap-4">
          {filtered.map((pack) => (
            <PosterThemeCard
              key={pack.id}
              pack={pack}
              isActive={pack.id === activeThemeId}
              isSaved={savedIds.includes(pack.id)}
              onOpen={() => onOpenTheme(pack)}
              onToggleSave={() => onToggleSave(pack.id)}
            />
          ))}
          {filteredUpcoming.map((item) => (
            <UpcomingCrestCard key={item.id} item={item} />
          ))}
        </div>
      )}
    </div>
  );
}
