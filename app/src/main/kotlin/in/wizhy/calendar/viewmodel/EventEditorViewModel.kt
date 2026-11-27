package `in`.wizhy.calendar.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.model.EventTiming
import `in`.wizhy.calendar.domain.model.WizhyCalendar
import `in`.wizhy.calendar.domain.recurrence.RecurrenceEditScope
import `in`.wizhy.calendar.domain.recurrence.RecurrenceEndType
import `in`.wizhy.calendar.domain.recurrence.RecurrenceFrequency
import `in`.wizhy.calendar.domain.recurrence.RecurrenceRule
import `in`.wizhy.calendar.domain.repository.CalendarRepository
import `in`.wizhy.calendar.domain.repository.EventRepository
import `in`.wizhy.calendar.domain.validation.EventValidator
import `in`.wizhy.calendar.reminder.ReminderScheduler
import `in`.wizhy.calendar.ui.theme.EventColor
import java.time.DayOfWeek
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
    val isRecurringRoot: Boolean = false,
    val occurrenceDate: LocalDate? = null,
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
    val selectedReminders: List<Int> = emptyList(),
    val recurrenceFrequency: RecurrenceFrequency? = null,
    val recurrenceInterval: Int = 1,
    val recurrenceByDays: Set<DayOfWeek> = emptySet(),
    val recurrenceEndType: RecurrenceEndType = RecurrenceEndType.FOREVER,
    val recurrenceUntilDate: LocalDate? = null,
    val recurrenceCount: Int? = null,
    val calendars: List<WizhyCalendar> = emptyList(),
    val titleError: String? = null,
    val timingError: String? = null,
    val calendarError: String? = null,
    val recurrenceError: String? = null,
    val showRecurringEditScopeDialog: Boolean = false,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val savedEventId: Long? = null,
    val errorMessage: String? = null,
)

