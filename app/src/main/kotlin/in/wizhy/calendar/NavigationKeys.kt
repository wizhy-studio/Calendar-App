package `in`.wizhy.calendar

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object MainShell : NavKey

@Serializable
data object SearchRoute : NavKey

@Serializable
data object EventCreateRoute : NavKey

@Serializable
data class EventDetailRoute(val eventId: Long) : NavKey

@Serializable
data object DeviceCalendarRoute : NavKey

@Serializable
data object ImportExportRoute : NavKey
