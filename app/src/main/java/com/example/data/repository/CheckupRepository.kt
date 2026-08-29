package com.example.data.repository

import com.example.data.entity.CheckupEntity
import com.example.data.local.CheckupDao
import kotlinx.coroutines.flow.Flow

class CheckupRepository(private val checkupDao: CheckupDao) {

    val upcomingCheckups: Flow<List<CheckupEntity>> = checkupDao.getUpcomingCheckups()
    val allCheckups: Flow<List<CheckupEntity>> = checkupDao.getAllCheckups()

    suspend fun getCheckupById(id: Long): CheckupEntity? = checkupDao.getCheckupById(id)

    suspend fun insertCheckup(checkup: CheckupEntity): Long = checkupDao.insertCheckup(checkup)

    suspend fun updateCheckup(checkup: CheckupEntity) = checkupDao.updateCheckup(checkup)

    suspend fun deleteCheckup(checkup: CheckupEntity) = checkupDao.deleteCheckup(checkup)

    suspend fun deleteCheckupById(id: Long) = checkupDao.deleteCheckupById(id)
}
