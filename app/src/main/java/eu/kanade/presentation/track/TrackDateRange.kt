package eu.kanade.presentation.track

import java.time.LocalDate
import java.time.temporal.ChronoField

internal fun trackDateRange(
    editingStart: Boolean,
    started: LocalDate?,
    finished: LocalDate?,
    today: LocalDate,
): ClosedRange<LocalDate> {
    val first = LocalDate.of(1900, 1, 1)
    return if (editingStart) {
        first..minOf(today, finished ?: today)
    } else {
        maxOf(first, started ?: first)..today
    }
}

internal fun ClosedRange<LocalDate>.valuesFor(field: ChronoField, date: LocalDate): IntRange {
    return when (field) {
        ChronoField.YEAR -> start.year..endInclusive.year
        ChronoField.MONTH_OF_YEAR -> {
            val first = if (date.year == start.year) start.monthValue else 1
            val last = if (date.year == endInclusive.year) endInclusive.monthValue else 12
            first..last
        }
        ChronoField.DAY_OF_MONTH -> {
            val month = date.withDayOfMonth(1)
            val first = if (month == start.withDayOfMonth(1)) start.dayOfMonth else 1
            val last = if (month == endInclusive.withDayOfMonth(1)) endInclusive.dayOfMonth else date.lengthOfMonth()
            first..last
        }
        else -> error("Unsupported date field: $field")
    }
}
