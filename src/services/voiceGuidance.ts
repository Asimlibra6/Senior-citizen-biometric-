/**
 * Senior-Friendly Voice Guidance & Text-to-Speech Assistant
 * Uses gentle, non-stressful pacing and reassuring positive feedback.
 */

class VoiceGuidanceManager {
  private isEnabled: boolean = true;
  private currentUtterance: SpeechSynthesisUtterance | null = null;
  private listeners: Set<(isSpeaking: boolean, text: string) => void> = new Set();
  private lastSpokenText: string = '';
  private lastSpokenTime: number = 0;

  constructor() {
    if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
      window.speechSynthesis.onvoiceschanged = () => {
        // Voices ready
      };
    }
  }

  public subscribe(listener: (isSpeaking: boolean, text: string) => void): () => void {
    this.listeners.add(listener);
    return () => this.listeners.delete(listener);
  }

  private notify(isSpeaking: boolean, text: string) {
    this.listeners.forEach((listener) => listener(isSpeaking, text));
  }

  public setEnabled(enabled: boolean) {
    this.isEnabled = enabled;
    if (!enabled) {
      this.stop();
    } else {
      this.speak("Voice guidance is now on. I will guide you step by step.");
    }
  }

  public getEnabled(): boolean {
    return this.isEnabled;
  }

  public speak(text: string, force: boolean = false) {
    if (!this.isEnabled || typeof window === 'undefined' || !('speechSynthesis' in window)) {
      return;
    }

    const now = Date.now();
    // Prevent repeating the exact same cue within 3.5 seconds unless forced
    if (!force && text === this.lastSpokenText && now - this.lastSpokenTime < 3500) {
      return;
    }

    this.lastSpokenText = text;
    this.lastSpokenTime = now;

    // Cancel prior speech
    window.speechSynthesis.cancel();

    const utterance = new SpeechSynthesisUtterance(text);
    // Slower, clearer speech rate for older adults (0.85x)
    utterance.rate = 0.86;
    utterance.pitch = 1.0;
    utterance.volume = 1.0;

    // Pick best English voice if available
    const voices = window.speechSynthesis.getVoices();
    const preferredVoice = voices.find(
      (v) => (v.name.includes('Natural') || v.name.includes('Google') || v.name.includes('Samantha') || v.name.includes('Jenny')) && v.lang.startsWith('en')
    ) || voices.find((v) => v.lang.startsWith('en'));

    if (preferredVoice) {
      utterance.voice = preferredVoice;
    }

    utterance.onstart = () => {
      this.notify(true, text);
      // Gentle haptic feedback if supported
      if ('vibrate' in navigator) {
        try {
          navigator.vibrate(40);
        } catch {
          // ignore
        }
      }
    };

    utterance.onend = () => {
      this.notify(false, '');
    };

    utterance.onerror = () => {
      this.notify(false, '');
    };

    this.currentUtterance = utterance;
    window.speechSynthesis.speak(utterance);
  }

  public stop() {
    if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
      window.speechSynthesis.cancel();
      this.notify(false, '');
    }
  }
}

export const voiceGuidance = new VoiceGuidanceManager();
