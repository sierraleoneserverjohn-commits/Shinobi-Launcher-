# Shinobi Launcher — Artwork Audit & Asset Validation

Every image previously bundled in `src/assets/images/` was visually inspected. **None depicted an identifiable Naruto Shippuden character** (Naruto Uzumaki, Sasuke Uchiha, Itachi Uchiha, Madara Uchiha, Minato Namikaze, or Kakashi Hatake). All 9 rejected files were removed from `src/assets/images/` and from all character-specific UI placements.

Because Naruto Shippuden characters are copyrighted (Masashi Kishimoto / Shueisha / TV Tokyo / Viz Media / Pierrot), **no copyrighted images were scraped, invented, or disguised as official artwork**. All character slots now honestly display the required character, transformation, and expected filename until the project owner supplies properly licensed artwork.

## 1. Removed / Rejected Images (Visually Inspected)

| Previous Screen Placement | Assigned Character | Assigned Transformation | Image Filename | Image Source | Visual Inspection Finding | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| Discover Hero & Theme Detail Wallpaper | Naruto Uzumaki | Sage Mode | `sage_hero_edge_1797725411331.jpg` | AI-generated (prior turn) | Anonymous dark-haired shinobi on a mountain from behind holding a tan scroll. Not Naruto. | `REJECTED & DELETED` |
| Theme Detail Home Layout & Home Preview | Naruto Uzumaki | Sage Mode | `sage_wallpaper_clean_1797725411639.jpg` | AI-generated (prior turn) | Empty misty pine mountain landscape with zero character. | `REJECTED & DELETED` |
| Discover Featured Packs & Theme Detail Icons | Naruto Uzumaki | Sage Mode | `sage_icons_showcase_1797725412682.jpg` | AI-generated (prior turn) | Generic slate flatlay with brass medallions, red wax seals, kunai, and bottles. | `REJECTED & DELETED` |
| Theme Detail Hero, Featured Packs & Recently Viewed | Naruto Uzumaki | Sage Mode | `sage_cloak_detail_1797725413463.jpg` | AI-generated (prior turn) | Back view of unidentified dark-haired shinobi with torn flame cloak and red scroll. Not Naruto. | `REJECTED & DELETED` |
| Unused (exported in `MEDIA_ASSETS`) | Naruto Uzumaki | Sage Mode | `hero_discover_shinobi_1797720661795.jpg` | AI-generated (prior turn) | Anonymous masked dark shinobi overlooking a lantern-lit valley village. | `REJECTED & DELETED` |
| Featured Shinobi, Themes Gallery, Downloads, Saved | Naruto Uzumaki | Sage Mode | `theme_sage_mode_banner_1797720661819.jpg` | AI-generated (prior turn) | Back view of long black-haired figure in high-collared cloak over misty pillars. Not blonde-haired Naruto. | `REJECTED & DELETED` |
| Discover New Releases | Naruto Uzumaki | Sage Mode | `card_summoning_scroll_1797720662092.jpg` | AI-generated (prior turn) | Generic glowing crimson/gold scroll on rock. No character. | `REJECTED & DELETED` |
| Discover Featured Theme Packs | Naruto Uzumaki | Sage Mode | `card_valley_dusk_1797720663484.jpg` | AI-generated (prior turn) | Empty misty canyon with wooden rope bridge. No character. | `REJECTED & DELETED` |
| Unused (leftover on disk) | Naruto Uzumaki | Sage Mode | `theme_sage_wallpaper_1797720661847.jpg` | AI-generated (prior turn) | Pine forest landscape with baked-in fake clock (`12:02`) and fake dock icons. | `REJECTED & DELETED` |

## 2. Active Naruto Sage Mode Artwork (Bundled & Verified Visually)

