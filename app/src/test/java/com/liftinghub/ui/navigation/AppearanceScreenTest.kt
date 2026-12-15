package com.liftinghub.ui.navigation

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.liftinghub.R
import com.liftinghub.ui.haptics.AppHaptic
import com.liftinghub.ui.haptics.AppHapticsProvider
import com.liftinghub.ui.haptics.HapticPlayer
import com.liftinghub.ui.screens.AppearanceScreen
import com.liftinghub.ui.screens.ThemeModeMenuContent
import com.liftinghub.ui.theme.AppShapes
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.ThemeMode
import com.liftinghub.ui.theme.appColorScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Pins the Appearance screen: the mode menu opens on the row tap, reports the choice once, ticks
 * once per choice, closes itself, and the row shows the value it was handed back; the Material
 * You switch sits 4dp under it, reports once and ticks once, and the scheme and menu swatches
 * follow the switch. The mode and the switch are stateful, the way the shell and `MainActivity`
 * hoist them.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AppearanceScreenTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val recorded = mutableListOf<ThemeMode>()
    private val mode = mutableStateOf(ThemeMode.System)
    private val materialYouEnabled = mutableStateOf(true)
    private val recordedMaterialYou = mutableListOf<Boolean>()
    private val haptics = RecordingHaptics()

    private var density = 1f
    private lateinit var scheme: ColorScheme

    /** The surface the Dark swatch paints: the only swatch that stands off the light page. */
    private var darkSwatch: Color = Color.Unspecified

    private class RecordingHaptics : HapticPlayer {
        val performed = mutableListOf<AppHaptic>()

        override fun invoke(event: AppHaptic) {
            performed += event
        }
    }

    private fun label(@StringRes id: Int): String = compose.activity.getString(id)

    private fun px(dp: Float): Float = dp * density

    private fun pixels(): PixelMap = compose.onRoot().captureToImage().toPixelMap()

    /** The first run of rows painted [colour]: the menu surface, then the selected capsule. */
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

    private fun show() {
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                density = LocalDensity.current.density
                scheme = MaterialTheme.colorScheme
                AppHapticsProvider(player = haptics) {
                    AppearanceScreen(
                        themeMode = mode.value,
                        onThemeModeChange = {
                            recorded += it
                            mode.value = it
                        },
                        materialYou = materialYouEnabled.value,
                        onMaterialYouChange = {
                            recordedMaterialYou += it
                            materialYouEnabled.value = it
                        },
                        onBack = {},
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    /**
     * The open menu's body on its own surface, the way the preview draws the state the popup
     * composes; the popup window itself is not where screen captures reach.
     */
    private fun showMenu(
        selected: ThemeMode = ThemeMode.System,
        materialYou: Boolean = true,
    ) {
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                density = LocalDensity.current.density
                scheme = MaterialTheme.colorScheme
                darkSwatch = appColorScheme(dark = true, materialYou = materialYou).surface
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        modifier = Modifier.width(IntrinsicSize.Max),
                        shape = AppShapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                    ) {
                        ThemeModeMenuContent(
                            selected = selected,
                            onSelect = {},
                            materialYou = materialYou,
                        )
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun `the Theme label sits 33dp under the page title`() {
        show()

        val title = compose.onNodeWithText(label(R.string.appearance_title))
            .fetchSemanticsNode().boundsInRoot
        val theme = compose.onNodeWithText(label(R.string.settings_theme))
            .fetchSemanticsNode().boundsInRoot
        assertEquals(
            "the Theme label sits 33dp under the title's box",
            px(33f),
            theme.top - title.bottom,
            px(0.75f),
        )

        // The gap is the column's padding, not the row handing height back.
        val row = compose.onNode(hasText(label(R.string.settings_theme_mode)) and hasClickAction())
            .fetchSemanticsNode().boundsInRoot
        assertEquals("the settings row keeps its 72dp", px(72f), row.height, px(0.75f))
    }

    @Test
    fun `the Material You row sits 4dp under Theme mode`() {
        show()

        val themeMode = compose.onNode(hasText(label(R.string.settings_theme_mode)) and hasClickAction())
            .fetchSemanticsNode().boundsInRoot
        val materialYou = compose
            .onNode(hasText(label(R.string.settings_material_you)) and isToggleable())
            .fetchSemanticsNode().boundsInRoot
        assertEquals(
            "the two cards are 4dp apart",
            px(4f),
            materialYou.top - themeMode.bottom,
            px(0.75f),
        )
        assertEquals("the Material You row keeps its 72dp", px(72f), materialYou.height, px(0.75f))
        compose.onNodeWithText(label(R.string.settings_material_you_detail), useUnmergedTree = true)
            .assertIsDisplayed()
    }

    @Test
    fun `tapping the Material You row reports once and ticks once`() {
        show()

        compose.onNode(hasText(label(R.string.settings_material_you)) and isToggleable())
            .performClick()
        compose.waitForIdle()

        assertEquals("the flip is reported once", listOf(false), recordedMaterialYou)
        assertEquals("the tap ticks once", listOf(AppHaptic.Tap), haptics.performed)
        compose.onNode(hasText(label(R.string.settings_material_you)) and isToggleable())
            .assertIsOff()
    }

    @Test
    fun `the Material You row shows the state it was handed`() {
        show()
        compose.onNode(hasText(label(R.string.settings_material_you)) and isToggleable())
            .assertIsOn()

        compose.runOnIdle { materialYouEnabled.value = false }
        compose.waitForIdle()
        compose.onNode(hasText(label(R.string.settings_material_you)) and isToggleable())
            .assertIsOff()

        compose.runOnIdle { materialYouEnabled.value = true }
        compose.waitForIdle()
        compose.onNode(hasText(label(R.string.settings_material_you)) and isToggleable())
            .assertIsOn()
    }

    @Test
    fun `with Material You off the scheme is the stock baseline`() {
        var lightComposed: ColorScheme? = null
        var darkComposed: ColorScheme? = null
        var lightOff: ColorScheme? = null
        var darkOff: ColorScheme? = null
        compose.setContent {
            LiftingHubTheme(darkTheme = false, materialYou = false) {
                lightComposed = MaterialTheme.colorScheme
            }
            LiftingHubTheme(darkTheme = true, materialYou = false) {
                darkComposed = MaterialTheme.colorScheme
            }
            lightOff = appColorScheme(dark = false, materialYou = false)
            darkOff = appColorScheme(dark = true, materialYou = false)
        }
        compose.waitForIdle()

        listOf(lightComposed!!, lightOff!!).forEach { scheme ->
            assertEquals(lightColorScheme().primary, scheme.primary)
            assertEquals(lightColorScheme().surface, scheme.surface)
        }
        listOf(darkComposed!!, darkOff!!).forEach { scheme ->
            assertEquals(darkColorScheme().primary, scheme.primary)
            assertEquals(darkColorScheme().surface, scheme.surface)
        }
    }

    @Test
    fun `with Material You on the default scheme keeps the platform selection`() {
        var lightComposed: ColorScheme? = null
        var darkComposed: ColorScheme? = null
        var lightDefault: ColorScheme? = null
        var darkDefault: ColorScheme? = null
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                lightComposed = MaterialTheme.colorScheme
            }
            LiftingHubTheme(darkTheme = true) {
                darkComposed = MaterialTheme.colorScheme
            }
            lightDefault = appColorScheme(dark = false)
            darkDefault = appColorScheme(dark = true)
        }
        compose.waitForIdle()

        listOf(dynamicLightColorScheme(compose.activity), lightDefault!!).forEach { expected ->
            assertEquals(expected.primary, lightComposed!!.primary)
            assertEquals(expected.surface, lightComposed!!.surface)
        }
        listOf(dynamicDarkColorScheme(compose.activity), darkDefault!!).forEach { expected ->
            assertEquals(expected.primary, darkComposed!!.primary)
            assertEquals(expected.surface, darkComposed!!.surface)
        }
    }

    @Test
    fun `the menu swatch wears an 8dp corner`() {
        showMenu()
        val shot = pixels()

        val dark = compose.onNode(hasText(label(R.string.theme_mode_dark)) and isSelectable())
            .fetchSemanticsNode().boundsInRoot
        // The swatch is the row's first slot: 16dp inside it and centred in the 44dp row.
        val left = (dark.left + px(16f)).toInt()
        val right = (dark.left + px(16f + 72f)).toInt()
        val top = (dark.top + px(6f)).toInt()
        val bottom = (dark.top + px(6f + 32f)).toInt()
        val argb = darkSwatch.toArgb()

        val rows = (top until bottom).filter { y ->
            (left until right).any { x -> shot[x, y].toArgb() == argb }
        }
        assertTrue("the menu painted no swatch", rows.isNotEmpty())
        val painted = (left until right).filter { x -> shot[x, rows.first()].toArgb() == argb }
        assertEquals(
            "the swatch's top row spans 56dp of its 72dp",
            px(56f),
            (painted.last() - painted.first() + 1).toFloat(),
            px(1f),
        )
    }

    @Test
    fun `with Material You off the Dark swatch paints the baseline dark surface`() {
        showMenu(materialYou = false)
        val shot = pixels()

        assertEquals(darkColorScheme().surface, darkSwatch)
        val dark = compose.onNode(hasText(label(R.string.theme_mode_dark)) and isSelectable())
            .fetchSemanticsNode().boundsInRoot
        val x = (dark.left + px(16f + 36f)).toInt()
        val y = (dark.top + px(6f + 16f)).toInt()
        assertEquals(
            "the Dark swatch paints the baseline dark surface",
            darkColorScheme().surface.toArgb(),
            shot[x, y].toArgb(),
        )
    }

    @Test
    fun `the menu label is 14sp`() {
        showMenu()

        // Unmerged, so the box is the label's own line and not the 44dp item. This graphics
        // stack paints a line 7/6 of its size, so labelLarge's 14sp box is 49px here where
        // bodyLarge's 16sp box would be 56px: a revert turns this red.
        val menuLabel = compose.onNodeWithText(label(R.string.theme_mode_dark), useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot
        assertEquals(
            "the menu label's box is 14sp's",
            px(14f * 7f / 6f),
            menuLabel.height,
            px(0.75f),
        )
    }

    @Test
    fun `the selected capsule is 44dp inside the menu`() {
        showMenu()
        val shot = pixels()

        val menu = shot.topmostColourBounds(scheme.surfaceContainer)
        assertNotNull("the menu painted no surface", menu)
        val capsule = shot.topmostColourBounds(scheme.secondaryContainer)
        assertNotNull("the menu painted no capsule", capsule)
        assertEquals("the selected capsule is 44dp tall", px(44f), capsule!!.height, px(0.75f))
        assertEquals(
            "the capsule sits 4dp inside the menu's top edge",
            px(4f),
            capsule.top - menu!!.top,
            px(0.75f),
        )
        assertEquals(
            "the capsule sits 4dp inside the menu's leading edge",
            px(4f),
            capsule.left - menu.left,
            px(0.75f),
        )
    }

    @Test
    fun `the row opens the menu and the choice lands on the row`() {
        show()

        compose.onNodeWithText(label(R.string.settings_theme_mode)).performClick()
        compose.waitForIdle()

        // The row already prints "System", so the menu item makes two.
        assertEquals(
            2,
            compose.onAllNodesWithText(label(R.string.theme_mode_system))
                .fetchSemanticsNodes().size,
        )
        listOf(R.string.theme_mode_light, R.string.theme_mode_dark).forEach { id ->
            compose.onNodeWithText(label(id)).assertIsDisplayed()
        }
        // The current mode is announced as selected, the way a radio group reports it.
        compose.onNode(hasText(label(R.string.theme_mode_system)) and isSelectable())
            .assertIsSelected()
        listOf(R.string.theme_mode_light, R.string.theme_mode_dark).forEach { id ->
            compose.onNode(hasText(label(id)) and isSelectable()).assertIsNotSelected()
        }
        assertEquals("opening the menu ticks once", listOf(AppHaptic.Tap), haptics.performed)

        compose.onNodeWithText(label(R.string.theme_mode_dark)).performClick()
        compose.waitForIdle()

        assertEquals("the choice is reported once", listOf(ThemeMode.Dark), recorded)
        assertEquals("choosing ticks once more", 2, haptics.performed.size)
        assertEquals("the second tick is a Tap", AppHaptic.Tap, haptics.performed.last())
        listOf(
            R.string.theme_mode_system,
            R.string.theme_mode_light,
        ).forEach { id ->
            compose.onNodeWithText(label(id)).assertDoesNotExist()
        }
        compose.onNodeWithText(label(R.string.theme_mode_dark)).assertIsDisplayed()
    }
}
