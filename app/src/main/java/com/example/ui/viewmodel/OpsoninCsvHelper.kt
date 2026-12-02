package com.example.ui.viewmodel

object OpsoninCsvHelper {

    fun exportToCsv(monthName: String, daysInMonth: Int, values: Map<Int, Double?>): String {
        val sb = StringBuilder()
        sb.append("OPSONIN LC,\n")
        sb.append("Date,Taka\n")
        var sum = 0.0
        for (day in 1..daysInMonth) {
            val taka = values[day]
            val takaStr = if (taka != null) {
                sum += taka
                if (taka % 1.0 == 0.0) taka.toLong().toString() else taka.toString()
            } else {
                ""
            }
            sb.append("$day,$takaStr\n")
        }
        val sumStr = if (sum % 1.0 == 0.0) sum.toLong().toString() else sum.toString()
        sb.append("T,$sumStr\n")
        return sb.toString()
    }

    /**
     * Parses the imported CSV text and returns a map of Day -> Taka (Double)
     */
    fun parseImportedCsv(csvText: String): Map<Int, Double> {
        val cleanCsv = if (csvText.startsWith("\uFEFF")) csvText.substring(1) else csvText
        val result = mutableMapOf<Int, Double>()
        val lines = cleanCsv.lines()
        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue
            val parts = trimmed.split(",")
            if (parts.size >= 2) {
                val dayStr = parts[0].trim()
                val valueStr = parts[1].trim()

                val day = dayStr.toIntOrNull()
                if (day != null && day in 1..31) {
                    val taka = valueStr.toDoubleOrNull()
                    if (taka != null) {
                        result[day] = taka
                    }
                }
            }
        }
        return result
    }
}
