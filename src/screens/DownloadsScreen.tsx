import { CheckCircle2, DownloadCloud } from 'lucide-react';
import type { ThemePackItem } from '../data/themes';

export default function DownloadsScreen({
  installedPack,
  onOpenTheme,
  onOpenHome,
}: {
  installedPack: ThemePackItem;
  onOpenTheme: (pack: ThemePackItem) => void;
  onOpenHome: () => void;
}) {
  return (
    <div className="max-w-3xl mx-auto px-5 sm:px-8 pt-6 pb-28 space-y-8">
      <header className="space-y-1">
        <h1 className="font-display text-3xl font-bold tracking-tight text-[#F5EFE3]">
          Downloads
        </h1>
        <p className="text-sm text-[#9C9588]">
          Active transfers, completed packages, and installed editions
        </p>
      </header>

      {/* Active Downloads */}
      <section className="space-y-3">
        <h2 className="text-xs font-medium text-[#D9A648]">Active Downloads</h2>
        <div className="rounded-2xl border border-white/10 bg-[#12141A] p-6 flex items-start gap-4">
          <div className="w-11 h-11 rounded-xl bg-[#1A1E28] border border-white/10 flex items-center justify-center shrink-0">
            <DownloadCloud className="w-5 h-5 text-[#9C9588]" />
          </div>
          <div className="space-y-1">
            <div className="font-display text-base font-semibold text-[#F5EFE3]">
              No active downloads
            </div>
            <p className="text-sm text-[#8C877E] leading-relaxed">
              Your queue is empty. Live download progress, retry, and cancel controls activate when downloadable expansion packs become available.
            </p>
          </div>
        </div>
      </section>

      {/* Installed / Completed */}
      <section className="space-y-3">
        <h2 className="text-xs font-medium text-[#D9A648]">Completed &amp; Installed</h2>
        <div className="rounded-2xl border border-[#D9A648]/35 bg-[#12141A] p-5 space-y-5">
          <div className="flex items-start gap-4">
            <img
              src={installedPack.coverImage}
              alt={installedPack.editionTitle}
              referrerPolicy="no-referrer"
              className="w-16 h-20 rounded-xl object-cover object-top shrink-0"
            />
            <div className="flex-1 min-w-0 space-y-1">
              <div className="flex items-center justify-between gap-2">
                <span className="font-display text-lg font-semibold text-[#F5EFE3] truncate">
                  {installedPack.character} — {installedPack.transformation}
                </span>
                <span className="inline-flex items-center gap-1 text-xs text-[#6BB57A] shrink-0">
                  <CheckCircle2 className="w-3.5 h-3.5" />
                  Installed
                </span>
              </div>
              <p className="text-xs text-[#9C9588]">
                Included with Version 1 · Ready to apply
              </p>
              <p className="text-xs text-[#7E786E]">
                No external download required for the launch edition.
              </p>
            </div>
          </div>

          <div className="flex flex-wrap gap-3 pt-1">
            <button
              type="button"
              onClick={() => onOpenTheme(installedPack)}
              className="flex-1 min-w-[130px] h-11 px-4 rounded-xl border border-white/15 bg-white/5 hover:bg-white/10 text-xs font-medium text-[#F5EFE3] cursor-pointer"
            >
              Theme Details
            </button>
            <button
              type="button"
              onClick={onOpenHome}
              className="flex-1 min-w-[130px] h-11 px-4 rounded-xl bg-[#E85A24] hover:bg-[#F06834] text-xs font-semibold text-[#F5EFE3] cursor-pointer"
            >
              Open Active Home
            </button>
          </div>
        </div>
      </section>
    </div>
  );
}
