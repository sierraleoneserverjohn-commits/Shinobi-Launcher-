/* eslint-disable */
/**
 * AUTO-GENERATED FILE — DO NOT EDIT MANUALLY.
 *
 * Single source of truth generated directly from:
 *   - android/app/src/main/java/com/shinobi/launcher/theme/ThemePackRegistry.kt
 *   - android/app/src/main/java/com/shinobi/launcher/theme/packs/*.kt
 *   - android/app/src/main/java/com/shinobi/launcher/core/data/WallpaperRegistry.kt
 *   - android/app/src/main/assets/themes/**
 *
 * Regenerated automatically by Vite (dev & build) and `npm run sync:themes`.
 */

import type {
  AnimeCollection,
  ThemePackItem,
  ThemeSyncDiagnostic,
  WallpaperItem,
} from './themeTypes';

export const GENERATED_REGISTRY_META = {
  "schemaVersion": 1,
  "sourceRoot": "android/app/src/main/java/com/shinobi/launcher/theme",
  "registryHash": "445f17cdce3a",
  "packCount": 7,
  "collectionCount": 4,
  "wallpaperCount": 48
} as const;

export const GENERATED_DEFAULT_PACK_ID: string = "naruto_sage_mode";

export const GENERATED_SYNC_DIAGNOSTICS: ThemeSyncDiagnostic[] = [];

export const GENERATED_ANIME_COLLECTIONS: AnimeCollection[] = [
  {
    "id": "naruto",
    "name": "Naruto",
    "subtitle": "Sage Mode, Kurama, Yellow Flash, Shadow, Toad Sage & Copy Ninja",
    "isAvailable": true,
    "packCount": 6,
    "accent": "#E85A24",
    "previewAssetPath": "themes/naruto_kurama/kurama_banner.jpg",
    "previewAssetUrl": "/android-theme-assets/themes/naruto_kurama/kurama_banner.jpg?v=my7w0esa"
  },
  {
    "id": "itachi",
    "name": "Itachi Uchiha",
    "subtitle": "Mangekyō Awakening",
    "isAvailable": true,
    "packCount": 1,
    "accent": "#D92738",
    "previewAssetPath": "themes/itachi_akatsuki/itachi_banner.webp",
    "previewAssetUrl": "/android-theme-assets/themes/itachi_akatsuki/itachi_banner.webp?v=my7w0etl"
  },
  {
    "id": "other_anime",
    "name": "Other Anime",
    "subtitle": "Coming soon",
    "isAvailable": false,
    "packCount": 0,
    "accent": "#D9A648",
    "previewAssetPath": null,
    "previewAssetUrl": null
  },
  {
    "id": "new_collections",
    "name": "New Collections",
    "subtitle": "Planned future editions",
    "isAvailable": false,
    "packCount": 0,
    "accent": "#6B8E6E",
    "previewAssetPath": null,
    "previewAssetUrl": null
  }
];

