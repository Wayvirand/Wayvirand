package com.wayvirand.compteureau

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WaterLogTest {
    private val today = LocalDate.of(2026, 3, 1)

    private fun WaterLog.drink(date: LocalDate, n: Int) = (1..n).fold(this) { l, _ -> l.addGlass(date) }

    @Test fun `ajoute et retire sans passer sous zero`() {
        val log = WaterLog().drink(today, 2).removeGlass(today)
        assertEquals(1, log.day(today).glasses)
        assertEquals(0, log.removeGlass(today).removeGlass(today).day(today).glasses)
    }

    @Test fun `un nouveau jour repart de zero`() {
        assertEquals(0, WaterLog().drink(today, 5).day(today.plusDays(1)).glasses)
    }

    @Test fun `objectif atteint`() {
        val log = WaterLog(goal = 3)
        assertFalse(log.drink(today, 2).day(today).reached)
        assertTrue(log.drink(today, 3).day(today).reached)
    }

    @Test fun `changer objectif ne modifie pas les jours passes`() {
        val yesterday = today.minusDays(1)
        val log = WaterLog(goal = 2).drink(yesterday, 2).drink(today, 2).withGoal(5, today)
        assertTrue(log.day(yesterday).reached)
        assertFalse(log.day(today).reached)
        assertEquals(5, log.day(today).goal)
    }

    @Test fun `bornes des reglages`() {
        assertEquals(WaterLog.MIN_GOAL, WaterLog().withGoal(0, today).goal)
        assertEquals(WaterLog.MAX_GOAL, WaterLog().withGoal(500, today).goal)
        assertEquals(WaterLog.MIN_GLASS_ML, WaterLog().withGlassMl(0).glassMl)
    }

    @Test fun `la serie tolere la journee en cours et s'arrete a un trou`() {
        var log = WaterLog(goal = 1)
        for (d in listOf(1L, 2L, 4L)) log = log.addGlass(today.minusDays(d))
        assertEquals(2, log.streak(today))
        assertEquals(3, log.addGlass(today).streak(today))
        assertEquals(0, WaterLog().streak(today))
    }

    @Test fun `sept derniers jours du plus ancien au plus recent`() {
        val days = WaterLog().lastDays(today)
        assertEquals(7, days.size)
        assertEquals(today.minusDays(6), days.first().first)
        assertEquals(today, days.last().first)
    }

    @Test fun `sauvegarde aller-retour et lignes corrompues ignorees`() {
        val days = WaterLog(goal = 4).drink(today, 3).drink(today.minusDays(1), 1).days
        assertEquals(days, decodeDays(encodeDays(days)))
        assertEquals(days, decodeDays(encodeDays(days) + "\nabc\n2026-99-99,1,2"))
        assertTrue(decodeDays("").isEmpty())
    }
}
