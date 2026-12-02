package com.liftinghub.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.liftinghub.data.Lift
import com.liftinghub.data.Lifts
import com.liftinghub.ui.components.AppSheet
import com.liftinghub.ui.components.LiftRow
import com.liftinghub.ui.screens.LiftsScreen
import com.liftinghub.ui.screens.SessionLift
import com.liftinghub.ui.screens.SystemScreen
import com.liftinghub.ui.screens.TodayScreen
import com.liftinghub.ui.theme.AppMotion
import com.liftinghub.ui.theme.AppSprings
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.Metrics
import com.liftinghub.ui.theme.Spacing

private enum class Destination(
    val label: String,
    val filledIcon: ImageVector,
    val outlinedIcon: ImageVector,
) {
    Today("Today", Icons.Filled.Home, Icons.Outlined.Home),
    Lifts("Lifts", Icons.Filled.List, Icons.Outlined.List),
    System("System", Icons.Filled.Settings, Icons.Outlined.Settings),
}

/**
 * DESIGN §9, the phone shell: a floating pill bar with a separate circular action beside it.
 * The bar hides on detail routes; this scaffold has no detail routes yet, so it is always on
 * and the content reserves its height.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiftingShell(
    isDark: Boolean,
    onToggleTheme: () -> Unit,
) {
    var selectedOrdinal by rememberSaveable { mutableIntStateOf(0) }
    val destination = Destination.entries[selectedOrdinal]

    val session = rememberSaveable(saver = SessionSaver) { mutableStateListOf<SessionLift>() }
    var addingLift by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
                    ),
                )
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = Spacing.screenHorizontal, vertical = Spacing.md)
                .padding(
                    bottom = Metrics.navBarHeight + Metrics.navOuterVerticalMargin * 2,
                ),
        ) {
            Box(modifier = Modifier.weight(1f)) {
                when (destination) {
                    Destination.Today -> TodayScreen(
                        session = session,
                        onRequestAddLift = { addingLift = true },
                        onLogSet = { lift -> session.logSet(lift) },
                        modifier = Modifier.fillMaxSize(),
                    )

                    Destination.Lifts -> LiftsScreen(
                        onAddToSession = { lift ->
                            session.add(lift)
                            selectedOrdinal = Destination.Today.ordinal
                        },
                        modifier = Modifier.fillMaxSize(),
                    )

                    Destination.System -> SystemScreen(
                        isDark = isDark,
                        onToggleTheme = onToggleTheme,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }

        NavBar(
            destination = destination,
            addingLift = addingLift,
            onSelect = { selectedOrdinal = it.ordinal },
            onAction = { addingLift = true },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }

    if (addingLift) {
        AppSheet(onDismiss = { addingLift = false }) {
            Text("Add a lift", style = MaterialTheme.typography.titleLarge)
            Column(
                modifier = Modifier.padding(top = Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Metrics.listGap),
            ) {
                Lifts.catalog.forEach { lift ->
                    LiftRow(
                        title = lift.name,
                        supporting = lift.summary,
                        monogram = lift.monogram,
                        onClick = {
                            session.add(lift)
                            addingLift = false
                        },
                    )
                }
            }
        }
    }
}

/**
 * The session survives rotation and process death. Only the lift name and the two counts are
 * stored; the catalog is the source of truth for everything else.
 */
private val SessionSaver = listSaver<MutableList<SessionLift>, Any>(
    save = { list -> list.flatMap { listOf(it.lift.name, it.loggedSets, it.plannedSets) } },
    restore = { flat ->
        mutableStateListOf<SessionLift>().apply {
            flat.chunked(3).forEach { chunk ->
                val lift = Lifts.catalog.firstOrNull { it.name == chunk[0] as String }
                if (lift != null) {
                    add(
                        SessionLift(
                            lift = lift,
                            plannedSets = chunk[2] as Int,
                            loggedSets = chunk[1] as Int,
                        ),
                    )
                }
            }
        }
    },
)

private fun MutableList<SessionLift>.add(lift: Lift) {
    val index = indexOfFirst { it.lift.name == lift.name }
    if (index >= 0) {
        this[index] = this[index].copy(plannedSets = this[index].plannedSets + 5)
    } else {
        add(SessionLift(lift))
    }
}

