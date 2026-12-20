package com.shinobi.launcher.core.domain

import com.shinobi.launcher.core.model.HomeLayoutMutationResult
import com.shinobi.launcher.core.model.HomePageData
import com.shinobi.launcher.core.model.HomePageShortcut

/**
 * Pure Kotlin domain logic for managing multi-page home screens,
 * shortcut placement/movement/removal, default page selection, validation,
 * and deterministic serialization for Jetpack DataStore persistence.
 */
object HomeLayoutLogic {

    const val MIN_PAGES = 1
    const val MAX_PAGES = 7
    const val MIN_GRID = 3
    const val MAX_GRID = 5
    private const val FORMAT_HEADER = "v1"

    fun defaultPages(): List<HomePageData> = listOf(
        HomePageData(id = "page_sage_home", title = "Sage Home", shortcuts = emptyList()),
        HomePageData(id = "page_apps_1", title = "Apps", shortcuts = emptyList())
    )

    fun clampGridColumns(value: Int): Int = value.coerceIn(MIN_GRID, MAX_GRID)

    fun clampGridRows(value: Int): Int = value.coerceIn(MIN_GRID, MAX_GRID)

    fun clampDefaultPageIndex(index: Int, pageCount: Int): Int {
        if (pageCount <= 0) return 0
        return index.coerceIn(0, pageCount - 1)
    }

    fun normalize(
        pages: List<HomePageData>,
        defaultPageIndex: Int
    ): Pair<List<HomePageData>, Int> {
        val source = if (pages.isEmpty()) defaultPages() else pages
        val seenIds = mutableSetOf<String>()
        val normalized = source
            .take(MAX_PAGES)
            .mapIndexed { idx, page ->
                var candidateId = page.id.trim().ifEmpty { "page_${idx + 1}" }
                if (!seenIds.add(candidateId)) {
                    var suffix = 2
                    while (!seenIds.add("${candidateId}_$suffix")) {
                        suffix++
                    }
                    candidateId = "${candidateId}_$suffix"
                }
                val cleanTitle = page.title.trim().ifEmpty { "Page ${idx + 1}" }
                val uniqueShortcuts = page.shortcuts
                    .filter { it.packageName.isNotBlank() && it.activityName.isNotBlank() }
                    .distinctBy { it.uniqueKey }
                HomePageData(id = candidateId, title = cleanTitle, shortcuts = uniqueShortcuts)
            }
        val clampedDefault = clampDefaultPageIndex(defaultPageIndex, normalized.size)
        return normalized to clampedDefault
    }

    fun addPage(
        pages: List<HomePageData>,
        defaultPageIndex: Int,
        customTitle: String? = null
    ): HomeLayoutMutationResult {
        val (safePages, safeDefault) = normalize(pages, defaultPageIndex)
        if (safePages.size >= MAX_PAGES) {
            return HomeLayoutMutationResult(
                pages = safePages,
                defaultPageIndex = safeDefault,
                changed = false,
                message = "Maximum of $MAX_PAGES home pages reached"
            )
        }
        val nextNum = safePages.size + 1
        val existingIds = safePages.map { it.id }.toSet()
        var newId = "page_$nextNum"
        var counter = nextNum
        while (existingIds.contains(newId)) {
            counter++
            newId = "page_$counter"
        }
        val title = customTitle?.trim()?.takeIf { it.isNotEmpty() } ?: "Page $nextNum"
        val updated = safePages + HomePageData(id = newId, title = title, shortcuts = emptyList())
        return HomeLayoutMutationResult(
            pages = updated,
            defaultPageIndex = safeDefault,
            changed = true,
            message = "Added home page \"$title\""
        )
    }

    fun removeEmptyPage(
        pages: List<HomePageData>,
        defaultPageIndex: Int,
        pageIndex: Int
    ): HomeLayoutMutationResult {
        val (safePages, safeDefault) = normalize(pages, defaultPageIndex)
        if (safePages.size <= MIN_PAGES) {
            return HomeLayoutMutationResult(
                pages = safePages,
                defaultPageIndex = safeDefault,
                changed = false,
                message = "At least one home page is required"
            )
        }
        if (pageIndex !in safePages.indices) {
            return HomeLayoutMutationResult(
                pages = safePages,
                defaultPageIndex = safeDefault,
                changed = false,
                message = "Invalid home page index"
            )
        }
        val target = safePages[pageIndex]
        if (target.shortcuts.isNotEmpty()) {
            return HomeLayoutMutationResult(
                pages = safePages,
                defaultPageIndex = safeDefault,
                changed = false,
                message = "Move or remove shortcuts on \"${target.title}\" before deleting it"
            )
        }
        val updated = safePages.toMutableList().apply { removeAt(pageIndex) }
        val updatedDefault = when {
            safeDefault > pageIndex -> safeDefault - 1
            safeDefault >= updated.size -> updated.lastIndex
            else -> safeDefault
        }
        return HomeLayoutMutationResult(
            pages = updated,
            defaultPageIndex = updatedDefault,
            changed = true,
            message = "Removed empty page \"${target.title}\""
        )
    }

