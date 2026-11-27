package `in`.wizhy.calendar.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import `in`.wizhy.calendar.data.local.dao.CalendarDao
import `in`.wizhy.calendar.data.local.dao.EventDao
import `in`.wizhy.calendar.data.local.entity.CalendarEntity
import `in`.wizhy.calendar.data.local.entity.EventEntity

@Database(
    entities = [
        CalendarEntity::class,
        EventEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class WizhyCalendarDatabase : RoomDatabase() {

    abstract fun calendarDao(): CalendarDao
    abstract fun eventDao(): EventDao

    companion object {
        private const val DB_NAME = "wizhy_calendar.db"

        fun create(context: Context): WizhyCalendarDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                WizhyCalendarDatabase::class.java,
                DB_NAME,
            )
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
