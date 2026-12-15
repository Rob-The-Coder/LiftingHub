package com.liftinghub.ui.theme

import androidx.annotation.StringRes
import com.liftinghub.R

/** The seed a fresh install generates its palette from: the purple the model defaults to. */
const val DefaultThemeColour: Int = 0xFF6750A4.toInt()

/** The six seeds the Appearance screen offers, in the order its swatches paint them. */
enum class ThemeColourPreset(val argb: Int, @StringRes val label: Int) {
    Purple(DefaultThemeColour, R.string.theme_colour_purple),
    Teal(0xFF006A6A.toInt(), R.string.theme_colour_teal),
    Green(0xFF386A20.toInt(), R.string.theme_colour_green),
    Rose(0xFF8C4A60.toInt(), R.string.theme_colour_rose),
    Red(0xFF9C4146.toInt(), R.string.theme_colour_red),
    Gold(0xFF765A00.toInt(), R.string.theme_colour_gold),
}

/**
 * Six hex digits in either case to an opaque ARGB seed; anything else is null, so an incomplete
 * or invalid field value changes nothing.
 */
fun parseThemeColour(hex: String): Int? {
    if (hex.length != 6 || hex.any { it !in '0'..'9' && it !in 'a'..'f' && it !in 'A'..'F' }) {
        return null
    }
    return 0xFF000000.toInt() or hex.toInt(16)
}

/** The six uppercase RGB hex digits [seed] carries, the form the hex field shows. */
fun themeColourHex(seed: Int): String =
    (seed and 0xFFFFFF).toString(16).padStart(6, '0').uppercase()
