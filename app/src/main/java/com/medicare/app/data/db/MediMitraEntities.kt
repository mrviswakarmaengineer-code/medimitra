package com.medicare.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.medicare.app.model.BloodGroup
import com.medicare.app.model.BoxCompartment
import com.medicare.app.model.CapturedPrescription
import com.medicare.app.model.DoseConfirmationRecord
import com.medicare.app.model.DoseStatus
import com.medicare.app.model.FamilyPatient
import com.medicare.app.model.FoodInstruction
import com.medicare.app.model.Gender
import com.medicare.app.model.MedicationSchedule
import com.medicare.app.model.MedicineForm
import com.medicare.app.model.MedicineHistoryEntry
import com.medicare.app.model.MedicineVisualStyle
import com.medicare.app.model.ScheduleType
import com.medicare.app.model.VerifiedPrescription
import com.medicare.app.model.VoiceLanguage
import com.medicare.app.model.WeekdayCode

@Entity(tableName = "patients")
data class PatientEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val dateOfBirth: String,
    val age: Int,
    val genderName: String,
    val bloodGroupName: String,
    val emergencyContactName: String,
    val emergencyContactPhone: String,
    val preferredLanguageName: String,
    val photoUri: String?,
    val createdAtEpochMs: Long
) {
    fun toDomain(calculatedAge: Int = age): FamilyPatient = FamilyPatient(
        id = id,
        fullName = fullName,
        dateOfBirth = dateOfBirth,
        age = calculatedAge,
        gender = Gender.entries.firstOrNull { it.name == genderName } ?: Gender.OTHER,
        bloodGroup = BloodGroup.entries.firstOrNull { it.name == bloodGroupName } ?: BloodGroup.UNSPECIFIED,
        emergencyContactName = emergencyContactName,
        emergencyContactPhone = emergencyContactPhone,
        preferredLanguage = VoiceLanguage.entries.firstOrNull { it.name == preferredLanguageName } ?: VoiceLanguage.ENGLISH,
        photoUri = photoUri,
        createdAtEpochMs = createdAtEpochMs
    )

    companion object {
        fun fromDomain(p: FamilyPatient): PatientEntity = PatientEntity(
            id = p.id,
            fullName = p.fullName,
            dateOfBirth = p.dateOfBirth,
            age = p.age,
            genderName = p.gender.name,
            bloodGroupName = p.bloodGroup.name,
            emergencyContactName = p.emergencyContactName,
            emergencyContactPhone = p.emergencyContactPhone,
            preferredLanguageName = p.preferredLanguage.name,
            photoUri = p.photoUri,
            createdAtEpochMs = p.createdAtEpochMs
        )
    }
}

