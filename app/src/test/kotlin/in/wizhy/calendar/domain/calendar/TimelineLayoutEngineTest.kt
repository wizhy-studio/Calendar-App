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

class TimelineLayoutEngineTest {

    private val zone: ZoneId = ZoneId.of("UTC")
    private val defaultCal = WizhyCalendar(
        id = 1L,
        name = "Personal",
        color = EventColor.BLUE,
        isVisible = true,
        isDefault = true,
    )
    private val calendars = mapOf(1L to defaultCal)

    @Test
    fun `overlapping timed events are placed into distinct non-overlapping columns`() {
        val date = LocalDate.of(2026, 11, 28)
        val e1 = timedEvent(1L, "Standup", date, 9, 0, 10, 0)
        val e2 = timedEvent(2L, "Design Sync", date, 9, 30, 10, 30)
        val e3 = timedEvent(3L, "Lunch", date, 12, 0, 13, 0)

        val layout = TimelineLayoutEngine.buildDayLayout(date, listOf(e1, e2, e3), calendars, zone)

        assertEquals(3, layout.timedEvents.size)
        val standup = layout.timedEvents.first { it.event.id == 1L }
        val design = layout.timedEvents.first { it.event.id == 2L }
        val lunch = layout.timedEvents.first { it.event.id == 3L }

        assertEquals(2, standup.columnCount)
        assertEquals(2, design.columnCount)
        assertTrue(standup.columnIndex != design.columnIndex)

        // Non-overlapping Lunch uses full single column
        assertEquals(1, lunch.columnCount)
        assertEquals(0, lunch.columnIndex)
    }

    @Test
    fun `all-day events are separated from timed events`() {
        val date = LocalDate.of(2026, 11, 28)
        val allDay = CalendarEvent(
            id = 10L,
            calendarId = 1L,
            title = "Holiday",
            timing = EventTiming.AllDay(date, date),
        )
        val timed = timedEvent(11L, "Call", date, 15, 0, 16, 0)

        val layout = TimelineLayoutEngine.buildDayLayout(date, listOf(allDay, timed), calendars, zone)

        assertEquals(1, layout.allDayEvents.size)
        assertEquals("Holiday", layout.allDayEvents[0].title)
        assertEquals(1, layout.timedEvents.size)
        assertEquals(15 * 60, layout.timedEvents[0].startMinuteOfDay)
        assertEquals(16 * 60, layout.timedEvents[0].endMinuteOfDay)
    }

    @Test
    fun `hidden calendar events are excluded from timeline`() {
        val date = LocalDate.of(2026, 11, 28)
        val hiddenCal = defaultCal.copy(isVisible = false)
        val event = timedEvent(1L, "Hidden", date, 10, 0, 11, 0)

        val layout = TimelineLayoutEngine.buildDayLayout(date, listOf(event), mapOf(1L to hiddenCal), zone)
        assertTrue(layout.timedEvents.isEmpty())
        assertTrue(layout.allDayEvents.isEmpty())
    }

    private fun timedEvent(
        id: Long,
        title: String,
        date: LocalDate,
        startHour: Int,
        startMin: Int,
        endHour: Int,
        endMin: Int,
    ): CalendarEvent {
        val start = LocalDateTime.of(date.year, date.month, date.dayOfMonth, startHour, startMin)
            .atZone(zone)
            .toInstant()
        val end = LocalDateTime.of(date.year, date.month, date.dayOfMonth, endHour, endMin)
            .atZone(zone)
            .toInstant()
        return CalendarEvent(
            id = id,
            calendarId = 1L,
            title = title,
            timing = EventTiming.Timed(start, end),
        )
    }
}
