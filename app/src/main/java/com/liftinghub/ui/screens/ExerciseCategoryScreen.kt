package com.liftinghub.ui.screens

import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor as CursorSolid
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.liftinghub.R
import com.liftinghub.data.Exercise
import com.liftinghub.data.Exercises
import com.liftinghub.ui.haptics.AppHaptic
import com.liftinghub.ui.haptics.LocalAppHaptics
import com.liftinghub.ui.navigation.CategoryCoverRole
import com.liftinghub.ui.navigation.LocalAnimatedVisibilityScope
import com.liftinghub.ui.navigation.categoryCover
import com.liftinghub.ui.theme.AppCorners
import com.liftinghub.ui.theme.AppMotion
import com.liftinghub.ui.theme.AppShapes
import com.liftinghub.ui.theme.AppText
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.Metrics
import com.liftinghub.ui.theme.Spacing

/**
 * DESIGN §11's card variant: the category detail the library's category tiles open. One scrolling
 * [LazyColumn] on the page surface, nothing pinned: the 64dp back-only top row, the flat 1:1 art
 * placeholder, the `surfaceContainerHigh` info card with the name, count and placeholder sentence,
 * the library's sort and search controls, and every exercise of the category as a dead
 * transparent list row with a dead three-dot. The sort direction, search-open flag and query are
 * plain local state: they start at default on each open and are not persisted.
 */
@Composable
fun ExerciseCategoryScreen(
    category: String,
    exercises: List<Exercise>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var ascending by remember { mutableStateOf(true) }
    var searchOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    ExerciseCategoryContent(
        category = category,
        exercises = exercises,
        state = CategoryState(ascending, searchOpen, query),
        onStateChange = { next ->
            ascending = next.ascending
            searchOpen = next.searchOpen
            query = next.query
        },
        onBack = onBack,
        modifier = modifier,
    )
}

/** The detail's transient state: the sort direction, the search-open flag and the query. */
private data class CategoryState(
    val ascending: Boolean = true,
    val searchOpen: Boolean = false,
    val query: String = "",
)

/**
 * The screen's one scrolling list, with every accepted change reported through [onStateChange]
 * and every accepted tap ticking once. Previews seed [state] directly.
 */
@Composable
private fun ExerciseCategoryContent(
    category: String,
    exercises: List<Exercise>,
    state: CategoryState,
    onStateChange: (CategoryState) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalAppHaptics.current
    val categoryExercises = remember(exercises, category) {
        Exercises.inCategory(exercises, category)
    }
    val rows = remember(categoryExercises, state.query, state.ascending) {
        categoryExercises.filteredByName(state.query).orderedByName(state.ascending)
    }
    // The push composes the detail for the first time while the page transition is starting.
    // Its first frame has no transition running yet, so the visible rows (the bulk of the
    // first measure and draw) wait for it while the header and the cover are in place. At
    // rest, and outside the shell, they are all shown.
    val visibility = LocalAnimatedVisibilityScope.current
    val showRows = visibility == null ||
        visibility.transition.isRunning ||
        visibility.transition.currentState != EnterExitState.PreEnter

    val onSortMenuOpen = { haptics.perform(AppHaptic.Tap) }
    val onSortKeyChange = { haptics.perform(AppHaptic.Tap) }
    val onDirectionFlip = {
        haptics.perform(AppHaptic.Tap)
        onStateChange(state.copy(ascending = !state.ascending))
    }
    val onSearchToggle = {
        haptics.perform(AppHaptic.Tap)
        onStateChange(
            if (state.searchOpen) {
                state.copy(searchOpen = false, query = "")
            } else {
                state.copy(searchOpen = true)
            },
        )
    }
    val onClearQuery = {
        haptics.perform(AppHaptic.Tap)
        onStateChange(state.copy(query = ""))
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = Spacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(Metrics.listGap),
    ) {
        item(key = "header") {
            CategoryHeader(
                category = category,
                count = categoryExercises.size,
                state = state,
                onSortMenuOpen = onSortMenuOpen,
                onSortKeyChange = onSortKeyChange,
                onDirectionFlip = onDirectionFlip,
                onSearchToggle = onSearchToggle,
                onQueryChange = { onStateChange(state.copy(query = it)) },
                onClearQuery = onClearQuery,
                onBack = onBack,
            )
        }
        if (showRows) {
            if (rows.isEmpty()) {
                item(key = "empty") { CategoryEmptyState() }
            } else {
                items(rows, key = { it.ordinal }) { exercise ->
                    ExerciseRow(title = exercise.name)
                }
            }
        }
    }
}

