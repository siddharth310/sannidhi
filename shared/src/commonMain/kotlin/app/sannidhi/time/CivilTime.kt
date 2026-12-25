package app.sannidhi.time

/**
 * Civil dates and clocks used by the calendar.
 * Arithmetic matches java.time. Zone conversion and month names go through the phone,
 * so Android keeps the same instants and the same formatted words.
 */
class Locale(val tag: String) {
    val language: String get() = tag.substringBefore('-').substringBefore('_')

    companion object {
        val ENGLISH = Locale("en")
        fun forLanguageTag(tag: String): Locale = Locale(tag)
        fun getDefault(): Locale = Locale(defaultLocaleTag())
    }

    override fun equals(other: Any?): Boolean = other is Locale && tag == other.tag
    override fun hashCode(): Int = tag.hashCode()
}

fun localeFormat(locale: Locale, pattern: String, vararg args: Any?): String =
    formatString(locale.tag, pattern, args.toList())

enum class DayOfWeek {
    MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY;

    val value: Int get() = ordinal + 1

    companion object {
        fun of(value: Int): DayOfWeek = entries[(value - 1).mod(7)]
    }
}

enum class MonthStyle { SHORT }

enum class Month(val value: Int) {
    JANUARY(1), FEBRUARY(2), MARCH(3), APRIL(4), MAY(5), JUNE(6),
    JULY(7), AUGUST(8), SEPTEMBER(9), OCTOBER(10), NOVEMBER(11), DECEMBER(12);

    fun getDisplayName(style: MonthStyle, locale: Locale): String = monthShortName(value, locale.tag)

    companion object {
        fun of(value: Int): Month = entries[value - 1]
    }
}

class DateTimeFormatter(val pattern: String, val locale: Locale) {
    companion object {
        fun ofPattern(pattern: String, locale: Locale = Locale.getDefault()): DateTimeFormatter =
            DateTimeFormatter(pattern, locale)
    }
}

class WeekFields(val locale: Locale) {
    val firstDayOfWeek: DayOfWeek get() = DayOfWeek.of(firstWeekday(locale.tag))

    companion object {
        fun of(locale: Locale): WeekFields = WeekFields(locale)
    }
}

object ChronoUnit {
    object DAYS {
        fun between(start: LocalDate, end: LocalDate): Long = end.toEpochDay() - start.toEpochDay()
    }
}

class ZoneOffset(val totalSeconds: Int, id: String) : ZoneId(id) {
    override fun equals(other: Any?): Boolean = other is ZoneOffset && totalSeconds == other.totalSeconds
    override fun hashCode(): Int = totalSeconds

    companion object {
        val UTC: ZoneId = ZoneOffset(0, "Z")

        fun ofTotalSeconds(seconds: Int): ZoneOffset {
            val sign = if (seconds < 0) "-" else "+"
            val abs = kotlin.math.abs(seconds)
            val hours = abs / 3600
            val minutes = (abs % 3600) / 60
            val text = if (minutes == 0) "$sign${hours.toString().padStart(2, '0')}"
            else "$sign${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}"
            return ZoneOffset(seconds, text)
        }
    }
}

open class ZoneId(val id: String) {
    val rules: ZoneRules get() = ZoneRules(this)

    open fun offsetAt(epochMilli: Long): Int =
        if (this is ZoneOffset) totalSeconds else offsetSecondsAt(id, epochMilli)

    override fun equals(other: Any?): Boolean = other is ZoneId && other !is ZoneOffset && id == other.id
    override fun hashCode(): Int = id.hashCode()
    override fun toString(): String = id

    companion object {
        fun of(id: String): ZoneId = when (id) {
            "Z", "UTC", "GMT" -> ZoneOffset.UTC
            else -> ZoneId(id)
        }

        fun systemDefault(): ZoneId = of(systemZoneId())
    }
}

class ZoneRules(private val zone: ZoneId) {
    fun getOffset(instant: Instant): ZoneOffset = ZoneOffset.ofTotalSeconds(zone.offsetAt(instant.epochMilli))
}

class Instant(val epochMilli: Long) : Comparable<Instant> {
    fun toEpochMilli(): Long = epochMilli
    fun atZone(zone: ZoneId): ZonedDateTime = ZonedDateTime.fromEpoch(epochMilli, zone)

    override fun compareTo(other: Instant): Int = epochMilli.compareTo(other.epochMilli)
    override fun equals(other: Any?): Boolean = other is Instant && epochMilli == other.epochMilli
    override fun hashCode(): Int = epochMilli.hashCode()

    companion object {
        fun now(): Instant = Instant(wallClockMillis())
        fun ofEpochMilli(millis: Long): Instant = Instant(millis)
    }
}

