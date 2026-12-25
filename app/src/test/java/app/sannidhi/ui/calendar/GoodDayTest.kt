package app.sannidhi.ui.calendar

import app.sannidhi.time.*

import app.sannidhi.content.CalendarDay
import app.sannidhi.practice.anniversary
import app.sannidhi.practice.reminderDates
import app.sannidhi.practice.sameCode
import app.sannidhi.practice.senderLine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GoodDayTest {
    @Test
    fun taraAndChandra() {
        assertEquals(2, taraNumber(4, 23))
        assertEquals(4, taraNumber(4, 7))
        assertEquals(2, taraNumber(27, 1))
        assertEquals(1, chandraHouse(1, 1))
        assertEquals(3, chandraHouse(3, 1))
    }

    @Test
    fun windowAndRikta() {
        val today = LocalDate.of(2026, 11, 15)
        val days = (1..31).map { offset ->
            val date = today.plusDays(offset.toLong())
            day(date, tithi = if (offset == 4) 4 else 2, nakshatra = 13)
        }
        val hits = findGoodDays(
            days, today, 30, setOf("hasta"), setOf("mon"), emptySet(),
            mapOf("hasta" to 13), birthStar = 14, birthRashi = 1,
        )
        assertTrue(hits.none { it.date == today.plusDays(4) })
        assertTrue(hits.any { it.date == today.plusDays(30) })
        assertTrue(hits.none { it.date == today.plusDays(31) })
        val longer = findGoodDays(
            days, today, 60, setOf("hasta"), setOf("mon"), emptySet(),
            mapOf("hasta" to 13), birthStar = 14, birthRashi = 1,
        )
        assertTrue(longer.any { it.date == today.plusDays(31) })
    }

    @Test
    fun ugadiFromChaitraPratipada() {
        val ksaya = listOf(
            day(LocalDate.of(2026, 3, 18), tithi = 29, nakshatra = 25, masa = 12),
            day(
                LocalDate.of(2026, 3, 19), tithi = 30, nakshatra = 26, masa = 12,
                sunrise = "06:20", tithiEnds = "2026-03-19T06:54",
            ),
            day(LocalDate.of(2026, 3, 20), tithi = 2, nakshatra = 27, masa = 1, sunrise = "06:20"),
        )
        assertEquals(LocalDate.of(2026, 3, 19), nextUgadi(ksaya, LocalDate.of(2026, 3, 1)))

        val sunrise = listOf(
            day(LocalDate.of(2027, 4, 6), tithi = 30, nakshatra = 26, masa = 12, sunrise = "06:07"),
            day(LocalDate.of(2027, 4, 7), tithi = 1, nakshatra = 27, masa = 1, sunrise = "06:06"),
            day(LocalDate.of(2027, 4, 8), tithi = 2, nakshatra = 1, masa = 1, verify = true),
        )
        val today = LocalDate.of(2026, 12, 24)
        assertEquals(LocalDate.of(2027, 4, 7), nextUgadi(sunrise, today))
        assertEquals(104, ChronoUnit.DAYS.between(today, LocalDate.of(2027, 4, 7)).toInt())
    }

    @Test
    fun tillUgadiAndVerify() {
        val today = LocalDate.of(2027, 4, 5)
        val days = listOf(
            day(LocalDate.of(2027, 4, 6), tithi = 2, nakshatra = 13, masa = 12),
            day(LocalDate.of(2027, 4, 7), tithi = 1, nakshatra = 13, masa = 1),
            day(LocalDate.of(2027, 4, 8), tithi = 2, nakshatra = 13, masa = 1, verify = true),
            day(LocalDate.of(2027, 4, 9), tithi = 3, nakshatra = 13, masa = 1, verify = true),
        )
        val ugadi = nextUgadi(days, today)
        assertEquals(LocalDate.of(2027, 4, 7), ugadi)
        val till = findGoodDays(
            days, today, 60, setOf("hasta"), setOf("mon"), emptySet(),
            mapOf("hasta" to 13), birthStar = null, birthRashi = null, until = ugadi,
        )
        assertTrue(till.any { it.date == LocalDate.of(2027, 4, 7) })
        assertTrue(till.none { it.date.isAfter(LocalDate.of(2027, 4, 7)) })
        val longer = findGoodDays(
            days, today, 60, setOf("hasta"), setOf("mon"), emptySet(),
            mapOf("hasta" to 13), birthStar = null, birthRashi = null,
        )
        assertTrue(longer.filter { it.date.isAfter(LocalDate.of(2027, 4, 7)) }.all { it.verify })
        assertTrue(longer.filter { !it.date.isAfter(LocalDate.of(2027, 4, 7)) }.none { it.verify })
    }

    @Test
    fun monthGroupsKeepTopOrder() {
        val hits = listOf(
            hit(LocalDate.of(2026, 12, 26), preferred = true),
            hit(LocalDate.of(2026, 12, 28), preferred = false),
            hit(LocalDate.of(2027, 1, 2), preferred = true),
            hit(LocalDate.of(2026, 12, 30), preferred = true),
        )
        val months = hitsByMonth(hits)
        assertEquals(listOf(YearMonth.of(2026, 12), YearMonth.of(2027, 1)), months.map { it.first })
        assertEquals(
            listOf(LocalDate.of(2026, 12, 26), LocalDate.of(2026, 12, 30), LocalDate.of(2026, 12, 28)),
            months.first().second.map { it.date },
        )
    }

    @Test
    fun anniversaryAndCodes() {
        assertEquals(LocalDate.of(2027, 2, 28), anniversary(LocalDate.of(2024, 2, 29), 2027))
        val dates = reminderDates(LocalDate.of(2026, 11, 25), "three")
        assertEquals(listOf(LocalDate.of(2026, 11, 22), LocalDate.of(2026, 11, 25)), dates)
        assertTrue(sameCode("KRT4-9MXA", "krt49mxa"))
        assertNull(senderLine("Sid 2"))
        assertNull(senderLine("www.example.com"))
        assertEquals("Sita", senderLine("Sita"))
    }

    private fun day(
        date: LocalDate,
        tithi: Int,
        nakshatra: Int,
        masa: Int = 8,
        sunrise: String = "06:10",
        tithiEnds: String? = null,
        verify: Boolean = false,
    ) = CalendarDay(
        date = date.toString(),
        sunrise = sunrise,
        sunset = "17:40",
        tithi = tithi,
        tithiEnds = tithiEnds,
        nakshatra = nakshatra,
        masa = masa,
        adhika = false,
        moonRashi = 1,
        moonPct = 10,
        verify = verify,
    )

    private fun hit(date: LocalDate, preferred: Boolean) = GoodDayHit(
        date = date,
        nakshatra = 13,
        tara = null,
        chandra = null,
        preferredWeekday = preferred,
        special = false,
    )
}
