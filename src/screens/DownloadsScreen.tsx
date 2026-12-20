import { CheckCircle2, ChevronRight, CloudDownload } from 'lucide-react';
import type { ThemePackItem } from '../data/themes';
import CharacterArtworkSlot from '../components/CharacterArtworkSlot';

export default function DownloadsScreen({
  installedPack,
  onOpenTheme,
}: {
  installedPack: ThemePackItem;
  onOpenTheme: (pack: ThemePackItem) => void;
}) {
  return (
    <div className="max-w-3xl mx-auto px-5 sm:px-8 pt-5 pb-24 space-y-6">
      <header>
        <h1 className="font-display text-3xl font-bold tracking-tight text-[#F5EFE3]">
          Downloads
        </h1>
      </header>

      {/* Active Downloads — strictly honest empty state */}
      <section className="space-y-2.5">
        <h2 className="text-xs font-semibold text-[#D9A648]">Active</h2>
        <div className="rounded-[20px] border border-white/10 bg-[#151820] p-4 flex items-center gap-3.5">
          <div className="w-10 h-10 rounded-[12px] bg-[#1C202A] flex items-center justify-center shrink-0">
            <CloudDownload className="w-5 h-5 text-[#888277]" />
          </div>
          <div className="min-w-0">
            <div className="font-display text-sm font-semibold text-[#F5EFE3]">
              Queue empty
            </div>
            <div className="text-xs text-[#888277]">
              Active transfers appear here when downloading packs.
            </div>
          </div>
        </div>
      </section>

      {/* Installed / Completed */}
      <section className="space-y-2.5">
        <h2 className="text-xs font-semibold text-[#D9A648]">Installed</h2>
        <button
          type="button"
          onClick={() => onOpenTheme(installedPack)}
          className="w-full rounded-[20px] border border-white/10 hover:border-[#D9A648]/40 bg-[#151820] p-3 flex items-center gap-3.5 text-left cursor-pointer transition-colors"
        >
          <CharacterArtworkSlot
            src={installedPack.artworkUrls.coverPortrait}
            alt={installedPack.editionTitle}
            character={installedPack.character}
            transformation={installedPack.transformation}
            expectedFilename={installedPack.expectedAssets.coverPortrait}
            variant="compact"
            className="w-14 h-[72px] rounded-[12px] shrink-0"
          />
          <div className="flex-1 min-w-0 space-y-0.5">
            <div className="font-display text-base font-semibold text-[#F5EFE3] truncate">
              {installedPack.character}
            </div>
            <div className="text-xs text-[#D9A648] truncate">
              {installedPack.transformation} · Built-in
            </div>
            <div className="flex items-center gap-1 text-[11px] text-[#5FA36E] pt-0.5">
              <CheckCircle2 className="w-3.5 h-3.5" />
              <span>Ready to apply</span>
            </div>
          </div>
          <ChevronRight className="w-5 h-5 text-[#888277] shrink-0" />
        </button>
      </section>
    </div>
  );
}
