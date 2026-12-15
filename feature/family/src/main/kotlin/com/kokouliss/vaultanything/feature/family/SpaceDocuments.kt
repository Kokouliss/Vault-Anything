package com.kokouliss.vaultanything.feature.family

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kokouliss.vaultanything.core.domain.model.Document
import com.kokouliss.vaultanything.core.domain.model.DocumentSort
import com.kokouliss.vaultanything.core.domain.model.DocumentType
import com.kokouliss.vaultanything.core.ui.R as CoreR
import com.kokouliss.vaultanything.core.ui.component.AppIcon
import com.kokouliss.vaultanything.core.ui.component.AppIcons
import com.kokouliss.vaultanything.core.ui.component.DividerTab
import com.kokouliss.vaultanything.core.ui.component.DocumentThumbnail
import com.kokouliss.vaultanything.core.ui.component.PersonStamp
import com.kokouliss.vaultanything.core.ui.component.SheetCard
import com.kokouliss.vaultanything.core.ui.component.categoryIcon
import com.kokouliss.vaultanything.core.ui.component.categoryLabel
import com.kokouliss.vaultanything.core.ui.component.fieldLabel
import com.kokouliss.vaultanything.core.ui.component.expiryLabel
import com.kokouliss.vaultanything.core.ui.component.rings
import com.kokouliss.vaultanything.core.ui.component.markName
import com.kokouliss.vaultanything.core.ui.settings.ListStyle
import com.kokouliss.vaultanything.core.ui.settings.SheetSettings
import com.kokouliss.vaultanything.core.ui.theme.markColor
import com.kokouliss.vaultanything.core.ui.theme.memberAccent
import com.kokouliss.vaultanything.core.ui.theme.pressboardColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import ds.tokens.DsSpace

