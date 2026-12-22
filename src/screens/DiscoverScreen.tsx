import { CheckCircle2, ChevronRight, Sparkles } from 'lucide-react';
import {
  ANIME_COLLECTIONS,
  APP_IDENTITY,
  type AnimeCollection,
  type ThemePackItem,
} from '../data/themes';
import { ShinobiEmblem } from '../components/ShinobiBrand';
import { PosterThemeCard } from '../components/ThemeCards';
import CharacterArtworkSlot from '../components/CharacterArtworkSlot';

/** Mirrors `ui/hub/DiscoverScreen.kt` (Phase 2 multi-anime platform hub). */
export default function DiscoverScreen({
  packs,
  collections = ANIME_COLLECTIONS,
  activePackId,
  savedIds,
  recentIds,
  isDefaultHome,
  onExploreThemes,
  onPreviewHome,
  onOpenPack,
  onOpenCustomize,
  onToggleSave,
  onOpenCollection,
}: {
  packs: ThemePackItem[];
  collections?: AnimeCollection[];
  activePackId: string;
  savedIds: string[];
  recentIds: string[];
  isDefaultHome: boolean;
  onExploreThemes: () => void;
  onPreviewHome: () => void;
  onOpenPack: (id: string) => void;
  onOpenCustomize: () => void;
  onToggleSave: (id: string) => void;
  onOpenCollection: (collectionId: string) => void;
}) {
  const activePack = packs.find((p) => p.id === activePackId) ?? null;
  const savedOrRecentIds = Array.from(new Set([...savedIds, ...recentIds])).filter((id) =>
    packs.some((p) => p.id === id)
  );
  const featuredPacks = savedOrRecentIds
    .map((id) => packs.find((p) => p.id === id))
    .filter((p): p is ThemePackItem => Boolean(p));

  return (
    <div className="flex-1 min-h-0 overflow-y-auto phone-scroll pb-6">
      {/* Brand Hero */}
      <section className="relative overflow-hidden px-4 pt-3 pb-5">
        <div
          className="absolute inset-0 pointer-events-none"
          style={{
            background:
              'radial-gradient(circle at 82% 18%, rgba(224,82,38,0.22) 0%, rgba(240,179,66,0.08) 38%, transparent 70%)',
          }}
        />
        <div className="relative z-10 space-y-3.5">
          <div className="flex items-center gap-2.5">
            <ShinobiEmblem size={30} glow={false} />
            <span className="font-display text-xs font-bold tracking-[0.2em] text-[#F5EFE3]">
              {APP_IDENTITY.name}
            </span>
          </div>

          <div className="space-y-1.5">
            <h1 className="font-display text-[26px] font-bold tracking-tight leading-[1.1] text-[#F5EFE3]">
              {APP_IDENTITY.tagline}
            </h1>
            <p className="text-xs text-[#C7BFB0] leading-relaxed">
              {APP_IDENTITY.heroSubtitle}
            </p>
          </div>

          <div className="flex items-center gap-2.5 pt-0.5">
            <button
              type="button"
              onClick={onExploreThemes}
              className="flex-1 h-10 rounded-[12px] bg-[#E05226] hover:bg-[#EE6235] text-xs font-semibold text-[#F5EFE3] cursor-pointer transition-colors"
            >
              Explore Themes
            </button>
            <button
              type="button"
              onClick={onPreviewHome}
              className="flex-1 h-10 rounded-[12px] border border-[#F0B342]/38 bg-[#151820]/90 hover:bg-[#1C202A] text-xs font-semibold text-[#F5EFE3] cursor-pointer transition-colors"
            >
              Preview Home
            </button>
          </div>
        </div>
      </section>

      <div className="px-4 space-y-6">
        {/* Active Launcher Card */}
        {activePack ? (
          <section className="space-y-2.5">
            <div className="flex items-center justify-between">
              <h2 className="font-display text-sm font-semibold text-[#F5EFE3]">
                Active Launcher
              </h2>
              <span className="inline-flex items-center gap-1 text-[10.5px] font-medium text-[#5FA36E]">
                <CheckCircle2 className="w-3 h-3" />
                {isDefaultHome ? 'Default Home' : 'Preview Mode'}
              </span>
            </div>

            <div
              className="relative overflow-hidden rounded-[20px] border bg-[#151820] h-[146px]"
              style={{ borderColor: `${activePack.secondaryAccent}52` }}
            >
              <CharacterArtworkSlot
                src={activePack.artworkUrls.detailHero}
                alt={activePack.editionTitle}
                character={activePack.character}
                transformation={activePack.transformation}
                expectedFilename={activePack.expectedAssets.detailHero}
                accent={activePack.primaryAccent}
                secondaryAccent={activePack.secondaryAccent}
                variant="banner"
                showLabel={false}
                className="absolute inset-0"
              />
              <div
                className="absolute inset-0"
                style={{
                  background:
                    'linear-gradient(95deg, rgba(9,10,13,0.94) 0%, rgba(9,10,13,0.72) 55%, rgba(9,10,13,0.22) 100%)',
                }}
              />
            <div className="relative z-10 h-full p-4 flex flex-col justify-between">
              <div className="space-y-0.5 max-w-[74%]">
                <div
                  className="text-[10px] font-semibold uppercase tracking-[0.12em]"
                  style={{ color: activePack.secondaryAccent }}
                >
                  {activePack.collectionName}
                </div>
                <div className="font-display text-base font-bold text-[#F5EFE3] leading-tight">
                  {activePack.character}
                </div>
                <div className="text-[11px] text-[#C7BFB0]">{activePack.transformation}</div>
              </div>
              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={onPreviewHome}
                  className="px-3.5 py-1.5 rounded-[10px] text-[11px] font-semibold text-[#F5EFE3] cursor-pointer"
                  style={{ backgroundColor: activePack.primaryAccent }}
                >
                  Preview
                </button>
                <button
                  type="button"
                  onClick={onOpenCustomize}
                  className="px-3.5 py-1.5 rounded-[10px] border border-white/18 bg-[#090A0D]/70 hover:bg-[#1C202A] text-[11px] font-medium text-[#F5EFE3] cursor-pointer"
                >
                  Customize
                </button>
              </div>
            </div>
            </div>
          </section>
        ) : (
          <section className="rounded-[18px] border border-[#E05252]/40 bg-[#E05252]/10 p-4 text-xs text-[#F5EFE3]">
            Active theme <span className="font-mono">{activePackId}</span> is not registered. Open Themes to select an available edition.
          </section>
        )}

        {/* Explore Anime Collections */}
        <section className="space-y-2.5">
          <h2 className="font-display text-sm font-semibold text-[#F5EFE3]">
            Explore Anime Collections
          </h2>
          <div className="space-y-2">
            {collections.map((col) => {
              const interactive = col.isAvailable;
              return (
                <button
                  key={col.id}
                  type="button"
                  disabled={!interactive}
                  onClick={() => interactive && onOpenCollection(col.id)}
                  className={`w-full px-3.5 py-3 rounded-[16px] border flex items-center justify-between gap-3 text-left transition-colors ${
                    interactive
                      ? 'bg-[#151820] border-[#F0B342]/28 hover:border-[#F0B342]/55 cursor-pointer'
                      : 'bg-[#101218]/75 border-white/8 opacity-75 cursor-default'
                  }`}
                >
                  <div className="flex items-center gap-3 min-w-0">
                    <span
                      className="w-9 h-9 rounded-[11px] flex items-center justify-center shrink-0 border"
                      style={{
                        backgroundColor: `${col.accent}1A`,
                        borderColor: `${col.accent}44`,
                      }}
                    >
                      <Sparkles className="w-4 h-4" style={{ color: col.accent }} />
                    </span>
                    <div className="min-w-0">
                      <div className="text-xs font-semibold text-[#F5EFE3] truncate">
                        {col.name}
                      </div>
                      <div className="text-[10.5px] text-[#888277] truncate">
                        {col.subtitle}
                      </div>
                    </div>
                  </div>
                  {interactive ? (
                    <ChevronRight className="w-4 h-4 text-[#F0B342] shrink-0" />
                  ) : (
                    <span className="text-[10px] font-semibold text-[#888277] shrink-0">
                      Coming Soon
                    </span>
                  )}
                </button>
              );
            })}
          </div>
        </section>

        {/* Saved & Recently Viewed */}
        {featuredPacks.length > 0 && (
          <section className="space-y-2.5">
            <h2 className="font-display text-sm font-semibold text-[#F5EFE3]">
              Saved & Recently Viewed
            </h2>
            <div className="grid grid-cols-2 gap-3">
              {featuredPacks.map((pack) => (
                <PosterThemeCard
                  key={pack.id}
                  pack={pack}
                  isActive={pack.id === activePackId}
                  isSaved={savedIds.includes(pack.id)}
                  onOpen={() => onOpenPack(pack.id)}
                  onToggleSave={() => onToggleSave(pack.id)}
                />
              ))}
            </div>
          </section>
        )}
      </div>
    </div>
  );
}
