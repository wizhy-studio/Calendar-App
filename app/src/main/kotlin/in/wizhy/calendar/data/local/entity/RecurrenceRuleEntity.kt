package `in`.wizhy.calendar.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "recurrence_rules",
    indices = [Index(value = ["event_id"], name = "idx_rrule_event")],
)
data class RecurrenceRuleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "event_id")
    val eventId: Long,
    val frequency: String,
    @ColumnInfo(name = "interval_val")
    val intervalVal: Int = 1,
    @ColumnInfo(name = "by_day")
    val byDay: String? = null,
    @ColumnInfo(name = "end_type")
    val endType: String,
    @ColumnInfo(name = "until_date")
    val untilDate: String? = null,
    val count: Int? = null,
)
