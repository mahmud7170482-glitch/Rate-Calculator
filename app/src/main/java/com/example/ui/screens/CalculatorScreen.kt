package com.example.ui.screens

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.CalcEngine
import com.example.ui.viewmodel.CalcHistoryItem
import com.example.ui.viewmodel.CalculatorViewModel
import com.example.ui.viewmodel.OpsoninViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Colours matched to the phone's stock calculator
private val CalcScreenBg = Color(0xFFF8F8F8)
private val KeyBg = Color(0xFFF0F0F0)
private val OperatorKeyBg = Color(0xFFE4E9EE)
private val EqualsKeyBg = Color(0xFF2C5F8D)
private val AccentBlue = Color(0xFF2C5F8D)
private val DigitText = Color(0xFF3A3A3A)
private val MemoryText = Color(0xFF8C8C8C)
private val ResultText = Color(0xFF1F1F1F)
private val OpsoninGreen = Color(0xFF10B981)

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
            .background(CalcScreenBg)
    ) {
        // Size the round keys to fit both the width and the height of the screen
        val gap = 12.dp
        val sidePadding = 20.dp
        val byWidth = (maxWidth - sidePadding * 2 - gap * 3) / 4
        val byHeight = (maxHeight * 0.64f - gap * 5) / 6
        val keySize: Dp = if (byWidth < byHeight) byWidth else byHeight

        Column(modifier = Modifier.fillMaxSize()) {

            /* ---------- Display or History ---------- */
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (showHistory) {
                    HistoryPanel(
                        history = viewModel.history,
                        onPick = {
                            viewModel.useHistoryItem(it)
                            showHistory = false
                        },
                        onClear = { viewModel.clearHistory() }
                    )
                } else {
                    DisplayPanel(viewModel, currentValue)
                }
            }

            /* ---------- Toolbar: history + add to Opsonin ---------- */
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = sidePadding, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (showHistory) OperatorKeyBg else Color.Transparent)
                        .clickable { showHistory = !showHistory }
                        .testTag("calc_history_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    HistoryIcon(color = if (showHistory) AccentBlue else MemoryText)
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
                        .clip(RoundedCornerShape(50))
                        .background(if (canAdd) OpsoninGreen else KeyBg)
                        .clickable(enabled = canAdd) { currentValue?.let { pickDateAndAdd(it) } }
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                        .testTag("calc_add_to_opsonin"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = if (canAdd) Color.White else MemoryText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Opsonin LC",
                        color = if (canAdd) Color.White else MemoryText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            /* ---------- Keypad ---------- */
            val rows: List<List<Pair<String, KeyStyle>>> = listOf(
                listOf("mc" to KeyStyle.Memory, "m+" to KeyStyle.Memory, "m−" to KeyStyle.Memory, "mr" to KeyStyle.Memory),
                listOf("AC" to KeyStyle.Function, "⌫" to KeyStyle.Function, "+/−" to KeyStyle.Function, "÷" to KeyStyle.Operator),
                listOf("7" to KeyStyle.Digit, "8" to KeyStyle.Digit, "9" to KeyStyle.Digit, "×" to KeyStyle.Operator),
                listOf("4" to KeyStyle.Digit, "5" to KeyStyle.Digit, "6" to KeyStyle.Digit, "−" to KeyStyle.Operator),
                listOf("1" to KeyStyle.Digit, "2" to KeyStyle.Digit, "3" to KeyStyle.Digit, "+" to KeyStyle.Operator),
                listOf("%" to KeyStyle.Digit, "0" to KeyStyle.Digit, "." to KeyStyle.Digit, "=" to KeyStyle.Equals)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = sidePadding, end = sidePadding, top = 6.dp, bottom = 16.dp),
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
                                size = keySize,
                                onClick = {
                                    when (label) {
                                        "mc" -> viewModel.memoryClear()
                                        "m+" -> viewModel.memoryAdd()
                                        "m−" -> viewModel.memorySubtract()
                                        "mr" -> viewModel.memoryRecall()
                                        "+/−" -> viewModel.toggleSign()
                                        else -> viewModel.onKey(label)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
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
        val expression = viewModel.expression
        if (viewModel.justEvaluated) {
            // Show the calculation small, the answer big
            Text(
                text = viewModel.lastExpression,
                fontSize = 26.sp,
                color = MemoryText,
                textAlign = TextAlign.End,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().testTag("calc_previous")
            )
            Spacer(Modifier.height(6.dp))
            val shown = currentValue?.let { "= " + CalcEngine.toDisplay(it) } ?: expression
            Text(
                text = shown,
                fontSize = if (shown.length > 12) 40.sp else 56.sp,
                color = ResultText,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().testTag("calc_expression")
            )
        } else {
            Text(
                text = expression,
                fontSize = when {
                    expression.length > 18 -> 32.sp
                    expression.length > 11 -> 42.sp
                    else -> 56.sp
                },
                color = ResultText,
                textAlign = TextAlign.End,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().testTag("calc_expression")
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (currentValue != null && viewModel.hasOperation) "= " + CalcEngine.toDisplay(currentValue) else "",
                fontSize = 26.sp,
                color = MemoryText,
                textAlign = TextAlign.End,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth().testTag("calc_preview")
            )
        }
    }
}

@Composable
private fun HistoryPanel(
    history: List<CalcHistoryItem>,
    onPick: (CalcHistoryItem) -> Unit,
    onClear: () -> Unit
) {
    val timeFormat = remember { SimpleDateFormat("d MMM yyyy, h:mm a", Locale.US) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 12.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "History",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = ResultText,
                modifier = Modifier.weight(1f)
            )
            if (history.isNotEmpty()) {
                TextButton(onClick = onClear, modifier = Modifier.testTag("calc_clear_history")) {
                    Text("Clear", color = AccentBlue, fontSize = 15.sp)
                }
            }
        }

        if (history.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No calculations yet", color = MemoryText, fontSize = 15.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("calc_history_list")
            ) {
                items(history) { item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPick(item) }
                            .padding(horizontal = 24.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = timeFormat.format(Date(item.time)),
                            fontSize = 11.sp,
                            color = MemoryText.copy(alpha = 0.8f),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = item.expression,
                            fontSize = 17.sp,
                            color = MemoryText,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "= " + (item.result.replace('−', '-').toDoubleOrNull()
                                ?.let { CalcEngine.toDisplay(it) } ?: item.result),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Medium,
                            color = ResultText,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    HorizontalDivider(
                        color = KeyBg,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CalcKey(label: String, style: KeyStyle, size: Dp, onClick: () -> Unit) {
    val bg = when (style) {
        KeyStyle.Operator -> OperatorKeyBg
        KeyStyle.Equals -> EqualsKeyBg
        else -> KeyBg
    }
    val fg = when (style) {
        KeyStyle.Memory -> MemoryText
        KeyStyle.Function, KeyStyle.Operator -> AccentBlue
        KeyStyle.Digit -> DigitText
        KeyStyle.Equals -> Color.White
    }
    val fontScale = when {
        style == KeyStyle.Memory -> 0.34f
        label == "AC" || label == "+/−" -> 0.32f
        else -> 0.40f
    }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick)
            .testTag("calc_key_$label"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = fg,
            fontSize = (size.value * fontScale).sp,
            fontWeight = if (style == KeyStyle.Digit) FontWeight.Medium else FontWeight.Normal
        )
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
