import { Bookmark, Compass, Image, Palette, Settings } from 'lucide-react';

/** Mirrors `ShinobiComponents.kt` — 5-tab Hub Bottom Navigation with central Wallpaper Center. */
export type NavTab = 'discover' | 'themes' | 'wallpapers' | 'saved' | 'settings';

const NAV_ITEMS: Array<{ id: NavTab; label: string; icon: typeof Compass }> = [
  { id: 'discover', label: 'Discover', icon: Compass },
  { id: 'themes', label: 'Themes', icon: Palette },
  { id: 'wallpapers', label: 'Wallpapers', icon: Image },
  { id: 'saved', label: 'Saved', icon: Bookmark },
  { id: 'settings', label: 'Settings', icon: Settings },
];

export default function BottomNav({
  activeTab,
  savedCount,
  onSelect,
}: {
  activeTab: NavTab;
  savedCount: number;
  onSelect: (tab: NavTab) => void;
}) {
  return (
    <nav
      aria-label="Primary navigation"
      className="relative z-30 border-t border-white/10 bg-[#090A0D]/95 backdrop-blur-xl shrink-0"
    >
      <div className="grid grid-cols-5 h-[60px] px-0.5">
        {NAV_ITEMS.map(({ id, label, icon: Icon }) => {
          const isActive = activeTab === id;
          return (
            <button
              key={id}
              type="button"
              onClick={() => onSelect(id)}
              aria-current={isActive ? 'page' : undefined}
              className="group relative flex flex-col items-center justify-center gap-1 min-h-[44px] cursor-pointer focus-visible:outline-none"
            >
              <span
                className={`absolute top-0 w-6 h-[2px] rounded-full transition-opacity duration-200 ${
                  isActive ? 'bg-[#E85A24] opacity-100' : 'opacity-0'
                }`}
              />
              <span
                className={`relative flex items-center justify-center w-11 h-7 rounded-[10px] transition-colors duration-200 ${
                  isActive
                    ? 'bg-[#E85A24]/15 text-[#E85A24]'
                    : 'text-[#888277] group-hover:text-[#F5EFE3]'
                }`}
              >
                <Icon className="w-[18px] h-[18px]" strokeWidth={isActive ? 2.2 : 1.7} />
                {id === 'saved' && savedCount > 0 && !isActive && (
                  <span className="absolute -top-0.5 right-1.5 w-1.5 h-1.5 rounded-full bg-[#D9A648]" />
                )}
              </span>
              <span
                className={`text-[10.5px] leading-none tracking-tight whitespace-nowrap transition-colors duration-200 ${
                  isActive ? 'text-[#F5EFE3] font-semibold' : 'text-[#888277] font-medium'
                }`}
              >
                {label}
              </span>
            </button>
          );
        })}
      </div>
    </nav>
  );
}
