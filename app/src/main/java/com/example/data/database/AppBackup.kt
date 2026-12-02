package com.example.data.database

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class AppBackup(
    val doctors: List<Doctor> = emptyList(),
    val opsoninRecords: List<OpsoninRecord> = emptyList()
)
