import React, { useRef, useState } from 'react';
import { Camera, CheckCircle2, ImagePlus, ShieldAlert } from 'lucide-react';
import { calculateAgeFromDob, isValidDob } from '../data/doseProgress';
import {
  BLOOD_GROUPS,
  BloodGroup,
  FamilyPatient,
  Gender,
  LANGUAGE_OPTIONS,
  VoiceLanguage,
} from '../data/medicarePreviewData';
import { AppStrings, formatBloodGroupDisplay } from '../data/translations';
import { RecoveryCodeModal } from './PinGateModal';
import { DiceAcknowledgementCard, resizeImageToDataUrl } from './VisualPrimitives';

export function OnboardingWizard({
  t,
  language,
  onSelectLanguage,
  onCompleteOnboarding,
  onFinished,
}: {
  t: AppStrings;
  language: VoiceLanguage;
  onSelectLanguage: (lang: VoiceLanguage) => void;
  onCompleteOnboarding: (params: {
    language: VoiceLanguage;
    pin: string;
    securityQuestionIndex: number;
    securityAnswer: string;
    firstPatient: Omit<FamilyPatient, 'id' | 'age' | 'createdAtMs'>;
  }) => Promise<string | null>;
  onFinished: () => void;
}) {
  const [step, setStep] = useState<0 | 1 | 2 | 3>(0);
  const [pin, setPin] = useState('');
  const [confirmPin, setConfirmPin] = useState('');
  const [questionIndex, setQuestionIndex] = useState(0);
  const [answer, setAnswer] = useState('');

  const [fullName, setFullName] = useState('');
  const [dateOfBirth, setDateOfBirth] = useState('');
  const [gender, setGender] = useState<Gender>('Other');
  const [bloodGroup, setBloodGroup] = useState<BloodGroup>('');
  const [emergencyContactName, setEmergencyContactName] = useState('');
  const [emergencyContactPhone, setEmergencyContactPhone] = useState('');
  const [photoDataUrl, setPhotoDataUrl] = useState<string | undefined>(undefined);

  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const [recoveryCode, setRecoveryCode] = useState<string | null>(null);

  const cameraRef = useRef<HTMLInputElement>(null);
  const galleryRef = useRef<HTMLInputElement>(null);

  const handlePhotoFile = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const resized = await resizeImageToDataUrl(file, 320);
    if (resized) setPhotoDataUrl(resized);
    e.target.value = '';
  };

  const dobValid = isValidDob(dateOfBirth);
  const previewAge = dobValid ? calculateAgeFromDob(dateOfBirth) : 0;

  const handleFinish = async () => {
    setError(null);
    if (!fullName.trim()) {
      setError(t.toastEnterPatientName);
      return;
    }
    if (!isValidDob(dateOfBirth)) {
      setError(t.toastInvalidDob);
      return;
    }
    setBusy(true);
    try {
      const code = await onCompleteOnboarding({
        language,
        pin,
        securityQuestionIndex: questionIndex,
        securityAnswer: answer,
        firstPatient: {
          fullName: fullName.trim(),
          dateOfBirth: dateOfBirth.trim(),
          gender,
          bloodGroup,
          emergencyContactName: emergencyContactName.trim(),
          emergencyContactPhone: emergencyContactPhone.trim(),
          preferredLanguage: language,
          photoDataUrl,
        },
      });
      if (code) {
        setRecoveryCode(code);
      } else {
        setError(t.pinTooShortError);
      }
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="flex-1 overflow-y-auto bg-[#F5F9FF] p-5 space-y-4">
      {/* Progress indicator */}
      <div className="grid grid-cols-4 gap-1.5">
        {[0, 1, 2, 3].map((idx) => (
          <div
            key={idx}
            className={`h-1.5 rounded-full ${idx <= step ? 'bg-blue-700' : 'bg-blue-100'}`}
          />
        ))}
      </div>

      {step === 0 && (
        <div className="flex flex-col items-center text-center space-y-4 pt-6">
          <div className="w-24 h-24 rounded-3xl bg-white border border-blue-200 flex items-center justify-center p-2.5 shadow-sm">
            <img
              src="/assets/aistudio/image_c6d79474.png"
              alt={t.appName}
              className="w-full h-full object-contain"
            />
          </div>
          <h2 className="text-2xl font-bold text-blue-950">{t.onboardingWelcomeTitle}</h2>
          <p className="text-sm text-slate-600 leading-relaxed max-w-xs">
            {t.onboardingWelcomeSubtitle}
          </p>
          <button
            type="button"
            onClick={() => {
              setStep(1);
              setError(null);
            }}
            className="w-full min-h-[50px] bg-blue-700 hover:bg-blue-800 text-white rounded-2xl text-sm font-bold cursor-pointer"
          >
            {t.onboardingBtnGetStarted}
          </button>
          <div className="w-full pt-4">
            <DiceAcknowledgementCard diceLogoAlt={t.diceLogoAlt} />
          </div>
        </div>
      )}

      {step === 1 && (
        <div className="space-y-3">
          <h2 className="text-xl font-bold text-slate-900">{t.onboardingStepLanguageTitle}</h2>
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
                      : 'bg-white border-slate-200 text-slate-900 hover:border-blue-300'
                  }`}
                >
                  <div>
                    <div className="text-lg font-bold">{opt.nativeName}</div>
                    <div className="text-xs text-slate-500">{opt.englishName}</div>
                  </div>
                  {selected && <CheckCircle2 className="w-6 h-6 text-blue-700 shrink-0" />}
                </button>
              );
            })}
          </div>
          <div className="grid grid-cols-2 gap-2.5 pt-2">
            <button
              type="button"
              onClick={() => setStep(0)}
              className="min-h-[46px] rounded-xl border border-slate-300 bg-white text-slate-700 text-sm font-bold cursor-pointer"
            >
              {t.onboardingBtnBack}
            </button>
            <button
              type="button"
              onClick={() => {
                setStep(2);
                setError(null);
              }}
              className="min-h-[46px] rounded-xl bg-blue-700 hover:bg-blue-800 text-white text-sm font-bold cursor-pointer"
            >
              {t.btnContinue}
            </button>
          </div>
        </div>
      )}

      {step === 2 && (
        <div className="space-y-3">
          <div>
            <h2 className="text-xl font-bold text-slate-900">{t.onboardingStepPinTitle}</h2>
            <p className="text-xs text-slate-600 mt-1">{t.onboardingStepPinSubtitle}</p>
          </div>
          <div className="bg-white rounded-2xl border border-slate-200 p-4 space-y-3">
            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">{t.newPinLabel}</label>
              <input
                type="password"
                inputMode="numeric"
                maxLength={8}
                value={pin}
                onChange={(e) => {
                  setPin(e.target.value.replace(/\D/g, ''));
                  setError(null);
                }}
                placeholder="4–8 digits"
                className="w-full min-h-[44px] px-3 rounded-xl border border-slate-300 focus:border-blue-600 outline-none text-base tracking-widest font-bold"
              />
            </div>
            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">
                {t.confirmPinLabel}
              </label>
              <input
                type="password"
                inputMode="numeric"
                maxLength={8}
                value={confirmPin}
                onChange={(e) => {
                  setConfirmPin(e.target.value.replace(/\D/g, ''));
                  setError(null);
                }}
                placeholder="Re-enter PIN"
                className="w-full min-h-[44px] px-3 rounded-xl border border-slate-300 focus:border-blue-600 outline-none text-base tracking-widest font-bold"
              />
            </div>
            <div className="space-y-1.5">
              <label className="block text-xs font-bold text-slate-700">
                {t.securityQuestionLabel}
              </label>
              <div className="space-y-1.5">
                {t.securityQuestions.map((q, idx) => (
                  <button
                    key={q}
                    type="button"
                    onClick={() => setQuestionIndex(idx)}
                    className={`w-full text-left px-3 py-2 rounded-xl border text-xs font-semibold cursor-pointer ${
                      questionIndex === idx
                        ? 'bg-blue-50 border-blue-600 text-blue-900'
                        : 'bg-slate-50 border-slate-200 text-slate-700'
                    }`}
                  >
                    {q}
                  </button>
                ))}
              </div>
            </div>
            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">
                {t.securityAnswerLabel}
              </label>
              <input
                type="text"
                value={answer}
                onChange={(e) => {
                  setAnswer(e.target.value);
                  setError(null);
                }}
                className="w-full min-h-[42px] px-3 rounded-xl border border-slate-300 focus:border-blue-600 outline-none text-sm"
              />
            </div>
            {error && (
              <div className="flex items-center gap-2 text-xs font-semibold text-rose-700 bg-rose-50 border border-rose-200 rounded-xl p-2.5">
                <ShieldAlert className="w-4 h-4 shrink-0" />
                <span>{error}</span>
              </div>
            )}
          </div>
          <div className="grid grid-cols-2 gap-2.5">
            <button
              type="button"
              onClick={() => {
                setStep(1);
                setError(null);
              }}
              className="min-h-[46px] rounded-xl border border-slate-300 bg-white text-slate-700 text-sm font-bold cursor-pointer"
            >
              {t.onboardingBtnBack}
            </button>
            <button
              type="button"
              onClick={() => {
                if (pin.length < 4) setError(t.pinTooShortError);
                else if (pin !== confirmPin) setError(t.pinMismatchError);
                else if (answer.trim().length < 2) setError(t.pinResetFailedError);
                else {
                  setError(null);
                  setStep(3);
                }
              }}
              className="min-h-[46px] rounded-xl bg-blue-700 hover:bg-blue-800 text-white text-sm font-bold cursor-pointer"
            >
              {t.btnContinue}
            </button>
          </div>
        </div>
      )}

      {step === 3 && (
        <div className="space-y-3">
          <div>
            <h2 className="text-xl font-bold text-slate-900">{t.onboardingStepPatientTitle}</h2>
            <p className="text-xs text-slate-600 mt-1">{t.onboardingStepPatientSubtitle}</p>
          </div>
          <div className="bg-white rounded-2xl border border-slate-200 p-4 space-y-3">
            {/* Photo picker */}
            <div className="flex items-center gap-3">
              {photoDataUrl ? (
                <img
                  src={photoDataUrl}
                  alt={fullName || t.appName}
                  className="w-16 h-16 rounded-full object-cover border-2 border-blue-300 shrink-0"
                />
              ) : (
                <div className="w-16 h-16 rounded-full bg-blue-100 border-2 border-blue-300 flex items-center justify-center text-blue-800 font-bold text-lg shrink-0">
                  {fullName.trim() ? fullName.trim()[0].toUpperCase() : 'P'}
                </div>
              )}
              <div className="flex-1 space-y-1.5">
                <div className="text-xs font-bold text-slate-700">{t.patientPhotoSectionTitle}</div>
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
                <input
                  ref={cameraRef}
                  type="file"
                  accept="image/*"
                  capture="user"
                  onChange={handlePhotoFile}
                  className="hidden"
                />
                <input
                  ref={galleryRef}
                  type="file"
                  accept="image/*"
                  onChange={handlePhotoFile}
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
                className="w-full min-h-[42px] px-3 rounded-xl border border-slate-300 focus:border-blue-600 outline-none text-sm"
              />
            </div>

            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">
                {t.patientDobLabel}
              </label>
              <input
                type="date"
                value={dateOfBirth}
                max={new Date().toISOString().slice(0, 10)}
                onChange={(e) => {
                  setDateOfBirth(e.target.value);
                  setError(null);
                }}
                className="w-full min-h-[42px] px-3 rounded-xl border border-slate-300 focus:border-blue-600 outline-none text-sm"
              />
              {dobValid && (
                <span className="inline-block mt-1.5 px-2.5 py-0.5 rounded-lg bg-blue-50 text-blue-800 text-xs font-bold">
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
                    className={`min-h-[38px] rounded-xl border text-xs font-bold cursor-pointer ${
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
              <div className="flex flex-wrap gap-1.5">
                {(['', ...BLOOD_GROUPS] as BloodGroup[]).map((bg) => (
                  <button
                    key={bg || 'NONE'}
                    type="button"
                    onClick={() => setBloodGroup(bg)}
                    className={`px-2.5 py-1.5 rounded-lg border text-xs font-bold cursor-pointer ${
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

            <div className="grid grid-cols-1 gap-2.5">
              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">
                  {t.emergencyContactNameLabel}
                </label>
                <input
                  type="text"
                  value={emergencyContactName}
                  onChange={(e) => setEmergencyContactName(e.target.value)}
                  className="w-full min-h-[42px] px-3 rounded-xl border border-slate-300 focus:border-blue-600 outline-none text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">
                  {t.emergencyContactPhoneLabel}
                </label>
                <input
                  type="tel"
                  value={emergencyContactPhone}
                  onChange={(e) => setEmergencyContactPhone(e.target.value)}
                  className="w-full min-h-[42px] px-3 rounded-xl border border-slate-300 focus:border-blue-600 outline-none text-sm"
                />
              </div>
            </div>

            {error && (
              <div className="flex items-center gap-2 text-xs font-semibold text-rose-700 bg-rose-50 border border-rose-200 rounded-xl p-2.5">
                <ShieldAlert className="w-4 h-4 shrink-0" />
                <span>{error}</span>
              </div>
            )}
          </div>

          <div className="grid grid-cols-2 gap-2.5">
            <button
              type="button"
              onClick={() => {
                setStep(2);
                setError(null);
              }}
              className="min-h-[46px] rounded-xl border border-slate-300 bg-white text-slate-700 text-sm font-bold cursor-pointer"
            >
              {t.onboardingBtnBack}
            </button>
            <button
              type="button"
              disabled={busy}
              onClick={handleFinish}
              className="min-h-[46px] rounded-xl bg-blue-700 hover:bg-blue-800 disabled:opacity-60 text-white text-xs font-bold cursor-pointer"
            >
              {t.onboardingBtnFinish}
            </button>
          </div>
        </div>
      )}

      {recoveryCode && (
        <RecoveryCodeModal
          t={t}
          recoveryCode={recoveryCode}
          onDismiss={() => {
            setRecoveryCode(null);
            onFinished();
          }}
        />
      )}
    </div>
  );
}
