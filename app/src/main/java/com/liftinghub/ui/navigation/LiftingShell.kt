package com.liftinghub.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.liftinghub.data.Lift
import com.liftinghub.data.Lifts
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
 * The phone shell: a flat, full-width three-tab bar on the app surface, one tab per
 * [Destination], with a stadium capsule behind the selected icon only.
 *
 * DESIGN §9 still describes the floating pill bar this replaces. That divergence is recorded
 * for the approver; `DESIGN.md` is not edited here.
 */
@Composable
fun LiftingShell(
    isDark: Boolean,
    onToggleTheme: () -> Unit,
) {
    var selectedOrdinal by rememberSaveable { mutableIntStateOf(0) }
    val destination = Destination.entries[selectedOrdinal]

    val session = rememberSaveable(saver = SessionSaver) { mutableStateListOf<SessionLift>() }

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
                .padding(bottom = Metrics.navBarHeight + Spacing.xxs),
        ) {
            Box(modifier = Modifier.weight(1f)) {
                when (destination) {
                    Destination.Today -> TodayScreen(
                        session = session,
                        onRequestAddLift = { selectedOrdinal = Destination.Lifts.ordinal },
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
            modifier = Modifier.align(Alignment.BottomCenter),
        )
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
    modifier: Modifier = Modifier,
) {
    // The bar is the page: full width on `surface`, no fill, no shadow and no margins.
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .height(Metrics.navBarHeight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Destination.entries.forEach { entry ->
            NavTab(
                entry = entry,
                selected = entry == destination,
                onClick = { onSelect(entry) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun NavTab(
    entry: Destination,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val iconColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = AppMotion.defaultEffectsSpec<Color>(),
        label = "navIcon",
    )
    val labelColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = AppMotion.defaultEffectsSpec<Color>(),
        label = "navLabel",
    )
    // One spring fades and scales the capsule where it is. The capsule box is always in the
    // layout, so the selection never shifts the icon or the label.
    val capsuleProgress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = AppSprings.navBar,
        label = "navCapsule",
    )

    Column(
        modifier = modifier.selectable(
            selected = selected,
            onClick = onClick,
            role = Role.Tab,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            space = Metrics.navIconLabelGap,
            alignment = Alignment.CenterVertically,
        ),
    ) {
        Box(
            modifier = Modifier.size(Metrics.navCapsuleWidth, Metrics.navCapsuleHeight),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        alpha = capsuleProgress
                        scaleX = capsuleProgress
                        scaleY = capsuleProgress
                    }
                    .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
            )
            Icon(
                imageVector = if (selected) entry.filledIcon else entry.outlinedIcon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(Metrics.iconSize),
            )
        }
        Text(
            text = entry.label,
            style = MaterialTheme.typography.labelLarge,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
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
private fun BarPreview(destination: Destination) {
    PreviewSurface {
        NavBar(
            destination = destination,
            onSelect = {},
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Preview(name = "Nav bar light, Today", showBackground = true)
@Composable
private fun NavBarLightTodayPreview() {
    LiftingHubTheme(darkTheme = false) {
        BarPreview(destination = Destination.Today)
    }
}

@Preview(name = "Nav bar light, Lifts", showBackground = true)
@Composable
private fun NavBarLightLiftsPreview() {
    LiftingHubTheme(darkTheme = false) {
        BarPreview(destination = Destination.Lifts)
    }
}

@Preview(name = "Nav bar light, System", showBackground = true)
@Composable
private fun NavBarLightSystemPreview() {
    LiftingHubTheme(darkTheme = false) {
        BarPreview(destination = Destination.System)
    }
}

@Preview(name = "Nav bar dark, Today", showBackground = true)
@Composable
private fun NavBarDarkTodayPreview() {
    LiftingHubTheme(darkTheme = true) {
        BarPreview(destination = Destination.Today)
    }
}

@Preview(name = "Nav bar dark, Lifts", showBackground = true)
@Composable
private fun NavBarDarkLiftsPreview() {
    LiftingHubTheme(darkTheme = true) {
        BarPreview(destination = Destination.Lifts)
    }
}

@Preview(name = "Nav bar dark, System", showBackground = true)
@Composable
private fun NavBarDarkSystemPreview() {
    LiftingHubTheme(darkTheme = true) {
        BarPreview(destination = Destination.System)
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