    fun setDefaultPage(
        pages: List<HomePageData>,
        targetIndex: Int
    ): HomeLayoutMutationResult {
        val (safePages, _) = normalize(pages, 0)
        val clamped = clampDefaultPageIndex(targetIndex, safePages.size)
        val isValid = targetIndex in safePages.indices
        val targetTitle = safePages[clamped].title
        return HomeLayoutMutationResult(
            pages = safePages,
            defaultPageIndex = clamped,
            changed = isValid,
            message = if (isValid) {
                "\"$targetTitle\" set as default home page"
            } else {
                "Invalid page index; defaulted to \"$targetTitle\""
            }
        )
    }

    fun movePage(
        pages: List<HomePageData>,
        defaultPageIndex: Int,
        fromIndex: Int,
        toIndex: Int
    ): HomeLayoutMutationResult {
        val (safePages, safeDefault) = normalize(pages, defaultPageIndex)
        if (fromIndex !in safePages.indices || toIndex !in safePages.indices) {
            return HomeLayoutMutationResult(
                pages = safePages,
                defaultPageIndex = safeDefault,
                changed = false,
                message = "Invalid page position"
            )
        }
        if (fromIndex == toIndex) {
            return HomeLayoutMutationResult(
                pages = safePages,
                defaultPageIndex = safeDefault,
                changed = false,
                message = "Page is already in that position"
            )
        }
        val defaultId = safePages[safeDefault].id
        val mutable = safePages.toMutableList()
        val moved = mutable.removeAt(fromIndex)
        mutable.add(toIndex, moved)
        val updatedDefault = mutable.indexOfFirst { it.id == defaultId }.coerceAtLeast(0)
        return HomeLayoutMutationResult(
            pages = mutable,
            defaultPageIndex = updatedDefault,
            changed = true,
            message = "Moved \"${moved.title}\" to position ${toIndex + 1}"
        )
    }

    fun placeShortcut(
        pages: List<HomePageData>,
        defaultPageIndex: Int,
        pageIndex: Int,
        shortcut: HomePageShortcut,
        maxPerPage: Int = 25
    ): HomeLayoutMutationResult {
        val (safePages, safeDefault) = normalize(pages, defaultPageIndex)
        if (pageIndex !in safePages.indices) {
            return HomeLayoutMutationResult(
                pages = safePages,
                defaultPageIndex = safeDefault,
                changed = false,
                message = "Invalid target home page"
            )
        }
        if (shortcut.packageName.isBlank() || shortcut.activityName.isBlank()) {
            return HomeLayoutMutationResult(
                pages = safePages,
                defaultPageIndex = safeDefault,
                changed = false,
                message = "Invalid app shortcut"
            )
        }
        val page = safePages[pageIndex]
        if (page.shortcuts.any { it.uniqueKey == shortcut.uniqueKey }) {
            return HomeLayoutMutationResult(
                pages = safePages,
                defaultPageIndex = safeDefault,
                changed = false,
                message = "${shortcut.label} is already on \"${page.title}\""
            )
        }
        if (page.shortcuts.size >= maxPerPage) {
            return HomeLayoutMutationResult(
                pages = safePages,
                defaultPageIndex = safeDefault,
                changed = false,
                message = "\"${page.title}\" is full ($maxPerPage shortcuts)"
            )
        }
        val updatedPage = page.copy(shortcuts = page.shortcuts + shortcut)
        val updated = safePages.toMutableList().apply { set(pageIndex, updatedPage) }
        return HomeLayoutMutationResult(
            pages = updated,
            defaultPageIndex = safeDefault,
            changed = true,
            message = "Added ${shortcut.label} to \"${page.title}\""
        )
    }

    fun moveShortcutToPage(
        pages: List<HomePageData>,
        defaultPageIndex: Int,
        fromPageIndex: Int,
        shortcutKey: String,
        toPageIndex: Int,
        maxPerPage: Int = 25
    ): HomeLayoutMutationResult {
        val (safePages, safeDefault) = normalize(pages, defaultPageIndex)
        if (fromPageIndex !in safePages.indices || toPageIndex !in safePages.indices) {
            return HomeLayoutMutationResult(
                pages = safePages,
                defaultPageIndex = safeDefault,
                changed = false,
                message = "Invalid home page index"
            )
        }
        if (fromPageIndex == toPageIndex) {
            return HomeLayoutMutationResult(
                pages = safePages,
                defaultPageIndex = safeDefault,
                changed = false,
                message = "Shortcut is already on that page"
            )
        }
        val sourcePage = safePages[fromPageIndex]
        val targetPage = safePages[toPageIndex]
        val shortcut = sourcePage.shortcuts.firstOrNull { it.uniqueKey == shortcutKey }
            ?: return HomeLayoutMutationResult(
                pages = safePages,
                defaultPageIndex = safeDefault,
                changed = false,
                message = "Shortcut not found on \"${sourcePage.title}\""
            )
        if (targetPage.shortcuts.any { it.uniqueKey == shortcutKey }) {
            return HomeLayoutMutationResult(
                pages = safePages,
                defaultPageIndex = safeDefault,
                changed = false,
                message = "${shortcut.label} is already on \"${targetPage.title}\""
            )
        }
        if (targetPage.shortcuts.size >= maxPerPage) {
            return HomeLayoutMutationResult(
                pages = safePages,
                defaultPageIndex = safeDefault,
                changed = false,
                message = "\"${targetPage.title}\" is full ($maxPerPage shortcuts)"
            )
        }
        val updated = safePages.toMutableList()
        updated[fromPageIndex] = sourcePage.copy(
            shortcuts = sourcePage.shortcuts.filterNot { it.uniqueKey == shortcutKey }
        )
        updated[toPageIndex] = targetPage.copy(
            shortcuts = targetPage.shortcuts + shortcut
        )
        return HomeLayoutMutationResult(
            pages = updated,
            defaultPageIndex = safeDefault,
            changed = true,
            message = "Moved ${shortcut.label} to \"${targetPage.title}\""
        )
    }

