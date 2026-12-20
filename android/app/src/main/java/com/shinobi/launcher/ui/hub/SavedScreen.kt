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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.shinobi.launcher.ui.designsystem.ShinobiPosterCard
import com.shinobi.launcher.ui.designsystem.ShinobiTokens
import com.shinobi.launcher.ui.state.LauncherUiState

/**
 * Screen 4: Saved — Two-column artwork gallery matching Themes.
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
            if (savedPacks.isNotEmpty()) {
                Text(
                    text = "${savedPacks.size} ${if (savedPacks.size == 1) "edition" else "editions"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ShinobiTokens.TextMuted
                )
            }
        }

        if (savedPacks.isEmpty()) {
            ShinobiEmptyState(
                title = "No saved themes",
                message = "Tap the bookmark icon on any anime theme edition to keep it here.",
                actionLabel = "Explore Themes",
                onActionClick = onExploreThemes
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = ShinobiTokens.ScreenHorizontalPadding,
                    end = ShinobiTokens.ScreenHorizontalPadding,
                    top = 6.dp,
                    bottom = 24.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(savedPacks, key = { it.themeId }) { pack ->
                    ShinobiPosterCard(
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
