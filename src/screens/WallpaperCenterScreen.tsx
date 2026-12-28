import { useMemo, useState } from 'react';
import { ImageOff, Search, X } from 'lucide-react';
import {
  WALLPAPER_CATEGORIES,
  filterWallpapers,
  type WallpaperCategoryId,
  type WallpaperItem,
} from '../data/themes';

function WallpaperGridCard({
  item,
  isActiveThemeBackdrop,
  onSelect,
}: {
  item: WallpaperItem;
  isActiveThemeBackdrop: boolean;
  onSelect: () => void;
}) {
  const [imgFailed, setImgFailed] = useState(false);

  const typeSummary =
    item.implementationStatus === 'bundled_static'
      ? `${item.characterName} · Static`
      : item.implementationStatus === 'in_app_animated_backdrop'
        ? `${item.characterName} · In-App Live`
        : `${item.characterName} · System Live`;

  const hasValidImage = Boolean(item.previewAssetUrl) && !imgFailed;

  return (
    <button
      type="button"
      onClick={onSelect}
      className="group relative w-full aspect-[0.68] rounded-[16px] overflow-hidden bg-[#151820] text-left cursor-pointer border transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#E85A24]"
      style={{
        borderColor: isActiveThemeBackdrop ? `${item.accentHex}A6` : 'rgba(245,239,227,0.13)',
      }}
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
            'linear-gradient(180deg, rgba(9,10,13,0.32) 0%, rgba(9,10,13,0) 44%, rgba(9,10,13,0.58) 72%, rgba(9,10,13,0.95) 100%)',
        }}
      />

      {isActiveThemeBackdrop && (
        <span className="absolute top-2.5 left-2.5 text-[10px] font-semibold tracking-tight text-[#D9A648] drop-shadow-sm">
          Active Theme
        </span>
      )}

      <div className="absolute inset-x-0 bottom-0 p-2.5 flex flex-col gap-0.5">
        <span
          className={`text-[10px] font-medium leading-tight truncate ${
            item.type === 'live' ? 'text-[#D9A648]' : 'text-[#C7BFB0]'
          }`}
        >
          {typeSummary}
        </span>
        <span className="text-[12px] font-bold text-[#F5EFE3] leading-tight truncate">
          {item.title}
        </span>
        <span className="text-[9.5px] text-[#888277] leading-tight truncate tabular-nums">
          {item.dimensionsLabel}
        </span>
      </div>
    </button>
  );
}

export default function WallpaperCenterScreen({
  wallpapers,
  activeThemeId,
  onOpenWallpaperPreview,
}: {
  wallpapers: WallpaperItem[];
  activeThemeId: string;
  onOpenWallpaperPreview: (wallpaper: WallpaperItem) => void;
}) {
  const [selectedCategory, setSelectedCategory] = useState<WallpaperCategoryId>('all');
  const [searchQuery, setSearchQuery] = useState('');

  const staticCount = useMemo(
    () => wallpapers.filter((w) => w.type === 'static').length,
    [wallpapers]
  );
  const liveCount = useMemo(
    () => wallpapers.filter((w) => w.type === 'live').length,
    [wallpapers]
  );

  const filteredWallpapers = useMemo(
    () => filterWallpapers(wallpapers, selectedCategory, searchQuery),
    [wallpapers, selectedCategory, searchQuery]
  );

  return (
    <div className="flex-1 min-h-0 flex flex-col bg-[#090A0D]">
      {/* Header */}
      <header className="px-4 pt-3.5 pb-2.5 shrink-0">
        <h1 className="font-display text-[22px] font-bold leading-tight text-[#F5EFE3] tracking-tight">
          Wallpapers
        </h1>
        <p className="text-[11px] font-medium text-[#888277] mt-0.5 tabular-nums">
          {staticCount} static · {liveCount} in-app live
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
            placeholder="Search wallpapers or characters..."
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
      <div className="px-4 pt-3 pb-2 shrink-0 overflow-x-auto phone-scroll">
        <div className="flex items-center gap-1.5 w-max">
          {WALLPAPER_CATEGORIES.map((category) => {
            const isSelected = category.id === selectedCategory;
            return (
              <button
                key={category.id}
                type="button"
                onClick={() => setSelectedCategory(category.id)}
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

      {/* Scrollable Wallpaper Grid */}
      <div className="flex-1 min-h-0 overflow-y-auto phone-scroll px-4 pt-1 pb-5">
        {filteredWallpapers.length === 0 ? (
          <div className="h-full min-h-[260px] flex flex-col items-center justify-center text-center px-6 gap-2.5">
            <p className="text-[15px] font-bold text-[#F5EFE3]">No matching wallpapers</p>
            <p className="text-[12px] text-[#888277] leading-relaxed">
              Try another character filter or clear your search query.
            </p>
            <button
              type="button"
              onClick={() => {
                setSearchQuery('');
                setSelectedCategory('all');
              }}
              className="mt-1 min-h-[44px] px-5 rounded-[12px] bg-[#E85A24] text-[12px] font-semibold text-[#F5EFE3] cursor-pointer hover:bg-[#d64f1c] transition-colors"
            >
              Show All
            </button>
          </div>
        ) : (
          <div className="space-y-3">
            {selectedCategory === 'live' && (
              <div className="rounded-[12px] bg-[#151820] border border-[rgba(217,166,72,0.22)] p-3 space-y-1">
                <p className="text-[11.5px] font-semibold text-[#D9A648]">
                  In-App Animated Backdrops
                </p>
                <p className="text-[11px] text-[#C7BFB0] leading-relaxed">
                  These animated backdrops run inside Shinobi Launcher. This build does not bundle
                  Android system WallpaperService live wallpapers yet. You can activate any
                  backdrop as your launcher theme or set its base artwork via Android.
                </p>
              </div>
            )}

            <div className="grid grid-cols-2 gap-3">
              {filteredWallpapers.map((item) => (
                <WallpaperGridCard
                  key={item.id}
                  item={item}
                  isActiveThemeBackdrop={item.type === 'live' && item.themeId === activeThemeId}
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