@Entity(tableName = "medicine_schedules")
data class MedicineScheduleEntity(
    @PrimaryKey val id: String,
    val patientId: String,
    val medicineName: String,
    val strength: String,
    val dosage: String,
    val formName: String,
    val compartmentName: String,
    val timeLabel: String,
    val timesJson: String,
    val startDate: String,
    val endDate: String?,
    val isOngoing: Boolean,
    val scheduleTypeName: String,
    val weekdaysJson: String,
    val customIntervalDays: Int,
    val foodInstructionName: String,
    val customFoodInstruction: String,
    val reminderRepeatMinutes: Int,
    val additionalInstructions: String,
    val rxId: String,
    val rxCode: String,
    val rxDoctor: String,
    val rxClinic: String,
    val rxVerifiedDate: String,
    val rxInstructions: String,
    val remainingUnits: Int,
    val statusName: String,
    val lastConfirmedAt: String?,
    val medicineImageUri: String?,
    val visualStyleName: String,
    val isActive: Boolean
) {
    fun toDomain(): MedicationSchedule = MedicationSchedule(
        id = id,
        patientId = patientId,
        medicineName = medicineName,
        strength = strength,
        dosage = dosage,
        form = MedicineForm.entries.firstOrNull { it.name == formName } ?: MedicineForm.TABLET,
        compartment = BoxCompartment.entries.firstOrNull { it.name == compartmentName } ?: BoxCompartment.A,
        timeLabel = timeLabel,
        times = MediMitraTypeConverters.decodeStringList(timesJson).ifEmpty { listOf(timeLabel) },
        startDate = startDate,
        endDate = endDate,
        isOngoing = isOngoing,
        scheduleType = ScheduleType.entries.firstOrNull { it.name == scheduleTypeName } ?: ScheduleType.EVERY_DAY,
        weekdays = MediMitraTypeConverters.decodeWeekdays(weekdaysJson).ifEmpty { WeekdayCode.entries },
        customIntervalDays = customIntervalDays,
        foodInstruction = FoodInstruction.entries.firstOrNull { it.name == foodInstructionName } ?: FoodInstruction.AFTER_FOOD,
        customFoodInstruction = customFoodInstruction,
        reminderRepeatMinutes = reminderRepeatMinutes,
        additionalInstructions = additionalInstructions,
        prescriptionRef = VerifiedPrescription(
            id = rxId,
            prescriptionCode = rxCode,
            prescribingDoctor = rxDoctor,
            clinicName = rxClinic,
            verifiedDate = rxVerifiedDate,
            clinicalInstructions = rxInstructions
        ),
        remainingUnits = remainingUnits,
        status = DoseStatus.entries.firstOrNull { it.name == statusName } ?: DoseStatus.UPCOMING,
        lastConfirmedAt = lastConfirmedAt,
        medicineImageUri = medicineImageUri,
        visualStyle = MedicineVisualStyle.entries.firstOrNull { it.name == visualStyleName } ?: MedicineVisualStyle.WHITE_STRIP,
        isActive = isActive
    )

    companion object {
        fun fromDomain(s: MedicationSchedule): MedicineScheduleEntity = MedicineScheduleEntity(
            id = s.id,
            patientId = s.patientId,
            medicineName = s.medicineName,
            strength = s.strength,
            dosage = s.dosage,
            formName = s.form.name,
            compartmentName = s.compartment.name,
            timeLabel = s.timeLabel,
            timesJson = MediMitraTypeConverters.encodeStringList(s.times),
            startDate = s.startDate,
            endDate = s.endDate,
            isOngoing = s.isOngoing,
            scheduleTypeName = s.scheduleType.name,
            weekdaysJson = MediMitraTypeConverters.encodeWeekdays(s.weekdays),
            customIntervalDays = s.customIntervalDays,
            foodInstructionName = s.foodInstruction.name,
            customFoodInstruction = s.customFoodInstruction,
            reminderRepeatMinutes = s.reminderRepeatMinutes,
            additionalInstructions = s.additionalInstructions,
            rxId = s.prescriptionRef.id,
            rxCode = s.prescriptionRef.prescriptionCode,
            rxDoctor = s.prescriptionRef.prescribingDoctor,
            rxClinic = s.prescriptionRef.clinicName,
            rxVerifiedDate = s.prescriptionRef.verifiedDate,
            rxInstructions = s.prescriptionRef.clinicalInstructions,
            remainingUnits = s.remainingUnits,
            statusName = s.status.name,
            lastConfirmedAt = s.lastConfirmedAt,
            medicineImageUri = s.medicineImageUri,
            visualStyleName = s.visualStyle.name,
            isActive = s.isActive
        )
    }
}

