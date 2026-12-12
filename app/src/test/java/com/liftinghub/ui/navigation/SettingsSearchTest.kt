package com.liftinghub.ui.navigation

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.AnnotatedString
import com.liftinghub.R
import com.liftinghub.ui.haptics.AppHaptic
import com.liftinghub.ui.haptics.AppHapticsProvider
import com.liftinghub.ui.haptics.HapticPlayer
import com.liftinghub.ui.theme.LiftingHubTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Pins the hub's in-settings search field: the pill's geometry under the header, the accessible
 * name the hint gives it in every state, and the one query that filters both sections, from a label
 * match through the empty line and back.
 *
 * The shell is rendered by Robolectric rather than an emulator, so it runs in
 * `:app:testDebugUnitTest` with the rest of the JVM tests.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SettingsSearchTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var density = 1f
    private val haptics = RecordingHaptics()

    private class RecordingHaptics : HapticPlayer {
        val performed = mutableListOf<AppHaptic>()

        override fun invoke(event: AppHaptic) {
            performed += event
        }
    }

    private fun label(@StringRes id: Int): String = compose.activity.getString(id)

    private fun px(dp: Float): Float = dp * density

    private fun show() {
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                density = LocalDensity.current.density
                AppHapticsProvider(player = haptics) {
                    LiftingShell()
                }
            }
        }
        compose.waitForIdle()
    }

    /** The way in: the account action opens the card, then its Settings row opens the hub. */
    private fun openSettings() {
        compose.onNodeWithContentDescription(label(R.string.profile)).performClick()
        compose.waitForIdle()
        compose.onNodeWithText(label(R.string.profile_settings)).performClick()
        compose.waitForIdle()
    }

    /** The pill: the field's own node, named by the hint, so it is one boundable target. */
    private fun field() = compose.onNodeWithContentDescription(label(R.string.settings_search_hint))

    /** Typing through the field's own semantics action, the way the shell hands the query down. */
    private fun type(text: String) {
        compose.onNode(hasSetTextAction())
            .performSemanticsAction(SemanticsActions.SetText) { setText ->
                setText(AnnotatedString(text))
            }
        compose.waitForIdle()
    }

    @Test
    fun `the field is a 56dp pill at the page margins, 24dp above the first label`() {
        show()
        openSettings()

        val window = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val field = field().fetchSemanticsNode().boundsInRoot
        assertEquals("the field is one 56dp pill", px(56f), field.height, px(0.5f))
        assertEquals(
            "the field starts at the 16dp page margin",
            window.left + px(16f),
            field.left,
            px(0.5f),
        )
        assertEquals(
            "the field spans both margins",
            window.width - px(32f),
            field.width,
            px(0.5f),
        )

        val label = compose.onNodeWithText(label(R.string.settings_interface))
            .fetchSemanticsNode().boundsInRoot
        assertEquals(
            "the first label sits 24dp under the field",
            label.top - px(24f),
            field.bottom,
            px(0.75f),
        )
    }

    @Test
    fun `update finds the App update row`() {
        show()
        openSettings()

        type("update")

        compose.onNodeWithText(label(R.string.settings_updates)).assertIsDisplayed()
    }

    @Test
    fun `the Application rows sit 4dp apart`() {
        show()
        openSettings()

        // The unfiltered hub is the state 024's 378px slab was measured in, and these are the two
        // merged row nodes the other cases already resolve by their titles.
        val updates = compose.onNodeWithText(label(R.string.settings_updates))
            .fetchSemanticsNode().boundsInRoot
        val info = compose.onNodeWithText(label(R.string.settings_info))
            .fetchSemanticsNode().boundsInRoot

        assertEquals(
            "the Application cards keep the group's 4dp gap",
            px(4f),
            info.top - updates.bottom,
            px(0.75f),
        )
    }

    @Test
    fun `release notes finds the App update row`() {
        show()
        openSettings()

        type("release notes")

        compose.onNodeWithText(label(R.string.settings_updates)).assertIsDisplayed()
    }

    @Test
    fun `the query filters both groups and clearing brings them back`() {
        show()
        openSettings()

        // The field is named once, and the name is on the node that types: the hint is the
        // field's description, never a second text node.
        field().assertIsDisplayed()
        field().assert(hasSetTextAction())
        compose.onAllNodesWithText(label(R.string.settings_search_hint)).assertCountEquals(0)

        type("info")
        // The name survives the first character, so the field still says what it searches.
        field().assertIsDisplayed()
        compose.onNodeWithText(label(R.string.settings_info)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.settings_appearance)).assertDoesNotExist()
        compose.onNodeWithText(label(R.string.settings_interface)).assertDoesNotExist()

        type("interface")
        compose.onNodeWithText(label(R.string.settings_interface)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.settings_appearance)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.settings_info)).assertDoesNotExist()

        type("zzz")
        compose.onNodeWithText(label(R.string.settings_search_empty)).assertIsDisplayed()
        compose.onAllNodesWithText(label(R.string.settings_appearance)).assertCountEquals(0)
        compose.onAllNodesWithText(label(R.string.settings_info)).assertCountEquals(0)

        type("")
        compose.onNodeWithText(label(R.string.settings_interface)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.settings_application)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.settings_appearance)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.settings_info)).assertIsDisplayed()
        field().assertIsDisplayed()
        compose.onAllNodesWithText(label(R.string.settings_search_hint)).assertCountEquals(0)
    }
}
