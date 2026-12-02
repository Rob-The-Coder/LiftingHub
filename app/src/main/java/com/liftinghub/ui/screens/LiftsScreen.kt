package com.liftinghub.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.liftinghub.R
import com.liftinghub.data.Lift
import com.liftinghub.data.Lifts
import com.liftinghub.ui.components.AppSheet
import com.liftinghub.ui.components.LiftTile
import com.liftinghub.ui.theme.Metrics
import com.liftinghub.ui.theme.Spacing

/**
 * DESIGN §11, the library: grid tiles with a caption stack, a sheet on tap. The catalog is
 * the sport's own set of lifts, so nothing here is sample content.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiftsScreen(
    onAddToSession: (Lift) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedIndex by rememberSaveable { mutableIntStateOf(-1) }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Metrics.listGap),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
            Text(stringResource(R.string.nav_exercises), style = MaterialTheme.typography.titleLarge)
            Text(
                "${Lifts.catalog.size} lifts, tap one for what it is.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Lifts.catalog.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Metrics.gridGap)) {
                row.forEach { lift ->
                    LiftTile(
                        title = lift.name,
                        supporting = lift.kind,
                        monogram = lift.monogram,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedIndex = Lifts.catalog.indexOf(lift) },
                    )
                }
                repeat(3 - row.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }

    val selected = Lifts.catalog.getOrNull(selectedIndex)
    if (selected != null) {
        AppSheet(onDismiss = { selectedIndex = -1 }) {
            Text(selected.name, style = MaterialTheme.typography.headlineSmall)
            Text(
                selected.summary,
                modifier = Modifier.padding(top = Spacing.xs),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = {
                    onAddToSession(selected)
                    selectedIndex = -1
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Spacing.md),
            ) {
                Text("Add to today")
            }
        }
    }
}
