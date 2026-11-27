package `in`.wizhy.calendar.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import `in`.wizhy.calendar.WizhyCalendarApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Reschedules all future event reminders after device reboot, app update,
 * timezone change, or system time change.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action !in SUPPORTED_ACTIONS) return

        val pendingResult = goAsync()
        val app = context.applicationContext as? WizhyCalendarApp
        if (app == null) {
            pendingResult.finish()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val scheduler = ReminderScheduler(context.applicationContext)
                val events = app.eventRepository.getAllEvents()
                for (event in events) {
                    if (event.reminders.isNotEmpty()) {
                        scheduler.scheduleForEvent(event)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private val SUPPORTED_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
        )
    }
}
