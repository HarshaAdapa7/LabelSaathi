package com.example.data.repository

import com.example.data.entity.AppointmentEntity
import com.example.data.local.AppointmentDao
import kotlinx.coroutines.flow.Flow

class AppointmentRepository(private val appointmentDao: AppointmentDao) {

    val upcomingAppointments: Flow<List<AppointmentEntity>> = appointmentDao.getUpcomingAppointments()
    val allAppointments: Flow<List<AppointmentEntity>> = appointmentDao.getAllAppointments()

    suspend fun getAppointmentById(id: Long): AppointmentEntity? = appointmentDao.getAppointmentById(id)

    suspend fun insertAppointment(appointment: AppointmentEntity): Long = appointmentDao.insertAppointment(appointment)

    suspend fun updateAppointment(appointment: AppointmentEntity) = appointmentDao.updateAppointment(appointment)

    suspend fun deleteAppointment(appointment: AppointmentEntity) = appointmentDao.deleteAppointment(appointment)

    suspend fun deleteAppointmentById(id: Long) = appointmentDao.deleteAppointmentById(id)
}
