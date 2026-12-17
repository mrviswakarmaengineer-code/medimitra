import React, { useEffect, useRef, useState } from 'react';
import {
  AlertTriangle,
  ArrowLeft,
  BellRing,
  CalendarDays,
  Camera,
  CheckCircle2,
  ChevronRight,
  Clock,
  FileText,
  Grid2x2,
  HelpCircle,
  History,
  Home,
  ImagePlus,
  Phone,
  Plus,
  ShieldCheck,
  Trash2,
  User,
  Users,
  Utensils,
  Volume2,
} from 'lucide-react';
import {
  BoxCompartment,
  buildGuidanceVoiceScript,
  buildMedicinePhotoSvg,
  buildVoiceScript,
  CapturedPrescription,
  COMPARTMENTS,
  FamilyPatient,
  FOOD_TIMING_OPTIONS,
  FoodInstruction,
  Gender,
  INITIAL_FAMILY_PATIENTS,
  INITIAL_HISTORY,
  INITIAL_SCHEDULES,
  MedicationSchedule,
  MedicineHistoryEntry,
  MedicineVisualStyle,
  UserRole,
  VOICE_LANGUAGES,
  VoiceLanguage,
} from './data/medicarePreviewData';
import { OfflineIndicator, PWAInstallButton } from './components/PWAInstallButton';
import { usePWAInstall } from './hooks/usePWAInstall';

type ScreenId =
  | 'home'
  | 'schedule'
  | 'reminder'
  | 'add_medicine'
  | 'food_timing'
  | 'medicine_box'
  | 'history'
  | 'profile';

const SCREEN_LIST: { id: ScreenId; number: string; title: string; subtitle: string }[] = [
  {
    id: 'home',
    number: '01',
    title: 'Picture-First Home Screen',
    subtitle: 'Sunrise, Sun, Sunset & Moon cards + medicine photo',
  },
  {
    id: 'schedule',
    number: '02',
    title: "Today's Medicines",
    subtitle: 'Medicine strip photos, food icons & voice buttons',
  },
  {
    id: 'reminder',
    number: '03',
    title: 'Medicine Reminder',
    subtitle: 'Auto-voice, large photo, TAKEN / REMIND ME LATER / HELP',
  },
  {
    id: 'add_medicine',
    number: '04',
    title: 'Caregiver: Add Medicine',
    subtitle: 'Upload medicine strip photo, verified Rx & box picker',
  },
  {
    id: 'food_timing',
    number: '05',
    title: 'Food Timing Selection',
    subtitle: '5 picture-guided meal & food options',
  },
  {
    id: 'medicine_box',
    number: '06',
    title: 'My Medicine Box',
    subtitle: '4 colour containers paired with time-of-day pictures',
  },
  {
    id: 'history',
    number: '07',
    title: 'Medicine History',
    subtitle: 'Patient confirmations & missed-dose safety notice',
  },
  {
    id: 'profile',
    number: '08',
    title: 'Profile & Settings',
    subtitle: 'Family patients, Rx photo capture, Telugu/Tamil/Kannada/English voice',
  },
];

const VISUAL_STYLE_OPTIONS: { id: MedicineVisualStyle; label: string }[] = [
  { id: 'white_strip', label: 'White Strip' },
  { id: 'peach_strip', label: 'Peach Strip' },
  { id: 'oval_strip', label: 'Oval Strip' },
  { id: 'yellow_strip', label: 'Yellow Strip' },
  { id: 'calcium_bottle', label: 'Bottle' },
  { id: 'pink_strip', label: 'Pink Strip' },
  { id: 'capsule_strip', label: 'Capsule Strip' },
];

