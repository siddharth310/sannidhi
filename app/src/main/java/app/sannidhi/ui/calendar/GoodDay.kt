package app.sannidhi.ui.calendar

import app.sannidhi.content.CalendarDay
import java.time.DayOfWeek
import java.time.LocalDate

val GOOD_TARA = setOf(2, 4, 6, 8, 9)
val GOOD_CHANDRA = setOf(1, 3, 6, 7, 10, 11)
val RIKTA = setOf(4, 9, 14, 19, 24, 29, 30)

data class GoodDayHit(
    val date: LocalDate,
    val nakshatra: Int,
    val tara: Int?,
    val chandra: Int?,
    val preferredWeekday: Boolean,
    val special: Boolean,
)

fun taraNumber(birth: Int, day: Int): Int {
    val count = ((day - birth + 27) % 27) + 1
    val tara = count % 9
    return if (tara == 0) 9 else tara
}

fun chandraHouse(moon: Int, person: Int): Int = ((moon - person + 12) % 12) + 1

fun findGoodDays(
    days: List<CalendarDay>,
    today: LocalDate,
    span: Int,
    starIds: Set<String>,
    weekdays: Set<String>,
    specials: Set<String>,
    nakshatraNumber: Map<String, Int>,
    birthStar: Int?,
    birthRashi: Int?,
): List<GoodDayHit> {
    val allowed = starIds.mapNotNull { nakshatraNumber[it] }.toSet()
    val start = today.plusDays(1)
    val end = today.plusDays(span.toLong())
    return days.mapNotNull { day ->
        val date = runCatching { LocalDate.parse(day.date) }.getOrNull() ?: return@mapNotNull null
        if (date.isBefore(start) || date.isAfter(end)) return@mapNotNull null
        if (day.tithi in RIKTA) return@mapNotNull null
        val marks = day.observances.map { it.removePrefix("obs.") }.toSet()
        val special = specials.any { it in marks }
        val starOk = day.nakshatra in allowed || (day.nextNakshatra != null && day.nextNakshatra in allowed)
        if (!special && !starOk) return@mapNotNull null
        val tara = birthStar?.let { taraNumber(it, day.nakshatra) }
        val chandra = if (birthStar != null && birthRashi != null) chandraHouse(day.moonRashi, birthRashi) else null
        if (!special && birthStar != null) {
            if (tara !in GOOD_TARA) return@mapNotNull null
            if (chandra != null && chandra !in GOOD_CHANDRA) return@mapNotNull null
        }
        GoodDayHit(
            date = date,
            nakshatra = day.nakshatra,
            tara = if (special) null else tara,
            chandra = if (special) null else chandra,
            preferredWeekday = weekdayCode(date.dayOfWeek) in weekdays,
            special = special,
        )
    }.sortedWith(compareBy<GoodDayHit> { !it.preferredWeekday }.thenBy { it.date })
}

fun weekdayCode(day: DayOfWeek): String = when (day) {
    DayOfWeek.MONDAY -> "mon"
    DayOfWeek.TUESDAY -> "tue"
    DayOfWeek.WEDNESDAY -> "wed"
    DayOfWeek.THURSDAY -> "thu"
    DayOfWeek.FRIDAY -> "fri"
    DayOfWeek.SATURDAY -> "sat"
    DayOfWeek.SUNDAY -> "sun"
}
