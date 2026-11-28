package app.sannidhi.ui.v4

import app.sannidhi.content.CalendarDay
import app.sannidhi.content.ContentRepository
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class StageKind { Pre, During, Post }

data class StageFacts(
    val kind: StageKind,
    val daysUntil: Int,
    val prepareFirst: Boolean,
    val dayNumber: Int,
    val dayCount: Int,
)

/** Days that carry [festivalId], grouped into one occurrence when they sit within a day of each other. */
fun festivalSpans(days: List<CalendarDay>, festivalId: String): List<List<LocalDate>> {
    val dates = days.mapNotNull { day ->
        if (festivalId in day.observances) LocalDate.parse(day.date) else null
    }.sorted()
    val spans = mutableListOf<MutableList<LocalDate>>()
    for (date in dates) {
        val open = spans.lastOrNull()
        if (open != null && ChronoUnit.DAYS.between(open.last(), date) <= 2) open += date
        else spans += mutableListOf(date)
    }
    return spans
}

/**
 * Which stage the festival page opens on.
 * [daysUntil] is days until the next start, 0 on a festival day, and negative after it.
 * -1 with [StageKind.Pre] means the carried years have no next date.
 */
fun stageFacts(today: LocalDate, spans: List<List<LocalDate>>, preDays: Int, postDays: Int): StageFacts {
    val holding = spans.firstOrNull { !today.isBefore(it.first()) && !today.isAfter(it.last()) }
    if (holding != null) {
        val number = holding.count { !it.isAfter(today) }.coerceAtLeast(1)
        return StageFacts(StageKind.During, 0, false, number, holding.size)
    }
    val next = spans.firstOrNull { it.first().isAfter(today) }
    if (next != null) {
        val until = ChronoUnit.DAYS.between(today, next.first()).toInt()
        return StageFacts(StageKind.Pre, until, until in 1..preDays, 0, next.size)
    }
    val previous = spans.lastOrNull { it.last().isBefore(today) }
    if (previous != null) {
        val after = ChronoUnit.DAYS.between(previous.last(), today).toInt()
        if (after in 1..postDays) return StageFacts(StageKind.Post, -after, false, 0, previous.size)
    }
    return StageFacts(StageKind.Pre, -1, false, 0, 0)
}

suspend fun carriedDays(repository: ContentRepository, cityId: String, today: LocalDate): List<CalendarDay> {
    if (cityId.isBlank()) return emptyList()
    val year = repository.calendarYear(cityId, today) ?: return emptyList()
    val out = year.days.toMutableList()
    val next = runCatching { LocalDate.parse(year.end).plusDays(1) }.getOrNull() ?: return out
    repository.calendarYear(cityId, next)?.let { out += it.days }
    return out
}
