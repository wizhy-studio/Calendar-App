package `in`.wizhy.calendar

import android.app.Application
import `in`.wizhy.calendar.data.local.db.WizhyCalendarDatabase
import `in`.wizhy.calendar.data.repository.LocalCalendarRepository
import `in`.wizhy.calendar.data.repository.LocalEventRepository
import `in`.wizhy.calendar.domain.repository.CalendarRepository
import `in`.wizhy.calendar.domain.repository.EventRepository

class WizhyCalendarApp : Application() {

    val database: WizhyCalendarDatabase by lazy {
        WizhyCalendarDatabase.create(this)
    }

    val calendarRepository: CalendarRepository by lazy {
        LocalCalendarRepository(database.calendarDao())
    }

    val eventRepository: EventRepository by lazy {
        LocalEventRepository(database.eventDao())
    }
}