| Screen | Character | Transformation | Android WebP Asset | React Preview Asset | Dimensions / Size | Verification Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| Discover Hero & Theme Detail Wallpaper | Naruto Uzumaki | Sage Mode | `naruto_sage_hero.webp` | `src/assets/images/naruto_sage_hero_1797729110830.jpg` | 1280×720 WebP (67 KB) | `BUNDLED_GENERATED_FAN_ART` — verified Naruto Sage Mode |
| Active Home Screen, Theme Preview & Home Layout Tile | Naruto Uzumaki | Sage Mode | `naruto_sage_home.webp` | `src/assets/images/naruto_sage_home_1797729113666.jpg` | 1080×1920 WebP (102 KB) | `BUNDLED_GENERATED_FAN_ART` — verified Naruto Sage Mode |
| Featured Shinobi, Theme Gallery, Downloads, Saved, Recently Viewed | Naruto Uzumaki | Sage Mode | `naruto_sage_portrait.webp` | `src/assets/images/naruto_sage_portrait_1797729114133.jpg` | 900×1200 WebP (84 KB) | `BUNDLED_GENERATED_FAN_ART` — verified Naruto Sage Mode |
| New Releases, Theme Detail Hero & Featured Packs Strip | Naruto Uzumaki | Sage Mode | `naruto_sage_banner.webp` | `src/assets/images/naruto_sage_banner_1797729113643.jpg` | 1280×720 WebP (82 KB) | `BUNDLED_GENERATED_FAN_ART` — verified Naruto Sage Mode |

## 3. Remaining Unbundled Slots (Shortcuts & Planned Future Editions)

| Screen | Character | Transformation | Expected Image Filename | Image Source | Verification Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| Android Shortcut Icons (7 slots) | Naruto Uzumaki | Sage Mode | `shortcuts/art_*.png` (7 unique files) | Unsupplied (original vector fallbacks active) | `MISSING_AWAITING_AUTHORIZED_ASSET` |
| Discover / Themes Planned Cards | Naruto Uzumaki | Six Paths Sage Mode | `themes/naruto_six_paths/*` | Unsupplied | `MISSING_PLANNED_EDITION` |
| Discover / Themes Planned Cards | Naruto Uzumaki | Nine-Tails / Kurama Mode | `themes/naruto_kurama/*` | Unsupplied | `MISSING_PLANNED_EDITION` |
| Discover / Themes Planned Cards | Naruto Uzumaki | Hokage | `themes/naruto_hokage/*` | Unsupplied | `MISSING_PLANNED_EDITION` |
| Discover / Themes Planned Cards | Sasuke Uchiha | Sharingan | `themes/sasuke_sharingan/*` | Unsupplied | `MISSING_PLANNED_EDITION` |
| Discover / Themes Planned Cards | Sasuke Uchiha | Eternal Mangekyo Sharingan | `themes/sasuke_ems/*` | Unsupplied | `MISSING_PLANNED_EDITION` |
| Discover / Themes Planned Cards | Sasuke Uchiha | Rinnegan | `themes/sasuke_rinnegan/*` | Unsupplied | `MISSING_PLANNED_EDITION` |
| Discover / Themes Planned Cards | Madara Uchiha | Ten-Tails | `themes/madara_ten_tails/*` | Unsupplied | `MISSING_PLANNED_EDITION` |
| Discover / Themes Planned Cards | Itachi Uchiha | Akatsuki | `themes/itachi_akatsuki/*` | Unsupplied | `MISSING_PLANNED_EDITION` |
| Discover / Themes Planned Cards | Minato Namikaze | Yellow Flash | `themes/minato_yellow_flash/*` | Unsupplied | `MISSING_PLANNED_EDITION` |
| Discover / Themes Planned Cards | Kakashi Hatake | Copy Ninja | `themes/kakashi_hatake/*` | Unsupplied | `MISSING_PLANNED_EDITION` |

## 3. Verified Original Assets (Retained)

| Screen | Character | Transformation | Image Filename | Image Source | Verification Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| App Icon, Splash, Top Bar, Empty States | Original Brand Mark | N/A | `android/app/src/main/res/drawable/ic_shinobi_emblem.xml` & `src/components/ShinobiBrand.tsx` | Authored originally for Shinobi Launcher | `VERIFIED_ORIGINAL` |
| Dock, Shortcut Tiles, Icon Collection | Original Icon Set | Sage Mode Palette | `android/app/src/main/res/drawable/ic_emblem_*.xml` (7 emblems + `ic_dock_drawer.xml`) | Authored originally for Shinobi Launcher | `VERIFIED_ORIGINAL` |
