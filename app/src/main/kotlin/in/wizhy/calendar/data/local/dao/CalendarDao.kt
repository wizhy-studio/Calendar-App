package `in`.wizhy.calendar.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import `in`.wizhy.calendar.data.local.entity.CalendarEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CalendarDao {

    @Query("SELECT * FROM calendars ORDER BY sort_order ASC, id ASC")
    fun observeCalendars(): Flow<List<CalendarEntity>>

    @Query("SELECT * FROM calendars ORDER BY sort_order ASC, id ASC")
    suspend fun getAllCalendars(): List<CalendarEntity>

    @Query("SELECT * FROM calendars WHERE id = :id LIMIT 1")
    suspend fun getCalendarById(id: Long): CalendarEntity?

    @Query("SELECT * FROM calendars WHERE is_default = 1 LIMIT 1")
    suspend fun getDefaultCalendar(): CalendarEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCalendar(calendar: CalendarEntity): Long

    @Update
    suspend fun updateCalendar(calendar: CalendarEntity)

    @Query("DELETE FROM calendars WHERE id = :id")
    suspend fun deleteCalendarById(id: Long)
}
