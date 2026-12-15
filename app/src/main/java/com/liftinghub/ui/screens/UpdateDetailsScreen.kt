package com.liftinghub.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.text.format.Formatter
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.liftinghub.R
import com.liftinghub.ui.components.DetailHeader
import com.liftinghub.ui.components.SectionLabel
import com.liftinghub.ui.components.SetProgress
import com.liftinghub.ui.components.detailHeaderPageInset
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.Metrics
import com.liftinghub.ui.theme.Spacing
import com.liftinghub.ui.theme.updateTileShape
import com.liftinghub.ui.update.DownloadFailure
import com.liftinghub.ui.update.DownloadState
import com.liftinghub.ui.update.InstallFailure
import com.liftinghub.ui.update.InstallReport
import com.liftinghub.ui.update.Release
import com.liftinghub.ui.update.UpdateState
import java.io.File
import java.text.DateFormat
import java.util.Date

/**
 * DESIGN §11, the App update details page: the detail header, the state headline, the release's
 * tile stack and one pinned control. It draws the states from the data it is handed — up to date,
 * a release pending, a failed check, a check in flight, and on a pending release its download,
 * install and unknown-sources gate — and never fetches, downloads, installs or reads the package
 * manager, nor consults the throttle's clock, the way [UpdatesScreen] hoists everything a preview
 * or test pins without a network.
 *
 * While a check runs the headline says so and the tiles and the control stay on the last settled
 * answer, which the shell hands in beside the live state. Before anything has settled — a fresh
 * process with automatic checks off, which is the default — the tiles stay on the up-to-date
 * presentation's own facts, the installed version and the stored stamp, so the first check does not
 * blank the page under its own headline.
 */
@Composable
fun UpdateDetailsScreen(
    state: UpdateState,
    settledState: UpdateState?,
    versionName: String?,
    releases: List<Release>,
    lastCheck: Long,
    onCheck: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    download: DownloadState = DownloadState.Idle,
    installReport: InstallReport? = null,
    canInstall: Boolean = true,
    onDownload: () -> Unit = {},
    onCancelDownload: () -> Unit = {},
    onInstall: () -> Unit = {},
) {
    val scrollState = rememberScrollState()
    // The bar is the page's first child, like every sub-page under the detail header: it owns the
    // status-bar inset, the page takes what it leaves and hands its shrink back as a top inset.
    val pageInset = detailHeaderPageInset(scrollState)
    // The presentation the tiles and the control come from: the live state, except while a check
    // runs, when it is the answer that check has yet to replace — or the up-to-date presentation
    // before one has settled, so the installed version and the stamp stay put through it.
    val shown = if (state == UpdateState.Checking) settledState ?: UpdateState.Idle else state
    // A pre-release is announced by its name, so the pending release is found by either the tag
    // it was published under or the label it was announced with.
    val pending = (shown as? UpdateState.Available)
        ?.let { available ->
            releases.firstOrNull {
                it.version == available.label || it.name == available.label
            }
        }
    val versionTile = stateVersionTile(shown, versionName)
    val detailTiles = stateDetailTiles(shown, pending, versionTile != null, lastCheck)
    val notes = remember(pending?.body) { pending?.let { notesBlocks(it.body) }.orEmpty() }
    val installFailure = (installReport as? InstallReport.Failed)?.failure
    val pendingShown = shown is UpdateState.Available
    val failureSentence = when {
        !pendingShown -> null
        download is DownloadState.Failed -> when (download.reason) {
            DownloadFailure.Mismatch -> stringResource(R.string.updates_detail_download_mismatch)
            DownloadFailure.Other -> stringResource(R.string.updates_detail_download_failed)
        }
        installFailure != null -> stringResource(installFailure.message)
        else -> null
    }

    Column(modifier = modifier.fillMaxSize()) {
        DetailHeader(
            title = stringResource(R.string.settings_updates),
            scrollState = scrollState,
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = Spacing.screenHorizontal)
                .padding(top = Metrics.updatesCardTop + pageInset, bottom = Spacing.md),
        ) {
            StateHeadline(state)
            if (versionTile != null || detailTiles.isNotEmpty()) {
                Spacer(Modifier.height(Spacing.md))
                TileStack(version = versionTile, details = detailTiles)
            }
            if (notes.isNotEmpty()) {
                Spacer(Modifier.height(Spacing.md))
                SectionLabel(stringResource(R.string.updates_detail_whats_new))
                Spacer(Modifier.height(Metrics.settingsHeaderGap))
                NotesBlocks(notes)
            }
        }
        if (failureSentence != null) {
            Text(
                text = failureSentence,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.screenHorizontal),
            )
        }
        if (pendingShown && download is DownloadState.Running && download.total > 0) {
            SetProgress(
                progress = download.written.toFloat() / download.total.toFloat(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.screenHorizontal)
                    .padding(top = Spacing.sm),
            )
        }
        UpdateAction(
            shown = shown,
            download = download,
            installFailure = installFailure,
            canInstall = canInstall,
            checking = state == UpdateState.Checking,
            onCheck = onCheck,
            onDownload = onDownload,
            onCancelDownload = onCancelDownload,
            onInstall = onInstall,
            modifier = Modifier.padding(
                horizontal = Spacing.screenHorizontal,
                vertical = Spacing.sm,
            ),
        )
    }
}

