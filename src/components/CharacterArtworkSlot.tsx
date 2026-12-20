import { useState } from 'react';
import { ImageOff } from 'lucide-react';
import { ShinobiEmblem } from './ShinobiBrand';

export type ArtworkSlotVariant = 'hero' | 'portrait' | 'banner' | 'wallpaper' | 'compact';

/**
 * Renders verified, owner-supplied character artwork when provided.
 * When no authorized Naruto Shippuden asset exists for a slot, renders an
 * explicit dark-cinematic placeholder identifying the exact required character,
 * transformation, and filename — never substituting generic anime art,
 * anonymous silhouettes, landscapes, or scrolls.
 */
export default function CharacterArtworkSlot({
  src,
  alt,
  character,
  transformation,
  slotLabel,
  expectedFilename,
  accent = '#E85A24',
  secondaryAccent = '#D9A648',
  variant = 'portrait',
  className = '',
  showLabel = true,
  alignContent = 'center',
}: {
  src?: string | null;
  alt: string;
  character: string;
  transformation: string;
  slotLabel?: string;
  expectedFilename: string;
  accent?: string;
  secondaryAccent?: string;
  variant?: ArtworkSlotVariant;
  className?: string;
  showLabel?: boolean;
  alignContent?: 'center' | 'right';
}) {
  const [failedSrc, setFailedSrc] = useState<string | null>(null);
  const canRenderImage = Boolean(src) && failedSrc !== src;

  if (canRenderImage) {
    return (
      <img
        src={src ?? undefined}
        alt={alt}
        referrerPolicy="no-referrer"
        onError={() => setFailedSrc(src ?? null)}
        className={`w-full h-full object-cover object-top ${className}`}
      />
    );
  }

  const radialGlow =
    alignContent === 'right'
      ? `radial-gradient(circle at 78% 42%, ${accent}2E 0%, ${secondaryAccent}14 28%, transparent 62%)`
      : `radial-gradient(circle at 50% 38%, ${accent}29 0%, ${secondaryAccent}12 30%, transparent 66%)`;

  if (variant === 'compact') {
    return (
      <div
        role="img"
        aria-label={`${character} ${transformation} — awaiting authorized artwork (${expectedFilename})`}
        className={`relative flex items-center justify-center overflow-hidden bg-[#12151C] border border-white/10 ${className}`}
        style={{ backgroundImage: radialGlow }}
      >
        <ShinobiEmblem size={24} glow={false} />
      </div>
    );
  }

  if (variant === 'hero') {
    return (
      <div
        role="img"
        aria-label={`${character} ${transformation} — awaiting authorized artwork (${expectedFilename})`}
        className={`relative w-full h-full overflow-hidden bg-[#0D0F14] ${className}`}
        style={{ backgroundImage: radialGlow }}
      >
        {/* Subtle atmospheric grid lines */}
        <div
          className="absolute inset-0 opacity-[0.06]"
          style={{
            backgroundImage:
              'linear-gradient(to right, rgba(245,239,227,0.5) 1px, transparent 1px), linear-gradient(to bottom, rgba(245,239,227,0.5) 1px, transparent 1px)',
            backgroundSize: '48px 48px',
          }}
        />
        <div
          className={`relative z-10 h-full max-w-6xl mx-auto px-5 sm:px-8 flex flex-col ${
            alignContent === 'right'
              ? 'items-end justify-center sm:pr-12 pt-10 pb-20 sm:pb-12'
              : 'items-center justify-center pt-12 pb-28'
          }`}
        >
          <div className="flex flex-col items-center text-center gap-2.5 max-w-[260px] rounded-[20px] border border-dashed border-white/18 bg-[#090A0D]/72 backdrop-blur-md px-5 py-5">
            <ShinobiEmblem size={42} glow={false} />
            <div className="inline-flex items-center gap-1.5 text-[11px] font-medium text-[#D9A648]">
              <ImageOff className="w-3.5 h-3.5 shrink-0" />
              <span>Authorized artwork required</span>
            </div>
            <div className="space-y-0.5">
              <div className="font-display text-sm font-semibold text-[#F5EFE3]">
                {character}
              </div>
              <div className="text-xs text-[#C7BFB0]">
                {slotLabel ?? `${transformation} portrait`}
              </div>
            </div>
            <div className="text-[10px] font-mono text-[#9C9588] break-all">
              {expectedFilename}
            </div>
          </div>
        </div>
      </div>
    );
  }

  if (variant === 'wallpaper') {
    return (
      <div
        role="img"
        aria-label={`${character} ${transformation} wallpaper — awaiting authorized artwork (${expectedFilename})`}
        className={`relative w-full h-full overflow-hidden bg-[#0A0C10] ${className}`}
        style={{
          backgroundImage: `radial-gradient(circle at 50% 44%, ${accent}24 0%, ${secondaryAccent}12 28%, transparent 64%)`,
        }}
      >
        <div
          className="absolute inset-0 opacity-[0.05]"
          style={{
            backgroundImage:
              'linear-gradient(to right, rgba(245,239,227,0.5) 1px, transparent 1px), linear-gradient(to bottom, rgba(245,239,227,0.5) 1px, transparent 1px)',
            backgroundSize: '42px 42px',
          }}
        />
        {showLabel && (
          <div className="relative z-10 h-full flex flex-col items-center justify-center px-6 text-center">
            <div className="max-w-[260px] rounded-[20px] border border-dashed border-white/16 bg-[#090A0D]/70 backdrop-blur-md px-5 py-4 flex flex-col items-center gap-2">
              <ShinobiEmblem size={38} glow={false} />
              <div className="inline-flex items-center gap-1.5 text-[11px] font-medium text-[#D9A648]">
                <ImageOff className="w-3.5 h-3.5 shrink-0" />
                <span>Awaiting licensed artwork</span>
              </div>
              <div className="text-xs font-medium text-[#F5EFE3]">
                {character} · {transformation}
              </div>
              <div className="text-[10px] font-mono text-[#888277] break-all">
                {expectedFilename}
              </div>
            </div>
          </div>
        )}
      </div>
    );
  }

  if (variant === 'banner') {
    return (
      <div
        role="img"
        aria-label={`${character} ${transformation} — awaiting authorized artwork (${expectedFilename})`}
        className={`relative w-full h-full overflow-hidden bg-[#11141B] ${className}`}
        style={{ backgroundImage: radialGlow }}
      >
        <div className="absolute right-4 sm:right-7 top-1/2 -translate-y-1/2 flex flex-col items-center gap-1.5 text-center max-w-[140px]">
          <ShinobiEmblem size={34} glow={false} />
          {showLabel && (
            <>
              <span className="inline-flex items-center gap-1 text-[10px] font-medium text-[#D9A648]">
                <ImageOff className="w-3 h-3 shrink-0" />
                <span>Asset required</span>
              </span>
              <span className="text-[10px] font-mono text-[#888277] truncate w-full">
                {expectedFilename}
              </span>
            </>
          )}
        </div>
      </div>
    );
  }

  // Default: portrait card slot
  return (
    <div
      role="img"
      aria-label={`${character} ${transformation} — awaiting authorized artwork (${expectedFilename})`}
      className={`relative w-full h-full overflow-hidden bg-[#11141B] flex flex-col items-center justify-center p-4 text-center ${className}`}
      style={{ backgroundImage: radialGlow }}
    >
      <div className="flex flex-col items-center gap-2 -mt-4">
        <ShinobiEmblem size={38} glow={false} />
        {showLabel && (
          <>
            <span className="inline-flex items-center gap-1 text-[10px] font-medium text-[#D9A648]">
              <ImageOff className="w-3 h-3 shrink-0" />
              <span>Asset needed</span>
            </span>
            <span className="text-[10px] font-mono text-[#888277] leading-tight break-all max-w-[136px]">
              {expectedFilename}
            </span>
          </>
        )}
      </div>
    </div>
  );
}
