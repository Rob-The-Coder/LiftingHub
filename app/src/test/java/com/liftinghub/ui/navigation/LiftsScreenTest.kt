package com.liftinghub.ui.navigation

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.AnnotatedString
import com.liftinghub.R
import com.liftinghub.data.Exercise
import com.liftinghub.ui.haptics.AppHaptic
import com.liftinghub.ui.haptics.AppHapticsProvider
import com.liftinghub.ui.haptics.HapticPlayer
import com.liftinghub.ui.screens.LiftsScreen
import com.liftinghub.ui.theme.LiftingHubTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Pins the exercise library over a small injected catalogue: the pill shelf, the sort split
 * button and its anchored menu, the List/Grid segments, the search-open field and its empty
 * sentence, and that dead tiles, rows and the three-dot do nothing while accepted changes tick
 * `AppHaptic.Tap` exactly once.
 *
 * The screen is rendered by Robolectric rather than an emulator, so it runs in
 * `:app:testDebugUnitTest` with the rest of the JVM tests.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LiftsScreenTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var density = 1f
    private val haptics = RecordingHaptics()
    private val opened = mutableListOf<String>()

    private class RecordingHaptics : HapticPlayer {
        val performed = mutableListOf<AppHaptic>()

        override fun invoke(event: AppHaptic) {
            performed += event
        }
    }

    /** Three categories in first-seen order — Snatch, Clean, Jerk — with two/three/two exercises. */
    private val catalogue = listOf(
        exercise(0, "Snatch Balance", "Snatch"),
        exercise(1, "Snatch Pull", "Snatch"),
        exercise(2, "Clean High Pull", "Clean"),
        exercise(3, "Power Position", "Clean"),
        exercise(4, "Clean Pull", "Clean"),
        exercise(5, "Push Jerk", "Jerk"),
        exercise(6, "Split Jerk", "Jerk"),
    )

    private fun exercise(ordinal: Int, name: String, category: String) = Exercise(
        name = name,
        category = category,
        youtubeUrl = "https://example.com/watch?v=$ordinal",
        catalystUrl = "https://example.com/exercise/$ordinal",
        description = "A sample exercise.",
        ordinal = ordinal,
    )

    private fun label(@StringRes id: Int): String = compose.activity.getString(id)

    private fun px(dp: Float): Float = dp * density

    private fun show() {
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                density = LocalDensity.current.density
                AppHapticsProvider(player = haptics) {
                    LiftsScreen(
                        exercises = catalogue,
                        onOpenCategory = { opened += it },
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    private fun assertTicks(expected: Int, message: String) {
        compose.waitForIdle()
        assertEquals("$message ticks $expected time(s)", expected, haptics.performed.size)
        haptics.performed.forEach { event ->
            assertEquals("$message uses the selection tick", AppHaptic.Tap, event)
        }
    }

    private fun pill(@StringRes id: Int) =
        compose.onNode(hasContentDescription(label(id)) and isSelectable())

    private fun segment(@StringRes id: Int) = compose.onNodeWithContentDescription(label(id))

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

    /** The labels must appear in the given order: top to bottom, then left to right. */
    private fun assertOrder(expected: List<String>) {
        val bounds = expected.associateWith { title ->
            compose.onNodeWithText(title).fetchSemanticsNode().boundsInRoot
        }
        val actual = expected.sortedWith(
            compareBy({ bounds.getValue(it).top }, { bounds.getValue(it).left }),
        )
        assertEquals("the visible order", expected, actual)
    }

    @Test
    fun `Categories is selected on open and the pill selection is single`() {
        show()

        pill(R.string.exercises_categories).assertIsSelected()
        pill(R.string.nav_exercises).assertIsNotSelected()
        assertTicks(0, "opening the library")

        // Re-tapping the selected pill changes nothing and ticks nothing.
        pill(R.string.exercises_categories).performClick()
        compose.waitForIdle()
        pill(R.string.exercises_categories).assertIsSelected()
        pill(R.string.nav_exercises).assertIsNotSelected()
        assertTicks(0, "re-tapping the selected pill")

        pill(R.string.nav_exercises).performClick()
        compose.waitForIdle()
        pill(R.string.nav_exercises).assertIsSelected()
        pill(R.string.exercises_categories).assertIsNotSelected()
        assertTicks(1, "switching pills")

        pill(R.string.exercises_categories).performClick()
        compose.waitForIdle()
        pill(R.string.exercises_categories).assertIsSelected()
        pill(R.string.nav_exercises).assertIsNotSelected()
        assertTicks(2, "switching back")
    }

    @Test
    fun `the Exercises pill shows the catalogue and each pill offers its sort keys`() {
        show()

        // Categories offers Name and Exercise count.
        compose.onNodeWithText(label(R.string.exercises_sort_name)).performClick()
        compose.waitForIdle()
        assertTicks(1, "opening the Categories sort menu")
        compose.onNode(hasText(label(R.string.exercises_sort_name)) and isSelectable())
            .assertIsDisplayed()
            .assertIsSelected()
        compose.onNode(hasText(label(R.string.exercises_sort_count)) and isSelectable())
            .assertIsDisplayed()
        compose.onNodeWithText(label(R.string.exercises_sort_category)).assertDoesNotExist()
        chooseSortKey(R.string.exercises_sort_name)
        assertTicks(2, "choosing the selected Name key")

        // The Exercises pill shows all seven injected exercises, and its menu offers Category.
        pill(R.string.nav_exercises).performClick()
        compose.waitForIdle()
        assertTicks(3, "switching to Exercises")
        listOf(
            "Snatch Balance",
            "Snatch Pull",
            "Clean High Pull",
            "Power Position",
            "Clean Pull",
            "Push Jerk",
            "Split Jerk",
        ).forEach { name -> compose.onNodeWithText(name).assertIsDisplayed() }

        compose.onNodeWithText(label(R.string.exercises_sort_name)).performClick()
        compose.waitForIdle()
        assertTicks(4, "opening the Exercises sort menu")
        compose.onNode(hasText(label(R.string.exercises_sort_name)) and isSelectable())
            .assertIsDisplayed()
        compose.onNode(hasText(label(R.string.exercises_sort_category)) and isSelectable())
            .assertIsDisplayed()
        compose.onNodeWithText(label(R.string.exercises_sort_count)).assertDoesNotExist()
    }

    @Test
    fun `selecting a sort key and flipping direction reorders the visible labels`() {
        show()

        // Categories' default Name ascending: Clean, Jerk, Snatch.
        assertOrder(listOf("Clean", "Jerk", "Snatch"))
        assertTicks(0, "opening the library")

        compose.onNodeWithText(label(R.string.exercises_sort_name)).performClick()
        compose.waitForIdle()
        assertTicks(1, "opening the sort menu")
        chooseSortKey(R.string.exercises_sort_count)
        assertTicks(2, "choosing Exercise count")
        compose.onNodeWithText(label(R.string.exercises_sort_count)).assertIsDisplayed()
        // Count ascending, ties by name: Jerk (2), Snatch (2), Clean (3).
        assertOrder(listOf("Jerk", "Snatch", "Clean"))

        directionButton(ascending = true).performClick()
        compose.waitForIdle()
        assertTicks(3, "flipping the direction")
        directionButton(ascending = false).assertIsDisplayed()
        // The descending comparison reverses the count order.
        assertOrder(listOf("Clean", "Snatch", "Jerk"))

        directionButton(ascending = false).performClick()
        compose.waitForIdle()
        assertTicks(4, "flipping the direction back")
        directionButton(ascending = true).assertIsDisplayed()
        assertOrder(listOf("Jerk", "Snatch", "Clean"))
    }

    @Test
    fun `the Exercises Category sort groups by category name then exercise name`() {
        show()
        pill(R.string.nav_exercises).performClick()
        compose.waitForIdle()
        assertTicks(1, "switching to Exercises")
        assertOrder(
            listOf(
                "Clean High Pull",
                "Clean Pull",
                "Power Position",
                "Push Jerk",
                "Snatch Balance",
                "Snatch Pull",
                "Split Jerk",
            ),
        )

        compose.onNodeWithText(label(R.string.exercises_sort_name)).performClick()
        compose.waitForIdle()
        assertTicks(2, "opening the sort menu")
        chooseSortKey(R.string.exercises_sort_category)
        assertTicks(3, "choosing Category")
        compose.onNodeWithText(label(R.string.exercises_sort_category)).assertIsDisplayed()
        assertOrder(
            listOf(
                "Clean High Pull",
                "Clean Pull",
                "Power Position",
                "Push Jerk",
                "Split Jerk",
                "Snatch Balance",
                "Snatch Pull",
            ),
        )

        directionButton(ascending = true).performClick()
        compose.waitForIdle()
        assertTicks(4, "flipping the direction")
        directionButton(ascending = false).assertIsDisplayed()
        assertOrder(
            listOf(
                "Snatch Pull",
                "Snatch Balance",
                "Split Jerk",
                "Push Jerk",
                "Power Position",
                "Clean Pull",
                "Clean High Pull",
            ),
        )
    }

    @Test
    fun `switching pills falls back to Name only when the key is not offered`() {
        show()

        // Categories: choose Exercise count, then flip to descending.
        compose.onNodeWithText(label(R.string.exercises_sort_name)).performClick()
        compose.waitForIdle()
        chooseSortKey(R.string.exercises_sort_count)
        assertTicks(2, "choosing Exercise count")
        directionButton(ascending = true).performClick()
        compose.waitForIdle()
        assertTicks(3, "flipping to descending")
        compose.onNodeWithText(label(R.string.exercises_sort_count)).assertIsDisplayed()
        directionButton(ascending = false).assertIsDisplayed()

        // Exercises does not offer Exercise count, so the key falls back to Name while the
        // direction and the pill's own listing stay as they were.
        pill(R.string.nav_exercises).performClick()
        compose.waitForIdle()
        assertTicks(4, "switching to Exercises")
        compose.onNodeWithText(label(R.string.exercises_sort_name)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.exercises_sort_count)).assertDoesNotExist()
        directionButton(ascending = false).assertIsDisplayed()
        assertOrder(
            listOf(
                "Split Jerk",
                "Snatch Pull",
                "Snatch Balance",
                "Push Jerk",
                "Power Position",
                "Clean Pull",
                "Clean High Pull",
            ),
        )

        // Categories offers Name, so switching back keeps the key and its direction.
        pill(R.string.exercises_categories).performClick()
        compose.waitForIdle()
        assertTicks(5, "switching back to Categories")
        compose.onNodeWithText(label(R.string.exercises_sort_name)).assertIsDisplayed()
        directionButton(ascending = false).assertIsDisplayed()
        assertOrder(listOf("Snatch", "Jerk", "Clean"))
    }

    @Test
    fun `Grid is the default and the List segment swaps tiles for rows`() {
        show()

        segment(R.string.exercises_view_grid).assertIsSelected()
        segment(R.string.exercises_view_list).assertIsNotSelected()
        compose.onAllNodesWithContentDescription(label(R.string.exercises_more_options))
            .assertCountEquals(0)
        assertTicks(0, "opening in Grid")

        // Re-tapping the selected segment changes nothing and ticks nothing.
        segment(R.string.exercises_view_grid).performClick()
        compose.waitForIdle()
        segment(R.string.exercises_view_grid).assertIsSelected()
        compose.onAllNodesWithContentDescription(label(R.string.exercises_more_options))
            .assertCountEquals(0)
        assertTicks(0, "re-tapping the selected Grid segment")

        segment(R.string.exercises_view_list).performClick()
        compose.waitForIdle()
        segment(R.string.exercises_view_list).assertIsSelected()
        segment(R.string.exercises_view_grid).assertIsNotSelected()
        assertTicks(1, "switching to List")
        compose.onAllNodesWithContentDescription(label(R.string.exercises_more_options))
            .assertCountEquals(3)
        compose.onNodeWithText("Clean").assertIsDisplayed()

        val more = compose
            .onAllNodesWithContentDescription(label(R.string.exercises_more_options))[0]
            .fetchSemanticsNode().boundsInRoot
        assertEquals("the three-dot target is 40dp wide", px(40f), more.width, px(0.5f))
        assertEquals("the three-dot target is 40dp tall", px(40f), more.height, px(0.5f))
        val clean = compose.onNodeWithText("Clean").fetchSemanticsNode().boundsInRoot
        val jerk = compose.onNodeWithText("Jerk").fetchSemanticsNode().boundsInRoot
        assertEquals(
            "the rows pitch at 64dp plus the 12dp list gap",
            px(76f),
            jerk.top - clean.top,
            px(1f),
        )

        // Re-tapping the selected List segment changes nothing and ticks nothing.
        segment(R.string.exercises_view_list).performClick()
        compose.waitForIdle()
        segment(R.string.exercises_view_list).assertIsSelected()
        assertTicks(1, "re-tapping the selected List segment")
    }

    @Test
    fun `search opens a 48dp field, filters live, shows no matches, and clear or close restores the list`() {
        show()
        compose.onNodeWithContentDescription(label(R.string.exercises_search_categories))
            .assertDoesNotExist()

        compose.onNodeWithContentDescription(label(R.string.exercises_search)).performClick()
        compose.waitForIdle()
        assertTicks(1, "opening search")
        compose.onNodeWithContentDescription(label(R.string.exercises_close_search)).assertExists()
        compose.onNodeWithContentDescription(label(R.string.exercises_search)).assertDoesNotExist()

        val root = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val field = compose
            .onNodeWithContentDescription(label(R.string.exercises_search_categories))
            .fetchSemanticsNode().boundsInRoot
        assertEquals("the search field is 48dp tall", px(48f), field.height, px(0.5f))
        assertEquals("the search field spans the content", root.width, field.width, px(0.5f))
        assertEquals("the field starts empty", "", fieldText())

        type("clean")
        assertTicks(1, "typing a query")
        compose.onNodeWithText("Clean").assertIsDisplayed()
        compose.onNodeWithText("Snatch").assertDoesNotExist()
        compose.onNodeWithText("Jerk").assertDoesNotExist()
        compose.onNodeWithContentDescription(label(R.string.exercises_clear_search)).assertExists()

        compose.onNodeWithContentDescription(label(R.string.exercises_clear_search)).performClick()
        compose.waitForIdle()
        assertTicks(2, "clearing the query")
        compose.onNodeWithContentDescription(label(R.string.exercises_search_categories)).assertExists()
        compose.onNodeWithContentDescription(label(R.string.exercises_close_search)).assertExists()
        compose.onNodeWithContentDescription(label(R.string.exercises_clear_search)).assertDoesNotExist()
        listOf("Clean", "Jerk", "Snatch").forEach { title ->
            compose.onNodeWithText(title).assertExists()
        }

        type("zzz")
        assertTicks(2, "typing a no-match query")
        compose.onNodeWithText(label(R.string.exercises_no_matches)).assertIsDisplayed()
        listOf("Clean", "Jerk", "Snatch").forEach { title ->
            compose.onNodeWithText(title).assertDoesNotExist()
        }

        compose.onNodeWithContentDescription(label(R.string.exercises_close_search)).performClick()
        compose.waitForIdle()
        assertTicks(3, "closing search")
        compose.onNodeWithContentDescription(label(R.string.exercises_search_categories))
            .assertDoesNotExist()
        compose.onNodeWithContentDescription(label(R.string.exercises_search)).assertExists()
        compose.onNodeWithText(label(R.string.exercises_no_matches)).assertDoesNotExist()
        listOf("Clean", "Jerk", "Snatch").forEach { title ->
            compose.onNodeWithText(title).assertExists()
        }

        // Closing cleared the query, so reopening starts empty with no Clear affordance.
        compose.onNodeWithContentDescription(label(R.string.exercises_search)).performClick()
        compose.waitForIdle()
        assertTicks(4, "reopening search")
        compose.onNodeWithContentDescription(label(R.string.exercises_search_categories)).assertExists()
        compose.onNodeWithContentDescription(label(R.string.exercises_clear_search))
            .assertDoesNotExist()
        assertEquals("reopening starts with an empty query", "", fieldText())
        compose.onNodeWithText("Clean").assertExists()
    }

    @Test
    fun `the search field hint follows the pill and filters exercises by name and category`() {
        show()
        compose.onNodeWithContentDescription(label(R.string.exercises_search)).performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription(label(R.string.exercises_search_categories)).assertExists()
        compose.onNodeWithContentDescription(label(R.string.exercises_search_exercises))
            .assertDoesNotExist()

        type("clean")
        pill(R.string.nav_exercises).performClick()
        compose.waitForIdle()
        assertTicks(2, "opening search and switching pills")
        compose.onNodeWithContentDescription(label(R.string.exercises_search_exercises)).assertExists()
        compose.onNodeWithContentDescription(label(R.string.exercises_search_categories))
            .assertDoesNotExist()
        // Query "clean" matches by name (Clean High Pull, Clean Pull) and by category (Power Position).
        listOf("Clean High Pull", "Clean Pull", "Power Position").forEach { name ->
            compose.onNodeWithText(name).assertExists()
        }
        listOf("Snatch Balance", "Push Jerk", "Split Jerk").forEach { name ->
            compose.onNodeWithText(name).assertDoesNotExist()
        }

        type("position")
        compose.onNodeWithText("Power Position").assertIsDisplayed()
        listOf("Clean High Pull", "Clean Pull", "Snatch Balance").forEach { name ->
            compose.onNodeWithText(name).assertDoesNotExist()
        }
        assertTicks(2, "typing a second query")
    }

    @Test
    fun `category tiles and rows report their category, exercise taps and the three-dot stay dead`() {
        show()

        // A category tile in Grid reports its name and ticks once.
        compose.onNodeWithText("Clean").performTouchInput { click(center) }
        compose.waitForIdle()
        assertEquals("tapping a category tile reports it", listOf("Clean"), opened)
        assertTicks(1, "tapping a category tile")
        compose.onNodeWithText("Clean").assertIsDisplayed()
        pill(R.string.exercises_categories).assertIsSelected()
        segment(R.string.exercises_view_grid).assertIsSelected()

        // A category list row reports its name and ticks once; its three-dot stays dead.
        segment(R.string.exercises_view_list).performClick()
        compose.waitForIdle()
        assertTicks(2, "switching to List")
        compose.onNodeWithText("Clean").performTouchInput { click(center) }
        compose.waitForIdle()
        assertEquals(listOf("Clean", "Clean"), opened)
        assertTicks(3, "tapping a category row")

        compose.onAllNodesWithContentDescription(label(R.string.exercises_more_options))[0]
            .performClick()
        compose.waitForIdle()
        assertTicks(3, "tapping the three-dot")
        assertEquals(listOf("Clean", "Clean"), opened)
        compose.onNodeWithText("Clean").assertIsDisplayed()
        segment(R.string.exercises_view_list).assertIsSelected()

        // An exercise tile in Grid stays dead.
        pill(R.string.nav_exercises).performClick()
        compose.waitForIdle()
        assertTicks(4, "switching to Exercises")
        segment(R.string.exercises_view_grid).performClick()
        compose.waitForIdle()
        assertTicks(5, "switching back to Grid")
        compose.onNodeWithText("Clean High Pull").performTouchInput { click(center) }
        compose.waitForIdle()
        assertTicks(5, "tapping an exercise tile")
        assertEquals(listOf("Clean", "Clean"), opened)
        compose.onNodeWithText("Clean High Pull").assertIsDisplayed()
        pill(R.string.nav_exercises).assertIsSelected()

        // An exercise list row stays dead, too.
        segment(R.string.exercises_view_list).performClick()
        compose.waitForIdle()
        assertTicks(6, "switching to List again")
        compose.onNodeWithText("Clean High Pull").performTouchInput { click(center) }
        compose.waitForIdle()
        assertTicks(6, "tapping an exercise row")
        assertEquals(listOf("Clean", "Clean"), opened)
        compose.onNodeWithText("Clean High Pull").assertIsDisplayed()
    }
}
