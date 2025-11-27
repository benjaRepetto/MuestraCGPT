package com.example.nutriapp.data.repository

import com.example.nutriapp.data.local.PatientDao
import com.example.nutriapp.data.local.PatientEntity
import com.example.nutriapp.data.local.WeightHistoryDao
import com.example.nutriapp.data.local.WeightHistoryEntity
import kotlinx.coroutines.flow.Flow

class PatientRepository(
    private val dao: PatientDao,
    private val weightDao: WeightHistoryDao
) {
    fun observeAll(): Flow<List<PatientEntity>> = dao.getAll()
    suspend fun save(p: PatientEntity) = dao.upsert(p)
    suspend fun delete(p: PatientEntity) = dao.delete(p)

    // Historial
    fun historyFor(patientId: Int): Flow<List<WeightHistoryEntity>> = weightDao.getByPatient(patientId)
    suspend fun addHistory(patientId: Int, peso: Double) {
        weightDao.insert(WeightHistoryEntity(patientId = patientId, peso = peso))
    }
}