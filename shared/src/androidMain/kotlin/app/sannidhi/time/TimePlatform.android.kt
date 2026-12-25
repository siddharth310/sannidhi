package app.sannidhi.time

import java.time.Instant as JInstant
import java.time.LocalDate as JDate
import java.time.ZoneId as JZone
import java.time.ZonedDateTime as JZoned
import java.time.format.DateTimeFormatter as JFormatter
import java.time.format.TextStyle as JTextStyle
import java.time.temporal.WeekFields
import java.util.Locale as JLocale

actual fun wallClockMillis(): Long = System.currentTimeMillis()

actual fun systemZoneId(): String = JZone.systemDefault().id

actual fun defaultLocaleTag(): String = JLocale.getDefault().toLanguageTag()

actual fun resolveLocal(
    zoneId: String,
    year: Int,
    month: Int,
    day: Int,
    hour: Int,
    minute: Int,
    second: Int,
): ZonedParts {
    val zoned = JZoned.of(year, month, day, hour, minute, second, 0, JZone.of(zoneId))
    return ZonedParts(
        zoned.toInstant().toEpochMilli(),
        zoned.year,
        zoned.monthValue,
        zoned.dayOfMonth,
        zoned.hour,
        zoned.minute,
        zoned.second,
    )
}

actual fun partsAt(zoneId: String, epochMilli: Long): ZonedParts {
    val zoned = JInstant.ofEpochMilli(epochMilli).atZone(JZone.of(zoneId))
    return ZonedParts(epochMilli, zoned.year, zoned.monthValue, zoned.dayOfMonth, zoned.hour, zoned.minute, zoned.second)
}

actual fun offsetSecondsAt(zoneId: String, epochMilli: Long): Int =
    JZone.of(zoneId).rules.getOffset(JInstant.ofEpochMilli(epochMilli)).totalSeconds

actual fun formatLocalDate(year: Int, month: Int, day: Int, pattern: String, localeTag: String): String {
    val date = JDate.of(year, month, day)
    val formatter = JFormatter.ofPattern(pattern, JLocale.forLanguageTag(localeTag))
    return date.format(formatter)
}

actual fun monthShortName(month: Int, localeTag: String): String =
    java.time.Month.of(month).getDisplayName(JTextStyle.SHORT, JLocale.forLanguageTag(localeTag))

actual fun formatString(localeTag: String, pattern: String, args: List<Any?>): String =
    java.lang.String.format(JLocale.forLanguageTag(localeTag), pattern, *args.toTypedArray())

actual fun firstWeekday(localeTag: String): Int =
    WeekFields.of(JLocale.forLanguageTag(localeTag)).firstDayOfWeek.value
