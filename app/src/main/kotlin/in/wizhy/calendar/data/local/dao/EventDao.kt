package `in`.wizhy.calendar.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import `in`.wizhy.calendar.data.local.entity.EventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {

    @Query("SELECT * FROM events ORDER BY is_all_day DESC, start_date ASC, start_millis ASC")
    fun observeAllEvents(): Flow<List<EventEntity>>

    @Query("SELECT * FROM events ORDER BY is_all_day DESC, start_date ASC, start_millis ASC")
    suspend fun getAllEvents(): List<EventEntity>

    @Query(
        """
        SELECT * FROM events
        WHERE recurrence_id IS NOT NULL
        OR (
            is_all_day = 1
            AND start_date <= :endIsoDate
            AND end_date >= :startIsoDate
        ) OR (
            is_all_day = 0
            AND start_millis <= :endMillis
            AND end_millis >= :startMillis
        )
        ORDER BY is_all_day DESC, start_date ASC, start_millis ASC
        """
    )
    fun observeEventsInRange(
        startMillis: Long,
        endMillis: Long,
        startIsoDate: String,
        endIsoDate: String,
    ): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE id = :id LIMIT 1")
    suspend fun getEventById(id: Long): EventEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertEvent(event: EventEntity): Long

    @Update
    suspend fun updateEvent(event: EventEntity)

    @Query("DELETE FROM events WHERE id = :id")
    suspend fun deleteEventById(id: Long)
}