/**
 * The full-span header: the back-only top row, the flat art placeholder, the info card, the
 * controls and, while search is open, the search field. It scrolls with the rows; nothing here is
 * pinned.
 */
@Composable
private fun CategoryHeader(
    category: String,
    count: Int,
    state: CategoryState,
    onSortMenuOpen: () -> Unit,
    onSortKeyChange: () -> Unit,
    onDirectionFlip: () -> Unit,
    onSearchToggle: () -> Unit,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cover = categoryCover(
        category = category,
        role = CategoryCoverRole.Detail,
        cornerRadius = AppCorners.large,
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(Metrics.topBarHeight),
            contentAlignment = Alignment.CenterStart,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(Metrics.touchTarget),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(Metrics.iconSize),
                )
            }
        }
        Spacer(Modifier.height(Spacing.xs))
        Surface(
            modifier = cover.modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            shape = cover.shape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {}
        Spacer(Modifier.height(Spacing.sm))
        CategoryInfoCard(category = category, count = count)
        Spacer(Modifier.height(Spacing.sm))
        CategoryControls(
            ascending = state.ascending,
            searchOpen = state.searchOpen,
            onSortMenuOpen = onSortMenuOpen,
            onSortKeyChange = onSortKeyChange,
            onDirectionFlip = onDirectionFlip,
            onSearchToggle = onSearchToggle,
        )
        if (state.searchOpen) {
            Spacer(Modifier.height(Spacing.xs))
            CategorySearchField(
                query = state.query,
                hint = stringResource(R.string.exercises_search_exercises),
                onQueryChange = onQueryChange,
                onClear = onClearQuery,
            )
        }
    }
}

/**
 * DESIGN §11, the info card: `surfaceContainerHigh` on the 20dp corner, 16dp padding, the name in
 * `headlineMedium`, the count flush under it, and the placeholder sentence 8dp below the count.
 */
@Composable
private fun CategoryInfoCard(
    category: String,
    count: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AppCorners.small),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(modifier = Modifier.padding(Spacing.sm)) {
            Text(
                text = category,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = pluralStringResource(R.plurals.exercise_count, count, count),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Spacing.xs))
            Text(
                text = stringResource(R.string.exercises_category_description_placeholder),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * The controls row: the sort split button (Name only) and the circular search button. No pills and
 * no List/Grid segments on the detail.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CategoryControls(
    ascending: Boolean,
    searchOpen: Boolean,
    onSortMenuOpen: () -> Unit,
    onSortKeyChange: () -> Unit,
    onDirectionFlip: () -> Unit,
    onSearchToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        SortSplitButton(
            label = stringResource(R.string.exercises_sort_name),
            ascending = ascending,
            menuExpanded = menuExpanded,
            onLeadingClick = {
                onSortMenuOpen()
                menuExpanded = true
            },
            onDismissMenu = { menuExpanded = false },
            onSelectKey = {
                menuExpanded = false
                onSortKeyChange()
            },
            onDirectionClick = onDirectionFlip,
        )
        SearchToggleButton(open = searchOpen, onClick = onSearchToggle)
    }
}

