package com.example.ui.viewmodel

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale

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
