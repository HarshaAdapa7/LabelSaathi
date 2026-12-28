package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.entity.AppointmentEntity
import com.example.data.entity.CheckupEntity
import com.example.data.entity.MedicationEntity
import com.example.data.entity.NotificationEntity
import com.example.data.entity.ReminderEntity
import com.example.data.entity.ReminderHistoryEntity

@Database(
    entities = [
        HospitalEntity::class,
        MedicationEntity::class,
        AppointmentEntity::class,
        CheckupEntity::class,
        ReminderEntity::class,
        ReminderHistoryEntity::class,
        NotificationEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun hospitalDao(): HospitalDao
    abstract fun medicationDao(): MedicationDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun checkupDao(): CheckupDao
    abstract fun reminderDao(): ReminderDao
    abstract fun reminderHistoryDao(): ReminderHistoryDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "healthassist_database.db"
                ).fallbackToDestructiveMigrationOnDowngrade(dropAllTables = false).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

