package com.liftinghub.ui.screens

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.liftinghub.R
import com.liftinghub.ui.components.AppSheet
import com.liftinghub.ui.components.DetailHeader
import com.liftinghub.ui.components.SectionLabel
import com.liftinghub.ui.components.SettingsRow
import com.liftinghub.ui.components.SettingsSwitchRow
import com.liftinghub.ui.components.detailHeaderPageInset
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.Metrics
import com.liftinghub.ui.theme.Spacing
import com.liftinghub.ui.update.Release
import com.liftinghub.ui.update.UpdateState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * DESIGN §11, the Updates screen: the detail header, the status row that opens the update details,
 * the General group's two switches and the released versions, whose rows open their notes in the
 * sheet. The state, the releases and the two switches are hoisted the way [InfoScreen] hoists its
 * version: the screen never fetches, never reads the package manager and never consults the
 * throttle's clock, so a preview or test pins every state with no network.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdatesScreen(
    state: UpdateState,
    versionName: String?,
    releases: List<Release>,
    autoCheck: Boolean,
    onAutoCheckChange: (Boolean) -> Unit,
    devBuilds: Boolean,
    onDevBuildsChange: (Boolean) -> Unit,
    onOpenDetails: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var openRelease by remember { mutableStateOf<Release?>(null) }
    val scrollState = rememberScrollState()
    // The bar is the screen's first child, so a screen reader reaches Back and the title before
    // the page. The page takes the height the bar leaves and hands the bar's shrink back as its
    // own top inset, so its rows still track the finger once per dp scrolled, and the bar is
    // never painted or tapped over.
    val pageInset = detailHeaderPageInset(scrollState)
    Column(modifier = modifier.fillMaxSize()) {
        DetailHeader(
            title = stringResource(R.string.updates_title),
            scrollState = scrollState,
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = Spacing.screenHorizontal)
                .padding(top = Metrics.updatesCardTop + pageInset),
        ) {
            StatusRow(
                state = state,
                versionName = versionName,
                onOpenDetails = onOpenDetails,
            )
            Spacer(Modifier.height(Spacing.sm))
            SectionLabel(stringResource(R.string.updates_general))
            Spacer(Modifier.height(Metrics.settingsHeaderGap))
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                SettingsSwitchRow(
                    title = stringResource(R.string.updates_auto_check),
                    description = stringResource(R.string.updates_auto_check_detail),
                    first = true,
                    last = false,
                    checked = autoCheck,
                    onCheckedChange = onAutoCheckChange,
                )
                SettingsSwitchRow(
                    title = stringResource(R.string.updates_dev_builds),
                    description = stringResource(R.string.updates_dev_builds_detail),
                    first = false,
                    last = true,
                    checked = devBuilds,
                    onCheckedChange = onDevBuildsChange,
                )
            }
            Spacer(Modifier.height(Spacing.sm))
            SectionLabel(stringResource(R.string.updates_released))
            if (releases.isEmpty()) {
                Text(
                    text = stringResource(R.string.updates_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = Spacing.md),
                )
            } else {
                Column(
                    modifier = Modifier.padding(top = Metrics.settingsHeaderGap),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
                ) {
                    releases.forEachIndexed { index, release ->
                        SettingsRow(
                            title = release.version,
                            first = index == 0,
                            last = index == releases.lastIndex,
                            description = release.publishedAt?.let { publishedDescription(it) },
                            onClick = { openRelease = release },
                        )
                    }
                }
            }
        }
    }

    openRelease?.let { release ->
        ReleaseNotesSheet(release = release, onDismiss = { openRelease = null })
    }
}

/**
 * The release's notes in DESIGN §10.5's sheet, unmodified: its content column does not scroll, so
 * the notes take a scroll of their own — a GitHub body has no length limit.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReleaseNotesSheet(release: Release, onDismiss: () -> Unit) {
    AppSheet(onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            ReleaseNotesContent(release)
        }
    }
}

/**
 * The status row: the page's one action, with the badge that answers the state it is in — the same
 * four badges the update details page opens on. While a check runs the row is not a target, so a
 * second request cannot queue behind it.
 */
