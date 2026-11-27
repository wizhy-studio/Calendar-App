package `in`.wizhy.calendar.data.repository

import `in`.wizhy.calendar.data.local.dao.CalendarDao
import `in`.wizhy.calendar.data.local.entity.CalendarEntity
import `in`.wizhy.calendar.data.local.mapper.toDomain
import `in`.wizhy.calendar.data.local.mapper.toEntity
import `in`.wizhy.calendar.domain.model.WizhyCalendar
import `in`.wizhy.calendar.domain.repository.CalendarRepository
import `in`.wizhy.calendar.ui.theme.EventColor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocalCalendarRepository(
    private val calendarDao: CalendarDao,
) : CalendarRepository {

    override fun observeCalendars(): Flow<List<WizhyCalendar>> {
        return calendarDao.observeCalendars().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun ensureDefaultCalendar(): WizhyCalendar {
        val existing = calendarDao.getDefaultCalendar() ?: calendarDao.getAllCalendars().firstOrNull()
        if (existing != null) {
            return existing.toDomain()
        }
        val now = System.currentTimeMillis()
        val id = calendarDao.insertCalendar(
            CalendarEntity(
                name = "Personal",
                colorKey = EventColor.BLUE.name,
                isVisible = true,
                isDefault = true,
                sortOrder = 0,
                createdAt = now,
            ),
        )
        return calendarDao.getCalendarById(id)!!.toDomain()
    }

    override suspend fun getCalendarById(id: Long): WizhyCalendar? {
        return calendarDao.getCalendarById(id)?.toDomain()
    }

    override suspend fun createCalendar(calendar: WizhyCalendar): Long {
        return calendarDao.insertCalendar(calendar.toEntity(System.currentTimeMillis()))
    }

    override suspend fun updateCalendar(calendar: WizhyCalendar) {
        val existing = calendarDao.getCalendarById(calendar.id) ?: return
        calendarDao.updateCalendar(calendar.toEntity(createdAt = existing.createdAt))
    }

    override suspend fun deleteCalendar(id: Long) {
        calendarDao.deleteCalendarById(id)
    }
}
