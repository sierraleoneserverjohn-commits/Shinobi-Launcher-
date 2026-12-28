import tailwindcss from '@tailwindcss/vite';
import react from '@vitejs/plugin-react';
import fs from 'fs';
import path from 'path';
import type {IncomingMessage, ServerResponse} from 'http';
import {defineConfig, type Plugin} from 'vite';
import {
  ASSET_URL_PREFIX,
  DEFAULT_ANDROID_ASSETS_DIR,
  DEFAULT_ANDROID_THEME_DIR,
  syncThemesToDisk,
} from './scripts/themeSyncCore';

const MIME_BY_EXT: Record<string, string> = {
  '.webp': 'image/webp',
  '.jpg': 'image/jpeg',
  '.jpeg': 'image/jpeg',
  '.png': 'image/png',
  '.svg': 'image/svg+xml',
  '.json': 'application/json',
};

function createAndroidAssetsMiddleware(workspaceRoot: string) {
  const assetsRoot = path.resolve(workspaceRoot, DEFAULT_ANDROID_ASSETS_DIR);
  const prefix = `${ASSET_URL_PREFIX}/`;

  return (req: IncomingMessage, res: ServerResponse, next: () => void) => {
    const rawUrl = req.url ?? '';
    const pathname = rawUrl.split('?')[0];
    if (!pathname.startsWith(prefix)) {
      next();
      return;
    }

    let relativePath: string;
    try {
      relativePath = decodeURIComponent(pathname.slice(prefix.length));
    } catch {
      res.statusCode = 400;
      res.end('Invalid asset path encoding');
      return;
    }

    const resolved = path.resolve(assetsRoot, relativePath);
    if (!resolved.startsWith(assetsRoot + path.sep)) {
      res.statusCode = 403;
      res.end('Forbidden');
      return;
    }

    if (!fs.existsSync(resolved) || !fs.statSync(resolved).isFile()) {
      res.statusCode = 404;
      res.setHeader('Content-Type', 'application/json');
      res.end(JSON.stringify({error: 'Theme asset not found', path: relativePath}));
      return;
    }

    const ext = path.extname(resolved).toLowerCase();
    res.setHeader('Content-Type', MIME_BY_EXT[ext] ?? 'application/octet-stream');
    res.setHeader('Cache-Control', 'no-store');
    fs.createReadStream(resolved).pipe(res);
  };
}

function shinobiThemeSyncPlugin(workspaceRoot: string): Plugin {
  const themeDir = path.resolve(workspaceRoot, DEFAULT_ANDROID_THEME_DIR);
  const assetsThemesDir = path.resolve(workspaceRoot, DEFAULT_ANDROID_ASSETS_DIR, 'themes');

  const runSync = (reason: string) => {
    const {registry, changed} = syncThemesToDisk({workspaceRoot});
    const errors = registry.diagnostics.filter((d) => d.level === 'error');
    if (changed || errors.length > 0) {
      console.log(
        `[shinobi-theme-sync:${reason}] ${registry.packs.length} packs, ` +
          `${registry.collections.filter((c) => c.isAvailable).length} active collections, ` +
          `hash=${registry.registryHash}${errors.length ? ` (${errors.length} error(s))` : ''}`
      );
    }
    return {registry, changed};
  };

  return {
    name: 'shinobi-theme-sync',
    buildStart() {
      runSync('buildStart');
    },
    configureServer(server) {
      server.middlewares.use(createAndroidAssetsMiddleware(workspaceRoot));
      if (process.env.DISABLE_HMR !== 'true') {
        server.watcher.add([
          themeDir,
          assetsThemesDir,
          path.resolve(workspaceRoot, 'android/app/src/main/java/com/shinobi/launcher/core/data/WallpaperRegistry.kt'),
        ]);
        const onChange = (changedPath: string) => {
          const normalized = changedPath.replace(/\\/g, '/');
          if (
            normalized.includes('/theme/') ||
            normalized.includes('/assets/themes/') ||
            normalized.endsWith('/WallpaperRegistry.kt')
          ) {
            const {changed} = runSync('watch');
            if (changed) {
              server.ws.send({type: 'full-reload'});
            }
          }
        };
        server.watcher.on('add', onChange);
        server.watcher.on('change', onChange);
        server.watcher.on('unlink', onChange);
      }
    },
    configurePreviewServer(server) {
      server.middlewares.use(createAndroidAssetsMiddleware(workspaceRoot));
    },
    closeBundle(error?: Error): void {
      if (error) {
        return;
      }
      const distDir = path.resolve(workspaceRoot, 'dist');
      const distThemeAssets = path.resolve(distDir, 'android-theme-assets', 'themes');
      if (fs.existsSync(distDir) && fs.existsSync(assetsThemesDir)) {
        fs.cpSync(assetsThemesDir, distThemeAssets, {recursive: true, force: true});
      }
    },
  };
}

export default defineConfig(() => {
  const workspaceRoot = path.resolve(__dirname);
  return {
    plugins: [
      shinobiThemeSyncPlugin(workspaceRoot),
      react(),
      tailwindcss(),
      // Copies src/assets into dist/ so root-relative URLs like
      // "/src/assets/images/..." (e.g. generate_image output) still resolve
      // in production builds. Do not remove.
      {
        name: 'copy-unbundled-src-assets',
        apply: 'build',
        closeBundle(error?: Error): void {
          if (error) {
            return;
          }
          const distDir = path.resolve(__dirname, 'dist');
          const srcAssets = path.resolve(__dirname, 'src/assets');
          const distAssets = path.resolve(distDir, 'src/assets');
          if (fs.existsSync(distDir) && fs.existsSync(srcAssets)) {
            fs.cpSync(srcAssets, distAssets, {recursive: true, force: true});
          }
        },
      },
    ],
    // Pre-bundle pre-installed React hook libraries at boot so lazy discovery
    // with HMR disabled cannot split React across mismatched .vite/deps hashes.
    optimizeDeps: {
      include: ['react', 'react-dom', 'react-dom/client', 'lucide-react'],
    },
    resolve: {
      dedupe: ['react', 'react-dom'],
      alias: {
        '@': path.resolve(__dirname, '.'),
      },
    },
    server: {
      // HMR is disabled in AI Studio via DISABLE_HMR env var.
      // Do not modify—file watching is disabled to prevent flickering during agent edits.
      hmr: process.env.DISABLE_HMR !== 'true',
      // Disable file watching when DISABLE_HMR is true to save CPU during agent edits.
      watch: process.env.DISABLE_HMR === 'true' ? null : {},
    },
  };
});

