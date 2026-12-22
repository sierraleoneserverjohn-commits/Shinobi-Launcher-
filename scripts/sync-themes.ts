import { syncThemesToDisk } from './themeSyncCore.ts';

const { registry, changed, outputPath } = syncThemesToDisk();
const errors = registry.diagnostics.filter((d) => d.level === 'error');
const warnings = registry.diagnostics.filter((d) => d.level === 'warning');

console.log(
  `[shinobi-theme-sync] ${changed ? 'Updated' : 'Up to date'} ${outputPath} ` +
    `(${registry.packs.length} packs, ${registry.collections.filter((c) => c.isAvailable).length} active collections, hash=${registry.registryHash})`
);

for (const w of warnings) {
  console.warn(`[shinobi-theme-sync] WARN ${w.code}: ${w.message}`);
}

if (errors.length > 0) {
  for (const e of errors) {
    console.error(`[shinobi-theme-sync] ERROR ${e.code}: ${e.message}`);
  }
  process.exitCode = 1;
}
