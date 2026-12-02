package app.sannidhi.ui.calendar

import app.sannidhi.content.CalendarDay
import app.sannidhi.content.VarjyamOffset
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** A good time the devotee may see. Nothing else from the day is named. */
enum class GoodKind { Early, Begin, Today, Lamp }

data class GoodWindow(
    val kind: GoodKind,
    val start: LocalDateTime,
    val end: LocalDateTime,
)

/** One daylight or star window kept aside. Only rāhu kālam and varjyam are named on screen. */
enum class AsideKind { Rahu, Varjyam }

data class AsideWindow(val kind: AsideKind, val start: LocalDateTime, val end: LocalDateTime)

data class DayClock(
    val sunrise: LocalDateTime,
    val sunset: LocalDateTime,
    val nextSunrise: LocalDateTime,
    val good: List<GoodWindow>,
    val aside: List<AsideWindow>,
)

enum class NowChoice { Now, Next, Over }

data class NowRead(val choice: NowChoice, val time: LocalDateTime)

/**
 * Good times for [date] from the city's sunrise and sunset.
 * Windows that overlap a time kept aside are shortened or dropped. Those times are never returned.
 */
fun goodTimes(
    days: List<CalendarDay>,
    date: LocalDate,
    varjyam: List<VarjyamOffset> = emptyList(),
): List<GoodWindow> = dayClock(days, date, varjyam)?.good.orEmpty()

/**
 * Today's clock: good windows, plus rāhu kālam and varjyam when they fall between this sunrise
 * and the next. Other kept-aside times trim the good windows and are not returned.
 * [varjyam] is the TTD table. With no table, varjyam is left out.
 */
fun dayClock(
    days: List<CalendarDay>,
    date: LocalDate,
    varjyam: List<VarjyamOffset> = emptyList(),
): DayClock? {
    val byDate = days.associateBy { it.date }
    val today = byDate[date.toString()] ?: return null
    val sunrise = atClock(date, today.sunrise) ?: return null
    val sunset = atClock(date, today.sunset) ?: return null
    if (!sunset.isAfter(sunrise)) return null
    val previous = byDate[date.minusDays(1).toString()]
    val next = byDate[date.plusDays(1).toString()]
    val nextSunrise = next?.let { atClock(date.plusDays(1), it.sunrise) }
        ?: sunrise.plusHours(24)
    val prevSunset = previous?.let { atClock(date.minusDays(1), it.sunset) }
    val dayLength = Duration.between(sunrise, sunset)
    val nightLength = prevSunset?.let { Duration.between(it, sunrise) }?.takeIf { !it.isNegative && !it.isZero }
    val spans = nakshatraSpans(days)

    val blocks = mutableListOf<Pair<LocalDateTime, LocalDateTime>>()
    val aside = mutableListOf<AsideWindow>()
    eighth(sunrise, dayLength, rahuEighth(date.dayOfWeek))?.let { window ->
        blocks += window
        aside += AsideWindow(AsideKind.Rahu, window.first, window.second)
    }
    eighth(sunrise, dayLength, yamaEighth(date.dayOfWeek))?.let { blocks += it }
    muhurta(sunrise, dayLength, durMuhurta(date.dayOfWeek))?.let { blocks += it }
    val offsets = varjyam.associateBy { it.n }
    spans.forEach { span ->
        val row = offsets[span.n] ?: return@forEach
        fun keep(from: Int) {
            val window = ghatiWindow(span, from, from + row.length) ?: return
            blocks += window
            clip(window.first, window.second, sunrise, nextSunrise)?.let { (a, b) ->
                aside += AsideWindow(AsideKind.Varjyam, a, b)
            }
        }
        keep(row.start)
        row.second?.let { keep(it) }
    }

    val raw = mutableListOf<GoodWindow>()
    if (nightLength != null) {
        raw += GoodWindow(
            GoodKind.Early,
            sunrise.minus(portion(nightLength, 2, 15)),
            sunrise.minus(portion(nightLength, 1, 15)),
        )
    }
    if (date.dayOfWeek != DayOfWeek.WEDNESDAY) {
        raw += GoodWindow(
            GoodKind.Begin,
            sunrise.plus(portion(dayLength, 7, 15)),
            sunrise.plus(portion(dayLength, 8, 15)),
        )
    }
    val dayStart = sunrise
    val dayEnd = nextSunrise
    spans.forEach { span ->
        val window = ghatiWindow(span, AMRITA_FROM[span.n - 1], AMRITA_TO[span.n - 1]) ?: return@forEach
        val clipped = clip(window.first, window.second, dayStart, dayEnd) ?: return@forEach
        raw += GoodWindow(GoodKind.Today, clipped.first, clipped.second)
    }
    val nightAfter = Duration.between(sunset, nextSunrise).takeIf { !it.isNegative && !it.isZero }
    if (nightAfter != null) {
        raw += GoodWindow(
            GoodKind.Lamp,
            sunset.minus(portion(dayLength, 2, 30)),
            sunset.plus(portion(nightAfter, 2, 30)),
        )
    }

    val good = raw.flatMap { window ->
        subtract(window.start, window.end, blocks).map { (start, end) ->
            GoodWindow(window.kind, start, end)
        }
    }.filter { Duration.between(it.start, it.end).toMinutes() >= 1 }
        .sortedBy { it.start }
    return DayClock(sunrise, sunset, nextSunrise, good, aside.sortedBy { it.start })
}

