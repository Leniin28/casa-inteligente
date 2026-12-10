package com.ecore.demo2.feature.electricity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecore.demo2.core.repository.SmartHomeRepository
import com.ecore.demo2.core.ui.AutoRefresher
import com.ecore.demo2.core.ui.LoadState
import com.ecore.demo2.core.ui.keepDataOnError
import com.ecore.demo2.core.ui.loadCatching
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ElectricityViewModel @Inject constructor(
    private val repository: SmartHomeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ElectricityUiState())
    val uiState: StateFlow<ElectricityUiState> = _uiState.asStateFlow()

    private val autoRefresher = AutoRefresher(viewModelScope) { load(silent = true) }
    private val firebaseRef = try {
        FirebaseDatabase.getInstance().reference
    } catch (_: Exception) {
        null
    }

    init {
        refresh()
        try {
            firebaseRef?.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val voltajeObj = findValueByKey(snapshot, "voltaje_v") ?: findValueByKey(snapshot, "voltage")
                    val v = (voltajeObj as? Number)?.toDouble()
                    if (v != null) {
                        _uiState.update { currentState ->
                            val currentLoad = currentState.reading
                            if (currentLoad is LoadState.Success) {
                                val old = currentLoad.data
                                val newPower = v * (if (old.current > 0.0) old.current else 4.5)
                                val newEnergy = old.energyTodayKwh + 0.001
                                currentState.copy(
                                    reading = LoadState.Success(
                                        old.copy(
                                            voltage = v,
                                            power = newPower,
                                            energyTodayKwh = newEnergy
                                        )
                                    )
                                )
                            } else {
                                currentState
                            }
                        }
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            })
        } catch (_: Exception) {}
    }

    fun refresh() {
        viewModelScope.launch { load(silent = false) }
    }

    fun startAutoRefresh() = autoRefresher.start()

    fun stopAutoRefresh() = autoRefresher.stop()

    private suspend fun load(silent: Boolean) {
        if (!silent) _uiState.update { it.copy(reading = LoadState.Loading) }
        val result = loadCatching { repository.getElectricity() }
        _uiState.update { it.copy(reading = if (silent) result.keepDataOnError(it.reading) else result) }
    }

    private fun findValueByKey(snapshot: DataSnapshot, targetKey: String): Any? {
        if (snapshot.key.equals(targetKey, ignoreCase = true)) {
            return snapshot.value
        }
        for (child in snapshot.children) {
            val found = findValueByKey(child, targetKey)
            if (found != null) return found
        }
        return null
    }
}
