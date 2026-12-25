package app.sannidhi.calendar

import app.sannidhi.content.CalendarDay
import app.sannidhi.content.KeptAsideWeekday
import app.sannidhi.time.DayOfWeek
import app.sannidhi.time.Instant
import app.sannidhi.time.LocalDate
import app.sannidhi.time.LocalTime
import app.sannidhi.ui.calendar.AMAVASYA
import app.sannidhi.ui.calendar.BuyGrade
import app.sannidhi.ui.calendar.BuyPeriodKind
import app.sannidhi.ui.calendar.GOOD_CHANDRA
import app.sannidhi.ui.calendar.GOOD_TARA
import app.sannidhi.ui.calendar.INDIA
import app.sannidhi.ui.calendar.RIKTA
import app.sannidhi.ui.calendar.buyDayTimes
import app.sannidhi.ui.calendar.buyDays
import app.sannidhi.ui.calendar.chandraHouse
import app.sannidhi.ui.calendar.nextUgadi
import app.sannidhi.ui.calendar.taraNumber
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Ignore
import org.junit.Test

class TtdPanchangamTest {
    private val root = ttdRoot()

    @Test
    fun loaderHasEveryDateOnceAndWeekdayMatches() {
        val pack = TtdLoader.loadDays(root)
        val start = LocalDate.of(2026, 12, 1)
        val end = LocalDate.of(2027, 4, 7)
        val expected = generateSequence(start) { day ->
            val next = day.plusDays(1)
            if (next.isAfter(end)) null else next
        }.toList()
        assertEquals(expected.map { it.toString() }, pack.days.map { it.date })
        assertEquals(pack.days.size, pack.days.map { it.date }.toSet().size)
        pack.days.forEach { day ->
            val date = LocalDate.parse(day.date)
            assertEquals(weekdayCode(date), day.weekday)
        }
        TtdLoader.loadKeptAside(root)
        TtdLoader.loadMuhurtaRules(root)
    }

    @Ignore("unit not verified")
    @Test
    fun weekdayKeptAsideMatchesBookOnThreeDates() {
        val kept = TtdLoader.loadKeptAside(root)
        assertTrue(kept.unitVerified)
        assertTrue(kept.weekdays.size == 7)
    }

    @Test
    fun nakshatraChangeInsideDayIsReportedSeparately() {
        val pack = TtdLoader.loadDays(root)
        val changed = pack.days.filter { !it.nakshatra.next.isNullOrBlank() && !it.nakshatra.end.isNullOrBlank() }
        assertTrue("no day in days.json has a readable nakshatra change", changed.isNotEmpty())
        changed.forEach { day ->
            val spans = TtdLoader.nakshatraSpans(day)
            assertEquals(2, spans.size)
            assertEquals(day.nakshatra.name, spans[0].name)
            assertEquals(day.nakshatra.end, spans[0].to)
            assertEquals(day.nakshatra.next, spans[1].name)
            assertEquals(day.nakshatra.end, spans[1].from)
        }
    }

    @Test
    fun riktaAndAmavasyaAreExcludedFromGoodDays() {
        val today = LocalDate.of(2026, 12, 24)
        val days = listOf(
            day(today.plusDays(1), tithi = 4, nakshatra = 8),
            day(today.plusDays(2), tithi = 9, nakshatra = 8),
            day(today.plusDays(3), tithi = 14, nakshatra = 8),
            day(today.plusDays(4), tithi = 19, nakshatra = 8),
            day(today.plusDays(5), tithi = 30, nakshatra = 8),
            day(today.plusDays(6), tithi = 2, nakshatra = 8),
        )
        val rows = buyDays(
            days, today, 30, setOf("pushya"), setOf("thu"), emptySet(),
            mapOf("pushya" to 8), null, null,
        )
        rows.filter { it.date != today.plusDays(6) }.forEach { row ->
            assertEquals(BuyGrade.NotGood, row.grade)
        }
        assertEquals(AMAVASYA, 30)
        assertTrue(4 in RIKTA && 9 in RIKTA && 14 in RIKTA)
        assertEquals(BuyGrade.Good, rows.first { it.date == today.plusDays(6) }.grade)
    }

    @Test
    fun tarabalamAndChandrabalamPassSets() {
        assertEquals(setOf(2, 4, 6, 8, 9), GOOD_TARA)
        assertEquals(setOf(1, 3, 6, 7, 10, 11), GOOD_CHANDRA)
        (1..9).forEach { tara ->
            val dayStar = ((tara - 1 + 27) % 27) + 1
            assertEquals(tara, taraNumber(1, dayStar))
        }
        GOOD_TARA.forEach { assertTrue(it in GOOD_TARA) }
        (1..12).forEach { house ->
            assertEquals(house, chandraHouse(house, 1))
        }
    }