    fun removeShortcutFromPage(
        pages: List<HomePageData>,
        defaultPageIndex: Int,
        pageIndex: Int,
        shortcutKey: String
    ): HomeLayoutMutationResult {
        val (safePages, safeDefault) = normalize(pages, defaultPageIndex)
        if (pageIndex !in safePages.indices) {
            return HomeLayoutMutationResult(
                pages = safePages,
                defaultPageIndex = safeDefault,
                changed = false,
                message = "Invalid home page index"
            )
        }
        val page = safePages[pageIndex]
        val removed = page.shortcuts.firstOrNull { it.uniqueKey == shortcutKey }
            ?: return HomeLayoutMutationResult(
                pages = safePages,
                defaultPageIndex = safeDefault,
                changed = false,
                message = "Shortcut not found on \"${page.title}\""
            )
        val updatedPage = page.copy(
            shortcuts = page.shortcuts.filterNot { it.uniqueKey == shortcutKey }
        )
        val updated = safePages.toMutableList().apply { set(pageIndex, updatedPage) }
        return HomeLayoutMutationResult(
            pages = updated,
            defaultPageIndex = safeDefault,
            changed = true,
            message = "Removed ${removed.label} from home"
        )
    }

    /**
     * Dependency-free deterministic serializer suitable for Jetpack DataStore and pure JVM tests.
     * Format:
     *   v1
     *   <escapedId>|<escapedTitle>|<escapedPkg>;<escapedActivity>;<escapedLabel>|<...>
     */
    fun encodePages(pages: List<HomePageData>): String {
        val (safePages, _) = normalize(pages, 0)
        return buildString {
            append(FORMAT_HEADER)
            safePages.forEach { page ->
                append('\n')
                append(escape(page.id))
                append('|')
                append(escape(page.title))
                page.shortcuts.forEach { s ->
                    append('|')
                    append(escape(s.packageName))
                    append(';')
                    append(escape(s.activityName))
                    append(';')
                    append(escape(s.label))
                }
            }
        }
    }

    /**
     * Restores persisted home pages from DataStore. Falls back cleanly to defaultPages()
     * if the stored string is blank, malformed, or uses an unrecognized format.
     */
    fun decodePages(raw: String?): List<HomePageData> {
        if (raw.isNullOrBlank()) return defaultPages()
        val lines = raw.split('\n').filter { it.isNotEmpty() }
        if (lines.size < 2 || lines.first().trim() != FORMAT_HEADER) {
            return defaultPages()
        }
        val parsed = lines.drop(1).mapNotNull { line ->
            val segments = splitEscaped(line, '|')
            if (segments.size < 2) return@mapNotNull null
            val id = unescape(segments[0]).trim()
            val title = unescape(segments[1]).trim()
            if (id.isEmpty()) return@mapNotNull null
            val shortcuts = segments.drop(2).mapNotNull { entry ->
                val fields = splitEscaped(entry, ';')
                if (fields.size != 3) return@mapNotNull null
                val pkg = unescape(fields[0]).trim()
                val act = unescape(fields[1]).trim()
                val label = unescape(fields[2]).trim().ifEmpty { pkg }
                if (pkg.isEmpty() || act.isEmpty()) null else HomePageShortcut(pkg, act, label)
            }
            HomePageData(
                id = id,
                title = title.ifEmpty { "Page" },
                shortcuts = shortcuts
            )
        }
        return if (parsed.isEmpty()) defaultPages() else normalize(parsed, 0).first
    }

    /**
     * Reorders a pinned shortcut within the same home page for drag-and-drop placement.
     */
    fun reorderShortcutOnPage(
        pages: List<HomePageData>,
        defaultPageIndex: Int,
        pageIndex: Int,
        fromIndex: Int,
        toIndex: Int
    ): HomeLayoutMutationResult {
        val (safePages, safeDefault) = normalize(pages, defaultPageIndex)
        if (pageIndex !in safePages.indices) {
            return HomeLayoutMutationResult(safePages, safeDefault, false, "Invalid home page index")
        }
        val page = safePages[pageIndex]
        if (fromIndex !in page.shortcuts.indices || toIndex !in page.shortcuts.indices) {
            return HomeLayoutMutationResult(safePages, safeDefault, false, "Invalid shortcut position")
        }
        if (fromIndex == toIndex) {
            return HomeLayoutMutationResult(safePages, safeDefault, false, "Shortcut already in position")
        }
        val mutableShortcuts = page.shortcuts.toMutableList()
        val moved = mutableShortcuts.removeAt(fromIndex)
        mutableShortcuts.add(toIndex, moved)
        val updated = safePages.toMutableList().apply {
            set(pageIndex, page.copy(shortcuts = mutableShortcuts))
        }
        return HomeLayoutMutationResult(
            pages = updated,
            defaultPageIndex = safeDefault,
            changed = true,
            message = "Moved ${moved.label}"
        )
    }

