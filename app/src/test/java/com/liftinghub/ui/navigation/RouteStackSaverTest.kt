package com.liftinghub.ui.navigation

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.SaverScope
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Pins the saved form of the route stack: the order is kept, and a name this build no longer
 * knows is dropped instead of throwing. A plain JVM test, because the saver is pure Kotlin.
 */
class RouteStackSaverTest {

    private val scope = object : SaverScope {
        override fun canBeSaved(value: Any): Boolean = true
    }

    private fun save(stack: MutableList<Route>): Any? = with(RouteStackSaver) { scope.save(stack) }

    @Test
    fun `saving keeps the order`() {
        val stack = mutableStateListOf(Route.Settings, Route.Appearance)

        assertEquals(listOf("Settings", "Appearance"), save(stack))
    }

    @Test
    fun `restoring keeps the saved order`() {
        assertEquals(
            listOf(Route.Appearance, Route.Settings),
            RouteStackSaver.restore(listOf("Appearance", "Settings")),
        )
    }

    @Test
    fun `an unknown name is dropped, never thrown`() {
        assertEquals(
            listOf(Route.Settings),
            RouteStackSaver.restore(listOf("Settings", "Nowhere")),
        )
    }

    @Test
    fun `a category route saves as a tagged string and round-trips alone`() {
        val stack = mutableStateListOf<Route>(Route.ExerciseCategory("Snatch"))

        assertEquals(listOf("ExerciseCategory:Snatch"), save(stack))
        assertEquals(
            listOf(Route.ExerciseCategory("Snatch")),
            RouteStackSaver.restore(listOf("ExerciseCategory:Snatch")),
        )
    }

    @Test
    fun `a category route round-trips mixed with named routes, keeping the order`() {
        val stack = mutableStateListOf<Route>(
            Route.Settings,
            Route.ExerciseCategory("Snatch"),
            Route.Info,
            Route.UpdateDetails,
        )

        assertEquals(
            listOf("Settings", "ExerciseCategory:Snatch", "Info", "UpdateDetails"),
            save(stack),
        )
        assertEquals(
            listOf(
                Route.Settings,
                Route.ExerciseCategory("Snatch"),
                Route.Info,
                Route.UpdateDetails,
            ),
            RouteStackSaver.restore(
                listOf("Settings", "ExerciseCategory:Snatch", "Info", "UpdateDetails"),
            ),
        )
    }

    @Test
    fun `a category entry with a blank name is dropped`() {
        assertEquals(
            listOf(Route.Settings),
            RouteStackSaver.restore(
                listOf("ExerciseCategory:", "Settings", "ExerciseCategory:   "),
            ),
        )
    }
}
