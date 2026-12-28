import assert from 'node:assert/strict';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { describe, it } from 'node:test';
import {
  buildSyncedThemeRegistry,
  DEFAULT_ANDROID_ASSETS_DIR,
  DEFAULT_ANDROID_THEME_DIR,
  renderGeneratedThemesModule,
} from '../scripts/themeSyncCore.ts';
import {
  GENERATED_ANIME_COLLECTIONS,
  GENERATED_DEFAULT_PACK_ID,
  GENERATED_SYNC_DIAGNOSTICS,
  GENERATED_THEME_PACKS,
  GENERATED_WALLPAPERS,
} from '../src/data/generatedThemes.ts';
import {
  WALLPAPER_CATEGORIES,
  filterWallpapers,
  getCharacterTransformations,
  getPacksInCollection,
  resolvePackGreeting,
  resolvePackQuote,
  resolveThemePackStrict,
  resolveWallpaperStrict,
} from '../src/data/themeTypes.ts';

function writeTempFixture(options: {
  includeMissingAsset?: boolean;
  tagline?: string;
  primaryColor?: string;
}): string {
  const root = fs.mkdtempSync(path.join(os.tmpdir(), 'shinobi-theme-sync-'));
  const themeDir = path.join(root, DEFAULT_ANDROID_THEME_DIR);
  const packsDir = path.join(themeDir, 'packs');
  const assetsDir = path.join(root, DEFAULT_ANDROID_ASSETS_DIR, 'themes');
  fs.mkdirSync(packsDir, { recursive: true });
  fs.mkdirSync(path.join(assetsDir, 'sasuke_rinnegan'), { recursive: true });

  fs.writeFileSync(
    path.join(themeDir, 'ThemePackRegistry.kt'),
    `package com.shinobi.launcher.theme
import com.shinobi.launcher.theme.packs.SasukeRinneganPack
data class AnimeCollection(val id: String, val name: String, val subtitle: String, val isAvailable: Boolean, val previewAssetPath: String? = null, val accentHex: Long = 0xFFD9A648)
object ThemePackRegistry {
    val availablePacks: List<ShinobiThemePack> = listOf(SasukeRinneganPack)
    val defaultPack: ShinobiThemePack = SasukeRinneganPack
    val collections: List<AnimeCollection> = listOf(
        AnimeCollection(id = "sasuke", name = "Sasuke Uchiha", subtitle = "Eternal Rinnegan", isAvailable = true, previewAssetPath = SasukeRinneganPack.assets.themePreviewHeroAssetPath, accentHex = 0xFF7C3AED),
        AnimeCollection(id = "future", name = "Future Anime", subtitle = "Coming soon", isAvailable = false, accentHex = 0xFFD9A648)
    )
}
`,
    'utf8'
  );

  const tagline = options.tagline ?? 'Lightning in shadow.';
  const primary = options.primaryColor ?? '0xFF7C3AED';

  fs.writeFileSync(
    path.join(packsDir, 'SasukeRinneganPack.kt'),
    `package com.shinobi.launcher.theme.packs
object SasukeRinneganPack : ShinobiThemePack {
    private const val ASSET_ROOT = "themes/sasuke_rinnegan"
    const val SUSANOO_AURA_ASSET_PATH = "$ASSET_ROOT/sasuke_aura.webp"
    override val themeId: String = "sasuke_rinnegan"
    override val collectionId: String = "sasuke"
    override val collectionName: String = "Sasuke Uchiha"
    override val characterName: String = "Sasuke Uchiha"
    override val transformationName: String = "Rinnegan Awakening"
    override val editionTitle: String = "SASUKE — RINNEGAN EDITION"
    override val tagline: String = "${tagline}"
    override val description: String = "Violet obsidian launcher."
    override val layoutVariant: HomeLayoutVariant = HomeLayoutVariant.SASUKE_KAMUI
    override val greetingsByHour: List<GreetingWindow> = listOf(
        GreetingWindow(startHourInclusive = 0, endHourExclusive = 24, line = "Eyes of the storm.", subline = "Chidori ready.")
    )
    override val palette: ShinobiPalette = ShinobiPalette(
        backgroundDeep = Color(0xFF07060C),
        backgroundMid = Color(0xFF141122),
        surfaceGlass = Color(0xFF141122),
        surfaceGlassElevated = Color(0xFF1D1730),
        borderHairline = Color(0x407C3AED),
        primaryAccent = Color(${primary}),
        secondaryAccent = Color(0xFFA78BFA),
        sageAccent = Color(0xFF38BDF8),
        textPrimary = Color(0xFFF5F3FF),
        textSecondary = Color(0xFFC4B5FD),
        textMuted = Color(0xFF7C7494),
        particlePrimary = Color(0xFFA78BFA),
        particleSecondary = Color(0xFF38BDF8)
    )
    override val assets: ShinobiAssetSpec = ShinobiAssetSpec(
        homeWallpaperAssetPath = "$ASSET_ROOT/sasuke_home.webp",
        heroCharacterCutoutAssetPath = "$ASSET_ROOT/sasuke_portrait.webp",
        themePreviewHeroAssetPath = "$ASSET_ROOT/sasuke_banner.webp",
        themePreviewWallpaperAssetPath = "$ASSET_ROOT/sasuke_home.webp",
        themePreviewIconsAssetPath = "$ASSET_ROOT/sasuke_banner.webp",
        fallbackWallpaperDrawable = R.drawable.placeholder_sage_wallpaper,
        brandEmblemDrawable = R.drawable.ic_emblem_sharingan
    )
    override val shortcutVisuals: Map<HomeShortcutType, ShortcutVisualSpec> = mapOf(
        HomeShortcutType.PHONE to ShortcutVisualSpec(symbolLabel = "Bolt", emblemDrawable = R.drawable.ic_emblem_thunder, characterArtAssetPath = "$ASSET_ROOT/sasuke_portrait.webp", tintColorRole = AccentRole.PRIMARY),
        HomeShortcutType.SETTINGS to ShortcutVisualSpec(symbolLabel = "Seal", emblemDrawable = R.drawable.ic_emblem_settings_gear, characterArtAssetPath = "$ASSET_ROOT/sasuke_portrait.webp", tintColorRole = AccentRole.TEXT_PRIMARY)
    )
}
`,
    'utf8'
  );

  // Create real placeholder files except banner when testing missing asset honesty
  fs.writeFileSync(path.join(assetsDir, 'sasuke_rinnegan', 'sasuke_home.webp'), 'home');
  fs.writeFileSync(path.join(assetsDir, 'sasuke_rinnegan', 'sasuke_portrait.webp'), 'portrait');
  fs.writeFileSync(path.join(assetsDir, 'sasuke_rinnegan', 'sasuke_aura.webp'), 'aura');
  if (!options.includeMissingAsset) {
    fs.writeFileSync(path.join(assetsDir, 'sasuke_rinnegan', 'sasuke_banner.webp'), 'banner');
  }
  return root;
}

