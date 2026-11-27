package `in`.wizhy.calendar.data.provider

import android.Manifest
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import `in`.wizhy.calendar.data.local.dao.DeviceEventMappingDao
import `in`.wizhy.calendar.data.local.entity.DeviceEventMappingEntity
import java.util.TimeZone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class DeviceCalendarInfo(
    val id: Long,
    val displayName: String,
    val accountName: String,
    val colorInt: Int,
    val isReadOnly: Boolean,
)

data class DeviceCalendarEvent(
    val providerEventId: Long,
    val providerCalendarId: Long,
    val title: String,
    val description: String?,
    val location: String?,
    val isAllDay: Boolean,
    val startMillis: Long,
    val endMillis: Long,
    val calendarName: String,
    val accountName: String,
    val isReadOnly: Boolean,
)

/**
 * Defensive wrapper around Android's [CalendarContract] provider.
 * Never caches permission checks and never throws on unavailable or restricted providers.
 */
class DeviceCalendarProvider(
    private val context: Context,
    private val mappingDao: DeviceEventMappingDao,
) {

    fun hasReadPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALENDAR,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasWritePermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.WRITE_CALENDAR,
        ) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun queryCalendars(): List<DeviceCalendarInfo> = withContext(Dispatchers.IO) {
        if (!hasReadPermission()) return@withContext emptyList()

        val projection = arrayOf(
            CalendarContract.Calendars._ID,
            CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
            CalendarContract.Calendars.ACCOUNT_NAME,
            CalendarContract.Calendars.CALENDAR_COLOR,
            CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL,
        )

        val result = mutableListOf<DeviceCalendarInfo>()
        try {
            context.contentResolver.query(
                CalendarContract.Calendars.CONTENT_URI,
                projection,
                null,
                null,
                "${CalendarContract.Calendars.CALENDAR_DISPLAY_NAME} ASC",
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(CalendarContract.Calendars._ID)
                val nameIdx = cursor.getColumnIndexOrThrow(CalendarContract.Calendars.CALENDAR_DISPLAY_NAME)
                val accIdx = cursor.getColumnIndexOrThrow(CalendarContract.Calendars.ACCOUNT_NAME)
                val colorIdx = cursor.getColumnIndexOrThrow(CalendarContract.Calendars.CALENDAR_COLOR)
                val accessIdx = cursor.getColumnIndexOrThrow(CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL)

                while (cursor.moveToNext()) {
                    val accessLevel = cursor.getInt(accessIdx)
                    val isReadOnly = accessLevel < CalendarContract.Calendars.CAL_ACCESS_CONTRIBUTOR
                    result.add(
                        DeviceCalendarInfo(
                            id = cursor.getLong(idIdx),
                            displayName = cursor.getString(nameIdx) ?: "Device Calendar",
                            accountName = cursor.getString(accIdx) ?: "Local",
                            colorInt = cursor.getInt(colorIdx),
                            isReadOnly = isReadOnly,
                        ),
                    )
                }
            }
        } catch (_: SecurityException) {
            return@withContext emptyList()
        } catch (_: Exception) {
            return@withContext emptyList()
        }
        result
    }

    suspend fun queryInstances(
        startMillis: Long,
        endMillis: Long,
        enabledCalendarIds: Set<Long>,
    ): List<DeviceCalendarEvent> = withContext(Dispatchers.IO) {
        if (!hasReadPermission() || enabledCalendarIds.isEmpty()) return@withContext emptyList()

        val calendarsById = queryCalendars().associateBy { it.id }
        val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
        ContentUris.appendId(builder, startMillis)
        ContentUris.appendId(builder, endMillis)

        val projection = arrayOf(
            CalendarContract.Instances.EVENT_ID,
            CalendarContract.Instances.CALENDAR_ID,
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.DESCRIPTION,
            CalendarContract.Instances.EVENT_LOCATION,
            CalendarContract.Instances.ALL_DAY,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.END,
        )

        val result = mutableListOf<DeviceCalendarEvent>()
        try {
            context.contentResolver.query(
                builder.build(),
                projection,
                null,
                null,
                "${CalendarContract.Instances.BEGIN} ASC",
            )?.use { cursor ->
                val eventIdIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.EVENT_ID)
                val calIdIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.CALENDAR_ID)
                val titleIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.TITLE)
                val descIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.DESCRIPTION)
                val locIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.EVENT_LOCATION)
                val allDayIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.ALL_DAY)
                val beginIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.BEGIN)
                val endIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.END)

                while (cursor.moveToNext()) {
                    val calId = cursor.getLong(calIdIdx)
                    if (calId !in enabledCalendarIds) continue
                    val calInfo = calendarsById[calId]
                    result.add(
                        DeviceCalendarEvent(
                            providerEventId = cursor.getLong(eventIdIdx),
                            providerCalendarId = calId,
                            title = cursor.getString(titleIdx) ?: "(No title)",
                            description = cursor.getString(descIdx),
                            location = cursor.getString(locIdx),
                            isAllDay = cursor.getInt(allDayIdx) == 1,
                            startMillis = cursor.getLong(beginIdx),
                            endMillis = cursor.getLong(endIdx),
                            calendarName = calInfo?.displayName ?: "Device Calendar",
                            accountName = calInfo?.accountName ?: "Device",
                            isReadOnly = calInfo?.isReadOnly ?: true,
                        ),
                    )
                }
            }
        } catch (_: SecurityException) {
            return@withContext emptyList()
        } catch (_: Exception) {
            return@withContext emptyList()
        }
        result
    }

    suspend fun insertEvent(
        providerCalendarId: Long,
        title: String,
        description: String?,
        location: String?,
        startMillis: Long,
        endMillis: Long,
        isAllDay: Boolean,
    ): Long? = withContext(Dispatchers.IO) {
        if (!hasWritePermission()) return@withContext null

        val values = ContentValues().apply {
            put(CalendarContract.Events.CALENDAR_ID, providerCalendarId)
            put(CalendarContract.Events.TITLE, title)
            put(CalendarContract.Events.DESCRIPTION, description)
            put(CalendarContract.Events.EVENT_LOCATION, location)
            put(CalendarContract.Events.DTSTART, startMillis)
            put(CalendarContract.Events.DTEND, endMillis)
            put(CalendarContract.Events.ALL_DAY, if (isAllDay) 1 else 0)
            put(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().id)
        }

        val uri = try {
            context.contentResolver.insert(CalendarContract.Events.CONTENT_URI, values)
        } catch (_: SecurityException) {
            null
        } catch (_: Exception) {
            null
        } ?: return@withContext null

        val providerEventId = uri.lastPathSegment?.toLongOrNull() ?: return@withContext null
        mappingDao.upsert(
            DeviceEventMappingEntity(
                providerEventId = providerEventId,
                providerCalendarId = providerCalendarId,
                providerDtStart = startMillis,
                providerDtEnd = endMillis,
                lastSyncedAt = System.currentTimeMillis(),
            ),
        )
        providerEventId
    }
}
