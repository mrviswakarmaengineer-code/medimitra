package com.medicare.app.model

import androidx.compose.ui.graphics.Color
import com.medicare.app.data.MediCareProgressEngine

enum class VoiceLanguage(val displayName: String, val nativeLabel: String, val localeTag: String) {
    ENGLISH("English", "English", "en-US"),
    TELUGU("Telugu", "తెలుగు", "te-IN"),
    TAMIL("Tamil", "தமிழ்", "ta-IN"),
    KANNADA("Kannada", "ಕನ್ನಡ", "kn-IN")
}

enum class Gender(val label: String) {
    MALE("Male"),
    FEMALE("Female"),
    OTHER("Other")
}

enum class BloodGroup(val label: String) {
    UNSPECIFIED("Not Specified"),
    A_POS("A+"),
    A_NEG("A-"),
    B_POS("B+"),
    B_NEG("B-"),
    AB_POS("AB+"),
    AB_NEG("AB-"),
    O_POS("O+"),
    O_NEG("O-")
}

enum class BoxCompartment(
    val code: String,
    val title: String,
    val colorName: String,
    val timeWindow: String,
    val tintColor: Color,
    val surfaceColor: Color
) {
    A("A", "Morning", "Yellow", "06:00 AM – 11:30 AM", Color(0xFFB45309), Color(0xFFFEF3C7)),
    B("B", "Afternoon", "Pink", "12:00 PM – 04:30 PM", Color(0xFFBE185D), Color(0xFFFCE7F3)),
    C("C", "Evening", "Blue", "05:00 PM – 08:30 PM", Color(0xFF1D4ED8), Color(0xFFDBEAFE)),
    D("D", "Night", "Purple", "09:00 PM – 11:59 PM", Color(0xFF6D28D9), Color(0xFFEDE9FE))
}

enum class FoodInstruction(val label: String, val shortNote: String) {
    BEFORE_FOOD("Before Eating", "Take before food."),
    AFTER_FOOD("After Eating", "Take after eating."),
    WITH_FOOD("With Food", "Take while eating food."),
    EMPTY_STOMACH("Empty Stomach", "Take first, before breakfast."),
    NO_RESTRICTION("Any Time", "Take with or without food."),
    CUSTOM("Custom Doctor Instructions", "Follow custom doctor instructions.")
}

enum class MedicineForm(val label: String) {
    TABLET("Tablet"),
    CAPSULE("Capsule"),
    SYRUP("Syrup"),
    INJECTION("Injection"),
    DROPS("Drops"),
    INHALER("Inhaler"),
    OTHER("Other")
}

enum class ScheduleType {
    EVERY_DAY,
    SELECTED_WEEKDAYS,
    CUSTOM_INTERVAL
}

enum class WeekdayCode(val shortLabel: String, val isoIndex: Int) {
    MON("Mon", 1),
    TUE("Tue", 2),
    WED("Wed", 3),
    THU("Thu", 4),
    FRI("Fri", 5),
    SAT("Sat", 6),
    SUN("Sun", 7)
}

enum class DoseStatus(val label: String) {
    UPCOMING("Due Now"),
    TAKEN("Taken"),
    SNOOZED("Remind Later"),
    MISSED("Missed"),
    HELP_REQUESTED("Help Requested")
}

enum class CurrentMedicineStatus {
    DUE_NOW,
    OVERDUE,
    UPCOMING,
    ALL_COMPLETED,
    NO_SCHEDULE
}

enum class MedicineVisualStyle(val label: String) {
    WHITE_STRIP("White Tablet Strip"),
    PEACH_STRIP("Peach Round Strip"),
    OVAL_STRIP("Blue Oval Strip"),
    YELLOW_STRIP("Yellow Strip"),
    CALCIUM_BOTTLE("Supplement Bottle"),
    PINK_STRIP("Pink Tablet Strip"),
    CAPSULE_STRIP("Two-Tone Capsules")
}

