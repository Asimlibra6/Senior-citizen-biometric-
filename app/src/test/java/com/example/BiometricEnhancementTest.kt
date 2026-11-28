package com.example

import com.example.model.FingerId
import com.example.model.SubmissionCardData
import com.example.service.BiometricEnhancementEngine
import com.example.service.SampleBiometricsGenerator
import com.example.service.SubmissionCardGenerator
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BiometricEnhancementTest {

  @Test
  fun `enhancement engine processes sample fingerprint and generates 10-print card`() = runTest {
    val sample = SampleBiometricsGenerator.generateSeniorFingerprint(FingerId.RIGHT_THUMB)
    val result = BiometricEnhancementEngine.processImpression(sample)

    assertEquals(360, result.enhancedBitmap.width)
    assertEquals(440, result.enhancedBitmap.height)
    assertTrue(result.metrics.ridgeClarityScore in 80..100)
    assertEquals(64, result.sha256.length)

    val cardBitmap =
      SubmissionCardGenerator.generateCardBitmap(
        SubmissionCardData(
          citizenName = "Eleanor Vance",
          citizenId = "SR-9204",
          submissionDate = "Nov 28, 2026",
        )
      )
    assertEquals(1800, cardBitmap.width)
    assertEquals(1220, cardBitmap.height)
  }
}
