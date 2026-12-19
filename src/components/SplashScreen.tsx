import { useEffect, useState } from 'react';
import { ShinobiEmblem } from './ShinobiBrand';

const PARTICLES = [
  { left: 18, top: 68, size: 4, delay: 0, dur: 4.4, gold: true },
  { left: 32, top: 76, size: 3, delay: 0.5, dur: 5.1, gold: false },
  { left: 46, top: 72, size: 4, delay: 0.2, dur: 4.8, gold: true },
  { left: 60, top: 78, size: 3, delay: 0.8, dur: 5.4, gold: true },
  { left: 74, top: 66, size: 4, delay: 0.4, dur: 4.6, gold: false },
  { left: 26, top: 56, size: 3, delay: 1.1, dur: 5.2, gold: true },
  { left: 68, top: 54, size: 3, delay: 0.6, dur: 4.9, gold: true },
  { left: 52, top: 82, size: 3, delay: 1.3, dur: 5.5, gold: false },
  { left: 39, top: 62, size: 3, delay: 0.9, dur: 4.7, gold: true },
  { left: 82, top: 72, size: 3, delay: 0.3, dur: 5.0, gold: true },
];

export default function SplashScreen({
  allowParticles,
  onComplete,
}: {
  allowParticles: boolean;
  onComplete: () => void;
}) {
  const [phase, setPhase] = useState(0);

  useEffect(() => {
    const t1 = setTimeout(() => setPhase(1), 120);   // emblem appears
    const t2 = setTimeout(() => setPhase(2), 540);   // particles + glow bloom
    const t3 = setTimeout(() => setPhase(3), 980);   // wordmark fades in
    const t4 = setTimeout(() => setPhase(4), 2200);  // fade out
    const t5 = setTimeout(onComplete, 2580);         // enter Discover

    return () => {
      clearTimeout(t1);
      clearTimeout(t2);
      clearTimeout(t3);
      clearTimeout(t4);
      clearTimeout(t5);
    };
  }, [onComplete]);

  return (
    <div
      onClick={onComplete}
      role="button"
      tabIndex={0}
      onKeyDown={(e) => {
        if (e.key === 'Enter' || e.key === ' ') onComplete();
      }}
      aria-label="Skip splash screen"
      className={`fixed inset-0 z-50 flex flex-col items-center justify-center bg-[#090A0D] cursor-pointer transition-opacity duration-400 ${
        phase >= 4 ? 'opacity-0 pointer-events-none' : 'opacity-100'
      }`}
    >
      {/* Subtle atmospheric center wash */}
      <div
        className="absolute inset-0 pointer-events-none transition-opacity duration-700"
        style={{
          opacity: phase >= 2 ? 1 : 0,
          background:
            'radial-gradient(circle at 50% 48%, rgba(232,90,36,0.16) 0%, rgba(217,166,72,0.08) 28%, transparent 58%)',
        }}
      />

      {/* Lightweight chakra particles */}
      {allowParticles && phase >= 2 && (
        <div className="absolute inset-0 overflow-hidden pointer-events-none">
          {PARTICLES.map((p, idx) => (
            <span
              key={idx}
              className="absolute rounded-full animate-shinobi-float"
              style={{
                left: `${p.left}%`,
                top: `${p.top}%`,
                width: p.size,
                height: p.size,
                backgroundColor: p.gold ? '#D9A648' : '#E85A24',
                animationDelay: `${p.delay}s`,
                animationDuration: `${p.dur}s`,
              }}
            />
          ))}
        </div>
      )}

      {/* Circular Shinobi emblem */}
      <div
        className="relative transition-all duration-700 ease-out"
        style={{
          opacity: phase >= 1 ? 1 : 0,
          transform: phase >= 1 ? 'scale(1)' : 'scale(0.8)',
        }}
      >
        <ShinobiEmblem size={112} glow={phase >= 2} />
      </div>

      {/* Wordmark + tagline */}
      <div
        className="mt-8 text-center transition-all duration-700 ease-out px-6"
        style={{
          opacity: phase >= 3 ? 1 : 0,
          transform: phase >= 3 ? 'translateY(0)' : 'translateY(10px)',
        }}
      >
        <h1 className="font-display text-2xl sm:text-3xl font-bold tracking-[0.26em] text-[#F5EFE3]">
          SHINOBI LAUNCHER
        </h1>
        <p className="mt-2 text-xs sm:text-sm tracking-[0.08em] text-[#D9A648]">
          Awaken Your Shinobi World.
        </p>
      </div>

      <span className="absolute bottom-8 text-[11px] text-[#6E6A63] tracking-wide">
        Tap anywhere to enter
      </span>
    </div>
  );
}
