package `in`.wizhy.calendar.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import `in`.wizhy.calendar.ui.theme.ThemeMode
import java.time.DayOfWeek
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "wizhy_preferences")

enum class TimeFormatPreference(val label: String) {
    SYSTEM("Follow system"),
    H12("12-hour"),
    H24("24-hour"),
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val timeFormat: TimeFormatPreference = TimeFormatPreference.SYSTEM,
    val weekStart: DayOfWeek = DayOfWeek.MONDAY,
    val defaultReminderMinutes: Int = 15,
)

class UserPreferencesRepository(private val context: Context) {

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val theme = prefs[KEY_THEME]
            ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: ThemeMode.SYSTEM
        val timeFmt = prefs[KEY_TIME_FORMAT]
            ?.let { runCatching { TimeFormatPreference.valueOf(it) }.getOrNull() }
            ?: TimeFormatPreference.SYSTEM
        val weekStart = prefs[KEY_WEEK_START]
            ?.let { runCatching { DayOfWeek.valueOf(it) }.getOrNull() }
            ?: DayOfWeek.MONDAY
        val defaultReminder = prefs[KEY_DEFAULT_REMINDER] ?: 15

        UserPreferences(
            themeMode = theme,
            timeFormat = timeFmt,
            weekStart = weekStart,
            defaultReminderMinutes = defaultReminder,
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[KEY_THEME] = mode.name }
    }

    suspend fun setTimeFormat(format: TimeFormatPreference) {
        context.dataStore.edit { it[KEY_TIME_FORMAT] = format.name }
    }

    suspend fun setWeekStart(day: DayOfWeek) {
        context.dataStore.edit { it[KEY_WEEK_START] = day.name }
    }

    suspend fun setDefaultReminderMinutes(minutes: Int) {
        context.dataStore.edit { it[KEY_DEFAULT_REMINDER] = minutes }
    }

    companion object {
        private val KEY_THEME = stringPreferencesKey("theme_mode")
        private val KEY_TIME_FORMAT = stringPreferencesKey("time_format")
        private val KEY_WEEK_START = stringPreferencesKey("week_start")
        private val KEY_DEFAULT_REMINDER = intPreferencesKey("default_reminder_minutes")
    }
}
