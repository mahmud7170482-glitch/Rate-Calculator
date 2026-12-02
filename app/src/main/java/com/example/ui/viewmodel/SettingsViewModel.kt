package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.database.AppBackup
import com.example.data.database.AppDatabase
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import androidx.room.withTransaction

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()
    private val adapter = moshi.adapter(AppBackup::class.java).lenient()

    suspend fun createBackupJson(): String = withContext(Dispatchers.IO) {
        val doctors = db.doctorDao().getAllDoctors().first() // Use flow.first()
        val opsoninRecords = db.opsoninDao().getAllRecordsForBackup()
        
        val backup = AppBackup(
            doctors = doctors,
            opsoninRecords = opsoninRecords
        )
        
        adapter.toJson(backup)
    }

    suspend fun restoreFromBackupJson(jsonString: String) = withContext(Dispatchers.IO) {
        val cleanJson = if (jsonString.startsWith("\uFEFF")) jsonString.substring(1) else jsonString
        val backup = adapter.fromJson(cleanJson)
        
        if (backup != null) {
            db.withTransaction {
                // Delete existing records
                db.doctorDao().deleteAll()
                db.opsoninDao().deleteAll()

                // Insert backup records
                db.doctorDao().insertAll(backup.doctors)
                db.opsoninDao().insertAll(backup.opsoninRecords)
            }
        }
    }
}