export const GENERATED_THEME_PACKS: ThemePackItem[] = [
  {
    "objectName": "NarutoSageModePack",
    "sourceFile": "android/app/src/main/java/com/shinobi/launcher/theme/packs/NarutoSageModePack.kt",
    "id": "naruto_sage_mode",
    "collectionId": "naruto",
    "collectionName": "Naruto",
    "character": "Naruto",
    "transformation": "Sage Mode",
    "editionTitle": "NARUTO — SAGE MODE EDITION",
    "tagline": "Natural energy. Unshakeable focus.",
    "description": "Dark glass surfaces accented with Sage cloak vermilion, warm senjutsu gold, and Mount Myoboku stone tones. Designed for portrait clarity and low battery overhead.",
    "layoutVariant": "sage_mode",
    "layoutVariantRaw": "SAGE_MODE",
    "primaryAccent": "#E05226",
    "secondaryAccent": "#F0B342",
    "tertiaryAccent": "#6B8E6E",
    "paletteTokens": {
      "backgroundDeep": "#0A0B0E",
      "backgroundMid": "#15171C",
      "surfaceGlass": "#18191E",
      "surfaceGlassElevated": "#222126",
      "borderHairline": "rgba(246,231,207,0.16)",
      "primaryAccent": "#E05226",
      "secondaryAccent": "#F0B342",
      "sageAccent": "#6B8E6E",
      "textPrimary": "#F5EFE3",
      "textSecondary": "#CBBFA9",
      "textMuted": "#8B8477",
      "particlePrimary": "#F0B342",
      "particleSecondary": "#8AB58D"
    },
    "palette": [
      {
        "name": "Background",
        "hex": "#0A0B0E"
      },
      {
        "name": "Primary",
        "hex": "#E05226"
      },
      {
        "name": "Secondary",
        "hex": "#F0B342"
      },
      {
        "name": "Accent",
        "hex": "#6B8E6E"
      },
      {
        "name": "Foreground",
        "hex": "#F5EFE3"
      }
    ],
    "greetingsByHour": [
      {
        "startHourInclusive": 5,
        "endHourExclusive": 12,
        "line": "Dawn training begins.",
        "subline": "Natural energy is sharpest at sunrise."
      },
      {
        "startHourInclusive": 12,
        "endHourExclusive": 17,
        "line": "Hold your stance.",
        "subline": "Calm mind, clear perception."
      },
      {
        "startHourInclusive": 17,
        "endHourExclusive": 21,
        "line": "Dusk over the valley.",
        "subline": "Quiet focus before nightfall."
      },
      {
        "startHourInclusive": 0,
        "endHourExclusive": 5,
        "line": "Stillness in the dark.",
        "subline": "Rest restores the reserve."
      },
      {
        "startHourInclusive": 21,
        "endHourExclusive": 24,
        "line": "Night watch active.",
        "subline": "Conserve energy until morning."
      }
    ],
    "motivationalQuotes": [
      "NEVER ABANDON YOUR WAY.",
      "BELIEVE IN THE PATH AHEAD.",
      "YOUR PAIN CAN BECOME YOUR STRENGTH.",
      "NEVER GIVE UP ON YOUR DREAM.",
      "EVEN THE LONELY CAN FIND THEIR WAY."
    ],
    "clockSpec": {
      "hourColorRole": "TEXT_PRIMARY",
      "minuteColorRole": "SECONDARY",
      "letterSpacingSp": -2.5,
      "dividerEmblem": true
    },
    "widgetSpec": {
      "cornerRadiusDp": 20,
      "glassAlpha": 0.56,
      "borderAlpha": 0.14,
      "useWarmTopScrim": true
    },
    "drawerSpec": {
      "sheetCornerRadiusDp": 28,
      "backdropScrimAlpha": 0.82,
      "searchPlaceholder": "Search installed apps..."
    },
    "motionSpec": {
      "particleDriftSpeed": 0.3,
      "particleSizeMinDp": 1.6,
      "particleSizeMaxDp": 4,
      "drawerSpringDamping": 0.84,
      "onboardingFadeMillis": 520
    },
    "brandEmblemDrawable": "ic_emblem_sage_eye",
    "artworkUrls": {
      "discoverHero": "/android-theme-assets/themes/naruto_sage_mode/naruto_sage_banner.webp?v=my7w0eta",
      "coverPortrait": "/android-theme-assets/themes/naruto_sage_mode/naruto_sage_portrait.webp?v=my7w0erq",
      "detailHero": "/android-theme-assets/themes/naruto_sage_mode/naruto_sage_banner.webp?v=my7w0eta",
      "homeWallpaper": "/android-theme-assets/themes/naruto_sage_mode/naruto_sage_home.webp?v=my7w0ety",
      "characterCutout": "/android-theme-assets/themes/naruto_sage_mode/naruto_sage_portrait.webp?v=my7w0erq",
      "previewWallpaper": "/android-theme-assets/themes/naruto_sage_mode/naruto_sage_hero.webp?v=my7w0ew1",
      "iconsShowcase": "/android-theme-assets/themes/naruto_sage_mode/naruto_sage_banner.webp?v=my7w0eta"
    },
    "expectedAssets": {
      "discoverHero": "themes/naruto_sage_mode/naruto_sage_banner.webp",
      "coverPortrait": "themes/naruto_sage_mode/naruto_sage_portrait.webp",
      "detailHero": "themes/naruto_sage_mode/naruto_sage_banner.webp",
      "homeWallpaper": "themes/naruto_sage_mode/naruto_sage_home.webp",
      "characterCutout": "themes/naruto_sage_mode/naruto_sage_portrait.webp",
      "previewWallpaper": "themes/naruto_sage_mode/naruto_sage_hero.webp",
      "iconsShowcase": "themes/naruto_sage_mode/naruto_sage_banner.webp"
    },
    "extraAssets": {},
    "expectedExtraAssets": {},
    "assetStatus": {
      "missing": [],
      "verified": [
        "themes/naruto_sage_mode/naruto_sage_banner.webp",
        "themes/naruto_sage_mode/naruto_sage_hero.webp",
        "themes/naruto_sage_mode/naruto_sage_home.webp",
        "themes/naruto_sage_mode/naruto_sage_portrait.webp"
      ],
      "isComplete": true
    },
    "emblems": [
      {
        "slot": "phone",
        "label": "Signal",
        "key": "spiral",
        "color": "#E05226",
        "colorRole": "PRIMARY",
        "assetPath": "themes/naruto_sage_mode/shortcuts/art_phone_sage.png"
      },
      {
        "slot": "messages",
        "label": "Scroll",
        "key": "scroll",
        "color": "#F0B342",
        "colorRole": "SECONDARY",
        "assetPath": "themes/naruto_sage_mode/shortcuts/art_messages_scroll.png"
      },
      {
        "slot": "camera",
        "label": "Lens",
        "key": "sage",
        "color": "#F0B342",
        "colorRole": "SECONDARY",
        "assetPath": "themes/naruto_sage_mode/shortcuts/art_camera_eye.png"
      },
      {
        "slot": "gallery",
        "label": "Archive",
        "key": "flame",
        "color": "#E05226",
        "colorRole": "PRIMARY",
        "assetPath": "themes/naruto_sage_mode/shortcuts/art_gallery_cloak.png"
      },
      {
        "slot": "music",
        "label": "Pulse",
        "key": "thunder",
        "color": "#6B8E6E",
        "colorRole": "SAGE",
        "assetPath": "themes/naruto_sage_mode/shortcuts/art_music_myoboku.png"
      },
      {
        "slot": "browser",
        "label": "Scout",
        "key": "shuriken",
        "color": "#6B8E6E",
        "colorRole": "SAGE",
        "assetPath": "themes/naruto_sage_mode/shortcuts/art_browser_horizon.png"
      },
      {
        "slot": "settings",
        "label": "Forge",
        "key": "seal",
        "color": "#F5EFE3",
        "colorRole": "TEXT_PRIMARY",
        "assetPath": "themes/naruto_sage_mode/shortcuts/art_settings_seal.png"
      }
    ],
    "contentHash": "d1b29cb093aa"
  },
  {
    "objectName": "NarutoKuramaPack",
    "sourceFile": "android/app/src/main/java/com/shinobi/launcher/theme/packs/NarutoKuramaPack.kt",
    "id": "naruto_kurama",
    "collectionId": "naruto",
    "collectionName": "Naruto",
    "character": "Naruto",
    "transformation": "Kurama Edition",
    "editionTitle": "KURAMA EDITION — THE NINE-TAILS AWAKENED",
    "tagline": "The Nine-Tails Awakened.",
    "description": "Volcanic obsidian surfaces forged in fiery crimson, chakra orange, and molten gold. Features a completely redesigned Nine-Tails Clock, Chakra Orbit shortcut arc, fiery charging gauge, crimson-gold dock, and dedicated Kurama app drawer.",
    "layoutVariant": "kurama_orbit",
    "layoutVariantRaw": "KURAMA_ORBIT",
    "primaryAccent": "#C92820",
    "secondaryAccent": "#FFB627",
    "tertiaryAccent": "#F26419",
    "paletteTokens": {
      "backgroundDeep": "#070506",
      "backgroundMid": "#140A0B",
      "surfaceGlass": "#180C0E",
      "surfaceGlassElevated": "#231013",
      "borderHairline": "rgba(255,155,66,0.19)",
      "primaryAccent": "#C92820",
      "secondaryAccent": "#FFB627",
      "sageAccent": "#F26419",
      "textPrimary": "#FFF5EB",
      "textSecondary": "#E0C8B8",
      "textMuted": "#9C7B72",
      "particlePrimary": "#FFB627",
      "particleSecondary": "#E83A28"
    },
    "palette": [
      {
        "name": "Background",
        "hex": "#070506"
      },
      {
        "name": "Primary",
        "hex": "#C92820"
      },
      {
        "name": "Secondary",
        "hex": "#FFB627"
      },
      {
        "name": "Accent",
        "hex": "#F26419"
      },
      {
        "name": "Foreground",
        "hex": "#FFF5EB"
      }
    ],
    "greetingsByHour": [
      {
        "startHourInclusive": 5,
        "endHourExclusive": 12,
        "line": "The seal awakens.",
        "subline": "Dawn ignites the nine-tails reserve."
      },
      {
        "startHourInclusive": 12,
        "endHourExclusive": 17,
        "line": "Steady the flame.",
        "subline": "Channel raw chakra with precision."
      },
      {
        "startHourInclusive": 17,
        "endHourExclusive": 21,
        "line": "Crimson over the horizon.",
        "subline": "Kurama's aura intensifies at dusk."
      },
      {
        "startHourInclusive": 0,
        "endHourExclusive": 5,
        "line": "Quiet ember watch.",
        "subline": "Deep volcanic stillness before dawn."
      },
      {
        "startHourInclusive": 21,
        "endHourExclusive": 24,
        "line": "Night chakra active.",
        "subline": "The Nine-Tails keeps watch."
      }
    ],
    "motivationalQuotes": [
      "TURN YOUR PAIN INTO POWER.",
      "TRUE STRENGTH COMES FROM WITHIN.",
      "RISE BEYOND YOUR LIMITS.",
      "EVEN DARKNESS CAN BECOME LIGHT.",
      "YOUR PAST DOES NOT DEFINE YOU."
    ],
    "clockSpec": {
      "hourColorRole": "TEXT_PRIMARY",
      "minuteColorRole": "SECONDARY",
      "letterSpacingSp": -1.2,
      "dividerEmblem": true
    },
    "widgetSpec": {
      "cornerRadiusDp": 14,
      "glassAlpha": 0.72,
      "borderAlpha": 0.28,
      "useWarmTopScrim": false
    },
    "drawerSpec": {
      "sheetCornerRadiusDp": 24,
      "backdropScrimAlpha": 0.88,
      "searchPlaceholder": "Search apps in Kurama..."
    },
    "motionSpec": {
      "particleDriftSpeed": 0.45,
      "particleSizeMinDp": 1.6,
      "particleSizeMaxDp": 4.6,
      "drawerSpringDamping": 0.78,
      "onboardingFadeMillis": 480
    },
    "brandEmblemDrawable": "ic_emblem_flame",
    "artworkUrls": {
      "discoverHero": "/android-theme-assets/themes/naruto_kurama/kurama_banner.jpg?v=my7w0esa",
      "coverPortrait": "/android-theme-assets/themes/naruto_kurama/kurama_portrait.jpg?v=my7w0eul",
      "detailHero": "/android-theme-assets/themes/naruto_kurama/kurama_banner.jpg?v=my7w0esa",
      "homeWallpaper": "/android-theme-assets/themes/naruto_kurama/kurama_home.jpg?v=my7w0ewn",
      "characterCutout": "/android-theme-assets/themes/naruto_kurama/kurama_portrait.jpg?v=my7w0eul",
      "previewWallpaper": "/android-theme-assets/themes/naruto_kurama/kurama_home.jpg?v=my7w0ewn",
      "iconsShowcase": "/android-theme-assets/themes/naruto_kurama/kurama_banner.jpg?v=my7w0esa"
    },
    "expectedAssets": {
      "discoverHero": "themes/naruto_kurama/kurama_banner.jpg",
      "coverPortrait": "themes/naruto_kurama/kurama_portrait.jpg",
      "detailHero": "themes/naruto_kurama/kurama_banner.jpg",
      "homeWallpaper": "themes/naruto_kurama/kurama_home.jpg",
      "characterCutout": "themes/naruto_kurama/kurama_portrait.jpg",
      "previewWallpaper": "themes/naruto_kurama/kurama_home.jpg",
      "iconsShowcase": "themes/naruto_kurama/kurama_banner.jpg"
    },
    "extraAssets": {},
    "expectedExtraAssets": {},
    "assetStatus": {
      "missing": [],
      "verified": [
        "themes/naruto_kurama/kurama_banner.jpg",
        "themes/naruto_kurama/kurama_home.jpg",
        "themes/naruto_kurama/kurama_portrait.jpg"
      ],
      "isComplete": true
    },
    "emblems": [
      {
        "slot": "phone",
        "label": "Call",
        "key": "flame",
        "color": "#FFB627",
        "colorRole": "SECONDARY",
        "assetPath": "themes/naruto_kurama/kurama_portrait.jpg"
      },
      {
        "slot": "messages",
        "label": "Scroll",
        "key": "scroll",
        "color": "#F26419",
        "colorRole": "SAGE",
        "assetPath": "themes/naruto_kurama/kurama_portrait.jpg"
      },
      {
        "slot": "camera",
        "label": "Focus",
        "key": "sage",
        "color": "#C92820",
        "colorRole": "PRIMARY",
        "assetPath": "themes/naruto_kurama/kurama_portrait.jpg"
      },
      {
        "slot": "gallery",
        "label": "Vault",
        "key": "flame",
        "color": "#FFB627",
        "colorRole": "SECONDARY",
        "assetPath": "themes/naruto_kurama/kurama_portrait.jpg"
      },
      {
        "slot": "music",
        "label": "Roar",
        "key": "thunder",
        "color": "#C92820",
        "colorRole": "PRIMARY",
        "assetPath": "themes/naruto_kurama/kurama_portrait.jpg"
      },
      {
        "slot": "browser",
        "label": "Hunt",
        "key": "shuriken",
        "color": "#F26419",
        "colorRole": "SAGE",
        "assetPath": "themes/naruto_kurama/kurama_portrait.jpg"
      },
      {
        "slot": "settings",
        "label": "Seal",
        "key": "seal",
        "color": "#FFF5EB",
        "colorRole": "TEXT_PRIMARY",
        "assetPath": "themes/naruto_kurama/kurama_portrait.jpg"
      }
    ],
    "contentHash": "f9a128b23f40"
  },
  {
    "objectName": "MinatoYellowFlashPack",
    "sourceFile": "android/app/src/main/java/com/shinobi/launcher/theme/packs/MinatoYellowFlashPack.kt",
    "id": "minato_yellow_flash",
    "collectionId": "naruto",
    "collectionName": "Naruto",
    "character": "Minato Namikaze",
    "transformation": "The Yellow Flash",
    "editionTitle": "MINATO NAMIKAZE EDITION — THE YELLOW FLASH",
    "tagline": "The Yellow Flash of the Leaf.",
    "description": "Midnight Hokage sanctuary charged with brilliant Yellow Flash gold, crisp white coat contrast, and electric-blue Rasengan energy. Features real Yellow Flash teleportation bursts, rotating Flying Raijin kunai & Hiraishin seals, swirling Rasengan depth core, and Flying Raijin navigation.",
    "layoutVariant": "minato_flash",
    "layoutVariantRaw": "MINATO_FLASH",
    "primaryAccent": "#F5C542",
    "secondaryAccent": "#FFD84D",
    "tertiaryAccent": "#38BDF8",
    "paletteTokens": {
      "backgroundDeep": "#080A10",
      "backgroundMid": "#121622",
      "surfaceGlass": "#121620",
      "surfaceGlassElevated": "#1A1F2D",
      "borderHairline": "rgba(245,197,66,0.3)",
      "primaryAccent": "#F5C542",
      "secondaryAccent": "#FFD84D",
      "sageAccent": "#38BDF8",
      "textPrimary": "#F8FAFC",
      "textSecondary": "#E2E8F0",
      "textMuted": "#94A3B8",
      "particlePrimary": "#FFD84D",
      "particleSecondary": "#38BDF8"
    },
    "palette": [
      {
        "name": "Background",
        "hex": "#080A10"
      },
      {
        "name": "Primary",
        "hex": "#F5C542"
      },
      {
        "name": "Secondary",
        "hex": "#FFD84D"
      },
      {
        "name": "Accent",
        "hex": "#38BDF8"
      },
      {
        "name": "Foreground",
        "hex": "#F8FAFC"
      }
    ],
    "greetingsByHour": [
      {
        "startHourInclusive": 5,
        "endHourExclusive": 12,
        "line": "Faster than first light.",
        "subline": "Yellow Flash watch above the Hokage Monument."
      },
      {
        "startHourInclusive": 12,
        "endHourExclusive": 17,
        "line": "Marked by Flying Raijin.",
        "subline": "Instantaneous precision across every formula seal."
      },
      {
        "startHourInclusive": 17,
        "endHourExclusive": 21,
        "line": "Fourth Hokage's resolve.",
        "subline": "Golden chakra illuminates the village dusk."
      },
      {
        "startHourInclusive": 0,
        "endHourExclusive": 5,
        "line": "Flash in the midnight sky.",
        "subline": "Rasengan hums beneath silent Konoha cliffs."
      },
      {
        "startHourInclusive": 21,
        "endHourExclusive": 24,
        "line": "Konoha's Yellow Flash.",
        "subline": "Hiraishin markers stand ready at every corner."
      }
    ],
    "motivationalQuotes": [
      "PROTECT WHAT MATTERS MOST.",
      "SPEED MEANS NOTHING WITHOUT PURPOSE.",
      "BE THE LIGHT IN SOMEONE'S DARKNESS.",
      "GREATNESS BEGINS WITH RESPONSIBILITY.",
      "LEAVE A LEGACY WORTH REMEMBERING."
    ],
    "clockSpec": {
      "hourColorRole": "TEXT_PRIMARY",
      "minuteColorRole": "SECONDARY",
      "letterSpacingSp": -1.6,
      "dividerEmblem": true
    },
    "widgetSpec": {
      "cornerRadiusDp": 16,
      "glassAlpha": 0.8,
      "borderAlpha": 0.34,
      "useWarmTopScrim": false
    },
    "drawerSpec": {
      "sheetCornerRadiusDp": 24,
      "backdropScrimAlpha": 0.88,
      "searchPlaceholder": "Search via Flying Raijin..."
    },
    "motionSpec": {
      "particleDriftSpeed": 0.42,
      "particleSizeMinDp": 1.4,
      "particleSizeMaxDp": 4,
      "drawerSpringDamping": 0.8,
      "onboardingFadeMillis": 480
    },
    "brandEmblemDrawable": "ic_emblem_flying_raijin",
    "artworkUrls": {
      "discoverHero": "/android-theme-assets/themes/minato_yellow_flash/minato_banner.webp?v=my7w0ets",
      "coverPortrait": "/android-theme-assets/themes/minato_yellow_flash/minato_cutout.webp?v=my7w0erh",
      "detailHero": "/android-theme-assets/themes/minato_yellow_flash/minato_banner.webp?v=my7w0ets",
      "homeWallpaper": "/android-theme-assets/themes/minato_yellow_flash/minato_home.webp?v=my7w0exo",
      "characterCutout": "/android-theme-assets/themes/minato_yellow_flash/minato_cutout.webp?v=my7w0erh",
      "previewWallpaper": "/android-theme-assets/themes/minato_yellow_flash/minato_home.webp?v=my7w0exo",
      "iconsShowcase": "/android-theme-assets/themes/minato_yellow_flash/minato_banner.webp?v=my7w0ets"
    },
    "expectedAssets": {
      "discoverHero": "themes/minato_yellow_flash/minato_banner.webp",
      "coverPortrait": "themes/minato_yellow_flash/minato_cutout.webp",
      "detailHero": "themes/minato_yellow_flash/minato_banner.webp",
      "homeWallpaper": "themes/minato_yellow_flash/minato_home.webp",
      "characterCutout": "themes/minato_yellow_flash/minato_cutout.webp",
      "previewWallpaper": "themes/minato_yellow_flash/minato_home.webp",
      "iconsShowcase": "themes/minato_yellow_flash/minato_banner.webp"
    },
    "extraAssets": {
      "bgSkyLayer": "/android-theme-assets/themes/minato_yellow_flash/minato_bg_sky.webp?v=my7w0exd",
      "foregroundCutout": "/android-theme-assets/themes/minato_yellow_flash/minato_cutout.webp?v=my7w0erh"
    },
    "expectedExtraAssets": {
      "bgSkyLayer": "themes/minato_yellow_flash/minato_bg_sky.webp",
      "foregroundCutout": "themes/minato_yellow_flash/minato_cutout.webp"
    },
    "assetStatus": {
      "missing": [],
      "verified": [
        "themes/minato_yellow_flash/minato_banner.webp",
        "themes/minato_yellow_flash/minato_bg_sky.webp",
        "themes/minato_yellow_flash/minato_cutout.webp",
        "themes/minato_yellow_flash/minato_home.webp"
      ],
      "isComplete": true
    },
    "emblems": [
      {
        "slot": "phone",
        "label": "Flash",
        "key": "raijin",
        "color": "#FFD84D",
        "colorRole": "SECONDARY",
        "assetPath": "themes/minato_yellow_flash/minato_portrait.webp"
      },
      {
        "slot": "messages",
        "label": "Scroll",
        "key": "scroll",
        "color": "#F5C542",
        "colorRole": "PRIMARY",
        "assetPath": "themes/minato_yellow_flash/minato_portrait.webp"
      },
      {
        "slot": "camera",
        "label": "Sight",
        "key": "sage",
        "color": "#38BDF8",
        "colorRole": "SAGE",
        "assetPath": "themes/minato_yellow_flash/minato_portrait.webp"
      },
      {
        "slot": "gallery",
        "label": "Legacy",
        "key": "flame",
        "color": "#F5C542",
        "colorRole": "PRIMARY",
        "assetPath": "themes/minato_yellow_flash/minato_portrait.webp"
      },
      {
        "slot": "music",
        "label": "Pulse",
        "key": "thunder",
        "color": "#38BDF8",
        "colorRole": "SAGE",
        "assetPath": "themes/minato_yellow_flash/minato_portrait.webp"
      },
      {
        "slot": "browser",
        "label": "Spiral",
        "key": "spiral",
        "color": "#FFD84D",
        "colorRole": "SECONDARY",
        "assetPath": "themes/minato_yellow_flash/minato_portrait.webp"
      },
      {
        "slot": "settings",
        "label": "Seal",
        "key": "seal",
        "color": "#F8FAFC",
        "colorRole": "TEXT_PRIMARY",
        "assetPath": "themes/minato_yellow_flash/minato_portrait.webp"
      }
    ],
    "contentHash": "bd3fb190316f"
  },
  {
    "objectName": "SasukeUltimateShadowPack",
    "sourceFile": "android/app/src/main/java/com/shinobi/launcher/theme/packs/SasukeUltimateShadowPack.kt",
    "id": "sasuke_ultimate_shadow",
    "collectionId": "naruto",
    "collectionName": "Naruto",
    "character": "Sasuke Uchiha",
    "transformation": "Ultimate Shadow",
    "editionTitle": "SASUKE UCHIHA EDITION — ULTIMATE SHADOW",
    "tagline": "Shadow Hokage. Eternal Eyes.",
    "description": "Obsidian sanctuary forged from deep Susanoo violet, razor-sharp Eternal Mangekyō crimson, and crackling electric-blue Chidori. Features interactive Eternal Mangekyō & 6-Tomoe Rinnegan eye activation, breathing spectral Susanoo armor, branching Chidori lightning, and custom Shadow ring navigation.",
    "layoutVariant": "sasuke_shadow",
    "layoutVariantRaw": "SASUKE_SHADOW",
    "primaryAccent": "#6D28D9",
    "secondaryAccent": "#38BDF8",
    "tertiaryAccent": "#DC2626",
    "paletteTokens": {
      "backgroundDeep": "#06070B",
      "backgroundMid": "#120C20",
      "surfaceGlass": "#0E0D17",
      "surfaceGlassElevated": "#171326",
      "borderHairline": "rgba(147,51,234,0.32)",
      "primaryAccent": "#6D28D9",
      "secondaryAccent": "#38BDF8",
      "sageAccent": "#DC2626",
      "textPrimary": "#E2E8F0",
      "textSecondary": "#CBD5E1",
      "textMuted": "#94A3B8",
      "particlePrimary": "#9333EA",
      "particleSecondary": "#38BDF8"
    },
    "palette": [
      {
        "name": "Background",
        "hex": "#06070B"
      },
      {
        "name": "Primary",
        "hex": "#6D28D9"
      },
      {
        "name": "Secondary",
        "hex": "#38BDF8"
      },
      {
        "name": "Accent",
        "hex": "#DC2626"
      },
      {
        "name": "Foreground",
        "hex": "#E2E8F0"
      }
    ],
    "greetingsByHour": [
      {
        "startHourInclusive": 5,
        "endHourExclusive": 12,
        "line": "Dawn cuts through shadow.",
        "subline": "Silent vigil beyond the walls of Konoha."
      },
      {
        "startHourInclusive": 12,
        "endHourExclusive": 17,
        "line": "Lightning holds no mercy.",
        "subline": "Chidori hums softly along the blade edge."
      },
      {
        "startHourInclusive": 17,
        "endHourExclusive": 21,
        "line": "Dusk awakens the Rinnegan.",
        "subline": "Violet chakra ripples across the horizon."
      },
      {
        "startHourInclusive": 0,
        "endHourExclusive": 5,
        "line": "Ultimate Shadow walks alone.",
        "subline": "Eternal Mangekyō watching through the midnight storm."
      },
      {
        "startHourInclusive": 21,
        "endHourExclusive": 24,
        "line": "Susanoo guards the night.",
        "subline": "Crimson steel, violet armor, electric silence."
      }
    ],
    "motivationalQuotes": [
      "FORGE YOUR OWN DESTINY.",
      "STRENGTH IS BORN THROUGH STRUGGLE.",
      "NEVER LET YOUR PAST CONTROL YOU.",
      "FIND YOUR OWN REASON TO FIGHT.",
      "POWER WITHOUT PURPOSE IS EMPTY."
    ],
    "clockSpec": {
      "hourColorRole": "TEXT_PRIMARY",
      "minuteColorRole": "SECONDARY",
      "letterSpacingSp": -1.6,
      "dividerEmblem": true
    },
    "widgetSpec": {
      "cornerRadiusDp": 18,
      "glassAlpha": 0.8,
      "borderAlpha": 0.36,
      "useWarmTopScrim": false
    },
    "drawerSpec": {
      "sheetCornerRadiusDp": 24,
      "backdropScrimAlpha": 0.9,
      "searchPlaceholder": "Search the Shadow drawer..."
    },
    "motionSpec": {
      "particleDriftSpeed": 0.38,
      "particleSizeMinDp": 1.4,
      "particleSizeMaxDp": 4,
      "drawerSpringDamping": 0.82,
      "onboardingFadeMillis": 500
    },
    "brandEmblemDrawable": "ic_emblem_eternal_mangekyo",
    "artworkUrls": {
      "discoverHero": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_banner.webp?v=my7w0eur",
      "coverPortrait": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_cutout.webp?v=my7w0evo",
      "detailHero": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_banner.webp?v=my7w0eur",
      "homeWallpaper": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_home.webp?v=my7w0ewd",
      "characterCutout": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_cutout.webp?v=my7w0evo",
      "previewWallpaper": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_detail.webp?v=my7w0eq0",
      "iconsShowcase": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_mangekyo.webp?v=my7w0exr"
    },
    "expectedAssets": {
      "discoverHero": "themes/sasuke_ultimate_shadow/sasuke_banner.webp",
      "coverPortrait": "themes/sasuke_ultimate_shadow/sasuke_cutout.webp",
      "detailHero": "themes/sasuke_ultimate_shadow/sasuke_banner.webp",
      "homeWallpaper": "themes/sasuke_ultimate_shadow/sasuke_home.webp",
      "characterCutout": "themes/sasuke_ultimate_shadow/sasuke_cutout.webp",
      "previewWallpaper": "themes/sasuke_ultimate_shadow/sasuke_detail.webp",
      "iconsShowcase": "themes/sasuke_ultimate_shadow/sasuke_mangekyo.webp"
    },
    "extraAssets": {
      "detailHero": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_detail.webp?v=my7w0eq0",
      "susanooLayer": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_susanoo.webp?v=my7w0evg",
      "chidoriLayer": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_chidori.webp?v=my7w0evj",
      "mangekyoEye": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_mangekyo.webp?v=my7w0exr",
      "rinneganEye": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_rinnegan.webp?v=my7w0ewe"
    },
    "expectedExtraAssets": {
      "detailHero": "themes/sasuke_ultimate_shadow/sasuke_detail.webp",
      "susanooLayer": "themes/sasuke_ultimate_shadow/sasuke_susanoo.webp",
      "chidoriLayer": "themes/sasuke_ultimate_shadow/sasuke_chidori.webp",
      "mangekyoEye": "themes/sasuke_ultimate_shadow/sasuke_mangekyo.webp",
      "rinneganEye": "themes/sasuke_ultimate_shadow/sasuke_rinnegan.webp"
    },
    "assetStatus": {
      "missing": [],
      "verified": [
        "themes/sasuke_ultimate_shadow/sasuke_banner.webp",
        "themes/sasuke_ultimate_shadow/sasuke_chidori.webp",
        "themes/sasuke_ultimate_shadow/sasuke_cutout.webp",
        "themes/sasuke_ultimate_shadow/sasuke_detail.webp",
        "themes/sasuke_ultimate_shadow/sasuke_home.webp",
        "themes/sasuke_ultimate_shadow/sasuke_mangekyo.webp",
        "themes/sasuke_ultimate_shadow/sasuke_rinnegan.webp",
        "themes/sasuke_ultimate_shadow/sasuke_susanoo.webp"
      ],
      "isComplete": true
    },
    "emblems": [
      {
        "slot": "phone",
        "label": "Chidori",
        "key": "chidori",
        "color": "#38BDF8",
        "colorRole": "SECONDARY",
        "assetPath": "themes/sasuke_ultimate_shadow/sasuke_cutout.webp"
      },
      {
        "slot": "messages",
        "label": "Scroll",
        "key": "scroll",
        "color": "#6D28D9",
        "colorRole": "PRIMARY",
        "assetPath": "themes/sasuke_ultimate_shadow/sasuke_cutout.webp"
      },
      {
        "slot": "camera",
        "label": "Mangekyō",
        "key": "eternal_mangekyo",
        "color": "#DC2626",
        "colorRole": "SAGE",
        "assetPath": "themes/sasuke_ultimate_shadow/sasuke_mangekyo.webp"
      },
      {
        "slot": "gallery",
        "label": "Rinnegan",
        "key": "rinnegan",
        "color": "#6D28D9",
        "colorRole": "PRIMARY",
        "assetPath": "themes/sasuke_ultimate_shadow/sasuke_rinnegan.webp"
      },
      {
        "slot": "music",
        "label": "Voltage",
        "key": "chidori",
        "color": "#38BDF8",
        "colorRole": "SECONDARY",
        "assetPath": "themes/sasuke_ultimate_shadow/sasuke_chidori.webp"
      },
      {
        "slot": "browser",
        "label": "Portal",
        "key": "rinnegan",
        "color": "#6D28D9",
        "colorRole": "PRIMARY",
        "assetPath": "themes/sasuke_ultimate_shadow/sasuke_rinnegan.webp"
      },
      {
        "slot": "settings",
        "label": "Crest",
        "key": "seal",
        "color": "#E2E8F0",
        "colorRole": "TEXT_PRIMARY",
        "assetPath": "themes/sasuke_ultimate_shadow/sasuke_cutout.webp"
      }
    ],
    "contentHash": "16a0a38023df"
  },
  {
    "objectName": "JiraiyaLegendaryToadSagePack",
    "sourceFile": "android/app/src/main/java/com/shinobi/launcher/theme/packs/JiraiyaLegendaryToadSagePack.kt",
    "id": "jiraiya_legendary_toad_sage",
    "collectionId": "naruto",
    "collectionName": "Naruto",
    "character": "Jiraiya",
    "transformation": "The Legendary Toad Sage",
    "editionTitle": "JIRAIYA EDITION — THE LEGENDARY TOAD SAGE",
    "tagline": "Gallant Sage. Unyielding Will.",
    "description": "Warm Mount Myoboku sanctuary crafted in crimson haori, ivory scroll parchment, dark charcoal stone, and golden natural energy. Features interactive Sage Mode eye activation, Fukasaku & Shima floating guardians, screen-blended Gamabunta summoning mist, a multi-layer rotating Giant Rasengan, and unique ninja-scroll navigation.",
    "layoutVariant": "jiraiya_sage",
    "layoutVariantRaw": "JIRAIYA_SAGE",
    "primaryAccent": "#991B1B",
    "secondaryAccent": "#EA580C",
    "tertiaryAccent": "#F59E0B",
    "paletteTokens": {
      "backgroundDeep": "#120C0B",
      "backgroundMid": "#231311",
      "surfaceGlass": "#1B1210",
      "surfaceGlassElevated": "#2A1815",
      "borderHairline": "rgba(234,88,12,0.4)",
      "primaryAccent": "#991B1B",
      "secondaryAccent": "#EA580C",
      "sageAccent": "#F59E0B",
      "textPrimary": "#FAF3E0",
      "textSecondary": "#E7D8C0",
      "textMuted": "#B5A18B",
      "particlePrimary": "#F59E0B",
      "particleSecondary": "#EA580C"
    },
    "palette": [
      {
        "name": "Background",
        "hex": "#120C0B"
      },
      {
        "name": "Primary",
        "hex": "#991B1B"
      },
      {
        "name": "Secondary",
        "hex": "#EA580C"
      },
      {
        "name": "Accent",
        "hex": "#F59E0B"
      },
      {
        "name": "Foreground",
        "hex": "#FAF3E0"
      }
    ],
    "greetingsByHour": [
      {
        "startHourInclusive": 5,
        "endHourExclusive": 12,
        "line": "Morning mist over Mount Myoboku.",
        "subline": "Gather natural energy and write a gallant chapter."
      },
      {
        "startHourInclusive": 12,
        "endHourExclusive": 17,
        "line": "The Tale of the Gutsy Ninja continues.",
        "subline": "Summoning scroll ready — keep your spirit burning."
      },
      {
        "startHourInclusive": 17,
        "endHourExclusive": 21,
        "line": "Sunset gilds the Toad Sage peaks.",
        "subline": "Fukasaku and Shima stand guard beside your chakra."
      },
      {
        "startHourInclusive": 0,
        "endHourExclusive": 5,
        "line": "Quiet ink beneath the lantern.",
        "subline": "Gamabunta watches calmly through the midnight smoke."
      },
      {
        "startHourInclusive": 21,
        "endHourExclusive": 24,
        "line": "Lantern light and sage stillness.",
        "subline": "Warm embers guard the path of true peace."
      }
    ],
    "motivationalQuotes": [
      "RISE AGAIN, NO MATTER WHAT.",
      "NEVER STOP BELIEVING IN TOMORROW.",
      "A TRUE LEGEND NEVER GIVES UP.",
      "YOUR JOURNEY IS YOUR GREATEST STORY.",
      "PASS YOUR HOPE TO THE NEXT GENERATION."
    ],
    "clockSpec": {
      "hourColorRole": "TEXT_PRIMARY",
      "minuteColorRole": "SAGE",
      "letterSpacingSp": -1.4,
      "dividerEmblem": true
    },
    "widgetSpec": {
      "cornerRadiusDp": 16,
      "glassAlpha": 0.8,
      "borderAlpha": 0.4,
      "useWarmTopScrim": true
    },
    "drawerSpec": {
      "sheetCornerRadiusDp": 24,
      "backdropScrimAlpha": 0.9,
      "searchPlaceholder": "Search the Toad Sage scroll..."
    },
    "motionSpec": {
      "particleDriftSpeed": 0.34,
      "particleSizeMinDp": 1.6,
      "particleSizeMaxDp": 4.2,
      "drawerSpringDamping": 0.82,
      "onboardingFadeMillis": 520
    },
    "brandEmblemDrawable": "ic_emblem_toad_sage_eye",
    "artworkUrls": {
      "discoverHero": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_banner.webp?v=my7w0e88",
      "coverPortrait": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_cutout.webp?v=my7w0eb3",
      "detailHero": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_banner.webp?v=my7w0e88",
      "homeWallpaper": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_home.webp?v=my7w0e7n",
      "characterCutout": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_cutout.webp?v=my7w0eb3",
      "previewWallpaper": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_detail.webp?v=my7w0ebh",
      "iconsShowcase": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_sage_eye.webp?v=my7w0e8m"
    },
    "expectedAssets": {
      "discoverHero": "themes/jiraiya_legendary_toad_sage/jiraiya_banner.webp",
      "coverPortrait": "themes/jiraiya_legendary_toad_sage/jiraiya_cutout.webp",
      "detailHero": "themes/jiraiya_legendary_toad_sage/jiraiya_banner.webp",
      "homeWallpaper": "themes/jiraiya_legendary_toad_sage/jiraiya_home.webp",
      "characterCutout": "themes/jiraiya_legendary_toad_sage/jiraiya_cutout.webp",
      "previewWallpaper": "themes/jiraiya_legendary_toad_sage/jiraiya_detail.webp",
      "iconsShowcase": "themes/jiraiya_legendary_toad_sage/jiraiya_sage_eye.webp"
    },
    "extraAssets": {
      "detailHero": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_detail.webp?v=my7w0ebh",
      "fukasakuShima": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_fukasaku_shima.webp?v=my7w0eax",
      "gamabuntaLayer": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_gamabunta.webp?v=my7w0ebj",
      "rasenganLayer": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_rasengan.webp?v=my7w0e9e",
      "sageEye": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_sage_eye.webp?v=my7w0e8m"
    },
    "expectedExtraAssets": {
      "detailHero": "themes/jiraiya_legendary_toad_sage/jiraiya_detail.webp",
      "fukasakuShima": "themes/jiraiya_legendary_toad_sage/jiraiya_fukasaku_shima.webp",
      "gamabuntaLayer": "themes/jiraiya_legendary_toad_sage/jiraiya_gamabunta.webp",
      "rasenganLayer": "themes/jiraiya_legendary_toad_sage/jiraiya_rasengan.webp",
      "sageEye": "themes/jiraiya_legendary_toad_sage/jiraiya_sage_eye.webp"
    },
    "assetStatus": {
      "missing": [],
      "verified": [
        "themes/jiraiya_legendary_toad_sage/jiraiya_banner.webp",
        "themes/jiraiya_legendary_toad_sage/jiraiya_cutout.webp",
        "themes/jiraiya_legendary_toad_sage/jiraiya_detail.webp",
        "themes/jiraiya_legendary_toad_sage/jiraiya_fukasaku_shima.webp",
        "themes/jiraiya_legendary_toad_sage/jiraiya_gamabunta.webp",
        "themes/jiraiya_legendary_toad_sage/jiraiya_home.webp",
        "themes/jiraiya_legendary_toad_sage/jiraiya_rasengan.webp",
        "themes/jiraiya_legendary_toad_sage/jiraiya_sage_eye.webp"
      ],
      "isComplete": true
    },
    "emblems": [
      {
        "slot": "phone",
        "label": "Scroll",
        "key": "oil_mark",
        "color": "#EA580C",
        "colorRole": "SECONDARY",
        "assetPath": "themes/jiraiya_legendary_toad_sage/jiraiya_cutout.webp"
      },
      {
        "slot": "messages",
        "label": "Tales",
        "key": "scroll",
        "color": "#F59E0B",
        "colorRole": "SAGE",
        "assetPath": "themes/jiraiya_legendary_toad_sage/jiraiya_fukasaku_shima.webp"
      },
      {
        "slot": "camera",
        "label": "Sage Eye",
        "key": "toad_sage_eye",
        "color": "#EA580C",
        "colorRole": "SECONDARY",
        "assetPath": "themes/jiraiya_legendary_toad_sage/jiraiya_sage_eye.webp"
      },
      {
        "slot": "gallery",
        "label": "Summon",
        "key": "oil_mark",
        "color": "#991B1B",
        "colorRole": "PRIMARY",
        "assetPath": "themes/jiraiya_legendary_toad_sage/jiraiya_gamabunta.webp"
      },
      {
        "slot": "music",
        "label": "Rasengan",
        "key": "giant_rasengan",
        "color": "#F59E0B",
        "colorRole": "SAGE",
        "assetPath": "themes/jiraiya_legendary_toad_sage/jiraiya_rasengan.webp"
      },
      {
        "slot": "browser",
        "label": "Myoboku",
        "key": "oil_mark",
        "color": "#EA580C",
        "colorRole": "SECONDARY",
        "assetPath": "themes/jiraiya_legendary_toad_sage/jiraiya_detail.webp"
      },
      {
        "slot": "settings",
        "label": "Seal",
        "key": "seal",
        "color": "#FAF3E0",
        "colorRole": "TEXT_PRIMARY",
        "assetPath": "themes/jiraiya_legendary_toad_sage/jiraiya_cutout.webp"
      }
    ],
    "contentHash": "24f6c12895d6"
  },
  {
    "objectName": "KakashiCopyNinjaPack",
    "sourceFile": "android/app/src/main/java/com/shinobi/launcher/theme/packs/KakashiCopyNinjaPack.kt",
    "id": "kakashi_copy_ninja",
    "collectionId": "naruto",
    "collectionName": "Naruto",
    "character": "Kakashi Hatake",
    "transformation": "The Copy Ninja",
    "editionTitle": "KAKASHI HATAKE EDITION — THE COPY NINJA",
    "tagline": "Thousand Jutsu. One Unbreakable Bond.",
    "description": "Stealth ANBU obsidian edition charged with electric-blue Raikiri lightning, deep Kamui violet distortion, and cool silver steel accents. Features canonical 3-tomoe Sharingan awakening, a distinct Double Mangekyō & Susanoo materialization state, localized spatial vortex warping, branching Raikiri plasma, and tactical ANBU navigation.",
    "layoutVariant": "kakashi_copy_ninja",
    "layoutVariantRaw": "KAKASHI_COPY_NINJA",
    "primaryAccent": "#0EA5E9",
    "secondaryAccent": "#7C3AED",
    "tertiaryAccent": "#CBD5E1",
    "paletteTokens": {
      "backgroundDeep": "#07090F",
      "backgroundMid": "#101524",
      "surfaceGlass": "#0E1320",
      "surfaceGlassElevated": "#161D30",
      "borderHairline": "rgba(56,189,248,0.32)",
      "primaryAccent": "#0EA5E9",
      "secondaryAccent": "#7C3AED",
      "sageAccent": "#CBD5E1",
      "textPrimary": "#F1F5F9",
      "textSecondary": "#CBD5E1",
      "textMuted": "#94A3B8",
      "particlePrimary": "#38BDF8",
      "particleSecondary": "#A78BFA"
    },
    "palette": [
      {
        "name": "Background",
        "hex": "#07090F"
      },
      {
        "name": "Primary",
        "hex": "#0EA5E9"
      },
      {
        "name": "Secondary",
        "hex": "#7C3AED"
      },
      {
        "name": "Accent",
        "hex": "#CBD5E1"
      },
      {
        "name": "Foreground",
        "hex": "#F1F5F9"
      }
    ],
    "greetingsByHour": [
      {
        "startHourInclusive": 5,
        "endHourExclusive": 12,
        "line": "Morning mist clears over the training ground.",
        "subline": "Focus your Sharingan and keep your team close."
      },
      {
        "startHourInclusive": 12,
        "endHourExclusive": 17,
        "line": "Sharp instincts cut through every storm.",
        "subline": "Raikiri poised — read the battlefield calmly."
      },
      {
        "startHourInclusive": 17,
        "endHourExclusive": 21,
        "line": "Dusk falls across the Konoha rooftops.",
        "subline": "Kamui hums quietly in the violet twilight."
      },
      {
        "startHourInclusive": 0,
        "endHourExclusive": 5,
        "line": "Silent watch beneath the ANBU moon.",
        "subline": "Silver steel and electric blue guard the night."
      },
      {
        "startHourInclusive": 21,
        "endHourExclusive": 24,
        "line": "Night rain softens the distant thunder.",
        "subline": "Reflect on the battles passed and rest steady."
      }
    ],
    "motivationalQuotes": [
      "THOSE WHO PROTECT THEIR FRIENDS ARE STRONG.",
      "NEVER ABANDON THE PEOPLE WHO TRUST YOU.",
      "LEARN FROM EVERY BATTLE.",
      "EVEN THE STRONG NEED THEIR TEAM.",
      "YOUR PAST DOES NOT DECIDE YOUR FUTURE.",
      "TRUE STRENGTH BEGINS WITH PROTECTING OTHERS."
    ],
    "clockSpec": {
      "hourColorRole": "TEXT_PRIMARY",
      "minuteColorRole": "PRIMARY",
      "letterSpacingSp": -1.6,
      "dividerEmblem": true
    },
    "widgetSpec": {
      "cornerRadiusDp": 12,
      "glassAlpha": 0.82,
      "borderAlpha": 0.36,
      "useWarmTopScrim": false
    },
    "drawerSpec": {
      "sheetCornerRadiusDp": 22,
      "backdropScrimAlpha": 0.92,
      "searchPlaceholder": "Search the Copy Ninja arsenal..."
    },
    "motionSpec": {
      "particleDriftSpeed": 0.44,
      "particleSizeMinDp": 1.4,
      "particleSizeMaxDp": 3.8,
      "drawerSpringDamping": 0.84,
      "onboardingFadeMillis": 460
    },
    "brandEmblemDrawable": "ic_emblem_kakashi_sharingan",
    "artworkUrls": {
      "discoverHero": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_banner.webp?v=my7w0e9a",
      "coverPortrait": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_cutout.webp?v=my7w0e91",
      "detailHero": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_banner.webp?v=my7w0e9a",
      "homeWallpaper": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_home.webp?v=my7w0ebi",
      "characterCutout": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_cutout.webp?v=my7w0e91",
      "previewWallpaper": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_detail.webp?v=my7w0eb0",
      "iconsShowcase": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_sharingan.webp?v=my7w0e81"
    },
    "expectedAssets": {
      "discoverHero": "themes/kakashi_copy_ninja/kakashi_banner.webp",
      "coverPortrait": "themes/kakashi_copy_ninja/kakashi_cutout.webp",
      "detailHero": "themes/kakashi_copy_ninja/kakashi_banner.webp",
      "homeWallpaper": "themes/kakashi_copy_ninja/kakashi_home.webp",
      "characterCutout": "themes/kakashi_copy_ninja/kakashi_cutout.webp",
      "previewWallpaper": "themes/kakashi_copy_ninja/kakashi_detail.webp",
      "iconsShowcase": "themes/kakashi_copy_ninja/kakashi_sharingan.webp"
    },
    "extraAssets": {
      "detailHero": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_detail.webp?v=my7w0eb0",
      "susanooLayer": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_susanoo.webp?v=my7w0e8a",
      "raikiriLayer": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_raikiri.webp?v=my7w0e8k",
      "sharinganEye": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_sharingan.webp?v=my7w0e81",
      "mangekyoEye": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_kamui_mangekyo.webp?v=my7w0eb1",
      "kamuiVortex": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_kamui_vortex.webp?v=my7w0eba"
    },
    "expectedExtraAssets": {
      "detailHero": "themes/kakashi_copy_ninja/kakashi_detail.webp",
      "susanooLayer": "themes/kakashi_copy_ninja/kakashi_susanoo.webp",
      "raikiriLayer": "themes/kakashi_copy_ninja/kakashi_raikiri.webp",
      "sharinganEye": "themes/kakashi_copy_ninja/kakashi_sharingan.webp",
      "mangekyoEye": "themes/kakashi_copy_ninja/kakashi_kamui_mangekyo.webp",
      "kamuiVortex": "themes/kakashi_copy_ninja/kakashi_kamui_vortex.webp"
    },
    "assetStatus": {
      "missing": [],
      "verified": [
        "themes/kakashi_copy_ninja/kakashi_banner.webp",
        "themes/kakashi_copy_ninja/kakashi_cutout.webp",
        "themes/kakashi_copy_ninja/kakashi_detail.webp",
        "themes/kakashi_copy_ninja/kakashi_home.webp",
        "themes/kakashi_copy_ninja/kakashi_kamui_mangekyo.webp",
        "themes/kakashi_copy_ninja/kakashi_kamui_vortex.webp",
        "themes/kakashi_copy_ninja/kakashi_raikiri.webp",
        "themes/kakashi_copy_ninja/kakashi_sharingan.webp",
        "themes/kakashi_copy_ninja/kakashi_susanoo.webp"
      ],
      "isComplete": true
    },
    "emblems": [
      {
        "slot": "phone",
        "label": "ANBU",
        "key": "raikiri",
        "color": "#0EA5E9",
        "colorRole": "PRIMARY",
        "assetPath": "themes/kakashi_copy_ninja/kakashi_cutout.webp"
      },
      {
        "slot": "messages",
        "label": "Intel",
        "key": "scroll",
        "color": "#CBD5E1",
        "colorRole": "SAGE",
        "assetPath": "themes/kakashi_copy_ninja/kakashi_detail.webp"
      },
      {
        "slot": "camera",
        "label": "Sharingan",
        "key": "kakashi_sharingan",
        "color": "#0EA5E9",
        "colorRole": "PRIMARY",
        "assetPath": "themes/kakashi_copy_ninja/kakashi_sharingan.webp"
      },
      {
        "slot": "gallery",
        "label": "Susanoo",
        "key": "kamui",
        "color": "#7C3AED",
        "colorRole": "SECONDARY",
        "assetPath": "themes/kakashi_copy_ninja/kakashi_susanoo.webp"
      },
      {
        "slot": "music",
        "label": "Raikiri",
        "key": "raikiri",
        "color": "#0EA5E9",
        "colorRole": "PRIMARY",
        "assetPath": "themes/kakashi_copy_ninja/kakashi_raikiri.webp"
      },
      {
        "slot": "browser",
        "label": "Kamui",
        "key": "kamui",
        "color": "#7C3AED",
        "colorRole": "SECONDARY",
        "assetPath": "themes/kakashi_copy_ninja/kakashi_kamui_vortex.webp"
      },
      {
        "slot": "settings",
        "label": "Config",
        "key": "seal",
        "color": "#F1F5F9",
        "colorRole": "TEXT_PRIMARY",
        "assetPath": "themes/kakashi_copy_ninja/kakashi_kamui_mangekyo.webp"
      }
    ],
    "contentHash": "df73e7e3979d"
  },
  {
    "objectName": "ItachiUchihaPack",
    "sourceFile": "android/app/src/main/java/com/shinobi/launcher/theme/packs/ItachiUchihaPack.kt",
    "id": "itachi_akatsuki",
    "collectionId": "itachi",
    "collectionName": "Itachi Uchiha",
    "character": "Itachi Uchiha",
    "transformation": "Mangekyō Awakening",
    "editionTitle": "ITACHI UCHIHA EDITION — THE SHINOBI OF SACRIFICE",
    "tagline": "The Shinobi of Sacrifice.",
    "description": "Dark obsidian-charcoal sanctuary illuminated by controlled Mangekyō Sharingan crimson and silver ash. Features a rotating Mangekyō clock centerpiece, circular Sharingan ability navigation, animated crows, and optional spectral Susanoo atmosphere.",
    "layoutVariant": "itachi_mangekyo",
    "layoutVariantRaw": "ITACHI_MANGEKYO",
    "primaryAccent": "#A8172D",
    "secondaryAccent": "#D92738",
    "tertiaryAccent": "#480C18",
    "paletteTokens": {
      "backgroundDeep": "#08090D",
      "backgroundMid": "#17171D",
      "surfaceGlass": "#17171D",
      "surfaceGlassElevated": "#1F1217",
      "borderHairline": "rgba(168,23,45,0.25)",
      "primaryAccent": "#A8172D",
      "secondaryAccent": "#D92738",
      "sageAccent": "#480C18",
      "textPrimary": "#F3EEEC",
      "textSecondary": "#B7A9A0",
      "textMuted": "#837874",
      "particlePrimary": "#D92738",
      "particleSecondary": "#A8172D"
    },
    "palette": [
      {
        "name": "Background",
        "hex": "#08090D"
      },
      {
        "name": "Primary",
        "hex": "#A8172D"
      },
      {
        "name": "Secondary",
        "hex": "#D92738"
      },
      {
        "name": "Accent",
        "hex": "#480C18"
      },
      {
        "name": "Foreground",
        "hex": "#F3EEEC"
      }
    ],
    "greetingsByHour": [
      {
        "startHourInclusive": 5,
        "endHourExclusive": 12,
        "line": "Forgive me, another dawn.",
        "subline": "Silent resolve before the village stirs."
      },
      {
        "startHourInclusive": 12,
        "endHourExclusive": 17,
        "line": "Measure every illusion.",
        "subline": "Sharp stillness beneath quiet shadows."
      },
      {
        "startHourInclusive": 17,
        "endHourExclusive": 21,
        "line": "Crimson moon ascending.",
        "subline": "Crows gather as twilight deepens."
      },
      {
        "startHourInclusive": 0,
        "endHourExclusive": 5,
        "line": "Under the shadow of the leaf.",
        "subline": "Tsukuyomi watch in unbroken silence."
      },
      {
        "startHourInclusive": 21,
        "endHourExclusive": 24,
        "line": "Mangekyō watch.",
        "subline": "Dark skies guard what remains unseen."
      }
    ],
    "motivationalQuotes": [
      "MEASURE EVERY ILLUSION.",
      "SOMETIMES SILENCE SPEAKS LOUDER.",
      "TRUE STRENGTH LIVES BEHIND SACRIFICE.",
      "SEE BEYOND WHAT YOUR EYES REVEAL.",
      "NOT EVERY BATTLE IS WON BY FIGHTING.",
      "THE HARDEST PATHS HIDE THE DEEPEST PURPOSE."
    ],
    "clockSpec": {
      "hourColorRole": "TEXT_PRIMARY",
      "minuteColorRole": "SECONDARY",
      "letterSpacingSp": -1.6,
      "dividerEmblem": true
    },
    "widgetSpec": {
      "cornerRadiusDp": 16,
      "glassAlpha": 0.78,
      "borderAlpha": 0.28,
      "useWarmTopScrim": false
    },
    "drawerSpec": {
      "sheetCornerRadiusDp": 24,
      "backdropScrimAlpha": 0.9,
      "searchPlaceholder": "Search in Tsukuyomi archive..."
    },
    "motionSpec": {
      "particleDriftSpeed": 0.28,
      "particleSizeMinDp": 1.4,
      "particleSizeMaxDp": 3.8,
      "drawerSpringDamping": 0.86,
      "onboardingFadeMillis": 560
    },
    "brandEmblemDrawable": "ic_emblem_sharingan",
    "artworkUrls": {
      "discoverHero": "/android-theme-assets/themes/itachi_akatsuki/itachi_banner.webp?v=my7w0etl",
      "coverPortrait": "/android-theme-assets/themes/itachi_akatsuki/itachi_portrait.webp?v=my7w0eve",
      "detailHero": "/android-theme-assets/themes/itachi_akatsuki/itachi_banner.webp?v=my7w0etl",
      "homeWallpaper": "/android-theme-assets/themes/itachi_akatsuki/itachi_home.webp?v=my7w0ew9",
      "characterCutout": "/android-theme-assets/themes/itachi_akatsuki/itachi_portrait.webp?v=my7w0eve",
      "previewWallpaper": "/android-theme-assets/themes/itachi_akatsuki/itachi_home.webp?v=my7w0ew9",
      "iconsShowcase": "/android-theme-assets/themes/itachi_akatsuki/itachi_banner.webp?v=my7w0etl"
    },
    "expectedAssets": {
      "discoverHero": "themes/itachi_akatsuki/itachi_banner.webp",
      "coverPortrait": "themes/itachi_akatsuki/itachi_portrait.webp",
      "detailHero": "themes/itachi_akatsuki/itachi_banner.webp",
      "homeWallpaper": "themes/itachi_akatsuki/itachi_home.webp",
      "characterCutout": "themes/itachi_akatsuki/itachi_portrait.webp",
      "previewWallpaper": "themes/itachi_akatsuki/itachi_home.webp",
      "iconsShowcase": "themes/itachi_akatsuki/itachi_banner.webp"
    },
    "extraAssets": {
      "susanooLayer": "/android-theme-assets/themes/itachi_akatsuki/itachi_susanoo.webp?v=my7w0et2"
    },
    "expectedExtraAssets": {
      "susanooLayer": "themes/itachi_akatsuki/itachi_susanoo.webp"
    },
    "assetStatus": {
      "missing": [],
      "verified": [
        "themes/itachi_akatsuki/itachi_banner.webp",
        "themes/itachi_akatsuki/itachi_home.webp",
        "themes/itachi_akatsuki/itachi_portrait.webp",
        "themes/itachi_akatsuki/itachi_susanoo.webp"
      ],
      "isComplete": true
    },
    "emblems": [
      {
        "slot": "phone",
        "label": "Call",
        "key": "spiral",
        "color": "#D92738",
        "colorRole": "SECONDARY",
        "assetPath": "themes/itachi_akatsuki/itachi_portrait.webp"
      },
      {
        "slot": "messages",
        "label": "Cipher",
        "key": "scroll",
        "color": "#A8172D",
        "colorRole": "PRIMARY",
        "assetPath": "themes/itachi_akatsuki/itachi_portrait.webp"
      },
      {
        "slot": "camera",
        "label": "Sharingan",
        "key": "sharingan",
        "color": "#D92738",
        "colorRole": "SECONDARY",
        "assetPath": "themes/itachi_akatsuki/itachi_portrait.webp"
      },
      {
        "slot": "gallery",
        "label": "Memory",
        "key": "sage",
        "color": "#A8172D",
        "colorRole": "PRIMARY",
        "assetPath": "themes/itachi_akatsuki/itachi_portrait.webp"
      },
      {
        "slot": "music",
        "label": "Echo",
        "key": "thunder",
        "color": "#D92738",
        "colorRole": "SECONDARY",
        "assetPath": "themes/itachi_akatsuki/itachi_portrait.webp"
      },
      {
        "slot": "browser",
        "label": "Crow",
        "key": "shuriken",
        "color": "#F3EEEC",
        "colorRole": "TEXT_PRIMARY",
        "assetPath": "themes/itachi_akatsuki/itachi_portrait.webp"
      },
      {
        "slot": "settings",
        "label": "Seal",
        "key": "seal",
        "color": "#F3EEEC",
        "colorRole": "TEXT_PRIMARY",
        "assetPath": "themes/itachi_akatsuki/itachi_portrait.webp"
      }
    ],
    "contentHash": "2df33b2b3151"
  }
];

