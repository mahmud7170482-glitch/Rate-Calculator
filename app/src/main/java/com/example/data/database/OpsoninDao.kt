package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OpsoninDao {
    @Query("SELECT * FROM opsonin_records WHERE year = :year AND monthName = :monthName ORDER BY day ASC")
    suspend fun getRecordsForMonth(year: Int, monthName: String): List<OpsoninRecord>

    @Query("SELECT * FROM opsonin_records WHERE year = :year AND monthName = :monthName AND day = :day LIMIT 1")
    suspend fun getRecord(year: Int, monthName: String, day: Int): OpsoninRecord?

    @Query("SELECT * FROM opsonin_records ORDER BY year DESC, day ASC")
    fun getAllRecords(): Flow<List<OpsoninRecord>>

    @Query("SELECT * FROM opsonin_records")
    suspend fun getAllRecordsForBackup(): List<OpsoninRecord>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: OpsoninRecord)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<OpsoninRecord>)

    @Query("DELETE FROM opsonin_records WHERE year = :year AND monthName = :monthName")
    suspend fun deleteMonthRecords(year: Int, monthName: String)

    @Query("DELETE FROM opsonin_records")
    suspend fun deleteAll()
}
