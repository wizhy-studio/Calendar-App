package `in`.wizhy.calendar.ics

import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.model.EventTiming
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IcsCodecTest {

    @Test
    fun `export and parse round-trip preserves timed and all-day events`() {
        val allDay = CalendarEvent(
            id = 1L,
            calendarId = 1L,
            title = "Holiday, Special",
            description = "Line 1\nLine 2",
            location = "Home; Office",
            timing = EventTiming.AllDay(
                startDate = LocalDate.of(2026, 12, 25),
                endDate = LocalDate.of(2026, 12, 26),
            ),
        )
        val timed = CalendarEvent(
            id = 2L,
            calendarId = 1L,
            title = "Team Sync",
            timing = EventTiming.Timed(
                start = Instant.parse("2026-11-28T09:00:00Z"),
                end = Instant.parse("2026-11-28T10:00:00Z"),
            ),
        )

        val ics = IcsCodec.export(listOf(allDay, timed))
        assertTrue(ics.contains("BEGIN:VCALENDAR"))
        assertTrue(ics.contains("END:VCALENDAR"))

        val parsed = IcsCodec.parse(ics, targetCalendarId = 1L, zone = ZoneOffset.UTC)
        assertEquals(0, parsed.skippedCount)
        assertEquals(2, parsed.events.size)

        assertEquals("Holiday, Special", parsed.events[0].title)
        assertEquals("Line 1\nLine 2", parsed.events[0].description)
        assertEquals("Home; Office", parsed.events[0].location)
        assertEquals(allDay.timing, parsed.events[0].timing)

        assertEquals("Team Sync", parsed.events[1].title)
        assertEquals(timed.timing, parsed.events[1].timing)
    }

    @Test
    fun `parse skips malformed VEVENTs without crashing`() {
        val malformed = """
            BEGIN:VCALENDAR
            VERSION:2.0
            BEGIN:VEVENT
            SUMMARY:Missing Date
            END:VEVENT
            BEGIN:VEVENT
            SUMMARY:Valid Event
            DTSTART;VALUE=DATE:20261128
            END:VEVENT
            END:VCALENDAR
        """.trimIndent()

        val result = IcsCodec.parse(malformed, targetCalendarId = 1L)
        assertEquals(1, result.skippedCount)
        assertEquals(1, result.events.size)
        assertEquals("Valid Event", result.events[0].title)
    }
}
