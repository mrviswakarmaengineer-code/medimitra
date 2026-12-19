import React from 'react';
import { AlertTriangle, Trash2 } from 'lucide-react';
import { FamilyPatient, MedicationSchedule } from '../data/medicarePreviewData';
import { AppStrings } from '../data/translations';

export function DeleteMedicineModal({
  t,
  schedule,
  patient,
  onCancel,
  onConfirmDelete,
}: {
  t: AppStrings;
  schedule: MedicationSchedule;
  patient: FamilyPatient;
  onCancel: () => void;
  onConfirmDelete: () => void;
}) {
  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="delete-med-title"
      className="absolute inset-0 bg-slate-900/60 flex items-center justify-center p-4 z-30"
    >
      <div className="w-full bg-white rounded-2xl p-5 space-y-4 border-2 border-rose-200 shadow-xl">
        <div className="flex items-center gap-2.5 text-rose-700">
          <div className="w-10 h-10 rounded-xl bg-rose-100 flex items-center justify-center shrink-0">
            <Trash2 className="w-5 h-5" />
          </div>
          <h3 id="delete-med-title" className="text-lg font-bold text-slate-900">
            {t.deleteMedDialogTitle}
          </h3>
        </div>

        <p className="text-sm font-bold text-slate-900">{t.deleteMedQuestion}</p>

        <div className="bg-slate-50 border border-slate-200 rounded-xl p-3 space-y-1.5 text-xs">
          <div className="flex items-center justify-between gap-2">
            <span className="font-semibold text-slate-600">{t.deleteMedPatientLabel}:</span>
            <span className="font-bold text-slate-900 text-right">{patient.fullName}</span>
          </div>
          <div className="flex items-center justify-between gap-2">
            <span className="font-semibold text-slate-600">{t.deleteMedNameLabel}:</span>
            <span className="font-bold text-slate-900 text-right">{schedule.medicineName}</span>
          </div>
          <div className="flex items-center justify-between gap-2">
            <span className="font-semibold text-slate-600">{t.deleteMedStrengthLabel}:</span>
            <span className="font-bold text-slate-900 text-right">
              {[schedule.strength, schedule.dosage].filter(Boolean).join(' · ')}
            </span>
          </div>
        </div>

        <div className="bg-amber-50 border border-amber-300 rounded-xl p-3 flex items-start gap-2.5">
          <AlertTriangle className="w-5 h-5 text-amber-700 shrink-0 mt-0.5" />
          <p className="text-xs font-semibold text-amber-950 leading-relaxed">
            {t.deleteMedDoctorWarning}
          </p>
        </div>

        <div className="grid grid-cols-2 gap-2.5 pt-1">
          <button
            type="button"
            onClick={onCancel}
            className="min-h-[46px] px-3 rounded-xl border-2 border-slate-300 bg-white hover:bg-slate-100 text-slate-800 text-xs font-bold cursor-pointer whitespace-nowrap"
          >
            {t.btnCancelUpper}
          </button>
          <button
            type="button"
            onClick={onConfirmDelete}
            className="min-h-[46px] px-3 rounded-xl bg-rose-700 hover:bg-rose-800 text-white text-xs font-bold cursor-pointer whitespace-nowrap"
          >
            {t.btnConfirmDelete}
          </button>
        </div>
      </div>
    </div>
  );
}
