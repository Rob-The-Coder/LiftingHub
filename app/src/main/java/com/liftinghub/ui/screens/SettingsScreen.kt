package com.liftinghub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.liftinghub.R
import com.liftinghub.ui.components.DetailHeader
import com.liftinghub.ui.components.SectionLabel
import com.liftinghub.ui.components.SettingsRow
import com.liftinghub.ui.components.SettingsSearchField
import com.liftinghub.ui.components.detailHeaderPageInset
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.Metrics
import com.liftinghub.ui.theme.Spacing
import com.liftinghub.ui.update.UpdateState

/**
 * DESIGN §11, the settings hub. The detail header carries the title and the way back, then the
 * search field and the section labels and their rows scroll under it. The query is hoisted: the
 * screen renders [query] and reports through [onQueryChange], and one case-insensitive substring
 * match filters both sections, their labels included. The App update row's [updateDescription] is
 * handed in already joined, so the hub never maps the check's state itself.
 */
@Composable
fun SettingsScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    updateDescription: String,
    onOpenAppearance: () -> Unit,
    onOpenUpdates: () -> Unit,
    onOpenInfo: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    // The bar is the screen's first child, so a screen reader reaches Back and the title before
    // the page. The page takes the height the bar leaves and hands the bar's shrink back as its
    // own top inset, so its rows still track the finger once per dp scrolled, and the bar is
    // never painted or tapped over.
    val pageInset = detailHeaderPageInset(scrollState)
    Column(modifier = modifier.fillMaxSize()) {
        DetailHeader(
            title = stringResource(R.string.settings_title),
            scrollState = scrollState,
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = Spacing.screenHorizontal)
                .padding(top = Spacing.md + pageInset),
        ) {
            SettingsSearchField(query = query, onQueryChange = onQueryChange)
            Spacer(Modifier.height(Spacing.md))
            val groups = listOf(
                SettingsGroup(
                    label = stringResource(R.string.settings_interface),
                    rows = listOf(
                        SettingsItem(
                            title = stringResource(R.string.settings_appearance),
                            description = stringResource(R.string.settings_appearance_detail),
                            leading = {
                                Icon(
                                    painter = painterResource(R.drawable.ic_appearance_outlined),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(Metrics.iconSize),
                                )
                            },
                            trailing = { SettingsChevron() },
                            onClick = onOpenAppearance,
                        ),
                    ),
                ),
                SettingsGroup(
                    label = stringResource(R.string.settings_application),
                    rows = listOf(
                        SettingsItem(
                            title = stringResource(R.string.settings_updates),
                            description = updateDescription,
                            leading = {
                                Icon(
                                    painter = painterResource(R.drawable.ic_update_outlined),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(Metrics.iconSize),
                                )
                            },
                            trailing = { SettingsChevron() },
                            onClick = onOpenUpdates,
                        ),
                        SettingsItem(
                            title = stringResource(R.string.settings_info),
                            description = stringResource(R.string.settings_info_detail),
                            leading = {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(Metrics.iconSize),
                                )
                            },
                            trailing = { SettingsChevron() },
                            onClick = onOpenInfo,
                        ),
                    ),
                ),
            )
            val visible = groups.mapNotNull { it.filtered(query) }
            if (visible.isEmpty()) {
                Text(
                    text = stringResource(R.string.settings_search_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                visible.forEachIndexed { index, group ->
                    if (index > 0) {
                        Spacer(Modifier.height(Spacing.md))
                    }
                    SectionLabel(group.label)
                    Spacer(Modifier.height(Metrics.settingsHeaderGap))
                    // The rhythm and the slots come from the rows actually rendered, so a query
                    // that drops rows still paints its group's ends round.
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                        group.rows.forEachIndexed { rowIndex, item ->
                            SettingsRow(
                                title = item.title,
                                first = rowIndex == 0,
                                last = rowIndex == group.rows.lastIndex,
                                description = item.description,
                                leading = item.leading,
                                trailing = item.trailing,
                                onClick = item.onClick,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** One row of a group: its text and its slots, so a filtered page paints the row unchanged. */
private class SettingsItem(
    val title: String,
    val description: String,
    val leading: @Composable () -> Unit,
    val trailing: @Composable () -> Unit,
    val onClick: () -> Unit,
)

/** One section of the hub: its label and the rows one query filters. */
private class SettingsGroup(
    val label: String,
    val rows: List<SettingsItem>,
)

/**
 * The group as [query] leaves it, or null when it does not draw: a group whose own label contains
 * the query keeps every row, otherwise only the rows whose title or description contains it.
 */
private fun SettingsGroup.filtered(query: String): SettingsGroup? {
    if (query.isBlank() || label.contains(query, ignoreCase = true)) return this
    val matches = rows.filter { it.matches(query) }
    return if (matches.isEmpty()) null else SettingsGroup(label, matches)
}

private fun SettingsItem.matches(query: String): Boolean =
    title.contains(query, ignoreCase = true) || description.contains(query, ignoreCase = true)

/** The row cards' shared trailing chevron. */
@Composable
private fun SettingsChevron() {
    Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(Metrics.iconSize),
    )
}

/** The screen on the scheme surface, so the preview is judged on the real page. */
@Composable
private fun PreviewPage(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        content()
    }
}

@Preview(name = "Settings light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun SettingsScreenLightPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            SettingsScreen(
                query = "",
                onQueryChange = {},
                updateDescription = stringResource(R.string.settings_updates_detail),
                onOpenAppearance = {},
                onOpenUpdates = {},
                onOpenInfo = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Settings dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun SettingsScreenDarkPreview() {
    LiftingHubTheme(darkTheme = true) {
        PreviewPage {
            SettingsScreen(
                query = "",
                onQueryChange = {},
                updateDescription = stringResource(R.string.settings_updates_detail),
                onOpenAppearance = {},
                onOpenUpdates = {},
                onOpenInfo = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Settings pending prerelease light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun SettingsScreenPendingPrereleaseLightPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            SettingsScreen(
                query = "",
                onQueryChange = {},
                updateDescription = updateStatusDescription(
                    UpdateState.Available("Dev build", prerelease = true),
                    "0.1.0",
                ),
                onOpenAppearance = {},
                onOpenUpdates = {},
                onOpenInfo = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Settings pending prerelease dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun SettingsScreenPendingPrereleaseDarkPreview() {
    LiftingHubTheme(darkTheme = true) {
        PreviewPage {
            SettingsScreen(
                query = "",
                onQueryChange = {},
                updateDescription = updateStatusDescription(
                    UpdateState.Available("Dev build", prerelease = true),
                    "0.1.0",
                ),
                onOpenAppearance = {},
                onOpenUpdates = {},
                onOpenInfo = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Settings filtered", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun SettingsScreenFilteredPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            SettingsScreen(
                query = "info",
                onQueryChange = {},
                updateDescription = stringResource(R.string.settings_updates_detail),
                onOpenAppearance = {},
                onOpenUpdates = {},
                onOpenInfo = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Settings no matches", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun SettingsScreenNoMatchesPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            SettingsScreen(
                query = "zzz",
                onQueryChange = {},
                updateDescription = stringResource(R.string.settings_updates_detail),
                onOpenAppearance = {},
                onOpenUpdates = {},
                onOpenInfo = {},
                onBack = {},
            )
        }
    }
}
