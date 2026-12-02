package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel

data class CalcHistoryItem(
    val expression: String,
    val result: String,
    val time: Long
)

/**
 * Holds calculator state so it survives switching tabs.
 * History and memory are saved in SharedPreferences, so they survive app restarts too.
 */
class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("calculator_prefs", Context.MODE_PRIVATE)

    private val operators = setOf('+', '−', '×', '÷')
    private val maxHistory = 200

    var expression by mutableStateOf("")
        private set
    var justEvaluated by mutableStateOf(false)
        private set
    /** The expression that produced the result currently shown (after pressing =). */
    var lastExpression by mutableStateOf("")
        private set
    var memory by mutableStateOf(prefs.getString(KEY_MEMORY, null)?.toDoubleOrNull())
        private set

    /** Newest first. */
    val history = mutableStateListOf<CalcHistoryItem>()

    init {
        loadHistory()
    }

    private fun trimmed(): String = expression.trimEnd { it in operators || it == '.' }

    val currentValue: Double?
        get() = CalcEngine.evaluate(trimmed())

    /** True when the expression is more than a single number, so a live preview is useful. */
    val hasOperation: Boolean
        get() {
            val t = trimmed()
            return t.drop(1).any { it in operators } || t.contains('%')
        }

    fun onKey(key: String) {
        when (key) {
            "AC" -> {
                expression = ""; justEvaluated = false; lastExpression = ""
            }
            "⌫" -> {
                expression = if (justEvaluated) "" else expression.dropLast(1)
                justEvaluated = false; lastExpression = ""
            }
            "=" -> equals()
            "%" -> {
                if (expression.isNotEmpty() && expression.last().isDigit()) {
                    expression += "%"; justEvaluated = false
                }
            }
            "." -> {
                if (justEvaluated) {
                    expression = "0."; justEvaluated = false; return
                }
                if (expression.endsWith("%")) return
                val lastNumber = expression.takeLastWhile { it.isDigit() || it == '.' }
                if (!lastNumber.contains('.')) {
                    expression += if (lastNumber.isEmpty()) "0." else "."
                }
            }
            "+", "−", "×", "÷" -> {
                justEvaluated = false
                val op = key[0]
                var base = expression.trimEnd { it in operators }
                if (base.endsWith(".")) base = base.dropLast(1)
                expression = if (base.isEmpty()) {
                    if (op == '−') "−" else ""
                } else {
                    base + op
                }
            }
            else -> { // digits
                if (justEvaluated) {
                    expression = key; justEvaluated = false; lastExpression = ""; return
                }
                if (expression.endsWith("%")) return
                val lastNumber = expression.takeLastWhile { it.isDigit() || it == '.' }
                expression = if (lastNumber == "0") expression.dropLast(1) + key else expression + key
            }
        }
    }

    /** +/− : flips the sign of the number being typed. */
    fun toggleSign() {
        justEvaluated = false
        val s = expression
        if (s.isEmpty()) {
            expression = "−"; return
        }
        val last = s.last()
        if (last in operators) {
            val isUnaryMinus = last == '−' && (s.length == 1 || s[s.length - 2] in operators)
            expression = if (isUnaryMinus) s.dropLast(1) else s + "−"
            return
        }
        var i = s.length
        while (i > 0 && (s[i - 1].isDigit() || s[i - 1] == '.' || s[i - 1] == '%')) i--
        val hasUnaryMinus = i > 0 && s[i - 1] == '−' && (i - 1 == 0 || s[i - 2] in operators)
        expression = if (hasUnaryMinus) {
            s.removeRange(i - 1, i)
        } else {
            s.substring(0, i) + "−" + s.substring(i)
        }
    }

    private fun equals() {
        val expr = trimmed()
        val v = CalcEngine.evaluate(expr) ?: return
        val result = CalcEngine.toPlain(v)
        if (expr != result && hasOperation) {
            history.add(0, CalcHistoryItem(expr, result, System.currentTimeMillis()))
            while (history.size > maxHistory) history.removeAt(history.lastIndex)
            saveHistory()
        }
        lastExpression = if (hasOperation) expr else ""
        expression = result
        justEvaluated = true
    }

    /* ---------- Memory (mc, m+, m−, mr) ---------- */

    fun memoryClear() {
        memory = null
        prefs.edit().remove(KEY_MEMORY).apply()
    }

    fun memoryAdd() = changeMemory(+1)
    fun memorySubtract() = changeMemory(-1)

    private fun changeMemory(sign: Int) {
        val v = currentValue ?: return
        val newValue = (memory ?: 0.0) + sign * v
        memory = newValue
        prefs.edit().putString(KEY_MEMORY, newValue.toString()).apply()
        // Like a phone calculator: finish the current calculation
        if (hasOperation) {
            equals()
        } else {
            justEvaluated = true
        }
    }

    fun memoryRecall() {
        val m = memory ?: return
        insertNumber(CalcEngine.toPlain(m))
    }

    /** Puts a number in place of the number being typed (or after an operator). */
    private fun insertNumber(number: String) {
        if (justEvaluated || expression.isEmpty()) {
            expression = number; justEvaluated = false; lastExpression = ""
            return
        }
        val s = expression
        if (s.last() in operators) {
            expression = s + number
            return
        }
        var i = s.length
        while (i > 0 && (s[i - 1].isDigit() || s[i - 1] == '.' || s[i - 1] == '%')) i--
        // Drop a unary minus that belonged to the replaced number
        if (i > 0 && s[i - 1] == '−' && (i - 1 == 0 || s[i - 2] in operators)) i--
        expression = s.substring(0, i) + number
    }

    /* ---------- History ---------- */

    /**
     * Puts a history result into the current calculation, like the stock calculator:
     * "200+" then tapping 425.75 gives "200+425.75".
     */
    fun insertHistoryResult(item: CalcHistoryItem) {
        insertNumber(item.result)
    }

    fun clearHistory() {
        history.clear()
        saveHistory()
    }

    private fun loadHistory() {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return
        raw.split('\n').forEach { line ->
            val parts = line.split('\t')
            if (parts.size == 3) {
                val time = parts[2].toLongOrNull() ?: 0L
                history.add(CalcHistoryItem(parts[0], parts[1], time))
            }
        }
    }

    private fun saveHistory() {
        val raw = history.joinToString("\n") { "${it.expression}\t${it.result}\t${it.time}" }
        prefs.edit().putString(KEY_HISTORY, raw).apply()
    }

    companion object {
        private const val KEY_HISTORY = "history"
        private const val KEY_MEMORY = "memory"
    }
}
