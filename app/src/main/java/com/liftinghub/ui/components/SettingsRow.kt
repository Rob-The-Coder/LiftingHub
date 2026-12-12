package com.liftinghub.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
 * DESIGN §11, the settings row: one card of a segmented group on `surfaceContainer`,
 * [Metrics.settingsRowMinHeight] tall, with an optional leading glyph, a title, an optional
 * description and an optional trailing slot. [first] and [last] are the row's slot in its group —
 * the group's own `Arrangement.spacedBy(Spacing.xxs)` carries the 4dp rhythm — so the card rounds
 * a group end and seams where a neighbour follows. A non-null [onClick] makes the whole row the
 * target and gives it the selection tick; held, it rounds every corner and lifts one container
 * step. Otherwise the row is a plain, non-clickable surface at its slot's shape.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsRow(
    title: String,
    first: Boolean,
    last: Boolean,
    modifier: Modifier = Modifier,
    description: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val haptics = LocalAppHaptics.current
    // One source, shared with the ripple, so the press the finger paints is the press the card
    // reads: DESIGN §3's held morph rides the indicator's own state.
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val topCorner by animateDpAsState(
        targetValue = settingsRowCorner(groupEnd = first, pressed = pressed),
        animationSpec = AppMotion.fastSpatialSpec<Dp>(),
        label = "settingsRowTopCorner",
    )
    val bottomCorner by animateDpAsState(
        targetValue = settingsRowCorner(groupEnd = last, pressed = pressed),
        animationSpec = AppMotion.fastSpatialSpec<Dp>(),
        label = "settingsRowBottomCorner",
    )
    val fill by animateColorAsState(
        targetValue = if (pressed) {
            MaterialTheme.colorScheme.surfaceContainerHighest
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        animationSpec = AppMotion.fastSpatialSpec<Color>(),
        label = "settingsRowFill",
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
                .then(
                    if (onClick == null) {
                        Modifier
                    } else {
                        Modifier.clickable(
                            interactionSource = interactionSource,
                            indication = LocalIndication.current,
                            role = Role.Button,
                        ) {
                            haptics.perform(AppHaptic.Tap)
                            onClick()
                        }
                    },
                )
                .heightIn(min = Metrics.settingsRowMinHeight)
                .padding(
                    horizontal = Metrics.settingsRowHorizontal,
                    vertical = Spacing.xs,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                Box(
                    modifier = Modifier.size(Metrics.settingsRowIconBox),
                    contentAlignment = Alignment.Center,
                ) {
                    leading()
                }
                Spacer(Modifier.width(Spacing.sm))
            }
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
            if (trailing != null) {
                Spacer(Modifier.width(Spacing.sm))
                trailing()
            }
        }
    }
}

/** Three rows of one group on the page surface, 4dp apart, so the slots' corners read. */
@Composable
private fun SettingsRowGroupPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = Spacing.screenHorizontal),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
            SettingsRow(
                title = stringResource(R.string.settings_appearance),
                description = stringResource(R.string.settings_appearance_detail),
                first = true,
                last = false,
                onClick = {},
            )
            SettingsRow(
                title = stringResource(R.string.settings_updates),
                description = stringResource(R.string.settings_updates_detail),
                first = false,
                last = false,
                onClick = {},
            )
            SettingsRow(
                title = stringResource(R.string.settings_info),
                description = stringResource(R.string.settings_info_detail),
                first = false,
                last = true,
                onClick = {},
            )
        }
    }
}

@Preview(name = "Settings row group light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun SettingsRowGroupLightPreview() {
    LiftingHubTheme(darkTheme = false) {
        SettingsRowGroupPreview()
    }
}
