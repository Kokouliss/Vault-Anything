package com.kokouliss.vaultanything.feature.family

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.zIndex
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.kokouliss.vaultanything.core.domain.model.DEFAULT_CATEGORIES
import com.kokouliss.vaultanything.core.domain.model.DEFAULT_CATEGORY_FIELDS
import com.kokouliss.vaultanything.core.domain.model.MAX_CATEGORIES
import com.kokouliss.vaultanything.core.domain.model.MAX_CATEGORY_LENGTH
import com.kokouliss.vaultanything.core.domain.model.MAX_FIELDS
import com.kokouliss.vaultanything.core.domain.model.MAX_FIELD_LENGTH
import com.kokouliss.vaultanything.core.domain.model.Space
import com.kokouliss.vaultanything.core.domain.model.folded
import com.kokouliss.vaultanything.core.domain.model.iconKeyOf
import com.kokouliss.vaultanything.core.domain.repository.SpaceRepository
import com.kokouliss.vaultanything.core.ui.component.AppIcon
import com.kokouliss.vaultanything.core.ui.component.AppIcons
import com.kokouliss.vaultanything.core.ui.component.BUILT_IN_FIELDS
import com.kokouliss.vaultanything.core.ui.component.BackButton
import com.kokouliss.vaultanything.core.ui.component.CATEGORY_ICONS
import com.kokouliss.vaultanything.core.ui.component.LoadingCrossfade
import com.kokouliss.vaultanything.core.ui.component.categoryIcon
import com.kokouliss.vaultanything.core.ui.component.categoryIconName
import com.kokouliss.vaultanything.core.ui.component.categoryLabel
import com.kokouliss.vaultanything.core.ui.component.pageWidth
import com.kokouliss.vaultanything.core.ui.theme.VaultAnythingTheme
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import ds.tokens.DsSpace
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.kokouliss.vaultanything.core.ui.R as CoreR

