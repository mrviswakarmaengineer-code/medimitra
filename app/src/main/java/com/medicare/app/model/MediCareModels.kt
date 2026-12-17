package com.medicare.app.model

enum class UserRole(
    val displayName: String,
    val subtitle: String
) {
    PATIENT(
        displayName = "Patient",
        subtitle = "Simple pictures, medicine photos & spoken reminders"
    ),
    CAREGIVER(
        displayName = "Family Caregiver",
        subtitle = "Upload medicine photos, verified schedules & monitor confirmations"
    )
}

enum class BoxCompartment(
    val code: String,
    val colorLabel: String,
    val timeOfDay: String,
    val title: String,
    val slotDescription: String
) {
    A("A", "Yellow", "Morning", "Yellow · Morning", "Sunrise · Box A"),
    B("B", "Pink", "Afternoon", "Pink · Afternoon", "Afternoon Sun · Box B"),
    C("C", "Blue", "Evening", "Blue · Evening", "Sunset · Box C"),
    D("D", "Purple", "Night", "Purple · Night", "Moon & Stars · Box D")
}

enum class FoodInstruction(
    val label: String,
    val shortNote: String
) {
    BEFORE_FOOD("Before Eating", "Take before food"),
    AFTER_FOOD("After Eating", "Take after eating"),
    WITH_FOOD("With Food", "Take while eating food"),
    EMPTY_STOMACH("Empty Stomach", "Take first, before breakfast"),
    NO_RESTRICTION("Any Time", "Take with or without food")
}

enum class VoiceLanguage(
    val displayName: String,
    val nativeLabel: String,
    val localeTag: String
) {
    ENGLISH("English", "English", "en-US"),
    TELUGU("Telugu", "తెలుగు", "te-IN"),
    TAMIL("Tamil", "தமிழ்", "ta-IN"),
    KANNADA("Kannada", "ಕನ್ನಡ", "kn-IN")
}

enum class DoseStatus(val label: String) {
    UPCOMING("Due Now"),
    TAKEN("Taken"),
    SNOOZED("Remind Later"),
    MISSED("Missed"),
    HELP_REQUESTED("Help Needed")
}

enum class MedicineVisualStyle(val label: String) {
    WHITE_STRIP("White Blister Strip"),
    PEACH_STRIP("Peach Tablet Strip"),
    OVAL_STRIP("Blue Oval Strip"),
    YELLOW_STRIP("Yellow Tablet Strip"),
    CALCIUM_BOTTLE("Supplement Bottle"),
    PINK_STRIP("Pink Tablet Strip"),
    CAPSULE_STRIP("Purple Capsule Strip")
}

data class VerifiedPrescription(
    val id: String,
    val prescriptionCode: String,
    val prescribingDoctor: String,
    val clinicName: String,
    val verifiedDate: String,
    val clinicalInstructions: String
)

data class MedicationSchedule(
    val id: String,
    val patientId: String = "pat-1",
    val medicineName: String,
    val dosage: String,
    val compartment: BoxCompartment,
    val timeLabel: String,
    val foodInstruction: FoodInstruction,
    val prescriptionRef: VerifiedPrescription,
    val remainingUnits: Int,
    val status: DoseStatus = DoseStatus.UPCOMING,
    val lastConfirmedAt: String? = null,
    val isActive: Boolean = true,
    val medicineImageUri: String? = null,
    val visualStyle: MedicineVisualStyle = MedicineVisualStyle.WHITE_STRIP
)

data class MedicineHistoryEntry(
    val id: String,
    val patientId: String = "pat-1",
    val medicineName: String,
    val dosage: String,
    val compartment: BoxCompartment,
    val foodInstruction: FoodInstruction,
    val scheduledTime: String,
    val actionTime: String,
    val status: DoseStatus,
    val confirmedBy: String
)

enum class AlertSeverity(val label: String) {
    HIGH("Need Help / Missed"),
    MEDIUM("Low Box Count"),
    INFO("Confirmation")
}

data class CaregiverAlert(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: String,
    val severity: AlertSeverity,
    val isAcknowledged: Boolean = false
)

enum class Gender(val label: String) {
    MALE("Male"),
    FEMALE("Female"),
    OTHER("Other")
}

data class CapturedPrescription(
    val id: String,
    val patientId: String = "pat-1",
    val title: String,
    val doctorName: String,
    val capturedAt: String,
    val imageUri: String? = null,
    val hasCapturedImage: Boolean = true
)

data class FamilyPatient(
    val id: String,
    val fullName: String,
    val age: Int,
    val gender: Gender,
    val relation: String,
    val bloodGroup: String = "O+",
    val phone: String = "+1 (555) 234-8910"
)

data class UserProfile(
    val id: String,
    val fullName: String,
    val age: Int,
    val gender: Gender,
    val relationshipOrAge: String,
    val phone: String,
    val bloodGroup: String,
    val role: UserRole,
    val preferredLanguage: VoiceLanguage,
    val linkedPersonName: String,
    val linkedPersonPhone: String
)
