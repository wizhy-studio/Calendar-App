package `in`.wizhy.calendar.domain.recurrence

import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class RecurrenceExpanderTest {

    @Test
    fun `daily recurrence with custom interval expands accurately`() {
        val rule = RecurrenceRule(
            frequency = RecurrenceFrequency.DAILY,
            interval = 3,
            endType = RecurrenceEndType.COUNT,
            count = 4,
        )
        val dates = RecurrenceExpander.expandDates(
            rule = rule,
            startDate = LocalDate.of(2026, 11, 1),
            windowStart = LocalDate.of(2026, 11, 1),
            windowEnd = LocalDate.of(2026, 11, 30),
        )
        assertEquals(
            listOf(
                LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 11, 4),
                LocalDate.of(2026, 11, 7),
                LocalDate.of(2026, 11, 10),
            ),
            dates,
        )
    }

    @Test
    fun `weekly recurrence across month boundary with selected weekdays`() {
        val rule = RecurrenceRule(
            frequency = RecurrenceFrequency.WEEKLY,
            interval = 1,
            byDays = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY),
            endType = RecurrenceEndType.UNTIL_DATE,
            untilDate = LocalDate.of(2026, 12, 4),
        )
        val dates = RecurrenceExpander.expandDates(
            rule = rule,
            startDate = LocalDate.of(2026, 11, 25), // Wednesday
            windowStart = LocalDate.of(2026, 11, 25),
            windowEnd = LocalDate.of(2026, 12, 10),
        )
        assertEquals(
            listOf(
                LocalDate.of(2026, 11, 25), // Wed
                LocalDate.of(2026, 11, 30), // Mon
                LocalDate.of(2026, 12, 2),  // Wed
            ),
            dates,
        )
    }

    @Test
    fun `monthly recurrence on 31st skips 30-day months and February`() {
        val rule = RecurrenceRule(
            frequency = RecurrenceFrequency.MONTHLY,
            interval = 1,
            endType = RecurrenceEndType.FOREVER,
        )
        val dates = RecurrenceExpander.expandDates(
            rule = rule,
            startDate = LocalDate.of(2026, 1, 31),
            windowStart = LocalDate.of(2026, 1, 1),
            windowEnd = LocalDate.of(2026, 5, 31),
        )
        assertEquals(
            listOf(
                LocalDate.of(2026, 1, 31),
                LocalDate.of(2026, 3, 31),
                LocalDate.of(2026, 5, 31),
            ),
            dates,
        )
    }

    @Test
    fun `monthly recurrence on 29th skips non-leap Feb 2025 and includes leap Feb 2024`() {
        val rule = RecurrenceRule(
            frequency = RecurrenceFrequency.MONTHLY,
            interval = 1,
            endType = RecurrenceEndType.FOREVER,
        )
        val dates = RecurrenceExpander.expandDates(
            rule = rule,
            startDate = LocalDate.of(2024, 1, 29),
            windowStart = LocalDate.of(2024, 2, 1),
            windowEnd = LocalDate.of(2025, 3, 31),
        )
        // Includes 2024-02-29, skips 2025-02-29
        assertEquals(true, LocalDate.of(2024, 2, 29) in dates)
        assertEquals(false, dates.any { it.year == 2025 && it.monthValue == 2 })
    }

    @Test
    fun `yearly recurrence on Feb 29 only emits leap years`() {
        val rule = RecurrenceRule(
            frequency = RecurrenceFrequency.YEARLY,
            interval = 1,
            endType = RecurrenceEndType.FOREVER,
        )
        val dates = RecurrenceExpander.expandDates(
            rule = rule,
            startDate = LocalDate.of(2024, 2, 29),
            windowStart = LocalDate.of(2024, 1, 1),
            windowEnd = LocalDate.of(2029, 12, 31),
        )
        assertEquals(
            listOf(
                LocalDate.of(2024, 2, 29),
                LocalDate.of(2028, 2, 29),
            ),
            dates,
        )
    }

    @Test
    fun `excluded dates are omitted from expanded occurrences`() {
        val rule = RecurrenceRule(
            frequency = RecurrenceFrequency.DAILY,
            interval = 1,
            endType = RecurrenceEndType.COUNT,
            count = 4,
        )
        val dates = RecurrenceExpander.expandDates(
            rule = rule,
            startDate = LocalDate.of(2026, 11, 1),
            windowStart = LocalDate.of(2026, 11, 1),
            windowEnd = LocalDate.of(2026, 11, 10),
            exceptions = setOf(LocalDate.of(2026, 11, 2)),
        )
        assertEquals(
            listOf(
                LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 11, 3),
                LocalDate.of(2026, 11, 4),
            ),
            dates,
        )
    }
}
