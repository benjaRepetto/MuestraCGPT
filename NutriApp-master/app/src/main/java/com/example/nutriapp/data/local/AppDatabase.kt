package com.example.nutriapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [PatientEntity::class, WeightHistoryEntity::class],
    version = 4,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun patientDao(): PatientDao
    abstract fun weightHistoryDao(): WeightHistoryDao
}

