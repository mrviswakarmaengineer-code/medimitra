import {
  BoxCompartment,
  CurrentMedicineResolution,
  DailyDoseInstance,
  DoseConfirmationRecord,
  DoseStatus,
  FoodInstruction,
  MedicationSchedule,
  ScheduleType,
  WeekdayCode,
} from './medicarePreviewData';

export type ScheduleValidationErrorCode =
  | 'MISSING_NAME'
  | 'MISSING_STRENGTH'
  | 'MISSING_DOSAGE'
  | 'INVALID_START_DATE'
  | 'INVALID_END_DATE'
  | 'MISSING_WEEKDAYS'
  | 'INVALID_INTERVAL'
  | 'INVALID_TIMES'
  | 'DUPLICATE_TIME_IN_FORM'
  | 'MISSING_CUSTOM_FOOD_INSTRUCTION'
  | 'DUPLICATE_PATIENT_SCHEDULE';

export function getTodayDateKey(date: Date = new Date()): string {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

export function getCurrentTimeMinutes(date: Date = new Date()): number {
  return date.getHours() * 60 + date.getMinutes();
}

/**
 * Automatically calculates completed age in years from an ISO YYYY-MM-DD Date of Birth.
 * Returns 0 if DOB is missing, invalid, or in the future.
 */
export function calculateAgeFromDob(dobIso: string, referenceDate: Date = new Date()): number {
  const trimmed = dobIso.trim();
  const match = /^(\d{4})-(\d{2})-(\d{2})$/.exec(trimmed);
  if (!match) return 0;
  const year = Number(match[1]);
  const month = Number(match[2]);
  const day = Number(match[3]);
  if (month < 1 || month > 12 || day < 1 || day > 31) return 0;

  const dobDate = new Date(year, month - 1, day);
  if (
    dobDate.getFullYear() !== year ||
    dobDate.getMonth() !== month - 1 ||
    dobDate.getDate() !== day
  ) {
    return 0;
  }

  let age = referenceDate.getFullYear() - year;
  const monthDiff = referenceDate.getMonth() + 1 - month;
  if (monthDiff < 0 || (monthDiff === 0 && referenceDate.getDate() < day)) {
    age -= 1;
  }
  return age < 0 ? 0 : age;
}

export function isValidDob(dobIso: string, referenceDate: Date = new Date()): boolean {
  const trimmed = dobIso.trim();
  const match = /^(\d{4})-(\d{2})-(\d{2})$/.exec(trimmed);
  if (!match) return false;
  const year = Number(match[1]);
  const month = Number(match[2]);
  const day = Number(match[3]);
  if (year < 1900 || month < 1 || month > 12 || day < 1 || day > 31) return false;
  const parsed = new Date(year, month - 1, day);
  if (
    parsed.getFullYear() !== year ||
    parsed.getMonth() !== month - 1 ||
    parsed.getDate() !== day
  ) {
    return false;
  }
  const refDay = new Date(
    referenceDate.getFullYear(),
    referenceDate.getMonth(),
    referenceDate.getDate()
  );
  return parsed.getTime() <= refDay.getTime();
}

export function formatActionTime(date: Date = new Date()): string {
  const hours24 = date.getHours();
  const mins = String(date.getMinutes()).padStart(2, '0');
  const amPm = hours24 >= 12 ? 'PM' : 'AM';
  const h12 = hours24 % 12 === 0 ? 12 : hours24 % 12;
  return `Today, ${String(h12).padStart(2, '0')}:${mins} ${amPm}`;
}

export function parseTimeToMinutes(timeLabel: string): number {
  const trimmed = timeLabel.trim().toUpperCase();
  const amPmMatch = /^(\d{1,2}):(\d{2})\s*(AM|PM)$/.exec(trimmed);
  if (amPmMatch) {
    let hour = Number(amPmMatch[1]);
    const minute = Number(amPmMatch[2]);
    const meridiem = amPmMatch[3];
    if (hour < 1 || hour > 12 || minute < 0 || minute > 59) return -1;
    if (meridiem === 'AM' && hour === 12) hour = 0;
    if (meridiem === 'PM' && hour !== 12) hour += 12;
    return hour * 60 + minute;
  }
  const h24Match = /^(\d{1,2}):(\d{2})$/.exec(trimmed);
  if (h24Match) {
    const hour = Number(h24Match[1]);
    const minute = Number(h24Match[2]);
    if (hour < 0 || hour > 23 || minute < 0 || minute > 59) return -1;
    return hour * 60 + minute;
  }
  return -1;
}

export function normalizeTimeLabel(timeLabel: string): string {
  const mins = parseTimeToMinutes(timeLabel);
  if (mins < 0) return timeLabel.trim().toUpperCase();
  const hour24 = Math.floor(mins / 60) % 24;
  const min = mins % 60;
  const meridiem = hour24 >= 12 ? 'PM' : 'AM';
  const h12 = hour24 % 12 === 0 ? 12 : hour24 % 12;
  return `${String(h12).padStart(2, '0')}:${String(min).padStart(2, '0')} ${meridiem}`;
}

export function inferCompartmentFromTime(timeLabel: string): BoxCompartment {
  const mins = parseTimeToMinutes(timeLabel);
  if (mins < 0) return 'A';
  if (mins < 12 * 60) return 'A';
  if (mins < 17 * 60) return 'B';
  if (mins < 21 * 60) return 'C';
  return 'D';
}

export function buildDoseInstanceKey(scheduleId: string, dateKey: string, timeLabel: string): string {
  return `${scheduleId}_${dateKey}_${normalizeTimeLabel(timeLabel)}`;
}

const JS_DAY_TO_WEEKDAY: Record<number, WeekdayCode> = {
  0: 'SUN',
  1: 'MON',
  2: 'TUE',
  3: 'WED',
  4: 'THU',
  5: 'FRI',
  6: 'SAT',
};

export function isScheduleActiveOnDate(schedule: MedicationSchedule, dateKey: string): boolean {
  if (!schedule.isActive) return false;
  if (dateKey < schedule.startDate) return false;
  if (!schedule.isOngoing && schedule.endDate && dateKey > schedule.endDate) return false;

  const target = new Date(`${dateKey}T00:00:00`);
  const start = new Date(`${schedule.startDate}T00:00:00`);
  if (Number.isNaN(target.getTime()) || Number.isNaN(start.getTime())) return false;

  if (schedule.scheduleType === 'EVERY_DAY') return true;
  if (schedule.scheduleType === 'SELECTED_WEEKDAYS') {
    const code = JS_DAY_TO_WEEKDAY[target.getDay()];
    return schedule.weekdays.includes(code);
  }
  const diffDays = Math.round((target.getTime() - start.getTime()) / (24 * 60 * 60 * 1000));
  const step = Math.max(1, schedule.customIntervalDays || 1);
  return diffDays >= 0 && diffDays % step === 0;
}

export function computeDailyDoseInstances(
  schedules: MedicationSchedule[],
  doseLogs: Record<string, DoseConfirmationRecord>,
  patientId: string,
  dateKey: string = getTodayDateKey()
): DailyDoseInstance[] {
  const out: DailyDoseInstance[] = [];
  for (const sched of schedules) {
    if (sched.patientId !== patientId) continue;
    if (!isScheduleActiveOnDate(sched, dateKey)) continue;
    const rawTimes = sched.times.length > 0 ? sched.times : [sched.timeLabel];
    for (const rawTime of rawTimes) {
      const normalizedTime = normalizeTimeLabel(rawTime);
      const parsedMins = parseTimeToMinutes(normalizedTime);
      const timeMinutes = parsedMins >= 0 ? parsedMins : 0;
      const instanceKey = buildDoseInstanceKey(sched.id, dateKey, normalizedTime);
      const record = doseLogs[instanceKey];
      const resolvedStatus: DoseStatus = record?.status ?? 'Due Now';
      out.push({
        instanceKey,
        scheduleId: sched.id,
        patientId,
        dateKey,
        medicineName: sched.medicineName,
        strength: sched.strength,
        dosage: sched.dosage,
        form: sched.form,
        compartment: sched.compartment,
        timeLabel: normalizedTime,
        timeMinutes,
        foodInstruction: sched.foodInstruction,
        customFoodInstruction: sched.customFoodInstruction,
        additionalInstructions: sched.additionalInstructions,
        medicinePhotoUrl: sched.medicinePhotoUrl,
        visualStyle: sched.visualStyle,
        status: resolvedStatus,
        schedule: sched,
      });
    }
  }

  return out.sort((a, b) => {
    if (a.timeMinutes !== b.timeMinutes) return a.timeMinutes - b.timeMinutes;
    if (a.compartment !== b.compartment) return a.compartment.localeCompare(b.compartment);
    return a.medicineName.localeCompare(b.medicineName);
  });
}

/**
 * Dynamically resolves the patient's CURRENT MEDICINE card on the Home screen from
 * real local device time (`nowMinutes`) and today's confirmation records.
 */
export function resolveCurrentMedicines(
  instances: DailyDoseInstance[],
  nowMinutes: number = getCurrentTimeMinutes()
): CurrentMedicineResolution {
  if (instances.length === 0) {
    return {
      status: 'NO_SCHEDULE',
      activeDoses: [],
      scheduledTimeLabel: '',
      nextUpcomingTimeLabel: '',
    };
  }

  const pending = instances.filter((inst) => inst.status !== 'Taken');
  if (pending.length === 0) {
    return {
      status: 'ALL_COMPLETED',
      activeDoses: [],
      scheduledTimeLabel: '',
      nextUpcomingTimeLabel: '',
    };
  }

  const DUE_WINDOW = 30;

  // 1. Doses currently in their due window [scheduled - 30m, scheduled + 30m], or snoozed & ready
  const dueNowMatches = pending.filter((inst) => {
    const inWindow =
      nowMinutes >= inst.timeMinutes - DUE_WINDOW &&
      nowMinutes <= inst.timeMinutes + DUE_WINDOW;
    const snoozedReady =
      inst.status === 'Remind Later' && nowMinutes >= inst.timeMinutes - DUE_WINDOW;
    return inWindow || snoozedReady;
  });

  if (dueNowMatches.length > 0) {
    const targetMins = Math.min(...dueNowMatches.map((d) => d.timeMinutes));
    const slotDoses = dueNowMatches.filter((d) => d.timeMinutes === targetMins);
    return {
      status: 'DUE_NOW',
      activeDoses: slotDoses,
      scheduledTimeLabel: slotDoses[0].timeLabel,
      nextUpcomingTimeLabel: '',
    };
  }

  // 2. Any past-due unconfirmed dose (> 30m after scheduled time)
  const overdueMatches = pending.filter((inst) => nowMinutes > inst.timeMinutes + DUE_WINDOW);
  if (overdueMatches.length > 0) {
    const earliestOverdueMins = Math.min(...overdueMatches.map((d) => d.timeMinutes));
    const slotDoses = overdueMatches.filter((d) => d.timeMinutes === earliestOverdueMins);
    const laterDose = pending.find((d) => d.timeMinutes > nowMinutes);
    return {
      status: 'OVERDUE',
      activeDoses: slotDoses,
      scheduledTimeLabel: slotDoses[0].timeLabel,
      nextUpcomingTimeLabel: laterDose?.timeLabel ?? '',
    };
  }

  // 3. Before the next upcoming dose today
  const nextUpcomingMins = Math.min(...pending.map((d) => d.timeMinutes));
  const slotDoses = pending.filter((d) => d.timeMinutes === nextUpcomingMins);
  return {
    status: 'UPCOMING',
    activeDoses: slotDoses,
    scheduledTimeLabel: slotDoses[0].timeLabel,
    nextUpcomingTimeLabel: slotDoses[0].timeLabel,
  };
}

export function computePatientDailyProgress(
  instances: DailyDoseInstance[]
): {
  completed: number;
  total: number;
  boxCounts: Record<BoxCompartment, { completed: number; total: number }>;
} {
  const boxCounts: Record<BoxCompartment, { completed: number; total: number }> = {
    A: { completed: 0, total: 0 },
    B: { completed: 0, total: 0 },
    C: { completed: 0, total: 0 },
    D: { completed: 0, total: 0 },
  };
  let completed = 0;
  for (const inst of instances) {
    boxCounts[inst.compartment].total += 1;
    if (inst.status === 'Taken') {
      boxCounts[inst.compartment].completed += 1;
      completed += 1;
    }
  }
  return { completed, total: instances.length, boxCounts };
}

export function validateMedicineFormInput(params: {
  patientId: string;
  medicineName: string;
  strength: string;
  dosage: string;
  startDate: string;
  endDate: string | null;
  isOngoing: boolean;
  scheduleType: ScheduleType;
  weekdays: WeekdayCode[];
  customIntervalDays: number;
  compartment: BoxCompartment;
  times: string[];
  foodInstruction: FoodInstruction;
  customFoodInstruction: string;
  existingSchedules: MedicationSchedule[];
  editingScheduleId?: string | null;
}): ScheduleValidationErrorCode[] {
  const errors: ScheduleValidationErrorCode[] = [];
  const cleanName = params.medicineName.trim();
  if (!cleanName) errors.push('MISSING_NAME');
  if (!params.strength.trim()) errors.push('MISSING_STRENGTH');
  if (!params.dosage.trim()) errors.push('MISSING_DOSAGE');

  if (!/^\d{4}-\d{2}-\d{2}$/.test(params.startDate.trim())) {
    errors.push('INVALID_START_DATE');
  }

  if (!params.isOngoing) {
    const cleanEnd = params.endDate?.trim() ?? '';
    if (!/^\d{4}-\d{2}-\d{2}$/.test(cleanEnd) || cleanEnd < params.startDate.trim()) {
      errors.push('INVALID_END_DATE');
    }
  }

  if (params.scheduleType === 'SELECTED_WEEKDAYS' && params.weekdays.length === 0) {
    errors.push('MISSING_WEEKDAYS');
  }
  if (
    params.scheduleType === 'CUSTOM_INTERVAL' &&
    (!Number.isFinite(params.customIntervalDays) || params.customIntervalDays < 1)
  ) {
    errors.push('INVALID_INTERVAL');
  }

  const normalizedTimes = params.times
    .map((t) => normalizeTimeLabel(t))
    .filter((t) => parseTimeToMinutes(t) >= 0);
  if (normalizedTimes.length === 0 || normalizedTimes.length !== params.times.length) {
    errors.push('INVALID_TIMES');
  } else if (new Set(normalizedTimes).size !== normalizedTimes.length) {
    errors.push('DUPLICATE_TIME_IN_FORM');
  }

  if (params.foodInstruction === 'Custom Doctor Instructions') {
    if (!params.customFoodInstruction.trim()) {
      errors.push('MISSING_CUSTOM_FOOD_INSTRUCTION');
    }
  }

  const lowerName = cleanName.toLowerCase();
  const duplicateSchedule = params.existingSchedules.some(
    (s) =>
      s.isActive &&
      s.patientId === params.patientId &&
      s.id !== params.editingScheduleId &&
      s.compartment === params.compartment &&
      s.medicineName.trim().toLowerCase() === lowerName &&
      s.times.some((et) => normalizedTimes.includes(normalizeTimeLabel(et)))
  );
  if (duplicateSchedule) errors.push('DUPLICATE_PATIENT_SCHEDULE');

  return Array.from(new Set(errors));
}