    /**
     * Inserts a shortcut at a specific slot index on a target home page (used when dragging from Drawer
     * or dragging across pages onto an explicit destination cell).
     */
    fun moveShortcutToPageAt(
        pages: List<HomePageData>,
        defaultPageIndex: Int,
        fromPageIndex: Int,
        shortcutKey: String,
        toPageIndex: Int,
        targetIndex: Int,
        maxPerPage: Int = 25
    ): HomeLayoutMutationResult {
        val (safePages, safeDefault) = normalize(pages, defaultPageIndex)
        if (fromPageIndex !in safePages.indices || toPageIndex !in safePages.indices) {
            return HomeLayoutMutationResult(safePages, safeDefault, false, "Invalid home page index")
        }
        if (fromPageIndex == toPageIndex) {
            val fromIdx = safePages[fromPageIndex].shortcuts.indexOfFirst { it.uniqueKey == shortcutKey }
            if (fromIdx < 0) {
                return HomeLayoutMutationResult(safePages, safeDefault, false, "Shortcut not found")
            }
            val clampedTarget = targetIndex.coerceIn(0, safePages[fromPageIndex].shortcuts.lastIndex)
            return reorderShortcutOnPage(safePages, safeDefault, fromPageIndex, fromIdx, clampedTarget)
        }
        val sourcePage = safePages[fromPageIndex]
        val targetPage = safePages[toPageIndex]
        val shortcut = sourcePage.shortcuts.firstOrNull { it.uniqueKey == shortcutKey }
            ?: return HomeLayoutMutationResult(safePages, safeDefault, false, "Shortcut not found")
        if (targetPage.shortcuts.any { it.uniqueKey == shortcutKey }) {
            return HomeLayoutMutationResult(
                safePages,
                safeDefault,
                false,
                "${shortcut.label} is already on \"${targetPage.title}\""
            )
        }
        if (targetPage.shortcuts.size >= maxPerPage) {
            return HomeLayoutMutationResult(
                safePages,
                safeDefault,
                false,
                "\"${targetPage.title}\" is full ($maxPerPage shortcuts)"
            )
        }
        val insertIndex = targetIndex.coerceIn(0, targetPage.shortcuts.size)
        val updatedTarget = targetPage.shortcuts.toMutableList().apply { add(insertIndex, shortcut) }
        val updated = safePages.toMutableList()
        updated[fromPageIndex] = sourcePage.copy(
            shortcuts = sourcePage.shortcuts.filterNot { it.uniqueKey == shortcutKey }
        )
        updated[toPageIndex] = targetPage.copy(shortcuts = updatedTarget)
        return HomeLayoutMutationResult(
            pages = updated,
            defaultPageIndex = safeDefault,
            changed = true,
            message = "Moved ${shortcut.label} to \"${targetPage.title}\""
        )
    }

    /**
     * Places a new shortcut at an explicit target position (e.g., dropped from App Drawer).
     */
    fun placeShortcutAt(
        pages: List<HomePageData>,
        defaultPageIndex: Int,
        pageIndex: Int,
        shortcut: HomePageShortcut,
        targetIndex: Int,
        maxPerPage: Int = 25
    ): HomeLayoutMutationResult {
        val (safePages, safeDefault) = normalize(pages, defaultPageIndex)
        if (pageIndex !in safePages.indices) {
            return HomeLayoutMutationResult(safePages, safeDefault, false, "Invalid target home page")
        }
        val page = safePages[pageIndex]
        if (page.shortcuts.any { it.uniqueKey == shortcut.uniqueKey }) {
            return HomeLayoutMutationResult(
                safePages,
                safeDefault,
                false,
                "${shortcut.label} is already on \"${page.title}\""
            )
        }
        if (page.shortcuts.size >= maxPerPage) {
            return HomeLayoutMutationResult(
                safePages,
                safeDefault,
                false,
                "\"${page.title}\" is full ($maxPerPage shortcuts)"
            )
        }
        val insertAt = targetIndex.coerceIn(0, page.shortcuts.size)
        val updatedShortcuts = page.shortcuts.toMutableList().apply { add(insertAt, shortcut) }
        val updated = safePages.toMutableList().apply { set(pageIndex, page.copy(shortcuts = updatedShortcuts)) }
        return HomeLayoutMutationResult(
            pages = updated,
            defaultPageIndex = safeDefault,
            changed = true,
            message = "Placed ${shortcut.label} on \"${page.title}\""
        )
    }