/**
 * The open dossier: the search on the inside of its cover, a divider per person, and the ringed page
 * with the documents on it, as sheets or, with [timeline], in one line by date.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun Documents(
    state: SpaceDetailUiState.Ready,
    onOpenDocument: (String) -> Unit,
    onShowMember: (String?) -> Unit,
    onShowCategory: (String?) -> Unit,
    onShowFavorites: () -> Unit,
    onSearch: (String) -> Unit,
    onUnlock: (ownerId: String) -> Unit,
    timeline: Boolean = false,
    onGroupBy: (String?) -> Unit = {},
    onGroupDescending: (Boolean) -> Unit = {},
    onSort: (DocumentSort) -> Unit = {},
    onShowType: (DocumentType?) -> Unit = {},
    /** The sheets picked out by holding one down; a tap then picks or unpicks instead of opening. */
    selected: Set<String> = emptySet(),
    onToggleSelect: (String) -> Unit = {},
    /** How the sheets read and lie, as this phone chose. */
    settings: SheetSettings = SheetSettings(),
) {
    val members = state.visibleMembers
    val names = members.associate { it.id to it.name }
    // Each person's colour is the one they picked for themselves: the one of their stamp and their divider.
    val colors = members.associate { it.id to it.color }
    val ownerColor: @Composable (Document) -> Color? = { document ->
        if (members.size > 1 && document.ownerId in colors) memberAccent(colors[document.ownerId]).primary else null
    }
    val board = pressboardColors()
    val locale = LocalConfiguration.current.locales[0]
    Column(
        Modifier
            .fillMaxSize()
            .padding(start = DsSpace.space12, end = DsSpace.space12, top = DsSpace.space8)
            .clip(RoundedCornerShape(DsSpace.radiusContainer, DsSpace.radiusContainer, DsSpace.radius0, DsSpace.radius0))
            .background(board.cover),
    ) {
        Column(Modifier.padding(DsSpace.space16)) { SearchStrip(state.filter.query, onSearch) }
        if (members.size > 1) Dividers(state, onShowMember)
        LazyColumn(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(start = DsSpace.space8, end = DsSpace.space4)
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .rings(MaterialTheme.colorScheme.outline, board.cover),
            // Room for the rings on the left, and at the bottom so the last sheet is not hidden behind the floating button.
            contentPadding = PaddingValues(start = DsSpace.space40, end = DsSpace.space12, top = DsSpace.space12, bottom = DsSpace.space96),
            verticalArrangement = Arrangement.spacedBy(DsSpace.space8),
        ) {
            if (!timeline) {
                item("categories") {
                    Column(verticalArrangement = Arrangement.spacedBy(DsSpace.space8)) {
                        Categories(state, onShowCategory, onShowFavorites)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(DsSpace.space8), verticalArrangement = Arrangement.spacedBy(DsSpace.space8)) {
                            SortBy(state.filter.sort, onSort)
                            if (state.types.size > 1) TypeChip(state.filter.type, state.types, onShowType)
                            if (state.groupFields.isNotEmpty()) GroupBy(state, onGroupBy, onGroupDescending)
                        }
                    }
                }
                if (state.expiring.isNotEmpty()) {
                    item("expiring") { ExpiringCard(state.expiring, state.today, names, onOpenDocument) }
                }
            }
            lockedRow(state, names, onUnlock)
            val shown = if (timeline) state.timelineDocuments else state.documents
            if (shown.isEmpty()) {
                item("nothing") {
                    Text(
                        if (state.filter.query.isBlank()) {
                            stringResource(R.string.feature_family_nothing_here)
                        } else {
                            stringResource(R.string.feature_family_nothing_found, state.filter.query.trim())
                        },
                        Modifier.padding(vertical = DsSpace.space24).fillMaxWidth(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            val sheet: @Composable (Document, Modifier) -> Unit = { document, modifier ->
                DocumentSheet(
                    document = document,
                    ownerName = names[document.ownerId].takeIf { members.size > 1 },
                    owner = ownerColor(document),
                    today = state.today,
                    onClick = { if (selected.isEmpty()) onOpenDocument(document.id) else onToggleSelect(document.id) },
                    modifier = modifier,
                    settings = settings,
                    isSelected = document.id in selected,
                    onLongClick = { onToggleSelect(document.id) },
                )
            }
            val sheets: LazyListScope.(List<Document>) -> Unit = { documents ->
                if (settings.style == ListStyle.GRID) {
                    // As many to a row as the page's menu says; a short last row keeps its sheets' width.
                    items(documents.chunked(settings.columns), key = { it.first().id }) { row ->
                        Row(Modifier.animateItem(), horizontalArrangement = Arrangement.spacedBy(DsSpace.space8)) {
                            row.forEach { document -> sheet(document, Modifier.weight(1f)) }
                            repeat(settings.columns - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                } else {
                    items(documents, key = { it.id }) { document -> sheet(document, Modifier.animateItem()) }
                }
            }
            val groups = if (timeline) null else state.groups
            when {
                timeline -> timeline(shown, state.today, names.takeIf { members.size > 1 }.orEmpty(), locale, ownerColor, onOpenDocument)
                groups != null -> groups.forEach { group ->
                    item("group:${group.value}") {
                        GroupHeader(group.value ?: stringResource(R.string.feature_family_group_without, fieldLabel(state.filter.groupBy.orEmpty())))
                    }
                    sheets(group.documents)
                }
                else -> sheets(shown)
            }
        }
    }
}

/** A field of the chosen category to group its documents by, and which way the groups go. */
@Composable
private fun GroupBy(state: SpaceDetailUiState.Ready, onGroupBy: (String?) -> Unit, onGroupDescending: (Boolean) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val field = state.filter.groupBy
    Box {
        AssistChip(
            onClick = { expanded = true },
            label = { Text(if (field == null) stringResource(R.string.feature_family_group_by) else stringResource(R.string.feature_family_group_by_field, fieldLabel(field))) },
            trailingIcon = { AppIcon(AppIcons.ArrowDropDown, null, Modifier.size(DsSpace.sizeIconSm)) },
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.feature_family_group_none)) },
                onClick = {
                    expanded = false
                    onGroupBy(null)
                },
            )
            state.groupFields.forEach { candidate ->
                DropdownMenuItem(
                    text = { Text(fieldLabel(candidate)) },
                    onClick = {
                        expanded = false
                        onGroupBy(candidate)
                    },
                )
            }
        }
    }
    if (field != null) {
        Choice(stringResource(R.string.feature_family_descending), state.filter.groupDescending) { onGroupDescending(!state.filter.groupDescending) }
    }
}

/** One kind of document or every kind: a chip that says which, with a menu of the kinds this member has. */
@Composable
private fun TypeChip(type: DocumentType?, types: List<DocumentType>, onShowType: (DocumentType?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        AssistChip(
            onClick = { expanded = true },
            label = { Text(stringResource(type?.label ?: R.string.feature_family_type)) },
            trailingIcon = { AppIcon(AppIcons.ArrowDropDown, null, Modifier.size(DsSpace.sizeIconSm)) },
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.feature_family_type_all)) },
                onClick = {
                    expanded = false
                    onShowType(null)
                },
            )
            types.forEach { candidate ->
                DropdownMenuItem(
                    text = { Text(stringResource(candidate.label)) },
                    onClick = {
                        expanded = false
                        onShowType(candidate)
                    },
                )
            }
        }
    }
}

