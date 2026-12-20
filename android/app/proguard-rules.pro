# Keep theme pack registry, domain models, and enum reflection safe under R8 release shrinking.
-keep class com.shinobi.launcher.theme.** { *; }
-keep class com.shinobi.launcher.core.model.** { *; }
-keepclassmembers enum com.shinobi.launcher.core.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Preserve DataStore preferences metadata.
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}

# Don't warn about optional Kotlin/corountines annotations stripped in release builds.
-dontwarn kotlin.Metadata
