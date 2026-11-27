package `in`.wizhy.calendar.ui.main

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import `in`.wizhy.calendar.DeviceCalendarRoute
import `in`.wizhy.calendar.EventCreateRoute
import `in`.wizhy.calendar.EventDetailRoute
import `in`.wizhy.calendar.ImportExportRoute
import `in`.wizhy.calendar.SearchRoute
import `in`.wizhy.calendar.data.preferences.TimeFormatPreference
import `in`.wizhy.calendar.domain.model.WizhyCalendar
import `in`.wizhy.calendar.ui.components.CalendarViewMode
import `in`.wizhy.calendar.ui.components.WizhyCalendarTopBar
import `in`.wizhy.calendar.ui.components.WizhySectionTopBar
import `in`.wizhy.calendar.ui.navigation.BottomNavTab
import `in`.wizhy.calendar.ui.screens.CalendarShellScreen
import `in`.wizhy.calendar.ui.screens.agenda.AgendaScreen
import `in`.wizhy.calendar.ui.screens.calendars.CalendarsScreen
import `in`.wizhy.calendar.ui.screens.settings.SettingsScreen
import `in`.wizhy.calendar.ui.theme.EventColor
import `in`.wizhy.calendar.ui.theme.ThemeMode
import `in`.wizhy.calendar.viewmodel.AppShellUiState
import `in`.wizhy.calendar.viewmodel.CalendarsUiState
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch

/**
 * Main responsive application shell hosting the four top-level tabs,
 * adaptive navigation (bottom NavigationBar on compact widths, NavigationRail on ≥600dp),
 * top app bar, and primary event-creation FAB.
 */
@Composable
fun WizhyAppShell(
    uiState: AppShellUiState,
    calendarsUiState: CalendarsUiState = CalendarsUiState(),
    onTabSelected: (BottomNavTab) -> Unit,
    onViewModeChange: (CalendarViewMode) -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onTodayClick: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onTimeFormatChange: (TimeFormatPreference) -> Unit = {},
    onWeekStartChange: (java.time.DayOfWeek) -> Unit = {},
    onDefaultReminderChange: (Int) -> Unit = {},
    onToggleCalendarVisibility: (WizhyCalendar) -> Unit = {},
    onCreateCalendar: (String, EventColor) -> Unit = { _, _ -> },
    onUpdateCalendar: (WizhyCalendar, String, EventColor) -> Unit = { _, _, _ -> },
    onDeleteCalendar: (WizhyCalendar) -> Unit = {},
    onClearCalendarError: () -> Unit = {},
    onNavigate: (Any) -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val monthYearTitle = remember(uiState.displayedMonth) {
        uiState.displayedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavigationRail) {
                WizhyNavigationRail(
                    selectedTab = uiState.selectedTab,
                    onTabSelected = onTabSelected,
                )
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    when (uiState.selectedTab) {
                        BottomNavTab.CALENDAR -> WizhyCalendarTopBar(
                            title = monthYearTitle,
                            viewMode = uiState.calendarViewMode,
                            onViewModeChange = onViewModeChange,
                            onTodayClick = {
                                onTodayClick()
                                scope.launch {
                                    snackbarHostState.showSnackbar("Jumped to today")
                                }
                            },
                            onSearchClick = { onNavigate(SearchRoute) },
                        )

                        BottomNavTab.AGENDA -> WizhySectionTopBar(
                            title = "Agenda",
                            actions = {
                                IconButton(onClick = { onNavigate(SearchRoute) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = "Search events",
                                    )
                                }
                            },
                        )

                        BottomNavTab.CALENDARS -> WizhySectionTopBar(title = "Calendars")
                        BottomNavTab.SETTINGS -> WizhySectionTopBar(title = "Settings")
                    }
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        WizhyBottomNavigationBar(
                            selectedTab = uiState.selectedTab,
                            onTabSelected = onTabSelected,
                        )
                    }
                },
                floatingActionButton = {
                    if (uiState.selectedTab == BottomNavTab.CALENDAR ||
                        uiState.selectedTab == BottomNavTab.AGENDA
                    ) {
                        ExtendedFloatingActionButton(
                            onClick = {
                                onNavigate(EventCreateRoute(initialDateIso = uiState.selectedDate.toString()))
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                )
                            },
                            text = { Text("New event") },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            shape = MaterialTheme.shapes.extraLarge,
                        )
                    }
                },
            ) { innerPadding ->
                val contentModifier = Modifier.padding(innerPadding)
                when (uiState.selectedTab) {
                    BottomNavTab.CALENDAR -> CalendarShellScreen(
                        viewMode = uiState.calendarViewMode,
                        displayedMonth = uiState.displayedMonth,
                        selectedDate = uiState.selectedDate,
                        firstDayOfWeek = uiState.firstDayOfWeek,
                        eventsByDate = uiState.eventsByDate,
                        timelineLayoutsByDate = uiState.timelineLayoutsByDate,
                        onViewModeChange = onViewModeChange,
                        onDateSelected = onDateSelected,
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth,
                        onPreviousWeek = onPreviousWeek,
                        onNextWeek = onNextWeek,
                        onPreviousDay = onPreviousDay,
                        onNextDay = onNextDay,
                        onEventClick = { eventId -> onNavigate(EventDetailRoute(eventId)) },
                        onCreateEventClick = {
                            onNavigate(EventCreateRoute(initialDateIso = uiState.selectedDate.toString()))
                        },
                        modifier = contentModifier,
                    )

                    BottomNavTab.AGENDA -> AgendaScreen(
                        agendaGroups = uiState.agendaGroups,
                        onEventClick = { eventId -> onNavigate(EventDetailRoute(eventId)) },
                        onCreateEventClick = {
                            onNavigate(EventCreateRoute(initialDateIso = uiState.selectedDate.toString()))
                        },
                        modifier = contentModifier,
                    )

                    BottomNavTab.CALENDARS -> CalendarsScreen(
                        uiState = calendarsUiState,
                        onToggleVisibility = onToggleCalendarVisibility,
                        onCreateCalendar = onCreateCalendar,
                        onUpdateCalendar = onUpdateCalendar,
                        onDeleteCalendar = onDeleteCalendar,
                        onOpenDeviceIntegration = { onNavigate(DeviceCalendarRoute) },
                        onClearError = onClearCalendarError,
                        modifier = contentModifier,
                    )

                    BottomNavTab.SETTINGS -> SettingsScreen(
                        preferences = uiState.userPreferences,
                        onThemeModeChange = onThemeModeChange,
                        onTimeFormatChange = onTimeFormatChange,
                        onWeekStartChange = onWeekStartChange,
                        onDefaultReminderChange = onDefaultReminderChange,
                        onOpenDeviceIntegration = { onNavigate(DeviceCalendarRoute) },
                        onOpenImportExport = { onNavigate(ImportExportRoute) },
                        modifier = contentModifier,
                    )
                }
            }
        }
    }
}

@Composable
private fun WizhyBottomNavigationBar(
    selectedTab: BottomNavTab,
    onTabSelected: (BottomNavTab) -> Unit,
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
    ) {
        BottomNavTab.entries.forEach { tab ->
            val selected = selectedTab == tab
            NavigationBarItem(
                selected = selected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}

@Composable
private fun WizhyNavigationRail(
    selectedTab: BottomNavTab,
    onTabSelected: (BottomNavTab) -> Unit,
) {
    NavigationRail(
        modifier = Modifier.fillMaxHeight(),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        BottomNavTab.entries.forEach { tab ->
            val selected = selectedTab == tab
            NavigationRailItem(
                selected = selected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}