@Composable
private fun StatusRow(
    state: UpdateState,
    versionName: String?,
    onOpenDetails: () -> Unit,
) {
    val glyph: Int
    val tint: Color
    when (state) {
        UpdateState.UpToDate -> {
            glyph = R.drawable.ic_verified_filled
            tint = MaterialTheme.colorScheme.primary
        }
        UpdateState.Checking -> {
            glyph = R.drawable.ic_verified_filled
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        }
        // Before any check the badge answers the row's action; while one runs it is the state.
        UpdateState.Idle -> {
            glyph = R.drawable.ic_verified_filled
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        }
        UpdateState.Failed -> {
            glyph = R.drawable.ic_error_filled
            tint = MaterialTheme.colorScheme.error
        }
        is UpdateState.Available -> {
            glyph = R.drawable.ic_new_releases_filled
            tint = MaterialTheme.colorScheme.primary
        }
    }
    SettingsRow(
        title = stringResource(R.string.settings_updates),
        first = true,
        last = true,
        description = updateStatusDescription(state, versionName),
        leading = {
            Icon(
                painter = painterResource(glyph),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(Metrics.iconSize),
            )
        },
        onClick = if (state == UpdateState.Checking) null else onOpenDetails,
    )
}

/**
 * The status row's description, shared with the hub's own row so the state-to-sentence mapping
 * exists once: the overview alone before any check, and the overview joined with the sentence once
 * there is one. A build with no version name has no sentence to state.
 */
@Composable
internal fun updateStatusDescription(state: UpdateState, versionName: String?): String {
    val overview = stringResource(R.string.settings_updates_detail)
    val sentence = when (state) {
        UpdateState.Idle -> null
        UpdateState.Checking -> stringResource(R.string.updates_checking)
        UpdateState.UpToDate -> versionName?.let { stringResource(R.string.updates_up_to_date, it) }
        is UpdateState.Available -> if (state.prerelease) {
            stringResource(R.string.updates_available_prerelease, state.label)
        } else {
            stringResource(R.string.updates_available, state.label)
        }
        UpdateState.Failed -> stringResource(R.string.updates_failed)
    }
    return if (sentence == null) {
        overview
    } else {
        stringResource(R.string.description_joiner, overview, sentence)
    }
}

/**
 * The release row's description: the publication date, joined with how long ago it was while that
 * still reads as an age. [DateUtils] answers with the date itself once a release is a week old, so
 * the row keeps one part instead of printing the date twice. A date that did not parse leaves the
 * row its title alone.
 */
@Composable
private fun publishedDescription(publishedAt: Long): String {
    val now = System.currentTimeMillis()
    val date = remember(publishedAt) { releaseDate(publishedAt) }
    val published = stringResource(R.string.updates_published, date)
    if (now - publishedAt >= DateUtils.WEEK_IN_MILLIS) return published
    val age = DateUtils.getRelativeTimeSpanString(publishedAt, now, DateUtils.MINUTE_IN_MILLIS)
    return stringResource(R.string.description_joiner, published, age.toString())
}

/**
 * A release's date as the app prints it, in the device's own format order rather than a fixed one:
 * the rows and the update details page's Published tile read this one formatter.
 */
internal fun releaseDate(publishedAt: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(publishedAt))

/**
 * The sheet's body: the release's version at DESIGN §10's title scale, then its notes as blocks.
 */
@Composable
private fun ReleaseNotesContent(release: Release) {
    Text(
        text = release.version,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
    )
    Spacer(Modifier.height(Spacing.sm))
    NotesBlocks(notesBlocks(release.body))
}

/**
 * The notes body as the sheet and the update details page draw it: one row per block, headings at
 * the title scale and bullets under their marker.
 */
