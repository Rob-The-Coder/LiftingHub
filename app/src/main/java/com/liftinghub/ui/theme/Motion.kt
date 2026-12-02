package com.liftinghub.ui.theme

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MotionScheme
import androidx.compose.ui.unit.IntSize

/**
 * DESIGN §6: everything derives from the expressive scheme. No fifth duration, no bespoke curve.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val AppMotion: MotionScheme = MotionScheme.expressive()

/** DESIGN §6.1: the springs that matter, on top of the scheme. */
object AppSprings {
    /** Nav bar reveal/hide. Settles around 210ms. */
    val navBar = spring<Float>(dampingRatio = 0.9f, stiffness = 700f)

    /** The nav item gaining or losing its icon. Same spring, sized. */
    val navBarIcon: FiniteAnimationSpec<IntSize> = spring(dampingRatio = 0.9f, stiffness = 700f)

    /** Rail / panel width. Settles around 250ms. */
    val panel = spring<Float>(dampingRatio = 0.82f, stiffness = 380f)

    /** Press feedback, morph return. Settles around 300ms with about 9% overshoot. */
    val press = spring<Float>(dampingRatio = 0.6f, stiffness = 500f)
}
