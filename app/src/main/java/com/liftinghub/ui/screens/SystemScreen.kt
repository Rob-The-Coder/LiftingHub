package com.liftinghub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import com.liftinghub.ui.components.AppSheet
import com.liftinghub.ui.components.ConnectedActionGroup
import com.liftinghub.ui.components.LiftRow
import com.liftinghub.ui.components.LiftTile
import com.liftinghub.ui.components.PeerAction
import com.liftinghub.ui.components.SectionLabel
import com.liftinghub.ui.components.SetProgress
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.Metrics
import com.liftinghub.ui.theme.Spacing

/**
 * DESIGN §0 step 2, the kitchen sink. Every primitive in every state it has, next to the token
 * layer, in both themes. This is the only place the system is judged in isolation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SystemScreen(
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var rowActive by remember { mutableStateOf(false) }
    var setsLogged by remember { mutableIntStateOf(3) }
    var sheetOpen by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Header()
        AccentRegion()
        PrimitiveShowcase(
            rowActive = rowActive,
            onToggleRow = { rowActive = !rowActive },
            setsLogged = setsLogged,
            onSets = { setsLogged = it },
            onOpenSheet = { sheetOpen = true },
        )
        TypeScale()
        ShapeScale()
        Controls(isDark = isDark, onToggleTheme = onToggleTheme)
    }

    if (sheetOpen) {
        AppSheet(onDismiss = { sheetOpen = false }) {
            Text("Sheet", style = MaterialTheme.typography.titleLarge)
            Text(
                "32dp top corners, surfaceContainerLow, no tonal elevation, 24dp content padding.",
                modifier = Modifier.padding(top = Spacing.xs),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                "No close button: drag, scrim, back.",
                modifier = Modifier.padding(top = Spacing.sm),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Header() {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
        Text("LiftingHub", style = MaterialTheme.typography.titleLarge)
        Text(
            "Design system preview",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            "The five primitives, then the token layer.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** The one accent region on this screen, DESIGN §2.2. */
@Composable
private fun AccentRegion() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Column(
            modifier = Modifier.padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            Text(
                "Type contrast",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                "1.35x",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                "The minimum ratio between adjacent type levels.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Composable
private fun PrimitiveShowcase(
    rowActive: Boolean,
    onToggleRow: () -> Unit,
    setsLogged: Int,
    onSets: (Int) -> Unit,
    onOpenSheet: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        SectionLabel("Card row")
        LiftRow(
            title = "Snatch",
            supporting = if (rowActive) "Active: marker is a circle" else "Tap to change the marker",
            monogram = "SN",
            active = rowActive,
            onClick = onToggleRow,
        )

        SectionLabel("Grid tile")
        Row(horizontalArrangement = Arrangement.spacedBy(Metrics.gridGap)) {
            LiftTile(
                title = "Snatch",
                supporting = "SN",
                monogram = "SN",
                modifier = Modifier.width(Metrics.tileWidth),
                onClick = onOpenSheet,
            )
            LiftTile(
                title = "Clean and jerk",
                supporting = "CJ",
                monogram = "CJ",
                modifier = Modifier.width(Metrics.tileWidth),
                onClick = onOpenSheet,
            )
        }

        SectionLabel("Connected action group")
        ConnectedActionGroup(
            actions = listOf(
                PeerAction(label = "One less", onClick = { onSets((setsLogged - 1).coerceAtLeast(0)) }),
                PeerAction(
                    label = "One more",
                    onClick = { onSets((setsLogged + 1).coerceAtMost(5)) },
                    emphasized = true,
                ),
            ),
        )

        SectionLabel("Wavy progress")
        SetProgress(
            progress = setsLogged / 5f,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            "$setsLogged of 5 sets",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        SectionLabel("Sheet")
        Button(onClick = onOpenSheet) {
            Text("Open the sheet")
        }
    }
}

@Composable
private fun TypeScale() {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        SectionLabel("Type scale")
        Sample("Snatch", "displaySmall, 36sp", MaterialTheme.typography.displaySmall)
        Sample("Clean and jerk", "headlineSmall, 24sp", MaterialTheme.typography.headlineSmall)
        Sample("Back squat", "titleLarge, 22sp", MaterialTheme.typography.titleLarge)
        Sample("Five sets of three at 80 percent", "bodyLarge, 16sp", MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun Sample(text: String, caption: String, style: TextStyle) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
        Text(text, style = style)
        Text(
            caption,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** The 16 to 32dp radius scale, DESIGN §3. Nothing in this app has a smaller corner. */
@Composable
private fun ShapeScale() {
    val shapes = with(MaterialTheme.shapes) {
        listOf(extraSmall, small, medium, large, extraLarge)
    }

    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        SectionLabel("Shape scale")
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            shapes.forEach { shape ->
                Box(
                    modifier = Modifier
                        .size(Spacing.xl)
                        .background(MaterialTheme.colorScheme.secondaryContainer, shape),
                )
            }
        }
        Text(
            "16 / 20 / 24 / 28 / 32dp",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun Controls(isDark: Boolean, onToggleTheme: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        SectionLabel("Controls")
        Button(onClick = onToggleTheme) {
            Text(if (isDark) "Use light theme" else "Use dark theme")
        }
        Text(
            "Overrides the system setting for this session.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(name = "System light", showBackground = true)
@Composable
private fun SystemScreenLightPreview() {
    LiftingHubTheme(darkTheme = false) {
        SystemScreen(isDark = false, onToggleTheme = {})
    }
}

@Preview(name = "System dark", showBackground = true)
@Composable
private fun SystemScreenDarkPreview() {
    LiftingHubTheme(darkTheme = true) {
        SystemScreen(isDark = true, onToggleTheme = {})
    }
}
