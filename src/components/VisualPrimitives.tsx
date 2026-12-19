import React from 'react';
import { Utensils } from 'lucide-react';
import {
  BoxCompartment,
  buildMedicinePhotoSvg,
  COMPARTMENTS,
  FamilyPatient,
  FoodInstruction,
  MedicationSchedule,
  MedicineVisualStyle,
} from '../data/medicarePreviewData';

export const VISUAL_STYLE_OPTIONS: MedicineVisualStyle[] = [
  'white_strip',
  'peach_strip',
  'oval_strip',
  'yellow_strip',
  'calcium_bottle',
  'pink_strip',
  'capsule_strip',
];

export async function resizeImageToDataUrl(file: File, maxDimension: number): Promise<string> {
  const rawDataUrl = await new Promise<string>((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => resolve(typeof reader.result === 'string' ? reader.result : '');
    reader.onerror = () => reject(new Error('Failed to read file'));
    reader.readAsDataURL(file);
  });
  if (!rawDataUrl) return '';

  return new Promise<string>((resolve) => {
    const img = new Image();
    img.onload = () => {
      const scale = Math.min(1, maxDimension / Math.max(img.width || 1, img.height || 1));
      const targetW = Math.max(1, Math.round(img.width * scale));
      const targetH = Math.max(1, Math.round(img.height * scale));
      const canvas = document.createElement('canvas');
      canvas.width = targetW;
      canvas.height = targetH;
      const ctx = canvas.getContext('2d');
      if (!ctx) {
        resolve(rawDataUrl);
        return;
      }
      ctx.drawImage(img, 0, 0, targetW, targetH);
      resolve(canvas.toDataURL('image/jpeg', 0.84));
    };
    img.onerror = () => resolve(rawDataUrl);
    img.src = rawDataUrl;
  });
}

export function PatientPhotoAvatar({
  patient,
  sizeClass = 'w-14 h-14',
}: {
  patient: FamilyPatient;
  sizeClass?: string;
}) {
  if (patient.photoDataUrl) {
    return (
      <img
        src={patient.photoDataUrl}
        alt={patient.fullName}
        className={`${sizeClass} rounded-full object-cover border-2 border-blue-300 bg-white`}
      />
    );
  }
  return (
    <svg
      viewBox="0 0 80 80"
      aria-label={patient.fullName}
      className={`${sizeClass} rounded-full border-2 border-blue-300 bg-blue-50`}
    >
      <rect width="80" height="80" fill="#DBEAFE" />
      <circle cx="40" cy="70" r="26" fill="#2563EB" />
      <circle cx="40" cy="34" r="18" fill="#FDE6C4" />
      <path d="M22 30 Q40 12 58 30 Q54 20 40 20 Q26 20 22 30 Z" fill="#CBD5E1" />
      <circle cx="33" cy="34" r="4.5" fill="none" stroke="#475569" strokeWidth="1.8" />
      <circle cx="47" cy="34" r="4.5" fill="none" stroke="#475569" strokeWidth="1.8" />
      <line x1="37.5" y1="34" x2="42.5" y2="34" stroke="#475569" strokeWidth="1.8" />
      <circle cx="33" cy="34" r="1.4" fill="#1E293B" />
      <circle cx="47" cy="34" r="1.4" fill="#1E293B" />
      <path
        d="M34 42 Q40 47 46 42"
        fill="none"
        stroke="#9A3412"
        strokeWidth="2"
        strokeLinecap="round"
      />
    </svg>
  );
}

export function MedicinePhoto({
  schedule,
  boxWord,
  hideMedicineName = false,
  className = '',
}: {
  schedule: MedicationSchedule;
  boxWord: string;
  hideMedicineName?: boolean;
  className?: string;
}) {
  const box = COMPARTMENTS.find((c) => c.code === schedule.compartment)!;
  const src =
    schedule.medicinePhotoUrl ??
    buildMedicinePhotoSvg(
      schedule.medicineName,
      schedule.dosage,
      schedule.visualStyle,
      hideMedicineName
    );

  return (
    <div
      className={`relative rounded-2xl overflow-hidden border-2 border-slate-200 bg-white ${className}`}
    >
      <img
        src={src}
        alt={hideMedicineName ? schedule.dosage : schedule.medicineName}
        className="w-full h-full object-cover"
      />
      <span
        className={`absolute top-1.5 right-1.5 px-2 py-0.5 rounded-lg border text-[11px] font-bold shadow-sm ${box.badgeClass}`}
      >
        {boxWord} {box.code}
      </span>
    </div>
  );
}

