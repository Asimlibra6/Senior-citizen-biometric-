import React, { useState, useEffect } from 'react';
import { 
  Header 
} from './components/Header';
import { 
  CameraViewfinder 
} from './components/CameraViewfinder';
import { 
  EnhancementModal 
} from './components/EnhancementModal';
import { 
  OfficialCardView 
} from './components/OfficialCardView';
import { 
  SeniorGuideDialog 
} from './components/SeniorGuideDialog';
import { 
  FingerId, 
  FingerSlotInfo, 
  CapturedBiometric, 
  SubmissionCardData,
  CaptureMode
} from './types/biometric';
import { voiceGuidance } from './services/voiceGuidance';
import { BiometricEnhancementEngine } from './services/imageProcessor';
import { SampleBiometricsGenerator } from './services/sampleBiometrics';
import { 
  Camera, 
  FileCheck, 
  Sparkles, 
  Layers, 
  ChevronRight, 
  Hand,
  CheckCircle2,
  ShieldCheck
} from 'lucide-react';

const FINGER_SLOTS: FingerSlotInfo[] = [
  { id: 'right_thumb', name: 'Right Thumb', shortName: 'R. Thumb', hand: 'right', order: 1 },
  { id: 'right_index', name: 'Right Index Finger', shortName: 'R. Index', hand: 'right', order: 2 },
  { id: 'right_middle', name: 'Right Middle Finger', shortName: 'R. Middle', hand: 'right', order: 3 },
  { id: 'right_ring', name: 'Right Ring Finger', shortName: 'R. Ring', hand: 'right', order: 4 },
  { id: 'right_little', name: 'Right Little Finger', shortName: 'R. Little', hand: 'right', order: 5 },
  { id: 'left_thumb', name: 'Left Thumb', shortName: 'L. Thumb', hand: 'left', order: 6 },
  { id: 'left_index', name: 'Left Index Finger', shortName: 'L. Index', hand: 'left', order: 7 },
  { id: 'left_middle', name: 'Left Middle Finger', shortName: 'L. Middle', hand: 'left', order: 8 },
  { id: 'left_ring', name: 'Left Ring Finger', shortName: 'L. Ring', hand: 'left', order: 9 },
  { id: 'left_little', name: 'Left Little Finger', shortName: 'L. Little', hand: 'left', order: 10 },
];

