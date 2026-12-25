package app.sannidhi.time

/** Local civil fields of one instant in a zone, plus the instant itself. */
data class ZonedParts(
    val epochMilli: Long,
    val year: Int,
    val month: Int,
    val day: Int,
    val hour: Int,
    val minute: Int,
    val second: Int,
)

/** Milliseconds since 1970-01-01 UTC. */
expect fun wallClockMillis(): Long

/** The phone's IANA zone id, such as Asia/Kolkata. */
expect fun systemZoneId(): String

/** The phone's current locale tag, such as te-IN. */
expect fun defaultLocaleTag(): String

/**
 * The instant for a civil time in [zoneId].
 * Throws when that civil time does not exist in the zone (a daylight-saving gap).
 */
expect fun resolveLocal(
    zoneId: String,
    year: Int,
    month: Int,
    day: Int,
    hour: Int,
    minute: Int,
    second: Int,
): ZonedParts

/** Civil fields of [epochMilli] in [zoneId]. */
expect fun partsAt(zoneId: String, epochMilli: Long): ZonedParts

/** Offset of [zoneId] at [epochMilli], in seconds east of UTC. */
expect fun offsetSecondsAt(zoneId: String, epochMilli: Long): Int

/** A formatted civil date. Android uses java.time so the existing wording stays. */
expect fun formatLocalDate(year: Int, month: Int, day: Int, pattern: String, localeTag: String): String

/** Short month name in [localeTag]. */
expect fun monthShortName(month: Int, localeTag: String): String

/** java.lang.String.format on Android, the same patterns on iPhone. */
expect fun formatString(localeTag: String, pattern: String, args: List<Any?>): String

/** java.time DayOfWeek value: Monday is 1, Sunday is 7. */
expect fun firstWeekday(localeTag: String): Int
