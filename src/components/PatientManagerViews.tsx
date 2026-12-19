import React, { useRef, useState } from 'react';
import {
  Camera,
  CheckCircle2,
  ChevronRight,
  ImagePlus,
  KeyRound,
  Lock,
  LockOpen,
  Pencil,
  Plus,
  ShieldAlert,
  Trash2,
} from 'lucide-react';
import {
  calculateAgeFromDob,
  getTodayDateKey,
  isValidDob,
  normalizeTimeLabel,
} from '../data/doseProgress';
import {
  ALL_WEEKDAYS,
  BLOOD_GROUPS,
  BloodGroup,
  BoxCompartment,
  COMPARTMENTS,
  FamilyPatient,
  FoodInstruction,
  Gender,
  LANGUAGE_OPTIONS,
  MedicationSchedule,
  MedicineForm,
  MedicineVisualStyle,
  ScheduleType,
  VoiceLanguage,
  WeekdayCode,
} from '../data/medicarePreviewData';
import { AppStrings, formatBloodGroupDisplay } from '../data/translations';
import { DeleteMedicineModal } from './DeleteMedicineModal';
import { RecoveryCodeModal } from './PinGateModal';
import {
  FoodBadge,
  FoodTimingPicture,
  MedicinePhoto,
  PatientPhotoAvatar,
  resizeImageToDataUrl,
  TimeOfDayPicture,
  VISUAL_STYLE_OPTIONS,
} from './VisualPrimitives';

export interface PatientDraftInput {
  id?: string;
  fullName: string;
  dateOfBirth: string;
  gender: Gender;
  bloodGroup: BloodGroup;
  emergencyContactName: string;
  emergencyContactPhone: string;
  preferredLanguage: VoiceLanguage;
  photoDataUrl?: string;
}

export interface MedicineFormDraftInput {
  medicineName: string;
  strength: string;
  dosage: string;
  form: MedicineForm;
  compartment: BoxCompartment;
  startDate: string;
  endDate: string | null;
  isOngoing: boolean;
  scheduleType: ScheduleType;
  weekdays: WeekdayCode[];
  customIntervalDays: number;
  times: string[];
  foodInstruction: FoodInstruction;
  customFoodInstruction: string;
  reminderRepeatMinutes: 0 | 10 | 15;
  additionalInstructions: string;
  prescriptionCode: string;
  prescribingDoctor: string;
  medicinePhotoUrl?: string;
  visualStyle: MedicineVisualStyle;
}

