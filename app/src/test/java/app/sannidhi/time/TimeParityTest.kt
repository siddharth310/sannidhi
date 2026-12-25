package app.sannidhi.time

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate as JDate
import java.time.ZoneId as JZone
import java.time.ZonedDateTime as JZoned

class TimeParityTest {
    @Test
    fun civilDatesMatchJavaTimeAcrossTwoCenturies() {
        var day = JDate.of(1899, 12, 31)
        val end = JDate.of(2101, 1, 2)
        while (day.isBefore(end)) {
            val ours = LocalDate.of(day.year, day.monthValue, day.dayOfMonth)
            assertEquals(day.toString(), ours.toString())
            assertEquals(day.toEpochDay(), ours.toEpochDay())
            assertEquals(day.dayOfWeek.value, ours.dayOfWeek.value)
            assertEquals(day.dayOfYear, ours.dayOfYear)
            assertEquals(day.isLeapYear, ours.isLeapYear)
            day = day.plusDays(1)
        }
    }

    @Test
    fun monthShiftClipsTheSameWay() {
        val samples = listOf(
            JDate.of(2024, 1, 31) to 1L,
            JDate.of(2023, 1, 31) to 1L,
            JDate.of(2024, 3, 31) to -1L,
            JDate.of(2000, 2, 29) to 12L,
            JDate.of(2026, 11, 14) to -30L * 12,
        )
        samples.forEach { (date, months) ->
            val java = date.plusMonths(months)
            val ours = LocalDate.of(date.year, date.monthValue, date.dayOfMonth).plusMonths(months)
            assertEquals(java.toString(), ours.toString())
        }
    }

    @Test
    fun chicagoAndIndiaInstantsMatch() {
        val zones = listOf("Asia/Kolkata", "America/Chicago", "America/Toronto", "Europe/London", "Australia/Sydney", "Asia/Dubai")
        zones.forEach { id ->
            val java = JZoned.of(2026, 9, 11, 23, 30, 0, 0, JZone.of(id))
            val ours = ZonedDateTime.of(2026, 9, 11, 23, 30, 0, 0, ZoneId.of(id))
            assertEquals(java.toInstant().toEpochMilli(), ours.toInstant().toEpochMilli())
            val javaIndia = java.withZoneSameInstant(JZone.of("Asia/Kolkata")).toLocalDate()
            val ourIndia = ours.withZoneSameInstant(ZoneId.of("Asia/Kolkata")).toLocalDate()
            assertEquals(javaIndia.toString(), ourIndia.toString())
        }
    }
}
