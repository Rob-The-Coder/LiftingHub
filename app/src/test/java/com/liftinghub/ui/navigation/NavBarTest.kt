package com.liftinghub.ui.navigation

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.liftinghub.R
import com.liftinghub.ui.haptics.AppHaptic
import com.liftinghub.ui.haptics.AppHapticsProvider
import com.liftinghub.ui.haptics.HapticPlayer
import com.liftinghub.ui.theme.LiftingHubTheme
import kotlin.math.roundToInt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Pins the nav bar as it ships. DESIGN §9 fixes the bar's shape, its selection and the colours it
 * paints; the tests below read those facts from the rendered shell, so an edit that changes the
 * bar has to change this file on purpose.
 *
 * The bar is rendered by Robolectric rather than an emulator, so it runs in
 * `:app:testDebugUnitTest` with the rest of the JVM tests.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NavBarTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private lateinit var scheme: ColorScheme
    private var density = 1f

    /** DESIGN §9: four equal quarters, in this order. */
    private val destinations = listOf(
        R.string.nav_home,
        R.string.nav_plan,
        R.string.nav_comp,
        R.string.nav_exercises,
    )

    private fun show(dark: Boolean = false) {
        compose.setContent {
            LiftingHubTheme(darkTheme = dark) {
                scheme = MaterialTheme.colorScheme
                density = LocalDensity.current.density
                LiftingShell()
            }
        }
        compose.waitForIdle()
    }

    /** Records every haptic the shell asks for, in order, so a tick can be counted and typed. */
    private class RecordingHaptics : HapticPlayer {
        val performed = mutableListOf<AppHaptic>()

        override fun invoke(event: AppHaptic) {
            performed += event
        }
    }

    /** [show] with a recording player installed over the whole shell. */
    private fun showRecording(enabled: () -> Boolean = { true }): RecordingHaptics {
        val haptics = RecordingHaptics()
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                AppHapticsProvider(enabled = enabled, player = haptics) {
                    LiftingShell()
                }
            }
        }
        compose.waitForIdle()
        return haptics
    }

    private fun assertOneMoreTick(haptics: RecordingHaptics, before: Int, message: String) {
        compose.waitForIdle()
        assertEquals("$message ticks exactly once", before + 1, haptics.performed.size)
        assertEquals(
            "$message uses the selection tick",
            AppHaptic.Tap,
            haptics.performed.last(),
        )
    }

    private fun label(@StringRes id: Int): String = compose.activity.getString(id)

    private fun px(dp: Float): Float = dp * density

    private fun tab(@StringRes id: Int) = compose.onNode(hasText(label(id)) and isSelectable())

    private fun tabBounds(@StringRes id: Int): Rect = tab(id).fetchSemanticsNode().boundsInRoot

    private fun rootBounds(): Rect = compose.onRoot().fetchSemanticsNode().boundsInRoot

    /** The tab's label as drawn, not the screen title that may carry the same word. */
    private fun labelBounds(@StringRes id: Int): Rect {
        val barTop = tabBounds(R.string.nav_home).top
        return compose.onAllNodesWithText(label(id), useUnmergedTree = true)
            .fetchSemanticsNodes()
            .map { it.boundsInRoot }
            .single { it.top >= barTop }
    }

    private fun pixels(): PixelMap = compose.onRoot().captureToImage().toPixelMap()

    /** The bar label opened with [SemanticsActions.GetTextLayoutResult], for its text metrics. */
    private fun labelLayout(@StringRes id: Int): TextLayoutResult {
        val barTop = tabBounds(R.string.nav_home).top
        val nodes = compose
            .onAllNodesWithText(label(id), useUnmergedTree = true)
            .fetchSemanticsNodes()
        val index = nodes.indexOfFirst { it.boundsInRoot.top >= barTop }
        check(index >= 0) { "no bar label for ${label(id)}" }

        val results = mutableListOf<TextLayoutResult>()
        compose.onAllNodesWithText(label(id), useUnmergedTree = true)[index]
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        return results.single()
    }

    private fun PixelMap.countExact(region: Rect, colour: Color): Int {
        val argb = colour.toArgb()
        var count = 0
        for (x in region.left.toInt() until region.right.toInt()) {
            for (y in region.top.toInt() until region.bottom.toInt()) {
                if (this[x, y].toArgb() == argb) count++
            }
        }
        return count
    }

    /** The extent of a solid colour inside [region], or null when the colour is absent. */
    private fun PixelMap.colourBounds(region: Rect, colour: Color): Rect? {
        val argb = colour.toArgb()
        var left = Int.MAX_VALUE
        var top = Int.MAX_VALUE
        var right = -1
        var bottom = -1
        for (x in region.left.toInt() until region.right.toInt()) {
            for (y in region.top.toInt() until region.bottom.toInt()) {
                if (this[x, y].toArgb() != argb) continue
                if (x < left) left = x
                if (x > right) right = x
                if (y < top) top = y
                if (y > bottom) bottom = y
            }
        }
        if (right < 0) return null
        return Rect(left.toFloat(), top.toFloat(), right + 1f, bottom + 1f)
    }

    private fun assertRectEquals(message: String, expected: Rect, actual: Rect) {
        assertEquals("$message (left)", expected.left, actual.left, px(0.01f))
        assertEquals("$message (top)", expected.top, actual.top, px(0.01f))
        assertEquals("$message (right)", expected.right, actual.right, px(0.01f))
        assertEquals("$message (bottom)", expected.bottom, actual.bottom, px(0.01f))
    }

    private fun assertColourEquals(
        message: String,
        expected: Int,
        actual: Int,
        tolerance: Int = 3,
    ) {
        listOf(16 to "red", 8 to "green", 0 to "blue").forEach { (shift, channel) ->
            val want = (expected shr shift) and 0xFF
            val got = (actual shr shift) and 0xFF
            assertEquals("$message ($channel)", want.toFloat(), got.toFloat(), tolerance.toFloat())
        }
    }

    /** [ink] painted over [background] at [alpha], the way the canvas composites a state layer. */
    private fun blend(background: Color, ink: Color, alpha: Float): Int {
        val bg = background.toArgb()
        val fg = ink.toArgb()
        fun mix(shift: Int): Int {
            val back = (bg shr shift) and 0xFF
            val front = (fg shr shift) and 0xFF
            return (back + (front - back) * alpha).roundToInt().coerceIn(0, 255) shl shift
        }
        return mix(16) or mix(8) or mix(0) or (0xFF shl 24)
    }

    @Test
    fun `the bar offers the four destinations in one row`() {
        show()

        val tabs = compose
            .onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
            .fetchSemanticsNodes()
        assertEquals("the bar must show one tab per destination", 4, tabs.size)

        val bounds = destinations.map { tabBounds(it) }
        assertEquals("the bar starts at the window edge", 0f, bounds.first().left, px(0.01f))
        assertEquals(
            "the bar ends at the window edge",
            rootBounds().right,
            bounds.last().right,
            px(0.01f),
        )
        assertEquals("tabs sit on one line", 1, bounds.map { it.top }.distinct().size)
        bounds.zipWithNext().forEach { (left, right) ->
            assertEquals("tabs must abut without a gap", left.right, right.left, px(0.01f))
        }
        destinations.zipWithNext().forEach { (first, second) ->
            assertTrue(
                "${label(first)} must sit left of ${label(second)}",
                tabBounds(first).left < tabBounds(second).left,
            )
        }
    }

    @Test
    fun `the shell opens on Home`() {
        show()

        tab(R.string.nav_home).assertIsSelected()
        listOf(R.string.nav_plan, R.string.nav_comp, R.string.nav_exercises).forEach { id ->
            tab(id).assertIsNotSelected()
        }
        compose.onNodeWithText("Nothing logged yet.").assertExists()
    }

    @Test
    fun `tapping a tab selects it alone and swaps the screen`() {
        show()

        val screens = listOf(
            R.string.nav_plan to R.string.plan_not_built,
            R.string.nav_comp to R.string.comp_title,
            R.string.nav_exercises to null,
        )
        screens.forEach { (destination, marker) ->
            tab(destination).performClick()
            compose.waitForIdle()

            tab(destination).assertIsSelected()
            destinations.filter { it != destination }.forEach { other ->
                tab(other).assertIsNotSelected()
            }
            if (marker != null) {
                compose.onNodeWithText(label(marker)).assertExists()
            } else {
                // The Exercises screen is the library; "Snatch" labels its Snatch category tile.
                compose.onNodeWithText("Snatch").assertExists()
            }
            compose.onNodeWithText("Nothing logged yet.").assertDoesNotExist()
        }

        // And back to Home: the earlier screen must not linger behind it.
        tab(R.string.nav_home).performClick()
        compose.waitForIdle()
        tab(R.string.nav_home).assertIsSelected()
        compose.onNodeWithText(label(R.string.plan_not_built)).assertDoesNotExist()
        compose.onNodeWithText("Nothing logged yet.").assertExists()
    }

    @Test
    fun `the bar is four equal quarters, full height, flush with the bottom`() {
        show()

        val root = rootBounds()
        val quarter = root.width / 4
        val bounds = destinations.map { tabBounds(it) }

        bounds.forEach { tab ->
            assertEquals("a tab is the bar's full height", px(72f), tab.height, px(0.01f))
            assertEquals("a tab is a quarter of the window", quarter, tab.width, px(0.6f))
            assertEquals("the bar is pinned to the bottom", root.bottom, tab.bottom, px(0.01f))
        }
        assertEquals("the leftmost tab starts at the edge", 0f, bounds.first().left, px(0.01f))
        assertEquals(
            "the rightmost tab ends at the edge",
            root.right,
            bounds.last().right,
            px(0.01f),
        )

        destinations.forEach { id ->
            val tab = tabBounds(id)
            val label = labelBounds(id)
            assertEquals(
                "the label is centred under the icon",
                tab.center.x,
                label.center.x,
                px(0.5f),
            )
            assertTrue("the label stays inside its tab", label.bottom <= tab.bottom)
        }
    }

    @Test
    fun `the tab label is one line of labelLarge, ellipsised`() {
        show()

        val layout = labelLayout(R.string.nav_exercises)
        val style = layout.layoutInput.style
        assertEquals("label size", 14.sp, style.fontSize)
        assertEquals("label weight", FontWeight.Medium, style.fontWeight)
        assertEquals("label letter spacing", 0.1.sp, style.letterSpacing)
        assertEquals("the label never wraps", 1, layout.layoutInput.maxLines)
        assertEquals(
            "a label too wide for its tab ellipsises",
            TextOverflow.Ellipsis,
            layout.layoutInput.overflow,
        )
    }

    @Test
    fun `changing the tab moves neither the tabs nor their labels`() {
        show()

        fun snapshot(): Map<Int, Pair<Rect, Rect>> = destinations.associateWith { id ->
            tabBounds(id) to labelBounds(id)
        }

        val before = snapshot()
        listOf(R.string.nav_plan, R.string.nav_exercises, R.string.nav_home).forEach { id ->
            tab(id).performClick()
            compose.waitForIdle()

            val after = snapshot()
            before.forEach { (destination, rects) ->
                assertRectEquals(
                    "${label(destination)} tab moved after selecting ${label(id)}",
                    rects.first,
                    after.getValue(destination).first,
                )
                assertRectEquals(
                    "${label(destination)} label moved after selecting ${label(id)}",
                    rects.second,
                    after.getValue(destination).second,
                )
            }
        }
    }

    @Test
    fun `an unselected tab answers a press with the 12 percent state layer`() {
        show()
        val plan = tabBounds(R.string.nav_plan)
        // Inside the stadium, clear of the 24dp glyph, so only the press layer paints here.
        val probeX = (plan.center.x - px(15f)).toInt()
        val probeY = plan.center.y.toInt()
        val atRest = pixels()[probeX, probeY].toArgb()
        assertEquals("an unselected tab is bare at rest", scheme.surface.toArgb(), atRest)

        val planTab = compose.onNode(hasText(label(R.string.nav_plan)) and isSelectable())
        planTab.performTouchInput { down(center) }
        compose.waitForIdle()
        val pressed = pixels()[probeX, probeY].toArgb()
        // Cancel, not release: a release would tap and select Plan, which is a different test.
        planTab.performTouchInput { cancel() }
        compose.waitForIdle()
        val released = pixels()[probeX, probeY].toArgb()

        assertColourEquals(
            "the press layer is painted at 12%",
            blend(scheme.surface, scheme.onSurfaceVariant, 0.12f),
            pressed,
        )
        assertEquals("the layer lifts again on release", atRest, released)
        tab(R.string.nav_home).assertIsSelected()
    }

    @Test
    fun `the selected tab alone carries a 58 by 35 capsule above its label - light`() {
        assertCapsule(dark = false)
    }

    @Test
    fun `the selected tab alone carries a 58 by 35 capsule above its label - dark`() {
        assertCapsule(dark = true)
    }

    private fun assertCapsule(dark: Boolean) {
        show(dark)
        val shot = pixels()

        destinations.forEach { id ->
            val tab = tabBounds(id)
            val capsule = shot.colourBounds(tab, scheme.secondaryContainer)
            if (id != R.string.nav_home) {
                assertNull(
                    "${label(id)} is not selected, so it must not paint a capsule",
                    capsule,
                )
                return@forEach
            }

            assertNotNull("the selected tab painted no capsule", capsule)
            capsule!!
            assertEquals("capsule width", px(58f), capsule.width, px(0.5f))
            assertEquals("capsule height", px(35f), capsule.height, px(0.5f))
            assertEquals(
                "the capsule is centred on the tab",
                tab.center.x,
                capsule.center.x,
                px(0.5f),
            )
            assertTrue(
                "the capsule sits above the label, not over it",
                capsule.bottom <= labelBounds(id).top,
            )
            val label = labelBounds(id)
            assertTrue(
                "the capsule sits above the label, not over it",
                capsule.bottom <= label.top,
            )
            assertEquals(
                "the icon-label gap is 4dp",
                px(4f),
                label.top - capsule.bottom,
                px(0.75f),
            )
            assertTrue(
                "the selected glyph is tinted onSecondaryContainer inside the capsule",
                shot.countExact(capsule, scheme.onSecondaryContainer) > 50,
            )
        }
    }

    @Test
    fun `the capsule moves to the newly selected tab`() {
        show()
        tab(R.string.nav_comp).performClick()
        compose.waitForIdle()

        val shot = pixels()
        assertNotNull(
            "the selected tab painted no capsule",
            shot.colourBounds(tabBounds(R.string.nav_comp), scheme.secondaryContainer),
        )
        assertNull(
            "the old tab kept its capsule",
            shot.colourBounds(tabBounds(R.string.nav_home), scheme.secondaryContainer),
        )
    }

    @Test
    fun `the bar is the page surface, with no container edge and no shadow - light`() {
        assertBarIsThePage(dark = false)
    }

    @Test
    fun `the bar is the page surface, with no container edge and no shadow - dark`() {
        assertBarIsThePage(dark = true)
    }

    private fun assertBarIsThePage(dark: Boolean) {
        show(dark)
        val shot = pixels()
        val root = rootBounds()
        val bar = tabBounds(R.string.nav_home)
        val surface = scheme.surface.toArgb()

        assertEquals(
            "the bar is painted on the page surface",
            surface,
            shot[2, (bar.top + px(1f)).toInt()].toArgb(),
        )
        // Rows above the bar and the bar's own empty rows must be pure surface: a container
        // fill, a divider or a drop shadow would show up here.
        listOf(bar.top - px(4f), bar.top + px(1f), root.bottom - px(4f)).forEach { y ->
            var x = 0
            while (x < shot.width) {
                val actual = shot[x, y.toInt()].toArgb()
                assertEquals("row ${y / density}dp, column ${x / density}dp", surface, actual)
                x++
            }
        }
    }

    @Test
    fun `the selected label is tinted onSecondaryContainer, the rest onSurfaceVariant - light`() {
        assertLabelInk(dark = false)
    }

    @Test
    fun `the selected label is tinted onSecondaryContainer, the rest onSurfaceVariant - dark`() {
        assertLabelInk(dark = true)
    }

    private fun assertLabelInk(dark: Boolean) {
        show(dark)
        val shot = pixels()
        val selected = labelBounds(R.string.nav_home)
        val unselected = labelBounds(R.string.nav_plan)

        assertTrue(
            "the selected label is not painted onSecondaryContainer",
            shot.countExact(selected, scheme.onSecondaryContainer) > 100,
        )
        assertEquals(
            "the selected label also painted onSurfaceVariant",
            0,
            shot.countExact(selected, scheme.onSurfaceVariant),
        )
        assertTrue(
            "an unselected label is not painted onSurfaceVariant",
            shot.countExact(unselected, scheme.onSurfaceVariant) > 100,
        )
        assertEquals(
            "an unselected label also painted onSecondaryContainer",
            0,
            shot.countExact(unselected, scheme.onSecondaryContainer),
        )
    }

    @Test
    fun `a plain render records no selection tick`() {
        val haptics = showRecording()

        assertTrue("an untouched bar must be silent", haptics.performed.isEmpty())
    }

    @Test
    fun `each tab tap ticks once and still swaps the screen`() {
        val haptics = showRecording()
        val screens = listOf(
            R.string.nav_plan to R.string.plan_not_built,
            R.string.nav_comp to R.string.comp_title,
            R.string.nav_exercises to null,
        )

        screens.forEach { (destination, marker) ->
            val before = haptics.performed.size
            tab(destination).performClick()
            assertOneMoreTick(haptics, before, label(destination))

            tab(destination).assertIsSelected()
            if (marker != null) {
                compose.onNodeWithText(label(marker)).assertExists()
            } else {
                // The Exercises screen is the library; "Snatch" labels its Snatch category tile.
                compose.onNodeWithText("Snatch").assertExists()
            }
        }

        // And back to Home: the tap is a normal switch by now, so it ticks like the other three.
        val beforeHome = haptics.performed.size
        tab(R.string.nav_home).performClick()
        assertOneMoreTick(haptics, beforeHome, label(R.string.nav_home))

        tab(R.string.nav_home).assertIsSelected()
        compose.onNodeWithText("Nothing logged yet.").assertExists()
    }

    @Test
    fun `tapping the selected tab ticks once and stays on its screen`() {
        val haptics = showRecording()
        val before = haptics.performed.size

        tab(R.string.nav_home).performClick()
        assertOneMoreTick(haptics, before, "Home")

        tab(R.string.nav_home).assertIsSelected()
        compose.onNodeWithText("Nothing logged yet.").assertExists()
    }

    @Test
    fun `a held finger records nothing`() {
        val haptics = showRecording()
        val plan = compose.onNode(hasText(label(R.string.nav_plan)) and isSelectable())

        plan.performTouchInput { down(center) }
        compose.waitForIdle()
        assertTrue("a finger down must not tick", haptics.performed.isEmpty())

        compose.mainClock.advanceTimeBy(1_000L)
        compose.waitForIdle()
        assertTrue("a held finger must not tick", haptics.performed.isEmpty())

        plan.performTouchInput { cancel() }
        compose.waitForIdle()
        assertTrue("a cancelled press must not tick", haptics.performed.isEmpty())
        tab(R.string.nav_home).assertIsSelected()
    }

    @Test
    fun `a disabled provider records nothing and the tap still selects`() {
        val haptics = showRecording(enabled = { false })

        tab(R.string.nav_plan).performClick()
        compose.waitForIdle()

        assertTrue("a disabled provider must be silent", haptics.performed.isEmpty())
        tab(R.string.nav_plan).assertIsSelected()
    }
}
