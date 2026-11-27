package `in`.wizhy.calendar.ui.screens.calendar

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import `in`.wizhy.calendar.ui.theme.EventColor
import `in`.wizhy.calendar.ui.theme.WizhyCalendarTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MonthCalendarViewTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun monthCalendar_displaysLeapDay_andSelectedDayEvents() {
        val selected = LocalDate.of(2024, 2, 29)
        val events = mapOf(
            selected to listOf(
                MonthEventSummary(
                    id = 1L,
                    title = "Leap Day Review",
                    timeLabel = "10:00 AM - 11:00 AM",
                    color = EventColor.BLUE,
                ),
            ),
        )

        composeRule.setContent {
            WizhyCalendarTheme {
                MonthCalendarView(
                    displayedMonth = YearMonth.of(2024, 2),
                    selectedDate = selected,
                    firstDayOfWeek = DayOfWeek.MONDAY,
                    eventsByDate = events,
                    onDateSelected = {},
                    onPreviousMonth = {},
                    onNextMonth = {},
                    onCreateEventClick = {},
                    today = selected,
                )
            }
        }

        composeRule.onNodeWithText("February 2024").assertIsDisplayed()
        composeRule.onNodeWithText("29").assertIsDisplayed()
        composeRule.onNodeWithText("Leap Day Review").assertIsDisplayed()
    }

    @Test
    fun monthCalendar_navigatesPreviousAndNextMonth_andSelectsDate() {
        var prevCalled = false
        var nextCalled = false
        var pickedDate: LocalDate? = null

        composeRule.setContent {
            WizhyCalendarTheme {
                MonthCalendarView(
                    displayedMonth = YearMonth.of(2026, 11),
                    selectedDate = LocalDate.of(2026, 11, 28),
                    firstDayOfWeek = DayOfWeek.MONDAY,
                    eventsByDate = emptyMap(),
                    onDateSelected = { pickedDate = it },
                    onPreviousMonth = { prevCalled = true },
                    onNextMonth = { nextCalled = true },
                    onCreateEventClick = {},
                    today = LocalDate.of(2026, 11, 28),
                )
            }
        }

        composeRule.onNodeWithContentDescription("Previous month").performClick()
        assertTrue(prevCalled)

        composeRule.onNodeWithContentDescription("Next month").performClick()
        assertTrue(nextCalled)

        composeRule.onNodeWithText("15").performClick()
        assertEquals(LocalDate.of(2026, 11, 15), pickedDate)
    }
}