    /**
     * Atomically creates a new home page at the end and places [shortcut] onto it
     * (used when dragging beyond the last page from App Drawer).
     */
    fun createPageAndPlaceShortcut(
        pages: List<HomePageData>,
        defaultPageIndex: Int,
        shortcut: HomePageShortcut,
        maxPerPage: Int = 25,
        customTitle: String? = null
    ): HomeLayoutMutationResult {
        val (safePages, safeDefault) = normalize(pages, defaultPageIndex)
        if (shortcut.packageName.isBlank() || shortcut.activityName.isBlank()) {
            return HomeLayoutMutationResult(safePages, safeDefault, false, "Invalid app shortcut")
        }
        if (maxPerPage <= 0) {
            return HomeLayoutMutationResult(safePages, safeDefault, false, "Target page capacity is zero")
        }
        val addedResult = addPage(safePages, safeDefault, customTitle)
        if (!addedResult.changed) {
            return addedResult
        }
        val newPageIndex = addedResult.pages.lastIndex
        val newPage = addedResult.pages[newPageIndex].copy(shortcuts = listOf(shortcut))
        val updated = addedResult.pages.toMutableList().apply { set(newPageIndex, newPage) }
        return HomeLayoutMutationResult(
            pages = updated,
            defaultPageIndex = addedResult.defaultPageIndex,
            changed = true,
            message = "Created \"${newPage.title}\" with ${shortcut.label}"
        )
    }

    /**
     * Atomically creates a new overflow home page at the end and moves [shortcutKey]
     * from [fromPageIndex] onto that newly created page. If [fromPageIndex] was an extra
     * overflow page (>= 2) that is now empty and not the default page, it is cleaned up.
     */
    fun createPageAndMoveShortcut(
        pages: List<HomePageData>,
        defaultPageIndex: Int,
        fromPageIndex: Int,
        shortcutKey: String,
        maxPerPage: Int = 25,
        customTitle: String? = null
    ): HomeLayoutMutationResult {
        val (safePages, safeDefault) = normalize(pages, defaultPageIndex)
        if (fromPageIndex !in safePages.indices) {
            return HomeLayoutMutationResult(safePages, safeDefault, false, "Invalid source home page")
        }
        if (maxPerPage <= 0) {
            return HomeLayoutMutationResult(safePages, safeDefault, false, "Target page capacity is zero")
        }
        val sourcePage = safePages[fromPageIndex]
        val shortcut = sourcePage.shortcuts.firstOrNull { it.uniqueKey == shortcutKey }
            ?: return HomeLayoutMutationResult(safePages, safeDefault, false, "Shortcut not found")

        val addedResult = addPage(safePages, safeDefault, customTitle)
        if (!addedResult.changed) {
            return addedResult
        }
        val newPageIndex = addedResult.pages.lastIndex
        val updated = addedResult.pages.toMutableList()
        updated[fromPageIndex] = sourcePage.copy(
            shortcuts = sourcePage.shortcuts.filterNot { it.uniqueKey == shortcutKey }
        )
        val createdTitle = updated[newPageIndex].title
        updated[newPageIndex] = updated[newPageIndex].copy(shortcuts = listOf(shortcut))

        val cleaned = cleanupEmptyOverflowPage(
            pages = updated,
            defaultPageIndex = addedResult.defaultPageIndex,
            candidatePageIndex = fromPageIndex
        )
        return HomeLayoutMutationResult(
            pages = cleaned.pages,
            defaultPageIndex = cleaned.defaultPageIndex,
            changed = true,
            message = "Moved ${shortcut.label} to \"$createdTitle\""
        )
    }

    /**
     * Cleans up an unnecessary empty overflow page (index >= 2) if it became empty
     * after moving or removing its last shortcut, while always preserving the Hero
     * page (index 0), primary Apps page (index 1), and current default page.
     */
    fun cleanupEmptyOverflowPage(
        pages: List<HomePageData>,
        defaultPageIndex: Int,
        candidatePageIndex: Int
    ): HomeLayoutMutationResult {
        val (safePages, safeDefault) = normalize(pages, defaultPageIndex)
        if (candidatePageIndex < 2 ||
            candidatePageIndex !in safePages.indices ||
            candidatePageIndex == safeDefault ||
            safePages.size <= MIN_PAGES
        ) {
            return HomeLayoutMutationResult(safePages, safeDefault, false, "Page preserved")
        }
        val target = safePages[candidatePageIndex]
        if (target.shortcuts.isNotEmpty()) {
            return HomeLayoutMutationResult(safePages, safeDefault, false, "Page is not empty")
        }
        val updated = safePages.toMutableList().apply { removeAt(candidatePageIndex) }
        val updatedDefault = when {
            safeDefault > candidatePageIndex -> safeDefault - 1
            safeDefault >= updated.size -> updated.lastIndex
            else -> safeDefault
        }
        return HomeLayoutMutationResult(
            pages = updated,
            defaultPageIndex = updatedDefault,
            changed = true,
            message = "Cleaned up empty page \"${target.title}\""
        )
    }

    /**
     * Resolves a persisted shortcut against currently installed apps by exact activity key first,
     * falling back cleanly to package name if an app update changed its launcher activity alias.
     */
    fun <T> resolveShortcutMatch(
        shortcut: HomePageShortcut,
        byKey: Map<String, T>,
        byPackage: Map<String, T>
    ): T? = byKey[shortcut.uniqueKey] ?: byPackage[shortcut.packageName]

