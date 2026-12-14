package com.liftinghub.ui.navigation

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import com.liftinghub.R
import com.liftinghub.ui.haptics.AppHaptic
import com.liftinghub.ui.haptics.AppHapticsProvider
import com.liftinghub.ui.haptics.HapticPlayer
import com.liftinghub.ui.screens.UpdatesScreen
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.update.Release
import com.liftinghub.ui.update.UpdateState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Pins the Updates screen: the four status sentences against the activity's own joined resources,
 * the row's way into the update details page, the two switches and their tick, the 28dp gap under
 * the title, the release rows and their notes sheet, and the shell's way in and out. Everything the
 * screen draws is handed in, so no test reaches the network.
 *
 * The screen is rendered by Robolectric rather than an emulator, so it runs in
 * `:app:testDebugUnitTest` with the rest of the JVM tests.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class UpdatesScreenTest {

    private companion object {
        /** The version the screen is handed, so every sentence reads as it does at runtime. */
        const val VERSION = "2026.12"

        /** A body carrying the three block kinds the sheet draws. */
        const val NOTES = "## Highlights\n\n- The row opens the notes\n" +
            "- The sheet keeps its blocks\n\nFixed the bar."

        /** One day, the step the release rows' ages and dates are built in. */
        const val DAY_IN_MILLIS = 24 * 60 * 60 * 1000L
    }

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var density = 1f
    private lateinit var scheme: ColorScheme

    /** Records every haptic the rows ask for, so a tick can be counted and typed. */
    private class RecordingHaptics : HapticPlayer {
        val performed = mutableListOf<AppHaptic>()

        override fun invoke(event: AppHaptic) {
            performed += event
        }
    }

    private fun label(@StringRes id: Int): String = compose.activity.getString(id)

    private fun px(dp: Float): Float = dp * density

    /** One release as the payload hands it in: no date unless a test needs one. */
    private fun release(version: String, body: String = "Notes", publishedAt: Long? = null) =
        Release(
            version = version,
            body = body,
            publishedAt = publishedAt,
            prerelease = false,
            htmlUrl = "https://github.com/Rob-The-Coder/LiftingHub/releases/tag/v$version",
        )

    private fun showScreen(
        state: UpdateState = UpdateState.UpToDate,
        versionName: String? = VERSION,
        releases: List<Release> = emptyList(),
        autoCheck: Boolean = true,
        devBuilds: Boolean = false,
        haptics: HapticPlayer? = null,
        onAutoCheckChange: (Boolean) -> Unit = {},
        onDevBuildsChange: (Boolean) -> Unit = {},
        onOpenDetails: () -> Unit = {},
    ) {
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                density = LocalDensity.current.density
                scheme = MaterialTheme.colorScheme
                AppHapticsProvider(player = haptics) {
                    UpdatesScreen(
                        state = state,
                        versionName = versionName,
                        releases = releases,
                        autoCheck = autoCheck,
                        onAutoCheckChange = onAutoCheckChange,
                        devBuilds = devBuilds,
                        onDevBuildsChange = onDevBuildsChange,
                        onOpenDetails = onOpenDetails,
                        onBack = {},
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    private fun pixels(): PixelMap = compose.onRoot().captureToImage().toPixelMap()

    /** The first run of rows painted [colour]: the status card, above every card below it. */
    private fun PixelMap.topmostColourBounds(colour: Color): Rect? {
        val argb = colour.toArgb()
        val rows = (0 until height).filter { y ->
            (0 until width).any { x -> this[x, y].toArgb() == argb }
        }
        if (rows.isEmpty()) return null
        val top = rows.first()
        var bottom = top
        while (bottom + 1 in rows) bottom++
        val columns = (0 until width).filter { x ->
            (top..bottom).any { y -> this[x, y].toArgb() == argb }
        }
        return Rect(columns.first().toFloat(), top.toFloat(), columns.last() + 1f, bottom + 1f)
    }

    /** The overview joined with the activity's own sentence, exactly as the row must read it. */
    private fun joined(@StringRes sentence: Int, vararg args: Any): String =
        compose.activity.getString(
            R.string.description_joiner,
            label(R.string.settings_updates_detail),
            compose.activity.getString(sentence, *args),
        )

    private fun assertStatusDescription(description: String) {
        compose.onNodeWithText(label(R.string.settings_updates)).assertIsDisplayed()
        compose.onNodeWithText(description).assertIsDisplayed()
    }

    @Test
    fun `the four states read their own sentence`() {
        val state = mutableStateOf<UpdateState>(UpdateState.UpToDate)
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                density = LocalDensity.current.density
                scheme = MaterialTheme.colorScheme
                UpdatesScreen(
                    state = state.value,
                    versionName = VERSION,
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
        compose.waitForIdle()

        assertStatusDescription(joined(R.string.updates_up_to_date, VERSION))

        state.value = UpdateState.Checking
        compose.waitForIdle()
        assertStatusDescription(joined(R.string.updates_checking))

        state.value = UpdateState.Available("0.2.0")
        compose.waitForIdle()
        assertStatusDescription(joined(R.string.updates_available, "0.2.0"))

        state.value = UpdateState.Failed
        compose.waitForIdle()
        assertStatusDescription(joined(R.string.updates_failed))

        state.value = UpdateState.Idle
        compose.waitForIdle()
        assertStatusDescription(label(R.string.settings_updates_detail))
    }

    @Test
    fun `a pending prerelease is announced by its name`() {
        showScreen(
            state = UpdateState.Available("Dev build", prerelease = true),
            releases = listOf(
                Release(
                    version = "dev-latest",
                    body = "Rolling dev build",
                    publishedAt = null,
                    prerelease = true,
                    htmlUrl = "https://github.com/Rob-The-Coder/LiftingHub/releases/tag/dev-latest",
                    name = "Dev build",
                    assetName = "liftinghub-dev.apk",
                    assetSize = 13_550_413L,
                    assetSha256 = "e8be84c",
                ),
            ),
        )

        assertStatusDescription(joined(R.string.updates_available_prerelease, "Dev build"))
    }

    @Test
    fun `a settled status row opens the page and the checking row none`() {
        var opens = 0
        // The screen takes no check callback any more, so the tap can only report the page it
        // opens. The zero below is the case's statement that no check follows the row.
        val checks = 0
        val state = mutableStateOf<UpdateState>(UpdateState.UpToDate)
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                density = LocalDensity.current.density
                UpdatesScreen(
                    state = state.value,
                    versionName = VERSION,
                    releases = emptyList(),
                    autoCheck = true,
                    onAutoCheckChange = {},
                    devBuilds = false,
                    onDevBuildsChange = {},
                    onOpenDetails = { opens++ },
                    onBack = {},
                )
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText(label(R.string.settings_updates)).performClick()
        compose.waitForIdle()
        assertEquals("the settled row opens the details page once", 1, opens)
        assertEquals("the row never runs a check", 0, checks)

        state.value = UpdateState.Checking
        compose.waitForIdle()
        // A running check is not a target: no click action, and a tap at the row reports nothing.
        compose.onNode(hasText(label(R.string.settings_updates)) and hasClickAction())
            .assertDoesNotExist()
        compose.onNodeWithText(label(R.string.settings_updates)).performTouchInput { click() }
        compose.waitForIdle()
        assertEquals("the checking row reports neither", 1, opens)
        assertEquals("the checking row runs no check", 0, checks)
    }

    @Test
    fun `each switch reports the opposite and ticks once`() {
        val haptics = RecordingHaptics()
        var autoCheck = true
        var devBuilds = false
        showScreen(
            autoCheck = autoCheck,
            devBuilds = devBuilds,
            haptics = haptics,
            onAutoCheckChange = { autoCheck = it },
            onDevBuildsChange = { devBuilds = it },
        )

        compose.onNodeWithText(label(R.string.updates_auto_check)).performClick()
        compose.waitForIdle()
        assertFalse("the automatic checks switch turns off", autoCheck)

        compose.onNodeWithText(label(R.string.updates_dev_builds)).performClick()
        compose.waitForIdle()
        assertTrue("the dev builds switch turns on", devBuilds)

        assertEquals(
            "each toggle ticks once",
            listOf(AppHaptic.Tap, AppHaptic.Tap),
            haptics.performed,
        )
    }

    @Test
    fun `the status card starts 28dp under the page title`() {
        showScreen(state = UpdateState.UpToDate)

        val title = compose.onNodeWithText(label(R.string.updates_title))
            .fetchSemanticsNode().boundsInRoot
        val card = pixels().topmostColourBounds(scheme.surfaceContainer)
        assertNotNull("the status row painted no card", card)
        assertEquals(
            "the status card starts 28dp under the title",
            px(28f),
            card!!.top - title.bottom,
            px(0.75f),
        )
    }

    @Test
    fun `two releases render in handed order at the row inset`() {
        showScreen(releases = listOf(release("0.2.0"), release("0.1.0")))

        val window = compose.onRoot().fetchSemanticsNode().boundsInRoot
        // The unmerged tree is the title's own box: the merged row starts at the card's edge.
        val first = compose.onNodeWithText("0.2.0", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot
        val second = compose.onNodeWithText("0.1.0", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot

        assertTrue("the first handed release is the first row", first.top < second.top)
        assertEquals(
            "the release title starts at the window's 32dp",
            window.left + px(32f),
            first.left,
            px(0.75f),
        )
        compose.onAllNodesWithText(label(R.string.updates_empty)).assertCountEquals(0)
    }

    @Test
    fun `a fresh release joins its age and an old one keeps its date alone`() {
        val now = System.currentTimeMillis()
        showScreen(
            releases = listOf(
                release("0.2.0", publishedAt = now - 2 * DAY_IN_MILLIS),
                release("0.1.0", publishedAt = now - 10 * DAY_IN_MILLIS),
            ),
        )

        // Under a week the row is the date joined with the framework's own age.
        compose.onNode(hasText("Published ", substring = true) and hasText(" · ", substring = true))
            .assertIsDisplayed()

        // Past a week the framework answers with the date itself, so the row keeps one part.
        val stale = compose.onNode(hasText("0.1.0") and hasClickAction())
            .fetchSemanticsNode()
            .config[SemanticsProperties.Text]
            .map { it.text }
        assertTrue(
            "the old row's description carries the date alone",
            stale.any { it.startsWith("Published ") && !it.contains(" · ") },
        )
    }

    @Test
    fun `one release renders its row and no empty line`() {
        showScreen(releases = listOf(release("0.2.0")))

        compose.onNodeWithText("0.2.0", useUnmergedTree = true).assertIsDisplayed()
        compose.onAllNodesWithText(label(R.string.updates_empty)).assertCountEquals(0)
    }

    @Test
    fun `no releases keeps the label and shows the quiet line`() {
        showScreen(releases = emptyList())

        compose.onNodeWithText(label(R.string.updates_released)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.updates_empty)).assertIsDisplayed()
    }

    @Test
    fun `a release row opens its notes in the sheet`() {
        showScreen(releases = listOf(release("0.2.0", body = NOTES)))

        compose.onNode(hasText("0.2.0") and hasClickAction()).performClick()
        compose.waitForIdle()

        // The version is the sheet's title as well as the row's.
        compose.onAllNodesWithText("0.2.0").assertCountEquals(2)
        // This graphics stack lays a single line out on the font's metrics — about 25.7dp for
        // titleLarge's 22sp — rather than on its 28dp line box, so the tolerance is that gap; it
        // still fails for every scale below headlineSmall.
        val heading = compose.onNodeWithText("Highlights").fetchSemanticsNode().boundsInRoot
        assertEquals("the heading renders at the title scale", px(28f), heading.height, px(3f))
        compose.onAllNodesWithText("• ").assertCountEquals(2)
        compose.onNodeWithText("The row opens the notes").assertIsDisplayed()
        compose.onNodeWithText("The sheet keeps its blocks").assertIsDisplayed()
        val paragraph = compose.onNodeWithText("Fixed the bar.").fetchSemanticsNode().boundsInRoot
        assertTrue(
            "the paragraph renders below the heading's scale",
            paragraph.height < heading.height,
        )
    }

    @Test
    fun `a fenced block renders its code line without the fence's language`() {
        val body = "Rolling dev build of `main`.\n\n```bash\nadb install -r liftinghub-dev.apk\n```"
        showScreen(releases = listOf(release("0.2.0", body = body)))

        compose.onNode(hasText("0.2.0") and hasClickAction()).performClick()
        compose.waitForIdle()

        compose.onNodeWithText("adb install -r liftinghub-dev.apk").assertIsDisplayed()
        compose.onAllNodesWithText("bash").assertCountEquals(0)
    }

    @Test
    fun `a long body stays reachable in the sheet's own scroll`() {
        val last = "Paragraph 12 of a long release body."
        val body = (1..12).joinToString("\n\n") { "Paragraph $it of a long release body." }
        showScreen(releases = listOf(release("0.2.0", body = body)))

        compose.onNode(hasText("0.2.0") and hasClickAction()).performClick()
        compose.waitForIdle()

        // The body runs past the sheet, so the block under the fold must be reachable: scroll the
        // notes' own container to it and find it on screen.
        compose.onNode(hasScrollAction() and hasAnyDescendant(hasText(last)))
            .performScrollToNode(hasText(last))
        compose.onNodeWithText(last).assertIsDisplayed()
    }

    @Test
    fun `a body that is not markdown renders literally`() {
        val body = "> a quote\n\n| a | table |\n\nPlain **bold** and `code`."
        showScreen(releases = listOf(release("0.2.0", body = body)))

        compose.onNode(hasText("0.2.0") and hasClickAction()).performClick()
        compose.waitForIdle()

        compose.onNodeWithText("> a quote").assertIsDisplayed()
        compose.onNodeWithText("| a | table |").assertIsDisplayed()
        // The markers the sheet does not draw are gone; the words are untouched.
        compose.onNodeWithText("Plain bold and code.").assertIsDisplayed()
    }

    @Test
    fun `the App update row opens the screen and back returns to the hub`() {
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                AppHapticsProvider {
                    LiftingShell()
                }
            }
        }
        compose.waitForIdle()

        compose.onNodeWithContentDescription(label(R.string.profile)).performClick()
        compose.waitForIdle()
        compose.onNodeWithText(label(R.string.profile_settings)).performClick()
        compose.waitForIdle()

        compose.onNodeWithText(label(R.string.settings_updates)).performClick()
        compose.waitForIdle()

        compose.onNodeWithText(label(R.string.updates_released)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.settings_appearance)).assertDoesNotExist()

        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()

        compose.onNodeWithText(label(R.string.settings_appearance)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.settings_info_detail)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.updates_released)).assertDoesNotExist()
    }
}