private val DocumentType.label: Int
    get() = when (this) {
        DocumentType.PDF -> R.string.feature_family_type_pdf
        DocumentType.PICTURE -> R.string.feature_family_type_picture
        DocumentType.OFFICE -> R.string.feature_family_type_office
        DocumentType.TEXT -> R.string.feature_family_type_text
        DocumentType.OTHER -> R.string.feature_family_type_other
        DocumentType.LINK -> R.string.feature_family_type_link
        DocumentType.NOTE -> R.string.feature_family_type_note
    }

/** The order of the list: a chip that says it when it is not the usual one, with a menu of the four. */
@Composable
private fun SortBy(sort: DocumentSort, onSort: (DocumentSort) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        AssistChip(
            onClick = { expanded = true },
            label = { Text(if (sort == DocumentSort.NEWEST) stringResource(R.string.feature_family_sort) else stringResource(sort.label)) },
            trailingIcon = { AppIcon(AppIcons.ArrowDropDown, null, Modifier.size(DsSpace.sizeIconSm)) },
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DocumentSort.entries.forEach { candidate ->
                DropdownMenuItem(
                    text = { Text(stringResource(candidate.label)) },
                    onClick = {
                        expanded = false
                        onSort(candidate)
                    },
                )
            }
        }
    }
}

private val DocumentSort.label: Int
    get() = when (this) {
        DocumentSort.NEWEST -> R.string.feature_family_sort_newest
        DocumentSort.OLDEST -> R.string.feature_family_sort_oldest
        DocumentSort.NAME -> R.string.feature_family_sort_name
        DocumentSort.NAME_DESC -> R.string.feature_family_sort_name_desc
    }

/** A heading over a run of documents, on the page's colour so it can stay at the top while they scroll under it. */
@Composable
internal fun GroupHeader(text: String) {
    Text(
        text,
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(vertical = DsSpace.space8)
            .semantics { heading() },
        style = MaterialTheme.typography.titleMedium,
    )
}

/** Whose pages: everyone's, then a divider per person in their colour. Only for an adult, who sees more than their own. */
@Composable
private fun Dividers(state: SpaceDetailUiState.Ready, onShowMember: (String?) -> Unit) {
    val colors = MaterialTheme.colorScheme
    LazyRow(
        Modifier.fillMaxWidth().selectableGroup(),
        contentPadding = PaddingValues(start = DsSpace.space40, end = DsSpace.space8),
        horizontalArrangement = Arrangement.spacedBy(DsSpace.space4),
        verticalAlignment = Alignment.Bottom,
    ) {
        item {
            DividerTab(stringResource(R.string.feature_family_everyone), colors.inverseSurface, colors.inverseOnSurface, state.filter.memberId == null, { onShowMember(null) })
        }
        items(state.visibleMembers, key = { it.id }) { member ->
            val accent = memberAccent(member.color)
            DividerTab(member.name, accent.primary, accent.onPrimary, state.filter.memberId == member.id, { onShowMember(member.id) }) {
                PersonStamp(member.name, member.color, "")
            }
        }
    }
}

