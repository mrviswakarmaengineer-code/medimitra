package com.medicare.app.data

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

object SampleMediCareData {

    val sampleFamilyPatients: List<FamilyPatient> = listOf(
        FamilyPatient(
            id = "pat-1",
            fullName = "Ramesh Sharma",
            age = 72,
            gender = Gender.MALE,
            relation = "Father",
            bloodGroup = "O+",
            phone = "+1 (555) 234-8910"
        ),
        FamilyPatient(
            id = "pat-2",
            fullName = "Kamala Sharma",
            age = 68,
            gender = Gender.FEMALE,
            relation = "Mother",
            bloodGroup = "B+",
            phone = "+1 (555) 234-8911"
        )
    )

    private val rxMorning = VerifiedPrescription(
        id = "rx-101",
        prescriptionCode = "RX-2026-8841",
        prescribingDoctor = "Dr. Priya Nair, MD",
        clinicName = "Oakwood Senior Health Clinic",
        verifiedDate = "10 Dec 2026",
        clinicalInstructions = "Morning thyroid and blood pressure maintenance."
    )

    private val rxAfternoon = VerifiedPrescription(
        id = "rx-102",
        prescriptionCode = "RX-2026-8904",
        prescribingDoctor = "Dr. Marcus Vance, MD",
        clinicName = "Valley Endocrine Center",
        verifiedDate = "12 Dec 2026",
        clinicalInstructions = "Take with or after lunch for blood sugar control."
    )

    private val rxEvening = VerifiedPrescription(
        id = "rx-103",
        prescriptionCode = "RX-2026-8910",
        prescribingDoctor = "Dr. Priya Nair, MD",
        clinicName = "Oakwood Senior Health Clinic",
        verifiedDate = "14 Dec 2026",
        clinicalInstructions = "Gastric protection before dinner and calcium after dinner."
    )

    private val rxNight = VerifiedPrescription(
        id = "rx-104",
        prescriptionCode = "RX-2026-8915",
        prescribingDoctor = "Dr. Marcus Vance, MD",
        clinicName = "Valley Endocrine Center",
        verifiedDate = "14 Dec 2026",
        clinicalInstructions = "Bedtime lipid and wellness support."
    )

    private val rxKamala = VerifiedPrescription(
        id = "rx-201",
        prescriptionCode = "RX-2026-9120",
        prescribingDoctor = "Dr. Priya Nair, MD",
        clinicName = "Oakwood Senior Health Clinic",
        verifiedDate = "15 Dec 2026",
        clinicalInstructions = "Daily blood pressure, bone strength, and vitamin support."
    )

