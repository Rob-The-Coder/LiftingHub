package com.liftinghub.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

class AppSpringsTest {

    @Test
    fun `nav capsule keeps the expressive damping ratio`() {
        assertEquals(0.9f, AppSprings.navBar.dampingRatio, 1e-6f)
    }

    @Test
    fun `nav capsule settles around 120 ms`() {
        val settleMs = settleTimeMs(AppSprings.navBar.dampingRatio, AppSprings.navBar.stiffness)
        assertTrue("settled at $settleMs ms", settleMs in 110.0..135.0)
    }

    /**
     * The 1 %-settle time of Compose's damped step response,
     * `x(t) = 1 - e^(-ζωt) (cos(ω_d t) + ζ/√(1-ζ²) sin(ω_d t))`, with the spring's unit mass.
     * `Float`'s default visibility threshold is 0.01, so the first `t` that brings the error
     * under it is when the spring has settled.
     */
    private fun settleTimeMs(dampingRatio: Float, stiffness: Float): Double {
        val zeta = dampingRatio.toDouble()
        val omega = sqrt(stiffness.toDouble())
        val damped = omega * sqrt(1.0 - zeta * zeta)
        var t = 0.0
        while (t < SCAN_SECONDS) {
            val response = 1.0 - exp(-zeta * omega * t) *
                (cos(damped * t) + zeta / sqrt(1.0 - zeta * zeta) * sin(damped * t))
            if (abs(1.0 - response) < VISIBILITY_THRESHOLD) return t * 1000.0
            t += SCAN_STEP_SECONDS
        }
        return t * 1000.0
    }

    private companion object {
        /** Compose's default visibility threshold for `Float` animations. */
        const val VISIBILITY_THRESHOLD = 0.01

        /** Far past any spring in the theme, so the scan always terminates. */
        const val SCAN_SECONDS = 2.0

        /** A tenth of a millisecond, well inside the band the test asserts. */
        const val SCAN_STEP_SECONDS = 0.0001
    }
}