/** Locked documents wait behind a PIN: one's own behind one's own, another member's behind theirs. */
private fun LazyListScope.lockedRow(state: SpaceDetailUiState.Ready, names: Map<String, String>, onUnlock: (ownerId: String) -> Unit) {
    val me = state.currentUserId
    val lookingAt = state.filter.memberId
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
}

/** The search field, a white strip on the inside of the cover. */
@Composable
private fun SearchStrip(query: String, onSearch: (String) -> Unit) {
    val white = MaterialTheme.colorScheme.surfaceContainerLowest
    OutlinedTextField(
        value = query,
        onValueChange = onSearch,
        label = { Text(stringResource(R.string.feature_family_search_hint)) },
        leadingIcon = { AppIcon(AppIcons.Search, null) },
        trailingIcon = if (query.isEmpty()) {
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
        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = white, unfocusedContainerColor = white),
        modifier = Modifier.fillMaxWidth(),
    )
}

/**
 * What kind of document: everything, the favourites, then the categories in use, as chips at the top
 * of the page. A chosen category with children gets a second row: all of it, then each child.
 */
@Composable
private fun Categories(state: SpaceDetailUiState.Ready, onShowCategory: (String?) -> Unit, onShowFavorites: () -> Unit) {
    LazyRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(DsSpace.space8)) {
        item { Choice(stringResource(R.string.feature_family_all), state.filter.category == null && !state.filter.favoritesOnly) { onShowCategory(null) } }
        item {
            Choice(stringResource(R.string.feature_family_favorites), state.filter.favoritesOnly, leading = {
                AppIcon(AppIcons.Star, null, Modifier.size(DsSpace.sizeIconSm), MaterialTheme.colorScheme.primary)
            }, onClick = onShowFavorites)
        }
        items(state.chipCategories, key = { it }) { category ->
            Choice(categoryLabel(category), state.chosenParent == category, leading = { CategoryIcon(state.space.iconOf(category)) }) {
                onShowCategory(if (state.chosenParent == category) null else category)
            }
        }
    }
    val parent = state.chosenParent
    if (parent != null && state.childChips.isNotEmpty()) {
        LazyRow(Modifier.fillMaxWidth().padding(top = DsSpace.space8), horizontalArrangement = Arrangement.spacedBy(DsSpace.space8)) {
            item { Choice(stringResource(R.string.feature_family_all_of, categoryLabel(parent)), state.filter.category == parent) { onShowCategory(parent) } }
            items(state.childChips, key = { it }) { child ->
                Choice(categoryLabel(child), state.filter.category == child, leading = { CategoryIcon(state.space.iconOf(child)) }) { onShowCategory(child) }
            }
        }
    }
}

/** A chip to choose with. The chosen one is in ink, so it is not told by a tint alone. */
@Composable
private fun CategoryIcon(key: String) = AppIcon(categoryIcon(key), null, Modifier.size(DsSpace.sizeIconSm))

@Composable
private fun Choice(label: String, selected: Boolean, leading: (@Composable () -> Unit)? = null, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = leading,
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = colors.inverseSurface, selectedLabelColor = colors.inverseOnSurface),
        border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selected, borderColor = colors.outline),
    )
}

@Composable
private fun LockedRow(text: String, onUnlock: () -> Unit) {
    SheetCard(Modifier.fillMaxWidth(), strapped = true) {
        Row(Modifier.padding(start = DsSpace.space16, end = DsSpace.space8, top = DsSpace.space4, bottom = DsSpace.space4), verticalAlignment = Alignment.CenterVertically) {
            AppIcon(AppIcons.Lock, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text, Modifier.weight(1f).padding(horizontal = DsSpace.space12), style = MaterialTheme.typography.bodyLarge)
            TextButton(onClick = onUnlock) { Text(stringResource(CoreR.string.core_ui_unlock)) }
        }
    }
}