data class FamilyPatient(
    val id: String,
    val fullName: String,
    val dateOfBirth: String = "",
    val age: Int = 0,
    val gender: Gender = Gender.OTHER,
    val bloodGroup: BloodGroup = BloodGroup.UNSPECIFIED,
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = "",
    val preferredLanguage: VoiceLanguage = VoiceLanguage.ENGLISH,
    val photoUri: String? = null,
    val createdAtEpochMs: Long = System.currentTimeMillis()
)

data class VerifiedPrescription(
    val id: String,
    val prescriptionCode: String,
    val prescribingDoctor: String,
    val clinicName: String,
    val verifiedDate: String,
    val clinicalInstructions: String
)

data class CapturedPrescription(
    val id: String,
    val patientId: String,
    val title: String,
    val doctorName: String,
    val imageUri: String? = null,
    val capturedAt: String
)

data class MedicationSchedule(
    val id: String,
    val patientId: String,
    val medicineName: String,
    val strength: String = "",
    val dosage: String,
    val form: MedicineForm = MedicineForm.TABLET,
    val compartment: BoxCompartment,
    val timeLabel: String,
    val times: List<String> = listOf(timeLabel),
    val startDate: String = "2026-01-01",
    val endDate: String? = null,
    val isOngoing: Boolean = true,
    val scheduleType: ScheduleType = ScheduleType.EVERY_DAY,
    val weekdays: List<WeekdayCode> = WeekdayCode.entries,
    val customIntervalDays: Int = 1,
    val foodInstruction: FoodInstruction,
    val customFoodInstruction: String = "",
    val reminderRepeatMinutes: Int = 15,
    val additionalInstructions: String = "",
    val prescriptionRef: VerifiedPrescription,
    val remainingUnits: Int = 14,
    val status: DoseStatus = DoseStatus.UPCOMING,
    val lastConfirmedAt: String? = null,
    val medicineImageUri: String? = null,
    val visualStyle: MedicineVisualStyle = MedicineVisualStyle.WHITE_STRIP,
    val isActive: Boolean = true
)

data class DoseConfirmationRecord(
    val instanceKey: String,
    val scheduleId: String,
    val patientId: String,
    val dateKey: String,
    val timeLabel: String,
    val status: DoseStatus,
    val updatedAt: String,
    val confirmedByPatientId: String
)

data class DailyDoseInstance(
    val instanceKey: String,
    val scheduleId: String,
    val patientId: String,
    val dateKey: String,
    val medicineName: String,
    val strength: String,
    val dosage: String,
    val form: MedicineForm,
    val compartment: BoxCompartment,
    val timeLabel: String,
    val timeMinutes: Int,
    val foodInstruction: FoodInstruction,
    val customFoodInstruction: String,
    val additionalInstructions: String,
    val medicineImageUri: String?,
    val visualStyle: MedicineVisualStyle,
    val status: DoseStatus,
    val schedule: MedicationSchedule
)

data class CurrentMedicineResolution(
    val status: CurrentMedicineStatus,
    val activeDoses: List<DailyDoseInstance> = emptyList(),
    val scheduledTimeLabel: String = "",
    val nextUpcomingTimeLabel: String = ""
)

data class BoxProgressCount(
    val compartment: BoxCompartment,
    val completed: Int,
    val total: Int
)

data class DailyProgressSummary(
    val completed: Int,
    val total: Int
)

data class MedicineHistoryEntry(
    val id: String,
    val patientId: String,
    val scheduleId: String,
    val medicineName: String,
    val dosage: String,
    val compartment: BoxCompartment,
    val foodInstruction: FoodInstruction,
    val scheduledTime: String,
    val actionTime: String,
    val status: DoseStatus,
    val confirmedBy: String
)

