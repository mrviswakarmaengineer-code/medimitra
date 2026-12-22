package com.medicare.app.i18n

import com.medicare.app.model.BloodGroup
import com.medicare.app.model.BoxCompartment
import com.medicare.app.model.CurrentMedicineStatus
import com.medicare.app.model.DoseStatus
import com.medicare.app.model.FoodInstruction
import com.medicare.app.model.Gender
import com.medicare.app.model.MedicineForm
import com.medicare.app.model.MedicineVisualStyle
import com.medicare.app.model.VoiceLanguage
import com.medicare.app.model.WeekdayCode
import java.util.Calendar

// Brand, Navigation & Onboarding (19 fields)
data class AppCoreStrings(
    val appName: String,
    val tagline: String,
    val btnContinue: String,
    val diceLogoContentDesc: String,
    val navHome: String,
    val navBox: String,
    val navHistory: String,
    val navProfile: String,
    val navLanguage: String,
    val onboardingWelcomeTitle: String,
    val onboardingWelcomeSubtitle: String,
    val onboardingStepLanguageTitle: String,
    val onboardingStepPinTitle: String,
    val onboardingStepPinSubtitle: String,
    val onboardingStepPatientTitle: String,
    val onboardingStepPatientSubtitle: String,
    val onboardingBtnGetStarted: String,
    val onboardingBtnBack: String,
    val onboardingBtnFinish: String
)

// Greetings, Patient Switcher, Current Medicine & Boxes (36 fields)
data class AppHomeStrings(
    val greetingMorning: String,
    val greetingAfternoon: String,
    val greetingEvening: String,
    val greetingNight: String,
    val todayProgressTemplate: String,
    val switchPatientBtn: String,
    val selectPatientTitle: String,
    val managePatientsBtn: String,
    val addPatientBtn: String,
    val noPatientsYetTitle: String,
    val noPatientsYetSubtitle: String,
    val currentMedicineHeader: String,
    val currentStatusDueNow: String,
    val currentStatusOverdue: String,
    val currentStatusUpcoming: String,
    val allScheduledCompletedTitle: String,
    val allScheduledCompletedSubtitle: String,
    val noScheduleTodayTitle: String,
    val noScheduleTodaySubtitle: String,
    val simultaneousDosesTemplate: String,
    val nextDoseAtTemplate: String,
    val patientHomeBoxPrompt: String,
    val tapTimeOfDay: String,
    val hearInstructions: String,
    val hearShort: String,
    val openMedicineBtn: String,
    val timeMorning: String,
    val timeAfternoon: String,
    val timeEvening: String,
    val timeNight: String,
    val colorYellow: String,
    val colorPink: String,
    val colorBlue: String,
    val colorPurple: String,
    val boxWord: String,
    val sectionLabel: String
)

// Food Timing, Dose Status, Reminder Actions & Help (33 fields)
data class AppReminderStrings(
    val foodBeforeLabel: String,
    val foodBeforeNote: String,
    val foodAfterLabel: String,
    val foodAfterNote: String,
    val foodWithLabel: String,
    val foodWithNote: String,
    val foodEmptyLabel: String,
    val foodEmptyNote: String,
    val foodAnyLabel: String,
    val foodAnyNote: String,
    val foodCustomLabel: String,
    val foodCustomNote: String,
    val statusDueNow: String,
    val statusTaken: String,
    val statusRemindLater: String,
    val statusMissed: String,
    val statusHelpNeeded: String,
    val medicineTimeTitle: String,
    val noReminderSubtitle: String,
    val allCompletedToday: String,
    val hearReminderAgain: String,
    val btnTaken: String,
    val btnRemindMeLater: String,
    val btnNeedHelp: String,
    val safetyBannerReminder: String,
    val helpDialogTitle: String,
    val helpDialogSubtitleTemplate: String,
    val helpNoEmergencyContact: String,
    val helpReasonBox: String,
    val helpReasonFood: String,
    val helpReasonDizzy: String,
    val callEmergencyContactBtn: String,
    val btnCancel: String
)

// Medicine Box & History Screens (20 fields)
data class AppBoxHistoryStrings(
    val myMedicineBoxTitle: String,
    val hearBoxGuide: String,
    val boxTapPrompt: String,
    val noMedicinesInSectionTemplate: String,
    val addMedicineBtn: String,
    val manageMedicinesBtn: String,
    val btnClose: String,
    val medicineHistoryTitle: String,
    val intakeLogSubtitleTemplate: String,
    val hearHistoryGuide: String,
    val safetyBannerHistory: String,
    val metricTakenTitle: String,
    val metricPatientConfirmation: String,
    val metricLaterMissedTitle: String,
    val metricHelpAlertsLabel: String,
    val noHistoryRecordedTemplate: String,
    val historyConfirmedByTemplate: String,
    val historySnoozedByTemplate: String,
    val historyHelpByTemplate: String,
    val historyMissedNote: String
)

