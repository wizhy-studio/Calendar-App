package `in`.wizhy.calendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import `in`.wizhy.calendar.data.preferences.TimeFormatPreference
import `in`.wizhy.calendar.data.provider.DeviceCalendarProvider
import `in`.wizhy.calendar.domain.repository.CalendarRepository
import `in`.wizhy.calendar.domain.repository.EventRepository
import `in`.wizhy.calendar.reminder.ReminderScheduler
import `in`.wizhy.calendar.ui.components.CalendarViewMode
import `in`.wizhy.calendar.ui.main.WizhyAppShell
import `in`.wizhy.calendar.ui.navigation.BottomNavTab
import `in`.wizhy.calendar.ui.screens.event.EventDetailScreen
import `in`.wizhy.calendar.ui.screens.event.EventEditorScreen
import `in`.wizhy.calendar.ui.screens.search.SearchScreen
import `in`.wizhy.calendar.ui.screens.settings.DeviceCalendarScreen
import `in`.wizhy.calendar.ui.screens.settings.ImportExportScreen
import `in`.wizhy.calendar.ui.theme.ThemeMode
import `in`.wizhy.calendar.viewmodel.AppShellUiState
import `in`.wizhy.calendar.viewmodel.CalendarsViewModel
import `in`.wizhy.calendar.viewmodel.DeviceCalendarViewModel
import `in`.wizhy.calendar.viewmodel.EventDetailViewModel
import `in`.wizhy.calendar.viewmodel.EventEditorViewModel
import `in`.wizhy.calendar.viewmodel.SearchViewModel
import java.time.LocalDate