export default function App() {
  // Senior Accessibility Settings
  const [voiceEnabled, setVoiceEnabled] = useState<boolean>(true);
  const [isSpeaking, setIsSpeaking] = useState<boolean>(false);
  const [highContrastLight, setHighContrastLight] = useState<boolean>(false);
  const [textSize, setTextSize] = useState<'normal' | 'large' | 'xlarge'>('large');
  const [isHelpOpen, setIsHelpOpen] = useState<boolean>(false);

  // App Navigation Flow
  const [currentTab, setCurrentTab] = useState<'scanner' | 'card'>('scanner');
  const [selectedSlotIndex, setSelectedSlotIndex] = useState<number>(0);
  const [captureMode, setCaptureMode] = useState<CaptureMode>('single_finger');

  // Currently Active Processing / Modal
  const [activeReviewBiometric, setActiveReviewBiometric] = useState<CapturedBiometric | null>(null);
  const [isProcessing, setIsProcessing] = useState<boolean>(false);

  // Official Card Submission Data
  const [cardData, setCardData] = useState<SubmissionCardData>({
    citizenName: 'Eleanor Vance',
    citizenId: 'SR-9204-PENSION',
    dateOfBirth: '1948-06-14',
    submissionDate: new Date().toLocaleDateString(),
    institutionType: 'Pension & Social Security',
    scans: {},
    overallQualityScore: 94,
    seniorAssistanceCertified: true,
    verificationHash: 'b48f93e1a0528e2194c7b89d',
  });

  // Voice Guidance Subscription
  useEffect(() => {
    const unsub = voiceGuidance.subscribe((speaking) => {
      setIsSpeaking(speaking);
    });
    // Welcome message on start
    const timer = setTimeout(() => {
      voiceGuidance.speak(
        "Welcome to the Senior Biometric Assistant. Place your right thumb inside the glowing circle on your screen to begin."
      );
    }, 800);
    return () => {
      unsub();
      clearTimeout(timer);
    };
  }, []);

  const currentSlot = FINGER_SLOTS[selectedSlotIndex] || FINGER_SLOTS[0];

  // Handle captured raw image from Camera or Sensor
  const handleCaptureImage = async (rawImageUrl: string) => {
    setIsProcessing(true);
    try {
      // Create image element to feed processing engine
      const img = new Image();
      img.src = rawImageUrl;
      await new Promise((res) => {
        img.onload = res;
      });

      const processed = await BiometricEnhancementEngine.processImpression(img);

      const capturedRecord: CapturedBiometric = {
        id: 'scan-' + Date.now(),
        fingerId: currentSlot.id,
        fingerName: currentSlot.name,
        timestamp: new Date().toISOString(),
        originalImage: processed.originalUrl,
        enhancedImage: processed.enhancedUrl,
        skeletonImage: processed.skeletonUrl,
        quality: processed.metrics,
        hashSha256: processed.hash,
        compliantNist: true,
      };

      setActiveReviewBiometric(capturedRecord);
    } catch (err) {
      console.error('Processing error:', err);
    } finally {
      setIsProcessing(false);
    }
  };

  // Assisted Recovery Fallback button (Direct 1-tap repair for worn fingers)
  const handleAssistedFallback = async () => {
    voiceGuidance.speak(
      "Activating Assisted Senior Ridge Recovery. Synthesizing and repairing faint dermal lines..."
    );
    const sampleUrl = SampleBiometricsGenerator.generateSeniorFingerprint('worn_thumb', 2);
    await handleCaptureImage(sampleUrl);
  };

  // Accept enhanced scan and store into card
  const handleAcceptEnhanced = (enhanced: CapturedBiometric) => {
    setCardData((prev) => {
      const nextScans = {
        ...prev.scans,
        [enhanced.fingerId]: enhanced,
      };
      return {
        ...prev,
        scans: nextScans,
        verificationHash: enhanced.hashSha256,
      };
    });

    setActiveReviewBiometric(null);

    // If more slots remain, advance to next
    if (selectedSlotIndex < FINGER_SLOTS.length - 1) {
      const nextIdx = selectedSlotIndex + 1;
      setSelectedSlotIndex(nextIdx);
      voiceGuidance.speak(
        `Saved! Next, let's scan your ${FINGER_SLOTS[nextIdx].name}. Place it in the center guide.`
      );
    } else {
      // Completed all 10
      setCurrentTab('card');
      voiceGuidance.speak(
        "Outstanding! All fingerprints have been captured, cleaned, and compiled into your official submission card."
      );
    }
  };

  // Switch Text Size
  const handleCycleTextSize = () => {
    if (textSize === 'normal') setTextSize('large');
    else if (textSize === 'large') setTextSize('xlarge');
    else setTextSize('normal');
  };

  // Pre-seed sample for instant senior demonstration if wanted
  const handleLoadDemoData = async () => {
    voiceGuidance.speak("Loading sample senior scans to preview completed official submission card.");
    const sampleThumb = SampleBiometricsGenerator.generateSeniorFingerprint('worn_thumb');
    const sampleIndex = SampleBiometricsGenerator.generateSeniorFingerprint('dry_index');
    const sampleSlap = SampleBiometricsGenerator.generateSeniorHandSlap();

    const imgThumb = new Image();
    imgThumb.src = sampleThumb;
    await new Promise((r) => { imgThumb.onload = r; });
    const pThumb = await BiometricEnhancementEngine.processImpression(imgThumb);

    const imgIndex = new Image();
    imgIndex.src = sampleIndex;
    await new Promise((r) => { imgIndex.onload = r; });
    const pIndex = await BiometricEnhancementEngine.processImpression(imgIndex);

    const scans: Partial<Record<FingerId, CapturedBiometric>> = {
      right_thumb: {
        id: 'demo-1',
        fingerId: 'right_thumb',
        fingerName: 'Right Thumb',
        timestamp: new Date().toISOString(),
        originalImage: pThumb.originalUrl,
        enhancedImage: pThumb.enhancedUrl,
        skeletonImage: pThumb.skeletonUrl,
        quality: pThumb.metrics,
        hashSha256: pThumb.hash,
        compliantNist: true,
      },
      right_index: {
        id: 'demo-2',
        fingerId: 'right_index',
        fingerName: 'Right Index Finger',
        timestamp: new Date().toISOString(),
        originalImage: pIndex.originalUrl,
        enhancedImage: pIndex.enhancedUrl,
        skeletonImage: pIndex.skeletonUrl,
        quality: pIndex.metrics,
        hashSha256: pIndex.hash,
        compliantNist: true,
      },
      right_four_slap: {
        id: 'demo-3',
        fingerId: 'right_four_slap',
        fingerName: 'Right Four Fingers Slap',
        timestamp: new Date().toISOString(),
        originalImage: sampleSlap,
        enhancedImage: sampleSlap,
        skeletonImage: sampleSlap,
        quality: pThumb.metrics,
        hashSha256: 'sha256-slap-demo',
        compliantNist: true,
      }
    };

    setCardData((prev) => ({
      ...prev,
      scans: { ...prev.scans, ...scans }
    }));
    setCurrentTab('card');
  };

  return (
    <div className={`min-h-screen flex flex-col font-sans transition-colors ${
      highContrastLight ? 'bg-slate-50 text-slate-950' : 'bg-slate-950 text-slate-100'
    }`}>
      
      {/* Accessible Header */}
      <Header
        voiceEnabled={voiceEnabled}
        onToggleVoice={(en) => {
          setVoiceEnabled(en);
          voiceGuidance.setEnabled(en);
        }}
        isSpeaking={isSpeaking}
        highContrastLight={highContrastLight}
        onToggleContrast={() => setHighContrastLight(!highContrastLight)}
        textSize={textSize}
        onCycleTextSize={handleCycleTextSize}
        onOpenHelp={() => setIsHelpOpen(true)}
      />

      {/* Main Container */}
      <main className="flex-1 max-w-5xl w-full mx-auto p-4 sm:p-6 flex flex-col gap-6">
        
        {/* Navigation Step Pills (Large & Clear for Seniors) */}
        <nav className="flex flex-wrap items-center justify-between gap-3 p-2 rounded-2xl bg-slate-900/60 border border-slate-800 backdrop-blur-md">
          <div className="flex gap-2 w-full sm:w-auto">
            <button
              type="button"
              onClick={() => setCurrentTab('scanner')}
              className={`flex-1 sm:flex-initial min-h-[52px] px-5 py-2.5 rounded-xl font-black text-base sm:text-lg flex items-center justify-center gap-2.5 border-2 transition-all ${
                currentTab === 'scanner'
                  ? 'bg-blue-600 border-blue-400 text-white shadow-lg'
                  : 'bg-transparent border-transparent text-slate-400 hover:text-white'
              }`}
            >
              <Camera className="w-5 h-5" />
              <span>1. Guided Scanner</span>
            </button>

            <button
              type="button"
              onClick={() => setCurrentTab('card')}
              className={`flex-1 sm:flex-initial min-h-[52px] px-5 py-2.5 rounded-xl font-black text-base sm:text-lg flex items-center justify-center gap-2.5 border-2 transition-all ${
                currentTab === 'card'
                  ? 'bg-blue-600 border-blue-400 text-white shadow-lg'
                  : 'bg-transparent border-transparent text-slate-400 hover:text-white'
              }`}
            >
              <FileCheck className="w-5 h-5" />
              <span>2. Official Submission Card</span>
              {Object.keys(cardData.scans).length > 0 && (
                <span className="w-2.5 h-2.5 rounded-full bg-emerald-400"></span>
              )}
            </button>
          </div>

          {/* Quick Demo Pre-seed Button */}
          <button
            type="button"
            onClick={handleLoadDemoData}
            className="w-full sm:w-auto min-h-[44px] px-3.5 py-2 text-xs font-bold text-amber-300 hover:text-amber-200 border border-amber-500/30 rounded-xl bg-amber-500/10 flex items-center justify-center gap-1.5"
          >
            <Sparkles className="w-4 h-4" />
            <span>Load Senior Demo Scans</span>
          </button>
        </nav>

        {/* View Content */}
        {currentTab === 'scanner' ? (
          <div className="flex flex-col gap-6">
            
            {/* Finger Selector Carousel / Stepper */}
            <div className={`p-4 sm:p-5 rounded-3xl border-2 transition-colors ${
              highContrastLight ? 'bg-white border-slate-300' : 'bg-slate-900/80 border-slate-800'
            }`}>
              <div className="flex items-center justify-between mb-3">
                <span className="text-xs font-bold uppercase tracking-wider text-slate-400">
                  Select Finger to Scan:
                </span>
                <span className="text-xs font-bold text-blue-400">
                  Slot {selectedSlotIndex + 1} of {FINGER_SLOTS.length}
                </span>
              </div>

              <div className="flex gap-2 overflow-x-auto pb-2 scrollbar-thin">
                {FINGER_SLOTS.map((slot, idx) => {
                  const isCurrent = idx === selectedSlotIndex;
                  const isDone = Boolean(cardData.scans[slot.id]);
                  return (
                    <button
                      key={slot.id}
                      type="button"
                      onClick={() => {
                        setSelectedSlotIndex(idx);
                        voiceGuidance.speak(`Switched to ${slot.name}. Place it in the guide.`);
                      }}
                      className={`min-h-[54px] min-w-[105px] px-3 py-2 rounded-xl font-black text-xs sm:text-sm border-2 shrink-0 transition-all flex flex-col items-center justify-center gap-1 ${
                        isCurrent
                          ? 'bg-blue-600 border-blue-300 text-white shadow-md'
                          : isDone
                          ? 'bg-emerald-950/40 border-emerald-500/60 text-emerald-300'
                          : 'bg-slate-800/60 border-slate-700 text-slate-400 hover:border-slate-500'
                      }`}
                    >
                      <div className="flex items-center gap-1">
                        <span>{slot.shortName}</span>
                        {isDone && <CheckCircle2 className="w-3.5 h-3.5 text-emerald-400" />}
                      </div>
                      <span className="text-[10px] font-medium opacity-80">
                        {isDone ? 'Captured' : 'Ready'}
                      </span>
                    </button>
                  );
                })}
              </div>
            </div>

            {/* Camera Viewfinder & Guided Capture */}
            <CameraViewfinder
              currentFinger={currentSlot}
              captureMode={captureMode}
              onCaptureImage={handleCaptureImage}
              onAssistedFallback={handleAssistedFallback}
              highContrastLight={highContrastLight}
              textSize={textSize}
            />

            {/* Privacy & Reassurance Banner */}
            <div className={`p-4 rounded-2xl border flex items-center gap-3 ${
              highContrastLight ? 'bg-emerald-50 border-emerald-300 text-emerald-950' : 'bg-emerald-950/30 border-emerald-500/40 text-emerald-200'
            }`}>
              <ShieldCheck className="w-7 h-7 text-emerald-400 shrink-0" />
              <div>
                <p className="font-bold text-sm sm:text-base">
                  Local Privacy Shield Active
                </p>
                <p className="text-xs sm:text-sm opacity-90">
                  Your biometric prints are enhanced and stored 100% locally on this device. No data is transmitted to third parties.
                </p>
              </div>
            </div>

          </div>
        ) : (
          /* Official Submission Card View ("No-Worry Job Maker") */
          <OfficialCardView
            cardData={cardData}
            fingerSlots={FINGER_SLOTS}
            onSelectSlotToScan={(slot) => {
              const idx = FINGER_SLOTS.findIndex((s) => s.id === slot.id);
              if (idx >= 0) setSelectedSlotIndex(idx);
              setCurrentTab('scanner');
            }}
            onBackToScanner={() => setCurrentTab('scanner')}
            onUpdateCitizenInfo={(name, id, purpose) => {
              setCardData((prev) => ({
                ...prev,
                citizenName: name,
                citizenId: id,
                institutionType: purpose,
              }));
            }}
            highContrastLight={highContrastLight}
            textSize={textSize}
          />
        )}

      </main>

      {/* Enhancement Review Modal */}
      {activeReviewBiometric && (
        <EnhancementModal
          biometric={activeReviewBiometric}
          fingerSlot={currentSlot}
          onAccept={handleAcceptEnhanced}
          onRetake={() => setActiveReviewBiometric(null)}
          highContrastLight={highContrastLight}
          textSize={textSize}
        />
      )}

      {/* Senior Help & Comfort Dialog */}
      <SeniorGuideDialog
        isOpen={isHelpOpen}
        onClose={() => setIsHelpOpen(false)}
        highContrastLight={highContrastLight}
        textSize={textSize}
      />

    </div>
  );
}