/** The state's headline at display contrast; the failure is the page's one `error` read. */
@Composable
private fun StateHeadline(state: UpdateState) {
    Text(
        text = when (state) {
            UpdateState.Idle, UpdateState.UpToDate ->
                stringResource(R.string.updates_detail_up_to_date)
            UpdateState.Checking -> stringResource(R.string.updates_checking)
            UpdateState.Failed -> stringResource(R.string.updates_failed)
            is UpdateState.Available -> if (state.prerelease) {
                stringResource(R.string.updates_available_prerelease, state.label)
            } else {
                stringResource(R.string.updates_available, state.label)
            }
        },
        style = MaterialTheme.typography.headlineLarge,
        color = if (state == UpdateState.Failed) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.onSurface
        },
    )
}

/**
 * The label the page's accent tile names: the installed build on the settled states, the release
 * that waits on the pending one — its version, or a pre-release's name. A build with no version
 * name has no version to state.
 */
@Composable
private fun stateVersionTile(shown: UpdateState, versionName: String?): UpdateTile? = when (shown) {
    UpdateState.Idle, UpdateState.UpToDate -> versionName?.let { name ->
        UpdateTile(label = stringResource(R.string.updates_detail_version), value = name)
    }

    is UpdateState.Available -> UpdateTile(
        label = stringResource(R.string.updates_detail_version),
        value = shown.label,
    )

    UpdateState.Checking, UpdateState.Failed -> null
}

/**
 * The row beneath the version tile: when the last check settled and how, and on a pending release
 * when it was published beside the asset's size. The stamp tile needs a version tile above it, so
 * a build with no version name draws no stack; a release whose date did not parse has no day to
 * state, and an asset with no size has no size tile.
 */
@Composable
private fun stateDetailTiles(
    shown: UpdateState,
    pending: Release?,
    hasVersionTile: Boolean,
    lastCheck: Long,
): List<UpdateTile> = when (shown) {
    UpdateState.Idle, UpdateState.UpToDate -> if (hasVersionTile && lastCheck != 0L) {
        listOf(
            UpdateTile(
                label = stringResource(R.string.updates_detail_last_check),
                value = lastCheckTime(lastCheck),
            ),
        )
    } else {
        emptyList()
    }

    is UpdateState.Available -> {
        val context = LocalContext.current
        listOfNotNull(
            pending?.publishedAt?.let { publishedAt ->
                UpdateTile(
                    label = stringResource(R.string.updates_detail_published),
                    value = releaseDate(publishedAt),
                )
            },
            pending?.assetSize?.takeIf { it > 0 }?.let { size ->
                UpdateTile(
                    label = stringResource(R.string.updates_detail_size),
                    value = Formatter.formatShortFileSize(context, size),
                )
            },
        )
    }

    UpdateState.Checking, UpdateState.Failed -> emptyList()
}

/**
 * The reference's two-tier stack, read as this app's tokens: the version tile holds the page's one
 * accent region on `primaryContainer`, a [Metrics.connectedSeam] gap puts the row beneath it, and
 * the row's tiles share one height so their labels sit on one line.
 */
