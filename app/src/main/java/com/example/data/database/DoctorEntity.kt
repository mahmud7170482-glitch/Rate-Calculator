package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@Entity(tableName = "doctors")
@JsonClass(generateAdapter = true)
data class Doctor(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val setupType: String, // "Medicare", "Pranto", "PrantoUnit1"
    val floor: String,
    val name: String,
    val specialty: String,
    val regularProducts: String = "",
    val hasServiceAgreement: Boolean = false,
    val serviceValue: String = "",
    val serviceProducts: String = ""
)
