package `in`.wizhy.calendar.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import `in`.wizhy.calendar.data.local.entity.DeviceEventMappingEntity

@Dao
interface DeviceEventMappingDao {

    @Query("SELECT * FROM device_event_mappings WHERE provider_event_id = :providerEventId LIMIT 1")
    suspend fun getByProviderEventId(providerEventId: Long): DeviceEventMappingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(mapping: DeviceEventMappingEntity): Long

    @Query("DELETE FROM device_event_mappings WHERE provider_event_id = :providerEventId")
    suspend fun deleteByProviderEventId(providerEventId: Long)
}
