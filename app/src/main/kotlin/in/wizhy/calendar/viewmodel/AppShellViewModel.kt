package `in`.wizhy.calendar.viewmodel

import androidx.lifecycle.ViewModel
import `in`.wizhy.calendar.ui.components.CalendarViewMode
import `in`.wizhy.calendar.ui.navigation.BottomNavTab
import `in`.wizhy.calendar.ui.theme.ThemeMode
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AppShellUiState(
    val selectedTab: BottomNavTab = BottomNavTab.CALENDAR,
    val calendarViewMode: CalendarViewMode = CalendarViewMode.MONTH,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val selectedDate: LocalDate = LocalDate.now(),
)

/**
 * Holds top-level application shell navigation, view mode, and theme state.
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

    fun jumpToToday() {
        _uiState.update { it.copy(selectedDate = LocalDate.now()) }
    }
}
