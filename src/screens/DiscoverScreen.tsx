import { Search } from 'lucide-react';
import {
  MEDIA_ASSETS,
  type ThemePackItem,
  UPCOMING_EDITIONS,
} from '../data/themes';
import { ShinobiWordmark } from '../components/ShinobiBrand';
import { PosterThemeCard, UpcomingCrestCard } from '../components/ThemeCards';

export default function DiscoverScreen({
  featuredPack,
  recentlyViewed,
  savedIds,
  onExploreThemes,
  onOpenSearch,
  onOpenTheme,
  onToggleSave,
  onOpenLauncherHome,
}: {
  featuredPack: ThemePackItem;
  recentlyViewed: ThemePackItem[];
  savedIds: string[];
  onExploreThemes: () => void;
  onOpenSearch: () => void;
  onOpenTheme: (pack: ThemePackItem) => void;
  onToggleSave: (id: string) => void;
  onOpenLauncherHome: () => void;
}) {
  return (
    <div className="pb-24 bg-[#090A0D]">
      {/* Edge-to-edge cinematic hero */}
      <section className="relative w-full h-[460px] sm:h-[520px] overflow-hidden">
        <img
          src={MEDIA_ASSETS.sageHeroEdge}
          alt="Lone shinobi overlooking a misty twilight valley"
          referrerPolicy="no-referrer"
          className="absolute inset-0 w-full h-full object-cover object-center"
        />
        <div
          className="absolute inset-0"
          style={{
            background:
              'linear-gradient(180deg, rgba(9,10,13,0.68) 0%, rgba(9,10,13,0.12) 38%, rgba(9,10,13,0.68) 76%, #090A0D 100%)',
          }}
        />

        <div className="relative z-10 h-full max-w-6xl mx-auto px-5 sm:px-8 pt-5 pb-9 flex flex-col justify-between">
          {/* Compact top bar: brand mark + working search icon */}
          <div className="flex items-center justify-between">
            <ShinobiWordmark emblemSize={32} horizontal />
            <button
              type="button"
              onClick={onOpenSearch}
              aria-label="Search themes"
              className="w-11 h-11 rounded-full bg-black/48 hover:bg-black/72 border border-white/12 backdrop-blur-md flex items-center justify-center text-[#F5EFE3] cursor-pointer transition-colors"
            >
              <Search className="w-[18px] h-[18px]" />
            </button>
          </div>

          <div className="max-w-lg space-y-2.5">
            <p className="text-xs font-medium text-[#D9A648]">
              Sage Mode Edition
            </p>
            <h1 className="font-display text-4xl sm:text-5xl font-bold tracking-tight text-[#F5EFE3] leading-[1.06] [text-wrap:balance]">
              Awaken Your Shinobi World.
            </h1>
            <p className="text-sm text-[#D4CCC0]">
              Curated dark character editions built for Android.
            </p>
            <div className="flex items-center gap-4 pt-2.5">
              <button
                type="button"
                onClick={onExploreThemes}
                className="h-12 px-6 text-sm font-semibold bg-[#E85A24] hover:bg-[#F06834] text-[#F5EFE3] rounded-[14px] transition-colors cursor-pointer whitespace-nowrap"
              >
                Explore Themes
              </button>
              <button
                type="button"
                onClick={onOpenLauncherHome}
                className="h-12 px-3 text-sm font-medium text-[#F5EFE3] hover:text-[#D9A648] transition-colors cursor-pointer whitespace-nowrap"
              >
                Preview Home
              </button>
            </div>
          </div>
        </div>
      </section>

      <div className="max-w-6xl mx-auto space-y-9 mt-2">
        {/* Featured Shinobi — Horizontal Collection */}
        <section className="space-y-3.5">
          <div className="flex items-center justify-between px-5 sm:px-8">
            <h2 className="font-display text-lg sm:text-xl font-semibold text-[#F5EFE3]">
              Featured Shinobi
            </h2>
            <button
              type="button"
              onClick={onExploreThemes}
              className="text-xs font-medium text-[#D9A648] hover:text-[#F0C26C] cursor-pointer whitespace-nowrap"
            >
              See all
            </button>
          </div>

          <div className="flex gap-3.5 overflow-x-auto px-5 sm:px-8 pb-2 [scrollbar-width:none] [&::-webkit-scrollbar]:hidden">
            <PosterThemeCard
              pack={featuredPack}
              isActive
              isSaved={savedIds.includes(featuredPack.id)}
              onOpen={() => onOpenTheme(featuredPack)}
              onToggleSave={() => onToggleSave(featuredPack.id)}
              className="w-[172px] sm:w-[196px] shrink-0"
            />
            {UPCOMING_EDITIONS.slice(0, 4).map((item) => (
              <UpcomingCrestCard
                key={`feat-${item.id}`}
                item={item}
                className="w-[156px] sm:w-[178px] shrink-0"
              />
            ))}
          </div>
        </section>

        {/* Popular Transformations — Horizontal Collection */}
        <section className="space-y-3.5">
          <div className="px-5 sm:px-8">
            <h2 className="font-display text-lg sm:text-xl font-semibold text-[#F5EFE3]">
              Popular Transformations
            </h2>
          </div>

          <div className="flex gap-3.5 overflow-x-auto px-5 sm:px-8 pb-2 [scrollbar-width:none] [&::-webkit-scrollbar]:hidden">
            {UPCOMING_EDITIONS.slice(2).map((item) => (
              <UpcomingCrestCard
                key={`pop-${item.id}`}
                item={item}
                className="w-[146px] sm:w-[168px] shrink-0"
              />
            ))}
          </div>
        </section>

        {/* New Releases — Wide Edge-to-Edge Artwork Banner */}
        <section className="space-y-3.5 px-5 sm:px-8">
          <h2 className="font-display text-lg sm:text-xl font-semibold text-[#F5EFE3]">
            New Releases
          </h2>
          <button
            type="button"
            onClick={() => onOpenTheme(featuredPack)}
            className="group relative w-full h-[200px] sm:h-[230px] rounded-[22px] overflow-hidden border border-white/10 text-left cursor-pointer"
          >
            <img
              src={MEDIA_ASSETS.summoningScroll}
              alt="Crimson and gold summoning scroll"
              referrerPolicy="no-referrer"
              className="absolute inset-0 w-full h-full object-cover object-center transition-transform duration-500 group-hover:scale-[1.03]"
            />
            <div
              className="absolute inset-0"
              style={{
                background:
                  'linear-gradient(90deg, rgba(9,10,13,0.92) 0%, rgba(9,10,13,0.52) 55%, rgba(9,10,13,0.12) 100%)',
              }}
            />
            <div className="relative z-10 h-full p-6 sm:p-8 flex flex-col justify-end gap-1">
              <span className="text-xs font-medium text-[#D9A648]">
                Version 1 Launch
              </span>
              <span className="font-display text-2xl sm:text-3xl font-bold text-[#F5EFE3]">
                {featuredPack.character}
              </span>
              <span className="text-sm text-[#C7BFB0]">
                {featuredPack.transformation} Edition
              </span>
            </div>
          </button>
        </section>

        {/* Featured Theme Packs — Horizontal Visual Cards */}
        <section className="space-y-3.5">
          <div className="px-5 sm:px-8">
            <h2 className="font-display text-lg sm:text-xl font-semibold text-[#F5EFE3]">
              Featured Theme Packs
            </h2>
          </div>

          <div className="flex gap-3.5 overflow-x-auto px-5 sm:px-8 pb-2 [scrollbar-width:none] [&::-webkit-scrollbar]:hidden">
            <button
              type="button"
              onClick={() => onOpenTheme(featuredPack)}
              className="group relative w-[256px] sm:w-[290px] h-[156px] rounded-[20px] overflow-hidden border border-white/10 shrink-0 text-left cursor-pointer"
            >
              <img
                src={MEDIA_ASSETS.sageIconsShowcase}
                alt="Custom metallic medallions and crimson seals icon collection"
                referrerPolicy="no-referrer"
                className="absolute inset-0 w-full h-full object-cover transition-transform duration-500 group-hover:scale-[1.04]"
              />
              <div
                className="absolute inset-0"
                style={{
                  background:
                    'linear-gradient(180deg, transparent 25%, rgba(9,10,13,0.92) 100%)',
                }}
              />
              <div className="relative z-10 h-full p-4 flex flex-col justify-end">
                <div className="font-display text-base font-semibold text-[#F5EFE3]">
                  Sage Mode Icons
                </div>
                <div className="text-xs text-[#D9A648]">7 bespoke vector emblems</div>
              </div>
            </button>

            <button
              type="button"
              onClick={onOpenLauncherHome}
              className="group relative w-[256px] sm:w-[290px] h-[156px] rounded-[20px] overflow-hidden border border-white/10 shrink-0 text-left cursor-pointer"
            >
              <img
                src={MEDIA_ASSETS.valleyDusk}
                alt="Misty canyon bridge at twilight"
                referrerPolicy="no-referrer"
                className="absolute inset-0 w-full h-full object-cover transition-transform duration-500 group-hover:scale-[1.04]"
              />
              <div
                className="absolute inset-0"
                style={{
                  background:
                    'linear-gradient(180deg, transparent 25%, rgba(9,10,13,0.92) 100%)',
                }}
              />
              <div className="relative z-10 h-full p-4 flex flex-col justify-end">
                <div className="font-display text-base font-semibold text-[#F5EFE3]">
                  Mount Myoboku Dusk
                </div>
                <div className="text-xs text-[#D9A648]">Active home layout</div>
              </div>
            </button>

            <button
              type="button"
              onClick={() => onOpenTheme(featuredPack)}
              className="group relative w-[256px] sm:w-[290px] h-[156px] rounded-[20px] overflow-hidden border border-white/10 shrink-0 text-left cursor-pointer"
            >
              <img
                src={MEDIA_ASSETS.sageCloakDetail}
                alt="Flame-patterned cloak detail"
                referrerPolicy="no-referrer"
                className="absolute inset-0 w-full h-full object-cover object-center transition-transform duration-500 group-hover:scale-[1.04]"
              />
              <div
                className="absolute inset-0"
                style={{
                  background:
                    'linear-gradient(180deg, transparent 25%, rgba(9,10,13,0.92) 100%)',
                }}
              />
              <div className="relative z-10 h-full p-4 flex flex-col justify-end">
                <div className="font-display text-base font-semibold text-[#F5EFE3]">
                  Cloak &amp; Scroll Pack
                </div>
                <div className="text-xs text-[#D9A648]">Dark glass surfaces</div>
              </div>
            </button>
          </div>
        </section>

        {/* Recently Viewed — Horizontal Row */}
        <section className="space-y-3.5 px-5 sm:px-8">
          <h2 className="font-display text-lg sm:text-xl font-semibold text-[#F5EFE3]">
            Recently Viewed
          </h2>
          {recentlyViewed.length === 0 ? (
            <p className="text-sm text-[#888277]">Opened themes appear here.</p>
          ) : (
            <div className="flex gap-3.5 overflow-x-auto pb-2 [scrollbar-width:none] [&::-webkit-scrollbar]:hidden">
              {recentlyViewed.map((pack) => (
                <PosterThemeCard
                  key={`rec-${pack.id}`}
                  pack={pack}
                  isActive
                  isSaved={savedIds.includes(pack.id)}
                  onOpen={() => onOpenTheme(pack)}
                  onToggleSave={() => onToggleSave(pack.id)}
                  imageOverride={MEDIA_ASSETS.sageCloakDetail}
                  className="w-[152px] sm:w-[172px] shrink-0"
                />
              ))}
            </div>
          )}
        </section>
      </div>
    </div>
  );
}
