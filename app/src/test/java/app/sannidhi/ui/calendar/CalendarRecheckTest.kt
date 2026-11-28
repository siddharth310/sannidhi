package app.sannidhi.ui.calendar

import app.sannidhi.content.CalendarDay
import app.sannidhi.content.Lang
import app.sannidhi.content.VarjyamOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class CalendarRecheckTest {
    @Test
    fun chicagoEveningIsTheNextIndiaDay() {
        val chicago = ZonedDateTime.of(2026, 9, 11, 23, 30, 0, 0, ZoneId.of("America/Chicago"))
        assertEquals(LocalDate.of(2026, 9, 12), panchangamDate(now = chicago))
    }

    @Test
    fun torontoLateEveningIsTheNextIndiaDay() {
        val toronto = ZonedDateTime.of(2026, 11, 14, 23, 30, 0, 0, ZoneId.of("America/Toronto"))
        assertEquals(LocalDate.of(2026, 11, 15), panchangamDate(now = toronto))
    }

    @Test
    fun sixZonesShareOneIndiaDate() {
        val instant = ZonedDateTime.of(2026, 9, 12, 10, 0, 0, 0, INDIA).toInstant()
        val zones = listOf(
            "Asia/Kolkata",
            "America/Chicago",
            "America/Los_Angeles",
            "Europe/London",
            "Australia/Sydney",
            "Asia/Dubai",
        )
        zones.forEach { id ->
            val there = instant.atZone(ZoneId.of(id))
            assertEquals(id, LocalDate.of(2026, 9, 12), panchangamDate(now = there))
        }
    }

    @Test
    fun pinnedDebugDateIgnoresThePhoneClock() {
        val chicago = ZonedDateTime.of(2026, 9, 11, 23, 30, 0, 0, ZoneId.of("America/Chicago"))
        assertEquals(LocalDate.of(2026, 9, 14), panchangamDate("2026-09-14", chicago))
    }

    @Test
    fun clockMovesToThePhoneZoneAndKeepsIndiaBesideIt() {
        val shown = showClock("2026-09-12T06:20", Lang.en, phone = ZoneId.of("America/Chicago"))
        assertEquals("7:50 pm · IST 6:20 am", shown)
    }

    @Test
    fun indiaPhoneKeepsTheStoredClock() {
        val shown = showClock("2026-09-12T18:26", Lang.en, phone = INDIA)
        assertEquals("6:26 pm", shown)
    }

    @Test
    fun finderAcceptsMidnightAndUnknownTime() {
        val today = LocalDate.of(2026, 11, 14)
        val birth = LocalDate.of(1990, 1, 1)
        assertNull(finderBlock(birth, LocalTime.MIDNIGHT, false, true, today))
        assertNull(finderBlock(birth, null, true, true, today))
        assertEquals(FinderBlock.NeedDate, finderBlock(null, LocalTime.NOON, false, true, today))
        assertEquals(FinderBlock.FutureDate, finderBlock(today.plusDays(1), LocalTime.NOON, false, true, today))
        assertEquals(FinderBlock.TooEarly, finderBlock(LocalDate.of(1899, 12, 31), LocalTime.NOON, false, true, today))
        assertEquals(FinderBlock.NeedTime, finderBlock(birth, null, false, true, today))
        assertEquals(FinderBlock.NeedPlace, finderBlock(birth, LocalTime.NOON, false, false, today))
    }

    @Test
    fun leapDayAndUnknownTimeDoNotThrow() {
        val leap = readStar(birthMoment(LocalDate.of(2000, 2, 29), LocalTime.MIDNIGHT, false), BIRTH_ZONE)
        assertTrue(leap.primary.nakshatra in 1..27)
        val likely = likelyStar(LocalDate.of(1990, 6, 15), BIRTH_ZONE)
        assertTrue(likely.primary.nakshatra in 1..27)
        assertEquals(LocalTime.NOON, birthMoment(LocalDate.of(1990, 6, 15), null, true).toLocalTime())
    }

    @Test
    fun saturdayRahuIsTheThirdDaylightPartAndWednesdayHasNoAbhijit() {
        val saturday = dayClock(listOf(day("2026-11-14")), LocalDate.of(2026, 11, 14))!!
        val rahu = saturday.aside.first { it.kind == AsideKind.Rahu }
        assertEquals(LocalTime.of(9, 0), rahu.start.toLocalTime())
        assertEquals(LocalTime.of(10, 30), rahu.end.toLocalTime())
        val wednesday = dayClock(listOf(day("2026-11-11")), LocalDate.of(2026, 11, 11))!!
        assertTrue(wednesday.good.none { it.kind == GoodKind.Begin })
    }

    @Test
    fun nowLineNamesTheNextWindowAtTheEndMinute() {
        val open = GoodWindow(GoodKind.Today, LocalDateTime.of(2026, 11, 14, 7, 20), LocalDateTime.of(2026, 11, 14, 8, 56))
        val later = GoodWindow(GoodKind.Begin, LocalDateTime.of(2026, 11, 14, 11, 41), LocalDateTime.of(2026, 11, 14, 12, 30))
        val during = readNow(listOf(open, later), emptyList(), LocalDateTime.of(2026, 11, 14, 7, 40))
        assertEquals(NowChoice.Now, during?.choice)
        assertEquals(LocalTime.of(8, 56), during?.time?.toLocalTime())
        val atEnd = readNow(listOf(open, later), emptyList(), LocalDateTime.of(2026, 11, 14, 8, 56))
        assertEquals(NowChoice.Next, atEnd?.choice)
        assertEquals(LocalTime.of(11, 41), atEnd?.time?.toLocalTime())
    }

    @Test
    fun varjyamFollowsTheTtdTableAndSkipsAWindowAfterTheNextSunrise() {
        val offsets = File("../content/calendar/varjyam-offsets.csv").readLines()
            .drop(1)
            .filter { it.isNotBlank() }
            .map { line ->
                val c = line.split(",")
                VarjyamOffset(c[0].toInt(), c[2].toInt(), c[3].toInt(), c[4].toIntOrNull())
            }
        assertEquals(21, offsets.first { it.n == 6 }.start)
        assertEquals(56, offsets.first { it.n == 19 }.second)
        val ardra = dayClock(
            listOf(
                day("2026-12-01").copy(nakshatra = 6, nakshatraEnds = "2026-12-01T06:00"),
                day("2026-12-02").copy(nakshatra = 6, nakshatraEnds = "2026-12-02T06:00"),
            ),
            LocalDate.of(2026, 12, 1),
            offsets,
        )!!
        val ardraWindow = ardra.aside.filter { it.kind == AsideKind.Varjyam }.single()
        assertEquals(LocalTime.of(14, 24), ardraWindow.start.toLocalTime())
        val mula = dayClock(
            listOf(
                day("2026-12-01").copy(nakshatra = 19, nakshatraEnds = "2026-12-01T06:00"),
                day("2026-12-02").copy(nakshatra = 19, nakshatraEnds = "2026-12-02T12:00"),
            ),
            LocalDate.of(2026, 12, 1),
            offsets,
        )!!
        val named = mula.aside.filter { it.kind == AsideKind.Varjyam }
        assertEquals(1, named.size)
        assertEquals(LocalTime.of(16, 0), named.single().start.toLocalTime())
        assertTrue(named.single().end.isBefore(LocalDateTime.of(2026, 12, 2, 6, 1)))
    }

    private fun day(date: String) = CalendarDay(
        date = date,
        sunrise = "06:00",
        sunset = "18:00",
        tithi = 1,
        nakshatra = 1,
        nakshatraEnds = "${date}T20:00",
        masa = 1,
        adhika = false,
        moonRashi = 1,
        moonPct = 40,
    )
}