/** A document as a sheet in the dossier: its owner's colour down the edge, a band over the corner while it is locked. */
@Composable
private fun DocumentSheet(
    document: Document,
    ownerName: String?,
    owner: Color?,
    today: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    settings: SheetSettings = SheetSettings(),
    isSelected: Boolean = false,
    onLongClick: (() -> Unit)? = null,
) {
    val favoriteLabel = stringResource(R.string.feature_family_favorite)
    val lockedLabel = stringResource(R.string.feature_family_locked)
    // A picked sheet wears a tick where its thumbnail was.
    val tick: @Composable (Modifier) -> Unit = { size ->
        Box(size.clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
            AppIcon(AppIcons.Check, stringResource(R.string.feature_family_selected), tint = MaterialTheme.colorScheme.onPrimary)
        }
    }
    val marks: @Composable () -> Unit = {
        Row {
            if (document.isLocked) AppIcon(AppIcons.Lock, lockedLabel, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            if (document.isFavorite) AppIcon(AppIcons.Star, favoriteLabel, tint = MaterialTheme.colorScheme.primary)
            document.details.mark?.let { AppIcon(AppIcons.Flag, markName(it), tint = markColor(it)) }
        }
    }
    val hasMarks = document.isFavorite || document.isLocked || document.details.mark != null
    SheetCard(modifier.fillMaxWidth().semantics { selected = isSelected }, owner = owner, strapped = document.isLocked, onClick = onClick, onLongClick = onLongClick) {
        when (settings.style) {
            // The thumbnail on top, the title under it, the marks under that: a half-width column is too
            // narrow to share a line, and a third or a quarter has no room for the marks at all.
            ListStyle.GRID -> Column(Modifier.padding(DsSpace.space8), verticalArrangement = Arrangement.spacedBy(DsSpace.space8)) {
                val top = Modifier.fillMaxWidth().aspectRatio(4f / 3f)
                if (isSelected) tick(top) else DocumentThumbnail(document, top)
                // A narrower column gets the smaller title, so that a word like Passport still fits on a line.
                val title = if (settings.columns == 2) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleSmall
                Text(document.title, style = title, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (hasMarks && settings.columns == 2) marks()
            }
            // One line: the title, and the marks.
            ListStyle.COMPACT -> ListItem(
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                leadingContent = if (isSelected) ({ tick(Modifier.size(DsSpace.sizeIconMd)) }) else null,
                headlineContent = { Text(document.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                trailingContent = if (hasMarks) marks else null,
            )
            ListStyle.SHEETS -> ListItem(
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            leadingContent = { if (isSelected) tick(Modifier.size(DsSpace.sizeRowLg)) else DocumentThumbnail(document) },
            headlineContent = {
                Text(document.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            },
            supportingContent = {
                val parts = listOfNotNull(
                    ownerName,
                    document.details.allCategories.takeIf { it.isNotEmpty() }?.map { categoryLabel(it) }?.joinToString(", "),
                    // Early in the line: two lines is all it gets, and the end is cut.
                    document.pageCount?.takeIf { it > 1 }?.let { pluralStringResource(R.plurals.feature_family_pages, it, it) },
                    document.details.tasks.takeIf { it.isNotEmpty() }?.let { stringResource(R.string.feature_family_tasks_done, it.count { task -> task.isDone }, it.size) },
                    document.details.dateDay?.takeIf { settings.showDates }?.let { LocalDate.ofEpochDay(it).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)) },
                    document.daysLeft(today)?.let { expiryLabel(it) },
                    if (document.isUploaded) null else stringResource(R.string.feature_family_uploading),
                )
                // What the category asked for, on a line of its own: a number, a doctor, an amount.
                val fields = document.details.fields.map { (field, value) -> "${fieldLabel(field)} $value" }
                Column {
                    Text(parts.joinToString(" · "), maxLines = if (settings.short) 1 else 2, overflow = TextOverflow.Ellipsis)
                    if (fields.isNotEmpty() && !settings.short) Text(fields.joinToString(" · "), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            },
            trailingContent = if (hasMarks) marks else null,
            )
        }
    }
}

/** The documents that run out soon, as a note in the app's tint at the top of the page. */
@Composable
private fun ExpiringCard(expiring: List<Document>, today: Long, names: Map<String, String>, onOpenDocument: (String) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(vertical = DsSpace.space8)) {
            Text(
                stringResource(R.string.feature_family_expiring_title),
                Modifier.padding(horizontal = DsSpace.space16, vertical = DsSpace.space4).semantics { heading() },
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
