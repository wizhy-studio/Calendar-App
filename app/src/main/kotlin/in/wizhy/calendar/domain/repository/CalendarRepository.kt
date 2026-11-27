package `in`.wizhy.calendar.domain.repository

import `in`.wizhy.calendar.domain.model.WizhyCalendar
import kotlinx.coroutines.flow.Flow

interface CalendarRepository {
    fun observeCalendars(): Flow<List<WizhyCalendar>>
    suspend fun ensureDefaultCalendar(): WizhyCalendar
    suspend fun getCalendarById(id: Long): WizhyCalendar?
    suspend fun createCalendar(calendar: WizhyCalendar): Long
    suspend fun updateCalendar(calendar: WizhyCalendar)
    suspend fun deleteCalendar(id: Long)
}