// Profile & Patient Form (26 fields)
data class AppPatientFormStrings(
    val profileSettingsTitle: String,
    val patientFormAddTitle: String,
    val patientFormEditTitle: String,
    val patientFullNameLabel: String,
    val patientDobLabel: String,
    val patientDobPlaceholder: String,
    val calculatedAgeTemplate: String,
    val genderLabel: String,
    val genderMale: String,
    val genderFemale: String,
    val genderOther: String,
    val bloodGroupOptionalLabel: String,
    val bloodGroupUnspecified: String,
    val emergencyContactNameLabel: String,
    val emergencyContactPhoneLabel: String,
    val preferredLanguageLabel: String,
    val patientPhotoSectionTitle: String,
    val patientPhotoHint: String,
    val btnTakePhoto: String,
    val btnUploadPhoto: String,
    val btnRemovePhoto: String,
    val btnSavePatient: String,
    val deletePatientBtn: String,
    val deletePatientDialogTitle: String,
    val deletePatientQuestion: String,
    val deletePatientWarning: String
)

// Add/Edit Medicine Form & Scheduling (39 fields)
data class AppMedicineFormStrings(
    val manageMedicinesTitle: String,
    val addMedicineTitle: String,
    val editMedicineTitle: String,
    val medicinePhotoLabel: String,
    val medicinePreviewFallback: String,
    val defaultStripLookLabel: String,
    val medicineNameLabel: String,
    val medicineNamePlaceholder: String,
    val strengthLabel: String,
    val strengthPlaceholder: String,
    val dosageLabel: String,
    val dosagePlaceholder: String,
    val medicineFormLabel: String,
    val reminderTimeLabel: String,
    val timeAndBoxSectionLabel: String,
    val foodTimingInstructionLabel: String,
    val chooseFoodTimingDesc: String,
    val customFoodInstructionLabel: String,
    val customFoodInstructionPlaceholder: String,
    val startDateLabel: String,
    val endDateLabel: String,
    val ongoingTreatmentLabel: String,
    val scheduleTypeLabel: String,
    val scheduleTypeEveryDay: String,
    val scheduleTypeWeekdays: String,
    val scheduleTypeCustom: String,
    val customIntervalDaysLabel: String,
    val weekdaysLabel: String,
    val scheduledTimesLabel: String,
    val addTimeSlotBtn: String,
    val removeTimeSlotBtn: String,
    val reminderRepeatLabel: String,
    val repeatNoneLabel: String,
    val repeatEvery10Label: String,
    val repeatEvery15Label: String,
    val additionalInstructionsLabel: String,
    val additionalInstructionsPlaceholder: String,
    val prescriptionRefLabel: String,
    val doctorNameLabel: String
)

// Medicine Actions, Delete Dialog & Food Timing Picker (15 fields)
data class AppMedicineActionStrings(
    val saveToBoxBtnTemplate: String,
    val btnUpdateMedicine: String,
    val btnEdit: String,
    val btnDelete: String,
    val deleteMedDialogTitle: String,
    val deleteMedQuestion: String,
    val deleteMedPatientLabel: String,
    val deleteMedNameLabel: String,
    val deleteMedStrengthLabel: String,
    val deleteMedDoctorWarning: String,
    val btnConfirmDelete: String,
    val btnCancelUpper: String,
    val foodTimingTitle: String,
    val foodTimingSubtitle: String,
    val confirmFoodTimingTemplate: String
)

// Local Management PIN & Offline Recovery (29 fields)
data class AppPinStrings(
    val pinProtectionTitle: String,
    val pinUnlockedBadge: String,
    val pinLockedBadge: String,
    val lockManagementBtn: String,
    val unlockManagementTitle: String,
    val unlockManagementSubtitle: String,
    val pinLabel: String,
    val newPinLabel: String,
    val confirmPinLabel: String,
    val currentPinLabel: String,
    val unlockBtn: String,
    val forgotPinBtn: String,
    val changePinBtn: String,
    val recoveryCodeTitle: String,
    val recoveryCodeNotice: String,
    val recoveryCodeLabel: String,
    val securityQuestionLabel: String,
    val securityQuestions: List<String>,
    val securityAnswerLabel: String,
    val resetPinTitle: String,
    val resetViaQuestionTab: String,
    val resetViaRecoveryCodeTab: String,
    val btnResetPin: String,
    val pinMismatchError: String,
    val pinTooShortError: String,
    val pinInvalidError: String,
    val pinResetFailedError: String,
    val pinSavedToast: String,
    val pinResetSuccessToast: String
)

// Language, Accessibility, About, Forms & Weekdays (30 fields)
data class AppSettingsStrings(
    val languageSettingsTitle: String,
    val languageSettingsSubtitle: String,
    val btnTestVoice: String,
    val ttsAvailableMsgTemplate: String,
    val ttsUnavailableFallbackTemplate: String,
    val settingLargeTextTitle: String,
    val settingLargeTextSubtitle: String,
    val settingVoiceTitle: String,
    val settingVoiceSubtitle: String,
    val settingBackgroundAlarmsTitle: String,
    val settingBackgroundAlarmsSubtitle: String,
    val settingHideMedNamesTitle: String,
    val settingHideMedNamesSubtitle: String,
    val btnTestBackgroundReminder: String,
    val aboutMediMitraTitle: String,
    val btnViewSplashScreen: String,
    val formTablet: String,
    val formCapsule: String,
    val formSyrup: String,
    val formInjection: String,
    val formDrops: String,
    val formInhaler: String,
    val formOther: String,
    val weekdayMon: String,
    val weekdayTue: String,
    val weekdayWed: String,
    val weekdayThu: String,
    val weekdayFri: String,
    val weekdaySat: String,
    val weekdaySun: String
)

