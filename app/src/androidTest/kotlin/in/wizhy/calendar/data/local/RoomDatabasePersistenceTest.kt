package `in`.wizhy.calendar.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import `in`.wizhy.calendar.data.local.db.WizhyCalendarDatabase
import `in`.wizhy.calendar.data.repository.LocalCalendarRepository
import `in`.wizhy.calendar.data.repository.LocalEventRepository
import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.model.EventTiming
import `in`.wizhy.calendar.ui.theme.EventColor
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomDatabasePersistenceTest {

    private lateinit var db: WizhyCalendarDatabase
    private lateinit var calendarRepo: LocalCalendarRepository
    private lateinit var eventRepo: LocalEventRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, WizhyCalendarDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        calendarRepo = LocalCalendarRepository(db.calendarDao())
        eventRepo = LocalEventRepository(db.eventDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun createUpdateAndDeleteEvent_persistsInRoom() = runBlocking {
        val defaultCal = calendarRepo.ensureDefaultCalendar()
        val start = Instant.parse("2026-11-28T09:00:00Z")
        val end = Instant.parse("2026-11-28T10:00:00Z")

        val id = eventRepo.createEvent(
            CalendarEvent(
                calendarId = defaultCal.id,
                title = "Sprint Planning",
                location = "Room A",
                description = "Quarterly roadmap",
                timing = EventTiming.Timed(start, end),
                colorOverride = EventColor.PURPLE,
            ),
        )

        val loaded = eventRepo.getEventById(id)
        assertNotNull(loaded)
        assertEquals("Sprint Planning", loaded?.title)
        assertEquals("Room A", loaded?.location)

        eventRepo.updateEvent(loaded!!.copy(title = "Updated Planning"))
        assertEquals("Updated Planning", eventRepo.getEventById(id)?.title)

        eventRepo.deleteEvent(id)
        assertNull(eventRepo.getEventById(id))
    }

    @Test
    fun allDayEvent_persistsAsLocalDate() = runBlocking {
        val defaultCal = calendarRepo.ensureDefaultCalendar()
        val id = eventRepo.createEvent(
            CalendarEvent(
                calendarId = defaultCal.id,
                title = "Birthday",
                timing = EventTiming.AllDay(
                    startDate = LocalDate.of(2024, 2, 29),
                    endDate = LocalDate.of(2024, 2, 29),
                ),
            ),
        )

        val loaded = eventRepo.getEventById(id)
        assertEquals(
            EventTiming.AllDay(LocalDate.of(2024, 2, 29), LocalDate.of(2024, 2, 29)),
            loaded?.timing,
        )
    }
}
