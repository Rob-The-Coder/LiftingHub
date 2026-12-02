package com.liftinghub.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.liftinghub.data.Lift
import com.liftinghub.ui.components.LiftRow
import com.liftinghub.ui.components.SectionLabel
import com.liftinghub.ui.components.SetProgress
import com.liftinghub.ui.theme.Metrics
import com.liftinghub.ui.theme.Spacing

/**
 * A session entry. The planned count is a starting default the user owns; logging increments
 * what happened and nothing here is a prescription.
 */
data class SessionLift(
    val lift: Lift,
    val plannedSets: Int = 5,
    val loggedSets: Int = 0,
)

/**
 * DESIGN §11, the primary action surface. One accent region holding one display figure and one
 * `primary` control; everything else stays calm. The empty state says what to do next instead
 * of showing a blank column.
 */
@Composable
fun TodayScreen(
    session: List<SessionLift>,
    onRequestAddLift: () -> Unit,
    onLogSet: (Lift) -> Unit,
    modifier: Modifier = Modifier,
) {
    val current = session.firstOrNull { it.loggedSets < it.plannedSets }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
            Text("Today", style = MaterialTheme.typography.titleLarge)
            Text(
                when (session.size) {
                    0 -> "Nothing logged yet."
                    1 -> "One lift in this session."
                    else -> "${session.size} lifts in this session."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (session.isEmpty()) {
            EmptyAccent(onRequestAddLift = onRequestAddLift)
        } else {
            current?.let { entry ->
                AccentSession(entry = entry, onLogSet = { onLogSet(entry.lift) })
            }

            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                SectionLabel("In this session")
                Text(
                    "Tap a lift to log its next set.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(verticalArrangement = Arrangement.spacedBy(Metrics.listGap)) {
                    session.forEach { entry ->
                        LiftRow(
                            title = entry.lift.name,
                            supporting = "${entry.loggedSets} of ${entry.plannedSets} sets",
                            monogram = entry.lift.monogram,
                            active = entry == current,
                            onClick = { onLogSet(entry.lift) },
                        )
                    }
                }
                Text(
                    text = "Add another lift",
                    modifier = Modifier
                        .clickable(role = Role.Button, onClick = onRequestAddLift)
                        .padding(vertical = Spacing.xs),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun EmptyAccent(onRequestAddLift: () -> Unit) {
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
                "Session",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                "Nothing planned yet",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                "Add a lift, then log sets as you take them.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Button(onClick = onRequestAddLift) {
                Text("Add a lift")
            }
        }
    }
}

@Composable
private fun AccentSession(entry: SessionLift, onLogSet: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Column(
            modifier = Modifier.padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                Text(
                    "Now lifting",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    entry.lift.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                Text(
                    "${entry.loggedSets}",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    "of ${entry.plannedSets} sets",
                    modifier = Modifier.padding(bottom = Spacing.xs),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }

            SetProgress(
                progress = entry.loggedSets.toFloat() / entry.plannedSets,
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.30f),
            )

            Button(onClick = onLogSet) {
                Text("Log set ${entry.loggedSets + 1}")
            }
        }
    }
}