// Toasts, Notifications & Validation Errors (29 fields)
data class AppMessageStrings(
    val msgSwitchedPatientTemplate: String,
    val msgSavedPatientTemplate: String,
    val msgDeletedPatient: String,
    val msgLanguageSetTemplate: String,
    val msgRecordedTakenTemplate: String,
    val msgRemindLater: String,
    val msgHelpRequestedTemplate: String,
    val msgAddedMedicineTemplate: String,
    val msgUpdatedMedicineTemplate: String,
    val msgDeletedMedicineTemplate: String,
    val msgAlreadyConfirmedTakenTemplate: String,
    val msgTestReminderSet: String,
    val notifOpenBoxTemplate: String,
    val notifPatientPrefixTemplate: String,
    val notifBtnTaken: String,
    val notifBtnLater: String,
    val errMissingPatientName: String,
    val errInvalidDob: String,
    val errMissingName: String,
    val errMissingStrength: String,
    val errMissingDosage: String,
    val errInvalidStartDate: String,
    val errInvalidEndDate: String,
    val errMissingWeekdays: String,
    val errInvalidInterval: String,
    val errInvalidTimes: String,
    val errDuplicateTimeInForm: String,
    val errMissingCustomFood: String,
    val errDuplicateSchedule: String
)

/**
 * Root container holding localised strings grouped into small section classes
 * so every constructor and default-method signature stays far below the ART/DEX
 * 255 argument-register limit (avoiding VerifyError on device startup).
 *
 * All original top-level properties remain available as direct forwarding getters
 * for full compatibility with existing screens and components.
 */