    val sampleSchedules: List<MedicationSchedule> = listOf(
        MedicationSchedule(
            id = "sched-1",
            patientId = "pat-1",
            medicineName = "Levothyroxine",
            dosage = "50 mcg · 1 Tablet",
            compartment = BoxCompartment.A,
            timeLabel = "07:00 AM",
            foodInstruction = FoodInstruction.EMPTY_STOMACH,
            prescriptionRef = rxMorning,
            remainingUnits = 18,
            status = DoseStatus.TAKEN,
            lastConfirmedAt = "07:08 AM",
            visualStyle = MedicineVisualStyle.WHITE_STRIP
        ),
        MedicationSchedule(
            id = "sched-2",
            patientId = "pat-1",
            medicineName = "Amlodipine",
            dosage = "5 mg · 1 Tablet",
            compartment = BoxCompartment.A,
            timeLabel = "08:30 AM",
            foodInstruction = FoodInstruction.AFTER_FOOD,
            prescriptionRef = rxMorning,
            remainingUnits = 14,
            status = DoseStatus.TAKEN,
            lastConfirmedAt = "08:42 AM",
            visualStyle = MedicineVisualStyle.PEACH_STRIP
        ),
        MedicationSchedule(
            id = "sched-3",
            patientId = "pat-1",
            medicineName = "Metformin ER",
            dosage = "500 mg · 1 Tablet",
            compartment = BoxCompartment.B,
            timeLabel = "01:30 PM",
            foodInstruction = FoodInstruction.WITH_FOOD,
            prescriptionRef = rxAfternoon,
            remainingUnits = 6,
            status = DoseStatus.UPCOMING,
            visualStyle = MedicineVisualStyle.OVAL_STRIP
        ),
        MedicationSchedule(
            id = "sched-4",
            patientId = "pat-1",
            medicineName = "Pantoprazole",
            dosage = "40 mg · 1 Tablet",
            compartment = BoxCompartment.C,
            timeLabel = "07:00 PM",
            foodInstruction = FoodInstruction.BEFORE_FOOD,
            prescriptionRef = rxEvening,
            remainingUnits = 16,
            status = DoseStatus.UPCOMING,
            visualStyle = MedicineVisualStyle.YELLOW_STRIP
        ),
        MedicationSchedule(
            id = "sched-5",
            patientId = "pat-1",
            medicineName = "Calcium + D3",
            dosage = "500 mg · 1 Tablet",
            compartment = BoxCompartment.C,
            timeLabel = "08:15 PM",
            foodInstruction = FoodInstruction.AFTER_FOOD,
            prescriptionRef = rxEvening,
            remainingUnits = 22,
            status = DoseStatus.UPCOMING,
            visualStyle = MedicineVisualStyle.CALCIUM_BOTTLE
        ),
        MedicationSchedule(
            id = "sched-6",
            patientId = "pat-1",
            medicineName = "Atorvastatin",
            dosage = "10 mg · 1 Tablet",
            compartment = BoxCompartment.D,
            timeLabel = "10:00 PM",
            foodInstruction = FoodInstruction.NO_RESTRICTION,
            prescriptionRef = rxNight,
            remainingUnits = 12,
            status = DoseStatus.UPCOMING,
            visualStyle = MedicineVisualStyle.CAPSULE_STRIP
        ),
        MedicationSchedule(
            id = "sched-7",
            patientId = "pat-2",
            medicineName = "Losartan 50 mg",
            dosage = "1 Tablet",
            compartment = BoxCompartment.A,
            timeLabel = "08:00 AM",
            foodInstruction = FoodInstruction.AFTER_FOOD,
            prescriptionRef = rxKamala,
            remainingUnits = 20,
            status = DoseStatus.TAKEN,
            lastConfirmedAt = "08:12 AM",
            visualStyle = MedicineVisualStyle.PINK_STRIP
        ),
        MedicationSchedule(
            id = "sched-8",
            patientId = "pat-2",
            medicineName = "Folic Acid + Iron",
            dosage = "1 Capsule",
            compartment = BoxCompartment.B,
            timeLabel = "01:00 PM",
            foodInstruction = FoodInstruction.AFTER_FOOD,
            prescriptionRef = rxKamala,
            remainingUnits = 15,
            status = DoseStatus.UPCOMING,
            visualStyle = MedicineVisualStyle.PEACH_STRIP
        ),
        MedicationSchedule(
            id = "sched-9",
            patientId = "pat-2",
            medicineName = "Vitamin B12",
            dosage = "500 mcg · 1 Tablet",
            compartment = BoxCompartment.D,
            timeLabel = "09:30 PM",
            foodInstruction = FoodInstruction.NO_RESTRICTION,
            prescriptionRef = rxKamala,
            remainingUnits = 24,
            status = DoseStatus.UPCOMING,
            visualStyle = MedicineVisualStyle.CAPSULE_STRIP
        )
    )