@Entity(tableName = "dose_logs")
data class DoseLogEntity(
    @PrimaryKey val instanceKey: String,
    val scheduleId: String,
    val patientId: String,
    val dateKey: String,
    val timeLabel: String,
    val statusName: String,
    val updatedAt: String,
    val confirmedByPatientId: String
) {
    fun toDomain(): DoseConfirmationRecord = DoseConfirmationRecord(
        instanceKey = instanceKey,
        scheduleId = scheduleId,
        patientId = patientId,
        dateKey = dateKey,
        timeLabel = timeLabel,
        status = DoseStatus.entries.firstOrNull { it.name == statusName } ?: DoseStatus.UPCOMING,
        updatedAt = updatedAt,
        confirmedByPatientId = confirmedByPatientId
    )

    companion object {
        fun fromDomain(r: DoseConfirmationRecord): DoseLogEntity = DoseLogEntity(
            instanceKey = r.instanceKey,
            scheduleId = r.scheduleId,
            patientId = r.patientId,
            dateKey = r.dateKey,
            timeLabel = r.timeLabel,
            statusName = r.status.name,
            updatedAt = r.updatedAt,
            confirmedByPatientId = r.confirmedByPatientId
        )
    }
}

@Entity(tableName = "dose_history")
data class DoseHistoryEntity(
    @PrimaryKey val id: String,
    val patientId: String,
    val scheduleId: String,
    val medicineName: String,
    val dosage: String,
    val compartmentName: String,
    val foodInstructionName: String,
    val scheduledTime: String,
    val actionTime: String,
    val statusName: String,
    val confirmedBy: String,
    val createdAtEpochMs: Long = System.currentTimeMillis()
) {
    fun toDomain(): MedicineHistoryEntry = MedicineHistoryEntry(
        id = id,
        patientId = patientId,
        scheduleId = scheduleId,
        medicineName = medicineName,
        dosage = dosage,
        compartment = BoxCompartment.entries.firstOrNull { it.name == compartmentName } ?: BoxCompartment.A,
        foodInstruction = FoodInstruction.entries.firstOrNull { it.name == foodInstructionName } ?: FoodInstruction.AFTER_FOOD,
        scheduledTime = scheduledTime,
        actionTime = actionTime,
        status = DoseStatus.entries.firstOrNull { it.name == statusName } ?: DoseStatus.TAKEN,
        confirmedBy = confirmedBy
    )

    companion object {
        fun fromDomain(e: MedicineHistoryEntry, createdAtEpochMs: Long = System.currentTimeMillis()): DoseHistoryEntity =
            DoseHistoryEntity(
                id = e.id,
                patientId = e.patientId,
                scheduleId = e.scheduleId,
                medicineName = e.medicineName,
                dosage = e.dosage,
                compartmentName = e.compartment.name,
                foodInstructionName = e.foodInstruction.name,
                scheduledTime = e.scheduledTime,
                actionTime = e.actionTime,
                statusName = e.status.name,
                confirmedBy = e.confirmedBy,
                createdAtEpochMs = createdAtEpochMs
            )
    }
}

@Entity(tableName = "captured_prescriptions")
data class CapturedPrescriptionEntity(
    @PrimaryKey val id: String,
    val patientId: String,
    val title: String,
    val doctorName: String,
    val imageUri: String?,
    val capturedAt: String
) {
    fun toDomain(): CapturedPrescription = CapturedPrescription(
        id = id,
        patientId = patientId,
        title = title,
        doctorName = doctorName,
        imageUri = imageUri,
        capturedAt = capturedAt
    )

    companion object {
        fun fromDomain(p: CapturedPrescription): CapturedPrescriptionEntity = CapturedPrescriptionEntity(
            id = p.id,
            patientId = p.patientId,
            title = p.title,
            doctorName = p.doctorName,
            imageUri = p.imageUri,
            capturedAt = p.capturedAt
        )
    }
}

@Entity(tableName = "app_preferences")
data class AppPreferencesEntity(
    @PrimaryKey val id: Int = 1,
    val onboardingComplete: Boolean = false,
    val activePatientId: String? = null,
    val preferredLanguageName: String = VoiceLanguage.ENGLISH.name,
    val largeTextMode: Boolean = true,
    val voiceRemindersEnabled: Boolean = true,
    val backgroundRemindersEnabled: Boolean = true,
    val hideMedicineNames: Boolean = false
)
