package com.liftinghub.ui.theme

import com.materialkolor.PaletteStyle
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Pins the eight DESIGN §2.1 palette styles in order, and each one's materialkolor mapping:
 * Fidelity is never offered.
 */
class PaletteStyleTest {

    @Test
    fun `the eight styles keep DESIGN's order`() {
        assertEquals(
            listOf(
                PaletteStyleOption.TonalSpot,
                PaletteStyleOption.Vibrant,
                PaletteStyleOption.Expressive,
                PaletteStyleOption.Rainbow,
                PaletteStyleOption.FruitSalad,
                PaletteStyleOption.Monochrome,
                PaletteStyleOption.Neutral,
                PaletteStyleOption.Content,
            ),
            PaletteStyleOption.entries,
        )
    }

    @Test
    fun `each style maps to materialkolor's own`() {
        assertEquals(PaletteStyle.TonalSpot, PaletteStyleOption.TonalSpot.style)
        assertEquals(PaletteStyle.Vibrant, PaletteStyleOption.Vibrant.style)
        assertEquals(PaletteStyle.Expressive, PaletteStyleOption.Expressive.style)
        assertEquals(PaletteStyle.Rainbow, PaletteStyleOption.Rainbow.style)
        assertEquals(PaletteStyle.FruitSalad, PaletteStyleOption.FruitSalad.style)
        assertEquals(PaletteStyle.Monochrome, PaletteStyleOption.Monochrome.style)
        assertEquals(PaletteStyle.Neutral, PaletteStyleOption.Neutral.style)
        assertEquals(PaletteStyle.Content, PaletteStyleOption.Content.style)
    }
}
