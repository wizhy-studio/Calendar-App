package `in`.wizhy.calendar.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.calendar.data.preferences.TimeFormatPreference
import `in`.wizhy.calendar.data.preferences.UserPreferences
import `in`.wizhy.calendar.data.preferences.UserPreferencesRepository
import `in`.wizhy.calendar.domain.calendar.AgendaBuilder
import `in`.wizhy.calendar.domain.calendar.AgendaDayGroup
import `in`.wizhy.calendar.domain.calendar.DayTimelineLayout
import `in`.wizhy.calendar.domain.calendar.TimelineLayoutEngine
import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.model.EventTiming
import `in`.wizhy.calendar.domain.model.WizhyCalendar
import `in`.wizhy.calendar.domain.recurrence.RecurrenceExpander
import `in`.wizhy.calendar.domain.repository.CalendarRepository
import `in`.wizhy.calendar.domain.repository.EventRepository
import `in`.wizhy.calendar.ui.components.CalendarViewMode
import `in`.wizhy.calendar.ui.navigation.BottomNavTab
import `in`.wizhy.calendar.ui.screens.calendar.MonthEventSummary
import `in`.wizhy.calendar.ui.theme.EventColor
import `in`.wizhy.calendar.ui.theme.ThemeMode
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppShellUiState(
    val selectedTab: BottomNavTab = BottomNavTab.CALENDAR,
    val calendarViewMode: CalendarViewMode = CalendarViewMode.MONTH,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val timeFormat: TimeFormatPreference = TimeFormatPreference.SYSTEM,
    val defaultReminderMinutes: Int = 15,
    val selectedDate: LocalDate = LocalDate.now(),
    val displayedMonth: YearMonth = YearMonth.now(),
    val firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    val eventsByDate: Map<LocalDate, List<MonthEventSummary>> = emptyMap(),
    val timelineLayoutsByDate: Map<LocalDate, DayTimelineLayout> = emptyMap(),
    val agendaGroups: List<AgendaDayGroup> = emptyList(),
) {
    val userPreferences: UserPreferences
        get() = UserPreferences(
            themeMode = themeMode,
            timeFormat = timeFormat,
            weekStart = firstDayOfWeek,
            defaultReminderMinutes = defaultReminderMinutes,
        )
}

