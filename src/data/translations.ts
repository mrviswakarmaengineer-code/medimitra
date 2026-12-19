import {
  BloodGroup,
  BoxCompartment,
  CurrentMedicineStatus,
  DoseStatus,
  FoodInstruction,
  Gender,
  MedicineForm,
  MedicineVisualStyle,
  VoiceLanguage,
  WeekdayCode,
} from './medicarePreviewData';

export interface AppStrings {
  appName: string;
  tagline: string;
  officialRecognition: string;
  btnContinue: string;
  diceLogoAlt: string;

  // Navigation
  navHome: string;
  navBox: string;
  navHistory: string;
  navProfile: string;
  navLanguage: string;

  // Onboarding
  onboardingWelcomeTitle: string;
  onboardingWelcomeSubtitle: string;
  onboardingStepLanguageTitle: string;
  onboardingStepPinTitle: string;
  onboardingStepPinSubtitle: string;
  onboardingStepPatientTitle: string;
  onboardingStepPatientSubtitle: string;
  onboardingBtnGetStarted: string;
  onboardingBtnBack: string;
  onboardingBtnFinish: string;

  // Greetings & Patient Switcher
  greetingMorning: (name: string) => string;
  greetingAfternoon: (name: string) => string;
  greetingEvening: (name: string) => string;
  greetingNight: (name: string) => string;
  todayProgressLabel: (completed: number, total: number) => string;
  switchPatientBtn: string;
  selectPatientTitle: string;
  managePatientsBtn: string;
  addPatientBtn: string;
  noPatientsYetTitle: string;
  noPatientsYetSubtitle: string;

  // Current Medicine Dynamic Card
  currentMedicineHeader: string;
  currentStatusLabels: Record<CurrentMedicineStatus, string>;
  allScheduledCompletedTitle: string;
  allScheduledCompletedSubtitle: string;
  noScheduleTodayTitle: string;
  noScheduleTodaySubtitle: string;
  simultaneousDosesLabel: (count: number, time: string) => string;
  nextDoseAtLabel: (time: string) => string;
  patientHomeBoxPrompt: string;
  tapTimeOfDay: string;
  hearInstructions: string;
  hearShort: string;
  openMedicineBtn: string;

  // Box Compartments & Colors
  timeNames: Record<BoxCompartment, string>;
  colorNames: Record<BoxCompartment, string>;
  boxWord: string;
  sectionLabel: string;

  // Food Timing, Status & Visual Style
  foodLabels: Record<FoodInstruction, string>;
  foodNotes: Record<FoodInstruction, string>;
  statusLabels: Record<DoseStatus, string>;
  styleLabels: Record<MedicineVisualStyle, string>;

  // Reminder Actions & Help
  medicineTimeTitle: string;
  noReminderSubtitle: string;
  allCompletedToday: string;
  hearReminderAgain: string;
  btnTaken: string;
  btnRemindMeLater: string;
  btnNeedHelp: string;
  safetyBannerReminder: string;
  helpDialogTitle: string;
  helpDialogSubtitle: (contactName: string, phone: string) => string;
  helpNoEmergencyContact: string;
  helpReasons: string[];
  callEmergencyContactBtn: string;
  btnCancel: string;

  // Medicine Box
  myMedicineBoxTitle: string;
  boxColorsSubtitle: string;
  hearBoxGuide: string;
  boxTapPrompt: string;
  noMedicinesInSection: (name: string) => string;
  addMedicineBtn: string;
  manageMedicinesBtn: string;
  btnClose: string;

  // History
  medicineHistoryTitle: string;
  intakeLogSubtitle: (name: string) => string;
  hearHistoryGuide: string;
  safetyBannerHistory: string;
  metricTakenTitle: string;
  metricPatientConfirmation: string;
  metricLaterMissedTitle: string;
  metricHelpAlertsLabel: string;
  noHistoryRecorded: (name: string) => string;
  historyFilterAll: string;
  historyConfirmedBy: (name: string) => string;
  historySnoozedBy: (name: string) => string;
  historyHelpBy: (reason: string) => string;
  historyMissedNote: string;

  // Patient Form (DOB, Calculated Age, Optional Blood Group, Emergency Contact)
  profileSettingsTitle: string;
  patientFormAddTitle: string;
  patientFormEditTitle: string;
  patientFullNameLabel: string;
  patientDobLabel: string;
  calculatedAgeLabel: (age: number) => string;
  genderLabel: string;
  genders: Record<Gender, string>;
  bloodGroupOptionalLabel: string;
  bloodGroupUnspecified: string;
  emergencyContactNameLabel: string;
  emergencyContactPhoneLabel: string;
  preferredLanguageLabel: string;
  patientPhotoSectionTitle: string;
  patientPhotoHint: string;
  btnTakePhoto: string;
  btnUploadPhoto: string;
  btnRemovePhoto: string;
  btnSavePatient: string;
  deletePatientBtn: string;
  deletePatientDialogTitle: string;
  deletePatientQuestion: string;
  deletePatientWarning: string;

  // Manage Medicines & Add/Edit Form
  manageMedicinesTitle: string;
  addMedicineTitle: string;
  editMedicineTitle: string;
  medicinePhotoLabel: string;
  medicinePreviewFallback: string;
  defaultStripLookLabel: string;
  medicineNameLabel: string;
  medicineNamePlaceholder: string;
  strengthLabel: string;
  strengthPlaceholder: string;
  dosageLabel: string;
  dosagePlaceholder: string;
  medicineFormLabel: string;
  medicineForms: Record<MedicineForm, string>;
  reminderTimeLabel: string;
  timeAndBoxSectionLabel: string;
  foodTimingInstructionLabel: string;
  chooseFoodTimingDesc: string;
  customFoodInstructionLabel: string;
  customFoodInstructionPlaceholder: string;
  startDateLabel: string;
  endDateLabel: string;
  ongoingTreatmentLabel: string;
  scheduleTypeLabel: string;
  scheduleTypeEveryDay: string;
  scheduleTypeWeekdays: string;
  scheduleTypeCustom: string;
  customIntervalDaysLabel: string;
  weekdaysLabel: string;
  weekdayShortNames: Record<WeekdayCode, string>;
  scheduledTimesLabel: string;
  addTimeSlotBtn: string;
  removeTimeSlotBtn: string;
  reminderRepeatLabel: string;
  repeatNoneLabel: string;
  repeatEvery10Label: string;
  repeatEvery15Label: string;
  additionalInstructionsLabel: string;
  additionalInstructionsPlaceholder: string;
  prescriptionRefLabel: string;
  doctorNameLabel: string;
  saveToBoxBtn: (color: string, boxWord: string, code: BoxCompartment) => string;
  btnUpdateMedicine: string;
  btnEditMedicine: string;
  btnDeleteMedicine: string;
  deleteMedDialogTitle: string;
  deleteMedQuestion: string;
  deleteMedPatientLabel: string;
  deleteMedNameLabel: string;
  deleteMedStrengthLabel: string;
  deleteMedDoctorWarning: string;
  btnConfirmDelete: string;
  btnCancelUpper: string;
  foodTimingTitle: string;
  foodTimingSubtitle: string;
  confirmFoodTiming: (label: string) => string;

  // Local Management PIN & Offline Recovery
  pinProtectionTitle: string;
  pinUnlockedBadge: string;
  pinLockedBadge: string;
  lockManagementBtn: string;
  unlockManagementTitle: string;
  unlockManagementSubtitle: string;
  pinLabel: string;
  newPinLabel: string;
  confirmPinLabel: string;
  currentPinLabel: string;
  unlockBtn: string;
  forgotPinBtn: string;
  changePinBtn: string;
  recoveryCodeTitle: string;
  recoveryCodeNotice: string;
  recoveryCodeLabel: string;
  securityQuestionLabel: string;
  securityQuestions: string[];
  securityAnswerLabel: string;
  resetPinTitle: string;
  resetViaQuestionTab: string;
  resetViaRecoveryCodeTab: string;
  btnResetPin: string;
  pinMismatchError: string;
  pinTooShortError: string;
  pinInvalidError: string;
  pinResetFailedError: string;
  pinSavedToast: string;
  pinResetSuccessToast: string;

  // Language, Accessibility & About
  languageSettingsTitle: string;
  languageSettingsSubtitle: string;
  btnTestVoice: string;
  ttsAvailableMsg: (langName: string) => string;
  ttsUnavailableFallback: (langName: string) => string;
  settingLargeTextTitle: string;
  settingLargeTextSubtitle: string;
  settingVoiceTitle: string;
  settingVoiceSubtitle: string;
  settingBackgroundAlarmsTitle: string;
  settingBackgroundAlarmsSubtitle: string;
  settingHideMedNamesTitle: string;
  settingHideMedNamesSubtitle: string;
  toggleOn: string;
  toggleOff: string;
  btnTestBackgroundReminder: string;
  aboutMediMitraTitle: string;
  aboutDevelopingSchoolLabel: string;
  aboutMentorLabel: string;
  btnViewSplashScreen: string;

  // Toasts & Validation
  voiceGuidanceTitle: string;
  toastRecordedTaken: (medName: string) => string;
  toastRemindLater: string;
  toastHelpRequested: (patient: string) => string;
  toastAddedMedicine: (med: string, pat: string, boxWord: string, code: BoxCompartment) => string;
  toastUpdatedMedicine: (med: string, pat: string) => string;
  toastDeletedMedicine: (med: string, pat: string) => string;
  toastSavedPatient: (name: string) => string;
  toastDeletedPatient: string;
  toastSwitchedPatient: (name: string) => string;
  toastLanguageChanged: (nativeName: string) => string;
  toastTestReminderScheduled: string;
  toastAlreadyConfirmedTaken: (med: string) => string;
  toastEnterPatientName: string;
  toastInvalidDob: string;
  toastEnterEmergencyContact: string;
  notifOpenBox: (med: string, dosage: string, color: string, boxWord: string, code: BoxCompartment, food: string) => string;
  offlineBanner: string;
  validationErrors: {
    MISSING_NAME: string;
    MISSING_STRENGTH: string;
    MISSING_DOSAGE: string;
    INVALID_START_DATE: string;
    INVALID_END_DATE: string;
    MISSING_WEEKDAYS: string;
    INVALID_INTERVAL: string;
    INVALID_TIMES: string;
    DUPLICATE_TIME_IN_FORM: string;
    MISSING_CUSTOM_FOOD_INSTRUCTION: string;
    DUPLICATE_PATIENT_SCHEDULE: string;
  };
}

export function formatBloodGroupDisplay(group: BloodGroup, strings: AppStrings): string {
  return group ? group : strings.bloodGroupUnspecified;
}

