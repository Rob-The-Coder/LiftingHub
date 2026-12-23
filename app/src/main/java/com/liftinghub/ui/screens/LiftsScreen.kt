package com.liftinghub.ui.screens

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor as CursorSolid
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.liftinghub.R
import com.liftinghub.data.CategorySummary
import com.liftinghub.data.Exercise
import com.liftinghub.data.Exercises
import com.liftinghub.ui.haptics.AppHaptic
import com.liftinghub.ui.haptics.LocalAppHaptics
import com.liftinghub.ui.navigation.CategoryCover
import com.liftinghub.ui.navigation.CategoryCoverRole
import com.liftinghub.ui.navigation.categoryCover
import com.liftinghub.ui.theme.AppDurations
import com.liftinghub.ui.theme.AppMotion
import com.liftinghub.ui.theme.AppShapes
import com.liftinghub.ui.theme.AppText
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.Metrics
import com.liftinghub.ui.theme.Spacing

/**
 * DESIGN §11, the library: one scrolling 3-column grid whose full-span header holds the
 * Exercises/Categories pill shelf and the controls row (a tonal sort split button and a circular
 * search button on the left, List/Grid segments on the right), with the 48dp search field under
 * them while search is open and a full-span search slot always between the header and the
 * content. No pill is selected on open, so Categories content shows at rest; tapping a pill
 * selects it and tapping it again clears it. Category tiles and rows open the category detail
 * through [onOpenCategory]; exercise tiles and rows and the three-dot stay dead.
 *
 * The catalogue is the shell's one packaged load, injected through [exercises] for previews and
 * tests too.
 */
@Composable
fun LiftsScreen(
    exercises: List<Exercise>,
    onOpenCategory: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var pill by rememberSaveable { mutableStateOf<LibraryPill?>(null) }
    var sortKey by rememberSaveable { mutableStateOf(LibrarySortKey.Name) }
    var ascending by rememberSaveable { mutableStateOf(true) }
    var grid by rememberSaveable { mutableStateOf(true) }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }

    LiftsLibrary(
        exercises = exercises,
        state = LibraryState(pill, sortKey, ascending, grid, searchOpen, query),
        onOpenCategory = onOpenCategory,
        onStateChange = { next ->
            pill = next.pill
            sortKey = next.sortKey
            ascending = next.ascending
            grid = next.grid
            searchOpen = next.searchOpen
            query = next.query
        },
        modifier = modifier,
    )
}

/** The library's two pills. */
private enum class LibraryPill(@StringRes val label: Int) {
    Exercises(R.string.nav_exercises),
    Categories(R.string.exercises_categories),
}

/** The sort keys the two pills offer. */
private enum class LibrarySortKey(@StringRes val label: Int) {
    Name(R.string.exercises_sort_name),
    Category(R.string.exercises_sort_category),
    Count(R.string.exercises_sort_count),
}

/** The keys each pill offers, in menu order. */
private val LibraryPill.sortKeys: List<LibrarySortKey>
    get() = when (this) {
        LibraryPill.Exercises -> listOf(LibrarySortKey.Name, LibrarySortKey.Category)
        LibraryPill.Categories -> listOf(LibrarySortKey.Name, LibrarySortKey.Count)
    }

/** Everything the screen remembers between recompositions; all of it is transient. */
private data class LibraryState(
    val pill: LibraryPill? = null,
    val sortKey: LibrarySortKey = LibrarySortKey.Name,
    val ascending: Boolean = true,
    val grid: Boolean = true,
    val searchOpen: Boolean = false,
    val query: String = "",
)

/**
 * The screen's controls and its one grid, with every accepted change reported through
 * [onStateChange] and every accepted tap ticking once. Previews seed [state] directly.
 */
