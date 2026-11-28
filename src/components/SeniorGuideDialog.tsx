import React from 'react';
import { X, Volume2, ShieldCheck, HeartHandshake, Sparkles, CheckCircle2 } from 'lucide-react';
import { voiceGuidance } from '../services/voiceGuidance';

interface SeniorGuideDialogProps {
  isOpen: boolean;
  onClose: () => void;
  highContrastLight: boolean;
  textSize: 'normal' | 'large' | 'xlarge';
}

export const SeniorGuideDialog: React.FC<SeniorGuideDialogProps> = ({
  isOpen,
  onClose,
  highContrastLight,
  textSize,
}) => {
  if (!isOpen) return null;

  const handleReadGuide = () => {
    voiceGuidance.speak(
      "Here are three easy tips for comfortable scanning: First, rest your hand or wrist flat on a table to keep steady. Second, if your skin is dry, gently rub your fingertips together for a few seconds. Third, take your time. Our app automatically fixes faint lines so you will never get an error."
    );
  };

  const textClasses = textSize === 'xlarge' ? 'text-lg' : textSize === 'large' ? 'text-base' : 'text-sm';

  return (
    <div className="fixed inset-0 z-50 bg-slate-950/85 backdrop-blur-sm flex items-center justify-center p-4 overflow-y-auto">
      <div className={`max-w-xl w-full rounded-3xl border-4 p-6 sm:p-8 shadow-2xl transition-colors ${
        highContrastLight
          ? 'bg-white border-slate-900 text-slate-950'
          : 'bg-slate-900 border-slate-700 text-white'
      }`}>
        
        {/* Header */}
        <div className="flex items-center justify-between pb-4 border-b border-slate-200 dark:border-slate-800">
          <div className="flex items-center gap-2.5">
            <div className="w-10 h-10 rounded-xl bg-blue-600 text-white flex items-center justify-center">
              <HeartHandshake className="w-6 h-6" />
            </div>
            <div>
              <h2 className="text-xl sm:text-2xl font-black">
                Senior Comfort Guide
              </h2>
              <span className="text-xs text-blue-500 font-bold">
                Stress-free biometric assistance
              </span>
            </div>
          </div>

          <button
            type="button"
            onClick={onClose}
            className="p-2 rounded-xl border border-slate-600 text-slate-400 hover:text-white"
            aria-label="Close dialog"
          >
            <X className="w-6 h-6" />
          </button>
        </div>

        {/* Read Out Loud Button */}
        <button
          type="button"
          onClick={handleReadGuide}
          className="w-full my-4 min-h-[48px] px-4 py-2 rounded-xl bg-blue-600 hover:bg-blue-500 text-white font-bold flex items-center justify-center gap-2 shadow"
        >
          <Volume2 className="w-5 h-5" />
          <span>Listen to Voice Guide</span>
        </button>

        {/* 3 Comfort Steps */}
        <div className="space-y-4 my-3">
          
          <div className={`p-4 rounded-2xl border-2 flex items-start gap-3 ${
            highContrastLight ? 'bg-blue-50 border-blue-200' : 'bg-slate-800/60 border-slate-700'
          }`}>
            <div className="w-8 h-8 rounded-full bg-blue-600 text-white flex items-center justify-center font-bold text-sm shrink-0">
              1
            </div>
            <div>
              <h3 className="font-bold text-base sm:text-lg text-blue-400">
                Rest Your Hand on a Table
              </h3>
              <p className={`${textClasses} text-slate-300 mt-0.5 leading-relaxed`}>
                If your hands have slight tremors or fatigue, resting your wrist on a desk or table stabilizes the camera naturally.
              </p>
            </div>
          </div>

          <div className={`p-4 rounded-2xl border-2 flex items-start gap-3 ${
            highContrastLight ? 'bg-amber-50 border-amber-200' : 'bg-slate-800/60 border-slate-700'
          }`}>
            <div className="w-8 h-8 rounded-full bg-amber-500 text-white flex items-center justify-center font-bold text-sm shrink-0">
              2
            </div>
            <div>
              <h3 className="font-bold text-base sm:text-lg text-amber-400">
                Gentle Warmth for Dry Skin
              </h3>
              <p className={`${textClasses} text-slate-300 mt-0.5 leading-relaxed`}>
                Older skin is naturally drier. Rubbing your thumbs and fingers together for 5 seconds restores gentle natural contrast to your ridges.
              </p>
            </div>
          </div>

          <div className={`p-4 rounded-2xl border-2 flex items-start gap-3 ${
            highContrastLight ? 'bg-emerald-50 border-emerald-200' : 'bg-slate-800/60 border-slate-700'
          }`}>
            <div className="w-8 h-8 rounded-full bg-emerald-600 text-white flex items-center justify-center font-bold text-sm shrink-0">
              3
            </div>
            <div>
              <h3 className="font-bold text-base sm:text-lg text-emerald-400">
                No Errors, No Stress!
              </h3>
              <p className={`${textClasses} text-slate-300 mt-0.5 leading-relaxed`}>
                Standard scanners reject worn fingerprints. Our app specifically bridges gaps and sharpens faint lines automatically so your submission is accepted every time.
              </p>
            </div>
          </div>

        </div>

        {/* Privacy Note */}
        <div className="p-3 rounded-xl bg-slate-950 border border-slate-800 flex items-center gap-2 text-xs text-slate-400 mt-4">
          <ShieldCheck className="w-5 h-5 text-emerald-400 shrink-0" />
          <span>
            Privacy Guarantee: All biometric processing takes place 100% locally on this device. Nothing is sent to the cloud.
          </span>
        </div>

        {/* Close Button */}
        <button
          type="button"
          onClick={onClose}
          className="w-full mt-5 min-h-[52px] py-3 rounded-2xl bg-slate-800 hover:bg-slate-700 font-black text-white text-base border border-slate-600"
        >
          Got It, Let's Scan
        </button>

      </div>
    </div>
  );
};
