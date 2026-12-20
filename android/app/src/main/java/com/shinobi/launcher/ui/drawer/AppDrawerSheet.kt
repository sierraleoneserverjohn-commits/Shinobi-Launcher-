package com.shinobi.launcher.ui.drawer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.core.model.AppEntry
import com.shinobi.launcher.core.model.DrawerAppearance
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack

/**
 * Native Android App Drawer powered by real PackageManager discovery.
 * Shows genuine installed applications and their real launcher icons with live search.
 * Long-press any app to pin a shortcut directly to the active home screen page.
 */
@Composable
fun AppDrawerSheet(
    apps: List<AppEntry>,
    totalAppCount: Int,
    isLoading: Boolean,
    searchQuery: String,
    columns: Int,
    appearance: DrawerAppearance,
    showLabels: Boolean,
    iconSize: Dp,
    onSearchChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onClose: () -> Unit,
    targetHomePageTitle: String = "Home",
    onPinToHome: ((AppEntry) -> Unit)? = null
) {
    val pack = LocalShinobiThemePack.current
    val palette = pack.palette
    var selectedForAction by remember { mutableStateOf<AppEntry?>(null) }

    val baseBackdrop = if (appearance.tintWarmth > 0f) {
        androidx.compose.ui.graphics.lerp(palette.backgroundDeep, palette.sageAccent, appearance.tintWarmth)
    } else {
        palette.backgroundDeep
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(baseBackdrop.copy(alpha = appearance.backdropAlpha))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Drawer header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Applications",
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = when {
                            searchQuery.isNotBlank() -> "${apps.size} matching \"$searchQuery\""
                            onPinToHome != null -> "$totalAppCount apps · Hold an app to pin to $targetHomePageTitle"
                            else -> "$totalAppCount installed apps"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = "Close app drawer",
                        tint = palette.textPrimary
                    )
                }
            }

            // Search bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                shape = RoundedCornerShape(16.dp),
                color = palette.surfaceGlassElevated.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, palette.borderHairline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = palette.secondaryAccent,
                        modifier = Modifier.size(18.dp)
                    )

                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = pack.drawerSpec.searchPlaceholder,
                                style = MaterialTheme.typography.bodyLarge,
                                color = palette.textMuted
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = palette.textPrimary
                            ),
                            cursorBrush = SolidColor(palette.secondaryAccent),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Clear search",
                            tint = palette.textSecondary,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable(onClick = onClearSearch)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Installed application grid
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = palette.secondaryAccent)
                    }
                }

                apps.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (searchQuery.isBlank()) {
                                    "No launchable apps discovered"
                                } else {
                                    "No matching applications"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                text = if (searchQuery.isBlank()) {
                                    "Ensure the MAIN + LAUNCHER <queries> declaration is present in your Android manifest."
                                } else {
                                    "Try a different search keyword."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns.coerceIn(3, 5)),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 14.dp,
                            end = 14.dp,
                            top = 6.dp,
                            bottom = 28.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(apps, key = { it.uniqueKey }) { app ->
                            DrawerAppItem(
                                entry = app,
                                iconSize = iconSize,
                                showLabel = showLabels,
                                onClick = { onLaunchApp(app) },
                                onLongClick = if (onPinToHome != null) {
                                    { selectedForAction = app }
                                } else {
                                    null
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    val pendingApp = selectedForAction
    if (pendingApp != null && onPinToHome != null) {
        AlertDialog(
            onDismissRequest = { selectedForAction = null },
            containerColor = palette.surfaceGlassElevated,
            titleContentColor = palette.textPrimary,
            textContentColor = palette.textSecondary,
            title = { Text(pendingApp.label) },
            text = {
                Text("Add a shortcut for ${pendingApp.label} to \"$targetHomePageTitle\" or open it now.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onPinToHome(pendingApp)
                        selectedForAction = null
                    }
                ) {
                    Text("Pin to Home", color = palette.secondaryAccent)
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            selectedForAction = null
                            onLaunchApp(pendingApp)
                        }
                    ) {
                        Text("Open", color = palette.textPrimary)
                    }
                    TextButton(onClick = { selectedForAction = null }) {
                        Text("Cancel", color = palette.textMuted)
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerAppItem(
    entry: AppEntry,
    iconSize: Dp,
    showLabel: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?
) {
    val palette = LocalShinobiThemePack.current.palette

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (entry.icon != null) {
            Image(
                bitmap = entry.icon,
                contentDescription = entry.label,
                modifier = Modifier
                    .size(iconSize)
                    .clip(RoundedCornerShape(13.dp))
            )
        } else {
            Surface(
                modifier = Modifier.size(iconSize),
                shape = RoundedCornerShape(13.dp),
                color = palette.surfaceGlassElevated,
                border = BorderStroke(1.dp, palette.borderHairline)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = entry.label.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.secondaryAccent
                    )
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = entry.label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