    /**
     * Safely strips shortcuts whose packages are confirmed uninstalled without crashing or dropping valid pages.
     */
    fun pruneUnavailableShortcuts(
        pages: List<HomePageData>,
        defaultPageIndex: Int,
        installedPackages: Set<String>
    ): HomeLayoutMutationResult {
        val (safePages, safeDefault) = normalize(pages, defaultPageIndex)
        var anyChanged = false
        val pruned = safePages.map { page ->
            val kept = page.shortcuts.filter { it.packageName in installedPackages }
            if (kept.size != page.shortcuts.size) anyChanged = true
            page.copy(shortcuts = kept)
        }
        return HomeLayoutMutationResult(
            pages = pruned,
            defaultPageIndex = safeDefault,
            changed = anyChanged,
            message = if (anyChanged) "Removed unavailable app shortcuts" else "All shortcuts available"
        )
    }

    // --- Permanent 4 Home Shortcut Card Slot Persistence ---

    private const val CARD_SLOTS_HEADER = "cards_v1"

    fun defaultCardSlots(): List<com.shinobi.launcher.core.model.HomeCardSlotConfig> =
        com.shinobi.launcher.core.model.HomeCardSlotId.entries.map { slotId ->
            com.shinobi.launcher.core.model.HomeCardSlotConfig(slotId = slotId)
        }

    fun normalizeCardSlots(
        slots: List<com.shinobi.launcher.core.model.HomeCardSlotConfig>
    ): List<com.shinobi.launcher.core.model.HomeCardSlotConfig> {
        val byId = slots.associateBy { it.slotId }
        return com.shinobi.launcher.core.model.HomeCardSlotId.entries.map { slotId ->
            val candidate = byId[slotId]
            if (candidate == null || candidate.assignedPackageName.isNullOrBlank()) {
                com.shinobi.launcher.core.model.HomeCardSlotConfig(slotId = slotId)
            } else {
                candidate.copy(
                    assignedPackageName = candidate.assignedPackageName.trim(),
                    assignedActivityName = candidate.assignedActivityName?.trim()?.takeIf { it.isNotEmpty() },
                    assignedLabel = candidate.assignedLabel?.trim()?.takeIf { it.isNotEmpty() }
                )
            }
        }
    }

    fun assignCardSlot(
        slots: List<com.shinobi.launcher.core.model.HomeCardSlotConfig>,
        slotId: com.shinobi.launcher.core.model.HomeCardSlotId,
        packageName: String,
        activityName: String?,
        label: String
    ): List<com.shinobi.launcher.core.model.HomeCardSlotConfig> {
        val cleanPkg = packageName.trim()
        if (cleanPkg.isEmpty()) return normalizeCardSlots(slots)
        val cleanLabel = label.trim().ifEmpty { slotId.defaultTitle }
        return normalizeCardSlots(slots).map { existing ->
            if (existing.slotId == slotId) {
                com.shinobi.launcher.core.model.HomeCardSlotConfig(
                    slotId = slotId,
                    assignedPackageName = cleanPkg,
                    assignedActivityName = activityName?.trim()?.takeIf { it.isNotEmpty() },
                    assignedLabel = cleanLabel
                )
            } else {
                existing
            }
        }
    }

    fun resetCardSlot(
        slots: List<com.shinobi.launcher.core.model.HomeCardSlotConfig>,
        slotId: com.shinobi.launcher.core.model.HomeCardSlotId
    ): List<com.shinobi.launcher.core.model.HomeCardSlotConfig> {
        return normalizeCardSlots(slots).map { existing ->
            if (existing.slotId == slotId) {
                com.shinobi.launcher.core.model.HomeCardSlotConfig(slotId = slotId)
            } else {
                existing
            }
        }
    }

    fun encodeCardSlots(slots: List<com.shinobi.launcher.core.model.HomeCardSlotConfig>): String {
        val safe = normalizeCardSlots(slots)
        return buildString {
            append(CARD_SLOTS_HEADER)
            safe.forEach { slot ->
                append('\n')
                append(escape(slot.slotId.name))
                append('|')
                append(escape(slot.assignedPackageName.orEmpty()))
                append('|')
                append(escape(slot.assignedActivityName.orEmpty()))
                append('|')
                append(escape(slot.assignedLabel.orEmpty()))
            }
        }
    }

    fun decodeCardSlots(raw: String?): List<com.shinobi.launcher.core.model.HomeCardSlotConfig> {
        if (raw.isNullOrBlank()) return defaultCardSlots()
        val lines = raw.split('\n').filter { it.isNotEmpty() }
        if (lines.firstOrNull()?.trim() != CARD_SLOTS_HEADER) return defaultCardSlots()
        val parsed = lines.drop(1).mapNotNull { line ->
            val fields = splitEscaped(line, '|')
            if (fields.size != 4) return@mapNotNull null
            val slotId = runCatching {
                com.shinobi.launcher.core.model.HomeCardSlotId.valueOf(unescape(fields[0]).trim())
            }.getOrNull() ?: return@mapNotNull null
            val pkg = unescape(fields[1]).trim().takeIf { it.isNotEmpty() }
            val act = unescape(fields[2]).trim().takeIf { it.isNotEmpty() }
            val label = unescape(fields[3]).trim().takeIf { it.isNotEmpty() }
            com.shinobi.launcher.core.model.HomeCardSlotConfig(
                slotId = slotId,
                assignedPackageName = pkg,
                assignedActivityName = act,
                assignedLabel = label
            )
        }
        return normalizeCardSlots(parsed)
    }