/**
 * DESIGN §10.3: the tonal sort split button on the connected recipe. The leading half shows the
 * only sort key, Name, and opens the anchored menu from itself; the trailing half reverses the
 * ordering and carries the direction the chevron points.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SortSplitButton(
    label: String,
    ascending: Boolean,
    menuExpanded: Boolean,
    onLeadingClick: () -> Unit,
    onDismissMenu: () -> Unit,
    onSelectKey: () -> Unit,
    onDirectionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rotation by animateFloatAsState(
        targetValue = if (ascending) 180f else 0f,
        animationSpec = AppMotion.defaultSpatialSpec<Float>(),
        label = "sortDirection",
    )

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Metrics.connectedSeam),
    ) {
        Box {
            Button(
                onClick = onLeadingClick,
                modifier = Modifier
                    .width(Metrics.sortSplitLeadingWidth)
                    .height(Metrics.controlHeight),
                shape = splitButtonShape(leading = true),
                colors = ButtonDefaults.filledTonalButtonColors(),
                contentPadding = ButtonDefaults.ExtraSmallContentPadding,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            SortMenu(
                expanded = menuExpanded,
                onDismissRequest = onDismissMenu,
                onSelect = onSelectKey,
            )
        }
        Button(
            onClick = onDirectionClick,
            modifier = Modifier
                .width(Metrics.controlHeight)
                .height(Metrics.controlHeight),
            shape = splitButtonShape(leading = false),
            colors = ButtonDefaults.filledTonalButtonColors(),
            contentPadding = ButtonDefaults.ExtraSmallContentPadding,
        ) {
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = stringResource(
                    if (ascending) {
                        R.string.exercises_sort_ascending
                    } else {
                        R.string.exercises_sort_descending
                    },
                ),
                modifier = Modifier
                    .size(Metrics.denseIconSize)
                    .graphicsLayer { rotationZ = rotation },
            )
        }
    }
}

/** The split button's two outer 20dp corners, seamed flat at the 2dp join. */
private fun splitButtonShape(leading: Boolean): RoundedCornerShape = if (leading) {
    RoundedCornerShape(
        topStart = AppCorners.small,
        bottomStart = AppCorners.small,
        topEnd = Metrics.connectedInnerRadius,
        bottomEnd = Metrics.connectedInnerRadius,
    )
} else {
    RoundedCornerShape(
        topStart = Metrics.connectedInnerRadius,
        bottomStart = Metrics.connectedInnerRadius,
        topEnd = AppCorners.small,
        bottomEnd = AppCorners.small,
    )
}

/**
 * DESIGN §10.1, the sort menu on the Appearance menu's precedent: an exterior 28dp surface on
 * `surfaceContainer` with no tonal elevation and the 8dp floating shadow, its one item 44dp tall,
 * full-radius, on `secondaryContainer` with the tick at the leading slot.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SortMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    onSelect: () -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        shape = AppShapes.large,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = Metrics.menuTonalElevation,
        shadowElevation = Metrics.pillShadow,
    ) {
        Column(
            modifier = Modifier.padding(Spacing.xxs),
            verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
        ) {
            SortMenuItem(
                label = stringResource(R.string.exercises_sort_name),
                selected = true,
                onClick = onSelect,
            )
        }
    }
}

/** One sort key in the menu: a radio item with the tick holding the leading slot. */
@Composable
private fun SortMenuItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            Color.Transparent
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(Metrics.menuItemHeight)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
            ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.width(Metrics.iconSize),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(Metrics.iconSize),
                    )
                }
            }
            Spacer(Modifier.width(Spacing.xs))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
        }
    }
}

/**
 * The circular tonal search button: a Search glyph on `secondaryContainer` while closed, a Close
 * glyph on `primaryContainer` while search is open. Its tap toggles search and ticks once.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SearchToggleButton(
    open: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledTonalIconButton(
        onClick = onClick,
        modifier = modifier.size(Metrics.touchTarget),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = if (open) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.secondaryContainer
            },
            contentColor = if (open) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSecondaryContainer
            },
        ),
        shapes = IconButtonDefaults.shapes(),
    ) {
        Icon(
            imageVector = if (open) Icons.Filled.Close else Icons.Filled.Search,
            contentDescription = stringResource(
                if (open) R.string.exercises_close_search else R.string.exercises_search,
            ),
            modifier = Modifier.size(Metrics.iconSize),
        )
    }
}

/**
 * DESIGN §11, the search-open field: full width, full radius, `surfaceContainerHigh`, 48dp tall.
 * The hint doubles as the field's accessible name; the trailing Clear affordance is present only
 * while a query is typed and keeps search open.
 */
