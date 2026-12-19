package com.medicare.app.data

import com.medicare.app.model.FamilyPatient
import com.medicare.app.model.MedicationSchedule
import com.medicare.app.model.MedicineHistoryEntry
import com.medicare.app.model.CapturedPrescription
import com.medicare.app.model.DoseConfirmationRecord

/**
 * MediMitra starts with a completely empty local patient database after fresh installation.
 * No sample patients, dummy medicines, sample photographs, or artificial progress numbers are preloaded.
 */
object MediCareEmptyDefaults {
    val initialPatients: List<FamilyPatient> = emptyList()
    val initialSchedules: List<MedicationSchedule> = emptyList()
    val initialDoseLogs: Map<String, DoseConfirmationRecord> = emptyMap()
    val initialHistory: List<MedicineHistoryEntry> = emptyList()
    val initialPrescriptions: List<CapturedPrescription> = emptyList()
}
