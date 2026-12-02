package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.roundToLong

data class BonusProduct(
    val id: String,
    val amountText: String = ""
) {
    val amount: Double
        get() = amountText.toDoubleOrNull() ?: 0.0
}

data class InvoiceUiState(
    val softwareTotalText: String = "",
    val bonuses: List<BonusProduct> = emptyList(),
    val manualRate: Double? = null, // Stores if the user has manually chosen a rate override
    
    // Computed states (calculated dynamically from current inputs)
    val totalBonus: Double = 0.0,
    val taxableAmount: Double = 0.0,
    val selectedRate: Double = 1.74,
    val netBase: Long = 0,
    val finalInvoiceTotal: Long = 0
)

class InvoiceViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(InvoiceUiState())
    val uiState: StateFlow<InvoiceUiState> = _uiState.asStateFlow()

    // Counter to generate unique IDs for bonus row additions
    private var bonusIdCounter = 0

    fun onSoftwareTotalChange(text: String) {
        // Sanitize path or format inputs if needed
        val filtered = text.filter { it.isDigit() || it == '.' }
        _uiState.update { state ->
            val updatedState = state.copy(
                softwareTotalText = filtered,
                // If user changes input, we may recalculate and auto-assign rate
                // Reset manual rate override to match HTML behaviour (types trigger auto-rate evaluation)
                manualRate = null 
            )
            recalculate(updatedState)
        }
    }

    fun addBonusRow() {
        val newId = "bonus_${bonusIdCounter++}"
        _uiState.update { state ->
            val updatedState = state.copy(
                bonuses = state.bonuses + BonusProduct(id = newId),
                manualRate = null // Reset manual selection on text fields change
            )
            recalculate(updatedState)
        }
    }

    fun updateBonusRow(id: String, text: String) {
        val filtered = text.filter { it.isDigit() || it == '.' }
        _uiState.update { state ->
            val updatedList = state.bonuses.map {
                if (it.id == id) it.copy(amountText = filtered) else it
            }
            val updatedState = state.copy(
                bonuses = updatedList,
                manualRate = null // Reset manual selection to run auto-rate logic
            )
            recalculate(updatedState)
        }
    }

    fun removeBonusRow(id: String) {
        _uiState.update { state ->
            val updatedList = state.bonuses.filter { it.id != id }
            val updatedState = state.copy(
                bonuses = updatedList,
                manualRate = null
            )
            recalculate(updatedState)
        }
    }

    fun selectRate(rate: Double) {
        _uiState.update { state ->
            val updatedState = state.copy(
                manualRate = rate
            )
            recalculate(updatedState)
        }
    }

    fun clearAll() {
        _uiState.update {
            InvoiceUiState()
        }
    }

    private fun recalculate(state: InvoiceUiState): InvoiceUiState {
        val totalSoftware = state.softwareTotalText.toDoubleOrNull() ?: 0.0
        val totalBonus = state.bonuses.sumOf { it.amount }
        val taxableAmount = totalSoftware - totalBonus

        // Determine rate
        // If user manually overrode rate, respect it.
        // Otherwise, auto-set: if taxableAmount >= 6000, rate is 2.6212%, else 1.74%
        val rate = state.manualRate ?: if (taxableAmount >= 6000.0) {
            2.6212
        } else {
            1.74
        }

        // Net Base = Math.round(taxableAmount / (1 + rate / 100))
        val denominator = 1.0 + (rate / 100.0)
        val netBase = if (denominator > 0) {
            (taxableAmount / denominator).roundToLong()
        } else {
            0L
        }

        // Final Invoice Total = netBase + totalBonus (parsed as rounded long)
        val finalInvoiceTotal = netBase + totalBonus.roundToLong()

        return state.copy(
            totalBonus = totalBonus,
            taxableAmount = taxableAmount,
            selectedRate = rate,
            netBase = netBase,
            finalInvoiceTotal = finalInvoiceTotal
        )
    }
}
