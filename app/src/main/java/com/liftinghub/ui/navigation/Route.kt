package com.liftinghub.ui.navigation

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver

/** DESIGN §9: the screens pushed over the tabs. The stack holds them in the order opened. */
internal sealed interface Route {
    data object Settings : Route
    data object Appearance : Route
    data object Info : Route
    data object Updates : Route
    data object UpdateDetails : Route
    data class ExerciseCategory(val category: String) : Route
}

/**
 * The route stack survives rotation and process death. The five named routes save as exactly the
 * names they always had, so an older saved stack restores as before; a category route saves as a
 * self-describing tagged string carrying its name. Anything else — a name this build no longer
 * knows, or a category entry whose name is blank — is dropped on restore instead of throwing.
 */
internal val RouteStackSaver: Saver<MutableList<Route>, Any> =
    listSaver<MutableList<Route>, String>(
        save = { stack -> stack.map { it.savedName() } },
        restore = { names ->
            mutableStateListOf<Route>().apply {
                names.forEach { name ->
                    routeFromSaved(name)?.let { add(it) }
                }
            }
        },
    )

/** The prefix that keeps a saved category route distinct from a named route. */
private const val ExerciseCategoryPrefix = "ExerciseCategory:"

/** The saved form of a route: a named route's own name, or a category's tagged string. */
private fun Route.savedName(): String = when (this) {
    Route.Settings -> "Settings"
    Route.Appearance -> "Appearance"
    Route.Info -> "Info"
    Route.Updates -> "Updates"
    Route.UpdateDetails -> "UpdateDetails"
    is Route.ExerciseCategory -> "$ExerciseCategoryPrefix$category"
}

/** The route a saved entry names, or null when the entry is unknown or malformed. */
private fun routeFromSaved(name: String): Route? = when {
    name == "Settings" -> Route.Settings
    name == "Appearance" -> Route.Appearance
    name == "Info" -> Route.Info
    name == "Updates" -> Route.Updates
    name == "UpdateDetails" -> Route.UpdateDetails
    name.startsWith(ExerciseCategoryPrefix) -> {
        val category = name.removePrefix(ExerciseCategoryPrefix)
        if (category.isBlank()) null else Route.ExerciseCategory(category)
    }
    else -> null
}
