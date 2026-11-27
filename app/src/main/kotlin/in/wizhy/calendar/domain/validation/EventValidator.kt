package `in`.wizhy.calendar.domain.validation

import `in`.wizhy.calendar.domain.model.EventTiming

data class EventValidationResult(
    val titleError: String? = null,
    val timingError: String? = null,
    val calendarError: String? = null,
) {
    val isValid: Boolean
        get() = titleError == null && timingError == null && calendarError == null
}

/**
 * Validates user-entered event fields without silently mutating dates or times.
 */
object EventValidator {

    fun validate(
        title: String,
        timing: EventTiming,
        calendarId: Long,
    ): EventValidationResult {
        val titleError = when {
            title.isBlank() -> "Event title is required."
            title.length > 200 -> "Event title must be 200 characters or fewer."
            else -> null
        }

        val timingError = when (timing) {
            is EventTiming.AllDay -> {
                if (timing.endDate.isBefore(timing.startDate)) {
                    "End date cannot be before start date."
                } else {
                    null
                }
            }
            is EventTiming.Timed -> {
                if (!timing.end.isAfter(timing.start)) {
                    "End time must be after start time."
                } else {
                    null
                }
            }
        }

        val calendarError = if (calendarId <= 0L) {
            "Please select a calendar."
        } else {
            null
        }

        return EventValidationResult(
            titleError = titleError,
            timingError = timingError,
            calendarError = calendarError,
        )
    }
}
