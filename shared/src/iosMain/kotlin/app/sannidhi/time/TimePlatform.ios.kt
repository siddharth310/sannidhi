package app.sannidhi.time

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitHour
import platform.Foundation.NSCalendarUnitMinute
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitSecond
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate
import platform.Foundation.NSDateComponents
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.NSTimeZone
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.preferredLanguages
import platform.Foundation.systemTimeZone
import platform.Foundation.timeIntervalSince1970
import platform.Foundation.timeZoneForSecondsFromGMT
import platform.Foundation.timeZoneWithName

@OptIn(ExperimentalForeignApi::class)
private fun calendar(zoneId: String): NSCalendar {
    val calendar = NSCalendar.calendarWithIdentifier(NSCalendarIdentifierGregorian)
        ?: error("No Gregorian calendar")
    calendar.timeZone = zone(zoneId)
    return calendar
}

@OptIn(ExperimentalForeignApi::class)
private fun zone(zoneId: String): NSTimeZone {
    if (zoneId == "Z" || zoneId == "UTC" || zoneId == "GMT") {
        return NSTimeZone.timeZoneForSecondsFromGMT(0)
    }
    return NSTimeZone.timeZoneWithName(zoneId) ?: NSTimeZone.systemTimeZone
}

private val units =
    NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay or
        NSCalendarUnitHour or NSCalendarUnitMinute or NSCalendarUnitSecond

@OptIn(ExperimentalForeignApi::class)
actual fun wallClockMillis(): Long = (NSDate().timeIntervalSince1970 * 1000.0).toLong()

actual fun systemZoneId(): String = NSTimeZone.systemTimeZone.name

@OptIn(ExperimentalForeignApi::class)
actual fun defaultLocaleTag(): String =
    NSLocale.preferredLanguages.firstOrNull()?.toString()?.replace('_', '-') ?: "en"

@OptIn(ExperimentalForeignApi::class)
actual fun resolveLocal(
    zoneId: String,
    year: Int,
    month: Int,
    day: Int,
    hour: Int,
    minute: Int,
    second: Int,
): ZonedParts {
    val calendar = calendar(zoneId)
    val components = NSDateComponents()
    components.year = year.toLong()
    components.month = month.toLong()
    components.day = day.toLong()
    components.hour = hour.toLong()
    components.minute = minute.toLong()
    components.second = second.toLong()
    val date = calendar.dateFromComponents(components) ?: throw IllegalArgumentException("gap")
    val back = calendar.components(units, fromDate = date)
    if (back.year != year.toLong() || back.month != month.toLong() || back.day != day.toLong() ||
        back.hour != hour.toLong() || back.minute != minute.toLong() || back.second != second.toLong()
    ) {
        throw IllegalArgumentException("gap")
    }
    val milli = (date.timeIntervalSince1970 * 1000.0).toLong()
    return ZonedParts(milli, year, month, day, hour, minute, second)
}

@OptIn(ExperimentalForeignApi::class)
actual fun partsAt(zoneId: String, epochMilli: Long): ZonedParts {
    val calendar = calendar(zoneId)
    val date = NSDate.dateWithTimeIntervalSince1970(epochMilli / 1000.0)
    val parts = calendar.components(units, fromDate = date)
    return ZonedParts(
        epochMilli,
        parts.year.toInt(),
        parts.month.toInt(),
        parts.day.toInt(),
        parts.hour.toInt(),
        parts.minute.toInt(),
        parts.second.toInt(),
    )
}

@OptIn(ExperimentalForeignApi::class)
actual fun offsetSecondsAt(zoneId: String, epochMilli: Long): Int {
    val date = NSDate.dateWithTimeIntervalSince1970(epochMilli / 1000.0)
    return zone(zoneId).secondsFromGMTForDate(date).toInt()
}

@OptIn(ExperimentalForeignApi::class)
actual fun formatLocalDate(year: Int, month: Int, day: Int, pattern: String, localeTag: String): String {
    val calendar = calendar("Z")
    val components = NSDateComponents()
    components.year = year.toLong()
    components.month = month.toLong()
    components.day = day.toLong()
    components.hour = 12
    val date = calendar.dateFromComponents(components) ?: return ""
    val formatter = NSDateFormatter()
    formatter.locale = NSLocale(localeIdentifier = localeTag)
    formatter.timeZone = NSTimeZone.timeZoneForSecondsFromGMT(0)
    formatter.dateFormat = pattern
    return formatter.stringFromDate(date)
}

actual fun monthShortName(month: Int, localeTag: String): String =
    formatLocalDate(2026, month, 1, "MMM", localeTag)

actual fun formatString(localeTag: String, pattern: String, args: List<Any?>): String {
    var index = 0
    val patternRegex = Regex("%(\\d+)\\$([sd])|%([sd])")
    return patternRegex.replace(pattern) { match ->
        val numbered = match.groupValues[1].toIntOrNull()
        val value = if (numbered != null) args.getOrNull(numbered - 1) else args.getOrNull(index++)
        val kind = match.groupValues[2].ifEmpty { match.groupValues[3] }
        if (kind == "d") (value as? Number)?.toLong()?.toString() ?: value.toString() else value?.toString() ?: ""
    }
}

@OptIn(ExperimentalForeignApi::class)
actual fun firstWeekday(localeTag: String): Int {
    val calendar = NSCalendar.calendarWithIdentifier(NSCalendarIdentifierGregorian) ?: return 1
    calendar.locale = NSLocale(localeIdentifier = localeTag)
    val apple = calendar.firstWeekday.toInt()
    return if (apple == 1) 7 else apple - 1
}
