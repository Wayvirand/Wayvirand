package com.wayvirand.compteureau

import android.content.Context
import java.time.LocalDate

/** Sauvegarde locale sur le téléphone ; aucune donnée n'est envoyée ailleurs. */
class WaterStore(context: Context) {
    private val prefs = context.getSharedPreferences("water", Context.MODE_PRIVATE)

    fun load(): WaterLog = WaterLog(
        goal = prefs.getInt(KEY_GOAL, WaterLog.DEFAULT_GOAL),
        glassMl = prefs.getInt(KEY_GLASS_ML, WaterLog.DEFAULT_GLASS_ML),
        days = decodeDays(prefs.getString(KEY_DAYS, null).orEmpty()),
    )

    fun save(log: WaterLog) {
        prefs.edit()
            .putInt(KEY_GOAL, log.goal)
            .putInt(KEY_GLASS_ML, log.glassMl)
            .putString(KEY_DAYS, encodeDays(log.days))
            .apply()
    }

    private companion object {
        const val KEY_GOAL = "goal"
        const val KEY_GLASS_ML = "glass_ml"
        const val KEY_DAYS = "days"
    }
}

/** Une ligne par jour : `2026-01-31,6,8` (date, verres, objectif). */
internal fun encodeDays(days: Map<LocalDate, DayEntry>): String =
    days.toSortedMap().entries.joinToString("\n") { (d, e) -> "$d,${e.glasses},${e.goal}" }

/** Ignore les lignes illisibles plutôt que de perdre tout l'historique. */
internal fun decodeDays(text: String): Map<LocalDate, DayEntry> =
    text.lineSequence().mapNotNull { line ->
        runCatching {
            val (date, glasses, goal) = line.split(",")
            LocalDate.parse(date) to DayEntry(glasses.toInt(), goal.toInt())
        }.getOrNull()
    }.toMap()
