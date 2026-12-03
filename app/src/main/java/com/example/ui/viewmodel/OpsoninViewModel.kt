package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.OpsoninRecord
import com.example.data.repository.OpsoninRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.GregorianCalendar

/** One day's value changing from [before] to [after] (values as typed, "" = empty). */
data class DayChange(
    val year: Int,
    val monthIndex: Int,
    val day: Int,
    val before: String,
    val after: String
)

/** One undo step; can cover several days (e.g. a CSV import). */
data class UndoStep(val label: String, val changes: List<DayChange>)

class OpsoninViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: OpsoninRepository

    val monthNames = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    private val _selectedMonthIndex = MutableStateFlow(Calendar.getInstance().get(Calendar.MONTH))
    val selectedMonthIndex: StateFlow<Int> = _selectedMonthIndex.asStateFlow()

    private val _selectedYear = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    // Key is the day (1..31), Value is the user's typed string (supports responsive typing/backspace)
    val dayEntries = mutableStateMapOf<Int, String>()

    /* ---------- Undo / Redo ---------- */
    private val undoStack = mutableStateListOf<UndoStep>()
    private val redoStack = mutableStateListOf<UndoStep>()
    private val maxSteps = 100
    /** While true, further typing in the same day is merged into the last undo step. */
    private var typingGroupOpen = false

    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    private fun pushStep(step: UndoStep) {
        if (step.changes.all { it.before == it.after }) return
        undoStack.add(step)
        while (undoStack.size > maxSteps) undoStack.removeAt(0)
        redoStack.clear()
    }

    fun undo() {
        typingGroupOpen = false
        val step = undoStack.removeLastOrNull() ?: return
        redoStack.add(step)
        applyChanges(step.changes.map { it.copy(before = it.after, after = it.before) }, "Undone: ${step.label}")
    }

    fun redo() {
        typingGroupOpen = false
        val step = redoStack.removeLastOrNull() ?: return
        undoStack.add(step)
        applyChanges(step.changes, "Redone: ${step.label}")
    }

    /** Writes the "after" values to the database and shows that month so the change is visible. */
    private fun applyChanges(changes: List<DayChange>, status: String) {
        viewModelScope.launch {
            changes.forEach { c ->
                repository.insertRecord(
                    OpsoninRecord(
                        year = c.year,
                        monthName = monthNames[c.monthIndex],
                        day = c.day,
                        taka = c.after.toDoubleOrNull()
                    )
                )
            }
            val first = changes.firstOrNull() ?: return@launch
            if (first.year == _selectedYear.value && first.monthIndex == _selectedMonthIndex.value) {
                changes.forEach { c ->
                    if (c.after.isEmpty()) dayEntries.remove(c.day) else dayEntries[c.day] = c.after
                }
            } else {
                // Jump to the month that changed; it reloads from the database
                _selectedYear.value = first.year
                _selectedMonthIndex.value = first.monthIndex
            }
            _saveStatus.value = status
        }
    }

    /** Text for the confirmation box, e.g. "Day 5 December 2026: ৳1500 → empty". */
    fun undoPreview(): String? = undoStack.lastOrNull()?.let { describe(it, undo = true) }
    fun redoPreview(): String? = redoStack.lastOrNull()?.let { describe(it, undo = false) }

    private fun describe(step: UndoStep, undo: Boolean): String {
        fun show(v: String) = if (v.isEmpty()) "empty" else "৳$v"
        val changes = step.changes
        return if (changes.size == 1) {
            val c = changes[0]
            val from = if (undo) c.after else c.before
            val to = if (undo) c.before else c.after
            "Day ${c.day} ${monthNames[c.monthIndex]} ${c.year}:\n${show(from)}  →  ${show(to)}"
        } else {
            val c = changes[0]
            "${step.label.replaceFirstChar { it.uppercase() }}: ${changes.size} days in " +
                "${monthNames[c.monthIndex]} ${c.year} will be " + if (undo) "restored to their old values." else "set again."
        }
    }

    private fun formatTaka(v: Double): String =
        if (v % 1.0 == 0.0) v.toLong().toString() else v.toString()

    // Save status text tracker matching HTML
    private val _saveStatus = MutableStateFlow("Data loads automatically")
    val saveStatus: StateFlow<String> = _saveStatus.asStateFlow()

    init {
        val opsoninDao = AppDatabase.getDatabase(application).opsoninDao()
        repository = OpsoninRepository(opsoninDao)

        // Observe month or year dropdown changes and load records
        viewModelScope.launch {
            combine(_selectedMonthIndex, _selectedYear) { month, year ->
                Pair(month, year)
            }.collectLatest { (month, year) ->
                loadMonthRecords(month, year)
            }
        }
    }

    fun setMonth(index: Int) {
        typingGroupOpen = false
        _selectedMonthIndex.value = index
    }

    fun setYear(year: Int) {
        typingGroupOpen = false
        _selectedYear.value = year
    }

    fun getDaysInMonth(): Int {
        val calendar = GregorianCalendar(_selectedYear.value, _selectedMonthIndex.value, 1)
        return calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    private suspend fun loadMonthRecords(monthIndex: Int, year: Int) {
        val monthName = monthNames[monthIndex]
        _saveStatus.value = "Loading records..."

        val records = repository.getRecordsForMonth(year, monthName)
        val recordMap = records.associate { it.day to it.taka }
        val totalDays = getDaysInMonth()

        // Update local state map with database values
        dayEntries.clear()
        for (day in 1..31) {
            if (day <= totalDays) {
                val dbValue = recordMap[day]
                val formattedVal = dbValue?.let {
                    if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
                } ?: ""
                if (formattedVal.isNotEmpty()) {
                    dayEntries[day] = formattedVal
                }
            }
        }
        _saveStatus.value = "$monthName loaded"
    }

    // Auto-save a day's input on change
    fun updateDayValue(day: Int, valueStr: String) {
        val year0 = _selectedYear.value
        val month0 = _selectedMonthIndex.value
        val before = dayEntries[day] ?: ""

        // Typing several characters in the same day counts as ONE undo step
        val last = undoStack.lastOrNull()
        val lastChange = last?.changes?.singleOrNull()
        if (typingGroupOpen && lastChange != null &&
            lastChange.year == year0 && lastChange.monthIndex == month0 && lastChange.day == day
        ) {
            undoStack[undoStack.lastIndex] = last.copy(changes = listOf(lastChange.copy(after = valueStr)))
            redoStack.clear()
        } else {
            pushStep(UndoStep("day $day", listOf(DayChange(year0, month0, day, before, valueStr))))
            typingGroupOpen = true
        }

        dayEntries[day] = valueStr
        _saveStatus.value = "Auto-saving..."

        viewModelScope.launch {
            val year = _selectedYear.value
            val monthName = monthNames[_selectedMonthIndex.value]
            val value = valueStr.toDoubleOrNull()

            repository.insertRecord(
                OpsoninRecord(
                    year = year,
                    monthName = monthName,
                    day = day,
                    taka = value
                )
            )
            _saveStatus.value = "Auto-saved!"
        }
    }

    /**
     * Adds [amount] to whatever is already stored for the given date (used by the
     * Calculator tab). [monthIndex] is 0-based (0 = January).
     * [onDone] receives the previous and new totals for that day.
     */
    fun addAmountToDay(
        year: Int,
        monthIndex: Int,
        day: Int,
        amount: Double,
        onDone: (previous: Double, newTotal: Double) -> Unit
    ) {
        viewModelScope.launch {
            val monthName = monthNames[monthIndex]
            val previous = repository.getRecord(year, monthName, day)?.taka ?: 0.0
            val newTotal = Math.round((previous + amount) * 100.0) / 100.0

            typingGroupOpen = false
            pushStep(
                UndoStep(
                    "calculator add to day $day",
                    listOf(
                        DayChange(
                            year, monthIndex, day,
                            before = if (previous == 0.0) "" else formatTaka(previous),
                            after = formatTaka(newTotal)
                        )
                    )
                )
            )

            repository.insertRecord(
                OpsoninRecord(year = year, monthName = monthName, day = day, taka = newTotal)
            )

            // Keep the Opsonin LC tab in sync if it's showing the same month
            if (year == _selectedYear.value && monthIndex == _selectedMonthIndex.value) {
                dayEntries[day] = if (newTotal % 1.0 == 0.0) newTotal.toLong().toString() else newTotal.toString()
                _saveStatus.value = "Added from calculator"
            }
            onDone(previous, newTotal)
        }
    }

    // Explicit manual save option requested by user
    fun manualSave(onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val year = _selectedYear.value
            val monthName = monthNames[_selectedMonthIndex.value]
            val records = mutableListOf<OpsoninRecord>()

            for (day in 1..getDaysInMonth()) {
                val text = dayEntries[day] ?: ""
                val value = text.toDoubleOrNull()
                records.add(OpsoninRecord(year, monthName, day, value))
            }
            repository.insertAll(records)
            _saveStatus.value = "All data saved!"
            onSuccess()
        }
    }

    // Get current records in double formatting for export
    fun getValuesMap(): Map<Int, Double?> {
        val map = mutableMapOf<Int, Double?>()
        for (day in 1..getDaysInMonth()) {
            map[day] = dayEntries[day]?.toDoubleOrNull()
        }
        return map
    }

    fun importCsv(csvContent: String, onSuccess: (Int) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val parsed = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                    OpsoninCsvHelper.parseImportedCsv(csvContent)
                }
                if (parsed.isEmpty()) {
                    onError("No valid records found in imported file.")
                    return@launch
                }

                val year = _selectedYear.value
                val monthName = monthNames[_selectedMonthIndex.value]
                val recordsToInsert = parsed.map { (day, valTaka) ->
                    OpsoninRecord(year, monthName, day, valTaka)
                }

                // Remember the old values so the whole import can be undone in one step
                val monthIdx = _selectedMonthIndex.value
                typingGroupOpen = false
                pushStep(
                    UndoStep(
                        "CSV import",
                        parsed.map { (day, valTaka) ->
                            DayChange(year, monthIdx, day, dayEntries[day] ?: "", formatTaka(valTaka))
                        }
                    )
                )

                // Mass write/update to Room
                repository.insertAll(recordsToInsert)

                // Refresh state in UI immediately
                parsed.forEach { (day, valTaka) ->
                    val formattedVal = if (valTaka % 1.0 == 0.0) valTaka.toLong().toString() else valTaka.toString()
                    dayEntries[day] = formattedVal
                }

                _saveStatus.value = "Imported Successfully!"
                onSuccess(parsed.size)
            } catch (e: Exception) {
                onError("Failed to parse file: ${e.localizedMessage}")
            }
        }
    }
}