export const GENERATED_WALLPAPERS: WallpaperItem[] = [
  {
    "id": "naruto_young_bridge",
    "title": "Young Naruto Sunrise",
    "subtitle": "Childhood Konoha bridge edition",
    "characterKey": "naruto",
    "characterName": "Naruto",
    "transformation": "Young Naruto",
    "collectionId": "naruto",
    "themeId": "naruto_sage_mode",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/naruto_sage_mode/naruto_young_bridge.jpg",
    "assetUrl": "/android-theme-assets/themes/naruto_sage_mode/naruto_young_bridge.jpg?v=my7wh8gp",
    "previewAssetPath": "themes/naruto_sage_mode/naruto_young_bridge.jpg",
    "previewAssetUrl": "/android-theme-assets/themes/naruto_sage_mode/naruto_young_bridge.jpg?v=my7wh8gp",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": true,
    "isRecentlyAdded": true,
    "accentHex": "#F59E0B"
  },
  {
    "id": "naruto_shippuden_rooftop",
    "title": "Shippuden Dusk Watch",
    "subtitle": "Village rooftop sunset edition",
    "characterKey": "naruto",
    "characterName": "Naruto",
    "transformation": "Shippuden",
    "collectionId": "naruto",
    "themeId": "naruto_sage_mode",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/naruto_sage_mode/naruto_shippuden_rooftop.jpg",
    "assetUrl": "/android-theme-assets/themes/naruto_sage_mode/naruto_shippuden_rooftop.jpg?v=my7wh8gu",
    "previewAssetPath": "themes/naruto_sage_mode/naruto_shippuden_rooftop.jpg",
    "previewAssetUrl": "/android-theme-assets/themes/naruto_sage_mode/naruto_shippuden_rooftop.jpg?v=my7wh8gu",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": true,
    "isRecentlyAdded": true,
    "accentHex": "#E85A24"
  },
  {
    "id": "naruto_sage_home",
    "title": "Sage Mode Home",
    "subtitle": "Mount Myoboku portrait edition",
    "characterKey": "naruto",
    "characterName": "Naruto",
    "transformation": "Sage Mode",
    "collectionId": "naruto",
    "themeId": "naruto_sage_mode",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/naruto_sage_mode/naruto_sage_home.webp",
    "assetUrl": "/android-theme-assets/themes/naruto_sage_mode/naruto_sage_home.webp?v=my7w0ety",
    "previewAssetPath": "themes/naruto_sage_mode/naruto_sage_home.webp",
    "previewAssetUrl": "/android-theme-assets/themes/naruto_sage_mode/naruto_sage_home.webp?v=my7w0ety",
    "dimensionsLabel": "1080 × 1920",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": true,
    "isRecentlyAdded": false,
    "accentHex": "#E05226"
  },
  {
    "id": "naruto_sage_portrait",
    "title": "Sage Mode Portrait",
    "subtitle": "Vertical senjutsu focus artwork",
    "characterKey": "naruto",
    "characterName": "Naruto",
    "transformation": "Sage Mode",
    "collectionId": "naruto",
    "themeId": "naruto_sage_mode",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/naruto_sage_mode/naruto_sage_portrait.webp",
    "assetUrl": "/android-theme-assets/themes/naruto_sage_mode/naruto_sage_portrait.webp?v=my7w0erq",
    "previewAssetPath": "themes/naruto_sage_mode/naruto_sage_portrait.webp",
    "previewAssetUrl": "/android-theme-assets/themes/naruto_sage_mode/naruto_sage_portrait.webp?v=my7w0erq",
    "dimensionsLabel": "900 × 1200",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": false,
    "accentHex": "#F0B342"
  },
  {
    "id": "naruto_sage_hero",
    "title": "Sage Mode Horizon",
    "subtitle": "Widescreen sage dusk scene",
    "characterKey": "naruto",
    "characterName": "Naruto",
    "transformation": "Sage Mode",
    "collectionId": "naruto",
    "themeId": "naruto_sage_mode",
    "type": "static",
    "aspect": "widescreen",
    "assetPath": "themes/naruto_sage_mode/naruto_sage_hero.webp",
    "assetUrl": "/android-theme-assets/themes/naruto_sage_mode/naruto_sage_hero.webp?v=my7w0ew1",
    "previewAssetPath": "themes/naruto_sage_mode/naruto_sage_hero.webp",
    "previewAssetUrl": "/android-theme-assets/themes/naruto_sage_mode/naruto_sage_hero.webp?v=my7w0ew1",
    "dimensionsLabel": "1280 × 720",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": false,
    "accentHex": "#E05226"
  },
  {
    "id": "naruto_sage_banner",
    "title": "Sage Mode Banner",
    "subtitle": "Widescreen edition showcase",
    "characterKey": "naruto",
    "characterName": "Naruto",
    "transformation": "Sage Mode",
    "collectionId": "naruto",
    "themeId": "naruto_sage_mode",
    "type": "static",
    "aspect": "widescreen",
    "assetPath": "themes/naruto_sage_mode/naruto_sage_banner.webp",
    "assetUrl": "/android-theme-assets/themes/naruto_sage_mode/naruto_sage_banner.webp?v=my7w0eta",
    "previewAssetPath": "themes/naruto_sage_mode/naruto_sage_banner.webp",
    "previewAssetUrl": "/android-theme-assets/themes/naruto_sage_mode/naruto_sage_banner.webp?v=my7w0eta",
    "dimensionsLabel": "1280 × 720",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": false,
    "accentHex": "#6B8E6E"
  },
  {
    "id": "naruto_kurama_home",
    "title": "Kurama Awakened",
    "subtitle": "Nine-Tails portrait home edition",
    "characterKey": "naruto",
    "characterName": "Naruto",
    "transformation": "Kurama",
    "collectionId": "naruto",
    "themeId": "naruto_kurama",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/naruto_kurama/kurama_home.jpg",
    "assetUrl": "/android-theme-assets/themes/naruto_kurama/kurama_home.jpg?v=my7w0ewn",
    "previewAssetPath": "themes/naruto_kurama/kurama_home.jpg",
    "previewAssetUrl": "/android-theme-assets/themes/naruto_kurama/kurama_home.jpg?v=my7w0ewn",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": true,
    "isRecentlyAdded": false,
    "accentHex": "#E83A24"
  },
  {
    "id": "naruto_kurama_portrait",
    "title": "Kurama Portrait",
    "subtitle": "Vertical crimson chakra poster",
    "characterKey": "naruto",
    "characterName": "Naruto",
    "transformation": "Kurama",
    "collectionId": "naruto",
    "themeId": "naruto_kurama",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/naruto_kurama/kurama_portrait.jpg",
    "assetUrl": "/android-theme-assets/themes/naruto_kurama/kurama_portrait.jpg?v=my7w0eul",
    "previewAssetPath": "themes/naruto_kurama/kurama_portrait.jpg",
    "previewAssetUrl": "/android-theme-assets/themes/naruto_kurama/kurama_portrait.jpg?v=my7w0eul",
    "dimensionsLabel": "896 × 1200",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": false,
    "accentHex": "#FFB020"
  },
  {
    "id": "naruto_kurama_banner",
    "title": "Kurama Unleashed",
    "subtitle": "Widescreen fiery aura artwork",
    "characterKey": "naruto",
    "characterName": "Naruto",
    "transformation": "Kurama",
    "collectionId": "naruto",
    "themeId": "naruto_kurama",
    "type": "static",
    "aspect": "widescreen",
    "assetPath": "themes/naruto_kurama/kurama_banner.jpg",
    "assetUrl": "/android-theme-assets/themes/naruto_kurama/kurama_banner.jpg?v=my7w0esa",
    "previewAssetPath": "themes/naruto_kurama/kurama_banner.jpg",
    "previewAssetUrl": "/android-theme-assets/themes/naruto_kurama/kurama_banner.jpg?v=my7w0esa",
    "dimensionsLabel": "1376 × 768",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": false,
    "accentHex": "#E83A24"
  },
  {
    "id": "naruto_six_paths",
    "title": "Six Paths Starlight",
    "subtitle": "Truth-seeking orbs & golden cloak",
    "characterKey": "naruto",
    "characterName": "Naruto",
    "transformation": "Six Paths",
    "collectionId": "naruto",
    "themeId": "naruto_kurama",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/naruto_kurama/naruto_six_paths.jpg",
    "assetUrl": "/android-theme-assets/themes/naruto_kurama/naruto_six_paths.jpg?v=my7wh8gz",
    "previewAssetPath": "themes/naruto_kurama/naruto_six_paths.jpg",
    "previewAssetUrl": "/android-theme-assets/themes/naruto_kurama/naruto_six_paths.jpg?v=my7wh8gz",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": true,
    "isRecentlyAdded": true,
    "accentHex": "#F5C542"
  },
  {
    "id": "itachi_young_prodigy",
    "title": "Young Itachi Shrine",
    "subtitle": "Autumn torii twilight edition",
    "characterKey": "itachi",
    "characterName": "Itachi",
    "transformation": "Young Itachi",
    "collectionId": "itachi",
    "themeId": "itachi_akatsuki",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/itachi_akatsuki/itachi_young_prodigy.jpg",
    "assetUrl": "/android-theme-assets/themes/itachi_akatsuki/itachi_young_prodigy.jpg?v=my7wh8h7",
    "previewAssetPath": "themes/itachi_akatsuki/itachi_young_prodigy.jpg",
    "previewAssetUrl": "/android-theme-assets/themes/itachi_akatsuki/itachi_young_prodigy.jpg?v=my7wh8h7",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": true,
    "accentHex": "#D92738"
  },
  {
    "id": "itachi_anbu_rooftop",
    "title": "Anbu Rain & Moon",
    "subtitle": "Stealth rooftop porcelain mask",
    "characterKey": "itachi",
    "characterName": "Itachi",
    "transformation": "Anbu",
    "collectionId": "itachi",
    "themeId": "itachi_akatsuki",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/itachi_akatsuki/itachi_anbu_rooftop.jpg",
    "assetUrl": "/android-theme-assets/themes/itachi_akatsuki/itachi_anbu_rooftop.jpg?v=my7wh8h4",
    "previewAssetPath": "themes/itachi_akatsuki/itachi_anbu_rooftop.jpg",
    "previewAssetUrl": "/android-theme-assets/themes/itachi_akatsuki/itachi_anbu_rooftop.jpg?v=my7wh8h4",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": true,
    "isRecentlyAdded": true,
    "accentHex": "#94A3B8"
  },
  {
    "id": "itachi_susanoo_crimson",
    "title": "Crimson Susanoo Rise",
    "subtitle": "Volcanic spectral samurai aura",
    "characterKey": "itachi",
    "characterName": "Itachi",
    "transformation": "Susanoo",
    "collectionId": "itachi",
    "themeId": "itachi_akatsuki",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/itachi_akatsuki/itachi_susanoo_crimson.jpg",
    "assetUrl": "/android-theme-assets/themes/itachi_akatsuki/itachi_susanoo_crimson.jpg?v=my7wh8hc",
    "previewAssetPath": "themes/itachi_akatsuki/itachi_susanoo_crimson.jpg",
    "previewAssetUrl": "/android-theme-assets/themes/itachi_akatsuki/itachi_susanoo_crimson.jpg?v=my7wh8hc",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": true,
    "isRecentlyAdded": true,
    "accentHex": "#EF4444"
  },
  {
    "id": "itachi_home",
    "title": "Itachi Nightfall",
    "subtitle": "Obsidian portrait home edition",
    "characterKey": "itachi",
    "characterName": "Itachi",
    "transformation": "Akatsuki",
    "collectionId": "itachi",
    "themeId": "itachi_akatsuki",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/itachi_akatsuki/itachi_home.webp",
    "assetUrl": "/android-theme-assets/themes/itachi_akatsuki/itachi_home.webp?v=my7w0ew9",
    "previewAssetPath": "themes/itachi_akatsuki/itachi_home.webp",
    "previewAssetUrl": "/android-theme-assets/themes/itachi_akatsuki/itachi_home.webp?v=my7w0ew9",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": false,
    "accentHex": "#D92738"
  },
  {
    "id": "itachi_portrait",
    "title": "Itachi Akatsuki",
    "subtitle": "Vertical crimson silhouette",
    "characterKey": "itachi",
    "characterName": "Itachi",
    "transformation": "Akatsuki",
    "collectionId": "itachi",
    "themeId": "itachi_akatsuki",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/itachi_akatsuki/itachi_portrait.webp",
    "assetUrl": "/android-theme-assets/themes/itachi_akatsuki/itachi_portrait.webp?v=my7w0eve",
    "previewAssetPath": "themes/itachi_akatsuki/itachi_portrait.webp",
    "previewAssetUrl": "/android-theme-assets/themes/itachi_akatsuki/itachi_portrait.webp?v=my7w0eve",
    "dimensionsLabel": "896 × 1200",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": false,
    "accentHex": "#B91C1C"
  },
  {
    "id": "itachi_banner",
    "title": "Itachi Crimson Moon",
    "subtitle": "Widescreen Mangekyō banner",
    "characterKey": "itachi",
    "characterName": "Itachi",
    "transformation": "Mangekyō",
    "collectionId": "itachi",
    "themeId": "itachi_akatsuki",
    "type": "static",
    "aspect": "widescreen",
    "assetPath": "themes/itachi_akatsuki/itachi_banner.webp",
    "assetUrl": "/android-theme-assets/themes/itachi_akatsuki/itachi_banner.webp?v=my7w0etl",
    "previewAssetPath": "themes/itachi_akatsuki/itachi_banner.webp",
    "previewAssetUrl": "/android-theme-assets/themes/itachi_akatsuki/itachi_banner.webp?v=my7w0etl",
    "dimensionsLabel": "1280 × 714",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": false,
    "accentHex": "#D92738"
  },
  {
    "id": "minato_hokage_dawn",
    "title": "Fourth Hokage Dawn",
    "subtitle": "White cloak above Konoha sunrise",
    "characterKey": "minato",
    "characterName": "Minato",
    "transformation": "Hokage",
    "collectionId": "naruto",
    "themeId": "minato_yellow_flash",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/minato_yellow_flash/minato_hokage_dawn.jpg",
    "assetUrl": "/android-theme-assets/themes/minato_yellow_flash/minato_hokage_dawn.jpg?v=my7wh8hg",
    "previewAssetPath": "themes/minato_yellow_flash/minato_hokage_dawn.jpg",
    "previewAssetUrl": "/android-theme-assets/themes/minato_yellow_flash/minato_hokage_dawn.jpg?v=my7wh8hg",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": true,
    "isRecentlyAdded": true,
    "accentHex": "#F5B700"
  },
  {
    "id": "minato_flying_thunder_god",
    "title": "Flying Thunder God",
    "subtitle": "Midnight golden lightning flash",
    "characterKey": "minato",
    "characterName": "Minato",
    "transformation": "Flying Thunder God",
    "collectionId": "naruto",
    "themeId": "minato_yellow_flash",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/minato_yellow_flash/minato_flying_thunder_god.jpg",
    "assetUrl": "/android-theme-assets/themes/minato_yellow_flash/minato_flying_thunder_god.jpg?v=my7wh8hk",
    "previewAssetPath": "themes/minato_yellow_flash/minato_flying_thunder_god.jpg",
    "previewAssetUrl": "/android-theme-assets/themes/minato_yellow_flash/minato_flying_thunder_god.jpg?v=my7wh8hk",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": true,
    "isRecentlyAdded": true,
    "accentHex": "#FFD84D"
  },
  {
    "id": "minato_kcm_golden",
    "title": "Kurama Mode Minato",
    "subtitle": "Radiant golden chakra flame cloak",
    "characterKey": "minato",
    "characterName": "Minato",
    "transformation": "Kurama Mode",
    "collectionId": "naruto",
    "themeId": "minato_yellow_flash",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/minato_yellow_flash/minato_kcm_golden.jpg",
    "assetUrl": "/android-theme-assets/themes/minato_yellow_flash/minato_kcm_golden.jpg?v=my7wh8hp",
    "previewAssetPath": "themes/minato_yellow_flash/minato_kcm_golden.jpg",
    "previewAssetUrl": "/android-theme-assets/themes/minato_yellow_flash/minato_kcm_golden.jpg?v=my7wh8hp",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": true,
    "accentHex": "#F5C542"
  },
  {
    "id": "minato_home",
    "title": "Yellow Flash Home",
    "subtitle": "Fourth Hokage portrait edition",
    "characterKey": "minato",
    "characterName": "Minato",
    "transformation": "Yellow Flash",
    "collectionId": "naruto",
    "themeId": "minato_yellow_flash",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/minato_yellow_flash/minato_home.webp",
    "assetUrl": "/android-theme-assets/themes/minato_yellow_flash/minato_home.webp?v=my7w0exo",
    "previewAssetPath": "themes/minato_yellow_flash/minato_home.webp",
    "previewAssetUrl": "/android-theme-assets/themes/minato_yellow_flash/minato_home.webp?v=my7w0exo",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": false,
    "accentHex": "#F5B700"
  },
  {
    "id": "minato_bg_sky",
    "title": "Hokage Monument Sky",
    "subtitle": "Clean night sky scenic variation",
    "characterKey": "minato",
    "characterName": "Minato",
    "transformation": "Yellow Flash",
    "collectionId": "naruto",
    "themeId": "minato_yellow_flash",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/minato_yellow_flash/minato_bg_sky.webp",
    "assetUrl": "/android-theme-assets/themes/minato_yellow_flash/minato_bg_sky.webp?v=my7w0exd",
    "previewAssetPath": "themes/minato_yellow_flash/minato_bg_sky.webp",
    "previewAssetUrl": "/android-theme-assets/themes/minato_yellow_flash/minato_bg_sky.webp?v=my7w0exd",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": false,
    "accentHex": "#38BDF8"
  },
  {
    "id": "minato_portrait",
    "title": "Fourth Hokage Portrait",
    "subtitle": "Vertical golden flash artwork",
    "characterKey": "minato",
    "characterName": "Minato",
    "transformation": "Hokage",
    "collectionId": "naruto",
    "themeId": "minato_yellow_flash",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/minato_yellow_flash/minato_portrait.webp",
    "assetUrl": "/android-theme-assets/themes/minato_yellow_flash/minato_portrait.webp?v=my7w0ey3",
    "previewAssetPath": "themes/minato_yellow_flash/minato_portrait.webp",
    "previewAssetUrl": "/android-theme-assets/themes/minato_yellow_flash/minato_portrait.webp?v=my7w0ey3",
    "dimensionsLabel": "896 × 1200",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": false,
    "accentHex": "#F5B700"
  },
  {
    "id": "minato_banner",
    "title": "Yellow Flash Banner",
    "subtitle": "Widescreen Konoha flash artwork",
    "characterKey": "minato",
    "characterName": "Minato",
    "transformation": "Yellow Flash",
    "collectionId": "naruto",
    "themeId": "minato_yellow_flash",
    "type": "static",
    "aspect": "widescreen",
    "assetPath": "themes/minato_yellow_flash/minato_banner.webp",
    "assetUrl": "/android-theme-assets/themes/minato_yellow_flash/minato_banner.webp?v=my7w0ets",
    "previewAssetPath": "themes/minato_yellow_flash/minato_banner.webp",
    "previewAssetUrl": "/android-theme-assets/themes/minato_yellow_flash/minato_banner.webp?v=my7w0ets",
    "dimensionsLabel": "1280 × 714",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": false,
    "accentHex": "#EAB308"
  },
  {
    "id": "sasuke_young_valley",
    "title": "Young Sasuke Storm",
    "subtitle": "Rain-swept dusk lake edition",
    "characterKey": "sasuke",
    "characterName": "Sasuke",
    "transformation": "Young Sasuke",
    "collectionId": "naruto",
    "themeId": "sasuke_ultimate_shadow",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/sasuke_ultimate_shadow/sasuke_young_valley.jpg",
    "assetUrl": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_young_valley.jpg?v=my7wh8ht",
    "previewAssetPath": "themes/sasuke_ultimate_shadow/sasuke_young_valley.jpg",
    "previewAssetUrl": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_young_valley.jpg?v=my7wh8ht",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": true,
    "accentHex": "#3B82F6"
  },
  {
    "id": "sasuke_hebi_taka",
    "title": "Hebi Twilight Canyon",
    "subtitle": "White robe & purple aura stance",
    "characterKey": "sasuke",
    "characterName": "Sasuke",
    "transformation": "Hebi / Taka",
    "collectionId": "naruto",
    "themeId": "sasuke_ultimate_shadow",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/sasuke_ultimate_shadow/sasuke_hebi_taka.jpg",
    "assetUrl": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_hebi_taka.jpg?v=my7wh8i0",
    "previewAssetPath": "themes/sasuke_ultimate_shadow/sasuke_hebi_taka.jpg",
    "previewAssetUrl": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_hebi_taka.jpg?v=my7wh8i0",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": true,
    "isRecentlyAdded": true,
    "accentHex": "#9333EA"
  },
  {
    "id": "sasuke_rinnegan_night",
    "title": "Rinnegan Shadow Storm",
    "subtitle": "6-Tomoe violet eye & Chidori",
    "characterKey": "sasuke",
    "characterName": "Sasuke",
    "transformation": "Rinnegan",
    "collectionId": "naruto",
    "themeId": "sasuke_ultimate_shadow",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/sasuke_ultimate_shadow/sasuke_rinnegan_night.jpg",
    "assetUrl": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_rinnegan_night.jpg?v=my7whijd",
    "previewAssetPath": "themes/sasuke_ultimate_shadow/sasuke_rinnegan_night.jpg",
    "previewAssetUrl": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_rinnegan_night.jpg?v=my7whijd",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": true,
    "isRecentlyAdded": true,
    "accentHex": "#7C3AED"
  },
  {
    "id": "sasuke_home",
    "title": "Ultimate Shadow Home",
    "subtitle": "Dark sky portrait home edition",
    "characterKey": "sasuke",
    "characterName": "Sasuke",
    "transformation": "Eternal Mangekyō",
    "collectionId": "naruto",
    "themeId": "sasuke_ultimate_shadow",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/sasuke_ultimate_shadow/sasuke_home.webp",
    "assetUrl": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_home.webp?v=my7w0ewd",
    "previewAssetPath": "themes/sasuke_ultimate_shadow/sasuke_home.webp",
    "previewAssetUrl": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_home.webp?v=my7w0ewd",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": false,
    "accentHex": "#9333EA"
  },
  {
    "id": "sasuke_detail",
    "title": "Shadow Awakening",
    "subtitle": "Vertical lightning & violet portrait",
    "characterKey": "sasuke",
    "characterName": "Sasuke",
    "transformation": "Eternal Mangekyō",
    "collectionId": "naruto",
    "themeId": "sasuke_ultimate_shadow",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/sasuke_ultimate_shadow/sasuke_detail.webp",
    "assetUrl": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_detail.webp?v=my7w0eq0",
    "previewAssetPath": "themes/sasuke_ultimate_shadow/sasuke_detail.webp",
    "previewAssetUrl": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_detail.webp?v=my7w0eq0",
    "dimensionsLabel": "768 × 1024",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": false,
    "accentHex": "#38BDF8"
  },
  {
    "id": "sasuke_banner",
    "title": "Ultimate Shadow Banner",
    "subtitle": "Widescreen Susanoo & Chidori",
    "characterKey": "sasuke",
    "characterName": "Sasuke",
    "transformation": "Susanoo",
    "collectionId": "naruto",
    "themeId": "sasuke_ultimate_shadow",
    "type": "static",
    "aspect": "widescreen",
    "assetPath": "themes/sasuke_ultimate_shadow/sasuke_banner.webp",
    "assetUrl": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_banner.webp?v=my7w0eur",
    "previewAssetPath": "themes/sasuke_ultimate_shadow/sasuke_banner.webp",
    "previewAssetUrl": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_banner.webp?v=my7w0eur",
    "dimensionsLabel": "1280 × 714",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": false,
    "accentHex": "#7C3AED"
  },
  {
    "id": "jiraiya_young_training",
    "title": "Young Jiraiya Bamboo",
    "subtitle": "Sunlit forest training edition",
    "characterKey": "jiraiya",
    "characterName": "Jiraiya",
    "transformation": "Young Jiraiya",
    "collectionId": "naruto",
    "themeId": "jiraiya_legendary_toad_sage",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/jiraiya_legendary_toad_sage/jiraiya_young_training.jpg",
    "assetUrl": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_young_training.jpg?v=my7wh8i5",
    "previewAssetPath": "themes/jiraiya_legendary_toad_sage/jiraiya_young_training.jpg",
    "previewAssetUrl": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_young_training.jpg?v=my7wh8i5",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": true,
    "accentHex": "#5FA36E"
  },
  {
    "id": "jiraiya_sannin_rain",
    "title": "Sannin Hidden Rain",
    "subtitle": "Storm tower watch & giant scroll",
    "characterKey": "jiraiya",
    "characterName": "Jiraiya",
    "transformation": "Legendary Sannin",
    "collectionId": "naruto",
    "themeId": "jiraiya_legendary_toad_sage",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/jiraiya_legendary_toad_sage/jiraiya_sannin_rain.jpg",
    "assetUrl": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_sannin_rain.jpg?v=my7wh8ia",
    "previewAssetPath": "themes/jiraiya_legendary_toad_sage/jiraiya_sannin_rain.jpg",
    "previewAssetUrl": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_sannin_rain.jpg?v=my7wh8ia",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": true,
    "isRecentlyAdded": true,
    "accentHex": "#DC2626"
  },
  {
    "id": "jiraiya_rasengan_forge",
    "title": "Sage Rasengan Canyon",
    "subtitle": "Cyan vortex lighting dark stone",
    "characterKey": "jiraiya",
    "characterName": "Jiraiya",
    "transformation": "Rasengan",
    "collectionId": "naruto",
    "themeId": "jiraiya_legendary_toad_sage",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/jiraiya_legendary_toad_sage/jiraiya_rasengan_forge.jpg",
    "assetUrl": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_rasengan_forge.jpg?v=my7whijj",
    "previewAssetPath": "themes/jiraiya_legendary_toad_sage/jiraiya_rasengan_forge.jpg",
    "previewAssetUrl": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_rasengan_forge.jpg?v=my7whijj",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": true,
    "isRecentlyAdded": true,
    "accentHex": "#06B6D4"
  },
  {
    "id": "jiraiya_home",
    "title": "Mount Myoboku Twilight",
    "subtitle": "Legendary Toad Sage home edition",
    "characterKey": "jiraiya",
    "characterName": "Jiraiya",
    "transformation": "Toad Sage",
    "collectionId": "naruto",
    "themeId": "jiraiya_legendary_toad_sage",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/jiraiya_legendary_toad_sage/jiraiya_home.webp",
    "assetUrl": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_home.webp?v=my7w0e7n",
    "previewAssetPath": "themes/jiraiya_legendary_toad_sage/jiraiya_home.webp",
    "previewAssetUrl": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_home.webp?v=my7w0e7n",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": false,
    "accentHex": "#EA580C"
  },
  {
    "id": "jiraiya_detail",
    "title": "Toad Sage Sunset",
    "subtitle": "Vertical stone-toad showcase",
    "characterKey": "jiraiya",
    "characterName": "Jiraiya",
    "transformation": "Mount Myoboku",
    "collectionId": "naruto",
    "themeId": "jiraiya_legendary_toad_sage",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/jiraiya_legendary_toad_sage/jiraiya_detail.webp",
    "assetUrl": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_detail.webp?v=my7w0ebh",
    "previewAssetPath": "themes/jiraiya_legendary_toad_sage/jiraiya_detail.webp",
    "previewAssetUrl": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_detail.webp?v=my7w0ebh",
    "dimensionsLabel": "768 × 1024",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": false,
    "accentHex": "#F59E0B"
  },
  {
    "id": "jiraiya_banner",
    "title": "Legendary Toad Sage",
    "subtitle": "Widescreen scroll & sage banner",
    "characterKey": "jiraiya",
    "characterName": "Jiraiya",
    "transformation": "Toad Sage",
    "collectionId": "naruto",
    "themeId": "jiraiya_legendary_toad_sage",
    "type": "static",
    "aspect": "widescreen",
    "assetPath": "themes/jiraiya_legendary_toad_sage/jiraiya_banner.webp",
    "assetUrl": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_banner.webp?v=my7w0e88",
    "previewAssetPath": "themes/jiraiya_legendary_toad_sage/jiraiya_banner.webp",
    "previewAssetUrl": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_banner.webp?v=my7w0e88",
    "dimensionsLabel": "1280 × 714",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": false,
    "accentHex": "#DC2626"
  },
  {
    "id": "kakashi_young_lightning",
    "title": "Young Kakashi Dusk",
    "subtitle": "Cedar forest lightning prodigy",
    "characterKey": "kakashi",
    "characterName": "Kakashi",
    "transformation": "Young Kakashi",
    "collectionId": "naruto",
    "themeId": "kakashi_copy_ninja",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/kakashi_copy_ninja/kakashi_young_lightning.jpg",
    "assetUrl": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_young_lightning.jpg?v=my7wh8ij",
    "previewAssetPath": "themes/kakashi_copy_ninja/kakashi_young_lightning.jpg",
    "previewAssetUrl": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_young_lightning.jpg?v=my7wh8ij",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": true,
    "accentHex": "#38BDF8"
  },
  {
    "id": "kakashi_anbu_moon",
    "title": "Anbu Silver Mist",
    "subtitle": "Moonlit cedar stealth edition",
    "characterKey": "kakashi",
    "characterName": "Kakashi",
    "transformation": "Anbu",
    "collectionId": "naruto",
    "themeId": "kakashi_copy_ninja",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/kakashi_copy_ninja/kakashi_anbu_moon.jpg",
    "assetUrl": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_anbu_moon.jpg?v=my7wh8ie",
    "previewAssetPath": "themes/kakashi_copy_ninja/kakashi_anbu_moon.jpg",
    "previewAssetUrl": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_anbu_moon.jpg?v=my7wh8ie",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": true,
    "isRecentlyAdded": true,
    "accentHex": "#94A3B8"
  },
  {
    "id": "kakashi_double_ms_susanoo",
    "title": "Double MS Susanoo",
    "subtitle": "Cerulean-violet samurai & arcs",
    "characterKey": "kakashi",
    "characterName": "Kakashi",
    "transformation": "Double Mangekyō",
    "collectionId": "naruto",
    "themeId": "kakashi_copy_ninja",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/kakashi_copy_ninja/kakashi_double_ms_susanoo.jpg",
    "assetUrl": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_double_ms_susanoo.jpg?v=my7wh8io",
    "previewAssetPath": "themes/kakashi_copy_ninja/kakashi_double_ms_susanoo.jpg",
    "previewAssetUrl": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_double_ms_susanoo.jpg?v=my7wh8io",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": true,
    "isRecentlyAdded": true,
    "accentHex": "#0EA5E9"
  },
  {
    "id": "kakashi_home",
    "title": "Copy Ninja Obsidian",
    "subtitle": "Atmospheric portrait home edition",
    "characterKey": "kakashi",
    "characterName": "Kakashi",
    "transformation": "Copy Ninja",
    "collectionId": "naruto",
    "themeId": "kakashi_copy_ninja",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/kakashi_copy_ninja/kakashi_home.webp",
    "assetUrl": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_home.webp?v=my7w0ebi",
    "previewAssetPath": "themes/kakashi_copy_ninja/kakashi_home.webp",
    "previewAssetUrl": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_home.webp?v=my7w0ebi",
    "dimensionsLabel": "768 × 1376",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": false,
    "accentHex": "#0EA5E9"
  },
  {
    "id": "kakashi_detail",
    "title": "Raikiri & Susanoo",
    "subtitle": "Vertical lightning blade showcase",
    "characterKey": "kakashi",
    "characterName": "Kakashi",
    "transformation": "Sharingan",
    "collectionId": "naruto",
    "themeId": "kakashi_copy_ninja",
    "type": "static",
    "aspect": "portrait",
    "assetPath": "themes/kakashi_copy_ninja/kakashi_detail.webp",
    "assetUrl": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_detail.webp?v=my7w0eb0",
    "previewAssetPath": "themes/kakashi_copy_ninja/kakashi_detail.webp",
    "previewAssetUrl": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_detail.webp?v=my7w0eb0",
    "dimensionsLabel": "768 × 1024",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": false,
    "accentHex": "#7C3AED"
  },
  {
    "id": "kakashi_banner",
    "title": "Copy Ninja Banner",
    "subtitle": "Widescreen Sharingan & Raikiri",
    "characterKey": "kakashi",
    "characterName": "Kakashi",
    "transformation": "Copy Ninja",
    "collectionId": "naruto",
    "themeId": "kakashi_copy_ninja",
    "type": "static",
    "aspect": "widescreen",
    "assetPath": "themes/kakashi_copy_ninja/kakashi_banner.webp",
    "assetUrl": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_banner.webp?v=my7w0e9a",
    "previewAssetPath": "themes/kakashi_copy_ninja/kakashi_banner.webp",
    "previewAssetUrl": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_banner.webp?v=my7w0e9a",
    "dimensionsLabel": "1280 × 714",
    "implementationStatus": "bundled_static",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": null,
    "liveServiceClassName": null,
    "isFeatured": false,
    "isRecentlyAdded": false,
    "accentHex": "#38BDF8"
  },
  {
    "id": "live_naruto_sage_mode",
    "title": "Sage Mode Live",
    "subtitle": "Android WallpaperService live wallpaper",
    "characterKey": "naruto",
    "characterName": "Naruto",
    "transformation": "Sage Mode",
    "collectionId": "naruto",
    "themeId": "naruto_sage_mode",
    "type": "live",
    "aspect": "portrait",
    "assetPath": "themes/naruto_sage_mode/naruto_sage_home.webp",
    "assetUrl": "/android-theme-assets/themes/naruto_sage_mode/naruto_sage_home.webp?v=my7w0ety",
    "previewAssetPath": "themes/naruto_sage_mode/naruto_sage_home.webp",
    "previewAssetUrl": "/android-theme-assets/themes/naruto_sage_mode/naruto_sage_home.webp?v=my7w0ety",
    "dimensionsLabel": "Live Service",
    "implementationStatus": "system_live_wallpaper",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": "Natural-energy particles, subtle golden sage glow & gentle parallax drift. Runs natively via Android WallpaperService and pauses when hidden or in Battery Saver.",
    "liveServiceClassName": "com.shinobi.launcher.wallpaper.NarutoSageLiveWallpaperService",
    "isFeatured": true,
    "isRecentlyAdded": true,
    "accentHex": "#E05226"
  },
  {
    "id": "live_naruto_kurama",
    "title": "Kurama Chakra Live",
    "subtitle": "Android WallpaperService live wallpaper",
    "characterKey": "naruto",
    "characterName": "Naruto",
    "transformation": "Kurama",
    "collectionId": "naruto",
    "themeId": "naruto_kurama",
    "type": "live",
    "aspect": "portrait",
    "assetPath": "themes/naruto_kurama/kurama_home.jpg",
    "assetUrl": "/android-theme-assets/themes/naruto_kurama/kurama_home.jpg?v=my7w0ewn",
    "previewAssetPath": "themes/naruto_kurama/kurama_home.jpg",
    "previewAssetUrl": "/android-theme-assets/themes/naruto_kurama/kurama_home.jpg?v=my7w0ewn",
    "dimensionsLabel": "Live Service",
    "implementationStatus": "system_live_wallpaper",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": "Pulsing crimson chakra veil, rising embers & controlled warmth. Runs natively via Android WallpaperService and scales down in Battery Saver.",
    "liveServiceClassName": "com.shinobi.launcher.wallpaper.NarutoKuramaLiveWallpaperService",
    "isFeatured": true,
    "isRecentlyAdded": true,
    "accentHex": "#E83A24"
  },
  {
    "id": "live_itachi_akatsuki",
    "title": "Itachi Crows Live",
    "subtitle": "Android WallpaperService live wallpaper",
    "characterKey": "itachi",
    "characterName": "Itachi",
    "transformation": "Akatsuki",
    "collectionId": "itachi",
    "themeId": "itachi_akatsuki",
    "type": "live",
    "aspect": "portrait",
    "assetPath": "themes/itachi_akatsuki/itachi_home.webp",
    "assetUrl": "/android-theme-assets/themes/itachi_akatsuki/itachi_home.webp?v=my7w0ew9",
    "previewAssetPath": "themes/itachi_akatsuki/itachi_home.webp",
    "previewAssetUrl": "/android-theme-assets/themes/itachi_akatsuki/itachi_home.webp?v=my7w0ew9",
    "dimensionsLabel": "Live Service",
    "implementationStatus": "system_live_wallpaper",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": "Drifting dark crow silhouettes, subtle crimson haze & Sharingan ring pulse. Native Android WallpaperService with automatic pause when hidden.",
    "liveServiceClassName": "com.shinobi.launcher.wallpaper.ItachiLiveWallpaperService",
    "isFeatured": true,
    "isRecentlyAdded": true,
    "accentHex": "#D92738"
  },
  {
    "id": "live_minato_yellow_flash",
    "title": "Yellow Flash Live",
    "subtitle": "Android WallpaperService live wallpaper",
    "characterKey": "minato",
    "characterName": "Minato",
    "transformation": "Yellow Flash",
    "collectionId": "naruto",
    "themeId": "minato_yellow_flash",
    "type": "live",
    "aspect": "portrait",
    "assetPath": "themes/minato_yellow_flash/minato_home.webp",
    "assetUrl": "/android-theme-assets/themes/minato_yellow_flash/minato_home.webp?v=my7w0exo",
    "previewAssetPath": "themes/minato_yellow_flash/minato_home.webp",
    "previewAssetUrl": "/android-theme-assets/themes/minato_yellow_flash/minato_home.webp?v=my7w0exo",
    "dimensionsLabel": "Live Service",
    "implementationStatus": "system_live_wallpaper",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": "Golden chakra motes, restrained yellow flash streaks & subtle horizon shimmer. Native Android WallpaperService tuned for low battery use.",
    "liveServiceClassName": "com.shinobi.launcher.wallpaper.MinatoLiveWallpaperService",
    "isFeatured": true,
    "isRecentlyAdded": true,
    "accentHex": "#F5B700"
  },
  {
    "id": "live_sasuke_ultimate_shadow",
    "title": "Shadow Chidori Live",
    "subtitle": "Android WallpaperService live wallpaper",
    "characterKey": "sasuke",
    "characterName": "Sasuke",
    "transformation": "Rinnegan",
    "collectionId": "naruto",
    "themeId": "sasuke_ultimate_shadow",
    "type": "live",
    "aspect": "portrait",
    "assetPath": "themes/sasuke_ultimate_shadow/sasuke_home.webp",
    "assetUrl": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_home.webp?v=my7w0ewd",
    "previewAssetPath": "themes/sasuke_ultimate_shadow/sasuke_home.webp",
    "previewAssetUrl": "/android-theme-assets/themes/sasuke_ultimate_shadow/sasuke_home.webp?v=my7w0ewd",
    "dimensionsLabel": "Live Service",
    "implementationStatus": "system_live_wallpaper",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": "Controlled Chidori lightning filaments, violet shadow aura & slow drifting sparks. Native Android WallpaperService.",
    "liveServiceClassName": "com.shinobi.launcher.wallpaper.SasukeLiveWallpaperService",
    "isFeatured": false,
    "isRecentlyAdded": true,
    "accentHex": "#9333EA"
  },
  {
    "id": "live_jiraiya_legendary_toad_sage",
    "title": "Toad Sage Mist Live",
    "subtitle": "Android WallpaperService live wallpaper",
    "characterKey": "jiraiya",
    "characterName": "Jiraiya",
    "transformation": "Toad Sage",
    "collectionId": "naruto",
    "themeId": "jiraiya_legendary_toad_sage",
    "type": "live",
    "aspect": "portrait",
    "assetPath": "themes/jiraiya_legendary_toad_sage/jiraiya_home.webp",
    "assetUrl": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_home.webp?v=my7w0e7n",
    "previewAssetPath": "themes/jiraiya_legendary_toad_sage/jiraiya_home.webp",
    "previewAssetUrl": "/android-theme-assets/themes/jiraiya_legendary_toad_sage/jiraiya_home.webp?v=my7w0e7n",
    "dimensionsLabel": "Live Service",
    "implementationStatus": "system_live_wallpaper",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": "Warm sage energy motes, soft golden mist & atmospheric depth. Native Android WallpaperService with Battery Saver throttling.",
    "liveServiceClassName": "com.shinobi.launcher.wallpaper.JiraiyaLiveWallpaperService",
    "isFeatured": false,
    "isRecentlyAdded": true,
    "accentHex": "#EA580C"
  },
  {
    "id": "live_kakashi_copy_ninja",
    "title": "Raikiri Mist Live",
    "subtitle": "Android WallpaperService live wallpaper",
    "characterKey": "kakashi",
    "characterName": "Kakashi",
    "transformation": "Copy Ninja",
    "collectionId": "naruto",
    "themeId": "kakashi_copy_ninja",
    "type": "live",
    "aspect": "portrait",
    "assetPath": "themes/kakashi_copy_ninja/kakashi_home.webp",
    "assetUrl": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_home.webp?v=my7w0ebi",
    "previewAssetPath": "themes/kakashi_copy_ninja/kakashi_home.webp",
    "previewAssetUrl": "/android-theme-assets/themes/kakashi_copy_ninja/kakashi_home.webp?v=my7w0ebi",
    "dimensionsLabel": "Live Service",
    "implementationStatus": "system_live_wallpaper",
    "supportedTargets": [
      "home",
      "lock",
      "both"
    ],
    "motionSummary": "Restrained electric-blue lightning arcs, cool mist & subtle silver sheen. Native Android WallpaperService.",
    "liveServiceClassName": "com.shinobi.launcher.wallpaper.KakashiLiveWallpaperService",
    "isFeatured": false,
    "isRecentlyAdded": true,
    "accentHex": "#0EA5E9"
  }
];
