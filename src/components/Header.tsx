import React from 'react';
import { Volume2, VolumeX, HelpCircle, ShieldCheck, Sun, Moon, Type } from 'lucide-react';
import { voiceGuidance } from '../services/voiceGuidance';

interface HeaderProps {
  voiceEnabled: boolean;
  onToggleVoice: (enabled: boolean) => void;
  isSpeaking: boolean;
  highContrastLight: boolean;
  onToggleContrast: () => void;
  textSize: 'normal' | 'large' | 'xlarge';
  onCycleTextSize: () => void;
  onOpenHelp: () => void;
}

export const Header: React.FC<HeaderProps> = ({
  voiceEnabled,
  onToggleVoice,
  isSpeaking,
  highContrastLight,
  onToggleContrast,
  textSize,
  onCycleTextSize,
  onOpenHelp,
}) => {
  return (
    <header className={`border-b-2 py-4 px-4 sm:px-8 transition-colors ${
      highContrastLight ? 'bg-white border-slate-900 text-slate-950' : 'bg-slate-950 border-slate-700 text-white'
    }`}>
      <div className="max-w-5xl mx-auto flex flex-col md:flex-row items-center justify-between gap-4">
        
        {/* Brand & Senior Assurance */}
        <div className="flex items-center gap-3">
          <div className="w-12 h-12 rounded-2xl bg-blue-600 flex items-center justify-center text-white font-bold text-2xl shadow-md border-2 border-blue-400">
            ✋
          </div>
          <div>
            <div className="flex items-center gap-2">
              <h1 className="text-2xl sm:text-3xl font-extrabold tracking-tight">
                Senior Biometric Scanner
              </h1>
              <span className="hidden sm:inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-bold bg-emerald-500/20 text-emerald-400 border border-emerald-500/30">
                <ShieldCheck className="w-3.5 h-3.5" /> 100% Private
              </span>
            </div>
            <p className={`text-sm sm:text-base font-medium ${
              highContrastLight ? 'text-slate-700' : 'text-slate-300'
            }`}>
              Gentle guidance for worn fingerprints, dry skin &amp; tremors
            </p>
          </div>
        </div>

        {/* Accessibility & Audio Controls for Seniors */}
        <div className="flex flex-wrap items-center gap-2 sm:gap-3">
          
          {/* Voice Coach Toggle */}
          <button
            type="button"
            onClick={() => onToggleVoice(!voiceEnabled)}
            className={`min-h-[48px] px-3.5 py-2 rounded-xl font-bold flex items-center gap-2 border-2 transition-all ${
              voiceEnabled
                ? 'bg-blue-600 border-blue-400 text-white shadow-lg shadow-blue-600/30'
                : highContrastLight
                ? 'bg-slate-100 border-slate-400 text-slate-700'
                : 'bg-slate-800 border-slate-600 text-slate-300'
            }`}
            aria-label={voiceEnabled ? 'Mute voice guidance' : 'Enable voice guidance'}
          >
            {voiceEnabled ? (
              <>
                <Volume2 className={`w-5 h-5 ${isSpeaking ? 'animate-bounce text-yellow-300' : ''}`} />
                <span className="text-sm sm:text-base">Voice: On</span>
                {isSpeaking && (
                  <span className="flex gap-0.5 items-end h-4 ml-1">
                    <span className="w-1 bg-yellow-300 h-2 animate-pulse"></span>
                    <span className="w-1 bg-yellow-300 h-4 animate-pulse delay-75"></span>
                    <span className="w-1 bg-yellow-300 h-3 animate-pulse delay-150"></span>
                  </span>
                )}
              </>
            ) : (
              <>
                <VolumeX className="w-5 h-5 text-slate-400" />
                <span className="text-sm sm:text-base">Voice: Off</span>
              </>
            )}
          </button>

          {/* Text Size Cycler */}
          <button
            type="button"
            onClick={onCycleTextSize}
            className={`min-h-[48px] px-3.5 py-2 rounded-xl font-bold flex items-center gap-1.5 border-2 ${
              highContrastLight
                ? 'bg-slate-100 border-slate-400 text-slate-800 hover:bg-slate-200'
                : 'bg-slate-800 border-slate-600 text-slate-200 hover:bg-slate-700'
            }`}
            title="Adjust text size for easier reading"
          >
            <Type className="w-5 h-5 text-blue-400" />
            <span className="text-sm sm:text-base">
              Text: {textSize === 'normal' ? 'Normal' : textSize === 'large' ? 'Large' : 'Huge'}
            </span>
          </button>

          {/* High Contrast Mode Toggle */}
          <button
            type="button"
            onClick={onToggleContrast}
            className={`min-h-[48px] p-2.5 rounded-xl border-2 ${
              highContrastLight
                ? 'bg-slate-900 border-slate-950 text-yellow-300 hover:bg-slate-800'
                : 'bg-slate-800 border-slate-600 text-amber-300 hover:bg-slate-700'
            }`}
            title="Toggle contrast mode"
            aria-label="Toggle contrast mode"
          >
            {highContrastLight ? <Moon className="w-5 h-5" /> : <Sun className="w-5 h-5" />}
          </button>

          {/* Help Button */}
          <button
            type="button"
            onClick={onOpenHelp}
            className={`min-h-[48px] px-3.5 py-2 rounded-xl font-bold flex items-center gap-1.5 border-2 ${
              highContrastLight
                ? 'bg-amber-100 border-amber-400 text-amber-950 hover:bg-amber-200'
                : 'bg-amber-500/20 border-amber-400/60 text-amber-300 hover:bg-amber-500/30'
            }`}
          >
            <HelpCircle className="w-5 h-5" />
            <span className="text-sm sm:text-base">Help</span>
          </button>

        </div>

      </div>
    </header>
  );
};
