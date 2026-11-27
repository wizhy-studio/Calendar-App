package `in`.wizhy.calendar.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import `in`.wizhy.calendar.data.local.entity.RecurrenceExceptionEntity
import `in`.wizhy.calendar.data.local.entity.RecurrenceRuleEntity
import `in`.wizhy.calendar.data.local.entity.ReminderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurrenceRuleDao {

    @Query("SELECT * FROM recurrence_rules")
    fun observeAllRules(): Flow<List<RecurrenceRuleEntity>>

    @Query("SELECT * FROM recurrence_rules WHERE id = :id LIMIT 1")
    suspend fun getRuleById(id: Long): RecurrenceRuleEntity?

    @Query("SELECT * FROM recurrence_rules WHERE event_id = :eventId LIMIT 1")
    suspend fun getRuleForEvent(eventId: Long): RecurrenceRuleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: RecurrenceRuleEntity): Long

    @Update
    suspend fun updateRule(rule: RecurrenceRuleEntity)

    @Query("DELETE FROM recurrence_rules WHERE id = :id")
    suspend fun deleteRuleById(id: Long)

    @Query("DELETE FROM recurrence_rules WHERE event_id = :eventId")
    suspend fun deleteRuleForEvent(eventId: Long)
}

@Dao
interface RecurrenceExceptionDao {

    @Query("SELECT * FROM recurrence_exceptions")
    fun observeAllExceptions(): Flow<List<RecurrenceExceptionEntity>>

    @Query("SELECT * FROM recurrence_exceptions WHERE recurrence_id = :recurrenceId")
    suspend fun getExceptionsForRule(recurrenceId: Long): List<RecurrenceExceptionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertException(exception: RecurrenceExceptionEntity): Long

    @Query("DELETE FROM recurrence_exceptions WHERE recurrence_id = :recurrenceId")
    suspend fun deleteExceptionsForRule(recurrenceId: Long)
}

@Dao
interface ReminderDao {

    @Query("SELECT * FROM reminders WHERE event_id = :eventId ORDER BY minutes_before ASC")
    suspend fun getRemindersForEvent(eventId: Long): List<ReminderEntity>

    @Query("SELECT * FROM reminders")
    suspend fun getAllReminders(): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminders(reminders: List<ReminderEntity>)

    @Query("DELETE FROM reminders WHERE event_id = :eventId")
    suspend fun deleteRemindersForEvent(eventId: Long)
}
