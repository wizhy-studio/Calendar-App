package `in`.wizhy.calendar.domain.recurrence

import java.time.DayOfWeek
import java.time.LocalDate

enum class RecurrenceFrequency {
    DAILY,
    WEEKLY,
    MONTHLY,
    YEARLY,
}

enum class RecurrenceEndType {
    FOREVER,
    UNTIL_DATE,
    COUNT,
}

enum class RecurrenceEditScope {
    ONLY_THIS,
    THIS_AND_FOLLOWING,
    ALL_EVENTS,
}

data class RecurrenceRule(
    val id: Long = 0L,
    val frequency: RecurrenceFrequency,
    val interval: Int = 1,
    val byDays: Set<DayOfWeek> = emptySet(),
    val endType: RecurrenceEndType = RecurrenceEndType.FOREVER,
    val untilDate: LocalDate? = null,
    val count: Int? = null,
) {
    fun toDisplaySummary(): String {
        val freqPart = when (frequency) {
            RecurrenceFrequency.DAILY -> if (interval == 1) "Daily" else "Every $interval days"
            RecurrenceFrequency.WEEKLY -> {
                val base = if (interval == 1) "Weekly" else "Every $interval weeks"
                if (byDays.isEmpty()) {
                    base
                } else {
                    val days = byDays.sortedBy { it.value }
                        .joinToString(", ") { it.name.take(3).lowercase().replaceFirstChar(Char::uppercase) }
                    "$base on $days"
                }
            }
            RecurrenceFrequency.MONTHLY -> if (interval == 1) "Monthly" else "Every $interval months"
            RecurrenceFrequency.YEARLY -> if (interval == 1) "Yearly" else "Every $interval years"
        }
        val endPart = when (endType) {
            RecurrenceEndType.FOREVER -> ""
            RecurrenceEndType.UNTIL_DATE -> untilDate?.let { " until $it" }.orEmpty()
            RecurrenceEndType.COUNT -> count?.let { " ($it times)" }.orEmpty()
        }
        return freqPart + endPart
    }
}
