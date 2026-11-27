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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import `in`.wizhy.calendar.domain.calendar.DayTimelineLayout
import `in`.wizhy.calendar.domain.calendar.PositionedTimedEvent
import `in`.wizhy.calendar.ui.theme.LocalIsDarkTheme
import `in`.wizhy.calendar.ui.theme.LocalWizhySpacing
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val DAY_HOUR_HEIGHT: Dp = 56.dp
private val DAY_GUTTER_WIDTH: Dp = 56.dp

/**
 * Vertical daily timeline view with all-day section, 24-hour time labels,
 * overlapping event columns, and current-time indicator.
 */
@Composable
fun DayCalendarView(
    selectedDate: LocalDate,
    dayLayout: DayTimelineLayout,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onEventClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now(),
) {
    val spacing = LocalWizhySpacing.current
    val isDark = LocalIsDarkTheme.current
    val dateLabel = remember(selectedDate) {
        selectedDate.format(DateTimeFormatter.ofPattern("EEEE, d MMM yyyy"))
    }

    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    LaunchedEffect(Unit) {
        val targetPx = with(density) { (DAY_HOUR_HEIGHT * 7).roundToPx() }
        scrollState.scrollTo(targetPx)
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Day navigation bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.sm, vertical = spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onPreviousDay) {
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = "Previous day",
                )
            }
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            IconButton(onClick = onNextDay) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Next day",
                )
            }
        }

        // All-day events section
        if (dayLayout.allDayEvents.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.screen, vertical = spacing.xs),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "All day",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                dayLayout.allDayEvents.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .background(item.color.chipColor(isDark))
                            .clickable { onEventClick(item.id) }
                            .padding(horizontal = spacing.md, vertical = spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(18.dp)
                                .clip(MaterialTheme.shapes.extraSmall)
                                .background(item.color.accentColor(isDark)),
                        )
                        Spacer(modifier = Modifier.width(spacing.sm))
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = item.color.accentColor(isDark),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Scrollable 24-hour vertical timeline
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState),
        ) {
            val totalHeight = DAY_HOUR_HEIGHT * 24

            Column(modifier = Modifier.fillMaxWidth()) {
                for (hour in 0 until 24) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(DAY_HOUR_HEIGHT),
                    ) {
                        Text(
                            text = formatHourLabel(hour),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .width(DAY_GUTTER_WIDTH)
                                .padding(end = 8.dp, top = 2.dp),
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

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(totalHeight)
                    .padding(start = DAY_GUTTER_WIDTH, end = spacing.screen),
            ) {
                val timelineWidth = maxWidth
                dayLayout.timedEvents.forEach { block ->
                    DayTimedEventBlock(
                        block = block,
                        totalWidth = timelineWidth,
                        isDark = isDark,
                        onClick = { onEventClick(block.event.id) },
                    )
                }

                if (selectedDate == today) {
                    val now = LocalTime.now()
                    val nowMinutes = now.hour * 60 + now.minute
                    val yOffset = DAY_HOUR_HEIGHT * (nowMinutes / 60f)
                    Row(
                        modifier = Modifier
                            .offset(y = yOffset - 4.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(2.dp)
                                .background(MaterialTheme.colorScheme.primary),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayTimedEventBlock(
    block: PositionedTimedEvent,
    totalWidth: Dp,
    isDark: Boolean,
    onClick: () -> Unit,
) {
    val topDp = DAY_HOUR_HEIGHT * (block.startMinuteOfDay / 60f)
    val durationMinutes = (block.endMinuteOfDay - block.startMinuteOfDay).coerceAtLeast(15)
    val heightDp = (DAY_HOUR_HEIGHT * (durationMinutes / 60f)).coerceAtLeast(24.dp)
    val slotWidth = totalWidth / block.columnCount
    val leftDp = slotWidth * block.columnIndex

    Row(
        modifier = Modifier
            .offset(x = leftDp, y = topDp)
            .width((slotWidth - 4.dp).coerceAtLeast(24.dp))
            .height(heightDp)
            .clip(MaterialTheme.shapes.small)
            .background(block.event.color.chipColor(isDark))
            .clickable(onClick = onClick)
            .semantics { contentDescription = "${block.event.title}, ${block.event.timeLabel}" },
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(block.event.color.accentColor(isDark)),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Text(
                text = block.event.title,
                style = MaterialTheme.typography.labelMedium,
                color = block.event.color.accentColor(isDark),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (durationMinutes >= 30) {
                Text(
                    text = block.event.timeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = block.event.color.accentColor(isDark).copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
