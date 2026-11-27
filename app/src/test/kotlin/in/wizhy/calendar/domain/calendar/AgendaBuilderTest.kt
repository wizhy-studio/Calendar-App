package `in`.wizhy.calendar.domain.calendar

import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.model.EventTiming
import `in`.wizhy.calendar.domain.model.WizhyCalendar
import `in`.wizhy.calendar.ui.theme.EventColor
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AgendaBuilderTest {

    private val zone: ZoneId = ZoneId.of("UTC")
    private val calendars = mapOf(
        1L to WizhyCalendar(
            id = 1L,
            name = "Personal",
            color = EventColor.BLUE,
            isVisible = true,
            isDefault = true,
        ),
    )

    @Test
    fun `agenda groups events chronologically by date with all-day events first`() {
        val day1 = LocalDate.of(2026, 11, 28)
        val day2 = LocalDate.of(2026, 11, 29)

        val lateEvent = CalendarEvent(
            id = 1L,
            calendarId = 1L,
            title = "Dinner",
            timing = EventTiming.Timed(
                LocalDateTime.of(2026, 11, 28, 19, 0).atZone(zone).toInstant(),
                LocalDateTime.of(2026, 11, 28, 20, 0).atZone(zone).toInstant(),
            ),
        )
        val allDayEvent = CalendarEvent(
            id = 2L,
            calendarId = 1L,
            title = "Festival",
            timing = EventTiming.AllDay(day1, day1),
        )
        val nextDayEvent = CalendarEvent(
            id = 3L,
            calendarId = 1L,
            title = "Morning Run",
            timing = EventTiming.Timed(
                LocalDateTime.of(2026, 11, 29, 7, 0).atZone(zone).toInstant(),
                LocalDateTime.of(2026, 11, 29, 8, 0).atZone(zone).toInstant(),
            ),
        )

        val groups = AgendaBuilder.buildAgenda(
            events = listOf(lateEvent, nextDayEvent, allDayEvent),
            calendarsById = calendars,
            fromDate = day1,
            toDate = day1.plusDays(7),
            zone = zone,
        )

        assertEquals(2, groups.size)
        assertEquals(day1, groups[0].date)
        assertEquals(listOf("Festival", "Dinner"), groups[0].events.map { it.title })
        assertTrue(groups[0].events[0].isAllDay)

        assertEquals(day2, groups[1].date)
        assertEquals(listOf("Morning Run"), groups[1].events.map { it.title })
    }
}
