export type UserRole = 'PATIENT' | 'CAREGIVER';

export type Gender = 'Male' | 'Female' | 'Other';

export interface CapturedPrescription {
  id: string;
  patientId: string;
  title: string;
  doctorName: string;
  capturedAt: string;
  imageDataUrl: string;
}

export interface FamilyPatient {
  id: string;
  fullName: string;
  age: number;
  gender: Gender;
  relation: string;
  bloodGroup: string;
  phone: string;
}

export type BoxCompartment = 'A' | 'B' | 'C' | 'D';

export type FoodInstruction =
  | 'Before Food'
  | 'After Food'
  | 'With Food'
  | 'Empty Stomach'
  | 'No Food Restriction';

export type VoiceLanguage = 'English' | 'Telugu' | 'Tamil' | 'Kannada';

export type DoseStatus = 'Due Now' | 'Taken' | 'Remind Later' | 'Missed' | 'Help Requested';

export type MedicineVisualStyle =
  | 'white_strip'
  | 'peach_strip'
  | 'oval_strip'
  | 'yellow_strip'
  | 'calcium_bottle'
  | 'pink_strip'
  | 'capsule_strip';

export interface MedicationSchedule {
  id: string;
  patientId: string;
  medicineName: string;
  dosage: string;
  compartment: BoxCompartment;
  timeLabel: string;
  foodInstruction: FoodInstruction;
  prescriptionCode: string;
  prescribingDoctor: string;
  remainingUnits: number;
  status: DoseStatus;
  lastConfirmedAt?: string;
  /** Caregiver-uploaded photo of actual strip/container, or crisp default visual */
  medicinePhotoUrl?: string;
  visualStyle: MedicineVisualStyle;
}

export interface MedicineHistoryEntry {
  id: string;
  patientId: string;
  medicineName: string;
  dosage: string;
  compartment: BoxCompartment;
  foodInstruction: FoodInstruction;
  scheduledTime: string;
  actionTime: string;
  status: DoseStatus;
  confirmedBy: string;
}

export const COMPARTMENTS: {
  code: BoxCompartment;
  colorLabel: string;
  timeOfDay: 'Morning' | 'Afternoon' | 'Evening' | 'Night';
  simpleTimeWord: string;
  title: string;
  slotDescription: string;
  cardClass: string;
  badgeClass: string;
}[] = [
  {
    code: 'A',
    colorLabel: 'Yellow',
    timeOfDay: 'Morning',
    simpleTimeWord: 'Morning',
    title: 'Yellow · Morning',
    slotDescription: 'Sunrise · Box A',
    cardClass: 'bg-yellow-100 border-yellow-500 text-yellow-950',
    badgeClass: 'bg-yellow-200 border-yellow-600 text-yellow-950',
  },
  {
    code: 'B',
    colorLabel: 'Pink',
    timeOfDay: 'Afternoon',
    simpleTimeWord: 'Afternoon',
    title: 'Pink · Afternoon',
    slotDescription: 'Afternoon Sun · Box B',
    cardClass: 'bg-pink-100 border-pink-500 text-pink-950',
    badgeClass: 'bg-pink-200 border-pink-600 text-pink-950',
  },
  {
    code: 'C',
    colorLabel: 'Blue',
    timeOfDay: 'Evening',
    simpleTimeWord: 'Evening',
    title: 'Blue · Evening',
    slotDescription: 'Sunset · Box C',
    cardClass: 'bg-blue-100 border-blue-600 text-blue-950',
    badgeClass: 'bg-blue-200 border-blue-700 text-blue-950',
  },
  {
    code: 'D',
    colorLabel: 'Purple',
    timeOfDay: 'Night',
    simpleTimeWord: 'Night',
    title: 'Purple · Night',
    slotDescription: 'Moon & Stars · Box D',
    cardClass: 'bg-purple-100 border-purple-600 text-purple-950',
    badgeClass: 'bg-purple-200 border-purple-700 text-purple-950',
  },
];

