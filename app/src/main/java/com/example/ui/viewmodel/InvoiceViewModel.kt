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
        // If the user manually picked a rate, respect it.
        // Otherwise: High Tier when the FINAL invoice amount is ৳500 or more, else Low Tier.
        val highFinal = finalTotalFor(taxableAmount, totalBonus, HIGH_TIER_RATE)
        val rate = state.manualRate
            ?: if (highFinal >= HIGH_TIER_MIN_FINAL) HIGH_TIER_RATE else LOW_TIER_RATE

        val netBase = netBaseFor(taxableAmount, rate)
        val finalInvoiceTotal = netBase + totalBonus.roundToLong()

        return state.copy(
            totalBonus = totalBonus,
            taxableAmount = taxableAmount,
            selectedRate = rate,
            netBase = netBase,
            finalInvoiceTotal = finalInvoiceTotal
        )
    }

    // Net Base = round(taxableAmount / (1 + rate / 100))
    private fun netBaseFor(taxableAmount: Double, rate: Double): Long {
        val denominator = 1.0 + (rate / 100.0)
        return if (denominator > 0) (taxableAmount / denominator).roundToLong() else 0L
    }

    // Final Invoice Total = netBase + totalBonus
    private fun finalTotalFor(taxableAmount: Double, totalBonus: Double, rate: Double): Long {
        return netBaseFor(taxableAmount, rate) + totalBonus.roundToLong()
    }

    companion object {
        const val LOW_TIER_RATE = 1.74
        const val HIGH_TIER_RATE = 2.6212
        /** Final invoice amount (৳) at which the High Tier applies automatically. */
        const val HIGH_TIER_MIN_FINAL = 500L
    }
}