/** The line above the ribbon. At a window's end minute the next window is named. */
fun readNow(today: List<GoodWindow>, tomorrow: List<GoodWindow>, now: LocalDateTime): NowRead? {
    today.firstOrNull { !now.isBefore(it.start) && now.isBefore(it.end) }?.let {
        return NowRead(NowChoice.Now, it.end)
    }
    today.firstOrNull { now.isBefore(it.start) }?.let {
        return NowRead(NowChoice.Next, it.start)
    }
    val later = tomorrow.minByOrNull { it.start } ?: return null
    return NowRead(NowChoice.Over, later.start)
}

data class RibbonSlice(val start: Float, val end: Float, val good: Boolean)

/** Slices of the sunrise-to-sunset ribbon. Night is not included. */
fun ribbonSlices(clock: DayClock): List<RibbonSlice> {
    val slices = mutableListOf<RibbonSlice>()
    clock.good.forEach { window ->
        slice(clock.sunrise, clock.sunset, window.start, window.end)?.let { slices += it.copy(good = true) }
    }
    clock.aside.forEach { window ->
        slice(clock.sunrise, clock.sunset, window.start, window.end)?.let { slices += it.copy(good = false) }
    }
    return slices
}

fun nowFraction(sunrise: LocalDateTime, sunset: LocalDateTime, now: LocalDateTime): Float? {
    if (now.isBefore(sunrise) || !now.isBefore(sunset)) return null
    return fraction(sunrise, sunset, now)
}

private fun slice(sunrise: LocalDateTime, sunset: LocalDateTime, start: LocalDateTime, end: LocalDateTime): RibbonSlice? {
    val a = if (start.isBefore(sunrise)) sunrise else start
    val b = if (end.isAfter(sunset)) sunset else end
    if (!b.isAfter(a)) return null
    return RibbonSlice(fraction(sunrise, sunset, a), fraction(sunrise, sunset, b), good = true)
}

private fun fraction(sunrise: LocalDateTime, sunset: LocalDateTime, moment: LocalDateTime): Float {
    val span = Duration.between(sunrise, sunset).toMillis().coerceAtLeast(1)
    val at = Duration.between(sunrise, moment).toMillis()
    return (at.toFloat() / span).coerceIn(0f, 1f)
}

/** The window underway now, otherwise the next one that has not ended. */
fun shownGood(windows: List<GoodWindow>, now: LocalDateTime): GoodWindow? {
    windows.firstOrNull { !now.isBefore(it.start) && now.isBefore(it.end) }?.let { return it }
    return windows.firstOrNull { now.isBefore(it.end) }
}

fun underway(window: GoodWindow, now: LocalDateTime): Boolean =
    !now.isBefore(window.start) && now.isBefore(window.end)

/** Days whose nakṣatra is a good tārā for [birthNakshatra] (1–27). Other days are not marked. */
fun goodForNakshatra(dayNakshatra: Int, birthNakshatra: Int): Boolean {
    if (birthNakshatra !in 1..27 || dayNakshatra !in 1..27) return false
    val count = (dayNakshatra - birthNakshatra + 27) % 27
    val tara = (count % 9) + 1
    return tara == 2 || tara == 4 || tara == 6 || tara == 8 || tara == 9
}

private data class NakSpan(val n: Int, val start: LocalDateTime, val end: LocalDateTime)

private fun nakshatraSpans(days: List<CalendarDay>): List<NakSpan> {
    val events = days.flatMap { day ->
        buildList {
            val end = day.nakshatraEnds?.let { runCatching { LocalDateTime.parse(it) }.getOrNull() }
            if (end != null && day.nakshatra in 1..27) add(day.nakshatra to end)
            val nextEnd = day.nextNakshatraEnds?.let { runCatching { LocalDateTime.parse(it) }.getOrNull() }
            val next = day.nextNakshatra
            if (nextEnd != null && next != null && next in 1..27) add(next to nextEnd)
        }
    }.distinctBy { it.second }.sortedBy { it.second }
    if (events.isEmpty()) return emptyList()
    val spans = mutableListOf<NakSpan>()
    var start = events.first().second.minusHours(26)
    for ((n, end) in events) {
        if (n in 1..27 && end.isAfter(start)) spans += NakSpan(n, start, end)
        start = end
    }
    return spans
}

