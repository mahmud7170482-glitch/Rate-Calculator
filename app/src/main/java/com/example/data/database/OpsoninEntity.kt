package com.example.data.database

import androidx.room.Entity
import com.squareup.moshi.JsonClass

@Entity(
    tableName = "opsonin_records",
    primaryKeys = ["year", "monthName", "day"]
)
@JsonClass(generateAdapter = true)
data class OpsoninRecord(
    val year: Int,
    val monthName: String, // E.g., "January", "February", etc.
    val day: Int,
    val taka: Double?
)