export default function App() {
  const [screen, setScreen] = useState<ScreenId>('home');
  const [role, setRole] = useState<UserRole>('PATIENT');
  const [schedules, setSchedules] = useState<MedicationSchedule[]>(INITIAL_SCHEDULES);
  const [historyEntries, setHistoryEntries] = useState<MedicineHistoryEntry[]>(INITIAL_HISTORY);

  const [activeReminderId, setActiveReminderId] = useState<string>('sched-3');
  const [selectedBox, setSelectedBox] = useState<BoxCompartment | null>(null);
  const [historyFilter, setHistoryFilter] = useState<'All' | 'Taken' | 'Attention'>('All');

  // Add Medicine form state (Caregiver)
  const [formMedName, setFormMedName] = useState('');
  const [formDosage, setFormDosage] = useState('1 Tablet');
  const [formTime, setFormTime] = useState('09:00 AM');
  const [formBox, setFormBox] = useState<BoxCompartment>('A');
  const [formFoodTiming, setFormFoodTiming] = useState<FoodInstruction>('After Food');
  const [formRxCode, setFormRxCode] = useState('');
  const [formDoctor, setFormDoctor] = useState('');
  const [formMedPhotoUrl, setFormMedPhotoUrl] = useState<string | undefined>(undefined);
  const [formVisualStyle, setFormVisualStyle] = useState<MedicineVisualStyle>('white_strip');
  const medCameraInputRef = useRef<HTMLInputElement | null>(null);
  const medGalleryInputRef = useRef<HTMLInputElement | null>(null);

  // Multi-Patient Family State
  const [familyPatients, setFamilyPatients] = useState<FamilyPatient[]>(INITIAL_FAMILY_PATIENTS);
  const [activePatientId, setActivePatientId] = useState<string>(INITIAL_FAMILY_PATIENTS[0].id);

  const activePatient =
    familyPatients.find((p) => p.id === activePatientId) ?? familyPatients[0];

  // Form inputs bound to active patient details
  const [editName, setEditName] = useState(INITIAL_FAMILY_PATIENTS[0].fullName);
  const [editAge, setEditAge] = useState(String(INITIAL_FAMILY_PATIENTS[0].age));
  const [editGender, setEditGender] = useState<Gender>(INITIAL_FAMILY_PATIENTS[0].gender);

  // Add Family Patient form state
  const [showAddPatientForm, setShowAddPatientForm] = useState(false);
  const [newPatientName, setNewPatientName] = useState('');
  const [newPatientAge, setNewPatientAge] = useState('');
  const [newPatientGender, setNewPatientGender] = useState<Gender>('Female');
  const [newPatientRelation, setNewPatientRelation] = useState('Mother');
  const [newPatientBloodGroup, setNewPatientBloodGroup] = useState('O+');

  // Captured Prescription Images state
  const [capturedPrescriptions, setCapturedPrescriptions] = useState<CapturedPrescription[]>([]);
  const [rxTitleInput, setRxTitleInput] = useState('');
  const [rxDoctorInput, setRxDoctorInput] = useState('');
  const cameraInputRef = useRef<HTMLInputElement | null>(null);
  const galleryInputRef = useRef<HTMLInputElement | null>(null);

  // Settings state
  const [language, setLanguage] = useState<VoiceLanguage>('English');
  const [largeTextMode, setLargeTextMode] = useState(true);
  const [voiceEnabled, setVoiceEnabled] = useState(true);
  const [caregiverAlertsEnabled, setCaregiverAlertsEnabled] = useState(true);
  const [backgroundRemindersEnabled, setBackgroundRemindersEnabled] = useState(true);

  // Interactive modals/banners & Splash Screen
  const [showSplash, setShowSplash] = useState(true);
  const [showNeedHelpModal, setShowNeedHelpModal] = useState(false);
  const [spokenScript, setSpokenScript] = useState<string | null>(null);
  const [toast, setToast] = useState<string | null>(null);
  const { isInstalled: isStandalonePWA } = usePWAInstall();

  const showToast = (message: string) => {
    setToast(message);
    window.setTimeout(() => {
      setToast((prev) => (prev === message ? null : prev));
    }, 2800);
  };

  const speakText = (script: string) => {
    setSpokenScript(script);
    if (voiceEnabled && typeof window !== 'undefined' && 'speechSynthesis' in window) {
      window.speechSynthesis.cancel();
      const utterance = new SpeechSynthesisUtterance(script);
      const langObj = VOICE_LANGUAGES.find((l) => l.id === language);
      if (langObj) utterance.lang = langObj.localeTag;
      utterance.rate = 0.86;
      window.speechSynthesis.speak(utterance);
    }
    window.setTimeout(() => {
      setSpokenScript((prev) => (prev === script ? null : prev));
    }, 6000);
  };

  const playVoice = (schedule: MedicationSchedule) => {
    speakText(buildVoiceScript(schedule, language));
  };

  const speakGuidance = (topic: 'home' | 'schedule' | 'box' | 'history' | 'taken' | 'later' | 'help') => {
    speakText(buildGuidanceVoiceScript(topic, activePatient.fullName, language));
  };

  const patientSchedules = schedules.filter((s) => s.patientId === activePatient.id);
  const patientHistory = historyEntries.filter((h) => h.patientId === activePatient.id);
  const patientPrescriptions = capturedPrescriptions.filter(
    (c) => c.patientId === activePatient.id
  );

  const activeReminder =
    patientSchedules.find((s) => s.id === activeReminderId) ??
    patientSchedules.find((s) => s.status === 'Due Now' || s.status === 'Remind Later') ??
    patientSchedules[0];

  const takenCount = patientSchedules.filter((s) => s.status === 'Taken').length;
  const nextDue = patientSchedules.find(
    (s) => s.status === 'Due Now' || s.status === 'Remind Later'
  );

  // Automatically dismiss splash screen briefly after launch
  useEffect(() => {
    if (!showSplash) return;
    const timer = window.setTimeout(() => {
      setShowSplash(false);
    }, 2400);
    return () => window.clearTimeout(timer);
  }, [showSplash]);

  // Automatically speak the medicine reminder when entering the reminder screen
  useEffect(() => {
    if (showSplash) return;
    if (screen === 'reminder' && activeReminder && voiceEnabled) {
      const script = buildVoiceScript(activeReminder, language);
      setSpokenScript(script);
      if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
        window.speechSynthesis.cancel();
        const utterance = new SpeechSynthesisUtterance(script);
        const langObj = VOICE_LANGUAGES.find((l) => l.id === language);
        if (langObj) utterance.lang = langObj.localeTag;
        utterance.rate = 0.86;
        window.speechSynthesis.speak(utterance);
      }
      const timer = window.setTimeout(() => {
        setSpokenScript((prev) => (prev === script ? null : prev));
      }, 6000);
      return () => window.clearTimeout(timer);
    }
  }, [screen, activeReminder?.id, language, voiceEnabled, showSplash]);

  const navigateWithVoice = (targetScreen: ScreenId) => {
    setScreen(targetScreen);
    if (!voiceEnabled) return;
    if (targetScreen === 'home') speakGuidance('home');
    else if (targetScreen === 'schedule') speakGuidance('schedule');
    else if (targetScreen === 'medicine_box') speakGuidance('box');
    else if (targetScreen === 'history') speakGuidance('history');
  };

  const handleSpeakCurrentScreen = () => {
    if (screen === 'reminder' && activeReminder) {
      playVoice(activeReminder);
    } else if (screen === 'home' && nextDue && role === 'PATIENT') {
      playVoice(nextDue);
    } else if (screen === 'schedule') {
      speakGuidance('schedule');
    } else if (screen === 'medicine_box') {
      speakGuidance('box');
    } else if (screen === 'history') {
      speakGuidance('history');
    } else {
      speakGuidance('home');
    }
  };

  const selectPatient = (patientId: string) => {
    const target = familyPatients.find((p) => p.id === patientId);
    if (!target) return;
    setActivePatientId(target.id);
    setEditName(target.fullName);
    setEditAge(String(target.age));
    setEditGender(target.gender);
    setSelectedBox(null);
    const nextSched =
      schedules.find(
        (s) => s.patientId === target.id && (s.status === 'Due Now' || s.status === 'Remind Later')
      ) ?? schedules.find((s) => s.patientId === target.id);
    setActiveReminderId(nextSched?.id ?? '');
    showToast(`Switched to ${target.fullName}`);
  };

  const handleAddFamilyPatient = () => {
    if (!newPatientName.trim() || !newPatientAge.trim()) return;
    const cleanAge = Math.max(1, Math.min(120, parseInt(newPatientAge, 10) || 65));
    const newPatient: FamilyPatient = {
      id: `pat-${Date.now()}`,
      fullName: newPatientName.trim(),
      age: cleanAge,
      gender: newPatientGender,
      relation: newPatientRelation.trim() || 'Family Member',
      bloodGroup: newPatientBloodGroup.trim() || 'O+',
      phone: '+1 (555) 234-8999',
    };
    setFamilyPatients((prev) => [...prev, newPatient]);
    setActivePatientId(newPatient.id);
    setEditName(newPatient.fullName);
    setEditAge(String(newPatient.age));
    setEditGender(newPatient.gender);
    setSelectedBox(null);
    setActiveReminderId('');
    setNewPatientName('');
    setNewPatientAge('');
    setShowAddPatientForm(false);
    showToast(`Added ${newPatient.fullName} to family patients`);
  };

  const handleRemovePatient = (patientId: string) => {
    if (familyPatients.length <= 1) return;
    const remaining = familyPatients.filter((p) => p.id !== patientId);
    setFamilyPatients(remaining);
    if (activePatientId === patientId) {
      const fallback = remaining[0];
      setActivePatientId(fallback.id);
      setEditName(fallback.fullName);
      setEditAge(String(fallback.age));
      setEditGender(fallback.gender);
      const nextSched = schedules.find((s) => s.patientId === fallback.id);
      setActiveReminderId(nextSched?.id ?? '');
    }
    showToast('Removed patient from family list');
  };

  const resetPrototype = () => {
    setFamilyPatients(INITIAL_FAMILY_PATIENTS);
    setActivePatientId(INITIAL_FAMILY_PATIENTS[0].id);
    setSchedules(INITIAL_SCHEDULES);
    setHistoryEntries(INITIAL_HISTORY);
    setActiveReminderId('sched-3');
    setSelectedBox(null);
    setFormFoodTiming('After Food');
    setFormMedPhotoUrl(undefined);
    setFormVisualStyle('white_strip');
    setEditName(INITIAL_FAMILY_PATIENTS[0].fullName);
    setEditAge(String(INITIAL_FAMILY_PATIENTS[0].age));
    setEditGender(INITIAL_FAMILY_PATIENTS[0].gender);
    setShowAddPatientForm(false);
    setNewPatientName('');
    setNewPatientAge('');
    setRxTitleInput('');
    setRxDoctorInput('');
    setCapturedPrescriptions([]);
    setLanguage('English');
    setLargeTextMode(true);
    setRole('PATIENT');
    setScreen('home');
    setShowSplash(true);
    setSpokenScript(null);
    showToast('Prototype reset to initial family data');
  };

  const handleMedicinePhotoSelected = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      const dataUrl = typeof reader.result === 'string' ? reader.result : '';
      if (dataUrl) {
        setFormMedPhotoUrl(dataUrl);
        showToast('Medicine strip photo attached');
      }
    };
    reader.readAsDataURL(file);
    e.target.value = '';
  };

  const handleImageFileSelected = (e: React.ChangeEvent<HTMLInputElement>, sourceLabel: string) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      const dataUrl = typeof reader.result === 'string' ? reader.result : '';
      if (!dataUrl) return;
      const entry: CapturedPrescription = {
        id: `cap-${Date.now()}`,
        patientId: activePatient.id,
        title: rxTitleInput.trim() || file.name.replace(/\.[^/.]+$/, '') || `${sourceLabel} Rx`,
        doctorName: rxDoctorInput.trim() || 'Dr. Priya Nair, MD',
        capturedAt: 'Captured just now',
        imageDataUrl: dataUrl,
      };
      setCapturedPrescriptions((prev) => [entry, ...prev]);
      setRxTitleInput('');
      setRxDoctorInput('');
      showToast(`Prescription image saved for ${activePatient.fullName}`);
    };
    reader.readAsDataURL(file);
    e.target.value = '';
  };

  const attachSampleRxPhoto = () => {
    const svg = encodeURIComponent(`
      <svg xmlns="http://www.w3.org/2000/svg" width="520" height="320" viewBox="0 0 520 320">
        <rect width="520" height="320" rx="16" fill="#F8FAFC"/>
        <rect x="20" y="20" width="480" height="280" rx="12" fill="#FFFFFF" stroke="#93C5FD" stroke-width="2"/>
        <text x="40" y="58" font-family="sans-serif" font-size="20" font-weight="bold" fill="#1E3A8A">Oakwood Senior Health Clinic · Rx</text>
        <text x="40" y="86" font-family="sans-serif" font-size="14" fill="#475569">Patient: ${activePatient.fullName} (${activePatient.age} yrs · ${activePatient.gender})</text>
        <line x1="40" y1="104" x2="480" y2="104" stroke="#E2E8F0" stroke-width="2"/>
        <text x="40" y="138" font-family="sans-serif" font-size="16" font-weight="bold" fill="#0F172A">1. Metformin ER 500 mg — 1 tab Afternoon (With Food)</text>
        <text x="40" y="170" font-family="sans-serif" font-size="16" font-weight="bold" fill="#0F172A">2. Amlodipine 5 mg — 1 tab Morning (After Food)</text>
        <text x="40" y="202" font-family="sans-serif" font-size="16" font-weight="bold" fill="#0F172A">3. Pantoprazole 40 mg — 1 tab Evening (Before Food)</text>
        <text x="40" y="264" font-family="sans-serif" font-size="14" fill="#1D4ED8">Signed: Dr. Priya Nair, MD · Verified Prescription</text>
      </svg>
    `);
    const entry: CapturedPrescription = {
      id: `cap-${Date.now()}`,
      patientId: activePatient.id,
      title: rxTitleInput.trim() || 'Oakwood Clinic Prescription',
      doctorName: rxDoctorInput.trim() || 'Dr. Priya Nair, MD',
      capturedAt: 'Captured just now',
      imageDataUrl: `data:image/svg+xml;charset=utf-8,${svg}`,
    };
    setCapturedPrescriptions((prev) => [entry, ...prev]);
    setRxTitleInput('');
    setRxDoctorInput('');
    showToast(`Prescription image captured for ${activePatient.fullName}`);
  };

  const handleTaken = (id: string) => {
    const target = schedules.find((s) => s.id === id);
    if (!target) return;

    const updated = schedules.map((item) =>
      item.id === id
        ? {
            ...item,
            status: 'Taken' as const,
            remainingUnits: Math.max(0, item.remainingUnits - 1),
            lastConfirmedAt: 'Just now',
          }
        : item
    );
    setSchedules(updated);
    setHistoryEntries((prev) => [
      {
        id: `hist-${Date.now()}`,
        patientId: target.patientId,
        medicineName: `${target.medicineName} (${target.dosage})`,
        dosage: target.dosage,
        compartment: target.compartment,
        foodInstruction: target.foodInstruction,
        scheduledTime: `Today, ${target.timeLabel}`,
        actionTime: 'Confirmed just now',
        status: 'Taken',
        confirmedBy: `Patient confirmation · ${activePatient.fullName}`,
      },
      ...prev,
    ]);

    const next = updated.find(
      (s) =>
        s.patientId === target.patientId && (s.status === 'Due Now' || s.status === 'Remind Later')
    );
    if (next) setActiveReminderId(next.id);
    if (voiceEnabled) speakGuidance('taken');
    showToast(`Recorded: ${target.medicineName} taken`);
    setScreen('schedule');
  };

  const handleRemindLater = (id: string) => {
    const target = schedules.find((s) => s.id === id);
    if (!target) return;

    setSchedules((prev) =>
      prev.map((item) => (item.id === id ? { ...item, status: 'Remind Later' } : item))
    );
    setHistoryEntries((prev) => [
      {
        id: `hist-${Date.now()}`,
        patientId: target.patientId,
        medicineName: `${target.medicineName} (${target.dosage})`,
        dosage: target.dosage,
        compartment: target.compartment,
        foodInstruction: target.foodInstruction,
        scheduledTime: `Today, ${target.timeLabel}`,
        actionTime: 'Remind later · 15 mins',
        status: 'Remind Later',
        confirmedBy: `Remind Me Later · ${activePatient.fullName}`,
      },
      ...prev,
    ]);
    if (voiceEnabled) speakGuidance('later');
    showToast(`Will remind ${activePatient.fullName.split(' ')[0]} again in 15 minutes`);
    setScreen('schedule');
  };

  const handleNeedHelp = (id: string, reason: string) => {
    const target = schedules.find((s) => s.id === id);
    if (!target) return;

    setSchedules((prev) =>
      prev.map((item) => (item.id === id ? { ...item, status: 'Help Requested' } : item))
    );
    setHistoryEntries((prev) => [
      {
        id: `hist-${Date.now()}`,
        patientId: target.patientId,
        medicineName: `${target.medicineName} (${target.dosage})`,
        dosage: target.dosage,
        compartment: target.compartment,
        foodInstruction: target.foodInstruction,
        scheduledTime: `Today, ${target.timeLabel}`,
        actionTime: 'Help requested just now',
        status: 'Help Requested',
        confirmedBy: `Caregiver Anita notified: ${reason}`,
      },
      ...prev,
    ]);
    setShowNeedHelpModal(false);
    if (voiceEnabled) speakGuidance('help');
    showToast(`Family caregiver Anita Sharma notified for ${activePatient.fullName}`);
  };

  const handleSaveMedicine = () => {
    if (!formMedName.trim()) return;
    const newMed: MedicationSchedule = {
      id: `sched-${Date.now()}`,
      patientId: activePatient.id,
      medicineName: formMedName.trim(),
      dosage: formDosage.trim() || '1 Tablet',
      compartment: formBox,
      timeLabel: formTime.trim() || '09:00 AM',
      foodInstruction: formFoodTiming,
      prescriptionCode: formRxCode.trim() || 'RX-2026-NEW',
      prescribingDoctor: formDoctor.trim() || 'Verified Doctor',
      remainingUnits: 14,
      status: 'Due Now',
      medicinePhotoUrl: formMedPhotoUrl,
      visualStyle: formVisualStyle,
    };
    setSchedules((prev) => [...prev, newMed]);
    setActiveReminderId(newMed.id);
    setFormMedName('');
    setFormRxCode('');
    setFormDoctor('');
    setFormMedPhotoUrl(undefined);
    showToast(`Saved ${newMed.medicineName} for ${activePatient.fullName} (Box ${formBox})`);
    setScreen('schedule');
  };

  const screenTitleMap: Record<ScreenId, { title: string; subtitle: string }> = {
    home: {
      title: role === 'CAREGIVER' ? 'Caregiver View' : 'MediMitra',
      subtitle: activePatient.fullName,
    },
    schedule: {
      title: "Today's Medicines",
      subtitle: `${activePatient.fullName} · ${takenCount} of ${patientSchedules.length} done`,
    },
    reminder: {
      title: 'Medicine Time',
      subtitle: activeReminder ? activeReminder.timeLabel : activePatient.fullName,
    },
    add_medicine: {
      title: 'Add Medicine',
      subtitle: `Caregiver · ${activePatient.fullName}`,
    },
    food_timing: { title: 'Food Timing', subtitle: 'Choose meal picture' },
    medicine_box: {
      title: 'My Medicine Box',
      subtitle: 'Yellow · Pink · Blue · Purple',
    },
    history: { title: 'History', subtitle: `${activePatient.fullName} · Past doses` },
    profile: {
      title: 'Profile & Settings',
      subtitle: `${activePatient.fullName} · ${role === 'PATIENT' ? 'Patient' : 'Caregiver'}`,
    },
  };

  const showBottomBar =
    screen !== 'reminder' && screen !== 'add_medicine' && screen !== 'food_timing';

  const headingClass = largeTextMode ? 'text-xl' : 'text-lg';
  const bodyClass = largeTextMode ? 'text-base' : 'text-sm';

  return (
    <div className={isStandalonePWA ? 'min-h-dvh bg-white text-slate-900 flex flex-col' : 'min-h-screen bg-[#EEF5FF] text-slate-900 flex flex-col'}>
      {/* 3-Zone Top Navigation Bar (hidden when launched as installed Android PWA) */}
      {!isStandalonePWA && (
      <header className="sticky top-0 z-30 bg-white border-b border-blue-100">
        <div className="max-w-7xl mx-auto px-6 h-16 flex items-center justify-between gap-4 sm:gap-8">
          <a
            href="#prototype"
            onClick={(e) => {
              e.preventDefault();
              setShowSplash(false);
              setScreen('home');
            }}
            className="flex items-center gap-3 whitespace-nowrap shrink-0"
          >
            <img
              src="/assets/aistudio/image_c6d79474.png"
              alt="MediMitra Logo"
              className="w-10 h-10 object-contain rounded-xl bg-white border border-blue-100 p-0.5 shrink-0"
            />
            <div className="flex flex-col leading-tight">
              <span className="text-lg font-bold tracking-tight text-blue-900">MediMitra</span>
              <span className="text-[11px] font-medium text-slate-500">
                Your Trusted Medicine Companion
              </span>
            </div>
          </a>

          <nav className="hidden md:flex items-center gap-6 text-sm font-medium text-slate-600">
            <button
              type="button"
              onClick={() => {
                setShowSplash(false);
                setScreen('home');
              }}
              className="hover:text-blue-700 whitespace-nowrap shrink-0 cursor-pointer"
            >
              Patient Home
            </button>
            <button
              type="button"
              onClick={() => {
                setShowSplash(false);
                setScreen('reminder');
              }}
              className="hover:text-blue-700 whitespace-nowrap shrink-0 cursor-pointer"
            >
              Reminder View
            </button>
            <button
              type="button"
              onClick={() => {
                setShowSplash(false);
                setScreen('medicine_box');
              }}
              className="hover:text-blue-700 whitespace-nowrap shrink-0 cursor-pointer"
            >
              Medicine Box
            </button>
            <button
              type="button"
              onClick={() => {
                setShowSplash(false);
                setRole('CAREGIVER');
                setScreen('add_medicine');
              }}
              className="hover:text-blue-700 whitespace-nowrap shrink-0 cursor-pointer"
            >
              Caregiver Entry
            </button>
          </nav>

          <div className="flex items-center gap-2 shrink-0">
            <PWAInstallButton compact />
            <button
              type="button"
              onClick={resetPrototype}
              className="px-4 py-2 text-xs font-semibold text-white bg-blue-700 hover:bg-blue-800 rounded-lg transition-colors whitespace-nowrap shrink-0 cursor-pointer"
            >
              Reset Prototype
            </button>
          </div>
        </div>
      </header>
      )}

      <main className={isStandalonePWA ? 'flex-1 w-full max-w-md mx-auto flex flex-col' : 'flex-1 max-w-7xl w-full mx-auto px-4 sm:px-6 py-8'}>
        <div className={isStandalonePWA ? 'flex-1 flex flex-col' : 'grid grid-cols-1 lg:grid-cols-12 gap-8 items-start'}>
          {/* Left Column: Android Portrait Mobile Prototype */}
          <div className={isStandalonePWA ? 'flex-1 flex flex-col' : 'lg:col-span-5 flex flex-col items-center'}>
            <div className={isStandalonePWA ? 'w-full flex-1 bg-white overflow-hidden flex flex-col h-dvh relative' : 'w-full max-w-[396px] bg-white border-2 border-blue-200 rounded-[32px] shadow-sm overflow-hidden flex flex-col h-[760px] relative'}>
              {showSplash ? (
                <div className="flex-1 bg-[#F5F9FF] px-6 py-8 flex flex-col justify-between">
                  <div className="flex-1 flex flex-col items-center justify-center text-center space-y-3">
                    <div className="w-32 h-32 rounded-[28px] bg-white border border-blue-200 flex items-center justify-center shadow-sm p-2.5">
                      <img
                        src="/assets/aistudio/image_c6d79474.png"
                        alt="MediMitra Logo"
                        className="w-full h-full object-contain"
                      />
                    </div>
                    <h2 className="text-4xl font-bold tracking-tight text-blue-900 pt-1">
                      MediMitra
                    </h2>
                    <p className="text-base font-semibold text-slate-700">
                      Your Trusted Medicine Companion
                    </p>
                    <button
                      type="button"
                      onClick={() => setShowSplash(false)}
                      className="mt-3 px-7 py-3 bg-blue-700 hover:bg-blue-800 text-white text-sm font-bold rounded-2xl transition-colors cursor-pointer"
                    >
                      Continue
                    </button>
                  </div>

                  {/* Subtle, professional program recognition + reserved space for official DICE logo */}
                  <div className="bg-white border border-blue-200 rounded-2xl px-4 py-3.5 text-center space-y-2">
                    <div className="h-10 rounded-xl border border-dashed border-blue-300 bg-blue-50/50 flex items-center justify-center text-[11px] font-medium text-slate-500">
                      Official DICE Logo Space
                    </div>
                    <div className="text-xs font-semibold text-blue-900">
                      Developed under the DICE Program
                    </div>
                    <div className="text-[11px] text-slate-600">
                      Kuppam Engineering College, Kuppam
                    </div>
                  </div>
                </div>
              ) : (
                <>
              {/* Android App Top Bar with Prominent Speaker Button */}
              <div className="h-16 px-4 bg-white border-b border-blue-100 flex items-center justify-between shrink-0 gap-2">
                <div className="w-11 flex justify-start">
                  {!showBottomBar ? (
                    <button
                      type="button"
                      onClick={() =>
                        setScreen(screen === 'food_timing' ? 'add_medicine' : 'home')
                      }
                      aria-label="Back"
                      className="w-11 h-11 rounded-xl bg-blue-50 text-blue-800 flex items-center justify-center hover:bg-blue-100 cursor-pointer"
                    >
                      <ArrowLeft className="w-5 h-5" />
                    </button>
                  ) : (
                    <button
                      type="button"
                      onClick={() => setScreen('profile')}
                      aria-label="Profile and Settings"
                      className="w-11 h-11 rounded-xl bg-blue-50 text-blue-800 flex items-center justify-center hover:bg-blue-100 cursor-pointer"
                    >
                      <User className="w-5 h-5" />
                    </button>
                  )}
                </div>

                <div className="text-center min-w-0 flex-1">
                  <div className="flex items-center justify-center gap-1.5 min-w-0">
                    {screen === 'home' && role === 'PATIENT' && (
                      <img
                        src="/assets/aistudio/image_c6d79474.png"
                        alt="MediMitra Logo"
                        className="w-6 h-6 object-contain rounded-md bg-white shrink-0"
                      />
                    )}
                    <span className="text-base font-bold text-slate-900 truncate">
                      {screenTitleMap[screen].title}
                    </span>
                  </div>
                  <div className="text-xs text-slate-600 truncate">
                    {screenTitleMap[screen].subtitle}
                  </div>
                </div>

                <div className="w-11 flex justify-end">
                  <button
                    type="button"
                    onClick={handleSpeakCurrentScreen}
                    aria-label="Hear Voice Instructions"
                    className="w-11 h-11 rounded-full bg-blue-700 hover:bg-blue-800 text-white flex items-center justify-center shadow-sm cursor-pointer"
                  >
                    <Volume2 className="w-6 h-6" />
                  </button>
                </div>
              </div>

              {/* Scrollable Screen Body */}
              <div className="flex-1 overflow-y-auto bg-[#F5F9FF] p-4 space-y-4">
                {/* 1. PICTURE-FIRST HOME DASHBOARD */}
                {screen === 'home' && (
                  <div className="space-y-4">
                    {/* Prominent Speaker Bar */}
                    <button
                      type="button"
                      onClick={handleSpeakCurrentScreen}
                      className="w-full py-3.5 px-4 bg-blue-700 hover:bg-blue-800 text-white rounded-2xl font-bold text-base flex items-center justify-center gap-2.5 shadow-sm cursor-pointer"
                    >
                      <Volume2 className="w-6 h-6 shrink-0" />
                      {role === 'CAREGIVER' ? 'Hear Summary' : 'Hear Instructions'}
                    </button>

                    {/* Caregiver Mode Controls — STRICTLY separated from simple Patient interface */}
                    {role === 'CAREGIVER' ? (
                      <div className="bg-blue-50 border-2 border-blue-600 rounded-2xl p-3.5 space-y-3">
                        <div className="flex items-center justify-between">
                          <span className="text-sm font-bold text-blue-950 flex items-center gap-1.5">
                            <ShieldCheck className="w-4 h-4 text-blue-700" />
                            Family Caregiver Controls
                          </span>
                          <button
                            type="button"
                            onClick={() => {
                              setShowAddPatientForm(true);
                              setScreen('profile');
                            }}
                            className="text-xs font-bold text-blue-700 hover:underline flex items-center gap-1 cursor-pointer"
                          >
                            <Plus className="w-3.5 h-3.5" />
                            Patient
                          </button>
                        </div>

                        <div className="flex flex-wrap gap-1.5">
                          {familyPatients.map((member) => {
                            const selected = member.id === activePatient.id;
                            return (
                              <button
                                key={member.id}
                                type="button"
                                onClick={() => selectPatient(member.id)}
                                className={`px-3 py-2 text-xs font-bold rounded-xl border transition-colors cursor-pointer ${
                                  selected
                                    ? 'bg-blue-700 text-white border-blue-700'
                                    : 'bg-white text-slate-800 border-blue-200 hover:bg-blue-100'
                                }`}
                              >
                                {member.fullName.split(' ')[0]} ({member.age})
                              </button>
                            );
                          })}
                        </div>

                        <button
                          type="button"
                          onClick={() => setScreen('add_medicine')}
                          className="w-full py-3 bg-blue-700 hover:bg-blue-800 text-white text-sm font-bold rounded-xl flex items-center justify-center gap-2 cursor-pointer"
                        >
                          <Plus className="w-4 h-4" />
                          Add Verified Medicine + Photo
                        </button>
                      </div>
                    ) : (
                      familyPatients.length > 1 && (
                        <div className="flex flex-wrap gap-2">
                          {familyPatients.map((member) => {
                            const selected = member.id === activePatient.id;
                            return (
                              <button
                                key={member.id}
                                type="button"
                                onClick={() => selectPatient(member.id)}
                                className={`flex-1 py-2.5 px-3 text-sm font-bold rounded-2xl border-2 cursor-pointer ${
                                  selected
                                    ? 'bg-blue-700 text-white border-blue-700'
                                    : 'bg-white text-slate-900 border-blue-200'
                                }`}
                              >
                                {member.fullName.split(' ')[0]}
                              </button>
                            );
                          })}
                        </div>
                      )
                    )}

                    {/* Picture-First Next Medicine Card */}
                    {nextDue ? (
                      (() => {
                        const nextBox = COMPARTMENTS.find((c) => c.code === nextDue.compartment)!;
                        return (
                          <div className="bg-white border-2 border-blue-700 rounded-3xl p-4 space-y-3 shadow-sm">
                            <div className="flex items-center justify-between gap-2">
                              <span
                                className={`px-3 py-1 rounded-xl border text-sm font-bold ${nextBox.cardClass}`}
                              >
                                {nextBox.timeOfDay} · {nextDue.timeLabel}
                              </span>
                              <button
                                type="button"
                                onClick={() => playVoice(nextDue)}
                                className="px-3.5 py-2 bg-blue-700 hover:bg-blue-800 text-white text-xs font-bold rounded-xl flex items-center gap-1.5 cursor-pointer"
                              >
                                <Volume2 className="w-4 h-4" />
                                Hear
                              </button>
                            </div>

                            {/* Medicine Photo + Time-of-Day Picture */}
                            <div className="grid grid-cols-5 gap-2.5">
                              <div className="col-span-3">
                                <MedicinePhoto
                                  schedule={nextDue}
                                  className="w-full h-28"
                                />
                              </div>
                              <div className="col-span-2">
                                <TimeOfDayPicture
                                  code={nextDue.compartment}
                                  className="w-full h-28 rounded-2xl border border-slate-200"
                                />
                              </div>
                            </div>

                            <div className="flex items-center justify-between gap-3">
                              <div className="min-w-0">
                                <div className={`${headingClass} font-bold text-slate-900 truncate`}>
                                  {nextDue.medicineName}
                                </div>
                                <div className={`${bodyClass} text-slate-700 font-medium`}>
                                  {nextDue.dosage} · {nextBox.colorLabel} Box {nextBox.code}
                                </div>
                              </div>
                              <FoodTimingPicture
                                instruction={nextDue.foodInstruction}
                                className="w-14 h-14 rounded-xl shrink-0"
                              />
                            </div>

                            <FoodBadge instruction={nextDue.foodInstruction} />

                            <button
                              type="button"
                              onClick={() => {
                                setActiveReminderId(nextDue.id);
                                setScreen('reminder');
                              }}
                              className="w-full py-4 bg-emerald-700 hover:bg-emerald-800 text-white text-lg font-bold rounded-2xl flex items-center justify-center gap-2 transition-colors cursor-pointer"
                            >
                              <CheckCircle2 className="w-6 h-6" />
                              OPEN MEDICINE
                            </button>
                          </div>
                        );
                      })()
                    ) : (
                      <div className="bg-emerald-50 border-2 border-emerald-400 rounded-3xl p-5 text-center space-y-3">
                        <CheckCircle2 className="w-10 h-10 text-emerald-700 mx-auto" />
                        <div className="text-lg font-bold text-emerald-950">
                          All done for today
                        </div>
                        {role === 'CAREGIVER' && (
                          <button
                            type="button"
                            onClick={() => setScreen('add_medicine')}
                            className="w-full py-3 bg-blue-700 text-white text-sm font-bold rounded-xl cursor-pointer"
                          >
                            + Add Medicine
                          </button>
                        )}
                      </div>
                    )}

                    {/* Picture-Based 4 Time-of-Day Cards */}
                    <div className="space-y-2.5">
                      <div className="flex items-center justify-between">
                        <h2 className="text-base font-bold text-slate-900">Tap Time of Day</h2>
                        <button
                          type="button"
                          onClick={() => {
                            setSelectedBox(null);
                            navigateWithVoice('medicine_box');
                          }}
                          className="text-sm font-bold text-blue-700 hover:underline cursor-pointer"
                        >
                          All Boxes
                        </button>
                      </div>

                      <div className="grid grid-cols-2 gap-3">
                        {COMPARTMENTS.map((box) => {
                          const count = patientSchedules.filter(
                            (s) => s.compartment === box.code
                          ).length;
                          return (
                            <button
                              key={box.code}
                              type="button"
                              onClick={() => {
                                setSelectedBox(box.code);
                                navigateWithVoice('medicine_box');
                              }}
                              className={`text-left p-3 rounded-2xl border-2 transition-transform active:scale-[0.98] cursor-pointer space-y-2 ${box.cardClass}`}
                            >
                              <div className="relative">
                                <TimeOfDayPicture
                                  code={box.code}
                                  className="w-full h-20 rounded-xl"
                                />
                                <span className="absolute top-1.5 right-1.5 bg-white text-slate-900 text-xs font-bold px-2 py-0.5 rounded-lg shadow-sm tabular-nums">
                                  {count}
                                </span>
                              </div>
                              <div className="text-lg font-bold leading-tight">
                                {box.timeOfDay}
                              </div>
                              <div className="flex items-center justify-between text-xs font-bold">
                                <span>{box.colorLabel}</span>
                                <span className="bg-white/85 px-2 py-0.5 rounded-md">
                                  Box {box.code}
                                </span>
                              </div>
                            </button>
                          );
                        })}
                      </div>
                    </div>

                    {/* Simple Visual Navigation Tiles (Patient-Friendly) */}
                    <div className="grid grid-cols-2 gap-3">
                      <button
                        type="button"
                        onClick={() => navigateWithVoice('schedule')}
                        className="p-4 bg-white border-2 border-blue-200 rounded-2xl flex flex-col items-center gap-1.5 hover:bg-blue-50 cursor-pointer"
                      >
                        <CalendarDays className="w-8 h-8 text-blue-700" />
                        <span className="text-base font-bold text-slate-900">Medicines</span>
                        <span className="text-xs font-bold text-emerald-700">
                          {takenCount} / {patientSchedules.length} done
                        </span>
                      </button>
                      <button
                        type="button"
                        onClick={() => navigateWithVoice('history')}
                        className="p-4 bg-white border-2 border-blue-200 rounded-2xl flex flex-col items-center gap-1.5 hover:bg-blue-50 cursor-pointer"
                      >
                        <History className="w-8 h-8 text-blue-700" />
                        <span className="text-base font-bold text-slate-900">History</span>
                        <span className="text-xs font-medium text-slate-600">Past doses</span>
                      </button>
                    </div>
                  </div>
                )}

                {/* 2. TODAY'S MEDICINES */}
                {screen === 'schedule' && (
                  <div className="space-y-3">
                    <button
                      type="button"
                      onClick={handleSpeakCurrentScreen}
                      className="w-full py-3.5 bg-blue-700 hover:bg-blue-800 text-white text-base font-bold rounded-2xl flex items-center justify-center gap-2 cursor-pointer"
                    >
                      <Volume2 className="w-5 h-5" />
                      Hear Today's Medicines
                    </button>

                    {role === 'CAREGIVER' && (
                      <button
                        type="button"
                        onClick={() => setScreen('add_medicine')}
                        className="w-full py-3.5 bg-white border-2 border-blue-600 text-blue-800 text-sm font-bold rounded-2xl flex items-center justify-center gap-2 hover:bg-blue-50 cursor-pointer"
                      >
                        <Plus className="w-5 h-5" />
                        Add Medicine for {activePatient.fullName.split(' ')[0]}
                      </button>
                    )}

                    {patientSchedules.length === 0 ? (
                      <div className="bg-blue-50 border border-blue-200 rounded-2xl p-4 text-sm text-blue-950">
                        No medicines scheduled yet for {activePatient.fullName}.
                      </div>
                    ) : (
                      patientSchedules.map((sched) => {
                        const box = COMPARTMENTS.find((c) => c.code === sched.compartment)!;
                        return (
                          <div
                            key={sched.id}
                            className="bg-white border-2 border-blue-100 rounded-2xl p-3.5 space-y-3"
                          >
                            <div className="flex items-start gap-3">
                              <MedicinePhoto
                                schedule={sched}
                                className="w-28 h-20 shrink-0"
                              />
                              <div className="flex-1 min-w-0 space-y-1">
                                <div className="flex items-center justify-between gap-1">
                                  <span className="text-xs font-bold text-blue-800">
                                    {box.timeOfDay} · {sched.timeLabel}
                                  </span>
                                  <StatusBadge status={sched.status} />
                                </div>
                                <div className={`${headingClass} font-bold text-slate-900 truncate`}>
                                  {sched.medicineName}
                                </div>
                                <div className={`${bodyClass} text-slate-600`}>
                                  {sched.dosage}
                                </div>
                              </div>
                            </div>

                            <div className="flex items-center justify-between gap-2">
                              <div className="flex items-center gap-2">
                                <TimeOfDayPicture
                                  code={sched.compartment}
                                  className="w-9 h-9 rounded-lg shrink-0"
                                />
                                <FoodTimingPicture
                                  instruction={sched.foodInstruction}
                                  className="w-9 h-9 rounded-lg shrink-0"
                                />
                                <FoodBadge instruction={sched.foodInstruction} />
                              </div>
                              <button
                                type="button"
                                onClick={() => playVoice(sched)}
                                className="px-3 py-2 bg-blue-700 text-white text-xs font-bold rounded-xl flex items-center gap-1 cursor-pointer shrink-0"
                              >
                                <Volume2 className="w-4 h-4" />
                                Hear
                              </button>
                            </div>

                            <button
                              type="button"
                              onClick={() => {
                                setActiveReminderId(sched.id);
                                setScreen('reminder');
                              }}
                              className="w-full py-3 bg-blue-700 hover:bg-blue-800 text-white text-sm font-bold rounded-xl cursor-pointer"
                            >
                              {sched.status === 'Taken' ? 'View Details' : 'Open Medicine'}
                            </button>
                          </div>
                        );
                      })
                    )}
                  </div>
                )}

                {/* 3. SIMPLE MEDICINE REMINDER (TAKEN, REMIND ME LATER, NEED HELP) */}
                {screen === 'reminder' && (
                  <div className="space-y-3.5">
                    {!activeReminder ? (
                      <div className="bg-white border border-blue-100 rounded-2xl p-5 space-y-3 text-center">
                        <div className="text-base font-bold text-slate-900">
                          No active medicine reminders for {activePatient.fullName}
                        </div>
                        {role === 'CAREGIVER' && (
                          <button
                            type="button"
                            onClick={() => setScreen('add_medicine')}
                            className="w-full py-3.5 bg-blue-700 text-white text-sm font-bold rounded-xl cursor-pointer"
                          >
                            + Add Medicine Schedule
                          </button>
                        )}
                      </div>
                    ) : (
                      (() => {
                        const box = COMPARTMENTS.find((c) => c.code === activeReminder.compartment)!;
                        return (
                          <>
                            <button
                              type="button"
                              onClick={() => playVoice(activeReminder)}
                              className="w-full py-3.5 bg-blue-700 hover:bg-blue-800 text-white text-base font-bold rounded-2xl flex items-center justify-center gap-2 shadow-sm cursor-pointer"
                            >
                              <Volume2 className="w-6 h-6" />
                              Hear Reminder Again
                            </button>

                            {/* Large Medicine Photo as Primary Visual Identifier */}
                            <MedicinePhoto
                              schedule={activeReminder}
                              className="w-full h-44 shadow-sm"
                            />

                            {/* Time-of-Day Picture + Box Colour + Secondary Section */}
                            <div
                              className={`rounded-2xl border-2 p-3 flex items-center gap-3.5 ${box.cardClass}`}
                            >
                              <TimeOfDayPicture
                                code={activeReminder.compartment}
                                className="w-16 h-16 rounded-xl shrink-0"
                              />
                              <div className="flex-1 min-w-0">
                                <div className="text-lg font-bold">
                                  {box.colorLabel} · {box.timeOfDay}
                                </div>
                                <div className="inline-block mt-1 px-2.5 py-0.5 bg-white/90 rounded-lg text-xs font-bold">
                                  Section {box.code} · {activeReminder.timeLabel}
                                </div>
                              </div>
                            </div>

                            {/* Medicine Name, Dosage & Food Picture */}
                            <div className="bg-white border border-blue-100 rounded-2xl p-4 flex items-center justify-between gap-3">
                              <div className="min-w-0 space-y-1.5">
                                <div className="text-2xl font-bold text-slate-900 leading-tight">
                                  {activeReminder.medicineName}
                                </div>
                                <div className="text-base font-semibold text-slate-700">
                                  {activeReminder.dosage}
                                </div>
                                <FoodBadge instruction={activeReminder.foodInstruction} />
                              </div>
                              <FoodTimingPicture
                                instruction={activeReminder.foodInstruction}
                                className="w-16 h-16 rounded-xl shrink-0"
                              />
                            </div>

                            {/* Three Very Large Picture + Label Buttons */}
                            <div className="space-y-3 pt-1">
                              <button
                                type="button"
                                onClick={() => handleTaken(activeReminder.id)}
                                className="w-full py-4.5 bg-emerald-700 hover:bg-emerald-800 text-white text-xl font-bold rounded-2xl shadow-sm flex items-center justify-center gap-3 cursor-pointer"
                              >
                                <CheckCircle2 className="w-7 h-7" />
                                TAKEN
                              </button>

                              <button
                                type="button"
                                onClick={() => handleRemindLater(activeReminder.id)}
                                className="w-full py-4 bg-amber-100 hover:bg-amber-200 border-2 border-amber-500 text-amber-950 text-lg font-bold rounded-2xl flex items-center justify-center gap-3 cursor-pointer"
                              >
                                <Clock className="w-7 h-7" />
                                REMIND ME LATER
                              </button>

                              <button
                                type="button"
                                onClick={() => setShowNeedHelpModal(true)}
                                className="w-full py-4 bg-white hover:bg-rose-50 border-2 border-rose-600 text-rose-700 text-lg font-bold rounded-2xl flex items-center justify-center gap-3 cursor-pointer"
                              >
                                <HelpCircle className="w-7 h-7" />
                                NEED HELP
                              </button>
                            </div>

                            {/* Safety Notice */}
                            <div className="bg-rose-50 border border-rose-200 rounded-xl p-3 flex items-center gap-2 text-xs font-bold text-rose-900">
                              <AlertTriangle className="w-4 h-4 shrink-0 text-rose-700" />
                              <span>
                                Patient confirmation only · Never double a missed dose.
                              </span>
                            </div>
                          </>
                        );
                      })()
                    )}
                  </div>
                )}

                {/* 4. CAREGIVER ADD MEDICINE FORM + MEDICINE STRIP PHOTO */}
                {screen === 'add_medicine' && (
                  <div className="space-y-4">
                    <div className="bg-blue-50 border border-blue-200 rounded-2xl p-3.5 text-xs font-medium text-blue-950">
                      <span className="font-bold">Caregiver Only:</span> Enter verified
                      prescription details for{' '}
                      <span className="font-bold">{activePatient.fullName}</span> and upload a
                      photo of the actual medicine strip or bottle.
                    </div>

                    {/* Medicine Strip / Bottle Photo Upload */}
                    <div className="space-y-2">
                      <label className="block text-sm font-bold text-slate-800">
                        Actual Medicine Strip / Bottle Photo *
                      </label>
                      <img
                        src={
                          formMedPhotoUrl ??
                          buildMedicinePhotoSvg(
                            formMedName || 'Medicine Photo',
                            formDosage || '1 Tablet',
                            formVisualStyle
                          )
                        }
                        alt="Medicine strip preview"
                        className="w-full h-36 object-cover rounded-2xl border-2 border-blue-200 bg-white"
                      />
                      <input
                        ref={medCameraInputRef}
                        type="file"
                        accept="image/*"
                        capture="environment"
                        onChange={handleMedicinePhotoSelected}
                        className="hidden"
                      />
                      <input
                        ref={medGalleryInputRef}
                        type="file"
                        accept="image/*"
                        onChange={handleMedicinePhotoSelected}
                        className="hidden"
                      />
                      <div className="grid grid-cols-2 gap-2.5">
                        <button
                          type="button"
                          onClick={() => medCameraInputRef.current?.click()}
                          className="py-2.5 px-3 bg-blue-700 hover:bg-blue-800 text-white text-xs font-bold rounded-xl flex items-center justify-center gap-1.5 cursor-pointer"
                        >
                          <Camera className="w-4 h-4" />
                          Take Photo
                        </button>
                        <button
                          type="button"
                          onClick={() => medGalleryInputRef.current?.click()}
                          className="py-2.5 px-3 bg-white hover:bg-blue-50 border border-blue-300 text-blue-800 text-xs font-bold rounded-xl flex items-center justify-center gap-1.5 cursor-pointer"
                        >
                          <ImagePlus className="w-4 h-4" />
                          Upload Photo
                        </button>
                      </div>
                      <div className="flex flex-wrap gap-1.5">
                        {VISUAL_STYLE_OPTIONS.map((styleOpt) => (
                          <button
                            key={styleOpt.id}
                            type="button"
                            onClick={() => {
                              setFormMedPhotoUrl(undefined);
                              setFormVisualStyle(styleOpt.id);
                            }}
                            className={`px-2.5 py-1 text-[11px] font-bold rounded-lg border cursor-pointer ${
                              !formMedPhotoUrl && formVisualStyle === styleOpt.id
                                ? 'bg-blue-700 text-white border-blue-700'
                                : 'bg-white text-slate-700 border-blue-200'
                            }`}
                          >
                            {styleOpt.label}
                          </button>
                        ))}
                      </div>
                    </div>

                    <div className="space-y-1.5">
                      <label className="block text-sm font-bold text-slate-800">
                        Medicine Name *
                      </label>
                      <input
                        type="text"
                        value={formMedName}
                        onChange={(e) => setFormMedName(e.target.value)}
                        placeholder="e.g. Metformin ER 500 mg"
                        className="w-full px-4 py-3 text-base bg-white border border-blue-200 rounded-xl focus:outline-none focus:border-blue-600"
                      />
                    </div>

                    <div className="grid grid-cols-2 gap-3">
                      <div className="space-y-1.5">
                        <label className="block text-sm font-bold text-slate-800">Dosage</label>
                        <input
                          type="text"
                          value={formDosage}
                          onChange={(e) => setFormDosage(e.target.value)}
                          className="w-full px-3.5 py-3 text-base bg-white border border-blue-200 rounded-xl focus:outline-none focus:border-blue-600"
                        />
                      </div>
                      <div className="space-y-1.5">
                        <label className="block text-sm font-bold text-slate-800">Time</label>
                        <input
                          type="text"
                          value={formTime}
                          onChange={(e) => setFormTime(e.target.value)}
                          className="w-full px-3.5 py-3 text-base bg-white border border-blue-200 rounded-xl focus:outline-none focus:border-blue-600"
                        />
                      </div>
                    </div>

                    <div className="space-y-2">
                      <label className="block text-sm font-bold text-slate-800">
                        Time of Day & Box Section (A–D)
                      </label>
                      <div className="grid grid-cols-2 gap-2.5">
                        {COMPARTMENTS.map((box) => {
                          const selected = formBox === box.code;
                          return (
                            <button
                              key={box.code}
                              type="button"
                              onClick={() => setFormBox(box.code)}
                              className={`text-left p-2.5 rounded-xl border-2 flex items-center gap-2 cursor-pointer ${
                                box.cardClass
                              } ${selected ? 'ring-2 ring-blue-700 ring-offset-1' : 'opacity-85'}`}
                            >
                              <TimeOfDayPicture
                                code={box.code}
                                className="w-10 h-10 rounded-lg shrink-0"
                              />
                              <div className="min-w-0">
                                <div className="text-sm font-bold">{box.timeOfDay}</div>
                                <div className="text-[11px] font-semibold">
                                  {box.colorLabel} · Box {box.code}
                                </div>
                              </div>
                            </button>
                          );
                        })}
                      </div>
                    </div>

                    {/* Link to Screen 5: Food Timing Selection */}
                    <div className="space-y-1.5">
                      <label className="block text-sm font-bold text-slate-800">
                        Food Timing Instruction
                      </label>
                      <button
                        type="button"
                        onClick={() => setScreen('food_timing')}
                        className="w-full bg-white border-2 border-blue-600 rounded-xl p-3 flex items-center justify-between text-left hover:bg-blue-50 cursor-pointer gap-3"
                      >
                        <FoodTimingPicture
                          instruction={formFoodTiming}
                          className="w-11 h-11 rounded-lg shrink-0"
                        />
                        <div className="flex-1 min-w-0">
                          <div className="text-base font-bold text-blue-800">{formFoodTiming}</div>
                          <div className="text-xs text-slate-600 truncate">
                            {
                              FOOD_TIMING_OPTIONS.find((f) => f.id === formFoodTiming)
                                ?.description
                            }
                          </div>
                        </div>
                        <ChevronRight className="w-5 h-5 text-blue-700 shrink-0" />
                      </button>
                    </div>

                    <div className="grid grid-cols-2 gap-3">
                      <input
                        type="text"
                        value={formRxCode}
                        onChange={(e) => setFormRxCode(e.target.value)}
                        placeholder="Rx Ref (optional)"
                        className="px-3.5 py-3 text-sm bg-white border border-blue-200 rounded-xl"
                      />
                      <input
                        type="text"
                        value={formDoctor}
                        onChange={(e) => setFormDoctor(e.target.value)}
                        placeholder="Doctor Name"
                        className="px-3.5 py-3 text-sm bg-white border border-blue-200 rounded-xl"
                      />
                    </div>

                    <button
                      type="button"
                      disabled={!formMedName.trim()}
                      onClick={handleSaveMedicine}
                      className="w-full py-4 bg-blue-700 hover:bg-blue-800 disabled:bg-slate-300 text-white text-base font-bold rounded-2xl cursor-pointer"
                    >
                      Save Medicine to Box {formBox}
                    </button>
                  </div>
                )}

                {/* 5. FOOD TIMING SELECTION */}
                {screen === 'food_timing' && (
                  <div className="space-y-3">
                    <p className="text-sm text-slate-700 font-medium">
                      Select meal picture for this medicine:
                    </p>

                    {FOOD_TIMING_OPTIONS.map((option) => {
                      const selected = formFoodTiming === option.id;
                      return (
                        <button
                          key={option.id}
                          type="button"
                          onClick={() => setFormFoodTiming(option.id)}
                          className={`w-full text-left p-3.5 rounded-2xl border-2 flex items-center gap-3 transition-colors cursor-pointer ${
                            selected
                              ? 'bg-blue-50 border-blue-700'
                              : 'bg-white border-blue-100 hover:border-blue-300'
                          }`}
                        >
                          <div
                            className={`w-5 h-5 rounded-full border-2 flex items-center justify-center shrink-0 ${
                              selected ? 'border-blue-700 bg-blue-700' : 'border-slate-400'
                            }`}
                          >
                            {selected && <div className="w-2 h-2 rounded-full bg-white" />}
                          </div>
                          <FoodTimingPicture
                            instruction={option.id}
                            className="w-12 h-12 rounded-xl shrink-0"
                          />
                          <div>
                            <div className="text-base font-bold text-slate-900">
                              {option.simpleLabel}
                            </div>
                            <div className="text-xs text-slate-600 mt-0.5">
                              {option.description}
                            </div>
                          </div>
                        </button>
                      );
                    })}

                    <button
                      type="button"
                      onClick={() => setScreen('add_medicine')}
                      className="w-full py-4 bg-blue-700 hover:bg-blue-800 text-white text-base font-bold rounded-2xl cursor-pointer"
                    >
                      Confirm: {formFoodTiming}
                    </button>
                  </div>
                )}

                {/* 6. MY MEDICINE BOX (4 COLOURED CONTAINERS WITH TIME PICTURES) */}
                {screen === 'medicine_box' && (
                  <div className="space-y-4">
                    <button
                      type="button"
                      onClick={handleSpeakCurrentScreen}
                      className="w-full py-3.5 bg-blue-700 hover:bg-blue-800 text-white text-base font-bold rounded-2xl flex items-center justify-center gap-2 cursor-pointer"
                    >
                      <Volume2 className="w-5 h-5" />
                      Hear Medicine Box Guide
                    </button>

                    <div className="grid grid-cols-2 gap-3">
                      {COMPARTMENTS.map((box) => {
                        const count = patientSchedules.filter(
                          (s) => s.compartment === box.code
                        ).length;
                        const active = selectedBox === box.code;
                        return (
                          <button
                            key={box.code}
                            type="button"
                            onClick={() => setSelectedBox(active ? null : box.code)}
                            className={`text-left p-3 rounded-2xl border-2 transition-all cursor-pointer space-y-2 ${
                              box.cardClass
                            } ${active ? 'ring-2 ring-blue-800 ring-offset-1' : ''}`}
                          >
                            <div className="relative">
                              <TimeOfDayPicture
                                code={box.code}
                                className="w-full h-18 rounded-xl"
                              />
                              <span className="absolute top-1.5 right-1.5 text-xs font-bold bg-white text-slate-900 px-2 py-0.5 rounded-lg tabular-nums">
                                {count}
                              </span>
                            </div>
                            <div className="text-base font-bold">{box.timeOfDay}</div>
                            <div className="flex items-center justify-between text-xs font-bold">
                              <span>{box.colorLabel}</span>
                              <span className="bg-white/85 px-2 py-0.5 rounded-md">
                                Box {box.code}
                              </span>
                            </div>
                          </button>
                        );
                      })}
                    </div>

                    <div className="flex items-center justify-between">
                      <h2 className="text-base font-bold text-slate-900">
                        {selectedBox
                          ? COMPARTMENTS.find((c) => c.code === selectedBox)?.title
                          : 'All Medicine Photos'}
                      </h2>
                      {selectedBox && (
                        <button
                          type="button"
                          onClick={() => setSelectedBox(null)}
                          className="text-sm font-semibold text-blue-700 cursor-pointer"
                        >
                          Show All
                        </button>
                      )}
                    </div>

                    <div className="space-y-3">
                      {patientSchedules.filter(
                        (s) => !selectedBox || s.compartment === selectedBox
                      ).length === 0 ? (
                        <div className="bg-white border border-blue-100 rounded-2xl p-4 text-sm text-slate-600">
                          No medicines assigned to this section for {activePatient.fullName}.
                        </div>
                      ) : (
                        patientSchedules
                          .filter((s) => !selectedBox || s.compartment === selectedBox)
                          .map((sched) => {
                            const box = COMPARTMENTS.find((c) => c.code === sched.compartment)!;
                            return (
                              <div
                                key={sched.id}
                                className="bg-white border-2 border-blue-100 rounded-2xl p-3.5 space-y-2.5"
                              >
                                <div className="flex items-center gap-3">
                                  <MedicinePhoto
                                    schedule={sched}
                                    className="w-24 h-18 shrink-0"
                                  />
                                  <div className="flex-1 min-w-0">
                                    <div className="text-base font-bold text-slate-900 truncate">
                                      {sched.medicineName}
                                    </div>
                                    <div className="text-sm text-slate-600">
                                      {sched.dosage} · {sched.timeLabel}
                                    </div>
                                    <div className="text-xs font-semibold text-slate-500">
                                      {box.colorLabel} {box.timeOfDay} · Box {box.code}
                                    </div>
                                  </div>
                                </div>

                                <div className="flex items-center justify-between gap-2">
                                  <FoodBadge instruction={sched.foodInstruction} />
                                  <button
                                    type="button"
                                    onClick={() => playVoice(sched)}
                                    className="px-3 py-1.5 bg-blue-700 text-white text-xs font-bold rounded-xl flex items-center gap-1 cursor-pointer"
                                  >
                                    <Volume2 className="w-3.5 h-3.5" />
                                    Hear
                                  </button>
                                </div>

                                <button
                                  type="button"
                                  onClick={() => {
                                    setActiveReminderId(sched.id);
                                    setScreen('reminder');
                                  }}
                                  className="w-full py-2.5 bg-blue-700 text-white text-sm font-bold rounded-xl cursor-pointer"
                                >
                                  Open Medicine
                                </button>
                              </div>
                            );
                          })
                      )}
                    </div>
                  </div>
                )}

                {/* 7. MEDICINE HISTORY */}
                {screen === 'history' && (
                  <div className="space-y-3.5">
                    <button
                      type="button"
                      onClick={handleSpeakCurrentScreen}
                      className="w-full py-3.5 bg-blue-700 hover:bg-blue-800 text-white text-base font-bold rounded-2xl flex items-center justify-center gap-2 cursor-pointer"
                    >
                      <Volume2 className="w-5 h-5" />
                      Hear History Guide
                    </button>

                    <div className="bg-rose-50 border border-rose-200 rounded-xl p-3 flex items-center gap-2 text-xs font-bold text-rose-900">
                      <AlertTriangle className="w-4 h-4 shrink-0 text-rose-700" />
                      <span>
                        Never double a missed dose. Wait for the next scheduled dose or ask your
                        caregiver.
                      </span>
                    </div>

                    <div className="grid grid-cols-2 gap-3">
                      <div className="bg-white border border-blue-100 rounded-2xl p-3.5">
                        <div className="text-xs font-medium text-slate-600">Taken</div>
                        <div className="text-2xl font-bold text-emerald-700 tabular-nums mt-0.5">
                          {patientHistory.filter((h) => h.status === 'Taken').length}
                        </div>
                        <div className="text-xs text-slate-500">Patient confirmations</div>
                      </div>
                      <div className="bg-white border border-blue-100 rounded-2xl p-3.5">
                        <div className="text-xs font-medium text-slate-600">Later / Missed</div>
                        <div className="text-2xl font-bold text-blue-800 tabular-nums mt-0.5">
                          {patientHistory.filter((h) => h.status !== 'Taken').length}
                        </div>
                        <div className="text-xs text-slate-500">Caregiver notified</div>
                      </div>
                    </div>

                    <div className="grid grid-cols-3 gap-1.5 p-1 bg-blue-100/70 rounded-xl">
                      {(['All', 'Taken', 'Attention'] as const).map((tab) => (
                        <button
                          key={tab}
                          type="button"
                          onClick={() => setHistoryFilter(tab)}
                          className={`py-2 text-xs font-bold rounded-lg cursor-pointer ${
                            historyFilter === tab ? 'bg-white text-blue-900 shadow-sm' : 'text-slate-700'
                          }`}
                        >
                          {tab === 'Attention' ? 'Missed / Help' : tab}
                        </button>
                      ))}
                    </div>

                    <div className="space-y-2.5">
                      {patientHistory.filter((h) => {
                        if (historyFilter === 'All') return true;
                        if (historyFilter === 'Taken') return h.status === 'Taken';
                        return h.status !== 'Taken';
                      }).length === 0 ? (
                        <div className="bg-white border border-blue-100 rounded-2xl p-4 text-sm text-slate-600">
                          No history entries yet for {activePatient.fullName}.
                        </div>
                      ) : (
                        patientHistory
                          .filter((h) => {
                            if (historyFilter === 'All') return true;
                            if (historyFilter === 'Taken') return h.status === 'Taken';
                            return h.status !== 'Taken';
                          })
                          .map((entry) => (
                            <div
                              key={entry.id}
                              className="bg-white border border-blue-100 rounded-2xl p-4 space-y-2"
                            >
                              <div className="flex items-start justify-between gap-2">
                                <div className="flex items-center gap-3 min-w-0">
                                  <TimeOfDayPicture
                                    code={entry.compartment}
                                    className="w-12 h-12 rounded-xl shrink-0"
                                  />
                                  <div className="min-w-0">
                                    <div className="text-base font-bold text-slate-900 truncate">
                                      {entry.medicineName}
                                    </div>
                                    <div className="text-xs text-slate-600">
                                      {entry.scheduledTime}
                                    </div>
                                  </div>
                                </div>
                                <StatusBadge status={entry.status} />
                              </div>
                              <div className="flex items-center justify-between text-xs">
                                <FoodBadge instruction={entry.foodInstruction} />
                                <span className="text-slate-500">{entry.actionTime}</span>
                              </div>
                              <div className="text-xs text-slate-600">{entry.confirmedBy}</div>
                            </div>
                          ))
                      )}
                    </div>
                  </div>
                )}

                {/* 8. PATIENT PROFILE AND SETTINGS */}
                {screen === 'profile' && (
                  <div className="space-y-4">
                    {/* Summary Header Card */}
                    <div className="bg-white border border-blue-100 rounded-2xl p-4 flex items-center gap-3.5">
                      <div className="w-14 h-14 rounded-full bg-blue-100 text-blue-800 flex items-center justify-center shrink-0">
                        <User className="w-7 h-7" />
                      </div>
                      <div className="min-w-0">
                        <div className="text-lg font-bold text-slate-900 truncate">
                          {role === 'PATIENT' ? activePatient.fullName : 'Anita Sharma'}
                        </div>
                        <div className="text-sm text-slate-600">
                          {role === 'PATIENT'
                            ? `Age ${activePatient.age} · ${activePatient.gender} · ${activePatient.relation} · ${activePatient.bloodGroup}`
                            : `Caregiver for ${activePatient.fullName} (${activePatient.age}, ${activePatient.gender})`}
                        </div>
                        <div className="text-xs font-semibold text-blue-800 mt-0.5">
                          {familyPatients.length} Family Patients in App
                        </div>
                      </div>
                    </div>

                    {/* Family Patients Switcher & Add Family Member */}
                    <div className="bg-white border border-blue-100 rounded-2xl p-4 space-y-3">
                      <div className="flex items-center justify-between gap-2">
                        <div className="text-base font-bold text-slate-900 flex items-center gap-1.5">
                          <Users className="w-4 h-4 text-blue-700" />
                          Family Patients ({familyPatients.length})
                        </div>
                        <button
                          type="button"
                          onClick={() => setShowAddPatientForm((v) => !v)}
                          className="px-3 py-1.5 bg-blue-50 hover:bg-blue-100 border border-blue-300 text-blue-800 text-xs font-bold rounded-xl flex items-center gap-1 cursor-pointer"
                        >
                          <Plus className="w-3.5 h-3.5" />
                          {showAddPatientForm ? 'Close' : 'Add Patient'}
                        </button>
                      </div>

                      <div className="space-y-2">
                        {familyPatients.map((member) => {
                          const isActive = member.id === activePatient.id;
                          const medCount = schedules.filter((s) => s.patientId === member.id).length;
                          return (
                            <div
                              key={member.id}
                              className={`rounded-xl border-2 p-3 flex items-center justify-between gap-2 ${
                                isActive
                                  ? 'bg-blue-50 border-blue-600'
                                  : 'bg-white border-blue-100'
                              }`}
                            >
                              <button
                                type="button"
                                onClick={() => selectPatient(member.id)}
                                className="flex-1 text-left cursor-pointer min-w-0"
                              >
                                <div className="text-sm font-bold text-slate-900 truncate">
                                  {member.fullName}
                                </div>
                                <div className="text-xs text-slate-600">
                                  {member.relation} · Age {member.age} · {member.gender} · {medCount} meds
                                </div>
                              </button>
                              <div className="flex items-center gap-1.5 shrink-0">
                                {isActive ? (
                                  <span className="px-2.5 py-1 bg-emerald-100 text-emerald-900 text-[11px] font-bold rounded-lg">
                                    Active
                                  </span>
                                ) : (
                                  <button
                                    type="button"
                                    onClick={() => selectPatient(member.id)}
                                    className="px-2.5 py-1 bg-white border border-blue-300 text-blue-800 text-xs font-bold rounded-lg cursor-pointer"
                                  >
                                    Switch
                                  </button>
                                )}
                                {familyPatients.length > 1 && (
                                  <button
                                    type="button"
                                    onClick={() => handleRemovePatient(member.id)}
                                    aria-label={`Remove ${member.fullName}`}
                                    className="p-1.5 text-rose-700 hover:bg-rose-100 rounded-lg cursor-pointer"
                                  >
                                    <Trash2 className="w-4 h-4" />
                                  </button>
                                )}
                              </div>
                            </div>
                          );
                        })}
                      </div>

                      {showAddPatientForm && (
                        <div className="bg-blue-50/80 border border-blue-200 rounded-xl p-3.5 space-y-2.5">
                          <div className="text-sm font-bold text-blue-900">
                            Add Family Patient
                          </div>
                          <input
                            type="text"
                            value={newPatientName}
                            onChange={(e) => setNewPatientName(e.target.value)}
                            placeholder="Patient Full Name * (e.g. Suresh Sharma)"
                            className="w-full px-3 py-2 text-sm bg-white border border-blue-200 rounded-xl"
                          />
                          <div className="grid grid-cols-3 gap-2">
                            <input
                              type="number"
                              min={1}
                              max={120}
                              value={newPatientAge}
                              onChange={(e) => setNewPatientAge(e.target.value)}
                              placeholder="Age *"
                              className="px-3 py-2 text-sm bg-white border border-blue-200 rounded-xl tabular-nums"
                            />
                            <input
                              type="text"
                              value={newPatientRelation}
                              onChange={(e) => setNewPatientRelation(e.target.value)}
                              placeholder="Relation"
                              className="px-3 py-2 text-sm bg-white border border-blue-200 rounded-xl"
                            />
                            <input
                              type="text"
                              value={newPatientBloodGroup}
                              onChange={(e) => setNewPatientBloodGroup(e.target.value)}
                              placeholder="Blood"
                              className="px-3 py-2 text-sm bg-white border border-blue-200 rounded-xl"
                            />
                          </div>
                          <div className="grid grid-cols-3 gap-1.5">
                            {(['Male', 'Female', 'Other'] as Gender[]).map((g) => (
                              <button
                                key={g}
                                type="button"
                                onClick={() => setNewPatientGender(g)}
                                className={`py-2 text-xs font-bold rounded-xl border cursor-pointer ${
                                  newPatientGender === g
                                    ? 'bg-blue-700 text-white border-blue-700'
                                    : 'bg-white text-slate-700 border-blue-200'
                                }`}
                              >
                                {g}
                              </button>
                            ))}
                          </div>
                          <button
                            type="button"
                            disabled={!newPatientName.trim() || !newPatientAge.trim()}
                            onClick={handleAddFamilyPatient}
                            className="w-full py-2.5 bg-blue-700 hover:bg-blue-800 disabled:bg-slate-300 text-white text-sm font-bold rounded-xl cursor-pointer"
                          >
                            Add to Family
                          </button>
                        </div>
                      )}
                    </div>

                    {/* Editable Patient Details (Name, Gender, Age) */}
                    <div className="bg-white border border-blue-100 rounded-2xl p-4 space-y-3">
                      <div className="text-base font-bold text-slate-900">
                        Edit Details · {activePatient.fullName}
                      </div>

                      <div className="space-y-1">
                        <label className="block text-xs font-bold text-slate-700">
                          Patient Full Name
                        </label>
                        <input
                          type="text"
                          value={editName}
                          onChange={(e) => setEditName(e.target.value)}
                          placeholder="Enter patient name"
                          className="w-full px-3.5 py-2.5 text-sm bg-white border border-blue-200 rounded-xl focus:outline-none focus:border-blue-600"
                        />
                      </div>

                      <div className="grid grid-cols-2 gap-3">
                        <div className="space-y-1">
                          <label className="block text-xs font-bold text-slate-700">Age</label>
                          <input
                            type="number"
                            min={1}
                            max={120}
                            value={editAge}
                            onChange={(e) => setEditAge(e.target.value)}
                            placeholder="Age"
                            className="w-full px-3.5 py-2.5 text-sm bg-white border border-blue-200 rounded-xl focus:outline-none focus:border-blue-600 tabular-nums"
                          />
                        </div>
                        <div className="space-y-1">
                          <label className="block text-xs font-bold text-slate-700">Gender</label>
                          <div className="grid grid-cols-3 gap-1">
                            {(['Male', 'Female', 'Other'] as Gender[]).map((g) => (
                              <button
                                key={g}
                                type="button"
                                onClick={() => setEditGender(g)}
                                className={`py-2.5 text-xs font-bold rounded-xl border cursor-pointer ${
                                  editGender === g
                                    ? 'bg-blue-700 text-white border-blue-700'
                                    : 'bg-white text-slate-700 border-blue-200'
                                }`}
                              >
                                {g}
                              </button>
                            ))}
                          </div>
                        </div>
                      </div>

                      <button
                        type="button"
                        disabled={!editName.trim() || !editAge.trim()}
                        onClick={() => {
                          const cleanAge = Math.max(
                            1,
                            Math.min(120, parseInt(editAge, 10) || activePatient.age)
                          );
                          setFamilyPatients((prev) =>
                            prev.map((p) =>
                              p.id === activePatient.id
                                ? {
                                    ...p,
                                    fullName: editName.trim(),
                                    age: cleanAge,
                                    gender: editGender,
                                  }
                                : p
                            )
                          );
                          showToast(`Saved patient details for ${editName.trim()}`);
                        }}
                        className="w-full py-3 bg-blue-700 hover:bg-blue-800 disabled:bg-slate-300 text-white text-sm font-bold rounded-xl cursor-pointer"
                      >
                        Save Patient Details
                      </button>
                    </div>

                    {/* Capture Prescription Image Card */}
                    <div className="bg-white border border-blue-100 rounded-2xl p-4 space-y-3">
                      <div>
                        <div className="text-base font-bold text-slate-900">
                          Prescription Images · {activePatient.fullName.split(' ')[0]}
                        </div>
                        <div className="text-xs text-slate-600 mt-0.5">
                          Capture or upload a verified doctor prescription for{' '}
                          {activePatient.fullName}.
                        </div>
                      </div>

                      <input
                        ref={cameraInputRef}
                        type="file"
                        accept="image/*"
                        capture="environment"
                        onChange={(e) => handleImageFileSelected(e, 'Camera')}
                        className="hidden"
                      />
                      <input
                        ref={galleryInputRef}
                        type="file"
                        accept="image/*"
                        onChange={(e) => handleImageFileSelected(e, 'Uploaded')}
                        className="hidden"
                      />

                      <div className="grid grid-cols-2 gap-2">
                        <input
                          type="text"
                          value={rxTitleInput}
                          onChange={(e) => setRxTitleInput(e.target.value)}
                          placeholder="Label (optional)"
                          className="px-3 py-2 text-xs bg-white border border-blue-200 rounded-xl"
                        />
                        <input
                          type="text"
                          value={rxDoctorInput}
                          onChange={(e) => setRxDoctorInput(e.target.value)}
                          placeholder="Doctor (optional)"
                          className="px-3 py-2 text-xs bg-white border border-blue-200 rounded-xl"
                        />
                      </div>

                      <div className="grid grid-cols-2 gap-2.5">
                        <button
                          type="button"
                          onClick={() => cameraInputRef.current?.click()}
                          className="py-3 px-3 bg-blue-700 hover:bg-blue-800 text-white text-xs font-bold rounded-xl flex items-center justify-center gap-1.5 cursor-pointer"
                        >
                          <Camera className="w-4 h-4" />
                          Capture Photo
                        </button>
                        <button
                          type="button"
                          onClick={() => galleryInputRef.current?.click()}
                          className="py-3 px-3 bg-white hover:bg-blue-50 border border-blue-300 text-blue-800 text-xs font-bold rounded-xl flex items-center justify-center gap-1.5 cursor-pointer"
                        >
                          <ImagePlus className="w-4 h-4" />
                          Upload Image
                        </button>
                      </div>

                      <button
                        type="button"
                        onClick={attachSampleRxPhoto}
                        className="w-full py-2.5 bg-blue-50 hover:bg-blue-100 border border-blue-200 text-blue-900 text-xs font-bold rounded-xl flex items-center justify-center gap-1.5 cursor-pointer"
                      >
                        <FileText className="w-4 h-4" />
                        Preview Sample Captured Rx Photo
                      </button>

                      {patientPrescriptions.length > 0 && (
                        <div className="space-y-2.5 pt-1">
                          {patientPrescriptions.map((cap) => (
                            <div
                              key={cap.id}
                              className="bg-blue-50/70 border border-blue-200 rounded-xl p-3 space-y-2"
                            >
                              <div className="flex items-start justify-between gap-2">
                                <div>
                                  <div className="text-sm font-bold text-slate-900">{cap.title}</div>
                                  <div className="text-xs text-slate-600">
                                    {cap.doctorName} · {cap.capturedAt}
                                  </div>
                                </div>
                                <button
                                  type="button"
                                  onClick={() =>
                                    setCapturedPrescriptions((prev) =>
                                      prev.filter((item) => item.id !== cap.id)
                                    )
                                  }
                                  aria-label="Remove prescription image"
                                  className="p-1.5 text-rose-700 hover:bg-rose-100 rounded-lg cursor-pointer"
                                >
                                  <Trash2 className="w-4 h-4" />
                                </button>
                              </div>
                              <img
                                src={cap.imageDataUrl}
                                alt={cap.title}
                                className="w-full h-36 object-cover rounded-lg border border-blue-200 bg-white"
                              />
                            </div>
                          ))}
                        </div>
                      )}
                    </div>

                    <div className="bg-blue-50 border border-blue-200 rounded-2xl p-4 space-y-1.5">
                      <div className="text-xs font-bold text-blue-900">
                        {role === 'PATIENT' ? 'Primary Family Caregiver' : 'Caring For Patient'}
                      </div>
                      <div className="text-base font-bold text-slate-900">
                        {role === 'PATIENT'
                          ? 'Anita Sharma (Daughter)'
                          : `${activePatient.fullName} (${activePatient.age} yrs · ${activePatient.gender})`}
                      </div>
                      <div className="text-sm text-slate-700 flex items-center gap-1.5">
                        <Phone className="w-4 h-4 text-blue-700" />
                        {activePatient.phone}
                      </div>
                    </div>

                    {/* Voice Language Picker: English, Telugu, Tamil, Kannada */}
                    <div className="space-y-2">
                      <div className="flex items-center justify-between">
                        <div className="text-sm font-bold text-slate-900">
                          Voice Guidance Language
                        </div>
                        <button
                          type="button"
                          onClick={handleSpeakCurrentScreen}
                          className="px-3 py-1 bg-blue-700 text-white text-xs font-bold rounded-lg flex items-center gap-1 cursor-pointer"
                        >
                          <Volume2 className="w-3.5 h-3.5" />
                          Test Voice
                        </button>
                      </div>
                      <div className="grid grid-cols-2 gap-2">
                        {VOICE_LANGUAGES.map((lang) => (
                          <button
                            key={lang.id}
                            type="button"
                            onClick={() => {
                              setLanguage(lang.id);
                              showToast(`Voice language set to ${lang.id}`);
                            }}
                            className={`px-3.5 py-2.5 text-sm font-semibold rounded-xl cursor-pointer ${
                              language === lang.id
                                ? 'bg-blue-700 text-white'
                                : 'bg-white border border-blue-200 text-slate-800'
                            }`}
                          >
                            {lang.id} ({lang.nativeLabel})
                          </button>
                        ))}
                      </div>
                    </div>

                    <div className="bg-white border border-blue-100 rounded-2xl p-4 space-y-4">
                      <SettingRow
                        title="Extra-Large Elderly Text"
                        subtitle="Larger headings and medicine labels"
                        enabled={largeTextMode}
                        onToggle={() => setLargeTextMode((v) => !v)}
                      />
                      <SettingRow
                        title="Spoken Voice Guidance"
                        subtitle="Auto-speak reminders & navigation cues"
                        enabled={voiceEnabled}
                        onToggle={() => setVoiceEnabled((v) => !v)}
                      />
                      <SettingRow
                        title="Family Caregiver Alerts"
                        subtitle="Notify caregiver on missed doses or help"
                        enabled={caregiverAlertsEnabled}
                        onToggle={() => setCaregiverAlertsEnabled((v) => !v)}
                      />
                      <SettingRow
                        title="Offline Background Reminders"
                        subtitle="Ring, vibrate & speak even when app is closed (Android)"
                        enabled={backgroundRemindersEnabled}
                        onToggle={() => setBackgroundRemindersEnabled((v) => !v)}
                      />
                      <button
                        type="button"
                        onClick={() => {
                          const target = nextDue ?? patientSchedules[0];
                          if (!target) {
                            showToast(`Add a medicine for ${activePatient.fullName} first`);
                            return;
                          }
                          if (
                            typeof window !== 'undefined' &&
                            'Notification' in window &&
                            window.Notification.permission === 'default'
                          ) {
                            void window.Notification.requestPermission();
                          }
                          showToast('Test reminder scheduled in 5 seconds');
                          window.setTimeout(() => {
                            if (
                              typeof window !== 'undefined' &&
                              'Notification' in window &&
                              window.Notification.permission === 'granted'
                            ) {
                              new window.Notification(
                                `MediMitra · ${activePatient.fullName}: ${target.medicineName}`,
                                {
                                  body: `${target.dosage} · Box ${target.compartment} · ${target.foodInstruction}`,
                                }
                              );
                            }
                            setActiveReminderId(target.id);
                            setScreen('reminder');
                          }, 5000);
                        }}
                        className="w-full py-2.5 bg-blue-50 hover:bg-blue-100 border border-blue-200 text-blue-900 text-xs font-bold rounded-xl cursor-pointer"
                      >
                        Test Background Reminder (5s)
                      </button>
                    </div>

                    <div className="space-y-2">
                      <div className="text-sm font-bold text-slate-900">
                        Separate Interface Mode
                      </div>
                      <div className="grid grid-cols-2 gap-2.5">
                        <button
                          type="button"
                          onClick={() => setRole('PATIENT')}
                          className={`py-3 rounded-xl text-sm font-bold border cursor-pointer ${
                            role === 'PATIENT'
                              ? 'bg-blue-700 text-white border-blue-700'
                              : 'bg-white text-slate-800 border-blue-200'
                          }`}
                        >
                          Simple Patient
                        </button>
                        <button
                          type="button"
                          onClick={() => setRole('CAREGIVER')}
                          className={`py-3 rounded-xl text-sm font-bold border cursor-pointer ${
                            role === 'CAREGIVER'
                              ? 'bg-blue-700 text-white border-blue-700'
                              : 'bg-white text-slate-800 border-blue-200'
                          }`}
                        >
                          Family Caregiver
                        </button>
                      </div>
                    </div>

                    {/* Dedicated About MediMitra Section */}
                    <div className="bg-white border border-blue-100 rounded-2xl p-4 space-y-2.5">
                      <div className="flex items-center gap-3">
                        <img
                          src="/assets/aistudio/image_c6d79474.png"
                          alt="MediMitra Logo"
                          className="w-12 h-12 object-contain rounded-xl bg-white border border-blue-100 p-1 shrink-0"
                        />
                        <div className="min-w-0">
                          <div className="text-base font-bold text-blue-900">About MediMitra</div>
                          <div className="text-sm font-semibold text-slate-900 leading-snug">
                            MediMitra — Your Trusted Medicine Companion
                          </div>
                        </div>
                      </div>
                      <p className="text-xs text-slate-600 leading-relaxed">
                        Developed under the DICE Program at Kuppam Engineering College, Kuppam.
                      </p>
                      <div className="h-12 rounded-xl border border-dashed border-blue-300 bg-blue-50/50 flex items-center justify-center text-xs font-medium text-slate-500">
                        Reserved for officially approved DICE logo
                      </div>
                      <button
                        type="button"
                        onClick={() => setShowSplash(true)}
                        className="w-full py-2.5 bg-blue-50 hover:bg-blue-100 border border-blue-200 text-blue-900 text-xs font-bold rounded-xl cursor-pointer"
                      >
                        View Splash Screen
                      </button>
                      <PWAInstallButton />
                    </div>
                  </div>
                )}
              </div>

              {/* Voice Banner */}
              {spokenScript && (
                <div className="mx-3 mb-2 px-3.5 py-2.5 bg-blue-950 text-white text-xs rounded-xl shadow-md space-y-1">
                  <div className="font-bold flex items-center gap-1.5">
                    <Volume2 className="w-4 h-4" />
                    Voice Guidance ({language})
                  </div>
                  <div className="text-blue-100 leading-snug">{spokenScript}</div>
                </div>
              )}

              {/* Toast Feedback */}
              {toast && (
                <div className="mx-3 mb-2 px-3.5 py-2.5 bg-slate-900 text-white text-xs font-medium rounded-xl shadow-md flex items-center gap-2">
                  <CheckCircle2 className="w-4 h-4 text-emerald-400 shrink-0" />
                  <span>{toast}</span>
                </div>
              )}

              {/* Bottom Navigation (5 Simple Elderly-Friendly Tabs) */}
              {showBottomBar && (
                <nav className="h-[68px] bg-white border-t border-blue-100 grid grid-cols-5 items-center shrink-0">
                  {[
                    { id: 'home' as ScreenId, label: 'Home', icon: <Home className="w-5 h-5" /> },
                    {
                      id: 'schedule' as ScreenId,
                      label: 'Medicines',
                      icon: <CalendarDays className="w-5 h-5" />,
                    },
                    {
                      id: 'medicine_box' as ScreenId,
                      label: 'Box',
                      icon: <Grid2x2 className="w-5 h-5" />,
                    },
                    {
                      id: 'history' as ScreenId,
                      label: 'History',
                      icon: <History className="w-5 h-5" />,
                    },
                    {
                      id: 'profile' as ScreenId,
                      label: 'Profile',
                      icon: <User className="w-5 h-5" />,
                    },
                  ].map((tab) => {
                    const active = screen === tab.id;
                    return (
                      <button
                        key={tab.id}
                        type="button"
                        onClick={() => navigateWithVoice(tab.id)}
                        className={`flex flex-col items-center justify-center gap-1 h-full cursor-pointer transition-colors ${
                          active
                            ? 'text-blue-700 font-bold bg-blue-50/70'
                            : 'text-slate-600 hover:text-slate-900'
                        }`}
                      >
                        {tab.icon}
                        <span className="text-[11px] leading-none">{tab.label}</span>
                      </button>
                    );
                  })}
                </nav>
              )}

              {/* NEED HELP Dialog */}
              {showNeedHelpModal && activeReminder && (
                <div className="absolute inset-0 bg-slate-900/50 flex items-center justify-center p-4 z-20">
                  <div className="w-full bg-white rounded-2xl p-5 space-y-3 border border-blue-200 shadow-lg">
                    <div className="flex items-center gap-2 text-rose-700">
                      <BellRing className="w-5 h-5" />
                      <h3 className="text-base font-bold">Notify Family Caregiver</h3>
                    </div>
                    <p className="text-sm text-slate-700">
                      Alert Anita Sharma for{' '}
                      <span className="font-semibold">{activePatient.fullName}</span> (
                      <span className="font-semibold">{activeReminder.medicineName}</span>):
                    </p>
                    <div className="space-y-2">
                      {[
                        'Cannot open medicine box',
                        'Not sure about food timing',
                        'Feeling dizzy or unwell',
                      ].map((reason) => (
                        <button
                          key={reason}
                          type="button"
                          onClick={() => handleNeedHelp(activeReminder.id, reason)}
                          className="w-full py-3 px-3.5 bg-blue-50 hover:bg-blue-100 border border-blue-200 text-blue-900 text-sm font-bold rounded-xl text-left cursor-pointer"
                        >
                          {reason}
                        </button>
                      ))}
                    </div>
                    <button
                      type="button"
                      onClick={() => setShowNeedHelpModal(false)}
                      className="w-full py-2.5 text-sm font-semibold text-slate-600 cursor-pointer"
                    >
                      Cancel
                    </button>
                  </div>
                </div>
              )}
                </>
              )}
            </div>
          </div>

          {/* Right Column: Interactive 8-Screen Inspector & Low-Literacy Controls */}
          {!isStandalonePWA && (
          <div className="lg:col-span-7 space-y-6">
            <div className="bg-white border border-blue-100 rounded-2xl p-6 space-y-4">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <div className="text-xs font-semibold text-blue-700">
                  Your Trusted Medicine Companion · Developed under the DICE Program
                </div>
                <PWAInstallButton compact />
              </div>
              <h1 className="text-2xl font-bold text-slate-900 tracking-tight">
                MediMitra Accessible Mobile Prototype
              </h1>
              <p className="text-sm text-slate-600 leading-relaxed">
                Redesigned around large medicine photographs, universal time-of-day pictures
                (Sunrise, Overhead Sun, Sunset, Moon &amp; Stars), four consistent box colours,
                and spoken guidance in English, Telugu, Tamil, and Kannada.
              </p>

              {/* Quick Mode Switcher for Testing Patient vs Caregiver Separation */}
              <div className="flex flex-wrap items-center gap-3 pt-1">
                <span className="text-xs font-bold text-slate-700">Active View Mode:</span>
                <button
                  type="button"
                  onClick={() => {
                    setShowSplash(false);
                    setRole('PATIENT');
                    if (screen === 'add_medicine') setScreen('home');
                  }}
                  className={`px-3.5 py-2 text-xs font-bold rounded-xl border cursor-pointer ${
                    role === 'PATIENT'
                      ? 'bg-blue-700 text-white border-blue-700'
                      : 'bg-white text-slate-700 border-blue-200'
                  }`}
                >
                  Simple Patient Mode
                </button>
                <button
                  type="button"
                  onClick={() => {
                    setShowSplash(false);
                    setRole('CAREGIVER');
                  }}
                  className={`px-3.5 py-2 text-xs font-bold rounded-xl border cursor-pointer ${
                    role === 'CAREGIVER'
                      ? 'bg-blue-700 text-white border-blue-700'
                      : 'bg-white text-slate-700 border-blue-200'
                  }`}
                >
                  Family Caregiver Mode
                </button>
                <button
                  type="button"
                  onClick={() => setShowSplash(true)}
                  className="px-3.5 py-2 text-xs font-bold rounded-xl border border-blue-300 bg-blue-50 text-blue-800 hover:bg-blue-100 cursor-pointer"
                >
                  View Splash Screen
                </button>
              </div>
            </div>

            {/* Direct 8-Screen Navigator */}
            <div className="bg-white border border-blue-100 rounded-2xl p-6 space-y-4">
              <h2 className="text-base font-bold text-slate-900">Inspect All 8 Screens</h2>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                {SCREEN_LIST.map((item) => {
                  const active = screen === item.id;
                  return (
                    <button
                      key={item.id}
                      type="button"
                      onClick={() => {
                        setShowSplash(false);
                        if (item.id === 'add_medicine') setRole('CAREGIVER');
                        setScreen(item.id);
                      }}
                      className={`text-left p-3.5 rounded-xl border transition-colors cursor-pointer ${
                        active
                          ? 'bg-blue-50 border-blue-600'
                          : 'bg-white border-blue-100 hover:border-blue-300'
                      }`}
                    >
                      <div className="flex items-center justify-between gap-2">
                        <span className="text-sm font-bold text-slate-900">
                          {item.number}. {item.title}
                        </span>
                        {active && (
                          <span className="text-[11px] font-bold text-blue-700 shrink-0">
                            Active
                          </span>
                        )}
                      </div>
                      <div className="text-xs text-slate-600 mt-1">{item.subtitle}</div>
                    </button>
                  );
                })}
              </div>
            </div>

            {/* Picture + Colour Medicine Box Legend */}
            <div className="bg-white border border-blue-100 rounded-2xl p-6 space-y-4">
              <h2 className="text-base font-bold text-slate-900">
                Visual Time-of-Day &amp; 4-Colour Medicine Box Mapping
              </h2>
              <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
                {COMPARTMENTS.map((box) => (
                  <button
                    key={box.code}
                    type="button"
                    onClick={() => {
                      setShowSplash(false);
                      setSelectedBox(box.code);
                      setScreen('medicine_box');
                    }}
                    className={`text-left p-3 rounded-xl border-2 cursor-pointer space-y-2 ${box.cardClass}`}
                  >
                    <TimeOfDayPicture code={box.code} className="w-full h-16 rounded-lg" />
                    <div className="text-sm font-bold">{box.timeOfDay}</div>
                    <div className="text-xs font-semibold">
                      {box.colorLabel} · Box {box.code}
                    </div>
                  </button>
                ))}
              </div>
            </div>
          </div>
          )}
        </div>
      </main>
      <OfflineIndicator />
    </div>
  );
}