@HiltViewModel(assistedFactory = CategoriesViewModel.Factory::class)
internal class CategoriesViewModel @AssistedInject constructor(
    @Assisted private val key: CategoriesKey,
    private val spaceRepository: SpaceRepository,
) : ViewModel() {
    /** Null while loading, or once the space is gone. */
    val space: StateFlow<Space?> = spaceRepository.observeSpace(key.spaceId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** An adult saves the whole page at once: the list in order, what each asks for, which are off, and which sit under which. */
    fun save(categories: List<String>, fields: Map<String, List<String>>, hidden: List<String>, parents: Map<String, String>, icons: Map<String, String>) {
        viewModelScope.launch {
            spaceRepository.setCategories(key.spaceId, categories)
            spaceRepository.setCategoryFields(key.spaceId, fields)
            spaceRepository.setHiddenCategories(key.spaceId, hidden)
            spaceRepository.setCategoryParents(key.spaceId, parents)
            spaceRepository.setCategoryIcons(key.spaceId, icons)
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(key: CategoriesKey): CategoriesViewModel
    }
}

@Composable
internal fun CategoriesRoute(viewModel: CategoriesViewModel, onBack: () -> Unit) {
    val space by viewModel.space.collectAsStateWithLifecycle()
    LoadingCrossfade(space == null) {
        val loaded = space ?: return@LoadingCrossfade
        // The page starts from the space as it was when it opened; Save writes the whole of it.
        key(loaded.id) {
            CategoriesScreen(
                initial = loaded.categories,
                initialFields = loaded.categoryFields,
                initialHidden = loaded.hiddenCategories,
                initialParents = loaded.categoryParents,
                initialIcons = loaded.categoryIcons,
                onSave = { categories, fields, hidden, parents, icons ->
                    viewModel.save(categories, fields, hidden, parents, icons)
                    onBack()
                },
                onBack = onBack,
            )
        }
    }
}

/**
 * The space's categories as a short list: one row each with its icon, its name and what it holds, a
 * subcategory indented under its parent, and a handle to drag a row among the ones at its level. A tap
 * opens a sheet for that one category: icon, fields, place, shown or hidden, remove. A new one is typed
 * in at the end. Save stores everything at once.
 */
@Composable
internal fun CategoriesScreen(
    initial: List<String>,
    initialFields: Map<String, List<String>>,
    initialHidden: List<String>,
    initialParents: Map<String, String>,
    initialIcons: Map<String, String>,
    onSave: (categories: List<String>, fields: Map<String, List<String>>, hidden: List<String>, parents: Map<String, String>, icons: Map<String, String>) -> Unit,
    onBack: () -> Unit,
) {
    // Kept in the order the page shows: each top-level category, then the ones under it.
    var items by rememberSaveable { mutableStateOf(ordered(initial, initialParents)) }
    var hidden by rememberSaveable { mutableStateOf(initialHidden) }
    var parents by rememberSaveable { mutableStateOf(initialParents) }
    var icons by rememberSaveable { mutableStateOf(initialIcons) }
    // The built-in fields are shown in the phone's language and stored as their keys.
    val labels = BUILT_IN_FIELDS.mapValues { stringResource(it.value) }
    var fields by rememberSaveable { mutableStateOf(initial.associateWith { category -> initialFields[category].orEmpty().map { labels[it] ?: it } }) }
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    var draft by rememberSaveable { mutableStateOf("") }
    val name = draft.trim()
    // shortcut: a duplicate is the same spelling only, so a typed "Health" stands next to the built-in one, until labels are compared.
    val canAdd = name.isNotEmpty() && name !in items && items.size < MAX_CATEGORIES
    val add = {
        if (canAdd) {
            items = items + name
            draft = ""
        }
    }
    val parentOf = { category: String -> parents[category]?.takeIf { it in items } }
    // A category moves among the ones at its level; the list stays in display order, so its children come along.
    val move = { category: String, by: Int ->
        val siblings = items.filter { parentOf(it) == parentOf(category) }
        siblings.getOrNull(siblings.indexOf(category) + by)?.let { neighbour -> items = ordered(items.swapped(category, neighbour), parents) }
    }

    // The row being dragged, how far from its place, and how tall each row is, so a drag past half of
    // a neighbour swaps the two. A top-level category drags with its children, so its block counts them.
    var dragging by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val heights = remember { mutableStateMapOf<String, Int>() }
    val blockHeight = { category: String -> (heights[category] ?: 0) + items.filter { parentOf(it) == category }.sumOf { heights[it] ?: 0 } }
    val drag = { category: String, dy: Float ->
        dragOffset += dy
        val siblings = items.filter { parentOf(it) == parentOf(category) }
        val index = siblings.indexOf(category)
        val next = siblings.getOrNull(index + 1)?.let(blockHeight) ?: 0
        val previous = siblings.getOrNull(index - 1)?.let(blockHeight) ?: 0
        // Swapped past a neighbour, the block's own place moves by its height: the finger stays put.
        if (next > 0 && dragOffset > next / 2f) {
            move(category, 1)
            dragOffset -= next
        } else if (previous > 0 && -dragOffset > previous / 2f) {
            move(category, -1)
            dragOffset += previous
        }
    }
    val lifted = { category: String ->
        val dragged = dragging == category
        Modifier.zIndex(if (dragged) 1f else 0f).graphicsLayer { translationY = if (dragged) dragOffset else 0f }
    }

    val title = stringResource(R.string.feature_family_categories)
    Scaffold(
        modifier = Modifier.semantics { paneTitle = title },
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = { BackButton(onBack) },
                actions = {
                    TextButton(onClick = {
                        val keyOf = labels.entries.associate { (key, label) -> label.folded() to key }
                        val keys = items.associateWith { category -> fields[category].orEmpty().map { keyOf[it.folded()] ?: it } }
                        // A parent is on the list and top level itself; whatever no longer holds is dropped.
                        val kept = parents.filterKeys { it in items }.filterValues { it in items }.filter { (child, parent) -> child != parent }
                        onSave(items, keys.filterValues { it.isNotEmpty() }, hidden.filter { it in items }, kept.filterValues { it !in kept.keys }, icons.filterKeys { it in items })
                    }) { Text(stringResource(CoreR.string.core_ui_save)) }
                },
            )
        },
    ) { padding ->
        @Composable
        fun Entry(category: String, indented: Boolean) {
            CategoryRow(
                label = categoryLabel(category),
                icon = iconKeyOf(category, icons),
                hint = categoryHint(category in hidden, fields[category].orEmpty().size),
                hidden = category in hidden,
                indented = indented,
                onOpen = { editing = category },
                onMove = { move(category, it) },
                onDragStart = {
                    dragging = category
                    dragOffset = 0f
                },
                onDrag = { drag(category, it) },
                onDragEnd = { dragging = null },
                // A top-level row is lifted with its block, below.
                modifier = Modifier.onSizeChanged { heights[category] = it.height }.then(if (indented) lifted(category) else Modifier),
            )
        }

        Column(
            Modifier
                .padding(padding)
                .pageWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DsSpace.space16, vertical = DsSpace.space8),
        ) {
            Text(stringResource(R.string.feature_family_categories_hint), Modifier.padding(bottom = DsSpace.space8), style = MaterialTheme.typography.bodyMedium)
            items.filter { parentOf(it) == null }.forEach { top ->
                key(top) {
                    Column(lifted(top)) {
                        Entry(top, indented = false)
                        items.filter { parentOf(it) == top }.forEach { child ->
                            key(child) { Entry(child, indented = true) }
                        }
                    }
                }
            }
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it.take(MAX_CATEGORY_LENGTH) },
                label = { Text(stringResource(R.string.feature_family_new_category)) },
                singleLine = true,
                enabled = items.size < MAX_CATEGORIES,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { add() }),
                trailingIcon = {
                    IconButton(onClick = add, enabled = canAdd) {
                        AppIcon(AppIcons.Add, stringResource(R.string.feature_family_add_category))
                    }
                },
                supportingText = if (items.size >= MAX_CATEGORIES) {
                    { Text(stringResource(R.string.feature_family_categories_full, MAX_CATEGORIES)) }
                } else {
                    null
                },
                modifier = Modifier.fillMaxWidth().padding(top = DsSpace.space8),
            )
        }
    }

    editing?.takeIf { it in items }?.let { category ->
        ModalBottomSheet(
            onDismissRequest = { editing = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surfaceBright,
        ) {
            CategorySheetContent(
                category = category,
                icon = iconKeyOf(category, icons),
                fields = fields[category].orEmpty(),
                parent = parentOf(category),
                // Only a top-level category without children of its own can go under another, and only under a top-level one.
                candidates = items.filter { it != category && parentOf(it) == null && items.none { child -> parentOf(child) == category } },
                shown = category !in hidden,
                onIcon = { icons = icons + (category to it) },
                onFields = { fields = fields + (category to it) },
                onParent = { parent ->
                    parents = if (parent == null) parents - category else parents + (category to parent)
                    items = ordered(items, parents)
                },
                onShown = { on -> hidden = if (on) hidden - category else hidden + category },
                onRemove = {
                    items = items - category
                    editing = null
                },
                onClose = { editing = null },
            )
        }
    }
}

