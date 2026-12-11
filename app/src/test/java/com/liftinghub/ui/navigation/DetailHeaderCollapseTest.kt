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
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import com.liftinghub.R
import com.liftinghub.ui.haptics.AppHapticsProvider
import com.liftinghub.ui.theme.LiftingHubTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Pins DESIGN §11's collapse on the Info route, the viewport the page genuinely overflows: the
 * header's 108dp at rest, its bar pinned while the page rises by exactly the distance scrolled,
 * and the 56dp title inside a 64dp `surfaceContainer` band once the scroll passes the 44dp
 * collapse distance. It also pins the bar's place in the route: the header is the screen's first
 * child, so it leads the accessibility order the way it did before the collapse existed.
 *
 * The hub's own page is about 444dp of content, so it never scrolls at a phone's height; the
 * Info route carries the same shared header over more, which is what makes the collapse
 * measurable without a device.
 *
 * The shell is rendered by Robolectric rather than an emulator, so it runs in
 * `:app:testDebugUnitTest` with the rest of the JVM tests.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h600dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DetailHeaderCollapseTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var density = 1f
    private lateinit var scheme: ColorScheme

    private fun label(@StringRes id: Int): String = compose.activity.getString(id)

    private fun px(dp: Float): Float = dp * density

    private fun pixels(): PixelMap = compose.onRoot().captureToImage().toPixelMap()

    /** The first run of rows painted [colour]: the collapsed bar, above the hero card sharing it. */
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

    /** The shell's way in: the account action, its Settings row, then the hub's Info row. */
    private fun showInfoRoute() {
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                density = LocalDensity.current.density
                scheme = MaterialTheme.colorScheme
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
        compose.onNodeWithText(label(R.string.settings_info)).performClick()
        compose.waitForIdle()
    }

    private fun title(): Rect = compose.onNodeWithText(label(R.string.info_title))
        .fetchSemanticsNode().boundsInRoot

    private fun backTarget(): Rect = compose.onNodeWithContentDescription(label(R.string.back))
        .fetchSemanticsNode().boundsInRoot

    private fun appName(): Rect = compose.onNodeWithText(label(R.string.app_name))
        .fetchSemanticsNode().boundsInRoot

    /** The page's own scroll by a dp delta: the route has one scrollable and no nesting. */
    private fun scrollBy(dp: Float) {
        compose.onNode(hasScrollAction())
            .performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, px(dp)) }
        compose.waitForIdle()
    }

    /** The bar row's top: its 40dp target is centred in the 64dp row, so the row opens 12dp up. */
    private fun barTop(back: Rect): Float = back.top - px(12f)

    @Test
    fun `at rest the title is display scale on a 108dp header`() {
        showInfoRoute()

        val back = backTarget()
        val title = title()
        assertEquals(
            "the title opens at the 16dp margin",
            px(16f),
            title.left - (back.left - px(16f)),
            px(0.5f),
        )
        assertEquals("the title's box is displaySmall's 44dp", px(44f), title.height, px(0.5f))
        assertEquals(
            "the header's content is 108dp tall",
            px(108f),
            title.bottom - barTop(back),
            px(0.5f),
        )
    }

    @Test
    fun `a partial scroll keeps the bar pinned and moves the page once`() {
        showInfoRoute()
        val back = backTarget()
        val name = appName()

        scrollBy(20f)

        val movedBack = backTarget()
        val movedName = appName()
        assertEquals("the back target stays at the top", back.top, movedBack.top, px(0.5f))
        assertEquals("the back target keeps its column", back.left, movedBack.left, px(0.5f))
        assertEquals(
            "the page rises by exactly the distance scrolled",
            px(20f),
            name.top - movedName.top,
            px(0.5f),
        )
    }

    @Test
    fun `past the collapse distance the title sits in a 64dp surfaceContainer bar`() {
        showInfoRoute()

        scrollBy(46f)

        val back = backTarget()
        val title = title()
        assertEquals(
            "the collapsed title opens beside the back target",
            px(56f),
            title.left - (back.left - px(16f)),
            px(0.5f),
        )
        assertEquals("the collapsed box is titleLarge's 28dp", px(28f), title.height, px(0.5f))
        assertEquals(
            "the title is 18dp below the bar's top",
            px(18f),
            title.top - barTop(back),
            px(0.5f),
        )

        val bar = pixels().topmostColourBounds(scheme.surfaceContainer)
        assertNotNull("the collapsed bar painted no surface", bar)
        assertEquals("the bar reaches the root's top", px(0f), bar!!.top, px(0.5f))
        assertEquals("the bar is 64dp tall", px(64f), bar.height, px(0.5f))
    }

    @Test
    fun `the bar leads the route in the accessibility order`() {
        showInfoRoute()

        // One traversal covers both ends, so this list is the order a screen reader walks: the
        // bar has to come before the page, as it did when the header was the screen's first child.
        val ordered = compose.onAllNodes(
            hasContentDescription(label(R.string.back)) or hasText(label(R.string.app_name)),
        ).fetchSemanticsNodes()
        assertEquals("the bar and the page are both in the tree", 2, ordered.size)
        assertEquals(
            "the back target leads the route",
            listOf(label(R.string.back)),
            ordered.first().config.getOrNull(SemanticsProperties.ContentDescription),
        )
    }
}
