package `in`.wizhy.calendar.data.local.mapper

import `in`.wizhy.calendar.data.local.entity.CalendarEntity
import `in`.wizhy.calendar.data.local.entity.EventEntity
import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.model.EventSource
import `in`.wizhy.calendar.domain.model.EventTiming
import `in`.wizhy.calendar.domain.model.WizhyCalendar
import `in`.wizhy.calendar.ui.theme.EventColor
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

fun EventEntity.toDomain(): CalendarEvent {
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
        sourceType = sourceType.name,
        createdAt = if (createdAt > 0L) createdAt else nowMillis,
        updatedAt = nowMillis,
    )
}