/** The list in the order the page shows it: each top-level category, then the ones under it; anything unreachable last. */
private fun ordered(items: List<String>, parents: Map<String, String>): List<String> {
    val shown = items.filter { parents[it] !in items }.flatMap { top -> listOf(top) + items.filter { parents[it] == top } }
    return shown + items.filter { it !in shown }
}

private fun List<String>.swapped(a: String, b: String): List<String> = map {
    when (it) {
        a -> b
        b -> a
        else -> it
    }
}

/** What a row says under its name: off, and how many fields, when either holds. */
@Composable
private fun categoryHint(hidden: Boolean, fieldCount: Int): String? = listOfNotNull(
    if (hidden) stringResource(R.string.feature_family_hidden) else null,
    if (fieldCount > 0) pluralStringResource(R.plurals.feature_family_field_count, fieldCount, fieldCount) else null,
).joinToString(" · ").ifEmpty { null }

/** One category on the list: a drag handle, then its icon, name and hint, which open its sheet. */
@Composable
private fun CategoryRow(
    label: String,
    icon: String,
    hint: String?,
    hidden: Boolean,
    indented: Boolean,
    onOpen: () -> Unit,
    onMove: (by: Int) -> Unit,
    onDragStart: () -> Unit,
    onDrag: (dy: Float) -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.fillMaxWidth().padding(start = if (indented) DsSpace.space32 else DsSpace.space0),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val reorder = stringResource(R.string.feature_family_reorder_category, label)
        val up = stringResource(R.string.feature_family_move_category_up)
        val down = stringResource(R.string.feature_family_move_category_down)
        Box(
            Modifier
                .size(DsSpace.sizeControlMd)
                .pointerInput(Unit) {
                    detectDragGestures(onDragStart = { onDragStart() }, onDragEnd = onDragEnd, onDragCancel = onDragEnd) { change, amount ->
                        change.consume()
                        onDrag(amount.y)
                    }
                }
                .semantics {
                    contentDescription = reorder
                    customActions = listOf(
                        CustomAccessibilityAction(up) { onMove(-1); true },
                        CustomAccessibilityAction(down) { onMove(1); true },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            AppIcon(AppIcons.DragHandle, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        val edit = stringResource(R.string.feature_family_edit_category, label)
        // A category switched off is written in the quieter ink, so the list shows it at a glance.
        val tint = if (hidden) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
        Row(
            Modifier
                .weight(1f)
                .heightIn(min = DsSpace.sizeRowMd)
                .clickable(onClickLabel = edit, onClick = onOpen)
                .padding(horizontal = DsSpace.space8),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIcon(categoryIcon(icon), null, tint = tint)
            Column(Modifier.weight(1f).padding(start = DsSpace.space12)) {
                Text(label, color = tint, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (hint != null) Hint(hint)
            }
        }
    }
}

/** The sheet for one category: its icon from the set, its fields one per line, where it sits, whether it shows, and Remove. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CategorySheetContent(
    category: String,
    icon: String,
    fields: List<String>,
    parent: String?,
    candidates: List<String>,
    shown: Boolean,
    onIcon: (String) -> Unit,
    onFields: (List<String>) -> Unit,
    onParent: (String?) -> Unit,
    onShown: (Boolean) -> Unit,
    onRemove: () -> Unit,
    onClose: () -> Unit,
) {
    Column(
        Modifier
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(start = DsSpace.space24, end = DsSpace.space24, bottom = DsSpace.space24),
        verticalArrangement = Arrangement.spacedBy(DsSpace.space12),
    ) {
        Text(categoryLabel(category), style = MaterialTheme.typography.titleLarge)

        SectionTitle(stringResource(R.string.feature_family_icon))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(DsSpace.space4)) {
            CATEGORY_ICONS.keys.forEach { key ->
                FilledIconToggleButton(checked = key == icon, onCheckedChange = { onIcon(key) }) {
                    AppIcon(categoryIcon(key), categoryIconName(key))
                }
            }
        }

        SectionTitle(stringResource(R.string.feature_family_fields_title))
        Hint(stringResource(R.string.feature_family_fields_hint))
        fields.forEach { field ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(field, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                IconButton(onClick = { onFields(fields - field) }) {
                    AppIcon(AppIcons.Close, stringResource(R.string.feature_family_remove_category, field))
                }
            }
        }
        FieldInput(fields, onFields)

        SectionTitle(stringResource(R.string.feature_family_place))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(DsSpace.space8), verticalArrangement = Arrangement.spacedBy(DsSpace.space8)) {
            FilterChip(selected = parent == null, onClick = { onParent(null) }, label = { Text(stringResource(R.string.feature_family_top_level)) })
            candidates.forEach { candidate ->
                FilterChip(
                    selected = parent == candidate,
                    onClick = { onParent(candidate) },
                    label = { Text(stringResource(R.string.feature_family_under, categoryLabel(candidate))) },
                )
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .toggleable(shown, role = Role.Switch, onValueChange = onShown)
                .padding(vertical = DsSpace.space8),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.feature_family_shown_on_page), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            Switch(checked = shown, onCheckedChange = null)
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onRemove, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                Text(stringResource(R.string.feature_family_remove_from_list))
            }
            TextButton(onClick = onClose) { Text(stringResource(CoreR.string.core_ui_close)) }
        }
    }
}

/** A new field for the category: typed, trimmed, cut to size, no repeats, up to MAX_FIELDS. */
@Composable
private fun FieldInput(fields: List<String>, onFields: (List<String>) -> Unit) {
    var draft by rememberSaveable { mutableStateOf("") }
    val name = draft.trim()
    val canAdd = name.isNotEmpty() && fields.none { it.folded() == name.folded() } && fields.size < MAX_FIELDS
    val add = {
        if (canAdd) {
            onFields(fields + name)
            draft = ""
        }
    }
    OutlinedTextField(
        value = draft,
        onValueChange = { draft = it.take(MAX_FIELD_LENGTH) },
        label = { Text(stringResource(R.string.feature_family_add_field)) },
        singleLine = true,
        enabled = fields.size < MAX_FIELDS,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { add() }),
        trailingIcon = {
            IconButton(onClick = add, enabled = canAdd) {
                AppIcon(AppIcons.Add, stringResource(R.string.feature_family_add_category))
            }
        },
        supportingText = if (fields.size >= MAX_FIELDS) {
            { Text(stringResource(R.string.feature_family_fields_full, MAX_FIELDS)) }
        } else {
            null
        },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Preview(locale = "el")
@PreviewLightDark
@Composable
private fun CategoriesScreenPreview() {
    VaultAnythingTheme {
        CategoriesScreen(
            initial = DEFAULT_CATEGORIES,
            initialFields = DEFAULT_CATEGORY_FIELDS,
            initialHidden = listOf("school"),
            initialParents = mapOf("car" to "home"),
            initialIcons = mapOf("home" to "work"),
            onSave = { _, _, _, _, _ -> },
            onBack = {},
        )
    }
}

@Preview(locale = "el")
@PreviewLightDark
@Composable
private fun CategorySheetPreview() {
    VaultAnythingTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceBright) {
            CategorySheetContent(
                category = "health",
                icon = "health",
                fields = listOf("Doctor", "Medication", "Dose"),
                parent = null,
                candidates = listOf("identity", "home", "finance"),
                shown = true,
                onIcon = {},
                onFields = {},
                onParent = {},
                onShown = {},
                onRemove = {},
                onClose = {},
            )
        }
    }
}
