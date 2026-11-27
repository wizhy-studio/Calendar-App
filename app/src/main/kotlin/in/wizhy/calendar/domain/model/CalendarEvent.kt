package `in`.wizhy.calendar.domain.model

import `in`.wizhy.calendar.domain.recurrence.RecurrenceRule
import `in`.wizhy.calendar.ui.theme.EventColor
import java.time.Instant
import java.time.LocalDate

sealed class EventTiming {
    data class Timed(
        val start: Instant,
        val end: Instant,
    ) : EventTiming()

    data class AllDay(
        val startDate: LocalDate,
        val endDate: LocalDate,
    ) : EventTiming()
}

enum class EventSource {
    LOCAL,
    EXCEPTION,
    DEVICE,
}

data class CalendarEvent(
    val id: Long = 0L,
    val calendarId: Long,
    val title: String,
    val description: String? = null,
    val location: String? = null,
    val timing: EventTiming,
    val colorOverride: EventColor? = null,
    val recurrenceId: Long? = null,
    val recurrenceRule: RecurrenceRule? = null,
    val reminders: List<Int> = emptyList(),
    val originalInstanceDate: LocalDate? = null,
    val sourceType: EventSource = EventSource.LOCAL,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
)
