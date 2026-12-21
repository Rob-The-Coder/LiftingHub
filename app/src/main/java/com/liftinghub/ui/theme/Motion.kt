package com.liftinghub.ui.theme

import androidx.compose.animation.core.spring
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MotionScheme

/**
 * DESIGN §6: everything derives from the expressive scheme. No fifth duration, no bespoke curve.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val AppMotion: MotionScheme = MotionScheme.expressive()

/** DESIGN §6.1: the springs that matter, on top of the scheme. */
object AppSprings {
    /** Rail / panel width. Settles around 250ms. */
    val panel = spring<Float>(dampingRatio = 0.82f, stiffness = 380f)

    /** Press feedback, morph return. Settles around 300ms with about 9% overshoot. */
    val press = spring<Float>(dampingRatio = 0.6f, stiffness = 500f)
}

/** DESIGN §6.1: the search slot's literal timings, the only durations outside the scheme. */
object AppDurations {
    /** The search field's fade in. */
    const val searchFadeIn = 200

    /** The search field's expand in. */
    const val searchExpandIn = 250

    /** The search field's fade out. */
    const val searchFadeOut = 150

    /** The search field's shrink out. */
    const val searchShrinkOut = 200
}