@Composable
private fun LiftsLibrary(
    exercises: List<Exercise>,
    state: LibraryState,
    onOpenCategory: (String) -> Unit,
    onStateChange: (LibraryState) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalAppHaptics.current
    val categories = remember(exercises) { Exercises.categories(exercises) }
    val exerciseItems = remember(exercises, state.query, state.sortKey, state.ascending) {
        exercises.filteredExercises(state.query).orderedExercises(state.sortKey, state.ascending)
    }
    val categoryItems = remember(categories, state.query, state.sortKey, state.ascending) {
        categories.filteredCategories(state.query).orderedCategories(state.sortKey, state.ascending)
    }
    val effectivePill = state.pill ?: LibraryPill.Categories

    val onPillChange: (LibraryPill) -> Unit = { target ->
        haptics.perform(AppHaptic.Tap)
        val next = if (target == state.pill) null else target
        val sortKey = state.sortKey.takeIf { it in (next ?: LibraryPill.Categories).sortKeys }
            ?: LibrarySortKey.Name
        onStateChange(state.copy(pill = next, sortKey = sortKey))
    }
    val onSortMenuOpen = { haptics.perform(AppHaptic.Tap) }
    val onSortKeyChange: (LibrarySortKey) -> Unit = { key ->
        haptics.perform(AppHaptic.Tap)
        onStateChange(state.copy(sortKey = key))
    }
    val onDirectionFlip = {
        haptics.perform(AppHaptic.Tap)
        onStateChange(state.copy(ascending = !state.ascending))
    }
    val onSearchToggle = {
        haptics.perform(AppHaptic.Tap)
        val searchOpen = !state.searchOpen
        onStateChange(
            state.copy(
                searchOpen = searchOpen,
                query = if (searchOpen) state.query else "",
            ),
        )
    }
    val onClearQuery = {
        haptics.perform(AppHaptic.Tap)
        onStateChange(state.copy(query = ""))
    }
    val onGridChange: (Boolean) -> Unit = { target ->
        if (target != state.grid) {
            haptics.perform(AppHaptic.Tap)
            onStateChange(state.copy(grid = target))
        }
    }

    val gridState = rememberLazyGridState()
    val coverBounds = remember {
        BoundsTransform { _, _ -> AppMotion.defaultSpatialSpec<Rect>() }
    }

    SharedTransitionLayout(modifier = modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = state.grid,
            transitionSpec = {
                fadeIn(animationSpec = AppMotion.defaultEffectsSpec<Float>()) togetherWith
                    fadeOut(animationSpec = AppMotion.fastEffectsSpec<Float>())
            },
            label = "libraryLayout",
            modifier = Modifier.fillMaxSize(),
        ) { grid ->
            val sharedCover: @Composable (String) -> Modifier = { key ->
                Modifier.sharedElement(
                    rememberSharedContentState(key),
                    this@AnimatedContent,
                    boundsTransform = coverBounds,
                )
            }
            val scrollState = if (grid == state.grid) {
                gridState
            } else {
                remember(gridState) {
                    LazyGridState(gridState.firstVisibleItemIndex, gridState.firstVisibleItemScrollOffset)
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                state = scrollState,
                modifier = Modifier
                    .fillMaxSize()
                    .blockInput(grid != state.grid),
                horizontalArrangement = Arrangement.spacedBy(Metrics.gridGap),
                verticalArrangement = Arrangement.spacedBy(
                    if (grid) Metrics.libraryGridRowGap else Metrics.libraryListGap,
                ),
            ) {
                item(key = "header", span = { GridItemSpan(maxLineSpan) }) {
                    LibraryHeader(
                        pill = effectivePill,
                        selectedPill = state.pill,
                        sortKey = state.sortKey,
                        ascending = state.ascending,
                        searchOpen = state.searchOpen,
                        grid = grid,
                        onPillChange = onPillChange,
                        onSortMenuOpen = onSortMenuOpen,
                        onSortKeyChange = onSortKeyChange,
                        onDirectionFlip = onDirectionFlip,
                        onSearchToggle = onSearchToggle,
                        onGridChange = onGridChange,
                    )
                }
                item(key = "search", span = { GridItemSpan(maxLineSpan) }) {
                    val visibility = remember { MutableTransitionState(false) }
                    visibility.targetState = state.searchOpen
                    AnimatedVisibility(
                        visibleState = visibility,
                        enter = fadeIn(animationSpec = tween(AppDurations.searchFadeIn)) +
                            expandVertically(animationSpec = tween(AppDurations.searchExpandIn)),
                        exit = fadeOut(animationSpec = tween(AppDurations.searchFadeOut)) +
                            shrinkVertically(animationSpec = tween(AppDurations.searchShrinkOut)),
                    ) {
                        LibrarySearchField(
                            query = state.query,
                            hint = stringResource(
                                if (effectivePill == LibraryPill.Exercises) {
                                    R.string.exercises_search_exercises
                                } else {
                                    R.string.exercises_search_categories
                                },
                            ),
                            onQueryChange = { onStateChange(state.copy(query = it)) },
                            onClear = onClearQuery,
                            modifier = Modifier.padding(top = Spacing.xs),
                        )
                    }
                }
                if (effectivePill == LibraryPill.Exercises) {
                    if (exerciseItems.isEmpty()) {
                        item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                            LibraryEmptyState(modifier = Modifier.animateItem())
                        }
                    } else {
                        items(
                            items = exerciseItems,
                            key = { it.ordinal },
                            span = { GridItemSpan(if (grid) 1 else maxLineSpan) },
                        ) { exercise ->
                            if (grid) {
                                LibraryTile(
                                    title = exercise.name,
                                    supporting = exercise.category,
                                    modifier = Modifier.animateItem(),
                                    coverModifier = sharedCover("cover-exercise-${exercise.ordinal}"),
                                )
                            } else {
                                LibraryRow(
                                    title = exercise.name,
                                    supporting = exercise.category,
                                    modifier = Modifier.animateItem(),
                                    coverModifier = sharedCover("cover-exercise-${exercise.ordinal}"),
                                )
                            }
                        }
                    }
                } else {
                    if (categoryItems.isEmpty()) {
                        item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                            LibraryEmptyState(modifier = Modifier.animateItem())
                        }
                    } else {
                        items(
                            items = categoryItems,
                            key = { it.name },
                            span = { GridItemSpan(if (grid) 1 else maxLineSpan) },
                        ) { category ->
                            val supporting = pluralStringResource(
                                R.plurals.exercise_count,
                                category.exerciseCount,
                                category.exerciseCount,
                            )
                            val cover = if (grid == state.grid) {
                                categoryCover(
                                    category = category.name,
                                    role = CategoryCoverRole.Library,
                                    cornerRadius = if (grid) Metrics.tileRadius else Metrics.thumbnailRadius,
                                )
                            } else {
                                CategoryCover(
                                    modifier = Modifier,
                                    shape = RoundedCornerShape(
                                        if (grid) Metrics.tileRadius else Metrics.thumbnailRadius,
                                    ),
                                )
                            }
                            val coverModifier = sharedCover("cover-category-${category.name}")
                                .then(cover.modifier)
                            if (grid) {
                                LibraryTile(
                                    title = category.name,
                                    supporting = supporting,
                                    onClick = { onOpenCategory(category.name) },
                                    modifier = Modifier.animateItem(),
                                    coverModifier = coverModifier,
                                    coverShape = cover.shape,
                                )
                            } else {
                                LibraryRow(
                                    title = category.name,
                                    supporting = supporting,
                                    onClick = { onOpenCategory(category.name) },
                                    modifier = Modifier.animateItem(),
                                    coverModifier = coverModifier,
                                    coverShape = cover.shape,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * The outgoing layout during the Grid/List cross-fade: it keeps no semantics and swallows touches,
 * so only the incoming layout answers while the two are in flight.
 */
private fun Modifier.blockInput(blocked: Boolean): Modifier =
    then(if (blocked) Modifier.clearAndSetSemantics {} else Modifier)
        .pointerInput(blocked) {
            if (blocked) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                    }
                }
            }
        }

/**
 * The header's full-span column: the pill shelf and the controls row 8dp apart. The header
 * scrolls with the grid; nothing here is pinned.
 */
@Composable
private fun LibraryHeader(
    pill: LibraryPill,
    selectedPill: LibraryPill?,
    sortKey: LibrarySortKey,
    ascending: Boolean,
    searchOpen: Boolean,
    grid: Boolean,
    onPillChange: (LibraryPill) -> Unit,
    onSortMenuOpen: () -> Unit,
    onSortKeyChange: (LibrarySortKey) -> Unit,
    onDirectionFlip: () -> Unit,
    onSearchToggle: () -> Unit,
    onGridChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        LibraryPills(selected = selectedPill, onSelect = onPillChange)
        LibraryControls(
            pill = pill,
            sortKey = sortKey,
            ascending = ascending,
            searchOpen = searchOpen,
            grid = grid,
            onSortMenuOpen = onSortMenuOpen,
            onSortKeyChange = onSortKeyChange,
            onDirectionFlip = onDirectionFlip,
            onSearchToggle = onSearchToggle,
            onGridChange = onGridChange,
        )
    }
}

/**
 * DESIGN §11: 32dp pills eight dp apart, centered in the 48dp shelf row that sits 1dp below the
 * bar and 2dp inside the page margin. No pill selected is the resting state: a tap selects a pill
 * and a second tap clears the selection. Both pills expose their selection to accessibility.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LibraryPills(
    selected: LibraryPill?,
    onSelect: (LibraryPill) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                top = Metrics.libraryShelfTopInset,
                start = Metrics.libraryShelfSideInset,
                end = Metrics.libraryShelfSideInset,
            )
            .height(Metrics.controlHeight),
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LibraryPill.entries.forEach { pill ->
            val isSelected = pill == selected
            val label = stringResource(pill.label)
            ToggleButton(
                checked = isSelected,
                onCheckedChange = { onSelect(pill) },
                modifier = Modifier
                    .height(ButtonDefaults.ExtraSmallContainerHeight)
                    .clearAndSetSemantics {
                        contentDescription = label
                        role = Role.Button
                        this.selected = isSelected
                        onClick {
                            onSelect(pill)
                            true
                        }
                    },
                shapes = ToggleButtonDefaults.shapesFor(ButtonDefaults.ExtraSmallContainerHeight),
                colors = ToggleButtonDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                contentPadding = ButtonDefaults.ExtraSmallContentPadding,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

/**
 * The controls row: the sort split button and the circular search button at the left, the
 * List/Grid segments at the far right.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LibraryControls(
    pill: LibraryPill,
    sortKey: LibrarySortKey,
    ascending: Boolean,
    searchOpen: Boolean,
    grid: Boolean,
    onSortMenuOpen: () -> Unit,
    onSortKeyChange: (LibrarySortKey) -> Unit,
    onDirectionFlip: () -> Unit,
    onSearchToggle: () -> Unit,
    onGridChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(SplitButtonDefaults.MediumContainerHeight),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Metrics.libraryControlsGap),
    ) {
        SortSplitButton(
            label = stringResource(sortKey.label),
            options = pill.sortKeys,
            selectedKey = sortKey,
            ascending = ascending,
            menuExpanded = menuExpanded,
            onLeadingClick = {
                onSortMenuOpen()
                menuExpanded = true
            },
            onDismissMenu = { menuExpanded = false },
            onSelectKey = { key ->
                menuExpanded = false
                onSortKeyChange(key)
            },
            onDirectionClick = onDirectionFlip,
        )
        SearchToggleButton(open = searchOpen, onClick = onSearchToggle)
        Spacer(Modifier.weight(1f))
        ViewSegments(grid = grid, onGridChange = onGridChange)
    }
}

/**
 * DESIGN §10.1: the tonal sort split button on the connected recipe. The leading half wraps the
 * current sort key and opens the anchored menu from itself; the trailing half is 48dp wide,
 * reverses the ordering and carries the direction the chevron points. Both halves are 40dp tall
 * with 20dp outer and 4dp inner corners on the 2dp seam, and the Material split-button shape sets
 * let a press morph the inner corners.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SortSplitButton(
    label: String,
    options: List<LibrarySortKey>,
    selectedKey: LibrarySortKey,
    ascending: Boolean,
    menuExpanded: Boolean,
    onLeadingClick: () -> Unit,
    onDismissMenu: () -> Unit,
    onSelectKey: (LibrarySortKey) -> Unit,
    onDirectionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rotation by animateFloatAsState(
        targetValue = if (ascending) 180f else 0f,
        label = "sortDirection",
    )

    SplitButtonLayout(
        leadingButton = {
            Box {
                SplitButtonDefaults.TonalLeadingButton(
                    onClick = onLeadingClick,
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
                    options = options,
                    selectedKey = selectedKey,
                    onDismissRequest = onDismissMenu,
                    onSelect = onSelectKey,
                )
            }
        },
        trailingButton = {
            SplitButtonDefaults.TrailingButton(
                onClick = onDirectionClick,
                shapes = SplitButtonDefaults.trailingButtonShapesFor(
                    SplitButtonDefaults.MediumContainerHeight,
                ),
                colors = ButtonDefaults.filledTonalButtonColors(),
                elevation = ButtonDefaults.filledTonalButtonElevation(),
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
        },
        modifier = modifier,
        spacing = Metrics.connectedSeam,
    )
}

/**
 * DESIGN §10.1, the sort menu on the Appearance menu's precedent: an exterior 28dp surface on
 * `surfaceContainer` with no tonal elevation and the 8dp floating shadow, its items 44dp tall,
 * full-radius, on `secondaryContainer` when selected with the tick at the leading slot.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SortMenu(
    expanded: Boolean,
    options: List<LibrarySortKey>,
    selectedKey: LibrarySortKey,
    onDismissRequest: () -> Unit,
    onSelect: (LibrarySortKey) -> Unit,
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
            options.forEach { key ->
                SortMenuItem(
                    label = stringResource(key.label),
                    selected = key == selectedKey,
                    onClick = { onSelect(key) },
                )
            }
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
 * DESIGN §10.1: the List/Grid connected segments in a ButtonGroup. A held segment grows while
 * its neighbour compresses; the checked segment keeps the connected outer 20dp / inner 8dp shape
 * and each segment keeps its fixed 20dp glyph. Tapping the selected segment changes nothing and
 * ticks nothing.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ViewSegments(
    grid: Boolean,
    onGridChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    ButtonGroup(
        overflowIndicator = { menuState -> ButtonGroupDefaults.OverflowIndicator(menuState) },
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        customItem(
            buttonGroupContent = {
                val interactionSource = remember { MutableInteractionSource() }
                ViewSegment(
                    selected = !grid,
                    shapes = staticConnectedLeadingButtonShapes(),
                    interactionSource = interactionSource,
                    onClick = { onGridChange(false) },
                    modifier = Modifier
                        .size(Metrics.libraryControlHeight)
                        .animateWidth(interactionSource, Metrics.libraryPressWidth),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.List,
                        contentDescription = stringResource(R.string.exercises_view_list),
                        modifier = Modifier.size(Metrics.denseIconSize),
                    )
                }
            },
            menuContent = { menuState ->
                DropdownMenuItem(
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.List,
                            contentDescription = null,
                        )
                    },
                    text = { Text(stringResource(R.string.exercises_view_list)) },
                    onClick = {
                        onGridChange(false)
                        menuState.dismiss()
                    },
                )
            },
        )
        customItem(
            buttonGroupContent = {
                val interactionSource = remember { MutableInteractionSource() }
                ViewSegment(
                    selected = grid,
                    shapes = staticConnectedTrailingButtonShapes(),
                    interactionSource = interactionSource,
                    onClick = { onGridChange(true) },
                    modifier = Modifier
                        .size(Metrics.libraryControlHeight)
                        .animateWidth(interactionSource, Metrics.libraryPressWidth),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_grid_filled),
                        contentDescription = stringResource(R.string.exercises_view_grid),
                        modifier = Modifier.size(Metrics.denseIconSize),
                    )
                }
            },
            menuContent = { menuState ->
                DropdownMenuItem(
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_grid_filled),
                            contentDescription = null,
                        )
                    },
                    text = { Text(stringResource(R.string.exercises_view_grid)) },
                    onClick = {
                        onGridChange(true)
                        menuState.dismiss()
                    },
                )
            },
        )
    }
}

/** One segment of the List/Grid control, its glyph tinted by the stock ToggleButton colours. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ViewSegment(
    selected: Boolean,
    shapes: ToggleButtonShapes,
    interactionSource: MutableInteractionSource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    ToggleButton(
        checked = selected,
        onCheckedChange = { if (!selected) onClick() },
        modifier = modifier.semantics { this.selected = selected },
        shapes = shapes,
        contentPadding = PaddingValues(),
        interactionSource = interactionSource,
    ) {
        icon()
    }
}

/** DESIGN §10.1: the leading segment's connected shape, pressed shape and checked shape. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun staticConnectedLeadingButtonShapes(): ToggleButtonShapes {
    val shape = ButtonGroupDefaults.connectedLeadingButtonShape.asStaticShape()
    val pressShape = ButtonGroupDefaults.connectedLeadingButtonPressShape.asStaticShape()
    return ButtonGroupDefaults.connectedLeadingButtonShapes(
        shape,
        pressShape,
        shape,
    )
}

/** DESIGN §10.1: the trailing segment's connected shape, pressed shape and checked shape. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun staticConnectedTrailingButtonShapes(): ToggleButtonShapes {
    val shape = ButtonGroupDefaults.connectedTrailingButtonShape.asStaticShape()
    val pressShape = ButtonGroupDefaults.connectedTrailingButtonPressShape.asStaticShape()
    return ButtonGroupDefaults.connectedTrailingButtonShapes(
        shape,
        pressShape,
        shape,
    )
}

/**
 * Wraps a connected shape so the segment keeps it instead of morphing between corner radii:
 * the checked segment stays connected and the press only widens it.
 */
private fun Shape.asStaticShape(): Shape = object : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline = this@asStaticShape.createOutline(size, layoutDirection, density)
}

/**
 * DESIGN §11, the search-open field: full width, full radius, `surfaceContainerHigh`, 48dp
 * tall. The hint doubles as the field's accessible name; the trailing Clear affordance is
 * present only while a query is typed and keeps search open.
 */
@Composable
private fun LibrarySearchField(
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
 * DESIGN §10.2: the flat square placeholder at 24dp corners on `surfaceContainerHigh`, with the
 * caption stack 6dp under it, the supporting line directly beneath the title, and 8dp of safe
 * space beneath. The content is inset 4dp inside its grid cell target. A non-null [onClick] makes
 * the whole cell the target and gives it the selection tick; otherwise the tile does nothing.
 * [coverModifier] and [coverShape] share and shape the placeholder cover.
 */
@Composable
private fun LibraryTile(
    title: String,
    supporting: String,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    coverModifier: Modifier = Modifier,
    coverShape: Shape = RoundedCornerShape(Metrics.tileRadius),
) {
    val haptics = LocalAppHaptics.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick == null) {
                    Modifier
                } else {
                    Modifier.clickable(role = Role.Button) {
                        haptics.perform(AppHaptic.Tap)
                        onClick()
                    }
                },
            )
            .padding(Metrics.libraryGridCellInset),
    ) {
        Surface(
            modifier = coverModifier
                .fillMaxWidth()
                .aspectRatio(1f),
            shape = coverShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {}

        Column(
            modifier = Modifier.padding(top = Metrics.tileCaptionGap),
        ) {
            Text(
                text = title,
                style = AppText.tileTitle,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = supporting,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Box(modifier = Modifier.height(Metrics.tileSafeBottom))
    }
}

/**
 * DESIGN §10.1: the transparent list row, 64dp tall on the page with no container, fill or
 * corner and no horizontal inset — a 48dp flat `surfaceContainerHigh` thumbnail at 12dp radius
 * flush at the page margin, the title and supporting line 12dp after it, and a dead three-dot at
 * the trailing margin. A non-null [onClick] makes the whole row the target and gives it the
 * selection tick; otherwise the row does nothing. [coverModifier] rides the thumbnail as the
 * shared placeholder cover and [coverShape] paints its corners.
 */
@Composable
private fun LibraryRow(
    title: String,
    supporting: String,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    coverModifier: Modifier = Modifier,
    coverShape: Shape = RoundedCornerShape(Metrics.thumbnailRadius),
) {
    val haptics = LocalAppHaptics.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(Metrics.rowHeight)
            .then(
                if (onClick == null) {
                    Modifier
                } else {
                    Modifier.clickable(role = Role.Button) {
                        haptics.perform(AppHaptic.Tap)
                        onClick()
                    }
                },
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Metrics.rowGap),
    ) {
        Box(
            modifier = coverModifier
                .size(Metrics.rowThumbnail)
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = coverShape,
                ),
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
        ) {
            Text(
                text = title,
                style = AppText.rowTitle,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = supporting,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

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
private fun LibraryEmptyState(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.exercises_no_matches),
        modifier = modifier.padding(Spacing.xl),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** The exercises a query leaves, matching name and category case-insensitively. */
private fun List<Exercise>.filteredExercises(query: String): List<Exercise> =
    if (query.isEmpty()) {
        this
    } else {
        filter {
            it.name.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
        }
    }

/** The exercises in the active comparison's order, flipped when [ascending] is false. */
private fun List<Exercise>.orderedExercises(
    sortKey: LibrarySortKey,
    ascending: Boolean,
): List<Exercise> {
    val comparison = when (sortKey) {
        LibrarySortKey.Category -> compareBy<Exercise> { it.category }.thenBy { it.name }
        else -> compareBy { it.name }
    }
    return sortedWith(if (ascending) comparison else comparison.reversed())
}

/** The categories a query leaves, matching the category name case-insensitively. */
private fun List<CategorySummary>.filteredCategories(query: String): List<CategorySummary> =
    if (query.isEmpty()) {
        this
    } else {
        filter { it.name.contains(query, ignoreCase = true) }
    }

/** The categories in the active comparison's order, flipped when [ascending] is false. */
private fun List<CategorySummary>.orderedCategories(
    sortKey: LibrarySortKey,
    ascending: Boolean,
): List<CategorySummary> {
    val comparison = when (sortKey) {
        LibrarySortKey.Count -> compareBy<CategorySummary> { it.exerciseCount }.thenBy { it.name }
        else -> compareBy { it.name }
    }
    return sortedWith(if (ascending) comparison else comparison.reversed())
}

/**
 * A small in-memory catalogue for the previews, so no preview reads the packaged asset. Five
 * categories of two exercises each, in first-seen order.
 */
internal val PreviewExercises = listOf(
    Exercise("Muscle Snatch", "Snatch", "https://example.com/muscle-snatch", "https://example.com/muscle-snatch", "A snatch pulled from the floor.", 0),
    Exercise("Power Snatch", "Snatch", "https://example.com/power-snatch", "https://example.com/power-snatch", "A snatch caught above parallel.", 1),
    Exercise("Clean", "Clean", "https://example.com/clean", "https://example.com/clean", "A full clean from the floor.", 2),
    Exercise("Power Clean", "Clean", "https://example.com/power-clean", "https://example.com/power-clean", "A clean caught above parallel.", 3),
    Exercise("Push Jerk", "Jerk", "https://example.com/push-jerk", "https://example.com/push-jerk", "A jerk driven by a dip and drive.", 4),
    Exercise("Split Jerk", "Jerk", "https://example.com/split-jerk", "https://example.com/split-jerk", "A jerk received in a split.", 5),
    Exercise("Back Squat", "Squat", "https://example.com/back-squat", "https://example.com/back-squat", "A squat with the bar on the back.", 6),
    Exercise("Front Squat", "Squat", "https://example.com/front-squat", "https://example.com/front-squat", "A squat with the bar racked in front.", 7),
    Exercise("Snatch Pull", "Pull", "https://example.com/snatch-pull", "https://example.com/snatch-pull", "A pull in the snatch grip.", 8),
    Exercise("Clean Pull", "Pull", "https://example.com/clean-pull", "https://example.com/clean-pull", "A pull in the clean grip.", 9),
)

/**
 * The screen on the scheme surface under the shell's page margins, so the preview is the page.
 * The Exercises page starts flush under the bar, so the preview carries no top inset.
 */
@Composable
private fun LibraryPreview(darkTheme: Boolean, state: LibraryState) {
    LiftingHubTheme(darkTheme = darkTheme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .padding(
                    start = Spacing.screenHorizontal,
                    end = Spacing.screenHorizontal,
                ),
        ) {
            LiftsLibrary(
                exercises = PreviewExercises,
                state = state,
                onOpenCategory = {},
                onStateChange = {},
            )
        }
    }
}

@Preview(name = "Library categories light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun LibraryCategoriesLightPreview() {
    LibraryPreview(darkTheme = false, state = LibraryState())
}

@Preview(name = "Library categories dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun LibraryCategoriesDarkPreview() {
    LibraryPreview(darkTheme = true, state = LibraryState())
}

@Preview(name = "Library categories selected light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun LibraryCategoriesSelectedLightPreview() {
    LibraryPreview(darkTheme = false, state = LibraryState(pill = LibraryPill.Categories))
}

@Preview(name = "Library categories selected dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun LibraryCategoriesSelectedDarkPreview() {
    LibraryPreview(darkTheme = true, state = LibraryState(pill = LibraryPill.Categories))
}

@Preview(name = "Library exercises light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun LibraryExercisesLightPreview() {
    LibraryPreview(darkTheme = false, state = LibraryState(pill = LibraryPill.Exercises))
}

@Preview(name = "Library exercises dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun LibraryExercisesDarkPreview() {
    LibraryPreview(darkTheme = true, state = LibraryState(pill = LibraryPill.Exercises))
}

@Preview(name = "Library list light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun LibraryListLightPreview() {
    LibraryPreview(darkTheme = false, state = LibraryState(grid = false))
}

@Preview(name = "Library list dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun LibraryListDarkPreview() {
    LibraryPreview(darkTheme = true, state = LibraryState(grid = false))
}

@Preview(name = "Library search no matches light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun LibrarySearchLightPreview() {
    LibraryPreview(
        darkTheme = false,
        state = LibraryState(searchOpen = true, query = "zzz"),
    )
}

@Preview(name = "Library search no matches dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun LibrarySearchDarkPreview() {
    LibraryPreview(
        darkTheme = true,
        state = LibraryState(searchOpen = true, query = "zzz"),
    )
}

@Preview(name = "Library narrow overflow light", showBackground = true, widthDp = 320, heightDp = 915)
@Composable
private fun LibraryNarrowOverflowLightPreview() {
    LibraryPreview(
        darkTheme = false,
        state = LibraryState(sortKey = LibrarySortKey.Count),
    )
}

@Preview(name = "Library narrow overflow dark", showBackground = true, widthDp = 320, heightDp = 915)
@Composable
private fun LibraryNarrowOverflowDarkPreview() {
    LibraryPreview(
        darkTheme = true,
        state = LibraryState(sortKey = LibrarySortKey.Count),
    )
}
