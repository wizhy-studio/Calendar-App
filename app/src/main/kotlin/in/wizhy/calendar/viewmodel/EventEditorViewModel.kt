package `in`.wizhy.calendar.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.model.EventTiming
import `in`.wizhy.calendar.domain.model.WizhyCalendar
import `in`.wizhy.calendar.domain.repository.CalendarRepository
import `in`.wizhy.calendar.domain.repository.EventRepository
import `in`.wizhy.calendar.domain.validation.EventValidator
import `in`.wizhy.calendar.ui.theme.EventColor
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EventEditorUiState(
    val isEditMode: Boolean = false,
    val eventId: Long = 0L,
    val title: String = "",
    val description: String = "",
    val location: String = "",
    val isAllDay: Boolean = false,
    val startDate: LocalDate = LocalDate.now(),
    val startTime: LocalTime = LocalTime.of(9, 0),
    val endDate: LocalDate = LocalDate.now(),
    val endTime: LocalTime = LocalTime.of(10, 0),
    val selectedCalendarId: Long = 0L,
    val selectedColor: EventColor? = null,
    val calendars: List<WizhyCalendar> = emptyList(),
    val titleError: String? = null,
    val timingError: String? = null,
    val calendarError: String? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val savedEventId: Long? = null,
    val errorMessage: String? = null,
)

class EventEditorViewModel(
    private val eventRepository: EventRepository,
    private val calendarRepository: CalendarRepository,
    private val editingEventId: Long?,
    private val initialDate: LocalDate,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        EventEditorUiState(
            isEditMode = editingEventId != null,
            eventId = editingEventId ?: 0L,
            startDate = initialDate,
            endDate = initialDate,
        ),
    )
    val uiState: StateFlow<EventEditorUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            val defaultCal = calendarRepository.ensureDefaultCalendar()
            calendarRepository.observeCalendars().collect { calendars ->
                val current = _uiState.value
                if (current.isLoading && editingEventId != null) {
                    val event = eventRepository.getEventById(editingEventId)
                    if (event != null) {
                        val zone = ZoneId.systemDefault()
                        val (sDate, sTime, eDate, eTime, allDay) = when (val t = event.timing) {
                            is EventTiming.AllDay -> EditorDates(
                                t.startDate,
                                LocalTime.of(9, 0),
                                t.endDate,
                                LocalTime.of(10, 0),
                                true,
                            )
                            is EventTiming.Timed -> {
                                val startLdt = LocalDateTime.ofInstant(t.start, zone)
                                val endLdt = LocalDateTime.ofInstant(t.end, zone)
                                EditorDates(
                                    startLdt.toLocalDate(),
                                    startLdt.toLocalTime().withSecond(0).withNano(0),
                                    endLdt.toLocalDate(),
                                    endLdt.toLocalTime().withSecond(0).withNano(0),
                                    false,
                                )
                            }
                        }
                        _uiState.update {
                            it.copy(
                                title = event.title,
                                description = event.description.orEmpty(),
                                location = event.location.orEmpty(),
                                isAllDay = allDay,
                                startDate = sDate,
                                startTime = sTime,
                                endDate = eDate,
                                endTime = eTime,
                                selectedCalendarId = event.calendarId,
                                selectedColor = event.colorOverride,
                                calendars = calendars,
                                isLoading = false,
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                calendars = calendars,
                                selectedCalendarId = defaultCal.id,
                                isLoading = false,
                                errorMessage = "Event not found.",
                            )
                        }
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            calendars = calendars,
                            selectedCalendarId = if (it.selectedCalendarId > 0L) it.selectedCalendarId else defaultCal.id,
                            isLoading = false,
                        )
                    }
                }
            }
        }
    }

    fun onTitleChange(value: String) {
        _uiState.update { it.copy(title = value, titleError = null) }
    }

    fun onDescriptionChange(value: String) {
        _uiState.update { it.copy(description = value) }
    }

    fun onLocationChange(value: String) {
        _uiState.update { it.copy(location = value) }
    }

    fun onAllDayChange(isAllDay: Boolean) {
        _uiState.update { it.copy(isAllDay = isAllDay, timingError = null) }
    }

    fun onStartDateSelected(date: LocalDate) {
        _uiState.update { it.copy(startDate = date, timingError = null) }
    }

    fun onEndDateSelected(date: LocalDate) {
        _uiState.update { it.copy(endDate = date, timingError = null) }
    }

    fun onStartTimeSelected(time: LocalTime) {
        _uiState.update { it.copy(startTime = time, timingError = null) }
    }

    fun onEndTimeSelected(time: LocalTime) {
        _uiState.update { it.copy(endTime = time, timingError = null) }
    }

    fun onCalendarSelected(calendarId: Long) {
        _uiState.update { it.copy(selectedCalendarId = calendarId, calendarError = null) }
    }

    fun onColorSelected(color: EventColor?) {
        _uiState.update { it.copy(selectedColor = color) }
    }

    fun saveEvent() {
        val state = _uiState.value
        if (state.isSaving) return

        val zone = ZoneId.systemDefault()
        val timing = if (state.isAllDay) {
            EventTiming.AllDay(startDate = state.startDate, endDate = state.endDate)
        } else {
            val startInstant = LocalDateTime.of(state.startDate, state.startTime).atZone(zone).toInstant()
            val endInstant = LocalDateTime.of(state.endDate, state.endTime).atZone(zone).toInstant()
            EventTiming.Timed(start = startInstant, end = endInstant)
        }

        val validation = EventValidator.validate(
            title = state.title,
            timing = timing,
            calendarId = state.selectedCalendarId,
        )

        if (!validation.isValid) {
            _uiState.update {
                it.copy(
                    titleError = validation.titleError,
                    timingError = validation.timingError,
                    calendarError = validation.calendarError,
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            try {
                val event = CalendarEvent(
                    id = state.eventId,
                    calendarId = state.selectedCalendarId,
                    title = state.title.trim(),
                    description = state.description.trim().takeIf { it.isNotEmpty() },
                    location = state.location.trim().takeIf { it.isNotEmpty() },
                    timing = timing,
                    colorOverride = state.selectedColor,
                )
                val savedId = if (state.isEditMode && state.eventId > 0L) {
                    eventRepository.updateEvent(event)
                    state.eventId
                } else {
                    eventRepository.createEvent(event)
                }
                _uiState.update { it.copy(isSaving = false, savedEventId = savedId) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = e.message ?: "Unable to save event.",
                    )
                }
            }
        }
    }

    private data class EditorDates(
        val startDate: LocalDate,
        val startTime: LocalTime,
        val endDate: LocalDate,
        val endTime: LocalTime,
        val isAllDay: Boolean,
    )

    class Factory(
        private val eventRepository: EventRepository,
        private val calendarRepository: CalendarRepository,
        private val editingEventId: Long?,
        private val initialDate: LocalDate,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return EventEditorViewModel(eventRepository, calendarRepository, editingEventId, initialDate) as T
        }
    }
}
