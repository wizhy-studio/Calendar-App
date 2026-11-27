package `in`.wizhy.calendar.domain.repository

import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.recurrence.RecurrenceEditScope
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

    fun observeExceptionsByRecurrenceId(): Flow<Map<Long, Set<LocalDate>>>

    suspend fun getEventById(id: Long): CalendarEvent?
    suspend fun getAllEvents(): List<CalendarEvent>
    suspend fun searchEvents(query: String): List<CalendarEvent>
    suspend fun countEventsForCalendar(calendarId: Long): Int
    suspend fun createEvent(event: CalendarEvent): Long
    suspend fun updateEvent(event: CalendarEvent)
    suspend fun deleteEvent(id: Long)

    suspend fun deleteRecurringOccurrence(
        rootEventId: Long,
        occurrenceDate: LocalDate,
        scope: RecurrenceEditScope,
    )

    suspend fun updateRecurringOccurrence(
        rootEventId: Long,
        occurrenceDate: LocalDate,
        updatedEvent: CalendarEvent,
        scope: RecurrenceEditScope,
    ): Long
}