@Composable
fun MainNavigation(
    uiState: AppShellUiState,
    eventRepository: EventRepository,
    calendarRepository: CalendarRepository,
    reminderScheduler: ReminderScheduler,
    deviceCalendarProvider: DeviceCalendarProvider,
    initialEventIdFromNotification: Long? = null,
    openCreateFromWidget: Boolean = false,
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
    onTimeFormatChange: (TimeFormatPreference) -> Unit,
    onWeekStartChange: (java.time.DayOfWeek) -> Unit,
    onDefaultReminderChange: (Int) -> Unit,
) {
    val backStack = rememberNavBackStack(MainShell)
    val context = LocalContext.current

    LaunchedEffect(initialEventIdFromNotification, openCreateFromWidget) {
        if (initialEventIdFromNotification != null && initialEventIdFromNotification > 0L) {
            backStack.add(EventDetailRoute(initialEventIdFromNotification))
        } else if (openCreateFromWidget) {
            backStack.add(EventCreateRoute(LocalDate.now().toString()))
        }
    }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<MainShell> {
                val calendarsVm: CalendarsViewModel = viewModel(
                    factory = CalendarsViewModel.Factory(calendarRepository, eventRepository),
                )
                val calendarsState by calendarsVm.uiState.collectAsStateWithLifecycle()

                WizhyAppShell(
                    uiState = uiState,
                    calendarsUiState = calendarsState,
                    onTabSelected = onTabSelected,
                    onViewModeChange = onViewModeChange,
                    onDateSelected = onDateSelected,
                    onPreviousMonth = onPreviousMonth,
                    onNextMonth = onNextMonth,
                    onPreviousWeek = onPreviousWeek,
                    onNextWeek = onNextWeek,
                    onPreviousDay = onPreviousDay,
                    onNextDay = onNextDay,
                    onTodayClick = onTodayClick,
                    onThemeModeChange = onThemeModeChange,
                    onTimeFormatChange = onTimeFormatChange,
                    onWeekStartChange = onWeekStartChange,
                    onDefaultReminderChange = onDefaultReminderChange,
                    onToggleCalendarVisibility = calendarsVm::toggleVisibility,
                    onCreateCalendar = calendarsVm::createCalendar,
                    onUpdateCalendar = calendarsVm::updateCalendar,
                    onDeleteCalendar = calendarsVm::deleteCalendar,
                    onClearCalendarError = calendarsVm::clearError,
                    onNavigate = { route ->
                        if (route is NavKey) {
                            val enriched = when (route) {
                                is EventDetailRoute -> if (route.occurrenceDateIso == null) {
                                    route.copy(occurrenceDateIso = uiState.selectedDate.toString())
                                } else {
                                    route
                                }
                                else -> route
                            }
                            backStack.add(enriched)
                        }
                    },
                )
            }
            entry<SearchRoute> {
                val searchVm: SearchViewModel = viewModel(
                    factory = SearchViewModel.Factory(eventRepository, calendarRepository),
                )
                val searchState by searchVm.uiState.collectAsStateWithLifecycle()
                SearchScreen(
                    uiState = searchState,
                    onQueryChange = searchVm::onQueryChange,
                    onResultClick = { eventId -> backStack.add(EventDetailRoute(eventId)) },
                    onBackClick = { backStack.removeLastOrNull() },
                )
            }
            entry<EventCreateRoute> { route ->
                val initialDate = route.initialDateIso?.let { LocalDate.parse(it) } ?: LocalDate.now()
                val editorVm: EventEditorViewModel = viewModel(
                    key = "create_${route.initialDateIso}",
                    factory = EventEditorViewModel.Factory(
                        eventRepository = eventRepository,
                        calendarRepository = calendarRepository,
                        reminderScheduler = reminderScheduler,
                        editingEventId = null,
                        initialDate = initialDate,
                    ),
                )
                val editorState by editorVm.uiState.collectAsStateWithLifecycle()
                EventEditorScreen(
                    uiState = editorState,
                    onTitleChange = editorVm::onTitleChange,
                    onDescriptionChange = editorVm::onDescriptionChange,
                    onLocationChange = editorVm::onLocationChange,
                    onAllDayChange = editorVm::onAllDayChange,
                    onStartDateSelected = editorVm::onStartDateSelected,
                    onEndDateSelected = editorVm::onEndDateSelected,
                    onStartTimeSelected = editorVm::onStartTimeSelected,
                    onEndTimeSelected = editorVm::onEndTimeSelected,
                    onCalendarSelected = editorVm::onCalendarSelected,
                    onColorSelected = editorVm::onColorSelected,
                    onToggleReminder = editorVm::onToggleReminder,
                    onClearReminders = editorVm::onClearReminders,
                    onRecurrenceFrequencyChange = editorVm::onRecurrenceFrequencyChange,
                    onRecurrenceIntervalChange = editorVm::onRecurrenceIntervalChange,
                    onToggleRecurrenceDay = editorVm::onToggleRecurrenceDay,
                    onRecurrenceEndTypeChange = editorVm::onRecurrenceEndTypeChange,
                    onRecurrenceUntilDateSelected = editorVm::onRecurrenceUntilDateSelected,
                    onRecurrenceCountChange = editorVm::onRecurrenceCountChange,
                    onDismissRecurringEditScopeDialog = editorVm::dismissRecurringEditScopeDialog,
                    onSaveClick = editorVm::saveEvent,
                    onCancelClick = { backStack.removeLastOrNull() },
                    onEventSaved = { savedId ->
                        backStack.removeLastOrNull()
                        backStack.add(EventDetailRoute(savedId, initialDate.toString()))
                    },
                )
            }
            entry<EventEditRoute> { route ->
                val occDate = route.occurrenceDateIso?.let { LocalDate.parse(it) }
                val editorVm: EventEditorViewModel = viewModel(
                    key = "edit_${route.eventId}_${route.occurrenceDateIso}",
                    factory = EventEditorViewModel.Factory(
                        eventRepository = eventRepository,
                        calendarRepository = calendarRepository,
                        reminderScheduler = reminderScheduler,
                        editingEventId = route.eventId,
                        initialDate = occDate ?: LocalDate.now(),
                        occurrenceDate = occDate,
                    ),
                )
                val editorState by editorVm.uiState.collectAsStateWithLifecycle()
                EventEditorScreen(
                    uiState = editorState,
                    onTitleChange = editorVm::onTitleChange,
                    onDescriptionChange = editorVm::onDescriptionChange,
                    onLocationChange = editorVm::onLocationChange,
                    onAllDayChange = editorVm::onAllDayChange,
                    onStartDateSelected = editorVm::onStartDateSelected,
                    onEndDateSelected = editorVm::onEndDateSelected,
                    onStartTimeSelected = editorVm::onStartTimeSelected,
                    onEndTimeSelected = editorVm::onEndTimeSelected,
                    onCalendarSelected = editorVm::onCalendarSelected,
                    onColorSelected = editorVm::onColorSelected,
                    onToggleReminder = editorVm::onToggleReminder,
                    onClearReminders = editorVm::onClearReminders,
                    onRecurrenceFrequencyChange = editorVm::onRecurrenceFrequencyChange,
                    onRecurrenceIntervalChange = editorVm::onRecurrenceIntervalChange,
                    onToggleRecurrenceDay = editorVm::onToggleRecurrenceDay,
                    onRecurrenceEndTypeChange = editorVm::onRecurrenceEndTypeChange,
                    onRecurrenceUntilDateSelected = editorVm::onRecurrenceUntilDateSelected,
                    onRecurrenceCountChange = editorVm::onRecurrenceCountChange,
                    onDismissRecurringEditScopeDialog = editorVm::dismissRecurringEditScopeDialog,
                    onSaveClick = editorVm::saveEvent,
                    onCancelClick = { backStack.removeLastOrNull() },
                    onEventSaved = { backStack.removeLastOrNull() },
                )
            }
            entry<EventDetailRoute> { route ->
                val occDate = route.occurrenceDateIso?.let { LocalDate.parse(it) }
                val detailVm: EventDetailViewModel = viewModel(
                    key = "detail_${route.eventId}_${route.occurrenceDateIso}",
                    factory = EventDetailViewModel.Factory(
                        eventId = route.eventId,
                        occurrenceDate = occDate,
                        eventRepository = eventRepository,
                        calendarRepository = calendarRepository,
                        reminderScheduler = reminderScheduler,
                    ),
                )
                LaunchedEffect(backStack.lastOrNull()) {
                    if (backStack.lastOrNull() == route) {
                        detailVm.loadEvent()
                    }
                }
                val detailState by detailVm.uiState.collectAsStateWithLifecycle()
                EventDetailScreen(
                    uiState = detailState,
                    onBackClick = { backStack.removeLastOrNull() },
                    onEditClick = { eventId ->
                        backStack.add(EventEditRoute(eventId, route.occurrenceDateIso))
                    },
                    onDeleteConfirm = { scope -> detailVm.deleteEvent(scope) },
                    onDeletedNavigateBack = { backStack.removeLastOrNull() },
                )
            }
            entry<DeviceCalendarRoute> {
                val deviceVm: DeviceCalendarViewModel = viewModel(
                    factory = DeviceCalendarViewModel.Factory(context, deviceCalendarProvider),
                )
                val deviceState by deviceVm.uiState.collectAsStateWithLifecycle()
                DeviceCalendarScreen(
                    uiState = deviceState,
                    onEnableIntegration = deviceVm::setIntegrationEnabled,
                    onToggleDeviceCalendar = deviceVm::toggleDeviceCalendar,
                    onPermissionResult = deviceVm::refresh,
                    onBackClick = { backStack.removeLastOrNull() },
                )
            }
            entry<ImportExportRoute> {
                ImportExportScreen(
                    eventRepository = eventRepository,
                    calendarRepository = calendarRepository,
                    onBackClick = { backStack.removeLastOrNull() },
                )
            }
        },
    )
}
