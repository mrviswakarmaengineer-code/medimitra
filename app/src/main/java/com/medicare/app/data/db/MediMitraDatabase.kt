package com.medicare.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PatientEntity::class,
        MedicineScheduleEntity::class,
        DoseLogEntity::class,
        DoseHistoryEntity::class,
        CapturedPrescriptionEntity::class,
        AppPreferencesEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MediMitraDatabase : RoomDatabase() {

    abstract fun dao(): MediMitraDao

    companion object {
        @Volatile
        private var INSTANCE: MediMitraDatabase? = null

        fun getInstance(context: Context): MediMitraDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MediMitraDatabase::class.java,
                    "medimitra_local.db"
                ).build().also { INSTANCE = it }
            }
    }
}
