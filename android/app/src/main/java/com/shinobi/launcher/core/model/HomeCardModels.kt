package com.shinobi.launcher.core.model

/**
 * Permanent visual slot identifiers for the four featured Naruto Sage Mode home shortcut cards.
 *
 * Card artwork is permanently locked to [HomeCardSlotId] and never switches to the assigned
 * application's launcher icon. Users can assign any compatible installed app to any slot.
 */
enum class HomeCardSlotId(
    val defaultTitle: String,
    val defaultSubtitle: String
) {
    RASENGAN("Rasengan", "Quick slot"),
    GALLERY("Gallery", "Photos & art"),
    MUSIC("Music", "Audio & rhythm"),
    CUSTOMIZE("Customize", "Pages & style")
}

/**
 * Persistent assignment record for one permanent home shortcut card.
 * Pure Kotlin (zero Android imports) so serialization and validation are JVM-testable.
 *
 * When [assignedPackageName] is null, the slot falls back cleanly to its default action
 * (e.g., Gallery shortcut, Music shortcut, Launcher Settings, or App Drawer for Rasengan).
 */
data class HomeCardSlotConfig(
    val slotId: HomeCardSlotId,
    val assignedPackageName: String? = null,
    val assignedActivityName: String? = null,
    val assignedLabel: String? = null
) {
    val isCustomAssigned: Boolean
        get() = !assignedPackageName.isNullOrBlank()

    val displayTitle: String
        get() = assignedLabel?.trim()?.takeIf { it.isNotEmpty() } ?: slotId.defaultTitle
}
