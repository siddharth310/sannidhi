package app.sannidhi.practice

import java.time.LocalDate
import java.time.Month
import java.time.temporal.ChronoUnit

fun anniversary(date: LocalDate, year: Int): LocalDate {
    if (date.month == Month.FEBRUARY && date.dayOfMonth == 29 && !LocalDate.of(year, 1, 1).isLeapYear) {
        return LocalDate.of(year, 2, 28)
    }
    return date.withYear(year)
}

fun nextAnniversary(date: LocalDate, today: LocalDate): LocalDate {
    val thisYear = anniversary(date, today.year)
    return if (thisYear.isBefore(today)) anniversary(date, today.year + 1) else thisYear
}

/** Offsets before the day. "three" is 3 days before and the day itself. */
fun reminderDates(day: LocalDate, remind: String): List<LocalDate> {
    val parts = remind.split(',').map { it.trim() }.filter { it.isNotEmpty() }
    if (parts.size > 1) return parts.flatMap { reminderDates(day, it) }.distinct().sorted()
    val before = when (remind) {
        "week" -> 7
        "day" -> 1
        "on" -> 0
        else -> 3
    }
    val dates = mutableListOf<LocalDate>()
    if (before > 0) dates += day.minusDays(before.toLong())
    dates += day
    return dates.distinct()
}

fun nextFamilyDate(day: FamilyDay, today: LocalDate, starDays: List<LocalDate>): LocalDate? {
    val stored = runCatching { LocalDate.parse(day.date) }.getOrNull() ?: return null
    if (day.byStar) {
        val next = starDays.filter { !it.isBefore(today) }.minOrNull()
        if (next != null) return next
    }
    return nextAnniversary(stored, today)
}

fun daysUntil(today: LocalDate, date: LocalDate): Int = ChronoUnit.DAYS.between(today, date).toInt()
