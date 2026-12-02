package com.liftinghub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.liftinghub.R
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.Spacing

/**
 * A placeholder for training plans: the heading and one honest line saying it is not built.
 * The real screen gets its own backlog item.
 */
@Composable
fun PlanScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
    ) {
        Text(
            stringResource(R.string.nav_plan),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            stringResource(R.string.plan_not_built),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** The page the shell shows, so an empty screen is judged on the scheme's surface. */
@Composable
private fun PreviewPage(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = Spacing.screenHorizontal, vertical = Spacing.md),
    ) {
        content()
    }
}

@Preview(name = "Plan light", showBackground = true)
@Composable
private fun PlanScreenLightPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            PlanScreen()
        }
    }
}

@Preview(name = "Plan dark", showBackground = true)
@Composable
private fun PlanScreenDarkPreview() {
    LiftingHubTheme(darkTheme = true) {
        PreviewPage {
            PlanScreen()
        }
    }
}
