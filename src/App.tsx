import React, { useCallback, useEffect, useMemo, useState } from 'react';
import {
  ArrowLeft,
  Grid2x2,
  History,
  Home,
  Phone,
  RotateCcw,
  User,
  Volume2,
  X,
} from 'lucide-react';
import {
  buildDoseInstanceKey,
  calculateAgeFromDob,
  computeDailyDoseInstances,
  computePatientDailyProgress,
  formatActionTime,
  getCurrentTimeMinutes,
  getTodayDateKey,
  normalizeTimeLabel,
  resolveCurrentMedicines,
  validateMedicineFormInput,
} from './data/doseProgress';
import {
  BoxCompartment,
  DoseConfirmationRecord,
  DoseHistoryEntry,
  FamilyPatient,
  FoodInstruction,
  INITIAL_HISTORY,
  INITIAL_PATIENTS,
  INITIAL_SCHEDULES,
  LANGUAGE_OPTIONS,
  MedicationSchedule,
  VoiceLanguage,
} from './data/medicarePreviewData';
import {
  getPatientScopedSchedules,
  requiresManagementPin,
  ScreenId,
} from './data/mediMitraAccess';
import {
  changeManagementPin,
  createPinCredentialStore,
  PinCredentialStore,
  regenerateRecoveryCodeWithPin,
  resetPinWithRecoveryCode,
  resetPinWithSecurityAnswer,
  verifyManagementPin,
} from './data/pinSecurity';
import { TRANSLATIONS } from './data/translations';
import { OnboardingWizard } from './components/OnboardingWizard';
import {
  AddEditMedicineView,
  FoodTimingPickerView,
  ManageMedicinesView,
  ManagePatientsView,
  MedicineFormDraftInput,
  PatientDraftInput,
  PatientProfileFormModal,
  PinSettingsView,
} from './components/PatientManagerViews';
import { PatientViews } from './components/PatientViews';
import { PinGateModal } from './components/PinGateModal';
import { OfflineIndicator } from './components/PWAInstallButton';

const STORAGE_KEY = 'medimitra_standalone_v3';

interface PersistedStandaloneState {
  onboardingComplete: boolean;
  pinStore: PinCredentialStore | null;
  language: VoiceLanguage;
  patients: FamilyPatient[];
  activePatientId: string | null;
  schedules: MedicationSchedule[];
  doseLogs: Record<string, DoseConfirmationRecord>;
  historyEntries: DoseHistoryEntry[];
  largeTextMode: boolean;
  voiceEnabled: boolean;
  backgroundRemindersEnabled: boolean;
  hideMedicineNames: boolean;
}

function loadState(): Partial<PersistedStandaloneState> {
  if (typeof window === 'undefined') return {};
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) return {};
    return JSON.parse(raw) as Partial<PersistedStandaloneState>;
  } catch {
    return {};
  }
}

function formatClockLabel(totalMinutes: number): string {
  const h24 = Math.floor(totalMinutes / 60) % 24;
  const m = totalMinutes % 60;
  const ampm = h24 >= 12 ? 'PM' : 'AM';
  const h12 = h24 % 12 === 0 ? 12 : h24 % 12;
  return `${String(h12).padStart(2, '0')}:${String(m).padStart(2, '0')} ${ampm}`;
}

