import React, { useState } from 'react';
import { Download, Smartphone, X } from 'lucide-react';
import { useOnlineStatus, usePWAInstall } from '../hooks/usePWAInstall';

export const PWAInstallButton: React.FC<{ compact?: boolean }> = ({ compact = false }) => {
  const { isInstallable, isInstalled, isIOS, install } = usePWAInstall();
  const [showGuideModal, setShowGuideModal] = useState(false);

  if (isInstalled) {
    return null;
  }

  const handleClick = async () => {
    if (isInstallable) {
      await install();
      return;
    }
    setShowGuideModal(true);
  };

  return (
    <>
      <button
        type="button"
        onClick={handleClick}
        className={
          compact
            ? 'inline-flex items-center gap-1.5 px-3 py-2 text-xs font-semibold text-blue-900 bg-blue-50 hover:bg-blue-100 border border-blue-200 rounded-lg transition-colors whitespace-nowrap shrink-0 cursor-pointer'
            : 'w-full py-2.5 px-4 bg-blue-700 hover:bg-blue-800 text-white text-xs font-bold rounded-xl inline-flex items-center justify-center gap-2 transition-colors cursor-pointer'
        }
      >
        <Download className="w-4 h-4 shrink-0" />
        <span>{isInstallable ? 'Install Android App' : 'Get Android App'}</span>
      </button>

      {showGuideModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4">
          <div className="w-full max-w-md rounded-2xl bg-white border border-blue-200 p-5 shadow-xl space-y-4">
            <div className="flex items-start justify-between gap-3">
              <div className="flex items-center gap-2.5">
                <div className="w-10 h-10 rounded-xl bg-blue-50 border border-blue-100 flex items-center justify-center text-blue-700">
                  <Smartphone className="w-5 h-5" />
                </div>
                <div>
                  <h3 className="text-base font-bold text-slate-900">Get MediMitra on Android</h3>
                  <p className="text-xs text-slate-600">Install on phone or build native APK</p>
                </div>
              </div>
              <button
                type="button"
                onClick={() => setShowGuideModal(false)}
                aria-label="Close"
                className="w-8 h-8 rounded-lg hover:bg-slate-100 flex items-center justify-center text-slate-500 cursor-pointer"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            {isIOS ? (
              <div className="rounded-xl bg-blue-50 border border-blue-100 p-3.5 text-xs text-slate-700 space-y-1.5 leading-relaxed">
                <div className="font-bold text-blue-900">Install on iPhone / iPad</div>
                <p>1. Open the app URL directly in Safari (outside the preview frame).</p>
                <p>
                  2. Tap <strong>Share</strong> and choose <strong>Add to Home Screen</strong>.
                </p>
              </div>
            ) : (
              <div className="space-y-3">
                <div className="rounded-xl bg-blue-50 border border-blue-100 p-3.5 text-xs text-slate-700 space-y-1.5 leading-relaxed">
                  <div className="font-bold text-blue-900">
                    Option 1: Install Instantly on Android Phone
                  </div>
                  <p>1. Open the app link in Google Chrome on your Android phone.</p>
                  <p>
                    2. Tap Chrome menu (<strong>⋮</strong>) and tap{' '}
                    <strong>Install app</strong> / <strong>Add to Home screen</strong>.
                  </p>
                </div>

                <div className="rounded-xl bg-slate-50 border border-slate-200 p-3.5 text-xs text-slate-700 space-y-1.5 leading-relaxed">
                  <div className="font-bold text-slate-900">
                    Option 2: Build Native Android APK (Kotlin + Jetpack Compose)
                  </div>
                  <p>
                    This project includes the full Android Studio codebase in{' '}
                    <code className="px-1 py-0.5 bg-white border border-slate-200 rounded text-[11px]">
                      app/
                    </code>{' '}
                    with offline alarms and Android TTS voice reminders.
                  </p>
                  <p>
                    Open the project folder in <strong>Android Studio</strong> and run{' '}
                    <strong>Build &gt; Build APK(s)</strong>, or push to GitHub to run the included{' '}
                    <strong>Build Android APK</strong> workflow.
                  </p>
                </div>
              </div>
            )}

            <button
              type="button"
              onClick={() => setShowGuideModal(false)}
              className="w-full py-2.5 rounded-xl bg-blue-700 hover:bg-blue-800 text-white text-sm font-bold cursor-pointer"
            >
              Got It
            </button>
          </div>
        </div>
      )}
    </>
  );
};

export const OfflineIndicator: React.FC<{ label?: string }> = ({
  label = 'Offline Mode — Cached app data active',
}) => {
  const isOnline = useOnlineStatus();

  if (isOnline) return null;

  return (
    <div className="fixed bottom-4 left-4 z-50 flex items-center gap-2 rounded-lg bg-amber-600 px-3 py-1.5 text-xs font-semibold text-white shadow-lg">
      <span className="h-2 w-2 rounded-full bg-white animate-pulse" />
      {label}
    </div>
  );
};
