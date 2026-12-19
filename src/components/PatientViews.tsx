import React, { useState } from 'react';
import {
  AlertTriangle,
  ArrowLeftRight,
  BellRing,
  CheckCircle2,
  ChevronRight,
  Clock,
  Globe,
  HelpCircle,
  Lock,
  LockOpen,
  Pencil,
  Pill,
  Plus,
  Users,
  Volume2,
} from 'lucide-react';
import { calculateAgeFromDob } from '../data/doseProgress';
import {
  BoxCompartment,
  COMPARTMENTS,
  CurrentMedicineResolution,
  DailyDoseInstance,
  DoseHistoryEntry,
  FamilyPatient,
  LANGUAGE_OPTIONS,
  MedicationSchedule,
  VoiceLanguage,
} from '../data/medicarePreviewData';
import { ScreenId } from '../data/mediMitraAccess';
import { AppStrings, formatBloodGroupDisplay, getTimeGreeting } from '../data/translations';
import {
  DiceAcknowledgementCard,
  FoodBadge,
  FoodTimingPicture,
  MedicinePhoto,
  PatientPhotoAvatar,
  SettingRow,
  StatusBadge,
  TimeOfDayPicture,
} from './VisualPrimitives';

function CurrentMedicineCard({
  t,
  resolution,
  hideMedicineNames,
  onSpeakMedicine,
  onOpenReminder,
  onTaken,
  onSnooze,
  onOpenHelpModal,
  onAddMedicineClick,
}: {
  t: AppStrings;
  resolution: CurrentMedicineResolution;
  hideMedicineNames: boolean;
  onSpeakMedicine: (sched: MedicationSchedule) => void;
  onOpenReminder: (scheduleId: string, slotTime: string) => void;
  onTaken: (scheduleId: string, slotTime: string) => void;
  onSnooze: (scheduleId: string, slotTime: string) => void;
  onOpenHelpModal: (inst: DailyDoseInstance) => void;
  onAddMedicineClick: () => void;
}) {
  const [selectedIdx, setSelectedIdx] = useState(0);
  const doses = resolution.activeDoses;
  const safeIdx = doses.length > 0 ? Math.min(selectedIdx, doses.length - 1) : 0;
  const current = doses[safeIdx] ?? null;

  const palette =
    resolution.status === 'DUE_NOW'
      ? { border: 'border-blue-600', badge: 'bg-blue-100 text-blue-900' }
      : resolution.status === 'OVERDUE'
        ? { border: 'border-rose-600', badge: 'bg-rose-100 text-rose-900' }
        : resolution.status === 'UPCOMING'
          ? { border: 'border-amber-500', badge: 'bg-amber-100 text-amber-900' }
          : resolution.status === 'ALL_COMPLETED'
            ? { border: 'border-emerald-600', badge: 'bg-emerald-100 text-emerald-900' }
            : { border: 'border-slate-300', badge: 'bg-slate-100 text-slate-700' };

  return (
    <div className={`bg-white rounded-3xl border-2 ${palette.border} p-4 shadow-sm space-y-3`}>
      <div className="flex items-center justify-between gap-2">
        <h3 className="text-base font-bold text-slate-900">{t.currentMedicineHeader}</h3>
        <span className={`px-2.5 py-1 rounded-lg text-[11px] font-bold shrink-0 ${palette.badge}`}>
          {t.currentStatusLabels[resolution.status]}
        </span>
      </div>

      {resolution.status === 'NO_SCHEDULE' && (
        <div className="space-y-2.5">
          <p className="text-sm font-bold text-slate-900">{t.noScheduleTodayTitle}</p>
          <p className="text-xs text-slate-600">{t.noScheduleTodaySubtitle}</p>
          <button
            type="button"
            onClick={onAddMedicineClick}
            className="w-full min-h-[44px] rounded-xl border-2 border-blue-600 text-blue-800 hover:bg-blue-50 text-xs font-bold flex items-center justify-center gap-1.5 cursor-pointer"
          >
            <Plus className="w-4 h-4" />
            <span>{t.addMedicineBtn}</span>
          </button>
        </div>
      )}

      {resolution.status === 'ALL_COMPLETED' && (
        <div className="space-y-1 py-1">
          <div className="flex items-center gap-2 text-emerald-700 font-bold text-base">
            <CheckCircle2 className="w-5 h-5 shrink-0" />
            <span>{t.allScheduledCompletedTitle}</span>
          </div>
          <p className="text-xs text-slate-600">{t.allScheduledCompletedSubtitle}</p>
        </div>
      )}

      {current &&
        resolution.status !== 'NO_SCHEDULE' &&
        resolution.status !== 'ALL_COMPLETED' && (
          <div className="space-y-3">
            {doses.length > 1 && (
              <div className="space-y-1.5">
                <p className="text-xs font-bold text-blue-800">
                  {t.simultaneousDosesLabel(doses.length, current.timeLabel)}
                </p>
                <div className="flex gap-1.5 overflow-x-auto pb-1">
                  {doses.map((d, idx) => (
                    <button
                      key={d.instanceKey}
                      type="button"
                      onClick={() => setSelectedIdx(idx)}
                      className={`px-3 py-1.5 rounded-xl border text-xs font-bold shrink-0 cursor-pointer ${
                        idx === safeIdx
                          ? 'bg-blue-700 text-white border-blue-700'
                          : 'bg-slate-50 text-slate-700 border-slate-200'
                      }`}
                    >
                      {hideMedicineNames
                        ? `${d.dosage} · ${t.boxWord} ${d.compartment}`
                        : d.medicineName}
                    </button>
                  ))}
                </div>
              </div>
            )}

            <div className="flex items-center gap-3">
              <MedicinePhoto
                schedule={current.schedule}
                boxWord={t.boxWord}
                hideMedicineName={hideMedicineNames}
                className="w-24 h-24 shrink-0"
              />
              <div className="flex-1 min-w-0 space-y-1">
                {!hideMedicineNames && (
                  <div className="text-base font-bold text-slate-900 leading-tight truncate">
                    {[current.medicineName, current.strength].filter(Boolean).join(' ')}
                  </div>
                )}
                <div className="text-sm font-semibold text-slate-800">
                  {current.dosage} · {t.medicineForms[current.form]}
                </div>
                <div className="text-xs font-bold text-blue-800">
                  {current.timeLabel} · {t.colorNames[current.compartment]} · {t.sectionLabel}{' '}
                  {current.compartment}
                </div>
                <FoodBadge
                  instruction={current.foodInstruction}
                  label={
                    current.foodInstruction === 'Custom Doctor Instructions' &&
                    current.customFoodInstruction
                      ? current.customFoodInstruction
                      : t.foodLabels[current.foodInstruction]
                  }
                />
              </div>
            </div>

            {resolution.status === 'OVERDUE' && resolution.nextUpcomingTimeLabel && (
              <p className="text-[11px] font-semibold text-slate-600">
                {t.nextDoseAtLabel(resolution.nextUpcomingTimeLabel)}
              </p>
            )}

            <div className="grid grid-cols-2 gap-2">
              <button
                type="button"
                onClick={() => onTaken(current.scheduleId, current.timeLabel)}
                className="min-h-[44px] rounded-xl bg-emerald-700 hover:bg-emerald-800 text-white text-xs font-bold cursor-pointer"
              >
                {t.btnTaken}
              </button>
              <button
                type="button"
                onClick={() => onOpenReminder(current.scheduleId, current.timeLabel)}
                className="min-h-[44px] rounded-xl border-2 border-blue-600 text-blue-800 hover:bg-blue-50 text-xs font-bold cursor-pointer"
              >
                {t.openMedicineBtn}
              </button>
            </div>

            <div className="flex items-center gap-2">
              <button
                type="button"
                onClick={() => onSnooze(current.scheduleId, current.timeLabel)}
                className="flex-1 min-h-[40px] px-2 rounded-xl border border-amber-500 bg-amber-50 text-amber-900 text-xs font-bold cursor-pointer truncate"
              >
                {t.btnRemindMeLater}
              </button>
              <button
                type="button"
                onClick={() => onOpenHelpModal(current)}
                className="flex-1 min-h-[40px] px-2 rounded-xl border border-rose-500 bg-white text-rose-700 text-xs font-bold cursor-pointer truncate"
              >
                {t.btnNeedHelp}
              </button>
              <button
                type="button"
                onClick={() => onSpeakMedicine(current.schedule)}
                aria-label={t.hearShort}
                className="w-10 h-10 rounded-xl bg-blue-100 text-blue-800 flex items-center justify-center shrink-0 cursor-pointer"
              >
                <Volume2 className="w-5 h-5" />
              </button>
            </div>
          </div>
        )}
    </div>
  );
}

