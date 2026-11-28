export type FingerId = 
  | 'right_thumb'
  | 'right_index'
  | 'right_middle'
  | 'right_ring'
  | 'right_little'
  | 'left_thumb'
  | 'left_index'
  | 'left_middle'
  | 'left_ring'
  | 'left_little'
  | 'right_four_slap'
  | 'left_four_slap'
  | 'both_thumbs_slap'
  | 'full_palm';

export type CaptureMode = 'single_finger' | 'four_fingers' | 'full_hand';

export interface FingerSlotInfo {
  id: FingerId;
  name: string;
  shortName: string;
  hand: 'right' | 'left' | 'both';
  order: number;
}

export interface ScanQualityMetrics {
  lightingScore: number; // 0 - 100
  stabilityScore: number; // 0 - 100 (inverse of tremor/jitter)
  sharpnessScore: number; // 0 - 100
  ridgeClarityScore: number; // 0 - 100
  drySkinDetected: boolean;
  tremorCompensated: boolean;
  assistedRecoveryUsed: boolean;
  statusText: string;
}

export interface CapturedBiometric {
  id: string;
  fingerId: FingerId;
  fingerName: string;
  timestamp: string;
  originalImage: string; // Data URL
  enhancedImage: string; // Data URL
  skeletonImage: string; // Data URL
  quality: ScanQualityMetrics;
  hashSha256: string;
  compliantNist: boolean;
}

export interface SubmissionCardData {
  citizenName: string;
  citizenId: string;
  dateOfBirth: string;
  submissionDate: string;
  institutionType: string; // Pension, Passport, Banking, Social Security
  scans: Partial<Record<FingerId, CapturedBiometric>>;
  overallQualityScore: number;
  seniorAssistanceCertified: boolean;
  verificationHash: string;
}