export const FOOD_TIMING_OPTIONS: {
  id: FoodInstruction;
  simpleLabel: string;
  description: string;
}[] = [
  {
    id: 'Before Food',
    simpleLabel: 'Before Eating',
    description: 'Take before food.',
  },
  {
    id: 'After Food',
    simpleLabel: 'After Eating',
    description: 'Take after eating.',
  },
  {
    id: 'With Food',
    simpleLabel: 'With Food',
    description: 'Take while eating food.',
  },
  {
    id: 'Empty Stomach',
    simpleLabel: 'Empty Stomach',
    description: 'Take first, before breakfast.',
  },
  {
    id: 'No Food Restriction',
    simpleLabel: 'Any Time',
    description: 'Take with or without food.',
  },
];

export const VOICE_LANGUAGES: {
  id: VoiceLanguage;
  nativeLabel: string;
  localeTag: string;
}[] = [
  { id: 'English', nativeLabel: 'English', localeTag: 'en-US' },
  { id: 'Telugu', nativeLabel: 'తెలుగు', localeTag: 'te-IN' },
  { id: 'Tamil', nativeLabel: 'தமிழ்', localeTag: 'ta-IN' },
  { id: 'Kannada', nativeLabel: 'ಕನ್ನಡ', localeTag: 'kn-IN' },
];