@Composable
internal fun NotesBlocks(blocks: List<NotesBlock>) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        blocks.forEach { block ->
            when (block) {
                is NotesBlock.Heading -> Text(
                    text = block.text,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                is NotesBlock.Bullets -> block.items.forEach { item ->
                    Row {
                        Text(
                            text = "• ",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                is NotesBlock.Paragraph -> Text(
                    text = block.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

/** One block the notes sheet draws: a heading, a bullet list or a paragraph. */
internal sealed interface NotesBlock {
    data class Heading(val text: String) : NotesBlock

    data class Bullets(val items: List<String>) : NotesBlock

    data class Paragraph(val text: String) : NotesBlock
}

/**
 * The notes body as the sheet draws it: code fences go whole, since their line carries only the
 * block's language, then one block per blank-line-separated run. A run that opens with `#` is a
 * heading, a run whose every line is a `- ` item is a bullet list, and every other run is a
 * paragraph. Deliberately bounded: no inline styling, no nested lists, no images, no tables, and
 * anything unrecognised renders literally.
 */
internal fun notesBlocks(body: String): List<NotesBlock> =
    body.lines()
        // A fence line carries only the block's language, never the note: the code lines below it
        // are the body, so the fence and its token go.
        .filterNot { it.trimStart().startsWith("```") }
        .joinToString("\n")
        .split(Regex("\\n\\s*\\n"))
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .map { block ->
            when {
                block.startsWith("#") -> NotesBlock.Heading(plainText(block.trimStart('#')))
                block.lines().all { it.trimStart().startsWith("- ") } -> NotesBlock.Bullets(
                    block.lines().map { plainText(it.trimStart().removePrefix("- ")) },
                )
                else -> NotesBlock.Paragraph(plainText(block))
            }
        }

/** The block's text with the markers the sheet does not draw removed: links, bold and code. */
private fun plainText(text: String): String =
    text.replace(Regex("\\[([^]]*)]\\([^)]*\\)"), "$1")
        .replace("**", "")
        .replace("`", "")
        .lines()
        .joinToString(" ")
        .trim()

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

/** Two releases the previews show, dated the way a published pair reads. */
private fun previewReleases(now: Long): List<Release> = listOf(
    Release(
        version = "0.2.0",
        body = "## Highlights\n\n- The status row opens the update details\n" +
            "- The notes sheet keeps its blocks\n\nSmaller fixes under the hood.",
        publishedAt = now - 10 * 24 * 60 * 60 * 1000L,
        prerelease = false,
        htmlUrl = "https://github.com/Rob-The-Coder/LiftingHub/releases/tag/v0.2.0",
    ),
    Release(
        version = "0.1.0",
        body = "The first release.",
        publishedAt = now - 25 * 24 * 60 * 60 * 1000L,
        prerelease = false,
        htmlUrl = "https://github.com/Rob-The-Coder/LiftingHub/releases/tag/v0.1.0",
    ),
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

/**
 * The row's four badge states in one column. The pending badge is otherwise unreachable without a
 * newer release published, so a preview is where it is judged.
 */
@Preview(name = "Updates status badges", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun StatusBadgesPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            Column(
                modifier = Modifier.padding(
                    horizontal = Spacing.screenHorizontal,
                    vertical = Metrics.updatesCardTop,
                ),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                listOf(
                    UpdateState.UpToDate,
                    UpdateState.Checking,
                    UpdateState.Available("0.2.0"),
                    UpdateState.Failed,
                ).forEach { state ->
                    StatusRow(
                        state = state,
                        versionName = "0.1.0",
                        onOpenDetails = {},
                    )
                }
            }
        }
    }
}

@Preview(name = "Updates up to date light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdatesScreenUpToDateLightPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            UpdatesScreen(
                state = UpdateState.UpToDate,
                versionName = "0.1.0",
                releases = emptyList(),
                autoCheck = true,
                onAutoCheckChange = {},
                devBuilds = false,
                onDevBuildsChange = {},
                onOpenDetails = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Updates up to date dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdatesScreenUpToDateDarkPreview() {
    LiftingHubTheme(darkTheme = true) {
        PreviewPage {
            UpdatesScreen(
                state = UpdateState.UpToDate,
                versionName = "0.1.0",
                releases = emptyList(),
                autoCheck = true,
                onAutoCheckChange = {},
                devBuilds = false,
                onDevBuildsChange = {},
                onOpenDetails = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Updates checking", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdatesScreenCheckingPreview() {
    val now = remember { System.currentTimeMillis() }
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            UpdatesScreen(
                state = UpdateState.Checking,
                versionName = "0.1.0",
                releases = previewReleases(now),
                autoCheck = true,
                onAutoCheckChange = {},
                devBuilds = false,
                onDevBuildsChange = {},
                onOpenDetails = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Updates failed", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdatesScreenFailedPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            UpdatesScreen(
                state = UpdateState.Failed,
                versionName = "0.1.0",
                releases = emptyList(),
                autoCheck = true,
                onAutoCheckChange = {},
                devBuilds = false,
                onDevBuildsChange = {},
                onOpenDetails = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Updates available", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdatesScreenAvailablePreview() {
    val now = remember { System.currentTimeMillis() }
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            UpdatesScreen(
                state = UpdateState.Available("0.2.0"),
                versionName = "0.1.0",
                releases = previewReleases(now),
                autoCheck = true,
                onAutoCheckChange = {},
                devBuilds = false,
                onDevBuildsChange = {},
                onOpenDetails = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Updates available prerelease light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdatesScreenAvailablePrereleaseLightPreview() {
    val now = remember { System.currentTimeMillis() }
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            UpdatesScreen(
                state = UpdateState.Available("Dev build", prerelease = true),
                versionName = "0.1.0",
                releases = listOf(previewDevRelease(now)),
                autoCheck = true,
                onAutoCheckChange = {},
                devBuilds = true,
                onDevBuildsChange = {},
                onOpenDetails = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Updates available prerelease dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdatesScreenAvailablePrereleaseDarkPreview() {
    val now = remember { System.currentTimeMillis() }
    LiftingHubTheme(darkTheme = true) {
        PreviewPage {
            UpdatesScreen(
                state = UpdateState.Available("Dev build", prerelease = true),
                versionName = "0.1.0",
                releases = listOf(previewDevRelease(now)),
                autoCheck = true,
                onAutoCheckChange = {},
                devBuilds = true,
                onDevBuildsChange = {},
                onOpenDetails = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Updates empty", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun UpdatesScreenEmptyPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            UpdatesScreen(
                state = UpdateState.Idle,
                versionName = "0.1.0",
                releases = emptyList(),
                autoCheck = false,
                onAutoCheckChange = {},
                devBuilds = false,
                onDevBuildsChange = {},
                onOpenDetails = {},
                onBack = {},
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "Release notes", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun ReleaseNotesPreview() {
    val now = remember { System.currentTimeMillis() }
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            UpdatesScreen(
                state = UpdateState.Available("0.2.0"),
                versionName = "0.1.0",
                releases = previewReleases(now),
                autoCheck = true,
                onAutoCheckChange = {},
                devBuilds = false,
                onDevBuildsChange = {},
                onOpenDetails = {},
                onBack = {},
            )
            ReleaseNotesSheet(release = previewReleases(now).first(), onDismiss = {})
        }
    }
}

/**
 * A release whose notes run past the sheet: five sections, each with a heading, a wrapping pair of
 * bullets, a fenced snippet and a paragraph, so the preview shows the scroll container's content
 * and the marker's hanging indent.
 */
private fun longPreviewRelease(now: Long) = Release(
    version = "0.3.0",
    body = (1..5).joinToString("\n\n") { index ->
        "## Section $index\n\n" +
            "- A bullet long enough to wrap onto a second line, so the marker hangs beside its text\n" +
            "- A second item\n\n" +
            "```bash\nadb install -r liftinghub-dev.apk\n```\n\n" +
            "A paragraph for section $index that also runs long enough to take a second line."
    },
    publishedAt = now - 10 * 24 * 60 * 60 * 1000L,
    prerelease = false,
    htmlUrl = "https://github.com/Rob-The-Coder/LiftingHub/releases/tag/v0.3.0",
)

@Preview(name = "Release notes long dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun ReleaseNotesLongPreview() {
    val now = remember { System.currentTimeMillis() }
    LiftingHubTheme(darkTheme = true) {
        PreviewPage {
            ReleaseNotesSheet(release = longPreviewRelease(now), onDismiss = {})
        }
    }
}

