package com.wayvirand.compteureau

import java.time.LocalDate

/** Verres bus un jour donné, avec l'objectif en vigueur ce jour-là. */
data class DayEntry(val glasses: Int, val goal: Int) {
    val reached: Boolean get() = glasses >= goal
}

/** État complet de l'application. Immuable et sans dépendance Android, donc testable sur JVM. */
data class WaterLog(
    val goal: Int = DEFAULT_GOAL,
    val glassMl: Int = DEFAULT_GLASS_ML,
    val days: Map<LocalDate, DayEntry> = emptyMap(),
) {
    fun day(date: LocalDate): DayEntry = days[date] ?: DayEntry(0, goal)

    fun addGlass(today: LocalDate): WaterLog = setGlasses(today, day(today).glasses + 1)

    fun removeGlass(today: LocalDate): WaterLog = setGlasses(today, day(today).glasses - 1)

    private fun setGlasses(today: LocalDate, count: Int): WaterLog =
        copy(days = days + (today to DayEntry(count.coerceIn(0, MAX_GLASSES), goal)))

    /** Le nouvel objectif vaut à partir d'aujourd'hui ; les jours passés gardent le leur. */
    fun withGoal(newGoal: Int, today: LocalDate): WaterLog {
        val g = newGoal.coerceIn(MIN_GOAL, MAX_GOAL)
        val entry = days[today]
        return copy(goal = g, days = if (entry == null) days else days + (today to entry.copy(goal = g)))
    }

    fun withGlassMl(ml: Int): WaterLog = copy(glassMl = ml.coerceIn(MIN_GLASS_ML, MAX_GLASS_ML))

    /** Jours consécutifs réussis. Une journée en cours non terminée ne casse pas la série. */
    fun streak(today: LocalDate): Int {
        var date = if (day(today).reached) today else today.minusDays(1)
        var count = 0
        while (days[date]?.reached == true) {
            count++
            date = date.minusDays(1)
        }
        return count
    }

    fun lastDays(today: LocalDate, count: Int = 7): List<Pair<LocalDate, DayEntry>> =
        (count - 1 downTo 0).map { today.minusDays(it.toLong()) }.map { it to day(it) }

    companion object {
        const val DEFAULT_GOAL = 8
        const val MIN_GOAL = 1
        const val MAX_GOAL = 20
        const val DEFAULT_GLASS_ML = 250
        const val MIN_GLASS_ML = 100
        const val MAX_GLASS_ML = 500
        const val GLASS_STEP_ML = 50
        const val MAX_GLASSES = 99
    }
}
