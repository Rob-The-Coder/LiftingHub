package com.liftinghub.ui.navigation

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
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
import com.liftinghub.ui.screens.ExerciseCategoryScreen
import com.liftinghub.ui.theme.LiftingHubTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Pins the category detail over a small injected catalogue: the top-row back target, the info card's
 * name, count and placeholder sentence, the Name-only sort menu and direction flip, the live search
 * field with its no-matches sentence, dead rows and dead three-dots, and the selection tick on each
 * accepted control.
 *
 * The screen is rendered by Robolectric rather than an emulator, so it runs in
 * `:app:testDebugUnitTest` with the rest of the JVM tests.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ExerciseCategoryScreenTest {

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

    /** Three categories — Snatch, Clean, Jerk — with two, three and two exercises; Snatch is the detail. */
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

    private fun countLabel(count: Int): String =
        compose.activity.resources.getQuantityString(R.plurals.exercise_count, count, count)

    private fun px(dp: Float): Float = dp * density

    private fun show(onBack: () -> Unit = {}) {
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                density = LocalDensity.current.density
                AppHapticsProvider(player = haptics) {
                    ExerciseCategoryScreen(
                        category = "Snatch",
                        exercises = catalogue,
                        onBack = onBack,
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

    private fun directionButton(ascending: Boolean) = compose.onNodeWithContentDescription(
        label(
            if (ascending) {
                R.string.exercises_sort_ascending
            } else {
                R.string.exercises_sort_descending
            },
        ),
    )

    /** Typing through the field's own semantics action, the way the screen hands the query down. */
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
    fun `the category shows its name, count and placeholder with one row per exercise`() {
        show()

        compose.onNodeWithText("Snatch").assertIsDisplayed()
        compose.onNodeWithText(countLabel(2)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.exercises_category_description_placeholder))
            .assertIsDisplayed()
        compose.onAllNodesWithContentDescription(label(R.string.exercises_more_options))
            .assertCountEquals(2)
        assertOrder(listOf("Snatch Balance", "Snatch Pull"))
        compose.onNodeWithText("Clean High Pull").assertDoesNotExist()

        val back = compose.onNodeWithContentDescription(label(R.string.back))
            .fetchSemanticsNode().boundsInRoot
        assertEquals("the back target is 40dp wide", px(40f), back.width, px(0.5f))
        assertEquals("the back target is 40dp tall", px(40f), back.height, px(0.5f))
        assertEquals(
            "the back target sits at the 16dp page margin",
            compose.onRoot().fetchSemanticsNode().boundsInRoot.left + px(16f),
            back.left,
            px(0.5f),
        )
        assertTicks(0, "opening the category")
    }

    @Test
    fun `the sort menu offers Name only and the direction flip reverses the rows`() {
        show()
        assertOrder(listOf("Snatch Balance", "Snatch Pull"))

        compose.onNodeWithText(label(R.string.exercises_sort_name)).performClick()
        compose.waitForIdle()
        assertTicks(1, "opening the sort menu")
        compose.onAllNodes(hasText(label(R.string.exercises_sort_name)) and isSelectable())
            .assertCountEquals(1)
        compose.onNode(hasText(label(R.string.exercises_sort_name)) and isSelectable())
            .assertIsDisplayed()
            .assertIsSelected()
        compose.onNodeWithText(label(R.string.exercises_sort_category)).assertDoesNotExist()
        compose.onNodeWithText(label(R.string.exercises_sort_count)).assertDoesNotExist()

        compose.onNode(hasText(label(R.string.exercises_sort_name)) and isSelectable()).performClick()
        compose.waitForIdle()
        assertTicks(2, "choosing Name")
        compose.onNodeWithText(label(R.string.exercises_sort_name)).assertIsDisplayed()

        directionButton(ascending = true).performClick()
        compose.waitForIdle()
        assertTicks(3, "flipping the direction")
        directionButton(ascending = false).assertIsDisplayed()
        assertOrder(listOf("Snatch Pull", "Snatch Balance"))

        directionButton(ascending = false).performClick()
        compose.waitForIdle()
        assertTicks(4, "flipping the direction back")
        directionButton(ascending = true).assertIsDisplayed()
        assertOrder(listOf("Snatch Balance", "Snatch Pull"))
    }

    @Test
    fun `search filters live by name, shows no matches, and clear or close restores the rows`() {
        show()
        compose.onNodeWithContentDescription(label(R.string.exercises_search_exercises))
            .assertDoesNotExist()

        compose.onNodeWithContentDescription(label(R.string.exercises_search)).performClick()
        compose.waitForIdle()
        assertTicks(1, "opening search")
        compose.onNodeWithContentDescription(label(R.string.exercises_close_search)).assertExists()
        compose.onNodeWithContentDescription(label(R.string.exercises_search)).assertDoesNotExist()
        compose.onNodeWithContentDescription(label(R.string.exercises_search_exercises)).assertExists()

        val root = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val field = compose
            .onNodeWithContentDescription(label(R.string.exercises_search_exercises))
            .fetchSemanticsNode().boundsInRoot
        assertEquals("the search field is 48dp tall", px(48f), field.height, px(0.5f))
        assertEquals("the search field spans the padded content", root.width - px(32f), field.width, px(0.5f))
        assertEquals("the field starts empty", "", fieldText())

        type("pull")
        assertTicks(1, "typing a query")
        compose.onNodeWithText("Snatch Pull").assertIsDisplayed()
        compose.onNodeWithText("Snatch Balance").assertDoesNotExist()
        compose.onNodeWithText(countLabel(2)).assertIsDisplayed()
        compose.onNodeWithContentDescription(label(R.string.exercises_clear_search)).assertExists()

        compose.onNodeWithContentDescription(label(R.string.exercises_clear_search)).performClick()
        compose.waitForIdle()
        assertTicks(2, "clearing the query")
        compose.onNodeWithContentDescription(label(R.string.exercises_clear_search)).assertDoesNotExist()
        compose.onNodeWithContentDescription(label(R.string.exercises_search_exercises)).assertExists()
        listOf("Snatch Balance", "Snatch Pull").forEach { name ->
            compose.onNodeWithText(name).assertExists()
        }

        type("zzz")
        assertTicks(2, "typing a no-match query")
        compose.onNodeWithText(label(R.string.exercises_no_matches)).assertIsDisplayed()
        listOf("Snatch Balance", "Snatch Pull").forEach { name ->
            compose.onNodeWithText(name).assertDoesNotExist()
        }

        compose.onNodeWithContentDescription(label(R.string.exercises_close_search)).performClick()
        compose.waitForIdle()
        assertTicks(3, "closing search")
        compose.onNodeWithContentDescription(label(R.string.exercises_search_exercises))
            .assertDoesNotExist()
        compose.onNodeWithContentDescription(label(R.string.exercises_search)).assertExists()
        compose.onNodeWithText(label(R.string.exercises_no_matches)).assertDoesNotExist()
        listOf("Snatch Balance", "Snatch Pull").forEach { name ->
            compose.onNodeWithText(name).assertExists()
        }

        // Closing cleared the query, so reopening starts empty with no Clear affordance.
        compose.onNodeWithContentDescription(label(R.string.exercises_search)).performClick()
        compose.waitForIdle()
        assertTicks(4, "reopening search")
        compose.onNodeWithContentDescription(label(R.string.exercises_clear_search))
            .assertDoesNotExist()
        assertEquals("reopening starts with an empty query", "", fieldText())
        compose.onNodeWithText("Snatch Balance").assertExists()
    }

    @Test
    fun `row and dot taps change nothing, and the back target invokes onBack`() {
        var backCalls = 0
        show(onBack = { backCalls += 1 })

        compose.onNodeWithText("Snatch Balance").performTouchInput { click(center) }
        compose.waitForIdle()
        assertTicks(0, "tapping an exercise row")
        assertEquals("a row tap does not go back", 0, backCalls)
        compose.onNodeWithText("Snatch Balance").assertIsDisplayed()

        compose.onAllNodesWithContentDescription(label(R.string.exercises_more_options))[0]
            .performClick()
        compose.waitForIdle()
        assertTicks(0, "tapping the three-dot")
        assertEquals("a dot tap does not go back", 0, backCalls)
        compose.onNodeWithText("Snatch Balance").assertIsDisplayed()
        compose.onAllNodesWithContentDescription(label(R.string.exercises_more_options))
            .assertCountEquals(2)

        compose.onNodeWithContentDescription(label(R.string.back)).performClick()
        compose.waitForIdle()
        assertEquals("the back target invokes onBack", 1, backCalls)
        assertTicks(0, "tapping the back target")
    }

    @Test
    fun `there is no shuffle or play all node and no library pills or view toggle`() {
        show()

        compose.onNodeWithText("Shuffle").assertDoesNotExist()
        compose.onNodeWithText("Play all").assertDoesNotExist()
        compose.onNodeWithContentDescription(label(R.string.exercises_view_grid)).assertDoesNotExist()
        compose.onNodeWithContentDescription(label(R.string.exercises_view_list)).assertDoesNotExist()
        compose.onNodeWithContentDescription(label(R.string.exercises_categories))
            .assertDoesNotExist()
        compose.onNodeWithText(label(R.string.exercises_sort_name)).assertIsDisplayed()
        compose.onNodeWithContentDescription(label(R.string.exercises_search)).assertIsDisplayed()
    }
}
