package com.liftinghub.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.liftinghub.R
import com.liftinghub.ui.haptics.AppHaptic
import com.liftinghub.ui.haptics.LocalAppHaptics
import com.liftinghub.ui.theme.AppMotion
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.Metrics
import com.liftinghub.ui.theme.Spacing
import com.liftinghub.ui.theme.settingsRowCorner

/**
 * DESIGN §11 and §10.1, the settings switch row: [SettingsRow]'s card with a stock switch in its
 * trailing slot, and the whole card as the switch's own target. [first] and [last] are the row's
 * slot in its group, the way [SettingsRow] takes them, so the card rounds a group end and seams
 * where a neighbour follows; held, it rounds every corner and lifts one container step with a
 * click row. The thumb carries the Check/Close glyph DESIGN §10.1 names, and one toggle is one
 * [AppHaptic.Tap], the way a row's click is.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsSwitchRow(
    title: String,
    first: Boolean,
    last: Boolean,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
) {
    val haptics = LocalAppHaptics.current
    // One source, shared with the ripple, so the toggle's own press state paints the held card.
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val topCorner by animateDpAsState(
        targetValue = settingsRowCorner(groupEnd = first, pressed = pressed),
        animationSpec = AppMotion.fastSpatialSpec<Dp>(),
        label = "settingsSwitchRowTopCorner",
    )
    val bottomCorner by animateDpAsState(
        targetValue = settingsRowCorner(groupEnd = last, pressed = pressed),
        animationSpec = AppMotion.fastSpatialSpec<Dp>(),
        label = "settingsSwitchRowBottomCorner",
    )
    val fill by animateColorAsState(
        targetValue = if (pressed) {
            MaterialTheme.colorScheme.surfaceContainerHighest
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        animationSpec = AppMotion.fastSpatialSpec<Color>(),
        label = "settingsSwitchRowFill",
    )
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(
            topStart = topCorner,
            topEnd = topCorner,
            bottomStart = bottomCorner,
            bottomEnd = bottomCorner,
        ),
        color = fill,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = checked,
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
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
            first = true,
            last = true,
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
