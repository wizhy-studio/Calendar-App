package `in`.wizhy.calendar.ui.main

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import `in`.wizhy.calendar.ui.components.CalendarViewMode
import `in`.wizhy.calendar.ui.navigation.BottomNavTab
import `in`.wizhy.calendar.ui.theme.WizhyCalendarTheme
import `in`.wizhy.calendar.viewmodel.AppShellUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class WizhyAppShellTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun bottomNavigation_displaysAllFourTabs_andSwitchesSelection() {
        var selectedTab = BottomNavTab.CALENDAR

        composeRule.setContent {
            WizhyCalendarTheme {
                WizhyAppShell(
                    uiState = AppShellUiState(selectedTab = selectedTab),
                    onTabSelected = { selectedTab = it },
                    onViewModeChange = {},
                    onDateSelected = {},
                    onPreviousMonth = {},
                    onNextMonth = {},
                    onPreviousWeek = {},
                    onNextWeek = {},
                    onPreviousDay = {},
                    onNextDay = {},
                    onTodayClick = {},
                    onThemeModeChange = {},
                    onNavigate = {},
                )
            }
        }

        composeRule.onNodeWithText("Calendar").assertIsDisplayed()
        composeRule.onNodeWithText("Agenda").assertIsDisplayed()
        composeRule.onNodeWithText("Calendars").assertIsDisplayed()
        composeRule.onNodeWithText("Settings").assertIsDisplayed()

        composeRule.onNodeWithText("Agenda").performClick()
        assertEquals(BottomNavTab.AGENDA, selectedTab)
    }

    @Test
    fun calendarViewModeSelector_switchesToWeekAndDay() {
        var viewMode = CalendarViewMode.MONTH

        composeRule.setContent {
            WizhyCalendarTheme {
                WizhyAppShell(
                    uiState = AppShellUiState(calendarViewMode = viewMode),
                    onTabSelected = {},
                    onViewModeChange = { viewMode = it },
                    onDateSelected = {},
                    onPreviousMonth = {},
                    onNextMonth = {},
                    onPreviousWeek = {},
                    onNextWeek = {},
                    onPreviousDay = {},
                    onNextDay = {},
                    onTodayClick = {},
                    onThemeModeChange = {},
                    onNavigate = {},
                )
            }
        }

        composeRule.onNodeWithText("Week").performClick()
        assertEquals(CalendarViewMode.WEEK, viewMode)

        composeRule.onNodeWithText("Day").performClick()
        assertEquals(CalendarViewMode.DAY, viewMode)

        composeRule.onNodeWithContentDescription("Jump to today").assertIsDisplayed()
    }
}