private fun atClock(date: LocalDate, hhmm: String): LocalDateTime? {
    val time = runCatching { LocalTime.parse(hhmm.take(5)) }.getOrNull() ?: return null
    return date.atTime(time)
}

private fun portion(total: Duration, numerator: Long, denominator: Long): Duration =
    Duration.ofMillis(total.toMillis() * numerator / denominator)

private fun eighth(sunrise: LocalDateTime, day: Duration, part: Int): Pair<LocalDateTime, LocalDateTime>? {
    if (part !in 1..8) return null
    return sunrise.plus(portion(day, (part - 1).toLong(), 8)) to sunrise.plus(portion(day, part.toLong(), 8))
}

private fun muhurta(sunrise: LocalDateTime, day: Duration, number: Int): Pair<LocalDateTime, LocalDateTime>? {
    if (number !in 1..15) return null
    return sunrise.plus(portion(day, (number - 1).toLong(), 15)) to sunrise.plus(portion(day, number.toLong(), 15))
}

private fun ghatiWindow(span: NakSpan, from: Int, to: Int): Pair<LocalDateTime, LocalDateTime>? {
    val ms = Duration.between(span.start, span.end).toMillis()
    if (ms <= 0 || to <= from) return null
    val start = span.start.plus(Duration.ofMillis(ms * from / 60))
    val end = span.start.plus(Duration.ofMillis(ms * to / 60))
    return start to end
}

private fun clip(
    start: LocalDateTime,
    end: LocalDateTime,
    from: LocalDateTime,
    to: LocalDateTime,
): Pair<LocalDateTime, LocalDateTime>? {
    val a = if (start.isBefore(from)) from else start
    val b = if (end.isAfter(to)) to else end
    return if (b.isAfter(a)) a to b else null
}

private fun subtract(
    start: LocalDateTime,
    end: LocalDateTime,
    blocks: List<Pair<LocalDateTime, LocalDateTime>>,
): List<Pair<LocalDateTime, LocalDateTime>> {
    var parts = listOf(start to end)
    for (block in blocks) {
        parts = parts.flatMap { subtractOne(it, block) }
    }
    return parts.filter { Duration.between(it.first, it.second).toMinutes() >= 1 }
}

private fun subtractOne(
    window: Pair<LocalDateTime, LocalDateTime>,
    block: Pair<LocalDateTime, LocalDateTime>,
): List<Pair<LocalDateTime, LocalDateTime>> {
    val (start, end) = window
    val (blockStart, blockEnd) = block
    if (!blockEnd.isAfter(start) || !blockStart.isBefore(end)) return listOf(window)
    if (!blockStart.isAfter(start) && !blockEnd.isBefore(end)) return emptyList()
    if (blockStart.isAfter(start) && blockEnd.isBefore(end)) {
        return listOf(start to blockStart, blockEnd to end)
    }
    if (!blockStart.isAfter(start)) return listOf(blockEnd to end)
    return listOf(start to blockStart)
}

private fun rahuEighth(day: DayOfWeek): Int = when (day) {
    DayOfWeek.SUNDAY -> 8
    DayOfWeek.MONDAY -> 2
    DayOfWeek.TUESDAY -> 7
    DayOfWeek.WEDNESDAY -> 5
    DayOfWeek.THURSDAY -> 6
    DayOfWeek.FRIDAY -> 4
    DayOfWeek.SATURDAY -> 3
}

private fun yamaEighth(day: DayOfWeek): Int = when (day) {
    DayOfWeek.SUNDAY -> 5
    DayOfWeek.MONDAY -> 4
    DayOfWeek.TUESDAY -> 3
    DayOfWeek.WEDNESDAY -> 2
    DayOfWeek.THURSDAY -> 1
    DayOfWeek.FRIDAY -> 7
    DayOfWeek.SATURDAY -> 6
}

private fun durMuhurta(day: DayOfWeek): Int = when (day) {
    DayOfWeek.SUNDAY -> 14
    DayOfWeek.MONDAY -> 9
    DayOfWeek.TUESDAY -> 4
    DayOfWeek.WEDNESDAY -> 8
    DayOfWeek.THURSDAY -> 6
    DayOfWeek.FRIDAY -> 4
    DayOfWeek.SATURDAY -> 1
}

private val AMRITA_FROM = intArrayOf(42, 48, 54, 52, 38, 35, 54, 44, 56, 54, 44, 43, 45, 44, 38, 38, 34, 38, 44, 48, 44, 34, 34, 43, 40, 48, 54)
private val AMRITA_TO = intArrayOf(46, 52, 58, 56, 42, 39, 58, 48, 60, 58, 48, 46, 49, 48, 42, 42, 38, 42, 48, 52, 48, 38, 38, 46, 44, 52, 58)
