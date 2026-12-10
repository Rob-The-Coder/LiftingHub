package com.liftinghub.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * DESIGN §3. The corner scale, as values, so anything that has to rebuild a shape from the
 * system (a connected button seam, a concentric nest) reads the same number.
 */
object AppCorners {
    val extraSmall = 16.dp
    val small = 20.dp
    val medium = 24.dp
    val large = 28.dp
    val extraLarge = 32.dp

    /**
     * The menu swatch's corner: the one named exception to the 16dp floor, because a 16dp corner
     * on a 32dp-tall box is a pill; the reference clips its swatches at 8dp.
     */
    val swatch = 8.dp
}

/**
 * DESIGN §3. The floor is 16dp: no 4, 6, 8 or 12dp corner exists in this app, and that single
 * rule does more for the Expressive read than any animation.
 */
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(AppCorners.extraSmall),
    small = RoundedCornerShape(AppCorners.small),
    medium = RoundedCornerShape(AppCorners.medium),
    large = RoundedCornerShape(AppCorners.large),
    extraLarge = RoundedCornerShape(AppCorners.extraLarge),
)
