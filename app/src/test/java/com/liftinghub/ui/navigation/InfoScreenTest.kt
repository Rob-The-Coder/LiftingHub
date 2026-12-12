package com.liftinghub.ui.navigation

import android.content.Intent
import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.liftinghub.R
import com.liftinghub.ui.haptics.AppHaptic
import com.liftinghub.ui.haptics.AppHapticsProvider
import com.liftinghub.ui.haptics.HapticPlayer
import com.liftinghub.ui.screens.InfoScreen
import com.liftinghub.ui.theme.LiftingHubTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Pins the Info screen: against a version handed in, never the test APK's own manifest, against a
 * creator picture handed in, so both avatar states are pinned without a network, and against the
 * shell's way in and out — the hub's Info row opens the screen and back returns to the hub.
 *
 * The screen is rendered by Robolectric rather than an emulator, so it runs in
 * `:app:testDebugUnitTest` with the rest of the JVM tests.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class InfoScreenTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var density = 1f
    private lateinit var scheme: ColorScheme

    /** Records every haptic the row asks for, so a tick can be counted and typed. */
    private class RecordingHaptics : HapticPlayer {
        val performed = mutableListOf<AppHaptic>()

        override fun invoke(event: AppHaptic) {
            performed += event
        }
    }

    private fun label(@StringRes id: Int): String = compose.activity.getString(id)

    private fun px(dp: Float): Float = dp * density

    private fun showInfo(
        versionName: String?,
        creatorAvatar: ImageBitmap? = null,
    ) {
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                density = LocalDensity.current.density
                scheme = MaterialTheme.colorScheme
                InfoScreen(
                    versionName = versionName,
                    creatorAvatar = creatorAvatar,
                    onBack = {},
                )
            }
        }
        compose.waitForIdle()
    }

    /** A solid picture built in code: the suite never reaches the network. */
    private fun picture(colour: Color = Color.Red): ImageBitmap =
        Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
            .apply { eraseColor(colour.toArgb()) }
            .asImageBitmap()

    private fun pixels(): PixelMap = compose.onRoot().captureToImage().toPixelMap()

    /** The first run of rows painted [colour] at or below [fromY]. */
    private fun PixelMap.topmostColourBounds(colour: Color, fromY: Int = 0): Rect? {
        val argb = colour.toArgb()
        val rows = (fromY until height).filter { y ->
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

    @Test
    fun `the hero shows the version it is handed`() {
        showInfo(versionName = "2026.12")

        compose.onNodeWithText("2026.12").assertIsDisplayed()
    }

    @Test
    fun `a null version drops the chip`() {
        val version = mutableStateOf<String?>("2026.12")
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                InfoScreen(versionName = version.value, creatorAvatar = null, onBack = {})
            }
        }
        compose.waitForIdle()
        compose.onNodeWithText("2026.12").assertIsDisplayed()

        version.value = null
        compose.waitForIdle()

        compose.onAllNodesWithText("2026.12").assertCountEquals(0)
    }

    @Test
    fun `the hero keeps the mark at 112dp on a 28dp padded card`() {
        showInfo(versionName = "2026.12")
        val shot = pixels()

        // The mark is a dark tile now, not a primaryContainer fill: its field is the launcher
        // background colour, and the first run of it inside the hero card is the tile — the
        // card's own fill runs above it for the padding.
        val card = shot.topmostColourBounds(scheme.surfaceContainer)
        assertNotNull("the hero painted no card", card)
        val mark = shot.topmostColourBounds(Color(0xFF1D1B20), fromY = card!!.top.toInt())
        assertNotNull("the hero painted no mark", mark)
        mark!!
        assertEquals("the mark is 112dp wide", px(112f), mark.width, px(0.75f))
        assertEquals("the mark is 112dp tall", px(112f), mark.height, px(0.75f))

        // Above the mark the card's fill runs for the padding, so the last row of that fill is
        // the card's top edge; the band between it and the mark is the hero's 28dp.
        val markTop = mark.top.toInt()
        var row = markTop - 1
        val cardFill = scheme.surfaceContainer.toArgb()
        while (row >= 0 && shot[mark.center.x.toInt(), row].toArgb() == cardFill) row--
        assertEquals(
            "the card pads 28dp above its mark",
            px(28f),
            (markTop - (row + 1)).toFloat(),
            px(0.75f),
        )
    }

    @Test
    fun `the hero card starts 37dp under the page title`() {
        showInfo(versionName = "2026.12")
        val shot = pixels()

        // The header ends at the title's box, so the space the eye reads between the page title and
        // the hero's panel is the screen's top padding alone: the reference lands 120px of ink here.
        val title = compose.onNodeWithText(label(R.string.info_title)).fetchSemanticsNode()
        val card = shot.topmostColourBounds(scheme.surfaceContainer)
        assertNotNull("the hero painted no card", card)
        assertEquals(
            "the hero card starts 37dp under the title",
            px(37f),
            card!!.top - title.boundsInRoot.bottom,
            px(0.75f),
        )
    }

    @Test
    fun `the hero card measures 267dp`() {
        showInfo(versionName = "2026.12")
        val card = pixels().topmostColourBounds(scheme.surfaceContainer)
        assertNotNull("the hero painted no card", card)
        // The whole card passes through the name's line box, which this graphics stack draws
        // 1.7dp under the capture's ink measurement; the tolerance is that gap, where each
        // spacer is 4dp, so a moved one still fails.
        assertEquals("the hero card measures 267dp", px(267f), card!!.height, px(2f))
    }

    @Test
    fun `the name sits 12dp above the chips`() {
        showInfo(versionName = "2026.12")
        val shot = pixels()

        val name = compose.onNodeWithText(label(R.string.app_name))
            .fetchSemanticsNode().boundsInRoot
        // The scan starts under the name, so containerHigh pixels inside the mark's raster
        // cannot stand in for the pills.
        val chips = shot.topmostColourBounds(
            scheme.surfaceContainerHigh,
            fromY = name.bottom.toInt(),
        )
        assertNotNull("the hero painted no chips", chips)
        assertEquals(
            "the name sits 12dp above the chips",
            px(12f),
            chips!!.top - name.bottom,
            px(0.75f),
        )
    }

    @Test
    fun `the chips are 4dp apart`() {
        showInfo(versionName = "2026.12")
        val shot = pixels()

        // As above: only scan under the name, where the pills are.
        val nameBottom = compose.onNodeWithText(label(R.string.app_name))
            .fetchSemanticsNode().boundsInRoot.bottom.toInt()
        val band = shot.topmostColourBounds(scheme.surfaceContainerHigh, fromY = nameBottom)
        assertNotNull("the hero painted no chips", band)
        val argb = scheme.surfaceContainerHigh.toArgb()
        // Columns rather than one row: the labels interrupt any single line, but each pill is
        // painted at its own full width, so two column runs stand for the two pills.
        val painted = (band!!.left.toInt() until band.right.toInt()).filter { x ->
            (band.top.toInt() until band.bottom.toInt()).any { y -> shot[x, y].toArgb() == argb }
        }
        val gaps = painted.zipWithNext().filter { (a, b) -> b - a > 1 }
        assertEquals("the chips' row paints two pills", 1, gaps.size)
        assertEquals(
            "the chips are 4dp apart",
            px(4f),
            (gaps.single().second - gaps.single().first - 1).toFloat(),
            px(0.75f),
        )
    }

    @Test
    fun `the link card is 86dp tall`() {
        showInfo(versionName = "2026.12")

        // The merged node is the whole card the click covers, not just its label.
        val link = compose.onNode(hasText(label(R.string.info_github)) and hasClickAction())
            .fetchSemanticsNode().boundsInRoot
        assertEquals("the link card is 86dp tall", px(86f), link.height, px(0.75f))
    }

    @Test
    fun `the link card starts 16dp under the hero card`() {
        showInfo(versionName = "2026.12")
        val shot = pixels()

        // The hero's fill ends one row past its last painted row, so the rect's bottom is the card's
        // bottom edge; the link card's merged node opens at the surface's own top.
        val hero = shot.topmostColourBounds(scheme.surfaceContainer)
        assertNotNull("the hero painted no card", hero)
        val link = compose.onNode(hasText(label(R.string.info_github)) and hasClickAction())
            .fetchSemanticsNode().boundsInRoot
        assertEquals(
            "the link card starts 16dp under the hero card",
            px(16f),
            link.top - hero!!.bottom,
            px(0.75f),
        )
    }

    @Test
    fun `the creator label keeps 24dp under the link card`() {
        showInfo(versionName = "2026.12")

        // 16dp of column plus the section's own 8dp: the label's box stays 24dp down, so the 8dp
        // can never be shaved off or moved between the label and its row.
        val link = compose.onNode(hasText(label(R.string.info_github)) and hasClickAction())
            .fetchSemanticsNode().boundsInRoot
        val creator = compose.onNodeWithText(label(R.string.info_creator))
            .fetchSemanticsNode().boundsInRoot
        assertEquals(
            "the creator label keeps 24dp under the link card",
            px(24f),
            creator.top - link.bottom,
            px(0.75f),
        )
    }

    @Test
    fun `the creator section sits between the link row and the About card`() {
        showInfo(versionName = "2026.12")

        compose.onNodeWithText(label(R.string.info_creator)).assertIsDisplayed()
        val row = compose.onNode(hasText(label(R.string.info_creator_name)) and hasClickAction())
        row.assertIsDisplayed()
        compose.onNodeWithText(label(R.string.info_creator_role), useUnmergedTree = true)
            .assertIsDisplayed()

        val link = compose.onNodeWithText(label(R.string.info_github)).fetchSemanticsNode()
        val creator = row.fetchSemanticsNode().boundsInRoot
        val about = compose.onNodeWithText(label(R.string.info_about_body)).fetchSemanticsNode()
        assertTrue("the creator follows the link row", creator.top >= link.boundsInRoot.bottom)
        assertTrue("the About card follows the creator", about.boundsInRoot.top >= creator.bottom)
    }

    @Test
    fun `a missing picture draws the creator monogram`() {
        showInfo(versionName = "2026.12", creatorAvatar = null)

        // The fallback is the creator's own initial.
        compose.onAllNodesWithText(label(R.string.info_creator_name).take(1), useUnmergedTree = true)
            .assertCountEquals(1)
    }

    @Test
    fun `a supplied picture fills the slot and drops the monogram`() {
        showInfo(versionName = "2026.12", creatorAvatar = picture())

        compose.onAllNodesWithText(label(R.string.info_creator_name).take(1), useUnmergedTree = true)
            .assertCountEquals(0)

        val row = compose.onNode(hasText(label(R.string.info_creator_name)) and hasClickAction())
            .fetchSemanticsNode().boundsInRoot
        // The slot starts at the row's 16dp inset and is a 60dp circle, so this probe is the
        // picture and not the card behind it.
        val slotX = (row.left + px(16f) + px(30f)).toInt()
        assertEquals(
            "the picture fills the avatar slot",
            Color.Red.toArgb(),
            pixels()[slotX, row.center.y.toInt()].toArgb(),
        )
    }

    @Test
    fun `the creator row opens the profile and ticks once`() {
        val haptics = RecordingHaptics()
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                AppHapticsProvider(player = haptics) {
                    InfoScreen(versionName = "2026.12", creatorAvatar = null, onBack = {})
                }
            }
        }
        compose.waitForIdle()

        compose.onNode(hasText(label(R.string.info_creator_name)) and hasClickAction())
            .performClick()
        compose.waitForIdle()

        assertEquals("the row ticks exactly once", listOf(AppHaptic.Tap), haptics.performed)
        val started = shadowOf(compose.activity).nextStartedActivity
        assertNotNull("the row started no activity", started)
        assertEquals(Intent.ACTION_VIEW, started.action)
        assertEquals(label(R.string.info_creator_url), started.data.toString())
    }

    @Test
    fun `the About paragraph and the licence are the last blocks`() {
        showInfo(versionName = "2026.12")

        val about = compose.onNodeWithText(label(R.string.info_about_body))
        about.assertIsDisplayed()
        val licence = compose.onNodeWithText(label(R.string.info_licence))
        licence.assertIsDisplayed()
        assertTrue(
            "the licence closes the page below the About paragraph",
            licence.fetchSemanticsNode().boundsInRoot.top >
                about.fetchSemanticsNode().boundsInRoot.bottom,
        )
    }

    @Test
    fun `the Info row opens the Info screen and back returns to the hub`() {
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

        compose.onNodeWithText(label(R.string.settings_info)).performClick()
        compose.waitForIdle()

        compose.onNodeWithText(label(R.string.info_about_body)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.settings_appearance)).assertDoesNotExist()

        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()

        compose.onNodeWithText(label(R.string.settings_appearance)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.settings_info_detail)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.info_about_body)).assertDoesNotExist()
    }
}