const ENGLISH: AppStrings = {
  appName: 'MediMitra',
  tagline: 'Your Trusted Medicine Companion',
  officialRecognition:
    'Developed under DICE Program by ZPHS Vijalapuram - PMSHRI School under the Mentorship of Kuppam Engineering College.',
  btnContinue: 'Continue',
  diceLogoAlt: 'Official DICE Program Logo',
  navHome: 'Home',
  navBox: 'Medicine Boxes',
  navHistory: 'History',
  navProfile: 'Profile',
  navLanguage: 'Language',
  onboardingWelcomeTitle: 'Welcome to MediMitra',
  onboardingWelcomeSubtitle:
    'Standalone, offline medicine boxes and spoken voice guidance for your family on this device.',
  onboardingStepLanguageTitle: 'Choose Your Language',
  onboardingStepPinTitle: 'Set Management PIN',
  onboardingStepPinSubtitle:
    'Protects adding or editing patients, medicines, and schedules. Patients confirm doses without entering a PIN.',
  onboardingStepPatientTitle: 'Create First Patient Profile',
  onboardingStepPatientSubtitle:
    'Add your first patient locally. Fresh installation starts clean with zero sample medicines.',
  onboardingBtnGetStarted: 'Get Started',
  onboardingBtnBack: 'Back',
  onboardingBtnFinish: 'Save & Open MediMitra',
  greetingMorning: (name) => `Good Morning, ${name}!`,
  greetingAfternoon: (name) => `Good Afternoon, ${name}!`,
  greetingEvening: (name) => `Good Evening, ${name}!`,
  greetingNight: (name) => `Good Night, ${name}!`,
  todayProgressLabel: (completed, total) => `${completed}/${total} completed`,
  switchPatientBtn: 'Switch Patient',
  selectPatientTitle: 'Select Patient',
  managePatientsBtn: 'Manage Patients',
  addPatientBtn: '+ Add Patient',
  noPatientsYetTitle: 'No patient profile created yet',
  noPatientsYetSubtitle: 'Create the first patient profile to begin.',
  currentMedicineHeader: 'Current Medicine',
  currentStatusLabels: {
    DUE_NOW: 'Due Now',
    OVERDUE: 'Overdue',
    UPCOMING: 'Upcoming',
    ALL_COMPLETED: 'Completed',
    NO_SCHEDULE: 'No Schedule',
  },
  allScheduledCompletedTitle: 'All scheduled medicines completed',
  allScheduledCompletedSubtitle: 'You have confirmed every scheduled medicine for today.',
  noScheduleTodayTitle: 'No medicines scheduled yet',
  noScheduleTodaySubtitle:
    'Use Management PIN to add this patient’s real medicines and times.',
  simultaneousDosesLabel: (count, time) => `${count} medicines at ${time}`,
  nextDoseAtLabel: (time) => `Next scheduled dose at ${time}`,
  patientHomeBoxPrompt: 'Medicine Boxes',
  tapTimeOfDay: 'Tap a colour box to open its medicines',
  hearInstructions: 'Hear Instructions',
  hearShort: 'Hear',
  openMedicineBtn: 'OPEN MEDICINE',
  timeNames: { A: 'Morning', B: 'Afternoon', C: 'Evening', D: 'Night' },
  colorNames: { A: 'Yellow', B: 'Pink', C: 'Blue', D: 'Purple' },
  boxWord: 'Box',
  sectionLabel: 'Section',
  foodLabels: {
    'Before Food': 'Before Eating',
    'After Food': 'After Eating',
    'With Food': 'With Food',
    'Empty Stomach': 'Empty Stomach',
    'No Food Restriction': 'Any Time',
    'Custom Doctor Instructions': 'Custom Doctor Instructions',
  },
  foodNotes: {
    'Before Food': 'Take before food.',
    'After Food': 'Take after eating.',
    'With Food': 'Take while eating food.',
    'Empty Stomach': 'Take first, before breakfast.',
    'No Food Restriction': 'Take with or without food.',
    'Custom Doctor Instructions': 'Follow custom doctor instructions.',
  },
  statusLabels: {
    'Due Now': 'Due Now',
    Taken: 'Taken',
    'Remind Later': 'Remind Later',
    Missed: 'Missed',
    'Help Requested': 'Help Requested',
  },
  styleLabels: {
    white_strip: 'White Strip',
    peach_strip: 'Peach Strip',
    oval_strip: 'Blue Oval Strip',
    yellow_strip: 'Yellow Strip',
    calcium_bottle: 'Bottle',
    pink_strip: 'Pink Strip',
    capsule_strip: 'Capsules',
  },
  medicineTimeTitle: 'Medicine Time',
  noReminderSubtitle: 'No reminder',
  allCompletedToday: 'All scheduled medicines completed.',
  hearReminderAgain: 'Hear Reminder Again',
  btnTaken: 'TAKEN',
  btnRemindMeLater: 'REMIND ME LATER',
  btnNeedHelp: 'NEED HELP',
  safetyBannerReminder: 'Patient confirmation only · Never double a missed dose.',
  helpDialogTitle: 'Need Help',
  helpDialogSubtitle: (contactName, phone) => `Emergency Contact: ${contactName} (${phone})`,
  helpNoEmergencyContact: 'No emergency contact saved for this patient yet.',
  helpReasons: [
    'Cannot open medicine box',
    'Not sure about food timing',
    'Feeling dizzy or unwell',
  ],
  callEmergencyContactBtn: 'Call Emergency Contact',
  btnCancel: 'Cancel',
  myMedicineBoxTitle: 'My Medicine Box',
  boxColorsSubtitle: 'Yellow · Pink · Blue · Purple',
  hearBoxGuide: 'Hear Box Guide',
  boxTapPrompt: 'Tap any box above to view its medicines.',
  noMedicinesInSection: (name) => `No medicines assigned to this box section for ${name}.`,
  addMedicineBtn: '+ Add Medicine',
  manageMedicinesBtn: 'Manage Medicines',
  btnClose: 'Close',
  medicineHistoryTitle: 'Medicine History',
  intakeLogSubtitle: (name) => `${name} · Intake log`,
  hearHistoryGuide: 'Hear History Guide',
  safetyBannerHistory:
    'Never double a missed dose. Wait for the next scheduled time or consult your doctor.',
  metricTakenTitle: 'Taken',
  metricPatientConfirmation: 'Patient confirmation',
  metricLaterMissedTitle: 'Later / Missed',
  metricHelpAlertsLabel: 'Alerts / Snoozed',
  noHistoryRecorded: (name) => `No dose history recorded yet for ${name}.`,
  historyFilterAll: 'All',
  historyConfirmedBy: (name) => `Confirmed taken · ${name}`,
  historySnoozedBy: (name) => `Remind Me Later · ${name}`,
  historyHelpBy: (reason) => `Help requested: ${reason}`,
  historyMissedNote: 'Do not double missed dose',
  profileSettingsTitle: 'Profile & Settings',
  patientFormAddTitle: 'Add Patient Profile',
  patientFormEditTitle: 'Edit Patient Profile',
  patientFullNameLabel: 'Patient Full Name *',
  patientDobLabel: 'Date of Birth (YYYY-MM-DD) *',
  calculatedAgeLabel: (age) => `Calculated Age: ${age} years`,
  genderLabel: 'Gender',
  genders: { Male: 'Male', Female: 'Female', Other: 'Other' },
  bloodGroupOptionalLabel: 'Blood Group (Optional)',
  bloodGroupUnspecified: 'Not Specified',
  emergencyContactNameLabel: 'Emergency Contact Name *',
  emergencyContactPhoneLabel: 'Emergency Contact Number *',
  preferredLanguageLabel: 'Preferred Language',
  patientPhotoSectionTitle: 'Patient Photograph',
  patientPhotoHint: 'Upload a clear patient photo shown on the Home screen and switcher cards.',
  btnTakePhoto: 'Take Photo',
  btnUploadPhoto: 'Upload Photo',
  btnRemovePhoto: 'Remove Photo',
  btnSavePatient: 'Save Patient Profile',
  deletePatientBtn: 'Delete Patient',
  deletePatientDialogTitle: 'Delete Patient Profile',
  deletePatientQuestion: 'Are you sure you want to delete this patient?',
  deletePatientWarning:
    'All medicines, schedules, photos, and history for this patient on this device will be permanently removed.',
  manageMedicinesTitle: 'Manage Medicines',
  addMedicineTitle: 'Add Medicine',
  editMedicineTitle: 'Edit Medicine',
  medicinePhotoLabel: 'Medicine Strip / Bottle Photo *',
  medicinePreviewFallback: 'Medicine Photo',
  defaultStripLookLabel: 'Or pick strip look:',
  medicineNameLabel: 'Medicine Name *',
  medicineNamePlaceholder: 'e.g. Metformin ER',
  strengthLabel: 'Strength *',
  strengthPlaceholder: 'e.g. 500 mg',
  dosageLabel: 'Dosage *',
  dosagePlaceholder: 'e.g. 1 Tablet or 5 ml',
  medicineFormLabel: 'Medicine Form *',
  medicineForms: {
    Tablet: 'Tablet',
    Capsule: 'Capsule',
    Syrup: 'Syrup',
    Injection: 'Injection',
    Drops: 'Drops',
    Inhaler: 'Inhaler',
    Other: 'Other',
  },
  reminderTimeLabel: 'Reminder Time',
  timeAndBoxSectionLabel: 'Time of Day & Physical Box Section',
  foodTimingInstructionLabel: 'Food Timing Instruction',
  chooseFoodTimingDesc: 'Choose Food Timing',
  customFoodInstructionLabel: 'Custom doctor instructions *',
  customFoodInstructionPlaceholder: 'e.g. Dissolve in water 30 mins after dinner',
  startDateLabel: 'Start Date *',
  endDateLabel: 'End Date',
  ongoingTreatmentLabel: 'Ongoing treatment (no end date)',
  scheduleTypeLabel: 'Schedule Type *',
  scheduleTypeEveryDay: 'Every day',
  scheduleTypeWeekdays: 'Selected weekdays',
  scheduleTypeCustom: 'Custom recurrence',
  customIntervalDaysLabel: 'Repeat every (days)',
  weekdaysLabel: 'Select weekdays *',
  weekdayShortNames: {
    MON: 'Mon',
    TUE: 'Tue',
    WED: 'Wed',
    THU: 'Thu',
    FRI: 'Fri',
    SAT: 'Sat',
    SUN: 'Sun',
  },
  scheduledTimesLabel: 'Scheduled Times *',
  addTimeSlotBtn: '+ Add Time',
  removeTimeSlotBtn: 'Remove',
  reminderRepeatLabel: 'Repeat Reminder If Unconfirmed',
  repeatNoneLabel: 'No repeat',
  repeatEvery10Label: 'Every 10 mins',
  repeatEvery15Label: 'Every 15 mins',
  additionalInstructionsLabel: 'Additional Instructions (Optional)',
  additionalInstructionsPlaceholder: 'e.g. Take with a full glass of water',
  prescriptionRefLabel: 'Prescription Ref (Optional)',
  doctorNameLabel: 'Doctor Name (Optional)',
  saveToBoxBtn: (color, boxWord, code) => `Save to ${color} ${boxWord} ${code}`,
  btnUpdateMedicine: 'Save Changes',
  btnEditMedicine: 'Edit',
  btnDeleteMedicine: 'Delete',
  deleteMedDialogTitle: 'Delete Medicine',
  deleteMedQuestion: 'Are you sure you want to delete this medicine?',
  deleteMedPatientLabel: 'Patient',
  deleteMedNameLabel: 'Medicine',
  deleteMedStrengthLabel: 'Strength',
  deleteMedDoctorWarning:
    'Deleting a medicine stops future app reminders only and is not medical advice to stop treatment.',
  btnConfirmDelete: 'CONFIRM DELETE',
  btnCancelUpper: 'CANCEL',
  foodTimingTitle: 'Food Timing',
  foodTimingSubtitle: 'Select when to take this medicine',
  confirmFoodTiming: (label) => `Confirm: ${label}`,
  pinProtectionTitle: 'Local Management PIN',
  pinUnlockedBadge: 'Unlocked',
  pinLockedBadge: 'Locked',
  lockManagementBtn: 'Lock Management',
  unlockManagementTitle: 'Enter Management PIN',
  unlockManagementSubtitle:
    'PIN is required to add or edit patients, medicines, and schedules.',
  pinLabel: 'Management PIN (4+ digits) *',
  newPinLabel: 'New PIN (4+ digits)',
  confirmPinLabel: 'Confirm PIN *',
  currentPinLabel: 'Current PIN',
  unlockBtn: 'Unlock',
  forgotPinBtn: 'Forgot PIN? Reset Offline',
  changePinBtn: 'Change / Recover PIN',
  recoveryCodeTitle: 'Save Your Offline Recovery Code',
  recoveryCodeNotice:
    'Write this code down safely. Use it or your Security Answer to reset your Management PIN offline.',
  recoveryCodeLabel: 'Offline Recovery Code',
  securityQuestionLabel: 'Recovery Security Question *',
  securityQuestions: [
    'What is the name of your birth town or village?',
    'What was the name of your first school?',
    'What is your favourite fruit or colour?',
  ],
  securityAnswerLabel: 'Security Answer *',
  resetPinTitle: 'Offline PIN Recovery',
  resetViaQuestionTab: 'Security Question',
  resetViaRecoveryCodeTab: 'Recovery Code',
  btnResetPin: 'Reset PIN',
  pinMismatchError: 'PIN and Confirm PIN do not match.',
  pinTooShortError: 'PIN must be at least 4 digits and answer at least 2 characters.',
  pinInvalidError: 'Incorrect Management PIN.',
  pinResetFailedError: 'Verification failed. Please check your answer or recovery code.',
  pinSavedToast: 'Management PIN updated safely',
  pinResetSuccessToast: 'Management PIN reset successfully',
  languageSettingsTitle: 'Language Settings',
  languageSettingsSubtitle: 'Choose your reading and voice language',
  btnTestVoice: 'Test Voice',
  ttsAvailableMsg: (lang) => `${lang} voice is ready on this browser.`,
  ttsUnavailableFallback: (lang) =>
    `${lang} voice is not installed on this browser. All text is in ${lang}; voice falls back to default voice.`,
  settingLargeTextTitle: 'Extra-Large Text',
  settingLargeTextSubtitle: 'High-visibility font scaling',
  settingVoiceTitle: 'Spoken Voice Guidance',
  settingVoiceSubtitle: 'Auto-speak reminders & navigation cues',
  settingBackgroundAlarmsTitle: 'Offline Background Reminders',
  settingBackgroundAlarmsSubtitle: 'Ring, vibrate & speak even when app is closed (Android)',
  settingHideMedNamesTitle: 'Hide Medicine Names',
  settingHideMedNamesSubtitle: 'Show only medicine photos, colours & time of day',
  toggleOn: 'On',
  toggleOff: 'Off',
  btnTestBackgroundReminder: 'Test Background Reminder (5s)',
  aboutMediMitraTitle: 'About MediMitra',
  aboutDevelopingSchoolLabel: 'Developing School: ZPHS Vijalapuram - PMSHRI School',
  aboutMentorLabel: 'Mentor Institution: Kuppam Engineering College',
  btnViewSplashScreen: 'View Splash Screen',
  voiceGuidanceTitle: 'Voice Guidance',
  toastRecordedTaken: (med) => `Recorded: ${med} taken`,
  toastRemindLater: 'We will remind you again in 15 minutes',
  toastHelpRequested: (pat) => `Help request recorded for ${pat}`,
  toastAddedMedicine: (med, pat, boxWord, code) =>
    `Added ${med} for ${pat} (${boxWord} ${code})`,
  toastUpdatedMedicine: (med, pat) => `Updated ${med} for ${pat}`,
  toastDeletedMedicine: (med, pat) => `Deleted ${med} for ${pat}`,
  toastSavedPatient: (name) => `Saved patient profile for ${name}`,
  toastDeletedPatient: 'Deleted patient profile from this device',
  toastSwitchedPatient: (name) => `Active patient: ${name}`,
  toastLanguageChanged: (native) => `Language set to ${native}`,
  toastTestReminderScheduled: 'Test reminder scheduled in 5 seconds',
  toastAlreadyConfirmedTaken: (med) => `${med} is already confirmed taken for this time.`,
  toastEnterPatientName: 'Please enter the patient full name.',
  toastInvalidDob: 'Please enter a valid Date of Birth (YYYY-MM-DD).',
  toastEnterEmergencyContact: 'Please enter emergency contact name and number.',
  notifOpenBox: (med, dosage, color, boxWord, code, food) =>
    `${med} (${dosage}) · ${color} ${boxWord} ${code} · ${food}`,
  offlineBanner: 'Offline Mode — Local device storage active',
  validationErrors: {
    MISSING_NAME: 'Please enter the medicine name.',
    MISSING_STRENGTH: 'Please enter medicine strength (e.g. 500 mg).',
    MISSING_DOSAGE: 'Please enter prescribed dosage (e.g. 1 Tablet).',
    INVALID_START_DATE: 'Please enter a valid start date.',
    INVALID_END_DATE: 'End date must be on or after the start date.',
    MISSING_WEEKDAYS: 'Please select at least one weekday.',
    INVALID_INTERVAL: 'Repeat interval must be at least 1 day.',
    INVALID_TIMES: 'Please add at least one valid scheduled time.',
    DUPLICATE_TIME_IN_FORM: 'Duplicate scheduled time found in this medicine.',
    MISSING_CUSTOM_FOOD_INSTRUCTION: 'Please enter the custom doctor instructions.',
    DUPLICATE_PATIENT_SCHEDULE:
      'Duplicate schedule: this medicine is already scheduled in this box at that time.',
  },
};

