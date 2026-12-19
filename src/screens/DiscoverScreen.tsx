import { Bookmark, ChevronRight, Play } from 'lucide-react';
import {
  MEDIA_ASSETS,
  type ThemePackItem,
  UPCOMING_EDITIONS,
} from '../data/themes';
import { ShinobiWordmark } from '../components/ShinobiBrand';

export default function DiscoverScreen({
  featuredPack,
  recentlyViewed,
  savedIds,
  onExploreThemes,
  onOpenTheme,
  onToggleSave,
  onOpenLauncherHome,
}: {
  featuredPack: ThemePackItem;
  recentlyViewed: ThemePackItem[];
  savedIds: string[];
  onExploreThemes: () => void;
  onOpenTheme: (pack: ThemePackItem) => void;
  onToggleSave: (id: string) => void;
  onOpenLauncherHome: () => void;
}) {
  const isSaved = savedIds.includes(featuredPack.id);

  return (
    <div className="pb-28">
      {/* Cinematic full-width hero */}
      <section className="relative w-full h-[460px] sm:h-[520px] overflow-hidden bg-[#090A0D]">
        <img
          src={MEDIA_ASSETS.heroDiscover}
          alt="Hidden mountain valley at twilight with a lone shinobi silhouette"
          referrerPolicy="no-referrer"
          className="absolute inset-0 w-full h-full object-cover object-center"
        />
        <div
          className="absolute inset-0"
          style={{
            background:
              'linear-gradient(180deg, rgba(9,10,13,0.72) 0%, rgba(9,10,13,0.18) 38%, rgba(9,10,13,0.72) 78%, #090A0D 100%)',
          }}
        />

        <div className="relative z-10 h-full max-w-5xl mx-auto px-5 sm:px-8 pt-6 pb-10 flex flex-col justify-between">
          <div className="flex items-center justify-between">
            <ShinobiWordmark emblemSize={34} horizontal />
            <button
              type="button"
              onClick={onOpenLauncherHome}
              className="inline-flex items-center gap-1.5 px-3.5 py-2 text-xs font-medium text-[#F5EFE3] bg-black/45 hover:bg-black/65 border border-white/15 backdrop-blur-md rounded-xl transition-colors cursor-pointer whitespace-nowrap"
            >
              <Play className="w-3.5 h-3.5 text-[#D9A648]" />
              Home Preview
            </button>
          </div>

          <div className="max-w-xl space-y-4">
            <p className="text-xs font-medium tracking-[0.14em] text-[#D9A648]">
              Version 1 · Sage Mode Edition
            </p>
            <h1 className="font-display text-4xl sm:text-5xl font-bold tracking-tight text-[#F5EFE3] leading-[1.06] [text-wrap:balance]">
              Awaken Your Shinobi World.
            </h1>
            <p className="text-sm sm:text-[15px] text-[#D4CCC0] leading-relaxed">
              Transform your phone into a focused dark anime launcher with bespoke character editions, custom ninja emblems, and smooth low-drain motion.
            </p>
            <div className="flex flex-wrap items-center gap-3 pt-1">
              <button
                type="button"
                onClick={onExploreThemes}
                className="px-6 py-3 text-sm font-semibold bg-[#E85A24] hover:bg-[#F06834] text-[#F5EFE3] rounded-xl transition-colors cursor-pointer min-h-[44px]"
              >
                Explore Themes
              </button>
              <button
                type="button"
                onClick={() => onOpenTheme(featuredPack)}
                className="px-5 py-3 text-sm font-medium bg-white/10 hover:bg-white/15 border border-white/15 backdrop-blur-md text-[#F5EFE3] rounded-xl transition-colors cursor-pointer min-h-[44px]"
              >
                View Sage Mode
              </button>
            </div>
          </div>
        </div>
      </section>

      <div className="max-w-5xl mx-auto px-5 sm:px-8 space-y-12 mt-4">
        {/* Featured Theme Section */}
        <section className="space-y-4">
          <div className="flex items-center justify-between">
            <h2 className="font-display text-xl sm:text-2xl font-semibold text-[#F5EFE3]">
              Featured Edition
            </h2>
            <button
              type="button"
              onClick={onExploreThemes}
              className="inline-flex items-center gap-1 text-xs font-medium text-[#D9A648] hover:text-[#F0C26C] cursor-pointer"
            >
              All themes
              <ChevronRight className="w-4 h-4" />
            </button>
          </div>

          <div
            onClick={() => onOpenTheme(featuredPack)}
            role="button"
            tabIndex={0}
            onKeyDown={(e) => {
              if (e.key === 'Enter' || e.key === ' ') onOpenTheme(featuredPack);
            }}
            className="group relative rounded-3xl overflow-hidden border border-[#D9A648]/30 bg-[#12141A] grid grid-cols-1 md:grid-cols-12 cursor-pointer transition-colors hover:border-[#E85A24]/60"
          >
            <div className="md:col-span-5 relative h-72 md:h-auto min-h-[260px] overflow-hidden">
              <img
                src={featuredPack.coverImage}
                alt={featuredPack.editionTitle}
                referrerPolicy="no-referrer"
                className="absolute inset-0 w-full h-full object-cover object-top transition-transform duration-500 group-hover:scale-[1.03]"
              />
              <div
                className="absolute inset-0 md:hidden"
                style={{
                  background: 'linear-gradient(180deg, transparent 45%, #12141A 100%)',
                }}
              />
            </div>

            <div className="md:col-span-7 p-6 sm:p-8 flex flex-col justify-between gap-6">
              <div className="space-y-3">
                <div className="flex items-start justify-between gap-4">
                  <div className="space-y-1">
                    <div className="text-xs text-[#D9A648]">
                      Active · Built-in · Version 1
                    </div>
                    <h3 className="font-display text-2xl sm:text-3xl font-bold text-[#F5EFE3]">
                      {featuredPack.character} — {featuredPack.transformation}
                    </h3>
                  </div>
                  <button
                    type="button"
                    aria-label={isSaved ? 'Remove from saved' : 'Save theme'}
                    onClick={(e) => {
                      e.stopPropagation();
                      onToggleSave(featuredPack.id);
                    }}
                    className="min-w-[44px] min-h-[44px] rounded-xl border border-white/10 bg-[#181B23] hover:bg-[#222631] flex items-center justify-center cursor-pointer transition-colors"
                  >
                    <Bookmark
                      className={`w-5 h-5 ${
                        isSaved ? 'text-[#D9A648] fill-[#D9A648]' : 'text-[#F5EFE3]'
                      }`}
                    />
                  </button>
                </div>

                <p className="text-sm text-[#C7BFB0] leading-relaxed">
                  {featuredPack.description}
                </p>

                <div className="flex items-center gap-2 pt-2">
                  {featuredPack.palette.map((c) => (
                    <span
                      key={c.hex}
                      title={c.name}
                      className="w-7 h-7 rounded-lg border border-white/15"
                      style={{ backgroundColor: c.hex }}
                    />
                  ))}
                </div>
              </div>

              <div className="flex items-center justify-between pt-4 border-t border-white/10">
                <span className="text-xs text-[#9C9588]">{featuredPack.tagline}</span>
                <span className="text-xs font-semibold text-[#E85A24] inline-flex items-center gap-1">
                  Open edition
                  <ChevronRight className="w-4 h-4" />
                </span>
              </div>
            </div>
          </div>
        </section>

        {/* New Releases & Highlight Split */}
        <section className="grid grid-cols-1 md:grid-cols-2 gap-6 items-stretch">
          <div className="space-y-3 flex flex-col">
            <h2 className="font-display text-xl font-semibold text-[#F5EFE3]">
              New Releases
            </h2>
            <button
              type="button"
              onClick={() => onOpenTheme(featuredPack)}
              className="group relative flex-1 min-h-[220px] rounded-2xl overflow-hidden border border-white/10 text-left cursor-pointer"
            >
              <img
                src={MEDIA_ASSETS.summoningScroll}
                alt="Crimson and gold summoning scroll resting on volcanic stone"
                referrerPolicy="no-referrer"
                className="absolute inset-0 w-full h-full object-cover transition-transform duration-500 group-hover:scale-[1.04]"
              />
              <div
                className="absolute inset-0"
                style={{
                  background:
                    'linear-gradient(180deg, rgba(9,10,13,0.18) 0%, rgba(9,10,13,0.88) 100%)',
                }}
              />
              <div className="relative z-10 h-full p-6 flex flex-col justify-end gap-1">
                <span className="text-xs text-[#D9A648]">Just Released · V1.0</span>
                <span className="font-display text-xl font-bold text-[#F5EFE3]">
                  Sage Mode Collection
                </span>
                <span className="text-xs text-[#C7BFB0]">
                  Custom clock, glass dock, and 7 unique vector emblems
                </span>
              </div>
            </button>
          </div>

          <div className="space-y-3 flex flex-col">
            <h2 className="font-display text-xl font-semibold text-[#F5EFE3]">
              Atmosphere Showcase
            </h2>
            <button
              type="button"
              onClick={onOpenLauncherHome}
              className="group relative flex-1 min-h-[220px] rounded-2xl overflow-hidden border border-white/10 text-left cursor-pointer"
            >
              <img
                src={MEDIA_ASSETS.valleyDusk}
                alt="Misty canyon bridge at dusk with golden floating motes"
                referrerPolicy="no-referrer"
                className="absolute inset-0 w-full h-full object-cover transition-transform duration-500 group-hover:scale-[1.04]"
              />
              <div
                className="absolute inset-0"
                style={{
                  background:
                    'linear-gradient(180deg, rgba(9,10,13,0.18) 0%, rgba(9,10,13,0.88) 100%)',
                }}
              />
              <div className="relative z-10 h-full p-6 flex flex-col justify-end gap-1">
                <span className="text-xs text-[#D9A648]">Interactive Experience</span>
                <span className="font-display text-xl font-bold text-[#F5EFE3]">
                  Preview Active Home Screen
                </span>
                <span className="text-xs text-[#C7BFB0]">
                  Test clock styles, media bar, shortcuts, and app drawer
                </span>
              </div>
            </button>
          </div>
        </section>

        {/* Popular Shinobi */}
        <section className="space-y-4">
          <div className="flex items-baseline justify-between gap-4">
            <h2 className="font-display text-xl sm:text-2xl font-semibold text-[#F5EFE3]">
              Popular Shinobi
            </h2>
            <span className="text-xs text-[#8C877E]">Upcoming editions</span>
          </div>

          <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-3.5">
            {UPCOMING_EDITIONS.slice(0, 4).map((item) => (
              <div
                key={item.id}
                className={`rounded-2xl border border-white/10 bg-gradient-to-b ${item.backdrop} p-4 flex flex-col justify-between min-h-[132px]`}
              >
                <div className="flex items-center justify-between">
                  <span
                    className="w-2.5 h-2.5 rounded-full"
                    style={{ backgroundColor: item.accent }}
                    aria-hidden="true"
                  />
                  <span className="text-[11px] text-[#8C877E]">Upcoming</span>
                </div>
                <div className="space-y-0.5 pt-6">
                  <div className="font-display text-base font-semibold text-[#F5EFE3]">
                    {item.character}
                  </div>
                  <div className="text-xs text-[#A8A195]">{item.transformation}</div>
                </div>
              </div>
            ))}
          </div>
        </section>

        {/* Recently Viewed */}
        <section className="space-y-3">
          <h2 className="font-display text-xl font-semibold text-[#F5EFE3]">
            Recently Viewed
          </h2>
          {recentlyViewed.length === 0 ? (
            <div className="rounded-2xl border border-white/10 bg-[#12141A] p-5 text-sm text-[#9C9588]">
              Themes you open from Discover or Themes will appear here automatically.
            </div>
          ) : (
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              {recentlyViewed.map((pack) => (
                <button
                  key={pack.id}
                  type="button"
                  onClick={() => onOpenTheme(pack)}
                  className="flex items-center gap-4 p-3 rounded-2xl border border-white/10 bg-[#12141A] hover:border-[#D9A648]/40 text-left cursor-pointer transition-colors"
                >
                  <img
                    src={pack.coverImage}
                    alt={pack.editionTitle}
                    referrerPolicy="no-referrer"
                    className="w-16 h-20 rounded-xl object-cover object-top shrink-0"
                  />
                  <div className="min-w-0 flex-1">
                    <div className="text-xs text-[#D9A648]">Built-in · Active</div>
                    <div className="font-display text-base font-semibold text-[#F5EFE3] truncate">
                      {pack.character} — {pack.transformation}
                    </div>
                    <div className="text-xs text-[#9C9588] truncate">{pack.tagline}</div>
                  </div>
                  <ChevronRight className="w-4 h-4 text-[#8C877E] shrink-0" />
                </button>
              ))}
            </div>
          )}
        </section>
      </div>
    </div>
  );
}