export function PatientProfileFormModal({
  t,
  initialPatient,
  defaultLanguage,
  onSave,
  onCancel,
}: {
  t: AppStrings;
  initialPatient: FamilyPatient | null;
  defaultLanguage: VoiceLanguage;
  onSave: (draft: PatientDraftInput) => boolean;
  onCancel: () => void;
}) {
  const [fullName, setFullName] = useState(initialPatient?.fullName ?? '');
  const [dateOfBirth, setDateOfBirth] = useState(initialPatient?.dateOfBirth ?? '');
  const [gender, setGender] = useState<Gender>(initialPatient?.gender ?? 'Other');
  const [bloodGroup, setBloodGroup] = useState<BloodGroup>(initialPatient?.bloodGroup ?? '');
  const [emergencyContactName, setEmergencyContactName] = useState(
    initialPatient?.emergencyContactName ?? ''
  );
  const [emergencyContactPhone, setEmergencyContactPhone] = useState(
    initialPatient?.emergencyContactPhone ?? ''
  );
  const [preferredLanguage, setPreferredLanguage] = useState<VoiceLanguage>(
    initialPatient?.preferredLanguage ?? defaultLanguage
  );
  const [photoDataUrl, setPhotoDataUrl] = useState<string | undefined>(
    initialPatient?.photoDataUrl
  );
  const [error, setError] = useState<string | null>(null);

  const cameraRef = useRef<HTMLInputElement>(null);
  const galleryRef = useRef<HTMLInputElement>(null);

  const dobValid = isValidDob(dateOfBirth);
  const previewAge = dobValid ? calculateAgeFromDob(dateOfBirth) : 0;

  const handlePhoto = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const dataUrl = await resizeImageToDataUrl(file, 320);
    if (dataUrl) setPhotoDataUrl(dataUrl);
    e.target.value = '';
  };

  return (
    <div
      role="dialog"
      aria-modal="true"
      className="absolute inset-0 bg-slate-900/65 flex items-center justify-center p-3 z-40"
    >
      <div className="w-full max-h-[90%] overflow-y-auto bg-white rounded-2xl border border-slate-200 shadow-2xl p-4 space-y-3">
        <h3 className="text-lg font-bold text-slate-900">
          {initialPatient ? t.patientFormEditTitle : t.patientFormAddTitle}
        </h3>

        <div className="flex items-center gap-3">
          {photoDataUrl ? (
            <img
              src={photoDataUrl}
              alt={fullName || t.appName}
              className="w-14 h-14 rounded-full object-cover border-2 border-blue-300 shrink-0"
            />
          ) : (
            <div className="w-14 h-14 rounded-full bg-blue-100 border-2 border-blue-300 flex items-center justify-center text-blue-800 font-bold shrink-0">
              {fullName.trim() ? fullName.trim()[0].toUpperCase() : 'P'}
            </div>
          )}
          <div className="flex-1 space-y-1.5">
            <div className="grid grid-cols-2 gap-1.5">
              <button
                type="button"
                onClick={() => cameraRef.current?.click()}
                className="min-h-[36px] px-2 rounded-lg bg-blue-700 text-white text-[11px] font-bold flex items-center justify-center gap-1 cursor-pointer"
              >
                <Camera className="w-3.5 h-3.5" />
                <span className="truncate">{t.btnTakePhoto}</span>
              </button>
              <button
                type="button"
                onClick={() => galleryRef.current?.click()}
                className="min-h-[36px] px-2 rounded-lg border border-slate-300 text-slate-700 text-[11px] font-bold flex items-center justify-center gap-1 cursor-pointer"
              >
                <ImagePlus className="w-3.5 h-3.5" />
                <span className="truncate">{t.btnUploadPhoto}</span>
              </button>
            </div>
            {photoDataUrl && (
              <button
                type="button"
                onClick={() => setPhotoDataUrl(undefined)}
                className="text-[11px] font-bold text-rose-700 cursor-pointer"
              >
                {t.btnRemovePhoto}
              </button>
            )}
            <input
              ref={cameraRef}
              type="file"
              accept="image/*"
              capture="user"
              onChange={handlePhoto}
              className="hidden"
            />
            <input
              ref={galleryRef}
              type="file"
              accept="image/*"
              onChange={handlePhoto}
              className="hidden"
            />
          </div>
        </div>

        <div>
          <label className="block text-xs font-bold text-slate-700 mb-1">
            {t.patientFullNameLabel}
          </label>
          <input
            type="text"
            value={fullName}
            onChange={(e) => {
              setFullName(e.target.value);
              setError(null);
            }}
            className="w-full min-h-[40px] px-3 rounded-xl border border-slate-300 text-sm"
          />
        </div>

        <div>
          <label className="block text-xs font-bold text-slate-700 mb-1">{t.patientDobLabel}</label>
          <input
            type="date"
            value={dateOfBirth}
            max={new Date().toISOString().slice(0, 10)}
            onChange={(e) => {
              setDateOfBirth(e.target.value);
              setError(null);
            }}
            className="w-full min-h-[40px] px-3 rounded-xl border border-slate-300 text-sm"
          />
          {dobValid && (
            <span className="inline-block mt-1 px-2 py-0.5 rounded-lg bg-blue-50 text-blue-800 text-[11px] font-bold">
              {t.calculatedAgeLabel(previewAge)}
            </span>
          )}
        </div>

        <div>
          <label className="block text-xs font-bold text-slate-700 mb-1">{t.genderLabel}</label>
          <div className="grid grid-cols-3 gap-1.5">
            {(['Male', 'Female', 'Other'] as Gender[]).map((g) => (
              <button
                key={g}
                type="button"
                onClick={() => setGender(g)}
                className={`min-h-[36px] rounded-lg border text-xs font-bold cursor-pointer ${
                  gender === g
                    ? 'bg-blue-700 text-white border-blue-700'
                    : 'bg-slate-50 text-slate-700 border-slate-200'
                }`}
              >
                {t.genders[g]}
              </button>
            ))}
          </div>
        </div>

        <div>
          <label className="block text-xs font-bold text-slate-700 mb-1">
            {t.bloodGroupOptionalLabel}
          </label>
          <div className="flex flex-wrap gap-1">
            {(['', ...BLOOD_GROUPS] as BloodGroup[]).map((bg) => (
              <button
                key={bg || 'NONE'}
                type="button"
                onClick={() => setBloodGroup(bg)}
                className={`px-2 py-1 rounded-lg border text-[11px] font-bold cursor-pointer ${
                  bloodGroup === bg
                    ? 'bg-blue-700 text-white border-blue-700'
                    : 'bg-slate-50 text-slate-700 border-slate-200'
                }`}
              >
                {formatBloodGroupDisplay(bg, t)}
              </button>
            ))}
          </div>
        </div>

        <div className="grid grid-cols-1 gap-2">
          <input
            type="text"
            placeholder={t.emergencyContactNameLabel}
            value={emergencyContactName}
            onChange={(e) => setEmergencyContactName(e.target.value)}
            className="w-full min-h-[40px] px-3 rounded-xl border border-slate-300 text-sm"
          />
          <input
            type="tel"
            placeholder={t.emergencyContactPhoneLabel}
            value={emergencyContactPhone}
            onChange={(e) => setEmergencyContactPhone(e.target.value)}
            className="w-full min-h-[40px] px-3 rounded-xl border border-slate-300 text-sm"
          />
        </div>

        <div>
          <label className="block text-xs font-bold text-slate-700 mb-1">
            {t.preferredLanguageLabel}
          </label>
          <div className="grid grid-cols-2 gap-1.5">
            {LANGUAGE_OPTIONS.map((opt) => (
              <button
                key={opt.id}
                type="button"
                onClick={() => setPreferredLanguage(opt.id)}
                className={`min-h-[34px] rounded-lg border text-xs font-bold cursor-pointer ${
                  preferredLanguage === opt.id
                    ? 'bg-blue-700 text-white border-blue-700'
                    : 'bg-slate-50 text-slate-700 border-slate-200'
                }`}
              >
                {opt.nativeName}
              </button>
            ))}
          </div>
        </div>

        {error && (
          <div className="flex items-center gap-2 text-xs font-semibold text-rose-700 bg-rose-50 border border-rose-200 rounded-xl p-2">
            <ShieldAlert className="w-4 h-4 shrink-0" />
            <span>{error}</span>
          </div>
        )}

        <div className="grid grid-cols-2 gap-2 pt-1">
          <button
            type="button"
            onClick={onCancel}
            className="min-h-[44px] rounded-xl border border-slate-300 text-slate-700 text-xs font-bold cursor-pointer"
          >
            {t.btnCancel}
          </button>
          <button
            type="button"
            onClick={() => {
              if (!fullName.trim()) {
                setError(t.toastEnterPatientName);
                return;
              }
              if (!isValidDob(dateOfBirth)) {
                setError(t.toastInvalidDob);
                return;
              }
              const ok = onSave({
                id: initialPatient?.id,
                fullName: fullName.trim(),
                dateOfBirth: dateOfBirth.trim(),
                gender,
                bloodGroup,
                emergencyContactName: emergencyContactName.trim(),
                emergencyContactPhone: emergencyContactPhone.trim(),
                preferredLanguage,
                photoDataUrl,
              });
              if (ok) onCancel();
            }}
            className="min-h-[44px] rounded-xl bg-blue-700 hover:bg-blue-800 text-white text-xs font-bold cursor-pointer"
          >
            {t.btnSavePatient}
          </button>
        </div>
      </div>
    </div>
  );
}