describe('Single-source Shinobi theme registry synchronization', () => {
  it('syncs all 7 Android theme packs including Minato, Sasuke, Jiraiya, Kakashi, and Itachi with zero errors', () => {
    assert.equal(GENERATED_SYNC_DIAGNOSTICS.length, 0);
    assert.equal(GENERATED_DEFAULT_PACK_ID, 'naruto_sage_mode');
    assert.deepEqual(
      GENERATED_THEME_PACKS.map((p) => p.id),
      [
        'naruto_sage_mode',
        'naruto_kurama',
        'minato_yellow_flash',
        'sasuke_ultimate_shadow',
        'jiraiya_legendary_toad_sage',
        'kakashi_copy_ninja',
        'itachi_akatsuki',
      ]
    );
  });

  it('derives anime collections and pack counts accurately from Android registry', () => {
    const naruto = GENERATED_ANIME_COLLECTIONS.find((c) => c.id === 'naruto');
    const itachi = GENERATED_ANIME_COLLECTIONS.find((c) => c.id === 'itachi');
    const other = GENERATED_ANIME_COLLECTIONS.find((c) => c.id === 'other_anime');

    assert.ok(naruto);
    assert.equal(naruto.isAvailable, true);
    assert.equal(naruto.packCount, 6);
    assert.deepEqual(
      getPacksInCollection(GENERATED_THEME_PACKS, 'naruto').map((p) => p.id),
      [
        'naruto_sage_mode',
        'naruto_kurama',
        'minato_yellow_flash',
        'sasuke_ultimate_shadow',
        'jiraiya_legendary_toad_sage',
        'kakashi_copy_ninja',
      ]
    );

    assert.ok(itachi);
    assert.equal(itachi.isAvailable, true);
    assert.equal(itachi.packCount, 1);

    assert.ok(other);
    assert.equal(other.isAvailable, false);
    assert.equal(other.packCount, 0);
  });

  it('isolates every theme asset strictly to its own folder with zero cross-character fallback', () => {
    const assetsRoot = path.resolve(process.cwd(), DEFAULT_ANDROID_ASSETS_DIR);
    for (const pack of GENERATED_THEME_PACKS) {
      assert.equal(pack.assetStatus.isComplete, true, `${pack.id} has missing assets: ${pack.assetStatus.missing.join(', ')}`);
      const expectedPrefix = `themes/${pack.id}/`;
      for (const [slot, relPath] of Object.entries(pack.expectedAssets)) {
        assert.ok(
          relPath.startsWith(expectedPrefix),
          `${pack.id}.${slot} points outside its folder: ${relPath}`
        );
        assert.ok(
          fs.existsSync(path.join(assetsRoot, relPath)),
          `${pack.id}.${slot} file missing on disk: ${relPath}`
        );
        const url = pack.artworkUrls[slot as keyof typeof pack.artworkUrls];
        assert.ok(
          url && url.startsWith(`/android-theme-assets/${expectedPrefix}`),
          `${pack.id}.${slot} has invalid preview URL: ${String(url)}`
        );
      }
      for (const [layerKey, relPath] of Object.entries(pack.expectedExtraAssets)) {
        assert.ok(relPath.startsWith(expectedPrefix), `${pack.id}.${layerKey} escaped folder: ${relPath}`);
        assert.ok(fs.existsSync(path.join(assetsRoot, relPath)), `${pack.id}.${layerKey} missing: ${relPath}`);
      }
    }

    const minato = GENERATED_THEME_PACKS.find((p) => p.id === 'minato_yellow_flash')!;
    assert.equal(minato.layoutVariant, 'minato_flash');
    assert.ok(minato.extraAssets.bgSkyLayer?.includes('minato_bg_sky.webp'));
    assert.ok(minato.extraAssets.foregroundCutout?.includes('minato_cutout.webp'));
    assert.equal(minato.primaryAccent, '#F5C542');
    assert.equal(minato.secondaryAccent, '#FFD84D');
    assert.equal(minato.tertiaryAccent, '#38BDF8');

    const sasuke = GENERATED_THEME_PACKS.find((p) => p.id === 'sasuke_ultimate_shadow')!;
    assert.equal(sasuke.layoutVariant, 'sasuke_shadow');
    assert.equal(sasuke.collectionId, 'naruto');
    assert.equal(sasuke.primaryAccent, '#6D28D9');
    assert.equal(sasuke.secondaryAccent, '#38BDF8');
    assert.equal(sasuke.tertiaryAccent, '#DC2626');
    assert.ok(sasuke.extraAssets.detailHero?.includes('sasuke_detail.webp'));
    assert.ok(sasuke.extraAssets.susanooLayer?.includes('sasuke_susanoo.webp'));
    assert.ok(sasuke.extraAssets.chidoriLayer?.includes('sasuke_chidori.webp'));
    assert.ok(sasuke.extraAssets.mangekyoEye?.includes('sasuke_mangekyo.webp'));
    assert.ok(sasuke.extraAssets.rinneganEye?.includes('sasuke_rinnegan.webp'));
    assert.ok(sasuke.artworkUrls.homeWallpaper?.includes('sasuke_home.webp'));
    assert.ok(sasuke.artworkUrls.characterCutout?.includes('sasuke_cutout.webp'));
    assert.ok(sasuke.artworkUrls.discoverHero?.includes('sasuke_banner.webp'));

    const jiraiya = GENERATED_THEME_PACKS.find((p) => p.id === 'jiraiya_legendary_toad_sage')!;
    assert.equal(jiraiya.layoutVariant, 'jiraiya_sage');
    assert.equal(jiraiya.collectionId, 'naruto');
    assert.equal(jiraiya.primaryAccent, '#991B1B');
    assert.equal(jiraiya.secondaryAccent, '#EA580C');
    assert.equal(jiraiya.tertiaryAccent, '#F59E0B');
    assert.ok(jiraiya.extraAssets.detailHero?.includes('jiraiya_detail.webp'));
    assert.ok(jiraiya.extraAssets.fukasakuShima?.includes('jiraiya_fukasaku_shima.webp'));
    assert.ok(jiraiya.extraAssets.gamabuntaLayer?.includes('jiraiya_gamabunta.webp'));
    assert.ok(jiraiya.extraAssets.rasenganLayer?.includes('jiraiya_rasengan.webp'));
    assert.ok(jiraiya.extraAssets.sageEye?.includes('jiraiya_sage_eye.webp'));
    assert.ok(jiraiya.artworkUrls.homeWallpaper?.includes('jiraiya_home.webp'));
    assert.ok(jiraiya.artworkUrls.characterCutout?.includes('jiraiya_cutout.webp'));
    assert.ok(jiraiya.artworkUrls.discoverHero?.includes('jiraiya_banner.webp'));

    const kakashi = GENERATED_THEME_PACKS.find((p) => p.id === 'kakashi_copy_ninja')!;
    assert.equal(kakashi.layoutVariant, 'kakashi_copy_ninja');
    assert.equal(kakashi.collectionId, 'naruto');
    assert.equal(kakashi.primaryAccent, '#0EA5E9');
    assert.equal(kakashi.secondaryAccent, '#7C3AED');
    assert.equal(kakashi.tertiaryAccent, '#CBD5E1');
    assert.ok(kakashi.extraAssets.detailHero?.includes('kakashi_detail.webp'));
    assert.ok(kakashi.extraAssets.susanooLayer?.includes('kakashi_susanoo.webp'));
    assert.ok(kakashi.extraAssets.raikiriLayer?.includes('kakashi_raikiri.webp'));
    assert.ok(kakashi.extraAssets.sharinganEye?.includes('kakashi_sharingan.webp'));
    assert.ok(kakashi.extraAssets.mangekyoEye?.includes('kakashi_kamui_mangekyo.webp'));
    assert.ok(kakashi.extraAssets.kamuiVortex?.includes('kakashi_kamui_vortex.webp'));
    assert.ok(kakashi.artworkUrls.homeWallpaper?.includes('kakashi_home.webp'));
    assert.ok(kakashi.artworkUrls.characterCutout?.includes('kakashi_cutout.webp'));
    assert.ok(kakashi.artworkUrls.discoverHero?.includes('kakashi_banner.webp'));
  });

  it('resolves selected theme IDs strictly and never falls back to another character on invalid ID', () => {
    for (const pack of GENERATED_THEME_PACKS) {
      const result = resolveThemePackStrict(GENERATED_THEME_PACKS, pack.id);
      assert.equal(result.ok, true);
      if (result.ok) {
        assert.equal(result.pack.id, pack.id);
        assert.equal(result.pack.layoutVariant, pack.layoutVariant);
      }
    }

    const missing = resolveThemePackStrict(GENERATED_THEME_PACKS, 'nonexistent_shinobi');
    assert.equal(missing.ok, false);
    if (!missing.ok) {
      assert.equal(missing.requestedId, 'nonexistent_shinobi');
      assert.ok(missing.reason.includes('nonexistent_shinobi'));
      assert.equal(missing.availableIds.length, 7);
    }

    const empty = resolveThemePackStrict(GENERATED_THEME_PACKS, '');
    assert.equal(empty.ok, false);
  });

  it('returns valid time-of-day greetings across all 24 hours for every theme', () => {
    for (const pack of GENERATED_THEME_PACKS) {
      for (let hour = 0; hour < 24; hour += 1) {
        const g = resolvePackGreeting(pack, hour);
        assert.ok(g.line.trim().length > 0, `${pack.id} missing greeting line at hour ${hour}`);
      }
    }
  });

  it('syncs character-specific motivationalQuotes with zero cross-character bleed and safe rotation', () => {
    const expectedQuotesById: Record<string, string[]> = {
      naruto_sage_mode: [
        'NEVER ABANDON YOUR WAY.',
        'BELIEVE IN THE PATH AHEAD.',
        'YOUR PAIN CAN BECOME YOUR STRENGTH.',
        'NEVER GIVE UP ON YOUR DREAM.',
        'EVEN THE LONELY CAN FIND THEIR WAY.',
      ],
      naruto_kurama: [
        'TURN YOUR PAIN INTO POWER.',
        'TRUE STRENGTH COMES FROM WITHIN.',
        'RISE BEYOND YOUR LIMITS.',
        'EVEN DARKNESS CAN BECOME LIGHT.',
        'YOUR PAST DOES NOT DEFINE YOU.',
      ],
      itachi_akatsuki: [
        'MEASURE EVERY ILLUSION.',
        'SOMETIMES SILENCE SPEAKS LOUDER.',
        'TRUE STRENGTH LIVES BEHIND SACRIFICE.',
        'SEE BEYOND WHAT YOUR EYES REVEAL.',
        'NOT EVERY BATTLE IS WON BY FIGHTING.',
        'THE HARDEST PATHS HIDE THE DEEPEST PURPOSE.',
      ],
      minato_yellow_flash: [
        'PROTECT WHAT MATTERS MOST.',
        'SPEED MEANS NOTHING WITHOUT PURPOSE.',
        "BE THE LIGHT IN SOMEONE'S DARKNESS.",
        'GREATNESS BEGINS WITH RESPONSIBILITY.',
        'LEAVE A LEGACY WORTH REMEMBERING.',
      ],
      sasuke_ultimate_shadow: [
        'FORGE YOUR OWN DESTINY.',
        'STRENGTH IS BORN THROUGH STRUGGLE.',
        'NEVER LET YOUR PAST CONTROL YOU.',
        'FIND YOUR OWN REASON TO FIGHT.',
        'POWER WITHOUT PURPOSE IS EMPTY.',
      ],
      jiraiya_legendary_toad_sage: [
        'RISE AGAIN, NO MATTER WHAT.',
        'NEVER STOP BELIEVING IN TOMORROW.',
        'A TRUE LEGEND NEVER GIVES UP.',
        'YOUR JOURNEY IS YOUR GREATEST STORY.',
        'PASS YOUR HOPE TO THE NEXT GENERATION.',
      ],
      kakashi_copy_ninja: [
        'THOSE WHO PROTECT THEIR FRIENDS ARE STRONG.',
        'NEVER ABANDON THE PEOPLE WHO TRUST YOU.',
        'LEARN FROM EVERY BATTLE.',
        'EVEN THE STRONG NEED THEIR TEAM.',
        'YOUR PAST DOES NOT DECIDE YOUR FUTURE.',
        'TRUE STRENGTH BEGINS WITH PROTECTING OTHERS.',
      ],
    };

    const seenOwnerByQuote = new Map<string, string>();
    for (const [themeId, expected] of Object.entries(expectedQuotesById)) {
      const pack = GENERATED_THEME_PACKS.find((p) => p.id === themeId);
      assert.ok(pack, `Missing theme pack ${themeId}`);
      assert.deepEqual(pack.motivationalQuotes, expected);
      assert.equal(resolvePackQuote(pack, 0), expected[0]);
      assert.equal(resolvePackQuote(pack, expected.length), expected[0]);
      assert.equal(resolvePackQuote(pack, -1), expected[expected.length - 1]);
      for (const quote of pack.motivationalQuotes) {
        assert.equal(
          seenOwnerByQuote.get(quote),
          undefined,
          `Quote "${quote}" duplicated across ${seenOwnerByQuote.get(quote)} and ${themeId}`
        );
        seenOwnerByQuote.set(quote, themeId);
      }
    }
  });

  it('automatically discovers brand-new future theme packs & collections without UI edits', () => {
    const tmpRoot = writeTempFixture({ includeMissingAsset: false });
    try {
      const synced = buildSyncedThemeRegistry({ workspaceRoot: tmpRoot });
      assert.equal(synced.packs.length, 1);
      assert.equal(synced.packs[0].id, 'sasuke_rinnegan');
      assert.equal(synced.packs[0].layoutVariant, 'sasuke_kamui');
      assert.ok(synced.packs[0].extraAssets.susanooAura?.includes('sasuke_aura.webp'));
      assert.equal(synced.collections.find((c) => c.id === 'sasuke')?.isAvailable, true);
      assert.equal(synced.collections.find((c) => c.id === 'sasuke')?.packCount, 1);
      assert.equal(synced.collections.find((c) => c.id === 'future')?.isAvailable, false);
      assert.equal(synced.packs[0].sourceFile, 'android/app/src/main/java/com/shinobi/launcher/theme/packs/SasukeRinneganPack.kt');

      const generated = renderGeneratedThemesModule(synced);
      assert.ok(generated.includes('sasuke_rinnegan'));
    } finally {
      fs.rmSync(tmpRoot, { recursive: true, force: true });
    }
  });

  it('reports missing assets honestly as null URLs and diagnostics instead of substituting another character', () => {
    const tmpRoot = writeTempFixture({ includeMissingAsset: true });
    try {
      const synced = buildSyncedThemeRegistry({ workspaceRoot: tmpRoot });
      const pack = synced.packs[0];
      assert.equal(pack.assetStatus.isComplete, false);
      assert.deepEqual(pack.assetStatus.missing, ['themes/sasuke_rinnegan/sasuke_banner.webp']);
      assert.equal(pack.artworkUrls.discoverHero, null);
      assert.equal(pack.artworkUrls.detailHero, null);
      assert.ok(synced.diagnostics.some((d) => d.code === 'MISSING_ASSET' && d.themeId === 'sasuke_rinnegan'));
    } finally {
      fs.rmSync(tmpRoot, { recursive: true, force: true });
    }
  });

  it('updates contentHash and registryHash when theme config changes so previews stay fresh', () => {
    const rootA = writeTempFixture({ tagline: 'Original tagline', primaryColor: '0xFF7C3AED' });
    const rootB = writeTempFixture({ tagline: 'Updated tagline', primaryColor: '0xFF0EA5E9' });
    try {
      const a = buildSyncedThemeRegistry({ workspaceRoot: rootA });
      const b = buildSyncedThemeRegistry({ workspaceRoot: rootB });
      assert.notEqual(a.packs[0].contentHash, b.packs[0].contentHash);
      assert.notEqual(a.registryHash, b.registryHash);
      assert.equal(b.packs[0].primaryAccent, '#0EA5E9');
    } finally {
      fs.rmSync(rootA, { recursive: true, force: true });
      fs.rmSync(rootB, { recursive: true, force: true });
    }
  });

  it('syncs all 48 central WallpaperRegistry entries (41 static + 7 system live services) with zero duplicates', () => {
    const assetsRoot = path.resolve(process.cwd(), DEFAULT_ANDROID_ASSETS_DIR);
    const staticWallpapers = GENERATED_WALLPAPERS.filter((w) => w.type === 'static');
    const liveWallpapers = GENERATED_WALLPAPERS.filter((w) => w.type === 'live');

    assert.equal(GENERATED_WALLPAPERS.length, 48);
    assert.equal(staticWallpapers.length, 41);
    assert.equal(liveWallpapers.length, 7);

    // Zero duplicate IDs and zero duplicate static paths
    const ids = new Set(GENERATED_WALLPAPERS.map((w) => w.id));
    assert.equal(ids.size, GENERATED_WALLPAPERS.length);
    const staticPaths = new Set(staticWallpapers.map((w) => w.assetPath));
    assert.equal(staticPaths.size, staticWallpapers.length);

    // Every wallpaper points to a real file inside its own theme folder
    for (const item of GENERATED_WALLPAPERS) {
      assert.ok(
        item.assetPath.startsWith(`themes/${item.themeId}/`),
        `${item.id} escaped its theme folder: ${item.assetPath}`
      );
      assert.ok(
        fs.existsSync(path.join(assetsRoot, item.assetPath)),
        `${item.id} file missing on disk: ${item.assetPath}`
      );
      assert.ok(item.assetUrl?.startsWith(`/android-theme-assets/themes/${item.themeId}/`));
      if (item.type === 'live') {
        assert.equal(item.implementationStatus, 'system_live_wallpaper');
        assert.ok(
          item.liveServiceClassName?.startsWith('com.shinobi.launcher.wallpaper.'),
          `${item.id} missing valid liveServiceClassName`
        );
        assert.ok(item.motionSummary && item.motionSummary.length > 0);
      } else {
        assert.equal(item.implementationStatus, 'bundled_static');
        assert.deepEqual(item.supportedTargets, ['home', 'lock', 'both']);
      }
    }

    // Strict lookup never falls back to another character
    const found = resolveWallpaperStrict(GENERATED_WALLPAPERS, 'minato_bg_sky');
    assert.equal(found.ok, true);
    if (found.ok) {
      assert.equal(found.item.characterKey, 'minato');
    }
    const missing = resolveWallpaperStrict(GENERATED_WALLPAPERS, 'does_not_exist');
    assert.equal(missing.ok, false);

    // All 13 categories filter cleanly
    assert.equal(WALLPAPER_CATEGORIES.length, 13);
    assert.equal(filterWallpapers(GENERATED_WALLPAPERS, 'all').length, 48);
    assert.equal(filterWallpapers(GENERATED_WALLPAPERS, 'static').length, 41);
    assert.equal(filterWallpapers(GENERATED_WALLPAPERS, 'live').length, 7);
    assert.ok(filterWallpapers(GENERATED_WALLPAPERS, 'featured').length > 0);
    assert.ok(filterWallpapers(GENERATED_WALLPAPERS, 'recent_added').length >= 18);
    assert.equal(filterWallpapers(GENERATED_WALLPAPERS, 'naruto').length, 12);
    assert.equal(filterWallpapers(GENERATED_WALLPAPERS, 'itachi').length, 7);
    assert.equal(filterWallpapers(GENERATED_WALLPAPERS, 'minato').length, 8);
    assert.equal(filterWallpapers(GENERATED_WALLPAPERS, 'sasuke').length, 7);
    assert.equal(filterWallpapers(GENERATED_WALLPAPERS, 'jiraiya').length, 7);
    assert.equal(filterWallpapers(GENERATED_WALLPAPERS, 'kakashi').length, 7);

    // Transformation helper & secondary filter
    const narutoForms = getCharacterTransformations(GENERATED_WALLPAPERS, 'naruto');
    assert.ok(narutoForms.length > 1, 'Expected multiple Naruto transformations');
    const firstForm = narutoForms[0];
    const formMatches = filterWallpapers(GENERATED_WALLPAPERS, 'naruto', '', {
      transformation: firstForm,
    });
    assert.ok(formMatches.length > 0);
    assert.ok(formMatches.every((w) => w.transformation === firstForm));

    // Favourites & recently viewed order preservation
    const favs = filterWallpapers(GENERATED_WALLPAPERS, 'favourites', '', {
      favoriteIds: ['itachi_anbu_rooftop', 'kakashi_anbu_moon'],
    });
    assert.deepEqual(favs.map((w) => w.id).sort(), ['itachi_anbu_rooftop', 'kakashi_anbu_moon']);

    const recentOrder = ['sasuke_rinnegan_night', 'minato_hokage_dawn'];
    const recents = filterWallpapers(GENERATED_WALLPAPERS, 'recently_viewed', '', {
      recentlyViewedIds: recentOrder,
    });
    assert.deepEqual(recents.map((w) => w.id), recentOrder);

    assert.deepEqual(
      filterWallpapers(GENERATED_WALLPAPERS, 'minato', 'monument').map((w) => w.id),
      ['minato_bg_sky']
    );
  });
});

