package `in`.wizhy.calendar.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.model.EventTiming
import `in`.wizhy.calendar.domain.recurrence.RecurrenceExpander
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Schedules and cancels exact event reminder alarms via [AlarmManager].
 *
 * Uses a rolling 90-day / max 10-occurrence window for recurring events so system
 * PendingIntent limits are never exceeded.
 */
class ReminderScheduler(private val context: Context) {

    private val alarmManager: AlarmManager
        get() = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleForEvent(
        event: CalendarEvent,
        now: Instant = Instant.now(),
        zone: ZoneId = ZoneId.systemDefault(),
    ) {
        cancelForEvent(event.id)
        if (event.reminders.isEmpty()) return

        val occurrenceStarts = computeNextOccurrences(event, now, zone)
        for ((occIndex, occStart) in occurrenceStarts.withIndex()) {
            val timeLabel = formatReminderText(occStart, event.timing is EventTiming.AllDay, zone)
            for (minutesBefore in event.reminders.distinct()) {
                val triggerAt = occStart.minusSeconds(minutesBefore.toLong() * 60L)
                if (!triggerAt.isAfter(now)) continue

                val requestCode = buildRequestCode(event.id, occIndex, minutesBefore)
                val intent = Intent(context, AlarmReceiver::class.java).apply {
                    putExtra(AlarmReceiver.EXTRA_EVENT_ID, event.id)
                    putExtra(AlarmReceiver.EXTRA_EVENT_TITLE, event.title)
                    putExtra(AlarmReceiver.EXTRA_TIME_LABEL, timeLabel)
                }
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    requestCode,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )

                try {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAt.toEpochMilli(),
                        pendingIntent,
                    )
                } catch (_: SecurityException) {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAt.toEpochMilli(),
                        pendingIntent,
                    )
                }
            }
        }
    }

    fun cancelForEvent(eventId: Long) {
        for (occIndex in 0 until MAX_RECURRING_OCCURRENCES) {
            for (minutesBefore in KNOWN_OFFSETS) {
                val requestCode = buildRequestCode(eventId, occIndex, minutesBefore)
                val intent = Intent(context, AlarmReceiver::class.java)
                val existing = PendingIntent.getBroadcast(
                    context,
                    requestCode,
                    intent,
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
                )
                if (existing != null) {
                    alarmManager.cancel(existing)
                    existing.cancel()
                }
            }
        }
    }

    companion object {
        private const val MAX_RECURRING_OCCURRENCES = 10
        private const val ROLLING_WINDOW_DAYS = 90L
        private val KNOWN_OFFSETS = listOf(0, 5, 10, 15, 30, 60, 1440)
        private val ALL_DAY_REMINDER_TIME = LocalTime.of(9, 0)
        private val TIME_FMT = DateTimeFormatter.ofPattern("EEE, d MMM • h:mm a")
        private val DATE_FMT = DateTimeFormatter.ofPattern("EEE, d MMM")

        internal fun computeNextOccurrences(
            event: CalendarEvent,
            now: Instant,
            zone: ZoneId,
        ): List<Instant> {
            val rule = event.recurrenceRule
            if (rule == null) {
                val singleStart = when (val t = event.timing) {
                    is EventTiming.Timed -> t.start
                    is EventTiming.AllDay -> LocalDateTime.of(t.startDate, ALL_DAY_REMINDER_TIME).atZone(zone).toInstant()
                }
                return listOf(singleStart)
            }

            val today = LocalDateTime.ofInstant(now, zone).toLocalDate()
            val windowEnd = today.plusDays(ROLLING_WINDOW_DAYS)
            val (startDate, localTime) = when (val t = event.timing) {
                is EventTiming.AllDay -> t.startDate to ALL_DAY_REMINDER_TIME
                is EventTiming.Timed -> {
                    val ldt = LocalDateTime.ofInstant(t.start, zone)
                    ldt.toLocalDate() to ldt.toLocalTime()
                }
            }

            return RecurrenceExpander.expandDates(
                rule = rule,
                startDate = startDate,
                windowStart = today,
                windowEnd = windowEnd,
            ).take(MAX_RECURRING_OCCURRENCES).map { occDate ->
                LocalDateTime.of(occDate, localTime).atZone(zone).toInstant()
            }
        }

        internal fun buildRequestCode(eventId: Long, occIndex: Int, minutesBefore: Int): Int {
            var hash = eventId.hashCode()
            hash = 31 * hash + occIndex
            hash = 31 * hash + minutesBefore
            return hash
        }

        private fun formatReminderText(start: Instant, isAllDay: Boolean, zone: ZoneId): String {
            val ldt = LocalDateTime.ofInstant(start, zone)
            return if (isAllDay) {
                "${ldt.toLocalDate().format(DATE_FMT)} (All day)"
            } else {
                ldt.format(TIME_FMT)
            }
        }
    }
}
