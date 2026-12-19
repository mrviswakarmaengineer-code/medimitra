package com.medicare.app.viewmodel

import android.app.Application
import android.app.NotificationManager
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.medicare.app.data.MediCareLocalStore
import com.medicare.app.data.MediCareProgressEngine
import com.medicare.app.data.PinSecurityManager
import com.medicare.app.data.ScheduleValidationError
import com.medicare.app.i18n.AppStrings
import com.medicare.app.i18n.stringsFor
import com.medicare.app.model.BloodGroup
import com.medicare.app.model.BoxCompartment
import com.medicare.app.model.CapturedPrescription
import com.medicare.app.model.DoseConfirmationRecord
import com.medicare.app.model.DoseStatus
import com.medicare.app.model.FamilyPatient
import com.medicare.app.model.FoodInstruction
import com.medicare.app.model.Gender
import com.medicare.app.model.MediCareUiState
import com.medicare.app.model.MedicationSchedule
import com.medicare.app.model.MedicineForm
import com.medicare.app.model.MedicineHistoryEntry
import com.medicare.app.model.MedicineVisualStyle
import com.medicare.app.model.ScheduleType
import com.medicare.app.model.VerifiedPrescription
import com.medicare.app.model.VoiceLanguage
import com.medicare.app.model.WeekdayCode
import com.medicare.app.notifications.MediCareAlarmScheduler
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PatientProfileDraft(
    val id: String? = null,
    val fullName: String,
    val dateOfBirth: String,
    val gender: Gender,
    val bloodGroup: BloodGroup,
    val emergencyContactName: String,
    val emergencyContactPhone: String,
    val preferredLanguage: VoiceLanguage,
    val photoUri: String?
)

data class MedicineFormDraft(
    val medicineName: String,
    val strength: String,
    val dosage: String,
    val form: MedicineForm,
    val compartment: BoxCompartment,
    val startDate: String,
    val endDate: String?,
    val isOngoing: Boolean,
    val scheduleType: ScheduleType,
    val weekdays: List<WeekdayCode>,
    val customIntervalDays: Int,
    val times: List<String>,
    val foodInstruction: FoodInstruction,
    val customFoodInstruction: String,
    val reminderRepeatMinutes: Int,
    val additionalInstructions: String,
    val prescriptionCode: String,
    val prescribingDoctor: String,
    val medicineImageUri: String?,
    val visualStyle: MedicineVisualStyle
)

class MediCareViewModel(application: Application) : AndroidViewModel(application) {

    private val localStore = MediCareLocalStore(application)
    private val pinManager = PinSecurityManager(application)

