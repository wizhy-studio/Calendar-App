package `in`.wizhy.calendar.ui.screens.agenda

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import `in`.wizhy.calendar.domain.calendar.AgendaDayGroup
import `in`.wizhy.calendar.domain.calendar.TimelineEventItem
import `in`.wizhy.calendar.ui.components.WizhyEmptyState
import `in`.wizhy.calendar.ui.theme.LocalIsDarkTheme
import `in`.wizhy.calendar.ui.theme.LocalWizhySpacing
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Chronological list of upcoming events grouped by date.
 */
@Composable
fun AgendaScreen(
    agendaGroups: List<AgendaDayGroup>,
    onEventClick: (Long) -> Unit,
    onCreateEventClick: () -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now(),
) {
    val spacing = LocalWizhySpacing.current

    if (agendaGroups.isEmpty()) {
        WizhyEmptyState(
            icon = Icons.Rounded.ViewAgenda,
            title = "Nothing scheduled",
            subtitle = "Tap + to create your first upcoming event.",
            actionLabel = "Create event",
            onActionClick = onCreateEventClick,
            modifier = modifier,
        )
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = spacing.screen,
                vertical = spacing.sm,
            ),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            agendaGroups.forEach { group ->
                item(key = "header_${group.date}") {
                    AgendaDateHeader(date = group.date, today = today)
                }
                items(
                    items = group.events,
                    key = { event -> "${group.date}_${event.id}" },
                ) { event ->
                    AgendaEventCard(
                        event = event,
                        onClick = { onEventClick(event.id) },
                    )
                }
            }
            item {
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }
}

@Composable
private fun AgendaDateHeader(
    date: LocalDate,
    today: LocalDate,
) {
    val spacing = LocalWizhySpacing.current
    val label = remember(date, today) {
        val base = date.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy"))
        when (date) {
            today -> "Today • $base"
            today.plusDays(1) -> "Tomorrow • $base"
            else -> base
        }
    }
    Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        color = if (date == today) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = spacing.sm, bottom = spacing.xs),
    )
}

@Composable
private fun AgendaEventCard(
    event: TimelineEventItem,
    onClick: () -> Unit,
) {
    val spacing = LocalWizhySpacing.current
    val isDark = LocalIsDarkTheme.current

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.md, vertical = spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(36.dp)
                    .clip(MaterialTheme.shapes.extraSmall)
                    .background(event.color.accentColor(isDark)),
            )
            Spacer(modifier = Modifier.width(spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    Text(
                        text = event.timeLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (!event.location.isNullOrBlank()) {
                        Text(
                            text = "• ${event.location}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(spacing.sm))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(event.color.accentColor(isDark)),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = event.calendarName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
