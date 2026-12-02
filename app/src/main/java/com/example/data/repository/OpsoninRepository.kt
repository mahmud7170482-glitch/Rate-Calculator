package com.example.data.repository

import com.example.data.database.OpsoninDao
import com.example.data.database.OpsoninRecord
import kotlinx.coroutines.flow.Flow

class OpsoninRepository(private val opsoninDao: OpsoninDao) {

    suspend fun getRecordsForMonth(year: Int, monthName: String): List<OpsoninRecord> {
        return opsoninDao.getRecordsForMonth(year, monthName)
    }

    fun getAllRecords(): Flow<List<OpsoninRecord>> {
        return opsoninDao.getAllRecords()
    }

    suspend fun insertRecord(record: OpsoninRecord) {
        opsoninDao.insertRecord(record)
    }

    suspend fun insertAll(records: List<OpsoninRecord>) {
        opsoninDao.insertAll(records)
    }

    suspend fun deleteMonthRecords(year: Int, monthName: String) {
        opsoninDao.deleteMonthRecords(year, monthName)
    }
}