export function PatientViews({
  screen,
  t,
  language,
  onSelectLanguage,
  activePatient,
  todayDoseInstances,
  todayProgress,
  boxProgressMap,
  currentMedicineResolution,
  activeHistory,
  activeReminderInstance,
  selectedBox,
  setSelectedBox,
  historyFilter,
  setHistoryFilter,
  largeTextMode,
  setLargeTextMode,
  voiceEnabled,
  setVoiceEnabled,
  backgroundRemindersEnabled,
  setBackgroundRemindersEnabled,
  hideMedicineNames,
  setHideMedicineNames,
  isPinUnlocked,
  onUnlockPin,
  onLockPin,
  hasMatchingTtsVoice,
  onNavigate,
  onOpenManagePatients,
  onOpenManageMedicines,
  onOpenPinSettings,
  onEditActivePatient,
  onAddMedicineClick,
  onSpeakScreen,
  onPlayMedicineVoice,
  onOpenReminder,
  onTaken,
  onRemindLater,
  onOpenHelpModal,
  onTestVoice,
  onTestBackgroundReminder,
  onViewSplash,
}: {
  screen: ScreenId;
  t: AppStrings;
  language: VoiceLanguage;
  onSelectLanguage: (lang: VoiceLanguage) => void;
  activePatient: FamilyPatient | null;
  todayDoseInstances: DailyDoseInstance[];
  todayProgress: { completed: number; total: number };
  boxProgressMap: Record<BoxCompartment, { completed: number; total: number }>;
  currentMedicineResolution: CurrentMedicineResolution;
  activeHistory: DoseHistoryEntry[];
  activeReminderInstance: DailyDoseInstance | null;
  selectedBox: BoxCompartment | null;
  setSelectedBox: (box: BoxCompartment | null) => void;
  historyFilter: 'ALL' | DoseHistoryEntry['status'];
  setHistoryFilter: (filter: 'ALL' | DoseHistoryEntry['status']) => void;
  largeTextMode: boolean;
  setLargeTextMode: (v: boolean) => void;
  voiceEnabled: boolean;
  setVoiceEnabled: (v: boolean) => void;
  backgroundRemindersEnabled: boolean;
  setBackgroundRemindersEnabled: (v: boolean) => void;
  hideMedicineNames: boolean;
  setHideMedicineNames: (v: boolean) => void;
  isPinUnlocked: boolean;
  onUnlockPin: () => void;
  onLockPin: () => void;
  hasMatchingTtsVoice: boolean;
  onNavigate: (next: ScreenId) => void;
  onOpenManagePatients: () => void;
  onOpenManageMedicines: () => void;
  onOpenPinSettings: () => void;
  onEditActivePatient: () => void;
  onAddMedicineClick: () => void;
  onSpeakScreen: () => void;
  onPlayMedicineVoice: (sched: MedicationSchedule) => void;
  onOpenReminder: (scheduleId: string, slotTime: string) => void;
  onTaken: (scheduleId: string, slotTime: string) => void;
  onRemindLater: (scheduleId: string, slotTime: string) => void;
  onOpenHelpModal: (inst: DailyDoseInstance) => void;
  onTestVoice: () => void;
  onTestBackgroundReminder: () => void;
  onViewSplash: () => void;
}) {
  if (!activePatient && screen !== 'patient_language') {
    return (
      <div className="bg-white border border-slate-200 rounded-2xl p-6 text-center space-y-3">
        <p className="text-base font-bold text-slate-900">{t.noPatientsYetTitle}</p>
        <p className="text-xs text-slate-600">{t.noPatientsYetSubtitle}</p>
        <button
          type="button"
          onClick={onOpenManagePatients}
          className="w-full min-h-[46px] rounded-xl bg-blue-700 text-white text-sm font-bold cursor-pointer"
        >
          {t.addPatientBtn}
        </button>
      </div>
    );
  }

  // HOME
  if (screen === 'patient_home' && activePatient) {
    const pct =
      todayProgress.total > 0
        ? Math.round((todayProgress.completed / todayProgress.total) * 100)
        : 0;

    return (
      <div className="space-y-4 pb-4">
        {/* Patient Header Card with Switch Patient */}
        <div className="bg-white rounded-3xl border border-blue-200 p-4 shadow-xs space-y-3">
          <div className="flex items-center gap-3">
            <PatientPhotoAvatar patient={activePatient} sizeClass="w-16 h-16 shrink-0" />
            <div className="flex-1 min-w-0">
              <p className="text-xs font-bold text-blue-700">
                {getTimeGreeting(t, activePatient.fullName.split(' ')[0])}
              </p>
              <h2 className="text-xl font-bold text-slate-900 truncate">
                {activePatient.fullName}
              </h2>
            </div>
            <button
              type="button"
              onClick={onOpenManagePatients}
              className="min-h-[38px] px-2.5 rounded-xl border border-blue-300 bg-blue-50 text-blue-800 text-[11px] font-bold flex items-center gap-1 shrink-0 cursor-pointer"
            >
              <ArrowLeftRight className="w-3.5 h-3.5" />
              <span>{t.switchPatientBtn}</span>
            </button>
          </div>

          <div className="space-y-1.5">
            <div className="flex items-center justify-between text-xs font-bold">
              <span className="text-slate-700">{t.patientHomeBoxPrompt}</span>
              <span className={pct === 100 && todayProgress.total > 0 ? 'text-emerald-700' : 'text-blue-800'}>
                {t.todayProgressLabel(todayProgress.completed, todayProgress.total)}
              </span>
            </div>
            <div className="w-full h-3 rounded-full bg-blue-100 overflow-hidden">
              <div
                className={`h-full rounded-full transition-all ${
                  pct === 100 && todayProgress.total > 0 ? 'bg-emerald-600' : 'bg-blue-700'
                }`}
                style={{ width: `${pct}%` }}
              />
            </div>
          </div>
        </div>

        {/* Dynamic Current Medicine Card */}
        <CurrentMedicineCard
          t={t}
          resolution={currentMedicineResolution}
          hideMedicineNames={hideMedicineNames}
          onSpeakMedicine={onPlayMedicineVoice}
          onOpenReminder={onOpenReminder}
          onTaken={onTaken}
          onSnooze={onRemindLater}
          onOpenHelpModal={onOpenHelpModal}
          onAddMedicineClick={onAddMedicineClick}
        />

        <button
          type="button"
          onClick={onSpeakScreen}
          className="w-full min-h-[48px] bg-blue-700 hover:bg-blue-800 text-white rounded-2xl text-sm font-bold flex items-center justify-center gap-2 cursor-pointer"
        >
          <Volume2 className="w-5 h-5" />
          <span>{t.hearInstructions}</span>
        </button>

        {/* Four Colour Medicine Boxes Only */}
        <div className="space-y-2">
          <div>
            <h3 className="text-base font-bold text-slate-900">{t.patientHomeBoxPrompt}</h3>
            <p className="text-xs text-slate-600">{t.tapTimeOfDay}</p>
          </div>
          <div className="grid grid-cols-2 gap-3">
            {COMPARTMENTS.map((box) => {
              const prog = boxProgressMap[box.code] ?? { completed: 0, total: 0 };
              return (
                <button
                  key={box.code}
                  type="button"
                  onClick={() => {
                    setSelectedBox(box.code);
                    onNavigate('patient_box');
                  }}
                  className={`rounded-2xl border-2 p-3 text-left space-y-2 cursor-pointer transition-transform active:scale-[0.98] ${box.cardClass}`}
                >
                  <div className="relative rounded-xl overflow-hidden bg-white/60">
                    <TimeOfDayPicture code={box.code} className="w-full h-20" />
                    <span className="absolute top-1.5 right-1.5 px-2 py-0.5 rounded-lg bg-white text-slate-900 text-xs font-bold shadow-xs">
                      {prog.completed}/{prog.total}
                    </span>
                  </div>
                  <div className="text-base font-bold truncate">{t.timeNames[box.code]}</div>
                  <div className="flex items-center justify-between text-[11px] font-bold">
                    <span>{t.colorNames[box.code]}</span>
                    <span className="px-1.5 py-0.5 rounded bg-white/80">
                      {t.boxWord} {box.code}
                    </span>
                  </div>
                </button>
              );
            })}
          </div>
        </div>
      </div>
    );
  }

  // MEDICINE BOXES
  if (screen === 'patient_box' && activePatient) {
    const activeBox = selectedBox ?? 'A';
    const boxDoses = todayDoseInstances.filter((d) => d.compartment === activeBox);

    return (
      <div className="space-y-4 pb-4">
        <button
          type="button"
          onClick={onSpeakScreen}
          className="w-full min-h-[46px] bg-blue-700 text-white rounded-2xl text-sm font-bold flex items-center justify-center gap-2 cursor-pointer"
        >
          <Volume2 className="w-5 h-5" />
          <span>{t.hearBoxGuide}</span>
        </button>

        <div className="grid grid-cols-2 gap-2.5">
          {COMPARTMENTS.map((box) => {
            const prog = boxProgressMap[box.code] ?? { completed: 0, total: 0 };
            const isSelected = activeBox === box.code;
            return (
              <button
                key={box.code}
                type="button"
                onClick={() => setSelectedBox(box.code)}
                className={`rounded-2xl border-2 p-2.5 text-left space-y-1.5 cursor-pointer ${box.cardClass} ${
                  isSelected ? 'ring-2 ring-blue-700 ring-offset-1' : 'opacity-85'
                }`}
              >
                <div className="relative rounded-xl overflow-hidden">
                  <TimeOfDayPicture code={box.code} className="w-full h-16" />
                  <span className="absolute top-1 right-1 px-1.5 py-0.5 rounded bg-white text-slate-900 text-[11px] font-bold">
                    {prog.completed}/{prog.total}
                  </span>
                </div>
                <div className="text-sm font-bold truncate">{t.timeNames[box.code]}</div>
                <div className="text-[11px] font-semibold">
                  {t.colorNames[box.code]} · {t.boxWord} {box.code}
                </div>
              </button>
            );
          })}
        </div>

        <div className="flex items-center justify-between">
          <h3 className="text-base font-bold text-slate-900">
            {t.timeNames[activeBox]} · {t.colorNames[activeBox]} ({t.boxWord} {activeBox})
          </h3>
          <button
            type="button"
            onClick={onAddMedicineClick}
            className="min-h-[34px] px-2.5 rounded-lg border border-blue-600 text-blue-700 text-xs font-bold flex items-center gap-1 cursor-pointer"
          >
            <Plus className="w-3.5 h-3.5" />
            <span>{t.addMedicineBtn}</span>
          </button>
        </div>

        {boxDoses.length === 0 ? (
          <div className="bg-white border border-slate-200 rounded-2xl p-5 text-center text-sm text-slate-600">
            {t.noMedicinesInSection(t.timeNames[activeBox])}
          </div>
        ) : (
          <div className="space-y-3">
            {boxDoses.map((inst) => {
              const taken = inst.status === 'Taken';
              return (
                <div
                  key={inst.instanceKey}
                  className="bg-white border border-slate-200 rounded-2xl p-3.5 space-y-2.5 shadow-xs"
                >
                  <div className="flex items-start gap-3">
                    <MedicinePhoto
                      schedule={inst.schedule}
                      boxWord={t.boxWord}
                      hideMedicineName={hideMedicineNames}
                      className="w-20 h-20 shrink-0"
                    />
                    <div className="flex-1 min-w-0 space-y-1">
                      <div className="flex items-start justify-between gap-2">
                        <div className="min-w-0">
                          {!hideMedicineNames && (
                            <div className="text-base font-bold text-slate-900 truncate">
                              {[inst.medicineName, inst.strength].filter(Boolean).join(' ')}
                            </div>
                          )}
                          <div className="text-xs font-semibold text-slate-700">
                            {inst.dosage} · {t.medicineForms[inst.form]} · {inst.timeLabel}
                          </div>
                        </div>
                        <StatusBadge status={inst.status} label={t.statusLabels[inst.status]} />
                      </div>
                      <FoodBadge
                        instruction={inst.foodInstruction}
                        label={
                          inst.foodInstruction === 'Custom Doctor Instructions' &&
                          inst.customFoodInstruction
                            ? inst.customFoodInstruction
                            : t.foodLabels[inst.foodInstruction]
                        }
                      />
                    </div>
                  </div>

                  <div className="flex items-center gap-2">
                    <button
                      type="button"
                      onClick={() => onOpenReminder(inst.scheduleId, inst.timeLabel)}
                      className="flex-1 min-h-[40px] rounded-xl bg-blue-700 text-white text-xs font-bold cursor-pointer"
                    >
                      {t.openMedicineBtn}
                    </button>
                    <button
                      type="button"
                      aria-label={t.hearShort}
                      onClick={() => onPlayMedicineVoice(inst.schedule)}
                      className="w-10 h-10 rounded-xl bg-blue-100 text-blue-800 flex items-center justify-center shrink-0 cursor-pointer"
                    >
                      <Volume2 className="w-5 h-5" />
                    </button>
                  </div>

                  {!taken && (
                    <div className="grid grid-cols-3 gap-1.5">
                      <button
                        type="button"
                        onClick={() => onTaken(inst.scheduleId, inst.timeLabel)}
                        className="min-h-[38px] rounded-xl bg-emerald-700 text-white text-[11px] font-bold cursor-pointer"
                      >
                        {t.btnTaken}
                      </button>
                      <button
                        type="button"
                        onClick={() => onRemindLater(inst.scheduleId, inst.timeLabel)}
                        className="min-h-[38px] rounded-xl bg-amber-100 border border-amber-500 text-amber-950 text-[11px] font-bold cursor-pointer truncate px-1"
                      >
                        {t.btnRemindMeLater}
                      </button>
                      <button
                        type="button"
                        onClick={() => onOpenHelpModal(inst)}
                        className="min-h-[38px] rounded-xl border border-rose-500 text-rose-700 text-[11px] font-bold cursor-pointer truncate px-1"
                      >
                        {t.btnNeedHelp}
                      </button>
                    </div>
                  )}
                </div>
              );
            })}
          </div>
        )}
      </div>
    );
  }

  // REMINDER
  if (screen === 'patient_reminder' && activePatient) {
    if (!activeReminderInstance) {
      return (
        <div className="bg-white border border-slate-200 rounded-2xl p-6 text-center text-sm font-bold text-slate-700">
          {t.allCompletedToday}
        </div>
      );
    }
    const inst = activeReminderInstance;
    const isTaken = inst.status === 'Taken';
    const box = COMPARTMENTS.find((c) => c.code === inst.compartment)!;

    return (
      <div className="space-y-3 pb-4">
        <div className="bg-white rounded-2xl border border-slate-200 p-3 flex items-center gap-3">
          <PatientPhotoAvatar patient={activePatient} sizeClass="w-12 h-12 shrink-0" />
          <div className="flex-1 min-w-0">
            <div className="text-sm font-bold text-slate-900 truncate">{activePatient.fullName}</div>
            <div className="text-xs text-slate-600">{inst.timeLabel}</div>
          </div>
          <StatusBadge status={inst.status} label={t.statusLabels[inst.status]} />
        </div>

        <button
          type="button"
          onClick={() => onPlayMedicineVoice(inst.schedule)}
          className="w-full min-h-[48px] bg-blue-700 text-white rounded-2xl text-sm font-bold flex items-center justify-center gap-2 cursor-pointer"
        >
          <Volume2 className="w-5 h-5" />
          <span>{t.hearReminderAgain}</span>
        </button>

        <MedicinePhoto
          schedule={inst.schedule}
          boxWord={t.boxWord}
          hideMedicineName={hideMedicineNames}
          className="w-full h-44"
        />

        <div className={`rounded-2xl border-2 p-3 flex items-center gap-3 ${box.cardClass}`}>
          <TimeOfDayPicture code={inst.compartment} className="w-16 h-12 rounded-xl shrink-0" />
          <div>
            <div className="text-base font-bold">
              {t.colorNames[inst.compartment]} · {t.timeNames[inst.compartment]}
            </div>
            <div className="text-xs font-bold">
              {t.sectionLabel} {inst.compartment} · {inst.timeLabel}
            </div>
          </div>
        </div>

        <div className="bg-white rounded-2xl border border-slate-200 p-4 flex items-center gap-3">
          <div className="flex-1 space-y-1.5 min-w-0">
            {!hideMedicineNames && (
              <div className="text-lg font-bold text-slate-900">
                {[inst.medicineName, inst.strength].filter(Boolean).join(' ')}
              </div>
            )}
            <div className="text-sm font-semibold text-slate-700">
              {inst.dosage} · {t.medicineForms[inst.form]}
            </div>
            <FoodBadge
              instruction={inst.foodInstruction}
              label={
                inst.foodInstruction === 'Custom Doctor Instructions' && inst.customFoodInstruction
                  ? inst.customFoodInstruction
                  : t.foodLabels[inst.foodInstruction]
              }
            />
            {inst.additionalInstructions && (
              <p className="text-xs text-slate-600">{inst.additionalInstructions}</p>
            )}
          </div>
          <FoodTimingPicture instruction={inst.foodInstruction} className="w-16 h-16 shrink-0" />
        </div>

        <button
          type="button"
          disabled={isTaken}
          onClick={() => onTaken(inst.scheduleId, inst.timeLabel)}
          className="w-full min-h-[56px] rounded-2xl bg-emerald-700 hover:bg-emerald-800 disabled:opacity-60 text-white text-base font-bold flex items-center justify-center gap-2 cursor-pointer"
        >
          <CheckCircle2 className="w-6 h-6" />
          <span>{isTaken ? t.statusLabels.Taken : t.btnTaken}</span>
        </button>

        {!isTaken && (
          <>
            <button
              type="button"
              onClick={() => onRemindLater(inst.scheduleId, inst.timeLabel)}
              className="w-full min-h-[50px] rounded-2xl bg-amber-100 border-2 border-amber-500 text-amber-950 text-sm font-bold flex items-center justify-center gap-2 cursor-pointer"
            >
              <Clock className="w-5 h-5" />
              <span>{t.btnRemindMeLater}</span>
            </button>
            <button
              type="button"
              onClick={() => onOpenHelpModal(inst)}
              className="w-full min-h-[50px] rounded-2xl border-2 border-rose-600 text-rose-700 text-sm font-bold flex items-center justify-center gap-2 cursor-pointer"
            >
              <HelpCircle className="w-5 h-5" />
              <span>{t.btnNeedHelp}</span>
            </button>
          </>
        )}

        <div className="bg-rose-50 border border-rose-200 rounded-xl p-3 flex items-start gap-2 text-rose-800">
          <AlertTriangle className="w-4 h-4 shrink-0 mt-0.5" />
          <p className="text-xs font-semibold">{t.safetyBannerReminder}</p>
        </div>
      </div>
    );
  }

  // HISTORY
  if (screen === 'patient_history' && activePatient) {
    const takenCount = activeHistory.filter((h) => h.status === 'Taken').length;
    const otherCount = activeHistory.filter((h) => h.status !== 'Taken').length;
    const filtered =
      historyFilter === 'ALL'
        ? activeHistory
        : activeHistory.filter((h) => h.status === historyFilter);

    return (
      <div className="space-y-3 pb-4">
        <button
          type="button"
          onClick={onSpeakScreen}
          className="w-full min-h-[46px] bg-blue-700 text-white rounded-2xl text-sm font-bold flex items-center justify-center gap-2 cursor-pointer"
        >
          <Volume2 className="w-5 h-5" />
          <span>{t.hearHistoryGuide}</span>
        </button>

        <div className="bg-rose-50 border border-rose-200 rounded-xl p-3 flex items-start gap-2 text-rose-800">
          <AlertTriangle className="w-4 h-4 shrink-0 mt-0.5" />
          <p className="text-xs font-semibold">{t.safetyBannerHistory}</p>
        </div>

        <div className="grid grid-cols-2 gap-2.5">
          <div className="bg-white border border-slate-200 rounded-2xl p-3">
            <div className="text-xs text-slate-600 font-semibold">{t.metricTakenTitle}</div>
            <div className="text-2xl font-bold text-emerald-700">{takenCount}</div>
            <div className="text-[11px] text-slate-500">{t.metricPatientConfirmation}</div>
          </div>
          <div className="bg-white border border-slate-200 rounded-2xl p-3">
            <div className="text-xs text-slate-600 font-semibold">{t.metricLaterMissedTitle}</div>
            <div className="text-2xl font-bold text-blue-700">{otherCount}</div>
            <div className="text-[11px] text-slate-500">{t.metricHelpAlertsLabel}</div>
          </div>
        </div>

        <div className="flex gap-1.5 overflow-x-auto pb-1">
          {(['ALL', 'Taken', 'Remind Later', 'Help Requested', 'Missed'] as const).map((f) => (
            <button
              key={f}
              type="button"
              onClick={() => setHistoryFilter(f)}
              className={`px-3 py-1.5 rounded-xl border text-xs font-bold shrink-0 cursor-pointer ${
                historyFilter === f
                  ? 'bg-blue-700 text-white border-blue-700'
                  : 'bg-white text-slate-700 border-slate-200'
              }`}
            >
              {f === 'ALL' ? t.historyFilterAll : t.statusLabels[f]}
            </button>
          ))}
        </div>

        {filtered.length === 0 ? (
          <div className="bg-white border border-slate-200 rounded-2xl p-5 text-center text-sm text-slate-600">
            {t.noHistoryRecorded(activePatient.fullName)}
          </div>
        ) : (
          <div className="space-y-2.5">
            {filtered.map((entry) => (
              <div
                key={entry.id}
                className="bg-white border border-slate-200 rounded-2xl p-3.5 space-y-2"
              >
                <div className="flex items-center gap-3">
                  <TimeOfDayPicture
                    code={entry.compartment}
                    className="w-12 h-10 rounded-lg shrink-0"
                  />
                  <div className="flex-1 min-w-0">
                    <div className="text-sm font-bold text-slate-900 truncate">
                      {hideMedicineNames
                        ? `${entry.dosage} · ${t.boxWord} ${entry.compartment}`
                        : entry.medicineName}
                    </div>
                    <div className="text-xs text-slate-600">
                      {t.timeNames[entry.compartment]} · {entry.scheduledTime}
                    </div>
                  </div>
                  <StatusBadge status={entry.status} label={t.statusLabels[entry.status]} />
                </div>
                <div className="flex items-center justify-between gap-2 text-xs text-slate-600">
                  <FoodBadge
                    instruction={entry.foodInstruction}
                    label={t.foodLabels[entry.foodInstruction]}
                  />
                  <span>{entry.actionTime}</span>
                </div>
                <p className="text-xs text-slate-600">{entry.confirmedBy}</p>
              </div>
            ))}
          </div>
        )}
      </div>
    );
  }

  // PROFILE & SETTINGS
  if (screen === 'patient_profile' && activePatient) {
    const computedAge = activePatient.dateOfBirth
      ? calculateAgeFromDob(activePatient.dateOfBirth)
      : activePatient.age;

    return (
      <div className="space-y-3 pb-4">
        {/* Active Patient Summary */}
        <div className="bg-white border border-slate-200 rounded-2xl p-4 space-y-3">
          <div className="flex items-center gap-3">
            <PatientPhotoAvatar patient={activePatient} sizeClass="w-16 h-16 shrink-0" />
            <div className="flex-1 min-w-0">
              <h3 className="text-lg font-bold text-slate-900 truncate">
                {activePatient.fullName}
              </h3>
              <p className="text-xs text-slate-600">
                {t.calculatedAgeLabel(computedAge)} · {t.genders[activePatient.gender]}
              </p>
              <p className="text-xs text-slate-600">
                {t.bloodGroupOptionalLabel}: {formatBloodGroupDisplay(activePatient.bloodGroup, t)}
              </p>
              {(activePatient.emergencyContactName || activePatient.emergencyContactPhone) && (
                <p className="text-xs font-semibold text-blue-800 truncate">
                  {[activePatient.emergencyContactName, activePatient.emergencyContactPhone]
                    .filter(Boolean)
                    .join(' · ')}
                </p>
              )}
            </div>
          </div>
          <button
            type="button"
            onClick={onEditActivePatient}
            className="w-full min-h-[42px] rounded-xl border border-slate-300 bg-slate-50 hover:bg-slate-100 text-slate-800 text-xs font-bold flex items-center justify-center gap-1.5 cursor-pointer"
          >
            <Pencil className="w-3.5 h-3.5" />
            <span>{t.patientFormEditTitle}</span>
          </button>
        </div>

        {/* Multi-patient & Medicine Manager */}
        <div className="bg-white border border-slate-200 rounded-2xl p-3.5 space-y-2">
          <button
            type="button"
            onClick={onOpenManagePatients}
            className="w-full min-h-[46px] rounded-xl bg-blue-700 hover:bg-blue-800 text-white text-sm font-bold flex items-center justify-center gap-2 cursor-pointer"
          >
            <Users className="w-4 h-4" />
            <span>{t.managePatientsBtn}</span>
          </button>
          <button
            type="button"
            onClick={onOpenManageMedicines}
            className="w-full min-h-[46px] rounded-xl border-2 border-blue-600 text-blue-800 hover:bg-blue-50 text-sm font-bold flex items-center justify-center gap-2 cursor-pointer"
          >
            <Pill className="w-4 h-4" />
            <span>{t.manageMedicinesBtn}</span>
          </button>
        </div>

        {/* Local Management PIN */}
        <div className="bg-white border border-slate-200 rounded-2xl p-4 space-y-2.5">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2 text-sm font-bold text-slate-900">
              {isPinUnlocked ? (
                <LockOpen className="w-4 h-4 text-emerald-700" />
              ) : (
                <Lock className="w-4 h-4 text-amber-700" />
              )}
              <span>{t.pinProtectionTitle}</span>
            </div>
            <span
              className={`px-2 py-0.5 rounded-lg text-[11px] font-bold ${
                isPinUnlocked ? 'bg-emerald-100 text-emerald-800' : 'bg-amber-100 text-amber-800'
              }`}
            >
              {isPinUnlocked ? t.pinUnlockedBadge : t.pinLockedBadge}
            </span>
          </div>
          <div className="grid grid-cols-2 gap-2">
            {isPinUnlocked ? (
              <button
                type="button"
                onClick={onLockPin}
                className="min-h-[40px] rounded-xl border border-slate-300 text-slate-800 text-xs font-bold cursor-pointer"
              >
                {t.lockManagementBtn}
              </button>
            ) : (
              <button
                type="button"
                onClick={onUnlockPin}
                className="min-h-[40px] rounded-xl bg-blue-700 text-white text-xs font-bold cursor-pointer"
              >
                {t.unlockBtn}
              </button>
            )}
            <button
              type="button"
              onClick={onOpenPinSettings}
              className="min-h-[40px] rounded-xl border border-blue-600 text-blue-700 text-xs font-bold cursor-pointer"
            >
              {t.changePinBtn}
            </button>
          </div>
        </div>

        {/* Language Settings */}
        <button
          type="button"
          onClick={() => onNavigate('patient_language')}
          className="w-full p-4 rounded-2xl bg-blue-50 border-2 border-blue-600 flex items-center justify-between text-left cursor-pointer"
        >
          <div className="flex items-center gap-3 min-w-0">
            <Globe className="w-6 h-6 text-blue-700 shrink-0" />
            <div className="min-w-0">
              <div className="text-sm font-bold text-blue-900">{t.languageSettingsTitle}</div>
              <div className="text-xs text-slate-600 truncate">
                {LANGUAGE_OPTIONS.find((l) => l.id === language)?.nativeName} ·{' '}
                {t.languageSettingsSubtitle}
              </div>
            </div>
          </div>
          <ChevronRight className="w-5 h-5 text-blue-700 shrink-0" />
        </button>

        {/* Accessibility */}
        <div className="bg-white border border-slate-200 rounded-2xl p-4 space-y-3">
          <SettingRow
            title={t.settingLargeTextTitle}
            subtitle={t.settingLargeTextSubtitle}
            enabled={largeTextMode}
            onLabel={t.toggleOn}
            offLabel={t.toggleOff}
            onToggle={() => setLargeTextMode(!largeTextMode)}
          />
          <SettingRow
            title={t.settingVoiceTitle}
            subtitle={t.settingVoiceSubtitle}
            enabled={voiceEnabled}
            onLabel={t.toggleOn}
            offLabel={t.toggleOff}
            onToggle={() => setVoiceEnabled(!voiceEnabled)}
          />
          <SettingRow
            title={t.settingHideMedNamesTitle}
            subtitle={t.settingHideMedNamesSubtitle}
            enabled={hideMedicineNames}
            onLabel={t.toggleOn}
            offLabel={t.toggleOff}
            onToggle={() => setHideMedicineNames(!hideMedicineNames)}
          />
          <SettingRow
            title={t.settingBackgroundAlarmsTitle}
            subtitle={t.settingBackgroundAlarmsSubtitle}
            enabled={backgroundRemindersEnabled}
            onLabel={t.toggleOn}
            offLabel={t.toggleOff}
            onToggle={() => setBackgroundRemindersEnabled(!backgroundRemindersEnabled)}
          />
          <button
            type="button"
            onClick={onTestBackgroundReminder}
            className="w-full min-h-[42px] rounded-xl border border-slate-300 text-slate-800 text-xs font-bold flex items-center justify-center gap-1.5 cursor-pointer"
          >
            <BellRing className="w-4 h-4 text-blue-700" />
            <span>{t.btnTestBackgroundReminder}</span>
          </button>
        </div>

        {/* About MediMitra */}
        <div className="bg-white border border-slate-200 rounded-2xl p-4 space-y-3">
          <div className="flex items-center gap-3">
            <img
              src="/assets/aistudio/image_c6d79474.png"
              alt={t.appName}
              className="w-12 h-12 rounded-xl object-contain bg-white border border-blue-200 p-1 shrink-0"
            />
            <div>
              <h4 className="text-base font-bold text-blue-900">{t.aboutMediMitraTitle}</h4>
              <p className="text-xs text-slate-600">
                {t.appName} — {t.tagline}
              </p>
            </div>
          </div>
          <DiceAcknowledgementCard diceLogoAlt={t.diceLogoAlt} />
          <button
            type="button"
            onClick={onViewSplash}
            className="w-full min-h-[42px] rounded-xl border border-slate-300 text-slate-800 text-xs font-bold cursor-pointer"
          >
            {t.btnViewSplashScreen}
          </button>
        </div>
      </div>
    );
  }

  // LANGUAGE SETTINGS
  if (screen === 'patient_language') {
    return (
      <div className="space-y-3 pb-4">
        <div className="space-y-2.5">
          {LANGUAGE_OPTIONS.map((opt) => {
            const selected = language === opt.id;
            return (
              <button
                key={opt.id}
                type="button"
                onClick={() => onSelectLanguage(opt.id)}
                className={`w-full p-4 rounded-2xl border-2 flex items-center justify-between text-left cursor-pointer ${
                  selected
                    ? 'bg-blue-50 border-blue-700 text-blue-950'
                    : 'bg-white border-slate-200 text-slate-900'
                }`}
              >
                <div>
                  <div className="text-xl font-bold">{opt.nativeName}</div>
                  <div className="text-xs text-slate-500">{opt.englishName}</div>
                </div>
                {selected && <CheckCircle2 className="w-6 h-6 text-blue-700 shrink-0" />}
              </button>
            );
          })}
        </div>

        <button
          type="button"
          onClick={onTestVoice}
          className="w-full min-h-[48px] bg-blue-700 text-white rounded-2xl text-sm font-bold flex items-center justify-center gap-2 cursor-pointer"
        >
          <Volume2 className="w-5 h-5" />
          <span>{t.btnTestVoice}</span>
        </button>

        <div
          className={`rounded-xl p-3 text-xs font-semibold border ${
            hasMatchingTtsVoice
              ? 'bg-emerald-50 border-emerald-200 text-emerald-900'
              : 'bg-amber-50 border-amber-200 text-amber-900'
          }`}
        >
          {hasMatchingTtsVoice
            ? t.ttsAvailableMsg(LANGUAGE_OPTIONS.find((l) => l.id === language)?.nativeName ?? language)
            : t.ttsUnavailableFallback(
                LANGUAGE_OPTIONS.find((l) => l.id === language)?.nativeName ?? language
              )}
        </div>
      </div>
    );
  }

  return null;
}
