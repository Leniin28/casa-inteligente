package com.ecore.demo2.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecore.demo2.core.datastore.SettingsRepository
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
class DashboardViewModel @Inject constructor(
    private val repository: SmartHomeRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val autoRefresher = AutoRefresher(viewModelScope) { load(silent = true) }
    private val firebaseRef = try {
        FirebaseDatabase.getInstance().reference
    } catch (_: Exception) {
        null
    }

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                _uiState.update { it.copy(houseName = settings.houseName) }
            }
        }
        refresh()

        try {
            firebaseRef?.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val voltajeObj = findValueByKey(snapshot, "voltaje_v") ?: findValueByKey(snapshot, "voltage")
                    val voltaje = (voltajeObj as? Number)?.toDouble()

                    val nivelObj = findValueByKey(snapshot, "nivel_agua_pct") ?: findValueByKey(snapshot, "nivel_agua")
                    val nivel = (nivelObj as? Number)?.toDouble()

                    if (voltaje != null || nivel != null) {
                        _uiState.update { currentState ->
                            val currentLoad = currentState.summary
                            if (currentLoad is LoadState.Success) {
                                val summary = currentLoad.data
                                val updatedElec = if (voltaje != null) summary.electricity.copy(voltage = voltaje) else summary.electricity
                                val updatedWater = if (nivel != null) summary.water.copy(litersToday = nivel * 5.0) else summary.water
                                currentState.copy(summary = LoadState.Success(summary.copy(electricity = updatedElec, water = updatedWater)))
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
        if (!silent) _uiState.update { it.copy(summary = LoadState.Loading) }
        val result = loadCatching { repository.getDashboard() }
        _uiState.update { it.copy(summary = if (silent) result.keepDataOnError(it.summary) else result) }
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
