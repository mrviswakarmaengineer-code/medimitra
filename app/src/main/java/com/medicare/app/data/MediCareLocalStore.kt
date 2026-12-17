package com.medicare.app.data

import android.content.Context
import com.medicare.app.model.BoxCompartment
import com.medicare.app.model.CapturedPrescription
import com.medicare.app.model.DoseStatus
import com.medicare.app.model.FamilyPatient
import com.medicare.app.model.FoodInstruction
import com.medicare.app.model.Gender
import com.medicare.app.model.MedicationSchedule
import com.medicare.app.model.MedicineHistoryEntry
import com.medicare.app.model.MedicineVisualStyle
import com.medicare.app.model.UserRole
import com.medicare.app.model.VerifiedPrescription
import com.medicare.app.model.VoiceLanguage
import org.json.JSONArray
import org.json.JSONObject

data class PersistedMediCareData(
    val familyPatients: List<FamilyPatient>,
    val activePatientId: String,
    val schedules: List<MedicationSchedule>,
    val historyEntries: List<MedicineHistoryEntry>,
    val capturedPrescriptions: List<CapturedPrescription>,
    val preferredLanguage: VoiceLanguage,
    val currentRole: UserRole,
    val largeTextMode: Boolean,
    val voiceRemindersEnabled: Boolean,
    val caregiverAlertsEnabled: Boolean,
    val backgroundRemindersEnabled: Boolean
)

/**
 * Offline on-device storage using SharedPreferences + JSON so schedules, family patients,
 * and dose confirmations survive app close, background notification actions, and device reboots.
 */
object MediCareLocalStore {

    private const val PREFS_NAME = "medicare_offline_store"
    private const val KEY_INITIALIZED = "initialized_v3"
    private const val KEY_PATIENTS = "family_patients"
    private const val KEY_ACTIVE_PATIENT_ID = "active_patient_id"
    private const val KEY_SCHEDULES = "schedules"
    private const val KEY_HISTORY = "history"
    private const val KEY_PRESCRIPTIONS = "captured_prescriptions"
    private const val KEY_LANGUAGE = "preferred_language"
    private const val KEY_ROLE = "current_role"
    private const val KEY_LARGE_TEXT = "large_text_mode"
    private const val KEY_VOICE_ENABLED = "voice_reminders_enabled"
    private const val KEY_CAREGIVER_ALERTS = "caregiver_alerts_enabled"
    private const val KEY_BACKGROUND_ALARMS = "background_reminders_enabled"

