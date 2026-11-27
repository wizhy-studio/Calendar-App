package `in`.wizhy.calendar.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.model.EventTiming
import `in`.wizhy.calendar.domain.model.WizhyCalendar
import `in`.wizhy.calendar.domain.repository.CalendarRepository
import `in`.wizhy.calendar.domain.repository.EventRepository
import `in`.wizhy.calendar.ui.theme.EventColor
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchResultItem(
    val eventId: Long,
    val title: String,
    val dateAndTimeLabel: String,
    val location: String?,
    val calendarName: String,
    val color: EventColor,
)

data class SearchUiState(
    val query: String = "",
    val results: List<SearchResultItem> = emptyList(),
    val isSearching: Boolean = false,
)

class SearchViewModel(
    private val eventRepository: EventRepository,
    private val calendarRepository: CalendarRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        searchJob?.cancel()
        if (newQuery.isBlank()) {
            _uiState.update { it.copy(results = emptyList(), isSearching = false) }
            return
        }

        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true) }
            val calendars = calendarRepository.observeCalendars().first().associateBy { it.id }
            val matches = eventRepository.searchEvents(newQuery)
            _uiState.update {
                it.copy(
                    results = matches.map { ev -> mapResult(ev, calendars) },
                    isSearching = false,
                )
            }
        }
    }

    private fun mapResult(
        event: CalendarEvent,
        calendars: Map<Long, WizhyCalendar>,
    ): SearchResultItem {
        val cal = calendars[event.calendarId]
        val color = event.colorOverride ?: cal?.color ?: EventColor.BLUE
        val dateFmt = DateTimeFormatter.ofPattern("EEE, d MMM yyyy")
        val timeFmt = DateTimeFormatter.ofPattern("h:mm a")
        val label = when (val t = event.timing) {
            is EventTiming.AllDay -> "${t.startDate.format(dateFmt)} • All day"
            is EventTiming.Timed -> {
                val ldt = LocalDateTime.ofInstant(t.start, ZoneId.systemDefault())
                "${ldt.toLocalDate().format(dateFmt)} • ${ldt.format(timeFmt)}"
            }
        }
        return SearchResultItem(
            eventId = event.id,
            title = event.title,
            dateAndTimeLabel = label,
            location = event.location,
            calendarName = cal?.name ?: "Personal",
            color = color,
        )
    }

    class Factory(
        private val eventRepository: EventRepository,
        private val calendarRepository: CalendarRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SearchViewModel(eventRepository, calendarRepository) as T
        }
    }
}