const TELUGU: AppStrings = {
  ...ENGLISH,
  appName: 'మెడిమిత్ర',
  tagline: 'మీ నమ్మకమైన మందుల సహాయకుడు',
  btnContinue: 'కొనసాగండి',
  diceLogoAlt: 'అధికారిక DICE ప్రోగ్రామ్ లోగో',
  navHome: 'హోమ్',
  navBox: 'మందుల పెట్టెలు',
  navHistory: 'చరిత్ర',
  navProfile: 'ప్రొఫైల్',
  navLanguage: 'భాష',
  onboardingWelcomeTitle: 'మెడిమిత్రకు స్వాగతం',
  onboardingWelcomeSubtitle: 'ఇంటర్నెట్ లేకుండానే మీ కుటుంబ మందుల పెట్టెలు మరియు వాయిస్ మార్గదర్శనం.',
  onboardingStepLanguageTitle: 'మీ భాషను ఎంచుకోండి',
  onboardingStepPinTitle: 'నిర్వహణ PIN సెట్ చేయండి',
  onboardingStepPinSubtitle:
    'రోగులు మరియు మందులను మార్చడానికి PIN అవసరం. మందులు వేసుకోవడానికి రోగికి PIN అవసరం లేదు.',
  onboardingStepPatientTitle: 'మొదటి రోగి ప్రొఫైల్ చేర్చండి',
  onboardingStepPatientSubtitle:
    'మొదటి రోగి వివరాలను నమోదు చేయండి. ప్రారంభంలో ఎలాంటి నమూనా మందులు ఉండవు.',
  onboardingBtnGetStarted: 'ప్రారంభించండి',
  onboardingBtnBack: 'వెనక్కి',
  onboardingBtnFinish: 'సేవ్ చేసి ప్రారంభించండి',
  greetingMorning: (name) => `శుభోదయం, ${name}!`,
  greetingAfternoon: (name) => `శుభ మధ్యాహ్నం, ${name}!`,
  greetingEvening: (name) => `శుభ సాయంత్రం, ${name}!`,
  greetingNight: (name) => `శుభ రాత్రి, ${name}!`,
  todayProgressLabel: (completed, total) => `${completed}/${total} పూర్తయ్యాయి`,
  switchPatientBtn: 'రోగిని మార్చండి',
  selectPatientTitle: 'రోగిని ఎంచుకోండి',
  managePatientsBtn: 'రోగుల నిర్వహణ',
  addPatientBtn: '+ రోగిని చేర్చండి',
  noPatientsYetTitle: 'ఇంకా రోగి ప్రొఫైల్ లేదు',
  noPatientsYetSubtitle: 'ప్రారంభించడానికి మొదటి రోగి ప్రొఫైల్ సృష్టించండి.',
  currentMedicineHeader: 'ప్రస్తుత మందు',
  currentStatusLabels: {
    DUE_NOW: 'ఇప్పుడు వేసుకోవాలి',
    OVERDUE: 'సమయం మించింది',
    UPCOMING: 'తదుపరి మోతాదు',
    ALL_COMPLETED: 'పూర్తయ్యాయి',
    NO_SCHEDULE: 'షెడ్యూల్ లేదు',
  },
  allScheduledCompletedTitle: 'షెడ్యూల్ చేసిన మందులన్నీ పూర్తయ్యాయి',
  allScheduledCompletedSubtitle: 'ఈ రోజు వేసుకోవాల్సిన మందులన్నీ నిర్ధారించబడ్డాయి.',
  noScheduleTodayTitle: 'ఇంకా మందుల షెడ్యూల్ లేదు',
  noScheduleTodaySubtitle:
    'ఈ రోగికి మందులు చేర్చడానికి నిర్వహణ PIN తో మందును జోడించండి.',
  simultaneousDosesLabel: (count, time) => `${time} కి ${count} మందులు`,
  nextDoseAtLabel: (time) => `తదుపరి మోతాదు ${time} కి`,
  patientHomeBoxPrompt: 'మందుల పెట్టెలు',
  tapTimeOfDay: 'మందులు చూడటానికి రంగు పెట్టెను నొక్కండి',
  hearInstructions: 'సూచనలు వినండి',
  hearShort: 'వినండి',
  openMedicineBtn: 'మందు తెరవండి',
  timeNames: { A: 'ఉదయం', B: 'మధ్యాహ్నం', C: 'సాయంత్రం', D: 'రాత్రి' },
  colorNames: { A: 'పసుపు', B: 'గులాబీ', C: 'నీలం', D: 'ఊదా' },
  boxWord: 'పెట్టె',
  sectionLabel: 'విభాగం',
  foodLabels: {
    'Before Food': 'భోజనానికి ముందు',
    'After Food': 'భోజనం తర్వాత',
    'With Food': 'భోజనంతో పాటు',
    'Empty Stomach': 'ఖాళీ కడుపుతో',
    'No Food Restriction': 'ఎప్పుడైనా',
    'Custom Doctor Instructions': 'వైద్యుల ప్రత్యేక సూచనలు',
  },
  foodNotes: {
    'Before Food': 'తినడానికి ముందు వేసుకోండి.',
    'After Food': 'తిన్న తర్వాత వేసుకోండి.',
    'With Food': 'తింటున్నప్పుడు వేసుకోండి.',
    'Empty Stomach': 'అల్పాహారానికి ముందే.',
    'No Food Restriction': 'భోజనంతో లేదా లేకుండా.',
    'Custom Doctor Instructions': 'వైద్యులు చెప్పిన ప్రత్యేక సూచనలను పాటించండి.',
  },
  statusLabels: {
    'Due Now': 'ఇప్పుడు వేసుకోవాలి',
    Taken: 'వేసుకున్నారు',
    'Remind Later': 'తర్వాత గుర్తుచేయి',
    Missed: 'తప్పిపోయింది',
    'Help Requested': 'సహాయం కావాలి',
  },
  styleLabels: {
    white_strip: 'తెలుపు స్ట్రిప్',
    peach_strip: 'నారింజ స్ట్రిప్',
    oval_strip: 'నీలం స్ట్రిప్',
    yellow_strip: 'పసుపు స్ట్రిప్',
    calcium_bottle: 'బాటిల్',
    pink_strip: 'గులాబీ స్ట్రిప్',
    capsule_strip: 'క్యాప్సూల్స్',
  },
  medicineTimeTitle: 'మందు సమయం',
  noReminderSubtitle: 'రిమైండర్ లేదు',
  allCompletedToday: 'షెడ్యూల్ చేసిన మందులన్నీ పూర్తయ్యాయి.',
  hearReminderAgain: 'మళ్ళీ వినండి',
  btnTaken: 'తీసుకున్నాను',
  btnRemindMeLater: 'తర్వాత గుర్తుచేయండి',
  btnNeedHelp: 'సహాయం కావాలి',
  safetyBannerReminder: 'రోగి నిర్ధారణ మాత్రమే · మర్చిపోయిన మోతాదును రెట్టింపు చేయవద్దు.',
  helpDialogTitle: 'సహాయం కావాలి',
  helpDialogSubtitle: (contactName, phone) => `అత్యవసర సంప్రదింపు: ${contactName} (${phone})`,
  helpNoEmergencyContact: 'ఈ రోగికి అత్యవసర ఫోన్ నంబర్ ఇంకా సేవ్ చేయలేదు.',
  helpReasons: [
    'మందుల పెట్టె తెరవలేకపోతున్నాను',
    'భోజన సమయం తెలియడం లేదు',
    'తలతిరగడం లేదా అసౌకర్యంగా ఉంది',
  ],
  callEmergencyContactBtn: 'అత్యవసర నంబర్‌కు కాల్ చేయండి',
  btnCancel: 'రద్దు',
  myMedicineBoxTitle: 'నా మందుల పెట్టె',
  boxColorsSubtitle: 'పసుపు · గులాబీ · నీలం · ఊదా',
  hearBoxGuide: 'పెట్టె సూచనలు వినండి',
  boxTapPrompt: 'మందులు చూడటానికి పైన ఉన్న పెట్టెపై నొక్కండి.',
  noMedicinesInSection: (name) => `${name} గారికి ఈ పెట్టెలో మందులు లేవు.`,
  addMedicineBtn: '+ మందు జోడించండి',
  manageMedicinesBtn: 'మందుల నిర్వహణ',
  btnClose: 'మూసివేయి',
  medicineHistoryTitle: 'మందుల చరిత్ర',
  intakeLogSubtitle: (name) => `${name} · తీసుకున్న వివరాలు`,
  hearHistoryGuide: 'చరిత్ర వివరాలు వినండి',
  safetyBannerHistory: 'మర్చిపోయిన మోతాదును ఎప్పుడూ రెట్టింపు చేయవద్దు.',
  metricTakenTitle: 'తీసుకున్నవి',
  metricPatientConfirmation: 'రోగి నిర్ధారణ',
  metricLaterMissedTitle: 'తర్వాత / తప్పినవి',
  metricHelpAlertsLabel: 'సహాయం / వాయిదా',
  noHistoryRecorded: (name) => `${name} గారికి ఇంకా చరిత్ర లేదు.`,
  historyFilterAll: 'అన్నీ',
  historyConfirmedBy: (name) => `నిర్ధారణ · ${name}`,
  historySnoozedBy: (name) => `తర్వాత గుర్తుచేయి · ${name}`,
  historyHelpBy: (reason) => `సహాయం కోరిన కారణం: ${reason}`,
  historyMissedNote: 'రెట్టింపు చేయవద్దు',
  profileSettingsTitle: 'ప్రొఫైల్ & సెట్టింగ్స్',
  patientFormAddTitle: 'రోగి ప్రొఫైల్ చేర్చండి',
  patientFormEditTitle: 'రోగి వివరాలు మార్చండి',
  patientFullNameLabel: 'రోగి పూర్తి పేరు *',
  patientDobLabel: 'పుట్టిన తేదీ (YYYY-MM-DD) *',
  calculatedAgeLabel: (age) => `లెక్కించిన వయస్సు: ${age} సంవత్సరాలు`,
  genderLabel: 'లింగం',
  genders: { Male: 'పురుషుడు', Female: 'స్త్రీ', Other: 'ఇతర' },
  bloodGroupOptionalLabel: 'రక్త వర్గం (ఐచ్ఛికం)',
  bloodGroupUnspecified: 'పేర్కొనలేదు',
  emergencyContactNameLabel: 'అత్యవసర సంప్రదింపు పేరు *',
  emergencyContactPhoneLabel: 'అత్యవసర ఫోన్ నంబర్ *',
  preferredLanguageLabel: 'ప్రాధాన్య భాష',
  patientPhotoSectionTitle: 'రోగి ఫోటో',
  patientPhotoHint: 'హోమ్ స్క్రీన్ పైభాగంలో కనిపించే స్పష్టమైన ఫోటోను చేర్చండి.',
  btnTakePhoto: 'ఫోటో తీయండి',
  btnUploadPhoto: 'ఫోటో ఎంచుకోండి',
  btnRemovePhoto: 'ఫోటో తొలగించు',
  btnSavePatient: 'రోగి ప్రొఫైల్ సేవ్ చేయండి',
  deletePatientBtn: 'రోగిని తొలగించు',
  deletePatientDialogTitle: 'రోగి ప్రొఫైల్ తొలగించండి',
  deletePatientQuestion: 'మీరు ఖచ్చితంగా ఈ రోగిని తొలగించాలనుకుంటున్నారా?',
  deletePatientWarning:
    'ఈ పరికరంలోని ఈ రోగి మందులు, షెడ్యూల్‌లు మరియు చరిత్ర శాశ్వతంగా తొలగించబడతాయి.',
  manageMedicinesTitle: 'మందుల నిర్వహణ',
  addMedicineTitle: 'మందు జోడించండి',
  editMedicineTitle: 'మందు వివరాలు మార్చండి',
  medicinePhotoLabel: 'మందు స్ట్రిప్ / బాటిల్ ఫోటో *',
  medicinePreviewFallback: 'మందు ఫోటో',
  defaultStripLookLabel: 'లేదా నమూనా స్ట్రిప్ ఎంచుకోండి:',
  medicineNameLabel: 'మందు పేరు *',
  medicineNamePlaceholder: 'ఉదా. Metformin ER',
  strengthLabel: 'శక్తి (Strength) *',
  strengthPlaceholder: 'ఉదా. 500 mg',
  dosageLabel: 'మోతాదు *',
  dosagePlaceholder: 'ఉదా. 1 టాబ్లెట్',
  medicineFormLabel: 'మందు రూపం *',
  medicineForms: {
    Tablet: 'టాబ్లెట్',
    Capsule: 'క్యాప్సూల్',
    Syrup: 'సిరప్',
    Injection: 'ఇంజెక్షన్',
    Drops: 'చుక్కలు',
    Inhaler: 'ఇన్హేలర్',
    Other: 'ఇతర',
  },
  reminderTimeLabel: 'సమయం',
  timeAndBoxSectionLabel: 'సమయం & మందుల పెట్టె విభాగం',
  foodTimingInstructionLabel: 'భోజన సమయ సూచన',
  chooseFoodTimingDesc: 'భోజన సమయం ఎంచుకోండి',
  customFoodInstructionLabel: 'వైద్యుల ప్రత్యేక సూచనలు *',
  customFoodInstructionPlaceholder: 'ఉదా. భోజనం తర్వాత 30 నిమిషాలకు వేసుకోండి',
  startDateLabel: 'ప్రారంభ తేదీ *',
  endDateLabel: 'ముగింపు తేదీ',
  ongoingTreatmentLabel: 'నిరంతర చికిత్స (ముగింపు తేదీ లేదు)',
  scheduleTypeLabel: 'షెడ్యూల్ రకం *',
  scheduleTypeEveryDay: 'ప్రతి రోజు',
  scheduleTypeWeekdays: 'ఎంచుకున్న వారపు రోజులు',
  scheduleTypeCustom: 'ప్రత్యేక రోజుల విరామం',
  customIntervalDaysLabel: 'ప్రతి ఎన్ని రోజులకు',
  weekdaysLabel: 'వారపు రోజులు ఎంచుకోండి *',
  weekdayShortNames: {
    MON: 'సోమ',
    TUE: 'మంగళ',
    WED: 'బుధ',
    THU: 'గురు',
    FRI: 'శుక్ర',
    SAT: 'శని',
    SUN: 'ఆది',
  },
  scheduledTimesLabel: 'సమయాలు *',
  addTimeSlotBtn: '+ సమయం చేర్చు',
  removeTimeSlotBtn: 'తొలగించు',
  reminderRepeatLabel: 'నిర్ధారించకపోతే మళ్ళీ గుర్తుచేయి',
  repeatNoneLabel: 'పునరావృతం లేదు',
  repeatEvery10Label: 'ప్రతి 10 నిమిషాలకు',
  repeatEvery15Label: 'ప్రతి 15 నిమిషాలకు',
  additionalInstructionsLabel: 'అదనపు సూచనలు (ఐచ్ఛికం)',
  additionalInstructionsPlaceholder: 'ఉదా. పూర్తి గ్లాసు నీటితో వేసుకోండి',
  prescriptionRefLabel: 'ప్రిస్క్రిప్షన్ నంబర్ (ఐచ్ఛికం)',
  doctorNameLabel: 'డాక్టర్ పేరు (ఐచ్ఛికం)',
  saveToBoxBtn: (color, boxWord, code) => `${color} ${boxWord} ${code} లో సేవ్ చేయండి`,
  btnUpdateMedicine: 'మార్పులు సేవ్ చేయండి',
  btnEditMedicine: 'మార్చు',
  btnDeleteMedicine: 'తొలగించు',
  deleteMedDialogTitle: 'మందు తొలగించండి',
  deleteMedQuestion: 'మీరు ఖచ్చితంగా ఈ మందును తొలగించాలనుకుంటున్నారా?',
  deleteMedPatientLabel: 'రోగి',
  deleteMedNameLabel: 'మందు',
  deleteMedStrengthLabel: 'శక్తి',
  deleteMedDoctorWarning: 'మందును తొలగించడం వల్ల భవిష్యత్ రిమైండర్లు మాత్రమే ఆగుతాయి.',
  btnConfirmDelete: 'తొలగించు',
  btnCancelUpper: 'రద్దు',
  foodTimingTitle: 'భోజన సమయం',
  foodTimingSubtitle: 'మందు ఎప్పుడు వేసుకోవాలో ఎంచుకోండి',
  confirmFoodTiming: (label) => `నిర్ధారించండి: ${label}`,
  pinProtectionTitle: 'స్థానిక నిర్వహణ PIN',
  pinUnlockedBadge: 'అన్‌లాక్ చేయబడింది',
  pinLockedBadge: 'లాక్ చేయబడింది',
  lockManagementBtn: 'నిర్వహణను లాక్ చేయి',
  unlockManagementTitle: 'నిర్వహణ PIN నమోదు చేయండి',
  unlockManagementSubtitle: 'రోగులు లేదా మందులను మార్చడానికి నిర్వహణ PIN అవసరం.',
  pinLabel: 'నిర్వహణ PIN (4+ అంకెలు) *',
  newPinLabel: 'కొత్త PIN (4+ అంకెలు)',
  confirmPinLabel: 'PIN నిర్ధారించండి *',
  currentPinLabel: 'ప్రస్తుత PIN',
  unlockBtn: 'అన్‌లాక్',
  forgotPinBtn: 'PIN మర్చిపోయారా? ఆఫ్‌లైన్ రీసెట్',
  changePinBtn: 'PIN మార్చండి / రీసెట్',
  recoveryCodeTitle: 'మీ ఆఫ్‌లైన్ రికవరీ కోడ్ సేవ్ చేయండి',
  recoveryCodeNotice: 'ఈ కోడ్‌ను సురక్షితంగా రాసుకోండి. PIN మర్చిపోయినప్పుడు ఆఫ్‌లైన్‌లో రీసెట్ చేయవచ్చు.',
  recoveryCodeLabel: 'ఆఫ్‌లైన్ రికవరీ కోడ్',
  securityQuestionLabel: 'భద్రతా ప్రశ్న *',
  securityQuestions: [
    'మీరు పుట్టిన ఊరు లేదా పట్టణం పేరు ఏమిటి?',
    'మీ మొదటి పాఠశాల పేరు ఏమిటి?',
    'మీకు ఇష్టమైన రంగు లేదా పండు ఏది?',
  ],
  securityAnswerLabel: 'భద్రతా సమాధానం *',
  resetPinTitle: 'ఆఫ్‌లైన్ PIN రీసెట్',
  resetViaQuestionTab: 'భద్రతా ప్రశ్న',
  resetViaRecoveryCodeTab: 'రికవరీ కోడ్',
  btnResetPin: 'PIN రీసెట్ చేయండి',
  pinMismatchError: 'PIN మరియు నిర్ధారణ PIN సరిపోలలేదు.',
  pinTooShortError: 'PIN కనీసం 4 అంకెలు ఉండాలి మరియు సమాధానం కనీసం 2 అక్షరాలు ఉండాలి.',
  pinInvalidError: 'తప్పు నిర్వహణ PIN.',
  pinResetFailedError: 'సమాధానం లేదా రికవరీ కోడ్ తప్పుగా ఉంది.',
  pinSavedToast: 'నిర్వహణ PIN సురక్షితంగా అప్‌డేట్ చేయబడింది',
  pinResetSuccessToast: 'నిర్వహణ PIN రీసెట్ చేయబడింది',
  languageSettingsTitle: 'భాషా సెట్టింగ్‌లు',
  languageSettingsSubtitle: 'చదవడానికి మరియు వాయిస్ కోసం మీ భాషను ఎంచుకోండి',
  btnTestVoice: 'వాయిస్ పరీక్షించు',
  ttsAvailableMsg: (lang) => `${lang} వాయిస్ ఈ బ్రౌజర్‌లో సిద్ధంగా ఉంది.`,
  ttsUnavailableFallback: (lang) =>
    `${lang} వాయిస్ ఈ బ్రౌజర్‌లో లేదు. స్క్రీన్ మొత్తం ${lang} లో ఉంది.`,
  settingLargeTextTitle: 'పెద్ద అక్షరాలు',
  settingLargeTextSubtitle: 'సులభంగా కనిపించే పెద్ద ఫాంట్',
  settingVoiceTitle: 'వాయిస్ మార్గదర్శనం',
  settingVoiceSubtitle: 'మందు, పెట్టె & భోజన సమయం చెప్తుంది',
  settingBackgroundAlarmsTitle: 'ఆఫ్‌లైన్ బ్యాక్‌గ్రౌండ్ రిమైండర్లు',
  settingBackgroundAlarmsSubtitle: 'యాప్ మూసివేసినా అలారం మోగుతుంది (Android)',
  settingHideMedNamesTitle: 'మందుల పేర్లు దాచు',
  settingHideMedNamesSubtitle: 'మందు ఫోటోలు, రంగులు & సమయం మాత్రమే చూపు',
  toggleOn: 'ఆన్',
  toggleOff: 'ఆఫ్',
  btnTestBackgroundReminder: 'టెస్ట్ రిమైండర్ (5 సెకన్లు)',
  aboutMediMitraTitle: 'మెడిమిత్ర గురించి',
  aboutDevelopingSchoolLabel: 'రూపొందించిన పాఠశాల: ZPHS Vijalapuram - PMSHRI School',
  aboutMentorLabel: 'మార్గదర్శక సంస్థ: Kuppam Engineering College',
  btnViewSplashScreen: 'స్ప్లాష్ స్క్రీన్ చూడండి',
  voiceGuidanceTitle: 'వాయిస్ సూచన',
  toastRecordedTaken: (med) => `నమోదు: ${med} తీసుకున్నారు`,
  toastRemindLater: '15 నిమిషాల్లో మళ్ళీ గుర్తు చేస్తాము',
  toastHelpRequested: (pat) => `${pat} కోసం సహాయం నమోదైంది`,
  toastAddedMedicine: (med, pat, boxWord, code) =>
    `${pat} కోసం ${med} (${boxWord} ${code}) జోడించబడింది`,
  toastUpdatedMedicine: (med, pat) => `${pat} కోసం ${med} అప్‌డేట్ చేయబడింది`,
  toastDeletedMedicine: (med, pat) => `${pat} కోసం ${med} తొలగించబడింది`,
  toastSavedPatient: (name) => `${name} ప్రొఫైల్ సేవ్ చేయబడింది`,
  toastDeletedPatient: 'రోగి ప్రొఫైల్ తొలగించబడింది',
  toastSwitchedPatient: (name) => `ప్రస్తుత రోగి: ${name}`,
  toastLanguageChanged: (native) => `భాష ${native} కి మార్చబడింది`,
  toastTestReminderScheduled: '5 సెకన్లలో టెస్ట్ రిమైండర్ వస్తుంది',
  toastAlreadyConfirmedTaken: (med) => `${med} ఈ సమయానికి ఇప్పటికే తీసుకున్నట్లు నమోదైంది.`,
  toastEnterPatientName: 'దయచేసి రోగి పూర్తి పేరు నమోదు చేయండి.',
  toastInvalidDob: 'దయచేసి సరైన పుట్టిన తేదీ (YYYY-MM-DD) నమోదు చేయండి.',
  toastEnterEmergencyContact: 'అత్యవసర సంప్రదింపు పేరు మరియు నంబర్ నమోదు చేయండి.',
  notifOpenBox: (med, dosage, color, boxWord, code, food) =>
    `${med} (${dosage}) · ${color} ${boxWord} ${code} · ${food}`,
  offlineBanner: 'ఆఫ్‌లైన్ మోడ్ — లోకల్ డేటా సురక్షితంగా ఉంది',
  validationErrors: {
    MISSING_NAME: 'దయచేసి మందు పేరు నమోదు చేయండి.',
    MISSING_STRENGTH: 'దయచేసి మందు శక్తిని నమోదు చేయండి.',
    MISSING_DOSAGE: 'దయచేసి మోతాదు నమోదు చేయండి.',
    INVALID_START_DATE: 'సరైన ప్రారంభ తేదీని నమోదు చేయండి.',
    INVALID_END_DATE: 'ముగింపు తేదీ ప్రారంభ తేదీ కంటే వెనుక ఉండకూడదు.',
    MISSING_WEEKDAYS: 'కనీసం ఒక వారపు రోజును ఎంచుకోండి.',
    INVALID_INTERVAL: 'రోజుల విరామం కనీసం 1 ఉండాలి.',
    INVALID_TIMES: 'కనీసం ఒక సరైన సమయాన్ని జోడించండి.',
    DUPLICATE_TIME_IN_FORM: 'ఒకే మందులో ఒకే సమయం రెండుసార్లు ఉంది.',
    MISSING_CUSTOM_FOOD_INSTRUCTION: 'దయచేసి వైద్యుల ప్రత్యేక సూచనలను నమోదు చేయండి.',
    DUPLICATE_PATIENT_SCHEDULE: 'నకిలీ షెడ్యూల్: ఈ మందు ఇప్పటికే ఈ పెట్టెలో ఇదే సమయానికి ఉంది.',
  },
};

