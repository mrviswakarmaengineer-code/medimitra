import React, { useState } from 'react';
import { KeyRound, Lock, ShieldAlert, X } from 'lucide-react';
import { AppStrings } from '../data/translations';

export function PinGateModal({
  t,
  securityQuestionIndex,
  onVerifyPin,
  onResetWithSecurityAnswer,
  onResetWithRecoveryCode,
  onUnlocked,
  onCancel,
}: {
  t: AppStrings;
  securityQuestionIndex: number;
  onVerifyPin: (pin: string) => Promise<boolean>;
  onResetWithSecurityAnswer: (answer: string, newPin: string) => Promise<boolean>;
  onResetWithRecoveryCode: (code: string, newPin: string) => Promise<boolean>;
  onUnlocked: () => void;
  onCancel: () => void;
}) {
  const [mode, setMode] = useState<'UNLOCK' | 'RESET'>('UNLOCK');
  const [recoveryTab, setRecoveryTab] = useState<'QUESTION' | 'CODE'>('QUESTION');
  const [pin, setPin] = useState('');
  const [answerOrCode, setAnswerOrCode] = useState('');
  const [newPin, setNewPin] = useState('');
  const [confirmPin, setConfirmPin] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const question = t.securityQuestions[securityQuestionIndex] ?? t.securityQuestions[0];

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setBusy(true);
    try {
      if (mode === 'UNLOCK') {
        const ok = await onVerifyPin(pin);
        if (ok) {
          onUnlocked();
        } else {
          setError(t.pinInvalidError);
        }
      } else {
        if (newPin.length < 4) {
          setError(t.pinTooShortError);
          return;
        }
        if (newPin !== confirmPin) {
          setError(t.pinMismatchError);
          return;
        }
        const ok =
          recoveryTab === 'QUESTION'
            ? await onResetWithSecurityAnswer(answerOrCode, newPin)
            : await onResetWithRecoveryCode(answerOrCode, newPin);
        if (ok) {
          onUnlocked();
        } else {
          setError(t.pinResetFailedError);
        }
      }
    } finally {
      setBusy(false);
    }
  };

  return (
    <div
      role="dialog"
      aria-modal="true"
      className="absolute inset-0 bg-slate-900/65 flex items-center justify-center p-4 z-40"
    >
      <form
        onSubmit={handleSubmit}
        className="w-full max-w-sm bg-white rounded-2xl border-2 border-blue-200 shadow-2xl p-5 space-y-4"
      >
        <div className="flex items-start justify-between gap-2">
          <div className="flex items-center gap-2.5">
            <div className="w-10 h-10 rounded-xl bg-blue-100 text-blue-800 flex items-center justify-center shrink-0">
              {mode === 'UNLOCK' ? <Lock className="w-5 h-5" /> : <KeyRound className="w-5 h-5" />}
            </div>
            <div>
              <h3 className="text-base font-bold text-slate-900">
                {mode === 'UNLOCK' ? t.unlockManagementTitle : t.resetPinTitle}
              </h3>
              <p className="text-xs text-slate-600">{t.unlockManagementSubtitle}</p>
            </div>
          </div>
          <button
            type="button"
            onClick={onCancel}
            aria-label={t.btnCancel}
            className="w-9 h-9 rounded-lg hover:bg-slate-100 text-slate-500 flex items-center justify-center cursor-pointer"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {mode === 'UNLOCK' ? (
          <div className="space-y-3">
            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">{t.pinLabel}</label>
              <input
                type="password"
                inputMode="numeric"
                autoFocus
                maxLength={8}
                value={pin}
                onChange={(e) => {
                  setPin(e.target.value.replace(/\D/g, ''));
                  setError(null);
                }}
                placeholder="••••"
                className="w-full min-h-[46px] px-3 rounded-xl border-2 border-slate-200 focus:border-blue-600 outline-none text-lg tracking-widest font-bold"
              />
            </div>
            <button
              type="button"
              onClick={() => {
                setMode('RESET');
                setError(null);
                setAnswerOrCode('');
              }}
              className="text-xs font-bold text-blue-700 hover:underline cursor-pointer"
            >
              {t.forgotPinBtn}
            </button>
          </div>
        ) : (
          <div className="space-y-3">
            <div className="grid grid-cols-2 gap-2">
              <button
                type="button"
                onClick={() => {
                  setRecoveryTab('QUESTION');
                  setAnswerOrCode('');
                  setError(null);
                }}
                className={`min-h-[38px] px-2 rounded-xl text-xs font-bold border cursor-pointer ${
                  recoveryTab === 'QUESTION'
                    ? 'bg-blue-700 text-white border-blue-700'
                    : 'bg-slate-50 text-slate-700 border-slate-200'
                }`}
              >
                {t.resetViaQuestionTab}
              </button>
              <button
                type="button"
                onClick={() => {
                  setRecoveryTab('CODE');
                  setAnswerOrCode('');
                  setError(null);
                }}
                className={`min-h-[38px] px-2 rounded-xl text-xs font-bold border cursor-pointer ${
                  recoveryTab === 'CODE'
                    ? 'bg-blue-700 text-white border-blue-700'
                    : 'bg-slate-50 text-slate-700 border-slate-200'
                }`}
              >
                {t.resetViaRecoveryCodeTab}
              </button>
            </div>

            {recoveryTab === 'QUESTION' && (
              <p className="text-xs font-semibold text-slate-800 bg-slate-50 border border-slate-200 rounded-xl p-2.5">
                {question}
              </p>
            )}

            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">
                {recoveryTab === 'QUESTION' ? t.securityAnswerLabel : t.recoveryCodeLabel}
              </label>
              <input
                type="text"
                value={answerOrCode}
                onChange={(e) => {
                  setAnswerOrCode(e.target.value);
                  setError(null);
                }}
                className="w-full min-h-[42px] px-3 rounded-xl border border-slate-300 focus:border-blue-600 outline-none text-sm"
              />
            </div>

            <div className="grid grid-cols-2 gap-2">
              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">{t.newPinLabel}</label>
                <input
                  type="password"
                  inputMode="numeric"
                  maxLength={8}
                  value={newPin}
                  onChange={(e) => {
                    setNewPin(e.target.value.replace(/\D/g, ''));
                    setError(null);
                  }}
                  className="w-full min-h-[42px] px-3 rounded-xl border border-slate-300 focus:border-blue-600 outline-none text-sm tracking-widest font-bold"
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
                  className="w-full min-h-[42px] px-3 rounded-xl border border-slate-300 focus:border-blue-600 outline-none text-sm tracking-widest font-bold"
                />
              </div>
            </div>

            <button
              type="button"
              onClick={() => {
                setMode('UNLOCK');
                setError(null);
              }}
              className="text-xs font-bold text-slate-600 hover:underline cursor-pointer"
            >
              {t.onboardingBtnBack}
            </button>
          </div>
        )}

        {error && (
          <div className="flex items-center gap-2 text-xs font-semibold text-rose-700 bg-rose-50 border border-rose-200 rounded-xl p-2.5">
            <ShieldAlert className="w-4 h-4 shrink-0" />
            <span>{error}</span>
          </div>
        )}

        <div className="grid grid-cols-2 gap-2 pt-1">
          <button
            type="button"
            onClick={onCancel}
            className="min-h-[44px] rounded-xl border border-slate-300 text-slate-700 text-xs font-bold hover:bg-slate-50 cursor-pointer"
          >
            {t.btnCancel}
          </button>
          <button
            type="submit"
            disabled={busy}
            className="min-h-[44px] rounded-xl bg-blue-700 hover:bg-blue-800 disabled:opacity-60 text-white text-xs font-bold cursor-pointer"
          >
            {mode === 'UNLOCK' ? t.unlockBtn : t.btnResetPin}
          </button>
        </div>
      </form>
    </div>
  );
}