    val sampleHistory: List<MedicineHistoryEntry> = listOf(
        MedicineHistoryEntry(
            id = "hist-1",
            patientId = "pat-1",
            medicineName = "Amlodipine 5 mg",
            dosage = "1 Tablet",
            compartment = BoxCompartment.A,
            foodInstruction = FoodInstruction.AFTER_FOOD,
            scheduledTime = "Today, 08:30 AM",
            actionTime = "Today, 08:42 AM",
            status = DoseStatus.TAKEN,
            confirmedBy = "Patient confirmation · Ramesh Sharma"
        ),
        MedicineHistoryEntry(
            id = "hist-2",
            patientId = "pat-1",
            medicineName = "Levothyroxine 50 mcg",
            dosage = "1 Tablet",
            compartment = BoxCompartment.A,
            foodInstruction = FoodInstruction.EMPTY_STOMACH,
            scheduledTime = "Today, 07:00 AM",
            actionTime = "Today, 07:08 AM",
            status = DoseStatus.TAKEN,
            confirmedBy = "Patient confirmation · Ramesh Sharma"
        ),
        MedicineHistoryEntry(
            id = "hist-3",
            patientId = "pat-1",
            medicineName = "Atorvastatin 10 mg",
            dosage = "1 Tablet",
            compartment = BoxCompartment.D,
            foodInstruction = FoodInstruction.NO_RESTRICTION,
            scheduledTime = "Yesterday, 10:00 PM",
            actionTime = "Yesterday, 10:10 PM",
            status = DoseStatus.TAKEN,
            confirmedBy = "Patient confirmation · Ramesh Sharma"
        ),
        MedicineHistoryEntry(
            id = "hist-4",
            patientId = "pat-1",
            medicineName = "Pantoprazole 40 mg",
            dosage = "1 Tablet",
            compartment = BoxCompartment.C,
            foodInstruction = FoodInstruction.BEFORE_FOOD,
            scheduledTime = "Yesterday, 07:00 PM",
            actionTime = "Yesterday, 07:45 PM",
            status = DoseStatus.MISSED,
            confirmedBy = "Do not double missed dose · Caregiver alerted"
        ),
        MedicineHistoryEntry(
            id = "hist-5",
            patientId = "pat-2",
            medicineName = "Losartan 50 mg",
            dosage = "1 Tablet",
            compartment = BoxCompartment.A,
            foodInstruction = FoodInstruction.AFTER_FOOD,
            scheduledTime = "Today, 08:00 AM",
            actionTime = "Today, 08:12 AM",
            status = DoseStatus.TAKEN,
            confirmedBy = "Patient confirmation · Kamala Sharma"
        )
    )

    val sampleCapturedPrescriptions: List<CapturedPrescription> = listOf(
        CapturedPrescription(
            id = "cap-1",
            patientId = "pat-1",
            title = "Oakwood Clinic Rx · Morning & Evening",
            doctorName = "Dr. Priya Nair, MD",
            capturedAt = "10 Dec 2026"
        ),
        CapturedPrescription(
            id = "cap-2",
            patientId = "pat-2",
            title = "Oakwood Clinic Rx · BP & Vitamin Support",
            doctorName = "Dr. Priya Nair, MD",
            capturedAt = "15 Dec 2026"
        )
    )

    val sampleAlerts: List<CaregiverAlert> = listOf(
        CaregiverAlert(
            id = "alt-1",
            title = "Missed Evening Dose · Box C",
            message = "Pantoprazole 40 mg (Before Food) was not confirmed yesterday evening.",
            timestamp = "Yesterday, 07:45 PM",
            severity = AlertSeverity.HIGH,
            isAcknowledged = false
        ),
        CaregiverAlert(
            id = "alt-2",
            title = "Morning Doses Taken · Box A",
            message = "Levothyroxine and Amlodipine confirmed by Ramesh.",
            timestamp = "Today, 08:42 AM",
            severity = AlertSeverity.INFO,
            isAcknowledged = true
        )
    )

    fun defaultProfileForRole(
        role: UserRole,
        language: VoiceLanguage = VoiceLanguage.ENGLISH,
        activePatient: FamilyPatient = sampleFamilyPatients.first()
    ): UserProfile = when (role) {
        UserRole.PATIENT -> UserProfile(
            id = activePatient.id,
            fullName = activePatient.fullName,
            age = activePatient.age,
            gender = activePatient.gender,
            relationshipOrAge = "Age ${activePatient.age} · ${activePatient.gender.label}",
            phone = activePatient.phone,
            bloodGroup = activePatient.bloodGroup,
            role = UserRole.PATIENT,
            preferredLanguage = language,
            linkedPersonName = "Anita Sharma (Daughter · Caregiver)",
            linkedPersonPhone = "+1 (555) 742-1190"
        )
        UserRole.CAREGIVER -> UserProfile(
            id = "usr-caregiver",
            fullName = "Anita Sharma",
            age = 42,
            gender = Gender.FEMALE,
            relationshipOrAge = "Authorized Family Caregiver",
            phone = "+1 (555) 742-1190",
            bloodGroup = "A+",
            role = UserRole.CAREGIVER,
            preferredLanguage = language,
            linkedPersonName = "${activePatient.fullName} (${activePatient.relation}, ${activePatient.age})",
            linkedPersonPhone = activePatient.phone
        )
    }
}
