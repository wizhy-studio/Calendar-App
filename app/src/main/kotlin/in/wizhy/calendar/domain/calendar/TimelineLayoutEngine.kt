package `in`.wizhy.calendar.domain.calendar

import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.model.EventTiming
import `in`.wizhy.calendar.domain.model.WizhyCalendar
import `in`.wizhy.calendar.ui.theme.EventColor
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.math.min

data class TimelineEventItem(
    val id: Long,
    val title: String,
    val timeLabel: String,
    val location: String?,
    val calendarName: String,
    val color: EventColor,
    val isAllDay: Boolean,
)

data class PositionedTimedEvent(
    val event: TimelineEventItem,
    val startMinuteOfDay: Int,
    val endMinuteOfDay: Int,
    val columnIndex: Int,
    val columnCount: Int,
)

data class DayTimelineLayout(
    val date: LocalDate,
    val allDayEvents: List<TimelineEventItem>,
    val timedEvents: List<PositionedTimedEvent>,
)

/**
 * Pure Kotlin layout engine that partitions a day's events into all-day items and
 * non-overlapping column-packed timed blocks for Week and Day timelines.
 */
object TimelineLayoutEngine {

    private const val MINUTES_IN_DAY = 24 * 60
    private const val MIN_VISUAL_DURATION_MINUTES = 15
    private val TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("h:mm a")

    fun buildDayLayout(
        date: LocalDate,
        events: List<CalendarEvent>,
        calendarsById: Map<Long, WizhyCalendar>,
        zone: ZoneId = ZoneId.systemDefault(),
    ): DayTimelineLayout {
        val allDay = mutableListOf<TimelineEventItem>()
        val rawTimed = mutableListOf<RawTimedBlock>()

        for (event in events) {
            val calendar = calendarsById[event.calendarId]
            if (calendar != null && !calendar.isVisible) continue

            val color = event.colorOverride ?: calendar?.color ?: EventColor.BLUE
            val calendarName = calendar?.name ?: "Personal"

            when (val timing = event.timing) {
                is EventTiming.AllDay -> {
                    if (!date.isBefore(timing.startDate) && !date.isAfter(timing.endDate)) {
                        allDay.add(
                            TimelineEventItem(
                                id = event.id,
                                title = event.title,
                                timeLabel = "All day",
                                location = event.location,
                                calendarName = calendarName,
                                color = color,
                                isAllDay = true,
                            ),
                        )
                    }
                }

                is EventTiming.Timed -> {
                    val startLdt = LocalDateTime.ofInstant(timing.start, zone)
                    val endLdt = LocalDateTime.ofInstant(timing.end, zone)
                    val startDate = startLdt.toLocalDate()
                    val endDate = endLdt.toLocalDate()

                    if (date.isBefore(startDate) || date.isAfter(endDate)) continue

                    val startMin = if (date == startDate) {
                        startLdt.hour * 60 + startLdt.minute
                    } else {
                        0
                    }

                    val rawEndMin = if (date == endDate) {
                        endLdt.hour * 60 + endLdt.minute
                    } else {
                        MINUTES_IN_DAY
                    }

                    // Skip zero-minute tail at midnight on endDate for multi-day timed events
                    if (date == endDate && date.isAfter(startDate) && rawEndMin == 0) continue

                    val clampedEnd = min(
                        MINUTES_IN_DAY,
                        max(startMin + MIN_VISUAL_DURATION_MINUTES, rawEndMin),
                    )
                    val clampedStart = min(startMin, MINUTES_IN_DAY - MIN_VISUAL_DURATION_MINUTES)

                    val timeLabel = "${startLdt.format(TIME_FORMATTER)} – ${endLdt.format(TIME_FORMATTER)}"
                    rawTimed.add(
                        RawTimedBlock(
                            item = TimelineEventItem(
                                id = event.id,
                                title = event.title,
                                timeLabel = timeLabel,
                                location = event.location,
                                calendarName = calendarName,
                                color = color,
                                isAllDay = false,
                            ),
                            startMinute = clampedStart,
                            endMinute = clampedEnd,
                        ),
                    )
                }
            }
        }

        return DayTimelineLayout(
            date = date,
            allDayEvents = allDay,
            timedEvents = packColumns(rawTimed),
        )
    }

    private fun packColumns(blocks: List<RawTimedBlock>): List<PositionedTimedEvent> {
        if (blocks.isEmpty()) return emptyList()

        val sorted = blocks.sortedWith(
            compareBy<RawTimedBlock> { it.startMinute }
                .thenByDescending { it.endMinute },
        )

        val result = mutableListOf<PositionedTimedEvent>()
        var cluster = mutableListOf<RawTimedBlock>()
        var clusterMaxEnd = -1

        for (block in sorted) {
            if (cluster.isEmpty() || block.startMinute < clusterMaxEnd) {
                cluster.add(block)
                clusterMaxEnd = max(clusterMaxEnd, block.endMinute)
            } else {
                result.addAll(layoutCluster(cluster))
                cluster = mutableListOf(block)
                clusterMaxEnd = block.endMinute
            }
        }
        if (cluster.isNotEmpty()) {
            result.addAll(layoutCluster(cluster))
        }
        return result
    }

    private fun layoutCluster(cluster: List<RawTimedBlock>): List<PositionedTimedEvent> {
        val columnEndTimes = mutableListOf<Int>()
        val assignments = mutableListOf<Pair<RawTimedBlock, Int>>()

        for (block in cluster) {
            var assignedCol = -1
            for (col in columnEndTimes.indices) {
                if (columnEndTimes[col] <= block.startMinute) {
                    assignedCol = col
                    columnEndTimes[col] = block.endMinute
                    break
                }
            }
            if (assignedCol == -1) {
                assignedCol = columnEndTimes.size
                columnEndTimes.add(block.endMinute)
            }
            assignments.add(block to assignedCol)
        }

        val totalColumns = max(1, columnEndTimes.size)
        return assignments.map { (block, col) ->
            PositionedTimedEvent(
                event = block.item,
                startMinuteOfDay = block.startMinute,
                endMinuteOfDay = block.endMinute,
                columnIndex = col,
                columnCount = totalColumns,
            )
        }
    }

    private data class RawTimedBlock(
        val item: TimelineEventItem,
        val startMinute: Int,
        val endMinute: Int,
    )
}
