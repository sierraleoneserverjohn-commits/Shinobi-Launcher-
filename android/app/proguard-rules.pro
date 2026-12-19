# Keep Compose and theme pack registry classes safe if R8 optimization is enabled.
-keep class com.shinobi.launcher.theme.** { *; }
-keep class com.shinobi.launcher.core.model.** { *; }
