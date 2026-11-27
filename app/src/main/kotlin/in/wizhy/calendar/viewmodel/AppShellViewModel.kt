package `in`.wizhy.calendar.viewmodel

import androidx.lifecycle.ViewModel
import `in`.wizhy.calendar.ui.components.CalendarViewMode
import `in`.wizhy.calendar.ui.navigation.BottomNavTab
import `in`.wizhy.calendar.ui.screens.calendar.MonthEventSummary
import `in`.wizhy.calendar.ui.theme.ThemeMode
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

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
 * Holds top-level application shell navigation, calendar navigation, view mode, and theme state.
 */
class AppShellViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AppShellUiState())
    val uiState: StateFlow<AppShellUiState> = _uiState.asStateFlow()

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
}
