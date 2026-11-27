package `in`.wizhy.calendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.wizhy.calendar.reminder.NotificationHelper
import `in`.wizhy.calendar.ui.theme.WizhyCalendarTheme
import `in`.wizhy.calendar.viewmodel.AppShellViewModel
import `in`.wizhy.calendar.widget.WizhyWidgetReceiver

class MainActivity : ComponentActivity() {

    private val app: WizhyCalendarApp
        get() = application as WizhyCalendarApp

    private val shellViewModel: AppShellViewModel by viewModels {
        AppShellViewModel.Factory(
            eventRepository = app.eventRepository,
            calendarRepository = app.calendarRepository,
            preferencesRepository = app.userPreferencesRepository,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val notificationEventId = intent
            ?.getLongExtra(NotificationHelper.EXTRA_EVENT_ID, -1L)
            ?.takeIf { it > 0L }
        val openCreateFromWidget = intent
            ?.getBooleanExtra(WizhyWidgetReceiver.EXTRA_OPEN_CREATE_EVENT, false) == true

        setContent {
            val uiState by shellViewModel.uiState.collectAsStateWithLifecycle()

            WizhyCalendarTheme(themeMode = uiState.themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    MainNavigation(
                        uiState = uiState,
                        eventRepository = app.eventRepository,
                        calendarRepository = app.calendarRepository,
                        reminderScheduler = app.reminderScheduler,
                        deviceCalendarProvider = app.deviceCalendarProvider,
                        initialEventIdFromNotification = notificationEventId,
                        openCreateFromWidget = openCreateFromWidget,
                        onTabSelected = shellViewModel::selectTab,
                        onViewModeChange = shellViewModel::setCalendarViewMode,
                        onDateSelected = shellViewModel::selectDate,
                        onPreviousMonth = shellViewModel::previousMonth,
                        onNextMonth = shellViewModel::nextMonth,
                        onPreviousWeek = shellViewModel::previousWeek,
                        onNextWeek = shellViewModel::nextWeek,
                        onPreviousDay = shellViewModel::previousDay,
                        onNextDay = shellViewModel::nextDay,
                        onTodayClick = shellViewModel::jumpToToday,
                        onThemeModeChange = shellViewModel::setThemeMode,
                        onTimeFormatChange = shellViewModel::setTimeFormat,
                        onWeekStartChange = shellViewModel::setFirstDayOfWeek,
                        onDefaultReminderChange = shellViewModel::setDefaultReminderMinutes,
                    )
                }
            }
        }
    }
}
