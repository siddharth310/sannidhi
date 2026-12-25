package app.sannidhi.ui.calendar

import app.sannidhi.time.*
import app.sannidhi.content.CalendarDay
import app.sannidhi.content.KeptAsideWeekday
import app.sannidhi.content.VarjyamOffset

/** Internal shop hours in the saved city. India calendar time for now. */
val SHOP_OPEN: LocalTime = LocalTime.of(10, 0)
val SHOP_CLOSE: LocalTime = LocalTime.of(20, 0)

enum class BuyPeriodKind { Abhijit, Amrita, Clear, Settled }

data class BuyPeriod(
    val kind: BuyPeriodKind,
    val name: String,
    val startMs: Long,
    val endMs: Long,
)

data class BuyDayTimes(
    val buy: BuyPeriod?,
    val plan: List<BuyPeriod>,
    val timeline: List<BuyPeriod>,
)

fun istMs(moment: LocalDateTime): Long = ZonedDateTime.of(moment, INDIA).toInstant().toEpochMilli()

fun istClock(ms: Long): LocalDateTime = Instant(ms).atZone(INDIA).let {
    LocalDateTime.of(it.year, it.monthValue, it.dayOfMonth, it.hour, it.minute, it.second)
}

fun buyDayTimes(
    days: List<CalendarDay>,
    date: LocalDate,
    kept: List<KeptAsideWeekday>,
    varjyam: List<VarjyamOffset>,
    wednesdayAbhijitBuyable: Boolean,
): BuyDayTimes {
    val byDate = days.associateBy { it.date }
    val today = byDate[date.toString()] ?: return BuyDayTimes(null, emptyList(), emptyList())
    val sunrise = atClock(date, today.sunrise) ?: return BuyDayTimes(null, emptyList(), emptyList())
    val sunset = atClock(date, today.sunset) ?: return BuyDayTimes(null, emptyList(), emptyList())
    if (!sunset.isAfter(sunrise)) return BuyDayTimes(null, emptyList(), emptyList())
    val dayLength = Duration.between(sunrise, sunset)
    val weekday = weekdayCode(date.dayOfWeek)
    val asideRow = kept.firstOrNull { it.weekday == weekday }
    val shopStart = date.atTime(SHOP_OPEN)
    val shopEnd = date.atTime(SHOP_CLOSE)
    val dawn = date.atTime(LocalTime.of(5, 30))

    val settled = mutableListOf<Pair<LocalDateTime, LocalDateTime>>()
    val timeline = mutableListOf<BuyPeriod>()
    fun keep(start: LocalDateTime, end: LocalDateTime, name: String) {
        settled += start to end
        timeline += BuyPeriod(BuyPeriodKind.Settled, name, istMs(start), istMs(end))
    }
    if (asideRow != null) {
        eighth(sunrise, dayLength, asideRow.rahuPart)?.let { keep(it.first, it.second, "rahu") }
        eighth(sunrise, dayLength, asideRow.yamagandamPart)?.let { keep(it.first, it.second, "yamagandam") }
        eighth(sunrise, dayLength, asideRow.gulikaPart)?.let { keep(it.first, it.second, "gulika") }
        muhurta(sunrise, dayLength, asideRow.durmuhurtam)?.let { keep(it.first, it.second, "durmuhurtam") }
    }
    varjyamWindows(days, date, varjyam).forEach { keep(it.first, it.second, "varjyam") }

    val plan = mutableListOf<BuyPeriod>()
    val abhijitOpen = date.dayOfWeek != DayOfWeek.WEDNESDAY || wednesdayAbhijitBuyable
    if (abhijitOpen) {
        val rawStart = sunrise.plus(portion(dayLength, 7, 15))
        val rawEnd = sunrise.plus(portion(dayLength, 8, 15))
        clipShop(rawStart, rawEnd, shopStart, shopEnd, dawn)?.let { (a, b) ->
            subtract(a, b, settled).forEach { (start, end) ->
                val period = BuyPeriod(BuyPeriodKind.Abhijit, "abhijit", istMs(start), istMs(end))
                plan += period
                timeline += period
            }
        }
    }
    dayClock(days, date, varjyam)?.good.orEmpty()
        .filter { it.kind == GoodKind.Today }
        .forEach { window ->
            clipShop(window.start, window.end, shopStart, shopEnd, dawn)?.let { (a, b) ->
                subtract(a, b, settled).forEach { (start, end) ->
                    val period = BuyPeriod(BuyPeriodKind.Amrita, "amrita", istMs(start), istMs(end))
                    plan += period
                    timeline += period
                }
            }
        }
    val named = plan.map { istClock(it.startMs) to istClock(it.endMs) }
    clipShop(shopStart, shopEnd, shopStart, shopEnd, dawn)?.let { (a, b) ->
        subtract(a, b, settled + named).forEach { (start, end) ->
            val period = BuyPeriod(BuyPeriodKind.Clear, "nalla", istMs(start), istMs(end))
            plan += period
            timeline += period
        }
    }
    val ordered = plan.filter { istClock(it.startMs).toLocalTime() >= LocalTime.of(5, 30) }
    val first = ordered.firstOrNull { it.kind == BuyPeriodKind.Abhijit }
        ?: ordered.firstOrNull { it.kind == BuyPeriodKind.Amrita }
        ?: ordered.firstOrNull { it.kind == BuyPeriodKind.Clear }
    return BuyDayTimes(first, ordered.sortedBy { it.startMs }, timeline.sortedBy { it.startMs })
}

private fun clipShop(
    start: LocalDateTime,
    end: LocalDateTime,
    shopStart: LocalDateTime,
    shopEnd: LocalDateTime,
    dawn: LocalDateTime,
): Pair<LocalDateTime, LocalDateTime>? {
    val a = listOf(start, shopStart, dawn).maxOrNull() ?: start
    val b = if (end.isBefore(shopEnd)) end else shopEnd
    return if (b.isAfter(a)) a to b else null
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

private data class BuyNakSpan(val n: Int, val start: LocalDateTime, val end: LocalDateTime)

private fun varjyamWindows(
    days: List<CalendarDay>,
    date: LocalDate,
    varjyam: List<VarjyamOffset>,
): List<Pair<LocalDateTime, LocalDateTime>> {
    val offsets = varjyam.associateBy { it.n }
    val dayStart = date.atStartOfDay()
    val dayEnd = date.plusDays(1).atStartOfDay()
    return buyNakshatraSpans(days).flatMap { span ->
        val row = offsets[span.n] ?: return@flatMap emptyList()
        buildList {
            ghatiWindow(span, row.start, row.start + row.length)?.let { add(it) }
            row.second?.let { from -> ghatiWindow(span, from, from + row.length)?.let { add(it) } }
        }
    }.mapNotNull { clip(it.first, it.second, dayStart, dayEnd) }
}

private fun buyNakshatraSpans(days: List<CalendarDay>): List<BuyNakSpan> {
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
    val spans = mutableListOf<BuyNakSpan>()
    var start = events.first().second.minusHours(26)
    for ((n, end) in events) {
        if (n in 1..27 && end.isAfter(start)) spans += BuyNakSpan(n, start, end)
        start = end
    }
    return spans
}

private fun ghatiWindow(span: BuyNakSpan, from: Int, to: Int): Pair<LocalDateTime, LocalDateTime>? {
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
