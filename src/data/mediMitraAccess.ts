import { FamilyPatient, MedicationSchedule } from './medicarePreviewData';

export type ScreenId =
  | 'onboarding'
  | 'patient_home'
  | 'patient_box'
  | 'patient_reminder'
  | 'patient_history'
  | 'patient_profile'
  | 'patient_language'
  | 'manage_patients'
  | 'manage_medicines'
  | 'add_medicine'
  | 'food_timing'
  | 'pin_settings';

export type ManagementAction =
  | 'ADD_PATIENT'
  | 'EDIT_PATIENT'
  | 'DELETE_PATIENT'
  | 'ADD_MEDICINE'
  | 'EDIT_MEDICINE'
  | 'DELETE_MEDICINE'
  | 'EDIT_SCHEDULE'
  | 'CHANGE_PIN';

const PIN_PROTECTED_SCREENS = new Set<ScreenId>([
  'manage_patients',
  'manage_medicines',
  'add_medicine',
  'food_timing',
  'pin_settings',
]);

export function requiresManagementPin(screen: ScreenId): boolean {
  return PIN_PROTECTED_SCREENS.has(screen);
}

export function canExecuteManagementAction(isPinUnlocked: boolean): boolean {
  return isPinUnlocked;
}

export function getPatientScopedSchedules(
  schedules: MedicationSchedule[],
  patient: FamilyPatient | null,
  includeInactive = false
): MedicationSchedule[] {
  if (!patient) return [];
  return schedules.filter(
    (s) => s.patientId === patient.id && (includeInactive || s.isActive)
  );
}
