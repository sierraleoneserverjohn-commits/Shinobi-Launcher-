package com.shinobi.launcher.ui.hub

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.theme.ShinobiThemePack
import com.shinobi.launcher.ui.designsystem.ShinobiConfirmDialog
import com.shinobi.launcher.ui.designsystem.ShinobiEmptyState
import com.shinobi.launcher.ui.designsystem.ShinobiThemeCard
import com.shinobi.launcher.ui.designsystem.ShinobiTokens
import com.shinobi.launcher.ui.state.LauncherUiState

/**
 * Screen 4: Saved
 * Personal collection backed by Jetpack DataStore savedThemeIds.
 */
@Composable
fun SavedScreen(
    uiState: LauncherUiState,
    onExploreThemes: () -> Unit,
    onOpenThemeDetail: (ShinobiThemePack) -> Unit,
    onRemoveSaved: (String) -> Unit
) {
    val savedPacks = remember(uiState.availableThemes, uiState.settings.savedThemeIds) {
        uiState.availableThemes.filter { uiState.settings.savedThemeIds.contains(it.themeId) }
    }

    var pendingRemovePack by remember { mutableStateOf<ShinobiThemePack?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShinobiTokens.BgObsidian)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ShinobiTokens.ScreenHorizontalPadding, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "Saved",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = ShinobiTokens.TextPrimary
            )
            Text(
                text = if (savedPacks.isEmpty()) {
                    "Your favourite Shinobi Theme Packs"
                } else {
                    "${savedPacks.size} saved ${if (savedPacks.size == 1) "theme" else "themes"}"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = ShinobiTokens.TextMuted
            )
        }

        if (savedPacks.isEmpty()) {
            ShinobiEmptyState(
                title = "No saved themes yet",
                message = "Bookmark Naruto Sage Mode or future Shinobi editions from Discover or Themes to keep them close.",
                actionLabel = "Explore Themes",
                onActionClick = onExploreThemes
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = ShinobiTokens.ScreenHorizontalPadding,
                    vertical = 8.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(savedPacks, key = { it.themeId }) { pack ->
                    ShinobiThemeCard(
                        pack = pack,
                        isActive = pack.themeId == uiState.activeTheme.themeId,
                        isSaved = true,
                        onOpenDetails = { onOpenThemeDetail(pack) },
                        onToggleSave = { pendingRemovePack = pack }
                    )
                }
            }
        }
    }

    pendingRemovePack?.let { pack ->
        ShinobiConfirmDialog(
            title = "Remove from Saved?",
            message = "Remove ${pack.characterName} — ${pack.transformationName} from your saved collection?",
            confirmLabel = "Remove",
            onConfirm = {
                onRemoveSaved(pack.themeId)
                pendingRemovePack = null
            },
            onDismiss = { pendingRemovePack = null }
        )
    }
}