function MedicinePhoto({
  schedule,
  className = '',
}: {
  schedule: MedicationSchedule;
  className?: string;
}) {
  const box = COMPARTMENTS.find((c) => c.code === schedule.compartment)!;
  const src =
    schedule.medicinePhotoUrl ??
    buildMedicinePhotoSvg(schedule.medicineName, schedule.dosage, schedule.visualStyle);

  return (
    <div className={`relative rounded-2xl overflow-hidden border-2 border-slate-200 bg-white ${className}`}>
      <img
        src={src}
        alt={`${schedule.medicineName} photograph`}
        className="w-full h-full object-cover"
      />
      <span
        className={`absolute top-1.5 right-1.5 px-2 py-0.5 rounded-lg border text-[11px] font-bold shadow-sm ${box.badgeClass}`}
      >
        Box {box.code}
      </span>
    </div>
  );
}

function TimeOfDayPicture({
  code,
  className = '',
}: {
  code: BoxCompartment;
  className?: string;
}) {
  if (code === 'A') {
    // Sunrise (Morning / Yellow)
    return (
      <svg viewBox="0 0 120 84" className={`overflow-hidden ${className}`} aria-hidden="true">
        <rect width="120" height="84" fill="#FEF3C7" />
        <g stroke="#F59E0B" strokeWidth="4" strokeLinecap="round">
          <line x1="60" y1="14" x2="60" y2="24" />
          <line x1="32" y1="24" x2="40" y2="32" />
          <line x1="88" y1="24" x2="80" y2="32" />
          <line x1="20" y1="46" x2="31" y2="48" />
          <line x1="100" y1="46" x2="89" y2="48" />
        </g>
        <circle cx="60" cy="54" r="21" fill="#FBBF24" />
        <path d="M0 58 Q40 48 80 58 T120 55 L120 84 L0 84 Z" fill="#65A30D" />
      </svg>
    );
  }
  if (code === 'B') {
    // Overhead Sun (Afternoon / Pink)
    return (
      <svg viewBox="0 0 120 84" className={`overflow-hidden ${className}`} aria-hidden="true">
        <rect width="120" height="84" fill="#FCE7F3" />
        <g stroke="#F97316" strokeWidth="4" strokeLinecap="round">
          <line x1="60" y1="7" x2="60" y2="15" />
          <line x1="60" y1="45" x2="60" y2="53" />
          <line x1="37" y1="30" x2="45" y2="30" />
          <line x1="75" y1="30" x2="83" y2="30" />
          <line x1="44" y1="14" x2="50" y2="20" />
          <line x1="76" y1="14" x2="70" y2="20" />
          <line x1="44" y1="46" x2="50" y2="40" />
          <line x1="76" y1="46" x2="70" y2="40" />
        </g>
        <circle cx="60" cy="30" r="14" fill="#FACC15" />
        <circle cx="32" cy="65" r="13" fill="#FFFFFF" />
        <circle cx="50" cy="63" r="15" fill="#FFFFFF" />
        <circle cx="88" cy="66" r="12" fill="#FFFFFF" />
      </svg>
    );
  }
  if (code === 'C') {
    // Sunset (Evening / Blue)
    return (
      <svg viewBox="0 0 120 84" className={`overflow-hidden ${className}`} aria-hidden="true">
        <rect width="120" height="84" fill="#DBEAFE" />
        <rect width="120" height="54" fill="#BFDBFE" />
        <circle cx="60" cy="53" r="20" fill="#EA580C" />
        <circle cx="60" cy="53" r="13" fill="#FB923C" />
        <rect y="54" width="120" height="30" fill="#1D4ED8" />
        <line x1="34" y1="64" x2="86" y2="64" stroke="#FDBA74" strokeWidth="4" strokeLinecap="round" />
        <line x1="46" y1="74" x2="74" y2="74" stroke="#FDBA74" strokeWidth="3" strokeLinecap="round" />
      </svg>
    );
  }
  // Moon with Stars (Night / Purple)
  return (
    <svg viewBox="0 0 120 84" className={`overflow-hidden ${className}`} aria-hidden="true">
      <rect width="120" height="84" fill="#312E81" />
      <circle cx="54" cy="42" r="20" fill="#FDE68A" />
      <circle cx="64" cy="36" r="17" fill="#312E81" />
      <circle cx="92" cy="22" r="4" fill="#FEF08A" />
      <circle cx="98" cy="48" r="3" fill="#FEF08A" />
      <circle cx="24" cy="24" r="3.5" fill="#FEF08A" />
      <circle cx="78" cy="66" r="2.8" fill="#FEF08A" />
    </svg>
  );
}

