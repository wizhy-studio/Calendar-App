package `in`.wizhy.calendar.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import `in`.wizhy.calendar.data.local.dao.CalendarDao
import `in`.wizhy.calendar.data.local.dao.DeviceEventMappingDao
import `in`.wizhy.calendar.data.local.dao.EventDao
import `in`.wizhy.calendar.data.local.dao.RecurrenceExceptionDao
import `in`.wizhy.calendar.data.local.dao.RecurrenceRuleDao
import `in`.wizhy.calendar.data.local.dao.ReminderDao
import `in`.wizhy.calendar.data.local.entity.CalendarEntity
import `in`.wizhy.calendar.data.local.entity.DeviceEventMappingEntity
import `in`.wizhy.calendar.data.local.entity.EventEntity
import `in`.wizhy.calendar.data.local.entity.RecurrenceExceptionEntity
import `in`.wizhy.calendar.data.local.entity.RecurrenceRuleEntity
import `in`.wizhy.calendar.data.local.entity.ReminderEntity

@Database(
    entities = [
        CalendarEntity::class,
        EventEntity::class,
        RecurrenceRuleEntity::class,
        RecurrenceExceptionEntity::class,
        ReminderEntity::class,
        DeviceEventMappingEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
abstract class WizhyCalendarDatabase : RoomDatabase() {

    abstract fun calendarDao(): CalendarDao
    abstract fun eventDao(): EventDao
    abstract fun recurrenceRuleDao(): RecurrenceRuleDao
    abstract fun recurrenceExceptionDao(): RecurrenceExceptionDao
    abstract fun reminderDao(): ReminderDao
    abstract fun deviceEventMappingDao(): DeviceEventMappingDao

    companion object {
        private const val DB_NAME = "wizhy_calendar.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE events ADD COLUMN recurrence_id INTEGER")
                db.execSQL("ALTER TABLE events ADD COLUMN original_instance_date TEXT")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_events_recurrence ON events(recurrence_id)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS recurrence_rules (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        event_id INTEGER NOT NULL,
                        frequency TEXT NOT NULL,
                        interval_val INTEGER NOT NULL DEFAULT 1,
                        by_day TEXT,
                        end_type TEXT NOT NULL,
                        until_date TEXT,
                        count INTEGER
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_rrule_event ON recurrence_rules(event_id)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS recurrence_exceptions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        recurrence_id INTEGER NOT NULL,
                        instance_key TEXT NOT NULL,
                        exception_type TEXT NOT NULL DEFAULT 'EXCLUDED',
                        exception_event_id INTEGER,
                        FOREIGN KEY(recurrence_id) REFERENCES recurrence_rules(id) ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_exc_recurrence ON recurrence_exceptions(recurrence_id)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS reminders (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        event_id INTEGER NOT NULL,
                        minutes_before INTEGER NOT NULL,
                        method TEXT NOT NULL DEFAULT 'NOTIFICATION',
                        FOREIGN KEY(event_id) REFERENCES events(id) ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_reminders_event ON reminders(event_id)")
            }
        }

        /**
         * Explicit non-destructive migration from v2 (Phase 6) to v3 (Phase 7: device calendar mappings).
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS device_event_mappings (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        provider_event_id INTEGER NOT NULL,
                        provider_calendar_id INTEGER NOT NULL,
                        provider_dtstart INTEGER,
                        provider_dtend INTEGER,
                        last_synced_at INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS idx_mapping_provider ON device_event_mappings(provider_event_id)",
                )
            }
        }

        fun create(context: Context): WizhyCalendarDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                WizhyCalendarDatabase::class.java,
                DB_NAME,
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .addCallback(
                    object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            val now = System.currentTimeMillis()
                            db.execSQL(
                                """
                                INSERT INTO calendars (name, color_key, is_visible, is_default, sort_order, created_at)
                                VALUES ('Personal', 'BLUE', 1, 1, 0, $now)
                                """.trimIndent(),
                            )
                        }
                    },
                )
                .build()
        }
    }
}