export function RecoveryCodeModal({
  t,
  recoveryCode,
  onDismiss,
}: {
  t: AppStrings;
  recoveryCode: string;
  onDismiss: () => void;
}) {
  return (
    <div
      role="dialog"
      aria-modal="true"
      className="absolute inset-0 bg-slate-900/70 flex items-center justify-center p-4 z-50"
    >
      <div className="w-full max-w-sm bg-white rounded-2xl border-2 border-blue-200 shadow-2xl p-5 space-y-4 text-center">
        <div className="w-12 h-12 rounded-2xl bg-blue-100 text-blue-800 flex items-center justify-center mx-auto">
          <KeyRound className="w-6 h-6" />
        </div>
        <h3 className="text-lg font-bold text-slate-900">{t.recoveryCodeTitle}</h3>
        <p className="text-xs text-slate-600 leading-relaxed">{t.recoveryCodeNotice}</p>
        <div className="bg-blue-50 border-2 border-blue-300 rounded-xl py-3 px-4 font-mono text-2xl font-bold tracking-widest text-blue-900 select-all">
          {recoveryCode}
        </div>
        <button
          type="button"
          onClick={onDismiss}
          className="w-full min-h-[46px] rounded-xl bg-blue-700 hover:bg-blue-800 text-white text-sm font-bold cursor-pointer"
        >
          {t.btnContinue}
        </button>
      </div>
    </div>
  );
}
