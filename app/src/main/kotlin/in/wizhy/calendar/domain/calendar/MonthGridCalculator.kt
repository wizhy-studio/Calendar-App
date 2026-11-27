package `in`.wizhy.calendar.domain.calendar

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

/**
 * Represents a single day cell inside a 6x7 month calendar grid.
 */
data class MonthDayCell(
    val date: LocalDate,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
)

/**
 * Pure Kotlin date-grid calculator for month calendars.
 * Handles leap years, varying month lengths, year boundaries, and configurable week-start days.
 */
object MonthGridCalculator {

    private const val DAYS_IN_WEEK = 7
    private const val GRID_CELL_COUNT = 42 // Always 6 weeks for stable grid height

    /**
     * Returns the 7 [DayOfWeek] columns ordered starting from [firstDayOfWeek].
     */
    fun weekdayHeaders(firstDayOfWeek: DayOfWeek): List<DayOfWeek> {
        return List(DAYS_IN_WEEK) { offset ->
            firstDayOfWeek.plus(offset.toLong())
        }
    }

    /**
     * Builds a 42-cell (6-week) month grid for [yearMonth] starting each row on [firstDayOfWeek].
     */
    fun buildMonthGrid(
        yearMonth: YearMonth,
        firstDayOfWeek: DayOfWeek,
        today: LocalDate = LocalDate.now(),
    ): List<MonthDayCell> {
        val firstOfMonth = yearMonth.atDay(1)
        val leadingDays = ((firstOfMonth.dayOfWeek.value - firstDayOfWeek.value) + DAYS_IN_WEEK) % DAYS_IN_WEEK
        val gridStart = firstOfMonth.minusDays(leadingDays.toLong())

        return List(GRID_CELL_COUNT) { index ->
            val date = gridStart.plusDays(index.toLong())
            MonthDayCell(
                date = date,
                isCurrentMonth = date.year == yearMonth.year && date.month == yearMonth.month,
                isToday = date == today,
            )
        }
    }
}
