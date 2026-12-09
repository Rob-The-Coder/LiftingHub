package com.liftinghub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.liftinghub.ui.haptics.AppHaptic
import com.liftinghub.ui.haptics.LocalAppHaptics
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.Metrics
import com.liftinghub.ui.theme.Spacing

/**
 * DESIGN §11, the person row: one 20dp card on `surfaceContainer`, [Metrics.personRowMinHeight]
 * tall, with an [avatar] slot, a name over a role and a trailing chevron. A non-null [onClick]
 * makes the whole row the target and gives it the selection tick; otherwise the row is a plain,
 * non-clickable surface.
 *
 * It is a sibling of [SettingsRow], not a generalisation of it: this row holds a 60dp avatar where
 * a settings row keeps a 32dp icon box, so widening the shared row would leave every settings glyph
 * in an avatar-sized hole.
 */
@Composable
fun PersonRow(
    name: String,
    role: String,
    modifier: Modifier = Modifier,
    avatar: @Composable () -> Unit,
    onClick: (() -> Unit)? = null,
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
                .then(
                    if (onClick == null) {
                        Modifier
                    } else {
                        Modifier.clickable(role = Role.Button) {
                            haptics.perform(AppHaptic.Tap)
                            onClick()
                        }
                    },
                )
                .heightIn(min = Metrics.personRowMinHeight)
                .padding(
                    horizontal = Metrics.settingsRowHorizontal,
                    vertical = Metrics.personRowVertical,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            avatar()
            Spacer(Modifier.width(Spacing.sm))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = role,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(Spacing.sm))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(Metrics.iconSize),
            )
        }
    }
}

/** A stand-in for a person's picture: the 60dp slot on `surfaceContainerHigh` with the person glyph. */
@Composable
private fun PreviewAvatar() {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.size(Metrics.personAvatarSize),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Outlined.AccountCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(Metrics.iconSize),
            )
        }
    }
}

/** The row on the page surface, 16dp in from the edges, so it is judged where it ships. */
@Composable
private fun PersonRowPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = Spacing.screenHorizontal),
    ) {
        PersonRow(
            name = "Rob-The-Coder",
            role = "Creator of LiftingHub",
            avatar = { PreviewAvatar() },
        )
    }
}

@Preview(name = "Person row light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun PersonRowLightPreview() {
    LiftingHubTheme(darkTheme = false) {
        PersonRowPreview()
    }
}

@Preview(name = "Person row dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun PersonRowDarkPreview() {
    LiftingHubTheme(darkTheme = true) {
        PersonRowPreview()
    }
}
