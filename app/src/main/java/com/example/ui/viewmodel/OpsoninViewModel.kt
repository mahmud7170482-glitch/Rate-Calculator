package com.example.ui.viewmodel

import android.app.Application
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
        _selectedMonthIndex.value = index
    }

    fun setYear(year: Int) {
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
