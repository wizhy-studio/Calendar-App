package `in`.wizhy.calendar.ui.screens.calendar

import `in`.wizhy.calendar.ui.theme.EventColor

/**
 * Lightweight UI summary of an event for month grid dot indicators and selected-day lists.
 */
data class MonthEventSummary(
    val id: Long,
    val title: String,
    val timeLabel: String,
    val color: EventColor,
    val isAllDay: Boolean = false,
)
