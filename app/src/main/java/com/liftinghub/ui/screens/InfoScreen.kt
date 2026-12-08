package com.liftinghub.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.liftinghub.R
import com.liftinghub.ui.components.DetailHeader
import com.liftinghub.ui.components.SectionLabel
import com.liftinghub.ui.haptics.AppHaptic
import com.liftinghub.ui.haptics.LocalAppHaptics
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.Metrics
import com.liftinghub.ui.theme.Spacing

/**
 * DESIGN §11, the Info screen: the detail header, then the hero card with the mark, the app name
 * and its version and build chips, the link row, the About paragraph and the licence. The version
 * is hoisted like [AppearanceScreen]'s mode, so the screen never reads the package manager and a
 * preview or test can pin the chip either way.
 */
@Composable
fun InfoScreen(
    versionName: String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    // `buildConfig` is off, so the debuggable flag is the only build identity there is.
    val debugBuild = remember(context) {
        context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
    }
    Column(modifier = modifier.fillMaxSize()) {
        DetailHeader(title = stringResource(R.string.info_title), onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.screenHorizontal)
                .padding(top = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            HeroCard(versionName = versionName, debugBuild = debugBuild)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                GitHubLinkCard(modifier = Modifier.weight(1f))
            }
            AboutSection()
            Text(
                text = stringResource(R.string.info_licence),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.sm),
            )
        }
    }
}

/**
 * The hero: one full-width card on the large corner, centred on its axis, with the mark, the name
 * and the chips. The version chip only exists when the shell resolved a version.
 */
@Composable
private fun HeroCard(
    versionName: String?,
    debugBuild: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(Spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            InfoMark()
            Spacer(Modifier.height(Spacing.sm))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(Spacing.sm))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                if (versionName != null) {
                    InfoChip(text = versionName)
                }
                InfoChip(
                    text = stringResource(
                        if (debugBuild) R.string.info_build_debug else R.string.info_build_release,
                    ),
                )
            }
        }
    }
}

/**
 * The placeholder mark: one self-contained square, so the real mark replaces it in one place. No
 * launcher icon is read; the manifest declares none.
 */
@Composable
private fun InfoMark(modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = modifier.size(Metrics.infoMarkSize),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.info_mark),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

/** One full-radius pill on `surfaceContainerHigh`, its label padded so a short value still fills it. */
@Composable
private fun InfoChip(
    text: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier.height(Metrics.infoChipHeight),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = Spacing.sm),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * DESIGN §2.2: the one saturated region on the page. The whole card is the target, ticks once and
 * hands the link to whatever app owns the URL; a device with no browser does nothing.
 */
@Composable
private fun GitHubLinkCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val haptics = LocalAppHaptics.current
    val url = stringResource(R.string.info_github_url)
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = modifier.heightIn(min = Metrics.infoLinkMinHeight),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button) {
                    haptics.perform(AppHaptic.Tap)
                    openInBrowser(context, url)
                }
                .padding(Spacing.sm),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_github),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(Metrics.iconSize),
            )
            Text(
                text = stringResource(R.string.info_github),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

/** The About section: its label, then the one card holding the paragraph on a `surfaceContainer` tier. */
@Composable
private fun AboutSection(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionLabel(stringResource(R.string.info_about))
        Spacer(Modifier.height(Metrics.settingsHeaderGap))
        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = stringResource(R.string.info_about_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(Spacing.sm),
            )
        }
    }
}

/** The app has no `INTERNET` permission; the URL only ever goes to another app. */
private fun openInBrowser(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (_: ActivityNotFoundException) {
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

@Preview(name = "Info light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun InfoScreenLightPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            InfoScreen(versionName = "0.1.0", onBack = {})
        }
    }
}

@Preview(name = "Info dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun InfoScreenDarkPreview() {
    LiftingHubTheme(darkTheme = true) {
        PreviewPage {
            InfoScreen(versionName = "0.1.0", onBack = {})
        }
    }
}

@Preview(name = "Info no version", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun InfoScreenNoVersionPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            InfoScreen(versionName = null, onBack = {})
        }
    }
}