data class AppStrings(
    val core: AppCoreStrings,
    val home: AppHomeStrings,
    val reminder: AppReminderStrings,
    val boxHistory: AppBoxHistoryStrings,
    val patientForm: AppPatientFormStrings,
    val medicineForm: AppMedicineFormStrings,
    val medicineAction: AppMedicineActionStrings,
    val pin: AppPinStrings,
    val settings: AppSettingsStrings,
    val messages: AppMessageStrings
) {
    // Brand, Navigation & Onboarding
    val appName: String get() = core.appName
    val tagline: String get() = core.tagline
    val btnContinue: String get() = core.btnContinue
    val diceLogoContentDesc: String get() = core.diceLogoContentDesc
    val navHome: String get() = core.navHome
    val navBox: String get() = core.navBox
    val navHistory: String get() = core.navHistory
    val navProfile: String get() = core.navProfile
    val navLanguage: String get() = core.navLanguage
    val onboardingWelcomeTitle: String get() = core.onboardingWelcomeTitle
    val onboardingWelcomeSubtitle: String get() = core.onboardingWelcomeSubtitle
    val onboardingStepLanguageTitle: String get() = core.onboardingStepLanguageTitle
    val onboardingStepPinTitle: String get() = core.onboardingStepPinTitle
    val onboardingStepPinSubtitle: String get() = core.onboardingStepPinSubtitle
    val onboardingStepPatientTitle: String get() = core.onboardingStepPatientTitle
    val onboardingStepPatientSubtitle: String get() = core.onboardingStepPatientSubtitle
    val onboardingBtnGetStarted: String get() = core.onboardingBtnGetStarted
    val onboardingBtnBack: String get() = core.onboardingBtnBack
    val onboardingBtnFinish: String get() = core.onboardingBtnFinish

    // Greetings, Patient Switcher, Current Medicine & Boxes
    val greetingMorning: String get() = home.greetingMorning
    val greetingAfternoon: String get() = home.greetingAfternoon
    val greetingEvening: String get() = home.greetingEvening
    val greetingNight: String get() = home.greetingNight
    val todayProgressTemplate: String get() = home.todayProgressTemplate
    val switchPatientBtn: String get() = home.switchPatientBtn
    val selectPatientTitle: String get() = home.selectPatientTitle
    val managePatientsBtn: String get() = home.managePatientsBtn
    val addPatientBtn: String get() = home.addPatientBtn
    val noPatientsYetTitle: String get() = home.noPatientsYetTitle
    val noPatientsYetSubtitle: String get() = home.noPatientsYetSubtitle
    val currentMedicineHeader: String get() = home.currentMedicineHeader
    val currentStatusDueNow: String get() = home.currentStatusDueNow
    val currentStatusOverdue: String get() = home.currentStatusOverdue
    val currentStatusUpcoming: String get() = home.currentStatusUpcoming
    val allScheduledCompletedTitle: String get() = home.allScheduledCompletedTitle
    val allScheduledCompletedSubtitle: String get() = home.allScheduledCompletedSubtitle
    val noScheduleTodayTitle: String get() = home.noScheduleTodayTitle
    val noScheduleTodaySubtitle: String get() = home.noScheduleTodaySubtitle
    val simultaneousDosesTemplate: String get() = home.simultaneousDosesTemplate
    val nextDoseAtTemplate: String get() = home.nextDoseAtTemplate
    val patientHomeBoxPrompt: String get() = home.patientHomeBoxPrompt
    val tapTimeOfDay: String get() = home.tapTimeOfDay
    val hearInstructions: String get() = home.hearInstructions
    val hearShort: String get() = home.hearShort
    val openMedicineBtn: String get() = home.openMedicineBtn
    val timeMorning: String get() = home.timeMorning
    val timeAfternoon: String get() = home.timeAfternoon
    val timeEvening: String get() = home.timeEvening
    val timeNight: String get() = home.timeNight
    val colorYellow: String get() = home.colorYellow
    val colorPink: String get() = home.colorPink
    val colorBlue: String get() = home.colorBlue
    val colorPurple: String get() = home.colorPurple
    val boxWord: String get() = home.boxWord
    val sectionLabel: String get() = home.sectionLabel

    // Food Timing, Dose Status, Reminder Actions & Help
    val foodBeforeLabel: String get() = reminder.foodBeforeLabel
    val foodBeforeNote: String get() = reminder.foodBeforeNote
    val foodAfterLabel: String get() = reminder.foodAfterLabel
    val foodAfterNote: String get() = reminder.foodAfterNote
    val foodWithLabel: String get() = reminder.foodWithLabel
    val foodWithNote: String get() = reminder.foodWithNote
    val foodEmptyLabel: String get() = reminder.foodEmptyLabel
    val foodEmptyNote: String get() = reminder.foodEmptyNote
    val foodAnyLabel: String get() = reminder.foodAnyLabel
    val foodAnyNote: String get() = reminder.foodAnyNote
    val foodCustomLabel: String get() = reminder.foodCustomLabel
    val foodCustomNote: String get() = reminder.foodCustomNote
    val statusDueNow: String get() = reminder.statusDueNow
    val statusTaken: String get() = reminder.statusTaken
    val statusRemindLater: String get() = reminder.statusRemindLater
    val statusMissed: String get() = reminder.statusMissed
    val statusHelpNeeded: String get() = reminder.statusHelpNeeded
    val medicineTimeTitle: String get() = reminder.medicineTimeTitle
    val noReminderSubtitle: String get() = reminder.noReminderSubtitle
    val allCompletedToday: String get() = reminder.allCompletedToday
    val hearReminderAgain: String get() = reminder.hearReminderAgain
    val btnTaken: String get() = reminder.btnTaken
    val btnRemindMeLater: String get() = reminder.btnRemindMeLater
    val btnNeedHelp: String get() = reminder.btnNeedHelp
    val safetyBannerReminder: String get() = reminder.safetyBannerReminder
    val helpDialogTitle: String get() = reminder.helpDialogTitle
    val helpDialogSubtitleTemplate: String get() = reminder.helpDialogSubtitleTemplate
    val helpNoEmergencyContact: String get() = reminder.helpNoEmergencyContact
    val helpReasonBox: String get() = reminder.helpReasonBox
    val helpReasonFood: String get() = reminder.helpReasonFood
    val helpReasonDizzy: String get() = reminder.helpReasonDizzy
    val callEmergencyContactBtn: String get() = reminder.callEmergencyContactBtn
    val btnCancel: String get() = reminder.btnCancel

    // Medicine Box & History Screens
    val myMedicineBoxTitle: String get() = boxHistory.myMedicineBoxTitle
    val hearBoxGuide: String get() = boxHistory.hearBoxGuide
    val boxTapPrompt: String get() = boxHistory.boxTapPrompt
    val noMedicinesInSectionTemplate: String get() = boxHistory.noMedicinesInSectionTemplate
    val addMedicineBtn: String get() = boxHistory.addMedicineBtn
    val manageMedicinesBtn: String get() = boxHistory.manageMedicinesBtn
    val btnClose: String get() = boxHistory.btnClose
    val medicineHistoryTitle: String get() = boxHistory.medicineHistoryTitle
    val intakeLogSubtitleTemplate: String get() = boxHistory.intakeLogSubtitleTemplate
    val hearHistoryGuide: String get() = boxHistory.hearHistoryGuide
    val safetyBannerHistory: String get() = boxHistory.safetyBannerHistory
    val metricTakenTitle: String get() = boxHistory.metricTakenTitle
    val metricPatientConfirmation: String get() = boxHistory.metricPatientConfirmation
    val metricLaterMissedTitle: String get() = boxHistory.metricLaterMissedTitle
    val metricHelpAlertsLabel: String get() = boxHistory.metricHelpAlertsLabel
    val noHistoryRecordedTemplate: String get() = boxHistory.noHistoryRecordedTemplate
    val historyConfirmedByTemplate: String get() = boxHistory.historyConfirmedByTemplate
    val historySnoozedByTemplate: String get() = boxHistory.historySnoozedByTemplate
    val historyHelpByTemplate: String get() = boxHistory.historyHelpByTemplate
    val historyMissedNote: String get() = boxHistory.historyMissedNote

    // Profile & Patient Form
    val profileSettingsTitle: String get() = patientForm.profileSettingsTitle
    val patientFormAddTitle: String get() = patientForm.patientFormAddTitle
    val patientFormEditTitle: String get() = patientForm.patientFormEditTitle
    val patientFullNameLabel: String get() = patientForm.patientFullNameLabel
    val patientDobLabel: String get() = patientForm.patientDobLabel
    val patientDobPlaceholder: String get() = patientForm.patientDobPlaceholder
    val calculatedAgeTemplate: String get() = patientForm.calculatedAgeTemplate
    val genderLabel: String get() = patientForm.genderLabel
    val genderMale: String get() = patientForm.genderMale
    val genderFemale: String get() = patientForm.genderFemale
    val genderOther: String get() = patientForm.genderOther
    val bloodGroupOptionalLabel: String get() = patientForm.bloodGroupOptionalLabel
    val bloodGroupUnspecified: String get() = patientForm.bloodGroupUnspecified
    val emergencyContactNameLabel: String get() = patientForm.emergencyContactNameLabel
    val emergencyContactPhoneLabel: String get() = patientForm.emergencyContactPhoneLabel
    val preferredLanguageLabel: String get() = patientForm.preferredLanguageLabel
    val patientPhotoSectionTitle: String get() = patientForm.patientPhotoSectionTitle
    val patientPhotoHint: String get() = patientForm.patientPhotoHint
    val btnTakePhoto: String get() = patientForm.btnTakePhoto
    val btnUploadPhoto: String get() = patientForm.btnUploadPhoto
    val btnRemovePhoto: String get() = patientForm.btnRemovePhoto
    val btnSavePatient: String get() = patientForm.btnSavePatient
    val deletePatientBtn: String get() = patientForm.deletePatientBtn
    val deletePatientDialogTitle: String get() = patientForm.deletePatientDialogTitle
    val deletePatientQuestion: String get() = patientForm.deletePatientQuestion
    val deletePatientWarning: String get() = patientForm.deletePatientWarning

    // Add/Edit Medicine Form & Scheduling
    val manageMedicinesTitle: String get() = medicineForm.manageMedicinesTitle
    val addMedicineTitle: String get() = medicineForm.addMedicineTitle
    val editMedicineTitle: String get() = medicineForm.editMedicineTitle
    val medicinePhotoLabel: String get() = medicineForm.medicinePhotoLabel
    val medicinePreviewFallback: String get() = medicineForm.medicinePreviewFallback
    val defaultStripLookLabel: String get() = medicineForm.defaultStripLookLabel
    val medicineNameLabel: String get() = medicineForm.medicineNameLabel
    val medicineNamePlaceholder: String get() = medicineForm.medicineNamePlaceholder
    val strengthLabel: String get() = medicineForm.strengthLabel
    val strengthPlaceholder: String get() = medicineForm.strengthPlaceholder
    val dosageLabel: String get() = medicineForm.dosageLabel
    val dosagePlaceholder: String get() = medicineForm.dosagePlaceholder
    val medicineFormLabel: String get() = medicineForm.medicineFormLabel
    val reminderTimeLabel: String get() = medicineForm.reminderTimeLabel
    val timeAndBoxSectionLabel: String get() = medicineForm.timeAndBoxSectionLabel
    val foodTimingInstructionLabel: String get() = medicineForm.foodTimingInstructionLabel
    val chooseFoodTimingDesc: String get() = medicineForm.chooseFoodTimingDesc
    val customFoodInstructionLabel: String get() = medicineForm.customFoodInstructionLabel
    val customFoodInstructionPlaceholder: String get() = medicineForm.customFoodInstructionPlaceholder
    val startDateLabel: String get() = medicineForm.startDateLabel
    val endDateLabel: String get() = medicineForm.endDateLabel
    val ongoingTreatmentLabel: String get() = medicineForm.ongoingTreatmentLabel
    val scheduleTypeLabel: String get() = medicineForm.scheduleTypeLabel
    val scheduleTypeEveryDay: String get() = medicineForm.scheduleTypeEveryDay
    val scheduleTypeWeekdays: String get() = medicineForm.scheduleTypeWeekdays
    val scheduleTypeCustom: String get() = medicineForm.scheduleTypeCustom
    val customIntervalDaysLabel: String get() = medicineForm.customIntervalDaysLabel
    val weekdaysLabel: String get() = medicineForm.weekdaysLabel
    val scheduledTimesLabel: String get() = medicineForm.scheduledTimesLabel
    val addTimeSlotBtn: String get() = medicineForm.addTimeSlotBtn
    val removeTimeSlotBtn: String get() = medicineForm.removeTimeSlotBtn
    val reminderRepeatLabel: String get() = medicineForm.reminderRepeatLabel
    val repeatNoneLabel: String get() = medicineForm.repeatNoneLabel
    val repeatEvery10Label: String get() = medicineForm.repeatEvery10Label
    val repeatEvery15Label: String get() = medicineForm.repeatEvery15Label
    val additionalInstructionsLabel: String get() = medicineForm.additionalInstructionsLabel
    val additionalInstructionsPlaceholder: String get() = medicineForm.additionalInstructionsPlaceholder
    val prescriptionRefLabel: String get() = medicineForm.prescriptionRefLabel
    val doctorNameLabel: String get() = medicineForm.doctorNameLabel

    // Medicine Actions, Delete Dialog & Food Timing Picker
    val saveToBoxBtnTemplate: String get() = medicineAction.saveToBoxBtnTemplate
    val btnUpdateMedicine: String get() = medicineAction.btnUpdateMedicine
    val btnEdit: String get() = medicineAction.btnEdit
    val btnDelete: String get() = medicineAction.btnDelete
    val deleteMedDialogTitle: String get() = medicineAction.deleteMedDialogTitle
    val deleteMedQuestion: String get() = medicineAction.deleteMedQuestion
    val deleteMedPatientLabel: String get() = medicineAction.deleteMedPatientLabel
    val deleteMedNameLabel: String get() = medicineAction.deleteMedNameLabel
    val deleteMedStrengthLabel: String get() = medicineAction.deleteMedStrengthLabel
    val deleteMedDoctorWarning: String get() = medicineAction.deleteMedDoctorWarning
    val btnConfirmDelete: String get() = medicineAction.btnConfirmDelete
    val btnCancelUpper: String get() = medicineAction.btnCancelUpper
    val foodTimingTitle: String get() = medicineAction.foodTimingTitle
    val foodTimingSubtitle: String get() = medicineAction.foodTimingSubtitle
    val confirmFoodTimingTemplate: String get() = medicineAction.confirmFoodTimingTemplate

    // Local Management PIN & Offline Recovery
    val pinProtectionTitle: String get() = pin.pinProtectionTitle
    val pinUnlockedBadge: String get() = pin.pinUnlockedBadge
    val pinLockedBadge: String get() = pin.pinLockedBadge
    val lockManagementBtn: String get() = pin.lockManagementBtn
    val unlockManagementTitle: String get() = pin.unlockManagementTitle
    val unlockManagementSubtitle: String get() = pin.unlockManagementSubtitle
    val pinLabel: String get() = pin.pinLabel
    val newPinLabel: String get() = pin.newPinLabel
    val confirmPinLabel: String get() = pin.confirmPinLabel
    val currentPinLabel: String get() = pin.currentPinLabel
    val unlockBtn: String get() = pin.unlockBtn
    val forgotPinBtn: String get() = pin.forgotPinBtn
    val changePinBtn: String get() = pin.changePinBtn
    val recoveryCodeTitle: String get() = pin.recoveryCodeTitle
    val recoveryCodeNotice: String get() = pin.recoveryCodeNotice
    val recoveryCodeLabel: String get() = pin.recoveryCodeLabel
    val securityQuestionLabel: String get() = pin.securityQuestionLabel
    val securityQuestions: List<String> get() = pin.securityQuestions
    val securityAnswerLabel: String get() = pin.securityAnswerLabel
    val resetPinTitle: String get() = pin.resetPinTitle
    val resetViaQuestionTab: String get() = pin.resetViaQuestionTab
    val resetViaRecoveryCodeTab: String get() = pin.resetViaRecoveryCodeTab
    val btnResetPin: String get() = pin.btnResetPin
    val pinMismatchError: String get() = pin.pinMismatchError
    val pinTooShortError: String get() = pin.pinTooShortError
    val pinInvalidError: String get() = pin.pinInvalidError
    val pinResetFailedError: String get() = pin.pinResetFailedError
    val pinSavedToast: String get() = pin.pinSavedToast
    val pinResetSuccessToast: String get() = pin.pinResetSuccessToast

    // Language, Accessibility, About, Forms & Weekdays
    val languageSettingsTitle: String get() = settings.languageSettingsTitle
    val languageSettingsSubtitle: String get() = settings.languageSettingsSubtitle
    val btnTestVoice: String get() = settings.btnTestVoice
    val ttsAvailableMsgTemplate: String get() = settings.ttsAvailableMsgTemplate
    val ttsUnavailableFallbackTemplate: String get() = settings.ttsUnavailableFallbackTemplate
    val settingLargeTextTitle: String get() = settings.settingLargeTextTitle
    val settingLargeTextSubtitle: String get() = settings.settingLargeTextSubtitle
    val settingVoiceTitle: String get() = settings.settingVoiceTitle
    val settingVoiceSubtitle: String get() = settings.settingVoiceSubtitle
    val settingBackgroundAlarmsTitle: String get() = settings.settingBackgroundAlarmsTitle
    val settingBackgroundAlarmsSubtitle: String get() = settings.settingBackgroundAlarmsSubtitle
    val settingHideMedNamesTitle: String get() = settings.settingHideMedNamesTitle
    val settingHideMedNamesSubtitle: String get() = settings.settingHideMedNamesSubtitle
    val btnTestBackgroundReminder: String get() = settings.btnTestBackgroundReminder
    val aboutMediMitraTitle: String get() = settings.aboutMediMitraTitle
    val btnViewSplashScreen: String get() = settings.btnViewSplashScreen
    val formTablet: String get() = settings.formTablet
    val formCapsule: String get() = settings.formCapsule
    val formSyrup: String get() = settings.formSyrup
    val formInjection: String get() = settings.formInjection
    val formDrops: String get() = settings.formDrops
    val formInhaler: String get() = settings.formInhaler
    val formOther: String get() = settings.formOther
    val weekdayMon: String get() = settings.weekdayMon
    val weekdayTue: String get() = settings.weekdayTue
    val weekdayWed: String get() = settings.weekdayWed
    val weekdayThu: String get() = settings.weekdayThu
    val weekdayFri: String get() = settings.weekdayFri
    val weekdaySat: String get() = settings.weekdaySat
    val weekdaySun: String get() = settings.weekdaySun

    // Toasts, Notifications & Validation Errors
    val msgSwitchedPatientTemplate: String get() = messages.msgSwitchedPatientTemplate
    val msgSavedPatientTemplate: String get() = messages.msgSavedPatientTemplate
    val msgDeletedPatient: String get() = messages.msgDeletedPatient
    val msgLanguageSetTemplate: String get() = messages.msgLanguageSetTemplate
    val msgRecordedTakenTemplate: String get() = messages.msgRecordedTakenTemplate
    val msgRemindLater: String get() = messages.msgRemindLater
    val msgHelpRequestedTemplate: String get() = messages.msgHelpRequestedTemplate
    val msgAddedMedicineTemplate: String get() = messages.msgAddedMedicineTemplate
    val msgUpdatedMedicineTemplate: String get() = messages.msgUpdatedMedicineTemplate
    val msgDeletedMedicineTemplate: String get() = messages.msgDeletedMedicineTemplate
    val msgAlreadyConfirmedTakenTemplate: String get() = messages.msgAlreadyConfirmedTakenTemplate
    val msgTestReminderSet: String get() = messages.msgTestReminderSet
    val notifOpenBoxTemplate: String get() = messages.notifOpenBoxTemplate
    val notifPatientPrefixTemplate: String get() = messages.notifPatientPrefixTemplate
    val notifBtnTaken: String get() = messages.notifBtnTaken
    val notifBtnLater: String get() = messages.notifBtnLater
    val errMissingPatientName: String get() = messages.errMissingPatientName
    val errInvalidDob: String get() = messages.errInvalidDob
    val errMissingName: String get() = messages.errMissingName
    val errMissingStrength: String get() = messages.errMissingStrength
    val errMissingDosage: String get() = messages.errMissingDosage
    val errInvalidStartDate: String get() = messages.errInvalidStartDate
    val errInvalidEndDate: String get() = messages.errInvalidEndDate
    val errMissingWeekdays: String get() = messages.errMissingWeekdays
    val errInvalidInterval: String get() = messages.errInvalidInterval
    val errInvalidTimes: String get() = messages.errInvalidTimes
    val errDuplicateTimeInForm: String get() = messages.errDuplicateTimeInForm
    val errMissingCustomFood: String get() = messages.errMissingCustomFood
    val errDuplicateSchedule: String get() = messages.errDuplicateSchedule

    fun timeOfDayName(compartment: BoxCompartment): String = when (compartment) {
        BoxCompartment.A -> timeMorning
        BoxCompartment.B -> timeAfternoon
        BoxCompartment.C -> timeEvening
        BoxCompartment.D -> timeNight
    }

    fun colorName(compartment: BoxCompartment): String = when (compartment) {
        BoxCompartment.A -> colorYellow
        BoxCompartment.B -> colorPink
        BoxCompartment.C -> colorBlue
        BoxCompartment.D -> colorPurple
    }

    fun foodLabel(instruction: FoodInstruction): String = when (instruction) {
        FoodInstruction.BEFORE_FOOD -> foodBeforeLabel
        FoodInstruction.AFTER_FOOD -> foodAfterLabel
        FoodInstruction.WITH_FOOD -> foodWithLabel
        FoodInstruction.EMPTY_STOMACH -> foodEmptyLabel
        FoodInstruction.NO_RESTRICTION -> foodAnyLabel
        FoodInstruction.CUSTOM -> foodCustomLabel
    }

    fun foodNote(instruction: FoodInstruction): String = when (instruction) {
        FoodInstruction.BEFORE_FOOD -> foodBeforeNote
        FoodInstruction.AFTER_FOOD -> foodAfterNote
        FoodInstruction.WITH_FOOD -> foodWithNote
        FoodInstruction.EMPTY_STOMACH -> foodEmptyNote
        FoodInstruction.NO_RESTRICTION -> foodAnyNote
        FoodInstruction.CUSTOM -> foodCustomNote
    }

    fun medicineFormLabel(form: MedicineForm): String = when (form) {
        MedicineForm.TABLET -> formTablet
        MedicineForm.CAPSULE -> formCapsule
        MedicineForm.SYRUP -> formSyrup
        MedicineForm.INJECTION -> formInjection
        MedicineForm.DROPS -> formDrops
        MedicineForm.INHALER -> formInhaler
        MedicineForm.OTHER -> formOther
    }

    fun weekdayShortName(code: WeekdayCode): String = when (code) {
        WeekdayCode.MON -> weekdayMon
        WeekdayCode.TUE -> weekdayTue
        WeekdayCode.WED -> weekdayWed
        WeekdayCode.THU -> weekdayThu
        WeekdayCode.FRI -> weekdayFri
        WeekdayCode.SAT -> weekdaySat
        WeekdayCode.SUN -> weekdaySun
    }

    fun doseStatusLabel(status: DoseStatus): String = when (status) {
        DoseStatus.UPCOMING -> statusDueNow
        DoseStatus.TAKEN -> statusTaken
        DoseStatus.SNOOZED -> statusRemindLater
        DoseStatus.MISSED -> statusMissed
        DoseStatus.HELP_REQUESTED -> statusHelpNeeded
    }

    fun currentMedicineStatusLabel(status: CurrentMedicineStatus): String = when (status) {
        CurrentMedicineStatus.DUE_NOW -> currentStatusDueNow
        CurrentMedicineStatus.OVERDUE -> currentStatusOverdue
        CurrentMedicineStatus.UPCOMING -> currentStatusUpcoming
        CurrentMedicineStatus.ALL_COMPLETED -> allScheduledCompletedTitle
        CurrentMedicineStatus.NO_SCHEDULE -> noScheduleTodayTitle
    }

    fun genderLabel(gender: Gender): String = when (gender) {
        Gender.MALE -> genderMale
        Gender.FEMALE -> genderFemale
        Gender.OTHER -> genderOther
    }

    fun bloodGroupLabel(group: BloodGroup): String =
        if (group == BloodGroup.UNSPECIFIED) bloodGroupUnspecified else group.label

    fun greetingForHour(hourOfDay: Int, patientName: String): String {
        val base = when (hourOfDay) {
            in 5..11 -> greetingMorning
            in 12..16 -> greetingAfternoon
            in 17..20 -> greetingEvening
            else -> greetingNight
        }
        return String.format(base, patientName)
    }

    fun currentGreeting(patientName: String): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return greetingForHour(hour, patientName)
    }
}

