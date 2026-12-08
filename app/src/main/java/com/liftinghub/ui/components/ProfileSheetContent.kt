package com.liftinghub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.liftinghub.R
import com.liftinghub.ui.theme.AppShapes
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.Metrics
import com.liftinghub.ui.theme.Spacing

/**
 * The profile card's content: an account header card, the two rows that will route to their
 * screens, and the app's name, version and licence. Every control is inert this pass — the
 * card opens to be read, and [ProfileCardDialog] owns dismissing it.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ProfileSheetContent(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        HeaderCard()
        Spacer(Modifier.height(Spacing.sm))
        ProfileRow(label = stringResource(R.string.profile_statistics)) {
            Icon(
                painter = painterResource(R.drawable.ic_stats_outlined),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(Metrics.iconSize),
            )
        }
        Spacer(Modifier.height(Spacing.sm))
        ProfileRow(label = stringResource(R.string.profile_settings)) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(Metrics.iconSize),
            )
        }
        Spacer(Modifier.height(Spacing.md))
        Footer()
    }
}

/**
 * DESIGN §2.2: the rosette is the sheet's one saturated accent, so every other surface here
 * stays on `surfaceContainerHigh`.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HeaderCard() {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(Metrics.profileBadgeSize)
                    .clip(MaterialShapes.Cookie12Sided.toShape())
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.AccountCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(Metrics.profileBadgeGlyph),
                )
            }
            Spacer(Modifier.width(Spacing.sm))
            Text(
                text = stringResource(R.string.profile_sign_in),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/** One inert row: the card's fill and shape carry it, and there is nothing to press yet. */
@Composable
private fun ProfileRow(label: String, icon: @Composable () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Metrics.profileRowMinHeight),
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = Metrics.profileRowHorizontal,
                vertical = Spacing.sm,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            icon()
            Spacer(Modifier.width(Spacing.sm))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/**
 * The version comes from the package manager: `buildConfig` is off, and a hardcoded number would
 * go stale. A missing version leaves the app name alone.
 */
@Composable
private fun Footer() {
    val context = LocalContext.current
    val appName = stringResource(R.string.app_name)
    val versionName = remember(context) {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = if (versionName == null) appName else "$appName ($versionName)",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(R.string.profile_licence),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * The card's dialog: full screen, so the page and nav bar stay visible and dimmed on all four
 * sides. The dim layer is the only thing that dismisses on a tap; the card swallows its own.
 */
@Composable
fun ProfileCardDialog(onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = true,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(onDismiss) { detectTapGestures { onDismiss() } },
            contentAlignment = Alignment.Center,
        ) {
            ProfileCard()
        }
    }
}

/**
 * DESIGN §7: the card is a `surface` sheet on the 8dp floating shadow, not a second tier; the
 * page and the card share `surface`, so the shadow and the dim are what separate them.
 */
@Composable
private fun ProfileCard(modifier: Modifier = Modifier) {
    Surface(
        shape = AppShapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = Metrics.pillShadow,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.sm)
            .pointerInput(Unit) { detectTapGestures { } },
    ) {
        ProfileSheetContent(modifier = Modifier.padding(Spacing.sm))
    }
}

/** The card on the dimmed page, without a dialog window around it. */
@Composable
private fun ProfileCardPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = Metrics.dialogScrimAlpha)),
        )
        ProfileCard()
    }
}

@Preview(name = "Profile card light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun ProfileCardLightPreview() {
    LiftingHubTheme(darkTheme = false) {
        ProfileCardPreview()
    }
}

@Preview(name = "Profile card dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun ProfileCardDarkPreview() {
    LiftingHubTheme(darkTheme = true) {
        ProfileCardPreview()
    }
}
