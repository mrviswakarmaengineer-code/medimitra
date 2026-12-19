package com.medicare.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface MediMitraDao {

    @Query("SELECT * FROM app_preferences WHERE id = 1 LIMIT 1")
    suspend fun getPreferences(): AppPreferencesEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreferences(prefs: AppPreferencesEntity)

    // Patients
    @Query("SELECT * FROM patients ORDER BY createdAtEpochMs ASC")
    suspend fun getAllPatients(): List<PatientEntity>

    @Query("SELECT * FROM patients WHERE id = :patientId LIMIT 1")
    suspend fun getPatientById(patientId: String): PatientEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPatient(patient: PatientEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPatients(patients: List<PatientEntity>)

    @Query("DELETE FROM patients WHERE id = :patientId")
    suspend fun deletePatientById(patientId: String)

    // Schedules (strictly patient-scoped)
    @Query("SELECT * FROM medicine_schedules")
    suspend fun getAllSchedules(): List<MedicineScheduleEntity>

    @Query("SELECT * FROM medicine_schedules WHERE patientId = :patientId AND isActive = 1")
    suspend fun getActiveSchedulesForPatient(patientId: String): List<MedicineScheduleEntity>

    @Query("SELECT * FROM medicine_schedules WHERE isActive = 1")
    suspend fun getAllActiveSchedules(): List<MedicineScheduleEntity>

    @Query("SELECT * FROM medicine_schedules WHERE id = :scheduleId LIMIT 1")
    suspend fun getScheduleById(scheduleId: String): MedicineScheduleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchedule(schedule: MedicineScheduleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchedules(schedules: List<MedicineScheduleEntity>)

    @Query("DELETE FROM medicine_schedules WHERE patientId = :patientId")
    suspend fun deleteSchedulesForPatient(patientId: String)

    // Dose Logs
    @Query("SELECT * FROM dose_logs")
    suspend fun getAllDoseLogs(): List<DoseLogEntity>

    @Query("SELECT * FROM dose_logs WHERE patientId = :patientId")
    suspend fun getDoseLogsForPatient(patientId: String): List<DoseLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDoseLog(log: DoseLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDoseLogs(logs: List<DoseLogEntity>)

    @Query("DELETE FROM dose_logs WHERE patientId = :patientId")
    suspend fun deleteDoseLogsForPatient(patientId: String)

    // Dose History
    @Query("SELECT * FROM dose_history ORDER BY createdAtEpochMs DESC")
    suspend fun getAllHistory(): List<DoseHistoryEntity>

    @Query("SELECT * FROM dose_history WHERE patientId = :patientId ORDER BY createdAtEpochMs DESC")
    suspend fun getHistoryForPatient(patientId: String): List<DoseHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistoryEntry(entry: DoseHistoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistoryEntries(entries: List<DoseHistoryEntity>)

    @Query("DELETE FROM dose_history WHERE patientId = :patientId")
    suspend fun deleteHistoryForPatient(patientId: String)

    // Prescriptions
    @Query("SELECT * FROM captured_prescriptions")
    suspend fun getAllPrescriptions(): List<CapturedPrescriptionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrescription(rx: CapturedPrescriptionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrescriptions(rxs: List<CapturedPrescriptionEntity>)

    @Query("DELETE FROM captured_prescriptions WHERE patientId = :patientId")
    suspend fun deletePrescriptionsForPatient(patientId: String)
}
