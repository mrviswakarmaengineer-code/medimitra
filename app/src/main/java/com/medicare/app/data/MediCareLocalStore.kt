package com.medicare.app.data

import android.content.Context
import com.medicare.app.data.db.AppPreferencesEntity
import com.medicare.app.data.db.CapturedPrescriptionEntity
import com.medicare.app.data.db.DoseHistoryEntity
import com.medicare.app.data.db.DoseLogEntity
import com.medicare.app.data.db.MediMitraDatabase
import com.medicare.app.data.db.MedicineScheduleEntity
import com.medicare.app.data.db.PatientEntity
import com.medicare.app.model.MediCareUiState
import com.medicare.app.model.VoiceLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Local-first Room storage facade for MediMitra.
 * Starts completely empty on fresh install (zero sample patients, medicines, photos, or history)
 * and persists all data non-destructively across restarts and updates.
 */
class MediCareLocalStore(context: Context) {

    private val db = MediMitraDatabase.getInstance(context)
    private val dao = db.dao()
    private val pinManager = PinSecurityManager(context)

    suspend fun loadState(): MediCareUiState = withContext(Dispatchers.IO) {
        val prefs = dao.getPreferences()
        val patientEntities = dao.getAllPatients()
        val patients = patientEntities.map { entity ->
            val derivedAge = if (entity.dateOfBirth.isNotBlank()) {
                MediCareProgressEngine.calculateAgeFromDob(entity.dateOfBirth)
            } else {
                entity.age
            }
            entity.toDomain(calculatedAge = derivedAge)
        }

        val schedules = dao.getAllSchedules().map { it.toDomain() }
        val doseLogs = dao.getAllDoseLogs().associate { entity ->
            entity.instanceKey to entity.toDomain()
        }
        val history = dao.getAllHistory().map { it.toDomain() }
        val prescriptions = dao.getAllPrescriptions().map { it.toDomain() }

        val language = VoiceLanguage.entries.firstOrNull {
            it.name == prefs?.preferredLanguageName
        } ?: VoiceLanguage.ENGLISH

        val resolvedActiveId = prefs?.activePatientId?.takeIf { id ->
            patients.any { it.id == id }
        } ?: patients.firstOrNull()?.id

        val hasPin = pinManager.hasPinConfigured()
        val onboardingDone = (prefs?.onboardingComplete ?: false) && hasPin && patients.isNotEmpty()

        MediCareUiState(
            onboardingComplete = onboardingDone,
            pinConfigured = hasPin,
            isManagementUnlocked = false,
            securityQuestionIndex = pinManager.getSecurityQuestionIndex(),
            familyPatients = patients,
            activePatientId = resolvedActiveId,
            schedules = schedules,
            doseLogs = doseLogs,
            todayDateKey = MediCareProgressEngine.getTodayDateKey(),
            currentTimeMinutes = MediCareProgressEngine.getCurrentTimeMinutes(),
            capturedPrescriptions = prescriptions,
            historyEntries = history,
            preferredLanguage = language,
            largeTextMode = prefs?.largeTextMode ?: true,
            voiceRemindersEnabled = prefs?.voiceRemindersEnabled ?: true,
            backgroundRemindersEnabled = prefs?.backgroundRemindersEnabled ?: true,
            hideMedicineNames = prefs?.hideMedicineNames ?: false
        )
    }

    suspend fun savePreferences(state: MediCareUiState) = withContext(Dispatchers.IO) {
        dao.upsertPreferences(
            AppPreferencesEntity(
                id = 1,
                onboardingComplete = state.onboardingComplete,
                activePatientId = state.activePatientId,
                preferredLanguageName = state.preferredLanguage.name,
                largeTextMode = state.largeTextMode,
                voiceRemindersEnabled = state.voiceRemindersEnabled,
                backgroundRemindersEnabled = state.backgroundRemindersEnabled,
                hideMedicineNames = state.hideMedicineNames
            )
        )
    }

    suspend fun upsertPatient(patient: com.medicare.app.model.FamilyPatient) = withContext(Dispatchers.IO) {
        dao.upsertPatient(PatientEntity.fromDomain(patient))
    }

    suspend fun deletePatientCascade(patientId: String) = withContext(Dispatchers.IO) {
        dao.deleteDoseLogsForPatient(patientId)
        dao.deleteHistoryForPatient(patientId)
        dao.deletePrescriptionsForPatient(patientId)
        dao.deleteSchedulesForPatient(patientId)
        dao.deletePatientById(patientId)
    }

    suspend fun upsertSchedule(schedule: com.medicare.app.model.MedicationSchedule) = withContext(Dispatchers.IO) {
        dao.upsertSchedule(MedicineScheduleEntity.fromDomain(schedule))
    }

    suspend fun upsertDoseLog(record: com.medicare.app.model.DoseConfirmationRecord) = withContext(Dispatchers.IO) {
        dao.upsertDoseLog(DoseLogEntity.fromDomain(record))
    }

    suspend fun insertHistoryEntry(entry: com.medicare.app.model.MedicineHistoryEntry) = withContext(Dispatchers.IO) {
        dao.upsertHistoryEntry(DoseHistoryEntity.fromDomain(entry))
    }

    suspend fun insertPrescription(rx: com.medicare.app.model.CapturedPrescription) = withContext(Dispatchers.IO) {
        dao.upsertPrescription(CapturedPrescriptionEntity.fromDomain(rx))
    }
}
