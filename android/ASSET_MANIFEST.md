# Shinobi Launcher — Asset Manifest & Licensing Tracker

Shinobi Launcher separates **original UI branding/vectors** from **Naruto Shippuden character artwork**.

- **No copyrighted Naruto character artwork is bundled or scraped.**
- **No AI-generated portraits are placed inside `android/app/src/main/assets/` pretending to be Naruto.**
- Machine-readable source of truth: `android/app/src/main/assets/asset_manifest.json`

## Verified Bundled Original Assets

| Asset ID | File Path | Status |
| :--- | :--- | :--- |
| `shinobi_brand_emblem` | `android/app/src/main/res/drawable/ic_shinobi_emblem.xml` | `VERIFIED_ORIGINAL` |
| `shortcut_vector_emblems` | `android/app/src/main/res/drawable/ic_emblem_*.xml` (7 emblems + `ic_dock_drawer.xml`) | `VERIFIED_ORIGINAL` |

## Version 1 — Naruto Uzumaki (Sage Mode) Artwork Slots Needed

Place authorized artwork in `android/app/src/main/assets/themes/naruto_sage_mode/`:

- `hero_discover_banner.jpg` — `1080×1200 px` (`MISSING_AWAITING_AUTHORIZED_ASSET`)
- `sage_wallpaper_home.jpg` — `1080×2400 px` (`MISSING_AWAITING_AUTHORIZED_ASSET`)
- `sage_character_cutout.png` — `900×900 px` transparent PNG (`MISSING_AWAITING_AUTHORIZED_ASSET`)
- `sage_preview_hero.jpg` — `1080×1350 px` (`MISSING_AWAITING_AUTHORIZED_ASSET`)
- `sage_preview_wallpaper.jpg` — `540×960 px` (`MISSING_AWAITING_AUTHORIZED_ASSET`)
- `sage_preview_icons.jpg` — `960×360 px` (`MISSING_AWAITING_AUTHORIZED_ASSET`)
- `shortcuts/art_phone_sage.png` — `256×256 px` (`MISSING_AWAITING_AUTHORIZED_ASSET`)
- `shortcuts/art_messages_scroll.png` — `256×256 px` (`MISSING_AWAITING_AUTHORIZED_ASSET`)
- `shortcuts/art_camera_eye.png` — `256×256 px` (`MISSING_AWAITING_AUTHORIZED_ASSET`)
- `shortcuts/art_gallery_cloak.png` — `256×256 px` (`MISSING_AWAITING_AUTHORIZED_ASSET`)
- `shortcuts/art_music_myoboku.png` — `256×256 px` (`MISSING_AWAITING_AUTHORIZED_ASSET`)
- `shortcuts/art_browser_horizon.png` — `256×256 px` (`MISSING_AWAITING_AUTHORIZED_ASSET`)
- `shortcuts/art_settings_seal.png` — `256×256 px` (`MISSING_AWAITING_AUTHORIZED_ASSET`)

## Planned Future Editions (Not Bundled, Not Marked Available in V1)

All 10 additional requested editions are tracked honestly as `MISSING_PLANNED_EDITION` inside `asset_manifest.json`:

1. Naruto Uzumaki — Six Paths Sage Mode
2. Naruto Uzumaki — Nine-Tails / Kurama Mode
3. Naruto Uzumaki — Hokage
4. Sasuke Uchiha — Sharingan
5. Sasuke Uchiha — Eternal Mangekyo Sharingan
6. Sasuke Uchiha — Rinnegan
7. Madara Uchiha — Ten-Tails
8. Itachi Uchiha — Akatsuki
9. Minato Namikaze — Yellow Flash
10. Kakashi Hatake — Copy Ninja
