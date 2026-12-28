import { useMemo, useState } from 'react';
import { Bookmark, ImageOff, Search, X } from 'lucide-react';
import {
  WALLPAPER_CATEGORIES,
  filterWallpapers,
  getCharacterTransformations,
  type WallpaperCategoryId,
  type WallpaperItem,
} from '../data/themes';

const CHARACTER_CATEGORY_KEYS = new Set<WallpaperCategoryId>([
  'naruto',
  'itachi',
  'minato',
  'sasuke',
  'jiraiya',
  'kakashi',
]);

function WallpaperGridCard({
  item,
  isActiveThemeBackdrop,
  isFavorite,
  onSelect,
  onToggleFavorite,
}: {
  item: WallpaperItem;
  isActiveThemeBackdrop: boolean;
  isFavorite: boolean;
  onSelect: () => void;
  onToggleFavorite: () => void;
}) {
  const [imgFailed, setImgFailed] = useState(false);

  const typeLabel =
    item.implementationStatus === 'bundled_static'
      ? 'Static'
      : item.implementationStatus === 'system_live_wallpaper'
        ? 'Live Service'
        : 'In-App Live';

  const metaLine = item.transformation
    ? `${item.transformation} · ${typeLabel}`
    : `${item.characterName} · ${typeLabel}`;

  const hasValidImage = Boolean(item.previewAssetUrl) && !imgFailed;

  return (
    <div
      className="group relative w-full aspect-[0.68] rounded-[16px] overflow-hidden bg-[#151820] border transition-colors"
      style={{
        borderColor: isActiveThemeBackdrop ? `${item.accentHex}A6` : 'rgba(245,239,227,0.13)',
      }}
    >
      <button
        type="button"
        onClick={onSelect}
        className="w-full h-full text-left cursor-pointer focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#E85A24]"
      >
        {hasValidImage ? (
          <img
            src={item.previewAssetUrl ?? undefined}
            alt={`${item.title} (${item.characterName})`}
            referrerPolicy="no-referrer"
            onError={() => setImgFailed(true)}
            className="absolute inset-0 w-full h-full object-cover transition-transform duration-300 group-hover:scale-[1.03]"
          />
        ) : (
          <div
            className="absolute inset-0 flex flex-col items-center justify-center gap-1.5 p-3 text-center"
            style={{
              background: `linear-gradient(180deg, ${item.accentHex}2E 0%, #090A0D 100%)`,
            }}
          >
            <ImageOff className="w-5 h-5 text-[#888277]" />
            <span className="text-[10.5px] font-medium text-[#C7BFB0] leading-tight">
              {item.title}
            </span>
            <span className="text-[9.5px] text-[#888277]">{item.dimensionsLabel}</span>
          </div>
        )}

        {/* Contrast scrim mirroring Android WallpaperCenterScreen.kt */}
        <div
          className="pointer-events-none absolute inset-0"
          style={{
            background:
              'linear-gradient(180deg, rgba(9,10,13,0.42) 0%, rgba(9,10,13,0) 40%, rgba(9,10,13,0.62) 72%, rgba(9,10,13,0.96) 100%)',
          }}
        />

        {(isActiveThemeBackdrop || item.isRecentlyAdded) && (
          <span
            className={`absolute top-2.5 left-2.5 text-[10px] font-semibold tracking-tight drop-shadow-sm ${
              isActiveThemeBackdrop ? 'text-[#D9A648]' : 'text-[#F5EFE3]'
            }`}
          >
            {isActiveThemeBackdrop ? 'Active Theme' : 'New'}
          </span>
        )}

        <div className="absolute inset-x-0 bottom-0 p-2.5 flex flex-col gap-0.5">
          <span
            className={`text-[9.5px] font-medium leading-tight truncate ${
              item.type === 'live' ? 'text-[#D9A648]' : 'text-[#C7BFB0]'
            }`}
          >
            {metaLine}
          </span>
          <span className="text-[12px] font-bold text-[#F5EFE3] leading-tight truncate">
            {item.title}
          </span>
          <span className="text-[9.5px] text-[#888277] leading-tight truncate tabular-nums">
            {item.dimensionsLabel}
          </span>
        </div>
      </button>

      {/* Favourite Bookmark Toggle (44x44 effective touch target) */}
      <button
        type="button"
        onClick={(e) => {
          e.stopPropagation();
          onToggleFavorite();
        }}
        aria-label={isFavorite ? `Remove ${item.title} from favourites` : `Add ${item.title} to favourites`}
        aria-pressed={isFavorite}
        className="absolute top-0 right-0 w-[44px] h-[44px] flex items-center justify-center cursor-pointer focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#E85A24] rounded-full"
      >
        <span
          className={`w-7 h-7 rounded-full flex items-center justify-center transition-colors border ${
            isFavorite
              ? 'bg-[#090A0D]/80 border-[#D9A648]/60 text-[#D9A648]'
              : 'bg-[#090A0D]/55 border-[rgba(245,239,227,0.16)] text-[#F5EFE3]/85 hover:text-[#F5EFE3]'
          }`}
        >
          <Bookmark className="w-3.5 h-3.5" fill={isFavorite ? 'currentColor' : 'none'} />
        </span>
      </button>
    </div>
  );
}

