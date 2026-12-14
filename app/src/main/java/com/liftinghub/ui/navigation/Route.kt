package com.liftinghub.ui.navigation

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver

/** DESIGN §9: the screens pushed over the tabs. The stack holds them in the order opened. */
internal enum class Route { Settings, Appearance, Info, Updates, UpdateDetails }

/**
 * The route stack survives rotation and process death. A name this build no longer knows is
 * dropped on restore, so an older saved stack restores what it can instead of throwing.
 */
internal val RouteStackSaver: Saver<MutableList<Route>, Any> =
    listSaver<MutableList<Route>, String>(
        save = { stack -> stack.map { it.name } },
        restore = { names ->
            mutableStateListOf<Route>().apply {
                names.forEach { name ->
                    Route.entries.firstOrNull { it.name == name }?.let { add(it) }
                }
            }
        },
    )
