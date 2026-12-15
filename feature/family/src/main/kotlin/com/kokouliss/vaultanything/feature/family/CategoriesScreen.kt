package com.kokouliss.vaultanything.feature.family

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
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
import com.kokouliss.vaultanything.core.domain.repository.SpaceRepository
import com.kokouliss.vaultanything.core.ui.component.AppIcon
import com.kokouliss.vaultanything.core.ui.component.AppIcons
import com.kokouliss.vaultanything.core.ui.component.CATEGORY_ICONS
import com.kokouliss.vaultanything.core.ui.component.categoryIcon
import com.kokouliss.vaultanything.core.ui.component.categoryIconName
import com.kokouliss.vaultanything.core.domain.model.iconKeyOf
import com.kokouliss.vaultanything.core.ui.component.BUILT_IN_FIELDS
import com.kokouliss.vaultanything.core.ui.component.BackButton
import com.kokouliss.vaultanything.core.ui.component.LoadingCrossfade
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
 * The space's categories, one block each: a handle to drag it into place, a switch to turn it off, a
 * cross to take it off the list, under it what its documents ask for as one line of names, and which
 * category it sits under, one level deep. A new one is typed in at the end. Save stores everything at once.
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
    var items by rememberSaveable { mutableStateOf(initial) }
    var hidden by rememberSaveable { mutableStateOf(initialHidden) }
    var parents by rememberSaveable { mutableStateOf(initialParents) }
    var icons by rememberSaveable { mutableStateOf(initialIcons) }
    // The built-in fields are typed and shown in the phone's language, and stored as their keys.
    val labels = BUILT_IN_FIELDS.mapValues { stringResource(it.value) }
    var fieldLines by rememberSaveable { mutableStateOf(initial.associateWith { category -> initialFields[category].orEmpty().joinToString(", ") { labels[it] ?: it } }) }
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
    val move = { category: String, by: Int ->
        val from = items.indexOf(category)
        val to = from + by
        if (from >= 0 && to in items.indices) items = items.toMutableList().apply { add(to, removeAt(from)) }
    }

    // The block being dragged, how far from its place, and how tall each block is, so a drag past
    // half of a neighbour swaps the two.
    var dragging by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val heights = remember { mutableStateMapOf<String, Int>() }

    val title = stringResource(R.string.feature_family_categories)
    val up = stringResource(R.string.feature_family_move_category_up)
    val down = stringResource(R.string.feature_family_move_category_down)
    Scaffold(
        modifier = Modifier.semantics { paneTitle = title },
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = { BackButton(onBack) },
                actions = {
                    TextButton(onClick = {
                        val keyOf = labels.entries.associate { (key, label) -> label.folded() to key }
                        val fields = items.associateWith { category -> parseFields(fieldLines[category].orEmpty()).map { keyOf[it.folded()] ?: it } }
                        // A parent is on the list and top level itself; whatever no longer holds is dropped.
                        val kept = parents.filterKeys { it in items }.filterValues { it in items }.filter { (child, parent) -> child != parent }
                        onSave(items, fields.filterValues { it.isNotEmpty() }, hidden.filter { it in items }, kept.filterValues { it !in kept.keys }, icons.filterKeys { it in items })
                    }) { Text(stringResource(CoreR.string.core_ui_save)) }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .pageWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DsSpace.space16, vertical = DsSpace.space8),
        ) {
            Text(stringResource(R.string.feature_family_categories_hint), Modifier.padding(bottom = DsSpace.space8), style = MaterialTheme.typography.bodyMedium)
            items.forEach { category ->
                key(category) {
                    val label = categoryLabel(category)
                    val isDragged = dragging == category
                    Column(
                        Modifier
                            .onSizeChanged { heights[category] = it.height }
                            .zIndex(if (isDragged) 1f else 0f)
                            .graphicsLayer { translationY = if (isDragged) dragOffset else 0f },
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val reorder = stringResource(R.string.feature_family_reorder_category, label)
                            Box(
                                Modifier
                                    .size(DsSpace.sizeControlMd)
                                    .pointerInput(category) {
                                        detectDragGestures(
                                            onDragStart = {
                                                dragging = category
                                                dragOffset = 0f
                                            },
                                            onDragEnd = { dragging = null },
                                            onDragCancel = { dragging = null },
                                        ) { change, amount ->
                                            change.consume()
                                            dragOffset += amount.y
                                            val index = items.indexOf(category)
                                            val next = items.getOrNull(index + 1)?.let { heights[it] } ?: 0
                                            val previous = items.getOrNull(index - 1)?.let { heights[it] } ?: 0
                                            // Swapped past a neighbour, the block's own place moves by its height: the finger stays put.
                                            if (next > 0 && dragOffset > next / 2f) {
                                                move(category, 1)
                                                dragOffset -= next
                                            } else if (previous > 0 && -dragOffset > previous / 2f) {
                                                move(category, -1)
                                                dragOffset += previous
                                            }
                                        }
                                    }
                                    .semantics {
                                        contentDescription = reorder
                                        customActions = listOf(
                                            CustomAccessibilityAction(up) { move(category, -1); true },
                                            CustomAccessibilityAction(down) { move(category, 1); true },
                                        )
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                AppIcon(AppIcons.DragHandle, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(label, Modifier.weight(1f).padding(horizontal = DsSpace.space8), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            val shown = stringResource(R.string.feature_family_show_category, label)
                            Switch(
                                checked = category !in hidden,
                                onCheckedChange = { on -> hidden = if (on) hidden - category else hidden + category },
                                modifier = Modifier.semantics { contentDescription = shown },
                            )
                            IconButton(onClick = { items = items - category }) {
                                AppIcon(AppIcons.Close, stringResource(R.string.feature_family_remove_category, label))
                            }
                        }
                        OutlinedTextField(
                            value = fieldLines[category].orEmpty(),
                            onValueChange = { fieldLines = fieldLines + (category to it) },
                            label = { Text(stringResource(R.string.feature_family_fields, label)) },
                            placeholder = { Text(stringResource(R.string.feature_family_fields_example)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        // Only a top-level category without children of its own can go under another, and only under a top-level one.
                        val candidates = items.filter { it != category && parents[it] == null && parents.values.none { parent -> parent == category } }
                        Row(Modifier.padding(bottom = DsSpace.space8), horizontalArrangement = Arrangement.spacedBy(DsSpace.space8)) {
                            IconChip(icon = iconKeyOf(category, icons), onPick = { icons = icons + (category to it) })
                            ParentChip(
                                parent = parents[category],
                                candidates = candidates,
                                onPick = { parent -> parents = if (parent == null) parents - category else parents + (category to parent) },
                            )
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
}

/** The category's icon: a chip that shows it, with a menu of the set to pick from. */
@Composable
private fun IconChip(icon: String, onPick: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        AssistChip(
            onClick = { expanded = true },
            label = { Text(stringResource(R.string.feature_family_icon)) },
            leadingIcon = { AppIcon(categoryIcon(icon), categoryIconName(icon), Modifier.size(DsSpace.sizeIconSm)) },
            trailingIcon = { AppIcon(AppIcons.ArrowDropDown, null, Modifier.size(DsSpace.sizeIconSm)) },
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            CATEGORY_ICONS.keys.forEach { key ->
                DropdownMenuItem(
                    text = { Text(categoryIconName(key)) },
                    leadingIcon = { AppIcon(categoryIcon(key), null, Modifier.size(DsSpace.sizeIconSm)) },
                    onClick = {
                        expanded = false
                        onPick(key)
                    },
                )
            }
        }
    }
}

/** Which category this one sits under: a chip that says so, with a menu of the ones it could go under. */
@Composable
private fun ParentChip(parent: String?, candidates: List<String>, onPick: (String?) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        AssistChip(
            onClick = { expanded = true },
            enabled = parent != null || candidates.isNotEmpty(),
            label = { Text(if (parent == null) stringResource(R.string.feature_family_top_level) else stringResource(R.string.feature_family_under, categoryLabel(parent))) },
            trailingIcon = { AppIcon(AppIcons.ArrowDropDown, null, Modifier.size(DsSpace.sizeIconSm)) },
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.feature_family_top_level)) },
                onClick = {
                    expanded = false
                    onPick(null)
                },
            )
            candidates.forEach { candidate ->
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.feature_family_under, categoryLabel(candidate))) },
                    onClick = {
                        expanded = false
                        onPick(candidate)
                    },
                )
            }
        }
    }
}

/** The fields typed as one line, separated by commas: trimmed, cut to size, no empty ones and no repeats. */
private fun parseFields(line: String): List<String> =
    line.split(',').map { it.trim().take(MAX_FIELD_LENGTH) }.filter { it.isNotEmpty() }.distinctBy { it.folded() }.take(MAX_FIELDS)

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
