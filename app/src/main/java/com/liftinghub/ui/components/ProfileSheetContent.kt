package com.liftinghub.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.liftinghub.R
import com.liftinghub.ui.haptics.AppHaptic
import com.liftinghub.ui.haptics.LocalAppHaptics
import com.liftinghub.ui.theme.AppMotion
import com.liftinghub.ui.theme.AppShapes
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.Metrics
import com.liftinghub.ui.theme.Spacing
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * The profile card's content: an account header card, the two rows, and the app's name,
 * version and licence. The Settings row opens the settings hub; the sign-in header and the
 * Statistics row are still inert. [ProfileCardDialog] owns dismissing the card. The card
 * fades and scales in as one piece, the header, both rows and the footer rise in a 70ms
 * stagger, and the medallion twists upright as it grows. Its exit is that entrance read
 * backwards: the card fades out and shrinks back to [Metrics.dialogEnterScale] before the
 * dialog goes.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ProfileSheetContent(
    modifier: Modifier = Modifier,
    onOpenSettings: () -> Unit = {},
) {
    Column(modifier = modifier) {
        HeaderCard(modifier = Modifier.expressiveEntrance(index = 0))
        Spacer(Modifier.height(Spacing.sm))
        ProfileRow(
            label = stringResource(R.string.profile_statistics),
            modifier = Modifier.expressiveEntrance(index = 1),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_stats_outlined),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(Metrics.iconSize),
            )
        }
        Spacer(Modifier.height(Spacing.sm))
        ProfileRow(
            label = stringResource(R.string.profile_settings),
            modifier = Modifier.expressiveEntrance(index = 2),
            onClick = onOpenSettings,
        ) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(Metrics.iconSize),
            )
        }
        Spacer(Modifier.height(Spacing.md))
        Footer(modifier = Modifier.expressiveEntrance(index = 3))
    }
}

/**
 * DESIGN §6.2's entrance stagger: a group starts transparent, 24dp low and at 0.96 scale, then
 * settles on the slow spatial spring after [index] steps of 70ms. It moves the group on a
 * graphics layer only, so nothing below it reflows as it arrives.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Modifier.expressiveEntrance(index: Int): Modifier {
    val inspectionMode = LocalInspectionMode.current
    val progress = remember { Animatable(if (inspectionMode) 1f else 0f) }
    // A preview renders one frame, so it shows the group settled rather than mid-entrance.
    if (!inspectionMode) {
        LaunchedEffect(Unit) {
            delay(index * Metrics.entranceStaggerMs)
            progress.animateTo(1f, AppMotion.slowSpatialSpec<Float>())
        }
    }
    // One layer reads the single progress: opacity, the rise and the scale move together.
    return graphicsLayer {
        val value = progress.value
        val scale = Metrics.entranceScale + (1f - Metrics.entranceScale) * value
        alpha = value.coerceIn(0f, 1f)
        translationY = (1f - value) * Metrics.entranceRise.toPx()
        scaleX = scale
        scaleY = scale
    }
}

/**
 * DESIGN §2.2: the rosette is the sheet's one saturated accent, so every other surface here
 * stays on `surfaceContainerHigh`.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HeaderCard(modifier: Modifier = Modifier) {
    val inspectionMode = LocalInspectionMode.current
    val reveal = remember { Animatable(if (inspectionMode) 1f else 0f) }
    // A preview renders one frame, so it shows the medallion settled: full size and upright.
    if (!inspectionMode) {
        LaunchedEffect(Unit) { reveal.animateTo(1f, AppMotion.slowSpatialSpec<Float>()) }
    }
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(Metrics.profileBadgeSize)
                    // The layer sits on the 64dp box, before the clip, so the rosette and the
                    // glyph turn as one piece while the layout box stays where it is.
                    .graphicsLayer {
                        val value = reveal.value
                        val scale = Metrics.profileBadgeEntranceScale +
                            (1f - Metrics.profileBadgeEntranceScale) * value
                        scaleX = scale
                        scaleY = scale
                        rotationZ = (1f - value) * Metrics.profileBadgeEntranceRotation
                    }
                    .clip(MaterialShapes.Cookie9Sided.toShape())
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

/** One row card: a non-null [onClick] makes the whole row the target, otherwise it is inert. */
@Composable
private fun ProfileRow(
    label: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    icon: @Composable () -> Unit,
) {
    val haptics = LocalAppHaptics.current
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Metrics.profileRowMinHeight),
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
                .padding(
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
private fun Footer(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val appName = stringResource(R.string.app_name)
    val versionName = remember(context) {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Metrics.profileFooterGap),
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
 * Every dismiss request only flips [closing], and the dialog leaves composition on
 * [onDismissed] once the card's exit has settled, so the card is never removed mid-motion.
 */
@Composable
fun ProfileCardDialog(
    closing: Boolean,
    onDismissRequest: () -> Unit,
    onDismissed: () -> Unit,
    onOpenSettings: () -> Unit = {},
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = true,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(onDismissRequest) { detectTapGestures { onDismissRequest() } },
            contentAlignment = Alignment.Center,
        ) {
            ProfileCard(
                closing = closing,
                onDismissed = onDismissed,
                onOpenSettings = onOpenSettings,
            )
        }
    }
}

/**
 * DESIGN §7: the card is a `surface` sheet on the 8dp floating shadow, not a second tier; the
 * page and the card share `surface`, so the shadow and the dim are what separate them. It owns
 * the card's own entrance and exit on one graphics layer: the fade and the 0.95 → 1 scale in,
 * and that same pair read backwards on the way out, so the page and the dim behind it never
 * move. The dismissal is deferred to the end of the exit, never to the request.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ProfileCard(
    closing: Boolean,
    onDismissed: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val inspectionMode = LocalInspectionMode.current
    val cardAlpha = remember { Animatable(if (inspectionMode) 1f else 0f) }
    val cardScale = remember {
        Animatable(if (inspectionMode) 1f else Metrics.dialogEnterScale)
    }
    // A preview renders one frame, so it shows the card settled rather than transparent.
    if (!inspectionMode) {
        // One effect holds both animatables, so a flip mid-motion re-targets them from where
        // they are: no second effect, no queue and no second completion.
        LaunchedEffect(closing) {
            if (closing) {
                coroutineScope {
                    launch { cardAlpha.animateTo(0f, AppMotion.fastEffectsSpec<Float>()) }
                    launch {
                        cardScale.animateTo(
                            Metrics.dialogEnterScale,
                            AppMotion.fastSpatialSpec<Float>(),
                        )
                    }
                }
                onDismissed()
            } else {
                coroutineScope {
                    launch { cardAlpha.animateTo(1f, AppMotion.fastEffectsSpec<Float>()) }
                    launch { cardScale.animateTo(1f, AppMotion.fastSpatialSpec<Float>()) }
                }
            }
        }
    }
    Surface(
        shape = AppShapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = Metrics.pillShadow,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.sm)
            // The card's own layer carries the fade and the 0.95 → 1 scale, so it grows as one
            // piece and nothing inside reflows.
            .graphicsLayer {
                alpha = cardAlpha.value
                scaleX = cardScale.value
                scaleY = cardScale.value
            }
            .pointerInput(Unit) { detectTapGestures { } },
    ) {
        ProfileSheetContent(
            modifier = Modifier.padding(Spacing.sm),
            onOpenSettings = onOpenSettings,
        )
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
        ProfileCard(closing = false, onDismissed = {}, onOpenSettings = {})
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
