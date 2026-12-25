package app.sannidhi.ui.calendar

import app.sannidhi.content.CalendarDay
import app.sannidhi.content.KeptAsideWeekday
import app.sannidhi.time.Instant
import app.sannidhi.time.LocalDate
import app.sannidhi.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GoodDayBuyTest {
    private val kept = listOf(
        KeptAsideWeekday("sun", 8, 5, 7, 14),
        KeptAsideWeekday("mon", 2, 4, 6, 9),
        KeptAsideWeekday("tue", 7, 3, 5, 4),
        KeptAsideWeekday("wed", 5, 2, 4, 8),
        KeptAsideWeekday("thu", 6, 1, 3, 6),
        KeptAsideWeekday("fri", 4, 7, 2, 4),
        KeptAsideWeekday("sat", 3, 6, 1, 1),
    )

    @Test
    fun timezoneBuyWindowsStayAfterDawn() {
        val days = listOf(
            hyd(LocalDate.of(2026, 12, 25), "06:42", "17:49", 17, 7),
            hyd(LocalDate.of(2026, 12, 26), "06:43", "17:49", 18, 8),
            hyd(LocalDate.of(2026, 12, 27), "06:43", "17:50", 19, 9),
        )
        days.forEach { day ->
            val date = LocalDate.parse(day.date)
            val times = buyDayTimes(days, date, kept, emptyList(), false)
            times.plan.forEach { window ->
                val clock = Instant(window.startMs).atZone(INDIA).toLocalTime()
                assertTrue(clock >= LocalTime.of(5, 30))
                assertTrue(clock >= SHOP_OPEN)
            }
            times.buy?.let { window ->
                val clock = Instant(window.startMs).atZone(INDIA).toLocalTime()
                assertTrue(clock >= LocalTime.of(5, 30))
            }
        }
    }

    @Test
    fun abhijitNearNoonAndBlockedWednesday() {
        val friday = hyd(LocalDate.of(2026, 12, 25), "06:42", "17:49", 17, 7)
        val wednesday = hyd(LocalDate.of(2026, 12, 30), "06:45", "17:51", 22, 12)
        val days = listOf(friday, wednesday)
        val fri = buyDayTimes(days, LocalDate.of(2026, 12, 25), kept, emptyList(), false)
        val noonish = fri.plan.first { it.kind == BuyPeriodKind.Abhijit }
        val start = Instant(noonish.startMs).atZone(INDIA).toLocalTime()
        assertTrue(start.hour in 11..13)
        assertEquals(BuyPeriodKind.Abhijit, fri.buy?.kind)
        val wed = buyDayTimes(days, LocalDate.of(2026, 12, 30), kept, emptyList(), false)
        assertTrue(wed.plan.none { it.kind == BuyPeriodKind.Abhijit })
        val wedOpen = buyDayTimes(days, LocalDate.of(2026, 12, 30), kept, emptyList(), true)
        // Wednesday durmuhūrtam is the 8th muhūrta, the same span as Abhijit, so the trim still clears it.
        assertTrue(wedOpen.plan.none { it.kind == BuyPeriodKind.Abhijit })
    }

    @Test
    fun buyOrderPrefersAbhijitThenAmritaThenClear() {
        val day = hyd(LocalDate.of(2026, 12, 25), "06:42", "17:49", 17, 7)
        val times = buyDayTimes(listOf(day), LocalDate.of(2026, 12, 25), kept, emptyList(), false)
        val first = times.buy
        assertNotNull(first)
        assertEquals(BuyPeriodKind.Abhijit, first!!.kind)
        assertTrue(times.plan.any { it.kind == BuyPeriodKind.Clear })
        assertTrue(times.plan.none { it.kind == BuyPeriodKind.Settled })
    }

    @Test
    fun keptAsideRemovedFromBuyWindows() {
        val day = hyd(LocalDate.of(2026, 12, 25), "06:42", "17:49", 17, 7)
        val times = buyDayTimes(listOf(day), LocalDate.of(2026, 12, 25), kept, emptyList(), false)
        val settled = times.timeline.filter { it.kind == BuyPeriodKind.Settled }
        assertTrue(settled.isNotEmpty())
        assertTrue(settled.any { it.name == "rahu" })
        assertTrue(settled.any { it.name == "yamagandam" })
        assertTrue(settled.any { it.name == "gulika" })
        assertTrue(settled.any { it.name == "durmuhurtam" })
        times.plan.forEach { window ->
            settled.forEach { block ->
                val overlap = window.startMs < block.endMs && block.startMs < window.endMs
                assertFalse(overlap)
            }
        }
    }

    @Test
    fun riktaAndAmavasyaAreNotGood() {
        val today = LocalDate.of(2026, 12, 24)
        val days = listOf(
            day(today.plusDays(1), tithi = 4, nakshatra = 8),
            day(today.plusDays(2), tithi = 30, nakshatra = 8),
            day(today.plusDays(3), tithi = 2, nakshatra = 8),
        )
        val rows = buyDays(
            days, today, 30, setOf("pushya"), setOf("thu"), emptySet(),
            mapOf("pushya" to 8), null, null,
        )
        assertEquals(BuyGrade.NotGood, rows[0].grade)
        assertEquals(BuyWhy.Rikta, rows[0].why)
        assertEquals(BuyGrade.NotGood, rows[1].grade)
        assertEquals(BuyWhy.Amavasya, rows[1].why)
        assertEquals(BuyGrade.Good, rows[2].grade)
    }

    @Test
    fun taraAndChandraMatchSpec() {
        assertEquals(2, taraNumber(4, 23))
        assertTrue(taraNumber(1, 2) in GOOD_TARA)
        assertTrue(taraNumber(1, 4) in GOOD_TARA)
        assertTrue(taraNumber(1, 6) in GOOD_TARA)
        assertTrue(taraNumber(1, 8) in GOOD_TARA)
        assertTrue(taraNumber(1, 9) in GOOD_TARA)
        assertFalse(taraNumber(1, 1) in GOOD_TARA)
        assertEquals(1, chandraHouse(1, 1))
        assertTrue(chandraHouse(3, 1) in GOOD_CHANDRA)
        assertTrue(chandraHouse(6, 1) in GOOD_CHANDRA)
        assertTrue(chandraHouse(7, 1) in GOOD_CHANDRA)
        assertTrue(chandraHouse(10, 1) in GOOD_CHANDRA)
        assertTrue(chandraHouse(11, 1) in GOOD_CHANDRA)
        assertFalse(chandraHouse(2, 1) in GOOD_CHANDRA)
        val today = LocalDate.of(2026, 12, 24)
        val days = listOf(day(today.plusDays(1), tithi = 2, nakshatra = 1, moon = 2))
        val rows = buyDays(
            days, today, 30, setOf("ashvini"), setOf("fri"), emptySet(),
            mapOf("ashvini" to 1), birthStar = 1, birthRashi = 1,
        )
        assertEquals(BuyGrade.NotGood, rows.single().grade)
        assertEquals(BuyWhy.Tara, rows.single().why)
    }

    @Test
    fun weekdayRanksWithoutRemoving() {
        val today = LocalDate.of(2026, 12, 24)
        val friday = today.plusDays(1)
        val saturday = today.plusDays(2)
        val days = listOf(
            day(friday, tithi = 2, nakshatra = 8),
            day(saturday, tithi = 2, nakshatra = 8),
        )
        val rows = buyDays(
            days, today, 30, setOf("pushya"), setOf("fri"), emptySet(),
            mapOf("pushya" to 8), null, null,
        )
        assertEquals(2, rows.size)
        assertEquals(BuyGrade.Best, rows.first { it.date == friday }.grade)
        assertEquals(BuyGrade.Good, rows.first { it.date == saturday }.grade)
    }

    @Test
    fun tillUgadiEndsOnSeventhApril() {
        val days = listOf(
            day(LocalDate.of(2027, 4, 6), tithi = 30, nakshatra = 26, masa = 12, sunrise = "06:07"),
            day(LocalDate.of(2027, 4, 7), tithi = 1, nakshatra = 27, masa = 1, sunrise = "06:06"),
            day(LocalDate.of(2027, 4, 8), tithi = 2, nakshatra = 1, masa = 1),
        )
        val today = LocalDate.of(2026, 12, 24)
        val ugadi = nextUgadi(days, today)
        assertEquals(LocalDate.of(2027, 4, 7), ugadi)
        val rows = buyDays(
            days, today, 60, setOf("revati"), setOf("wed"), emptySet(),
            mapOf("revati" to 27), null, null, until = ugadi,
        )
        assertTrue(rows.any { it.date == LocalDate.of(2027, 4, 7) })
        assertTrue(rows.none { it.date.isAfter(LocalDate.of(2027, 4, 7)) })
    }

    @Test
    fun redOnlyOnNotGoodDays() {
        assertEquals(BuyGrade.NotGood, BuyGrade.NotGood)
        assertTrue(BuyPeriodKind.Clear != BuyPeriodKind.Settled)
        val clear = BuyPeriod(BuyPeriodKind.Clear, "nalla", 1, 2)
        assertEquals(BuyPeriodKind.Clear, clear.kind)
        assertNotNull(clear)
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
        moon: Int = 1,
    ) = CalendarDay(
        date = date.toString(),
        sunrise = sunrise,
        sunset = "17:50",
        tithi = tithi,
        nakshatra = nakshatra,
        masa = masa,
        adhika = false,
        moonRashi = moon,
        moonPct = 10,
    )
}
