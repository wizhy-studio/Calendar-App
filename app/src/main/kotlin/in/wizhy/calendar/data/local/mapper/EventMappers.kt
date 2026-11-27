package `in`.wizhy.calendar.data.local.mapper

import `in`.wizhy.calendar.data.local.entity.CalendarEntity
import `in`.wizhy.calendar.data.local.entity.EventEntity
import `in`.wizhy.calendar.data.local.entity.RecurrenceRuleEntity
import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.model.EventSource
import `in`.wizhy.calendar.domain.model.EventTiming
import `in`.wizhy.calendar.domain.model.WizhyCalendar
import `in`.wizhy.calendar.domain.recurrence.RecurrenceEndType
import `in`.wizhy.calendar.domain.recurrence.RecurrenceFrequency
import `in`.wizhy.calendar.domain.recurrence.RecurrenceRule
import `in`.wizhy.calendar.ui.theme.EventColor
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate

fun CalendarEntity.toDomain(): WizhyCalendar {
    val parsedColor = EventColor.entries.firstOrNull { it.name == colorKey } ?: EventColor.BLUE
    return WizhyCalendar(
        id = id,
        name = name,
        color = parsedColor,
        isVisible = isVisible,
        isDefault = isDefault,
        sortOrder = sortOrder,
    )
}

fun WizhyCalendar.toEntity(createdAt: Long): CalendarEntity {
    return CalendarEntity(
        id = id,
        name = name,
        colorKey = color.name,
        isVisible = isVisible,
        isDefault = isDefault,
        sortOrder = sortOrder,
        createdAt = createdAt,
    )
}

fun RecurrenceRuleEntity.toDomain(): RecurrenceRule {
    val freq = RecurrenceFrequency.entries.firstOrNull { it.name == frequency } ?: RecurrenceFrequency.DAILY
    val end = RecurrenceEndType.entries.firstOrNull { it.name == endType } ?: RecurrenceEndType.FOREVER
    val days = byDay
        ?.split(",")
        ?.mapNotNull { token ->
            runCatching { DayOfWeek.valueOf(token.trim()) }.getOrNull()
        }
        ?.toSet()
        ?: emptySet()

    return RecurrenceRule(
        id = id,
        frequency = freq,
        interval = intervalVal.coerceAtLeast(1),
        byDays = days,
        endType = end,
        untilDate = untilDate?.let { LocalDate.parse(it) },
        count = count,
    )
}

fun RecurrenceRule.toEntity(eventId: Long): RecurrenceRuleEntity {
    val dayString = if (byDays.isEmpty()) {
        null
    } else {
        byDays.sortedBy { it.value }.joinToString(",") { it.name }
    }
    return RecurrenceRuleEntity(
        id = id,
        eventId = eventId,
        frequency = frequency.name,
        intervalVal = interval.coerceAtLeast(1),
        byDay = dayString,
        endType = endType.name,
        untilDate = untilDate?.toString(),
        count = count,
    )
}

fun EventEntity.toDomain(
    recurrenceRule: RecurrenceRule? = null,
    reminders: List<Int> = emptyList(),
): CalendarEvent {
    val timing = if (isAllDay) {
        val start = LocalDate.parse(requireNotNull(startDate) { "All-day event missing startDate" })
        val end = LocalDate.parse(endDate ?: startDate)
        EventTiming.AllDay(startDate = start, endDate = end)
    } else {
        val start = Instant.ofEpochMilli(requireNotNull(startMillis) { "Timed event missing startMillis" })
        val end = Instant.ofEpochMilli(requireNotNull(endMillis) { "Timed event missing endMillis" })
        EventTiming.Timed(start = start, end = end)
    }

    val colorOverride = colorKey?.let { key ->
        EventColor.entries.firstOrNull { it.name == key }
    }
    val source = EventSource.entries.firstOrNull { it.name == sourceType } ?: EventSource.LOCAL

    return CalendarEvent(
        id = id,
        calendarId = calendarId,
        title = title,
        description = description,
        location = location,
        timing = timing,
        colorOverride = colorOverride,
        recurrenceId = recurrenceId,
        recurrenceRule = recurrenceRule,
        reminders = reminders,
        originalInstanceDate = originalInstanceDate?.let { LocalDate.parse(it) },
        sourceType = source,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}

fun CalendarEvent.toEntity(nowMillis: Long): EventEntity {
    val isAllDay = timing is EventTiming.AllDay
    return EventEntity(
        id = id,
        calendarId = calendarId,
        title = title.trim(),
        description = description?.trim()?.takeIf { it.isNotEmpty() },
        location = location?.trim()?.takeIf { it.isNotEmpty() },
        isAllDay = isAllDay,
        startMillis = (timing as? EventTiming.Timed)?.start?.toEpochMilli(),
        endMillis = (timing as? EventTiming.Timed)?.end?.toEpochMilli(),
        startDate = (timing as? EventTiming.AllDay)?.startDate?.toString(),
        endDate = (timing as? EventTiming.AllDay)?.endDate?.toString(),
        colorKey = colorOverride?.name,
        recurrenceId = recurrenceId,
        originalInstanceDate = originalInstanceDate?.toString(),
        sourceType = sourceType.name,
        createdAt = if (createdAt > 0L) createdAt else nowMillis,
        updatedAt = nowMillis,
    )
}
