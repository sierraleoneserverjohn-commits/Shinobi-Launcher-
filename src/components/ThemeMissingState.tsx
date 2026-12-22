import { AlertTriangle, ArrowLeft } from 'lucide-react';

/**
 * Displayed whenever a requested themeId cannot be resolved in the synced
 * ThemePackRegistry.kt — never silently shows another character's theme.
 */
export default function ThemeMissingState({
  requestedId,
  reason,
  availableIds,
  onReturnToThemes,
  onSelectValidTheme,
}: {
  requestedId: string;
  reason: string;
  availableIds: string[];
  onReturnToThemes: () => void;
  onSelectValidTheme?: (id: string) => void;
}) {
  return (
    <div className="flex-1 min-h-0 flex flex-col items-center justify-center bg-[#090A0D] p-6 text-center gap-4">
      <div className="w-12 h-12 rounded-2xl border border-[#E05252]/40 bg-[#E05252]/12 flex items-center justify-center text-[#E05252]">
        <AlertTriangle className="w-6 h-6" />
      </div>
      <div className="space-y-1.5 max-w-[280px]">
        <h2 className="font-display text-base font-bold text-[#F5EFE3]">
          Theme Not Available
        </h2>
        <p className="text-xs text-[#C7BFB0] leading-relaxed">{reason}</p>
        <p className="text-[10.5px] font-mono text-[#888277] break-all">
          Requested ID: {requestedId}
        </p>
      </div>

      {availableIds.length > 0 && onSelectValidTheme && (
        <div className="w-full max-w-[260px] space-y-1.5">
          <div className="text-[10px] font-semibold uppercase tracking-[0.1em] text-[#888277]">
            Registered themes
          </div>
          <div className="flex flex-wrap justify-center gap-1.5">
            {availableIds.map((id) => (
              <button
                key={id}
                type="button"
                onClick={() => onSelectValidTheme(id)}
                className="px-2.5 py-1 rounded-lg border border-white/12 bg-[#151820] hover:border-[#F0B342]/50 text-[10px] font-mono text-[#F5EFE3] cursor-pointer"
              >
                {id}
              </button>
            ))}
          </div>
        </div>
      )}

      <button
        type="button"
        onClick={onReturnToThemes}
        className="inline-flex items-center gap-1.5 px-4 py-2 rounded-[11px] bg-[#E05226] hover:bg-[#EE6235] text-xs font-semibold text-[#F5EFE3] cursor-pointer"
      >
        <ArrowLeft className="w-3.5 h-3.5" />
        Back to Themes
      </button>
    </div>
  );
}
