package `in`.wizhy.calendar.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.calendar.data.provider.DeviceCalendarInfo
import `in`.wizhy.calendar.data.provider.DeviceCalendarProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DeviceCalendarUiState(
    val isIntegrationEnabled: Boolean = false,
    val hasReadPermission: Boolean = false,
    val hasWritePermission: Boolean = false,
    val deviceCalendars: List<DeviceCalendarInfo> = emptyList(),
    val enabledCalendarIds: Set<Long> = emptySet(),
    val isLoading: Boolean = false,
)

class DeviceCalendarViewModel(
    private val context: Context,
    private val provider: DeviceCalendarProvider,
) : ViewModel() {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<DeviceCalendarUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    private fun loadInitialState(): DeviceCalendarUiState {
        val enabled = prefs.getBoolean(KEY_ENABLED, false)
        val ids = prefs.getStringSet(KEY_SELECTED_IDS, emptySet())
            ?.mapNotNull { it.toLongOrNull() }
            ?.toSet()
            ?: emptySet()
        return DeviceCalendarUiState(
            isIntegrationEnabled = enabled,
            hasReadPermission = provider.hasReadPermission(),
            hasWritePermission = provider.hasWritePermission(),
            enabledCalendarIds = ids,
        )
    }

    fun refresh() {
        val hasRead = provider.hasReadPermission()
        val hasWrite = provider.hasWritePermission()
        _uiState.update {
            it.copy(
                hasReadPermission = hasRead,
                hasWritePermission = hasWrite,
            )
        }
        if (hasRead && _uiState.value.isIntegrationEnabled) {
            loadDeviceCalendars()
        }
    }

    fun setIntegrationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
        _uiState.update { it.copy(isIntegrationEnabled = enabled) }
        if (enabled && provider.hasReadPermission()) {
            loadDeviceCalendars()
        }
    }

    fun toggleDeviceCalendar(calendarId: Long) {
        val current = _uiState.value.enabledCalendarIds
        val updated = if (calendarId in current) current - calendarId else current + calendarId
        prefs.edit().putStringSet(KEY_SELECTED_IDS, updated.map { it.toString() }.toSet()).apply()
        _uiState.update { it.copy(enabledCalendarIds = updated) }
    }

    private fun loadDeviceCalendars() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val calendars = provider.queryCalendars()
            _uiState.update { state ->
                val effectiveIds = if (state.enabledCalendarIds.isEmpty() && calendars.isNotEmpty()) {
                    val allIds = calendars.map { it.id }.toSet()
                    prefs.edit().putStringSet(KEY_SELECTED_IDS, allIds.map { it.toString() }.toSet()).apply()
                    allIds
                } else {
                    state.enabledCalendarIds
                }
                state.copy(
                    deviceCalendars = calendars,
                    enabledCalendarIds = effectiveIds,
                    isLoading = false,
                )
            }
        }
    }

    companion object {
        const val PREFS_NAME = "wizhy_device_calendar_prefs"
        const val KEY_ENABLED = "device_calendar_enabled"
        const val KEY_SELECTED_IDS = "selected_device_calendar_ids"
    }

    class Factory(
        private val context: Context,
        private val provider: DeviceCalendarProvider,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DeviceCalendarViewModel(context.applicationContext, provider) as T
        }
    }
}