class Duration(private val millis: Long) : Comparable<Duration> {
    val isZero: Boolean get() = millis == 0L
    val isNegative: Boolean get() = millis < 0
    fun toMillis(): Long = millis
    fun toMinutes(): Long = millis / 60_000L

    override fun compareTo(other: Duration): Int = millis.compareTo(other.millis)
    override fun equals(other: Any?): Boolean = other is Duration && millis == other.millis
    override fun hashCode(): Int = millis.hashCode()

    companion object {
        fun ofSeconds(seconds: Long): Duration = Duration(seconds * 1000L)
        fun ofMillis(millis: Long): Duration = Duration(millis)
        fun between(start: Instant, end: Instant): Duration = Duration(end.epochMilli - start.epochMilli)
        fun between(start: LocalDateTime, end: LocalDateTime): Duration =
            Duration(end.toCivilMillis() - start.toCivilMillis())
    }
}

class LocalDate(
    val year: Int,
    val monthValue: Int,
    val dayOfMonth: Int,
) : Comparable<LocalDate> {
    val month: Month get() = Month.of(monthValue)
    val dayOfWeek: DayOfWeek get() = DayOfWeek.of(((toEpochDay() + 3).floorMod(7) + 1).toInt())
    val dayOfYear: Int
        get() {
            var days = dayOfMonth
            for (month in 1 until monthValue) days += lengthOfMonth(year, month)
            return days
        }
    val isLeapYear: Boolean get() = isLeap(year)

    fun plusDays(days: Long): LocalDate = ofEpochDay(toEpochDay() + days)
    fun minusDays(days: Long): LocalDate = plusDays(-days)
    fun plusMonths(months: Long): LocalDate = shiftMonths(months)
    fun minusMonths(months: Long): LocalDate = plusMonths(-months)
    fun minusYears(years: Long): LocalDate = plusMonths(-years * 12)
    fun withYear(newYear: Int): LocalDate = of(newYear, monthValue, dayOfMonth)
    fun isBefore(other: LocalDate): Boolean = compareTo(other) < 0
    fun isAfter(other: LocalDate): Boolean = compareTo(other) > 0
    fun atTime(time: LocalTime): LocalDateTime = LocalDateTime(year, monthValue, dayOfMonth, time.hour, time.minute, time.second)
    fun atTime(hour: Int, minute: Int, second: Int = 0): LocalDateTime = LocalDateTime(year, monthValue, dayOfMonth, hour, minute, second)
    fun atStartOfDay(): LocalDateTime = atTime(LocalTime.MIDNIGHT)
    fun atStartOfDay(zone: ZoneId): ZonedDateTime = ZonedDateTime.of(atStartOfDay(), zone)
    fun format(formatter: DateTimeFormatter): String =
        formatLocalDate(year, monthValue, dayOfMonth, formatter.pattern, formatter.locale.tag)

    fun toEpochDay(): Long = epochDay(year, monthValue, dayOfMonth)

    override fun compareTo(other: LocalDate): Int = toEpochDay().compareTo(other.toEpochDay())
    override fun equals(other: Any?): Boolean =
        other is LocalDate && year == other.year && monthValue == other.monthValue && dayOfMonth == other.dayOfMonth
    override fun hashCode(): Int = (year * 400 + monthValue * 32 + dayOfMonth)
    override fun toString(): String =
        "${year.toString().padStart(4, '0')}-${monthValue.toString().padStart(2, '0')}-${dayOfMonth.toString().padStart(2, '0')}"

    private fun shiftMonths(months: Long): LocalDate {
        val total = year * 12L + (monthValue - 1) + months
        val newYear = floorDiv(total, 12).toInt()
        val newMonth = (total - newYear * 12L).toInt() + 1
        val day = dayOfMonth.coerceAtMost(lengthOfMonth(newYear, newMonth))
        return of(newYear, newMonth, day)
    }

    companion object {
        fun of(year: Int, month: Int, day: Int): LocalDate {
            if (month !in 1..12 || day !in 1..lengthOfMonth(year, month)) {
                throw IllegalArgumentException("Invalid date $year-$month-$day")
            }
            return LocalDate(year, month, day)
        }

        fun parse(text: String): LocalDate {
            val parts = text.split('-')
            if (parts.size != 3) throw IllegalArgumentException(text)
            return of(parts[0].toInt(), parts[1].toInt(), parts[2].toInt())
        }

        fun now(): LocalDate {
            val parts = partsAt(systemZoneId(), wallClockMillis())
            return of(parts.year, parts.month, parts.day)
        }

        fun ofEpochDay(epochDay: Long): LocalDate {
            var z = epochDay + 719468
            val era = if (z >= 0) z / 146097 else (z - 146096) / 146097
            val doe = (z - era * 146097).toInt()
            val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
            var year = yoe.toLong() + era * 400
            val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
            val mp = (5 * doy + 2) / 153
            val day = doy - (153 * mp + 2) / 5 + 1
            val month = if (mp < 10) mp + 3 else mp - 9
            if (month <= 2) year += 1
            return LocalDate(year.toInt(), month, day)
        }
    }
}

