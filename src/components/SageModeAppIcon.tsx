import {
  Camera,
  Calculator,
  Clock,
  Folder,
  Gamepad2,
  Globe,
  Image,
  MapPin,
  MessageCircle,
  Music,
  Phone,
  Play,
  Settings,
  ShoppingBag,
  Snowflake,
} from 'lucide-react';
import type { DemoAppEntry, IconSize } from '../data/themes';
import { ShinobiEmblem } from './ShinobiBrand';

/**
 * Mirrors `SageModeAppIcon.kt`:
 * Obsidian-black surface, refined gold/chakra-orange rim, subtle sage accent,
 * rounded-square geometry, and immediately recognizable app identities.
 */
export default function SageModeAppIcon({
  app,
  size = 'standard',
  pixelOverride,
}: {
  app: DemoAppEntry;
  size?: IconSize;
  pixelOverride?: number;
}) {
  const px =
    pixelOverride ?? (size === 'compact' ? 42 : size === 'large' ? 54 : 48);
  const iconPx = Math.round(px * 0.44);
  const isFrozen = Boolean(app.isFrozen);

  const renderGlyph = () => {
    switch (app.glyph) {
      case 'hub':
        return <ShinobiEmblem size={Math.round(px * 0.62)} glow={false} />;
      case 'whatsapp':
        return (
          <div className="relative flex items-center justify-center">
            <MessageCircle
              style={{ width: iconPx, height: iconPx, color: '#5FA36E' }}
              strokeWidth={2.2}
            />
            <Phone
              style={{
                width: Math.round(iconPx * 0.42),
                height: Math.round(iconPx * 0.42),
                color: '#F5EFE3',
              }}
              className="absolute"
              strokeWidth={2.4}
            />
          </div>
        );
      case 'youtube':
        return (
          <div
            className="flex items-center justify-center rounded-[7px]"
            style={{
              width: Math.round(iconPx * 1.18),
              height: Math.round(iconPx * 0.84),
              backgroundColor: 'rgba(224,82,38,0.22)',
              border: '1px solid rgba(224,82,38,0.68)',
            }}
          >
            <Play
              style={{ width: Math.round(iconPx * 0.56), height: Math.round(iconPx * 0.56) }}
              className="text-[#F5EFE3] fill-[#F5EFE3] ml-[1px]"
            />
          </div>
        );
      case 'instagram':
        return (
          <div
            className="flex items-center justify-center rounded-[7px]"
            style={{
              width: Math.round(iconPx * 1.02),
              height: Math.round(iconPx * 1.02),
              border: '1.8px solid #F0B342',
              background:
                'linear-gradient(135deg, rgba(224,82,38,0.28) 0%, rgba(240,179,66,0.2) 100%)',
            }}
          >
            <div
              className="rounded-full border-[1.7px] border-[#F5EFE3]"
              style={{ width: Math.round(iconPx * 0.46), height: Math.round(iconPx * 0.46) }}
            />
          </div>
        );
      case 'tiktok':
        return (
          <svg
            width={iconPx}
            height={iconPx}
            viewBox="0 0 24 24"
            fill="none"
            aria-hidden="true"
          >
            <path
              d="M14.5 4v10.2a3.3 3.3 0 1 1-2.6-3.22"
              stroke="#F0B342"
              strokeWidth="2.1"
              strokeLinecap="round"
              strokeLinejoin="round"
            />
            <path
              d="M14.5 4c.5 2.4 2.1 4 4.5 4.3"
              stroke="#E05226"
              strokeWidth="2.1"
              strokeLinecap="round"
            />
          </svg>
        );
      case 'chrome':
        return <Globe style={{ width: iconPx, height: iconPx, color: '#F0B342' }} strokeWidth={1.9} />;
      case 'play':
        return <ShoppingBag style={{ width: iconPx, height: iconPx, color: '#6B8E6E' }} strokeWidth={1.9} />;
      case 'phone':
        return <Phone style={{ width: iconPx, height: iconPx, color: '#6B8E6E' }} strokeWidth={2} />;
      case 'messages':
        return <MessageCircle style={{ width: iconPx, height: iconPx, color: '#F0B342' }} strokeWidth={2} />;
      case 'camera':
        return <Camera style={{ width: iconPx, height: iconPx, color: '#F5EFE3' }} strokeWidth={1.9} />;
      case 'gallery':
        return <Image style={{ width: iconPx, height: iconPx, color: '#E05226' }} strokeWidth={1.9} />;
      case 'music':
        return <Music style={{ width: iconPx, height: iconPx, color: '#F0B342' }} strokeWidth={2} />;
      case 'maps':
        return <MapPin style={{ width: iconPx, height: iconPx, color: '#6B8E6E' }} strokeWidth={2} />;
      case 'calculator':
        return <Calculator style={{ width: iconPx, height: iconPx, color: '#C7BFB0' }} strokeWidth={1.9} />;
      case 'clock':
        return <Clock style={{ width: iconPx, height: iconPx, color: '#F0B342' }} strokeWidth={1.9} />;
      case 'files':
        return <Folder style={{ width: iconPx, height: iconPx, color: '#E08F42' }} strokeWidth={1.9} />;
      case 'settings':
        return <Settings style={{ width: iconPx, height: iconPx, color: '#C7BFB0' }} strokeWidth={1.9} />;
      case 'game':
        return <Gamepad2 style={{ width: iconPx, height: iconPx, color: '#E05226' }} strokeWidth={2} />;
      case 'frozen':
        return <Snowflake style={{ width: iconPx, height: iconPx, color: '#8BB8FF' }} strokeWidth={1.9} />;
    }
  };

  return (
    <div
      className="relative flex items-center justify-center shrink-0 select-none overflow-hidden transition-transform duration-150 group-active:scale-95"
      style={{
        width: px,
        height: px,
        borderRadius: Math.round(px * 0.28),
        background: isFrozen
          ? 'linear-gradient(150deg, #131B26 0%, #0C1018 100%)'
          : 'linear-gradient(150deg, #1A1D26 0%, #0E1016 58%, #090A0D 100%)',
        border: isFrozen
          ? '1px solid rgba(139,184,255,0.45)'
          : '1px solid rgba(240,179,66,0.28)',
        boxShadow: isFrozen
          ? 'inset 0 1px 0 rgba(139,184,255,0.18), 0 6px 14px rgba(0,0,0,0.45)'
          : 'inset 0 1px 0 rgba(255,229,158,0.18), 0 6px 16px rgba(0,0,0,0.52)',
      }}
    >
      {/* Subtle internal aura matching Sage Mode palette */}
      <span
        className="pointer-events-none absolute inset-0 opacity-65"
        style={{
          background: isFrozen
            ? 'radial-gradient(circle at 50% 24%, rgba(139,184,255,0.16) 0%, transparent 66%)'
            : `radial-gradient(circle at 50% 18%, ${app.accent}24 0%, transparent 66%)`,
        }}
      />

      {/* Tiny chakra corner accent dot */}
      {!isFrozen && app.glyph !== 'hub' && (
        <span
          className="pointer-events-none absolute top-[5px] right-[5px] w-[4px] h-[4px] rounded-full"
          style={{
            backgroundColor: app.accent,
            opacity: 0.72,
          }}
        />
      )}

      <span className="relative z-10 flex items-center justify-center">{renderGlyph()}</span>

      {/* Frozen badge */}
      {isFrozen && (
        <span
          className="absolute bottom-[3px] right-[3px] w-3 h-3 rounded-full bg-[#1C2A40] border border-[#8BB8FF]/60 flex items-center justify-center"
          title="Frozen / Disabled App"
        >
          <Snowflake className="w-2 h-2 text-[#8BB8FF]" strokeWidth={2.5} />
        </span>
      )}
    </div>
  );
}
