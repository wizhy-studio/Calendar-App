package `in`.wizhy.calendar.domain.model

import `in`.wizhy.calendar.ui.theme.EventColor

data class WizhyCalendar(
    val id: Long,
    val name: String,
    val color: EventColor,
    val isVisible: Boolean,
    val isDefault: Boolean,
    val sortOrder: Int = 0,
)
