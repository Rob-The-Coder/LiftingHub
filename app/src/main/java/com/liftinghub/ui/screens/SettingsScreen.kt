package com.liftinghub.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.liftinghub.R
import com.liftinghub.ui.components.DetailHeader
import com.liftinghub.ui.components.SectionLabel
import com.liftinghub.ui.components.SettingsRow
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.Metrics
import com.liftinghub.ui.theme.Spacing

/**
 * DESIGN §11, the settings hub. The detail header carries the title and the way back, then the
 * section labels and their rows scroll under it. No search field until the hub has rows to search.
 */
@Composable
fun SettingsScreen(
    onOpenAppearance: () -> Unit,
    onOpenInfo: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        DetailHeader(title = stringResource(R.string.settings_title), onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.screenHorizontal)
                .padding(top = Spacing.md),
        ) {
            SectionLabel(stringResource(R.string.settings_interface))
            Spacer(Modifier.height(Metrics.settingsHeaderGap))
            SettingsRow(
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
                trailing = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(Metrics.iconSize),
                    )
                },
                onClick = onOpenAppearance,
            )
            Spacer(Modifier.height(Spacing.md))
            SectionLabel(stringResource(R.string.settings_application))
            Spacer(Modifier.height(Metrics.settingsHeaderGap))
            SettingsRow(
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
                trailing = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(Metrics.iconSize),
                    )
                },
                onClick = onOpenInfo,
            )
        }
    }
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
            SettingsScreen(onOpenAppearance = {}, onOpenInfo = {}, onBack = {})
        }
    }
}

@Preview(name = "Settings dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun SettingsScreenDarkPreview() {
    LiftingHubTheme(darkTheme = true) {
        PreviewPage {
            SettingsScreen(onOpenAppearance = {}, onOpenInfo = {}, onBack = {})
        }
    }
}