    private val _uiState = MutableStateFlow(MediCareUiState())
    val uiState: StateFlow<MediCareUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = localStore.loadState().copy(isLoaded = true)
            _uiState.value = loaded
            MediCareAlarmScheduler.syncFromStoreSuspend(getApplication())
        }
    }

    fun refreshClockAndDate() {
        val todayKey = MediCareProgressEngine.getTodayDateKey()
        val nowMins = MediCareProgressEngine.getCurrentTimeMinutes()
        _uiState.update { state ->
            if (state.todayDateKey == todayKey && state.currentTimeMinutes == nowMins) {
                state
            } else {
                state.copy(todayDateKey = todayKey, currentTimeMinutes = nowMins)
            }
        }
    }

    fun refreshFromOfflineStore() {
        viewModelScope.launch {
            val currentUnlocked = _uiState.value.isManagementUnlocked
            val currentCompartment = _uiState.value.selectedCompartment
            val loaded = localStore.loadState().copy(
                isLoaded = true,
                isManagementUnlocked = currentUnlocked,
                selectedCompartment = currentCompartment
            )
            _uiState.value = loaded
        }
    }

    fun openFromNotification(scheduleId: String, patientId: String?, slotTime: String? = null) {
        viewModelScope.launch {
            val state = localStore.loadState().copy(
                isLoaded = true,
                isManagementUnlocked = _uiState.value.isManagementUnlocked
            )
            val resolvedPatientId = patientId?.takeIf { id ->
                state.familyPatients.any { it.id == id }
            } ?: state.activePatientId ?: state.familyPatients.firstOrNull()?.id

            val targetSchedule = state.schedules.find {
                it.id == scheduleId && it.isActive && (resolvedPatientId == null || it.patientId == resolvedPatientId)
            }

            val resolvedSlot = targetSchedule?.let { sched ->
                MediCareProgressEngine.normalizeTimeLabel(
                    slotTime ?: sched.times.firstOrNull() ?: sched.timeLabel
                )
            }

            val next = state.copy(
                activePatientId = resolvedPatientId,
                activeReminderScheduleId = targetSchedule?.id ?: state.activeReminderScheduleId,
                activeReminderSlotTime = resolvedSlot ?: state.activeReminderSlotTime
            )
            _uiState.value = next
            localStore.savePreferences(next)
        }
    }

    fun completeOnboarding(
        language: VoiceLanguage,
        pin: String,
        securityQuestionIndex: Int,
        securityAnswer: String,
        firstPatient: PatientProfileDraft
    ): String? {
        val strings = stringsFor(language)
        if (firstPatient.fullName.isBlank()) {
            _uiState.update { it.copy(statusMessage = strings.errMissingPatientName) }
            return null
        }
        if (!MediCareProgressEngine.isValidDob(firstPatient.dateOfBirth)) {
            _uiState.update { it.copy(statusMessage = strings.errInvalidDob) }
            return null
        }
        val pinOutcome = pinManager.setupPin(pin, securityQuestionIndex, securityAnswer)
        if (!pinOutcome.success) {
            _uiState.update { it.copy(statusMessage = strings.pinTooShortError) }
            return null
        }

        val patient = FamilyPatient(
            id = "pat-${System.currentTimeMillis()}",
            fullName = firstPatient.fullName.trim(),
            dateOfBirth = firstPatient.dateOfBirth.trim(),
            age = MediCareProgressEngine.calculateAgeFromDob(firstPatient.dateOfBirth),
            gender = firstPatient.gender,
            bloodGroup = firstPatient.bloodGroup,
            emergencyContactName = firstPatient.emergencyContactName.trim(),
            emergencyContactPhone = firstPatient.emergencyContactPhone.trim(),
            preferredLanguage = firstPatient.preferredLanguage,
            photoUri = firstPatient.photoUri
        )

        _uiState.update { state ->
            val next = state.copy(
                isLoaded = true,
                onboardingComplete = true,
                pinConfigured = true,
                isManagementUnlocked = false,
                securityQuestionIndex = securityQuestionIndex.coerceIn(0, 2),
                familyPatients = listOf(patient),
                activePatientId = patient.id,
                preferredLanguage = language,
                statusMessage = String.format(strings.msgSavedPatientTemplate, patient.fullName)
            )
            viewModelScope.launch {
                localStore.upsertPatient(patient)
                localStore.savePreferences(next)
            }
            next
        }
        return pinOutcome.recoveryCode
    }

    fun unlockManagementWithPin(pin: String): Boolean {
        val ok = pinManager.verifyPin(pin)
        if (ok) {
            _uiState.update { it.copy(isManagementUnlocked = true) }
        }
        return ok
    }

    fun lockManagement() {
        _uiState.update { it.copy(isManagementUnlocked = false) }
    }

    fun changeManagementPin(currentPin: String, newPin: String): Boolean {
        val ok = pinManager.changePin(currentPin, newPin)
        val strings = stringsFor(_uiState.value.preferredLanguage)
        _uiState.update {
            it.copy(
                isManagementUnlocked = if (ok) true else it.isManagementUnlocked,
                statusMessage = if (ok) strings.pinSavedToast else strings.pinInvalidError
            )
        }
        return ok
    }

    fun resetPinWithSecurityAnswer(answer: String, newPin: String): Boolean {
        val ok = pinManager.resetPinWithSecurityAnswer(answer, newPin)
        val strings = stringsFor(_uiState.value.preferredLanguage)
        _uiState.update {
            it.copy(
                isManagementUnlocked = ok,
                statusMessage = if (ok) strings.pinResetSuccessToast else strings.pinResetFailedError
            )
        }
        return ok
    }

    fun resetPinWithRecoveryCode(recoveryCode: String, newPin: String): Boolean {
        val ok = pinManager.resetPinWithRecoveryCode(recoveryCode, newPin)
        val strings = stringsFor(_uiState.value.preferredLanguage)
        _uiState.update {
            it.copy(
                isManagementUnlocked = ok,
                statusMessage = if (ok) strings.pinResetSuccessToast else strings.pinResetFailedError
            )
        }
        return ok
    }

    fun regenerateRecoveryCode(currentPin: String): String? =
        pinManager.generateNewRecoveryCodeWithPin(currentPin)

    fun switchPatient(patientId: String) {
        val todayKey = MediCareProgressEngine.getTodayDateKey()
        val nowMins = MediCareProgressEngine.getCurrentTimeMinutes()
        _uiState.update { state ->
            val patient = state.familyPatients.find { it.id == patientId } ?: return@update state
            val strings = stringsFor(state.preferredLanguage)
            val next = state.copy(
                activePatientId = patient.id,
                todayDateKey = todayKey,
                currentTimeMinutes = nowMins,
                selectedCompartment = null,
                editingScheduleId = null,
                activeReminderScheduleId = null,
                activeReminderSlotTime = null,
                formValidationError = null,
                statusMessage = String.format(strings.msgSwitchedPatientTemplate, patient.fullName)
            )
            viewModelScope.launch { localStore.savePreferences(next) }
            next
        }
    }

    fun savePatientProfile(draft: PatientProfileDraft): Boolean {
        val state = _uiState.value
        val strings = stringsFor(state.preferredLanguage)
        if (!state.isManagementUnlocked) {
            _uiState.update { it.copy(statusMessage = strings.unlockManagementTitle) }
            return false
        }
        if (draft.fullName.isBlank()) {
            _uiState.update { it.copy(statusMessage = strings.errMissingPatientName) }
            return false
        }
        if (!MediCareProgressEngine.isValidDob(draft.dateOfBirth)) {
            _uiState.update { it.copy(statusMessage = strings.errInvalidDob) }
            return false
        }

        val existing = draft.id?.let { id -> state.familyPatients.find { it.id == id } }
        val patient = FamilyPatient(
            id = existing?.id ?: "pat-${System.currentTimeMillis()}",
            fullName = draft.fullName.trim(),
            dateOfBirth = draft.dateOfBirth.trim(),
            age = MediCareProgressEngine.calculateAgeFromDob(draft.dateOfBirth),
            gender = draft.gender,
            bloodGroup = draft.bloodGroup,
            emergencyContactName = draft.emergencyContactName.trim(),
            emergencyContactPhone = draft.emergencyContactPhone.trim(),
            preferredLanguage = draft.preferredLanguage,
            photoUri = draft.photoUri,
            createdAtEpochMs = existing?.createdAtEpochMs ?: System.currentTimeMillis()
        )

        val updatedList = if (existing != null) {
            state.familyPatients.map { if (it.id == patient.id) patient else it }
        } else {
            state.familyPatients + patient
        }

        val next = state.copy(
            familyPatients = updatedList,
            activePatientId = patient.id,
            onboardingComplete = true,
            statusMessage = String.format(strings.msgSavedPatientTemplate, patient.fullName)
        )
        _uiState.value = next
        viewModelScope.launch {
            localStore.upsertPatient(patient)
            localStore.savePreferences(next)
        }
        return true
    }

    fun updatePatientPhoto(photoUri: String?) {
        val state = _uiState.value
        val active = state.activePatient ?: return
        val strings = stringsFor(state.preferredLanguage)
        if (!state.isManagementUnlocked) {
            _uiState.update { it.copy(statusMessage = strings.unlockManagementTitle) }
            return
        }
        val updated = active.copy(photoUri = photoUri)
        val next = state.copy(
            familyPatients = state.familyPatients.map { if (it.id == updated.id) updated else it },
            statusMessage = String.format(strings.msgSavedPatientTemplate, updated.fullName)
        )
        _uiState.value = next
        viewModelScope.launch { localStore.upsertPatient(updated) }
    }

    fun deletePatient(patientId: String): Boolean {
        val state = _uiState.value
        val strings = stringsFor(state.preferredLanguage)
        if (!state.isManagementUnlocked) {
            _uiState.update { it.copy(statusMessage = strings.unlockManagementTitle) }
            return false
        }
        if (state.familyPatients.none { it.id == patientId }) return false

        state.schedules.filter { it.patientId == patientId }.forEach { sched ->
            MediCareAlarmScheduler.cancelAlarmsForSchedule(getApplication(), sched.id, patientId, sched)
        }

        val remainingPatients = state.familyPatients.filterNot { it.id == patientId }
        val nextActiveId = if (state.activePatientId == patientId) {
            remainingPatients.firstOrNull()?.id
        } else {
            state.activePatientId
        }
        val next = state.copy(
            familyPatients = remainingPatients,
            activePatientId = nextActiveId,
            schedules = state.schedules.filterNot { it.patientId == patientId },
            doseLogs = state.doseLogs.filterValues { it.patientId != patientId },
            historyEntries = state.historyEntries.filterNot { it.patientId == patientId },
            capturedPrescriptions = state.capturedPrescriptions.filterNot { it.patientId == patientId },
            selectedCompartment = null,
            editingScheduleId = null,
            activeReminderScheduleId = null,
            activeReminderSlotTime = null,
            statusMessage = strings.msgDeletedPatient
        )
        _uiState.value = next
        viewModelScope.launch {
            localStore.deletePatientCascade(patientId)
            localStore.savePreferences(next)
            MediCareAlarmScheduler.syncFromStoreSuspend(getApplication())
        }
        return true
    }

    fun selectLanguage(language: VoiceLanguage) {
        _uiState.update { state ->
            val strings = stringsFor(language)
            val next = state.copy(
                preferredLanguage = language,
                statusMessage = String.format(strings.msgLanguageSetTemplate, language.nativeLabel)
            )
            viewModelScope.launch { localStore.savePreferences(next) }
            next
        }
    }

    fun selectCompartmentFilter(compartment: BoxCompartment?) {
        _uiState.update { it.copy(selectedCompartment = compartment) }
    }

    fun setActiveReminder(scheduleId: String, slotTime: String? = null) {
        val normSlot = slotTime?.let { MediCareProgressEngine.normalizeTimeLabel(it) }
        _uiState.update { state ->
            val fallbackSlot = normSlot ?: state.todayDoseInstances.find { it.scheduleId == scheduleId }?.timeLabel
            state.copy(
                activeReminderScheduleId = scheduleId,
                activeReminderSlotTime = fallbackSlot
            )
        }
    }

    fun setPendingFoodInstruction(instruction: FoodInstruction, customText: String? = null) {
        _uiState.update { state ->
            state.copy(
                selectedFoodInstructionDraft = instruction,
                pendingCustomFoodInstruction = customText ?: state.pendingCustomFoodInstruction
            )
        }
    }

    fun clearFormValidationError() {
        _uiState.update { it.copy(formValidationError = null) }
    }

    fun startAddMedicine(defaultCompartment: BoxCompartment? = null) {
        _uiState.update { state ->
            state.copy(
                editingScheduleId = null,
                selectedCompartment = defaultCompartment ?: state.selectedCompartment,
                selectedFoodInstructionDraft = FoodInstruction.AFTER_FOOD,
                pendingCustomFoodInstruction = "",
                formValidationError = null
            )
        }
    }

    fun startEditMedicine(scheduleId: String) {
        _uiState.update { state ->
            val target = state.schedules.find { it.id == scheduleId && it.isActive } ?: return@update state
            state.copy(
                activePatientId = target.patientId,
                editingScheduleId = target.id,
                selectedFoodInstructionDraft = target.foodInstruction,
                pendingCustomFoodInstruction = target.customFoodInstruction,
                formValidationError = null
            )
        }
    }

    fun saveMedicineSchedule(draft: MedicineFormDraft): Boolean {
        val state = _uiState.value
        val activePat = state.activePatient ?: return false
        val strings = stringsFor(state.preferredLanguage)
        if (!state.isManagementUnlocked) {
            _uiState.update { it.copy(statusMessage = strings.unlockManagementTitle) }
            return false
        }

        val editingId = state.editingScheduleId
        val errors = MediCareProgressEngine.validateMedicineScheduleInput(
            patientId = activePat.id,
            medicineName = draft.medicineName,
            strength = draft.strength,
            dosage = draft.dosage,
            startDate = draft.startDate,
            endDate = if (draft.isOngoing) null else draft.endDate,
            isOngoing = draft.isOngoing,
            scheduleType = draft.scheduleType,
            weekdays = draft.weekdays,
            customIntervalDays = draft.customIntervalDays,
            compartment = draft.compartment,
            times = draft.times,
            foodInstruction = draft.foodInstruction,
            customFoodInstruction = draft.customFoodInstruction,
            existingSchedules = state.schedules,
            editingScheduleId = editingId
        )

        if (errors.isNotEmpty()) {
            val errMsg = validationErrorMessage(strings, errors.first())
            _uiState.update { it.copy(formValidationError = errMsg, statusMessage = errMsg) }
            return false
        }

        val normalizedTimes = draft.times.map { MediCareProgressEngine.normalizeTimeLabel(it) }
        val existing = editingId?.let { id ->
            state.schedules.find { it.id == id && it.patientId == activePat.id }
        }
        val cleanCustomFood = if (draft.foodInstruction == FoodInstruction.CUSTOM) {
            draft.customFoodInstruction.trim()
        } else {
            ""
        }

        val schedule = if (existing != null) {
            MediCareAlarmScheduler.cancelAlarmsForSchedule(
                getApplication(),
                existing.id,
                existing.patientId,
                existing
            )
            existing.copy(
                medicineName = draft.medicineName.trim(),
                strength = draft.strength.trim(),
                dosage = draft.dosage.trim(),
                form = draft.form,
                compartment = draft.compartment,
                timeLabel = normalizedTimes.first(),
                times = normalizedTimes,
                startDate = draft.startDate.trim(),
                endDate = if (draft.isOngoing) null else draft.endDate?.trim(),
                isOngoing = draft.isOngoing,
                scheduleType = draft.scheduleType,
                weekdays = draft.weekdays,
                customIntervalDays = draft.customIntervalDays.coerceAtLeast(1),
                foodInstruction = draft.foodInstruction,
                customFoodInstruction = cleanCustomFood,
                reminderRepeatMinutes = draft.reminderRepeatMinutes,
                additionalInstructions = draft.additionalInstructions.trim(),
                prescriptionRef = existing.prescriptionRef.copy(
                    prescriptionCode = draft.prescriptionCode.trim().ifBlank { existing.prescriptionRef.prescriptionCode },
                    prescribingDoctor = draft.prescribingDoctor.trim().ifBlank { existing.prescriptionRef.prescribingDoctor }
                ),
                medicineImageUri = draft.medicineImageUri,
                visualStyle = draft.visualStyle
            )
        } else {
            MedicationSchedule(
                id = "sched-${System.currentTimeMillis()}",
                patientId = activePat.id,
                medicineName = draft.medicineName.trim(),
                strength = draft.strength.trim(),
                dosage = draft.dosage.trim(),
                form = draft.form,
                compartment = draft.compartment,
                timeLabel = normalizedTimes.first(),
                times = normalizedTimes,
                startDate = draft.startDate.trim(),
                endDate = if (draft.isOngoing) null else draft.endDate?.trim(),
                isOngoing = draft.isOngoing,
                scheduleType = draft.scheduleType,
                weekdays = draft.weekdays,
                customIntervalDays = draft.customIntervalDays.coerceAtLeast(1),
                foodInstruction = draft.foodInstruction,
                customFoodInstruction = cleanCustomFood,
                reminderRepeatMinutes = draft.reminderRepeatMinutes,
                additionalInstructions = draft.additionalInstructions.trim(),
                prescriptionRef = VerifiedPrescription(
                    id = "rx-${System.currentTimeMillis()}",
                    prescriptionCode = draft.prescriptionCode.trim().ifBlank { "RX-LOCAL" },
                    prescribingDoctor = draft.prescribingDoctor.trim().ifBlank { "Primary Physician" },
                    clinicName = "Local Prescription",
                    verifiedDate = MediCareProgressEngine.getTodayDateKey(),
                    clinicalInstructions = cleanCustomFood.ifBlank { strings.foodNote(draft.foodInstruction) }
                ),
                medicineImageUri = draft.medicineImageUri,
                visualStyle = draft.visualStyle,
                isActive = true
            )
        }

        val updatedSchedules = if (existing != null) {
            state.schedules.map { if (it.id == schedule.id) schedule else it }
        } else {
            state.schedules + schedule
        }
        val statusMsg = if (existing != null) {
            String.format(strings.msgUpdatedMedicineTemplate, schedule.medicineName, activePat.fullName)
        } else {
            String.format(strings.msgAddedMedicineTemplate, schedule.medicineName, activePat.fullName, strings.boxWord, schedule.compartment.code)
        }

        val next = state.copy(
            schedules = updatedSchedules,
            editingScheduleId = null,
            formValidationError = null,
            statusMessage = statusMsg
        )
        _uiState.value = next
        viewModelScope.launch {
            localStore.upsertSchedule(schedule)
            MediCareAlarmScheduler.syncFromStoreSuspend(getApplication())
        }
        return true
    }

    fun deleteMedicineSchedule(scheduleId: String): Boolean {
        val state = _uiState.value
        val strings = stringsFor(state.preferredLanguage)
        if (!state.isManagementUnlocked) {
            _uiState.update { it.copy(statusMessage = strings.unlockManagementTitle) }
            return false
        }
        val target = state.schedules.find { it.id == scheduleId } ?: return false
        val pat = state.familyPatients.find { it.id == target.patientId }

        MediCareAlarmScheduler.cancelAlarmsForSchedule(
            getApplication(),
            target.id,
            target.patientId,
            target
        )
        val updatedSchedule = target.copy(isActive = false)
        val next = state.copy(
            schedules = state.schedules.map { if (it.id == scheduleId) updatedSchedule else it },
            activeReminderScheduleId = if (state.activeReminderScheduleId == scheduleId) null else state.activeReminderScheduleId,
            activeReminderSlotTime = if (state.activeReminderScheduleId == scheduleId) null else state.activeReminderSlotTime,
            statusMessage = String.format(
                strings.msgDeletedMedicineTemplate,
                target.medicineName,
                pat?.fullName ?: ""
            )
        )
        _uiState.value = next
        viewModelScope.launch {
            localStore.upsertSchedule(updatedSchedule)
            MediCareAlarmScheduler.syncFromStoreSuspend(getApplication())
        }
        return true
    }

    fun confirmDoseTaken(scheduleId: String, slotTime: String? = null) {
        val todayKey = MediCareProgressEngine.getTodayDateKey()
        val nowMins = MediCareProgressEngine.getCurrentTimeMinutes()
        val state = _uiState.value
        val pat = state.activePatient ?: return
        val strings = stringsFor(state.preferredLanguage)
        val target = state.schedules.find { it.id == scheduleId && it.patientId == pat.id && it.isActive } ?: return

        val resolvedSlot = MediCareProgressEngine.normalizeTimeLabel(
            slotTime ?: state.activeReminderSlotTime ?: target.times.firstOrNull() ?: target.timeLabel
        )
        val instanceKey = MediCareProgressEngine.buildInstanceKey(target.id, todayKey, resolvedSlot)
        if (state.doseLogs[instanceKey]?.status == DoseStatus.TAKEN) {
            _uiState.update {
                it.copy(statusMessage = String.format(strings.msgAlreadyConfirmedTakenTemplate, target.medicineName))
            }
            return
        }

        MediCareAlarmScheduler.cancelRepeatReminder(getApplication(), target.id, target.patientId, resolvedSlot)
        val notificationManager = getApplication<Application>().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(MediCareAlarmScheduler.notificationIdFor(target.id, resolvedSlot))

        val nowLabel = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        val logRecord = DoseConfirmationRecord(
            instanceKey = instanceKey,
            scheduleId = target.id,
            patientId = target.patientId,
            dateKey = todayKey,
            timeLabel = resolvedSlot,
            status = DoseStatus.TAKEN,
            updatedAt = nowLabel,
            confirmedByPatientId = target.patientId
        )
        val updatedSchedule = target.copy(
            status = DoseStatus.TAKEN,
            remainingUnits = (target.remainingUnits - 1).coerceAtLeast(0),
            lastConfirmedAt = nowLabel
        )
        val historyItem = MedicineHistoryEntry(
            id = "hist-${System.currentTimeMillis()}",
            patientId = target.patientId,
            scheduleId = target.id,
            medicineName = listOf(target.medicineName, target.strength).filter { it.isNotBlank() }.joinToString(" "),
            dosage = target.dosage,
            compartment = target.compartment,
            foodInstruction = target.foodInstruction,
            scheduledTime = resolvedSlot,
            actionTime = nowLabel,
            status = DoseStatus.TAKEN,
            confirmedBy = String.format(strings.historyConfirmedByTemplate, pat.fullName)
        )

        val updatedDoseLogs = state.doseLogs + (instanceKey to logRecord)
        val updatedSchedules = state.schedules.map { if (it.id == target.id) updatedSchedule else it }
        val next = state.copy(
            schedules = updatedSchedules,
            doseLogs = updatedDoseLogs,
            todayDateKey = todayKey,
            currentTimeMinutes = nowMins,
            historyEntries = listOf(historyItem) + state.historyEntries,
            statusMessage = String.format(strings.msgRecordedTakenTemplate, target.medicineName)
        )
        _uiState.value = next
        viewModelScope.launch {
            localStore.upsertDoseLog(logRecord)
            localStore.upsertSchedule(updatedSchedule)
            localStore.insertHistoryEntry(historyItem)
            MediCareAlarmScheduler.syncFromStoreSuspend(getApplication())
        }
    }

    fun snoozeDose(scheduleId: String, slotTime: String? = null) {
        val todayKey = MediCareProgressEngine.getTodayDateKey()
        val nowMins = MediCareProgressEngine.getCurrentTimeMinutes()
        val state = _uiState.value
        val pat = state.activePatient ?: return
        val strings = stringsFor(state.preferredLanguage)
        val target = state.schedules.find { it.id == scheduleId && it.patientId == pat.id && it.isActive } ?: return

        val resolvedSlot = MediCareProgressEngine.normalizeTimeLabel(
            slotTime ?: state.activeReminderSlotTime ?: target.times.firstOrNull() ?: target.timeLabel
        )
        val instanceKey = MediCareProgressEngine.buildInstanceKey(target.id, todayKey, resolvedSlot)
        if (state.doseLogs[instanceKey]?.status == DoseStatus.TAKEN) {
            _uiState.update {
                it.copy(statusMessage = String.format(strings.msgAlreadyConfirmedTakenTemplate, target.medicineName))
            }
            return
        }

        val nowLabel = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        val logRecord = DoseConfirmationRecord(
            instanceKey = instanceKey,
            scheduleId = target.id,
            patientId = target.patientId,
            dateKey = todayKey,
            timeLabel = resolvedSlot,
            status = DoseStatus.SNOOZED,
            updatedAt = nowLabel,
            confirmedByPatientId = target.patientId
        )
        val updatedSchedule = target.copy(status = DoseStatus.SNOOZED)
        val historyItem = MedicineHistoryEntry(
            id = "hist-${System.currentTimeMillis()}",
            patientId = target.patientId,
            scheduleId = target.id,
            medicineName = listOf(target.medicineName, target.strength).filter { it.isNotBlank() }.joinToString(" "),
            dosage = target.dosage,
            compartment = target.compartment,
            foodInstruction = target.foodInstruction,
            scheduledTime = resolvedSlot,
            actionTime = nowLabel,
            status = DoseStatus.SNOOZED,
            confirmedBy = String.format(strings.historySnoozedByTemplate, pat.fullName)
        )

        val delayMins = if (target.reminderRepeatMinutes > 0) target.reminderRepeatMinutes else 15
        MediCareAlarmScheduler.scheduleSnoozeReminder(
            context = getApplication(),
            scheduleId = target.id,
            patientId = target.patientId,
            delayMinutes = delayMins,
            slotTime = resolvedSlot
        )

        val next = state.copy(
            schedules = state.schedules.map { if (it.id == target.id) updatedSchedule else it },
            doseLogs = state.doseLogs + (instanceKey to logRecord),
            todayDateKey = todayKey,
            currentTimeMinutes = nowMins,
            historyEntries = listOf(historyItem) + state.historyEntries,
            statusMessage = strings.msgRemindLater
        )
        _uiState.value = next
        viewModelScope.launch {
            localStore.upsertDoseLog(logRecord)
            localStore.upsertSchedule(updatedSchedule)
            localStore.insertHistoryEntry(historyItem)
        }
    }

    fun requestHelpForDose(scheduleId: String, reason: String, slotTime: String? = null) {
        val todayKey = MediCareProgressEngine.getTodayDateKey()
        val state = _uiState.value
        val pat = state.activePatient ?: return
        val strings = stringsFor(state.preferredLanguage)
        val target = state.schedules.find { it.id == scheduleId && it.patientId == pat.id && it.isActive } ?: return

        val resolvedSlot = MediCareProgressEngine.normalizeTimeLabel(
            slotTime ?: state.activeReminderSlotTime ?: target.times.firstOrNull() ?: target.timeLabel
        )
        val instanceKey = MediCareProgressEngine.buildInstanceKey(target.id, todayKey, resolvedSlot)
        val nowLabel = SimpleDateFormat("hh:mm a", Locale.US).format(Date())

        val logRecord = DoseConfirmationRecord(
            instanceKey = instanceKey,
            scheduleId = target.id,
            patientId = target.patientId,
            dateKey = todayKey,
            timeLabel = resolvedSlot,
            status = DoseStatus.HELP_REQUESTED,
            updatedAt = nowLabel,
            confirmedByPatientId = target.patientId
        )
        val historyItem = MedicineHistoryEntry(
            id = "hist-${System.currentTimeMillis()}",
            patientId = target.patientId,
            scheduleId = target.id,
            medicineName = listOf(target.medicineName, target.strength).filter { it.isNotBlank() }.joinToString(" "),
            dosage = target.dosage,
            compartment = target.compartment,
            foodInstruction = target.foodInstruction,
            scheduledTime = resolvedSlot,
            actionTime = nowLabel,
            status = DoseStatus.HELP_REQUESTED,
            confirmedBy = String.format(strings.historyHelpByTemplate, reason)
        )

        val next = state.copy(
            doseLogs = state.doseLogs + (instanceKey to logRecord),
            historyEntries = listOf(historyItem) + state.historyEntries,
            statusMessage = String.format(strings.msgHelpRequestedTemplate, pat.fullName)
        )
        _uiState.value = next
        viewModelScope.launch {
            localStore.upsertDoseLog(logRecord)
            localStore.insertHistoryEntry(historyItem)
        }
    }

    fun addCapturedPrescription(title: String, doctorName: String, imageUri: String? = null) {
        val state = _uiState.value
        val pat = state.activePatient ?: return
        val strings = stringsFor(state.preferredLanguage)
        if (!state.isManagementUnlocked) {
            _uiState.update { it.copy(statusMessage = strings.unlockManagementTitle) }
            return
        }
        val entry = CapturedPrescription(
            id = "cap-${System.currentTimeMillis()}",
            patientId = pat.id,
            title = title.ifBlank { "Verified Prescription" },
            doctorName = doctorName.ifBlank { "Doctor" },
            imageUri = imageUri,
            capturedAt = MediCareProgressEngine.getTodayDateKey()
        )
        _uiState.update { it.copy(capturedPrescriptions = listOf(entry) + it.capturedPrescriptions) }
        viewModelScope.launch { localStore.insertPrescription(entry) }
    }

    fun toggleLargeTextMode() {
        _uiState.update { state ->
            val next = state.copy(largeTextMode = !state.largeTextMode)
            viewModelScope.launch { localStore.savePreferences(next) }
            next
        }
    }

    fun toggleVoiceReminders() {
        _uiState.update { state ->
            val next = state.copy(voiceRemindersEnabled = !state.voiceRemindersEnabled)
            viewModelScope.launch { localStore.savePreferences(next) }
            next
        }
    }

    fun toggleBackgroundReminders() {
        _uiState.update { state ->
            val next = state.copy(backgroundRemindersEnabled = !state.backgroundRemindersEnabled)
            viewModelScope.launch {
                localStore.savePreferences(next)
                MediCareAlarmScheduler.syncFromStoreSuspend(getApplication())
            }
            next
        }
    }

    fun toggleHideMedicineNames() {
        _uiState.update { state ->
            val next = state.copy(hideMedicineNames = !state.hideMedicineNames)
            viewModelScope.launch { localStore.savePreferences(next) }
            next
        }
    }

    fun scheduleTestBackgroundReminder() {
        val state = _uiState.value
        val strings = stringsFor(state.preferredLanguage)
        val instance = state.activeReminderInstance ?: state.todayDoseInstances.firstOrNull()
        val sched = instance?.schedule ?: state.activeSchedules.firstOrNull()
        if (sched == null) {
            _uiState.update { it.copy(statusMessage = strings.noScheduleTodaySubtitle) }
            return
        }
        val slot = instance?.timeLabel ?: sched.times.firstOrNull() ?: sched.timeLabel
        MediCareAlarmScheduler.scheduleTestReminderIn5Seconds(
            context = getApplication(),
            scheduleId = sched.id,
            patientId = sched.patientId,
            slotTime = slot
        )
        _uiState.update { it.copy(statusMessage = strings.msgTestReminderSet) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    private fun validationErrorMessage(strings: AppStrings, error: ScheduleValidationError): String = when (error) {
        ScheduleValidationError.MISSING_NAME -> strings.errMissingName
        ScheduleValidationError.MISSING_STRENGTH -> strings.errMissingStrength
        ScheduleValidationError.MISSING_DOSAGE -> strings.errMissingDosage
        ScheduleValidationError.INVALID_START_DATE -> strings.errInvalidStartDate
        ScheduleValidationError.INVALID_END_DATE -> strings.errInvalidEndDate
        ScheduleValidationError.MISSING_WEEKDAYS -> strings.errMissingWeekdays
        ScheduleValidationError.INVALID_INTERVAL -> strings.errInvalidInterval
        ScheduleValidationError.INVALID_TIMES -> strings.errInvalidTimes
        ScheduleValidationError.DUPLICATE_TIME_IN_FORM -> strings.errDuplicateTimeInForm
        ScheduleValidationError.MISSING_CUSTOM_FOOD_INSTRUCTION -> strings.errMissingCustomFood
        ScheduleValidationError.DUPLICATE_PATIENT_SCHEDULE -> strings.errDuplicateSchedule
    }
}
