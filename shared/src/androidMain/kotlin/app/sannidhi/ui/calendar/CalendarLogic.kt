package app.sannidhi.ui.calendar

import app.sannidhi.content.CalendarDay
import app.sannidhi.content.ContentRepository
import app.sannidhi.content.Lang
import app.sannidhi.content.Labels
import app.sannidhi.content.Master
import app.sannidhi.content.Sacred
import app.sannidhi.settings.AppSettings
import app.sannidhi.ui.puja.MantraScript
import app.sannidhi.ui.puja.mantraView
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.WeekFields
import java.util.Locale

/** Panchāṅgam dates and clock times in the calendar files are India civil time. */
val INDIA: ZoneId = ZoneId.of("Asia/Kolkata")

/**
 * The TTD day for [now], which may be a clock in any zone.
 * A pinned debug date is used as written.
 */
fun panchangamDate(debugToday: String? = null, now: ZonedDateTime = ZonedDateTime.now(INDIA)): LocalDate {
    val pinned = debugToday?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    return pinned ?: now.withZoneSameInstant(INDIA).toLocalDate()
}

/** Wall clock in India on [day], so a good-time window can be compared with "now". */
fun indiaNow(day: LocalDate, now: Instant = Instant.now()): LocalDateTime =
    day.atTime(now.atZone(INDIA).toLocalTime())

/** How long until the next India midnight. The calendar rolls over then, not at the phone's midnight. */
fun untilIndiaMidnight(now: Instant = Instant.now()): Duration {
    val there = now.atZone(INDIA)
    val next = there.toLocalDate().plusDays(1).atStartOfDay(INDIA).toInstant()
    return Duration.between(now, next).coerceAtLeast(Duration.ofSeconds(1))
}

fun appLocale(lang: Lang): Locale = when (lang) {
    Lang.te -> Locale.forLanguageTag("te-IN")
    Lang.hi -> Locale.forLanguageTag("hi-IN")
    Lang.en -> Locale.forLanguageTag("en-IN")
}

/** Monday or Sunday, whichever this language's locale uses. */
fun weekStart(lang: Lang): DayOfWeek = WeekFields.of(appLocale(lang)).firstDayOfWeek

/** Telugu chip always reads the Telugu line, even when the app language is Hindi or English. */
private fun nameLang(script: MantraScript, app: Lang): Lang =
    if (script == MantraScript.Telugu) Lang.te else app

fun sacredName(sacred: Sacred, script: MantraScript, app: Lang): String =
    sacred.pick(mantraView(script), nameLang(script, app))

fun tithiName(master: Master, day: CalendarDay, script: MantraScript, app: Lang): String =
    Labels.tithi(master, day, mantraView(script), nameLang(script, app))

fun masaName(master: Master, day: CalendarDay, script: MantraScript, app: Lang): String =
    Labels.masa(master, day, mantraView(script), nameLang(script, app))

fun nakshatraName(master: Master, day: CalendarDay, script: MantraScript, app: Lang): String =
    Labels.nakshatra(master, day, mantraView(script), nameLang(script, app))

fun rashiName(master: Master, n: Int, script: MantraScript, app: Lang): String =
    Labels.rashi(master, n, mantraView(script), nameLang(script, app))

/** "9:32 pm" from a calendar end field such as 2026-10-11T21:32. Sunrise stays HH:mm. */
fun clock12(raw: String?, lang: Lang): String? {
    if (raw.isNullOrBlank()) return null
    val timePart = raw.substringAfter('T', raw).take(5)
    val time = runCatching { LocalTime.parse(timePart) }.getOrNull() ?: return null
    val hour12 = if (time.hour % 12 == 0) 12 else time.hour % 12
    val hm = "$hour12:${time.minute.toString().padStart(2, '0')}"
    val afternoon = time.hour >= 12
    val half = when (lang) {
        Lang.en -> if (afternoon) "pm" else "am"
        Lang.hi -> if (afternoon) "अपराह्न" else "पूर्वाह्न"
        Lang.te -> if (afternoon) "సాయంత్రం" else "ఉదయం"
    }
    return "$hm $half"
}

/**
 * A calendar clock, stored in India time, shown in [phone]'s zone.
 * When the phone is not on India time, the India clock is kept beside it.
 * [istDay] is the civil date for a sunrise or sunset stored as HH:mm.
 */
fun showClock(
    raw: String?,
    lang: Lang,
    istDay: LocalDate? = null,
    phone: ZoneId = ZoneId.systemDefault(),
): String? {
    val ist = istLocal(raw, istDay) ?: return null
    val there = ZonedDateTime.of(ist, INDIA)
    val shown = clock12(there.withZoneSameInstant(phone).toLocalTime().toString(), lang) ?: return null
    if (phone.rules.getOffset(there.toInstant()) == INDIA.rules.getOffset(there.toInstant())) return shown
    val beside = clock12(ist.toLocalTime().toString(), lang) ?: return shown
    return "$shown · IST $beside"
}

private fun istLocal(raw: String?, istDay: LocalDate?): LocalDateTime? {
    if (raw.isNullOrBlank()) return null
    if ('T' in raw) return runCatching { LocalDateTime.parse(raw.take(16)) }.getOrNull()
    val time = runCatching { LocalTime.parse(raw.take(5)) }.getOrNull() ?: return null
    return istDay?.atTime(time)
}

fun showIst(moment: LocalDateTime, lang: Lang, phone: ZoneId = ZoneId.systemDefault()): String =
    showClock(moment.toString().take(16), lang, phone = phone).orEmpty()

