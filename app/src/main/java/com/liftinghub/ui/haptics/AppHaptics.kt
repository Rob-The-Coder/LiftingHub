package com.liftinghub.ui.haptics

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView

/**
 * The app's haptic vocabulary: four events that say what a touch meant, played through one
 * provider.
 *
 * No component performs a haptic except through [LocalAppHaptics] and one of these events. A new
 * haptic site adds an event here rather than calling the platform, so the feel of the app keeps one
 * definition.
 *
 * `DESIGN.md` does not describe the vocabulary yet; its section is still to be written by hand,
 * because `DESIGN.md` is a protected path the factory may not touch.
 */
enum class AppHaptic {
    /** A light selection: a tab took the tap, a row was chosen. The lightest answer. */
    Tap,

    /** A choice was committed, such as a value the user settled on. */
    Confirm,

    /** A set or an action finished. */
    Complete,

    /** An action was refused or was invalid. */
    Reject,
}

/** The one way a component asks for a haptic. */
interface AppHaptics {
    fun perform(event: AppHaptic)
}

/**
 * The injectable seam: a player replaces the platform one wholesale and receives the [AppHaptic],
 * never an int constant, so a test records events instead of vibrating.
 */
typealias HapticPlayer = (AppHaptic) -> Unit

/** Performs nothing: a bar-only preview or an isolated test renders without a provider. */
private object NoopAppHaptics : AppHaptics {
    override fun perform(event: AppHaptic) = Unit
}

/**
 * The provider of [AppHaptics]. Its default is the documented no-op above, so a component that
 * asks for a haptic outside the provider stays silent rather than failing.
 */
val LocalAppHaptics: ProvidableCompositionLocal<AppHaptics> = staticCompositionLocalOf {
    NoopAppHaptics
}

/**
 * Installs [LocalAppHaptics] for [content], normally once at the shell root.
 *
 * [enabled] gates every event: while it returns false nothing is played, which is plumbing a caller
 * may switch; it is not a user-facing setting. [player] replaces the platform player entirely. The
 * platform player lives on the view, so it is resolved here inside composition and only when no
 * player was injected; the instance is remembered on the gate, the player and the view, so
 * recomposition does not churn the local.
 */
@Composable
fun AppHapticsProvider(
    enabled: () -> Boolean = { true },
    player: HapticPlayer? = null,
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    val haptics = remember(enabled, player, view) {
        val play: HapticPlayer = player ?: { event ->
            view.performHapticFeedback(hapticConstant(event, Build.VERSION.SDK_INT))
        }
        object : AppHaptics {
            override fun perform(event: AppHaptic) {
                if (enabled()) play(event)
            }
        }
    }

    CompositionLocalProvider(LocalAppHaptics provides haptics) {
        content()
    }
}

/**
 * The platform constant for [event] at [sdkInt]. The three API 30 answers fall back to
 * [HapticFeedbackConstants.VIRTUAL_KEY] on older releases.
 *
 * The level is a parameter and nothing here reads a global, so a JVM test pins both API levels. The
 * platform player passes [Build.VERSION.SDK_INT].
 */
internal fun hapticConstant(event: AppHaptic, sdkInt: Int): Int = when (event) {
    AppHaptic.Tap -> HapticFeedbackConstants.VIRTUAL_KEY
    AppHaptic.Confirm -> onAtLeastR(sdkInt, HapticFeedbackConstants.CONFIRM)
    AppHaptic.Complete -> onAtLeastR(sdkInt, HapticFeedbackConstants.GESTURE_THRESHOLD_ACTIVATE)
    AppHaptic.Reject -> onAtLeastR(sdkInt, HapticFeedbackConstants.REJECT)
}

/** [constant] from API 30 up, [HapticFeedbackConstants.VIRTUAL_KEY] below it. */
private fun onAtLeastR(sdkInt: Int, constant: Int): Int =
    if (sdkInt >= Build.VERSION_CODES.R) constant else HapticFeedbackConstants.VIRTUAL_KEY
