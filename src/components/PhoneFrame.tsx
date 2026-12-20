import { useEffect, useState, type ReactNode } from 'react';
import { Wifi, Signal, Zap } from 'lucide-react';

/**
 * Realistic portrait Android phone frame matching ~720x1612 proportions.
 * Renders an authentic Android status bar (reflecting simulated battery/charging)
 * and a bottom gesture pill bar with zero browser chrome inside the phone screen.
 */
export default function PhoneFrame({
  batteryPercent,
  isCharging,
  statusBarTransparent = false,
  children,
}: {
  batteryPercent: number;
  isCharging: boolean;
  statusBarTransparent?: boolean;
  children: ReactNode;
}) {
  const [now, setNow] = useState(() => new Date());

  useEffect(() => {
    const id = window.setInterval(() => setNow(new Date()), 30000);
    return () => window.clearInterval(id);
  }, []);

  const hours = now.getHours();
  const minutes = String(now.getMinutes()).padStart(2, '0');
  const displayHour = String(hours % 12 || 12);
  const clampedBattery = Math.max(0, Math.min(100, Math.round(batteryPercent)));

  return (
    <div
      className="relative mx-auto flex flex-col overflow-hidden bg-[#090A0D] shadow-[0_32px_90px_rgba(0,0,0,0.85),0_0_0_1px_rgba(255,255,255,0.12)] sm:rounded-[40px] sm:border-[6px] sm:border-[#1B1F28] w-full max-w-[400px] sm:w-[376px] h-[100dvh] sm:h-[812px] sm:max-h-[calc(100dvh-32px)] shrink-0"
      aria-label="Android phone preview"
    >
      {/* Subtle metallic side reflection on desktop bezel */}
      <div className="hidden sm:block pointer-events-none absolute inset-0 rounded-[34px] ring-1 ring-inset ring-white/10 z-50" />

      {/* Camera punch-hole (Android style, desktop frame only) */}
      <div
        className="hidden sm:block pointer-events-none absolute top-[10px] left-1/2 -translate-x-1/2 w-[11px] h-[11px] rounded-full bg-[#050608] ring-1 ring-white/15 z-50"
        aria-hidden="true"
      />

      {/* Android Status Bar */}
      <div
        className={`relative z-40 flex items-center justify-between px-5 pt-2.5 pb-1 text-[11px] font-semibold tracking-tight text-[#F5EFE3] select-none shrink-0 ${
          statusBarTransparent ? 'bg-transparent' : 'bg-[#090A0D]/95 backdrop-blur-md'
        }`}
      >
        <span className="tabular-nums w-12">
          {displayHour}:{minutes}
        </span>

        {/* Gap for punch-hole */}
        <span className="w-8" aria-hidden="true" />

        <div className="flex items-center gap-1.5 text-[#F5EFE3]/90">
          <Signal className="w-3 h-3" strokeWidth={2.3} />
          <Wifi className="w-3 h-3" strokeWidth={2.3} />
          <div className="flex items-center gap-0.5 ml-0.5" title={`Simulated battery: ${clampedBattery}%`}>
            <div className="relative w-[19px] h-[10px] rounded-[2.5px] border border-[#F5EFE3]/75 p-[1.5px] flex items-center">
              <div
                className="h-full rounded-[1px] transition-all duration-300"
                style={{
                  width: `${clampedBattery}%`,
                  backgroundColor: isCharging
                    ? '#F0B342'
                    : clampedBattery <= 15
                      ? '#E05252'
                      : '#F5EFE3',
                }}
              />
              {isCharging && (
                <Zap
                  className="absolute left-1/2 top-1/2 -translate-x-1/2 -translate-y-1/2 w-2.5 h-2.5 text-[#090A0D] fill-[#FFE59E]"
                  strokeWidth={2.4}
                />
              )}
            </div>
            <div className="w-[1.5px] h-[4px] rounded-r-full bg-[#F5EFE3]/60" />
          </div>
        </div>
      </div>

      {/* Main Screen Area */}
      <div className="relative flex-1 min-h-0 flex flex-col overflow-hidden">
        {children}
      </div>

      {/* Android Gesture Navigation Pill */}
      <div
        className={`relative z-40 flex items-center justify-center py-2 shrink-0 pointer-events-none ${
          statusBarTransparent ? 'bg-gradient-to-t from-[#090A0D]/70 to-transparent' : 'bg-[#090A0D]/95'
        }`}
        aria-hidden="true"
      >
        <div className="w-28 h-[4px] rounded-full bg-[#F5EFE3]/38" />
      </div>
    </div>
  );
}
