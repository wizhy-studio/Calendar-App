package `in`.wizhy.calendar.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CalendarViewDay
import androidx.compose.material.icons.rounded.CalendarViewWeek
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.ImportExport
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import `in`.wizhy.calendar.ui.components.CalendarViewMode
import `in`.wizhy.calendar.ui.components.CalendarViewSegmentedSelector
import `in`.wizhy.calendar.ui.components.WizhyEmptyState
import `in`.wizhy.calendar.ui.components.WizhyInfoSheet
import `in`.wizhy.calendar.ui.components.WizhySectionTopBar
import `in`.wizhy.calendar.domain.calendar.DayTimelineLayout
import `in`.wizhy.calendar.ui.screens.calendar.DayCalendarView
import `in`.wizhy.calendar.ui.screens.calendar.MonthCalendarView
import `in`.wizhy.calendar.ui.screens.calendar.MonthEventSummary
import `in`.wizhy.calendar.ui.screens.calendar.WeekCalendarView
import `in`.wizhy.calendar.ui.theme.LocalWizhySpacing
import `in`.wizhy.calendar.ui.theme.ThemeMode
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun CalendarShellScreen(
    viewMode: CalendarViewMode,
    displayedMonth: YearMonth,
    selectedDate: LocalDate,
    firstDayOfWeek: DayOfWeek,
    eventsByDate: Map<LocalDate, List<MonthEventSummary>>,
    timelineLayoutsByDate: Map<LocalDate, DayTimelineLayout>,
    onViewModeChange: (CalendarViewMode) -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onEventClick: (Long) -> Unit,
    onCreateEventClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalWizhySpacing.current

    Column(
        modifier = modifier
            .fillMaxSize(),
    ) {
        CalendarViewSegmentedSelector(
            viewMode = viewMode,
            onViewModeChange = onViewModeChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.screen, vertical = spacing.xs),
        )

        Crossfade(
            targetState = viewMode,
            animationSpec = tween(durationMillis = 250),
            label = "calendar_view_mode_crossfade",
        ) { mode ->
            when (mode) {
                CalendarViewMode.MONTH -> MonthCalendarView(
                    displayedMonth = displayedMonth,
                    selectedDate = selectedDate,
                    firstDayOfWeek = firstDayOfWeek,
                    eventsByDate = eventsByDate,
                    onDateSelected = onDateSelected,
                    onPreviousMonth = onPreviousMonth,
                    onNextMonth = onNextMonth,
                    onEventClick = onEventClick,
                    onCreateEventClick = onCreateEventClick,
                )

                CalendarViewMode.WEEK -> WeekCalendarView(
                    selectedDate = selectedDate,
                    firstDayOfWeek = firstDayOfWeek,
                    dayLayouts = timelineLayoutsByDate,
                    onDateSelected = onDateSelected,
                    onPreviousWeek = onPreviousWeek,
                    onNextWeek = onNextWeek,
                    onEventClick = onEventClick,
                )

                CalendarViewMode.DAY -> DayCalendarView(
                    selectedDate = selectedDate,
                    dayLayout = timelineLayoutsByDate[selectedDate] ?: DayTimelineLayout(
                        date = selectedDate,
                        allDayEvents = emptyList(),
                        timedEvents = emptyList(),
                    ),
                    onPreviousDay = onPreviousDay,
                    onNextDay = onNextDay,
                    onEventClick = onEventClick,
                )
            }
        }
    }
}

@Composable
fun AgendaShellScreen(
    onCreateEventClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    WizhyEmptyState(
        icon = Icons.Rounded.ViewAgenda,
        title = "Nothing scheduled",
        subtitle = "Tap + to create your first event. Chronological agenda arrives in Phase 5.",
        actionLabel = "Create event",
        onActionClick = onCreateEventClick,
        modifier = modifier,
    )
}

@Composable
fun CalendarsShellScreen(
    onOpenDeviceIntegration: () -> Unit,
    modifier: Modifier = Modifier,
) {
    WizhyEmptyState(
        icon = Icons.Rounded.Folder,
        title = "Local & device calendars",
        subtitle = "Create, color-code, and toggle local or device calendars starting in Phase 7.",
        actionLabel = "Device calendar info",
        onActionClick = onOpenDeviceIntegration,
        modifier = modifier,
    )
}