@Composable
private fun TileStack(
    version: UpdateTile?,
    details: List<UpdateTile>,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (version != null) {
            DetailTile(
                tile = version,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                // The stack's last tier rounds beneath: with no row, the version tile is it.
                shape = updateTileShape(version = true, last = details.isEmpty()),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (details.isNotEmpty()) {
            Spacer(Modifier.height(Metrics.connectedSeam))
            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(Metrics.connectedSeam),
            ) {
                details.forEachIndexed { index, tile ->
                    DetailTile(
                        tile = tile,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        shape = updateTileShape(
                            first = index == 0,
                            last = index == details.lastIndex,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }
        }
    }
}

/** One tile: its label over its value on the shape its slot in the stack takes. */
@Composable
private fun DetailTile(
    tile: UpdateTile,
    containerColor: Color,
    contentColor: Color,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    Surface(shape = shape, color = containerColor, modifier = modifier) {
        Column(
            modifier = Modifier.padding(Spacing.sm),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = tile.label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
            )
            Text(
                text = tile.value,
                style = MaterialTheme.typography.titleLarge,
                color = contentColor,
            )
        }
    }
}

/**
 * The page's one control, pinned under the column so a long release body never scrolls it away. On
 * a pending release it cancels a running download, retries a failed download or install, opens the
 * unknown-sources settings while the gate is shut, installs a verified file or downloads; every
 * other state keeps its check label. It reads the last settled answer for its copy and the live
 * state for whether it takes a tap, so a check in flight leaves the control in place, disabled.
 */
@Composable
private fun UpdateAction(
    shown: UpdateState,
    download: DownloadState,
    installFailure: InstallFailure?,
    canInstall: Boolean,
    checking: Boolean,
    onCheck: () -> Unit,
    onDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val pending = shown is UpdateState.Available
    val downloadFailed = download is DownloadState.Failed
    val label: Int
    val action: () -> Unit
    if (pending) {
        when {
            download is DownloadState.Running -> {
                label = R.string.updates_detail_cancel
                action = onCancelDownload
            }
            downloadFailed || installFailure != null -> {
                label = R.string.updates_detail_retry
                action = if (downloadFailed) onDownload else onInstall
            }
            !canInstall -> {
                label = R.string.updates_detail_allow_install
                action = { openUnknownSourcesSettings(context) }
            }
            download is DownloadState.Ready -> {
                label = R.string.updates_detail_install
                action = onInstall
            }
            else -> {
                label = R.string.updates_detail_download
                action = onDownload
            }
        }
    } else {
        label = if (shown == UpdateState.Failed) {
            R.string.updates_detail_retry
        } else {
            R.string.updates_detail_check
        }
        action = onCheck
    }
    Button(
        onClick = action,
        enabled = !checking,
        modifier = modifier
            .fillMaxWidth()
            .height(Metrics.updateActionHeight),
    ) {
        Text(text = stringResource(label))
    }
}

/** The stamp as the device's own short time: the app does not impose a clock format. */
private fun lastCheckTime(epochMillis: Long): String =
    DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(epochMillis))

/** The system's unknown-sources screen for this package is where the install gate is opened. */
private fun openUnknownSourcesSettings(context: Context) {
    try {
        context.startActivity(
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}"),
            ),
        )
    } catch (_: ActivityNotFoundException) {
    }
}

/** A tile's label and value: the two lines every tile in the stack draws. */
private data class UpdateTile(val label: String, val value: String)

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

/** A settled moment, so the preview's last-check tile does not move with the clock. */
private const val PREVIEW_LAST_CHECK = 1_765_440_000_000L

/** The verified file a ready download pins in the previews; nothing here reads it. */
private val previewReadyFile = File("cache/updates/liftinghub-dev.apk")

/** The pending release the previews show, with notes, a date and its release page. */
private fun previewRelease(now: Long) = Release(
    version = "0.2.0",
    body = "## Highlights\n\n- The status row opens this page\n" +
        "- The tiles stay one stack\n\nSmaller fixes under the hood.",
    publishedAt = now - 2 * 24 * 60 * 60 * 1000L,
    prerelease = false,
    htmlUrl = "https://github.com/Rob-The-Coder/LiftingHub/releases/tag/v0.2.0",
)