export function TimeOfDayPicture({
  code,
  className = '',
}: {
  code: BoxCompartment;
  className?: string;
}) {
  if (code === 'A') {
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

export function FoodTimingPicture({
  instruction,
  className = '',
}: {
  instruction: FoodInstruction;
  className?: string;
}) {
  const accent =
    instruction === 'Before Food' || instruction === 'Empty Stomach'
      ? '#D97706'
      : instruction === 'Custom Doctor Instructions'
        ? '#4F46E5'
        : instruction === 'No Food Restriction'
          ? '#1D4ED8'
          : '#15803D';
  const bg =
    instruction === 'Before Food' || instruction === 'Empty Stomach'
      ? '#FEF3C7'
      : instruction === 'Custom Doctor Instructions'
        ? '#EEF2FF'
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

export function FoodBadge({
  instruction,
  label,
}: {
  instruction: FoodInstruction;
  label: string;
}) {
  const palette =
    instruction === 'Before Food' || instruction === 'Empty Stomach'
      ? 'bg-amber-100 text-amber-900'
      : instruction === 'Custom Doctor Instructions'
        ? 'bg-indigo-100 text-indigo-900'
        : instruction === 'No Food Restriction'
          ? 'bg-blue-100 text-blue-900'
          : 'bg-emerald-100 text-emerald-900';

  return (
    <span
      className={`inline-flex items-center gap-1.5 px-2.5 py-1 rounded-lg text-xs font-bold ${palette}`}
    >
      <Utensils className="w-3.5 h-3.5 shrink-0" />
      <span className="truncate max-w-[210px]">{label}</span>
    </span>
  );
}

export function StatusBadge({
  status,
  label,
}: {
  status: MedicationSchedule['status'];
  label: string;
}) {
  const color =
    status === 'Taken'
      ? 'bg-emerald-100 text-emerald-900'
      : status === 'Remind Later'
        ? 'bg-amber-100 text-amber-900'
        : status === 'Help Requested' || status === 'Missed'
          ? 'bg-rose-100 text-rose-900'
          : 'bg-blue-100 text-blue-900';

  return (
    <span className={`px-2.5 py-1 rounded-lg text-xs font-bold shrink-0 ${color}`}>{label}</span>
  );
}

export function SettingRow({
  title,
  subtitle,
  enabled,
  onLabel,
  offLabel,
  onToggle,
}: {
  title: string;
  subtitle: string;
  enabled: boolean;
  onLabel: string;
  offLabel: string;
  onToggle: () => void;
}) {
  return (
    <div className="flex items-center justify-between gap-3">
      <div className="min-w-0">
        <div className="text-sm font-bold text-slate-900">{title}</div>
        <div className="text-xs text-slate-600">{subtitle}</div>
      </div>
      <button
        type="button"
        onClick={onToggle}
        className={`min-h-[44px] px-4 rounded-xl text-xs font-bold cursor-pointer shrink-0 whitespace-nowrap ${
          enabled ? 'bg-blue-700 text-white' : 'bg-slate-200 text-slate-700'
        }`}
      >
        {enabled ? onLabel : offLabel}
      </button>
    </div>
  );
}

export function DiceAcknowledgementCard({ diceLogoAlt }: { diceLogoAlt: string }) {
  return (
    <div className="w-full @container bg-white border border-blue-200 rounded-2xl p-4 shadow-xs">
      <div className="flex flex-col items-center gap-3">
        <div className="w-full flex items-center justify-between px-2 gap-3">
          <div className="relative w-16 @[290px]:w-[72px] aspect-square shrink-0 flex items-center justify-center">
            <img
              src="/assets/aistudio/image_b97c0243.png"
              alt={diceLogoAlt}
              className="w-full h-full object-contain"
            />
          </div>
          <div className="relative w-16 @[290px]:w-[72px] aspect-square shrink-0">
            <img
              src="/assets/aistudio/kuppam-engineering-college-logo_596d152c.png"
              alt="Kuppam Engineering College Logo"
              className="absolute top-[1.2%] left-1/2 -translate-x-1/2 h-[107%] w-auto max-w-none object-contain pointer-events-none select-none"
            />
          </div>
        </div>
        <div className="relative z-10 w-full min-w-0 flex flex-col items-center text-center gap-2">
          <p className="text-[13px] @[310px]:text-sm font-semibold text-slate-900 leading-snug">
            Developed under DICE Program
          </p>
          <div className="flex flex-col items-center">
            <p className="text-[12.5px] @[310px]:text-[13px] font-normal text-slate-800 leading-snug">
              By
            </p>
            <p className="text-[12.5px] @[310px]:text-[13px] font-normal text-slate-800 leading-snug">
              ZPHS Vijalapuram – PMSHRI School
            </p>
          </div>
          <p className="text-[12px] @[310px]:text-[13px] font-normal text-slate-700 leading-snug">
            Under the Mentorship of
          </p>
          <p className="text-[12.5px] @[310px]:text-[13px] font-bold text-slate-900 leading-snug">
            Kuppam Engineering College
          </p>
        </div>
      </div>
    </div>
  );
}

