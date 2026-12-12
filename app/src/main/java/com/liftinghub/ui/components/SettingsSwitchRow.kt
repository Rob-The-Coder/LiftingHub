package com.liftinghub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.liftinghub.R
import com.liftinghub.ui.haptics.AppHaptic
import com.liftinghub.ui.haptics.LocalAppHaptics
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.Metrics
import com.liftinghub.ui.theme.Spacing

/**
 * DESIGN §11 and §10.1, the settings switch row: [SettingsRow]'s card with a stock switch in its
 * trailing slot, and the whole card as the switch's own target. The thumb carries the Check/Close
 * glyph DESIGN §10.1 names, and one toggle is one [AppHaptic.Tap], the way a row's click is.
 */
@Composable
fun SettingsSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
) {
    val haptics = LocalAppHaptics.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = checked,
                    onValueChange = { value ->
                        haptics.perform(AppHaptic.Tap)
                        onCheckedChange(value)
                    },
                    role = Role.Switch,
                )
                .heightIn(min = Metrics.settingsRowMinHeight)
                .padding(
                    horizontal = Metrics.settingsRowHorizontal,
                    vertical = Spacing.xs,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (description != null) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.width(Spacing.sm))
            Switch(
                checked = checked,
                onCheckedChange = null,
                thumbContent = {
                    Icon(
                        imageVector = if (checked) Icons.Filled.Check else Icons.Filled.Close,
                        contentDescription = null,
                        modifier = Modifier.size(SwitchDefaults.IconSize),
                    )
                },
            )
        }
    }
}

/** The row on the page surface, 16dp in from the edges, so it is judged where it ships. */
@Composable
private fun SettingsSwitchRowPreview(checked: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = Spacing.screenHorizontal),
    ) {
        SettingsSwitchRow(
            title = stringResource(R.string.updates_auto_check),
            description = stringResource(R.string.updates_auto_check_detail),
            checked = checked,
            onCheckedChange = {},
        )
    }
}

@Preview(name = "Switch row on light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun SettingsSwitchRowOnPreview() {
    LiftingHubTheme(darkTheme = false) {
        SettingsSwitchRowPreview(checked = true)
    }
}

@Preview(name = "Switch row off dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun SettingsSwitchRowOffPreview() {
    LiftingHubTheme(darkTheme = true) {
        SettingsSwitchRowPreview(checked = false)
    }
}
