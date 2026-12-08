package com.liftinghub.ui.navigation

import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.liftinghub.R
import com.liftinghub.ui.components.ProfileCardDialog
import com.liftinghub.ui.theme.LiftingHubTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Pins the profile card's exit: a dismiss request only starts it, and the card leaves composition
 * once the fade and the shrink have both settled. The clock is held by the test, so the moments
 * around the exit are inspected rather than raced. The phase and the dismiss wiring are the
 * shell's own, so the "a second request cannot dismiss twice" rule is covered too.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ProfileCardDismissTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val phase = mutableStateOf(ProfileCardPhase.Closed)
    private var dismissed = 0

    /** The shell's dismiss wiring: every request goes through the enum's own transition. */
    private val requestDismiss: () -> Unit = { phase.value = phase.value.dismissRequested() }

    private fun label(id: Int): String = compose.activity.getString(id)

    /**
     * Steps the held clock one frame at a time and lets each frame's work finish: nothing moves
     * on its own while [androidx.compose.ui.test.MainTestClock.autoAdvance] is off.
     */
    private fun advanceFrames(frames: Int) {
        repeat(frames) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
    }

    private fun show() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                if (phase.value != ProfileCardPhase.Closed) {
                    ProfileCardDialog(
                        closing = phase.value == ProfileCardPhase.Closing,
                        onDismissRequest = requestDismiss,
                        onDismissed = {
                            dismissed += 1
                            phase.value = ProfileCardPhase.Closed
                        },
                    )
                }
            }
        }
    }

    /** Opens the card the way the shell's account action does, then lets the entrance settle. */
    private fun open() {
        phase.value = ProfileCardPhase.Open
        advanceFrames(SettleFrames)
    }

    private fun assertCardIsShown() {
        compose.onNodeWithText(label(R.string.profile_sign_in), useUnmergedTree = true)
            .assertIsDisplayed()
    }

    private fun assertCardIsGone() {
        compose.onNodeWithText(label(R.string.profile_sign_in), useUnmergedTree = true)
            .assertDoesNotExist()
    }

    @Test
    fun `the card stays on screen until its exit ends`() {
        show()
        open()
        assertCardIsShown()

        phase.value = ProfileCardPhase.Closing
        advanceFrames(ExitSliceFrames)
        assertEquals("the exit has not finished yet", 0, dismissed)
        assertCardIsShown()

        advanceFrames(SettleFrames)
        assertEquals("the finished exit dismisses once", 1, dismissed)
        assertCardIsGone()

        advanceFrames(SettleFrames)
        assertEquals("a dismissed card never dismisses again", 1, dismissed)
    }

    @Test
    fun `a second dismiss request during the exit is ignored`() {
        show()
        open()

        phase.value = ProfileCardPhase.Closing
        advanceFrames(ExitSliceFrames)
        assertEquals(0, dismissed)

        requestDismiss()
        assertEquals("the card is still in its exit", ProfileCardPhase.Closing, phase.value)
        assertEquals("a second request leaves the count alone", 0, dismissed)
        advanceFrames(ExitSliceFrames)
        assertEquals("the exit is still the only dismissal", 0, dismissed)

        advanceFrames(SettleFrames)
        assertEquals("the exit still finishes once", 1, dismissed)
        assertCardIsGone()
    }

    @Test
    fun `reopening mid-exit cancels the dismissal`() {
        show()
        open()

        phase.value = ProfileCardPhase.Closing
        advanceFrames(ExitSliceFrames)
        assertEquals(0, dismissed)

        phase.value = ProfileCardPhase.Open
        advanceFrames(SettleFrames)
        assertEquals("a reopened card never dismisses", 0, dismissed)
        assertCardIsShown()
    }
}

/** Long enough for either half of the card's motion to settle, at sixteen milliseconds a frame. */
private const val SettleFrames = 40

/** A slice of the exit: composed and moving, well before either animatable settles. */
private const val ExitSliceFrames = 4
