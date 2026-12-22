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
  name:
    | 'spiral'
    | 'scroll'
    | 'sage'
    | 'flame'
    | 'pulse'
    | 'shuriken'
    | 'seal'
    | 'sharingan'
    | 'raijin'
    | 'thunder'
    | 'eternal_mangekyo'
    | 'rinnegan'
    | 'chidori'
    | 'toad_sage_eye'
    | 'oil_mark'
    | 'giant_rasengan'
    | 'kakashi_sharingan'
    | 'raikiri'
    | 'kamui'
    | 'drawer';
  color: string;
  size?: number;
}) {
  switch (name) {
    case 'kakashi_sharingan':
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <circle cx="12" cy="12" r="9.2" stroke={color} strokeWidth="1.6" fill={color} fillOpacity="0.16" />
          <circle cx="12" cy="12" r="5.6" stroke={color} strokeWidth="1.1" strokeOpacity="0.78" />
          <circle cx="12" cy="12" r="2.0" fill={color} />
          <circle cx="12" cy="6.4" r="1.45" fill={color} />
          <path d="M12 5.0C13.8 5.2 14.3 6.7 13.3 7.7" stroke={color} strokeWidth="1.2" strokeLinecap="round" />
          <circle cx="16.85" cy="14.8" r="1.45" fill={color} />
          <path d="M18.1 15.5C17.2 17.0 15.6 16.9 15.3 15.6" stroke={color} strokeWidth="1.2" strokeLinecap="round" />
          <circle cx="7.15" cy="14.8" r="1.45" fill={color} />
          <path d="M5.9 15.5C5.2 14.0 6.2 12.6 7.5 13.0" stroke={color} strokeWidth="1.2" strokeLinecap="round" />
        </svg>
      );
    case 'raikiri':
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path d="M13.8 1.8L5.4 13.0H10.9L8.8 22.2L18.8 10.2H13.0L13.8 1.8Z" stroke={color} strokeWidth="1.55" strokeLinejoin="round" fill={color} fillOpacity="0.20" />
          <path d="M4.8 7.6L8.2 9.8L6.6 11.6M19.2 15.4L16.2 13.8L17.8 11.8" stroke={color} strokeWidth="1.2" strokeLinecap="round" strokeLinejoin="round" />
        </svg>
      );
    case 'kamui':
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <circle cx="12" cy="12" r="9.2" stroke={color} strokeWidth="1.3" strokeOpacity="0.7" />
          <path d="M12 12C12 8.2 15.4 5.4 18.4 7.6C16.2 9.0 14.6 10.5 12 12Z" fill={color} fillOpacity="0.88" />
          <path d="M12 12C15.3 13.9 16.0 18.2 12.6 19.7C12.5 17.1 12.1 14.9 12 12Z" fill={color} fillOpacity="0.88" />
          <path d="M12 12C8.7 13.9 4.6 12.4 5.0 8.7C7.3 9.9 9.3 10.8 12 12Z" fill={color} fillOpacity="0.88" />
          <circle cx="12" cy="12" r="2.0" fill={color} />
        </svg>
      );
    case 'toad_sage_eye':
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path d="M1.8 12C4.5 7 8.2 4.8 12 4.8C15.8 4.8 19.5 7 22.2 12C19.5 17 15.8 19.2 12 19.2C8.2 19.2 4.5 17 1.8 12Z" stroke={color} strokeWidth="1.5" />
          <circle cx="12" cy="12" r="4.4" stroke={color} strokeWidth="1.4" fill={color} fillOpacity="0.22" />
          <rect x="8.4" y="10.9" width="7.2" height="2.2" rx="0.7" fill={color} />
        </svg>
      );
    case 'oil_mark':
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path d="M5.5 6.4L3.6 3.2L8.2 5.2H15.8L20.4 3.2L18.5 6.4L19.4 17.2C19.4 18.4 18.5 19.3 17.3 19.3H6.7C5.5 19.3 4.6 18.4 4.6 17.2L5.5 6.4Z" stroke={color} strokeWidth="1.5" strokeLinejoin="round" />
          <path d="M9.6 9.3C9.6 9.3 7.3 12.1 7.3 13.8C7.3 15 8.3 16 9.6 16C10.9 16 11.9 15 11.9 13.8C11.9 12.1 9.6 9.3 9.6 9.3Z" fill={color} />
          <path d="M13.6 9.2H16.8M13.4 12.4H17M15.2 7.8V15.8" stroke={color} strokeWidth="1.4" strokeLinecap="round" />
        </svg>
      );
    case 'giant_rasengan':
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <circle cx="12" cy="12" r="8.6" stroke={color} strokeWidth="1.4" strokeOpacity="0.85" />
          <path d="M5.4 9.2C7.8 5.4 13.8 4.8 17.6 7.6M18.6 14.8C16.2 18.6 10.2 19.2 6.4 16.4" stroke={color} strokeWidth="1.4" strokeLinecap="round" />
          <path d="M7.6 12C7.6 8.8 10.6 7.1 13.6 7.9M16.4 12C16.4 15.2 13.4 16.9 10.4 16.1" stroke={color} strokeWidth="1.3" strokeLinecap="round" />
          <circle cx="12" cy="12" r="2.3" fill={color} />
        </svg>
      );
    case 'raijin':
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path d="M12 2.5L15 8.5L12 10.5L9 8.5L12 2.5Z" stroke={color} strokeWidth="1.7" strokeLinejoin="round" />
          <path d="M12 8.5L19 5.5L15.5 11.5L12 10.5Z" stroke={color} strokeWidth="1.6" strokeLinejoin="round" />
          <path d="M12 8.5L5 5.5L8.5 11.5L12 10.5Z" stroke={color} strokeWidth="1.6" strokeLinejoin="round" />
          <path d="M12 10.5V19.2" stroke={color} strokeWidth="1.8" strokeLinecap="round" />
          <circle cx="12" cy="20.4" r="1.5" stroke={color} strokeWidth="1.5" />
        </svg>
      );
    case 'eternal_mangekyo':
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <circle cx="12" cy="12" r="9" stroke={color} strokeWidth="1.6" />
          <ellipse cx="12" cy="12" rx="3.1" ry="8.1" stroke={color} strokeWidth="1.35" />
          <ellipse cx="12" cy="12" rx="3.1" ry="8.1" transform="rotate(60 12 12)" stroke={color} strokeWidth="1.35" />
          <ellipse cx="12" cy="12" rx="3.1" ry="8.1" transform="rotate(120 12 12)" stroke={color} strokeWidth="1.35" />
          <circle cx="12" cy="12" r="1.8" fill={color} />
        </svg>
      );
    case 'rinnegan':
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <circle cx="12" cy="12" r="9" stroke={color} strokeWidth="1.4" />
          <circle cx="12" cy="12" r="6" stroke={color} strokeWidth="1.2" />
          <circle cx="12" cy="12" r="3.2" stroke={color} strokeWidth="1.1" />
          <circle cx="12" cy="12" r="1.1" fill={color} />
          <circle cx="12" cy="8.8" r="0.95" fill={color} />
          <circle cx="14.77" cy="13.6" r="0.95" fill={color} />
          <circle cx="9.23" cy="13.6" r="0.95" fill={color} />
          <circle cx="12" cy="18" r="0.95" fill={color} />
          <circle cx="6.8" cy="9" r="0.95" fill={color} />
          <circle cx="17.2" cy="9" r="0.95" fill={color} />
        </svg>
      );
    case 'chidori':
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path d="M13.6 2.2L5.8 13.1H10.9L9.3 21.8L18.2 10.5H12.8L13.6 2.2Z" stroke={color} strokeWidth="1.6" strokeLinejoin="round" />
          <path d="M6.2 7.2L8.7 9.6L7.1 11.1M18.4 15.6L15.9 13.8L17.3 12.1" stroke={color} strokeWidth="1.2" strokeLinecap="round" strokeLinejoin="round" />
        </svg>
      );
    case 'sharingan':
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <circle cx="12" cy="12" r="8.8" stroke={color} strokeWidth="1.7" />
          <circle cx="12" cy="12" r="2.1" fill={color} />
          <path d="M12 5.2C14.8 7.5 15.1 10.5 12 12C8.9 10.5 9.2 7.5 12 5.2Z" stroke={color} strokeWidth="1.5" strokeLinejoin="round" />
          <path d="M17.9 15.4C14.5 16.5 11.8 15.2 12 12C15 10.3 17.5 12 17.9 15.4Z" stroke={color} strokeWidth="1.5" strokeLinejoin="round" />
          <path d="M6.1 15.4C6.5 12 9 10.3 12 12C12.2 15.2 9.5 16.5 6.1 15.4Z" stroke={color} strokeWidth="1.5" strokeLinejoin="round" />
        </svg>
      );
    case 'thunder':
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path d="M13.5 2.5L5.5 13H11.5L10.5 21.5L18.5 11H12.5L13.5 2.5Z" stroke={color} strokeWidth="1.8" strokeLinejoin="round" />
        </svg>
      );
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
