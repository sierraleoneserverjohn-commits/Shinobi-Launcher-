export function ShinobiEmblem({
  size = 56,
  glow = true,
  className = '',
}: {
  size?: number;
  glow?: boolean;
  className?: string;
}) {
  return (
    <div
      className={`relative inline-flex items-center justify-center shrink-0 ${className}`}
      style={{ width: size, height: size }}
    >
      {glow && (
        <span
          className="absolute inset-[-28%] rounded-full pointer-events-none animate-shinobi-glow"
          style={{
            background:
              'radial-gradient(circle, rgba(232,90,36,0.38) 0%, rgba(217,166,72,0.16) 44%, transparent 72%)',
          }}
        />
      )}
      <svg
        width={size}
        height={size}
        viewBox="0 0 108 108"
        fill="none"
        className="relative"
        aria-label="Shinobi Launcher emblem"
      >
        <circle cx="54" cy="54" r="40" stroke="#D9A648" strokeWidth="3.2" />
        <path
          d="M24 54A30 30 0 0 1 54 24"
          stroke="#E85A24"
          strokeOpacity="0.48"
          strokeWidth="2.1"
          strokeLinecap="round"
        />
        <path
          d="M84 54A30 30 0 0 1 54 84"
          stroke="#E85A24"
          strokeOpacity="0.48"
          strokeWidth="2.1"
          strokeLinecap="round"
        />
        <path
          d="M27 54C36 36 56 31 74 38C76 41 81 47 84 54C74 71 53 77 35 70C31 66 28 60 27 54Z"
          stroke="#E85A24"
          strokeWidth="3.4"
          strokeLinejoin="round"
          strokeLinecap="round"
        />
        <path
          d="M74 38C79 32 84 29 88 28"
          stroke="#F5EFE3"
          strokeWidth="2.2"
          strokeLinecap="round"
        />
        <circle
          cx="54"
          cy="54"
          r="12.5"
          fill="rgba(217,166,72,0.18)"
          stroke="#D9A648"
          strokeWidth="2.6"
        />
        <rect x="43.5" y="52.1" width="21" height="3.8" fill="#E85A24" />
        <path d="M54 48L59.5 54L54 60L48.5 54Z" fill="#F5EFE3" />
      </svg>
    </div>
  );
}

export function ShinobiWordmark({
  emblemSize = 36,
  horizontal = true,
  showTagline = false,
}: {
  emblemSize?: number;
  horizontal?: boolean;
  showTagline?: boolean;
}) {
  if (horizontal) {
    return (
      <div className="inline-flex items-center gap-3 shrink-0">
        <ShinobiEmblem size={emblemSize} glow={false} />
        <div className="flex flex-col leading-tight">
          <span className="font-display text-sm sm:text-base font-bold tracking-[0.16em] text-[#F5EFE3] whitespace-nowrap">
            SHINOBI LAUNCHER
          </span>
          {showTagline && (
            <span className="text-[11px] text-[#D9A648] whitespace-nowrap">
              Your Home. Your Shinobi World.
            </span>
          )}
        </div>
      </div>
    );
  }

  return (
    <div className="flex flex-col items-center text-center gap-3">
      <ShinobiEmblem size={emblemSize} />
      <div className="space-y-1">
        <div className="font-display text-xl sm:text-2xl font-bold tracking-[0.22em] text-[#F5EFE3]">
          SHINOBI LAUNCHER
        </div>
        {showTagline && (
          <div className="text-xs sm:text-sm text-[#D9A648] tracking-wide">
            Your Home. Your Shinobi World.
          </div>
        )}
      </div>
    </div>
  );
}

export function ShortcutEmblem({
  name,
  color,
  size = 18,
}: {
  name: 'spiral' | 'scroll' | 'sage' | 'flame' | 'pulse' | 'shuriken' | 'seal' | 'drawer';
  color: string;
  size?: number;
}) {
  switch (name) {
    case 'sage':
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path d="M2.5 12C5.2 7.2 8.4 5.5 12 5.5C15.6 5.5 18.8 7.2 21.5 12C18.8 16.8 15.6 18.5 12 18.5C8.4 18.5 5.2 16.8 2.5 12Z" stroke={color} strokeWidth="1.8" />
          <circle cx="12" cy="12" r="3.8" stroke={color} strokeWidth="1.6" />
          <rect x="8.6" y="11.1" width="6.8" height="1.8" fill={color} />
        </svg>
      );
    case 'spiral':
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path d="M12 12m-1.5 0a1.5 1.5 0 1 0 3 0a3.2 3.2 0 1 0-6.4 0a5.5 5.5 0 1 0 11 0a8 8 0 1 0-15.6 1.8" stroke={color} strokeWidth="1.9" strokeLinecap="round" />
        </svg>
      );
    case 'scroll':
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path d="M5 7.5h14v9H5zM5 5.5v13M19 5.5v13M9 10.5h6M9 13.5h4" stroke={color} strokeWidth="1.8" strokeLinejoin="round" />
        </svg>
      );
    case 'flame':
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path d="M12 3C14 7 18 9.2 18 14A6 6 0 1 1 6 14C6 10.5 8.2 8.5 9.6 6.8C9.8 8.8 11 9.6 11 9.6C11.4 7 12 3 12 3Z" stroke={color} strokeWidth="1.8" strokeLinejoin="round" />
        </svg>
      );
    case 'pulse':
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path d="M3 12h3.5l2.5-6 3.5 12 2.8-8.5 2.2 2.5H21" stroke={color} strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round" />
        </svg>
      );
    case 'shuriken':
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path d="M12 2.5L14.5 9.5L21.5 12L14.5 14.5L12 21.5L9.5 14.5L2.5 12L9.5 9.5Z" stroke={color} strokeWidth="1.8" strokeLinejoin="round" />
          <circle cx="12" cy="12" r="1.8" stroke={color} strokeWidth="1.5" />
        </svg>
      );
    case 'seal':
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path d="M12 3.5L19.4 7.8V16.2L12 20.5L4.6 16.2V7.8Z" stroke={color} strokeWidth="1.8" strokeLinejoin="round" />
          <circle cx="12" cy="12" r="3.2" stroke={color} strokeWidth="1.6" />
        </svg>
      );
    case 'drawer':
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill={color} aria-hidden="true">
          <path d="M4 4h4v4H4zM10 4h4v4h-4zM16 4h4v4h-4zM4 10h4v4H4zM10 10h4v4h-4zM16 10h4v4h-4zM4 16h4v4H4zM10 16h4v4h-4zM16 16h4v4h-4z" />
        </svg>
      );
  }
}
