package `in`.wizhy.calendar.domain.recurrence

import java.time.LocalDate
import java.time.YearMonth

/**
 * Pure Kotlin recurrence expansion engine.
 *
 * Nonexistent calendar dates (e.g. 31st in a 30-day month, or Feb 29 in a non-leap year)
 * are explicitly skipped per docs/RECURRENCE_AND_REMINDERS.md.
 */
object RecurrenceExpander {

    private const val MAX_ITERATIONS = 10_000

    /**
     * Expands occurrence start dates of [rule] beginning at [startDate] that fall within
     * [[windowStart], [windowEnd]] (inclusive), excluding any dates in [exceptions].
     */
    fun expandDates(
        rule: RecurrenceRule,
        startDate: LocalDate,
        windowStart: LocalDate,
        windowEnd: LocalDate,
        exceptions: Set<LocalDate> = emptySet(),
    ): List<LocalDate> {
        if (windowEnd.isBefore(startDate) || windowEnd.isBefore(windowStart)) {
            return emptyList()
        }
        val interval = rule.interval.coerceAtLeast(1)
        val maxCount = if (rule.endType == RecurrenceEndType.COUNT) (rule.count ?: 0) else Int.MAX_VALUE
        if (maxCount <= 0) return emptyList()

        val until = if (rule.endType == RecurrenceEndType.UNTIL_DATE) rule.untilDate else null
        val effectiveEnd = if (until != null && until.isBefore(windowEnd)) until else windowEnd
        if (effectiveEnd.isBefore(startDate)) return emptyList()

        return when (rule.frequency) {
            RecurrenceFrequency.DAILY -> expandDaily(startDate, interval, windowStart, effectiveEnd, maxCount, exceptions)
            RecurrenceFrequency.WEEKLY -> expandWeekly(rule, startDate, interval, windowStart, effectiveEnd, maxCount, exceptions)
            RecurrenceFrequency.MONTHLY -> expandMonthly(startDate, interval, windowStart, effectiveEnd, maxCount, exceptions)
            RecurrenceFrequency.YEARLY -> expandYearly(startDate, interval, windowStart, effectiveEnd, maxCount, exceptions)
        }
    }

    private fun expandDaily(
        startDate: LocalDate,
        interval: Int,
        windowStart: LocalDate,
        effectiveEnd: LocalDate,
        maxCount: Int,
        exceptions: Set<LocalDate>,
    ): List<LocalDate> {
        val result = mutableListOf<LocalDate>()
        var current = startDate
        var generated = 0
        var iterations = 0

        while (!current.isAfter(effectiveEnd) && generated < maxCount && iterations < MAX_ITERATIONS) {
            generated++
            if (!current.isBefore(windowStart) && current !in exceptions) {
                result.add(current)
            }
            current = current.plusDays(interval.toLong())
            iterations++
        }
        return result
    }

    private fun expandWeekly(
        rule: RecurrenceRule,
        startDate: LocalDate,
        interval: Int,
        windowStart: LocalDate,
        effectiveEnd: LocalDate,
        maxCount: Int,
        exceptions: Set<LocalDate>,
    ): List<LocalDate> {
        val targetDays = if (rule.byDays.isEmpty()) setOf(startDate.dayOfWeek) else rule.byDays
        val result = mutableListOf<LocalDate>()
        var weekStart = startDate.minusDays((startDate.dayOfWeek.value - 1).toLong())
        var generated = 0
        var iterations = 0

        while (!weekStart.isAfter(effectiveEnd) && generated < maxCount && iterations < MAX_ITERATIONS) {
            for (offset in 0L..6L) {
                val candidate = weekStart.plusDays(offset)
                if (candidate.isBefore(startDate)) continue
                if (candidate.isAfter(effectiveEnd) || generated >= maxCount) break
                if (candidate.dayOfWeek in targetDays) {
                    generated++
                    if (!candidate.isBefore(windowStart) && candidate !in exceptions) {
                        result.add(candidate)
                    }
                }
            }
            weekStart = weekStart.plusWeeks(interval.toLong())
            iterations++
        }
        return result
    }

    private fun expandMonthly(
        startDate: LocalDate,
        interval: Int,
        windowStart: LocalDate,
        effectiveEnd: LocalDate,
        maxCount: Int,
        exceptions: Set<LocalDate>,
    ): List<LocalDate> {
        val targetDay = startDate.dayOfMonth
        val result = mutableListOf<LocalDate>()
        var ym = YearMonth.from(startDate)
        var generated = 0
        var iterations = 0

        while (!ym.atDay(1).isAfter(effectiveEnd) && generated < maxCount && iterations < MAX_ITERATIONS) {
            if (targetDay <= ym.lengthOfMonth()) {
                val candidate = ym.atDay(targetDay)
                if (!candidate.isBefore(startDate) && !candidate.isAfter(effectiveEnd)) {
                    generated++
                    if (!candidate.isBefore(windowStart) && candidate !in exceptions) {
                        result.add(candidate)
                    }
                }
            }
            ym = ym.plusMonths(interval.toLong())
            iterations++
        }
        return result
    }

    private fun expandYearly(
        startDate: LocalDate,
        interval: Int,
        windowStart: LocalDate,
        effectiveEnd: LocalDate,
        maxCount: Int,
        exceptions: Set<LocalDate>,
    ): List<LocalDate> {
        val targetMonth = startDate.month
        val targetDay = startDate.dayOfMonth
        val result = mutableListOf<LocalDate>()
        var year = startDate.year
        var generated = 0
        var iterations = 0

        while (year <= effectiveEnd.year && generated < maxCount && iterations < MAX_ITERATIONS) {
            val ym = YearMonth.of(year, targetMonth)
            if (targetDay <= ym.lengthOfMonth()) {
                val candidate = ym.atDay(targetDay)
                if (!candidate.isBefore(startDate) && !candidate.isAfter(effectiveEnd)) {
                    generated++
                    if (!candidate.isBefore(windowStart) && candidate !in exceptions) {
                        result.add(candidate)
                    }
                }
            }
            year += interval
            iterations++
        }
        return result
    }
}
