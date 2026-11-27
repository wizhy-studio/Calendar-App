package `in`.wizhy.calendar.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import `in`.wizhy.calendar.MainActivity
import `in`.wizhy.calendar.R
import `in`.wizhy.calendar.WizhyCalendarApp
import `in`.wizhy.calendar.domain.calendar.AgendaBuilder
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Native Android home-screen widget displaying today's date, upcoming events from Room,
 * a tap-to-open-calendar action, and a '+' shortcut to create a new event.
 */
class WizhyWidgetReceiver : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val pendingResult = goAsync()
        val app = context.applicationContext as? WizhyCalendarApp
        if (app == null) {
            pendingResult.finish()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val today = LocalDate.now()
                val events = app.eventRepository.getAllEvents()
                val calendars = app.calendarRepository.observeCalendars().first().associateBy { it.id }
                val upcoming = AgendaBuilder.buildAgenda(
                    events = events,
                    calendarsById = calendars,
                    fromDate = today,
                    toDate = today.plusDays(7),
                )

                val dateTitle = today.format(DateTimeFormatter.ofPattern("EEE, d MMM"))
                val lines = upcoming.flatMap { group ->
                    val prefix = if (group.date == today) "" else "${group.date.format(DateTimeFormatter.ofPattern("d MMM"))} • "
                    group.events.map { ev -> "$prefix${ev.timeLabel} — ${ev.title}" }
                }.take(4)

                val bodyText = if (lines.isEmpty()) {
                    "No upcoming events"
                } else {
                    lines.joinToString("\n")
                }

                val openAppIntent = Intent(context, MainActivity::class.java)
                val openAppPending = PendingIntent.getActivity(
                    context,
                    1001,
                    openAppIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )

                val createIntent = Intent(context, MainActivity::class.java).apply {
                    putExtra(EXTRA_OPEN_CREATE_EVENT, true)
                }
                val createPending = PendingIntent.getActivity(
                    context,
                    1002,
                    createIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )

                for (widgetId in appWidgetIds) {
                    val views = RemoteViews(context.packageName, R.layout.wizhy_widget).apply {
                        setTextViewText(R.id.widget_date_title, dateTitle)
                        setTextViewText(R.id.widget_events_text, bodyText)
                        setOnClickPendingIntent(R.id.widget_root, openAppPending)
                        setOnClickPendingIntent(R.id.widget_add_button, createPending)
                    }
                    appWidgetManager.updateAppWidget(widgetId, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val EXTRA_OPEN_CREATE_EVENT = "extra_open_create_event"

        fun notifyDataChanged(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, WizhyWidgetReceiver::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                val intent = Intent(context, WizhyWidgetReceiver::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(intent)
            }
        }
    }
}
