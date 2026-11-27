package `in`.wizhy.calendar.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "events",
    foreignKeys = [
        ForeignKey(
            entity = CalendarEntity::class,
            parentColumns = ["id"],
            childColumns = ["calendar_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["calendar_id"], name = "idx_events_calendar"),
        Index(value = ["start_millis"], name = "idx_events_start"),
        Index(value = ["start_date"], name = "idx_events_start_date"),
        Index(value = ["recurrence_id"], name = "idx_events_recurrence"),
    ],
)
data class EventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "calendar_id")
    val calendarId: Long,
    val title: String,
    val description: String? = null,
    val location: String? = null,
    @ColumnInfo(name = "is_all_day")
    val isAllDay: Boolean = false,
    @ColumnInfo(name = "start_millis")
    val startMillis: Long? = null,
    @ColumnInfo(name = "end_millis")
    val endMillis: Long? = null,
    @ColumnInfo(name = "start_date")
    val startDate: String? = null,
    @ColumnInfo(name = "end_date")
    val endDate: String? = null,
    @ColumnInfo(name = "color_key")
    val colorKey: String? = null,
    @ColumnInfo(name = "recurrence_id")
    val recurrenceId: Long? = null,
    @ColumnInfo(name = "original_instance_date")
    val originalInstanceDate: String? = null,
    @ColumnInfo(name = "source_type")
    val sourceType: String = "LOCAL",
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
)
