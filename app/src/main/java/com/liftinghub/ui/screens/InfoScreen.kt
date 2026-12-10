package com.liftinghub.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.graphics.createBitmap
import com.liftinghub.R
import com.liftinghub.ui.components.DetailHeader
import com.liftinghub.ui.components.PersonRow
import com.liftinghub.ui.components.SectionLabel
import com.liftinghub.ui.haptics.AppHaptic
import com.liftinghub.ui.haptics.LocalAppHaptics
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.Metrics
import com.liftinghub.ui.theme.Spacing

/**
 * DESIGN §11, the Info screen: the detail header, then the hero card with the mark, the app name
 * and its version and build chips, the link row, the creator section, the About paragraph and the
 * licence. The version and the creator's picture are hoisted like [AppearanceScreen]'s mode: the
 * screen never reads the package manager and never fetches, so a preview or test can pin the chip
 * either way and the avatar in either state.
 */
@Composable
fun InfoScreen(
    versionName: String?,
    creatorAvatar: ImageBitmap?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    // `buildConfig` is off, so the debuggable flag is the only build identity there is.
    val debugBuild = remember(context) {
        context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
    }
    val scrollState = rememberScrollState()
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                // The header's 108dp and the strip it owns are this column's own first space,
                // inside the scroll: the page leaves them and slides under the bar as it collapses.
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = Spacing.screenHorizontal)
                .padding(top = Metrics.detailHeaderExpandedHeight + Metrics.heroCardTop),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            HeroCard(versionName = versionName, debugBuild = debugBuild)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                GitHubLinkCard(modifier = Modifier.weight(1f))
            }
            CreatorSection(creatorAvatar = creatorAvatar)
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
        DetailHeader(
            title = stringResource(R.string.info_title),
            scrollState = scrollState,
            onBack = onBack,
        )
    }
}

/**
 * The hero: one full-width card on the large corner, padded [Metrics.heroCardPadding] and centred
 * on its axis, with the mark, the name and the chips. The version chip only exists when the shell
 * resolved a version.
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
            modifier = Modifier.padding(Metrics.heroCardPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            InfoMark()
            Spacer(Modifier.height(Spacing.sm))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(Metrics.heroNameGap))
            Row(horizontalArrangement = Arrangement.spacedBy(Metrics.heroChipGap)) {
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
 * The placeholder mark: one self-contained 112dp square on the large corner, so the real mark
 * replaces it in one place. No launcher icon is read; the manifest declares none.
 */
@Composable
private fun InfoMark(modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = modifier.size(Metrics.infoMarkSize),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.info_mark),
                style = MaterialTheme.typography.displayLarge,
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
        modifier = modifier.height(Metrics.infoLinkHeight),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clickable(role = Role.Button) {
                    haptics.perform(AppHaptic.Tap)
                    openInBrowser(context, url)
                }
                .padding(Spacing.sm),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.CenterVertically),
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

/**
 * DESIGN §11, the creator section: its label 12dp above one [PersonRow], carrying the hoisted
 * picture — or the creator's monogram while it is in flight and whenever the fetch failed — and
 * opening their profile through [openInBrowser].
 */
@Composable
private fun CreatorSection(
    creatorAvatar: ImageBitmap?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val url = stringResource(R.string.info_creator_url)
    Column(modifier = modifier.fillMaxWidth()) {
        // The column leaves 16dp; this 8dp keeps the label's box 24dp under the card above it.
        Spacer(Modifier.height(Spacing.xs))
        SectionLabel(stringResource(R.string.info_creator))
        Spacer(Modifier.height(Metrics.settingsHeaderGap))
        PersonRow(
            name = stringResource(R.string.info_creator_name),
            role = stringResource(R.string.info_creator_role),
            avatar = { CreatorAvatarSlot(creatorAvatar) },
            onClick = { openInBrowser(context, url) },
        )
    }
}

/**
 * The row's avatar slot, both states: the fetched picture cropped into the circle, or the
 * creator's initial on `surfaceContainerHigh` while the fetch is in flight and after it fails.
 * The picture is decoration beside the name, so neither state is described. The circle stays out
 * of `primaryContainer`: DESIGN §2.2 admits exactly two accent regions on this page.
 */
@Composable
private fun CreatorAvatarSlot(avatar: ImageBitmap?) {
    if (avatar != null) {
        Image(
            bitmap = avatar,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(Metrics.personAvatarSize)
                .clip(CircleShape),
        )
    } else {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.size(Metrics.personAvatarSize),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.info_creator_name).take(1),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** The About section: its label, then the one card holding the paragraph on a `surfaceContainer` tier. */
@Composable
private fun AboutSection(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        // The column leaves 16dp; this 8dp keeps the label's box 24dp under the card above it.
        Spacer(Modifier.height(Spacing.xs))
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

/** The URL is handed to whatever app owns it; nothing here fetches it. */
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

/**
 * A portrait stand-in for the fetched picture, built on the spot: the preview judges the filled
 * slot and never reaches the network.
 */
@Composable
private fun previewAvatar(): ImageBitmap {
    val background = MaterialTheme.colorScheme.surfaceContainerHighest
    val portrait = MaterialTheme.colorScheme.onSurfaceVariant
    return remember(background, portrait) {
        val bitmap = createBitmap(120, 120)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = background.toArgb()
        canvas.drawPaint(paint)
        paint.color = portrait.toArgb()
        canvas.drawCircle(60f, 46f, 22f, paint)
        canvas.drawOval(RectF(22f, 78f, 98f, 142f), paint)
        bitmap.asImageBitmap()
    }
}

@Preview(name = "Info light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun InfoScreenLightPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            InfoScreen(
                versionName = "0.1.0",
                creatorAvatar = previewAvatar(),
                onBack = {},
            )
        }
    }
}

@Preview(name = "Info dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun InfoScreenDarkPreview() {
    LiftingHubTheme(darkTheme = true) {
        PreviewPage {
            InfoScreen(
                versionName = "0.1.0",
                creatorAvatar = null,
                onBack = {},
            )
        }
    }
}

@Preview(name = "Info no version", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun InfoScreenNoVersionPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            InfoScreen(
                versionName = null,
                creatorAvatar = null,
                onBack = {},
            )
        }
    }
}
