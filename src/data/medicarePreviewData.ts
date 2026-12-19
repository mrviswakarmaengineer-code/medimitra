export type VoiceLanguage = 'English' | 'Telugu' | 'Tamil' | 'Kannada';

export type Gender = 'Male' | 'Female' | 'Other';

export type BloodGroup = '' | 'A+' | 'A-' | 'B+' | 'B-' | 'AB+' | 'AB-' | 'O+' | 'O-';

export const BLOOD_GROUPS: Exclude<BloodGroup, ''>[] = [
  'A+',
  'A-',
  'B+',
  'B-',
  'AB+',
  'AB-',
  'O+',
  'O-',
];

export type BoxCompartment = 'A' | 'B' | 'C' | 'D';

export type FoodInstruction =
  | 'Before Food'
  | 'After Food'
  | 'With Food'
  | 'Empty Stomach'
  | 'No Food Restriction'
  | 'Custom Doctor Instructions';

export type MedicineForm =
  | 'Tablet'
  | 'Capsule'
  | 'Syrup'
  | 'Injection'
  | 'Drops'
  | 'Inhaler'
  | 'Other';

export type ScheduleType = 'EVERY_DAY' | 'SELECTED_WEEKDAYS' | 'CUSTOM_INTERVAL';

export type WeekdayCode = 'MON' | 'TUE' | 'WED' | 'THU' | 'FRI' | 'SAT' | 'SUN';

export const ALL_WEEKDAYS: WeekdayCode[] = ['MON', 'TUE', 'WED', 'THU', 'FRI', 'SAT', 'SUN'];

export type DoseStatus = 'Due Now' | 'Taken' | 'Remind Later' | 'Missed' | 'Help Requested';

export type CurrentMedicineStatus =
  | 'DUE_NOW'
  | 'OVERDUE'
  | 'UPCOMING'
  | 'ALL_COMPLETED'
  | 'NO_SCHEDULE';

export type MedicineVisualStyle =
  | 'white_strip'
  | 'peach_strip'
  | 'oval_strip'
  | 'yellow_strip'
  | 'calcium_bottle'
  | 'pink_strip'
  | 'capsule_strip';

export interface FamilyPatient {
  id: string;
  fullName: string;
  dateOfBirth: string; // ISO YYYY-MM-DD
  age: number; // Always auto-calculated from dateOfBirth
  gender: Gender;
  bloodGroup: BloodGroup; // Optional
  emergencyContactName: string;
  emergencyContactPhone: string;
  preferredLanguage: VoiceLanguage;
  photoDataUrl?: string;
  createdAtMs: number;
}

export interface MedicationSchedule {
  id: string;
  patientId: string;
  medicineName: string;
  strength: string;
  dosage: string;
  form: MedicineForm;
  compartment: BoxCompartment;
  timeLabel: string;
  times: string[];
  startDate: string;
  endDate: string | null;
  isOngoing: boolean;
  scheduleType: ScheduleType;
  weekdays: WeekdayCode[];
  customIntervalDays: number;
  foodInstruction: FoodInstruction;
  customFoodInstruction: string;
  reminderRepeatMinutes: 0 | 10 | 15;
  additionalInstructions: string;
  prescriptionCode: string;
  prescribingDoctor: string;
  medicinePhotoUrl?: string;
  visualStyle: MedicineVisualStyle;
  status: DoseStatus;
  lastConfirmedAt?: string;
  isActive: boolean;
}

export interface DoseConfirmationRecord {
  instanceKey: string;
  scheduleId: string;
  patientId: string;
  dateKey: string;
  timeLabel: string;
  status: DoseStatus;
  updatedAt: string;
  confirmedByPatientId: string;
}

export interface DailyDoseInstance {
  instanceKey: string;
  scheduleId: string;
  patientId: string;
  dateKey: string;
  medicineName: string;
  strength: string;
  dosage: string;
  form: MedicineForm;
  compartment: BoxCompartment;
  timeLabel: string;
  timeMinutes: number;
  foodInstruction: FoodInstruction;
  customFoodInstruction: string;
  additionalInstructions: string;
  medicinePhotoUrl?: string;
  visualStyle: MedicineVisualStyle;
  status: DoseStatus;
  schedule: MedicationSchedule;
}

export interface CurrentMedicineResolution {
  status: CurrentMedicineStatus;
  activeDoses: DailyDoseInstance[];
  scheduledTimeLabel: string;
  nextUpcomingTimeLabel: string;
}

export interface DoseHistoryEntry {
  id: string;
  patientId: string;
  scheduleId: string;
  medicineName: string;
  dosage: string;
  compartment: BoxCompartment;
  foodInstruction: FoodInstruction;
  scheduledTime: string;
  actionTime: string;
  status: DoseStatus;
  confirmedBy: string;
}

export interface CapturedPrescription {
  id: string;
  patientId: string;
  title: string;
  doctorName: string;
  capturedAt: string;
  imageDataUrl?: string;
}

export const LANGUAGE_OPTIONS: {
  id: VoiceLanguage;
  nativeName: string;
  englishName: string;
  bcp47: string;
}[] = [
  { id: 'English', nativeName: 'English', englishName: 'English', bcp47: 'en-US' },
  { id: 'Telugu', nativeName: 'తెలుగు', englishName: 'Telugu', bcp47: 'te-IN' },
  { id: 'Tamil', nativeName: 'தமிழ்', englishName: 'Tamil', bcp47: 'ta-IN' },
  { id: 'Kannada', nativeName: 'ಕನ್ನಡ', englishName: 'Kannada', bcp47: 'kn-IN' },
];

