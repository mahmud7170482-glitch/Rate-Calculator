package com.example.ui.viewmodel

import com.example.data.database.Doctor

object DoctorCsvHelper {

    fun exportDoctorsToCsv(doctors: List<Doctor>): String {
        val writer = StringBuilder()
        // Header matching core properties of Doctor
        writer.append("Setup Type,Floor,Doctor Name,Specialty,Regular Products,Has Service Agreement,Service Value,Service Products\n")
        for (doc in doctors) {
            val row = listOf(
                doc.setupType,
                doc.floor,
                doc.name,
                doc.specialty,
                doc.regularProducts,
                doc.hasServiceAgreement.toString(),
                doc.serviceValue,
                doc.serviceProducts
            ).joinToString(",") { escapeCsv(it) }
            writer.append(row).append("\n")
        }
        return writer.toString()
    }

    fun parseDoctorsFromCsv(csvText: String): List<Doctor> {
        val cleanCsv = if (csvText.startsWith("\uFEFF")) csvText.substring(1) else csvText
        val doctors = mutableListOf<Doctor>()
        val lines = cleanCsv.lines()
        if (lines.isEmpty()) return emptyList()

        // Detect if first line is a CSV header row
        val hasHeader = lines.first().contains("Setup Type", ignoreCase = true) || 
                         lines.first().contains("Doctor Name", ignoreCase = true) ||
                         lines.first().contains("Specialty", ignoreCase = true)
        val startIndex = if (hasHeader) 1 else 0

        for (i in startIndex until lines.size) {
            val line = lines[i].trim()
            if (line.isEmpty()) continue

            val tokens = parseCsvLine(line)
            if (tokens.size >= 3) {
                val setupType = tokens.getOrNull(0) ?: "Medicare"
                val floor = tokens.getOrNull(1) ?: "N/A"
                val name = tokens.getOrNull(2) ?: ""
                if (name.isBlank()) continue // Require a non-blank Doctor Name
                val specialty = tokens.getOrNull(3) ?: "General"
                val regularProducts = tokens.getOrNull(4) ?: ""
                val hasServiceAgreement = tokens.getOrNull(5)?.lowercase() == "true"
                val serviceValue = tokens.getOrNull(6) ?: ""
                val serviceProducts = tokens.getOrNull(7) ?: ""

                doctors.add(
                    Doctor(
                        setupType = setupType,
                        floor = floor,
                        name = name,
                        specialty = specialty,
                        regularProducts = regularProducts,
                        hasServiceAgreement = hasServiceAgreement,
                        serviceValue = if (hasServiceAgreement) serviceValue else "",
                        serviceProducts = if (hasServiceAgreement) serviceProducts else ""
                    )
                )
            }
        }
        return doctors
    }

    private fun escapeCsv(value: String): String {
        val cleanValue = value.replace("\r", "").replace("\n", " ")
        val needQuote = cleanValue.contains(",") || cleanValue.contains("\"")
        if (!needQuote) return cleanValue
        val escaped = cleanValue.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        var currentToken = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            if (c == '"') {
                if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                    currentToken.append('"')
                    i++ // Skip next dual quote
                } else {
                    inQuotes = !inQuotes
                }
            } else if (c == ',' && !inQuotes) {
                result.add(currentToken.toString().trim())
                currentToken = StringBuilder()
            } else {
                currentToken.append(c)
            }
            i++
        }
        result.add(currentToken.toString().trim())
        return result
    }
}
