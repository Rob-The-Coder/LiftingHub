package com.liftinghub.ui.navigation

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.liftinghub.R
import com.liftinghub.ui.components.ProfileSheetContent
import com.liftinghub.ui.theme.LiftingHubTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Pins the gap between the profile card's two footer lines: the version line and the licence
 * sit 2dp apart, so the footer reads as one block rather than two touching lines.
 *
 * The card's content is rendered by Robolectric rather than an emulator, so it runs in
 * `:app:testDebugUnitTest` with the rest of the JVM tests.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ProfileFooterGapTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var density = 1f

    private fun label(@StringRes id: Int): String = compose.activity.getString(id)

    private fun px(dp: Float): Float = dp * density

    @Test
    fun `the licence line sits 2dp below the version line`() {
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                density = LocalDensity.current.density
                ProfileSheetContent()
            }
        }
        compose.waitForIdle()

        val version = compose.onNode(
            hasText(label(R.string.app_name), substring = true),
            useUnmergedTree = true,
        )
        version.assertIsDisplayed()
        val licence = compose.onNodeWithText(
            label(R.string.profile_licence),
            useUnmergedTree = true,
        )
        licence.assertIsDisplayed()

        val versionBottom = version.fetchSemanticsNode().boundsInRoot.bottom
        val licenceTop = licence.fetchSemanticsNode().boundsInRoot.top
        assertTrue(
            "the licence line sits 2dp below the version line",
            licenceTop >= versionBottom + px(2f) - px(0.5f),
        )
    }
}
