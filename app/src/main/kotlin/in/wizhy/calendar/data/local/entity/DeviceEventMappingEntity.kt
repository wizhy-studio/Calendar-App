package `in`.wizhy.calendar.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "device_event_mappings",
    indices = [Index(value = ["provider_event_id"], unique = true, name = "idx_mapping_provider")],
)
data class DeviceEventMappingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "provider_event_id")
    val providerEventId: Long,
    @ColumnInfo(name = "provider_calendar_id")
    val providerCalendarId: Long,
    @ColumnInfo(name = "provider_dtstart")
    val providerDtStart: Long? = null,
    @ColumnInfo(name = "provider_dtend")
    val providerDtEnd: Long? = null,
    @ColumnInfo(name = "last_synced_at")
    val lastSyncedAt: Long,
)
