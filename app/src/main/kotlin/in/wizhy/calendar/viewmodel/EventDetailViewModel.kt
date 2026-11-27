package `in`.wizhy.calendar.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.model.WizhyCalendar
import `in`.wizhy.calendar.domain.recurrence.RecurrenceEditScope
import `in`.wizhy.calendar.domain.repository.CalendarRepository
import `in`.wizhy.calendar.domain.repository.EventRepository
import `in`.wizhy.calendar.reminder.ReminderScheduler
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EventDetailUiState(
    val event: CalendarEvent? = null,
    val calendar: WizhyCalendar? = null,
    val occurrenceDate: LocalDate? = null,
    val isLoading: Boolean = true,
    val isDeleted: Boolean = false,
    val errorMessage: String? = null,
)

class EventDetailViewModel(
    private val eventId: Long,
    private val occurrenceDate: LocalDate?,
    private val eventRepository: EventRepository,
    private val calendarRepository: CalendarRepository,
    private val reminderScheduler: ReminderScheduler? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EventDetailUiState(occurrenceDate = occurrenceDate))
    val uiState: StateFlow<EventDetailUiState> = _uiState.asStateFlow()

    init {
        loadEvent()
    }

    fun loadEvent() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val event = eventRepository.getEventById(eventId)
            if (event == null) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Event no longer exists.")
                }
            } else {
                val calendar = calendarRepository.getCalendarById(event.calendarId)
                _uiState.update {
                    it.copy(event = event, calendar = calendar, isLoading = false)
                }
            }
        }
    }

    fun deleteEvent(scope: RecurrenceEditScope = RecurrenceEditScope.ALL_EVENTS) {
        viewModelScope.launch {
            val event = _uiState.value.event
            if (event?.recurrenceRule != null && occurrenceDate != null) {
                eventRepository.deleteRecurringOccurrence(
                    rootEventId = eventId,
                    occurrenceDate = occurrenceDate,
                    scope = scope,
                )
                val updated = eventRepository.getEventById(eventId)
                if (updated == null) {
                    reminderScheduler?.cancelForEvent(eventId)
                } else {
                    reminderScheduler?.scheduleForEvent(updated)
                }
            } else {
                reminderScheduler?.cancelForEvent(eventId)
                eventRepository.deleteEvent(eventId)
            }
            _uiState.update { it.copy(isDeleted = true) }
        }
    }

    class Factory(
        private val eventId: Long,
        private val occurrenceDate: LocalDate?,
        private val eventRepository: EventRepository,
        private val calendarRepository: CalendarRepository,
        private val reminderScheduler: ReminderScheduler?,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return EventDetailViewModel(
                eventId = eventId,
                occurrenceDate = occurrenceDate,
                eventRepository = eventRepository,
                calendarRepository = calendarRepository,
                reminderScheduler = reminderScheduler,
            ) as T
        }
    }
}