private fun MutableList<SessionLift>.logSet(lift: Lift) {
    val index = indexOfFirst { it.lift.name == lift.name }
    if (index >= 0) {
        val entry = this[index]
        if (entry.loggedSets < entry.plannedSets) {
            this[index] = entry.copy(loggedSets = entry.loggedSets + 1)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun NavBar(
    destination: Destination,
    addingLift: Boolean,
    onSelect: (Destination) -> Unit,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val actionContainerColor by animateColorAsState(
        targetValue = if (addingLift) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        animationSpec = AppMotion.defaultEffectsSpec<Color>(),
        label = "navActionContainer",
    )
    val actionContentColor by animateColorAsState(
        targetValue = if (addingLift) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = AppMotion.defaultEffectsSpec<Color>(),
        label = "navActionContent",
    )

    // The row is the bar's footprint: the 64dp pill plus the outer margin above and below.
    // The side margins sit on the outermost elements, so the row's box is that footprint.
    Row(
        modifier = modifier
            .wrapContentWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .height(Metrics.navBarHeight + Metrics.navOuterVerticalMargin * 2),
        horizontalArrangement = Arrangement.spacedBy(Metrics.navActionGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainer,
            shadowElevation = Metrics.navShadow,
            modifier = Modifier
                .wrapContentWidth()
                .padding(start = Metrics.navOuterHorizontalMargin),
        ) {
            Row(
                modifier = Modifier
                    .height(Metrics.navBarHeight)
                    .padding(horizontal = Metrics.navPillInnerPadding),
                horizontalArrangement = Arrangement.spacedBy(Metrics.navItemGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Destination.entries.forEach { entry ->
                    NavItem(
                        entry = entry,
                        selected = entry == destination,
                        onClick = { onSelect(entry) },
                    )
                }
            }
        }

        Surface(
            shape = CircleShape,
            color = actionContainerColor,
            shadowElevation = Metrics.navShadow,
            modifier = Modifier.padding(end = Metrics.navOuterHorizontalMargin),
        ) {
            Box(modifier = Modifier.size(Metrics.navBarHeight)) {
                IconButton(onClick = onAction, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add a lift",
                        tint = actionContentColor,
                        modifier = Modifier.size(Metrics.iconSize),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun NavItem(
    entry: Destination,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val indicatorColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0f)
        },
        animationSpec = AppMotion.defaultEffectsSpec<Color>(),
        label = "navIndicator",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = AppMotion.defaultEffectsSpec<Color>(),
        label = "navContent",
    )

    Row(
        modifier = Modifier
            .height(Metrics.navItemSize)
            .clip(CircleShape)
            .background(indicatorColor)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The target is the whole 48dp item; the 16dp padding belongs to its content.
        Row(
            modifier = Modifier.padding(horizontal = Metrics.navItemHorizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnimatedVisibility(
                visible = selected,
                enter = fadeIn() + expandHorizontally(AppSprings.navBarIcon),
                exit = fadeOut() + shrinkHorizontally(AppSprings.navBarIcon),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = entry.filledIcon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(Metrics.denseIconSize),
                    )
                    Spacer(modifier = Modifier.width(Metrics.navIconLabelGap))
                }
            }
            Text(
                text = entry.label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * The shell's full-size surface, for previews. The preview renderer leaves initial focus on
 * the first focusable node and paints its state layer, so this takes that focus and the bar
 * renders in its own colours.
 */
@Composable
private fun PreviewSurface(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .focusable(),
        content = content,
    )
}

@Composable
private fun BarPreview(destination: Destination, addingLift: Boolean) {
    PreviewSurface {
        NavBar(
            destination = destination,
            addingLift = addingLift,
            onSelect = {},
            onAction = {},
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Preview(name = "Nav bar light, Today", showBackground = true)
@Composable
private fun NavBarLightTodayPreview() {
    LiftingHubTheme(darkTheme = false) {
        BarPreview(destination = Destination.Today, addingLift = false)
    }
}

@Preview(name = "Nav bar light, Lifts", showBackground = true)
@Composable
private fun NavBarLightLiftsPreview() {
    LiftingHubTheme(darkTheme = false) {
        BarPreview(destination = Destination.Lifts, addingLift = false)
    }
}

@Preview(name = "Nav bar dark, Today", showBackground = true)
@Composable
private fun NavBarDarkTodayPreview() {
    LiftingHubTheme(darkTheme = true) {
        BarPreview(destination = Destination.Today, addingLift = false)
    }
}

@Preview(name = "Nav bar dark, Lifts", showBackground = true)
@Composable
private fun NavBarDarkLiftsPreview() {
    LiftingHubTheme(darkTheme = true) {
        BarPreview(destination = Destination.Lifts, addingLift = false)
    }
}

@Preview(name = "Nav bar action active", showBackground = true)
@Composable
private fun NavBarActionActivePreview() {
    LiftingHubTheme(darkTheme = false) {
        BarPreview(destination = Destination.Today, addingLift = true)
    }
}

@Preview(name = "Shell light", showBackground = true)
@Composable
private fun ShellLightPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewSurface {
            LiftingShell(isDark = false, onToggleTheme = {})
        }
    }
}
