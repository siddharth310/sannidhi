package app.sannidhi.ui.calendar

import app.sannidhi.time.*

import app.sannidhi.content.CalendarDay

val GOOD_TARA = setOf(2, 4, 6, 8, 9)
val GOOD_CHANDRA = setOf(1, 3, 6, 7, 10, 11)
val RIKTA = setOf(4, 9, 14, 19, 24, 29)
const val AMAVASYA = 30

enum class BuyGrade { Best, Good, NotGood }

enum class BuyWhy { Ok, Rikta, Amavasya, Nakshatra, Weekday, Tara, Chandra }

data class BuyDay(
    val date: LocalDate,
    val grade: BuyGrade,
    val why: BuyWhy,
    val nakshatra: Int,
    val tara: Int?,
    val chandra: Int?,
    val preferredWeekday: Boolean,
    val verify: Boolean = false,
)

data class GoodDayHit(
    val date: LocalDate,
    val nakshatra: Int,
    val tara: Int?,
    val chandra: Int?,
    val preferredWeekday: Boolean,
    val special: Boolean,
    /** [verify] Days after Ugadi stay marked until the Ugadi check is done. The screen does not show this. */
    val verify: Boolean = false,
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
    until: LocalDate? = null,
): List<GoodDayHit> {
    val allowed = starIds.mapNotNull { nakshatraNumber[it] }.toSet()
    val start = today.plusDays(1)
    val end = until ?: today.plusDays(span.toLong())
    val ugadi = nextUgadi(days, today)
    return days.mapNotNull { day ->
        val date = runCatching { LocalDate.parse(day.date) }.getOrNull() ?: return@mapNotNull null
        if (date.isBefore(start) || date.isAfter(end)) return@mapNotNull null
        if (day.tithi in RIKTA || day.tithi == AMAVASYA) return@mapNotNull null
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
            verify = day.verify || (ugadi != null && date.isAfter(ugadi)),
        )
    }.sortedWith(compareBy<GoodDayHit> { !it.preferredWeekday }.thenBy { it.date })
}

/**
 * Next Ugadi after [today]: Chaitra śukla pratipadā as the calendar engine keeps it.
 * Sunrise tithi 1 in nija Chaitra, or the kṣaya day when pratipadā never sits at sunrise.
 */
fun nextUgadi(days: List<CalendarDay>, today: LocalDate): LocalDate? =
    chaitraPratipadaDates(days).firstOrNull { it.isAfter(today) }

fun chaitraPratipadaDates(days: List<CalendarDay>): List<LocalDate> {
    val ordered = days.sortedBy { it.date }
    val found = mutableListOf<LocalDate>()
    for (i in ordered.indices) {
        val day = ordered[i]
        val date = runCatching { LocalDate.parse(day.date) }.getOrNull() ?: continue
        val next = ordered.getOrNull(i + 1)
        if (day.tithi == 1 && day.masa == 1 && !day.adhika) {
            found += date
            continue
        }
        if (day.tithi != 30 || next == null || next.masa != 1 || next.adhika || next.tithi == 1) continue
        val ends = day.tithiEnds?.let { runCatching { LocalDateTime.parse(it.take(16)) }.getOrNull() } ?: continue
        val sunrise = runCatching { date.atTime(LocalTime.parse(day.sunrise)) }.getOrNull() ?: continue
        if (ends.isBefore(sunrise) || ends == sunrise) continue
        val nextDate = runCatching { LocalDate.parse(next.date) }.getOrNull() ?: continue
        val nextSunrise = runCatching { nextDate.atTime(LocalTime.parse(next.sunrise)) }.getOrNull() ?: continue
        if (!ends.isBefore(nextSunrise)) continue
        found += date
    }
    return found
}

fun hitsByMonth(hits: List<GoodDayHit>): List<Pair<YearMonth, List<GoodDayHit>>> =
    hits.groupBy { YearMonth.of(it.date.year, it.date.monthValue) }
        .toList()
        .sortedBy { it.first }
        .map { (month, rows) ->
            month to rows.sortedWith(compareBy<GoodDayHit> { !it.preferredWeekday }.thenBy { it.date })
        }

fun buyDays(
    days: List<CalendarDay>,
    today: LocalDate,
    span: Int,
    starIds: Set<String>,
    weekdays: Set<String>,
    specials: Set<String>,
    nakshatraNumber: Map<String, Int>,
    birthStar: Int?,
    birthRashi: Int?,
    until: LocalDate? = null,
): List<BuyDay> {
    val allowed = starIds.mapNotNull { nakshatraNumber[it] }.toSet()
    val start = today.plusDays(1)
    val end = until ?: today.plusDays(span.toLong())
    val ugadi = nextUgadi(days, today)
    return days.mapNotNull { day ->
        val date = runCatching { LocalDate.parse(day.date) }.getOrNull() ?: return@mapNotNull null
        if (date.isBefore(start) || date.isAfter(end)) return@mapNotNull null
        val marks = day.observances.map { it.removePrefix("obs.") }.toSet()
        val special = specials.any { it in marks }
        val starOk = special || day.nakshatra in allowed || (day.nextNakshatra != null && day.nextNakshatra in allowed)
        val preferred = weekdayCode(date.dayOfWeek) in weekdays
        val tara = birthStar?.let { taraNumber(it, day.nakshatra) }
        val chandra = if (birthStar != null && birthRashi != null) chandraHouse(day.moonRashi, birthRashi) else null
        val taraOk = birthStar == null || tara in GOOD_TARA
        val chandraOk = birthRashi == null || chandra == null || chandra in GOOD_CHANDRA
        val personOk = taraOk && chandraOk
        val (grade, why) = when {
            day.tithi == AMAVASYA -> BuyGrade.NotGood to BuyWhy.Amavasya
            day.tithi in RIKTA -> BuyGrade.NotGood to BuyWhy.Rikta
            !starOk -> BuyGrade.NotGood to BuyWhy.Nakshatra
            !personOk && !taraOk -> BuyGrade.NotGood to BuyWhy.Tara
            !personOk -> BuyGrade.NotGood to BuyWhy.Chandra
            !preferred -> BuyGrade.Good to BuyWhy.Weekday
            else -> BuyGrade.Best to BuyWhy.Ok
        }
        BuyDay(
            date = date,
            grade = grade,
            why = why,
            nakshatra = day.nakshatra,
            tara = tara,
            chandra = chandra,
            preferredWeekday = preferred,
            verify = day.verify || (ugadi != null && date.isAfter(ugadi)),
        )
    }.sortedBy { it.date }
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
