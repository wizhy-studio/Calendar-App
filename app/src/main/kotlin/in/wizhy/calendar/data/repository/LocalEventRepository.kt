package `in`.wizhy.calendar.data.repository

import `in`.wizhy.calendar.data.local.dao.EventDao
import `in`.wizhy.calendar.data.local.mapper.toDomain
import `in`.wizhy.calendar.data.local.mapper.toEntity
import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.repository.EventRepository
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocalEventRepository(
    private val eventDao: EventDao,
) : EventRepository {

    override fun observeEventsInRange(
        startInstant: Instant,
        endInstant: Instant,
        startDate: LocalDate,
        endDate: LocalDate,
    ): Flow<List<CalendarEvent>> {
        return eventDao.observeEventsInRange(
            startMillis = startInstant.toEpochMilli(),
            endMillis = endInstant.toEpochMilli(),
            startIsoDate = startDate.toString(),
            endIsoDate = endDate.toString(),
        ).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getEventById(id: Long): CalendarEvent? {
        return eventDao.getEventById(id)?.toDomain()
    }

    override suspend fun createEvent(event: CalendarEvent): Long {
        return eventDao.insertEvent(event.toEntity(nowMillis = System.currentTimeMillis()))
    }

    override suspend fun updateEvent(event: CalendarEvent) {
        eventDao.updateEvent(event.toEntity(nowMillis = System.currentTimeMillis()))
    }

    override suspend fun deleteEvent(id: Long) {
        eventDao.deleteEventById(id)
    }
}
