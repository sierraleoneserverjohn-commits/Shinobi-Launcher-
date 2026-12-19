import { useMemo, useState } from 'react';
import { Bookmark, Search, X } from 'lucide-react';
import {
  type ThemePackItem,
  UPCOMING_EDITIONS,
} from '../data/themes';
import { ShinobiEmblem } from '../components/ShinobiBrand';

type FilterCategory = 'All' | 'Naruto' | 'Installed' | 'Saved';

export default function ThemesScreen({
  packs,
  activeThemeId,
  savedIds,
  onOpenTheme,
  onPreviewTheme,
  onApplyTheme,
  onToggleSave,
}: {
  packs: ThemePackItem[];
  activeThemeId: string;
  savedIds: string[];
  onOpenTheme: (pack: ThemePackItem) => void;
  onPreviewTheme: (pack: ThemePackItem) => void;
  onApplyTheme: (pack: ThemePackItem) => void;
  onToggleSave: (id: string) => void;
}) {
  const [query, setQuery] = useState('');
  const [category, setCategory] = useState<FilterCategory>('All');

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    return packs.filter((p) => {
      const catOk =
        category === 'All' ||
        (category === 'Naruto' && p.character === 'Naruto') ||
        (category === 'Installed' && p.status === 'installed') ||
        (category === 'Saved' && savedIds.includes(p.id));
      const textOk =
        !q ||
        p.character.toLowerCase().includes(q) ||
        p.transformation.toLowerCase().includes(q) ||
        p.description.toLowerCase().includes(q);
      return catOk && textOk;
    });
  }, [packs, savedIds, query, category]);

  const filteredUpcoming = useMemo(() => {
    if (category === 'Installed' || category === 'Saved') return [];
    const q = query.trim().toLowerCase();
    return UPCOMING_EDITIONS.filter((u) => {
      const catOk =
        category === 'All' || (category === 'Naruto' && u.character === 'Naruto');
      const textOk =
        !q ||
        u.character.toLowerCase().includes(q) ||
        u.transformation.toLowerCase().includes(q);
      return catOk && textOk;
    });
  }, [query, category]);

  return (
    <div className="max-w-5xl mx-auto px-5 sm:px-8 pt-6 pb-28 space-y-7">
      <header className="space-y-1">
        <h1 className="font-display text-3xl font-bold tracking-tight text-[#F5EFE3]">
          Themes
        </h1>
        <p className="text-sm text-[#9C9588]">
          Character editions for Shinobi Launcher · Naruto Sage Mode is available now in Version 1
        </p>
      </header>

      {/* Search + Category filter controls */}
      <div className="space-y-3">
        <div className="relative">
          <Search className="w-4 h-4 text-[#D9A648] absolute left-4 top-1/2 -translate-y-1/2" />
          <input
            type="text"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search characters or transformations..."
            className="w-full h-12 rounded-2xl bg-[#12141A] border border-white/10 pl-11 pr-10 text-sm text-[#F5EFE3] placeholder:text-[#7E786E] focus:outline-none focus:border-[#E85A24]"
          />
          {query && (
            <button
              type="button"
              onClick={() => setQuery('')}
              aria-label="Clear search"
              className="absolute right-3 top-1/2 -translate-y-1/2 p-1.5 text-[#9C9588] hover:text-[#F5EFE3] cursor-pointer"
            >
              <X className="w-4 h-4" />
            </button>
          )}
        </div>

        <div className="flex flex-wrap gap-2">
          {(['All', 'Naruto', 'Installed', 'Saved'] as FilterCategory[]).map((cat) => (
            <button
              key={cat}
              type="button"
              onClick={() => setCategory(cat)}
              className={`px-4 py-2 text-xs font-medium rounded-xl transition-colors cursor-pointer min-h-[40px] ${
                category === cat
                  ? 'bg-[#E85A24] text-[#F5EFE3]'
                  : 'bg-[#12141A] text-[#B8B0A2] border border-white/10 hover:text-[#F5EFE3]'
              }`}
            >
              {cat}
            </button>
          ))}
        </div>
      </div>

      {/* Available packs */}
      {filtered.length === 0 && filteredUpcoming.length === 0 ? (
        <div className="py-16 flex flex-col items-center text-center gap-3">
          <ShinobiEmblem size={56} glow={false} />
          <h2 className="font-display text-lg font-semibold text-[#F5EFE3]">
            No matching themes
          </h2>
          <p className="text-sm text-[#8C877E]">
            Try clearing your search or choosing another category.
          </p>
          <button
            type="button"
            onClick={() => {
              setQuery('');
              setCategory('All');
            }}
            className="mt-2 px-5 py-2.5 text-sm font-medium bg-[#E85A24] text-[#F5EFE3] rounded-xl cursor-pointer"
          >
            Reset filters
          </button>
        </div>
      ) : (
        <div className="space-y-10">
          {filtered.length > 0 && (
            <section className="space-y-4">
              <h2 className="text-xs font-medium text-[#D9A648]">
                Available in Version 1
              </h2>
              <div className="grid grid-cols-1 gap-5">
                {filtered.map((pack) => {
                  const isActive = pack.id === activeThemeId;
                  const isSaved = savedIds.includes(pack.id);
                  return (
                    <article
                      key={pack.id}
                      className="rounded-3xl overflow-hidden border border-[#D9A648]/35 bg-[#12141A] grid grid-cols-1 md:grid-cols-12"
                    >
                      <button
                        type="button"
                        onClick={() => onOpenTheme(pack)}
                        className="md:col-span-5 relative h-80 md:h-auto min-h-[280px] overflow-hidden text-left cursor-pointer"
                      >
                        <img
                          src={pack.coverImage}
                          alt={pack.editionTitle}
                          referrerPolicy="no-referrer"
                          className="absolute inset-0 w-full h-full object-cover object-top"
                        />
                        <div
                          className="absolute inset-0 md:hidden"
                          style={{
                            background: 'linear-gradient(180deg, transparent 50%, #12141A 100%)',
                          }}
                        />
                      </button>

                      <div className="md:col-span-7 p-6 sm:p-8 flex flex-col justify-between gap-6">
                        <div className="space-y-3">
                          <div className="flex items-start justify-between gap-3">
                            <div>
                              <div className="text-xs text-[#D9A648]">
                                {isActive ? 'Active · Installed' : 'Available · Built-in'}
                              </div>
                              <h3 className="font-display text-2xl sm:text-3xl font-bold text-[#F5EFE3] mt-0.5">
                                {pack.character} — {pack.transformation}
                              </h3>
                            </div>
                            <button
                              type="button"
                              aria-label={isSaved ? 'Remove from saved' : 'Save theme'}
                              onClick={() => onToggleSave(pack.id)}
                              className="min-w-[44px] min-h-[44px] rounded-xl border border-white/10 bg-[#181B23] hover:bg-[#222631] flex items-center justify-center cursor-pointer"
                            >
                              <Bookmark
                                className={`w-5 h-5 ${
                                  isSaved ? 'text-[#D9A648] fill-[#D9A648]' : 'text-[#F5EFE3]'
                                }`}
                              />
                            </button>
                          </div>

                          <p className="text-sm text-[#C7BFB0] leading-relaxed">
                            {pack.description}
                          </p>

                          <div className="flex items-center gap-2 pt-1">
                            {pack.palette.map((c) => (
                              <span
                                key={c.hex}
                                className="w-7 h-7 rounded-lg border border-white/15"
                                style={{ backgroundColor: c.hex }}
                                title={c.name}
                              />
                            ))}
                          </div>
                        </div>

                        <div className="flex flex-wrap gap-3">
                          <button
                            type="button"
                            onClick={() => onPreviewTheme(pack)}
                            className="flex-1 min-w-[120px] h-12 px-5 rounded-xl border border-white/15 bg-white/5 hover:bg-white/10 text-sm font-medium text-[#F5EFE3] transition-colors cursor-pointer"
                          >
                            Preview
                          </button>
                          <button
                            type="button"
                            onClick={() => onApplyTheme(pack)}
                            className="flex-[1.3] min-w-[140px] h-12 px-5 rounded-xl bg-[#E85A24] hover:bg-[#F06834] text-sm font-semibold text-[#F5EFE3] transition-colors cursor-pointer"
                          >
                            {isActive ? 'Open Active Home' : 'Apply Theme'}
                          </button>
                        </div>
                      </div>
                    </article>
                  );
                })}
              </div>
            </section>
          )}

          {/* Upcoming character editions — distinct dark gradient tiles, non-functional */}
          {filteredUpcoming.length > 0 && (
            <section className="space-y-4">
              <div className="flex items-baseline justify-between gap-2">
                <h2 className="text-xs font-medium text-[#8C877E]">
                  Future Editions (Not yet available)
                </h2>
              </div>
              <div className="grid grid-cols-2 sm:grid-cols-3 gap-4">
                {filteredUpcoming.map((item) => (
                  <div
                    key={item.id}
                    className={`rounded-2xl border border-white/10 bg-gradient-to-b ${item.backdrop} p-5 flex flex-col justify-between min-h-[140px]`}
                  >
                    <div className="flex items-center justify-between">
                      <span
                        className="w-2.5 h-2.5 rounded-full"
                        style={{ backgroundColor: item.accent }}
                        aria-hidden="true"
                      />
                      <span className="text-[11px] text-[#7E786E]">Coming soon</span>
                    </div>
                    <div className="pt-8 space-y-0.5">
                      <div className="font-display text-lg font-semibold text-[#F5EFE3]">
                        {item.character}
                      </div>
                      <div className="text-xs text-[#A8A195]">{item.transformation}</div>
                    </div>
                  </div>
                ))}
              </div>
            </section>
          )}
        </div>
      )}
    </div>
  );
}
