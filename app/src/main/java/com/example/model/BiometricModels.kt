package com.example.model

import android.graphics.Bitmap

enum class FingerId(val code: String) {
  RIGHT_THUMB("right_thumb"),
  RIGHT_INDEX("right_index"),
  RIGHT_MIDDLE("right_middle"),
  RIGHT_RING("right_ring"),
  RIGHT_LITTLE("right_little"),
  LEFT_THUMB("left_thumb"),
  LEFT_INDEX("left_index"),
  LEFT_MIDDLE("left_middle"),
  LEFT_RING("left_ring"),
  LEFT_LITTLE("left_little"),
}

data class FingerSlotInfo(
  val id: FingerId,
  val name: String,
  val shortName: String,
  val hand: String,
  val order: Int,
)

val FINGER_SLOTS: List<FingerSlotInfo> =
  listOf(
    FingerSlotInfo(FingerId.RIGHT_THUMB, "Right Thumb", "R. Thumb", "Right", 1),
    FingerSlotInfo(FingerId.RIGHT_INDEX, "Right Index Finger", "R. Index", "Right", 2),
    FingerSlotInfo(FingerId.RIGHT_MIDDLE, "Right Middle Finger", "R. Middle", "Right", 3),
    FingerSlotInfo(FingerId.RIGHT_RING, "Right Ring Finger", "R. Ring", "Right", 4),
    FingerSlotInfo(FingerId.RIGHT_LITTLE, "Right Little Finger", "R. Little", "Right", 5),
    FingerSlotInfo(FingerId.LEFT_THUMB, "Left Thumb", "L. Thumb", "Left", 6),
    FingerSlotInfo(FingerId.LEFT_INDEX, "Left Index Finger", "L. Index", "Left", 7),
    FingerSlotInfo(FingerId.LEFT_MIDDLE, "Left Middle Finger", "L. Middle", "Left", 8),
    FingerSlotInfo(FingerId.LEFT_RING, "Left Ring Finger", "L. Ring", "Left", 9),
    FingerSlotInfo(FingerId.LEFT_LITTLE, "Left Little Finger", "L. Little", "Left", 10),
  )

data class QualityMetrics(
  val ridgeClarityScore: Int,
  val drySkinRepairPct: Int,
  val contrastGain: Float,
  val steadyLockConfidence: Int,
)

data class CapturedBiometric(
  val id: String,
  val fingerId: FingerId,
  val fingerName: String,
  val timestamp: String,
  val originalBitmap: Bitmap,
  val enhancedBitmap: Bitmap,
  val skeletonBitmap: Bitmap,
  val quality: QualityMetrics,
  val hashSha256: String,
  val compliantNist: Boolean = true,
)

data class SubmissionCardData(
  val citizenName: String = "Eleanor Vance",
  val citizenId: String = "SR-9204-PENSION",
  val institutionType: String = "Pension & Social Security",
  val submissionDate: String = "",
  val scans: Map<FingerId, CapturedBiometric> = emptyMap(),
  val verificationHash: String = "b48f93e1a0528e2194c7b89d",
)

enum class TextScaleOption(val label: String, val multiplier: Float) {
  NORMAL("A", 0.96f),
  LARGE("A+", 1.10f),
  XLARGE("A++", 1.24f);

  fun next(): TextScaleOption =
    when (this) {
      NORMAL -> LARGE
      LARGE -> XLARGE
      XLARGE -> NORMAL
    }
}

enum class MainTab {
  SCANNER,
  OFFICIAL_CARD,
}

enum class EnhancementPreviewMode {
  ENHANCED,
  SPLIT,
  SKELETON,
}

data class CameraAnalysisState(
  val brightness: Int = 120,
  val stabilityScore: Int = 92,
  val isLowLight: Boolean = false,
  val isSteady: Boolean = true,
)