@Composable
private fun CategorySearchField(
    query: String,
    hint: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(Metrics.controlHeight),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurface,
            ),
            cursorBrush = CursorSolid(MaterialTheme.colorScheme.primary),
            singleLine = true,
            modifier = Modifier
                .fillMaxSize()
                .semantics { contentDescription = hint },
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = Metrics.settingsRowHorizontal),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(Metrics.iconSize),
                    )
                    Spacer(Modifier.width(Spacing.sm))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = hint,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.clearAndSetSemantics {},
                            )
                        }
                        innerTextField()
                    }
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = onClear,
                            modifier = Modifier.size(Metrics.touchTarget),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Clear,
                                contentDescription = stringResource(R.string.exercises_clear_search),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(Metrics.iconSize),
                            )
                        }
                    }
                }
            },
        )
    }
}

/**
 * DESIGN §10.1's transparent list row trimmed for an exercise: 64dp tall on the page with no
 * container, fill or corner, a 48dp flat `surfaceContainerHigh` thumbnail at 12dp radius flush at
 * the page margin, the name in the row title style 12dp after it, and a dead three-dot at the
 * trailing margin. The row has no click handler.
 */
@Composable
private fun ExerciseRow(
    title: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(Metrics.rowHeight),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Metrics.rowGap),
    ) {
        Box(
            modifier = Modifier
                .size(Metrics.rowThumbnail)
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(Metrics.thumbnailRadius),
                ),
        )

        Text(
            text = title,
            style = AppText.rowTitle,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )

        IconButton(
            onClick = {},
            modifier = Modifier.size(Metrics.touchTarget),
        ) {
            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = stringResource(R.string.exercises_more_options),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(Metrics.iconSize),
            )
        }
    }
}

/** DESIGN §11, the empty state: the sentence in `onSurfaceVariant` with 48dp padding. */
@Composable
private fun CategoryEmptyState() {
    Text(
        text = stringResource(R.string.exercises_no_matches),
        modifier = Modifier.padding(Spacing.xl),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** The category's exercises a query leaves, matching the exercise name case-insensitively. */
private fun List<Exercise>.filteredByName(query: String): List<Exercise> =
    if (query.isEmpty()) {
        this
    } else {
        filter { it.name.contains(query, ignoreCase = true) }
    }

/** The exercises ordered by name, reversed when [ascending] is false; the sort is stable. */
private fun List<Exercise>.orderedByName(ascending: Boolean): List<Exercise> {
    val comparison = compareBy<Exercise> { it.name }
    return sortedWith(if (ascending) comparison else comparison.reversed())
}

/** The detail on the page surface, so the preview is the page. */
@Composable
private fun CategoryPreview(darkTheme: Boolean, state: CategoryState) {
    LiftingHubTheme(darkTheme = darkTheme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface),
        ) {
            ExerciseCategoryContent(
                category = "Snatch",
                exercises = PreviewExercises,
                state = state,
                onStateChange = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Category detail light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun CategoryDetailLightPreview() {
    CategoryPreview(darkTheme = false, state = CategoryState())
}

@Preview(name = "Category detail dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun CategoryDetailDarkPreview() {
    CategoryPreview(darkTheme = true, state = CategoryState())
}

@Preview(name = "Category search no matches light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun CategorySearchLightPreview() {
    CategoryPreview(
        darkTheme = false,
        state = CategoryState(searchOpen = true, query = "zzz"),
    )
}

@Preview(name = "Category search no matches dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun CategorySearchDarkPreview() {
    CategoryPreview(
        darkTheme = true,
        state = CategoryState(searchOpen = true, query = "zzz"),
    )
}
