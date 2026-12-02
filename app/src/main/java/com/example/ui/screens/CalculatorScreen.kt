package com.example.ui.screens

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Glass
import com.example.ui.theme.glass
import com.example.ui.viewmodel.CalcEngine
import com.example.ui.viewmodel.CalcHistoryItem
import com.example.ui.viewmodel.CalculatorViewModel
import com.example.ui.viewmodel.OpsoninViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Blue glass palette (shared with the rest of the app)
private val AccentBlue = Glass.Blue
private val DigitText = Glass.Ink
private val MemoryText = Glass.Muted
private val ResultText = Glass.Ink
private val HistoryClearBg = Glass.BlueLight

private enum class KeyStyle { Memory, Function, Operator, Digit, Equals }

/* ==========================================================
   CALCULATOR TAB SCREEN
   ========================================================== */
@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    opsoninViewModel: OpsoninViewModel
) {
    val context = LocalContext.current
    var showHistory by remember { mutableStateOf(false) }

    val currentValue = viewModel.currentValue

    fun pickDateAndAdd(amount: Double) {
        val today = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                opsoninViewModel.addAmountToDay(year, month, dayOfMonth, amount) { previous, newTotal ->
                    val monthName = opsoninViewModel.monthNames[month]
                    Toast.makeText(
                        context,
                        "Added ৳${CalcEngine.toDisplay(amount)} to $dayOfMonth $monthName $year\n" +
                            "Day total: ৳${CalcEngine.toDisplay(previous)} → ৳${CalcEngine.toDisplay(newTotal)}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            },
            today.get(Calendar.YEAR),
            today.get(Calendar.MONTH),
            today.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
    ) {
        // Size the round keys to fit both the width and the height of the screen
        val gap = 12.dp
        val sidePadding = 20.dp
        val byWidth = (maxWidth - sidePadding * 2 - gap * 3) / 4
        val byHeight = (maxHeight * 0.62f - gap * 5) / 6
        // Keys are slightly wider than tall (soft ovals), like the design
        val keyW: Dp = byWidth
        val keyH: Dp = if (byWidth * 0.86f < byHeight) byWidth * 0.86f else byHeight

        Column(modifier = Modifier.fillMaxSize()) {

            /* ---------- Toolbar: history toggle + add to Opsonin ---------- */
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = sidePadding - 4.dp, end = sidePadding, top = 14.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable { showHistory = !showHistory }
                        .testTag("calc_history_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    // Clock while the keypad shows, calculator icon while history is open
                    if (showHistory) KeypadIcon(color = Glass.Ink) else HistoryIcon(color = Glass.Ink)
                }

                if (viewModel.memory != null) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "M = ${CalcEngine.toDisplay(viewModel.memory!!)}",
                        color = MemoryText,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }

                Spacer(Modifier.weight(1f))

                val canAdd = currentValue != null && currentValue != 0.0
                Row(
                    modifier = Modifier
                        .glass(RoundedCornerShape(50), elevation = 6.dp)
                        .clickable(enabled = canAdd) { currentValue?.let { pickDateAndAdd(it) } }
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                        .testTag("calc_add_to_opsonin"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = if (canAdd) Glass.BlueDark else MemoryText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Opsonin LC",
                        color = if (canAdd) Glass.BlueDark else MemoryText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            /* ---------- Display (always visible) ---------- */
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                DisplayPanel(viewModel, currentValue)
            }

            /* ---------- Keypad (or History + operator column) ---------- */
            val onKeyPress: (String) -> Unit = { label ->
                when (label) {
                    "mc" -> viewModel.memoryClear()
                    "m+" -> viewModel.memoryAdd()
                    "m−" -> viewModel.memorySubtract()
                    "mr" -> viewModel.memoryRecall()
                    "+/−" -> viewModel.toggleSign()
                    else -> viewModel.onKey(label)
                }
            }

            val keypadModifier = Modifier
                .fillMaxWidth()
                .padding(start = sidePadding, end = sidePadding, top = 6.dp, bottom = 16.dp)

            if (showHistory) {
                // History covers the left three columns; operators stay on the right
                val panelWidth = keyW * 3 + gap * 2
                val panelHeight = keyH * 6 + gap * 5
                Row(
                    modifier = keypadModifier,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HistoryPanel(
                        history = viewModel.history,
                        onPick = {
                            viewModel.insertHistoryResult(it)
                            showHistory = false
                        },
                        onClear = { viewModel.clearHistory() },
                        modifier = Modifier
                            .width(panelWidth)
                            .height(panelHeight)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                        listOf(
                            "⌫" to KeyStyle.Function,
                            "÷" to KeyStyle.Operator,
                            "×" to KeyStyle.Operator,
                            "−" to KeyStyle.Operator,
                            "+" to KeyStyle.Operator,
                            "=" to KeyStyle.Equals
                        ).forEach { (label, style) ->
                            CalcKey(
                                label = label,
                                style = style,
                                width = keyW,
                                height = keyH,
                                onClick = { onKeyPress(label) },
                                // Long-press ⌫ clears everything (same as AC)
                                onLongClick = if (label == "⌫") ({ viewModel.onKey("AC") }) else null
                            )
                        }
                    }
                }
            } else {
                val rows: List<List<Pair<String, KeyStyle>>> = listOf(
                    listOf("mc" to KeyStyle.Memory, "m+" to KeyStyle.Memory, "m−" to KeyStyle.Memory, "mr" to KeyStyle.Memory),
                    listOf("AC" to KeyStyle.Function, "⌫" to KeyStyle.Function, "+/−" to KeyStyle.Function, "÷" to KeyStyle.Operator),
                    listOf("7" to KeyStyle.Digit, "8" to KeyStyle.Digit, "9" to KeyStyle.Digit, "×" to KeyStyle.Operator),
                    listOf("4" to KeyStyle.Digit, "5" to KeyStyle.Digit, "6" to KeyStyle.Digit, "−" to KeyStyle.Operator),
                    listOf("1" to KeyStyle.Digit, "2" to KeyStyle.Digit, "3" to KeyStyle.Digit, "+" to KeyStyle.Operator),
                    listOf("%" to KeyStyle.Digit, "0" to KeyStyle.Digit, "." to KeyStyle.Digit, "=" to KeyStyle.Equals)
                )
                Column(
                    modifier = keypadModifier,
                    verticalArrangement = Arrangement.spacedBy(gap)
                ) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            row.forEach { (label, style) ->
                                CalcKey(
                                label = label,
                                style = style,
                                width = keyW,
                                height = keyH,
                                onClick = { onKeyPress(label) },
                                // Long-press ⌫ clears everything (same as AC)
                                onLongClick = if (label == "⌫") ({ viewModel.onKey("AC") }) else null
                            )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Formats a raw expression for display: thousands separators on every number,
 * and operators optionally coloured (blue on the main display).
 */
private fun formatExpression(expr: String, operatorColor: Color? = null): AnnotatedString {
    fun group(number: String): String {
        val dot = number.indexOf('.')
        val intPart = if (dot >= 0) number.substring(0, dot) else number
        val rest = if (dot >= 0) number.substring(dot) else ""
        val grouped = intPart.reversed().chunked(3).joinToString(",").reversed()
        return grouped + rest
    }
    return buildAnnotatedString {
        val num = StringBuilder()
        fun flush() {
            if (num.isNotEmpty()) {
                append(group(num.toString())); num.clear()
            }
        }
        for (ch in expr) {
            if (ch.isDigit() || ch == '.') {
                num.append(ch)
            } else {
                flush()
                if (operatorColor != null && ch in setOf('+', '−', '×', '÷')) {
                    withStyle(SpanStyle(color = operatorColor)) { append(ch) }
                } else {
                    append(ch)
                }
            }
        }
        flush()
    }
}

@Composable
private fun DisplayPanel(viewModel: CalculatorViewModel, currentValue: Double?) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.End
    ) {
        if (viewModel.justEvaluated) {
            // Calculation small on top, answer big below
            Text(
                text = formatExpression(viewModel.lastExpression),
                fontSize = 26.sp,
                color = MemoryText,
                textAlign = TextAlign.End,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().testTag("calc_previous")
            )
            Spacer(Modifier.height(6.dp))
            val shown = currentValue?.let { CalcEngine.toDisplay(it) } ?: viewModel.expression
            AutoFitText(
                text = AnnotatedString(shown),
                maxFontSize = 64f,
                modifier = Modifier.fillMaxWidth().testTag("calc_expression")
            )
        } else {
            val expression = viewModel.expression
            val formatted = if (expression.isEmpty()) AnnotatedString("0") else formatExpression(expression, operatorColor = AccentBlue)
            AutoFitText(
                text = formatted,
                maxFontSize = 72f,
                modifier = Modifier.fillMaxWidth().testTag("calc_expression")
            )
            Spacer(Modifier.height(6.dp))
            // Live answer underneath, like the stock calculator (no "=" sign)
            Text(
                text = if (currentValue != null && expression.isNotEmpty()) CalcEngine.toDisplay(currentValue) else "",
                fontSize = 26.sp,
                color = MemoryText,
                textAlign = TextAlign.End,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth().testTag("calc_preview")
            )
        }
    }
}

/**
 * Big bold display text that shrinks to fit on one line.
 * Only if it still doesn't fit at the smallest size does it wrap (with proper line spacing).
 */
@Composable
private fun AutoFitText(
    text: AnnotatedString,
    maxFontSize: Float,
    modifier: Modifier = Modifier,
    minFontSize: Float = 24f
) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    // Use exactly the same style for measuring and drawing, so the fit is accurate
    val baseStyle = LocalTextStyle.current.merge(
        TextStyle(
            fontWeight = FontWeight.Bold,
            color = ResultText,
            textAlign = TextAlign.End,
            letterSpacing = 0.sp
        )
    )
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.CenterEnd) {
        // Small safety margin so the last digit never gets pushed to a new line
        val maxWidthPx = with(density) { maxWidth.toPx() } * 0.97f
        val fitted = remember(text, maxWidthPx, maxFontSize) {
            var size = maxFontSize
            while (size > minFontSize) {
                val width = measurer.measure(
                    text = text,
                    style = baseStyle.copy(fontSize = size.sp, lineHeight = (size * 1.15f).sp),
                    maxLines = 1,
                    softWrap = false
                ).size.width
                if (width <= maxWidthPx) break
                size -= 2f
            }
            size
        }
        Text(
            text = text,
            style = baseStyle.copy(fontSize = fitted.sp, lineHeight = (fitted * 1.15f).sp),
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun HistoryPanel(
    history: List<CalcHistoryItem>,
    onPick: (CalcHistoryItem) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = remember { SimpleDateFormat("yyyy.MM.dd", Locale.US) }
    // Newest first, grouped under a date header
    val grouped = history.groupBy { dateFormat.format(Date(it.time)) }

    Column(
        modifier = modifier
            .glass(RoundedCornerShape(24.dp), elevation = 6.dp)
    ) {
        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No history", color = MemoryText, fontSize = 15.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("calc_history_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            ) {
                grouped.forEach { (date, entries) ->
                    item(key = "header_$date") {
                        Text(
                            text = date,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AccentBlue,
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                        )
                    }
                    items(entries, key = { "${it.time}_${it.expression}" }) { item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onPick(item) }
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = formatExpression(item.expression),
                                fontSize = 14.sp,
                                color = MemoryText,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "=" + (item.result.replace('−', '-').toDoubleOrNull()
                                    ?.let { CalcEngine.toDisplay(it) } ?: item.result),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ResultText,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // "Clear history" bar at the bottom of the panel
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(HistoryClearBg)
                .clickable(enabled = history.isNotEmpty(), onClick = onClear)
                .padding(vertical = 14.dp)
                .testTag("calc_clear_history"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Clear history",
                color = if (history.isNotEmpty()) AccentBlue else MemoryText,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CalcKey(
    label: String,
    style: KeyStyle,
    width: Dp,
    height: Dp,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    val haptics = LocalHapticFeedback.current
    val isPrimary = style == KeyStyle.Equals || label == "AC"
    val brush = when {
        isPrimary -> Glass.PrimaryBrush
        style == KeyStyle.Operator -> Glass.SoftBrush
        else -> Glass.FrostBrush
    }
    val fg = when {
        isPrimary -> Color.White
        style == KeyStyle.Function || style == KeyStyle.Operator -> AccentBlue
        else -> DigitText
    }
    val unit = if (width < height) width else height
    val fontScale = when {
        style == KeyStyle.Memory -> 0.36f
        label == "AC" || label == "+/−" -> 0.36f
        else -> 0.44f
    }
    Box(
        modifier = Modifier
            .size(width = width, height = height)
            .glass(RoundedCornerShape(50), elevation = if (isPrimary) 10.dp else 6.dp, brush = brush)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick?.let { action ->
                    {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        action()
                    }
                }
            )
            .testTag("calc_key_$label"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = fg,
            fontSize = (unit.value * fontScale).sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/** Small calculator icon shown while history is open (tap to go back to the keypad). */
@Composable
private fun KeypadIcon(color: Color) {
    Canvas(modifier = Modifier.size(24.dp)) {
        val stroke = size.minDimension * 0.08f
        val w = size.width * 0.62f
        val h = size.height * 0.86f
        val left = (size.width - w) / 2
        val top = (size.height - h) / 2
        drawRoundRect(
            color = color,
            topLeft = Offset(left, top),
            size = androidx.compose.ui.geometry.Size(w, h),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(stroke * 1.5f),
            style = Stroke(width = stroke)
        )
        // Screen
        drawLine(color, Offset(left + w * 0.25f, top + h * 0.24f), Offset(left + w * 0.75f, top + h * 0.24f), stroke, StrokeCap.Round)
        // Buttons (3 x 3 dots)
        val dot = stroke * 0.9f
        for (r in 0..2) for (c in 0..2) {
            drawCircle(
                color = color,
                radius = dot,
                center = Offset(left + w * (0.27f + c * 0.23f), top + h * (0.48f + r * 0.17f))
            )
        }
    }
}

/** Clock-with-arrow "history" icon, drawn so no extra icon library is needed. */
@Composable
private fun HistoryIcon(color: Color) {
    Canvas(modifier = Modifier.size(26.dp)) {
        val stroke = size.minDimension * 0.09f
        val r = size.minDimension / 2 - stroke
        val c = center
        // Open circle (gap on the left where the arrow is)
        drawArc(
            color = color,
            startAngle = 200f,
            sweepAngle = 300f,
            useCenter = false,
            topLeft = Offset(c.x - r, c.y - r),
            size = androidx.compose.ui.geometry.Size(r * 2, r * 2),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        // Arrow head at the start of the arc
        val ax = c.x - r * 0.94f
        val ay = c.y - r * 0.34f
        drawLine(color, Offset(ax, ay), Offset(ax - r * 0.35f, ay - r * 0.05f), stroke, StrokeCap.Round)
        drawLine(color, Offset(ax, ay), Offset(ax + r * 0.05f, ay - r * 0.4f), stroke, StrokeCap.Round)
        // Clock hands
        drawLine(color, c, Offset(c.x, c.y - r * 0.5f), stroke, StrokeCap.Round)
        drawLine(color, c, Offset(c.x + r * 0.4f, c.y), stroke, StrokeCap.Round)
    }
}
