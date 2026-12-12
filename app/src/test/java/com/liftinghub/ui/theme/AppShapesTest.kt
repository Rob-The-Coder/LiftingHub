package com.liftinghub.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Pins the settings group's segmented shape: each slot's four corners, read as dp off the returned
 * shape, and the held row's rounding wherever it sits.
 *
 * Plain JVM, like [ThemeModeTest]: [settingsRowShape] is a pure function over the token layer, so
 * a [Density] of 1 reads a corner size in dp without a device or Robolectric.
 */
class AppShapesTest {

    private val density = Density(1f)

    private fun corners(shape: RoundedCornerShape): List<Float> = listOf(
        shape.topStart,
        shape.topEnd,
        shape.bottomStart,
        shape.bottomEnd,
    ).map { it.toPx(Size.Zero, density) }

    @Test
    fun `a group's first row rounds its top and seams beneath`() {
        assertEquals(
            listOf(20f, 20f, 5f, 5f),
            corners(settingsRowShape(first = true, last = false)),
        )
    }

    @Test
    fun `a middle row seams all round`() {
        assertEquals(
            listOf(5f, 5f, 5f, 5f),
            corners(settingsRowShape(first = false, last = false)),
        )
    }

    @Test
    fun `a group's last row seams above and rounds beneath`() {
        assertEquals(
            listOf(5f, 5f, 20f, 20f),
            corners(settingsRowShape(first = false, last = true)),
        )
    }

    @Test
    fun `a one-row group rounds every corner`() {
        assertEquals(
            listOf(20f, 20f, 20f, 20f),
            corners(settingsRowShape(first = true, last = true)),
        )
    }

    @Test
    fun `a held row rounds every corner wherever it sits`() {
        listOf(true to true, true to false, false to true, false to false).forEach { (first, last) ->
            assertEquals(
                "held first=$first last=$last",
                listOf(20f, 20f, 20f, 20f),
                corners(settingsRowShape(first = first, last = last, pressed = true)),
            )
        }
    }
}
