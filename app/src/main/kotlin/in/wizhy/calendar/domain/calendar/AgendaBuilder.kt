package `in`.wizhy.calendar.domain.calendar

import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.model.EventTiming
import `in`.wizhy.calendar.domain.model.WizhyCalendar
import `in`.wizhy.calendar.ui.theme.EventColor
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class AgendaDayGroup(
    val date: LocalDate,
    val events: List<TimelineEventItem>,
)

/**
 * Pure Kotlin helper that groups upcoming events chronologically by [LocalDate] for the Agenda view.
 */
object AgendaBuilder {

    private val TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("h:mm a")

    fun buildAgenda(
        events: List<CalendarEvent>,
        calendarsById: Map<Long, WizhyCalendar>,
        fromDate: LocalDate,
        toDate: LocalDate,
        zone: ZoneId = ZoneId.systemDefault(),
    ): List<AgendaDayGroup> {
        val grouped = sortedMapOf<LocalDate, MutableList<Pair<Int, TimelineEventItem>>>()

        for (event in events) {
            val calendar = calendarsById[event.calendarId]
            if (calendar != null && !calendar.isVisible) continue

            val color = event.colorOverride ?: calendar?.color ?: EventColor.BLUE
            val calendarName = calendar?.name ?: "Personal"

            when (val timing = event.timing) {
                is EventTiming.AllDay -> {
                    val item = TimelineEventItem(
                        id = event.id,
                        title = event.title,
                        timeLabel = "All day",
                        location = event.location,
                        calendarName = calendarName,
                        color = color,
                        isAllDay = true,
                    )
                    var current = if (timing.startDate.isBefore(fromDate)) fromDate else timing.startDate
                    val last = if (timing.endDate.isAfter(toDate)) toDate else timing.endDate
                    while (!current.isAfter(last)) {
                        grouped.getOrPut(current) { mutableListOf() }.add(-1 to item)
                        current = current.plusDays(1)
                    }
                }

                is EventTiming.Timed -> {
                    val startLdt = LocalDateTime.ofInstant(timing.start, zone)
                    val endLdt = LocalDateTime.ofInstant(timing.end, zone)
                    val startDate = startLdt.toLocalDate()
                    val endDate = endLdt.toLocalDate()
                    val timeLabel = "${startLdt.format(TIME_FORMATTER)} – ${endLdt.format(TIME_FORMATTER)}"

                    val item = TimelineEventItem(
                        id = event.id,
                        title = event.title,
                        timeLabel = timeLabel,
                        location = event.location,
                        calendarName = calendarName,
                        color = color,
                        isAllDay = false,
                    )
                    var current = if (startDate.isBefore(fromDate)) fromDate else startDate
                    val last = if (endDate.isAfter(toDate)) toDate else endDate
                    while (!current.isAfter(last)) {
                        val sortKey = if (current == startDate) {
                            startLdt.hour * 60 + startLdt.minute
                        } else {
                            0
                        }
                        grouped.getOrPut(current) { mutableListOf() }.add(sortKey to item)
                        current = current.plusDays(1)
                    }
                }
            }
        }

        return grouped.entries.map { (date, entries) ->
            AgendaDayGroup(
                date = date,
                events = entries.sortedBy { it.first }.map { it.second },
            )
        }
    }
}
