# Naruto Sage Mode — Asset Manifest (Version 1)

## Licensing & Honesty Policy
- **No copyrighted Naruto artwork is bundled** inside this repository.
- **No generic AI-generated anime faces** were substituted for Naruto.
- **No single portrait is reused** across every shortcut icon.
- Until you place properly licensed artwork at the exact paths below, the launcher gracefully displays:
  - `res/drawable/placeholder_sage_wallpaper.xml` (abstract obsidian/vermilion/sage atmospheric gradient)
  - Explicit labeled `ThemeArtworkSlot` cards naming the exact expected path and dimensions
  - Distinct original vector emblems (`ic_emblem_*.xml`) for every shortcut

## Required Asset Locations

| Slot | Path (inside `android/`) | Dimensions | Format | Purpose |
|---|---|---|---|---|
| Home Wallpaper | `app/src/main/assets/themes/naruto_sage_mode/sage_wallpaper_home.jpg` | `1080 × 2400` px | JPG (<900 KB) | Full-screen portrait wallpaper behind clock & dock (scales cleanly to TECNO Spark 20 `720 × 1612`) |
| Hero Cutout | `app/src/main/assets/themes/naruto_sage_mode/sage_character_cutout.png` | `900 × 900` px | PNG (alpha) | Centerpiece Naruto Sage Mode illustration |
| Gallery Hero | `app/src/main/assets/themes/naruto_sage_mode/sage_preview_hero.jpg` | `1080 × 1350` px | JPG (<500 KB) | Theme Gallery primary edition card |
| Gallery Wallpaper | `app/src/main/assets/themes/naruto_sage_mode/sage_preview_wallpaper.jpg` | `540 × 960` px | JPG (<250 KB) | Theme Gallery wallpaper thumbnail |
| Phone Tile Art | `app/src/main/assets/themes/naruto_sage_mode/shortcuts/art_phone_sage.png` | `256 × 256` px | PNG | Unique mini art under Phone/Signal emblem |
| Messages Tile Art | `app/src/main/assets/themes/naruto_sage_mode/shortcuts/art_messages_scroll.png` | `256 × 256` px | PNG | Unique scroll motif under Messages emblem |
| Camera Tile Art | `app/src/main/assets/themes/naruto_sage_mode/shortcuts/art_camera_eye.png` | `256 × 256` px | PNG | Unique Sage-eye motif under Camera emblem |
| Gallery Tile Art | `app/src/main/assets/themes/naruto_sage_mode/shortcuts/art_gallery_cloak.png` | `256 × 256` px | PNG | Unique cloak motif under Gallery emblem |
| Music Tile Art | `app/src/main/assets/themes/naruto_sage_mode/shortcuts/art_music_myoboku.png` | `256 × 256` px | PNG | Unique Myoboku stone motif under Music emblem |
| Browser Tile Art | `app/src/main/assets/themes/naruto_sage_mode/shortcuts/art_browser_horizon.png` | `256 × 256` px | PNG | Unique horizon motif under Browser emblem |
| Settings Tile Art | `app/src/main/assets/themes/naruto_sage_mode/shortcuts/art_settings_seal.png` | `256 × 256` px | PNG | Unique seal motif under Settings emblem |

## Included Original Vector Drawables
- `res/drawable/ic_emblem_sage_eye.xml`
- `res/drawable/ic_emblem_spiral.xml`
- `res/drawable/ic_emblem_scroll.xml`
- `res/drawable/ic_emblem_flame.xml`
- `res/drawable/ic_emblem_thunder.xml`
- `res/drawable/ic_emblem_shuriken.xml`
- `res/drawable/ic_emblem_settings_gear.xml`
- `res/drawable/ic_dock_drawer.xml`
- `res/drawable/ic_launcher_background.xml` & `ic_launcher_foreground.xml`
- `res/drawable/placeholder_sage_wallpaper.xml`
