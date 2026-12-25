package app.sannidhi.calendar

import java.io.File
import kotlinx.serialization.json.Json

/**
 * Reads the TTD content files. Calendar screens are not rewritten here.
 * Values stay as printed; this loader does not fill gaps from the computed engine.
 */
object TtdLoader {
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = true }

    fun daysFile(root: File) = File(root, "days.json")
    fun keptAsideFile(root: File) = File(root, "weekday-kept-aside.json")
    fun muhurtaFile(root: File) = File(root, "muhurta-rules.json")

    fun loadDays(root: File): TtdDaysPack =
        json.decodeFromString(TtdDaysPack.serializer(), daysFile(root).readText())

    fun loadKeptAside(root: File): TtdKeptAsidePack =
        json.decodeFromString(TtdKeptAsidePack.serializer(), keptAsideFile(root).readText())

    fun loadMuhurtaRules(root: File): TtdMuhurtaPack =
        json.decodeFromString(TtdMuhurtaPack.serializer(), muhurtaFile(root).readText())

    /** When a star changes inside the day, the stretch before and after the change are separate. */
    fun nakshatraSpans(day: TtdDay): List<TtdNakshatraSpan> {
        val first = day.nakshatra.name
        val end = day.nakshatra.end
        val next = day.nakshatra.next
        if (first == null && end == null && next == null) return emptyList()
        if (next.isNullOrBlank() || end.isNullOrBlank()) {
            return listOf(TtdNakshatraSpan(first, null, end))
        }
        return listOf(
            TtdNakshatraSpan(first, null, end),
            TtdNakshatraSpan(next, end, null),
        )
    }
}
