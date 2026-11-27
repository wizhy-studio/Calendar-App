package `in`.wizhy.calendar

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object MainShell : NavKey

@Serializable
data object SearchRoute : NavKey

@Serializable
data class EventCreateRoute(val initialDateIso: String? = null) : NavKey

@Serializable
data class EventEditRoute(
    val eventId: Long,
    val occurrenceDateIso: String? = null,
) : NavKey

@Serializable
data class EventDetailRoute(
    val eventId: Long,
    val occurrenceDateIso: String? = null,
) : NavKey

@Serializable
data object DeviceCalendarRoute : NavKey

@Serializable
data object ImportExportRoute : NavKey
