package com.wayvirand.compteureau

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UiState(val log: WaterLog, val today: LocalDate)

class WaterViewModel(app: Application) : AndroidViewModel(app) {
    private val store = WaterStore(app)
    private val _state = MutableStateFlow(UiState(store.load(), LocalDate.now()))
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun addGlass() = update { log, today -> log.addGlass(today) }
    fun removeGlass() = update { log, today -> log.removeGlass(today) }
    fun changeGoal(delta: Int) = update { log, today -> log.withGoal(log.goal + delta, today) }
    fun changeGlassMl(delta: Int) = update { log, _ -> log.withGlassMl(log.glassMl + delta) }

    /** À appeler au retour dans l'application : le jour a pu changer. */
    fun refreshDate() {
        _state.value = _state.value.copy(today = LocalDate.now())
    }

    private fun update(change: (WaterLog, LocalDate) -> WaterLog) {
        val today = LocalDate.now()
        val log = change(_state.value.log, today)
        _state.value = UiState(log, today)
        store.save(log)
    }
}
