package `in`.wizhy.calendar.ui.screens.event

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import `in`.wizhy.calendar.domain.recurrence.RecurrenceEditScope
import `in`.wizhy.calendar.domain.recurrence.RecurrenceEndType
import `in`.wizhy.calendar.domain.recurrence.RecurrenceFrequency
import `in`.wizhy.calendar.reminder.NotificationHelper
import `in`.wizhy.calendar.ui.components.WizhyInfoSheet
import `in`.wizhy.calendar.ui.components.WizhyLoadingState
import `in`.wizhy.calendar.ui.theme.EventColor
import `in`.wizhy.calendar.ui.theme.LocalIsDarkTheme
import `in`.wizhy.calendar.ui.theme.LocalWizhySpacing
import `in`.wizhy.calendar.viewmodel.EventEditorUiState
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private enum class DateTarget { START, END, UNTIL }
private enum class TimeTarget { START, END }

private val REMINDER_PRESETS: List<Pair<Int, String>> = listOf(
    0 to "At time",
    5 to "5 min",
    10 to "10 min",
    15 to "15 min",
    30 to "30 min",
    60 to "1 hour",
    1440 to "1 day",
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EventEditorScreen(
    uiState: EventEditorUiState,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onAllDayChange: (Boolean) -> Unit,
    onStartDateSelected: (LocalDate) -> Unit,
    onEndDateSelected: (LocalDate) -> Unit,
    onStartTimeSelected: (LocalTime) -> Unit,
    onEndTimeSelected: (LocalTime) -> Unit,
    onCalendarSelected: (Long) -> Unit,
    onColorSelected: (EventColor?) -> Unit,
    onToggleReminder: (Int) -> Unit,
    onClearReminders: () -> Unit,
    onRecurrenceFrequencyChange: (RecurrenceFrequency?) -> Unit,
    onRecurrenceIntervalChange: (Int) -> Unit,
    onToggleRecurrenceDay: (DayOfWeek) -> Unit,
    onRecurrenceEndTypeChange: (RecurrenceEndType) -> Unit,
    onRecurrenceUntilDateSelected: (LocalDate) -> Unit,
    onRecurrenceCountChange: (Int) -> Unit,
    onDismissRecurringEditScopeDialog: () -> Unit,
    onSaveClick: (RecurrenceEditScope?) -> Unit,
    onCancelClick: () -> Unit,
    onEventSaved: (Long) -> Unit,
) {
    LaunchedEffect(uiState.savedEventId) {
        val savedId = uiState.savedEventId
        if (savedId != null) {
            onEventSaved(savedId)
        }
    }

    val context = LocalContext.current
    val spacing = LocalWizhySpacing.current
    val isDark = LocalIsDarkTheme.current

    var activeDateTarget by remember { mutableStateOf<DateTarget?>(null) }
    var activeTimeTarget by remember { mutableStateOf<TimeTarget?>(null) }
    var showCalendarMenu by remember { mutableStateOf(false) }
    var showNotificationRationale by remember { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { _ ->
        showNotificationRationale = false
    }

    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEE, d MMM yyyy") }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("h:mm a") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (uiState.isEditMode) "Edit event" else "New event",
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onCancelClick) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cancel",
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = { onSaveClick(null) },
                        enabled = !uiState.isSaving && !uiState.isLoading,
                        modifier = Modifier.padding(end = spacing.sm),
                    ) {
                        Text(if (uiState.isSaving) "Saving…" else "Save")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        if (uiState.isLoading) {
            WizhyLoadingState(modifier = Modifier.padding(innerPadding))
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.screen, vertical = spacing.sm),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                OutlinedTextField(
                    value = uiState.title,
                    onValueChange = onTitleChange,
                    label = { Text("Event title") },
                    placeholder = { Text("Add title") },
                    isError = uiState.titleError != null,
                    supportingText = uiState.titleError?.let { error -> { Text(error) } },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                )

                // Timing Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spacing.lg, vertical = spacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(modifier = Modifier.width(spacing.md))
                                Text(
                                    text = "All-day",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                            Switch(
                                checked = uiState.isAllDay,
                                onCheckedChange = onAllDayChange,
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        DateTimeRow(
                            label = "Starts",
                            dateText = uiState.startDate.format(dateFormatter),
                            timeText = if (uiState.isAllDay) null else uiState.startTime.format(timeFormatter),
                            onDateClick = { activeDateTarget = DateTarget.START },
                            onTimeClick = { activeTimeTarget = TimeTarget.START },
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        DateTimeRow(
                            label = "Ends",
                            dateText = uiState.endDate.format(dateFormatter),
                            timeText = if (uiState.isAllDay) null else uiState.endTime.format(timeFormatter),
                            onDateClick = { activeDateTarget = DateTarget.END },
                            onTimeClick = { activeTimeTarget = TimeTarget.END },
                        )
                    }
                }

                if (uiState.timingError != null) {
                    Text(
                        text = uiState.timingError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = spacing.xs),
                    )
                }

                // Reminders Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.lg, vertical = spacing.md),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(modifier = Modifier.width(spacing.md))
                                Text(
                                    text = "Reminders",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                            if (uiState.selectedReminders.isNotEmpty()) {
                                TextButton(onClick = onClearReminders) {
                                    Text("None")
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(spacing.xs))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                            verticalArrangement = Arrangement.spacedBy(spacing.xs),
                        ) {
                            REMINDER_PRESETS.forEach { (minutes, label) ->
                                val selected = minutes in uiState.selectedReminders
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        if (!selected && !NotificationHelper.hasNotificationPermission(context)) {
                                            showNotificationRationale = true
                                        }
                                        onToggleReminder(minutes)
                                    },
                                    label = { Text(label) },
                                )
                            }
                        }
                    }
                }

                // Recurrence Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.lg, vertical = spacing.md),
                        verticalArrangement = Arrangement.spacedBy(spacing.sm),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Repeat,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.width(spacing.md))
                            Text(
                                text = "Repeat",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                            verticalArrangement = Arrangement.spacedBy(spacing.xs),
                        ) {
                            FilterChip(
                                selected = uiState.recurrenceFrequency == null,
                                onClick = { onRecurrenceFrequencyChange(null) },
                                label = { Text("Does not repeat") },
                            )
                            RecurrenceFrequency.entries.forEach { freq ->
                                val label = freq.name.lowercase().replaceFirstChar(Char::uppercase)
                                FilterChip(
                                    selected = uiState.recurrenceFrequency == freq,
                                    onClick = { onRecurrenceFrequencyChange(freq) },
                                    label = { Text(label) },
                                )
                            }
                        }

                        if (uiState.recurrenceFrequency != null) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            // Interval stepper
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Repeat every",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onRecurrenceIntervalChange(uiState.recurrenceInterval - 1) },
                                        enabled = uiState.recurrenceInterval > 1,
                                    ) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease interval")
                                    }
                                    Text(
                                        text = "${uiState.recurrenceInterval}",
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    IconButton(
                                        onClick = { onRecurrenceIntervalChange(uiState.recurrenceInterval + 1) },
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Increase interval")
                                    }
                                }
                            }

                            // Weekday chips for WEEKLY
                            if (uiState.recurrenceFrequency == RecurrenceFrequency.WEEKLY) {
                                val locale = Locale.getDefault()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    DayOfWeek.entries.forEach { day ->
                                        val selected = day in uiState.recurrenceByDays
                                        FilterChip(
                                            selected = selected,
                                            onClick = { onToggleRecurrenceDay(day) },
                                            label = {
                                                Text(day.getDisplayName(TextStyle.NARROW, locale))
                                            },
                                        )
                                    }
                                }
                            }

                            // End condition
                            Text(
                                text = "Ends",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                            ) {
                                FilterChip(
                                    selected = uiState.recurrenceEndType == RecurrenceEndType.FOREVER,
                                    onClick = { onRecurrenceEndTypeChange(RecurrenceEndType.FOREVER) },
                                    label = { Text("Never") },
                                )
                                FilterChip(
                                    selected = uiState.recurrenceEndType == RecurrenceEndType.UNTIL_DATE,
                                    onClick = { onRecurrenceEndTypeChange(RecurrenceEndType.UNTIL_DATE) },
                                    label = { Text("On date") },
                                )
                                FilterChip(
                                    selected = uiState.recurrenceEndType == RecurrenceEndType.COUNT,
                                    onClick = { onRecurrenceEndTypeChange(RecurrenceEndType.COUNT) },
                                    label = { Text("After count") },
                                )
                            }

                            if (uiState.recurrenceEndType == RecurrenceEndType.UNTIL_DATE) {
                                TextButton(onClick = { activeDateTarget = DateTarget.UNTIL }) {
                                    Text(
                                        text = "Until: ${(uiState.recurrenceUntilDate ?: uiState.startDate.plusMonths(1)).format(dateFormatter)}",
                                    )
                                }
                            } else if (uiState.recurrenceEndType == RecurrenceEndType.COUNT) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text("Occurrences", style = MaterialTheme.typography.bodyMedium)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        val currentCount = uiState.recurrenceCount ?: 5
                                        IconButton(
                                            onClick = { onRecurrenceCountChange(currentCount - 1) },
                                            enabled = currentCount > 1,
                                        ) {
                                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease count")
                                        }
                                        Text("$currentCount", style = MaterialTheme.typography.titleMedium)
                                        IconButton(onClick = { onRecurrenceCountChange(currentCount + 1) }) {
                                            Icon(Icons.Rounded.Add, contentDescription = "Increase count")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (uiState.recurrenceError != null) {
                    Text(
                        text = uiState.recurrenceError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = spacing.xs),
                    )
                }

                // Calendar & Color Card
                val selectedCalendar = uiState.calendars.firstOrNull { it.id == uiState.selectedCalendarId }
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showCalendarMenu = true }
                                    .padding(horizontal = spacing.lg, vertical = spacing.md),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Folder,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(modifier = Modifier.width(spacing.md))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Calendar",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = selectedCalendar?.name ?: "Select calendar",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                if (selectedCalendar != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(selectedCalendar.color.accentColor(isDark)),
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = showCalendarMenu,
                                onDismissRequest = { showCalendarMenu = false },
                            ) {
                                uiState.calendars.forEach { cal ->
                                    DropdownMenuItem(
                                        text = { Text(cal.name) },
                                        leadingIcon = {
                                            Box(
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .clip(CircleShape)
                                                    .background(cal.color.accentColor(isDark)),
                                            )
                                        },
                                        onClick = {
                                            onCalendarSelected(cal.id)
                                            showCalendarMenu = false
                                        },
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spacing.lg, vertical = spacing.md),
                        ) {
                            Text(
                                text = "Event color",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(spacing.sm))
                            val effectiveColor = uiState.selectedColor ?: selectedCalendar?.color ?: EventColor.BLUE
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(spacing.md),
                            ) {
                                EventColor.entries.forEach { color ->
                                    val isSelected = effectiveColor == color
                                    val dotColor = color.accentColor(isDark)
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(dotColor)
                                            .then(
                                                if (isSelected) {
                                                    Modifier.border(
                                                        width = 2.dp,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        shape = CircleShape,
                                                    )
                                                } else {
                                                    Modifier
                                                },
                                            )
                                            .clickable(role = Role.RadioButton) {
                                                onColorSelected(color)
                                            }
                                            .semantics {
                                                contentDescription = "${color.displayName} color" +
                                                    if (isSelected) ", selected" else ""
                                            },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.surface,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (uiState.calendarError != null) {
                    Text(
                        text = uiState.calendarError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                OutlinedTextField(
                    value = uiState.location,
                    onValueChange = onLocationChange,
                    label = { Text("Location") },
                    placeholder = { Text("Add location") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Rounded.LocationOn, contentDescription = null)
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = uiState.description,
                    onValueChange = onDescriptionChange,
                    label = { Text("Notes") },
                    placeholder = { Text("Add description or notes") },
                    leadingIcon = {
                        Icon(imageVector = Icons.AutoMirrored.Rounded.Notes, contentDescription = null)
                    },
                    minLines = 3,
                    maxLines = 6,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (uiState.errorMessage != null) {
                    Text(
                        text = uiState.errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                Spacer(modifier = Modifier.height(spacing.lg))
            }
        }
    }

    if (showNotificationRationale) {
        WizhyInfoSheet(
            title = "Enable event reminders",
            onDismiss = { showNotificationRationale = false },
        ) {
            Text(
                text = "Wizhy Calendar needs notification permission to remind you of upcoming events. " +
                    "Without it, reminders will be saved but notifications won't appear.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(spacing.lg))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                OutlinedButton(
                    onClick = { showNotificationRationale = false },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Not now")
                }
                Button(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            showNotificationRationale = false
                        }
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Enable")
                }
            }
        }
    }

    if (uiState.showRecurringEditScopeDialog) {
        AlertDialog(
            onDismissRequest = onDismissRecurringEditScopeDialog,
            title = { Text("Edit recurring event") },
            text = { Text("Which occurrences would you like to update?") },
            confirmButton = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    TextButton(
                        onClick = { onSaveClick(RecurrenceEditScope.ONLY_THIS) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Only this event")
                    }
                    TextButton(
                        onClick = { onSaveClick(RecurrenceEditScope.THIS_AND_FOLLOWING) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("This and following events")
                    }
                    TextButton(
                        onClick = { onSaveClick(RecurrenceEditScope.ALL_EVENTS) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("All events in series")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissRecurringEditScopeDialog) {
                    Text("Cancel")
                }
            },
        )
    }

    activeDateTarget?.let { target ->
        val initialDate = when (target) {
            DateTarget.START -> uiState.startDate
            DateTarget.END -> uiState.endDate
            DateTarget.UNTIL -> uiState.recurrenceUntilDate ?: uiState.startDate.plusMonths(1)
        }
        val initialMillis = initialDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = { activeDateTarget = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                            when (target) {
                                DateTarget.START -> onStartDateSelected(picked)
                                DateTarget.END -> onEndDateSelected(picked)
                                DateTarget.UNTIL -> onRecurrenceUntilDateSelected(picked)
                            }
                        }
                        activeDateTarget = null
                    },
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { activeDateTarget = null }) {
                    Text("Cancel")
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    activeTimeTarget?.let { target ->
        val initialTime = if (target == TimeTarget.START) uiState.startTime else uiState.endTime
        val timePickerState = rememberTimePickerState(
            initialHour = initialTime.hour,
            initialMinute = initialTime.minute,
        )

        AlertDialog(
            onDismissRequest = { activeTimeTarget = null },
            title = {
                Text(if (target == TimeTarget.START) "Start time" else "End time")
            },
            text = {
                TimePicker(state = timePickerState)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val picked = LocalTime.of(timePickerState.hour, timePickerState.minute)
                        if (target == TimeTarget.START) {
                            onStartTimeSelected(picked)
                        } else {
                            onEndTimeSelected(picked)
                        }
                        activeTimeTarget = null
                    },
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { activeTimeTarget = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun DateTimeRow(
    label: String,
    dateText: String,
    timeText: String?,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit,
) {
    val spacing = LocalWizhySpacing.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.lg, vertical = spacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            TextButton(onClick = onDateClick) {
                Text(text = dateText, style = MaterialTheme.typography.titleSmall)
            }
            if (timeText != null) {
                TextButton(onClick = onTimeClick) {
                    Text(text = timeText, style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }
}
