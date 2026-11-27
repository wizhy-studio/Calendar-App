package `in`.wizhy.calendar.viewmodel

import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.model.EventTiming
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
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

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
    fun `onQueryChange returns matching events and clears when blank`() = runTest {
        val sampleEvents = listOf(
            CalendarEvent(
                id = 1L,
                calendarId = 1L,
                title = "Dentist Appointment",
                location = "Downtown Clinic",
                timing = EventTiming.AllDay(LocalDate.of(2026, 11, 28), LocalDate.of(2026, 11, 28)),
            ),
            CalendarEvent(
                id = 2L,
                calendarId = 1L,
                title = "Project Sync",
                timing = EventTiming.AllDay(LocalDate.of(2026, 11, 29), LocalDate.of(2026, 11, 29)),
            ),
        )
        val vm = SearchViewModel(
            eventRepository = SearchFakeEventRepo(sampleEvents),
            calendarRepository = SearchFakeCalendarRepo(),
        )

        vm.onQueryChange("Dentist")
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.results.size)
        assertEquals("Dentist Appointment", vm.uiState.value.results[0].title)

        vm.onQueryChange("")
        advanceUntilIdle()
        assertTrue(vm.uiState.value.results.isEmpty())
    }

    private class SearchFakeCalendarRepo : CalendarRepository {
        private val cal = WizhyCalendar(1L, "Personal", EventColor.BLUE, true, true)
        override fun observeCalendars(): Flow<List<WizhyCalendar>> = MutableStateFlow(listOf(cal))
        override suspend fun ensureDefaultCalendar(): WizhyCalendar = cal
        override suspend fun getCalendarById(id: Long): WizhyCalendar = cal
        override suspend fun createCalendar(calendar: WizhyCalendar): Long = 1L
        override suspend fun updateCalendar(calendar: WizhyCalendar) {}
        override suspend fun deleteCalendar(id: Long) {}
    }

    private class SearchFakeEventRepo(
        private val items: List<CalendarEvent>,
    ) : EventRepository {
        override fun observeEventsInRange(
            startInstant: Instant,
            endInstant: Instant,
            startDate: LocalDate,
            endDate: LocalDate,
        ): Flow<List<CalendarEvent>> = MutableStateFlow(items)

        override fun observeExceptionsByRecurrenceId(): Flow<Map<Long, Set<LocalDate>>> =
            MutableStateFlow(emptyMap())

        override suspend fun getEventById(id: Long): CalendarEvent? = items.firstOrNull { it.id == id }
        override suspend fun getAllEvents(): List<CalendarEvent> = items
        override suspend fun searchEvents(query: String): List<CalendarEvent> =
            items.filter { it.title.contains(query, ignoreCase = true) }

        override suspend fun countEventsForCalendar(calendarId: Long): Int = items.size
        override suspend fun createEvent(event: CalendarEvent): Long = 1L
        override suspend fun updateEvent(event: CalendarEvent) {}
        override suspend fun deleteEvent(id: Long) {}
        override suspend fun deleteRecurringOccurrence(rootEventId: Long, occurrenceDate: LocalDate, scope: RecurrenceEditScope) {}
        override suspend fun updateRecurringOccurrence(rootEventId: Long, occurrenceDate: LocalDate, updatedEvent: CalendarEvent, scope: RecurrenceEditScope): Long = 1L
    }
}