/** The rolling dev release the prerelease previews show, its name and first asset parsed. */
private fun previewDevRelease(now: Long) = Release(
    version = "dev-latest",
    body = "Rolling dev build of main. The APK below is replaced on every merge.\n\n" +
        "- Commit: eb4df00\n" +
        "- Built: 2026-12-14T15:42Z",
    publishedAt = now - 2 * 24 * 60 * 60 * 1000L,
    prerelease = true,
    htmlUrl = "https://github.com/Rob-The-Coder/LiftingHub/releases/tag/dev-latest",
    name = "Dev build",
    assetName = "liftinghub-dev.apk",
    assetSize = 13_550_413L,
    assetSha256 = "e8be84cce2c53e57f49e846a0a0aff7345c876387befdb925e917f09295ce579",
    assetUpdatedAt = now,
    assetUrl = "https://github.com/Rob-The-Coder/LiftingHub/releases/download/dev-latest/liftinghub-dev.apk",
)

@Preview(name = "Update details up to date light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdateDetailsUpToDateLightPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            UpdateDetailsScreen(
                state = UpdateState.UpToDate,
                settledState = null,
                versionName = "0.1.0",
                releases = emptyList(),
                lastCheck = PREVIEW_LAST_CHECK,
                onCheck = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Update details up to date dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdateDetailsUpToDateDarkPreview() {
    LiftingHubTheme(darkTheme = true) {
        PreviewPage {
            UpdateDetailsScreen(
                state = UpdateState.UpToDate,
                settledState = null,
                versionName = "0.1.0",
                releases = emptyList(),
                lastCheck = PREVIEW_LAST_CHECK,
                onCheck = {},
                onBack = {},
            )
        }
    }
}

/**
 * The default first-run page: automatic checks are off until the switch is on and no check has
 * settled, so no stamp tile exists and the version tile is the whole stack, rounded on both ends.
 */
@Preview(name = "Update details no stamp light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdateDetailsNoStampLightPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            UpdateDetailsScreen(
                state = UpdateState.UpToDate,
                settledState = null,
                versionName = "0.1.0",
                releases = emptyList(),
                lastCheck = 0L,
                onCheck = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Update details no stamp dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdateDetailsNoStampDarkPreview() {
    LiftingHubTheme(darkTheme = true) {
        PreviewPage {
            UpdateDetailsScreen(
                state = UpdateState.UpToDate,
                settledState = null,
                versionName = "0.1.0",
                releases = emptyList(),
                lastCheck = 0L,
                onCheck = {},
                onBack = {},
            )
        }
    }
}
@Preview(name = "Update details pending", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdateDetailsPendingPreview() {
    val now = remember { System.currentTimeMillis() }
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            UpdateDetailsScreen(
                state = UpdateState.Available("0.2.0"),
                settledState = null,
                versionName = "0.1.0",
                releases = listOf(previewRelease(now)),
                lastCheck = PREVIEW_LAST_CHECK,
                onCheck = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Update details failed", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdateDetailsFailedPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            UpdateDetailsScreen(
                state = UpdateState.Failed,
                settledState = null,
                versionName = "0.1.0",
                releases = emptyList(),
                lastCheck = 0L,
                onCheck = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Update details pending dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdateDetailsPendingDarkPreview() {
    val now = remember { System.currentTimeMillis() }
    LiftingHubTheme(darkTheme = true) {
        PreviewPage {
            UpdateDetailsScreen(
                state = UpdateState.Available("0.2.0"),
                settledState = null,
                versionName = "0.1.0",
                releases = listOf(previewRelease(now)),
                lastCheck = PREVIEW_LAST_CHECK,
                onCheck = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Update details pending prerelease light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdateDetailsPendingPrereleaseLightPreview() {
    val now = remember { System.currentTimeMillis() }
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            UpdateDetailsScreen(
                state = UpdateState.Available("Dev build", prerelease = true),
                settledState = null,
                versionName = "0.1.0",
                releases = listOf(previewDevRelease(now)),
                lastCheck = PREVIEW_LAST_CHECK,
                onCheck = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Update details pending prerelease dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdateDetailsPendingPrereleaseDarkPreview() {
    val now = remember { System.currentTimeMillis() }
    LiftingHubTheme(darkTheme = true) {
        PreviewPage {
            UpdateDetailsScreen(
                state = UpdateState.Available("Dev build", prerelease = true),
                settledState = null,
                versionName = "0.1.0",
                releases = listOf(previewDevRelease(now)),
                lastCheck = PREVIEW_LAST_CHECK,
                onCheck = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Update details failed dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdateDetailsFailedDarkPreview() {
    LiftingHubTheme(darkTheme = true) {
        PreviewPage {
            UpdateDetailsScreen(
                state = UpdateState.Failed,
                settledState = null,
                versionName = "0.1.0",
                releases = emptyList(),
                lastCheck = 0L,
                onCheck = {},
                onBack = {},
            )
        }
    }
}

/**
 * A check in flight over the answer it will replace: the headline says so, the tiles and the
 * control keep the settled state, and the control takes no tap.
 */
@Preview(name = "Update details checking", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdateDetailsCheckingPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            UpdateDetailsScreen(
                state = UpdateState.Checking,
                settledState = UpdateState.UpToDate,
                versionName = "0.1.0",
                releases = emptyList(),
                lastCheck = PREVIEW_LAST_CHECK,
                onCheck = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Update details checking dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdateDetailsCheckingDarkPreview() {
    LiftingHubTheme(darkTheme = true) {
        PreviewPage {
            UpdateDetailsScreen(
                state = UpdateState.Checking,
                settledState = UpdateState.UpToDate,
                versionName = "0.1.0",
                releases = emptyList(),
                lastCheck = PREVIEW_LAST_CHECK,
                onCheck = {},
                onBack = {},
            )
        }
    }
}

/**
 * The first check after a fresh start: nothing has settled, so the page keeps the installed
 * version and the stored stamp instead of blanking under its own headline.
 */
@Preview(name = "Update details checking first", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdateDetailsCheckingFirstPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            UpdateDetailsScreen(
                state = UpdateState.Checking,
                settledState = null,
                versionName = "0.1.0",
                releases = emptyList(),
                lastCheck = PREVIEW_LAST_CHECK,
                onCheck = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Update details downloading light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdateDetailsDownloadingLightPreview() {
    val now = remember { System.currentTimeMillis() }
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            UpdateDetailsScreen(
                state = UpdateState.Available("Dev build", prerelease = true),
                settledState = null,
                versionName = "0.1.0",
                releases = listOf(previewDevRelease(now)),
                lastCheck = PREVIEW_LAST_CHECK,
                onCheck = {},
                onBack = {},
                download = DownloadState.Running(written = 5_400_000L, total = 13_550_413L),
            )
        }
    }
}

@Preview(name = "Update details downloading dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdateDetailsDownloadingDarkPreview() {
    val now = remember { System.currentTimeMillis() }
    LiftingHubTheme(darkTheme = true) {
        PreviewPage {
            UpdateDetailsScreen(
                state = UpdateState.Available("Dev build", prerelease = true),
                settledState = null,
                versionName = "0.1.0",
                releases = listOf(previewDevRelease(now)),
                lastCheck = PREVIEW_LAST_CHECK,
                onCheck = {},
                onBack = {},
                download = DownloadState.Running(written = 5_400_000L, total = 13_550_413L),
            )
        }
    }
}

@Preview(name = "Update details ready gate open", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdateDetailsReadyPreview() {
    val now = remember { System.currentTimeMillis() }
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            UpdateDetailsScreen(
                state = UpdateState.Available("Dev build", prerelease = true),
                settledState = null,
                versionName = "0.1.0",
                releases = listOf(previewDevRelease(now)),
                lastCheck = PREVIEW_LAST_CHECK,
                onCheck = {},
                onBack = {},
                download = DownloadState.Ready(previewReadyFile),
                canInstall = true,
            )
        }
    }
}

@Preview(name = "Update details gate shut", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdateDetailsGateShutPreview() {
    val now = remember { System.currentTimeMillis() }
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            UpdateDetailsScreen(
                state = UpdateState.Available("Dev build", prerelease = true),
                settledState = null,
                versionName = "0.1.0",
                releases = listOf(previewDevRelease(now)),
                lastCheck = PREVIEW_LAST_CHECK,
                onCheck = {},
                onBack = {},
                canInstall = false,
            )
        }
    }
}

@Preview(name = "Update details download failed", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdateDetailsDownloadFailedPreview() {
    val now = remember { System.currentTimeMillis() }
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            UpdateDetailsScreen(
                state = UpdateState.Available("Dev build", prerelease = true),
                settledState = null,
                versionName = "0.1.0",
                releases = listOf(previewDevRelease(now)),
                lastCheck = PREVIEW_LAST_CHECK,
                onCheck = {},
                onBack = {},
                download = DownloadState.Failed(DownloadFailure.Mismatch),
            )
        }
    }
}