data class MediCareUiState(
    val isLoaded: Boolean = false,
    val onboardingComplete: Boolean = false,
    val pinConfigured: Boolean = false,
    val isManagementUnlocked: Boolean = false,
    val securityQuestionIndex: Int = 0,
    val familyPatients: List<FamilyPatient> = emptyList(),
    val activePatientId: String? = null,
    val schedules: List<MedicationSchedule> = emptyList(),
    val doseLogs: Map<String, DoseConfirmationRecord> = emptyMap(),
    val todayDateKey: String = MediCareProgressEngine.getTodayDateKey(),
    val currentTimeMinutes: Int = MediCareProgressEngine.getCurrentTimeMinutes(),
    val capturedPrescriptions: List<CapturedPrescription> = emptyList(),
    val historyEntries: List<MedicineHistoryEntry> = emptyList(),
    val preferredLanguage: VoiceLanguage = VoiceLanguage.ENGLISH,
    val largeTextMode: Boolean = true,
    val voiceRemindersEnabled: Boolean = true,
    val backgroundRemindersEnabled: Boolean = true,
    val hideMedicineNames: Boolean = false,
    val selectedCompartment: BoxCompartment? = null,
    val activeReminderScheduleId: String? = null,
    val activeReminderSlotTime: String? = null,
    val editingScheduleId: String? = null,
    val selectedFoodInstructionDraft: FoodInstruction = FoodInstruction.AFTER_FOOD,
    val pendingCustomFoodInstruction: String = "",
    val formValidationError: String? = null,
    val statusMessage: String? = null
) {
    val activePatient: FamilyPatient?
        get() = familyPatients.firstOrNull { it.id == activePatientId } ?: familyPatients.firstOrNull()

    val hasAnyPatients: Boolean
        get() = familyPatients.isNotEmpty()

    val activeSchedules: List<MedicationSchedule>
        get() {
            val patId = activePatient?.id ?: return emptyList()
            return schedules.filter { it.patientId == patId && it.isActive }
        }

    val todayDoseInstances: List<DailyDoseInstance>
        get() {
            val patId = activePatient?.id ?: return emptyList()
            return MediCareProgressEngine.buildDailyInstances(
                schedules = schedules,
                doseLogs = doseLogs,
                patientId = patId,
                dateKey = todayDateKey
            )
        }

    val currentMedicineResolution: CurrentMedicineResolution
        get() = MediCareProgressEngine.resolveCurrentMedicines(
            instances = todayDoseInstances,
            nowMinutes = currentTimeMinutes
        )

    val boxProgressMap: Map<BoxCompartment, BoxProgressCount>
        get() = MediCareProgressEngine.computeBoxProgress(todayDoseInstances)

    val todayProgress: DailyProgressSummary
        get() = MediCareProgressEngine.computeDailySummary(todayDoseInstances)

    fun progressForPatient(patientId: String): DailyProgressSummary {
        val patInstances = MediCareProgressEngine.buildDailyInstances(
            schedules = schedules,
            doseLogs = doseLogs,
            patientId = patientId,
            dateKey = todayDateKey
        )
        return MediCareProgressEngine.computeDailySummary(patInstances)
    }

    val activeHistoryEntries: List<MedicineHistoryEntry>
        get() {
            val patId = activePatient?.id ?: return emptyList()
            return historyEntries.filter { it.patientId == patId }
        }

    val editingSchedule: MedicationSchedule?
        get() = editingScheduleId?.let { id -> activeSchedules.find { it.id == id } }

    val activeReminderInstance: DailyDoseInstance?
        get() {
            val targetId = activeReminderScheduleId
            val targetSlot = activeReminderSlotTime?.let { MediCareProgressEngine.normalizeTimeLabel(it) }
            if (targetId != null) {
                if (!targetSlot.isNullOrBlank()) {
                    todayDoseInstances.find { it.scheduleId == targetId && it.timeLabel == targetSlot }?.let {
                        return it
                    }
                }
                todayDoseInstances.find { it.scheduleId == targetId }?.let { return it }
            }
            return currentMedicineResolution.activeDoses.firstOrNull()
                ?: todayDoseInstances.firstOrNull { it.status != DoseStatus.TAKEN }
                ?: todayDoseInstances.firstOrNull()
        }

    val activeReminderSchedule: MedicationSchedule?
        get() = activeReminderInstance?.schedule
            ?: activeSchedules.find { it.id == activeReminderScheduleId }
            ?: activeSchedules.firstOrNull()
}
