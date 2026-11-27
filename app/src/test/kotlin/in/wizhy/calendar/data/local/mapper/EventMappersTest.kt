package `in`.wizhy.calendar.data.local.mapper

import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.model.EventTiming
import `in`.wizhy.calendar.ui.theme.EventColor
import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EventMappersTest {

    @Test
    fun `all-day event maps to ISO LocalDate strings with null millis`() {
        val domain = CalendarEvent(
            id = 10L,
            calendarId = 1L,
            title = "Holiday",
            description = "Family day",
            location = "Home",
            timing = EventTiming.AllDay(
                startDate = LocalDate.of(2026, 12, 25),
                endDate = LocalDate.of(2026, 12, 26),
            ),
            colorOverride = EventColor.ROSE,
        )

        val entity = domain.toEntity(nowMillis = 1000L)
        assertTrue(entity.isAllDay)
        assertEquals("2026-12-25", entity.startDate)
        assertEquals("2026-12-26", entity.endDate)
        assertNull(entity.startMillis)
        assertNull(entity.endMillis)

        val roundTrip = entity.toDomain()
        assertEquals(domain.timing, roundTrip.timing)
        assertEquals(domain.colorOverride, roundTrip.colorOverride)
        assertEquals("Holiday", roundTrip.title)
    }

    @Test
    fun `timed event maps to UTC epoch millis with null date strings`() {
        val start = Instant.parse("2026-11-28T09:00:00Z")
        val end = Instant.parse("2026-11-28T10:30:00Z")
        val domain = CalendarEvent(
            id = 5L,
            calendarId = 1L,
            title = "Design Review",
            timing = EventTiming.Timed(start = start, end = end),
        )

        val entity = domain.toEntity(nowMillis = 2000L)
        assertFalse(entity.isAllDay)
        assertEquals(start.toEpochMilli(), entity.startMillis)
        assertEquals(end.toEpochMilli(), entity.endMillis)
        assertNull(entity.startDate)
        assertNull(entity.endDate)

        val roundTrip = entity.toDomain()
        assertEquals(domain.timing, roundTrip.timing)
    }
}