    fun load(context: Context): PersistedMediCareData {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_INITIALIZED, false)) {
            val defaults = PersistedMediCareData(
                familyPatients = SampleMediCareData.sampleFamilyPatients,
                activePatientId = SampleMediCareData.sampleFamilyPatients.first().id,
                schedules = SampleMediCareData.sampleSchedules,
                historyEntries = SampleMediCareData.sampleHistory,
                capturedPrescriptions = SampleMediCareData.sampleCapturedPrescriptions,
                preferredLanguage = VoiceLanguage.ENGLISH,
                currentRole = UserRole.PATIENT,
                largeTextMode = true,
                voiceRemindersEnabled = true,
                caregiverAlertsEnabled = true,
                backgroundRemindersEnabled = true
            )
            save(context, defaults)
            return defaults
        }

        val patients = parsePatients(prefs.getString(KEY_PATIENTS, null))
            .ifEmpty { SampleMediCareData.sampleFamilyPatients }
        val activeId = prefs.getString(KEY_ACTIVE_PATIENT_ID, null)
            ?.takeIf { id -> patients.any { it.id == id } }
            ?: patients.first().id

        val schedules = parseSchedules(prefs.getString(KEY_SCHEDULES, null))
        val history = parseHistory(prefs.getString(KEY_HISTORY, null))
        val prescriptions = parsePrescriptions(prefs.getString(KEY_PRESCRIPTIONS, null))

        val language = runCatching {
            VoiceLanguage.valueOf(prefs.getString(KEY_LANGUAGE, VoiceLanguage.ENGLISH.name) ?: VoiceLanguage.ENGLISH.name)
        }.getOrDefault(VoiceLanguage.ENGLISH)

        val role = runCatching {
            UserRole.valueOf(prefs.getString(KEY_ROLE, UserRole.PATIENT.name) ?: UserRole.PATIENT.name)
        }.getOrDefault(UserRole.PATIENT)

        return PersistedMediCareData(
            familyPatients = patients,
            activePatientId = activeId,
            schedules = schedules,
            historyEntries = history,
            capturedPrescriptions = prescriptions,
            preferredLanguage = language,
            currentRole = role,
            largeTextMode = prefs.getBoolean(KEY_LARGE_TEXT, true),
            voiceRemindersEnabled = prefs.getBoolean(KEY_VOICE_ENABLED, true),
            caregiverAlertsEnabled = prefs.getBoolean(KEY_CAREGIVER_ALERTS, true),
            backgroundRemindersEnabled = prefs.getBoolean(KEY_BACKGROUND_ALARMS, true)
        )
    }

    fun save(context: Context, data: PersistedMediCareData) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean(KEY_INITIALIZED, true)
            .putString(KEY_PATIENTS, encodePatients(data.familyPatients))
            .putString(KEY_ACTIVE_PATIENT_ID, data.activePatientId)
            .putString(KEY_SCHEDULES, encodeSchedules(data.schedules))
            .putString(KEY_HISTORY, encodeHistory(data.historyEntries))
            .putString(KEY_PRESCRIPTIONS, encodePrescriptions(data.capturedPrescriptions))
            .putString(KEY_LANGUAGE, data.preferredLanguage.name)
            .putString(KEY_ROLE, data.currentRole.name)
            .putBoolean(KEY_LARGE_TEXT, data.largeTextMode)
            .putBoolean(KEY_VOICE_ENABLED, data.voiceRemindersEnabled)
            .putBoolean(KEY_CAREGIVER_ALERTS, data.caregiverAlertsEnabled)
            .putBoolean(KEY_BACKGROUND_ALARMS, data.backgroundRemindersEnabled)
            .apply()
    }

    fun updateDoseFromBackground(
        context: Context,
        scheduleId: String,
        newStatus: DoseStatus,
        actionLabel: String
    ) {
        val current = load(context)
        val target = current.schedules.find { it.id == scheduleId } ?: return
        val patientName = current.familyPatients.find { it.id == target.patientId }?.fullName ?: "Patient"

        val updatedSchedules = current.schedules.map { item ->
            if (item.id == scheduleId) {
                item.copy(
                    status = newStatus,
                    remainingUnits = if (newStatus == DoseStatus.TAKEN) {
                        (item.remainingUnits - 1).coerceAtLeast(0)
                    } else item.remainingUnits,
                    lastConfirmedAt = if (newStatus == DoseStatus.TAKEN) "Just now" else item.lastConfirmedAt
                )
            } else item
        }

        val entry = MedicineHistoryEntry(
            id = "hist-${System.currentTimeMillis()}",
            patientId = target.patientId,
            medicineName = "${target.medicineName} (${target.dosage})",
            dosage = target.dosage,
            compartment = target.compartment,
            foodInstruction = target.foodInstruction,
            scheduledTime = "Today, ${target.timeLabel}",
            actionTime = actionLabel,
            status = newStatus,
            confirmedBy = if (newStatus == DoseStatus.TAKEN) {
                "Confirmed from notification by $patientName"
            } else {
                "Snoozed from notification ($patientName)"
            }
        )

        save(
            context,
            current.copy(
                schedules = updatedSchedules,
                historyEntries = listOf(entry) + current.historyEntries
            )
        )
    }

    private fun encodePatients(list: List<FamilyPatient>): String {
        val arr = JSONArray()
        list.forEach { p ->
            arr.put(JSONObject().apply {
                put("id", p.id)
                put("fullName", p.fullName)
                put("age", p.age)
                put("gender", p.gender.name)
                put("relation", p.relation)
                put("bloodGroup", p.bloodGroup)
                put("phone", p.phone)
            })
        }
        return arr.toString()
    }

    private fun parsePatients(raw: String?): List<FamilyPatient> {
        if (raw.isNullOrBlank()) return emptyList()
        val arr = JSONArray(raw)
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    FamilyPatient(
                        id = o.getString("id"),
                        fullName = o.getString("fullName"),
                        age = o.getInt("age"),
                        gender = runCatching { Gender.valueOf(o.getString("gender")) }.getOrDefault(Gender.OTHER),
                        relation = o.optString("relation", "Family Member"),
                        bloodGroup = o.optString("bloodGroup", "O+"),
                        phone = o.optString("phone", "+1 (555) 234-8910")
                    )
                )
            }
        }
    }

    private fun encodeSchedules(list: List<MedicationSchedule>): String {
        val arr = JSONArray()
        list.forEach { s ->
            arr.put(JSONObject().apply {
                put("id", s.id)
                put("patientId", s.patientId)
                put("medicineName", s.medicineName)
                put("dosage", s.dosage)
                put("compartment", s.compartment.name)
                put("timeLabel", s.timeLabel)
                put("foodInstruction", s.foodInstruction.name)
                put("remainingUnits", s.remainingUnits)
                put("status", s.status.name)
                put("lastConfirmedAt", s.lastConfirmedAt ?: "")
                put("isActive", s.isActive)
                put("medicineImageUri", s.medicineImageUri ?: "")
                put("visualStyle", s.visualStyle.name)
                put("rxId", s.prescriptionRef.id)
                put("rxCode", s.prescriptionRef.prescriptionCode)
                put("rxDoctor", s.prescriptionRef.prescribingDoctor)
                put("rxClinic", s.prescriptionRef.clinicName)
                put("rxDate", s.prescriptionRef.verifiedDate)
                put("rxNote", s.prescriptionRef.clinicalInstructions)
            })
        }
        return arr.toString()
    }

    private fun parseSchedules(raw: String?): List<MedicationSchedule> {
        if (raw.isNullOrBlank()) return emptyList()
        val arr = JSONArray(raw)
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    MedicationSchedule(
                        id = o.getString("id"),
                        patientId = o.optString("patientId", "pat-1"),
                        medicineName = o.getString("medicineName"),
                        dosage = o.getString("dosage"),
                        compartment = runCatching { BoxCompartment.valueOf(o.getString("compartment")) }.getOrDefault(BoxCompartment.A),
                        timeLabel = o.getString("timeLabel"),
                        foodInstruction = runCatching { FoodInstruction.valueOf(o.getString("foodInstruction")) }.getOrDefault(FoodInstruction.AFTER_FOOD),
                        prescriptionRef = VerifiedPrescription(
                            id = o.optString("rxId", "rx-1"),
                            prescriptionCode = o.optString("rxCode", "RX-2026"),
                            prescribingDoctor = o.optString("rxDoctor", "Verified Physician"),
                            clinicName = o.optString("rxClinic", "Family Verified Care"),
                            verifiedDate = o.optString("rxDate", "Today"),
                            clinicalInstructions = o.optString("rxNote", "")
                        ),
                        remainingUnits = o.optInt("remainingUnits", 14),
                        status = runCatching { DoseStatus.valueOf(o.getString("status")) }.getOrDefault(DoseStatus.UPCOMING),
                        lastConfirmedAt = o.optString("lastConfirmedAt", "").ifBlank { null },
                        isActive = o.optBoolean("isActive", true),
                        medicineImageUri = o.optString("medicineImageUri", "").ifBlank { null },
                        visualStyle = runCatching {
                            MedicineVisualStyle.valueOf(o.optString("visualStyle", MedicineVisualStyle.WHITE_STRIP.name))
                        }.getOrDefault(MedicineVisualStyle.WHITE_STRIP)
                    )
                )
            }
        }
    }

    private fun encodeHistory(list: List<MedicineHistoryEntry>): String {
        val arr = JSONArray()
        list.forEach { h ->
            arr.put(JSONObject().apply {
                put("id", h.id)
                put("patientId", h.patientId)
                put("medicineName", h.medicineName)
                put("dosage", h.dosage)
                put("compartment", h.compartment.name)
                put("foodInstruction", h.foodInstruction.name)
                put("scheduledTime", h.scheduledTime)
                put("actionTime", h.actionTime)
                put("status", h.status.name)
                put("confirmedBy", h.confirmedBy)
            })
        }
        return arr.toString()
    }

    private fun parseHistory(raw: String?): List<MedicineHistoryEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        val arr = JSONArray(raw)
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    MedicineHistoryEntry(
                        id = o.getString("id"),
                        patientId = o.optString("patientId", "pat-1"),
                        medicineName = o.getString("medicineName"),
                        dosage = o.getString("dosage"),
                        compartment = runCatching { BoxCompartment.valueOf(o.getString("compartment")) }.getOrDefault(BoxCompartment.A),
                        foodInstruction = runCatching { FoodInstruction.valueOf(o.getString("foodInstruction")) }.getOrDefault(FoodInstruction.AFTER_FOOD),
                        scheduledTime = o.getString("scheduledTime"),
                        actionTime = o.getString("actionTime"),
                        status = runCatching { DoseStatus.valueOf(o.getString("status")) }.getOrDefault(DoseStatus.TAKEN),
                        confirmedBy = o.getString("confirmedBy")
                    )
                )
            }
        }
    }

    private fun encodePrescriptions(list: List<CapturedPrescription>): String {
        val arr = JSONArray()
        list.forEach { c ->
            arr.put(JSONObject().apply {
                put("id", c.id)
                put("patientId", c.patientId)
                put("title", c.title)
                put("doctorName", c.doctorName)
                put("capturedAt", c.capturedAt)
                put("imageUri", c.imageUri ?: "")
            })
        }
        return arr.toString()
    }

    private fun parsePrescriptions(raw: String?): List<CapturedPrescription> {
        if (raw.isNullOrBlank()) return emptyList()
        val arr = JSONArray(raw)
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    CapturedPrescription(
                        id = o.getString("id"),
                        patientId = o.optString("patientId", "pat-1"),
                        title = o.getString("title"),
                        doctorName = o.getString("doctorName"),
                        capturedAt = o.getString("capturedAt"),
                        imageUri = o.optString("imageUri", "").ifBlank { null }
                    )
                )
            }
        }
    }
}
