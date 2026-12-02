package com.liftinghub.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.liftinghub.data.Lift
import com.liftinghub.data.Lifts
import com.liftinghub.ui.components.AppSheet
import com.liftinghub.ui.components.LiftRow
import com.liftinghub.ui.screens.LiftsScreen
import com.liftinghub.ui.screens.SessionLift
import com.liftinghub.ui.screens.SystemScreen
import com.liftinghub.ui.screens.TodayScreen
import com.liftinghub.ui.theme.AppSprings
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
                .padding(horizontal = Spacing.screenHorizontal, vertical = Spacing.md)
                .padding(bottom = Metrics.navBarHeight + Metrics.navVerticalPadding),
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
            onSelect = { selectedOrdinal = it.ordinal },
            onAction = { addingLift = true },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = Spacing.sm),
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

@Composable
private fun NavBar(
    destination: Destination,
    onSelect: (Destination) -> Unit,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Metrics.navActionGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainer,
            shadowElevation = Metrics.navShadow,
        ) {
            Row(
                modifier = Modifier
                    .height(Metrics.navBarHeight)
                    .padding(
                        horizontal = Metrics.navHorizontalPadding,
                        vertical = Metrics.navVerticalPadding,
                    ),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xxs),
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
            color = MaterialTheme.colorScheme.surfaceContainer,
            shadowElevation = Metrics.navShadow,
        ) {
            Box(modifier = Modifier.size(Metrics.navBarHeight)) {
                IconButton(onClick = onAction, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add a lift",
                        modifier = Modifier.size(Metrics.iconSize),
                    )
                }
            }
        }
    }
}

@Composable
private fun NavItem(
    entry: Destination,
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
        modifier = Modifier.height(Metrics.navItemSize),
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .clickable(onClick = onClick)
                .padding(horizontal = Metrics.navItemHorizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.xxs),
        ) {
            AnimatedVisibility(
                visible = selected,
                enter = fadeIn() + expandHorizontally(AppSprings.navBarIcon),
                exit = fadeOut() + shrinkHorizontally(AppSprings.navBarIcon),
            ) {
                Icon(
                    imageVector = entry.filledIcon,
                    contentDescription = null,
                    modifier = Modifier.size(Metrics.denseIconSize),
                )
            }
            Text(
                text = entry.label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}
