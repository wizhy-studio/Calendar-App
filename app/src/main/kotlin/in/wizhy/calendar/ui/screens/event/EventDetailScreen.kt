package `in`.wizhy.calendar.ui.screens.event

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import `in`.wizhy.calendar.domain.model.EventTiming
import `in`.wizhy.calendar.domain.recurrence.RecurrenceEditScope
import `in`.wizhy.calendar.ui.components.WizhyConfirmDialog
import `in`.wizhy.calendar.ui.components.WizhyErrorState
import `in`.wizhy.calendar.ui.components.WizhyLoadingState
import `in`.wizhy.calendar.ui.components.WizhySectionTopBar
import `in`.wizhy.calendar.ui.theme.EventColor
import `in`.wizhy.calendar.ui.theme.LocalIsDarkTheme
import `in`.wizhy.calendar.ui.theme.LocalWizhySpacing
import `in`.wizhy.calendar.viewmodel.EventDetailUiState
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun EventDetailScreen(
    uiState: EventDetailUiState,
    onBackClick: () -> Unit,
    onEditClick: (Long) -> Unit,
    onDeleteConfirm: (RecurrenceEditScope) -> Unit,
    onDeletedNavigateBack: () -> Unit,
) {
    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) {
            onDeletedNavigateBack()
        }
    }

    val spacing = LocalWizhySpacing.current
    val isDark = LocalIsDarkTheme.current
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            WizhySectionTopBar(
                title = "Event details",
                onBackClick = onBackClick,
                actions = {
                    if (uiState.event != null) {
                        IconButton(onClick = { onEditClick(uiState.event.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit event",
                            )
                        }
                        IconButton(onClick = { showDeleteConfirm = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Delete event",
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                },
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                WizhyLoadingState(modifier = Modifier.padding(innerPadding))
            }

            uiState.errorMessage != null || uiState.event == null -> {
                WizhyErrorState(
                    title = "Event unavailable",
                    message = uiState.errorMessage ?: "This event could not be loaded.",
                    retryLabel = "Go back",
                    onRetry = onBackClick,
                    modifier = Modifier.padding(innerPadding),
                )
            }

            else -> {
                val event = uiState.event
                val calendar = uiState.calendar
                val effectiveColor = event.colorOverride ?: calendar?.color ?: EventColor.BLUE

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = spacing.screen, vertical = spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = effectiveColor.chipColor(isDark),
                        ),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(spacing.lg),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(6.dp)
                                    .height(36.dp)
                                    .clip(MaterialTheme.shapes.extraSmall)
                                    .background(effectiveColor.accentColor(isDark)),
                            )
                            Spacer(modifier = Modifier.width(spacing.md))
                            Text(
                                text = event.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = effectiveColor.accentColor(isDark),
                            )
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(spacing.lg),
                            verticalArrangement = Arrangement.spacedBy(spacing.md),
                        ) {
                            val timingText = remember(event.timing) { formatTiming(event.timing) }
                            DetailRow(
                                icon = Icons.Rounded.Schedule,
                                label = if (event.timing is EventTiming.AllDay) "All-day event" else "Time",
                                value = timingText,
                            )

                            if (event.recurrenceRule != null) {
                                DetailRow(
                                    icon = Icons.Rounded.Repeat,
                                    label = "Recurrence",
                                    value = event.recurrenceRule.toDisplaySummary(),
                                )
                            }

                            val reminderText = remember(event.reminders) { formatReminders(event.reminders) }
                            DetailRow(
                                icon = Icons.Rounded.Notifications,
                                label = "Reminders",
                                value = reminderText,
                            )

                            if (!event.location.isNullOrBlank()) {
                                DetailRow(
                                    icon = Icons.Rounded.LocationOn,
                                    label = "Location",
                                    value = event.location,
                                )
                            }

                            if (!event.description.isNullOrBlank()) {
                                DetailRow(
                                    icon = Icons.AutoMirrored.Rounded.Notes,
                                    label = "Notes",
                                    value = event.description,
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Folder,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(modifier = Modifier.width(spacing.md))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Calendar",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (calendar != null) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(calendar.color.accentColor(isDark)),
                                            )
                                            Spacer(modifier = Modifier.width(spacing.sm))
                                        }
                                        Text(
                                            text = calendar?.name ?: "Personal",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        val isRecurring = uiState.event?.recurrenceRule != null && uiState.occurrenceDate != null
        if (isRecurring) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = false },
                title = { Text("Delete recurring event") },
                text = { Text("Which occurrences would you like to delete?") },
                confirmButton = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        TextButton(
                            onClick = {
                                showDeleteConfirm = false
                                onDeleteConfirm(RecurrenceEditScope.ONLY_THIS)
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Only this occurrence")
                        }
                        TextButton(
                            onClick = {
                                showDeleteConfirm = false
                                onDeleteConfirm(RecurrenceEditScope.THIS_AND_FOLLOWING)
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("This and following")
                        }
                        TextButton(
                            onClick = {
                                showDeleteConfirm = false
                                onDeleteConfirm(RecurrenceEditScope.ALL_EVENTS)
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("All events in series", color = MaterialTheme.colorScheme.error)
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirm = false }) {
                        Text("Cancel")
                    }
                },
            )
        } else {
            WizhyConfirmDialog(
                title = "Delete event?",
                message = "This will permanently remove \"${uiState.event?.title.orEmpty()}\" from your calendar.",
                confirmLabel = "Delete",
                isDestructive = true,
                onConfirm = {
                    showDeleteConfirm = false
                    onDeleteConfirm(RecurrenceEditScope.ALL_EVENTS)
                },
                onDismiss = { showDeleteConfirm = false },
            )
        }
    }
}

@Composable
private fun DetailRow(
    icon: ImageVector,
    label: String,
    value: String,
) {
    val spacing = LocalWizhySpacing.current
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(spacing.md))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

private fun formatReminders(reminders: List<Int>): String {
    if (reminders.isEmpty()) return "No reminder"
    return reminders.sorted().joinToString(", ") { mins ->
        when (mins) {
            0 -> "At event time"
            5 -> "5 minutes before"
            10 -> "10 minutes before"
            15 -> "15 minutes before"
            30 -> "30 minutes before"
            60 -> "1 hour before"
            1440 -> "1 day before"
            else -> "$mins minutes before"
        }
    }
}

private fun formatTiming(timing: EventTiming): String {
    val dateFormatter = DateTimeFormatter.ofPattern("EEEE, d MMM yyyy")
    val timeFormatter = DateTimeFormatter.ofPattern("h:mm a")
    return when (timing) {
        is EventTiming.AllDay -> {
            if (timing.startDate == timing.endDate) {
                "${timing.startDate.format(dateFormatter)} (All day)"
            } else {
                "${timing.startDate.format(dateFormatter)} – ${timing.endDate.format(dateFormatter)}"
            }
        }
        is EventTiming.Timed -> {
            val zone = ZoneId.systemDefault()
            val start = LocalDateTime.ofInstant(timing.start, zone)
            val end = LocalDateTime.ofInstant(timing.end, zone)
            if (start.toLocalDate() == end.toLocalDate()) {
                "${start.toLocalDate().format(dateFormatter)}\n${start.format(timeFormatter)} – ${end.format(timeFormatter)}"
            } else {
                "${start.toLocalDate().format(dateFormatter)}, ${start.format(timeFormatter)} –\n" +
                    "${end.toLocalDate().format(dateFormatter)}, ${end.format(timeFormatter)}"
            }
        }
    }
}