class LocalTime(val hour: Int, val minute: Int, val second: Int) : Comparable<LocalTime> {
    override fun compareTo(other: LocalTime): Int =
        toSecondOfDay().compareTo(other.toSecondOfDay())

    override fun equals(other: Any?): Boolean =
        other is LocalTime && hour == other.hour && minute == other.minute && second == other.second

    override fun hashCode(): Int = hour * 3600 + minute * 60 + second

    override fun toString(): String {
        val hm = "${hour.pad2()}:${minute.pad2()}"
        return if (second == 0) hm else "$hm:${second.pad2()}"
    }

    private fun toSecondOfDay(): Int = hour * 3600 + minute * 60 + second

    companion object {
        val MIDNIGHT = LocalTime(0, 0, 0)
        val NOON = LocalTime(12, 0, 0)

        fun of(hour: Int, minute: Int, second: Int = 0): LocalTime {
            if (hour !in 0..23 || minute !in 0..59 || second !in 0..59) throw IllegalArgumentException()
            return LocalTime(hour, minute, second)
        }

        fun now(): LocalTime {
            val parts = partsAt(systemZoneId(), wallClockMillis())
            return of(parts.hour, parts.minute, parts.second)
        }

        fun parse(text: String): LocalTime {
            val parts = text.split(':')
            if (parts.size < 2) throw IllegalArgumentException(text)
            return of(parts[0].toInt(), parts[1].toInt(), parts.getOrNull(2)?.toInt() ?: 0)
        }
    }
}

class LocalDateTime(
    val year: Int,
    val monthValue: Int,
    val dayOfMonth: Int,
    val hour: Int,
    val minute: Int,
    val second: Int,
) : Comparable<LocalDateTime> {
    val dayOfWeek: DayOfWeek get() = toLocalDate().dayOfWeek

    fun toLocalDate(): LocalDate = LocalDate.of(year, monthValue, dayOfMonth)
    fun toLocalTime(): LocalTime = LocalTime.of(hour, minute, second)
    fun plus(duration: Duration): LocalDateTime = fromCivilMillis(toCivilMillis() + duration.toMillis())
    fun minus(duration: Duration): LocalDateTime = fromCivilMillis(toCivilMillis() - duration.toMillis())
    fun plusHours(hours: Long): LocalDateTime = plus(Duration.ofSeconds(hours * 3600))
    fun minusHours(hours: Long): LocalDateTime = plusHours(-hours)
    fun plusMinutes(minutes: Long): LocalDateTime = plus(Duration.ofSeconds(minutes * 60))
    fun minusMinutes(minutes: Long): LocalDateTime = plusMinutes(-minutes)
    fun isBefore(other: LocalDateTime): Boolean = compareTo(other) < 0
    fun isAfter(other: LocalDateTime): Boolean = compareTo(other) > 0

    override fun compareTo(other: LocalDateTime): Int = toCivilMillis().compareTo(other.toCivilMillis())
    override fun equals(other: Any?): Boolean = other is LocalDateTime && compareTo(other) == 0
    override fun hashCode(): Int = toCivilMillis().hashCode()

    override fun toString(): String {
        val date = toLocalDate().toString()
        val hm = "T${hour.pad2()}:${minute.pad2()}"
        return if (second == 0) "$date$hm" else "$date$hm:${second.pad2()}"
    }

    internal fun toCivilMillis(): Long =
        toLocalDate().toEpochDay() * 86_400_000L + hour * 3_600_000L + minute * 60_000L + second * 1000L

    companion object {
        fun of(year: Int, month: Int, day: Int, hour: Int, minute: Int, second: Int = 0): LocalDateTime {
            LocalDate.of(year, month, day)
            LocalTime.of(hour, minute, second)
            return LocalDateTime(year, month, day, hour, minute, second)
        }

        fun parse(text: String): LocalDateTime {
            val datePart = text.substringBefore('T')
            val timePart = text.substringAfter('T', "")
            if (timePart.isEmpty()) throw IllegalArgumentException(text)
            val date = LocalDate.parse(datePart)
            val time = LocalTime.parse(timePart.take(8))
            return of(date.year, date.monthValue, date.dayOfMonth, time.hour, time.minute, time.second)
        }

        internal fun fromCivilMillis(millis: Long): LocalDateTime {
            var day = floorDiv(millis, 86_400_000L)
            var rem = millis - day * 86_400_000L
            if (rem < 0) {
                rem += 86_400_000L
                day -= 1
            }
            val date = LocalDate.ofEpochDay(day)
            val hour = (rem / 3_600_000L).toInt()
            val minute = ((rem % 3_600_000L) / 60_000L).toInt()
            val second = ((rem % 60_000L) / 1000L).toInt()
            return LocalDateTime(date.year, date.monthValue, date.dayOfMonth, hour, minute, second)
        }
    }
}

