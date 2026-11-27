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
import java.time.LocalTime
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EventEditorViewModelTest {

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
    fun `saveEvent with blank title sets titleError and does not persist`() = runTest {
        val eventRepo = FakeEventRepository()
        val calRepo = FakeCalendarRepository()
        val vm = EventEditorViewModel(eventRepo, calRepo, null, null, LocalDate.of(2026, 11, 28))
        advanceUntilIdle()

        vm.onTitleChange("   ")
        vm.saveEvent()
        advanceUntilIdle()

        assertNotNull(vm.uiState.value.titleError)
        assertNull(vm.uiState.value.savedEventId)
        assertEquals(0, eventRepo.events.value.size)
    }

    @Test
    fun `saveEvent with end time before start time sets timingError without mutating user times`() = runTest {
        val eventRepo = FakeEventRepository()
        val calRepo = FakeCalendarRepository()
        val vm = EventEditorViewModel(eventRepo, calRepo, null, null, LocalDate.of(2026, 11, 28))
        advanceUntilIdle()

        vm.onTitleChange("Coffee")
        vm.onStartTimeSelected(LocalTime.of(14, 0))
        vm.onEndTimeSelected(LocalTime.of(13, 0))
        vm.saveEvent()
        advanceUntilIdle()

        assertNotNull(vm.uiState.value.timingError)
        assertEquals(LocalTime.of(14, 0), vm.uiState.value.startTime)
        assertEquals(LocalTime.of(13, 0), vm.uiState.value.endTime)
        assertNull(vm.uiState.value.savedEventId)
    }

    @Test
    fun `saveEvent creates valid all-day event and returns savedEventId`() = runTest {
        val eventRepo = FakeEventRepository()
        val calRepo = FakeCalendarRepository()
        val vm = EventEditorViewModel(eventRepo, calRepo, null, null, LocalDate.of(2026, 11, 28))
        advanceUntilIdle()

        vm.onTitleChange("Conference")
        vm.onAllDayChange(true)
        vm.onLocationChange("Bengaluru")
        vm.onColorSelected(EventColor.TEAL)
        vm.saveEvent()
        advanceUntilIdle()

        val savedId = vm.uiState.value.savedEventId
        assertNotNull(savedId)
        val stored = eventRepo.getEventById(savedId!!)
        assertEquals("Conference", stored?.title)
        assertEquals("Bengaluru", stored?.location)
        assertEquals(EventColor.TEAL, stored?.colorOverride)
        assertEquals(
            EventTiming.AllDay(LocalDate.of(2026, 11, 28), LocalDate.of(2026, 11, 28)),
            stored?.timing,
        )
    }

    private class FakeCalendarRepository : CalendarRepository {
        private val defaultCal = WizhyCalendar(
            id = 1L,
            name = "Personal",
            color = EventColor.BLUE,
            isVisible = true,
            isDefault = true,
        )
        private val flow = MutableStateFlow(listOf(defaultCal))

        override fun observeCalendars(): Flow<List<WizhyCalendar>> = flow
        override suspend fun ensureDefaultCalendar(): WizhyCalendar = defaultCal
        override suspend fun getCalendarById(id: Long): WizhyCalendar? = flow.value.firstOrNull { it.id == id }
        override suspend fun createCalendar(calendar: WizhyCalendar): Long = 1L
        override suspend fun updateCalendar(calendar: WizhyCalendar) {}
        override suspend fun deleteCalendar(id: Long) {}
    }

    private class FakeEventRepository : EventRepository {
        val events = MutableStateFlow<List<CalendarEvent>>(emptyList())
        private var nextId = 1L

        override fun observeEventsInRange(
            startInstant: Instant,
            endInstant: Instant,
            startDate: LocalDate,
            endDate: LocalDate,
        ): Flow<List<CalendarEvent>> = events.map { it }

        override fun observeExceptionsByRecurrenceId(): Flow<Map<Long, Set<LocalDate>>> =
            MutableStateFlow(emptyMap())

        override suspend fun getEventById(id: Long): CalendarEvent? = events.value.firstOrNull { it.id == id }
        override suspend fun getAllEvents(): List<CalendarEvent> = events.value
        override suspend fun searchEvents(query: String): List<CalendarEvent> = emptyList()
        override suspend fun countEventsForCalendar(calendarId: Long): Int = events.value.count { it.calendarId == calendarId }

        override suspend fun createEvent(event: CalendarEvent): Long {
            val id = nextId++
            events.value = events.value + event.copy(id = id)
            return id
        }

        override suspend fun updateEvent(event: CalendarEvent) {
            events.value = events.value.map { if (it.id == event.id) event else it }
        }

        override suspend fun deleteEvent(id: Long) {
            events.value = events.value.filterNot { it.id == id }
        }

        override suspend fun deleteRecurringOccurrence(
            rootEventId: Long,
            occurrenceDate: LocalDate,
            scope: RecurrenceEditScope,
        ) {
            deleteEvent(rootEventId)
        }

        override suspend fun updateRecurringOccurrence(
            rootEventId: Long,
            occurrenceDate: LocalDate,
            updatedEvent: CalendarEvent,
            scope: RecurrenceEditScope,
        ): Long {
            updateEvent(updatedEvent.copy(id = rootEventId))
            return rootEventId
        }
    }
}
