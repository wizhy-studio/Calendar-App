package `in`.wizhy.calendar.ics

import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.model.EventTiming
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

data class IcsParseResult(
    val events: List<CalendarEvent>,
    val skippedCount: Int,
)

/**
 * Pure Kotlin RFC 5545 iCalendar (.ics) parser and exporter for VEVENT records.
 */
object IcsCodec {

    private val DATE_BASIC = DateTimeFormatter.BASIC_ISO_DATE
    private val DT_LOCAL = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss")
    private val DT_UTC = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC)

    fun parse(
        icsContent: String,
        targetCalendarId: Long,
        zone: ZoneId = ZoneId.systemDefault(),
    ): IcsParseResult {
        val unfolded = unfoldLines(icsContent)
        val events = mutableListOf<CalendarEvent>()
        var skipped = 0

        var inEvent = false
        var summary: String? = null
        var description: String? = null
        var location: String? = null
        var dtStartRaw: String? = null
        var dtStartParams: String? = null
        var dtEndRaw: String? = null
        var dtEndParams: String? = null

        for (line in unfolded) {
            val trimmed = line.trim()
            when {
                trimmed.equals("BEGIN:VEVENT", ignoreCase = true) -> {
                    inEvent = true
                    summary = null
                    description = null
                    location = null
                    dtStartRaw = null
                    dtStartParams = null
                    dtEndRaw = null
                    dtEndParams = null
                }

                trimmed.equals("END:VEVENT", ignoreCase = true) -> {
                    if (inEvent) {
                        val parsed = buildEvent(
                            calendarId = targetCalendarId,
                            summary = summary,
                            description = description,
                            location = location,
                            dtStartRaw = dtStartRaw,
                            dtStartParams = dtStartParams,
                            dtEndRaw = dtEndRaw,
                            dtEndParams = dtEndParams,
                            zone = zone,
                        )
                        if (parsed != null) {
                            events.add(parsed)
                        } else {
                            skipped++
                        }
                    }
                    inEvent = false
                }

                inEvent -> {
                    val colonIdx = trimmed.indexOf(':')
                    if (colonIdx > 0) {
                        val propPart = trimmed.substring(0, colonIdx)
                        val valuePart = unescapeText(trimmed.substring(colonIdx + 1))
                        val semiIdx = propPart.indexOf(';')
                        val propName = (if (semiIdx > 0) propPart.substring(0, semiIdx) else propPart).uppercase()
                        val params = if (semiIdx > 0) propPart.substring(semiIdx + 1).uppercase() else ""

                        when (propName) {
                            "SUMMARY" -> summary = valuePart
                            "DESCRIPTION" -> description = valuePart
                            "LOCATION" -> location = valuePart
                            "DTSTART" -> {
                                dtStartRaw = valuePart
                                dtStartParams = params
                            }
                            "DTEND" -> {
                                dtEndRaw = valuePart
                                dtEndParams = params
                            }
                        }
                    }
                }
            }
        }

        return IcsParseResult(events = events, skippedCount = skipped)
    }

    fun export(events: List<CalendarEvent>): String {
        val sb = StringBuilder()
        sb.appendLine("BEGIN:VCALENDAR")
        sb.appendLine("VERSION:2.0")
        sb.appendLine("PRODID:-//Wizhy Studio//Wizhy Calendar//EN")
        sb.appendLine("CALSCALE:GREGORIAN")

        for (event in events) {
            sb.appendLine("BEGIN:VEVENT")
            sb.appendLine("UID:wizhy-${event.id}@wizhy.in")
            sb.appendLine("SUMMARY:${escapeText(event.title)}")
            if (!event.description.isNullOrBlank()) {
                sb.appendLine("DESCRIPTION:${escapeText(event.description)}")
            }
            if (!event.location.isNullOrBlank()) {
                sb.appendLine("LOCATION:${escapeText(event.location)}")
            }
            when (val t = event.timing) {
                is EventTiming.AllDay -> {
                    sb.appendLine("DTSTART;VALUE=DATE:${t.startDate.format(DATE_BASIC)}")
                    // RFC 5545 DTEND for VALUE=DATE is exclusive
                    sb.appendLine("DTEND;VALUE=DATE:${t.endDate.plusDays(1).format(DATE_BASIC)}")
                }
                is EventTiming.Timed -> {
                    sb.appendLine("DTSTART:${DT_UTC.format(t.start)}")
                    sb.appendLine("DTEND:${DT_UTC.format(t.end)}")
                }
            }
            sb.appendLine("END:VEVENT")
        }

        sb.appendLine("END:VCALENDAR")
        return sb.toString()
    }

    private fun buildEvent(
        calendarId: Long,
        summary: String?,
        description: String?,
        location: String?,
        dtStartRaw: String?,
        dtStartParams: String?,
        dtEndRaw: String?,
        dtEndParams: String?,
        zone: ZoneId,
    ): CalendarEvent? {
        val title = summary?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val startRaw = dtStartRaw?.trim()?.takeIf { it.isNotEmpty() } ?: return null

        val isDateOnly = (dtStartParams?.contains("VALUE=DATE") == true && !dtStartParams.contains("VALUE=DATE-TIME")) ||
            (startRaw.length == 8 && startRaw.all(Char::isDigit))

        val timing = if (isDateOnly) {
            val startDate = runCatching { LocalDate.parse(startRaw, DATE_BASIC) }.getOrNull() ?: return null
            val endDateRaw = dtEndRaw?.trim()?.let { runCatching { LocalDate.parse(it, DATE_BASIC) }.getOrNull() }
            // RFC 5545 all-day DTEND is exclusive; convert to inclusive endDate
            val inclusiveEnd = if (endDateRaw != null && endDateRaw.isAfter(startDate)) {
                endDateRaw.minusDays(1)
            } else {
                startDate
            }
            EventTiming.AllDay(startDate = startDate, endDate = inclusiveEnd)
        } else {
            val startInstant = parseInstant(startRaw, zone) ?: return null
            val endInstant = dtEndRaw?.trim()?.let { parseInstant(it, zone) }
                ?.takeIf { it.isAfter(startInstant) }
                ?: startInstant.plusSeconds(3600L)
            EventTiming.Timed(start = startInstant, end = endInstant)
        }

        return CalendarEvent(
            calendarId = calendarId,
            title = title,
            description = description?.trim()?.takeIf { it.isNotEmpty() },
            location = location?.trim()?.takeIf { it.isNotEmpty() },
            timing = timing,
        )
    }

    private fun parseInstant(raw: String, zone: ZoneId): Instant? {
        return runCatching {
            if (raw.endsWith("Z", ignoreCase = true)) {
                LocalDateTime.parse(raw.dropLast(1), DT_LOCAL).toInstant(ZoneOffset.UTC)
            } else {
                LocalDateTime.parse(raw, DT_LOCAL).atZone(zone).toInstant()
            }
        }.getOrNull()
    }

    private fun unfoldLines(content: String): List<String> {
        val rawLines = content.replace("\r\n", "\n").replace("\r", "\n").split("\n")
        val unfolded = mutableListOf<String>()
        for (line in rawLines) {
            if ((line.startsWith(" ") || line.startsWith("\t")) && unfolded.isNotEmpty()) {
                unfolded[unfolded.lastIndex] = unfolded.last() + line.drop(1)
            } else {
                unfolded.add(line)
            }
        }
        return unfolded
    }

    private fun escapeText(text: String): String {
        return text
            .replace("\\", "\\\\")
            .replace("\n", "\\n")
            .replace(",", "\\,")
            .replace(";", "\\;")
    }

    private fun unescapeText(text: String): String {
        return text
            .replace("\\n", "\n")
            .replace("\\N", "\n")
            .replace("\\,", ",")
            .replace("\\;", ";")
            .replace("\\\\", "\\")
    }
}