export default function WallpaperCenterScreen({
  wallpapers,
  activeThemeId,
  favoriteIds,
  recentlyViewedIds,
  onToggleFavorite,
  onOpenWallpaperPreview,
}: {
  wallpapers: WallpaperItem[];
  activeThemeId: string;
  favoriteIds: string[];
  recentlyViewedIds: string[];
  onToggleFavorite: (id: string) => void;
  onOpenWallpaperPreview: (wallpaper: WallpaperItem) => void;
}) {
  const [selectedCategory, setSelectedCategory] = useState<WallpaperCategoryId>('all');
  const [selectedTransformation, setSelectedTransformation] = useState<string | null>(null);
  const [searchQuery, setSearchQuery] = useState('');

  const staticCount = useMemo(
    () => wallpapers.filter((w) => w.type === 'static').length,
    [wallpapers]
  );
  const liveCount = useMemo(
    () => wallpapers.filter((w) => w.type === 'live').length,
    [wallpapers]
  );

  const favSet = useMemo(() => new Set(favoriteIds), [favoriteIds]);

  const transformationOptions = useMemo(() => {
    if (!CHARACTER_CATEGORY_KEYS.has(selectedCategory)) return [];
    const list = getCharacterTransformations(wallpapers, selectedCategory);
    return list.length > 1 ? list : [];
  }, [wallpapers, selectedCategory]);

  const filteredWallpapers = useMemo(
    () =>
      filterWallpapers(wallpapers, selectedCategory, searchQuery, {
        transformation: selectedTransformation,
        favoriteIds,
        recentlyViewedIds,
      }),
    [wallpapers, selectedCategory, searchQuery, selectedTransformation, favoriteIds, recentlyViewedIds]
  );

  const handleCategorySelect = (categoryId: WallpaperCategoryId) => {
    setSelectedCategory(categoryId);
    setSelectedTransformation(null);
  };

  const emptyCopy =
    selectedCategory === 'favourites' && !searchQuery
      ? {
          title: 'No favourite wallpapers yet',
          body: 'Tap the bookmark icon on any wallpaper to keep it here for quick access.',
          action: 'Browse All',
        }
      : selectedCategory === 'recently_viewed' && !searchQuery
        ? {
            title: 'No recently viewed wallpapers',
            body: 'Open any wallpaper preview and it will appear here automatically.',
            action: 'Browse All',
          }
        : {
            title: 'No matching wallpapers',
            body: 'Try another character, transformation filter, or clear your search query.',
            action: 'Show All',
          };

  return (
    <div className="flex-1 min-h-0 flex flex-col bg-[#090A0D]">
      {/* Header */}
      <header className="px-4 pt-3.5 pb-2.5 shrink-0">
        <h1 className="font-display text-[22px] font-bold leading-tight text-[#F5EFE3] tracking-tight">
          Wallpapers
        </h1>
        <p className="text-[11px] font-medium text-[#888277] mt-0.5 tabular-nums">
          {staticCount} static · {liveCount} live services
        </p>
      </header>

      {/* Search Bar */}
      <div className="px-4 shrink-0">
        <div className="flex items-center gap-2 h-10 px-3 rounded-[13px] bg-[#151820] border border-[rgba(245,239,227,0.13)] focus-within:border-[#E85A24]/60 transition-colors">
          <Search className="w-4 h-4 text-[#888277] shrink-0" />
          <input
            type="text"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Search wallpapers, forms or characters..."
            aria-label="Search wallpapers"
            className="flex-1 min-w-0 bg-transparent text-[12px] text-[#F5EFE3] placeholder:text-[#888277] focus:outline-none"
          />
          {searchQuery && (
            <button
              type="button"
              onClick={() => setSearchQuery('')}
              aria-label="Clear search"
              className="w-6 h-6 flex items-center justify-center rounded-full text-[#888277] hover:text-[#F5EFE3] cursor-pointer"
            >
              <X className="w-3.5 h-3.5" />
            </button>
          )}
        </div>
      </div>

      {/* Category Filter Row (interactive controls) */}
      <div className="px-4 pt-3 pb-1.5 shrink-0 overflow-x-auto phone-scroll">
        <div className="flex items-center gap-1.5 w-max">
          {WALLPAPER_CATEGORIES.map((category) => {
            const isSelected = category.id === selectedCategory;
            return (
              <button
                key={category.id}
                type="button"
                onClick={() => handleCategorySelect(category.id)}
                aria-pressed={isSelected}
                className={`min-h-[34px] px-3.5 rounded-full border text-[11px] whitespace-nowrap shrink-0 cursor-pointer transition-colors ${
                  isSelected
                    ? 'bg-[#E85A24] border-[#E85A24] text-[#F5EFE3] font-semibold'
                    : 'bg-[#151820] border-[rgba(245,239,227,0.13)] text-[#C7BFB0] font-medium hover:text-[#F5EFE3]'
                }`}
              >
                {category.label}
              </button>
            );
          })}
        </div>
      </div>

      {/* Dynamic Secondary Transformation Filter */}
      {transformationOptions.length > 0 && (
        <div className="px-4 pb-2 shrink-0 overflow-x-auto phone-scroll">
          <div className="flex items-center gap-1.5 w-max">
            <button
              type="button"
              onClick={() => setSelectedTransformation(null)}
              aria-pressed={selectedTransformation === null}
              className={`min-h-[30px] px-3 rounded-full border text-[10.5px] whitespace-nowrap shrink-0 cursor-pointer transition-colors ${
                selectedTransformation === null
                  ? 'bg-[#D9A648]/20 border-[#D9A648]/60 text-[#FFE59E] font-semibold'
                  : 'bg-[#101218] border-[rgba(245,239,227,0.1)] text-[#888277] font-medium hover:text-[#C7BFB0]'
              }`}
            >
              All Forms
            </button>
            {transformationOptions.map((form) => {
              const isSelected = selectedTransformation === form;
              return (
                <button
                  key={form}
                  type="button"
                  onClick={() => setSelectedTransformation(isSelected ? null : form)}
                  aria-pressed={isSelected}
                  className={`min-h-[30px] px-3 rounded-full border text-[10.5px] whitespace-nowrap shrink-0 cursor-pointer transition-colors ${
                    isSelected
                      ? 'bg-[#D9A648]/20 border-[#D9A648]/60 text-[#FFE59E] font-semibold'
                      : 'bg-[#101218] border-[rgba(245,239,227,0.1)] text-[#888277] font-medium hover:text-[#C7BFB0]'
                  }`}
                >
                  {form}
                </button>
              );
            })}
          </div>
        </div>
      )}

      {/* Scrollable Wallpaper Grid */}
      <div className="flex-1 min-h-0 overflow-y-auto phone-scroll px-4 pt-1.5 pb-5">
        {filteredWallpapers.length === 0 ? (
          <div className="h-full min-h-[260px] flex flex-col items-center justify-center text-center px-6 gap-2.5">
            <p className="text-[15px] font-bold text-[#F5EFE3]">{emptyCopy.title}</p>
            <p className="text-[12px] text-[#888277] leading-relaxed">{emptyCopy.body}</p>
            <button
              type="button"
              onClick={() => {
                setSearchQuery('');
                setSelectedCategory('all');
                setSelectedTransformation(null);
              }}
              className="mt-1 min-h-[44px] px-5 rounded-[12px] bg-[#E85A24] text-[12px] font-semibold text-[#F5EFE3] cursor-pointer hover:bg-[#d64f1c] transition-colors"
            >
              {emptyCopy.action}
            </button>
          </div>
        ) : (
          <div className="space-y-3">
            {selectedCategory === 'live' && (
              <div className="rounded-[12px] bg-[#151820] border border-[rgba(217,166,72,0.22)] p-3 space-y-1">
                <p className="text-[11.5px] font-semibold text-[#D9A648]">
                  Native Android Live Wallpaper Services
                </p>
                <p className="text-[11px] text-[#C7BFB0] leading-relaxed">
                  Each entry maps to a dedicated Android WallpaperService that pauses when hidden
                  and throttles frame rate under Battery Saver. In the browser preview you can
                  inspect artwork and preview motion.
                </p>
              </div>
            )}

            <div className="grid grid-cols-2 gap-3">
              {filteredWallpapers.map((item) => (
                <WallpaperGridCard
                  key={item.id}
                  item={item}
                  isFavorite={favSet.has(item.id)}
                  isActiveThemeBackdrop={item.type === 'live' && item.themeId === activeThemeId}
                  onToggleFavorite={() => onToggleFavorite(item.id)}
                  onSelect={() => onOpenWallpaperPreview(item)}
                />
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
