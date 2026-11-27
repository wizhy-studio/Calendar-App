package `in`.wizhy.calendar.viewmodel

import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.model.WizhyCalendar
import `in`.wizhy.calendar.domain.recurrence.RecurrenceEditScope
import `in`.wizhy.calendar.domain.repository.CalendarRepository
import `in`.wizhy.calendar.domain.repository.EventRepository
import `in`.wizhy.calendar.ui.theme.EventColor
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `createCalendar and toggleVisibility update calendar list`() = runTest {
        val calRepo = InMemoryCalendarRepo()
        val eventRepo = StubEventRepo()
        val vm = CalendarsViewModel(calRepo, eventRepo)
        advanceUntilIdle()

        assertEquals(1, vm.uiState.value.calendars.size)

        vm.createCalendar("Work", EventColor.PURPLE)
        advanceUntilIdle()
        assertEquals(2, vm.uiState.value.calendars.size)

        val work = vm.uiState.value.calendars.first { it.calendar.name == "Work" }.calendar
        vm.toggleVisibility(work)
        advanceUntilIdle()

        val updatedWork = vm.uiState.value.calendars.first { it.calendar.id == work.id }.calendar
        assertFalse(updatedWork.isVisible)
    }

    @Test
    fun `deleteCalendar refuses to delete last remaining calendar`() = runTest {
        val calRepo = InMemoryCalendarRepo()
        val eventRepo = StubEventRepo()
        val vm = CalendarsViewModel(calRepo, eventRepo)
        advanceUntilIdle()

        val onlyCal = vm.uiState.value.calendars.first().calendar
        vm.deleteCalendar(onlyCal)
        advanceUntilIdle()

        assertEquals(1, vm.uiState.value.calendars.size)
        assertNotNull(vm.uiState.value.errorMessage)
    }

    private class InMemoryCalendarRepo : CalendarRepository {
        private var nextId = 2L
        private val flow = MutableStateFlow(
            listOf(
                WizhyCalendar(
                    id = 1L,
                    name = "Personal",
                    color = EventColor.BLUE,
                    isVisible = true,
                    isDefault = true,
                ),
            ),
        )

        override fun observeCalendars(): Flow<List<WizhyCalendar>> = flow
        override suspend fun ensureDefaultCalendar(): WizhyCalendar = flow.value.first()
        override suspend fun getCalendarById(id: Long): WizhyCalendar? = flow.value.firstOrNull { it.id == id }
        override suspend fun createCalendar(calendar: WizhyCalendar): Long {
            val id = nextId++
            flow.value = flow.value + calendar.copy(id = id)
            return id
        }
        override suspend fun updateCalendar(calendar: WizhyCalendar) {
            flow.value = flow.value.map { if (it.id == calendar.id) calendar else it }
        }
        override suspend fun deleteCalendar(id: Long) {
            flow.value = flow.value.filterNot { it.id == id }
        }
    }

    private class StubEventRepo : EventRepository {
        override fun observeEventsInRange(
            startInstant: Instant,
            endInstant: Instant,
            startDate: LocalDate,
            endDate: LocalDate,
        ): Flow<List<CalendarEvent>> = MutableStateFlow(emptyList())

        override fun observeExceptionsByRecurrenceId(): Flow<Map<Long, Set<LocalDate>>> =
            MutableStateFlow(emptyMap())

        override suspend fun getEventById(id: Long): CalendarEvent? = null
        override suspend fun getAllEvents(): List<CalendarEvent> = emptyList()
        override suspend fun searchEvents(query: String): List<CalendarEvent> = emptyList()
        override suspend fun countEventsForCalendar(calendarId: Long): Int = 0
        override suspend fun createEvent(event: CalendarEvent): Long = 1L
        override suspend fun updateEvent(event: CalendarEvent) {}
        override suspend fun deleteEvent(id: Long) {}
        override suspend fun deleteRecurringOccurrence(rootEventId: Long, occurrenceDate: LocalDate, scope: RecurrenceEditScope) {}
        override suspend fun updateRecurringOccurrence(rootEventId: Long, occurrenceDate: LocalDate, updatedEvent: CalendarEvent, scope: RecurrenceEditScope): Long = 1L
    }
}