function FoodTimingPicture({
  instruction,
  className = '',
}: {
  instruction: FoodInstruction;
  className?: string;
}) {
  const accent =
    instruction === 'Before Food' || instruction === 'Empty Stomach'
      ? '#D97706'
      : instruction === 'No Food Restriction'
        ? '#1D4ED8'
        : '#15803D';
  const bg =
    instruction === 'Before Food' || instruction === 'Empty Stomach'
      ? '#FEF3C7'
      : instruction === 'No Food Restriction'
        ? '#DBEAFE'
        : '#DCFCE7';
  const showFoodOnPlate = instruction === 'After Food' || instruction === 'With Food';
  const pillX =
    instruction === 'Before Food' || instruction === 'Empty Stomach'
      ? 14
      : instruction === 'After Food'
        ? 58
        : instruction === 'With Food'
          ? 38
          : 15;

  return (
    <svg viewBox="0 0 72 72" className={`overflow-hidden ${className}`} aria-hidden="true">
      <rect width="72" height="72" rx="12" fill={bg} />
      <circle cx="38" cy="38" r="18" fill="#FFFFFF" stroke={accent} strokeWidth="3.5" />
      {showFoodOnPlate && <circle cx="38" cy="38" r="7" fill={accent} />}
      <circle cx={pillX} cy="38" r="6" fill="#FFFFFF" stroke="#1D4ED8" strokeWidth="3" />
    </svg>
  );
}