fun civilDate(date: LocalDate, lang: Lang): String =
    date.format(DateTimeFormatter.ofPattern("EEE d MMM yyyy", appLocale(lang)))

fun civilMonth(month: YearMonth, lang: Lang): String =
    month.atDay(1).format(DateTimeFormatter.ofPattern("MMMM yyyy", appLocale(lang)))

fun weekdayShort(day: DayOfWeek, lang: Lang): String {
    // 4 Jan 2026 is a Sunday. Sunday's DayOfWeek value is 7, so value % 7 lands on that Sunday.
    val sunday = LocalDate.of(2026, 1, 4)
    val target = sunday.plusDays((day.value % 7).toLong())
    return target.format(DateTimeFormatter.ofPattern("EEE", appLocale(lang)))
}

/** Leading blank cells so day 1 sits under the locale's first weekday. */
fun leadingBlanks(month: YearMonth, start: DayOfWeek): Int {
    val first = month.atDay(1).dayOfWeek
    return (first.value - start.value + 7) % 7
}

data class CarriedRange(val start: LocalDate, val end: LocalDate)

fun monthsCovering(range: CarriedRange): List<YearMonth> {
    val out = mutableListOf<YearMonth>()
    var month = YearMonth.from(range.start)
    val last = YearMonth.from(range.end)
    while (!month.isAfter(last)) {
        out += month
        month = month.plusMonths(1)
    }
    return out
}

suspend fun carriedRange(repository: ContentRepository): CarriedRange? {
    val spans = repository.manifest().samvatsaras
    if (spans.isEmpty()) return null
    val start = spans.minOf { LocalDate.parse(it.start) }
    val end = spans.maxOf { LocalDate.parse(it.end) }
    return CarriedRange(start, end)
}

/**
 * The day for [date], or the nearest day the pack still carries.
 * [ShownDay.substituted] is true when [date] itself is not in the pack.
 */
suspend fun shownDay(repository: ContentRepository, cityId: String, date: LocalDate): ShownDay {
    if (cityId.isBlank()) return ShownDay(null, false)
    val exact = repository.day(cityId, date)
    if (exact != null) return ShownDay(exact, false)
    val range = carriedRange(repository) ?: return ShownDay(null, true)
    val edge = when {
        date.isBefore(range.start) -> range.start
        date.isAfter(range.end) -> range.end
        else -> return ShownDay(null, true)
    }
    return ShownDay(repository.day(cityId, edge), true)
}

data class ShownDay(val day: CalendarDay?, val substituted: Boolean)

/** This day plus the days beside it, so a good time can use the night before and the next sunrise. */
suspend fun daysTouching(repository: ContentRepository, cityId: String, date: LocalDate): List<CalendarDay> {
    if (cityId.isBlank()) return emptyList()
    return listOf(date.minusDays(2), date, date.plusDays(1))
        .mapNotNull { repository.calendarYear(cityId, it) }
        .distinctBy { it.start }
        .flatMap { it.days }
}

/**
 * "Early morning sādhana · 4:24–5:12 am".
 * When [openAsTill] is set, a window that is open now reads "till 5:12 am".
 */
fun goodPhrase(
    window: GoodWindow,
    now: LocalDateTime,
    lang: Lang,
    label: String,
    tillPattern: String,
    rangePattern: String,
    openAsTill: Boolean = false,
): String {
    val start = showIst(window.start, lang)
    val end = showIst(window.end, lang)
    val locale = appLocale(lang)
    val whenText = if (openAsTill && underway(window, now)) {
        java.lang.String.format(locale, tillPattern, end)
    } else {
        java.lang.String.format(locale, rangePattern, start, end)
    }
    return "$label · $whenText"
}

/** Days of this civil month, read from the calendar files. Empty when the city has no file. */
suspend fun daysInMonth(repository: ContentRepository, cityId: String, month: YearMonth): List<CalendarDay> {
    if (cityId.isBlank()) return emptyList()
    val start = month.atDay(1)
    val end = month.atEndOfMonth()
    val years = listOfNotNull(
        repository.calendarYear(cityId, start),
        repository.calendarYear(cityId, end),
    ).distinctBy { it.start }
    val prefix = month.toString()
    return years.flatMap { it.days }.filter { it.date.startsWith(prefix) }.distinctBy { it.date }
}

/** First carried day on or after [from] that lists [observanceId]. */
suspend fun nextObservanceDay(
    repository: ContentRepository,
    cityId: String,
    from: LocalDate,
    observanceId: String,
): CalendarDay? {
    val range = carriedRange(repository) ?: return null
    var date = if (from.isBefore(range.start)) range.start else from
    while (!date.isAfter(range.end)) {
        val year = repository.calendarYear(cityId, date) ?: break
        val hit = year.days.firstOrNull { it.date >= date.toString() && observanceId in it.observances }
        if (hit != null) return hit
        val nextStart = runCatching { LocalDate.parse(year.end).plusDays(1) }.getOrNull() ?: break
        date = nextStart
    }
    return null
}

fun samvatsaraName(master: Master, n: Int): Sacred? =
    master.samvatsaras.firstOrNull { it.n == n }?.name

/** Distinct māsa labels in civil-date order, including adhika when the file says so. */
fun masasInOrder(days: List<CalendarDay>): List<CalendarDay> {
    val seen = linkedSetOf<Pair<Int, Boolean>>()
    return days.sortedBy { it.date }.mapNotNull { day ->
        if (seen.add(day.masa to day.adhika)) day else null
    }
}