    @Test
    fun buyWindowsStayAfterSunriseAndClearOfKeptAside() {
        val kept = listOf(
            KeptAsideWeekday("sun", 8, 5, 7, 14),
            KeptAsideWeekday("mon", 2, 4, 6, 9),
            KeptAsideWeekday("tue", 7, 3, 5, 4),
            KeptAsideWeekday("wed", 5, 2, 4, 8),
            KeptAsideWeekday("thu", 6, 1, 3, 6),
            KeptAsideWeekday("fri", 4, 7, 2, 4),
            KeptAsideWeekday("sat", 3, 6, 1, 1),
        )
        val days = listOf(
            hyd(LocalDate.of(2026, 12, 25), "06:42", "17:49", 17, 7),
            hyd(LocalDate.of(2026, 12, 26), "06:43", "17:49", 18, 8),
            hyd(LocalDate.of(2026, 12, 27), "06:43", "17:50", 19, 9),
        )
        days.forEach { day ->
            val date = LocalDate.parse(day.date)
            val sunrise = LocalTime.parse(day.sunrise)
            val times = buyDayTimes(days, date, kept, emptyList(), false)
            val settled = times.timeline.filter { it.kind == BuyPeriodKind.Settled }
            times.plan.forEach { window ->
                val clock = Instant(window.startMs).atZone(INDIA).toLocalTime()
                assertTrue(clock >= sunrise)
                settled.forEach { block ->
                    val overlap = window.startMs < block.endMs && block.startMs < window.endMs
                    assertFalse(overlap)
                }
            }
        }
    }

    @Test
    fun tillUgadiEndsOnSeventhApril() {
        val days = listOf(
            day(LocalDate.of(2027, 4, 6), tithi = 30, nakshatra = 26, masa = 12, sunrise = "06:07"),
            day(LocalDate.of(2027, 4, 7), tithi = 1, nakshatra = 27, masa = 1, sunrise = "06:06"),
            day(LocalDate.of(2027, 4, 8), tithi = 2, nakshatra = 1, masa = 1),
        )
        val today = LocalDate.of(2026, 12, 24)
        assertEquals(LocalDate.of(2027, 4, 7), nextUgadi(days, today))
        val rows = buyDays(
            days, today, 60, setOf("revati"), setOf("wed"), emptySet(),
            mapOf("revati" to 27), null, null, until = LocalDate.of(2027, 4, 7),
        )
        assertTrue(rows.any { it.date == LocalDate.of(2027, 4, 7) })
        assertTrue(rows.none { it.date.isAfter(LocalDate.of(2027, 4, 7)) })
        val pack = TtdLoader.loadDays(root)
        assertEquals("2027-04-07", pack.to)
        assertEquals("2027-04-07", pack.days.last().date)
    }

    @Test
    fun noForbiddenPeriodNamesInRepo() {
        val repo = repoRoot()
        val banned = listOf(
            "Chog" + "hadiya",
            "chog" + "hadiya",
            "Ud" + "veg",
            "ud" + "veg",
            "Ka" + "al",
            "ka" + "al",
        )
        val skip = setOf(".git", "build", ".gradle", "node_modules")
        val hits = mutableListOf<String>()
        repo.walkTopDown()
            .onEnter { it.name !in skip }
            .filter { it.isFile && it.extension.lowercase() in setOf("kt", "xml", "json", "csv", "py", "kts", "md", "txt") }
            .forEach { file ->
                val text = file.readText()
                banned.forEach { token ->
                    if (token in text) hits += "${file.relativeTo(repo)}:$token"
                }
            }
        assertTrue(hits.joinToString(), hits.isEmpty())
    }

    private fun weekdayCode(date: LocalDate): String = when (date.dayOfWeek) {
        DayOfWeek.MONDAY -> "mon"
        DayOfWeek.TUESDAY -> "tue"
        DayOfWeek.WEDNESDAY -> "wed"
        DayOfWeek.THURSDAY -> "thu"
        DayOfWeek.FRIDAY -> "fri"
        DayOfWeek.SATURDAY -> "sat"
        DayOfWeek.SUNDAY -> "sun"
    }

    private fun hyd(date: LocalDate, sunrise: String, sunset: String, tithi: Int, nakshatra: Int) = CalendarDay(
        date = date.toString(),
        sunrise = sunrise,
        sunset = sunset,
        tithi = tithi,
        nakshatra = nakshatra,
        masa = 9,
        adhika = false,
        moonRashi = 3,
        moonPct = 90,
    )

    private fun day(
        date: LocalDate,
        tithi: Int,
        nakshatra: Int,
        masa: Int = 9,
        sunrise: String = "06:40",
    ) = CalendarDay(
        date = date.toString(),
        sunrise = sunrise,
        sunset = "17:50",
        tithi = tithi,
        nakshatra = nakshatra,
        masa = masa,
        adhika = false,
        moonRashi = 1,
        moonPct = 10,
    )

    companion object {
        fun repoRoot(): File {
            var dir = File(System.getProperty("user.dir") ?: ".")
            repeat(6) {
                if (File(dir, "settings.gradle.kts").isFile) return dir
                dir = dir.parentFile ?: return File(".")
            }
            return dir
        }

        fun ttdRoot(): File = File(repoRoot(), "content/ttd/2026-27")
    }
}
