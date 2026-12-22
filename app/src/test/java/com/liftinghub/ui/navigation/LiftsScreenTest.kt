package com.liftinghub.ui.navigation

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.liftinghub.R
import com.liftinghub.data.Exercise
import com.liftinghub.ui.haptics.AppHaptic
import com.liftinghub.ui.haptics.AppHapticsProvider
import com.liftinghub.ui.haptics.HapticPlayer
import com.liftinghub.ui.screens.LiftsScreen
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.Spacing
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
 * `AppHaptic.Tap` exactly once. The geometry cases measure the reference's shelf, controls row,
 * grid and list spacing through the rendered bounds.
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
    private lateinit var scheme: ColorScheme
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

    /** A fourth category so the grid has a second row to measure. */
    private val gridCatalogue = catalogue + exercise(7, "Back Squat", "Squat")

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

    private fun show(exercises: List<Exercise> = catalogue, width: Dp? = null) {
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                density = LocalDensity.current.density
                scheme = MaterialTheme.colorScheme
                AppHapticsProvider(player = haptics) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surface),
                    ) {
                        Box(
                            modifier = Modifier
                                .then(
                                    if (width == null) {
                                        Modifier.fillMaxSize()
                                    } else {
                                        Modifier.width(width).fillMaxHeight()
                                    },
                                )
                                .padding(horizontal = Spacing.screenHorizontal),
                        ) {
                            LiftsScreen(
                                exercises = exercises,
                                onOpenCategory = { opened += it },
                            )
                        }
                    }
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

    /** The list rows' three-dots, excluding the ButtonGroup's zero-size overflow slot. */
    private fun shownThreeDots() = compose.onAllNodes(
        hasContentDescription(label(R.string.exercises_more_options)) and
            SemanticsMatcher("has size") { node -> node.size.width > 0 && node.size.height > 0 },
    )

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

    private fun pixels(): PixelMap = compose.onRoot().captureToImage().toPixelMap()

    /** The painted bounds inside [area] of pixels that read closer to [fill] than to [background]. */
    private fun paintedBounds(area: Rect, fill: Color, background: Color): Rect {
        val map = pixels()
        fun distance(color: Color, target: Color): Float {
            val dr = color.red - target.red
            val dg = color.green - target.green
            val db = color.blue - target.blue
            return dr * dr + dg * dg + db * db
        }
        var left = Int.MAX_VALUE
        var top = Int.MAX_VALUE
        var right = -1
        var bottom = -1
        val x0 = area.left.toInt().coerceAtLeast(0)
        val y0 = area.top.toInt().coerceAtLeast(0)
        val x1 = area.right.toInt().coerceAtMost(map.width)
        val y1 = area.bottom.toInt().coerceAtMost(map.height)
        for (y in y0 until y1) {
            for (x in x0 until x1) {
                val pixel = map[x, y]
                if (distance(pixel, fill) < distance(pixel, background)) {
                    left = minOf(left, x)
                    top = minOf(top, y)
                    right = maxOf(right, x)
                    bottom = maxOf(bottom, y)
                }
            }
        }
        return Rect(left.toFloat(), top.toFloat(), (right + 1).toFloat(), (bottom + 1).toFloat())
    }

    /** [actual]'s channels match [expected] within [tolerance], the way the canvas rounds them. */
    private fun assertColourEquals(
        message: String,
        expected: Color,
        actual: Color,
        tolerance: Int = 3,
    ) {
        val want = expected.toArgb()
        val got = actual.toArgb()
        listOf(16 to "red", 8 to "green", 0 to "blue").forEach { (shift, channel) ->
            assertEquals(
                "$message ($channel)",
                ((want shr shift) and 0xFF).toFloat(),
                ((got shr shift) and 0xFF).toFloat(),
                tolerance.toFloat(),
            )
        }
    }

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
    fun `the library opens on Categories content with no pill highlighted`() {
        show()

        pill(R.string.exercises_categories).assertIsNotSelected()
        pill(R.string.nav_exercises).assertIsNotSelected()
        assertOrder(listOf("Clean", "Jerk", "Snatch"))
        compose.onNodeWithText("Clean High Pull").assertDoesNotExist()
        assertTicks(0, "opening the library")
    }

    @Test
    fun `a pill tap selects, a second tap clears it, and every accepted tap ticks once`() {
        show()
        assertTicks(0, "opening the library")

        // Categories highlights without changing the Categories content.
        pill(R.string.exercises_categories).performClick()
        compose.waitForIdle()
        pill(R.string.exercises_categories).assertIsSelected()
        pill(R.string.nav_exercises).assertIsNotSelected()
        assertOrder(listOf("Clean", "Jerk", "Snatch"))
        assertTicks(1, "selecting Categories")

        // A second tap clears it and keeps Categories content.
        pill(R.string.exercises_categories).performClick()
        compose.waitForIdle()
        pill(R.string.exercises_categories).assertIsNotSelected()
        pill(R.string.nav_exercises).assertIsNotSelected()
        assertOrder(listOf("Clean", "Jerk", "Snatch"))
        assertTicks(2, "clearing Categories")

        // Exercises highlights and shows the exercises.
        pill(R.string.nav_exercises).performClick()
        compose.waitForIdle()
        pill(R.string.nav_exercises).assertIsSelected()
        pill(R.string.exercises_categories).assertIsNotSelected()
        compose.onNodeWithText("Clean High Pull").assertIsDisplayed()
        compose.onNodeWithText(label(R.string.exercises_sort_name)).assertIsDisplayed()
        assertTicks(3, "selecting Exercises")

        // A second tap clears it and returns to Categories content with the sort on Name.
        pill(R.string.nav_exercises).performClick()
        compose.waitForIdle()
        pill(R.string.nav_exercises).assertIsNotSelected()
        pill(R.string.exercises_categories).assertIsNotSelected()
        assertOrder(listOf("Clean", "Jerk", "Snatch"))
        compose.onNodeWithText(label(R.string.exercises_sort_name)).assertIsDisplayed()
        compose.onNodeWithText("Clean High Pull").assertDoesNotExist()
        assertTicks(4, "clearing Exercises")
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
    fun `clearing the Exercises pill falls back to Name and returns to Categories content`() {
        show()

        pill(R.string.nav_exercises).performClick()
        compose.waitForIdle()
        assertTicks(1, "selecting Exercises")

        // Exercises offers Category; choose it, then flip the direction and switch to List.
        compose.onNodeWithText(label(R.string.exercises_sort_name)).performClick()
        compose.waitForIdle()
        assertTicks(2, "opening the Exercises sort menu")
        chooseSortKey(R.string.exercises_sort_category)
        assertTicks(3, "choosing Category")
        compose.onNodeWithText(label(R.string.exercises_sort_category)).assertIsDisplayed()

        directionButton(ascending = true).performClick()
        compose.waitForIdle()
        assertTicks(4, "flipping the direction")
        directionButton(ascending = false).assertIsDisplayed()

        segment(R.string.exercises_view_list).performClick()
        compose.waitForIdle()
        assertTicks(5, "switching to List")

        // Clearing the pill returns to Categories, whose keys do not offer Category: Name,
        // the direction and the List view all stay as they were.
        pill(R.string.nav_exercises).performClick()
        compose.waitForIdle()
        assertTicks(6, "clearing the Exercises pill")
        pill(R.string.nav_exercises).assertIsNotSelected()
        pill(R.string.exercises_categories).assertIsNotSelected()
        compose.onNodeWithText(label(R.string.exercises_sort_name)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.exercises_sort_category)).assertDoesNotExist()
        directionButton(ascending = false).assertIsDisplayed()
        segment(R.string.exercises_view_list).assertIsSelected()
        assertOrder(listOf("Snatch", "Jerk", "Clean"))
        compose.onNodeWithText("Clean High Pull").assertDoesNotExist()
    }

    @Test
    fun `Grid is the default and the List segment swaps tiles for rows`() {
        show()

        segment(R.string.exercises_view_grid).assertIsSelected()
        segment(R.string.exercises_view_list).assertIsNotSelected()
        shownThreeDots().assertCountEquals(0)
        assertTicks(0, "opening in Grid")

        // Re-tapping the selected segment changes nothing and ticks nothing.
        segment(R.string.exercises_view_grid).performClick()
        compose.waitForIdle()
        segment(R.string.exercises_view_grid).assertIsSelected()
        shownThreeDots().assertCountEquals(0)
        assertTicks(0, "re-tapping the selected Grid segment")

        segment(R.string.exercises_view_list).performClick()
        compose.waitForIdle()
        segment(R.string.exercises_view_list).assertIsSelected()
        segment(R.string.exercises_view_grid).assertIsNotSelected()
        assertTicks(1, "switching to List")
        shownThreeDots().assertCountEquals(3)
        compose.onNodeWithText("Clean").assertIsDisplayed()

        val more = shownThreeDots()[0].fetchSemanticsNode().boundsInRoot
        assertEquals("the three-dot target is 40dp wide", px(40f), more.width, px(0.5f))
        assertEquals("the three-dot target is 40dp tall", px(40f), more.height, px(0.5f))
        val clean = compose.onNodeWithText("Clean").fetchSemanticsNode().boundsInRoot
        val jerk = compose.onNodeWithText("Jerk").fetchSemanticsNode().boundsInRoot
        assertEquals(
            "the rows pitch at 64dp plus the 8dp list gap",
            px(72f),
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
    fun `list rows are transparent, flush at the page margin and keep the cover fill`() {
        show()
        segment(R.string.exercises_view_list).performClick()
        compose.waitForIdle()

        val root = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val title = compose.onNodeWithText("Clean", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot
        val dot = shownThreeDots()[0].fetchSemanticsNode().boundsInRoot
        val rowTop = dot.top - px(12f)
        val band = Rect(
            root.left + px(16f),
            rowTop + px(1f),
            root.right - px(16f),
            rowTop + px(7f),
        )
        val bandPaint = paintedBounds(band, scheme.surfaceContainer, scheme.surface)
        assertTrue("a list row's empty band paints the page, not a card", bandPaint.isEmpty)
        assertEquals(
            "the title starts at the 76dp mark: 16dp margin + 48dp cover + 12dp gap",
            root.left + px(76f),
            title.left,
            px(0.5f),
        )
        assertEquals(
            "the three-dot target ends at the trailing margin",
            root.right - px(16f),
            dot.right,
            px(0.5f),
        )
        assertEquals("the three-dot target is 40dp wide", px(40f), dot.width, px(0.5f))

        val map = pixels()
        assertColourEquals(
            "the cover centre paints surfaceContainerHigh",
            scheme.surfaceContainerHigh,
            map[(root.left + px(40f)).toInt(), (rowTop + px(32f)).toInt()],
        )
    }

    @Test
    fun `a narrow controls row offers the hidden view segment through the overflow menu`() {
        show(width = 320.dp)

        // With the short Name label both segments fit at 320dp.
        segment(R.string.exercises_view_list).assertIsDisplayed()
        segment(R.string.exercises_view_grid).assertIsDisplayed()
        shownThreeDots().assertCountEquals(0)

        // Exercise count leaves too little room for the 40dp segments; the ButtonGroup hands
        // them to its overflow menu, opened by the default overflow indicator.
        compose.onNodeWithText(label(R.string.exercises_sort_name)).performClick()
        compose.waitForIdle()
        chooseSortKey(R.string.exercises_sort_count)
        val overflow = compose.onNode(
            hasContentDescription(label(R.string.exercises_more_options)) and
                SemanticsMatcher("has size") { node -> node.size.width > 0 && node.size.height > 0 },
        )
        overflow.assertIsDisplayed()
        overflow.performClick()
        compose.waitForIdle()
        compose.onNodeWithText(label(R.string.exercises_view_list)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.exercises_view_grid)).assertIsDisplayed()

        // Choosing the segment from the menu switches the view.
        compose.onNodeWithText(label(R.string.exercises_view_list)).performClick()
        compose.waitForIdle()
        assertEquals(
            "the overflow menu switches to List",
            px(64f),
            compose.onNodeWithText("Clean").fetchSemanticsNode().boundsInRoot.height,
            px(1f),
        )
    }

    @Test
    fun `the pill shelf paints 32dp pills in a 48dp row, 2dp inside the page margin`() {
        show()
        val root = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val exercises = pill(R.string.nav_exercises).fetchSemanticsNode().boundsInRoot
        val categories = pill(R.string.exercises_categories).fetchSemanticsNode().boundsInRoot
        val exercisesPaint = paintedBounds(exercises, scheme.surfaceContainer, scheme.surface)
        val categoriesPaint = paintedBounds(categories, scheme.surfaceContainer, scheme.surface)

        assertEquals("a pill paints 32dp tall", px(32f), exercisesPaint.height, px(1.5f))
        assertEquals("a pill paints 32dp tall", px(32f), categoriesPaint.height, px(1.5f))
        assertEquals(
            "the pill fill starts 9dp under the page top: 1dp inset plus 8dp centering",
            root.top + px(9f),
            exercisesPaint.top,
            px(1.5f),
        )
        assertEquals(
            "the pill fill starts 9dp under the page top: 1dp inset plus 8dp centering",
            root.top + px(9f),
            categoriesPaint.top,
            px(1.5f),
        )
        assertEquals("the pills sit 8dp apart", px(8f), categories.left - exercises.right, px(0.5f))
        assertEquals(
            "the shelf is inset 2dp inside the 16dp page margin",
            root.left + px(18f),
            exercises.left,
            px(0.5f),
        )
        assertEquals(
            "the pill's 48dp touch target fills the shelf row",
            px(48f),
            exercises.height,
            px(0.5f),
        )
    }

    @Test
    fun `the controls row is 56dp with 40dp halves, a natural sort width and the search 12dp away`() {
        show()
        val root = compose.onRoot().fetchSemanticsNode().boundsInRoot

        // 1dp shelf inset + 48dp shelf + 8dp gap + 8dp centering in the 56dp controls row.
        val halfTop = root.top + px(65f)
        val name = compose.onNodeWithText(label(R.string.exercises_sort_name))
            .fetchSemanticsNode().boundsInRoot
        assertEquals("the sort leading half is 40dp tall", px(40f), name.height, px(0.5f))
        assertEquals("the sort leading half is centred in the controls row", halfTop, name.top, px(0.5f))

        val direction = directionButton(ascending = true).fetchSemanticsNode().boundsInRoot
        assertEquals("the direction half is 40dp tall", px(40f), direction.height, px(0.5f))
        assertEquals("the direction half is 48dp wide", px(48f), direction.width, px(0.5f))
        assertEquals("the halves are 2dp apart", px(2f), direction.left - name.right, px(0.5f))
        assertEquals("the halves share the row's top", halfTop, direction.top, px(0.5f))

        val search = compose.onNodeWithContentDescription(label(R.string.exercises_search))
            .fetchSemanticsNode().boundsInRoot
        assertEquals("the search circle is 40dp wide", px(40f), search.width, px(0.5f))
        assertEquals("the search circle is 40dp tall", px(40f), search.height, px(0.5f))
        assertEquals(
            "the search circle sits 12dp beyond the trailing half",
            px(12f),
            search.left - direction.right,
            px(0.5f),
        )
        assertEquals("the search circle is centred in the controls row", halfTop, search.top, px(0.5f))

        val list = segment(R.string.exercises_view_list).fetchSemanticsNode().boundsInRoot
        val grid = segment(R.string.exercises_view_grid).fetchSemanticsNode().boundsInRoot
        assertEquals("a view segment is 40dp wide", px(40f), list.width, px(0.5f))
        assertEquals("a view segment is 40dp tall", px(40f), list.height, px(0.5f))
        assertEquals("the view segments sit 2dp apart", px(2f), grid.left - list.right, px(0.5f))
        assertEquals(
            "the view group sits at the trailing page margin",
            root.right - px(16f),
            grid.right,
            px(0.5f),
        )
        assertEquals("the view segments are centred in the controls row", halfTop, list.top, px(0.5f))

        // The leading half wraps its label: Exercise count is wider than Name, and the old
        // 136dp pin is gone.
        compose.onNodeWithText(label(R.string.exercises_sort_name)).performClick()
        compose.waitForIdle()
        chooseSortKey(R.string.exercises_sort_count)
        val count = compose.onNodeWithText(label(R.string.exercises_sort_count))
            .fetchSemanticsNode().boundsInRoot
        assertTrue("the sort leading half wraps its label", count.width > name.width)
        assertTrue("the sort leading half is not the old 136dp pin", name.width < px(136f))
        val countDirection = directionButton(ascending = true).fetchSemanticsNode().boundsInRoot
        val countSearch = compose.onNodeWithContentDescription(label(R.string.exercises_search))
            .fetchSemanticsNode().boundsInRoot
        assertEquals(
            "the direction half follows the wider leading half on the seam",
            count.right + px(2f),
            countDirection.left,
            px(0.5f),
        )
        assertEquals(
            "the search stays 12dp beyond the direction half",
            px(12f),
            countSearch.left - countDirection.right,
            px(0.5f),
        )
    }

    @Test
    fun `the grid lays out 6dp columns, 12dp rows and a 4dp cell inset`() {
        show(gridCatalogue)
        val root = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val clean = compose.onNodeWithText("Clean").fetchSemanticsNode().boundsInRoot
        val jerk = compose.onNodeWithText("Jerk").fetchSemanticsNode().boundsInRoot
        val snatch = compose.onNodeWithText("Snatch").fetchSemanticsNode().boundsInRoot
        val squat = compose.onNodeWithText("Squat").fetchSemanticsNode().boundsInRoot

        assertEquals("grid columns are 6dp apart", px(6f), jerk.left - clean.right, px(0.5f))
        assertEquals("grid columns are 6dp apart", px(6f), snatch.left - jerk.right, px(0.5f))
        assertEquals("grid rows are 12dp apart", px(12f), squat.top - clean.bottom, px(0.5f))

        val cleanTitle = compose.onNodeWithText("Clean", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot
        assertEquals(
            "a category tile insets its content 4dp inside its cell",
            px(4f),
            cleanTitle.left - clean.left,
            px(0.5f),
        )
        assertEquals(
            "the visible page margin is 20dp: 16dp margin plus 4dp inset",
            root.left + px(20f),
            cleanTitle.left,
            px(0.5f),
        )
        assertEquals(
            "the visible art-to-art spacing is 14dp: 6dp column gap plus two 4dp insets",
            px(14f),
            (jerk.left + px(4f)) - (clean.right - px(4f)),
            px(0.5f),
        )

        // Exercises use the same tile: the inset and the column pitch match, and the row pitch
        // is the tile height plus 12dp.
        pill(R.string.nav_exercises).performClick()
        compose.waitForIdle()
        val backSquat = compose.onNodeWithText("Back Squat", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot
        val cleanHigh = compose.onNodeWithText("Clean High Pull", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot
        val cleanPull = compose.onNodeWithText("Clean Pull", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot
        val powerPosition = compose.onNodeWithText("Power Position", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot
        assertEquals(
            "an exercise tile insets its content 4dp inside its cell",
            root.left + px(20f),
            backSquat.left,
            px(0.5f),
        )
        val cellWidth = (root.width - px(32f) - 2 * px(6f)) / 3
        assertEquals(
            "the exercise grid columns are 6dp apart",
            cellWidth + px(6f),
            cleanPull.left - cleanHigh.left,
            px(1f),
        )
        assertEquals(
            "the exercise grid rows are 12dp apart",
            clean.height + px(12f),
            powerPosition.top - backSquat.top,
            px(1f),
        )
    }

    @Test
    fun `the tile caption sits directly under the title with its gaps kept`() {
        show()
        val cell = compose.onNodeWithText("Clean").fetchSemanticsNode().boundsInRoot
        val title = compose.onNodeWithText("Clean", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot
        val supporting = compose.onNodeWithText("3 exercises", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot

        assertEquals(
            "the supporting line sits directly under the title",
            title.bottom,
            supporting.top,
            px(0.5f),
        )
        val artHeight = cell.width - 2 * px(4f)
        assertEquals(
            "the caption stack sits 6dp under the art",
            px(6f),
            title.top - (cell.top + px(4f) + artHeight),
            px(0.5f),
        )
        assertEquals(
            "the tile keeps the 8dp safe bottom plus the 4dp cell inset",
            px(12f),
            cell.bottom - supporting.bottom,
            px(0.5f),
        )
    }

    @Test
    fun `the search slot is always present and keeps the reference gaps`() {
        show()
        val search = compose.onNodeWithContentDescription(label(R.string.exercises_search))
            .fetchSemanticsNode().boundsInRoot
        val headerBottom = search.bottom + px(8f)
        val firstCell = compose.onNodeWithText("Clean").fetchSemanticsNode().boundsInRoot
        assertEquals(
            "the closed grid header-to-first-row gap is 24dp, two 12dp gaps around a zero-height slot",
            px(24f),
            firstCell.top - headerBottom,
            px(0.5f),
        )

        compose.onNodeWithContentDescription(label(R.string.exercises_search)).performClick()
        compose.waitForIdle()
        val field = compose.onNodeWithContentDescription(label(R.string.exercises_search_categories))
            .fetchSemanticsNode().boundsInRoot
        assertEquals("the search field is 48dp tall", px(48f), field.height, px(0.5f))
        assertEquals(
            "the field sits 8dp inside its slot after the 12dp grid gap",
            px(20f),
            field.top - headerBottom,
            px(0.5f),
        )
        val firstWithSearch = compose.onNodeWithText("Clean").fetchSemanticsNode().boundsInRoot
        assertEquals(
            "the open slot wraps the field with the grid gaps on both sides",
            px(80f),
            firstWithSearch.top - headerBottom,
            px(0.5f),
        )

        compose.onNodeWithContentDescription(label(R.string.exercises_close_search)).performClick()
        compose.waitForIdle()
        segment(R.string.exercises_view_list).performClick()
        compose.waitForIdle()
        val listSearch = compose.onNodeWithContentDescription(label(R.string.exercises_search))
            .fetchSemanticsNode().boundsInRoot
        val listHeaderBottom = listSearch.bottom + px(8f)
        val firstRow = compose.onNodeWithText("Clean").fetchSemanticsNode().boundsInRoot
        assertEquals(
            "the closed list header-to-first-row gap is 16dp, two 8dp list gaps",
            px(16f),
            firstRow.top - listHeaderBottom,
            px(0.5f),
        )
    }

    @Test
    fun `a held press on a view segment widens it against its neighbour and settles back`() {
        show()
        val grid = segment(R.string.exercises_view_grid)
        val list = segment(R.string.exercises_view_list)
        val restGrid = grid.fetchSemanticsNode().boundsInRoot
        val restList = list.fetchSemanticsNode().boundsInRoot
        assertEquals("the segments rest 40dp wide", px(40f), restGrid.width, px(0.5f))

        grid.performTouchInput { down(center) }
        compose.mainClock.advanceTimeBy(1_000L)
        compose.waitForIdle()
        val pressedGrid = grid.fetchSemanticsNode().boundsInRoot
        val pressedList = list.fetchSemanticsNode().boundsInRoot
        assertTrue("the held segment grows", pressedGrid.width > restGrid.width)
        assertTrue("its neighbour compresses", pressedList.width < restList.width)
        assertEquals(
            "the held segment widens 12dp against its neighbour",
            px(12f),
            pressedGrid.width - pressedList.width,
            px(1f),
        )
        assertEquals(
            "the seam stays 2dp while pressed",
            px(2f),
            pressedGrid.left - pressedList.right,
            px(0.5f),
        )

        grid.performTouchInput { up() }
        compose.mainClock.advanceTimeBy(1_000L)
        compose.waitForIdle()
        assertEquals(
            "the press settles back",
            px(40f),
            grid.fetchSemanticsNode().boundsInRoot.width,
            px(1f),
        )
        assertEquals(
            "the neighbour settles back",
            px(40f),
            list.fetchSemanticsNode().boundsInRoot.width,
            px(1f),
        )
        assertTicks(0, "pressing the selected Grid segment")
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
        assertEquals(
            "the search field spans the page content",
            root.width - px(32f),
            field.width,
            px(0.5f),
        )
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
        pill(R.string.exercises_categories).assertIsNotSelected()
        pill(R.string.nav_exercises).assertIsNotSelected()
        segment(R.string.exercises_view_grid).assertIsSelected()

        // A category list row reports its name and ticks once; its three-dot stays dead.
        segment(R.string.exercises_view_list).performClick()
        compose.waitForIdle()
        assertTicks(2, "switching to List")
        compose.onNodeWithText("Clean").performTouchInput { click(center) }
        compose.waitForIdle()
        assertEquals(listOf("Clean", "Clean"), opened)
        assertTicks(3, "tapping a category row")

        shownThreeDots()[0].performClick()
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

    @Test
    fun `a direction flip glides the tiles while the header stays fixed`() {
        show()
        val cleanBefore = compose.onNodeWithText("Clean").fetchSemanticsNode().boundsInRoot
        val snatchBefore = compose.onNodeWithText("Snatch").fetchSemanticsNode().boundsInRoot
        val directionBefore = directionButton(ascending = true).fetchSemanticsNode().boundsInRoot

        compose.mainClock.autoAdvance = false
        directionButton(ascending = true).performClick()
        compose.waitForIdle()
        // The flip's frame lays the new order out; the placement spring starts on the next
        // frame and moves on the frame after it.
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeByFrame()

        val cleanInFlight = compose.onNodeWithText("Clean").fetchSemanticsNode().boundsInRoot
        assertTrue(
            "the tile is between its old and its new cell",
            cleanInFlight.left > cleanBefore.left && cleanInFlight.left < snatchBefore.left,
        )
        assertEquals(
            "the header stays fixed during the glide",
            directionBefore,
            directionButton(ascending = false).fetchSemanticsNode().boundsInRoot,
        )

        compose.mainClock.advanceTimeBy(1_000L)
        compose.waitForIdle()
        assertEquals(
            "the tile settles in the vacated cell",
            snatchBefore,
            compose.onNodeWithText("Clean").fetchSemanticsNode().boundsInRoot,
        )
        assertEquals(
            "the header stays fixed after the glide",
            directionBefore,
            directionButton(ascending = false).fetchSemanticsNode().boundsInRoot,
        )
        compose.mainClock.autoAdvance = true
    }

    @Test
    fun `the Grid List switch keeps the scroll position`() {
        val longCatalogue = List(30) { ordinal ->
            exercise(ordinal, "Exercise ${ordinal.toString().padStart(2, '0')}", "Snatch")
        }
        show(longCatalogue)
        pill(R.string.nav_exercises).performClick()
        compose.waitForIdle()

        // The view toggle scrolls away with the header, so the scroll and the switch are
        // dispatched together while the toggle is still composed; the incoming layout must keep
        // the shared grid's position.
        val switchToList = segment(R.string.exercises_view_list)
            .fetchSemanticsNode()
            .config[SemanticsActions.OnClick].action!!
        val scrollToEleven = compose.onNode(hasScrollAction())
            .fetchSemanticsNode()
            .config[SemanticsActions.ScrollToIndex].action!!
        compose.runOnUiThread {
            scrollToEleven(11)
            switchToList()
        }
        compose.waitForIdle()
        compose.onNodeWithText("Exercise 00").assertDoesNotExist()
        compose.onNodeWithText("Exercise 09").assertIsDisplayed()
        assertTrue("the List rows are showing", shownThreeDots().fetchSemanticsNodes().isNotEmpty())

        // Back to the top for the List header, then the same switch to Grid.
        compose.onNode(hasScrollAction()).performScrollToIndex(0)
        compose.waitForIdle()
        val switchToGrid = segment(R.string.exercises_view_grid)
            .fetchSemanticsNode()
            .config[SemanticsActions.OnClick].action!!
        val scrollBackToEleven = compose.onNode(hasScrollAction())
            .fetchSemanticsNode()
            .config[SemanticsActions.ScrollToIndex].action!!
        compose.runOnUiThread {
            scrollBackToEleven(11)
            switchToGrid()
        }
        compose.waitForIdle()
        compose.onNodeWithText("Exercise 00").assertDoesNotExist()
        compose.onNodeWithText("Exercise 09").assertIsDisplayed()
        assertTrue("the Grid tiles are showing", shownThreeDots().fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun `the outgoing layout is blocked while the Grid List switch runs`() {
        show()
        compose.mainClock.autoAdvance = false
        segment(R.string.exercises_view_list).performClick()
        compose.waitForIdle()
        compose.mainClock.advanceTimeByFrame()

        listOf("Clean", "Jerk", "Snatch").forEach { label ->
            compose.onAllNodes(hasText(label)).assertCountEquals(1)
        }
        compose.onNodeWithText("Clean").performTouchInput { click(center) }
        compose.waitForIdle()
        assertEquals("the incoming row reports its category", listOf("Clean"), opened)
        assertTicks(2, "switching to List and tapping the incoming row")

        compose.mainClock.advanceTimeBy(1_000L)
        compose.waitForIdle()
        segment(R.string.exercises_view_list).assertIsSelected()
        shownThreeDots().assertCountEquals(3)
        compose.onNodeWithText("Clean").performTouchInput { click(center) }
        compose.waitForIdle()
        assertEquals(listOf("Clean", "Clean"), opened)
        assertTicks(3, "tapping a settled row")
        compose.mainClock.autoAdvance = true
    }

    @Test
    fun `the search slot replays its enter when the switch composes it open`() {
        show()
        compose.onNodeWithContentDescription(label(R.string.exercises_search)).performClick()
        compose.waitForIdle()
        val field = compose.onNodeWithContentDescription(label(R.string.exercises_search_categories))
        assertEquals(px(48f), field.fetchSemanticsNode().boundsInRoot.height, px(0.5f))

        compose.mainClock.autoAdvance = false
        segment(R.string.exercises_view_list).performClick()
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(100L)
        val enteringHeight = field.fetchSemanticsNode().boundsInRoot.height
        assertTrue(
            "the incoming field replays its enter instead of snapping open",
            enteringHeight > 0f && enteringHeight < px(48f),
        )

        compose.mainClock.advanceTimeBy(1_000L)
        compose.waitForIdle()
        assertEquals(px(48f), field.fetchSemanticsNode().boundsInRoot.height, px(0.5f))
        segment(R.string.exercises_view_list).assertIsSelected()
        compose.onNodeWithText("Clean").assertIsDisplayed()
        compose.mainClock.autoAdvance = true
    }
}
