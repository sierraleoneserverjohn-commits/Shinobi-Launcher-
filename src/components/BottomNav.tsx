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
      className="fixed bottom-0 left-0 right-0 z-40 border-t border-white/10 bg-[#090A0D]/92 backdrop-blur-xl"
    >
      <div className="max-w-3xl mx-auto grid grid-cols-5 h-[68px] px-1 sm:px-3">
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
                className={`relative flex items-center justify-center w-12 h-7 rounded-full transition-colors duration-200 ${
                  isActive
                    ? 'bg-[#E85A24]/18 text-[#E85A24]'
                    : 'text-[#8C877E] group-hover:text-[#F5EFE3]'
                }`}
              >
                <Icon className="w-[20px] h-[20px]" strokeWidth={isActive ? 2.3 : 1.75} />
                {id === 'saved' && savedCount > 0 && (
                  <span className="absolute -top-0.5 right-1.5 w-2 h-2 rounded-full bg-[#D9A648]" />
                )}
              </span>
              <span
                className={`text-[11px] leading-none tracking-tight transition-colors duration-200 ${
                  isActive ? 'text-[#F5EFE3] font-semibold' : 'text-[#8C877E] font-medium'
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
