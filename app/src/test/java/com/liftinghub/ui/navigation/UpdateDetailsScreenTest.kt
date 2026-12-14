package com.liftinghub.ui.navigation

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.liftinghub.R
import com.liftinghub.ui.screens.UpdateDetailsScreen
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.update.Release
import com.liftinghub.ui.update.UpdateState
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Pins the App update details page: its four states drawn from handed-in data alone, the two-tier
 * tile stack each settled state carries, the notes under their label, and the one pinned control
 * with the label, the enabled state and the release page its tap opens. No test reaches the
 * network: the releases, the installed name and the stored stamp are all arguments.
 *
 * The page is rendered by Robolectric rather than an emulator, so it runs in
 * `:app:testDebugUnitTest` with the rest of the JVM tests.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class UpdateDetailsScreenTest {

    private companion object {
        /** The installed build the page is handed. */
        const val VERSION = "2026.12"

        /** A settled moment, so the stamp tile reads the same string the test expects. */
        const val STAMP = 1_765_440_000_000L

        /** The release the pending case renders. */
        const val PENDING = "0.2.0"

        /** A published day, in epoch millis. */
        const val PUBLISHED = 1_766_000_000_000L

        /** A body carrying a heading, bullets and a paragraph. */
        const val NOTES = "## Highlights\n\n- The row opens this page\n- The tiles stay one stack\n" +
            "\nSmaller fixes under the hood."

        /** The release page the pending control opens. */
        const val RELEASE_URL = "https://github.com/Rob-The-Coder/LiftingHub/releases/tag/v0.2.0"

        /** The rolling dev release the name announcement case renders. */
        const val DEV_NAME = "Dev build"
        const val DEV_VERSION = "dev-latest"
        const val DEV_PUBLISHED = 1_766_500_000_000L
        const val DEV_URL = "https://github.com/Rob-The-Coder/LiftingHub/releases/tag/dev-latest"
    }

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun label(@StringRes id: Int): String = compose.activity.getString(id)

    /** The release as the feed hands it in, with the notes and the release page the page reads. */
    private fun release(version: String = PENDING, body: String = NOTES, publishedAt: Long? = PUBLISHED) =
        Release(
            version = version,
            body = body,
            publishedAt = publishedAt,
            prerelease = false,
            htmlUrl = RELEASE_URL,
        )

    /** The stamp as the device prints its short time, read independently of the screen. */
    private fun timeOf(epochMillis: Long): String =
        DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(epochMillis))

    /** The day as the rows print it, read independently of the screen. */
    private fun dayOf(epochMillis: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(epochMillis))

    private fun showPage(
        state: UpdateState,
        settledState: UpdateState? = null,
        versionName: String? = VERSION,
        releases: List<Release> = emptyList(),
        lastCheck: Long = 0L,
        onCheck: () -> Unit = {},
    ) {
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                UpdateDetailsScreen(
                    state = state,
                    settledState = settledState,
                    versionName = versionName,
                    releases = releases,
                    lastCheck = lastCheck,
                    onCheck = onCheck,
                    onBack = {},
                )
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun `up to date draws the version, the stamp and the one control`() {
        showPage(state = UpdateState.UpToDate, lastCheck = STAMP)

        compose.onNodeWithText(label(R.string.settings_updates)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.updates_detail_up_to_date)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.updates_detail_version)).assertIsDisplayed()
        compose.onNodeWithText(VERSION).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.updates_detail_last_check)).assertIsDisplayed()
        compose.onNodeWithText(timeOf(STAMP)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.updates_detail_check)).assertIsDisplayed()
    }

    @Test
    fun `idle draws the up-to-date presentation`() {
        showPage(state = UpdateState.Idle)

        compose.onNodeWithText(label(R.string.updates_detail_up_to_date)).assertIsDisplayed()
        compose.onNodeWithText(VERSION).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.updates_detail_last_check)).assertDoesNotExist()
        compose.onNodeWithText(label(R.string.updates_detail_check)).assertIsDisplayed()
    }

    @Test
    fun `up to date without a stamp draws the version tile alone`() {
        showPage(state = UpdateState.UpToDate, lastCheck = 0L)

        compose.onNodeWithText(label(R.string.updates_detail_version)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.updates_detail_last_check)).assertDoesNotExist()
        compose.onNodeWithText(timeOf(0L)).assertDoesNotExist()
    }

    @Test
    fun `pending draws the release, its day, its notes and the GitHub control`() {
        val release = release()
        showPage(state = UpdateState.Available(PENDING), releases = listOf(release))

        compose.onNodeWithText(compose.activity.getString(R.string.updates_available, PENDING))
            .assertIsDisplayed()
        compose.onNodeWithText(label(R.string.updates_detail_version)).assertIsDisplayed()
        compose.onNodeWithText(PENDING).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.updates_detail_published)).assertIsDisplayed()
        compose.onNodeWithText(dayOf(PUBLISHED)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.updates_detail_whats_new)).assertIsDisplayed()
        compose.onNodeWithText("Highlights").assertIsDisplayed()
        compose.onNodeWithText("The row opens this page").assertIsDisplayed()
        compose.onNodeWithText("Smaller fixes under the hood.").assertIsDisplayed()

        compose.onNodeWithText(label(R.string.updates_detail_open_release)).performClick()
        compose.waitForIdle()

        val started = shadowOf(compose.activity).nextStartedActivity
        assertEquals("the control opens the release page", Intent.ACTION_VIEW, started?.action)
        assertEquals(RELEASE_URL, started?.data?.toString())
    }

    @Test
    fun `a pending prerelease is announced by name and keeps its release`() {
        val dev = Release(
            version = DEV_VERSION,
            body = "Rolling dev build.\n\n- Newest main",
            publishedAt = DEV_PUBLISHED,
            prerelease = true,
            htmlUrl = DEV_URL,
            name = DEV_NAME,
            assetName = "liftinghub-dev.apk",
            assetSize = 13_550_413L,
            assetSha256 = "e8be84c",
            assetUpdatedAt = 1_766_600_000_000L,
            assetUrl = "https://github.com/Rob-The-Coder/LiftingHub/releases/download/dev-latest/liftinghub-dev.apk",
        )
        showPage(
            state = UpdateState.Available(DEV_NAME, prerelease = true),
            releases = listOf(dev),
        )

        compose.onNodeWithText(
            compose.activity.getString(R.string.updates_available_prerelease, DEV_NAME),
        ).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.updates_detail_version)).assertIsDisplayed()
        compose.onNodeWithText(DEV_NAME).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.updates_detail_published)).assertIsDisplayed()
        compose.onNodeWithText(dayOf(DEV_PUBLISHED)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.updates_detail_whats_new)).assertIsDisplayed()
        compose.onNodeWithText("Rolling dev build.").assertIsDisplayed()

        compose.onNodeWithText(label(R.string.updates_detail_open_release)).performClick()
        compose.waitForIdle()

        val started = shadowOf(compose.activity).nextStartedActivity
        assertEquals("the control opens the release page", Intent.ACTION_VIEW, started?.action)
        assertEquals(DEV_URL, started?.data?.toString())
    }

    @Test
    fun `a pending release with no parsed day drops the published tile`() {
        showPage(
            state = UpdateState.Available(PENDING),
            releases = listOf(release(publishedAt = null)),
        )

        compose.onNodeWithText(PENDING).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.updates_detail_published)).assertDoesNotExist()
        compose.onNodeWithText(label(R.string.updates_detail_open_release)).assertIsDisplayed()
    }

    @Test
    fun `failed draws the error headline and no tiles`() {
        showPage(state = UpdateState.Failed, lastCheck = STAMP)

        compose.onNodeWithText(label(R.string.updates_failed)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.updates_detail_version)).assertDoesNotExist()
        compose.onNodeWithText(label(R.string.updates_detail_last_check)).assertDoesNotExist()
        compose.onNodeWithText(label(R.string.updates_detail_retry)).assertIsDisplayed()
    }

    @Test
    fun `checking keeps the last settled tiles under its own headline, the control disabled`() {
        showPage(
            state = UpdateState.Checking,
            settledState = UpdateState.UpToDate,
            lastCheck = STAMP,
        )

        compose.onNodeWithText(label(R.string.updates_checking)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.updates_detail_up_to_date)).assertDoesNotExist()
        compose.onNodeWithText(label(R.string.updates_detail_version)).assertIsDisplayed()
        compose.onNodeWithText(VERSION).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.updates_detail_last_check)).assertIsDisplayed()
        // The control keeps the settled state's action and takes no tap while the check runs.
        compose.onNodeWithText(label(R.string.updates_detail_check)).assertIsNotEnabled()
    }

    @Test
    fun `checking before anything settled keeps the version and the stamp`() {
        showPage(state = UpdateState.Checking, settledState = null, lastCheck = STAMP)

        // The first check after a fresh start: the tiles hold the facts the page already had, so
        // the page never blanks under "Checking…" while the answer is in flight.
        compose.onNodeWithText(label(R.string.updates_checking)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.updates_detail_up_to_date)).assertDoesNotExist()
        compose.onNodeWithText(label(R.string.updates_detail_version)).assertIsDisplayed()
        compose.onNodeWithText(VERSION).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.updates_detail_last_check)).assertIsDisplayed()
        compose.onNodeWithText(timeOf(STAMP)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.updates_detail_check)).assertIsNotEnabled()
    }
}
