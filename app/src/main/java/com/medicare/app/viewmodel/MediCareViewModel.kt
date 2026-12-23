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
    val photoUri: String? = null
)
