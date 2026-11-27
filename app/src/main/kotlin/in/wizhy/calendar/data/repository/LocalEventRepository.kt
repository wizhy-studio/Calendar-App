package `in`.wizhy.calendar.data.repository

import androidx.room.withTransaction
import `in`.wizhy.calendar.data.local.dao.EventDao
import `in`.wizhy.calendar.data.local.dao.RecurrenceExceptionDao
import `in`.wizhy.calendar.data.local.dao.RecurrenceRuleDao
import `in`.wizhy.calendar.data.local.dao.ReminderDao
import `in`.wizhy.calendar.data.local.db.WizhyCalendarDatabase
import `in`.wizhy.calendar.data.local.entity.RecurrenceExceptionEntity
import `in`.wizhy.calendar.data.local.entity.ReminderEntity
import `in`.wizhy.calendar.data.local.mapper.toDomain
import `in`.wizhy.calendar.data.local.mapper.toEntity
import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.model.EventSource
import `in`.wizhy.calendar.domain.model.EventTiming
import `in`.wizhy.calendar.domain.recurrence.RecurrenceEditScope
import `in`.wizhy.calendar.domain.recurrence.RecurrenceEndType
import `in`.wizhy.calendar.domain.repository.EventRepository
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class LocalEventRepository(
    private val database: WizhyCalendarDatabase,
    private val eventDao: EventDao = database.eventDao(),
    private val recurrenceRuleDao: RecurrenceRuleDao = database.recurrenceRuleDao(),
    private val recurrenceExceptionDao: RecurrenceExceptionDao = database.recurrenceExceptionDao(),
    private val reminderDao: ReminderDao = database.reminderDao(),
    private val onEventsChanged: () -> Unit = {},
) : EventRepository {

    override fun observeEventsInRange(
        startInstant: Instant,
        endInstant: Instant,
        startDate: LocalDate,
        endDate: LocalDate,
    ): Flow<List<CalendarEvent>> {
        return combine(
            eventDao.observeEventsInRange(
                startMillis = startInstant.toEpochMilli(),
                endMillis = endInstant.toEpochMilli(),
                startIsoDate = startDate.toString(),
                endIsoDate = endDate.toString(),
            ),
            recurrenceRuleDao.observeAllRules(),
        ) { eventEntities, ruleEntities ->
            val rulesByEventId = ruleEntities.associateBy { it.eventId }
            eventEntities.map { entity ->
                val rule = rulesByEventId[entity.id]?.toDomain()
                entity.toDomain(recurrenceRule = rule)
            }
        }
    }

    override fun observeExceptionsByRecurrenceId(): Flow<Map<Long, Set<LocalDate>>> {
        return recurrenceExceptionDao.observeAllExceptions().map { list ->
            list.groupBy { it.recurrenceId }
                .mapValues { (_, items) ->
                    items.mapNotNull { runCatching { LocalDate.parse(it.instanceKey) }.getOrNull() }
                        .toSet()
                }
        }
    }

    override suspend fun getEventById(id: Long): CalendarEvent? {
        val entity = eventDao.getEventById(id) ?: return null
        val rule = recurrenceRuleDao.getRuleForEvent(id)?.toDomain()
        val reminders = reminderDao.getRemindersForEvent(id).map { it.minutesBefore }
        return entity.toDomain(recurrenceRule = rule, reminders = reminders)
    }

    override suspend fun searchEvents(query: String): List<CalendarEvent> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        return eventDao.searchEvents(trimmed).map { it.toDomain() }
    }

    override suspend fun countEventsForCalendar(calendarId: Long): Int {
        return eventDao.countEventsForCalendar(calendarId)
    }

    override suspend fun getAllEvents(): List<CalendarEvent> {
        val entities = eventDao.getAllEvents()
        val allReminders = reminderDao.getAllReminders().groupBy { it.eventId }
        return entities.map { entity ->
            val rule = if (entity.recurrenceId != null) {
                recurrenceRuleDao.getRuleForEvent(entity.id)?.toDomain()
            } else {
                null
            }
            val reminders = allReminders[entity.id]?.map { it.minutesBefore }.orEmpty()
            entity.toDomain(recurrenceRule = rule, reminders = reminders)
        }
    }

    override suspend fun createEvent(event: CalendarEvent): Long {
        return database.withTransaction {
            val now = System.currentTimeMillis()
            val eventId = eventDao.insertEvent(event.copy(recurrenceId = null).toEntity(nowMillis = now))

            val rule = event.recurrenceRule
            if (rule != null) {
                val ruleId = recurrenceRuleDao.insertRule(rule.copy(id = 0L).toEntity(eventId))
                val inserted = eventDao.getEventById(eventId)
                if (inserted != null) {
                    eventDao.updateEvent(inserted.copy(recurrenceId = ruleId))
                }
            }

            if (event.reminders.isNotEmpty()) {
                reminderDao.insertReminders(
                    event.reminders.distinct().map { minutes ->
                        ReminderEntity(eventId = eventId, minutesBefore = minutes)
                    },
                )
            }
            eventId
        }.also { onEventsChanged() }
    }

    override suspend fun updateEvent(event: CalendarEvent) {
        database.withTransaction {
            val now = System.currentTimeMillis()
            val existingRule = recurrenceRuleDao.getRuleForEvent(event.id)
            val newRule = event.recurrenceRule

            val updatedRecurrenceId = when {
                newRule == null -> {
                    if (existingRule != null) {
                        recurrenceRuleDao.deleteRuleById(existingRule.id)
                    }
                    null
                }
                existingRule != null -> {
                    recurrenceRuleDao.updateRule(newRule.copy(id = existingRule.id).toEntity(event.id))
                    existingRule.id
                }
                else -> {
                    recurrenceRuleDao.insertRule(newRule.copy(id = 0L).toEntity(event.id))
                }
            }

            eventDao.updateEvent(
                event.copy(recurrenceId = updatedRecurrenceId).toEntity(nowMillis = now),
            )

            reminderDao.deleteRemindersForEvent(event.id)
            if (event.reminders.isNotEmpty()) {
                reminderDao.insertReminders(
                    event.reminders.distinct().map { minutes ->
                        ReminderEntity(eventId = event.id, minutesBefore = minutes)
                    },
                )
            }
        }
        onEventsChanged()
    }

    override suspend fun deleteEvent(id: Long) {
        database.withTransaction {
            recurrenceRuleDao.deleteRuleForEvent(id)
            eventDao.deleteEventById(id)
        }
        onEventsChanged()
    }

    override suspend fun deleteRecurringOccurrence(
        rootEventId: Long,
        occurrenceDate: LocalDate,
        scope: RecurrenceEditScope,
    ) {
        database.withTransaction {
            val root = eventDao.getEventById(rootEventId) ?: return@withTransaction
            val rule = recurrenceRuleDao.getRuleForEvent(rootEventId)

            when (scope) {
                RecurrenceEditScope.ONLY_THIS -> {
                    if (rule != null) {
                        recurrenceExceptionDao.insertException(
                            RecurrenceExceptionEntity(
                                recurrenceId = rule.id,
                                instanceKey = occurrenceDate.toString(),
                                exceptionType = "EXCLUDED",
                            ),
                        )
                    } else {
                        eventDao.deleteEventById(rootEventId)
                    }
                }

                RecurrenceEditScope.THIS_AND_FOLLOWING -> {
                    val rootStart = rootStartDate(root.toDomain())
                    if (!occurrenceDate.isAfter(rootStart) || rule == null) {
                        recurrenceRuleDao.deleteRuleForEvent(rootEventId)
                        eventDao.deleteEventById(rootEventId)
                    } else {
                        recurrenceRuleDao.updateRule(
                            rule.copy(
                                endType = RecurrenceEndType.UNTIL_DATE.name,
                                untilDate = occurrenceDate.minusDays(1).toString(),
                                count = null,
                            ),
                        )
                    }
                }

                RecurrenceEditScope.ALL_EVENTS -> {
                    recurrenceRuleDao.deleteRuleForEvent(rootEventId)
                    eventDao.deleteEventById(rootEventId)
                }
            }
        }
    }

    override suspend fun updateRecurringOccurrence(
        rootEventId: Long,
        occurrenceDate: LocalDate,
        updatedEvent: CalendarEvent,
        scope: RecurrenceEditScope,
    ): Long {
        return when (scope) {
            RecurrenceEditScope.ONLY_THIS -> {
                database.withTransaction {
                    val rule = recurrenceRuleDao.getRuleForEvent(rootEventId)
                    val exceptionId = createEvent(
                        updatedEvent.copy(
                            id = 0L,
                            recurrenceId = null,
                            recurrenceRule = null,
                            originalInstanceDate = occurrenceDate,
                            sourceType = EventSource.EXCEPTION,
                        ),
                    )
                    if (rule != null) {
                        recurrenceExceptionDao.insertException(
                            RecurrenceExceptionEntity(
                                recurrenceId = rule.id,
                                instanceKey = occurrenceDate.toString(),
                                exceptionType = "MODIFIED",
                                exceptionEventId = exceptionId,
                            ),
                        )
                    }
                    exceptionId
                }
            }

            RecurrenceEditScope.THIS_AND_FOLLOWING -> {
                val root = eventDao.getEventById(rootEventId)
                val rootStart = root?.let { rootStartDate(it.toDomain()) }
                if (root == null || rootStart == null || !occurrenceDate.isAfter(rootStart)) {
                    updateEvent(updatedEvent.copy(id = rootEventId))
                    rootEventId
                } else {
                    database.withTransaction {
                        val rule = recurrenceRuleDao.getRuleForEvent(rootEventId)
                        if (rule != null) {
                            recurrenceRuleDao.updateRule(
                                rule.copy(
                                    endType = RecurrenceEndType.UNTIL_DATE.name,
                                    untilDate = occurrenceDate.minusDays(1).toString(),
                                    count = null,
                                ),
                            )
                        }
                        createEvent(updatedEvent.copy(id = 0L))
                    }
                }
            }

            RecurrenceEditScope.ALL_EVENTS -> {
                updateEvent(updatedEvent.copy(id = rootEventId))
                rootEventId
            }
        }
    }

    private fun rootStartDate(event: CalendarEvent): LocalDate {
        return when (val t = event.timing) {
            is EventTiming.AllDay -> t.startDate
            is EventTiming.Timed -> LocalDateTime.ofInstant(t.start, ZoneId.systemDefault()).toLocalDate()
        }
    }
}