export function buildMedicinePhotoSvg(
  medicineName: string,
  dosage: string,
  style: MedicineVisualStyle
): string {
  const paletteMap: Record<
    MedicineVisualStyle,
    { stripBg: string; pillFill: string; pillStroke: string; accent: string; isBottle?: boolean }
  > = {
    white_strip: { stripBg: '#E2E8F0', pillFill: '#FFFFFF', pillStroke: '#64748B', accent: '#1D4ED8' },
    peach_strip: { stripBg: '#FFEDD5', pillFill: '#FB923C', pillStroke: '#C2410C', accent: '#EA580C' },
    oval_strip: { stripBg: '#DBEAFE', pillFill: '#FFFFFF', pillStroke: '#2563EB', accent: '#1E40AF' },
    yellow_strip: { stripBg: '#FEF9C3', pillFill: '#FACC15', pillStroke: '#A16207', accent: '#854D0E' },
    calcium_bottle: {
      stripBg: '#EEF2FF',
      pillFill: '#FFFFFF',
      pillStroke: '#1D4ED8',
      accent: '#1D4ED8',
      isBottle: true,
    },
    pink_strip: { stripBg: '#FCE7F3', pillFill: '#F472B6', pillStroke: '#BE185D', accent: '#9D174D' },
    capsule_strip: { stripBg: '#F3E8FF', pillFill: '#A855F7', pillStroke: '#6B21A8', accent: '#6B21A8' },
  };

  const p = paletteMap[style];
  const safeName = medicineName.replace(/&/g, '&amp;').replace(/</g, '&lt;').slice(0, 22);
  const safeDose = dosage.replace(/&/g, '&amp;').replace(/</g, '&lt;').slice(0, 24);

  if (p.isBottle) {
    const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="320" height="190" viewBox="0 0 320 190">
      <rect width="320" height="190" rx="18" fill="${p.stripBg}"/>
      <rect x="115" y="18" width="90" height="22" rx="6" fill="${p.accent}"/>
      <rect x="95" y="40" width="130" height="128" rx="18" fill="#FFFFFF" stroke="${p.pillStroke}" stroke-width="4"/>
      <rect x="103" y="68" width="114" height="62" rx="8" fill="#DBEAFE"/>
      <text x="160" y="96" text-anchor="middle" font-family="sans-serif" font-size="14" font-weight="bold" fill="#0F172A">${safeName}</text>
      <text x="160" y="116" text-anchor="middle" font-family="sans-serif" font-size="12" fill="#334155">${safeDose}</text>
      <circle cx="64" cy="138" r="14" fill="#FFFFFF" stroke="${p.pillStroke}" stroke-width="3"/>
      <circle cx="256" cy="138" r="14" fill="#FFFFFF" stroke="${p.pillStroke}" stroke-width="3"/>
    </svg>`;
    return `data:image/svg+xml;charset=utf-8,${encodeURIComponent(svg)}`;
  }

  const circles = [74, 131, 189, 246]
    .map(
      (cx) => `
      <rect x="${cx - 22}" y="38" width="44" height="44" rx="10" fill="#FFFFFF" fill-opacity="0.7" stroke="#94A3B8" stroke-width="2"/>
      <circle cx="${cx}" cy="60" r="14" fill="${p.pillFill}" stroke="${p.pillStroke}" stroke-width="3"/>
      <rect x="${cx - 22}" y="94" width="44" height="44" rx="10" fill="#FFFFFF" fill-opacity="0.7" stroke="#94A3B8" stroke-width="2"/>
      <circle cx="${cx}" cy="116" r="14" fill="${p.pillFill}" stroke="${p.pillStroke}" stroke-width="3"/>`
    )
    .join('');

  const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="320" height="190" viewBox="0 0 320 190">
    <rect width="320" height="190" rx="18" fill="#F8FAFC"/>
    <rect x="34" y="20" width="252" height="132" rx="16" fill="${p.stripBg}" stroke="#94A3B8" stroke-width="3"/>
    ${circles}
    <rect x="34" y="156" width="252" height="24" rx="8" fill="${p.accent}"/>
    <text x="160" y="172" text-anchor="middle" font-family="sans-serif" font-size="12" font-weight="bold" fill="#FFFFFF">${safeName} · ${safeDose}</text>
  </svg>`;
  return `data:image/svg+xml;charset=utf-8,${encodeURIComponent(svg)}`;
}

export function buildVoiceScript(
  schedule: MedicationSchedule,
  language: VoiceLanguage
): string {
  const box = COMPARTMENTS.find((c) => c.code === schedule.compartment)!;
  const med = schedule.medicineName;
  const dosage = schedule.dosage;

  if (language === 'Telugu') {
    const timeMap: Record<BoxCompartment, string> = {
      A: 'ఉదయం పసుపు పెట్టె',
      B: 'మధ్యాహ్నం గులాబీ పెట్టె',
      C: 'సాయంత్రం నీలం పెట్టె',
      D: 'రాత్రి ఊదా పెట్టె',
    };
    const foodMap: Record<FoodInstruction, string> = {
      'Before Food': 'భోజనానికి ముందు తీసుకోండి',
      'After Food': 'భోజనం తర్వాత తీసుకోండి',
      'With Food': 'భోజనంతో పాటు తీసుకోండి',
      'Empty Stomach': 'ఖాళీ కడుపుతో తీసుకోండి',
      'No Food Restriction': 'ఎప్పుడైనా తీసుకోవచ్చు',
    };
    return `నమస్కారం. ఇది ${timeMap[box.code]} సమయం. మీ మందుల పెట్టెలోని ${box.code} విభాగం నుండి ${med} (${dosage}) తీసుకోండి. ${foodMap[schedule.foodInstruction]}. రెండు మోతాదులు కలిపి తీసుకోవద్దు.`;
  }

  if (language === 'Tamil') {
    const timeMap: Record<BoxCompartment, string> = {
      A: 'காலை மஞ்சள் பெட்டி',
      B: 'மதியம் இளஞ்சிவப்பு பெட்டி',
      C: 'மாலை நீலப் பெட்டி',
      D: 'இரவு ஊதா பெட்டி',
    };
    const foodMap: Record<FoodInstruction, string> = {
      'Before Food': 'உணவுக்கு முன் எடுக்கவும்',
      'After Food': 'உணவுக்குப் பின் எடுக்கவும்',
      'With Food': 'உணவுடன் எடுக்கவும்',
      'Empty Stomach': 'வெறும் வயிற்றில் எடுக்கவும்',
      'No Food Restriction': 'எப்போது வேண்டுமானாலும் எடுக்கலாம்',
    };
    return `வணக்கம். இது ${timeMap[box.code]} நேரம். உங்கள் மருந்துப் பெட்டியில் உள்ள ${box.code} பிரிவிலிருந்து ${med} (${dosage}) எடுத்துக் கொள்ளுங்கள். ${foodMap[schedule.foodInstruction]}. இரண்டு மாத்திரைகள் சேர்த்து எடுக்க வேண்டாம்.`;
  }

  if (language === 'Kannada') {
    const timeMap: Record<BoxCompartment, string> = {
      A: 'ಬೆಳಿಗ್ಗೆ ಹಳದಿ ಬಾಕ್ಸ್',
      B: 'ಮಧ್ಯಾಹ್ನ ಗುಲಾಬಿ ಬಾಕ್ಸ್',
      C: 'ಸಂಜೆ ನೀಲಿ ಬಾಕ್ಸ್',
      D: 'ರಾತ್ರಿ ನೇರಳೆ ಬಾಕ್ಸ್',
    };
    const foodMap: Record<FoodInstruction, string> = {
      'Before Food': 'ಊಟದ ಮೊದಲು ತೆಗೆದುಕೊಳ್ಳಿ',
      'After Food': 'ಊಟದ ನಂತರ ತೆಗೆದುಕೊಳ್ಳಿ',
      'With Food': 'ಊಟದ ಜೊತೆಗೆ ತೆಗೆದುಕೊಳ್ಳಿ',
      'Empty Stomach': 'ಖಾಲಿ ಹೊಟ್ಟೆಯಲ್ಲಿ ತೆಗೆದುಕೊಳ್ಳಿ',
      'No Food Restriction': 'ಯಾವಾಗ ಬೇಕಾದರೂ ತೆಗೆದುಕೊಳ್ಳಿ',
    };
    return `ನಮಸ್ಕಾರ. ಇದು ${timeMap[box.code]} ಸಮಯ. ನಿಮ್ಮ ಔಷಧಿ ಬಾಕ್ಸ್‌ನ ${box.code} ಭಾಗದಿಂದ ${med} (${dosage}) ತೆಗೆದುಕೊಳ್ಳಿ. ${foodMap[schedule.foodInstruction]}. ಎರಡು ಡೋಸ್ ಒಟ್ಟಿಗೆ ತೆಗೆದುಕೊಳ್ಳಬೇಡಿ.`;
  }

  const foodMap: Record<FoodInstruction, string> = {
    'Before Food': 'before eating',
    'After Food': 'after eating',
    'With Food': 'with food',
    'Empty Stomach': 'on an empty stomach',
    'No Food Restriction': 'any time',
  };
  return `It is ${box.timeOfDay} time. Take ${med}, ${dosage}, from the ${box.colorLabel} ${box.timeOfDay} box, section ${box.code}, ${foodMap[schedule.foodInstruction]}. Never double a missed dose.`;
}

export function buildGuidanceVoiceScript(
  topic: 'home' | 'schedule' | 'box' | 'history' | 'taken' | 'later' | 'help',
  patientName: string,
  language: VoiceLanguage,
  extraText?: string
): string {
  const firstName = patientName.split(' ')[0] || 'Friend';

  if (language === 'Telugu') {
    const map = {
      home: `నమస్కారం ${firstName}. పెద్ద మందు ఫోటో నొక్కండి, లేదా ఉదయం, మధ్యాహ్నం, సాయంత్రం, రాత్రి చిత్రాలను నొక్కండి.`,
      schedule: `ఈ రోజు మీ మందుల జాబితా. ఫోటోపై నొక్కి మందు వివరాలు వినండి.`,
      box: `మీ నాలుగు రంగుల మందుల పెట్టె. పసుపు ఉదయం, గులాబీ మధ్యాహ్నం, నీలం సాయంత్రం, ఊదా రాత్రి.`,
      history: `మీరు తీసుకున్న మందుల వివరాలు ఇక్కడ ఉన్నాయి. మందు మర్చిపోతే రెండు మోతాదులు తీసుకోవద్దు.`,
      taken: `ధన్యవాదాలు. మీరు మందు తీసుకున్నట్లు నమోదు చేయబడింది.`,
      later: `సరే. కొద్దిసేపటి తర్వాత మళ్ళీ గుర్తు చేస్తాము.`,
      help: `మీ కుటుంబ సంరక్షకులకు సహాయం సందేశం పంపబడింది.`,
    };
    return map[topic];
  }

  if (language === 'Tamil') {
    const map = {
      home: `வணக்கம் ${firstName}. பெரிய மருந்து படத்தைத் தொடவும், அல்லது காலை, மதியம், மாலை, இரவு படங்களைத் தொடவும்.`,
      schedule: `இன்றைய மருந்துகள் இங்கே உள்ளன. மருந்து படத்தைத் தொட்டு கேட்கவும்.`,
      box: `நான்கு நிற மருந்துப் பெட்டி. மஞ்சள் காலை, இளஞ்சிவப்பு மதியம், நீலம் மாலை, ஊதா இரவு.`,
      history: `நீங்கள் எடுத்த மருந்துகளின் பதிவு இங்கே உள்ளது. தவறவிட்டால் இரண்டு முறை எடுக்க வேண்டாம்.`,
      taken: `நன்றி. மருந்து எடுத்ததாகப் பதிவு செய்யப்பட்டது.`,
      later: `சரி. சிறிது நேரத்தில் மீண்டும் நினைவூட்டுவோம்.`,
      help: `உங்கள் குடும்ப உதவியாளருக்கு தகவல் அனுப்பப்பட்டது.`,
    };
    return map[topic];
  }

  if (language === 'Kannada') {
    const map = {
      home: `ನಮಸ್ಕಾರ ${firstName}. ದೊಡ್ಡ ಔಷಧಿ ಚಿತ್ರವನ್ನು ಒತ್ತಿರಿ, ಅಥವಾ ಬೆಳಿಗ್ಗೆ, ಮಧ್ಯಾಹ್ನ, ಸಂಜೆ, ರಾತ್ರಿ ಚಿತ್ರಗಳನ್ನು ಒತ್ತಿರಿ.`,
      schedule: `ಇಂದಿನ ಔಷಧಿಗಳು ಇಲ್ಲಿವೆ. ಕೇಳಲು ಚಿತ್ರವನ್ನು ಒತ್ತಿರಿ.`,
      box: `ನಿಮ್ಮ ನಾಲ್ಕು ಬಣ್ಣದ ಔಷಧಿ ಬಾಕ್ಸ್. ಹಳದಿ ಬೆಳಿಗ್ಗೆ, ಗುಲಾಬಿ ಮಧ್ಯಾಹ್ನ, ನೀಲಿ ಸಂಜೆ, ನೇರಳೆ ರಾತ್ರಿ.`,
      history: `ನೀವು ತೆಗೆದುಕೊಂಡ ಔಷಧಿಗಳ ಪಟ್ಟಿ ಇಲ್ಲಿದೆ. ತಪ್ಪಿದರೆ ಎರಡು ಡೋಸ್ ತೆಗೆದುಕೊಳ್ಳಬೇಡಿ.`,
      taken: `ಧನ್ಯವಾದಗಳು. ಔಷಧಿ ತೆಗೆದುಕೊಂಡಿರುವುದು ದಾಖಲಾಗಿದೆ.`,
      later: `ಸರಿ. ಸ್ವಲ್ಪ ಸಮಯದ ನಂತರ ಮತ್ತೆ ನೆನಪಿಸುತ್ತೇವೆ.`,
      help: `ನಿಮ್ಮ ಕುಟುಂಬದವರಿಗೆ ಸಹಾಯ ಸಂದೇಶ ಕಳುಹಿಸಲಾಗಿದೆ.`,
    };
    return map[topic];
  }

  const map = {
    home: `Hello ${firstName}. ${extraText ? extraText + ' ' : ''}Tap the big medicine picture, or tap Sunrise Morning, Sun Afternoon, Sunset Evening, or Moon Night.`,
    schedule: `Here are today's medicines for ${firstName}. Tap any medicine photo to hear and confirm.`,
    box: `Your four colour medicine box. Yellow for Morning, Pink for Afternoon, Blue for Evening, and Purple for Night.`,
    history: `Your past medicines are shown here with green ticks. If you miss a dose, do not double it.`,
    taken: `Recorded that you took your medicine. Do not take an extra dose.`,
    later: `Okay. We will remind you again in 15 minutes.`,
    help: `Help alert sent to your family caregiver. Stay calm and wait for help.`,
  };
  return map[topic];
}

export const INITIAL_FAMILY_PATIENTS: FamilyPatient[] = [
  {
    id: 'pat-1',
    fullName: 'Ramesh Sharma',
    age: 72,
    gender: 'Male',
    relation: 'Father',
    bloodGroup: 'O+',
    phone: '+1 (555) 234-8910',
  },
  {
    id: 'pat-2',
    fullName: 'Kamala Sharma',
    age: 68,
    gender: 'Female',
    relation: 'Mother',
    bloodGroup: 'B+',
    phone: '+1 (555) 234-8911',
  },
];

export const INITIAL_SCHEDULES: MedicationSchedule[] = [
  {
    id: 'sched-1',
    patientId: 'pat-1',
    medicineName: 'Levothyroxine',
    dosage: '50 mcg · 1 Tablet',
    compartment: 'A',
    timeLabel: '07:00 AM',
    foodInstruction: 'Empty Stomach',
    prescriptionCode: 'RX-2026-8841',
    prescribingDoctor: 'Dr. Priya Nair, MD',
    remainingUnits: 18,
    status: 'Taken',
    lastConfirmedAt: '07:08 AM',
    visualStyle: 'white_strip',
  },
  {
    id: 'sched-2',
    patientId: 'pat-1',
    medicineName: 'Amlodipine',
    dosage: '5 mg · 1 Tablet',
    compartment: 'A',
    timeLabel: '08:30 AM',
    foodInstruction: 'After Food',
    prescriptionCode: 'RX-2026-8841',
    prescribingDoctor: 'Dr. Priya Nair, MD',
    remainingUnits: 14,
    status: 'Taken',
    lastConfirmedAt: '08:42 AM',
    visualStyle: 'peach_strip',
  },
  {
    id: 'sched-3',
    patientId: 'pat-1',
    medicineName: 'Metformin ER',
    dosage: '500 mg · 1 Tablet',
    compartment: 'B',
    timeLabel: '01:30 PM',
    foodInstruction: 'With Food',
    prescriptionCode: 'RX-2026-8904',
    prescribingDoctor: 'Dr. Marcus Vance, MD',
    remainingUnits: 6,
    status: 'Due Now',
    visualStyle: 'oval_strip',
  },
  {
    id: 'sched-4',
    patientId: 'pat-1',
    medicineName: 'Pantoprazole',
    dosage: '40 mg · 1 Tablet',
    compartment: 'C',
    timeLabel: '07:00 PM',
    foodInstruction: 'Before Food',
    prescriptionCode: 'RX-2026-8910',
    prescribingDoctor: 'Dr. Priya Nair, MD',
    remainingUnits: 16,
    status: 'Due Now',
    visualStyle: 'yellow_strip',
  },
  {
    id: 'sched-5',
    patientId: 'pat-1',
    medicineName: 'Calcium + D3',
    dosage: '500 mg · 1 Tablet',
    compartment: 'C',
    timeLabel: '08:15 PM',
    foodInstruction: 'After Food',
    prescriptionCode: 'RX-2026-8910',
    prescribingDoctor: 'Dr. Priya Nair, MD',
    remainingUnits: 22,
    status: 'Due Now',
    visualStyle: 'calcium_bottle',
  },
  {
    id: 'sched-6',
    patientId: 'pat-1',
    medicineName: 'Atorvastatin',
    dosage: '10 mg · 1 Tablet',
    compartment: 'D',
    timeLabel: '10:00 PM',
    foodInstruction: 'No Food Restriction',
    prescriptionCode: 'RX-2026-8915',
    prescribingDoctor: 'Dr. Marcus Vance, MD',
    remainingUnits: 12,
    status: 'Due Now',
    visualStyle: 'capsule_strip',
  },
  {
    id: 'sched-7',
    patientId: 'pat-2',
    medicineName: 'Losartan 50 mg',
    dosage: '1 Tablet',
    compartment: 'A',
    timeLabel: '08:00 AM',
    foodInstruction: 'After Food',
    prescriptionCode: 'RX-2026-9120',
    prescribingDoctor: 'Dr. Priya Nair, MD',
    remainingUnits: 20,
    status: 'Taken',
    lastConfirmedAt: '08:12 AM',
    visualStyle: 'pink_strip',
  },
  {
    id: 'sched-8',
    patientId: 'pat-2',
    medicineName: 'Folic Acid + Iron',
    dosage: '1 Capsule',
    compartment: 'B',
    timeLabel: '01:00 PM',
    foodInstruction: 'After Food',
    prescriptionCode: 'RX-2026-9120',
    prescribingDoctor: 'Dr. Priya Nair, MD',
    remainingUnits: 15,
    status: 'Due Now',
    visualStyle: 'peach_strip',
  },
  {
    id: 'sched-9',
    patientId: 'pat-2',
    medicineName: 'Vitamin B12',
    dosage: '500 mcg · 1 Tablet',
    compartment: 'D',
    timeLabel: '09:30 PM',
    foodInstruction: 'No Food Restriction',
    prescriptionCode: 'RX-2026-9120',
    prescribingDoctor: 'Dr. Priya Nair, MD',
    remainingUnits: 24,
    status: 'Due Now',
    visualStyle: 'capsule_strip',
  },
];

export const INITIAL_HISTORY: MedicineHistoryEntry[] = [
  {
    id: 'hist-1',
    patientId: 'pat-1',
    medicineName: 'Amlodipine 5 mg',
    dosage: '1 Tablet',
    compartment: 'A',
    foodInstruction: 'After Food',
    scheduledTime: 'Today, 08:30 AM',
    actionTime: 'Today, 08:42 AM',
    status: 'Taken',
    confirmedBy: 'Patient confirmation · Ramesh',
  },
  {
    id: 'hist-2',
    patientId: 'pat-1',
    medicineName: 'Levothyroxine 50 mcg',
    dosage: '1 Tablet',
    compartment: 'A',
    foodInstruction: 'Empty Stomach',
    scheduledTime: 'Today, 07:00 AM',
    actionTime: 'Today, 07:08 AM',
    status: 'Taken',
    confirmedBy: 'Patient confirmation · Ramesh',
  },
  {
    id: 'hist-3',
    patientId: 'pat-1',
    medicineName: 'Atorvastatin 10 mg',
    dosage: '1 Tablet',
    compartment: 'D',
    foodInstruction: 'No Food Restriction',
    scheduledTime: 'Yesterday, 10:00 PM',
    actionTime: 'Yesterday, 10:10 PM',
    status: 'Taken',
    confirmedBy: 'Patient confirmation · Ramesh',
  },
  {
    id: 'hist-4',
    patientId: 'pat-1',
    medicineName: 'Pantoprazole 40 mg',
    dosage: '1 Tablet',
    compartment: 'C',
    foodInstruction: 'Before Food',
    scheduledTime: 'Yesterday, 07:00 PM',
    actionTime: 'Yesterday, 07:45 PM',
    status: 'Missed',
    confirmedBy: 'Do not double missed dose · Caregiver alerted',
  },
  {
    id: 'hist-5',
    patientId: 'pat-2',
    medicineName: 'Losartan 50 mg',
    dosage: '1 Tablet',
    compartment: 'A',
    foodInstruction: 'After Food',
    scheduledTime: 'Today, 08:00 AM',
    actionTime: 'Today, 08:12 AM',
    status: 'Taken',
    confirmedBy: 'Patient confirmation · Kamala',
  },
];
