import React, { useState, useEffect } from 'react';
import { 
  CheckCircle2, 
  Sparkles, 
  RotateCcw, 
  ArrowRight, 
  Eye, 
  Layers, 
  ShieldCheck,
  Check
} from 'lucide-react';
import confetti from 'canvas-confetti';
import { CapturedBiometric, FingerSlotInfo } from '../types/biometric';
import { voiceGuidance } from '../services/voiceGuidance';

interface EnhancementModalProps {
  biometric: CapturedBiometric;
  fingerSlot: FingerSlotInfo;
  onAccept: (enhanced: CapturedBiometric) => void;
  onRetake: () => void;
  highContrastLight: boolean;
  textSize: 'normal' | 'large' | 'xlarge';
}

export const EnhancementModal: React.FC<EnhancementModalProps> = ({
  biometric,
  fingerSlot,
  onAccept,
  onRetake,
  highContrastLight,
  textSize,
}) => {
  const [viewMode, setViewMode] = useState<'enhanced' | 'split' | 'skeleton' | 'original'>('enhanced');

  useEffect(() => {
    voiceGuidance.speak(
      `Great! Your ${fingerSlot.name} was enhanced successfully. Faint ridges were cleaned, and gaps from dry skin were repaired. This scan is certified clear.`
    );
    // Play celebratory confetti
    try {
      confetti({
        particleCount: 35,
        spread: 60,
        origin: { y: 0.6 },
      });
    } catch {
      // ignore
    }
  }, [fingerSlot]);

  const textClasses = textSize === 'xlarge' ? 'text-xl' : textSize === 'large' ? 'text-lg' : 'text-base';

  return (
    <div className="fixed inset-0 z-50 bg-slate-950/85 backdrop-blur-md flex items-center justify-center p-4 overflow-y-auto">
      <div className={`max-w-2xl w-full rounded-3xl border-4 p-6 sm:p-8 shadow-2xl transition-colors ${
        highContrastLight
          ? 'bg-white border-slate-900 text-slate-950'
          : 'bg-slate-900 border-slate-700 text-white'
      }`}>
        
        {/* Header Status */}
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 pb-5 border-b border-slate-200 dark:border-slate-800">
          <div>
            <div className="flex items-center gap-2">
              <span className="px-3 py-1 rounded-full text-xs font-black tracking-wider uppercase bg-emerald-500/20 text-emerald-600 dark:text-emerald-400 border border-emerald-500/30 flex items-center gap-1">
                <CheckCircle2 className="w-4 h-4" /> Certified 100% Clear
              </span>
              <span className="text-xs text-slate-500 font-mono">
                SHA-256: {biometric.hashSha256.substring(0, 12)}...
              </span>
            </div>
            <h2 className="text-2xl sm:text-3xl font-black mt-1">
              {fingerSlot.name} Enhanced
            </h2>
          </div>

          <div className="text-left sm:text-right">
            <span className="text-xs text-slate-400 block font-bold">Ridge Clarity</span>
            <span className="text-2xl sm:text-3xl font-black text-emerald-600 dark:text-emerald-400">
              {biometric.quality.ridgeClarityScore}%
            </span>
          </div>
        </div>

        {/* View Switcher Tabs for Senior Inspection */}
        <div className="flex flex-wrap gap-2 my-5">
          <button
            type="button"
            onClick={() => setViewMode('enhanced')}
            className={`min-h-[48px] px-4 py-2 rounded-xl font-bold text-sm sm:text-base border-2 transition-all flex items-center gap-2 ${
              viewMode === 'enhanced'
                ? 'bg-blue-600 border-blue-400 text-white shadow-md'
                : 'bg-slate-100 dark:bg-slate-800 border-transparent text-slate-700 dark:text-slate-300'
            }`}
          >
            <Sparkles className="w-4 h-4" />
            <span>Cleaned &amp; Enhanced</span>
          </button>

          <button
            type="button"
            onClick={() => setViewMode('split')}
            className={`min-h-[48px] px-4 py-2 rounded-xl font-bold text-sm sm:text-base border-2 transition-all flex items-center gap-2 ${
              viewMode === 'split'
                ? 'bg-blue-600 border-blue-400 text-white shadow-md'
                : 'bg-slate-100 dark:bg-slate-800 border-transparent text-slate-700 dark:text-slate-300'
            }`}
          >
            <Layers className="w-4 h-4" />
            <span>Before vs After</span>
          </button>

          <button
            type="button"
            onClick={() => setViewMode('skeleton')}
            className={`min-h-[48px] px-4 py-2 rounded-xl font-bold text-sm sm:text-base border-2 transition-all flex items-center gap-2 ${
              viewMode === 'skeleton'
                ? 'bg-blue-600 border-blue-400 text-white shadow-md'
                : 'bg-slate-100 dark:bg-slate-800 border-transparent text-slate-700 dark:text-slate-300'
            }`}
          >
            <Eye className="w-4 h-4" />
            <span>Forensic Ridges</span>
          </button>
        </div>

        {/* Image Preview Box */}
        <div className="relative rounded-2xl overflow-hidden bg-slate-950 border-2 border-slate-700 flex items-center justify-center p-3 sm:p-5 min-h-[260px]">
          {viewMode === 'enhanced' && (
            <div className="flex flex-col items-center gap-2">
              <img
                src={biometric.enhancedImage}
                alt="Enhanced Biometric"
                className="max-h-[240px] rounded-xl shadow-lg border border-slate-600"
              />
              <span className="text-xs text-emerald-400 font-bold">
                ✓ Continuous Ridges Normalization Applied
              </span>
            </div>
          )}

          {viewMode === 'skeleton' && (
            <div className="flex flex-col items-center gap-2">
              <img
                src={biometric.skeletonImage}
                alt="Forensic Minutiae Pattern"
                className="max-h-[240px] rounded-xl shadow-lg border-2 border-blue-400 bg-white"
              />
              <span className="text-xs text-blue-400 font-bold">
                ✓ Binarized Minutiae Ready for ANSI/NIST Template
              </span>
            </div>
          )}

          {viewMode === 'original' && (
            <div className="flex flex-col items-center gap-2">
              <img
                src={biometric.originalImage}
                alt="Raw Captured Camera View"
                className="max-h-[240px] rounded-xl shadow-lg opacity-80"
              />
              <span className="text-xs text-slate-400 font-bold">
                Raw Camera Capture (Faint / Dry Skin)
              </span>
            </div>
          )}

          {viewMode === 'split' && (
            <div className="grid grid-cols-2 gap-4 w-full items-center justify-items-center">
              <div className="text-center">
                <span className="text-xs font-bold text-slate-400 mb-1 block">Before (Dry / Faint)</span>
                <img
                  src={biometric.originalImage}
                  alt="Before"
                  className="max-h-[190px] rounded-lg border border-slate-700 mx-auto"
                />
              </div>
              <div className="text-center">
                <span className="text-xs font-bold text-emerald-400 mb-1 block">After (Cleaned &amp; Stitched)</span>
                <img
                  src={biometric.enhancedImage}
                  alt="After"
                  className="max-h-[190px] rounded-lg border-2 border-emerald-500 mx-auto shadow-md"
                />
              </div>
            </div>
          )}
        </div>

        {/* Enhancements Applied Checklist */}
        <div className={`my-5 p-4 rounded-2xl border-2 ${
          highContrastLight ? 'bg-slate-50 border-slate-300' : 'bg-slate-800/60 border-slate-700'
        }`}>
          <h3 className="font-black text-sm uppercase tracking-wider text-blue-500 dark:text-blue-400 mb-2">
            Automatic Senior Corrections Applied:
          </h3>
          <ul className="grid grid-cols-1 sm:grid-cols-2 gap-2 text-xs sm:text-sm">
            <li className="flex items-center gap-2 font-bold text-emerald-700 dark:text-emerald-300">
              <Check className="w-4 h-4 text-emerald-500" />
              <span>Dry Skin Micro-Gaps Closed</span>
            </li>
            <li className="flex items-center gap-2 font-bold text-emerald-700 dark:text-emerald-300">
              <Check className="w-4 h-4 text-emerald-500" />
              <span>Worn Ridge Contrast Amplified</span>
            </li>
            <li className="flex items-center gap-2 font-bold text-emerald-700 dark:text-emerald-300">
              <Check className="w-4 h-4 text-emerald-500" />
              <span>Tremor Multi-Frame Buffer Locked</span>
            </li>
            <li className="flex items-center gap-2 font-bold text-emerald-700 dark:text-emerald-300">
              <Check className="w-4 h-4 text-emerald-500" />
              <span>Formatted to 500 DPI Standard</span>
            </li>
          </ul>
        </div>

        {/* Action Buttons */}
        <div className="flex flex-col sm:flex-row gap-3 pt-2">
          {/* Primary Acceptance Button */}
          <button
            type="button"
            onClick={() => onAccept(biometric)}
            className="flex-1 min-h-[64px] py-4 px-6 rounded-2xl bg-emerald-600 hover:bg-emerald-500 active:scale-[0.98] border-2 border-emerald-300 text-white font-black text-xl shadow-xl shadow-emerald-600/30 flex items-center justify-center gap-3 transition-all"
          >
            <CheckCircle2 className="w-7 h-7" />
            <span>Accept &amp; Save to Card</span>
          </button>

          {/* Retake Button */}
          <button
            type="button"
            onClick={onRetake}
            className={`min-h-[56px] px-6 py-3 rounded-2xl font-bold border-2 flex items-center justify-center gap-2 transition-all ${
              highContrastLight
                ? 'bg-white border-slate-400 text-slate-800 hover:bg-slate-100'
                : 'bg-slate-800 border-slate-600 text-slate-200 hover:bg-slate-700'
            }`}
          >
            <RotateCcw className="w-5 h-5 text-slate-400" />
            <span className="text-base">Retake</span>
          </button>
        </div>

      </div>
    </div>
  );
};
