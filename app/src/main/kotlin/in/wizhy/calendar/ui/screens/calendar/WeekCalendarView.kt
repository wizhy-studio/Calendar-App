package `in`.wizhy.calendar.ui.screens.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import `in`.wizhy.calendar.domain.calendar.DayTimelineLayout
import `in`.wizhy.calendar.domain.calendar.PositionedTimedEvent
import `in`.wizhy.calendar.ui.theme.LocalIsDarkTheme
import `in`.wizhy.calendar.ui.theme.LocalWizhySpacing
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val WEEK_HOUR_HEIGHT: Dp = 48.dp
private val TIME_GUTTER_WIDTH: Dp = 48.dp

/**
 * 7-day responsive week timeline view with all-day strip, 24-hour time grid,
 * overlapping event columns, and current-time indicator.
 */
@Composable
fun WeekCalendarView(
    selectedDate: LocalDate,
    firstDayOfWeek: DayOfWeek,
    dayLayouts: Map<LocalDate, DayTimelineLayout>,
    onDateSelected: (LocalDate) -> Unit,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onEventClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now(),
) {
    val spacing = LocalWizhySpacing.current
    val isDark = LocalIsDarkTheme.current
    val weekDates = remember(selectedDate, firstDayOfWeek) {
        val diff = ((selectedDate.dayOfWeek.value - firstDayOfWeek.value) + 7) % 7
        val weekStart = selectedDate.minusDays(diff.toLong())
        List(7) { offset -> weekStart.plusDays(offset.toLong()) }
    }

    val weekRangeLabel = remember(weekDates) {
        val first = weekDates.first()
        val last = weekDates.last()
        val startFmt = DateTimeFormatter.ofPattern("MMM d")
        val endFmt = DateTimeFormatter.ofPattern("MMM d, yyyy")
        "${first.format(startFmt)} – ${last.format(endFmt)}"
    }

    val hasAnyAllDay = remember(weekDates, dayLayouts) {
        weekDates.any { date -> dayLayouts[date]?.allDayEvents?.isNotEmpty() == true }
    }

    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    LaunchedEffect(Unit) {
        // Scroll to 7:00 AM initially for comfortable morning visibility
        val targetPx = with(density) { (WEEK_HOUR_HEIGHT * 7).roundToPx() }
        scrollState.scrollTo(targetPx)
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Week navigation bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.sm, vertical = spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onPreviousWeek) {
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = "Previous week",
                )
            }
            Text(
                text = weekRangeLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            IconButton(onClick = onNextWeek) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Next week",
                )
            }
        }

        // 7-day column header strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = TIME_GUTTER_WIDTH, end = spacing.xs),
        ) {
            val locale = Locale.getDefault()
            weekDates.forEach { date ->
                val isSelected = date == selectedDate
                val isToday = date == today
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(MaterialTheme.shapes.small)
                        .clickable { onDateSelected(date) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = date.dayOfWeek.getDisplayName(TextStyle.NARROW, locale),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    isToday -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.background.copy(alpha = 0f)
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = date.dayOfMonth.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected || isToday) FontWeight.SemiBold else FontWeight.Normal,
                            color = when {
                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                                else -> MaterialTheme.colorScheme.onBackground
                            },
                        )
                    }
                }
            }
        }

        if (hasAnyAllDay) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = TIME_GUTTER_WIDTH, end = spacing.xs, bottom = 4.dp),
            ) {
                weekDates.forEach { date ->
                    val allDayList = dayLayouts[date]?.allDayEvents.orEmpty()
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 1.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        allDayList.take(2).forEach { item ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.extraSmall)
                                    .background(item.color.chipColor(isDark))
                                    .clickable { onEventClick(item.id) }
                                    .padding(horizontal = 3.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = item.color.accentColor(isDark),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Scrollable 24-hour grid
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState),
        ) {
            val totalHeight = WEEK_HOUR_HEIGHT * 24

            // Hour rows & labels
            Column(modifier = Modifier.fillMaxWidth()) {
                for (hour in 0 until 24) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(WEEK_HOUR_HEIGHT),
                    ) {
                        Text(
                            text = formatHourLabel(hour),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .width(TIME_GUTTER_WIDTH)
                                .padding(end = 6.dp, top = 2.dp),
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        ) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            )
                        }
                    }
                }
            }

            // 7 day columns overlay
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(totalHeight)
                    .padding(start = TIME_GUTTER_WIDTH, end = spacing.xs),
            ) {
                weekDates.forEach { date ->
                    val timedEvents = dayLayouts[date]?.timedEvents.orEmpty()
                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    ) {
                        val columnWidth = maxWidth
                        timedEvents.forEach { block ->
                            WeekTimedEventBlock(
                                block = block,
                                totalDayWidth = columnWidth,
                                isDark = isDark,
                                onClick = { onEventClick(block.event.id) },
                            )
                        }

                        if (date == today) {
                            val now = LocalTime.now()
                            val nowMinutes = now.hour * 60 + now.minute
                            val yOffset = WEEK_HOUR_HEIGHT * (nowMinutes / 60f)
                            Box(
                                modifier = Modifier
                                    .offset(y = yOffset)
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(MaterialTheme.colorScheme.primary),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekTimedEventBlock(
    block: PositionedTimedEvent,
    totalDayWidth: Dp,
    isDark: Boolean,
    onClick: () -> Unit,
) {
    val topDp = WEEK_HOUR_HEIGHT * (block.startMinuteOfDay / 60f)
    val durationMinutes = (block.endMinuteOfDay - block.startMinuteOfDay).coerceAtLeast(15)
    val heightDp = (WEEK_HOUR_HEIGHT * (durationMinutes / 60f)).coerceAtLeast(18.dp)
    val slotWidth = totalDayWidth / block.columnCount
    val leftDp = slotWidth * block.columnIndex

    Box(
        modifier = Modifier
            .offset(x = leftDp, y = topDp)
            .width((slotWidth - 2.dp).coerceAtLeast(8.dp))
            .height(heightDp)
            .clip(MaterialTheme.shapes.extraSmall)
            .background(block.event.color.chipColor(isDark))
            .clickable(onClick = onClick)
            .semantics { contentDescription = "${block.event.title}, ${block.event.timeLabel}" }
            .padding(horizontal = 3.dp, vertical = 2.dp),
    ) {
        Text(
            text = block.event.title,
            style = MaterialTheme.typography.labelSmall,
            color = block.event.color.accentColor(isDark),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

internal fun formatHourLabel(hour: Int): String = when {
    hour == 0 -> "12 AM"
    hour < 12 -> "$hour AM"
    hour == 12 -> "12 PM"
    else -> "${hour - 12} PM"
}