@Composable
fun SettingsShellScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onOpenDeviceIntegration: () -> Unit,
    onOpenImportExport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalWizhySpacing.current
    var showThemeSheet by remember { mutableStateOf(false) }
    var showAboutSheet by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.screen, vertical = spacing.sm),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        SettingsGroupCard(title = "Appearance") {
            SettingsRow(
                icon = Icons.Rounded.Palette,
                title = "Theme",
                subtitle = themeMode.label,
                onClick = { showThemeSheet = true },
            )
        }

        SettingsGroupCard(title = "Calendars & Data") {
            SettingsRow(
                icon = Icons.Rounded.PhoneAndroid,
                title = "Device calendar integration",
                subtitle = "Optional Android Calendar Provider sync (Phase 7)",
                onClick = onOpenDeviceIntegration,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SettingsRow(
                icon = Icons.Rounded.ImportExport,
                title = "Import & export (.ics)",
                subtitle = "iCalendar backup and restore (Phase 8)",
                onClick = onOpenImportExport,
            )
        }

        SettingsGroupCard(title = "About") {
            SettingsRow(
                icon = Icons.Rounded.Info,
                title = "Wizhy Calendar",
                subtitle = "Version 1.0.0 • Offline-first • Wizhy Studio",
                onClick = { showAboutSheet = true },
            )
        }
    }

    if (showThemeSheet) {
        WizhyInfoSheet(
            title = "Choose theme",
            onDismiss = { showThemeSheet = false },
        ) {
            ThemeMode.entries.forEach { mode ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clickable(role = Role.RadioButton) {
                            onThemeModeChange(mode)
                            showThemeSheet = false
                        }
                        .padding(horizontal = spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = themeMode == mode,
                        onClick = null,
                    )
                    Spacer(modifier = Modifier.width(spacing.md))
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }

    if (showAboutSheet) {
        WizhyInfoSheet(
            title = "About Wizhy Calendar",
            onDismiss = { showAboutSheet = false },
        ) {
            Text(
                text = "Wizhy Calendar is an offline-first native Android calendar built by Wizhy Studio. " +
                    "All personal event data stays on your device with no mandatory account, no ads, and no tracking.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    content: @Composable () -> Unit,
) {
    val spacing = LocalWizhySpacing.current
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = spacing.xs, bottom = spacing.xs),
        )
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
            shape = MaterialTheme.shapes.medium,
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val spacing = LocalWizhySpacing.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = spacing.lg, vertical = spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.width(spacing.lg))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun SearchShellScreen(
    onBackClick: () -> Unit,
) {
    val spacing = LocalWizhySpacing.current
    var query by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            WizhySectionTopBar(
                title = "Search",
                onBackClick = onBackClick,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = spacing.screen),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search title, notes, or location") },
                leadingIcon = {
                    Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            )
            WizhyEmptyState(
                icon = Icons.Rounded.Search,
                title = if (query.isBlank()) "Search offline events" else "No results found",
                subtitle = if (query.isBlank()) {
                    "Full offline event search arrives in Phase 7."
                } else {
                    "No matching events for \"$query\" yet."
                },
            )
        }
    }
}

@Composable
fun EventCreateShellScreen(
    onBackClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            WizhySectionTopBar(
                title = "New event",
                onBackClick = onBackClick,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        WizhyEmptyState(
            icon = Icons.Rounded.Event,
            title = "Event editor",
            subtitle = "Full event creation, validation, and local Room persistence arrive in Phase 4.",
            actionLabel = "Go back",
            onActionClick = onBackClick,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

@Composable
fun DeviceCalendarShellScreen(
    onBackClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            WizhySectionTopBar(
                title = "Device calendars",
                onBackClick = onBackClick,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        WizhyEmptyState(
            icon = Icons.Rounded.PhoneAndroid,
            title = "Device calendar integration",
            subtitle = "Optional Android Calendar Provider sync and contextual permission flow arrive in Phase 7.",
            actionLabel = "Go back",
            onActionClick = onBackClick,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

@Composable
fun ImportExportShellScreen(
    onBackClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            WizhySectionTopBar(
                title = "Import & export",
                onBackClick = onBackClick,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        WizhyEmptyState(
            icon = Icons.Rounded.ImportExport,
            title = "iCalendar (.ics) import & export",
            subtitle = "Storage Access Framework .ics import/export arrives in Phase 8.",
            actionLabel = "Go back",
            onActionClick = onBackClick,
            modifier = Modifier.padding(innerPadding),
        )
    }
}
