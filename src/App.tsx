import { useCallback, useEffect, useMemo, useState } from 'react';
import {
  ACTIVE_THEME_PACKS,
  type AppSettings,
  DEFAULT_SETTINGS,
  type ThemePackItem,
} from './data/themes';
import SplashScreen from './components/SplashScreen';
import BottomNav, { type NavTab } from './components/BottomNav';
import DiscoverScreen from './screens/DiscoverScreen';
import ThemesScreen from './screens/ThemesScreen';
import DownloadsScreen from './screens/DownloadsScreen';
import SavedScreen from './screens/SavedScreen';
import SettingsScreen from './screens/SettingsScreen';
import ThemeDetailScreen from './screens/ThemeDetailScreen';
import LauncherHomePreview from './screens/LauncherHomePreview';

const STORAGE_KEYS = {
  savedIds: 'shinobi_saved_ids_v1',
  recentIds: 'shinobi_recent_ids_v1',
  settings: 'shinobi_settings_v1',
  activeThemeId: 'shinobi_active_theme_v1',
};

function readJson<T>(key: string, fallback: T): T {
  try {
    const raw = localStorage.getItem(key);
    if (!raw) return fallback;
    return JSON.parse(raw) as T;
  } catch {
    return fallback;
  }
}

export default function App() {
  const [showSplash, setShowSplash] = useState(true);
  const [activeTab, setActiveTab] = useState<NavTab>('discover');
  const [focusThemesSearch, setFocusThemesSearch] = useState(false);
  const [detailPackId, setDetailPackId] = useState<string | null>(null);
  const [showHomePreview, setShowHomePreview] = useState(false);

  const [activeThemeId, setActiveThemeId] = useState<string>(() =>
    readJson<string>(STORAGE_KEYS.activeThemeId, ACTIVE_THEME_PACKS[0].id),
  );
  const [savedIds, setSavedIds] = useState<string[]>(() =>
    readJson<string[]>(STORAGE_KEYS.savedIds, []),
  );
  const [recentIds, setRecentIds] = useState<string[]>(() =>
    readJson<string[]>(STORAGE_KEYS.recentIds, []),
  );
  const [settings, setSettings] = useState<AppSettings>(() => ({
    ...DEFAULT_SETTINGS,
    ...readJson<Partial<AppSettings>>(STORAGE_KEYS.settings, {}),
  }));
  const [toast, setToast] = useState<string | null>(null);

  const showToast = useCallback((msg: string) => {
    setToast(msg);
  }, []);

  useEffect(() => {
    if (!toast) return;
    const t = setTimeout(() => setToast(null), 2400);
    return () => clearTimeout(t);
  }, [toast]);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEYS.savedIds, JSON.stringify(savedIds));
    } catch {
      // Ignore storage quota errors
    }
  }, [savedIds]);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEYS.recentIds, JSON.stringify(recentIds));
    } catch {
      // Ignore storage quota errors
    }
  }, [recentIds]);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEYS.settings, JSON.stringify(settings));
    } catch {
      // Ignore storage quota errors
    }
  }, [settings]);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEYS.activeThemeId, JSON.stringify(activeThemeId));
    } catch {
      // Ignore storage quota errors
    }
  }, [activeThemeId]);

  const featuredPack = ACTIVE_THEME_PACKS[0];
  const activePack =
    ACTIVE_THEME_PACKS.find((p) => p.id === activeThemeId) ?? featuredPack;
  const detailPack = useMemo(
    () => ACTIVE_THEME_PACKS.find((p) => p.id === detailPackId) ?? null,
    [detailPackId],
  );
  const savedPacks = useMemo(
    () => ACTIVE_THEME_PACKS.filter((p) => savedIds.includes(p.id)),
    [savedIds],
  );
  const recentlyViewed = useMemo(
    () =>
      recentIds
        .map((id) => ACTIVE_THEME_PACKS.find((p) => p.id === id))
        .filter((p): p is ThemePackItem => Boolean(p)),
    [recentIds],
  );

  const handleOpenTheme = useCallback((pack: ThemePackItem) => {
    setDetailPackId(pack.id);
    setRecentIds((prev) => [pack.id, ...prev.filter((id) => id !== pack.id)].slice(0, 6));
    window.scrollTo({ top: 0, behavior: 'auto' });
  }, []);

  const handleToggleSave = useCallback(
    (id: string) => {
      setSavedIds((prev) => {
        const exists = prev.includes(id);
        showToast(exists ? 'Removed from Saved' : 'Saved to your collection');
        return exists ? prev.filter((item) => item !== id) : [...prev, id];
      });
    },
    [showToast],
  );

  const handleApplyTheme = useCallback(
    (pack: ThemePackItem) => {
      setActiveThemeId(pack.id);
      setDetailPackId(null);
      setShowHomePreview(true);
      showToast(`${pack.character} — ${pack.transformation} active`);
    },
    [showToast],
  );

  const handleSelectTab = useCallback((tab: NavTab) => {
    setDetailPackId(null);
    setShowHomePreview(false);
    setActiveTab(tab);
    window.scrollTo({ top: 0, behavior: 'auto' });
  }, []);

  const handleOpenSearch = useCallback(() => {
    setFocusThemesSearch(true);
    setDetailPackId(null);
    setShowHomePreview(false);
    setActiveTab('themes');
    window.scrollTo({ top: 0, behavior: 'auto' });
  }, []);

  const handleUpdateSettings = useCallback((patch: Partial<AppSettings>) => {
    setSettings((prev) => ({ ...prev, ...patch }));
  }, []);

  const handleClearHistory = useCallback(() => {
    setRecentIds([]);
    setSettings(DEFAULT_SETTINGS);
    showToast('History and preferences reset');
  }, [showToast]);

  const handleFinishSplash = useCallback(() => {
    setShowSplash(false);
  }, []);

  return (
    <div className="min-h-screen bg-[#090A0D] text-[#F5EFE3] font-sans antialiased">
      {showSplash && (
        <SplashScreen
          allowParticles={!settings.batterySaver && settings.animationIntensity !== 'off'}
          onComplete={handleFinishSplash}
        />
      )}

      {showHomePreview ? (
        <LauncherHomePreview
          pack={activePack}
          settings={settings}
          onExit={() => setShowHomePreview(false)}
          onOpenSettings={() => {
            setShowHomePreview(false);
            setDetailPackId(null);
            setActiveTab('settings');
          }}
          onNotify={showToast}
        />
      ) : detailPack ? (
        <ThemeDetailScreen
          pack={detailPack}
          isActive={detailPack.id === activeThemeId}
          isSaved={savedIds.includes(detailPack.id)}
          onBack={() => setDetailPackId(null)}
          onToggleSave={() => handleToggleSave(detailPack.id)}
          onPreview={() => setShowHomePreview(true)}
          onApply={() => handleApplyTheme(detailPack)}
        />
      ) : (
        <main className="min-h-screen">
          {activeTab === 'discover' && (
            <DiscoverScreen
              featuredPack={featuredPack}
              recentlyViewed={recentlyViewed}
              savedIds={savedIds}
              onExploreThemes={() => handleSelectTab('themes')}
              onOpenSearch={handleOpenSearch}
              onOpenTheme={handleOpenTheme}
              onToggleSave={handleToggleSave}
              onOpenLauncherHome={() => setShowHomePreview(true)}
            />
          )}

          {activeTab === 'themes' && (
            <ThemesScreen
              packs={ACTIVE_THEME_PACKS}
              activeThemeId={activeThemeId}
              savedIds={savedIds}
              autoFocusSearch={focusThemesSearch}
              onSearchFocusedConsumed={() => setFocusThemesSearch(false)}
              onOpenTheme={handleOpenTheme}
              onToggleSave={handleToggleSave}
            />
          )}

          {activeTab === 'downloads' && (
            <DownloadsScreen
              installedPack={featuredPack}
              onOpenTheme={handleOpenTheme}
            />
          )}

          {activeTab === 'saved' && (
            <SavedScreen
              savedPacks={savedPacks}
              activeThemeId={activeThemeId}
              onExploreThemes={() => handleSelectTab('themes')}
              onOpenTheme={handleOpenTheme}
              onRemoveSaved={(id) => {
                setSavedIds((prev) => prev.filter((item) => item !== id));
                showToast('Removed from Saved');
              }}
            />
          )}

          {activeTab === 'settings' && (
            <SettingsScreen
              settings={settings}
              onUpdate={handleUpdateSettings}
              onReplaySplash={() => setShowSplash(true)}
              onClearHistory={handleClearHistory}
              onOpenHome={() => setShowHomePreview(true)}
            />
          )}
        </main>
      )}

      {/* Persistent 5-tab bar (hidden on Splash, full-screen Theme Detail, and Home Launcher) */}
      {!showHomePreview && !showSplash && !detailPack && (
        <BottomNav
          activeTab={activeTab}
          savedCount={savedIds.length}
          onSelect={handleSelectTab}
        />
      )}

      {/* Transient toast feedback */}
      {toast && (
        <div
          role="status"
          aria-live="polite"
          className="fixed top-5 left-1/2 -translate-x-1/2 z-[60] px-4 py-2.5 rounded-xl bg-[#1C202A]/95 border border-[#D9A648]/35 backdrop-blur-md text-xs font-medium text-[#F5EFE3] shadow-lg whitespace-nowrap"
        >
          {toast}
        </div>
      )}
    </div>
  );
}
