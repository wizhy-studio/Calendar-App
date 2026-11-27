package `in`.wizhy.calendar.ui.screens.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ImportExport
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import `in`.wizhy.calendar.data.preferences.TimeFormatPreference
import `in`.wizhy.calendar.data.preferences.UserPreferences
import `in`.wizhy.calendar.ui.components.WizhyInfoSheet
import `in`.wizhy.calendar.ui.theme.LocalWizhySpacing
import `in`.wizhy.calendar.ui.theme.ThemeMode
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

private val DEFAULT_REMINDER_OPTIONS: List<Pair<Int, String>> = listOf(
    -1 to "No default reminder",
    0 to "At event time",
    5 to "5 minutes before",
    15 to "15 minutes before",
    30 to "30 minutes before",
    60 to "1 hour before",
    1440 to "1 day before",
)

private val WEEK_START_OPTIONS = listOf(
    DayOfWeek.MONDAY,
    DayOfWeek.SUNDAY,
    DayOfWeek.SATURDAY,
)

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onThemeModeChange: (ThemeMode) -> Unit,
    onTimeFormatChange: (TimeFormatPreference) -> Unit,
    onWeekStartChange: (DayOfWeek) -> Unit,
    onDefaultReminderChange: (Int) -> Unit,
    onOpenDeviceIntegration: () -> Unit,
    onOpenImportExport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val spacing = LocalWizhySpacing.current

    var showThemeSheet by remember { mutableStateOf(false) }
    var showTimeFormatSheet by remember { mutableStateOf(false) }
    var showWeekStartSheet by remember { mutableStateOf(false) }
    var showDefaultReminderSheet by remember { mutableStateOf(false) }
    var showAboutSheet by remember { mutableStateOf(false) }

    val locale = Locale.getDefault()
    val weekStartLabel = preferences.weekStart.getDisplayName(TextStyle.FULL, locale)
    val defaultReminderLabel = DEFAULT_REMINDER_OPTIONS
        .firstOrNull { it.first == preferences.defaultReminderMinutes }?.second
        ?: "${preferences.defaultReminderMinutes} minutes before"

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.screen, vertical = spacing.sm),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        SettingsGroupCard(title = "Appearance") {
            SettingsRow(
                icon = Icons.Rounded.Palette,
                title = "Theme",
                subtitle = preferences.themeMode.label,
                onClick = { showThemeSheet = true },
            )
        }

        SettingsGroupCard(title = "Calendar & Time") {
            SettingsRow(
                icon = Icons.Rounded.Schedule,
                title = "Time format",
                subtitle = preferences.timeFormat.label,
                onClick = { showTimeFormatSheet = true },
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SettingsRow(
                icon = Icons.Rounded.CalendarToday,
                title = "Week starts on",
                subtitle = weekStartLabel,
                onClick = { showWeekStartSheet = true },
            )
        }

        SettingsGroupCard(title = "Reminders & Notifications") {
            SettingsRow(
                icon = Icons.Rounded.Notifications,
                title = "Default reminder",
                subtitle = defaultReminderLabel,
                onClick = { showDefaultReminderSheet = true },
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SettingsRow(
                icon = Icons.Rounded.NotificationsActive,
                title = "System notification settings",
                subtitle = "Manage notification channels and sound",
                onClick = {
                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    }
                    runCatching { context.startActivity(intent) }
                },
            )
        }

        SettingsGroupCard(title = "Calendars & Data") {
            SettingsRow(
                icon = Icons.Rounded.PhoneAndroid,
                title = "Device calendar integration",
                subtitle = "Optionally view Android device calendars",
                onClick = onOpenDeviceIntegration,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SettingsRow(
                icon = Icons.Rounded.ImportExport,
                title = "Import & export (.ics)",
                subtitle = "iCalendar backup and restore via file picker",
                onClick = onOpenImportExport,
            )
        }

        SettingsGroupCard(title = "About") {
            SettingsRow(
                icon = Icons.Rounded.Info,
                title = "Wizhy Calendar",
                subtitle = "Version 1.0.0 • Offline-first • Wizhy Studio",
                onClick = { showAboutSheet = true },
            )
        }

        Spacer(modifier = Modifier.height(spacing.lg))
    }

    if (showThemeSheet) {
        OptionPickerSheet(
            title = "Choose theme",
            options = ThemeMode.entries.map { it to it.label },
            selected = preferences.themeMode,
            onSelect = {
                onThemeModeChange(it)
                showThemeSheet = false
            },
            onDismiss = { showThemeSheet = false },
        )
    }

    if (showTimeFormatSheet) {
        OptionPickerSheet(
            title = "Time format",
            options = TimeFormatPreference.entries.map { it to it.label },
            selected = preferences.timeFormat,
            onSelect = {
                onTimeFormatChange(it)
                showTimeFormatSheet = false
            },
            onDismiss = { showTimeFormatSheet = false },
        )
    }

    if (showWeekStartSheet) {
        OptionPickerSheet(
            title = "Week starts on",
            options = WEEK_START_OPTIONS.map { it to it.getDisplayName(TextStyle.FULL, locale) },
            selected = preferences.weekStart,
            onSelect = {
                onWeekStartChange(it)
                showWeekStartSheet = false
            },
            onDismiss = { showWeekStartSheet = false },
        )
    }

    if (showDefaultReminderSheet) {
        OptionPickerSheet(
            title = "Default reminder",
            options = DEFAULT_REMINDER_OPTIONS,
            selected = preferences.defaultReminderMinutes,
            onSelect = {
                onDefaultReminderChange(it)
                showDefaultReminderSheet = false
            },
            onDismiss = { showDefaultReminderSheet = false },
        )
    }

    if (showAboutSheet) {
        WizhyInfoSheet(
            title = "About Wizhy Calendar",
            onDismiss = { showAboutSheet = false },
        ) {
            Text(
                text = "Wizhy Calendar is an offline-first native Android calendar built by Wizhy Studio. " +
                    "All personal event data stays on your device with no mandatory account, no ads, and no tracking.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun <T> OptionPickerSheet(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    val spacing = LocalWizhySpacing.current
    WizhyInfoSheet(title = title, onDismiss = onDismiss) {
        options.forEach { (value, label) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clickable(role = Role.RadioButton) { onSelect(value) }
                    .padding(horizontal = spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = value == selected, onClick = null)
                Spacer(modifier = Modifier.width(spacing.md))
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    content: @Composable () -> Unit,
) {
    val spacing = LocalWizhySpacing.current
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = spacing.xs, bottom = spacing.xs),
        )
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = MaterialTheme.shapes.medium,
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val spacing = LocalWizhySpacing.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = spacing.lg, vertical = spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.width(spacing.lg))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