export const COMPARTMENTS: {
  code: BoxCompartment;
  cardClass: string;
  badgeClass: string;
  hexBg: string;
  hexText: string;
}[] = [
  {
    code: 'A',
    cardClass: 'bg-amber-50 border-amber-500 text-amber-950',
    badgeClass: 'bg-amber-200 text-amber-950 border-amber-500',
    hexBg: '#FEF3C7',
    hexText: '#92400E',
  },
  {
    code: 'B',
    cardClass: 'bg-pink-50 border-pink-500 text-pink-950',
    badgeClass: 'bg-pink-200 text-pink-950 border-pink-500',
    hexBg: '#FCE7F3',
    hexText: '#9D174D',
  },
  {
    code: 'C',
    cardClass: 'bg-blue-50 border-blue-600 text-blue-950',
    badgeClass: 'bg-blue-200 text-blue-950 border-blue-600',
    hexBg: '#DBEAFE',
    hexText: '#1E40AF',
  },
  {
    code: 'D',
    cardClass: 'bg-purple-50 border-purple-600 text-purple-950',
    badgeClass: 'bg-purple-200 text-purple-950 border-purple-600',
    hexBg: '#EDE9FE',
    hexText: '#5B21B6',
  },
];

// Clean empty initial collections for fresh installs (0 sample patients, medicines, or logs).
export const INITIAL_PATIENTS: FamilyPatient[] = [];
export const INITIAL_SCHEDULES: MedicationSchedule[] = [];
export const INITIAL_HISTORY: DoseHistoryEntry[] = [];
export const INITIAL_PRESCRIPTIONS: CapturedPrescription[] = [];

export function buildMedicinePhotoSvg(
  medicineName: string,
  dosage: string,
  style: MedicineVisualStyle,
  hideName = false
): string {
  const pillColor =
    style === 'peach_strip'
      ? '#FB923C'
      : style === 'oval_strip'
        ? '#3B82F6'
        : style === 'yellow_strip'
          ? '#FACC15'
          : style === 'pink_strip'
            ? '#F472B6'
            : style === 'capsule_strip'
              ? '#7C3AED'
              : '#E2E8F0';

  const pillStroke = style === 'white_strip' ? '#475569' : '#FFFFFF';
  const topLabel = hideName ? 'MEDIMITRA' : medicineName.slice(0, 18);

  if (style === 'calcium_bottle') {
    const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="220" height="140" viewBox="0 0 220 140">
      <rect width="220" height="140" rx="16" fill="#EFF6FF"/>
      <rect x="78" y="18" width="64" height="20" rx="5" fill="#1D4ED8"/>
      <rect x="66" y="38" width="88" height="84" rx="14" fill="#FFFFFF" stroke="#93C5FD" stroke-width="3"/>
      <rect x="74" y="60" width="72" height="44" rx="6" fill="#DBEAFE"/>
      <text x="110" y="79" text-anchor="middle" font-family="sans-serif" font-size="11" font-weight="bold" fill="#1E3A8A">${escapeXml(topLabel)}</text>
      <text x="110" y="96" text-anchor="middle" font-family="sans-serif" font-size="10" fill="#1D4ED8">${escapeXml(dosage)}</text>
    </svg>`;
    return `data:image/svg+xml;utf8,${encodeURIComponent(svg)}`;
  }

  const pills: string[] = [];
  for (let row = 0; row < 2; row++) {
    for (let col = 0; col < 5; col++) {
      const cx = 42 + col * 34;
      const cy = 44 + row * 34;
      if (style === 'oval_strip' || style === 'capsule_strip') {
        pills.push(
          `<rect x="${cx - 12}" y="${cy - 7}" width="24" height="14" rx="7" fill="${pillColor}" stroke="${pillStroke}" stroke-width="2"/>`
        );
      } else {
        pills.push(
          `<circle cx="${cx}" cy="${cy}" r="11" fill="${pillColor}" stroke="${pillStroke}" stroke-width="2"/>`
        );
      }
    }
  }

  const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="220" height="140" viewBox="0 0 220 140">
    <rect width="220" height="140" rx="16" fill="#F8FAFC"/>
    <rect x="14" y="14" width="192" height="112" rx="14" fill="#E2E8F0" stroke="#94A3B8" stroke-width="2"/>
    <rect x="20" y="20" width="180" height="80" rx="10" fill="#FFFFFF"/>
    ${pills.join('')}
    <text x="110" y="117" text-anchor="middle" font-family="sans-serif" font-size="11" font-weight="bold" fill="#0F172A">${escapeXml(topLabel)} · ${escapeXml(dosage)}</text>
  </svg>`;
  return `data:image/svg+xml;utf8,${encodeURIComponent(svg)}`;
}

function escapeXml(str: string): string {
  return str.replace(/[<>&'"]/g, (ch) => {
    switch (ch) {
      case '<':
        return '&lt;';
      case '>':
        return '&gt;';
      case '&':
        return '&amp;';
      case "'":
        return '&apos;';
      case '"':
        return '&quot;';
      default:
        return ch;
    }
  });
}
