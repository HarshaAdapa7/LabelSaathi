package com.example.data.repository

import com.example.data.entity.MedicationEntity
import com.example.data.local.MedicationDao
import kotlinx.coroutines.flow.Flow

class MedicationRepository(private val medicationDao: MedicationDao) {

    val activeMedications: Flow<List<MedicationEntity>> = medicationDao.getActiveMedications()
    val allMedications: Flow<List<MedicationEntity>> = medicationDao.getAllMedications()

    suspend fun getMedicationById(id: Long): MedicationEntity? = medicationDao.getMedicationById(id)

    suspend fun insertMedication(medication: MedicationEntity): Long = medicationDao.insertMedication(medication)

    suspend fun updateMedication(medication: MedicationEntity) = medicationDao.updateMedication(medication)

    suspend fun deleteMedication(medication: MedicationEntity) = medicationDao.deleteMedication(medication)

    suspend fun deleteMedicationById(id: Long) = medicationDao.deleteMedicationById(id)
}