class EventEditorViewModel(
    private val eventRepository: EventRepository,
    private val calendarRepository: CalendarRepository,
    private val reminderScheduler: ReminderScheduler? = null,
    private val editingEventId: Long?,
    private val initialDate: LocalDate,
    private val occurrenceDate: LocalDate? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        EventEditorUiState(
            isEditMode = editingEventId != null,
            eventId = editingEventId ?: 0L,
            occurrenceDate = occurrenceDate,
            startDate = occurrenceDate ?: initialDate,
            endDate = occurrenceDate ?: initialDate,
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
                                occurrenceDate ?: t.startDate,
                                LocalTime.of(9, 0),
                                occurrenceDate ?: t.endDate,
                                LocalTime.of(10, 0),
                                true,
                            )
                            is EventTiming.Timed -> {
                                val startLdt = LocalDateTime.ofInstant(t.start, zone)
                                val endLdt = LocalDateTime.ofInstant(t.end, zone)
                                val baseDate = occurrenceDate ?: startLdt.toLocalDate()
                                EditorDates(
                                    baseDate,
                                    startLdt.toLocalTime().withSecond(0).withNano(0),
                                    baseDate,
                                    endLdt.toLocalTime().withSecond(0).withNano(0),
                                    false,
                                )
                            }
                        }
                        val rule = event.recurrenceRule
                        _uiState.update {
                            it.copy(
                                isRecurringRoot = rule != null,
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
                                selectedReminders = event.reminders,
                                recurrenceFrequency = rule?.frequency,
                                recurrenceInterval = rule?.interval ?: 1,
                                recurrenceByDays = rule?.byDays ?: emptySet(),
                                recurrenceEndType = rule?.endType ?: RecurrenceEndType.FOREVER,
                                recurrenceUntilDate = rule?.untilDate,
                                recurrenceCount = rule?.count,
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

    fun onToggleReminder(minutesBefore: Int) {
        _uiState.update { state ->
            val updated = if (minutesBefore in state.selectedReminders) {
                state.selectedReminders - minutesBefore
            } else {
                (state.selectedReminders + minutesBefore).sorted()
            }
            state.copy(selectedReminders = updated)
        }
    }

    fun onClearReminders() {
        _uiState.update { it.copy(selectedReminders = emptyList()) }
    }

    fun onRecurrenceFrequencyChange(frequency: RecurrenceFrequency?) {
        _uiState.update { state ->
            val defaultDays = if (frequency == RecurrenceFrequency.WEEKLY && state.recurrenceByDays.isEmpty()) {
                setOf(state.startDate.dayOfWeek)
            } else {
                state.recurrenceByDays
            }
            state.copy(
                recurrenceFrequency = frequency,
                recurrenceByDays = defaultDays,
                recurrenceError = null,
            )
        }
    }

    fun onRecurrenceIntervalChange(interval: Int) {
        _uiState.update { it.copy(recurrenceInterval = interval.coerceAtLeast(1), recurrenceError = null) }
    }

    fun onToggleRecurrenceDay(day: DayOfWeek) {
        _uiState.update { state ->
            val updated = if (day in state.recurrenceByDays) {
                state.recurrenceByDays - day
            } else {
                state.recurrenceByDays + day
            }
            state.copy(recurrenceByDays = updated, recurrenceError = null)
        }
    }

    fun onRecurrenceEndTypeChange(endType: RecurrenceEndType) {
        _uiState.update { state ->
            state.copy(
                recurrenceEndType = endType,
                recurrenceUntilDate = if (endType == RecurrenceEndType.UNTIL_DATE && state.recurrenceUntilDate == null) {
                    state.startDate.plusMonths(1)
                } else {
                    state.recurrenceUntilDate
                },
                recurrenceCount = if (endType == RecurrenceEndType.COUNT && state.recurrenceCount == null) {
                    5
                } else {
                    state.recurrenceCount
                },
                recurrenceError = null,
            )
        }
    }

    fun onRecurrenceUntilDateSelected(date: LocalDate) {
        _uiState.update { it.copy(recurrenceUntilDate = date, recurrenceError = null) }
    }

    fun onRecurrenceCountChange(count: Int) {
        _uiState.update { it.copy(recurrenceCount = count.coerceAtLeast(1), recurrenceError = null) }
    }

    fun dismissRecurringEditScopeDialog() {
        _uiState.update { it.copy(showRecurringEditScopeDialog = false) }
    }

    fun saveEvent(scope: RecurrenceEditScope? = null) {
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

        val recurrenceRule = state.recurrenceFrequency?.let { freq ->
            RecurrenceRule(
                frequency = freq,
                interval = state.recurrenceInterval,
                byDays = if (freq == RecurrenceFrequency.WEEKLY) state.recurrenceByDays else emptySet(),
                endType = state.recurrenceEndType,
                untilDate = if (state.recurrenceEndType == RecurrenceEndType.UNTIL_DATE) state.recurrenceUntilDate else null,
                count = if (state.recurrenceEndType == RecurrenceEndType.COUNT) state.recurrenceCount else null,
            )
        }

        val validation = EventValidator.validate(
            title = state.title,
            timing = timing,
            calendarId = state.selectedCalendarId,
            recurrenceRule = recurrenceRule,
        )

        if (!validation.isValid) {
            _uiState.update {
                it.copy(
                    titleError = validation.titleError,
                    timingError = validation.timingError,
                    calendarError = validation.calendarError,
                    recurrenceError = validation.recurrenceError,
                )
            }
            return
        }

        if (state.isEditMode && state.isRecurringRoot && scope == null) {
            _uiState.update { it.copy(showRecurringEditScopeDialog = true) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    showRecurringEditScopeDialog = false,
                    errorMessage = null,
                )
            }
            try {
                val event = CalendarEvent(
                    id = state.eventId,
                    calendarId = state.selectedCalendarId,
                    title = state.title.trim(),
                    description = state.description.trim().takeIf { it.isNotEmpty() },
                    location = state.location.trim().takeIf { it.isNotEmpty() },
                    timing = timing,
                    colorOverride = state.selectedColor,
                    recurrenceRule = recurrenceRule,
                    reminders = state.selectedReminders,
                )

                val savedId = when {
                    state.isEditMode && state.isRecurringRoot && scope != null -> {
                        val occDate = state.occurrenceDate ?: state.startDate
                        eventRepository.updateRecurringOccurrence(
                            rootEventId = state.eventId,
                            occurrenceDate = occDate,
                            updatedEvent = event,
                            scope = scope,
                        )
                    }
                    state.isEditMode && state.eventId > 0L -> {
                        eventRepository.updateEvent(event)
                        state.eventId
                    }
                    else -> {
                        eventRepository.createEvent(event)
                    }
                }

                val persisted = eventRepository.getEventById(savedId)
                if (persisted != null) {
                    reminderScheduler?.scheduleForEvent(persisted)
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
        private val reminderScheduler: ReminderScheduler?,
        private val editingEventId: Long?,
        private val initialDate: LocalDate,
        private val occurrenceDate: LocalDate? = null,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return EventEditorViewModel(
                eventRepository = eventRepository,
                calendarRepository = calendarRepository,
                reminderScheduler = reminderScheduler,
                editingEventId = editingEventId,
                initialDate = initialDate,
                occurrenceDate = occurrenceDate,
            ) as T
        }
    }
}
