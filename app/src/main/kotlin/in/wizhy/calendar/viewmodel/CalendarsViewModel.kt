package `in`.wizhy.calendar.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.calendar.domain.model.WizhyCalendar
import `in`.wizhy.calendar.domain.repository.CalendarRepository
import `in`.wizhy.calendar.domain.repository.EventRepository
import `in`.wizhy.calendar.ui.theme.EventColor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalendarWithCount(
    val calendar: WizhyCalendar,
    val eventCount: Int,
)

data class CalendarsUiState(
    val calendars: List<CalendarWithCount> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)

class CalendarsViewModel(
    private val calendarRepository: CalendarRepository,
    private val eventRepository: EventRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarsUiState())
    val uiState: StateFlow<CalendarsUiState> = _uiState.asStateFlow()

    init {
        observeCalendars()
    }

    private fun observeCalendars() {
        viewModelScope.launch {
            calendarRepository.ensureDefaultCalendar()
            calendarRepository.observeCalendars().collect { list ->
                val withCounts = list.map { cal ->
                    CalendarWithCount(
                        calendar = cal,
                        eventCount = eventRepository.countEventsForCalendar(cal.id),
                    )
                }
                _uiState.update { it.copy(calendars = withCounts, isLoading = false) }
            }
        }
    }

    fun toggleVisibility(calendar: WizhyCalendar) {
        viewModelScope.launch {
            calendarRepository.updateCalendar(calendar.copy(isVisible = !calendar.isVisible))
        }
    }

    fun createCalendar(name: String, color: EventColor) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Calendar name cannot be empty.") }
            return
        }
        viewModelScope.launch {
            calendarRepository.createCalendar(
                WizhyCalendar(
                    id = 0L,
                    name = trimmed,
                    color = color,
                    isVisible = true,
                    isDefault = false,
                    sortOrder = _uiState.value.calendars.size,
                ),
            )
            _uiState.update { it.copy(errorMessage = null) }
        }
    }

    fun updateCalendar(calendar: WizhyCalendar, newName: String, newColor: EventColor) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Calendar name cannot be empty.") }
            return
        }
        viewModelScope.launch {
            calendarRepository.updateCalendar(calendar.copy(name = trimmed, color = newColor))
            _uiState.update { it.copy(errorMessage = null) }
        }
    }

    fun deleteCalendar(calendar: WizhyCalendar) {
        if (_uiState.value.calendars.size <= 1) {
            _uiState.update { it.copy(errorMessage = "At least one local calendar must remain.") }
            return
        }
        viewModelScope.launch {
            calendarRepository.deleteCalendar(calendar.id)
            if (calendar.isDefault) {
                calendarRepository.ensureDefaultCalendar()
            }
            _uiState.update { it.copy(errorMessage = null) }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    class Factory(
        private val calendarRepository: CalendarRepository,
        private val eventRepository: EventRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CalendarsViewModel(calendarRepository, eventRepository) as T
        }
    }
}
