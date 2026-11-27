package `in`.wizhy.calendar.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.model.EventTiming
import `in`.wizhy.calendar.domain.model.WizhyCalendar
import `in`.wizhy.calendar.domain.repository.CalendarRepository
import `in`.wizhy.calendar.domain.repository.EventRepository
import `in`.wizhy.calendar.ui.components.CalendarViewMode
import `in`.wizhy.calendar.ui.navigation.BottomNavTab
import `in`.wizhy.calendar.ui.screens.calendar.MonthEventSummary
import `in`.wizhy.calendar.ui.theme.EventColor
import `in`.wizhy.calendar.ui.theme.ThemeMode
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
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
    val selectedDate: LocalDate = LocalDate.now(),
    val displayedMonth: YearMonth = YearMonth.now(),
    val firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    val eventsByDate: Map<LocalDate, List<MonthEventSummary>> = emptyMap(),
)

/**
 * Holds top-level application shell navigation, calendar navigation, view mode, theme state,
 * and live Room-backed events for the displayed month.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AppShellViewModel(
    private val eventRepository: EventRepository? = null,
    private val calendarRepository: CalendarRepository? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppShellUiState())
    val uiState: StateFlow<AppShellUiState> = _uiState.asStateFlow()

    init {
        observeMonthEvents()
    }

    private fun observeMonthEvents() {
        val eventsRepo = eventRepository ?: return
        val calendarsRepo = calendarRepository ?: return

        viewModelScope.launch {
            calendarsRepo.ensureDefaultCalendar()

            val monthFlow = _uiState
                .map { it.displayedMonth }
                .distinctUntilChanged()

            val eventsFlow = monthFlow.flatMapLatest { month ->
                // Query 1 week before and after the month so leading/trailing grid cells also show indicators
                val rangeStartDate = month.atDay(1).minusDays(7)
                val rangeEndDate = month.atEndOfMonth().plusDays(7)
                val zone = ZoneId.systemDefault()
                val startInstant = rangeStartDate.atStartOfDay(zone).toInstant()
                val endInstant = rangeEndDate.atTime(LocalTime.MAX).atZone(zone).toInstant()

                eventsRepo.observeEventsInRange(
                    startInstant = startInstant,
                    endInstant = endInstant,
                    startDate = rangeStartDate,
                    endDate = rangeEndDate,
                )
            }

            combine(eventsFlow, calendarsRepo.observeCalendars()) { events, calendars ->
                mapEventsToDates(events, calendars)
            }.collect { mapped ->
                _uiState.update { it.copy(eventsByDate = mapped) }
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

    fun setFirstDayOfWeek(day: DayOfWeek) {
        _uiState.update { it.copy(firstDayOfWeek = day) }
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
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AppShellViewModel(eventRepository, calendarRepository) as T
        }
    }
}
