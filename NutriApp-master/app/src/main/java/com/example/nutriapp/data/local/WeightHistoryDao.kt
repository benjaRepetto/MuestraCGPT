package com.example.nutriapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WeightHistoryDao {
    @Insert
    suspend fun insert(entry: WeightHistoryEntity)

    @Query("SELECT * FROM weight_history WHERE patientId = :id ORDER BY fecha DESC")
    fun getByPatient(id: Int): Flow<List<WeightHistoryEntity>>
}
