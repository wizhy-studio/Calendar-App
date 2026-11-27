package `in`.wizhy.calendar.domain.validation

import `in`.wizhy.calendar.domain.model.EventTiming
import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EventValidatorTest {

    @Test
    fun `blank title fails validation`() {
        val result = EventValidator.validate(
            title = "   ",
            timing = EventTiming.AllDay(LocalDate.of(2026, 11, 28), LocalDate.of(2026, 11, 28)),
            calendarId = 1L,
        )
        assertFalse(result.isValid)
        assertNotNull(result.titleError)
    }

    @Test
    fun `all-day end date before start date fails validation`() {
        val result = EventValidator.validate(
            title = "Trip",
            timing = EventTiming.AllDay(LocalDate.of(2026, 11, 28), LocalDate.of(2026, 11, 27)),
            calendarId = 1L,
        )
        assertFalse(result.isValid)
        assertNotNull(result.timingError)
    }

    @Test
    fun `timed end time equal to or before start time fails validation`() {
        val start = Instant.parse("2026-11-28T10:00:00Z")
        val result = EventValidator.validate(
            title = "Meeting",
            timing = EventTiming.Timed(start = start, end = start),
            calendarId = 1L,
        )
        assertFalse(result.isValid)
        assertNotNull(result.timingError)
    }

    @Test
    fun `valid timed event passes validation`() {
        val start = Instant.parse("2026-11-28T10:00:00Z")
        val end = Instant.parse("2026-11-28T11:00:00Z")
        val result = EventValidator.validate(
            title = "Team Sync",
            timing = EventTiming.Timed(start = start, end = end),
            calendarId = 1L,
        )
        assertTrue(result.isValid)
        assertNull(result.titleError)
        assertNull(result.timingError)
        assertNull(result.calendarError)
    }
}
