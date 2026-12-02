package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.OpsoninViewModel
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Calendar
import java.util.Locale

private val CalcGreen = Color(0xFF10B981)
private val CalcGreenDark = Color(0xFF047857)
private val CalcOperatorBg = Color(0xFFD1FAE5)
private val CalcFunctionBg = Color(0xFFE5E7EB)
private val CalcDigitBg = Color.White

private val operators = setOf('+', '−', '×', '÷')

/* ==========================================================
   CALCULATOR TAB SCREEN
   ========================================================== */
@Composable
fun CalculatorScreen(opsoninViewModel: OpsoninViewModel) {
    val context = LocalContext.current

    var expression by rememberSaveable { mutableStateOf("") }
    var justEvaluated by rememberSaveable { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var messageSuccess by remember { mutableStateOf(true) }

    val currentValue: Double? = CalcEngine.evaluate(expression.trimEnd { it in operators || it == '.' })

    fun onKey(key: String) {
        message = null
        when (key) {
            "C" -> { expression = ""; justEvaluated = false }
            "⌫" -> { expression = if (justEvaluated) "" else expression.dropLast(1); justEvaluated = false }
            "=" -> {
                val v = CalcEngine.evaluate(expression.trimEnd { it in operators || it == '.' })
                if (v != null) {
                    expression = CalcEngine.toPlain(v)
                    justEvaluated = true
                }
            }
            "%" -> {
                if (expression.isNotEmpty() && expression.last().isDigit()) {
                    expression += "%"; justEvaluated = false
                }
            }
            "." -> {
                if (justEvaluated) { expression = "0."; justEvaluated = false; return }
                val lastNumber = expression.takeLastWhile { it.isDigit() || it == '.' }
                if (expression.endsWith("%")) return
                if (!lastNumber.contains('.')) {
                    expression += if (lastNumber.isEmpty()) "0." else "."
                }
            }
            "+", "−", "×", "÷" -> {
                justEvaluated = false
                val op = key[0]
                if (expression.isEmpty()) {
                    if (op == '−') expression = "−"
                } else if (expression.last() in operators) {
                    // Replace the previous operator (but never leave just an operator alone)
                    expression = if (expression.length == 1) {
                        if (op == '−') "−" else ""
                    } else {
                        expression.dropLast(1) + op
                    }
                } else if (expression.last() != '.') {
                    expression += op
                }
            }
            else -> { // digits
                if (justEvaluated) { expression = key; justEvaluated = false; return }
                if (expression.endsWith("%")) return
                // Avoid leading zeros like "007"
                val lastNumber = expression.takeLastWhile { it.isDigit() || it == '.' }
                expression = if (lastNumber == "0") expression.dropLast(1) + key else expression + key
            }
        }
    }

    fun pickDateAndAdd(amount: Double) {
        val today = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                opsoninViewModel.addAmountToDay(year, month, dayOfMonth, amount) { previous, newTotal ->
                    val monthName = opsoninViewModel.monthNames[month]
                    messageSuccess = true
                    message = "Added ৳${CalcEngine.toDisplay(amount)} to $dayOfMonth $monthName $year\n" +
                        "Day total: ৳${CalcEngine.toDisplay(previous)} → ৳${CalcEngine.toDisplay(newTotal)}"
                }
            },
            today.get(Calendar.YEAR),
            today.get(Calendar.MONTH),
            today.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFB))
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(CalcGreenDark, CalcGreen)))
                .padding(vertical = 16.dp, horizontal = 20.dp)
        ) {
            Column {
                Text(
                    text = "CALCULATOR",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif
                )
                Text(
                    text = "Calculate, then add the result to Opsonin LC",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
            }
        }

        // Display
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = expression.ifEmpty { "0" },
                    fontSize = if (expression.length > 14) 24.sp else 32.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF111827),
                    textAlign = TextAlign.End,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calc_expression")
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (currentValue != null && !justEvaluated) "= ${CalcEngine.toDisplay(currentValue)}" else " ",
                    fontSize = 20.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calc_preview")
                )
            }
        }

        // Add to Opsonin LC
        val canAdd = currentValue != null && currentValue != 0.0
        Button(
            onClick = { currentValue?.let { pickDateAndAdd(it) } },
            enabled = canAdd,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CalcGreen),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(50.dp)
                .testTag("calc_add_to_opsonin")
        ) {
            Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (canAdd) "Add ৳${CalcEngine.toDisplay(currentValue!!)} to Opsonin LC" else "Add to Opsonin LC",
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        message?.let { msg ->
            Text(
                text = msg,
                color = if (messageSuccess) CalcGreenDark else Color(0xFFB91C1C),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .testTag("calc_message")
            )
        }

        Spacer(Modifier.weight(1f))

        // Keypad
        val rows = listOf(
            listOf("C", "⌫", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "−"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "=")
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { key ->
                        val isOperator = key in listOf("÷", "×", "−", "+")
                        val isFunction = key in listOf("C", "⌫", "%")
                        val isEquals = key == "="
                        val bg = when {
                            isEquals -> CalcGreen
                            isOperator -> CalcOperatorBg
                            isFunction -> CalcFunctionBg
                            else -> CalcDigitBg
                        }
                        val fg = when {
                            isEquals -> Color.White
                            isOperator -> CalcGreenDark
                            key == "C" -> Color(0xFFDC2626)
                            else -> Color(0xFF111827)
                        }
                        Button(
                            onClick = { onKey(key) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = fg),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp),
                            modifier = Modifier
                                .weight(if (isEquals) 2f else 1f)
                                .height(62.dp)
                                .testTag("calc_key_$key")
                        ) {
                            Text(text = key, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

/* ==========================================================
   EXPRESSION ENGINE
   Supports + − × ÷ with normal precedence, unary minus and %.
   Percent works like a phone calculator:
     200 + 10%  = 220   (10% of 200)
     200 × 10%  = 20
     50%        = 0.5
   ========================================================== */
object CalcEngine {

    fun evaluate(input: String): Double? {
        if (input.isBlank()) return null
        return try {
            Parser(input).parse()
        } catch (e: Exception) {
            null
        }
    }

    /** Plain number for putting back into the expression (no grouping). */
    fun toPlain(v: Double): String {
        if (v % 1.0 == 0.0 && kotlin.math.abs(v) < 1e15) {
            val s = v.toLong().toString()
            return if (s.startsWith("-")) "−" + s.drop(1) else s
        }
        val s = BigDecimal(v).setScale(8, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
        return if (s.startsWith("-")) "−" + s.drop(1) else s
    }

    /** Human-friendly number with thousands separators and up to 2 decimals. */
    fun toDisplay(v: Double): String {
        return if (v % 1.0 == 0.0) {
            String.format(Locale.US, "%,d", v.toLong())
        } else {
            val rounded = BigDecimal(v).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros()
            String.format(Locale.US, "%,." + rounded.scale().coerceAtLeast(0) + "f", rounded.toDouble())
        }
    }

    private class Term(val value: Double, val percentRaw: Double?)

    private class Parser(raw: String) {
        private val s = raw.replace('×', '*').replace('÷', '/').replace('−', '-')
        private var pos = 0

        fun parse(): Double? {
            val v = expr()
            if (pos != s.length) return null
            return if (v.isNaN() || v.isInfinite()) null else v
        }

        private fun expr(): Double {
            var v = term().value
            while (pos < s.length && (s[pos] == '+' || s[pos] == '-')) {
                val op = s[pos++]
                val t = term()
                val rhs = if (t.percentRaw != null) v * t.percentRaw / 100.0 else t.value
                v = if (op == '+') v + rhs else v - rhs
            }
            return v
        }

        private fun term(): Term {
            val (firstRaw, firstPct) = factor()
            var v = if (firstPct) firstRaw / 100.0 else firstRaw
            var count = 1
            while (pos < s.length && (s[pos] == '*' || s[pos] == '/')) {
                val op = s[pos++]
                val (r, rp) = factor()
                val rv = if (rp) r / 100.0 else r
                v = if (op == '*') v * rv else v / rv
                count++
            }
            return Term(v, if (count == 1 && firstPct) firstRaw else null)
        }

        private fun factor(): Pair<Double, Boolean> {
            if (pos < s.length && s[pos] == '-') {
                pos++
                val (v, p) = factor()
                return Pair(-v, p)
            }
            val start = pos
            while (pos < s.length && (s[pos].isDigit() || s[pos] == '.')) pos++
            if (start == pos) throw IllegalArgumentException("Number expected at $pos")
            val number = s.substring(start, pos).toDouble()
            var pct = false
            if (pos < s.length && s[pos] == '%') {
                pos++
                pct = true
            }
            return Pair(number, pct)
        }
    }
}