export default function App() {
  const persisted = useMemo(() => loadState(), []);

  const [showSplash, setShowSplash] = useState(true);
  const [onboardingComplete, setOnboardingComplete] = useState<boolean>(
    persisted.onboardingComplete ?? false
  );
  const [pinStore, setPinStore] = useState<PinCredentialStore | null>(persisted.pinStore ?? null);
  const [isPinUnlocked, setIsPinUnlocked] = useState(false);
  const [pendingPinAction, setPendingPinAction] = useState<(() => void) | null>(null);

  const [language, setLanguage] = useState<VoiceLanguage>(persisted.language ?? 'English');
  const [patients, setPatients] = useState<FamilyPatient[]>(
    Array.isArray(persisted.patients) ? persisted.patients : INITIAL_PATIENTS
  );
  const [activePatientId, setActivePatientId] = useState<string | null>(
    persisted.activePatientId ?? null
  );
  const [schedules, setSchedules] = useState<MedicationSchedule[]>(
    Array.isArray(persisted.schedules) ? persisted.schedules : INITIAL_SCHEDULES
  );
  const [doseLogs, setDoseLogs] = useState<Record<string, DoseConfirmationRecord>>(
    persisted.doseLogs ?? {}
  );
  const [historyEntries, setHistoryEntries] = useState<DoseHistoryEntry[]>(
    Array.isArray(persisted.historyEntries) ? persisted.historyEntries : INITIAL_HISTORY
  );

  const [largeTextMode, setLargeTextMode] = useState<boolean>(persisted.largeTextMode ?? true);
  const [voiceEnabled, setVoiceEnabled] = useState<boolean>(persisted.voiceEnabled ?? true);
  const [backgroundRemindersEnabled, setBackgroundRemindersEnabled] = useState<boolean>(
    persisted.backgroundRemindersEnabled ?? true
  );
  const [hideMedicineNames, setHideMedicineNames] = useState<boolean>(
    persisted.hideMedicineNames ?? false
  );

  const [todayDateKey, setTodayDateKey] = useState<string>(() => getTodayDateKey());
  const [nowMinutes, setNowMinutes] = useState<number>(() => getCurrentTimeMinutes());

  const [screen, setScreen] = useState<ScreenId>('patient_home');
  const [selectedBox, setSelectedBox] = useState<BoxCompartment | null>('A');
  const [historyFilter, setHistoryFilter] = useState<'ALL' | DoseHistoryEntry['status']>('ALL');
  const [activeReminderKey, setActiveReminderKey] = useState<{
    scheduleId: string;
    slotTime: string;
  } | null>(null);

  const [editingScheduleId, setEditingScheduleId] = useState<string | null>(null);
  const [foodDraft, setFoodDraft] = useState<FoodInstruction>('After Food');
  const [customFoodDraft, setCustomFoodDraft] = useState('');
  const [formValidationError, setFormValidationError] = useState<string | null>(null);

  const [showEditActivePatientModal, setShowEditActivePatientModal] = useState(false);
  const [helpModalTarget, setHelpModalTarget] = useState<{
    scheduleId: string;
    slotTime: string;
  } | null>(null);
  const [toast, setToast] = useState<string | null>(null);
  const [hasMatchingTtsVoice, setHasMatchingTtsVoice] = useState(true);
  const [showResetConfirm, setShowResetConfirm] = useState(false);

  const t = TRANSLATIONS[language];

  // Auto-persist to localStorage
  useEffect(() => {
    try {
      const payload: PersistedStandaloneState = {
        onboardingComplete,
        pinStore,
        language,
        patients,
        activePatientId,
        schedules,
        doseLogs,
        historyEntries,
        largeTextMode,
        voiceEnabled,
        backgroundRemindersEnabled,
        hideMedicineNames,
      };
      window.localStorage.setItem(STORAGE_KEY, JSON.stringify(payload));
    } catch {
      // Ignore storage quota issues gracefully
    }
  }, [
    onboardingComplete,
    pinStore,
    language,
    patients,
    activePatientId,
    schedules,
    doseLogs,
    historyEntries,
    largeTextMode,
    voiceEnabled,
    backgroundRemindersEnabled,
    hideMedicineNames,
  ]);

  // Live 15-second device local clock ticker for dynamic Current Medicine Card
  useEffect(() => {
    const id = window.setInterval(() => {
      setTodayDateKey(getTodayDateKey());
      setNowMinutes(getCurrentTimeMinutes());
    }, 15_000);
    return () => window.clearInterval(id);
  }, []);

  // Check TTS availability
  useEffect(() => {
    if (typeof window === 'undefined' || !('speechSynthesis' in window)) {
      setHasMatchingTtsVoice(false);
      return;
    }
    const target = LANGUAGE_OPTIONS.find((l) => l.id === language)?.bcp47.slice(0, 2) ?? 'en';
    const check = () => {
      const voices = window.speechSynthesis.getVoices();
      if (voices.length === 0) {
        setHasMatchingTtsVoice(target === 'en');
        return;
      }
      setHasMatchingTtsVoice(voices.some((v) => v.lang.toLowerCase().startsWith(target)));
    };
    check();
    window.speechSynthesis.onvoiceschanged = check;
  }, [language]);

  const showToastMsg = useCallback((msg: string) => {
    setToast(msg);
  }, []);

  useEffect(() => {
    if (!toast) return;
    const timer = window.setTimeout(() => setToast(null), 3200);
    return () => window.clearTimeout(timer);
  }, [toast]);

  const speakText = useCallback(
    (text: string) => {
      if (typeof window === 'undefined' || !('speechSynthesis' in window)) return;
      try {
        window.speechSynthesis.cancel();
        const utter = new SpeechSynthesisUtterance(text);
        const opt = LANGUAGE_OPTIONS.find((l) => l.id === language);
        utter.lang = opt?.bcp47 ?? 'en-US';
        utter.rate = 0.92;
        window.speechSynthesis.speak(utter);
      } catch {
        // Ignore TTS playback error in unsupported environments
      }
    },
    [language]
  );

  const activePatient = useMemo(
    () => patients.find((p) => p.id === activePatientId) ?? patients[0] ?? null,
    [patients, activePatientId]
  );

  const activeSchedules = useMemo(
    () => getPatientScopedSchedules(schedules, activePatient),
    [schedules, activePatient]
  );

  const todayDoseInstances = useMemo(() => {
    if (!activePatient) return [];
    return computeDailyDoseInstances(schedules, doseLogs, activePatient.id, todayDateKey);
  }, [schedules, doseLogs, activePatient, todayDateKey]);

  const { completed, total, boxCounts } = useMemo(
    () => computePatientDailyProgress(todayDoseInstances),
    [todayDoseInstances]
  );

  const currentMedicineResolution = useMemo(
    () => resolveCurrentMedicines(todayDoseInstances, nowMinutes),
    [todayDoseInstances, nowMinutes]
  );

  const progressByPatientId = useMemo(() => {
    const map: Record<string, { completed: number; total: number }> = {};
    for (const pat of patients) {
      const insts = computeDailyDoseInstances(schedules, doseLogs, pat.id, todayDateKey);
      const prog = computePatientDailyProgress(insts);
      map[pat.id] = { completed: prog.completed, total: prog.total };
    }
    return map;
  }, [patients, schedules, doseLogs, todayDateKey]);

  const activeHistory = useMemo(() => {
    if (!activePatient) return [];
    return historyEntries.filter((h) => h.patientId === activePatient.id);
  }, [historyEntries, activePatient]);

  const activeReminderInstance = useMemo(() => {
    if (activeReminderKey) {
      const match = todayDoseInstances.find(
        (d) =>
          d.scheduleId === activeReminderKey.scheduleId &&
          d.timeLabel === activeReminderKey.slotTime
      );
      if (match) return match;
    }
    return (
      currentMedicineResolution.activeDoses[0] ??
      todayDoseInstances.find((d) => d.status !== 'Taken') ??
      todayDoseInstances[0] ??
      null
    );
  }, [activeReminderKey, todayDoseInstances, currentMedicineResolution]);

  const editingSchedule = useMemo(
    () =>
      editingScheduleId
        ? activeSchedules.find((s) => s.id === editingScheduleId) ?? null
        : null,
    [editingScheduleId, activeSchedules]
  );

  const requirePinUnlock = (action: () => void) => {
    if (!pinStore || isPinUnlocked) {
      action();
    } else {
      setPendingPinAction(() => action);
    }
  };

  const navigateTo = (next: ScreenId) => {
    if (requiresManagementPin(next) && pinStore && !isPinUnlocked) {
      setPendingPinAction(() => () => setScreen(next));
      return;
    }
    setScreen(next);
  };

  const handleCompleteOnboarding = async (params: {
    language: VoiceLanguage;
    pin: string;
    securityQuestionIndex: number;
    securityAnswer: string;
    firstPatient: Omit<FamilyPatient, 'id' | 'age' | 'createdAtMs'>;
  }): Promise<string | null> => {
    try {
      const { store, recoveryCode } = await createPinCredentialStore(
        params.pin,
        params.securityQuestionIndex,
        params.securityAnswer
      );
      const patient: FamilyPatient = {
        ...params.firstPatient,
        id: `pat-${Date.now()}`,
        age: calculateAgeFromDob(params.firstPatient.dateOfBirth),
        createdAtMs: Date.now(),
      };
      setLanguage(params.language);
      setPinStore(store);
      setIsPinUnlocked(false);
      setPatients([patient]);
      setActivePatientId(patient.id);
      setOnboardingComplete(true);
      showToastMsg(TRANSLATIONS[params.language].toastSavedPatient(patient.fullName));
      return recoveryCode;
    } catch {
      return null;
    }
  };

  const handleSavePatient = (draft: PatientDraftInput): boolean => {
    if (pinStore && !isPinUnlocked) {
      showToastMsg(t.unlockManagementTitle);
      return false;
    }
    const existing = draft.id ? patients.find((p) => p.id === draft.id) : null;
    const saved: FamilyPatient = {
      id: existing?.id ?? `pat-${Date.now()}`,
      fullName: draft.fullName.trim(),
      dateOfBirth: draft.dateOfBirth.trim(),
      age: calculateAgeFromDob(draft.dateOfBirth),
      gender: draft.gender,
      bloodGroup: draft.bloodGroup,
      emergencyContactName: draft.emergencyContactName.trim(),
      emergencyContactPhone: draft.emergencyContactPhone.trim(),
      preferredLanguage: draft.preferredLanguage,
      photoDataUrl: draft.photoDataUrl,
      createdAtMs: existing?.createdAtMs ?? Date.now(),
    };
    setPatients((prev) =>
      existing ? prev.map((p) => (p.id === saved.id ? saved : p)) : [...prev, saved]
    );
    setActivePatientId(saved.id);
    setOnboardingComplete(true);
    showToastMsg(t.toastSavedPatient(saved.fullName));
    return true;
  };

  const handleDeletePatient = (patientId: string) => {
    if (pinStore && !isPinUnlocked) {
      showToastMsg(t.unlockManagementTitle);
      return;
    }
    const remaining = patients.filter((p) => p.id !== patientId);
    setPatients(remaining);
    setSchedules((prev) => prev.filter((s) => s.patientId !== patientId));
    setHistoryEntries((prev) => prev.filter((h) => h.patientId !== patientId));
    setDoseLogs((prev) => {
      const next: Record<string, DoseConfirmationRecord> = {};
      for (const [k, v] of Object.entries(prev)) {
        if (v.patientId !== patientId) next[k] = v;
      }
      return next;
    });
    if (activePatientId === patientId) {
      setActivePatientId(remaining[0]?.id ?? null);
    }
    showToastMsg(t.toastDeletedPatient);
  };

  const handleSaveMedicine = (draft: MedicineFormDraftInput) => {
    if (!activePatient) return;
    if (pinStore && !isPinUnlocked) {
      showToastMsg(t.unlockManagementTitle);
      return;
    }
    const errors = validateMedicineFormInput({
      patientId: activePatient.id,
      medicineName: draft.medicineName,
      strength: draft.strength,
      dosage: draft.dosage,
      startDate: draft.startDate,
      endDate: draft.isOngoing ? null : draft.endDate,
      isOngoing: draft.isOngoing,
      scheduleType: draft.scheduleType,
      weekdays: draft.weekdays,
      customIntervalDays: draft.customIntervalDays,
      compartment: draft.compartment,
      times: draft.times,
      foodInstruction: draft.foodInstruction,
      customFoodInstruction: draft.customFoodInstruction,
      existingSchedules: schedules,
      editingScheduleId,
    });
    if (errors.length > 0) {
      setFormValidationError(t.validationErrors[errors[0]]);
      return;
    }

    const normTimes = draft.times.map((slot) => normalizeTimeLabel(slot));
    const existing = editingScheduleId
      ? schedules.find((s) => s.id === editingScheduleId && s.patientId === activePatient.id)
      : null;

    const saved: MedicationSchedule = {
      id: existing?.id ?? `sched-${Date.now()}`,
      patientId: activePatient.id,
      medicineName: draft.medicineName.trim(),
      strength: draft.strength.trim(),
      dosage: draft.dosage.trim(),
      form: draft.form,
      compartment: draft.compartment,
      timeLabel: normTimes[0],
      times: normTimes,
      startDate: draft.startDate.trim(),
      endDate: draft.isOngoing ? null : draft.endDate?.trim() ?? null,
      isOngoing: draft.isOngoing,
      scheduleType: draft.scheduleType,
      weekdays: draft.weekdays,
      customIntervalDays: Math.max(1, draft.customIntervalDays),
      foodInstruction: draft.foodInstruction,
      customFoodInstruction:
        draft.foodInstruction === 'Custom Doctor Instructions'
          ? draft.customFoodInstruction.trim()
          : '',
      reminderRepeatMinutes: draft.reminderRepeatMinutes,
      additionalInstructions: draft.additionalInstructions.trim(),
      prescriptionCode: draft.prescriptionCode.trim(),
      prescribingDoctor: draft.prescribingDoctor.trim(),
      medicinePhotoUrl: draft.medicinePhotoUrl,
      visualStyle: draft.visualStyle,
      status: existing?.status ?? 'Due Now',
      isActive: true,
    };

    setSchedules((prev) =>
      existing ? prev.map((s) => (s.id === saved.id ? saved : s)) : [...prev, saved]
    );
    setEditingScheduleId(null);
    setFormValidationError(null);
    showToastMsg(
      existing
        ? t.toastUpdatedMedicine(saved.medicineName, activePatient.fullName)
        : t.toastAddedMedicine(saved.medicineName, activePatient.fullName, t.boxWord, saved.compartment)
    );
    setScreen('manage_medicines');
  };

  const handleDeleteMedicine = (scheduleId: string) => {
    if (!activePatient) return;
    if (pinStore && !isPinUnlocked) {
      showToastMsg(t.unlockManagementTitle);
      return;
    }
    const target = schedules.find((s) => s.id === scheduleId);
    if (!target) return;
    setSchedules((prev) =>
      prev.map((s) => (s.id === scheduleId ? { ...s, isActive: false } : s))
    );
    showToastMsg(t.toastDeletedMedicine(target.medicineName, activePatient.fullName));
  };

  const recordDoseAction = (
    scheduleId: string,
    slotTime: string,
    status: DoseConfirmationRecord['status'],
    reason?: string
  ) => {
    if (!activePatient) return;
    const sched = schedules.find(
      (s) => s.id === scheduleId && s.patientId === activePatient.id && s.isActive
    );
    if (!sched) return;
    const normSlot = normalizeTimeLabel(slotTime);
    const key = buildDoseInstanceKey(sched.id, todayDateKey, normSlot);
    if (status === 'Taken' && doseLogs[key]?.status === 'Taken') {
      showToastMsg(t.toastAlreadyConfirmedTaken(sched.medicineName));
      return;
    }
    const actionTime = formatActionTime();
    const record: DoseConfirmationRecord = {
      instanceKey: key,
      scheduleId: sched.id,
      patientId: activePatient.id,
      dateKey: todayDateKey,
      timeLabel: normSlot,
      status,
      updatedAt: actionTime,
      confirmedByPatientId: activePatient.id,
    };
    setDoseLogs((prev) => ({ ...prev, [key]: record }));
    setHistoryEntries((prev) => [
      {
        id: `hist-${Date.now()}`,
        patientId: activePatient.id,
        scheduleId: sched.id,
        medicineName: [sched.medicineName, sched.strength].filter(Boolean).join(' '),
        dosage: sched.dosage,
        compartment: sched.compartment,
        foodInstruction: sched.foodInstruction,
        scheduledTime: normSlot,
        actionTime,
        status,
        confirmedBy:
          status === 'Taken'
            ? t.historyConfirmedBy(activePatient.fullName)
            : status === 'Remind Later'
              ? t.historySnoozedBy(activePatient.fullName)
              : t.historyHelpBy(reason ?? t.statusLabels['Help Requested']),
      },
      ...prev,
    ]);
    if (status === 'Taken') {
      showToastMsg(t.toastRecordedTaken(sched.medicineName));
    } else if (status === 'Remind Later') {
      showToastMsg(t.toastRemindLater);
    } else if (status === 'Help Requested') {
      showToastMsg(t.toastHelpRequested(activePatient.fullName));
    }
  };

  const handlePlayMedicineVoice = (sched: MedicationSchedule) => {
    const foodText =
      sched.foodInstruction === 'Custom Doctor Instructions' && sched.customFoodInstruction
        ? sched.customFoodInstruction
        : t.foodLabels[sched.foodInstruction];
    speakText(
      t.notifOpenBox(
        sched.medicineName,
        sched.dosage,
        t.colorNames[sched.compartment],
        t.boxWord,
        sched.compartment,
        foodText
      )
    );
  };

  const handleResetFreshInstall = () => {
    window.localStorage.removeItem(STORAGE_KEY);
    setOnboardingComplete(false);
    setPinStore(null);
    setIsPinUnlocked(false);
    setPatients([]);
    setActivePatientId(null);
    setSchedules([]);
    setDoseLogs({});
    setHistoryEntries([]);
    setScreen('patient_home');
    setShowResetConfirm(false);
    setShowSplash(true);
  };

  const mainTabs: { id: ScreenId; label: string; icon: React.ReactNode }[] = [
    { id: 'patient_home', label: t.navHome, icon: <Home className="w-5 h-5" /> },
    { id: 'patient_box', label: t.navBox, icon: <Grid2x2 className="w-5 h-5" /> },
    { id: 'patient_history', label: t.navHistory, icon: <History className="w-5 h-5" /> },
    { id: 'patient_profile', label: t.navProfile, icon: <User className="w-5 h-5" /> },
  ];

  const needsOnboarding = !onboardingComplete || patients.length === 0;
  const showBottomBar =
    !showSplash &&
    !needsOnboarding &&
    ['patient_home', 'patient_box', 'patient_history', 'patient_profile'].includes(screen);

  const screenTitle =
    screen === 'patient_home'
      ? t.appName
      : screen === 'patient_box'
        ? t.myMedicineBoxTitle
        : screen === 'patient_reminder'
          ? t.medicineTimeTitle
          : screen === 'patient_history'
            ? t.medicineHistoryTitle
            : screen === 'patient_profile'
              ? t.profileSettingsTitle
              : screen === 'patient_language'
                ? t.languageSettingsTitle
                : screen === 'manage_patients'
                  ? t.managePatientsBtn
                  : screen === 'manage_medicines'
                    ? t.manageMedicinesTitle
                    : screen === 'add_medicine'
                      ? editingSchedule
                        ? t.editMedicineTitle
                        : t.addMedicineTitle
                      : screen === 'food_timing'
                        ? t.foodTimingTitle
                        : t.pinProtectionTitle;

  const inspectorItems: { id: ScreenId; title: string; subtitle: string }[] = [
    { id: 'patient_home', title: t.navHome, subtitle: 'Dynamic Current Medicine & 4 boxes' },
    { id: 'patient_box', title: t.navBox, subtitle: 'Box A–D medicine list & doses' },
    { id: 'patient_history', title: t.navHistory, subtitle: 'Per-patient intake logs' },
    { id: 'patient_profile', title: t.navProfile, subtitle: 'PIN, patients, accessibility & About' },
    { id: 'manage_patients', title: t.managePatientsBtn, subtitle: 'Add, switch, edit & delete profiles' },
    { id: 'manage_medicines', title: t.manageMedicinesTitle, subtitle: 'PIN-gated schedules & photos' },
    { id: 'patient_language', title: t.languageSettingsTitle, subtitle: 'English, తెలుగు, தமிழ், ಕನ್ನಡ' },
  ];

  const helpPatient = activePatient;
  const helpContactPhone = helpPatient?.emergencyContactPhone?.trim() ?? '';
  const helpContactName = helpPatient?.emergencyContactName?.trim() ?? '';

  return (
    <div className="min-h-screen bg-[#F5F9FF] text-slate-900 flex flex-col">
      {/* Top Desktop Header */}
      <header className="bg-white border-b border-blue-100 sticky top-0 z-20">
        <div className="max-w-6xl mx-auto px-4 py-3 flex items-center justify-between gap-3">
          <div className="flex items-center gap-2.5 min-w-0">
            <img
              src="/assets/aistudio/image_c6d79474.png"
              alt={t.appName}
              className="w-9 h-9 rounded-xl object-contain bg-white border border-blue-200 p-0.5 shrink-0"
            />
            <div className="min-w-0">
              <div className="text-base font-bold text-blue-950 truncate">{t.appName}</div>
              <div className="text-[11px] font-medium text-slate-500 truncate">{t.tagline}</div>
            </div>
          </div>
          <div className="flex items-center gap-2 shrink-0">
            <OfflineIndicator />
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="flex-1 max-w-6xl w-full mx-auto px-4 py-6 grid grid-cols-1 lg:grid-cols-[410px_1fr] gap-6 items-start">
        {/* Mobile Frame */}
        <section className="w-full max-w-[410px] mx-auto">
          <div className="relative h-[780px] bg-[#F5F9FF] rounded-[34px] border-[8px] border-slate-900 shadow-2xl overflow-hidden flex flex-col">
            {showSplash ? (
              <div className="flex-1 flex flex-col justify-between p-6 bg-gradient-to-b from-blue-50 via-white to-blue-50">
                <div className="flex-1 flex flex-col items-center justify-center text-center space-y-3 py-2">
                  <div className="w-24 h-24 sm:w-28 sm:h-28 rounded-[26px] bg-white border border-blue-200 flex items-center justify-center shadow-sm p-2.5">
                    <img
                      src="/assets/aistudio/image_c6d79474.png"
                      alt={t.appName}
                      className="w-full h-full object-contain"
                    />
                  </div>
                  <h2 className="text-3xl sm:text-4xl font-bold tracking-tight text-blue-900 pt-1">
                    {t.appName}
                  </h2>
                  <p className="text-base font-semibold text-slate-700 max-w-xs">{t.tagline}</p>
                  <button
                    type="button"
                    onClick={() => setShowSplash(false)}
                    className="mt-3 min-h-[48px] px-7 py-3 bg-blue-700 hover:bg-blue-800 text-white text-sm font-bold rounded-2xl transition-colors cursor-pointer"
                  >
                    {t.btnContinue}
                  </button>
                </div>

                {/* Official DICE & Kuppam Engineering College Acknowledgement Banner */}
                <div className="w-full bg-white border border-blue-200 rounded-2xl px-4 py-4 shadow-xs flex flex-col items-center text-center gap-3">
                  <div className="w-full flex items-center justify-between px-3 gap-4">
                    <div className="relative w-[72px] h-[72px] sm:w-20 sm:h-20 shrink-0 flex items-center justify-center">
                      <img
                        src="/assets/aistudio/image_b97c0243.png"
                        alt={t.diceLogoAlt}
                        className="w-full h-full object-contain"
                      />
                    </div>
                    <div className="relative w-[72px] h-[72px] sm:w-20 sm:h-20 shrink-0">
                      <img
                        src="/assets/aistudio/kuppam-engineering-college-logo_596d152c.png"
                        alt="Kuppam Engineering College Logo"
                        className="absolute top-[1.2%] left-1/2 -translate-x-1/2 h-[107%] w-auto max-w-none object-contain pointer-events-none select-none"
                      />
                    </div>
                  </div>
                  <div className="relative z-10 w-full flex flex-col items-center text-center gap-2">
                    <p className="text-[13.5px] sm:text-sm font-semibold text-slate-900 leading-snug">
                      Developed under DICE Program
                    </p>
                    <div className="flex flex-col items-center">
                      <p className="text-[13.5px] sm:text-sm font-normal text-slate-800 leading-snug">
                        By
                      </p>
                      <p className="text-[13.5px] sm:text-sm font-normal text-slate-800 leading-snug">
                        ZPHS Vijalapuram – PMSHRI School
                      </p>
                    </div>
                    <p className="text-[13.5px] sm:text-sm font-normal text-slate-700 leading-snug">
                      Under the Mentorship of
                    </p>
                    <p className="text-[13.5px] sm:text-sm font-bold text-slate-900 leading-snug">
                      Kuppam Engineering College
                    </p>
                  </div>
                </div>
              </div>
            ) : needsOnboarding && screen !== 'manage_patients' ? (
              <OnboardingWizard
                t={t}
                language={language}
                onSelectLanguage={setLanguage}
                onCompleteOnboarding={handleCompleteOnboarding}
                onFinished={() => setScreen('patient_home')}
              />
            ) : (
              <>
                {/* Top App Bar */}
                <div className="h-16 px-4 bg-white border-b border-blue-100 flex items-center justify-between shrink-0 gap-2">
                  <div className="w-10 flex justify-start">
                    {!showBottomBar ? (
                      <button
                        type="button"
                        onClick={() => {
                          if (screen === 'patient_reminder') setScreen('patient_box');
                          else if (screen === 'food_timing') setScreen('add_medicine');
                          else if (screen === 'add_medicine') setScreen('manage_medicines');
                          else setScreen('patient_profile');
                        }}
                        aria-label={t.onboardingBtnBack}
                        className="w-10 h-10 rounded-xl bg-blue-50 text-blue-800 flex items-center justify-center cursor-pointer"
                      >
                        <ArrowLeft className="w-5 h-5" />
                      </button>
                    ) : (
                      <img
                        src="/assets/aistudio/image_c6d79474.png"
                        alt={t.appName}
                        className="w-9 h-9 object-contain"
                      />
                    )}
                  </div>
                  <div className="flex-1 min-w-0 text-center">
                    <h1 className="text-base font-bold text-slate-900 truncate">{screenTitle}</h1>
                    {activePatient && (
                      <p className="text-[11px] font-medium text-slate-500 truncate">
                        {activePatient.fullName}
                      </p>
                    )}
                  </div>
                  <div className="w-10 flex justify-end">
                    <button
                      type="button"
                      onClick={() =>
                        speakText(
                          activePatient
                            ? t.todayProgressLabel(completed, total)
                            : t.onboardingWelcomeSubtitle
                        )
                      }
                      aria-label={t.hearShort}
                      className="w-10 h-10 rounded-xl bg-blue-700 text-white flex items-center justify-center cursor-pointer"
                    >
                      <Volume2 className="w-5 h-5" />
                    </button>
                  </div>
                </div>

                {/* Scrollable Body */}
                <div
                  className={`flex-1 overflow-y-auto px-4 pt-4 ${
                    largeTextMode ? 'text-[15px]' : 'text-[13.5px]'
                  }`}
                >
                  {screen === 'manage_patients' ? (
                    <ManagePatientsView
                      t={t}
                      language={language}
                      patients={patients}
                      activePatientId={activePatient?.id ?? null}
                      progressByPatientId={progressByPatientId}
                      onSelectPatient={(id) => {
                        setActivePatientId(id);
                        const chosen = patients.find((p) => p.id === id);
                        if (chosen) showToastMsg(t.toastSwitchedPatient(chosen.fullName));
                      }}
                      onSavePatient={handleSavePatient}
                      onDeletePatient={handleDeletePatient}
                      onRequirePinUnlock={requirePinUnlock}
                      onDone={() => setScreen('patient_home')}
                    />
                  ) : screen === 'manage_medicines' ? (
                    <ManageMedicinesView
                      t={t}
                      activePatient={activePatient}
                      schedules={activeSchedules}
                      onAddMedicine={() => {
                        setEditingScheduleId(null);
                        setFoodDraft('After Food');
                        setCustomFoodDraft('');
                        setFormValidationError(null);
                        setScreen('add_medicine');
                      }}
                      onEditMedicine={(id) => {
                        const target = activeSchedules.find((s) => s.id === id);
                        if (!target) return;
                        setEditingScheduleId(target.id);
                        setFoodDraft(target.foodInstruction);
                        setCustomFoodDraft(target.customFoodInstruction);
                        setFormValidationError(null);
                        setScreen('add_medicine');
                      }}
                      onDeleteMedicine={handleDeleteMedicine}
                    />
                  ) : screen === 'add_medicine' ? (
                    <AddEditMedicineView
                      t={t}
                      editingSchedule={editingSchedule}
                      defaultCompartment={selectedBox ?? 'A'}
                      foodInstructionDraft={foodDraft}
                      customFoodDraft={customFoodDraft}
                      onCustomFoodDraftChange={setCustomFoodDraft}
                      validationError={formValidationError}
                      onClearError={() => setFormValidationError(null)}
                      onOpenFoodTimingPicker={() => setScreen('food_timing')}
                      onSave={handleSaveMedicine}
                    />
                  ) : screen === 'food_timing' ? (
                    <FoodTimingPickerView
                      t={t}
                      selected={foodDraft}
                      customText={customFoodDraft}
                      onSelect={(inst, custom) => {
                        setFoodDraft(inst);
                        setCustomFoodDraft(custom);
                      }}
                      onConfirm={() => setScreen('add_medicine')}
                    />
                  ) : screen === 'pin_settings' ? (
                    <PinSettingsView
                      t={t}
                      isUnlocked={isPinUnlocked}
                      onUnlock={() => requirePinUnlock(() => {})}
                      onLock={() => setIsPinUnlocked(false)}
                      onChangePin={async (curr, next) => {
                        if (!pinStore) return false;
                        const updated = await changeManagementPin(pinStore, curr, next);
                        if (!updated) return false;
                        setPinStore(updated);
                        setIsPinUnlocked(true);
                        showToastMsg(t.pinSavedToast);
                        return true;
                      }}
                      onRegenerateCode={async (curr) => {
                        if (!pinStore) return null;
                        const res = await regenerateRecoveryCodeWithPin(pinStore, curr);
                        if (!res) return null;
                        setPinStore(res.store);
                        return res.recoveryCode;
                      }}
                    />
                  ) : (
                    <PatientViews
                      screen={screen}
                      t={t}
                      language={language}
                      onSelectLanguage={(lang) => {
                        setLanguage(lang);
                        const native =
                          LANGUAGE_OPTIONS.find((l) => l.id === lang)?.nativeName ?? lang;
                        showToastMsg(TRANSLATIONS[lang].toastLanguageChanged(native));
                      }}
                      activePatient={activePatient}
                      todayDoseInstances={todayDoseInstances}
                      todayProgress={{ completed, total }}
                      boxProgressMap={boxCounts}
                      currentMedicineResolution={currentMedicineResolution}
                      activeHistory={activeHistory}
                      activeReminderInstance={activeReminderInstance}
                      selectedBox={selectedBox}
                      setSelectedBox={setSelectedBox}
                      historyFilter={historyFilter}
                      setHistoryFilter={setHistoryFilter}
                      largeTextMode={largeTextMode}
                      setLargeTextMode={setLargeTextMode}
                      voiceEnabled={voiceEnabled}
                      setVoiceEnabled={setVoiceEnabled}
                      backgroundRemindersEnabled={backgroundRemindersEnabled}
                      setBackgroundRemindersEnabled={setBackgroundRemindersEnabled}
                      hideMedicineNames={hideMedicineNames}
                      setHideMedicineNames={setHideMedicineNames}
                      isPinUnlocked={isPinUnlocked}
                      onUnlockPin={() => requirePinUnlock(() => {})}
                      onLockPin={() => setIsPinUnlocked(false)}
                      hasMatchingTtsVoice={hasMatchingTtsVoice}
                      onNavigate={navigateTo}
                      onOpenManagePatients={() => setScreen('manage_patients')}
                      onOpenManageMedicines={() => navigateTo('manage_medicines')}
                      onOpenPinSettings={() => navigateTo('pin_settings')}
                      onEditActivePatient={() =>
                        requirePinUnlock(() => setShowEditActivePatientModal(true))
                      }
                      onAddMedicineClick={() =>
                        requirePinUnlock(() => {
                          setEditingScheduleId(null);
                          setFoodDraft('After Food');
                          setCustomFoodDraft('');
                          setFormValidationError(null);
                          setScreen('add_medicine');
                        })
                      }
                      onSpeakScreen={() => {
                        if (activePatient) {
                          speakText(t.todayProgressLabel(completed, total));
                        }
                      }}
                      onPlayMedicineVoice={handlePlayMedicineVoice}
                      onOpenReminder={(scheduleId, slotTime) => {
                        setActiveReminderKey({ scheduleId, slotTime });
                        setScreen('patient_reminder');
                      }}
                      onTaken={(scheduleId, slotTime) =>
                        recordDoseAction(scheduleId, slotTime, 'Taken')
                      }
                      onRemindLater={(scheduleId, slotTime) =>
                        recordDoseAction(scheduleId, slotTime, 'Remind Later')
                      }
                      onOpenHelpModal={(inst) =>
                        setHelpModalTarget({
                          scheduleId: inst.scheduleId,
                          slotTime: inst.timeLabel,
                        })
                      }
                      onTestVoice={() =>
                        speakText(
                          activePatient
                            ? t.greetingMorning(activePatient.fullName.split(' ')[0])
                            : t.onboardingWelcomeTitle
                        )
                      }
                      onTestBackgroundReminder={() =>
                        showToastMsg(t.toastTestReminderScheduled)
                      }
                      onViewSplash={() => setShowSplash(true)}
                    />
                  )}
                </div>

                {/* Strictly 4 Bottom Tabs */}
                {showBottomBar && (
                  <nav className="h-[68px] bg-white border-t border-slate-200 grid grid-cols-4 shrink-0">
                    {mainTabs.map((tab) => {
                      const active = screen === tab.id;
                      return (
                        <button
                          key={tab.id}
                          type="button"
                          onClick={() => setScreen(tab.id)}
                          className={`flex flex-col items-center justify-center gap-0.5 text-[11px] font-bold cursor-pointer ${
                            active ? 'text-blue-700' : 'text-slate-500'
                          }`}
                        >
                          {tab.icon}
                          <span className="truncate max-w-full px-1">{tab.label}</span>
                        </button>
                      );
                    })}
                  </nav>
                )}
              </>
            )}

            {/* Toast */}
            {toast && (
              <div className="absolute bottom-20 left-4 right-4 bg-slate-900 text-white text-xs font-semibold px-4 py-2.5 rounded-xl shadow-lg text-center z-50">
                {toast}
              </div>
            )}

            {/* Global PIN Gate Modal */}
            {pendingPinAction && pinStore && (
              <PinGateModal
                t={t}
                securityQuestionIndex={pinStore.securityQuestionIndex}
                onVerifyPin={async (pin) => {
                  const ok = await verifyManagementPin(pinStore, pin);
                  if (ok) setIsPinUnlocked(true);
                  return ok;
                }}
                onResetWithSecurityAnswer={async (answer, newPin) => {
                  const updated = await resetPinWithSecurityAnswer(pinStore, answer, newPin);
                  if (!updated) return false;
                  setPinStore(updated);
                  setIsPinUnlocked(true);
                  showToastMsg(t.pinResetSuccessToast);
                  return true;
                }}
                onResetWithRecoveryCode={async (code, newPin) => {
                  const updated = await resetPinWithRecoveryCode(pinStore, code, newPin);
                  if (!updated) return false;
                  setPinStore(updated);
                  setIsPinUnlocked(true);
                  showToastMsg(t.pinResetSuccessToast);
                  return true;
                }}
                onUnlocked={() => {
                  const fn = pendingPinAction;
                  setPendingPinAction(null);
                  fn();
                }}
                onCancel={() => setPendingPinAction(null)}
              />
            )}

            {/* Edit Active Patient Modal */}
            {showEditActivePatientModal && activePatient && (
              <PatientProfileFormModal
                t={t}
                initialPatient={activePatient}
                defaultLanguage={language}
                onSave={handleSavePatient}
                onCancel={() => setShowEditActivePatientModal(false)}
              />
            )}

            {/* Emergency Help Modal */}
            {helpModalTarget && activePatient && (
              <div
                role="dialog"
                aria-modal="true"
                className="absolute inset-0 bg-slate-900/65 flex items-center justify-center p-4 z-40"
              >
                <div className="w-full bg-white rounded-2xl border-2 border-rose-200 p-5 space-y-3 shadow-2xl">
                  <div className="flex items-center justify-between">
                    <h3 className="text-base font-bold text-slate-900">{t.helpDialogTitle}</h3>
                    <button
                      type="button"
                      onClick={() => setHelpModalTarget(null)}
                      className="w-8 h-8 rounded-lg hover:bg-slate-100 flex items-center justify-center cursor-pointer"
                    >
                      <X className="w-4 h-4" />
                    </button>
                  </div>
                  <p className="text-xs text-slate-700 leading-relaxed">
                    {helpContactName || helpContactPhone
                      ? t.helpDialogSubtitle(
                          helpContactName || t.emergencyContactNameLabel,
                          helpContactPhone
                        )
                      : t.helpNoEmergencyContact}
                  </p>
                  {helpContactPhone && (
                    <a
                      href={`tel:${helpContactPhone}`}
                      className="w-full min-h-[44px] rounded-xl bg-emerald-700 hover:bg-emerald-800 text-white text-xs font-bold flex items-center justify-center gap-2"
                    >
                      <Phone className="w-4 h-4" />
                      <span>{t.callEmergencyContactBtn}</span>
                    </a>
                  )}
                  <div className="space-y-1.5">
                    {t.helpReasons.map((reason) => (
                      <button
                        key={reason}
                        type="button"
                        onClick={() => {
                          recordDoseAction(
                            helpModalTarget.scheduleId,
                            helpModalTarget.slotTime,
                            'Help Requested',
                            reason
                          );
                          setHelpModalTarget(null);
                        }}
                        className="w-full min-h-[40px] px-3 rounded-xl bg-blue-50 hover:bg-blue-100 text-blue-900 text-xs font-bold text-left cursor-pointer"
                      >
                        {reason}
                      </button>
                    ))}
                  </div>
                </div>
              </div>
            )}

            {/* Reset to Fresh Install Modal */}
            {showResetConfirm && (
              <div
                role="dialog"
                aria-modal="true"
                className="absolute inset-0 bg-slate-900/65 flex items-center justify-center p-4 z-50"
              >
                <div className="w-full bg-white rounded-2xl border-2 border-rose-200 p-5 space-y-3 shadow-2xl">
                  <h3 className="text-base font-bold text-slate-900">Reset to Fresh Install?</h3>
                  <p className="text-xs text-slate-600">
                    This clears all local profiles, schedules, history, and Management PIN on this
                    browser so you can test the clean empty onboarding flow again.
                  </p>
                  <div className="grid grid-cols-2 gap-2">
                    <button
                      type="button"
                      onClick={() => setShowResetConfirm(false)}
                      className="min-h-[42px] rounded-xl border border-slate-300 text-slate-700 text-xs font-bold cursor-pointer"
                    >
                      {t.btnCancel}
                    </button>
                    <button
                      type="button"
                      onClick={handleResetFreshInstall}
                      className="min-h-[42px] rounded-xl bg-rose-700 text-white text-xs font-bold cursor-pointer"
                    >
                      {t.btnConfirmDelete}
                    </button>
                  </div>
                </div>
              </div>
            )}
          </div>
        </section>

        {/* Right Side Overview & Quick Navigation */}
        <aside className="space-y-4">
          <div className="bg-white border border-blue-100 rounded-3xl p-6 space-y-4 shadow-xs">
            <div>
              <p className="text-xs font-bold text-blue-700">{t.officialRecognition}</p>
              <h2 className="text-2xl font-bold text-slate-900 mt-1">
                {t.appName} Standalone Offline Companion
              </h2>
              <p className="text-sm text-slate-600 mt-1.5 leading-relaxed">
                Local-first multi-patient medicine companion with zero cloud accounts, salted
                PBKDF2 Management PIN protection, dynamic Current Medicine resolution, four colour
                boxes, and full English, Telugu, Tamil, and Kannada support.
              </p>
            </div>
            <div className="flex flex-wrap gap-2">
              <button
                type="button"
                onClick={() => setShowSplash(true)}
                className="min-h-[40px] px-4 rounded-xl bg-blue-50 border border-blue-200 text-blue-800 text-xs font-bold cursor-pointer"
              >
                {t.btnViewSplashScreen}
              </button>
              <button
                type="button"
                onClick={() => setShowResetConfirm(true)}
                className="min-h-[40px] px-4 rounded-xl bg-white border border-slate-300 text-slate-700 text-xs font-bold flex items-center gap-1.5 cursor-pointer"
              >
                <RotateCcw className="w-3.5 h-3.5" />
                <span>Fresh Install Reset</span>
              </button>
              <div className="min-h-[40px] px-3 rounded-xl bg-slate-50 border border-slate-200 text-slate-700 text-xs font-bold flex items-center">
                {todayDateKey} · {formatClockLabel(nowMinutes)}
              </div>
            </div>
          </div>

          <div className="bg-white border border-blue-100 rounded-3xl p-6 space-y-3 shadow-xs">
            <h3 className="text-base font-bold text-slate-900">Quick Screen Navigation</h3>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
              {inspectorItems.map((item) => {
                const isActive = !showSplash && !needsOnboarding && screen === item.id;
                return (
                  <button
                    key={item.id}
                    type="button"
                    onClick={() => {
                      setShowSplash(false);
                      navigateTo(item.id);
                    }}
                    className={`p-3.5 rounded-2xl border-2 text-left cursor-pointer transition-colors ${
                      isActive
                        ? 'bg-blue-50 border-blue-600'
                        : 'bg-white border-slate-200 hover:border-blue-300'
                    }`}
                  >
                    <div className="flex items-center justify-between gap-2">
                      <span className="text-sm font-bold text-slate-900">{item.title}</span>
                      {isActive && (
                        <span className="text-[11px] font-bold text-blue-700">Active</span>
                      )}
                    </div>
                    <p className="text-xs text-slate-500 mt-0.5">{item.subtitle}</p>
                  </button>
                );
              })}
            </div>
          </div>
        </aside>
      </main>
    </div>
  );
}
