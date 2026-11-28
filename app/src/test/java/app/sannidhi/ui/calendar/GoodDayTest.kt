package app.sannidhi.ui.calendar

import app.sannidhi.content.CalendarDay
import app.sannidhi.practice.anniversary
import app.sannidhi.practice.reminderDates
import app.sannidhi.practice.sameCode
import app.sannidhi.practice.senderLine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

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
    fun anniversaryAndCodes() {
        assertEquals(LocalDate.of(2027, 2, 28), anniversary(LocalDate.of(2024, 2, 29), 2027))
        val dates = reminderDates(LocalDate.of(2026, 11, 25), "three")
        assertEquals(listOf(LocalDate.of(2026, 11, 22), LocalDate.of(2026, 11, 25)), dates)
        assertTrue(sameCode("KRT4-9MXA", "krt49mxa"))
        assertNull(senderLine("Sid 2"))
        assertNull(senderLine("www.example.com"))
        assertEquals("Sita", senderLine("Sita"))
    }

    private fun day(date: LocalDate, tithi: Int, nakshatra: Int) = CalendarDay(
        date = date.toString(),
        sunrise = "06:10",
        sunset = "17:40",
        tithi = tithi,
        nakshatra = nakshatra,
        masa = 8,
        adhika = false,
        moonRashi = 1,
        moonPct = 10,
    )
}
