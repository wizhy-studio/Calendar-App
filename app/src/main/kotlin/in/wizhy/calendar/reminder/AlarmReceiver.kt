package `in`.wizhy.calendar.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val eventId = intent.getLongExtra(EXTRA_EVENT_ID, -1L)
        if (eventId <= 0L) return
        val title = intent.getStringExtra(EXTRA_EVENT_TITLE) ?: "Upcoming event"
        val timeLabel = intent.getStringExtra(EXTRA_TIME_LABEL) ?: ""

        NotificationHelper.showEventReminder(
            context = context,
            eventId = eventId,
            title = title,
            timeLabel = timeLabel,
        )
    }

    companion object {
        const val EXTRA_EVENT_ID = "extra_event_id"
        const val EXTRA_EVENT_TITLE = "extra_event_title"
        const val EXTRA_TIME_LABEL = "extra_time_label"
    }
}
