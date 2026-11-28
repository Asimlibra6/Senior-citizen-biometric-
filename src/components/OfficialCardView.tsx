import React, { useState, useEffect, useRef } from 'react';
import { 
  Download, 
  Printer, 
  CheckCircle2, 
  ShieldCheck, 
  FileText, 
  ArrowLeft, 
  Share2, 
  Sparkles,
  Info
} from 'lucide-react';
import { SubmissionCardData, FingerSlotInfo, FingerId } from '../types/biometric';
import { SubmissionCardGenerator } from '../services/cardGenerator';
import { voiceGuidance } from '../services/voiceGuidance';

interface OfficialCardViewProps {
  cardData: SubmissionCardData;
  fingerSlots: FingerSlotInfo[];
  onSelectSlotToScan: (slot: FingerSlotInfo) => void;
  onBackToScanner: () => void;
  onUpdateCitizenInfo: (name: string, id: string, purpose: string) => void;
  highContrastLight: boolean;
  textSize: 'normal' | 'large' | 'xlarge';
}

export const OfficialCardView: React.FC<OfficialCardViewProps> = ({
  cardData,
  fingerSlots,
  onSelectSlotToScan,
  onBackToScanner,
  onUpdateCitizenInfo,
  highContrastLight,
  textSize,
}) => {
  const [renderedCardUrl, setRenderedCardUrl] = useState<string | null>(null);
  const [isGenerating, setIsGenerating] = useState<boolean>(true);
  const [copiedNotification, setCopiedNotification] = useState<boolean>(false);

  // Generate standard canvas preview
  useEffect(() => {
    let isMounted = true;
    const render = async () => {
      setIsGenerating(true);
      try {
        const canvas = await SubmissionCardGenerator.generateCardCanvas(cardData);
        if (isMounted) {
          setRenderedCardUrl(canvas.toDataURL('image/png'));
        }
      } catch (err) {
        console.error('Error rendering official card:', err);
      } finally {
        if (isMounted) setIsGenerating(false);
      }
    };
    render();
    voiceGuidance.speak(
      "Here is your official biometric card. All scans are automatically aligned and sized to standard 500 DPI. You can download or print it with one tap."
    );
    return () => {
      isMounted = false;
    };
  }, [cardData]);

  // Download official card image
  const handleDownloadImage = () => {
    if (!renderedCardUrl) return;
    const a = document.createElement('a');
    a.href = renderedCardUrl;
    a.download = `Official_Senior_Biometric_${cardData.citizenName.replace(/\s+/g, '_')}_${Date.now()}.png`;
    a.click();
    voiceGuidance.speak("Official submission card downloaded to your device.");
  };

  // Download NIST compliant biometric record JSON
  const handleDownloadJson = () => {
    const jsonPackage = {
      standard: "ANSI/NIST-ITL 1-2011",
      recordTypes: ["Type-1", "Type-4", "Type-14"],
      opticalDPI: 500,
      metadata: {
        applicantName: cardData.citizenName,
        benefitId: cardData.citizenId,
        purpose: cardData.institutionType,
        timestamp: cardData.submissionDate,
        seniorAssistanceCertified: true,
        verificationSha256: cardData.verificationHash,
      },
      scans: cardData.scans,
    };
    const blob = new Blob([JSON.stringify(jsonPackage, null, 2)], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `NIST_Biometric_Record_${cardData.citizenId}.json`;
    a.click();
    URL.revokeObjectURL(url);
    voiceGuidance.speak("NIST standard biometric package exported.");
  };

  // Print card
  const handlePrint = () => {
    if (!renderedCardUrl) return;
    const printWindow = window.open('', '_blank');
    if (printWindow) {
      printWindow.document.write(`
        <html>
          <head>
            <title>Official Senior Biometric Submission Card</title>
            <style>
              body { margin: 0; display: flex; align-items: center; justify-content: center; background: #fff; }
              img { max-width: 100%; height: auto; }
              @media print {
                @page { size: landscape; margin: 0.5cm; }
                body { margin: 0; }
                img { width: 100%; }
              }
            </style>
          </head>
          <body>
            <img src="${renderedCardUrl}" onload="window.print(); window.close();" />
          </body>
        </html>
      `);
      printWindow.document.close();
    }
  };

  // Count captured
  const totalSlots = 10;
  const capturedCount = Object.keys(cardData.scans).filter(
    (k) => !k.includes('slap') && Boolean(cardData.scans[k as FingerId])
  ).length;

  return (
    <div className="flex flex-col gap-6 max-w-4xl mx-auto w-full pb-12">
      
      {/* Top Navigation Bar */}
      <div className="flex flex-wrap items-center justify-between gap-4">
        <button
          type="button"
          onClick={onBackToScanner}
          className={`min-h-[48px] px-4 py-2 rounded-xl font-bold border-2 flex items-center gap-2 transition-all ${
            highContrastLight
              ? 'bg-slate-100 border-slate-400 text-slate-800 hover:bg-slate-200'
              : 'bg-slate-800 border-slate-600 text-slate-200 hover:bg-slate-700'
          }`}
        >
          <ArrowLeft className="w-5 h-5" />
          <span>Back to Scanner</span>
        </button>

        <div className="flex items-center gap-2">
          <span className="px-3 py-1.5 rounded-full text-xs sm:text-sm font-black bg-emerald-500/20 text-emerald-400 border border-emerald-500/40 flex items-center gap-1.5">
            <CheckCircle2 className="w-4 h-4" />
            {capturedCount} of {totalSlots} Fingers Captured
          </span>
          <span className="hidden sm:inline-flex px-3 py-1.5 rounded-full text-xs sm:text-sm font-bold bg-blue-500/20 text-blue-300 border border-blue-500/40">
            500 DPI Standard
          </span>
        </div>
      </div>

      {/* Citizen Info & Purpose Editor Card */}
      <div className={`p-5 sm:p-6 rounded-3xl border-2 shadow-md transition-colors ${
        highContrastLight ? 'bg-white border-slate-300' : 'bg-slate-800/80 border-slate-700'
      }`}>
        <h2 className="text-xl sm:text-2xl font-black mb-3 flex items-center gap-2">
          <FileText className="w-6 h-6 text-blue-500" />
          <span>Applicant &amp; Submission Details</span>
        </h2>
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
          <div>
            <label className="block text-xs font-bold uppercase tracking-wider text-slate-400 mb-1">
              Senior Citizen Name
            </label>
            <input
              type="text"
              value={cardData.citizenName}
              onChange={(e) => onUpdateCitizenInfo(e.target.value, cardData.citizenId, cardData.institutionType)}
              className="w-full min-h-[48px] px-3.5 py-2 rounded-xl border-2 border-slate-400 dark:border-slate-600 bg-transparent font-bold text-base focus:border-blue-500 outline-none"
              placeholder="e.g. Eleanor Vance"
            />
          </div>

          <div>
            <label className="block text-xs font-bold uppercase tracking-wider text-slate-400 mb-1">
              Benefit / Citizen ID
            </label>
            <input
              type="text"
              value={cardData.citizenId}
              onChange={(e) => onUpdateCitizenInfo(cardData.citizenName, e.target.value, cardData.institutionType)}
              className="w-full min-h-[48px] px-3.5 py-2 rounded-xl border-2 border-slate-400 dark:border-slate-600 bg-transparent font-bold text-base focus:border-blue-500 outline-none"
              placeholder="e.g. SR-8849-2026-X"
            />
          </div>

          <div>
            <label className="block text-xs font-bold uppercase tracking-wider text-slate-400 mb-1">
              Submission Purpose
            </label>
            <select
              value={cardData.institutionType}
              onChange={(e) => onUpdateCitizenInfo(cardData.citizenName, cardData.citizenId, e.target.value)}
              className="w-full min-h-[48px] px-3.5 py-2 rounded-xl border-2 border-slate-400 dark:border-slate-600 bg-transparent font-bold text-base focus:border-blue-500 outline-none"
            >
              <option value="Pension & Social Security" className="bg-slate-900 text-white">Pension &amp; Social Security</option>
              <option value="National Passport & Travel" className="bg-slate-900 text-white">National Passport &amp; Travel</option>
              <option value="Banking & Senior KYC" className="bg-slate-900 text-white">Banking &amp; Senior KYC</option>
              <option value="Healthcare & Medicare Portal" className="bg-slate-900 text-white">Healthcare &amp; Medicare Portal</option>
            </select>
          </div>
        </div>
      </div>

      {/* Official Formatted Card Preview */}
      <div className={`rounded-3xl border-4 overflow-hidden shadow-2xl p-4 sm:p-6 transition-colors ${
        highContrastLight ? 'bg-slate-100 border-slate-900' : 'bg-slate-950 border-slate-700'
      }`}>
        <div className="flex items-center justify-between mb-4">
          <div>
            <span className="text-xs font-black uppercase tracking-wider text-emerald-400 block">
              Auto-Compiled FBI FD-258 / ANSI-NIST Layout
            </span>
            <h3 className="text-xl sm:text-2xl font-black">
              Official 10-Print Submission Card
            </h3>
          </div>

          <div className="flex items-center gap-2">
            <span className="px-2.5 py-1 rounded-md text-xs font-mono bg-slate-800 text-slate-300 border border-slate-700">
              500 DPI Optical
            </span>
          </div>
        </div>

        {isGenerating ? (
          <div className="h-64 sm:h-96 flex flex-col items-center justify-center gap-3">
            <div className="w-12 h-12 border-4 border-blue-500 border-t-transparent rounded-full animate-spin"></div>
            <p className="font-bold text-slate-300">
              Compiling official biometric card...
            </p>
          </div>
        ) : renderedCardUrl ? (
          <div className="overflow-x-auto rounded-2xl border-2 border-slate-700 bg-slate-900 p-2">
            <img
              src={renderedCardUrl}
              alt="Official Standard Biometric Card"
              className="w-full max-w-full rounded-xl shadow-lg"
            />
          </div>
        ) : null}
      </div>

      {/* Senior Fast Actions (No-Worry Submission Pack) */}
      <div className="flex flex-col sm:flex-row gap-4">
        
        {/* Giant Download Button */}
        <button
          type="button"
          onClick={handleDownloadImage}
          className="flex-1 min-h-[64px] py-4 px-6 rounded-2xl bg-blue-600 hover:bg-blue-500 active:scale-[0.98] border-2 border-blue-300 text-white font-black text-xl shadow-xl shadow-blue-600/30 flex items-center justify-center gap-3 transition-all"
        >
          <Download className="w-7 h-7" />
          <span>Download Official Card (PNG)</span>
        </button>

        {/* Print Button */}
        <button
          type="button"
          onClick={handlePrint}
          className={`min-h-[64px] px-6 py-4 rounded-2xl font-black text-lg border-2 flex items-center justify-center gap-2 transition-all ${
            highContrastLight
              ? 'bg-white border-slate-400 text-slate-900 hover:bg-slate-100'
              : 'bg-slate-800 border-slate-600 text-slate-200 hover:bg-slate-700'
          }`}
        >
          <Printer className="w-6 h-6 text-blue-400" />
          <span>Print Card</span>
        </button>

        {/* NIST JSON Package */}
        <button
          type="button"
          onClick={handleDownloadJson}
          className={`min-h-[64px] px-5 py-4 rounded-2xl font-black text-lg border-2 flex items-center justify-center gap-2 transition-all ${
            highContrastLight
              ? 'bg-emerald-50 border-emerald-600 text-emerald-950 hover:bg-emerald-100'
              : 'bg-emerald-950/40 border-emerald-500/60 text-emerald-300 hover:bg-emerald-900/50'
          }`}
        >
          <Share2 className="w-6 h-6 text-emerald-400" />
          <span>Export NIST Data</span>
        </button>
      </div>

      {/* Quick Finger Slot Picker (Tap to rescan or fill any slot) */}
      <div className={`p-5 sm:p-6 rounded-3xl border-2 transition-colors ${
        highContrastLight ? 'bg-white border-slate-300' : 'bg-slate-900/60 border-slate-800'
      }`}>
        <h3 className="text-lg font-black mb-3">
          Individual Fingerprint Impressions:
        </h3>
        <div className="grid grid-cols-2 sm:grid-cols-5 gap-3">
          {fingerSlots.map((slot) => {
            const hasScan = Boolean(cardData.scans[slot.id]);
            return (
              <button
                key={slot.id}
                type="button"
                onClick={() => onSelectSlotToScan(slot)}
                className={`p-3 rounded-2xl border-2 text-left transition-all ${
                  hasScan
                    ? 'border-emerald-500 bg-emerald-500/10 text-emerald-300'
                    : 'border-slate-700 bg-slate-800/40 text-slate-400 hover:border-blue-400'
                }`}
              >
                <div className="flex items-center justify-between mb-1">
                  <span className="text-xs font-bold uppercase">{slot.shortName}</span>
                  {hasScan ? (
                    <CheckCircle2 className="w-4 h-4 text-emerald-400" />
                  ) : (
                    <span className="w-2 h-2 rounded-full bg-amber-400"></span>
                  )}
                </div>
                <p className="text-xs font-black truncate">{slot.name}</p>
                <span className="text-[10px] mt-1 block opacity-75">
                  {hasScan ? 'Captured & Cleaned' : 'Tap to scan'}
                </span>
              </button>
            );
          })}
        </div>
      </div>

    </div>
  );
};
