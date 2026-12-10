package com.ecore.demo2.feature.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecore.demo2.core.model.Alert
import com.ecore.demo2.core.model.AlertSeverity
import com.ecore.demo2.core.model.AlertType
import com.ecore.demo2.core.repository.SmartHomeRepository
import com.ecore.demo2.core.ui.LoadState
import com.ecore.demo2.core.ui.loadCatching
import com.ecore.demo2.core.util.toUserMessage
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

@HiltViewModel
class AlertsViewModel @Inject constructor(
    private val repository: SmartHomeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AlertsUiState())
    val uiState: StateFlow<AlertsUiState> = _uiState.asStateFlow()

    private var baseAlerts: List<Alert> = emptyList()
    private var currentWaterPercent: Double? = null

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
                    val nivelObj = findValueByKey(snapshot, "nivel_agua_pct") ?: findValueByKey(snapshot, "nivel_agua")
                    val n = (nivelObj as? Number)?.toDouble()
                    if (n != null) {
                        val percentage = if (n <= 1.0 && n >= 0.0) n * 100.0 else n
                        currentWaterPercent = percentage.coerceIn(0.0, 100.0)
                        rebuildAlerts()
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            })
        } catch (_: Exception) {}
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(alerts = LoadState.Loading, actionError = null) }
            val result = loadCatching(isEmpty = { it.isEmpty() }) { repository.getAlerts() }
            if (result is LoadState.Success) {
                baseAlerts = result.data
                rebuildAlerts()
            } else {
                _uiState.update { it.copy(alerts = result) }
            }
        }
    }

    fun markAsRead(id: String) {
        viewModelScope.launch {
            try {
                repository.markAlertRead(id)
                _uiState.update { state ->
                    val current = state.alerts
                    if (current !is LoadState.Success) return@update state
                    val updated = current.data.map { if (it.id == id) it.copy(read = true) else it }
                    state.copy(alerts = current.copy(data = updated), actionError = null)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(actionError = e.toUserMessage()) }
            }
        }
    }

    private fun rebuildAlerts() {
        val list = baseAlerts.toMutableList()
        val pct = currentWaterPercent
        val lowWaterAlertId = "water_low_dynamic_alert"

        list.removeAll { it.id == lowWaterAlertId }

        if (pct != null && pct < 30.0) {
            list.add(
                0,
                Alert(
                    id = lowWaterAlertId,
                    type = AlertType.WATER_LEAK,
                    severity = AlertSeverity.CRITICAL,
                    title = "¡Alerta: Nivel de agua bajo (${pct.toInt()}%)!",
                    message = "El nivel del tanque de agua ha descendido por debajo del 30%.",
                    timestamp = Instant.now(),
                    read = false,
                )
            )
        }
        _uiState.update { it.copy(alerts = LoadState.Success(list)) }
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