export function ManagePatientsView({
  t,
  language,
  patients,
  activePatientId,
  progressByPatientId,
  onSelectPatient,
  onSavePatient,
  onDeletePatient,
  onRequirePinUnlock,
  onDone,
}: {
  t: AppStrings;
  language: VoiceLanguage;
  patients: FamilyPatient[];
  activePatientId: string | null;
  progressByPatientId: Record<string, { completed: number; total: number }>;
  onSelectPatient: (id: string) => void;
  onSavePatient: (draft: PatientDraftInput) => boolean;
  onDeletePatient: (id: string) => void;
  onRequirePinUnlock: (action: () => void) => void;
  onDone: () => void;
}) {
  const [editing, setEditing] = useState<FamilyPatient | null>(null);
  const [showForm, setShowForm] = useState(false);
  const [pendingDelete, setPendingDelete] = useState<FamilyPatient | null>(null);

  return (
    <div className="space-y-3 pb-4">
      <button
        type="button"
        onClick={() =>
          onRequirePinUnlock(() => {
            setEditing(null);
            setShowForm(true);
          })
        }
        className="w-full min-h-[48px] bg-blue-700 hover:bg-blue-800 text-white rounded-xl text-sm font-bold flex items-center justify-center gap-2 cursor-pointer"
      >
        <Plus className="w-4 h-4" />
        <span>{t.addPatientBtn}</span>
      </button>

      {patients.length === 0 ? (
        <div className="bg-white border border-slate-200 rounded-2xl p-5 text-center space-y-1">
          <p className="text-sm font-bold text-slate-900">{t.noPatientsYetTitle}</p>
          <p className="text-xs text-slate-600">{t.noPatientsYetSubtitle}</p>
        </div>
      ) : (
        <div className="space-y-2.5">
          {patients.map((pat) => {
            const isSelected = pat.id === activePatientId;
            const prog = progressByPatientId[pat.id] ?? { completed: 0, total: 0 };
            const age = pat.dateOfBirth ? calculateAgeFromDob(pat.dateOfBirth) : pat.age;
            return (
              <div
                key={pat.id}
                onClick={() => {
                  onSelectPatient(pat.id);
                  onDone();
                }}
                className={`rounded-2xl border-2 p-3.5 space-y-2.5 cursor-pointer transition-colors ${
                  isSelected
                    ? 'bg-blue-50 border-blue-600'
                    : 'bg-white border-slate-200 hover:border-blue-300'
                }`}
              >
                <div className="flex items-center gap-3">
                  <PatientPhotoAvatar patient={pat} sizeClass="w-12 h-12 shrink-0" />
                  <div className="flex-1 min-w-0">
                    <div className="flex items-center gap-1.5">
                      <span className="text-base font-bold text-slate-900 truncate">
                        {pat.fullName}
                      </span>
                      {isSelected && <CheckCircle2 className="w-4 h-4 text-blue-700 shrink-0" />}
                    </div>
                    <p className="text-xs text-slate-600">
                      {t.calculatedAgeLabel(age)} · {t.genders[pat.gender]} ·{' '}
                      {formatBloodGroupDisplay(pat.bloodGroup, t)}
                    </p>
                  </div>
                  <span
                    className={`px-2 py-1 rounded-lg text-[11px] font-bold shrink-0 ${
                      prog.total > 0 && prog.completed === prog.total
                        ? 'bg-emerald-100 text-emerald-800'
                        : 'bg-white border border-blue-200 text-blue-800'
                    }`}
                  >
                    {t.todayProgressLabel(prog.completed, prog.total)}
                  </span>
                </div>
                <div className="grid grid-cols-2 gap-2" onClick={(e) => e.stopPropagation()}>
                  <button
                    type="button"
                    onClick={() =>
                      onRequirePinUnlock(() => {
                        setEditing(pat);
                        setShowForm(true);
                      })
                    }
                    className="min-h-[38px] rounded-xl border border-slate-300 bg-white text-slate-800 text-xs font-bold flex items-center justify-center gap-1.5 cursor-pointer"
                  >
                    <Pencil className="w-3.5 h-3.5" />
                    <span>{t.btnEditMedicine}</span>
                  </button>
                  <button
                    type="button"
                    onClick={() => onRequirePinUnlock(() => setPendingDelete(pat))}
                    className="min-h-[38px] rounded-xl border border-rose-300 bg-white text-rose-700 text-xs font-bold flex items-center justify-center gap-1.5 cursor-pointer"
                  >
                    <Trash2 className="w-3.5 h-3.5" />
                    <span>{t.deletePatientBtn}</span>
                  </button>
                </div>
              </div>
            );
          })}
        </div>
      )}

      {showForm && (
        <PatientProfileFormModal
          t={t}
          initialPatient={editing}
          defaultLanguage={language}
          onSave={onSavePatient}
          onCancel={() => setShowForm(false)}
        />
      )}

      {pendingDelete && (
        <div
          role="dialog"
          aria-modal="true"
          className="absolute inset-0 bg-slate-900/65 flex items-center justify-center p-4 z-40"
        >
          <div className="w-full bg-white rounded-2xl border-2 border-rose-200 p-5 space-y-3 shadow-2xl">
            <h3 className="text-base font-bold text-slate-900">{t.deletePatientDialogTitle}</h3>
            <p className="text-sm font-semibold text-slate-800">{t.deletePatientQuestion}</p>
            <p className="text-base font-bold text-slate-900">{pendingDelete.fullName}</p>
            <p className="text-xs font-semibold text-rose-700 bg-rose-50 border border-rose-200 rounded-xl p-2.5">
              {t.deletePatientWarning}
            </p>
            <div className="grid grid-cols-2 gap-2 pt-1">
              <button
                type="button"
                onClick={() => setPendingDelete(null)}
                className="min-h-[44px] rounded-xl border border-slate-300 text-slate-800 text-xs font-bold cursor-pointer"
              >
                {t.btnCancelUpper}
              </button>
              <button
                type="button"
                onClick={() => {
                  onDeletePatient(pendingDelete.id);
                  setPendingDelete(null);
                }}
                className="min-h-[44px] rounded-xl bg-rose-700 text-white text-xs font-bold cursor-pointer"
              >
                {t.btnConfirmDelete}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export function ManageMedicinesView({
  t,
  activePatient,
  schedules,
  onAddMedicine,
  onEditMedicine,
  onDeleteMedicine,
}: {
  t: AppStrings;
  activePatient: FamilyPatient | null;
  schedules: MedicationSchedule[];
  onAddMedicine: () => void;
  onEditMedicine: (scheduleId: string) => void;
  onDeleteMedicine: (scheduleId: string) => void;
}) {
  const [deleteTarget, setDeleteTarget] = useState<MedicationSchedule | null>(null);

  return (
    <div className="space-y-3 pb-4">
      <button
        type="button"
        disabled={!activePatient}
        onClick={onAddMedicine}
        className="w-full min-h-[48px] bg-blue-700 hover:bg-blue-800 disabled:opacity-50 text-white rounded-xl text-sm font-bold flex items-center justify-center gap-2 cursor-pointer"
      >
        <Plus className="w-4 h-4" />
        <span>{t.addMedicineBtn}</span>
      </button>

      {schedules.length === 0 ? (
        <div className="bg-white border border-slate-200 rounded-2xl p-5 text-center space-y-1">
          <p className="text-sm font-bold text-slate-900">{t.noScheduleTodayTitle}</p>
          <p className="text-xs text-slate-600">{t.noScheduleTodaySubtitle}</p>
        </div>
      ) : (
        <div className="space-y-2.5">
          {schedules.map((sched) => (
            <div
              key={sched.id}
              className="bg-white border border-slate-200 rounded-2xl p-3.5 space-y-2.5"
            >
              <div className="flex items-start gap-3">
                <MedicinePhoto
                  schedule={sched}
                  boxWord={t.boxWord}
                  className="w-20 h-20 shrink-0"
                />
                <div className="flex-1 min-w-0 space-y-1">
                  <div className="text-base font-bold text-slate-900 truncate">
                    {[sched.medicineName, sched.strength].filter(Boolean).join(' ')}
                  </div>
                  <div className="text-xs text-slate-600">
                    {sched.dosage} · {t.medicineForms[sched.form]}
                  </div>
                  <div className="text-xs font-semibold text-blue-800">
                    {sched.times.join(', ')} · {t.colorNames[sched.compartment]} {t.boxWord}{' '}
                    {sched.compartment}
                  </div>
                  <FoodBadge
                    instruction={sched.foodInstruction}
                    label={
                      sched.foodInstruction === 'Custom Doctor Instructions' &&
                      sched.customFoodInstruction
                        ? sched.customFoodInstruction
                        : t.foodLabels[sched.foodInstruction]
                    }
                  />
                </div>
              </div>
              <div className="grid grid-cols-2 gap-2">
                <button
                  type="button"
                  onClick={() => onEditMedicine(sched.id)}
                  className="min-h-[38px] rounded-xl border border-slate-300 text-slate-800 text-xs font-bold flex items-center justify-center gap-1.5 cursor-pointer"
                >
                  <Pencil className="w-3.5 h-3.5" />
                  <span>{t.btnEditMedicine}</span>
                </button>
                <button
                  type="button"
                  onClick={() => setDeleteTarget(sched)}
                  className="min-h-[38px] rounded-xl border border-rose-300 text-rose-700 text-xs font-bold flex items-center justify-center gap-1.5 cursor-pointer"
                >
                  <Trash2 className="w-3.5 h-3.5" />
                  <span>{t.btnDeleteMedicine}</span>
                </button>
              </div>
            </div>
          ))}
        </div>
      )}

      {deleteTarget && activePatient && (
        <DeleteMedicineModal
          t={t}
          schedule={deleteTarget}
          patient={activePatient}
          onCancel={() => setDeleteTarget(null)}
          onConfirmDelete={() => {
            onDeleteMedicine(deleteTarget.id);
            setDeleteTarget(null);
          }}
        />
      )}
    </div>
  );
}

export function AddEditMedicineView({
  t,
  editingSchedule,
  defaultCompartment,
  foodInstructionDraft,
  customFoodDraft,
  onCustomFoodDraftChange,
  validationError,
  onClearError,
  onOpenFoodTimingPicker,
  onSave,
}: {
  t: AppStrings;
  editingSchedule: MedicationSchedule | null;
  defaultCompartment: BoxCompartment;
  foodInstructionDraft: FoodInstruction;
  customFoodDraft: string;
  onCustomFoodDraftChange: (text: string) => void;
  validationError: string | null;
  onClearError: () => void;
  onOpenFoodTimingPicker: () => void;
  onSave: (draft: MedicineFormDraftInput) => void;
}) {
  const todayKey = getTodayDateKey();
  const [medicineName, setMedicineName] = useState(editingSchedule?.medicineName ?? '');
  const [strength, setStrength] = useState(editingSchedule?.strength ?? '');
  const [dosage, setDosage] = useState(editingSchedule?.dosage ?? '1 Tablet');
  const [form, setForm] = useState<MedicineForm>(editingSchedule?.form ?? 'Tablet');
  const [compartment, setCompartment] = useState<BoxCompartment>(
    editingSchedule?.compartment ?? defaultCompartment
  );
  const [startDate, setStartDate] = useState(editingSchedule?.startDate ?? todayKey);
  const [isOngoing, setIsOngoing] = useState(editingSchedule?.isOngoing ?? true);
  const [endDate, setEndDate] = useState(editingSchedule?.endDate ?? '');
  const [scheduleType, setScheduleType] = useState<ScheduleType>(
    editingSchedule?.scheduleType ?? 'EVERY_DAY'
  );
  const [weekdays, setWeekdays] = useState<WeekdayCode[]>(
    editingSchedule?.weekdays ?? [...ALL_WEEKDAYS]
  );
  const [customIntervalDays, setCustomIntervalDays] = useState(
    String(editingSchedule?.customIntervalDays ?? 2)
  );
  const [times, setTimes] = useState<string[]>(
    editingSchedule && editingSchedule.times.length > 0 ? editingSchedule.times : ['08:00 AM']
  );
  const [newTimeInput, setNewTimeInput] = useState('');
  const [reminderRepeatMinutes, setReminderRepeatMinutes] = useState<0 | 10 | 15>(
    editingSchedule?.reminderRepeatMinutes ?? 15
  );
  const [additionalInstructions, setAdditionalInstructions] = useState(
    editingSchedule?.additionalInstructions ?? ''
  );
  const [prescriptionCode, setPrescriptionCode] = useState(
    editingSchedule?.prescriptionCode ?? ''
  );
  const [prescribingDoctor, setPrescribingDoctor] = useState(
    editingSchedule?.prescribingDoctor ?? ''
  );
  const [medicinePhotoUrl, setMedicinePhotoUrl] = useState<string | undefined>(
    editingSchedule?.medicinePhotoUrl
  );
  const [visualStyle, setVisualStyle] = useState<MedicineVisualStyle>(
    editingSchedule?.visualStyle ?? 'white_strip'
  );

  const cameraRef = useRef<HTMLInputElement>(null);
  const galleryRef = useRef<HTMLInputElement>(null);

  const handlePhoto = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const dataUrl = await resizeImageToDataUrl(file, 480);
    if (dataUrl) setMedicinePhotoUrl(dataUrl);
    e.target.value = '';
  };

  const previewSchedule: MedicationSchedule = {
    id: 'preview',
    patientId: 'preview',
    medicineName: medicineName || t.medicinePreviewFallback,
    strength,
    dosage,
    form,
    compartment,
    timeLabel: times[0] ?? '08:00 AM',
    times,
    startDate,
    endDate: isOngoing ? null : endDate,
    isOngoing,
    scheduleType,
    weekdays,
    customIntervalDays: Number(customIntervalDays) || 1,
    foodInstruction: foodInstructionDraft,
    customFoodInstruction: customFoodDraft,
    reminderRepeatMinutes,
    additionalInstructions,
    prescriptionCode,
    prescribingDoctor,
    medicinePhotoUrl,
    visualStyle,
    status: 'Due Now',
    isActive: true,
  };

  return (
    <div className="space-y-3 pb-4">
      {validationError && (
        <div className="flex items-center gap-2 text-xs font-semibold text-rose-700 bg-rose-50 border border-rose-200 rounded-xl p-2.5">
          <ShieldAlert className="w-4 h-4 shrink-0" />
          <span>{validationError}</span>
        </div>
      )}

      {/* Photo */}
      <div className="space-y-2">
        <div className="text-xs font-bold text-slate-800">{t.medicinePhotoLabel}</div>
        <MedicinePhoto schedule={previewSchedule} boxWord={t.boxWord} className="w-full h-36" />
        <div className="grid grid-cols-2 gap-2">
          <button
            type="button"
            onClick={() => cameraRef.current?.click()}
            className="min-h-[40px] rounded-xl bg-blue-700 text-white text-xs font-bold flex items-center justify-center gap-1.5 cursor-pointer"
          >
            <Camera className="w-4 h-4" />
            <span>{t.btnTakePhoto}</span>
          </button>
          <button
            type="button"
            onClick={() => galleryRef.current?.click()}
            className="min-h-[40px] rounded-xl border border-slate-300 bg-white text-slate-700 text-xs font-bold flex items-center justify-center gap-1.5 cursor-pointer"
          >
            <ImagePlus className="w-4 h-4" />
            <span>{t.btnUploadPhoto}</span>
          </button>
        </div>
        <input
          ref={cameraRef}
          type="file"
          accept="image/*"
          capture="environment"
          onChange={handlePhoto}
          className="hidden"
        />
        <input
          ref={galleryRef}
          type="file"
          accept="image/*"
          onChange={handlePhoto}
          className="hidden"
        />
        <div className="flex gap-1.5 overflow-x-auto pb-1">
          {VISUAL_STYLE_OPTIONS.map((style) => (
            <button
              key={style}
              type="button"
              onClick={() => {
                setMedicinePhotoUrl(undefined);
                setVisualStyle(style);
              }}
              className={`px-2.5 py-1 rounded-lg border text-[11px] font-bold shrink-0 cursor-pointer ${
                !medicinePhotoUrl && visualStyle === style
                  ? 'bg-blue-700 text-white border-blue-700'
                  : 'bg-white text-slate-700 border-slate-200'
              }`}
            >
              {t.styleLabels[style]}
            </button>
          ))}
        </div>
      </div>

      {/* Name, Strength, Dosage */}
      <div className="bg-white border border-slate-200 rounded-2xl p-3.5 space-y-2.5">
        <div>
          <label className="block text-xs font-bold text-slate-700 mb-1">
            {t.medicineNameLabel}
          </label>
          <input
            type="text"
            value={medicineName}
            placeholder={t.medicineNamePlaceholder}
            onChange={(e) => {
              setMedicineName(e.target.value);
              onClearError();
            }}
            className="w-full min-h-[40px] px-3 rounded-xl border border-slate-300 text-sm"
          />
        </div>
        <div className="grid grid-cols-2 gap-2">
          <div>
            <label className="block text-xs font-bold text-slate-700 mb-1">{t.strengthLabel}</label>
            <input
              type="text"
              value={strength}
              placeholder={t.strengthPlaceholder}
              onChange={(e) => {
                setStrength(e.target.value);
                onClearError();
              }}
              className="w-full min-h-[40px] px-3 rounded-xl border border-slate-300 text-sm"
            />
          </div>
          <div>
            <label className="block text-xs font-bold text-slate-700 mb-1">{t.dosageLabel}</label>
            <input
              type="text"
              value={dosage}
              placeholder={t.dosagePlaceholder}
              onChange={(e) => {
                setDosage(e.target.value);
                onClearError();
              }}
              className="w-full min-h-[40px] px-3 rounded-xl border border-slate-300 text-sm"
            />
          </div>
        </div>
        <div>
          <label className="block text-xs font-bold text-slate-700 mb-1">
            {t.medicineFormLabel}
          </label>
          <div className="flex flex-wrap gap-1.5">
            {(['Tablet', 'Capsule', 'Syrup', 'Injection', 'Drops', 'Inhaler', 'Other'] as MedicineForm[]).map(
              (mf) => (
                <button
                  key={mf}
                  type="button"
                  onClick={() => setForm(mf)}
                  className={`px-2.5 py-1 rounded-lg border text-[11px] font-bold cursor-pointer ${
                    form === mf
                      ? 'bg-blue-700 text-white border-blue-700'
                      : 'bg-slate-50 text-slate-700 border-slate-200'
                  }`}
                >
                  {t.medicineForms[mf]}
                </button>
              )
            )}
          </div>
        </div>
      </div>

      {/* Box Selector */}
      <div className="space-y-1.5">
        <div className="text-xs font-bold text-slate-800">{t.timeAndBoxSectionLabel}</div>
        <div className="grid grid-cols-2 gap-2">
          {COMPARTMENTS.map((box) => {
            const selected = compartment === box.code;
            return (
              <button
                key={box.code}
                type="button"
                onClick={() => setCompartment(box.code)}
                className={`p-2 rounded-xl border-2 flex items-center gap-2 text-left cursor-pointer ${box.cardClass} ${
                  selected ? 'ring-2 ring-blue-700 ring-offset-1' : 'opacity-80'
                }`}
              >
                <TimeOfDayPicture code={box.code} className="w-11 h-8 rounded-lg shrink-0" />
                <div className="min-w-0">
                  <div className="text-xs font-bold truncate">{t.timeNames[box.code]}</div>
                  <div className="text-[10px] font-semibold truncate">
                    {t.colorNames[box.code]} · {t.boxWord} {box.code}
                  </div>
                </div>
              </button>
            );
          })}
        </div>
      </div>

      {/* Dates & Recurrence */}
      <div className="bg-white border border-slate-200 rounded-2xl p-3.5 space-y-2.5">
        <div>
          <label className="block text-xs font-bold text-slate-700 mb-1">{t.startDateLabel}</label>
          <input
            type="date"
            value={startDate}
            onChange={(e) => {
              setStartDate(e.target.value);
              onClearError();
            }}
            className="w-full min-h-[40px] px-3 rounded-xl border border-slate-300 text-sm"
          />
        </div>
        <div className="flex items-center justify-between">
          <span className="text-xs font-bold text-slate-800">{t.ongoingTreatmentLabel}</span>
          <button
            type="button"
            onClick={() => setIsOngoing((v) => !v)}
            className={`px-3 py-1.5 rounded-lg text-xs font-bold cursor-pointer ${
              isOngoing ? 'bg-blue-700 text-white' : 'bg-slate-200 text-slate-700'
            }`}
          >
            {isOngoing ? t.toggleOn : t.toggleOff}
          </button>
        </div>
        {!isOngoing && (
          <div>
            <label className="block text-xs font-bold text-slate-700 mb-1">{t.endDateLabel}</label>
            <input
              type="date"
              value={endDate}
              onChange={(e) => {
                setEndDate(e.target.value);
                onClearError();
              }}
              className="w-full min-h-[40px] px-3 rounded-xl border border-slate-300 text-sm"
            />
          </div>
        )}
        <div>
          <label className="block text-xs font-bold text-slate-700 mb-1">
            {t.scheduleTypeLabel}
          </label>
          <div className="grid grid-cols-3 gap-1.5">
            {(
              [
                ['EVERY_DAY', t.scheduleTypeEveryDay],
                ['SELECTED_WEEKDAYS', t.scheduleTypeWeekdays],
                ['CUSTOM_INTERVAL', t.scheduleTypeCustom],
              ] as [ScheduleType, string][]
            ).map(([st, label]) => (
              <button
                key={st}
                type="button"
                onClick={() => setScheduleType(st)}
                className={`min-h-[34px] px-1 rounded-lg border text-[11px] font-bold cursor-pointer ${
                  scheduleType === st
                    ? 'bg-blue-700 text-white border-blue-700'
                    : 'bg-slate-50 text-slate-700 border-slate-200'
                }`}
              >
                {label}
              </button>
            ))}
          </div>
        </div>
        {scheduleType === 'SELECTED_WEEKDAYS' && (
          <div className="flex flex-wrap gap-1">
            {ALL_WEEKDAYS.map((day) => {
              const active = weekdays.includes(day);
              return (
                <button
                  key={day}
                  type="button"
                  onClick={() => {
                    setWeekdays((prev) =>
                      active ? prev.filter((d) => d !== day) : [...prev, day]
                    );
                    onClearError();
                  }}
                  className={`px-2 py-1 rounded-lg border text-[11px] font-bold cursor-pointer ${
                    active
                      ? 'bg-blue-700 text-white border-blue-700'
                      : 'bg-slate-50 text-slate-700 border-slate-200'
                  }`}
                >
                  {t.weekdayShortNames[day]}
                </button>
              );
            })}
          </div>
        )}
        {scheduleType === 'CUSTOM_INTERVAL' && (
          <div>
            <label className="block text-xs font-bold text-slate-700 mb-1">
              {t.customIntervalDaysLabel}
            </label>
            <input
              type="number"
              min={1}
              value={customIntervalDays}
              onChange={(e) => setCustomIntervalDays(e.target.value)}
              className="w-full min-h-[40px] px-3 rounded-xl border border-slate-300 text-sm"
            />
          </div>
        )}
      </div>

      {/* Scheduled Times & Repeat */}
      <div className="bg-white border border-slate-200 rounded-2xl p-3.5 space-y-2.5">
        <div className="text-xs font-bold text-slate-800">{t.scheduledTimesLabel}</div>
        <div className="space-y-1.5">
          {times.map((slot, idx) => (
            <div
              key={`${slot}-${idx}`}
              className="flex items-center justify-between px-3 py-2 rounded-xl bg-slate-50 border border-slate-200"
            >
              <span className="text-sm font-bold text-slate-900">{slot}</span>
              {times.length > 1 && (
                <button
                  type="button"
                  aria-label={t.removeTimeSlotBtn}
                  onClick={() => setTimes((prev) => prev.filter((_, i) => i !== idx))}
                  className="text-rose-700 cursor-pointer"
                >
                  <Trash2 className="w-4 h-4" />
                </button>
              )}
            </div>
          ))}
        </div>
        <div className="flex gap-2">
          <input
            type="text"
            value={newTimeInput}
            placeholder="09:00 PM"
            onChange={(e) => setNewTimeInput(e.target.value)}
            className="flex-1 min-h-[40px] px-3 rounded-xl border border-slate-300 text-sm"
          />
          <button
            type="button"
            onClick={() => {
              if (!newTimeInput.trim()) return;
              const norm = normalizeTimeLabel(newTimeInput);
              setTimes((prev) => (prev.includes(norm) ? prev : [...prev, norm]));
              setNewTimeInput('');
              onClearError();
            }}
            className="min-h-[40px] px-3 rounded-xl bg-blue-700 text-white text-xs font-bold cursor-pointer whitespace-nowrap"
          >
            + {t.addTimeSlotBtn}
          </button>
        </div>
        <div className="flex flex-wrap gap-1.5">
          {(
            [
              [0, t.repeatNoneLabel],
              [10, t.repeatEvery10Label],
              [15, t.repeatEvery15Label],
            ] as [0 | 10 | 15, string][]
          ).map(([mins, label]) => (
            <button
              key={mins}
              type="button"
              onClick={() => setReminderRepeatMinutes(mins)}
              className={`px-2.5 py-1 rounded-lg border text-[11px] font-bold cursor-pointer ${
                reminderRepeatMinutes === mins
                  ? 'bg-blue-700 text-white border-blue-700'
                  : 'bg-slate-50 text-slate-700 border-slate-200'
              }`}
            >
              {label}
            </button>
          ))}
        </div>
      </div>

      {/* Food Timing */}
      <button
        type="button"
        onClick={onOpenFoodTimingPicker}
        className="w-full p-3.5 rounded-2xl bg-white border-2 border-blue-600 flex items-center justify-between text-left cursor-pointer"
      >
        <div>
          <div className="text-sm font-bold text-blue-800">
            {t.foodLabels[foodInstructionDraft]}
          </div>
          <div className="text-xs text-slate-600">
            {foodInstructionDraft === 'Custom Doctor Instructions' && customFoodDraft
              ? customFoodDraft
              : t.foodNotes[foodInstructionDraft]}
          </div>
        </div>
        <ChevronRight className="w-5 h-5 text-blue-700 shrink-0" />
      </button>

      {foodInstructionDraft === 'Custom Doctor Instructions' && (
        <input
          type="text"
          value={customFoodDraft}
          placeholder={t.customFoodInstructionPlaceholder}
          onChange={(e) => {
            onCustomFoodDraftChange(e.target.value);
            onClearError();
          }}
          className="w-full min-h-[40px] px-3 rounded-xl border border-slate-300 bg-white text-sm"
        />
      )}

      <input
        type="text"
        value={additionalInstructions}
        placeholder={t.additionalInstructionsLabel}
        onChange={(e) => setAdditionalInstructions(e.target.value)}
        className="w-full min-h-[40px] px-3 rounded-xl border border-slate-300 bg-white text-sm"
      />

      <div className="grid grid-cols-2 gap-2">
        <input
          type="text"
          value={prescriptionCode}
          placeholder={t.prescriptionRefLabel}
          onChange={(e) => setPrescriptionCode(e.target.value)}
          className="w-full min-h-[40px] px-3 rounded-xl border border-slate-300 bg-white text-sm"
        />
        <input
          type="text"
          value={prescribingDoctor}
          placeholder={t.doctorNameLabel}
          onChange={(e) => setPrescribingDoctor(e.target.value)}
          className="w-full min-h-[40px] px-3 rounded-xl border border-slate-300 bg-white text-sm"
        />
      </div>

      <button
        type="button"
        onClick={() =>
          onSave({
            medicineName,
            strength,
            dosage,
            form,
            compartment,
            startDate,
            endDate: isOngoing ? null : endDate || null,
            isOngoing,
            scheduleType,
            weekdays,
            customIntervalDays: Number(customIntervalDays) || 1,
            times,
            foodInstruction: foodInstructionDraft,
            customFoodInstruction: customFoodDraft,
            reminderRepeatMinutes,
            additionalInstructions,
            prescriptionCode,
            prescribingDoctor,
            medicinePhotoUrl,
            visualStyle,
          })
        }
        className="w-full min-h-[50px] bg-blue-700 hover:bg-blue-800 text-white rounded-2xl text-sm font-bold cursor-pointer"
      >
        {editingSchedule
          ? t.btnUpdateMedicine
          : t.saveToBoxBtn(t.colorNames[compartment], t.boxWord, compartment)}
      </button>
    </div>
  );
}

export function FoodTimingPickerView({
  t,
  selected,
  customText,
  onSelect,
  onConfirm,
}: {
  t: AppStrings;
  selected: FoodInstruction;
  customText: string;
  onSelect: (inst: FoodInstruction, custom: string) => void;
  onConfirm: () => void;
}) {
  const options: FoodInstruction[] = [
    'Before Food',
    'After Food',
    'With Food',
    'Empty Stomach',
    'No Food Restriction',
    'Custom Doctor Instructions',
  ];

  return (
    <div className="space-y-2.5 pb-4">
      {options.map((opt) => {
        const active = selected === opt;
        return (
          <button
            key={opt}
            type="button"
            onClick={() => onSelect(opt, customText)}
            className={`w-full p-3 rounded-2xl border-2 flex items-center gap-3 text-left cursor-pointer ${
              active ? 'bg-blue-50 border-blue-700' : 'bg-white border-slate-200'
            }`}
          >
            <FoodTimingPicture instruction={opt} className="w-12 h-12 rounded-xl shrink-0" />
            <div className="flex-1 min-w-0">
              <div className="text-sm font-bold text-slate-900">{t.foodLabels[opt]}</div>
              <div className="text-xs text-slate-600">{t.foodNotes[opt]}</div>
            </div>
            {active && <CheckCircle2 className="w-5 h-5 text-blue-700 shrink-0" />}
          </button>
        );
      })}
      {selected === 'Custom Doctor Instructions' && (
        <input
          type="text"
          value={customText}
          placeholder={t.customFoodInstructionPlaceholder}
          onChange={(e) => onSelect('Custom Doctor Instructions', e.target.value)}
          className="w-full min-h-[42px] px-3 rounded-xl border border-slate-300 bg-white text-sm"
        />
      )}
      <button
        type="button"
        onClick={onConfirm}
        className="w-full min-h-[48px] bg-blue-700 hover:bg-blue-800 text-white rounded-2xl text-sm font-bold cursor-pointer"
      >
        {t.confirmFoodTiming(t.foodLabels[selected])}
      </button>
    </div>
  );
}

export function PinSettingsView({
  t,
  isUnlocked,
  onUnlock,
  onLock,
  onChangePin,
  onRegenerateCode,
}: {
  t: AppStrings;
  isUnlocked: boolean;
  onUnlock: () => void;
  onLock: () => void;
  onChangePin: (currentPin: string, newPin: string) => Promise<boolean>;
  onRegenerateCode: (currentPin: string) => Promise<string | null>;
}) {
  const [currentPin, setCurrentPin] = useState('');
  const [newPin, setNewPin] = useState('');
  const [confirmPin, setConfirmPin] = useState('');
  const [regenPin, setRegenPin] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [shownCode, setShownCode] = useState<string | null>(null);

  return (
    <div className="space-y-3 pb-4">
      <div className="bg-white border border-slate-200 rounded-2xl p-4 space-y-2.5">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2 font-bold text-slate-900">
            {isUnlocked ? (
              <LockOpen className="w-5 h-5 text-emerald-700" />
            ) : (
              <Lock className="w-5 h-5 text-amber-700" />
            )}
            <span>{t.pinProtectionTitle}</span>
          </div>
          <span
            className={`px-2.5 py-0.5 rounded-lg text-[11px] font-bold ${
              isUnlocked ? 'bg-emerald-100 text-emerald-800' : 'bg-amber-100 text-amber-800'
            }`}
          >
            {isUnlocked ? t.pinUnlockedBadge : t.pinLockedBadge}
          </span>
        </div>
        <p className="text-xs text-slate-600">{t.unlockManagementSubtitle}</p>
        {isUnlocked ? (
          <button
            type="button"
            onClick={onLock}
            className="w-full min-h-[42px] rounded-xl border border-slate-300 text-slate-800 text-xs font-bold cursor-pointer"
          >
            {t.lockManagementBtn}
          </button>
        ) : (
          <button
            type="button"
            onClick={onUnlock}
            className="w-full min-h-[42px] rounded-xl bg-blue-700 text-white text-xs font-bold cursor-pointer"
          >
            {t.unlockBtn}
          </button>
        )}
      </div>

      <div className="bg-white border border-slate-200 rounded-2xl p-4 space-y-2.5">
        <h4 className="text-sm font-bold text-slate-900">{t.changePinBtn}</h4>
        <input
          type="password"
          inputMode="numeric"
          placeholder={t.currentPinLabel}
          value={currentPin}
          onChange={(e) => {
            setCurrentPin(e.target.value.replace(/\D/g, ''));
            setError(null);
          }}
          className="w-full min-h-[40px] px-3 rounded-xl border border-slate-300 text-sm tracking-widest font-bold"
        />
        <input
          type="password"
          inputMode="numeric"
          placeholder={t.newPinLabel}
          value={newPin}
          onChange={(e) => {
            setNewPin(e.target.value.replace(/\D/g, ''));
            setError(null);
          }}
          className="w-full min-h-[40px] px-3 rounded-xl border border-slate-300 text-sm tracking-widest font-bold"
        />
        <input
          type="password"
          inputMode="numeric"
          placeholder={t.confirmPinLabel}
          value={confirmPin}
          onChange={(e) => {
            setConfirmPin(e.target.value.replace(/\D/g, ''));
            setError(null);
          }}
          className="w-full min-h-[40px] px-3 rounded-xl border border-slate-300 text-sm tracking-widest font-bold"
        />
        {error && <p className="text-xs font-semibold text-rose-700">{error}</p>}
        <button
          type="button"
          onClick={async () => {
            if (newPin.length < 4) {
              setError(t.pinTooShortError);
              return;
            }
            if (newPin !== confirmPin) {
              setError(t.pinMismatchError);
              return;
            }
            const ok = await onChangePin(currentPin, newPin);
            if (ok) {
              setCurrentPin('');
              setNewPin('');
              setConfirmPin('');
            } else {
              setError(t.pinInvalidError);
            }
          }}
          className="w-full min-h-[42px] rounded-xl bg-blue-700 text-white text-xs font-bold cursor-pointer"
        >
          {t.changePinBtn}
        </button>
      </div>

      <div className="bg-white border border-slate-200 rounded-2xl p-4 space-y-2.5">
        <div className="flex items-center gap-2 text-sm font-bold text-slate-900">
          <KeyRound className="w-4 h-4 text-blue-700" />
          <span>{t.recoveryCodeTitle}</span>
        </div>
        <input
          type="password"
          inputMode="numeric"
          placeholder={t.currentPinLabel}
          value={regenPin}
          onChange={(e) => setRegenPin(e.target.value.replace(/\D/g, ''))}
          className="w-full min-h-[40px] px-3 rounded-xl border border-slate-300 text-sm tracking-widest font-bold"
        />
        <button
          type="button"
          onClick={async () => {
            const code = await onRegenerateCode(regenPin);
            if (code) {
              setShownCode(code);
              setRegenPin('');
              setError(null);
            } else {
              setError(t.pinInvalidError);
            }
          }}
          className="w-full min-h-[42px] rounded-xl border border-blue-600 text-blue-700 text-xs font-bold cursor-pointer"
        >
          {t.recoveryCodeTitle}
        </button>
      </div>

      {shownCode && (
        <RecoveryCodeModal
          t={t}
          recoveryCode={shownCode}
          onDismiss={() => setShownCode(null)}
        />
      )}
    </div>
  );
}
