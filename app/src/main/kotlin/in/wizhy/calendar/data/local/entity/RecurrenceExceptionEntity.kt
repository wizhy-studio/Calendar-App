package `in`.wizhy.calendar.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "recurrence_exceptions",
    foreignKeys = [
        ForeignKey(
            entity = RecurrenceRuleEntity::class,
            parentColumns = ["id"],
            childColumns = ["recurrence_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["recurrence_id"], name = "idx_exc_recurrence")],
)
data class RecurrenceExceptionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "recurrence_id")
    val recurrenceId: Long,
    @ColumnInfo(name = "instance_key")
    val instanceKey: String,
    @ColumnInfo(name = "exception_type")
    val exceptionType: String = "EXCLUDED",
    @ColumnInfo(name = "exception_event_id")
    val exceptionEventId: Long? = null,
)
