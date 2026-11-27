package `in`.wizhy.calendar.domain.calendar

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MonthGridCalculatorTest {

    @Test
    fun `grid always contains 42 cells across 6 weeks`() {
        val grid = MonthGridCalculator.buildMonthGrid(
            yearMonth = YearMonth.of(2026, 11),
            firstDayOfWeek = DayOfWeek.MONDAY,
            today = LocalDate.of(2026, 11, 28),
        )
        assertEquals(42, grid.size)
    }

    @Test
    fun `leap year February 2024 has 29 current month days`() {
        val grid = MonthGridCalculator.buildMonthGrid(
            yearMonth = YearMonth.of(2024, 2),
            firstDayOfWeek = DayOfWeek.MONDAY,
            today = LocalDate.of(2024, 2, 29),
        )
        val currentMonthDays = grid.filter { it.isCurrentMonth }
        assertEquals(29, currentMonthDays.size)
        assertEquals(LocalDate.of(2024, 2, 29), currentMonthDays.last().date)
        assertTrue(currentMonthDays.last().isToday)
    }

    @Test
    fun `non-leap year February 2025 has 28 current month days`() {
        val grid = MonthGridCalculator.buildMonthGrid(
            yearMonth = YearMonth.of(2025, 2),
            firstDayOfWeek = DayOfWeek.MONDAY,
            today = LocalDate.of(2025, 2, 1),
        )
        val currentMonthDays = grid.filter { it.isCurrentMonth }
        assertEquals(28, currentMonthDays.size)
        assertEquals(LocalDate.of(2025, 2, 28), currentMonthDays.last().date)
    }

    @Test
    fun `century leap year rules 2000 vs 1900 handled accurately`() {
        val feb2000 = MonthGridCalculator.buildMonthGrid(
            yearMonth = YearMonth.of(2000, 2),
            firstDayOfWeek = DayOfWeek.SUNDAY,
        ).count { it.isCurrentMonth }
        val feb1900 = MonthGridCalculator.buildMonthGrid(
            yearMonth = YearMonth.of(1900, 2),
            firstDayOfWeek = DayOfWeek.SUNDAY,
        ).count { it.isCurrentMonth }

        assertEquals(29, feb2000)
        assertEquals(28, feb1900)
    }

    @Test
    fun `30-day and 31-day months have exact day counts`() {
        val april = MonthGridCalculator.buildMonthGrid(
            yearMonth = YearMonth.of(2026, 4),
            firstDayOfWeek = DayOfWeek.MONDAY,
        ).count { it.isCurrentMonth }
        val january = MonthGridCalculator.buildMonthGrid(
            yearMonth = YearMonth.of(2026, 1),
            firstDayOfWeek = DayOfWeek.MONDAY,
        ).count { it.isCurrentMonth }

        assertEquals(30, april)
        assertEquals(31, january)
    }

    @Test
    fun `leading and trailing days cross year boundary correctly`() {
        // Jan 2026 starts on Thursday; with Monday start, leading days are Dec 29, 30, 31 (2025)
        val janGrid = MonthGridCalculator.buildMonthGrid(
            yearMonth = YearMonth.of(2026, 1),
            firstDayOfWeek = DayOfWeek.MONDAY,
        )
        assertEquals(LocalDate.of(2025, 12, 29), janGrid[0].date)
        assertFalse(janGrid[0].isCurrentMonth)
        assertEquals(LocalDate.of(2026, 1, 1), janGrid[3].date)
        assertTrue(janGrid[3].isCurrentMonth)
    }

    @Test
    fun `week-start preference shifts weekday headers and leading days`() {
        val sundayHeaders = MonthGridCalculator.weekdayHeaders(DayOfWeek.SUNDAY)
        assertEquals(DayOfWeek.SUNDAY, sundayHeaders.first())
        assertEquals(DayOfWeek.SATURDAY, sundayHeaders.last())

        val saturdayHeaders = MonthGridCalculator.weekdayHeaders(DayOfWeek.SATURDAY)
        assertEquals(DayOfWeek.SATURDAY, saturdayHeaders.first())
        assertEquals(DayOfWeek.FRIDAY, saturdayHeaders.last())

        // Nov 1, 2026 is a Sunday -> 0 leading days when week starts on Sunday
        val novSundayStart = MonthGridCalculator.buildMonthGrid(
            yearMonth = YearMonth.of(2026, 11),
            firstDayOfWeek = DayOfWeek.SUNDAY,
        )
        assertEquals(LocalDate.of(2026, 11, 1), novSundayStart[0].date)
        assertTrue(novSundayStart[0].isCurrentMonth)

        // Nov 1, 2026 is a Sunday -> 6 leading days when week starts on Monday
        val novMondayStart = MonthGridCalculator.buildMonthGrid(
            yearMonth = YearMonth.of(2026, 11),
            firstDayOfWeek = DayOfWeek.MONDAY,
        )
        assertEquals(LocalDate.of(2026, 10, 26), novMondayStart[0].date)
        assertFalse(novMondayStart[0].isCurrentMonth)
        assertEquals(LocalDate.of(2026, 11, 1), novMondayStart[6].date)
        assertTrue(novMondayStart[6].isCurrentMonth)
    }
}
