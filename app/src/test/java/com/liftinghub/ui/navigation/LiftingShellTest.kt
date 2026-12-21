package com.liftinghub.ui.navigation

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.AnnotatedString
import com.liftinghub.R
import com.liftinghub.ui.theme.LiftingHubTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Pins the shell's page transition by where it lands: a tab tap must show the new page, and
 * coming back must render the first page again. The two pages overlap for the length of the
 * cross-fade, so nothing here asserts that the outgoing page is gone.
 *
 * The shell is rendered by Robolectric rather than an emulator, so it runs in
 * `:app:testDebugUnitTest` with the rest of the JVM tests.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LiftingShellTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var density = 1f

    private fun px(dp: Float): Float = dp * density

    private fun show() {
        compose.setContent {
            LiftingHubTheme {
                density = LocalDensity.current.density
                LiftingShell()
            }
        }
        compose.waitForIdle()
    }

    private fun label(@StringRes id: Int): String = compose.activity.getString(id)

    private fun tab(@StringRes id: Int) = compose.onNode(hasText(label(id)) and isSelectable())

    private fun directionButton(ascending: Boolean) = compose.onNodeWithContentDescription(
        label(
            if (ascending) {
                R.string.exercises_sort_ascending
            } else {
                R.string.exercises_sort_descending
            },
        ),
    )

    private fun chooseSortKey(@StringRes id: Int) {
        compose.onNode(hasText(label(id)) and isSelectable()).performClick()
        compose.waitForIdle()
    }

    /** Typing through the field's own semantics action, the way the library hands the query down. */
    private fun type(text: String) {
        compose.onNode(hasSetTextAction())
            .performSemanticsAction(SemanticsActions.SetText) { setText ->
                setText(AnnotatedString(text))
            }
        compose.waitForIdle()
    }

    private fun fieldText(): String =
        compose.onNode(hasSetTextAction())
            .fetchSemanticsNode()
            .config[SemanticsProperties.EditableText]
            .text

    /**
     * Opens the library and puts it in a recognizable state: Categories pill, Exercise count sort
     * descending, List view, search open with a query that keeps the Snatch row.
     */
    private fun openLibraryWithState() {
        tab(R.string.nav_exercises).performClick()
        compose.waitForIdle()

        compose.onNode(hasContentDescription(label(R.string.exercises_categories)) and isSelectable())
            .performClick()
        compose.waitForIdle()

        compose.onNodeWithText(label(R.string.exercises_sort_name)).performClick()
        compose.waitForIdle()
        chooseSortKey(R.string.exercises_sort_count)
        compose.onNodeWithText(label(R.string.exercises_sort_count)).assertIsDisplayed()
        directionButton(ascending = true).performClick()
        compose.waitForIdle()
        directionButton(ascending = false).assertIsDisplayed()

        compose.onNodeWithContentDescription(label(R.string.exercises_view_list)).performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription(label(R.string.exercises_search)).performClick()
        compose.waitForIdle()
        type("sn")
        compose.onNodeWithContentDescription(label(R.string.exercises_search_categories)).assertExists()
        compose.onNodeWithText("Snatch").assertIsDisplayed()
    }

    private fun assertLibraryStateRestored() {
        compose.onNode(hasContentDescription(label(R.string.exercises_categories)) and isSelectable())
            .assertIsSelected()
        compose.onNodeWithText(label(R.string.exercises_sort_count)).assertIsDisplayed()
        directionButton(ascending = false).assertIsDisplayed()
        compose.onNodeWithContentDescription(label(R.string.exercises_view_list)).assertIsSelected()
        compose.onNodeWithContentDescription(label(R.string.exercises_close_search)).assertExists()
        compose.onNodeWithContentDescription(label(R.string.exercises_search_categories)).assertExists()
        assertEquals("the query is kept", "sn", fieldText())
        compose.onNodeWithText("Snatch").assertIsDisplayed()
    }

    private fun openSnatchCategory() {
        compose.onNodeWithText("Snatch").performClick()
        compose.waitForIdle()
    }

    private fun assertDetailShown() {
        compose.onNodeWithContentDescription(label(R.string.back)).assertIsDisplayed()
        compose.onNodeWithText("Snatch").assertIsDisplayed()
        compose.onNodeWithText("96 exercises").assertIsDisplayed()
        compose.onNodeWithText(label(R.string.exercises_category_description_placeholder))
            .assertIsDisplayed()
    }

    private fun assertChromeHidden() {
        compose.onNodeWithContentDescription(label(R.string.profile)).assertDoesNotExist()
        listOf(
            R.string.nav_home,
            R.string.nav_plan,
            R.string.nav_comp,
            R.string.nav_exercises,
        ).forEach { id -> compose.onNodeWithText(label(id)).assertDoesNotExist() }
    }

    @Test
    fun `a tab tap shows the new page and coming back shows the first page again`() {
        show()

        compose.onNodeWithText("Nothing logged yet.").assertIsDisplayed()

        listOf(
            R.string.nav_plan to label(R.string.plan_not_built),
            R.string.nav_comp to label(R.string.comp_title),
            // The Exercises screen is the library; "Snatch" labels its Snatch category tile.
            R.string.nav_exercises to "Snatch",
        ).forEach { (destination, marker) ->
            tab(destination).performClick()
            compose.waitForIdle()

            compose.onNodeWithText(marker).assertIsDisplayed()
        }

        tab(R.string.nav_home).performClick()
        compose.waitForIdle()

        compose.onNodeWithText("Nothing logged yet.").assertIsDisplayed()
    }

    @Test
    fun `the Exercises page starts flush under the top bar while the other tabs keep the inset`() {
        show()

        fun barBottom(): Float {
            val profile = compose.onNodeWithContentDescription(label(R.string.profile))
                .fetchSemanticsNode().boundsInRoot
            // The 40dp profile target is centred in the 64dp bar row, so the row's bottom is 12dp
            // below its bottom.
            return profile.bottom + px(12f)
        }

        fun assertPageInset(tab: String, nodeTop: Float) {
            assertEquals(
                "$tab keeps its 8dp page inset",
                px(8f),
                nodeTop - barBottom(),
                px(0.5f),
            )
        }

        assertPageInset(
            "Home",
            compose.onNodeWithText("Nothing logged yet.").fetchSemanticsNode().boundsInRoot.top,
        )

        tab(R.string.nav_plan).performClick()
        compose.waitForIdle()
        assertPageInset(
            "Plan",
            compose.onNodeWithText(label(R.string.plan_not_built))
                .fetchSemanticsNode().boundsInRoot.top,
        )

        tab(R.string.nav_comp).performClick()
        compose.waitForIdle()
        assertPageInset(
            "Comp",
            compose.onNodeWithText(label(R.string.comp_not_built))
                .fetchSemanticsNode().boundsInRoot.top,
        )

        tab(R.string.nav_exercises).performClick()
        compose.waitForIdle()
        val pill = compose.onNode(
            hasContentDescription(label(R.string.exercises_categories)) and isSelectable(),
        ).fetchSemanticsNode().boundsInRoot
        assertEquals(
            "the Exercises shelf's hit area starts 1dp under the bar, so the page has no top inset",
            px(1f),
            pill.top - barBottom(),
            px(0.5f),
        )
    }

    @Test
    fun `a category tile opens the detail without the top bar or tabs`() {
        show()
        tab(R.string.nav_exercises).performClick()
        compose.waitForIdle()

        compose.onNodeWithText("Snatch").performClick()
        compose.waitForIdle()

        assertDetailShown()
        assertChromeHidden()
    }

    @Test
    fun `opening a category and popping back keeps the library state`() {
        show()
        openLibraryWithState()

        openSnatchCategory()
        assertDetailShown()
        assertChromeHidden()

        compose.onNodeWithContentDescription(label(R.string.back)).performClick()
        compose.waitForIdle()

        assertLibraryStateRestored()
    }

    @Test
    fun `recreating the activity while the detail is open restores the route and the library state`() {
        show()
        openLibraryWithState()
        openSnatchCategory()
        assertDetailShown()

        compose.activityRule.scenario.recreate()
        // The host ComponentActivity does not set its own content, so attach it again; the
        // rememberSaveable state comes back from the activity's restored saved instance state.
        show()

        assertDetailShown()
        compose.onNodeWithContentDescription(label(R.string.back)).performClick()
        compose.waitForIdle()

        assertLibraryStateRestored()
    }
}
