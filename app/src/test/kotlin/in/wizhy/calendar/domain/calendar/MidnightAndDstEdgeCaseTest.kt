package `in`.wizhy.calendar.domain.calendar

import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.model.EventTiming
import `in`.wizhy.calendar.domain.model.WizhyCalendar
import `in`.wizhy.calendar.domain.recurrence.RecurrenceEndType
import `in`.wizhy.calendar.domain.recurrence.RecurrenceFrequency
import `in`.wizhy.calendar.domain.recurrence.RecurrenceRule
import `in`.wizhy.calendar.ui.theme.EventColor
import `in`.wizhy.calendar.viewmodel.AppShellViewModel
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class MidnightAndDstEdgeCaseTest {

    private val nyZone = ZoneId.of("America/New_York")
    private val calendars = mapOf(
        1L to WizhyCalendar(1L, "Personal", EventColor.BLUE, true, true),
    )

    @Test
    fun `event spanning midnight appears on both days with clamped timeline minutes`() {
        val dec31 = LocalDate.of(2026, 12, 31)
        val jan1 = LocalDate.of(2027, 1, 1)
        val start = LocalDateTime.of(2026, 12, 31, 22, 30).atZone(nyZone).toInstant()
        val end = LocalDateTime.of(2027, 1, 1, 1, 30).atZone(nyZone).toInstant()

        val event = CalendarEvent(
            id = 100L,
            calendarId = 1L,
            title = "New Year Party",
            timing = EventTiming.Timed(start, end),
        )

        val dec31Layout = TimelineLayoutEngine.buildDayLayout(dec31, listOf(event), calendars, nyZone)
        val jan1Layout = TimelineLayoutEngine.buildDayLayout(jan1, listOf(event), calendars, nyZone)

        assertEquals(1, dec31Layout.timedEvents.size)
        assertEquals(22 * 60 + 30, dec31Layout.timedEvents[0].startMinuteOfDay)
        assertEquals(24 * 60, dec31Layout.timedEvents[0].endMinuteOfDay)

        assertEquals(1, jan1Layout.timedEvents.size)
        assertEquals(0, jan1Layout.timedEvents[0].startMinuteOfDay)
        assertEquals(90, jan1Layout.timedEvents[0].endMinuteOfDay)
    }

    @Test
    fun `timed recurring event preserves 10 AM local wall time across DST fall-back`() {
        // 2026-11-01 is US DST fall-back day (2:00 AM repeated)
        val start = LocalDateTime.of(2026, 10, 31, 10, 0).atZone(nyZone).toInstant()
        val end = LocalDateTime.of(2026, 10, 31, 11, 0).atZone(nyZone).toInstant()

        val rootEvent = CalendarEvent(
            id = 200L,
            calendarId = 1L,
            title = "Morning Check-in",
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
            windowStart = LocalDate.of(2026, 10, 31),
            windowEnd = LocalDate.of(2026, 11, 2),
            zone = nyZone,
        )

        assertEquals(3, expanded.size)
        expanded.forEach { occ ->
            val timed = occ.timing as EventTiming.Timed
            val localStart = LocalDateTime.ofInstant(timed.start, nyZone).toLocalTime()
            assertEquals(LocalTime.of(10, 0), localStart)
        }
    }
}