const TAMIL: AppStrings = {
  ...ENGLISH,
  appName: 'மெடிமித்ரா',
  tagline: 'உங்கள் நம்பகமான மருந்து துணைவன்',
  btnContinue: 'தொடரவும்',
  diceLogoAlt: 'அதிகாரப்பூர்வ DICE திட்ட லோகோ',
  navHome: 'முகப்பு',
  navBox: 'மருந்து பெட்டி',
  navHistory: 'வரலாறு',
  navProfile: 'சுயவிவரம்',
  navLanguage: 'மொழி',
  onboardingWelcomeTitle: 'மெடிமித்ராவிற்கு வரவேற்கிறோம்',
  onboardingWelcomeSubtitle: 'இணையம் இன்றி உங்கள் குடும்பத்திற்கான எளிய மருந்துப் பெட்டி மற்றும் குரல் வழிகாட்டி.',
  onboardingStepLanguageTitle: 'உங்கள் மொழியைத் தேர்ந்தெடுக்கவும்',
  onboardingStepPinTitle: 'நிர்வாக PIN அமைக்கவும்',
  onboardingStepPinSubtitle:
    'நோயாளிகள் மற்றும் மருந்துகளை மாற்ற PIN தேவை. மருந்து எடுக்க PIN தேவையில்லை.',
  onboardingStepPatientTitle: 'முதல் நோயாளி சுயவிவரம்',
  onboardingStepPatientSubtitle:
    'முதல் நோயாளியின் விவரங்களை உள்ளிடவும். மாதிரி மருந்துகள் எதுவும் இல்லை.',
  onboardingBtnGetStarted: 'தொடங்கவும்',
  onboardingBtnBack: 'பின்செல்',
  onboardingBtnFinish: 'சேமித்து திறக்கவும்',
  greetingMorning: (name) => `காலை வணக்கம், ${name}!`,
  greetingAfternoon: (name) => `மதிய வணக்கம், ${name}!`,
  greetingEvening: (name) => `மாலை வணக்கம், ${name}!`,
  greetingNight: (name) => `இரவு வணக்கம், ${name}!`,
  todayProgressLabel: (completed, total) => `${completed}/${total} முடிந்தது`,
  switchPatientBtn: 'நோயாளியை மாற்று',
  selectPatientTitle: 'நோயாளியைத் தேர்ந்தெடுக்கவும்',
  managePatientsBtn: 'நோயாளிகள் நிர்வாகம்',
  addPatientBtn: '+ நோயாளி சேர்',
  noPatientsYetTitle: 'இன்னும் நோயாளி சேர்க்கப்படவில்லை',
  noPatientsYetSubtitle: 'தொடங்க முதல் நோயாளியைச் சேர்க்கவும்.',
  currentMedicineHeader: 'தற்போதைய மருந்து',
  currentStatusLabels: {
    DUE_NOW: 'இப்போது எடுக்க வேண்டும்',
    OVERDUE: 'தாமதமானது',
    UPCOMING: 'அடுத்து வருவது',
    ALL_COMPLETED: 'முடிந்தது',
    NO_SCHEDULE: 'அட்டவணை இல்லை',
  },
  allScheduledCompletedTitle: 'திட்டமிடப்பட்ட அனைத்து மருந்துகளும் முடிந்தன',
  allScheduledCompletedSubtitle: 'இன்றைய அனைத்து மருந்துகளையும் உறுதிப்படுத்திவிட்டீர்கள்.',
  noScheduleTodayTitle: 'இன்னும் மருந்துகள் திட்டமிடப்படவில்லை',
  noScheduleTodaySubtitle: 'மருந்து சேர்க்க நிர்வாக PIN உடன் மருந்து சேர் என்பதைத் தட்டவும்.',
  simultaneousDosesLabel: (count, time) => `${time} மணிக்கு ${count} மருந்துகள்`,
  nextDoseAtLabel: (time) => `அடுத்த மருந்து ${time} மணிக்கு`,
  patientHomeBoxPrompt: 'மருந்து பெட்டிகள்',
  tapTimeOfDay: 'மருந்துகளைப் பார்க்க பெட்டியைத் தொடவும்',
  hearInstructions: 'வழிமுறைகளைக் கேட்கவும்',
  hearShort: 'கேட்க',
  openMedicineBtn: 'மருந்தைத் திற',
  timeNames: { A: 'காலை', B: 'மதியம்', C: 'மாலை', D: 'இரவு' },
  colorNames: { A: 'மஞ்சள்', B: 'இளஞ்சிவப்பு', C: 'நீலம்', D: 'ஊதா' },
  boxWord: 'பெட்டி',
  sectionLabel: 'பிரிவு',
  foodLabels: {
    'Before Food': 'உணவுக்கு முன்',
    'After Food': 'உணவுக்குப் பின்',
    'With Food': 'உணவுடன்',
    'Empty Stomach': 'வெறும் வயிற்றில்',
    'No Food Restriction': 'எப்போது வேண்டுமானாலும்',
    'Custom Doctor Instructions': 'மருத்துவர் சிறப்பு அறிவுரை',
  },
  foodNotes: {
    'Before Food': 'சாப்பிடும் முன் எடுக்கவும்.',
    'After Food': 'சாப்பிட்ட பின் எடுக்கவும்.',
    'With Food': 'சாப்பிடும் போது எடுக்கவும்.',
    'Empty Stomach': 'காலை உணவுக்கு முன்.',
    'No Food Restriction': 'உணவுடன் அல்லது தனியாக.',
    'Custom Doctor Instructions': 'மருத்துவரின் சிறப்பு அறிவுரையைப் பின்பற்றவும்.',
  },
  statusLabels: {
    'Due Now': 'இப்போது எடுக்க வேண்டும்',
    Taken: 'எடுக்கப்பட்டது',
    'Remind Later': 'பின்னர் நினைவூட்டு',
    Missed: 'தவறவிட்டது',
    'Help Requested': 'உதவி தேவை',
  },
  styleLabels: {
    white_strip: 'வெள்ளை அட்டை',
    peach_strip: 'ஆரஞ்சு அட்டை',
    oval_strip: 'நீல அட்டை',
    yellow_strip: 'மஞ்சள் அட்டை',
    calcium_bottle: 'பாட்டில்',
    pink_strip: 'இளஞ்சிவப்பு அட்டை',
    capsule_strip: 'கேப்சூல்கள்',
  },
  medicineTimeTitle: 'மருந்து நேரம்',
  noReminderSubtitle: 'நினைவூட்டல் இல்லை',
  allCompletedToday: 'திட்டமிடப்பட்ட அனைத்து மருந்துகளும் முடிந்தன.',
  hearReminderAgain: 'மீண்டும் கேட்கவும்',
  btnTaken: 'எடுத்துக்கொண்டேன்',
  btnRemindMeLater: 'பின்னர் நினைவூட்டு',
  btnNeedHelp: 'உதவி தேவை',
  safetyBannerReminder: 'நோயாளி உறுதிப்படுத்தல் மட்டும் · தவறிய மருந்தை இரட்டிப்பாக்க வேண்டாம்.',
  helpDialogTitle: 'உதவி தேவை',
  helpDialogSubtitle: (contactName, phone) => `அவசர தொடர்பு: ${contactName} (${phone})`,
  helpNoEmergencyContact: 'இந்த நோயாளிக்கு அவசர தொலைபேசி எண் சேமிக்கப்படவில்லை.',
  helpReasons: [
    'மருந்து பெட்டியைத் திறக்க முடியவில்லை',
    'உணவு நேரம் தெரியவில்லை',
    'தலைசுற்றல் அல்லது அசௌகரியம்',
  ],
  callEmergencyContactBtn: 'அவசர எண்ணை அழைக்கவும்',
  btnCancel: 'ரத்து',
  myMedicineBoxTitle: 'என் மருந்து பெட்டி',
  boxColorsSubtitle: 'மஞ்சள் · இளஞ்சிவப்பு · நீலம் · ஊதா',
  hearBoxGuide: 'பெட்டி வழிகாட்டி கேட்கவும்',
  boxTapPrompt: 'மருந்துகளைப் பார்க்க மேலே உள்ள பெட்டியைத் தொடவும்.',
  noMedicinesInSection: (name) => `${name} அவர்களுக்கு இந்த பெட்டியில் மருந்துகள் இல்லை.`,
  addMedicineBtn: '+ மருந்து சேர்',
  manageMedicinesBtn: 'மருந்துகள் நிர்வாகம்',
  btnClose: 'மூடு',
  medicineHistoryTitle: 'மருந்து வரலாறு',
  intakeLogSubtitle: (name) => `${name} · பதிவுகள்`,
  hearHistoryGuide: 'வரலாறு கேட்கவும்',
  safetyBannerHistory: 'தவறிய மருந்தை எப்போதும் இரட்டிப்பாக எடுக்க வேண்டாம்.',
  metricTakenTitle: 'எடுத்தவை',
  metricPatientConfirmation: 'நோயாளி உறுதி',
  metricLaterMissedTitle: 'தாமதம் / தவறியவை',
  metricHelpAlertsLabel: 'உதவி / ஒத்திவைப்பு',
  noHistoryRecorded: (name) => `${name} அவர்களுக்கு இன்னும் பதிவு இல்லை.`,
  historyFilterAll: 'அனைத்தும்',
  historyConfirmedBy: (name) => `எடுக்கப்பட்டது · ${name}`,
  historySnoozedBy: (name) => `பின்னர் நினைவூட்டு · ${name}`,
  historyHelpBy: (reason) => `உதவி கோரப்பட்டது: ${reason}`,
  historyMissedNote: 'இரண்டு மடங்கு எடுக்க வேண்டாம்',
  profileSettingsTitle: 'சுயவிவரம் & அமைப்புகள்',
  patientFormAddTitle: 'நோயாளி சேர்',
  patientFormEditTitle: 'நோயாளி விவரம் திருத்து',
  patientFullNameLabel: 'நோயாளியின் முழு பெயர் *',
  patientDobLabel: 'பிறந்த தேதி (YYYY-MM-DD) *',
  calculatedAgeLabel: (age) => `வயது: ${age} ஆண்டுகள்`,
  genderLabel: 'பாலினம்',
  genders: { Male: 'ஆண்', Female: 'பெண்', Other: 'மற்றவை' },
  bloodGroupOptionalLabel: 'இரத்த வகை (விருப்பம்)',
  bloodGroupUnspecified: 'குறிப்பிடப்படவில்லை',
  emergencyContactNameLabel: 'அவசர தொடர்பு பெயர் *',
  emergencyContactPhoneLabel: 'அவசர தொடர்பு எண் *',
  preferredLanguageLabel: 'விரும்பிய மொழி',
  patientPhotoSectionTitle: 'நோயாளி புகைப்படம்',
  patientPhotoHint: 'முகப்புத் திரையில் தெரியும் புகைப்படத்தைச் சேர்க்கவும்.',
  btnTakePhoto: 'புகைப்படம் எடு',
  btnUploadPhoto: 'படம் தேர்ந்தெடு',
  btnRemovePhoto: 'படம் நீக்கு',
  btnSavePatient: 'சேமிக்கவும்',
  deletePatientBtn: 'நோயாளியை நீக்கு',
  deletePatientDialogTitle: 'நோயாளியை நீக்கவா',
  deletePatientQuestion: 'இந்த நோயாளியை நிச்சயமாக நீக்க விரும்புகிறீர்களா?',
  deletePatientWarning: 'இந்த நோயாளியின் மருந்துகள், அட்டவணைகள் மற்றும் வரலாறு நீக்கப்படும்.',
  manageMedicinesTitle: 'மருந்துகள் நிர்வாகம்',
  addMedicineTitle: 'மருந்து சேர்க்கவும்',
  editMedicineTitle: 'மருந்து திருத்தவும்',
  medicinePhotoLabel: 'மருந்து அட்டை / பாட்டில் படம் *',
  medicinePreviewFallback: 'மருந்து படம்',
  defaultStripLookLabel: 'அல்லது மாதிரி படம் தேர்வு செய்க:',
  medicineNameLabel: 'மருந்தின் பெயர் *',
  medicineNamePlaceholder: 'உதா. Metformin ER',
  strengthLabel: 'அளவு (Strength) *',
  strengthPlaceholder: 'உதா. 500 mg',
  dosageLabel: 'மருந்து அளவு *',
  dosagePlaceholder: 'உதா. 1 மாத்திரை',
  medicineFormLabel: 'மருந்து வகை *',
  medicineForms: {
    Tablet: 'மாத்திரை',
    Capsule: 'கேப்சூல்',
    Syrup: 'சிரப்',
    Injection: 'ஊசி',
    Drops: 'சொட்டு',
    Inhaler: 'இன்ஹேலர்',
    Other: 'மற்றவை',
  },
  reminderTimeLabel: 'நேரம்',
  timeAndBoxSectionLabel: 'நேரம் & மருந்துப் பெட்டி பிரிவு',
  foodTimingInstructionLabel: 'உணவு நேர அறிவுரை',
  chooseFoodTimingDesc: 'உணவு நேரம் தேர்வு செய்க',
  customFoodInstructionLabel: 'மருத்துவர் சிறப்பு அறிவுரை *',
  customFoodInstructionPlaceholder: 'உதா. உணவுக்குப் பின் 30 நிமிடம் கழித்து',
  startDateLabel: 'தொடக்கத் தேதி *',
  endDateLabel: 'முடிவு தேதி',
  ongoingTreatmentLabel: 'தொடர் சிகிச்சை (முடிவு தேதி இல்லை)',
  scheduleTypeLabel: 'அட்டவணை வகை *',
  scheduleTypeEveryDay: 'தினமும்',
  scheduleTypeWeekdays: 'தேர்ந்தெடுத்த நாட்கள்',
  scheduleTypeCustom: 'தனிப்பயன் இடைவெளி',
  customIntervalDaysLabel: 'எத்தனை நாட்களுக்கு ஒருமுறை',
  weekdaysLabel: 'கிழமைகளைத் தேர்ந்தெடுக்கவும் *',
  weekdayShortNames: {
    MON: 'திங்',
    TUE: 'செவ்',
    WED: 'புத',
    THU: 'வியா',
    FRI: 'வெள்',
    SAT: 'சனி',
    SUN: 'ஞாயி',
  },
  scheduledTimesLabel: 'திட்டமிட்ட நேரங்கள் *',
  addTimeSlotBtn: '+ நேரம் சேர்',
  removeTimeSlotBtn: 'நீக்கு',
  reminderRepeatLabel: 'உறுதி செய்யாவிட்டால் மீண்டும் நினைவூட்டு',
  repeatNoneLabel: 'மீண்டும் இல்லை',
  repeatEvery10Label: '10 நிமிடத்திற்கு ஒருமுறை',
  repeatEvery15Label: '15 நிமிடத்திற்கு ஒருமுறை',
  additionalInstructionsLabel: 'கூடுதல் குறிப்புகள் (விருப்பம்)',
  additionalInstructionsPlaceholder: 'உதா. ஒரு கிளாஸ் தண்ணீருடன்',
  prescriptionRefLabel: 'மருந்துச் சீட்டு எண் (விருப்பம்)',
  doctorNameLabel: 'மருத்துவர் பெயர் (விருப்பம்)',
  saveToBoxBtn: (color, boxWord, code) => `${color} ${boxWord} ${code} இல் சேமிக்கவும்`,
  btnUpdateMedicine: 'மாற்றங்களைச் சேமி',
  btnEditMedicine: 'திருத்து',
  btnDeleteMedicine: 'நீக்கு',
  deleteMedDialogTitle: 'மருந்தை நீக்கவும்',
  deleteMedQuestion: 'இந்த மருந்தை நிச்சயமாக நீக்க விரும்புகிறீர்களா?',
  deleteMedPatientLabel: 'நோயாளி',
  deleteMedNameLabel: 'மருந்து',
  deleteMedStrengthLabel: 'அளவு',
  deleteMedDoctorWarning: 'மருந்தை நீக்குவது எதிர்கால நினைவூட்டல்களை மட்டுமே நிறுத்தும்.',
  btnConfirmDelete: 'நீக்கவும்',
  btnCancelUpper: 'ரத்து',
  foodTimingTitle: 'உணவு நேரம்',
  foodTimingSubtitle: 'மருந்து எடுக்கும் நேரத்தைத் தேர்ந்தெடுக்கவும்',
  confirmFoodTiming: (label) => `உறுதி செய்: ${label}`,
  pinProtectionTitle: 'உள்ளூர் நிர்வாக PIN',
  pinUnlockedBadge: 'திறக்கப்பட்டது',
  pinLockedBadge: 'பூட்டப்பட்டது',
  lockManagementBtn: 'நிர்வாகத்தைப் பூட்டு',
  unlockManagementTitle: 'நிர்வாக PIN உள்ளிடவும்',
  unlockManagementSubtitle: 'நோயாளி அல்லது மருந்துகளை மாற்ற நிர்வாக PIN தேவை.',
  pinLabel: 'நிர்வாக PIN (4+ இலக்கங்கள்) *',
  newPinLabel: 'புதிய PIN (4+ இலக்கங்கள்)',
  confirmPinLabel: 'PIN உறுதி செய்க *',
  currentPinLabel: 'தற்போதைய PIN',
  unlockBtn: 'திற',
  forgotPinBtn: 'PIN மறந்துவிட்டதா? ஆஃப்லைன் மீட்டமைப்பு',
  changePinBtn: 'PIN மாற்று / மீட்டமை',
  recoveryCodeTitle: 'ஆஃப்லைன் மீட்பு குறியீட்டைச் சேமிக்கவும்',
  recoveryCodeNotice: 'இந்த குறியீட்டை பாதுகாப்பாக எழுதி வைக்கவும். PIN மறந்தால் ஆஃப்லைனில் மீட்டமைக்கலாம்.',
  recoveryCodeLabel: 'ஆஃப்லைன் மீட்பு குறியீடு',
  securityQuestionLabel: 'பாதுகாப்பு கேள்வி *',
  securityQuestions: [
    'நீங்கள் பிறந்த ஊர் எது?',
    'உங்கள் முதல் பள்ளியின் பெயர் என்ன?',
    'உங்களுக்கு பிடித்த நிறம் அல்லது பழம் எது?',
  ],
  securityAnswerLabel: 'பாதுகாப்பு பதில் *',
  resetPinTitle: 'ஆஃப்லைன் PIN மீட்டமைப்பு',
  resetViaQuestionTab: 'பாதுகாப்பு கேள்வி',
  resetViaRecoveryCodeTab: 'மீட்பு குறியீடு',
  btnResetPin: 'PIN மீட்டமை',
  pinMismatchError: 'PIN மற்றும் உறுதிப்படுத்தல் PIN பொருந்தவில்லை.',
  pinTooShortError: 'PIN குறைந்தது 4 இலக்கங்கள் இருக்க வேண்டும்.',
  pinInvalidError: 'தவறான நிர்வாக PIN.',
  pinResetFailedError: 'பதில் அல்லது மீட்பு குறியீடு தவறானது.',
  pinSavedToast: 'நிர்வாக PIN புதுப்பிக்கப்பட்டது',
  pinResetSuccessToast: 'நிர்வாக PIN மீட்டமைக்கப்பட்டது',
  languageSettingsTitle: 'மொழி அமைப்புகள்',
  languageSettingsSubtitle: 'வாசிப்பு மற்றும் குரல் மொழியைத் தேர்ந்தெடுக்கவும்',
  btnTestVoice: 'குரலைச் சோதி',
  ttsAvailableMsg: (lang) => `${lang} குரல் இந்த உலாவியில் தயாராக உள்ளது.`,
  ttsUnavailableFallback: (lang) =>
    `${lang} குரல் இந்த உலாவியில் இல்லை. திரை ${lang} இல் உள்ளது.`,
  settingLargeTextTitle: 'பெரிய எழுத்து',
  settingLargeTextSubtitle: 'எளிதில் பார்க்க பெரிய எழுத்துக்கள்',
  settingVoiceTitle: 'குரல் வழிகாட்டி',
  settingVoiceSubtitle: 'மருந்து, பெட்டி & உணவு நேரம் சொல்லும்',
  settingBackgroundAlarmsTitle: 'ஆஃப்லைன் பின்னணி அலாரம்',
  settingBackgroundAlarmsSubtitle: 'செயலி மூடியிருந்தாலும் அலாரம் ஒலிக்கும் (Android)',
  settingHideMedNamesTitle: 'மருந்து பெயர்களை மறை',
  settingHideMedNamesSubtitle: 'மருந்து படம், நிறம் & நேரம் மட்டும் காட்டு',
  toggleOn: 'ஆன்',
  toggleOff: 'ஆஃப்',
  btnTestBackgroundReminder: 'சோதனை நினைவூட்டல் (5 வினாடி)',
  aboutMediMitraTitle: 'மெடிமித்ரா பற்றி',
  aboutDevelopingSchoolLabel: 'உருவாக்கிய பள்ளி: ZPHS Vijalapuram - PMSHRI School',
  aboutMentorLabel: 'வழிகாட்டுதல் நிறுவனம்: Kuppam Engineering College',
  btnViewSplashScreen: 'வரவேற்புத் திரை',
  voiceGuidanceTitle: 'குரல் வழிகாட்டி',
  toastRecordedTaken: (med) => `பதிவு: ${med} எடுக்கப்பட்டது`,
  toastRemindLater: '15 நிமிடங்களில் மீண்டும் நினைவூட்டுவோம்',
  toastHelpRequested: (pat) => `${pat} க்கு உதவி கோரப்பட்டது`,
  toastAddedMedicine: (med, pat, boxWord, code) =>
    `${pat} க்கு ${med} (${boxWord} ${code}) சேர்க்கப்பட்டது`,
  toastUpdatedMedicine: (med, pat) => `${pat} க்கு ${med} புதுப்பிக்கப்பட்டது`,
  toastDeletedMedicine: (med, pat) => `${pat} க்கு ${med} நீக்கப்பட்டது`,
  toastSavedPatient: (name) => `${name} விவரம் சேமிக்கப்பட்டது`,
  toastDeletedPatient: 'நோயாளி நீக்கப்பட்டார்',
  toastSwitchedPatient: (name) => `செயலில் உள்ள நோயாளி: ${name}`,
  toastLanguageChanged: (native) => `மொழி ${native} ஆக மாற்றப்பட்டது`,
  toastTestReminderScheduled: '5 வினாடிகளில் சோதனை நினைவூட்டல் வரும்',
  toastAlreadyConfirmedTaken: (med) => `${med} ஏற்கனவே எடுக்கப்பட்டதாகப் பதிவு செய்யப்பட்டுள்ளது.`,
  toastEnterPatientName: 'நோயாளியின் முழு பெயரை உள்ளிடவும்.',
  toastInvalidDob: 'சரியான பிறந்த தேதியை (YYYY-MM-DD) உள்ளிடவும்.',
  toastEnterEmergencyContact: 'அவசர தொடர்பு பெயர் மற்றும் எண்ணை உள்ளிடவும்.',
  notifOpenBox: (med, dosage, color, boxWord, code, food) =>
    `${med} (${dosage}) · ${color} ${boxWord} ${code} · ${food}`,
  offlineBanner: 'ஆஃப்லைன் நிலை — உள்ளூர் தரவு செயலில் உள்ளது',
  validationErrors: {
    MISSING_NAME: 'மருந்தின் பெயரை உள்ளிடவும்.',
    MISSING_STRENGTH: 'மருந்து அளவை உள்ளிடவும்.',
    MISSING_DOSAGE: 'மருந்து அளவை உள்ளிடவும்.',
    INVALID_START_DATE: 'சரியான தொடக்கத் தேதியை உள்ளிடவும்.',
    INVALID_END_DATE: 'முடிவு தேதி தொடக்கத் தேதிக்குப் பின் இருக்க வேண்டும்.',
    MISSING_WEEKDAYS: 'குறைந்தது ஒரு நாளையாவது தேர்ந்தெடுக்கவும்.',
    INVALID_INTERVAL: 'இடைவெளி குறைந்தது 1 நாளாக இருக்க வேண்டும்.',
    INVALID_TIMES: 'குறைந்தது ஒரு நேரத்தையாவது சேர்க்கவும்.',
    DUPLICATE_TIME_IN_FORM: 'ஒரே நேரம் மீண்டும் உள்ளது.',
    MISSING_CUSTOM_FOOD_INSTRUCTION: 'மருத்துவரின் சிறப்பு அறிவுரையை உள்ளிடவும்.',
    DUPLICATE_PATIENT_SCHEDULE: 'நகல் அட்டவணை: இந்த நேரத்தில் இந்த மருந்து ஏற்கனவே உள்ளது.',
  },
};