class YearMonth(val year: Int, val monthValue: Int) : Comparable<YearMonth> {
    fun lengthOfMonth(): Int = lengthOfMonth(year, monthValue)
    fun atDay(day: Int): LocalDate = LocalDate.of(year, monthValue, day)
    fun atEndOfMonth(): LocalDate = atDay(lengthOfMonth())
    fun plusMonths(months: Long): YearMonth = fromTotal(year * 12L + (monthValue - 1) + months)
    fun minusMonths(months: Long): YearMonth = plusMonths(-months)
    fun isBefore(other: YearMonth): Boolean = compareTo(other) < 0
    fun isAfter(other: YearMonth): Boolean = compareTo(other) > 0

    override fun compareTo(other: YearMonth): Int =
        (year * 12L + monthValue).compareTo(other.year * 12L + other.monthValue)

    override fun equals(other: Any?): Boolean = other is YearMonth && year == other.year && monthValue == other.monthValue
    override fun hashCode(): Int = year * 12 + monthValue

    companion object {
        fun of(year: Int, month: Int): YearMonth {
            if (month !in 1..12) throw IllegalArgumentException()
            return YearMonth(year, month)
        }

        fun from(date: LocalDate): YearMonth = of(date.year, date.monthValue)

        private fun fromTotal(total: Long): YearMonth {
            val year = floorDiv(total, 12).toInt()
            val month = (total - year * 12L).toInt() + 1
            return of(year, month)
        }
    }
}

class ZonedDateTime(
    private val epochMilli: Long,
    val zone: ZoneId,
    val year: Int,
    val monthValue: Int,
    val dayOfMonth: Int,
    val hour: Int,
    val minute: Int,
    val second: Int,
) {
    fun toInstant(): Instant = Instant(epochMilli)
    fun toLocalDate(): LocalDate = LocalDate.of(year, monthValue, dayOfMonth)
    fun toLocalTime(): LocalTime = LocalTime.of(hour, minute, second)
    fun withZoneSameInstant(other: ZoneId): ZonedDateTime = fromEpoch(epochMilli, other)

    companion object {
        fun of(local: LocalDateTime, zone: ZoneId): ZonedDateTime {
            val parts = resolveLocal(zone.id, local.year, local.monthValue, local.dayOfMonth, local.hour, local.minute, local.second)
            return ZonedDateTime(parts.epochMilli, zone, parts.year, parts.month, parts.day, parts.hour, parts.minute, parts.second)
        }

        fun of(
            year: Int,
            month: Int,
            day: Int,
            hour: Int,
            minute: Int,
            second: Int,
            nano: Int,
            zone: ZoneId,
        ): ZonedDateTime = of(LocalDateTime.of(year, month, day, hour, minute, second), zone)

        fun now(zone: ZoneId): ZonedDateTime = fromEpoch(wallClockMillis(), zone)

        internal fun fromEpoch(epochMilli: Long, zone: ZoneId): ZonedDateTime {
            val parts = partsAt(zone.id, epochMilli)
            return ZonedDateTime(epochMilli, zone, parts.year, parts.month, parts.day, parts.hour, parts.minute, parts.second)
        }
    }
}

private fun isLeap(year: Int): Boolean = year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)

private fun lengthOfMonth(year: Int, month: Int): Int = when (month) {
    2 -> if (isLeap(year)) 29 else 28
    4, 6, 9, 11 -> 30
    else -> 31
}

private fun epochDay(year: Int, month: Int, day: Int): Long {
    val y = (if (month <= 2) year - 1 else year).toLong()
    val era = if (y >= 0) y / 400 else (y - 399) / 400
    val yoe = (y - era * 400).toInt()
    val doy = (153 * (if (month > 2) month - 3 else month + 9) + 2) / 5 + day - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    return era * 146097 + doe - 719468
}

private fun floorDiv(value: Long, divisor: Long): Long {
    var result = value / divisor
    if (value < 0 && value % divisor != 0L) result -= 1
    return result
}

private fun Long.floorMod(divisor: Long): Long {
    val remainder = this % divisor
    return if (remainder < 0) remainder + divisor else remainder
}

private fun Int.pad2(): String = toString().padStart(2, '0')
