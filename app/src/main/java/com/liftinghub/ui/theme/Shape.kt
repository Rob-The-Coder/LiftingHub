package com.liftinghub.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.Dp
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
     * The menu swatch's corner: a named exception to the 16dp floor, because a 16dp corner on a
     * 32dp-tall box is a pill; the reference clips its swatches at 8dp.
     */
    val swatch = 8.dp

    /**
     * The segmented settings group's inner seam: the radius a row paints where its neighbour
     * follows, measured on the reference. A 20dp corner there would tear the group into separate
     * cards, so the seam is what keeps its rows one shape.
     */
    val rowSeam = 5.dp
}

/**
 * DESIGN §3, §10.1. The settings group's corner at one edge: [AppCorners.small] where the group
 * ends or the row is held, [AppCorners.rowSeam] where a neighbour follows. It is the one
 * statement of the segmented rule: [settingsRowShape] reads it for a card's four corners, and the
 * rows animate it for the press.
 */
fun settingsRowCorner(groupEnd: Boolean, pressed: Boolean): Dp =
    if (groupEnd || pressed) AppCorners.small else AppCorners.rowSeam

/**
 * DESIGN §3, §10.1's menu rule applied to settings rows: a group's first row rounds 20dp on top
 * and seams beneath, a middle row seams all round, the last row seams above and rounds 20dp
 * underneath, a one-row group rounds 20dp everywhere, and a held row rounds 20dp at every corner.
 */
fun settingsRowShape(first: Boolean, last: Boolean, pressed: Boolean = false): RoundedCornerShape =
    RoundedCornerShape(
        topStart = settingsRowCorner(groupEnd = first, pressed = pressed),
        topEnd = settingsRowCorner(groupEnd = first, pressed = pressed),
        bottomStart = settingsRowCorner(groupEnd = last, pressed = pressed),
        bottomEnd = settingsRowCorner(groupEnd = last, pressed = pressed),
    )

/**
 * DESIGN §3. The floor is 16dp: the radii below it are named in the token layer, never invented at
 * a call site — [AppCorners.swatch] and [AppCorners.rowSeam] are the named exceptions — and that
 * single rule does more for the Expressive read than any animation.
 */
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(AppCorners.extraSmall),
    small = RoundedCornerShape(AppCorners.small),
    medium = RoundedCornerShape(AppCorners.medium),
    large = RoundedCornerShape(AppCorners.large),
    extraLarge = RoundedCornerShape(AppCorners.extraLarge),
)