/**
 * Holds top-level application shell navigation, calendar navigation, view mode, theme state,
 * and live Room-backed events (with dynamic recurrence expansion) across Month, Week, Day, and Agenda views.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AppShellViewModel(
    private val eventRepository: EventRepository? = null,
    private val calendarRepository: CalendarRepository? = null,
    private val preferencesRepository: UserPreferencesRepository? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppShellUiState())
    val uiState: StateFlow<AppShellUiState> = _uiState.asStateFlow()

    init {
        observePreferences()
        observeEvents()
    }

    private fun observePreferences() {
        val prefsRepo = preferencesRepository ?: return
        viewModelScope.launch {
            prefsRepo.preferences.collect { prefs ->
                _uiState.update {
                    it.copy(
                        themeMode = prefs.themeMode,
                        timeFormat = prefs.timeFormat,
                        firstDayOfWeek = prefs.weekStart,
                        defaultReminderMinutes = prefs.defaultReminderMinutes,
                    )
                }
            }
        }
    }

    private fun observeEvents() {
        val eventsRepo = eventRepository ?: return
        val calendarsRepo = calendarRepository ?: return

        viewModelScope.launch {
            calendarsRepo.ensureDefaultCalendar()

            val windowFlow = _uiState
                .map { Triple(it.displayedMonth, it.selectedDate, it.firstDayOfWeek) }
                .distinctUntilChanged()

            val eventsFlow = windowFlow.flatMapLatest { (month, selectedDate, firstDayOfWeek) ->
                val today = LocalDate.now()
                val monthStart = month.atDay(1).minusDays(7)
                val monthEnd = month.atEndOfMonth().plusDays(7)
                val weekDates = weekDatesFor(selectedDate, firstDayOfWeek)
                val agendaEnd = today.plusDays(90)

                val rangeStartDate = minOf(monthStart, weekDates.first(), today)
                val rangeEndDate = maxOf(monthEnd, weekDates.last(), agendaEnd)

                val zone = ZoneId.systemDefault()
                val startInstant = rangeStartDate.atStartOfDay(zone).toInstant()
                val endInstant = rangeEndDate.atTime(LocalTime.MAX).atZone(zone).toInstant()

                combine(
                    eventsRepo.observeEventsInRange(
                        startInstant = startInstant,
                        endInstant = endInstant,
                        startDate = rangeStartDate,
                        endDate = rangeEndDate,
                    ),
                    eventsRepo.observeExceptionsByRecurrenceId(),
                ) { events, exceptions ->
                    expandRecurringEvents(
                        events = events,
                        exceptionsByRecurrenceId = exceptions,
                        windowStart = rangeStartDate,
                        windowEnd = rangeEndDate,
                    )
                }
            }

            combine(
                eventsFlow,
                calendarsRepo.observeCalendars(),
                windowFlow,
            ) { events, calendars, (_, selectedDate, firstDayOfWeek) ->
                val today = LocalDate.now()
                val calendarsById = calendars.associateBy { it.id }
                val monthMap = mapEventsToDates(events, calendars)

                val weekDates = weekDatesFor(selectedDate, firstDayOfWeek)
                val timelineDates = (weekDates + selectedDate).distinct()
                val timelineMap = timelineDates.associateWith { date ->
                    TimelineLayoutEngine.buildDayLayout(
                        date = date,
                        events = events,
                        calendarsById = calendarsById,
                    )
                }

                val agenda = AgendaBuilder.buildAgenda(
                    events = events,
                    calendarsById = calendarsById,
                    fromDate = today,
                    toDate = today.plusDays(90),
                )

                Triple(monthMap, timelineMap, agenda)
            }.collect { (monthMap, timelineMap, agenda) ->
                _uiState.update {
                    it.copy(
                        eventsByDate = monthMap,
                        timelineLayoutsByDate = timelineMap,
                        agendaGroups = agenda,
                    )
                }
            }
        }
    }

    fun selectTab(tab: BottomNavTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun setCalendarViewMode(mode: CalendarViewMode) {
        _uiState.update { it.copy(calendarViewMode = mode) }
    }

    fun setThemeMode(mode: ThemeMode) {
        _uiState.update { it.copy(themeMode = mode) }
        preferencesRepository?.let { repo ->
            viewModelScope.launch { repo.setThemeMode(mode) }
        }
    }

    fun setTimeFormat(format: TimeFormatPreference) {
        _uiState.update { it.copy(timeFormat = format) }
        preferencesRepository?.let { repo ->
            viewModelScope.launch { repo.setTimeFormat(format) }
        }
    }

    fun setDefaultReminderMinutes(minutes: Int) {
        _uiState.update { it.copy(defaultReminderMinutes = minutes) }
        preferencesRepository?.let { repo ->
            viewModelScope.launch { repo.setDefaultReminderMinutes(minutes) }
        }
    }

    fun selectDate(date: LocalDate) {
        _uiState.update {
            it.copy(
                selectedDate = date,
                displayedMonth = YearMonth.from(date),
            )
        }
    }

    fun previousMonth() {
        _uiState.update { state ->
            state.copy(displayedMonth = state.displayedMonth.minusMonths(1))
        }
    }

    fun nextMonth() {
        _uiState.update { state ->
            state.copy(displayedMonth = state.displayedMonth.plusMonths(1))
        }
    }

    fun previousWeek() {
        _uiState.update { state ->
            val newDate = state.selectedDate.minusWeeks(1)
            state.copy(
                selectedDate = newDate,
                displayedMonth = YearMonth.from(newDate),
            )
        }
    }

    fun nextWeek() {
        _uiState.update { state ->
            val newDate = state.selectedDate.plusWeeks(1)
            state.copy(
                selectedDate = newDate,
                displayedMonth = YearMonth.from(newDate),
            )
        }
    }

    fun previousDay() {
        _uiState.update { state ->
            val newDate = state.selectedDate.minusDays(1)
            state.copy(
                selectedDate = newDate,
                displayedMonth = YearMonth.from(newDate),
            )
        }
    }

    fun nextDay() {
        _uiState.update { state ->
            val newDate = state.selectedDate.plusDays(1)
            state.copy(
                selectedDate = newDate,
                displayedMonth = YearMonth.from(newDate),
            )
        }
    }

    fun setFirstDayOfWeek(day: DayOfWeek) {
        _uiState.update { it.copy(firstDayOfWeek = day) }
        preferencesRepository?.let { repo ->
            viewModelScope.launch { repo.setWeekStart(day) }
        }
    }

    fun jumpToToday() {
        val today = LocalDate.now()
        _uiState.update {
            it.copy(
                selectedDate = today,
                displayedMonth = YearMonth.from(today),
            )
        }
    }

    companion object {
        private val TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("h:mm a")

        internal fun weekDatesFor(selectedDate: LocalDate, firstDayOfWeek: DayOfWeek): List<LocalDate> {
            val diff = ((selectedDate.dayOfWeek.value - firstDayOfWeek.value) + 7) % 7
            val weekStart = selectedDate.minusDays(diff.toLong())
            return List(7) { offset -> weekStart.plusDays(offset.toLong()) }
        }

        /**
         * Expands recurring events into concrete occurrence [CalendarEvent]s within [windowStart..windowEnd],
         * preserving local wall-clock time across DST transitions.
         */
        internal fun expandRecurringEvents(
            events: List<CalendarEvent>,
            exceptionsByRecurrenceId: Map<Long, Set<LocalDate>>,
            windowStart: LocalDate,
            windowEnd: LocalDate,
            zone: ZoneId = ZoneId.systemDefault(),
        ): List<CalendarEvent> {
            val expanded = mutableListOf<CalendarEvent>()
            for (event in events) {
                val rule = event.recurrenceRule
                if (rule == null) {
                    expanded.add(event)
                    continue
                }

                val exceptions = event.recurrenceId?.let { exceptionsByRecurrenceId[it] }.orEmpty()
                when (val timing = event.timing) {
                    is EventTiming.AllDay -> {
                        val spanDays = ChronoUnit.DAYS.between(timing.startDate, timing.endDate).coerceAtLeast(0L)
                        val dates = RecurrenceExpander.expandDates(
                            rule = rule,
                            startDate = timing.startDate,
                            windowStart = windowStart,
                            windowEnd = windowEnd,
                            exceptions = exceptions,
                        )
                        for (occDate in dates) {
                            expanded.add(
                                event.copy(
                                    timing = EventTiming.AllDay(
                                        startDate = occDate,
                                        endDate = occDate.plusDays(spanDays),
                                    ),
                                    originalInstanceDate = occDate,
                                ),
                            )
                        }
                    }

                    is EventTiming.Timed -> {
                        val startLdt = LocalDateTime.ofInstant(timing.start, zone)
                        val duration = Duration.between(timing.start, timing.end)
                        val startLocalTime = startLdt.toLocalTime()
                        val dates = RecurrenceExpander.expandDates(
                            rule = rule,
                            startDate = startLdt.toLocalDate(),
                            windowStart = windowStart,
                            windowEnd = windowEnd,
                            exceptions = exceptions,
                        )
                        for (occDate in dates) {
                            val occStart = LocalDateTime.of(occDate, startLocalTime).atZone(zone).toInstant()
                            val occEnd = occStart.plus(duration)
                            expanded.add(
                                event.copy(
                                    timing = EventTiming.Timed(start = occStart, end = occEnd),
                                    originalInstanceDate = occDate,
                                ),
                            )
                        }
                    }
                }
            }
            return expanded
        }

        internal fun mapEventsToDates(
            events: List<CalendarEvent>,
            calendars: List<WizhyCalendar>,
            zone: ZoneId = ZoneId.systemDefault(),
        ): Map<LocalDate, List<MonthEventSummary>> {
            val calendarMap = calendars.associateBy { it.id }
            val result = linkedMapOf<LocalDate, MutableList<MonthEventSummary>>()

            for (event in events) {
                val calendar = calendarMap[event.calendarId]
                if (calendar != null && !calendar.isVisible) continue

                val color = event.colorOverride ?: calendar?.color ?: EventColor.BLUE
                when (val timing = event.timing) {
                    is EventTiming.AllDay -> {
                        val summary = MonthEventSummary(
                            id = event.id,
                            title = event.title,
                            timeLabel = "All day",
                            color = color,
                            isAllDay = true,
                        )
                        var current = timing.startDate
                        while (!current.isAfter(timing.endDate)) {
                            result.getOrPut(current) { mutableListOf() }.add(summary)
                            current = current.plusDays(1)
                        }
                    }

                    is EventTiming.Timed -> {
                        val startLdt = LocalDateTime.ofInstant(timing.start, zone)
                        val endLdt = LocalDateTime.ofInstant(timing.end, zone)
                        val startDate = startLdt.toLocalDate()
                        val endDate = endLdt.toLocalDate()
                        val timeLabel = "${startLdt.format(TIME_FORMATTER)} – ${endLdt.format(TIME_FORMATTER)}"
                        val summary = MonthEventSummary(
                            id = event.id,
                            title = event.title,
                            timeLabel = timeLabel,
                            color = color,
                            isAllDay = false,
                        )
                        var current = startDate
                        while (!current.isAfter(endDate)) {
                            result.getOrPut(current) { mutableListOf() }.add(summary)
                            current = current.plusDays(1)
                        }
                    }
                }
            }
            return result
        }
    }

    class Factory(
        private val eventRepository: EventRepository,
        private val calendarRepository: CalendarRepository,
        private val preferencesRepository: UserPreferencesRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AppShellViewModel(eventRepository, calendarRepository, preferencesRepository) as T
        }
    }
}
