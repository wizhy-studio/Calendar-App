package `in`.wizhy.calendar

import android.app.Application
import `in`.wizhy.calendar.data.local.db.WizhyCalendarDatabase
import `in`.wizhy.calendar.data.preferences.UserPreferencesRepository
import `in`.wizhy.calendar.data.provider.DeviceCalendarProvider
import `in`.wizhy.calendar.data.repository.LocalCalendarRepository
import `in`.wizhy.calendar.data.repository.LocalEventRepository
import `in`.wizhy.calendar.domain.repository.CalendarRepository
import `in`.wizhy.calendar.domain.repository.EventRepository
import `in`.wizhy.calendar.reminder.NotificationHelper
import `in`.wizhy.calendar.reminder.ReminderScheduler
import `in`.wizhy.calendar.widget.WizhyWidgetReceiver

class WizhyCalendarApp : Application() {

    val database: WizhyCalendarDatabase by lazy {
        WizhyCalendarDatabase.create(this)
    }

    val calendarRepository: CalendarRepository by lazy {
        LocalCalendarRepository(database.calendarDao())
    }

    val eventRepository: EventRepository by lazy {
        LocalEventRepository(
            database = database,
            onEventsChanged = { WizhyWidgetReceiver.notifyDataChanged(this) },
        )
    }

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(this)
    }

    val reminderScheduler: ReminderScheduler by lazy {
        ReminderScheduler(this)
    }

    val deviceCalendarProvider: DeviceCalendarProvider by lazy {
        DeviceCalendarProvider(this, database.deviceEventMappingDao())
    }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannels(this)
    }
}
