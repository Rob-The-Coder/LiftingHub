package com.liftinghub.ui.theme

import androidx.annotation.StringRes
import com.liftinghub.R
import com.materialkolor.PaletteStyle

/** The eight DESIGN §2.1 palette styles the Appearance menu offers, in menu order. */
enum class PaletteStyleOption(@StringRes val label: Int, val style: PaletteStyle) {
    TonalSpot(R.string.palette_style_tonal_spot, PaletteStyle.TonalSpot),
    Vibrant(R.string.palette_style_vibrant, PaletteStyle.Vibrant),
    Expressive(R.string.palette_style_expressive, PaletteStyle.Expressive),
    Rainbow(R.string.palette_style_rainbow, PaletteStyle.Rainbow),
    FruitSalad(R.string.palette_style_fruit_salad, PaletteStyle.FruitSalad),
    Monochrome(R.string.palette_style_monochrome, PaletteStyle.Monochrome),
    Neutral(R.string.palette_style_neutral, PaletteStyle.Neutral),
    Content(R.string.palette_style_content, PaletteStyle.Content),
}
