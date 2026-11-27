package `in`.wizhy.calendar.reminder

import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.model.EventTiming
import `in`.wizhy.calendar.domain.recurrence.RecurrenceEndType
import `in`.wizhy.calendar.domain.recurrence.RecurrenceFrequency
import `in`.wizhy.calendar.domain.recurrence.RecurrenceRule
import `in`.wizhy.calendar.viewmodel.AppShellViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class RecurrenceDstAndReminderTest {

    @Test
    fun `timed recurring event preserves 10 AM local wall time across DST spring-forward`() {
        val nyZone = ZoneId.of("America/New_York")
        // 2026-03-08 is US DST spring-forward day (2:00 AM -> 3:00 AM)
        val start = LocalDateTime.of(2026, 3, 7, 10, 0).atZone(nyZone).toInstant()
        val end = LocalDateTime.of(2026, 3, 7, 11, 0).atZone(nyZone).toInstant()

        val rootEvent = CalendarEvent(
            id = 1L,
            calendarId = 1L,
            title = "Daily Standup",
            timing = EventTiming.Timed(start, end),
            recurrenceId = 1L,
            recurrenceRule = RecurrenceRule(
                id = 1L,
                frequency = RecurrenceFrequency.DAILY,
                interval = 1,
                endType = RecurrenceEndType.COUNT,
                count = 3,
            ),
        )

        val expanded = AppShellViewModel.expandRecurringEvents(
            events = listOf(rootEvent),
            exceptionsByRecurrenceId = emptyMap(),
            windowStart = LocalDate.of(2026, 3, 7),
            windowEnd = LocalDate.of(2026, 3, 9),
            zone = nyZone,
        )

        assertEquals(3, expanded.size)
        expanded.forEach { occ ->
            val timed = occ.timing as EventTiming.Timed
            val localStart = LocalDateTime.ofInstant(timed.start, nyZone).toLocalTime()
            assertEquals(LocalTime.of(10, 0), localStart)
        }
    }

    @Test
    fun `computeNextOccurrences caps recurring reminders at 10 within 90 days`() {
        val utc = ZoneId.of("UTC")
        val now = Instant.parse("2026-11-01T00:00:00Z")
        val event = CalendarEvent(
            id = 2L,
            calendarId = 1L,
            title = "Daily Habit",
            timing = EventTiming.AllDay(
                startDate = LocalDate.of(2026, 11, 1),
                endDate = LocalDate.of(2026, 11, 1),
            ),
            recurrenceRule = RecurrenceRule(
                frequency = RecurrenceFrequency.DAILY,
                interval = 1,
                endType = RecurrenceEndType.FOREVER,
            ),
            reminders = listOf(15),
        )

        val occurrences = ReminderScheduler.computeNextOccurrences(event, now, utc)
        assertEquals(10, occurrences.size)
        // All-day reminders default to 09:00 local time
        val firstLocalTime = LocalDateTime.ofInstant(occurrences.first(), utc).toLocalTime()
        assertEquals(LocalTime.of(9, 0), firstLocalTime)
    }

    @Test
    fun `buildRequestCode produces distinct codes across occurrences and offsets`() {
        val c1 = ReminderScheduler.buildRequestCode(eventId = 42L, occIndex = 0, minutesBefore = 15)
        val c2 = ReminderScheduler.buildRequestCode(eventId = 42L, occIndex = 1, minutesBefore = 15)
        val c3 = ReminderScheduler.buildRequestCode(eventId = 42L, occIndex = 0, minutesBefore = 30)

        assertNotEquals(c1, c2)
        assertNotEquals(c1, c3)
        assertNotEquals(c2, c3)
    }
}