    // --- Independent Kurama Edition Chakra Orbit Slot Persistence ---

    private const val ORBIT_SLOTS_HEADER = "orbit_v1"

    fun defaultOrbitSlots(): List<com.shinobi.launcher.core.model.OrbitSlotConfig> =
        com.shinobi.launcher.core.model.OrbitSlotId.entries.map { slotId ->
            com.shinobi.launcher.core.model.OrbitSlotConfig(slotId = slotId)
        }

    fun normalizeOrbitSlots(
        slots: List<com.shinobi.launcher.core.model.OrbitSlotConfig>
    ): List<com.shinobi.launcher.core.model.OrbitSlotConfig> {
        val byId = slots.associateBy { it.slotId }
        return com.shinobi.launcher.core.model.OrbitSlotId.entries.map { slotId ->
            val candidate = byId[slotId]
            if (candidate == null || candidate.assignedPackageName.isNullOrBlank()) {
                com.shinobi.launcher.core.model.OrbitSlotConfig(slotId = slotId)
            } else {
                candidate.copy(
                    assignedPackageName = candidate.assignedPackageName.trim(),
                    assignedActivityName = candidate.assignedActivityName?.trim()?.takeIf { it.isNotEmpty() },
                    assignedLabel = candidate.assignedLabel?.trim()?.takeIf { it.isNotEmpty() }
                )
            }
        }
    }

    fun assignOrbitSlot(
        slots: List<com.shinobi.launcher.core.model.OrbitSlotConfig>,
        slotId: com.shinobi.launcher.core.model.OrbitSlotId,
        packageName: String,
        activityName: String?,
        label: String
    ): List<com.shinobi.launcher.core.model.OrbitSlotConfig> {
        val cleanPkg = packageName.trim()
        if (cleanPkg.isEmpty()) return normalizeOrbitSlots(slots)
        val cleanLabel = label.trim().ifEmpty { slotId.defaultTitle }
        return normalizeOrbitSlots(slots).map { existing ->
            if (existing.slotId == slotId) {
                com.shinobi.launcher.core.model.OrbitSlotConfig(
                    slotId = slotId,
                    assignedPackageName = cleanPkg,
                    assignedActivityName = activityName?.trim()?.takeIf { it.isNotEmpty() },
                    assignedLabel = cleanLabel
                )
            } else {
                existing
            }
        }
    }

    fun resetOrbitSlot(
        slots: List<com.shinobi.launcher.core.model.OrbitSlotConfig>,
        slotId: com.shinobi.launcher.core.model.OrbitSlotId
    ): List<com.shinobi.launcher.core.model.OrbitSlotConfig> {
        return normalizeOrbitSlots(slots).map { existing ->
            if (existing.slotId == slotId) {
                com.shinobi.launcher.core.model.OrbitSlotConfig(slotId = slotId)
            } else {
                existing
            }
        }
    }

    fun encodeOrbitSlots(slots: List<com.shinobi.launcher.core.model.OrbitSlotConfig>): String {
        val safe = normalizeOrbitSlots(slots)
        return buildString {
            append(ORBIT_SLOTS_HEADER)
            safe.forEach { slot ->
                append('\n')
                append(escape(slot.slotId.name))
                append('|')
                append(escape(slot.assignedPackageName.orEmpty()))
                append('|')
                append(escape(slot.assignedActivityName.orEmpty()))
                append('|')
                append(escape(slot.assignedLabel.orEmpty()))
            }
        }
    }

    fun decodeOrbitSlots(raw: String?): List<com.shinobi.launcher.core.model.OrbitSlotConfig> {
        if (raw.isNullOrBlank()) return defaultOrbitSlots()
        val lines = raw.split('\n').filter { it.isNotEmpty() }
        if (lines.firstOrNull()?.trim() != ORBIT_SLOTS_HEADER) return defaultOrbitSlots()
        val parsed = lines.drop(1).mapNotNull { line ->
            val fields = splitEscaped(line, '|')
            if (fields.size != 4) return@mapNotNull null
            val slotId = runCatching {
                com.shinobi.launcher.core.model.OrbitSlotId.valueOf(unescape(fields[0]).trim())
            }.getOrNull() ?: return@mapNotNull null
            val pkg = unescape(fields[1]).trim().takeIf { it.isNotEmpty() }
            val act = unescape(fields[2]).trim().takeIf { it.isNotEmpty() }
            val label = unescape(fields[3]).trim().takeIf { it.isNotEmpty() }
            com.shinobi.launcher.core.model.OrbitSlotConfig(
                slotId = slotId,
                assignedPackageName = pkg,
                assignedActivityName = act,
                assignedLabel = label
            )
        }
        return normalizeOrbitSlots(parsed)
    }

    // --- Independent Per-Theme Preference Snapshots ---

    private const val SNAPSHOTS_HEADER = "theme_snaps_v1"

