package `in`.wizhy.calendar.domain.repository

import `in`.wizhy.calendar.domain.model.CalendarEvent
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface EventRepository {
    fun observeEventsInRange(
        startInstant: Instant,
        endInstant: Instant,
        startDate: LocalDate,
        endDate: LocalDate,
    ): Flow<List<CalendarEvent>>

    suspend fun getEventById(id: Long): CalendarEvent?
    suspend fun createEvent(event: CalendarEvent): Long
    suspend fun updateEvent(event: CalendarEvent)
    suspend fun deleteEvent(id: Long)
}