private val ENGLISH_STRINGS: AppStrings by lazy(LazyThreadSafetyMode.PUBLICATION) { buildEnglishStrings() }
private val TELUGU_STRINGS: AppStrings by lazy(LazyThreadSafetyMode.PUBLICATION) { buildTeluguStrings() }
private val TAMIL_STRINGS: AppStrings by lazy(LazyThreadSafetyMode.PUBLICATION) { buildTamilStrings() }
private val KANNADA_STRINGS: AppStrings by lazy(LazyThreadSafetyMode.PUBLICATION) { buildKannadaStrings() }

fun stringsFor(language: VoiceLanguage): AppStrings = when (language) {
    VoiceLanguage.ENGLISH -> ENGLISH_STRINGS
    VoiceLanguage.TELUGU -> TELUGU_STRINGS
    VoiceLanguage.TAMIL -> TAMIL_STRINGS
    VoiceLanguage.KANNADA -> KANNADA_STRINGS
}

fun visualStyleLabel(style: MedicineVisualStyle, language: VoiceLanguage): String = when (language) {
    VoiceLanguage.ENGLISH -> style.label
    VoiceLanguage.TELUGU -> when (style) {
        MedicineVisualStyle.WHITE_STRIP -> "తెలుపు స్ట్రిప్"
        MedicineVisualStyle.PEACH_STRIP -> "నారింజ స్ట్రిప్"
        MedicineVisualStyle.OVAL_STRIP -> "నీలం స్ట్రిప్"
        MedicineVisualStyle.YELLOW_STRIP -> "పసుపు స్ట్రిప్"
        MedicineVisualStyle.CALCIUM_BOTTLE -> "బాటిల్"
        MedicineVisualStyle.PINK_STRIP -> "గులాబీ స్ట్రిప్"
        MedicineVisualStyle.CAPSULE_STRIP -> "క్యాప్సూల్స్"
    }
    VoiceLanguage.TAMIL -> when (style) {
        MedicineVisualStyle.WHITE_STRIP -> "வெள்ளை அட்டை"
        MedicineVisualStyle.PEACH_STRIP -> "ஆரஞ்சு அட்டை"
        MedicineVisualStyle.OVAL_STRIP -> "நீல அட்டை"
        MedicineVisualStyle.YELLOW_STRIP -> "மஞ்சள் அட்டை"
        MedicineVisualStyle.CALCIUM_BOTTLE -> "பாட்டில்"
        MedicineVisualStyle.PINK_STRIP -> "இளஞ்சிவப்பு அட்டை"
        MedicineVisualStyle.CAPSULE_STRIP -> "கேப்சூல்கள்"
    }
    VoiceLanguage.KANNADA -> when (style) {
        MedicineVisualStyle.WHITE_STRIP -> "ಬಿಳಿ ಸ್ಟ್ರಿಪ್"
        MedicineVisualStyle.PEACH_STRIP -> "ಕಿತ್ತಳೆ ಸ್ಟ್ರಿಪ್"
        MedicineVisualStyle.OVAL_STRIP -> "ನೀಲಿ ಸ್ಟ್ರಿಪ್"
        MedicineVisualStyle.YELLOW_STRIP -> "ಹಳದಿ ಸ್ಟ್ರಿಪ್"
        MedicineVisualStyle.CALCIUM_BOTTLE -> "ಬಾಟಲ್"
        MedicineVisualStyle.PINK_STRIP -> "ಗುಲಾಬಿ ಸ್ಟ್ರಿಪ್"
        MedicineVisualStyle.CAPSULE_STRIP -> "ಕ್ಯಾಪ್ಸೂಲ್‌ಗಳು"
    }
}

