package com.kokouliss.vaultanything.feature.family

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kokouliss.vaultanything.core.domain.model.Document
import com.kokouliss.vaultanything.core.ui.R as CoreR
import com.kokouliss.vaultanything.core.ui.component.AppIcon
import com.kokouliss.vaultanything.core.ui.component.AppIcons
import com.kokouliss.vaultanything.core.ui.component.DocumentThumbnail
import com.kokouliss.vaultanything.core.ui.component.categoryLabel
import com.kokouliss.vaultanything.core.ui.component.expiryLabel
import com.kokouliss.vaultanything.core.ui.component.pressScale
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
internal fun Documents(
    state: SpaceDetailUiState.Ready,
    onOpenDocument: (String) -> Unit,
    onShowMember: (String?) -> Unit,
    onShowCategory: (String?) -> Unit,
    onShowFavorites: () -> Unit,
    onSearch: (String) -> Unit,
    onUnlock: (ownerId: String) -> Unit,
) {
    val members = state.visibleMembers
    val names = members.associate { it.id to it.name }
    val me = state.currentUserId
    val lookingAt = state.filter.memberId
    LazyColumn(
        // Bottom room so the last row is not hidden behind the floating button.
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item("search") {
            OutlinedTextField(
                value = state.filter.query,
                onValueChange = onSearch,
                label = { Text(stringResource(R.string.feature_family_search_hint)) },
                leadingIcon = { AppIcon(AppIcons.Search, null) },
                trailingIcon = if (state.filter.query.isEmpty()) {
                    null
                } else {
                    {
                        IconButton(onClick = { onSearch("") }) {
                            AppIcon(AppIcons.Close, stringResource(R.string.feature_family_search_clear))
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (state.expiring.isNotEmpty()) {
            item("expiring") { ExpiringCard(state.expiring, state.today, names, onOpenDocument) }
        }
        // Whose documents: only for an adult, who sees more than their own.
        if (members.size > 1) {
            item("members") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = state.filter.memberId == null,
                            onClick = { onShowMember(null) },
                            label = { Text(stringResource(R.string.feature_family_everyone)) },
                        )
                    }
                    items(members, key = { it.id }) { member ->
                        FilterChip(
                            selected = state.filter.memberId == member.id,
                            onClick = { onShowMember(member.id) },
                            label = { Text(member.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        )
                    }
                }
            }
        }
        item("categories") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = state.filter.category == null && !state.filter.favoritesOnly,
                        onClick = { onShowCategory(null) },
                        label = { Text(stringResource(R.string.feature_family_all)) },
                    )
                }
                item {
                    FilterChip(
                        selected = state.filter.favoritesOnly,
                        onClick = onShowFavorites,
                        leadingIcon = { AppIcon(AppIcons.Star, null, Modifier.size(18.dp)) },
                        label = { Text(stringResource(R.string.feature_family_favorites)) },
                    )
                }
                items(state.space.categories, key = { it }) { category ->
                    FilterChip(
                        selected = state.filter.category == category,
                        onClick = { onShowCategory(category) },
                        label = { Text(categoryLabel(category)) },
                    )
                }
            }
        }
        // Locked documents wait behind a PIN: one's own behind one's own, another member's behind theirs.
        if ((lookingAt == null || lookingAt == me) && state.ownLockedHidden) {
            item("locked") {
                LockedRow(pluralStringResource(R.plurals.feature_family_locked_own, state.lockedOwnCount, state.lockedOwnCount)) { onUnlock(me) }
            }
        } else if (lookingAt != null && lookingAt != me && lookingAt !in state.unlockedOwners) {
            // shortcut: shows for every other member, even one with nothing locked (nobody may count another's
            // locked documents), until a count is kept on the space.
            item("locked") {
                LockedRow(stringResource(R.string.feature_family_locked_of, names[lookingAt].orEmpty())) { onUnlock(lookingAt) }
            }
        }
        if (state.documents.isEmpty()) {
            item("nothing") {
                Text(
                    if (state.filter.query.isBlank()) {
                        stringResource(R.string.feature_family_nothing_here)
                    } else {
                        stringResource(R.string.feature_family_nothing_found, state.filter.query.trim())
                    },
                    Modifier.padding(vertical = 24.dp).fillMaxWidth(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
        items(state.documents, key = { it.id }) { document ->
            DocumentCard(
                document = document,
                ownerName = names[document.ownerId].takeIf { members.size > 1 },
                today = state.today,
                onClick = { onOpenDocument(document.id) },
                modifier = Modifier.animateItem(),
            )
        }
    }
}

@Composable
private fun LockedRow(text: String, onUnlock: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            AppIcon(AppIcons.Lock, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text, Modifier.weight(1f).padding(horizontal = 12.dp), style = MaterialTheme.typography.bodyLarge)
            TextButton(onClick = onUnlock) { Text(stringResource(CoreR.string.core_ui_unlock)) }
        }
    }
}

@Composable
private fun DocumentCard(document: Document, ownerName: String?, today: Long, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val touch = remember { MutableInteractionSource() }
    val favoriteLabel = stringResource(R.string.feature_family_favorite)
    val lockedLabel = stringResource(R.string.feature_family_locked)
    ElevatedCard(
        onClick = onClick,
        modifier = modifier.pressScale(touch).fillMaxWidth().semantics { role = Role.Button },
        interactionSource = touch,
    ) {
        ListItem(
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            leadingContent = { DocumentThumbnail(document) },
            headlineContent = {
                Text(document.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            },
            supportingContent = {
                val parts = listOfNotNull(
                    ownerName,
                    document.details.category.takeIf { it.isNotEmpty() }?.let { categoryLabel(it) },
                    document.details.dateDay?.let { LocalDate.ofEpochDay(it).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)) },
                    document.daysLeft(today)?.let { expiryLabel(it) },
                    if (document.isUploaded) null else stringResource(R.string.feature_family_uploading),
                )
                Text(parts.joinToString(" · "), maxLines = 2, overflow = TextOverflow.Ellipsis)
            },
            trailingContent = if (document.isFavorite || document.isLocked) {
                {
                    Row {
                        if (document.isLocked) AppIcon(AppIcons.Lock, lockedLabel, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (document.isFavorite) AppIcon(AppIcons.Star, favoriteLabel, tint = MaterialTheme.colorScheme.tertiary)
                    }
                }
            } else {
                null
            },
        )
    }
}

/** The documents that run out soon, as a note on top of the list. */
@Composable
private fun ExpiringCard(expiring: List<Document>, today: Long, names: Map<String, String>, onOpenDocument: (String) -> Unit) {
    Card(
        // Yellow, like a sticky note left on the folder.
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(vertical = 8.dp)) {
            Text(
                stringResource(R.string.feature_family_expiring_title),
                Modifier.padding(horizontal = 16.dp, vertical = 4.dp).semantics { heading() },
                style = MaterialTheme.typography.titleMedium,
            )
            expiring.forEach { document ->
                ListItem(
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    headlineContent = { Text(document.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    supportingContent = {
                        val owner = names[document.ownerId]
                        val days = document.daysLeft(today)?.let { expiryLabel(it) }
                        Text(listOfNotNull(owner, days).joinToString(" · "))
                    },
                    modifier = Modifier.clickable(role = Role.Button) { onOpenDocument(document.id) },
                )
            }
        }
    }
}
