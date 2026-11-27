package `in`.wizhy.calendar.viewmodel

import `in`.wizhy.calendar.ui.components.CalendarViewMode
import `in`.wizhy.calendar.ui.navigation.BottomNavTab
import `in`.wizhy.calendar.ui.theme.EventColor
import `in`.wizhy.calendar.ui.theme.ThemeMode
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class AppShellViewModelTest {

    @Test
    fun `initial state defaults to Calendar tab, Month view, System theme`() {
        val viewModel = AppShellViewModel()
        val state = viewModel.uiState.value

        assertEquals(BottomNavTab.CALENDAR, state.selectedTab)
        assertEquals(CalendarViewMode.MONTH, state.calendarViewMode)
        assertEquals(ThemeMode.SYSTEM, state.themeMode)
        assertEquals(LocalDate.now(), state.selectedDate)
    }

    @Test
    fun `selectTab updates selectedTab`() {
        val viewModel = AppShellViewModel()
        viewModel.selectTab(BottomNavTab.AGENDA)
        assertEquals(BottomNavTab.AGENDA, viewModel.uiState.value.selectedTab)

        viewModel.selectTab(BottomNavTab.SETTINGS)
        assertEquals(BottomNavTab.SETTINGS, viewModel.uiState.value.selectedTab)
    }

    @Test
    fun `setCalendarViewMode switches between Month, Week, and Day`() {
        val viewModel = AppShellViewModel()
        viewModel.setCalendarViewMode(CalendarViewMode.WEEK)
        assertEquals(CalendarViewMode.WEEK, viewModel.uiState.value.calendarViewMode)

        viewModel.setCalendarViewMode(CalendarViewMode.DAY)
        assertEquals(CalendarViewMode.DAY, viewModel.uiState.value.calendarViewMode)
    }

    @Test
    fun `setThemeMode updates themeMode`() {
        val viewModel = AppShellViewModel()
        viewModel.setThemeMode(ThemeMode.DARK)
        assertEquals(ThemeMode.DARK, viewModel.uiState.value.themeMode)

        viewModel.setThemeMode(ThemeMode.LIGHT)
        assertEquals(ThemeMode.LIGHT, viewModel.uiState.value.themeMode)
    }

    @Test
    fun `all six event colors have distinct light and dark chip tokens`() {
        assertEquals(6, EventColor.entries.size)
        EventColor.entries.forEach { color ->
            assertNotEquals(color.chipColor(isDark = false), color.chipColor(isDark = true))
            assertNotEquals(color.accentColor(isDark = false), color.accentColor(isDark = true))
        }
    }

    @Test
    fun `previousMonth and nextMonth navigate across year boundaries`() {
        val viewModel = AppShellViewModel()
        viewModel.selectDate(LocalDate.of(2026, 1, 15))
        assertEquals(YearMonth.of(2026, 1), viewModel.uiState.value.displayedMonth)

        viewModel.previousMonth()
        assertEquals(YearMonth.of(2025, 12), viewModel.uiState.value.displayedMonth)

        viewModel.nextMonth()
        assertEquals(YearMonth.of(2026, 1), viewModel.uiState.value.displayedMonth)
    }

    @Test
    fun `selectDate updates both selectedDate and displayedMonth`() {
        val viewModel = AppShellViewModel()
        val target = LocalDate.of(2024, 2, 29)
        viewModel.selectDate(target)

        assertEquals(target, viewModel.uiState.value.selectedDate)
        assertEquals(YearMonth.of(2024, 2), viewModel.uiState.value.displayedMonth)
    }

    @Test
    fun `jumpToToday resets selectedDate and displayedMonth to today`() {
        val viewModel = AppShellViewModel()
        viewModel.selectDate(LocalDate.of(2024, 2, 29))
        viewModel.jumpToToday()

        val today = LocalDate.now()
        assertEquals(today, viewModel.uiState.value.selectedDate)
        assertEquals(YearMonth.from(today), viewModel.uiState.value.displayedMonth)
    }

    @Test
    fun `setFirstDayOfWeek updates week start preference`() {
        val viewModel = AppShellViewModel()
        viewModel.setFirstDayOfWeek(DayOfWeek.SUNDAY)
        assertEquals(DayOfWeek.SUNDAY, viewModel.uiState.value.firstDayOfWeek)
    }
}
