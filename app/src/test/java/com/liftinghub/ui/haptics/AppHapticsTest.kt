package com.liftinghub.ui.haptics

import android.view.HapticFeedbackConstants
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Pins the event → constant mapping at both API levels the app supports. The mapping takes the SDK
 * level as a parameter, so this is a plain JVM test: no device, no Robolectric.
 */
class AppHapticsTest {

    @Test
    fun `from API 30 up each event has its own constant`() {
        assertEquals(
            HapticFeedbackConstants.VIRTUAL_KEY,
            hapticConstant(AppHaptic.Tap, 36),
        )
        assertEquals(
            HapticFeedbackConstants.CONFIRM,
            hapticConstant(AppHaptic.Confirm, 36),
        )
        assertEquals(
            HapticFeedbackConstants.GESTURE_THRESHOLD_ACTIVATE,
            hapticConstant(AppHaptic.Complete, 36),
        )
        assertEquals(
            HapticFeedbackConstants.REJECT,
            hapticConstant(AppHaptic.Reject, 36),
        )
    }

    @Test
    fun `below API 30 every event falls back to the virtual key`() {
        AppHaptic.entries.forEach { event ->
            assertEquals(
                "$event falls back on API 26",
                HapticFeedbackConstants.VIRTUAL_KEY,
                hapticConstant(event, 26),
            )
        }
    }
}
