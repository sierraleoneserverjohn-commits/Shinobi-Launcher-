import { Bookmark, Compass, Download, Palette, Settings } from 'lucide-react';

export type NavTab = 'discover' | 'themes' | 'downloads' | 'saved' | 'settings';

const NAV_ITEMS: Array<{ id: NavTab; label: string; icon: typeof Compass }> = [
  { id: 'discover', label: 'Discover', icon: Compass },
  { id: 'themes', label: 'Themes', icon: Palette },
  { id: 'downloads', label: 'Downloads', icon: Download },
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
      className="fixed bottom-0 left-0 right-0 z-40 border-t border-white/10 bg-[#090A0D]/95 backdrop-blur-xl"
    >
      <div className="max-w-xl mx-auto grid grid-cols-5 h-[66px] px-1 sm:px-2">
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
                className={`absolute top-0 w-5 h-[2px] rounded-full transition-opacity duration-200 ${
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
                <Icon className="w-[19px] h-[19px]" strokeWidth={isActive ? 2.2 : 1.7} />
                {id === 'saved' && savedCount > 0 && !isActive && (
                  <span className="absolute -top-0.5 right-1 w-1.5 h-1.5 rounded-full bg-[#D9A648]" />
                )}
              </span>
              <span
                className={`text-[11px] leading-none tracking-tight whitespace-nowrap transition-colors duration-200 ${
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
