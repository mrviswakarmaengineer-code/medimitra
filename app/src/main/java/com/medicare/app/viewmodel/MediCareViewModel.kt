package com.medicare.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.medicare.app.data.MediCareLocalStore
import com.medicare.app.data.PersistedMediCareData
import com.medicare.app.data.SampleMediCareData
import com.medicare.app.model.AlertSeverity
import com.medicare.app.model.BoxCompartment
import com.medicare.app.model.CapturedPrescription
import com.medicare.app.model.CaregiverAlert
import com.medicare.app.model.DoseStatus
import com.medicare.app.model.FamilyPatient
import com.medicare.app.model.FoodInstruction
import com.medicare.app.model.Gender
import com.medicare.app.model.MedicationSchedule
import com.medicare.app.model.MedicineHistoryEntry
import com.medicare.app.model.MedicineVisualStyle
import com.medicare.app.model.UserProfile
import com.medicare.app.model.UserRole
import com.medicare.app.model.VerifiedPrescription
import com.medicare.app.model.VoiceLanguage
import com.medicare.app.notifications.MediCareAlarmScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MediCareUiState(
    val familyPatients: List<FamilyPatient> = SampleMediCareData.sampleFamilyPatients,
    val activePatientId: String = SampleMediCareData.sampleFamilyPatients.first().id,
    val currentUser: UserProfile = SampleMediCareData.defaultProfileForRole(UserRole.PATIENT),
    val preferredLanguage: VoiceLanguage = VoiceLanguage.ENGLISH,
    val schedules: List<MedicationSchedule> = SampleMediCareData.sampleSchedules,
    val historyEntries: List<MedicineHistoryEntry> = SampleMediCareData.sampleHistory,
    val caregiverAlerts: List<CaregiverAlert> = SampleMediCareData.sampleAlerts,
    val capturedPrescriptions: List<CapturedPrescription> = SampleMediCareData.sampleCapturedPrescriptions,
    val selectedCompartment: BoxCompartment? = null,
    val activeReminderScheduleId: String? = "sched-3",
    val pendingFoodSelection: FoodInstruction = FoodInstruction.AFTER_FOOD,
    val largeTextMode: Boolean = true,
    val voiceRemindersEnabled: Boolean = true,
    val caregiverAlertsEnabled: Boolean = true,
    val backgroundRemindersEnabled: Boolean = true,
    val statusMessage: String? = null
) {
    val activePatient: FamilyPatient
        get() = familyPatients.find { it.id == activePatientId } ?: familyPatients.first()

    val activeSchedules: List<MedicationSchedule>
        get() = schedules.filter { it.isActive && it.patientId == activePatientId }

    val activeHistoryEntries: List<MedicineHistoryEntry>
        get() = historyEntries.filter { it.patientId == activePatientId }

    val activeCapturedPrescriptions: List<CapturedPrescription>
        get() = capturedPrescriptions.filter { it.patientId == activePatientId }

    val takenTodayCount: Int
        get() = activeSchedules.count { it.status == DoseStatus.TAKEN }

    val activeReminderSchedule: MedicationSchedule?
        get() = activeSchedules.find { it.id == activeReminderScheduleId }
            ?: activeSchedules.firstOrNull { it.status == DoseStatus.UPCOMING || it.status == DoseStatus.SNOOZED }
            ?: activeSchedules.firstOrNull()
}

class MediCareViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(buildInitialState())
    val uiState: StateFlow<MediCareUiState> = _uiState.asStateFlow()

    init {
        MediCareAlarmScheduler.syncFromStore(getApplication())
    }

    private fun buildInitialState(): MediCareUiState {
        val persisted = MediCareLocalStore.load(getApplication())
        val activePatient = persisted.familyPatients.find { it.id == persisted.activePatientId }
            ?: persisted.familyPatients.first()
        val firstReminder = persisted.schedules.firstOrNull {
            it.patientId == activePatient.id && it.isActive &&
                (it.status == DoseStatus.UPCOMING || it.status == DoseStatus.SNOOZED)
        } ?: persisted.schedules.firstOrNull { it.patientId == activePatient.id && it.isActive }

        return MediCareUiState(
            familyPatients = persisted.familyPatients,
            activePatientId = activePatient.id,
            currentUser = SampleMediCareData.defaultProfileForRole(
                role = persisted.currentRole,
                language = persisted.preferredLanguage,
                activePatient = activePatient
            ),
            preferredLanguage = persisted.preferredLanguage,
            schedules = persisted.schedules,
            historyEntries = persisted.historyEntries,
            capturedPrescriptions = persisted.capturedPrescriptions,
            activeReminderScheduleId = firstReminder?.id,
            largeTextMode = persisted.largeTextMode,
            voiceRemindersEnabled = persisted.voiceRemindersEnabled,
            caregiverAlertsEnabled = persisted.caregiverAlertsEnabled,
            backgroundRemindersEnabled = persisted.backgroundRemindersEnabled
        )
    }

    fun refreshFromOfflineStore() {
        val persisted = MediCareLocalStore.load(getApplication())
        _uiState.update { state ->
            val activePatient = persisted.familyPatients.find { it.id == state.activePatientId }
                ?: persisted.familyPatients.first()
            state.copy(
                familyPatients = persisted.familyPatients,
                schedules = persisted.schedules,
                historyEntries = persisted.historyEntries,
                capturedPrescriptions = persisted.capturedPrescriptions,
                currentUser = SampleMediCareData.defaultProfileForRole(
                    role = state.currentUser.role,
                    language = state.preferredLanguage,
                    activePatient = activePatient
                )
            )
        }
    }

    fun openFromNotification(scheduleId: String, patientId: String?) {
        refreshFromOfflineStore()
        _uiState.update { state ->
            val targetPatient = patientId?.let { id ->
                state.familyPatients.find { it.id == id }
            } ?: state.activePatient
            state.copy(
                activePatientId = targetPatient.id,
                activeReminderScheduleId = scheduleId,
                currentUser = SampleMediCareData.defaultProfileForRole(
                    role = state.currentUser.role,
                    language = state.preferredLanguage,
                    activePatient = targetPatient
                )
            )
        }
    }

    private fun persistState(state: MediCareUiState, resyncAlarms: Boolean = false) {
        MediCareLocalStore.save(
            getApplication(),
            PersistedMediCareData(
                familyPatients = state.familyPatients,
                activePatientId = state.activePatientId,
                schedules = state.schedules,
                historyEntries = state.historyEntries,
                capturedPrescriptions = state.capturedPrescriptions,
                preferredLanguage = state.preferredLanguage,
                currentRole = state.currentUser.role,
                largeTextMode = state.largeTextMode,
                voiceRemindersEnabled = state.voiceRemindersEnabled,
                caregiverAlertsEnabled = state.caregiverAlertsEnabled,
                backgroundRemindersEnabled = state.backgroundRemindersEnabled
            )
        )
        if (resyncAlarms) {
            MediCareAlarmScheduler.syncFromStore(getApplication())
        }
    }

    fun switchRole(role: UserRole) {
        _uiState.update { state ->
            val next = state.copy(
                currentUser = SampleMediCareData.defaultProfileForRole(
                    role = role,
                    language = state.preferredLanguage,
                    activePatient = state.activePatient
                ),
                statusMessage = "Switched to ${role.displayName} view"
            )
            persistState(next)
            next
        }
    }

    fun selectPatient(patientId: String) {
        _uiState.update { state ->
            val patient = state.familyPatients.find { it.id == patientId } ?: return@update state
            val nextSchedule = state.schedules.firstOrNull {
                it.patientId == patientId && it.isActive &&
                    (it.status == DoseStatus.UPCOMING || it.status == DoseStatus.SNOOZED)
            } ?: state.schedules.firstOrNull { it.patientId == patientId && it.isActive }

            val next = state.copy(
                activePatientId = patientId,
                selectedCompartment = null,
                activeReminderScheduleId = nextSchedule?.id,
                currentUser = SampleMediCareData.defaultProfileForRole(
                    role = state.currentUser.role,
                    language = state.preferredLanguage,
                    activePatient = patient
                ),
                statusMessage = "Switched active patient to ${patient.fullName}"
            )
            persistState(next)
            next
        }
    }

    fun addFamilyPatient(
        fullName: String,
        age: Int,
        gender: Gender,
        relation: String,
        bloodGroup: String
    ) {
        if (fullName.isBlank()) return
        val safeAge = age.coerceIn(1, 120)
        _uiState.update { state ->
            val newId = "pat-${System.currentTimeMillis()}"
            val newPatient = FamilyPatient(
                id = newId,
                fullName = fullName.trim(),
                age = safeAge,
                gender = gender,
                relation = relation.ifBlank { "Family Member" },
                bloodGroup = bloodGroup.ifBlank { "O+" },
                phone = state.currentUser.phone
            )
            val next = state.copy(
                familyPatients = state.familyPatients + newPatient,
                activePatientId = newId,
                selectedCompartment = null,
                activeReminderScheduleId = null,
                currentUser = SampleMediCareData.defaultProfileForRole(
                    role = state.currentUser.role,
                    language = state.preferredLanguage,
                    activePatient = newPatient
                ),
                statusMessage = "Added ${newPatient.fullName} to family patients"
            )
            persistState(next)
            next
        }
    }

    fun removeFamilyPatient(patientId: String) {
        _uiState.update { state ->
            if (state.familyPatients.size <= 1) return@update state
            val remaining = state.familyPatients.filterNot { it.id == patientId }
            val nextActive = if (state.activePatientId == patientId) remaining.first() else state.activePatient
            val nextSchedule = state.schedules.firstOrNull { it.patientId == nextActive.id && it.isActive }
            val next = state.copy(
                familyPatients = remaining,
                activePatientId = nextActive.id,
                activeReminderScheduleId = nextSchedule?.id,
                currentUser = SampleMediCareData.defaultProfileForRole(
                    role = state.currentUser.role,
                    language = state.preferredLanguage,
                    activePatient = nextActive
                ),
                statusMessage = "Removed patient from family list"
            )
            persistState(next)
            next
        }
    }

    fun updatePatientDetails(fullName: String, age: Int, gender: Gender) {
        if (fullName.isBlank()) return
        val safeAge = age.coerceIn(1, 120)
        _uiState.update { state ->
            val updatedPatients = state.familyPatients.map { p ->
                if (p.id == state.activePatientId) {
                    p.copy(fullName = fullName.trim(), age = safeAge, gender = gender)
                } else p
            }
            val updatedActive = updatedPatients.find { it.id == state.activePatientId } ?: state.activePatient
            val updatedUser = SampleMediCareData.defaultProfileForRole(
                role = state.currentUser.role,
                language = state.preferredLanguage,
                activePatient = updatedActive
            )
            val next = state.copy(
                familyPatients = updatedPatients,
                currentUser = updatedUser,
                statusMessage = "Saved patient details for ${updatedActive.fullName}"
            )
            persistState(next)
            next
        }
    }

    fun addCapturedPrescription(title: String, doctorName: String, imageUri: String? = null) {
        _uiState.update { state ->
            val entry = CapturedPrescription(
                id = "cap-${System.currentTimeMillis()}",
                patientId = state.activePatientId,
                title = title.ifBlank { "Captured Prescription Photo" },
                doctorName = doctorName.ifBlank { "Verified Physician" },
                capturedAt = "Just now",
                imageUri = imageUri
            )
            val next = state.copy(
                capturedPrescriptions = listOf(entry) + state.capturedPrescriptions,
                statusMessage = "Prescription image saved for ${state.activePatient.fullName}"
            )
            persistState(next)
            next
        }
    }

    fun removeCapturedPrescription(id: String) {
        _uiState.update { state ->
            val next = state.copy(
                capturedPrescriptions = state.capturedPrescriptions.filterNot { it.id == id }
            )
            persistState(next)
            next
        }
    }

    fun selectLanguage(language: VoiceLanguage) {
        _uiState.update { state ->
            val next = state.copy(
                preferredLanguage = language,
                currentUser = state.currentUser.copy(preferredLanguage = language),
                statusMessage = "Voice language set to ${language.displayName}"
            )
            persistState(next)
            next
        }
    }

    fun selectCompartmentFilter(compartment: BoxCompartment?) {
        _uiState.update { it.copy(selectedCompartment = compartment) }
    }

    fun setActiveReminder(scheduleId: String) {
        _uiState.update { it.copy(activeReminderScheduleId = scheduleId) }
    }

    fun setPendingFoodInstruction(instruction: FoodInstruction) {
        _uiState.update { it.copy(pendingFoodSelection = instruction) }
    }

    fun confirmDoseTaken(scheduleId: String) {
        _uiState.update { state ->
            val target = state.schedules.find { it.id == scheduleId } ?: return@update state
            val updatedSchedules = state.schedules.map { item ->
                if (item.id == scheduleId) {
                    item.copy(
                        status = DoseStatus.TAKEN,
                        remainingUnits = (item.remainingUnits - 1).coerceAtLeast(0),
                        lastConfirmedAt = "Just now"
                    )
                } else item
            }

            val nextUpcoming = updatedSchedules.firstOrNull {
                it.patientId == target.patientId && it.isActive &&
                    (it.status == DoseStatus.UPCOMING || it.status == DoseStatus.SNOOZED)
            }

            val historyItem = MedicineHistoryEntry(
                id = "hist-${System.currentTimeMillis()}",
                patientId = target.patientId,
                medicineName = "${target.medicineName} (${target.dosage})",
                dosage = target.dosage,
                compartment = target.compartment,
                foodInstruction = target.foodInstruction,
                scheduledTime = "Today, ${target.timeLabel}",
                actionTime = "Confirmed just now",
                status = DoseStatus.TAKEN,
                confirmedBy = "Patient confirmation · ${state.activePatient.fullName}"
            )

            val next = state.copy(
                schedules = updatedSchedules,
                activeReminderScheduleId = nextUpcoming?.id ?: scheduleId,
                historyEntries = listOf(historyItem) + state.historyEntries,
                statusMessage = "Recorded: ${target.medicineName} taken"
            )
            persistState(next, resyncAlarms = true)
            next
        }
    }

    fun snoozeDose(scheduleId: String) {
        _uiState.update { state ->
            val target = state.schedules.find { it.id == scheduleId } ?: return@update state
            val updated = state.schedules.map { item ->
                if (item.id == scheduleId) item.copy(status = DoseStatus.SNOOZED) else item
            }
            val historyItem = MedicineHistoryEntry(
                id = "hist-${System.currentTimeMillis()}",
                patientId = target.patientId,
                medicineName = "${target.medicineName} (${target.dosage})",
                dosage = target.dosage,
                compartment = target.compartment,
                foodInstruction = target.foodInstruction,
                scheduledTime = "Today, ${target.timeLabel}",
                actionTime = "Remind later · 15 mins",
                status = DoseStatus.SNOOZED,
                confirmedBy = "Remind Me Later · ${state.activePatient.fullName}"
            )
            MediCareAlarmScheduler.scheduleSnoozeReminder(
                context = getApplication(),
                scheduleId = target.id,
                patientId = target.patientId,
                delayMinutes = 15
            )
            val next = state.copy(
                schedules = updated,
                historyEntries = listOf(historyItem) + state.historyEntries,
                statusMessage = "Will remind again in 15 minutes"
            )
            persistState(next)
            next
        }
    }

    fun requestHelpForDose(scheduleId: String, reason: String) {
        _uiState.update { state ->
            val target = state.schedules.find { it.id == scheduleId } ?: return@update state
            val updated = state.schedules.map { item ->
                if (item.id == scheduleId) item.copy(status = DoseStatus.HELP_REQUESTED) else item
            }
            val historyItem = MedicineHistoryEntry(
                id = "hist-${System.currentTimeMillis()}",
                patientId = target.patientId,
                medicineName = "${target.medicineName} (${target.dosage})",
                dosage = target.dosage,
                compartment = target.compartment,
                foodInstruction = target.foodInstruction,
                scheduledTime = "Today, ${target.timeLabel}",
                actionTime = "Help requested just now",
                status = DoseStatus.HELP_REQUESTED,
                confirmedBy = "Caregiver notified: $reason"
            )
            val alert = CaregiverAlert(
                id = "alt-${System.currentTimeMillis()}",
                title = "NEED HELP · ${state.activePatient.fullName} · Box ${target.compartment.code}",
                message = "${state.activePatient.fullName} requested help with ${target.medicineName}: $reason",
                timestamp = "Just now",
                severity = AlertSeverity.HIGH,
                isAcknowledged = false
            )
            val next = state.copy(
                schedules = updated,
                historyEntries = listOf(historyItem) + state.historyEntries,
                caregiverAlerts = listOf(alert) + state.caregiverAlerts,
                statusMessage = "Family caregiver notified for ${state.activePatient.fullName}"
            )
            persistState(next)
            next
        }
    }

    fun addMedicineSchedule(
        medicineName: String,
        dosage: String,
        compartment: BoxCompartment,
        timeLabel: String,
        foodInstruction: FoodInstruction,
        prescriptionCode: String,
        prescribingDoctor: String,
        medicineImageUri: String? = null,
        visualStyle: MedicineVisualStyle = MedicineVisualStyle.WHITE_STRIP
    ) {
        if (medicineName.isBlank()) return
        _uiState.update { state ->
            val rx = VerifiedPrescription(
                id = "rx-${System.currentTimeMillis()}",
                prescriptionCode = prescriptionCode.ifBlank { "RX-2026-NEW" },
                prescribingDoctor = prescribingDoctor.ifBlank { "Verified Physician" },
                clinicName = "Family Verified Care",
                verifiedDate = "Today",
                clinicalInstructions = foodInstruction.shortNote
            )
            val newSchedule = MedicationSchedule(
                id = "sched-${System.currentTimeMillis()}",
                patientId = state.activePatientId,
                medicineName = medicineName.trim(),
                dosage = dosage.ifBlank { "1 Tablet" },
                compartment = compartment,
                timeLabel = timeLabel.ifBlank { "09:00 AM" },
                foodInstruction = foodInstruction,
                prescriptionRef = rx,
                remainingUnits = 14,
                status = DoseStatus.UPCOMING,
                medicineImageUri = medicineImageUri,
                visualStyle = visualStyle
            )
            val next = state.copy(
                schedules = state.schedules + newSchedule,
                activeReminderScheduleId = newSchedule.id,
                statusMessage = "Added $medicineName for ${state.activePatient.fullName} (Box ${compartment.code})"
            )
            persistState(next, resyncAlarms = true)
            next
        }
    }

    fun scheduleTestBackgroundReminder() {
        val state = _uiState.value
        val target = state.activeReminderSchedule ?: state.schedules.firstOrNull() ?: return
        MediCareAlarmScheduler.scheduleTestReminder(
            context = getApplication(),
            schedule = target,
            delaySeconds = 5
        )
        _uiState.update {
            it.copy(statusMessage = "Test reminder set for 5s — close or minimize the app to test")
        }
    }

    fun toggleLargeTextMode() {
        _uiState.update { state ->
            val next = state.copy(largeTextMode = !state.largeTextMode)
            persistState(next)
            next
        }
    }

    fun toggleVoiceReminders() {
        _uiState.update { state ->
            val next = state.copy(voiceRemindersEnabled = !state.voiceRemindersEnabled)
            persistState(next)
            next
        }
    }

    fun toggleCaregiverAlerts() {
        _uiState.update { state ->
            val next = state.copy(caregiverAlertsEnabled = !state.caregiverAlertsEnabled)
            persistState(next)
            next
        }
    }

    fun toggleBackgroundReminders() {
        _uiState.update { state ->
            val enabled = !state.backgroundRemindersEnabled
            val next = state.copy(
                backgroundRemindersEnabled = enabled,
                statusMessage = if (enabled) {
                    "Offline background reminders enabled"
                } else {
                    "Offline background reminders paused"
                }
            )
            persistState(next, resyncAlarms = true)
            next
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