function FoodBadge({ instruction }: { instruction: FoodInstruction }) {
  const palette =
    instruction === 'Before Food' || instruction === 'Empty Stomach'
      ? 'bg-amber-100 text-amber-900'
      : instruction === 'No Food Restriction'
        ? 'bg-blue-100 text-blue-900'
        : 'bg-emerald-100 text-emerald-900';

  const simpleText =
    FOOD_TIMING_OPTIONS.find((f) => f.id === instruction)?.simpleLabel ?? instruction;

  return (
    <span
      className={`inline-flex items-center gap-1.5 px-2.5 py-1 rounded-lg text-xs font-bold ${palette}`}
    >
      <Utensils className="w-3.5 h-3.5" />
      {simpleText}
    </span>
  );
}

function StatusBadge({ status }: { status: MedicationSchedule['status'] }) {
  const color =
    status === 'Taken'
      ? 'bg-emerald-100 text-emerald-900'
      : status === 'Remind Later'
        ? 'bg-amber-100 text-amber-900'
        : status === 'Help Requested' || status === 'Missed'
          ? 'bg-rose-100 text-rose-900'
          : 'bg-blue-100 text-blue-900';

  return (
    <span className={`px-2.5 py-1 rounded-lg text-xs font-bold shrink-0 ${color}`}>{status}</span>
  );
}

function SettingRow({
  title,
  subtitle,
  enabled,
  onToggle,
}: {
  title: string;
  subtitle: string;
  enabled: boolean;
  onToggle: () => void;
}) {
  return (
    <div className="flex items-center justify-between gap-3">
      <div>
        <div className="text-sm font-bold text-slate-900">{title}</div>
        <div className="text-xs text-slate-600">{subtitle}</div>
      </div>
      <button
        type="button"
        onClick={onToggle}
        className={`px-3.5 py-1.5 rounded-xl text-xs font-bold cursor-pointer ${
          enabled ? 'bg-blue-700 text-white' : 'bg-slate-200 text-slate-700'
        }`}
      >
        {enabled ? 'On' : 'Off'}
      </button>
    </div>
  );
}
