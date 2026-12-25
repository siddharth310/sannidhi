package app.sannidhi.ui.v4

import app.sannidhi.time.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FestivalStageTest {
    @Test
    fun tenDaysBeforeOpensOnPreWithoutThePrepareCard() {
        val day = LocalDate.of(2026, 12, 16)
        val facts = stageFacts(day.minusDays(10), listOf(listOf(day)), preDays = 5, postDays = 1)
        assertEquals(StageKind.Pre, facts.kind)
        assertEquals(10, facts.daysUntil)
        assertFalse(facts.prepareFirst)
    }

    @Test
    fun twoDaysBeforePutsPrepareFirst() {
        val day = LocalDate.of(2026, 12, 16)
        val facts = stageFacts(day.minusDays(2), listOf(listOf(day)), preDays = 5, postDays = 1)
        assertEquals(StageKind.Pre, facts.kind)
        assertEquals(2, facts.daysUntil)
        assertTrue(facts.prepareFirst)
    }

    @Test
    fun theDayItselfOpensOnDuring() {
        val day = LocalDate.of(2026, 12, 16)
        val facts = stageFacts(day, listOf(listOf(day)), preDays = 5, postDays = 1)
        assertEquals(StageKind.During, facts.kind)
        assertEquals(1, facts.dayNumber)
        assertEquals(1, facts.dayCount)
    }

    @Test
    fun dayFourOfARangeStaysInsideThatRange() {
        val start = LocalDate.of(2026, 10, 11)
        val span = (0 until 10).map { start.plusDays(it.toLong()) }
        val facts = stageFacts(start.plusDays(3), listOf(span), preDays = 5, postDays = 1)
        assertEquals(StageKind.During, facts.kind)
        assertEquals(4, facts.dayNumber)
        assertEquals(10, facts.dayCount)
    }

    @Test
    fun theDayAfterOpensOnPost() {
        val day = LocalDate.of(2026, 12, 16)
        val facts = stageFacts(day.plusDays(1), listOf(listOf(day)), preDays = 5, postDays = 1)
        assertEquals(StageKind.Post, facts.kind)
        assertEquals(-1, facts.daysUntil)
    }

    @Test
    fun aMonthlyDateUsesTheNextOccurrence() {
        val first = LocalDate.of(2026, 12, 5)
        val second = LocalDate.of(2027, 1, 4)
        val facts = stageFacts(LocalDate.of(2026, 12, 20), listOf(listOf(first), listOf(second)), preDays = 1, postDays = 0)
        assertEquals(StageKind.Pre, facts.kind)
        assertEquals(15, facts.daysUntil)
        assertFalse(facts.prepareFirst)
    }

    @Test
    fun aSeasonDayKeepsItsPlaceInTheSeason() {
        val start = LocalDate.of(2026, 12, 16)
        val span = (0 until 30).map { start.plusDays(it.toLong()) }
        val facts = stageFacts(start.plusDays(11), listOf(span), preDays = 3, postDays = 0)
        assertEquals(StageKind.During, facts.kind)
        assertEquals(12, facts.dayNumber)
        assertEquals(30, facts.dayCount)
    }
}