    fun encodeThemeSnapshots(
        snapshots: Map<String, com.shinobi.launcher.core.model.ThemePreferencesSnapshot>
    ): String {
        if (snapshots.isEmpty()) return ""
        return buildString {
            append(SNAPSHOTS_HEADER)
            snapshots.forEach { (themeId, snap) ->
                append('\n')
                append(escape(themeId))
                append('|')
                append(escape(snap.customWallpaperUri.orEmpty()))
                append('|')
                append(snap.clockStyle.name)
                append('|')
                append(snap.use24HourClock)
                append('|')
                append(snap.showDateWidget)
                append('|')
                append(snap.showBatteryWidget)
                append('|')
                append(snap.showMusicWidget)
                append('|')
                append(snap.showGreeting)
                append('|')
                append(snap.iconSizeScale.name)
                append('|')
                append(snap.dockStyle.name)
                append('|')
                append(snap.drawerColumns)
                append('|')
                append(snap.drawerAppearance.name)
                append('|')
                append(snap.showDrawerLabels)
                append('|')
                append(snap.animationIntensity.name)
                append('|')
                append(snap.performanceMode.name)
            }
        }
    }

    fun decodeThemeSnapshots(
        raw: String?
    ): Map<String, com.shinobi.launcher.core.model.ThemePreferencesSnapshot> {
        if (raw.isNullOrBlank()) return emptyMap()
        val lines = raw.split('\n').filter { it.isNotEmpty() }
        if (lines.firstOrNull()?.trim() != SNAPSHOTS_HEADER) return emptyMap()
        val result = linkedMapOf<String, com.shinobi.launcher.core.model.ThemePreferencesSnapshot>()
        lines.drop(1).forEach { line ->
            val fields = splitEscaped(line, '|')
            if (fields.size != 15) return@forEach
            val themeId = unescape(fields[0]).trim()
            if (themeId.isEmpty()) return@forEach
            result[themeId] = com.shinobi.launcher.core.model.ThemePreferencesSnapshot(
                customWallpaperUri = unescape(fields[1]).trim().takeIf { it.isNotEmpty() },
                clockStyle = runCatching {
                    com.shinobi.launcher.core.model.ClockStyle.valueOf(fields[2].trim())
                }.getOrDefault(com.shinobi.launcher.core.model.ClockStyle.EDITORIAL_STACK),
                use24HourClock = fields[3].trim().toBooleanStrictOrNull() ?: false,
                showDateWidget = fields[4].trim().toBooleanStrictOrNull() ?: true,
                showBatteryWidget = fields[5].trim().toBooleanStrictOrNull() ?: true,
                showMusicWidget = fields[6].trim().toBooleanStrictOrNull() ?: true,
                showGreeting = fields[7].trim().toBooleanStrictOrNull() ?: true,
                iconSizeScale = runCatching {
                    com.shinobi.launcher.core.model.IconSizeScale.valueOf(fields[8].trim())
                }.getOrDefault(com.shinobi.launcher.core.model.IconSizeScale.STANDARD),
                dockStyle = runCatching {
                    com.shinobi.launcher.core.model.DockStyle.valueOf(fields[9].trim())
                }.getOrDefault(com.shinobi.launcher.core.model.DockStyle.GLASS_GOLD),
                drawerColumns = (fields[10].trim().toIntOrNull() ?: 4).coerceIn(3, 5),
                drawerAppearance = runCatching {
                    com.shinobi.launcher.core.model.DrawerAppearance.valueOf(fields[11].trim())
                }.getOrDefault(com.shinobi.launcher.core.model.DrawerAppearance.DARK_GLASS),
                showDrawerLabels = fields[12].trim().toBooleanStrictOrNull() ?: true,
                animationIntensity = runCatching {
                    com.shinobi.launcher.core.model.AnimationIntensity.valueOf(fields[13].trim())
                }.getOrDefault(com.shinobi.launcher.core.model.AnimationIntensity.BALANCED),
                performanceMode = runCatching {
                    com.shinobi.launcher.core.model.PerformanceMode.valueOf(fields[14].trim())
                }.getOrDefault(com.shinobi.launcher.core.model.PerformanceMode.STANDARD)
            )
        }
        return result
    }

    private fun escape(value: String): String = buildString(value.length + 4) {
        value.forEach { ch ->
            when (ch) {
                '\\' -> append("\\\\")
                '|' -> append("\\|")
                ';' -> append("\\;")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                else -> append(ch)
            }
        }
    }

    private fun unescape(value: String): String = buildString(value.length) {
        var i = 0
        while (i < value.length) {
            val ch = value[i]
            if (ch == '\\' && i + 1 < value.length) {
                when (val next = value[i + 1]) {
                    '\\' -> append('\\')
                    '|' -> append('|')
                    ';' -> append(';')
                    'n' -> append('\n')
                    'r' -> append('\r')
                    else -> append(next)
                }
                i += 2
            } else {
                append(ch)
                i += 1
            }
        }
    }

    private fun splitEscaped(input: String, delimiter: Char): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var escaped = false
        for (ch in input) {
            when {
                escaped -> {
                    current.append('\\')
                    current.append(ch)
                    escaped = false
                }
                ch == '\\' -> escaped = true
                ch == delimiter -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(ch)
            }
        }
        if (escaped) {
            current.append('\\')
        }
        result.add(current.toString())
        return result
    }
}