const KANNADA: AppStrings = {
  ...ENGLISH,
  appName: 'ಮೆಡಿಮಿತ್ರ',
  tagline: 'ನಿಮ್ಮ ನಂಬಿಕೆಯ ಔಷಧಿ ಸಹಾಯಕ',
  btnContinue: 'ಮುಂದುವರಿಸಿ',
  diceLogoAlt: 'ಅಧಿಕೃತ DICE ಪ್ರೋಗ್ರಾಂ ಲೋಗೋ',
  navHome: 'ಮುಖಪುಟ',
  navBox: 'ಔಷಧಿ ಬಾಕ್ಸ್',
  navHistory: 'ಇತಿಹಾಸ',
  navProfile: 'ಪ್ರೊಫೈಲ್',
  navLanguage: 'ಭಾಷೆ',
  onboardingWelcomeTitle: 'ಮೆಡಿಮಿತ್ರಗೆ ಸ್ವಾಗತ',
  onboardingWelcomeSubtitle: 'ಇಂಟರ್ನೆಟ್ ಇಲ್ಲದೆ ನಿಮ್ಮ ಕುಟುಂಬಕ್ಕಾಗಿ ಸರಳ ಔಷಧಿ ಬಾಕ್ಸ್ ಮತ್ತು ಧ್ವನಿ ಮಾರ್ಗದರ್ಶನ.',
  onboardingStepLanguageTitle: 'ನಿಮ್ಮ ಭಾಷೆಯನ್ನು ಆಯ್ಕೆಮಾಡಿ',
  onboardingStepPinTitle: 'ನಿರ್ವಹಣೆ PIN ಹೊಂದಿಸಿ',
  onboardingStepPinSubtitle:
    'ರೋಗಿಗಳು ಮತ್ತು ಔಷಧಿಗಳನ್ನು ಬದಲಾಯಿಸಲು PIN ಅಗತ್ಯ. ಔಷಧಿ ತೆಗೆದುಕೊಳ್ಳಲು ರೋಗಿಗೆ PIN ಬೇಡ.',
  onboardingStepPatientTitle: 'ಮೊದಲ ರೋಗಿಯ ಪ್ರೊಫೈಲ್ ಸೇರಿಸಿ',
  onboardingStepPatientSubtitle:
    'ಮೊದಲ ರೋಗಿಯ ವಿವರಗಳನ್ನು ನಮೂದಿಸಿ. ಯಾವುದೇ ಮಾದರಿ ಔಷಧಿಗಳು ಇರುವುದಿಲ್ಲ.',
  onboardingBtnGetStarted: 'ಪ್ರಾರಂಭಿಸಿ',
  onboardingBtnBack: 'ಹಿಂದೆ',
  onboardingBtnFinish: 'ಉಳಿಸಿ & ತೆರೆಯಿರಿ',
  greetingMorning: (name) => `ಶುಭೋದಯ, ${name}!`,
  greetingAfternoon: (name) => `ಶುಭ ಮಧ್ಯಾಹ್ನ, ${name}!`,
  greetingEvening: (name) => `ಶುಭ ಸಂಜೆ, ${name}!`,
  greetingNight: (name) => `ಶುಭ ರಾತ್ರಿ, ${name}!`,
  todayProgressLabel: (completed, total) => `${completed}/${total} ಪೂರ್ಣಗೊಂಡಿದೆ`,
  switchPatientBtn: 'ರೋಗಿಯನ್ನು ಬದಲಿಸಿ',
  selectPatientTitle: 'ರೋಗಿಯನ್ನು ಆಯ್ಕೆಮಾಡಿ',
  managePatientsBtn: 'ರೋಗಿಗಳ ನಿರ್ವಹಣೆ',
  addPatientBtn: '+ ರೋಗಿ ಸೇರಿಸಿ',
  noPatientsYetTitle: 'ಇನ್ನೂ ರೋಗಿಯ ಪ್ರೊಫೈಲ್ ಇಲ್ಲ',
  noPatientsYetSubtitle: 'ಪ್ರಾರಂಭಿಸಲು ಮೊದಲ ರೋಗಿಯನ್ನು ಸೇರಿಸಿ.',
  currentMedicineHeader: 'ಪ್ರಸ್ತುತ ಔಷಧಿ',
  currentStatusLabels: {
    DUE_NOW: 'ಈಗ ತೆಗೆದುಕೊಳ್ಳಬೇಕು',
    OVERDUE: 'ತಡವಾಗಿದೆ',
    UPCOMING: 'ಮುಂದಿನ ಡೋಸ್',
    ALL_COMPLETED: 'ಪೂರ್ಣಗೊಂಡಿದೆ',
    NO_SCHEDULE: 'ವೇಳಾಪಟ್ಟಿ ಇಲ್ಲ',
  },
  allScheduledCompletedTitle: 'ನಿಗದಿತ ಎಲ್ಲಾ ಔಷಧಿಗಳು ಪೂರ್ಣಗೊಂಡಿವೆ',
  allScheduledCompletedSubtitle: 'ಇಂದಿನ ಎಲ್ಲಾ ಔಷಧಿಗಳನ್ನು ನೀವು ದೃಢೀಕರಿಸಿದ್ದೀರಿ.',
  noScheduleTodayTitle: 'ಇನ್ನೂ ಔಷಧಿ ವೇಳಾಪಟ್ಟಿ ಇಲ್ಲ',
  noScheduleTodaySubtitle: 'ಔಷಧಿ ಸೇರಿಸಲು ನಿರ್ವಹಣೆ PIN ಬಳಸಿ ಔಷಧಿ ಸೇರಿಸಿ ಒತ್ತಿರಿ.',
  simultaneousDosesLabel: (count, time) => `${time} ಕ್ಕೆ ${count} ಔಷಧಿಗಳು`,
  nextDoseAtLabel: (time) => `ಮುಂದಿನ ಡೋಸ್ ${time} ಕ್ಕೆ`,
  patientHomeBoxPrompt: 'ಔಷಧಿ ಬಾಕ್ಸ್‌ಗಳು',
  tapTimeOfDay: 'ಔಷಧಿಗಳನ್ನು ನೋಡಲು ಬಾಕ್ಸ್ ಒತ್ತಿರಿ',
  hearInstructions: 'ಸೂಚನೆಗಳನ್ನು ಕೇಳಿ',
  hearShort: 'ಕೇಳಿ',
  openMedicineBtn: 'ಔಷಧಿ ತೆರೆಯಿರಿ',
  timeNames: { A: 'ಬೆಳಿಗ್ಗೆ', B: 'ಮಧ್ಯಾಹ್ನ', C: 'ಸಂಜೆ', D: 'ರಾತ್ರಿ' },
  colorNames: { A: 'ಹಳದಿ', B: 'ಗುಲಾಬಿ', C: 'ನೀಲಿ', D: 'ನೇರಳೆ' },
  boxWord: 'ಬಾಕ್ಸ್',
  sectionLabel: 'ವಿಭಾಗ',
  foodLabels: {
    'Before Food': 'ಊಟದ ಮೊದಲು',
    'After Food': 'ಊಟದ ನಂತರ',
    'With Food': 'ಊಟದ ಜೊತೆಗೆ',
    'Empty Stomach': 'ಖಾಲಿ ಹೊಟ್ಟೆಯಲ್ಲಿ',
    'No Food Restriction': 'ಯಾವಾಗ ಬೇಕಾದರೂ',
    'Custom Doctor Instructions': 'ವೈದ್ಯರ ವಿಶೇಷ ಸೂಚನೆ',
  },
  foodNotes: {
    'Before Food': 'ತಿನ್ನುವ ಮೊದಲು ತೆಗೆದುಕೊಳ್ಳಿ.',
    'After Food': 'ತಿಂದ ನಂತರ ತೆಗೆದುಕೊಳ್ಳಿ.',
    'With Food': 'ತಿನ್ನುವಾಗ ತೆಗೆದುಕೊಳ್ಳಿ.',
    'Empty Stomach': 'ಉಪಹಾರದ ಮೊದಲು.',
    'No Food Restriction': 'ಊಟದ ಜೊತೆ ಅಥವಾ ಇಲ್ಲದೆ.',
    'Custom Doctor Instructions': 'ವೈದ್ಯರ ವಿಶೇಷ ಸೂಚನೆ ಪಾಲಿಸಿ.',
  },
  statusLabels: {
    'Due Now': 'ಈಗ ತೆಗೆದುಕೊಳ್ಳಬೇಕು',
    Taken: 'ತೆಗೆದುಕೊಂಡಿದ್ದಾರೆ',
    'Remind Later': 'ನಂತರ ನೆನಪಿಸು',
    Missed: 'ತಪ್ಪಿದೆ',
    'Help Requested': 'ಸಹಾಯ ಬೇಕು',
  },
  styleLabels: {
    white_strip: 'ಬಿಳಿ ಸ್ಟ್ರಿಪ್',
    peach_strip: 'ಕಿತ್ತಳೆ ಸ್ಟ್ರಿಪ್',
    oval_strip: 'ನೀಲಿ ಸ್ಟ್ರಿಪ್',
    yellow_strip: 'ಹಳದಿ ಸ್ಟ್ರಿಪ್',
    calcium_bottle: 'ಬಾಟಲ್',
    pink_strip: 'ಗುಲಾಬಿ ಸ್ಟ್ರಿಪ್',
    capsule_strip: 'ಕ್ಯಾಪ್ಸೂಲ್‌ಗಳು',
  },
  medicineTimeTitle: 'ಔಷಧಿ ಸಮಯ',
  noReminderSubtitle: 'ಜ್ಞಾಪನೆ ಇಲ್ಲ',
  allCompletedToday: 'ನಿಗದಿತ ಎಲ್ಲಾ ಔಷಧಿಗಳು ಪೂರ್ಣಗೊಂಡಿವೆ.',
  hearReminderAgain: 'ಮತ್ತೆ ಕೇಳಿ',
  btnTaken: 'ತೆಗೆದುಕೊಂಡೆ',
  btnRemindMeLater: 'ನಂತರ ನೆನಪಿಸಿ',
  btnNeedHelp: 'ಸಹಾಯ ಬೇಕು',
  safetyBannerReminder: 'ರೋಗಿ ದೃಢೀಕರಣ ಮಾತ್ರ · ತಪ್ಪಿದ ಡೋಸ್ ಎರಡು ಪಟ್ಟು ಮಾಡಬೇಡಿ.',
  helpDialogTitle: 'ಸಹಾಯ ಬೇಕು',
  helpDialogSubtitle: (contactName, phone) => `ತುರ್ತು ಸಂಪರ್ಕ: ${contactName} (${phone})`,
  helpNoEmergencyContact: 'ಈ ರೋಗಿಗೆ ತುರ್ತು ಫೋನ್ ಸಂಖ್ಯೆ ಉಳಿಸಿಲ್ಲ.',
  helpReasons: [
    'ಔಷಧಿ ಬಾಕ್ಸ್ ತೆರೆಯಲು ಆಗುತ್ತಿಲ್ಲ',
    'ಊಟದ ಸಮಯ ಖಚಿತವಾಗಿಲ್ಲ',
    'ತಲೆಸುತ್ತು ಅಥವಾ ಅಸ್ವಸ್ಥತೆ ಇದೆ',
  ],
  callEmergencyContactBtn: 'ತುರ್ತು ಸಂಖ್ಯೆಗೆ ಕರೆ ಮಾಡಿ',
  btnCancel: 'ರದ್ದು',
  myMedicineBoxTitle: 'ನನ್ನ ಔಷಧಿ ಬಾಕ್ಸ್',
  boxColorsSubtitle: 'ಹಳದಿ · ಗುಲಾಬಿ · ನೀಲಿ · ನೇರಳೆ',
  hearBoxGuide: 'ಬಾಕ್ಸ್ ಮಾರ್ಗದರ್ಶಿ ಕೇಳಿ',
  boxTapPrompt: 'ಔಷಧಿಗಳನ್ನು ನೋಡಲು ಮೇಲಿನ ಬಾಕ್ಸ್ ಒತ್ತಿರಿ.',
  noMedicinesInSection: (name) => `${name} ಅವರಿಗೆ ಈ ಬಾಕ್ಸ್‌ನಲ್ಲಿ ಔಷಧಿಗಳಿಲ್ಲ.`,
  addMedicineBtn: '+ ಔಷಧಿ ಸೇರಿಸಿ',
  manageMedicinesBtn: 'ಔಷಧಿ ನಿರ್ವಹಣೆ',
  btnClose: 'ಮುಚ್ಚಿ',
  medicineHistoryTitle: 'ಔಷಧಿ ಇತಿಹಾಸ',
  intakeLogSubtitle: (name) => `${name} · ದಾಖಲೆಗಳು`,
  hearHistoryGuide: 'ಇತಿಹಾಸ ಕೇಳಿ',
  safetyBannerHistory: 'ತಪ್ಪಿದ ಡೋಸ್ ಅನ್ನು ಎಂದಿಗೂ ದ್ವಿಗುಣಗೊಳಿಸಬೇಡಿ.',
  metricTakenTitle: 'ತೆಗೆದುಕೊಂಡವು',
  metricPatientConfirmation: 'ರೋಗಿ ದೃಢೀಕರಣ',
  metricLaterMissedTitle: 'ನಂತರ / ತಪ್ಪಿದವು',
  metricHelpAlertsLabel: 'ಸಹಾಯ / ಮುಂದೂಡಿದೆ',
  noHistoryRecorded: (name) => `${name} ಅವರಿಗೆ ಇನ್ನೂ ಇತಿಹಾಸವಿಲ್ಲ.`,
  historyFilterAll: 'ಎಲ್ಲಾ',
  historyConfirmedBy: (name) => `ದೃಢೀಕರಿಸಲಾಗಿದೆ · ${name}`,
  historySnoozedBy: (name) => `ನಂತರ ನೆನಪಿಸು · ${name}`,
  historyHelpBy: (reason) => `ಸಹಾಯ ಕೇಳಲಾಗಿದೆ: ${reason}`,
  historyMissedNote: 'ಡಬಲ್ ಡೋಸ್ ಬೇಡ',
  profileSettingsTitle: 'ಪ್ರೊಫೈಲ್ ಮತ್ತು ಸೆಟ್ಟಿಂಗ್‌ಗಳು',
  patientFormAddTitle: 'ರೋಗಿ ಪ್ರೊಫೈಲ್ ಸೇರಿಸಿ',
  patientFormEditTitle: 'ರೋಗಿ ವಿವರ ತಿದ್ದುಪಡಿ',
  patientFullNameLabel: 'ರೋಗಿಯ ಪೂರ್ಣ ಹೆಸರು *',
  patientDobLabel: 'ಜನ್ಮ ದಿನಾಂಕ (YYYY-MM-DD) *',
  calculatedAgeLabel: (age) => `ವಯಸ್ಸು: ${age} ವರ್ಷಗಳು`,
  genderLabel: 'ಲಿಂಗ',
  genders: { Male: 'ಪುರುಷ', Female: 'ಮಹಿಳೆ', Other: 'ಇತರೆ' },
  bloodGroupOptionalLabel: 'ರಕ್ತದ ಗುಂಪು (ಐಚ್ಛಿಕ)',
  bloodGroupUnspecified: 'ನಮೂದಿಸಿಲ್ಲ',
  emergencyContactNameLabel: 'ತುರ್ತು ಸಂಪರ್ಕದ ಹೆಸರು *',
  emergencyContactPhoneLabel: 'ತುರ್ತು ಸಂಪರ್ಕ ಸಂಖ್ಯೆ *',
  preferredLanguageLabel: 'ಆದ್ಯತೆಯ ಭಾಷೆ',
  patientPhotoSectionTitle: 'ರೋಗಿಯ ಭಾವಚಿತ್ರ',
  patientPhotoHint: 'ಮುಖಪುಟದ ಮೇಲ್ಭಾಗದಲ್ಲಿ ಕಾಣುವ ಫೋಟೋ ಸೇರಿಸಿ.',
  btnTakePhoto: 'ಫೋಟೋ ತೆಗೆಯಿರಿ',
  btnUploadPhoto: 'ಫೋಟೋ ಆರಿಸಿ',
  btnRemovePhoto: 'ಫೋಟೋ ತೆಗೆಯಿರಿ',
  btnSavePatient: 'ಪ್ರೊಫೈಲ್ ಉಳಿಸಿ',
  deletePatientBtn: 'ರೋಗಿಯನ್ನು ಅಳಿಸಿ',
  deletePatientDialogTitle: 'ರೋಗಿಯನ್ನು ಅಳಿಸಿ',
  deletePatientQuestion: 'ನೀವು ಖಚಿತವಾಗಿ ಈ ರೋಗಿಯನ್ನು ಅಳಿಸಲು ಬಯಸುವಿರಾ?',
  deletePatientWarning: 'ಈ ಸಾಧನದಲ್ಲಿರುವ ಈ ರೋಗಿಯ ಎಲ್ಲಾ ಔಷಧಿಗಳು ಮತ್ತು ಇತಿಹಾಸ ಅಳಿಸಲ್ಪಡುತ್ತದೆ.',
  manageMedicinesTitle: 'ಔಷಧಿ ನಿರ್ವಹಣೆ',
  addMedicineTitle: 'ಔಷಧಿ ಸೇರಿಸಿ',
  editMedicineTitle: 'ಔಷಧಿ ತಿದ್ದುಪಡಿ',
  medicinePhotoLabel: 'ಔಷಧಿ ಸ್ಟ್ರಿಪ್ / ಬಾಟಲ್ ಫೋಟೋ *',
  medicinePreviewFallback: 'ಔಷಧಿ ಫೋಟೋ',
  defaultStripLookLabel: 'ಅಥವಾ ಮಾದರಿ ನೋಟ ಆರಿಸಿ:',
  medicineNameLabel: 'ಔಷಧಿ ಹೆಸರು *',
  medicineNamePlaceholder: 'ಉದಾ. Metformin ER',
  strengthLabel: 'ಶಕ್ತಿ (Strength) *',
  strengthPlaceholder: 'ಉದಾ. 500 mg',
  dosageLabel: 'ಪ್ರಮಾಣ *',
  dosagePlaceholder: 'ಉದಾ. 1 ಮಾತ್ರೆ',
  medicineFormLabel: 'ಔಷಧಿ ರೂಪ *',
  medicineForms: {
    Tablet: 'ಮಾತ್ರೆ',
    Capsule: 'ಕ್ಯಾಪ್ಸೂಲ್',
    Syrup: 'ಸಿರಪ್',
    Injection: 'ಇಂಜೆಕ್ಷನ್',
    Drops: 'ಹನಿಗಳು',
    Inhaler: 'ಇನ್ಹೇಲರ್',
    Other: 'ಇತರೆ',
  },
  reminderTimeLabel: 'ಸಮಯ',
  timeAndBoxSectionLabel: 'ಸಮಯ ಮತ್ತು ಬಾಕ್ಸ್ ವಿಭಾಗ',
  foodTimingInstructionLabel: 'ಊಟದ ಸಮಯ ಸೂಚನೆ',
  chooseFoodTimingDesc: 'ಊಟದ ಸಮಯ ಆರಿಸಿ',
  customFoodInstructionLabel: 'ವೈದ್ಯರ ವಿಶೇಷ ಸೂಚನೆ *',
  customFoodInstructionPlaceholder: 'ಉದಾ. ರಾತ್ರಿ ಊಟದ 30 ನಿಮಿಷ ನಂತರ',
  startDateLabel: 'ಪ್ರಾರಂಭ ದಿನಾಂಕ *',
  endDateLabel: 'ಕೊನೆಯ ದಿನಾಂಕ',
  ongoingTreatmentLabel: 'ನಿರಂತರ ಚಿಕಿತ್ಸೆ',
  scheduleTypeLabel: 'ವೇಳಾಪಟ್ಟಿ ಪ್ರಕಾರ *',
  scheduleTypeEveryDay: 'ಪ್ರತಿದಿನ',
  scheduleTypeWeekdays: 'ಆಯ್ದ ದಿನಗಳು',
  scheduleTypeCustom: 'ವಿಶೇಷ ಪುನರಾವರ್ತನೆ',
  customIntervalDaysLabel: 'ಪ್ರತಿ ಎಷ್ಟು ದಿನಗಳಿಗೆ',
  weekdaysLabel: 'ದಿನಗಳನ್ನು ಆರಿಸಿ *',
  weekdayShortNames: {
    MON: 'ಸೋಮ',
    TUE: 'ಮಂಗಳ',
    WED: 'ಬುಧ',
    THU: 'ಗುರು',
    FRI: 'ಶುಕ್ರ',
    SAT: 'ಶನಿ',
    SUN: 'ಭಾನು',
  },
  scheduledTimesLabel: 'ನಿಗದಿತ ಸಮಯಗಳು *',
  addTimeSlotBtn: '+ ಸಮಯ ಸೇರಿಸಿ',
  removeTimeSlotBtn: 'ತೆಗೆಯಿರಿ',
  reminderRepeatLabel: 'ದೃಢೀಕರಿಸದಿದ್ದರೆ ಮತ್ತೆ ನೆನಪಿಸಿ',
  repeatNoneLabel: 'ಪುನರಾವರ್ತನೆ ಇಲ್ಲ',
  repeatEvery10Label: 'ಪ್ರತಿ 10 ನಿಮಿಷಕ್ಕೆ',
  repeatEvery15Label: 'ಪ್ರತಿ 15 ನಿಮಿಷಕ್ಕೆ',
  additionalInstructionsLabel: 'ಹೆಚ್ಚುವರಿ ಸೂಚನೆಗಳು (ಐಚ್ಛಿಕ)',
  additionalInstructionsPlaceholder: 'ಉದಾ. ಒಂದು ಗ್ಲಾಸ್ ನೀರಿನೊಂದಿಗೆ',
  prescriptionRefLabel: 'ಚೀಟಿ ಸಂಖ್ಯೆ (ಐಚ್ಛಿಕ)',
  doctorNameLabel: 'ವೈದ್ಯರ ಹೆಸರು (ಐಚ್ಛಿಕ)',
  saveToBoxBtn: (color, boxWord, code) => `${color} ${boxWord} ${code} ಗೆ ಉಳಿಸಿ`,
  btnUpdateMedicine: 'ಬದಲಾವಣೆ ಉಳಿಸಿ',
  btnEditMedicine: 'ತಿದ್ದುಪಡಿ',
  btnDeleteMedicine: 'ಅಳಿಸಿ',
  deleteMedDialogTitle: 'ಔಷಧಿ ಅಳಿಸಿ',
  deleteMedQuestion: 'ನೀವು ಖಚಿತವಾಗಿ ಈ ಔಷಧಿಯನ್ನು ಅಳಿಸಲು ಬಯಸುವಿರಾ?',
  deleteMedPatientLabel: 'ರೋಗಿ',
  deleteMedNameLabel: 'ಔಷಧಿ',
  deleteMedStrengthLabel: 'ಶಕ್ತಿ',
  deleteMedDoctorWarning: 'ಔಷಧಿಯನ್ನು ಅಳಿಸುವುದರಿಂದ ಭವಿಷ್ಯದ ಜ್ಞಾಪನೆಗಳು ಮಾತ್ರ ನಿಲ್ಲುತ್ತವೆ.',
  btnConfirmDelete: 'ಅಳಿಸಿ',
  btnCancelUpper: 'ರದ್ದು',
  foodTimingTitle: 'ಊಟದ ಸಮಯ',
  foodTimingSubtitle: 'ಔಷಧಿ ತೆಗೆದುಕೊಳ್ಳುವ ಸಮಯ ಆರಿಸಿ',
  confirmFoodTiming: (label) => `ದೃಢೀಕರಿಸಿ: ${label}`,
  pinProtectionTitle: 'ಸ್ಥಳೀಯ ನಿರ್ವಹಣೆ PIN',
  pinUnlockedBadge: 'ತೆರೆದಿದೆ',
  pinLockedBadge: 'ಲಾಕ್ ಆಗಿದೆ',
  lockManagementBtn: 'ನಿರ್ವಹಣೆ ಲಾಕ್ ಮಾಡಿ',
  unlockManagementTitle: 'ನಿರ್ವಹಣೆ PIN ನಮೂದಿಸಿ',
  unlockManagementSubtitle: 'ರೋಗಿ ಅಥವಾ ಔಷಧಿಗಳನ್ನು ಬದಲಾಯಿಸಲು ನಿರ್ವಹಣೆ PIN ಅಗತ್ಯ.',
  pinLabel: 'ನಿರ್ವಹಣೆ PIN (4+ ಅಂಕೆಗಳು) *',
  newPinLabel: 'ಹೊಸ PIN (4+ ಅಂಕೆಗಳು)',
  confirmPinLabel: 'PIN ದೃಢೀಕರಿಸಿ *',
  currentPinLabel: 'ಪ್ರಸ್ತುತ PIN',
  unlockBtn: 'ತೆರೆಯಿರಿ',
  forgotPinBtn: 'PIN ಮರೆತಿರಾ? ಆಫ್‌ಲೈನ್ ಮರುಹೊಂದಿಸಿ',
  changePinBtn: 'PIN ಬದಲಿಸಿ / ಮರುಹೊಂದಿಸಿ',
  recoveryCodeTitle: 'ನಿಮ್ಮ ಆಫ್‌ಲೈನ್ ರಿಕವರಿ ಕೋಡ್ ಉಳಿಸಿ',
  recoveryCodeNotice: 'ಈ ಕೋಡ್ ಅನ್ನು ಸುರಕ್ಷಿತವಾಗಿ ಬರೆದಿಡಿ. PIN ಮರೆತಾಗ ಆಫ್‌ಲೈನ್‌ನಲ್ಲಿ ಮರುಹೊಂದಿಸಬಹುದು.',
  recoveryCodeLabel: 'ಆಫ್‌ಲೈನ್ ರಿಕವರಿ ಕೋಡ್',
  securityQuestionLabel: 'ಭದ್ರತಾ ಪ್ರಶ್ನೆ *',
  securityQuestions: [
    'ನಿಮ್ಮ ಹುಟ್ಟೂರಿನ ಹೆಸರೇನು?',
    'ನಿಮ್ಮ ಮೊದಲ ಶಾಲೆಯ ಹೆಸರೇನು?',
    'ನಿಮ್ಮ ನೆಚ್ಚಿನ ಬಣ್ಣ ಅಥವಾ ಹಣ್ಣು ಯಾವುದು?',
  ],
  securityAnswerLabel: 'ಭದ್ರತಾ ಉತ್ತರ *',
  resetPinTitle: 'ಆಫ್‌ಲೈನ್ PIN ಮರುಹೊಂದಿಸಿ',
  resetViaQuestionTab: 'ಭದ್ರತಾ ಪ್ರಶ್ನೆ',
  resetViaRecoveryCodeTab: 'ರಿಕವರಿ ಕೋಡ್',
  btnResetPin: 'PIN ಮರುಹೊಂದಿಸಿ',
  pinMismatchError: 'PIN ಮತ್ತು ದೃಢೀಕರಣ PIN ಹೊಂದಿಕೆಯಾಗುತ್ತಿಲ್ಲ.',
  pinTooShortError: 'PIN ಕನಿಷ್ಠ 4 ಅಂಕೆಗಳು ಇರಬೇಕು.',
  pinInvalidError: 'ತಪ್ಪಾದ ನಿರ್ವಹಣೆ PIN.',
  pinResetFailedError: 'ಉತ್ತರ ಅಥವಾ ರಿಕವರಿ ಕೋಡ್ ತಪ್ಪಾಗಿದೆ.',
  pinSavedToast: 'ನಿರ್ವಹಣೆ PIN ನವೀಕರಿಸಲಾಗಿದೆ',
  pinResetSuccessToast: 'ನಿರ್ವಹಣೆ PIN ಮರುಹೊಂದಿಸಲಾಗಿದೆ',
  languageSettingsTitle: 'ಭಾಷಾ ಸೆಟ್ಟಿಂಗ್‌ಗಳು',
  languageSettingsSubtitle: 'ಓದಲು ಮತ್ತು ಧ್ವನಿ ಭಾಷೆಯನ್ನು ಆಯ್ಕೆಮಾಡಿ',
  btnTestVoice: 'ಧ್ವನಿ ಪರೀಕ್ಷಿಸಿ',
  ttsAvailableMsg: (lang) => `${lang} ಧ್ವನಿ ಈ ಬ್ರೌಸರ್‌ನಲ್ಲಿ ಸಿದ್ಧವಾಗಿದೆ.`,
  ttsUnavailableFallback: (lang) =>
    `${lang} ಧ್ವನಿ ಈ ಬ್ರೌಸರ್‌ನಲ್ಲಿ ಇಲ್ಲ. ಪರದೆ ${lang} ನಲ್ಲಿ ಇದೆ.`,
  settingLargeTextTitle: 'ದೊಡ್ಡ ಅಕ್ಷರಗಳು',
  settingLargeTextSubtitle: 'ಸುಲಭವಾಗಿ ಓದಲು ದೊಡ್ಡ ಫಾಂಟ್',
  settingVoiceTitle: 'ಧ್ವನಿ ಮಾರ್ಗದರ್ಶನ',
  settingVoiceSubtitle: 'ಔಷಧಿ, ಬಾಕ್ಸ್ ಮತ್ತು ಊಟದ ಸಮಯ ಹೇಳುತ್ತದೆ',
  settingBackgroundAlarmsTitle: 'ಆಫ್‌ಲೈನ್ ಹಿನ್ನೆಲೆ ಜ್ಞಾಪನೆಗಳು',
  settingBackgroundAlarmsSubtitle: 'ಆ್ಯಪ್ ಮುಚ್ಚಿದ್ದರೂ ಅಲಾರಂ ಬಾರಿಸುತ್ತದೆ (Android)',
  settingHideMedNamesTitle: 'ಔಷಧಿ ಹೆಸರು ಮರೆಮಾಡಿ',
  settingHideMedNamesSubtitle: 'ಫೋಟೋ, ಬಣ್ಣ ಮತ್ತು ಸಮಯ ಮಾತ್ರ ತೋರಿಸಿ',
  toggleOn: 'ಆನ್',
  toggleOff: 'ಆಫ್',
  btnTestBackgroundReminder: 'ಪರೀಕ್ಷಾ ಜ್ಞಾಪನೆ (5ಸೆ)',
  aboutMediMitraTitle: 'ಮೆಡಿಮಿತ್ರ ಬಗ್ಗೆ',
  aboutDevelopingSchoolLabel: 'ನಿರ್ಮಾಣ ಶಾಲೆ: ZPHS Vijalapuram - PMSHRI School',
  aboutMentorLabel: 'ಮಾರ್ಗದರ್ಶಕ ಸಂಸ್ಥೆ: Kuppam Engineering College',
  btnViewSplashScreen: 'ಸ್ಪ್ಲಾಶ್ ಪರದೆ ನೋಡಿ',
  voiceGuidanceTitle: 'ಧ್ವನಿ ಮಾರ್ಗದರ್ಶನ',
  toastRecordedTaken: (med) => `ದಾಖಲಾಗಿದೆ: ${med} ತೆಗೆದುಕೊಂಡಿದ್ದಾರೆ`,
  toastRemindLater: '15 ನಿಮಿಷಗಳಲ್ಲಿ ಮತ್ತೆ ನೆನಪಿಸುತ್ತೇವೆ',
  toastHelpRequested: (pat) => `${pat} ಗಾಗಿ ಸಹಾಯ ದಾಖಲಾಗಿದೆ`,
  toastAddedMedicine: (med, pat, boxWord, code) =>
    `${pat} ಗಾಗಿ ${med} (${boxWord} ${code}) ಸೇರಿಸಲಾಗಿದೆ`,
  toastUpdatedMedicine: (med, pat) => `${pat} ಗಾಗಿ ${med} ನವೀಕರಿಸಲಾಗಿದೆ`,
  toastDeletedMedicine: (med, pat) => `${pat} ಗಾಗಿ ${med} ಅಳಿಸಲಾಗಿದೆ`,
  toastSavedPatient: (name) => `${name} ಪ್ರೊಫೈಲ್ ಉಳಿಸಲಾಗಿದೆ`,
  toastDeletedPatient: 'ರೋಗಿ ಪ್ರೊಫೈಲ್ ಅಳಿಸಲಾಗಿದೆ',
  toastSwitchedPatient: (name) => `ಸಕ್ರಿಯ ರೋಗಿ: ${name}`,
  toastLanguageChanged: (native) => `ಭಾಷೆಯನ್ನು ${native} ಗೆ ಬದಲಾಯಿಸಲಾಗಿದೆ`,
  toastTestReminderScheduled: '5 ಸೆಕೆಂಡುಗಳಲ್ಲಿ ಪರೀಕ್ಷಾ ಜ್ಞಾಪನೆ ಬರುತ್ತದೆ',
  toastAlreadyConfirmedTaken: (med) => `${med} ಈಗಾಗಲೇ ದಾಖಲಾಗಿದೆ.`,
  toastEnterPatientName: 'ದಯವಿಟ್ಟು ರೋಗಿಯ ಪೂರ್ಣ ಹೆಸರನ್ನು ನಮೂದಿಸಿ.',
  toastInvalidDob: 'ದಯವಿಟ್ಟು ಸರಿಯಾದ ಜನ್ಮ ದಿನಾಂಕ (YYYY-MM-DD) ನಮೂದಿಸಿ.',
  toastEnterEmergencyContact: 'ತುರ್ತು ಸಂಪರ್ಕ ಹೆಸರು ಮತ್ತು ಸಂಖ್ಯೆ ನಮೂದಿಸಿ.',
  notifOpenBox: (med, dosage, color, boxWord, code, food) =>
    `${med} (${dosage}) · ${color} ${boxWord} ${code} · ${food}`,
  offlineBanner: 'ಆಫ್‌ಲೈನ್ ಮೋಡ್ — ಸ್ಥಳೀಯ ಡೇಟಾ ಸಕ್ರಿಯವಾಗಿದೆ',
  validationErrors: {
    MISSING_NAME: 'ದಯವಿಟ್ಟು ಔಷಧಿ ಹೆಸರು ನಮೂದಿಸಿ.',
    MISSING_STRENGTH: 'ದಯವಿಟ್ಟು ಔಷಧಿ ಶಕ್ತಿ ನಮೂದಿಸಿ.',
    MISSING_DOSAGE: 'ದಯವಿಟ್ಟು ಪ್ರಮಾಣ ನಮೂದಿಸಿ.',
    INVALID_START_DATE: 'ಸರಿಯಾದ ಪ್ರಾರಂಭ ದಿನಾಂಕ ನಮೂದಿಸಿ.',
    INVALID_END_DATE: 'ಕೊನೆಯ ದಿನಾಂಕ ಪ್ರಾರಂಭ ದಿನಾಂಕಕ್ಕಿಂತ ಮುಂಚೆ ಇರಬಾರದು.',
    MISSING_WEEKDAYS: 'ಕನಿಷ್ಠ ಒಂದು ದಿನವನ್ನು ಆರಿಸಿ.',
    INVALID_INTERVAL: 'ದಿನಗಳ ಅಂತರ ಕನಿಷ್ಠ 1 ಇರಬೇಕು.',
    INVALID_TIMES: 'ಕನಿಷ್ಠ ಒಂದು ಸಮಯವನ್ನು ಸೇರಿಸಿ.',
    DUPLICATE_TIME_IN_FORM: 'ಒಂದೇ ಸಮಯ ಎರಡು ಬಾರಿ ಇದೆ.',
    MISSING_CUSTOM_FOOD_INSTRUCTION: 'ವೈದ್ಯರ ವಿಶೇಷ ಸೂಚನೆ ನಮೂದಿಸಿ.',
    DUPLICATE_PATIENT_SCHEDULE: 'ನಕಲಿ ವೇಳಾಪಟ್ಟಿ: ಈ ಸಮಯದಲ್ಲಿ ಈ ಔಷಧಿ ಈಗಾಗಲೇ ಇದೆ.',
  },
};

export const TRANSLATIONS: Record<VoiceLanguage, AppStrings> = {
  English: ENGLISH,
  Telugu: TELUGU,
  Tamil: TAMIL,
  Kannada: KANNADA,
};

export function getTimeGreeting(strings: AppStrings, patientName: string): string {
  const hour = new Date().getHours();
  if (hour >= 5 && hour < 12) return strings.greetingMorning(patientName);
  if (hour >= 12 && hour < 17) return strings.greetingAfternoon(patientName);
  if (hour >= 17 && hour < 21) return strings.greetingEvening(patientName);
  return strings.greetingNight(patientName);
}
